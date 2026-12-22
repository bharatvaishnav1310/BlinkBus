from __future__ import annotations

import asyncio
import time

import pytest
from fastapi.testclient import TestClient
from starlette.websockets import WebSocketDisconnect

from app.main import create_app
from app.services import handshake_service as hs_mod


@pytest.fixture
def client():
    app = create_app()
    with TestClient(app) as tc:
        tc.post("/demo/reset")
        yield tc
        tc.post("/demo/reset")


def _start_trip(client: TestClient, code: str, vtype: str, route_id: str):
    return client.post(
        "/trip/start",
        json={
            "vehicle_code": code,
            "vehicle_type": vtype,
            "operator_name": "Test Op",
            "route_id": route_id,
            "seats_available": True,
            "gps_active": True,
        },
    ).json()


def _create_rider(client: TestClient, name: str, pickup: str, drop: str):
    return client.post(
        "/rider/session",
        json={"display_name": name, "pickup_stop_id": pickup, "drop_stop_id": drop},
    ).json()


def test_atomic_single_match_lock_and_two_way_creation(client: TestClient):
    rider = _create_rider(client, "Aarav", "stop_sukher", "stop_nathdwara")
    bus_a = _start_trip(client, "RJ-27-PA-1001", "bus", "nh58_udr_ntd_town")
    bus_b = _start_trip(client, "RJ-27-PB-1002", "bus", "nh58_udr_ntd_town")

    # Rider-initiated handshake to Bus A
    hs_a = client.post(
        "/handshake/create",
        json={
            "rider_session_id": rider["rider_session_id"],
            "trip_id": bus_a["trip_id"],
            "initiated_by": "rider",
        },
    )
    assert hs_a.status_code == 201
    hs_a_data = hs_a.json()
    assert hs_a_data["status"] == "pending"
    assert hs_a_data["expires_at"].endswith("Z")
    assert 35 <= hs_a_data["remaining_seconds"] <= 40

    # Vehicle-initiated offer from Bus B
    hs_b = client.post(
        "/handshake/create",
        json={
            "rider_session_id": rider["rider_session_id"],
            "trip_id": bus_b["trip_id"],
            "initiated_by": "vehicle",
        },
    )
    assert hs_b.status_code == 201
    hs_b_id = hs_b.json()["handshake_id"]

    # Bus A accepts -> Bus B must be cancelled atomically
    acc = client.post(
        f"/handshake/{hs_a_data['handshake_id']}/respond",
        json={"actor_role": "bus", "decision": "accept"},
    )
    assert acc.status_code == 200
    assert acc.json()["status"] == "accepted"
    assert hs_b_id in acc.json()["cancelled_handshake_ids"]

    # Completing Bus A as boarded clears rider from waiting queues
    comp = client.post(
        f"/handshake/{hs_a_data['handshake_id']}/complete",
        json={"outcome": "boarded"},
    )
    assert comp.status_code == 200
    assert comp.json()["status"] == "boarded"
    waiting = client.get(f"/trip/{bus_a['trip_id']}/waiting").json()
    assert waiting["total_waiting_ahead"] == 0


def test_reject_to_hide_session_scoped(client: TestClient):
    rider = _create_rider(client, "Priya", "stop_sukher", "stop_nathdwara")
    bus_a = _start_trip(client, "RJ-27-PA-1001", "bus", "nh58_udr_ntd_town")
    bus_b = _start_trip(client, "RJ-27-PB-1002", "bus", "nh58_udr_ntd_town")

    hs = client.post(
        "/handshake/create",
        json={
            "rider_session_id": rider["rider_session_id"],
            "trip_id": bus_a["trip_id"],
            "initiated_by": "rider",
        },
    ).json()

    rej = client.post(
        f"/handshake/{hs['handshake_id']}/respond",
        json={"actor_role": "bus", "decision": "reject"},
    )
    assert rej.status_code == 200
    assert rej.json()["status"] == "rejected"

    match = client.get(f"/vehicles/match?rider_session_id={rider['rider_session_id']}").json()
    ids = {v["trip_id"] for v in match["matched_vehicles"]}
    assert bus_a["trip_id"] not in ids
    assert bus_b["trip_id"] in ids
    assert match["filtered_out_summary"]["rejected"] == 1


def test_auto_expiry_fast(client: TestClient, monkeypatch: pytest.MonkeyPatch):
    monkeypatch.setattr(hs_mod, "HANDSHAKE_TTL_SEC", 0.15)
    rider = _create_rider(client, "Rohan", "stop_sukher", "stop_nathdwara")
    bus = _start_trip(client, "RJ-27-PA-1001", "bus", "nh58_udr_ntd_town")

    hs = client.post(
        "/handshake/create",
        json={
            "rider_session_id": rider["rider_session_id"],
            "trip_id": bus["trip_id"],
            "initiated_by": "rider",
        },
    ).json()
    time.sleep(0.35)

    # Responding after TTL must return 409 HANDSHAKE_EXPIRED
    resp = client.post(
        f"/handshake/{hs['handshake_id']}/respond",
        json={"actor_role": "bus", "decision": "accept"},
    )
    assert resp.status_code == 409
    assert resp.json()["error_code"] == "HANDSHAKE_EXPIRED"


def test_clusters_demo_endpoints_geofence_and_ws(client: TestClient):
    # Spawn demo riders (3 at Eklingji, 1 at Delwara)
    spawn = client.post("/demo/spawn-riders")
    assert spawn.status_code == 200
    assert spawn.json()["created_count"] == 4

    cab = _start_trip(client, "RJ-27-TA-4409", "cab", "nh58_udr_ntd_town")
    waiting = client.get(f"/trip/{cab['trip_id']}/waiting").json()
    assert waiting["total_waiting_ahead"] == 4
    counts = {c["stop_name"]: c["waiting_count"] for c in waiting["clusters"]}
    assert counts["Eklingji (Kailashpuri)"] == 3
    assert counts["Delwara"] == 1

    # Demo GPS age endpoints
    assert client.post(f"/demo/gps-age/{cab['trip_id']}", json={"mode": "delayed"}).json()["freshness"] == "delayed"
    assert client.post(f"/demo/gps-age/{cab['trip_id']}", json={"mode": "stale"}).json()["freshness"] == "stale"
    assert client.post(f"/demo/gps-age/{cab['trip_id']}", json={"mode": "live"}).json()["freshness"] == "live"

    # WebSocket ping -> pong and geofence once per leg + reset on flip
    with client.websocket_connect(f"/ws/live?role=cab&id={cab['trip_id']}") as ws:
        ws.send_json({"event": "ping", "timestamp": "2026-12-21T00:00:00Z", "data": {}})
        pong = ws.receive_json()
        assert pong["event"] == "pong"

        jump = client.post(f"/demo/jump-end/{cab['trip_id']}")
        assert jump.status_code == 200
        assert jump.json()["distance_to_end_km"] <= 0.8

        got_geo = False
        for _ in range(5):
            msg = ws.receive_json()
            if msg["event"] == "route.end_approaching":
                got_geo = True
                assert msg["data"]["reverse_route_id"] == "nh58_ntd_udr_town"
                break
        assert got_geo, "Expected route.end_approaching event"

    # Flip return route resets geofence flag & switches route_id
    flipped = client.patch(
        f"/trip/{cab['trip_id']}/status", json={"flip_return_route": True}
    )
    assert flipped.status_code == 200
    assert flipped.json()["route_id"] == "nh58_ntd_udr_town"
    assert flipped.json()["current_progress_index"] == 0.0

    # Invalid WS role closes with 1008
    with pytest.raises(WebSocketDisconnect) as exc_info:
        with client.websocket_connect("/ws/live?role=invalid&id=x") as ws:
            ws.receive_json()
    assert exc_info.value.code == 1008
