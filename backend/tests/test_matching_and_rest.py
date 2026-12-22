from __future__ import annotations

from datetime import timedelta

import pytest
from fastapi.testclient import TestClient

from app.config import utc_now
from app.main import create_app


@pytest.fixture
def client():
    app = create_app()
    with TestClient(app) as tc:
        tc.post("/demo/reset")
        yield tc
        tc.post("/demo/reset")


def _start_trip(
    client: TestClient,
    code: str,
    vtype: str,
    route_id: str,
    seats: bool = True,
    gps: bool = True,
):
    return client.post(
        "/trip/start",
        json={
            "vehicle_code": code,
            "vehicle_type": vtype,
            "operator_name": "Test Op",
            "route_id": route_id,
            "seats_available": seats,
            "gps_active": gps,
        },
    )


def test_health_routes_and_gps_required(client: TestClient):
    h = client.get("/health")
    assert h.status_code == 200
    assert h.json()["status"] == "ok"

    r = client.get("/routes")
    assert r.status_code == 200
    route_ids = {x["route_id"] for x in r.json()["routes"]}
    assert route_ids == {
        "nh58_udr_ntd_town",
        "nh58_udr_ntd_bypass",
        "nh58_ntd_udr_town",
        "nh58_udr_ekl_short",
    }

    bad = _start_trip(client, "RJ-27-XX-0001", "bus", "nh58_udr_ntd_town", gps=False)
    assert bad.status_code == 400
    body = bad.json()
    assert body["error_code"] == "GPS_REQUIRED"
    assert "message" in body


def test_hybrid_matching_freshness_and_include_filtered(client: TestClient):
    # Rider waiting at Sukher -> Nathdwara
    rider = client.post(
        "/rider/session",
        json={
            "display_name": "Aarav",
            "pickup_stop_id": "stop_sukher",
            "drop_stop_id": "stop_nathdwara",
        },
    ).json()
    rid = rider["rider_session_id"]

    # Bus A: valid live match on town route at origin (Udaipur City)
    bus_a = _start_trip(client, "RJ-27-PA-1042", "bus", "nh58_udr_ntd_town", True).json()
    # Bus B: opposite direction
    _start_trip(client, "RJ-27-PB-2218", "bus", "nh58_ntd_udr_town", True).json()
    # Cab C: seats full
    _start_trip(client, "RJ-27-TA-4409", "cab", "nh58_udr_ntd_town", False).json()
    # Bus D: short shuttle (missing Nathdwara drop)
    _start_trip(client, "RJ-27-PC-3391", "bus", "nh58_udr_ekl_short", True).json()
    # Bypass bus (missing Sukher pickup)
    _start_trip(client, "RJ-27-PE-5501", "bus", "nh58_udr_ntd_bypass", True).json()
    # Already-passed bus (positioned at Eklingji, past Sukher)
    passed = _start_trip(client, "RJ-27-PF-6601", "bus", "nh58_udr_ntd_town", True).json()
    client.post(
        f"/trip/{passed['trip_id']}/location",
        json={"lat": 24.7459, "lng": 73.7223, "speed_kmh": 40.0},
    )
    # Stale GPS bus (>120s)
    stale = _start_trip(client, "RJ-27-PG-7701", "bus", "nh58_udr_ntd_town", True).json()
    client.post(f"/demo/gps-age/{stale['trip_id']}", json={"mode": "stale"})
    # Delayed GPS bus (>20-120s) — MUST still match with freshness="delayed"
    delayed = _start_trip(client, "RJ-27-PH-8801", "bus", "nh58_udr_ntd_town", True).json()
    client.post(f"/demo/gps-age/{delayed['trip_id']}", json={"mode": "delayed"})

    # Default call: include_filtered=false
    resp_default = client.get(f"/vehicles/match?rider_session_id={rid}").json()
    assert resp_default["filtered_out_vehicles"] == []
    matched_ids = {v["trip_id"] for v in resp_default["matched_vehicles"]}
    assert matched_ids == {bus_a["trip_id"], delayed["trip_id"]}
    by_id = {v["trip_id"]: v for v in resp_default["matched_vehicles"]}
    assert by_id[bus_a["trip_id"]]["freshness"] == "live"
    assert by_id[delayed["trip_id"]]["freshness"] == "delayed"
    assert 20 < by_id[delayed["trip_id"]]["last_seen_seconds"] <= 120

    # include_filtered=true returns dimmed vehicle reasons matching summary counts
    resp_full = client.get(
        f"/vehicles/match?rider_session_id={rid}&include_filtered=true"
    ).json()
    fs = resp_full["filtered_out_summary"]
    assert fs["total_active_trips"] == 8
    assert fs["matched"] == 2
    assert fs["wrong_direction"] == 1
    assert fs["seats_full"] == 1
    assert fs["route_mismatch"] == 2
    assert fs["already_passed"] == 1
    assert fs["stale_gps"] == 1
    assert len(resp_full["filtered_out_vehicles"]) == 6
    reasons = {f["vehicle_code"]: f["filter_reason"] for f in resp_full["filtered_out_vehicles"]}
    assert reasons["RJ-27-PE-5501"] == "Bypass route"
    assert reasons["RJ-27-TA-4409"] == "Seats full"
    assert reasons["RJ-27-PG-7701"] == "Stale GPS (>120s)"
    assert reasons["RJ-27-PF-6601"] == "Already passed pickup"


def test_hisab_ticket_totals_and_whatsapp_summary(client: TestClient):
    trip = _start_trip(client, "RJ-27-PA-1042", "bus", "nh58_udr_ntd_town").json()
    tid = trip["trip_id"]

    t1 = client.post(
        f"/trip/{tid}/ticket",
        json={"fare_inr": 50, "payment_mode": "cash", "count": 2},
    )
    assert t1.status_code == 201
    t2 = client.post(
        f"/trip/{tid}/ticket",
        json={"fare_inr": 60, "payment_mode": "upi", "count": 1},
    )
    assert t2.status_code == 201
    body = t2.json()
    assert body["totals"] == {
        "passengers_count": 3,
        "cash_total_inr": 100,
        "upi_total_inr": 60,
        "grand_total_inr": 160,
    }
    assert "RJ-27-PA-1042" in body["whatsapp_summary"]
    assert "₹100" in body["whatsapp_summary"]
    assert "₹60" in body["whatsapp_summary"]
    assert "₹160" in body["whatsapp_summary"]
