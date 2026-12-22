from __future__ import annotations

from datetime import timedelta
from typing import Literal

from fastapi import APIRouter, Request
from pydantic import BaseModel

from app.config import GEOFENCE_KM, ApiError, iso_utc, make_id, utc_now
from app.models.schemas import DemoResetCleared, DemoResetResponse
from app.repositories.interfaces import RiderRecord
from app.services.matching_service import classify_freshness
from app.services.route_service import RouteService, haversine_km

router = APIRouter(tags=["demo"])


class DemoGpsAgeRequest(BaseModel):
    mode: Literal["delayed", "stale", "live"]


@router.post("/demo/reset", response_model=DemoResetResponse)
async def reset_demo(request: Request) -> DemoResetResponse:
    await request.app.state.handshake_service.cancel_all_tasks()
    cleared = await request.app.state.repo.reset_all()
    await request.app.state.ws_manager.reset()
    return DemoResetResponse(
        status="reset_complete",
        timestamp=iso_utc(utc_now()),
        cleared=DemoResetCleared(**cleared),
    )


@router.post("/demo/spawn-riders")
async def spawn_demo_riders(request: Request) -> dict:
    repo = request.app.state.repo
    route_service: RouteService = request.app.state.route_service

    specs = [
        ("Demo Rider 1", "stop_eklingji", "stop_nathdwara"),
        ("Demo Rider 2", "stop_eklingji", "stop_nathdwara"),
        ("Demo Rider 3", "stop_eklingji", "stop_nathdwara"),
        ("Demo Rider 4", "stop_delwara", "stop_nathdwara"),
    ]
    now = utc_now()
    rider_ids: list[str] = []
    for name, pickup, drop in specs:
        route_service.require_stop(pickup)
        route_service.require_stop(drop)
        rid = make_id("rider")
        rider = RiderRecord(
            rider_session_id=rid,
            display_name=name,
            pickup_stop_id=pickup,
            drop_stop_id=drop,
            active=True,
            got_a_ride=False,
            confirmed_handshake_id=None,
            last_confirmed_at=now,
            created_at=now,
        )
        await repo.save_rider(rider)
        rider_ids.append(rid)

    await request.app.state.cluster_service.push_clusters_to_active_vehicles()
    return {"created_count": len(rider_ids), "rider_session_ids": rider_ids}


@router.post("/demo/gps-age/{trip_id}")
async def set_demo_gps_age(
    trip_id: str, payload: DemoGpsAgeRequest, request: Request
) -> dict:
    repo = request.app.state.repo
    ws_manager = request.app.state.ws_manager

    trip = await repo.get_trip(trip_id)
    if trip is None:
        raise ApiError(404, "NOT_FOUND", f"Trip '{trip_id}' not found.")

    now = utc_now()
    if payload.mode == "delayed":
        trip.last_location_at = now - timedelta(seconds=45)
        action = "pause_gps"
    elif payload.mode == "stale":
        trip.last_location_at = now - timedelta(seconds=150)
        action = "pause_gps"
    else:
        trip.last_location_at = now
        action = "resume_gps"

    await repo.save_trip(trip)
    freshness, last_seen_sec = classify_freshness(trip.last_location_at, now)

    ctrl_payload = {"trip_id": trip.trip_id, "action": action, "mode": payload.mode}
    await ws_manager.send_to_vehicle(trip.trip_id, "demo.control", ctrl_payload)
    await ws_manager.send_to_dashboards("demo.control", ctrl_payload)

    status_payload = {
        "trip_id": trip.trip_id,
        "status": trip.status,
        "seats_available": trip.seats_available,
        "route_id": trip.route_id,
        "freshness": freshness,
        "last_seen_seconds": last_seen_sec,
        "end_reason": trip.end_reason,
    }
    await ws_manager.broadcast_to_riders("vehicle.status", status_payload)
    await ws_manager.send_to_vehicle(trip.trip_id, "vehicle.status", status_payload)
    await ws_manager.send_to_dashboards("vehicle.status", status_payload)

    return {
        "trip_id": trip.trip_id,
        "mode": payload.mode,
        "freshness": freshness,
        "last_seen_seconds": last_seen_sec,
    }


def _find_jump_point(
    polyline: list[list[float]], final_lat: float, final_lng: float
) -> tuple[float, float, int]:
    """Pick a point ~0.4–0.6 km before the final stop (always <= GEOFENCE_KM)."""
    target_km = 0.5
    # 1. Try an existing polyline vertex in [0.4, 0.6] km
    for idx in range(len(polyline) - 1, -1, -1):
        lat, lng = polyline[idx]
        d = haversine_km(lat, lng, final_lat, final_lng)
        if 0.4 <= d <= 0.6:
            return lat, lng, idx

    # 2. Interpolate ~0.5 km back along the segment crossing target_km
    for idx in range(len(polyline) - 2, -1, -1):
        a_lat, a_lng = polyline[idx]
        b_lat, b_lng = polyline[idx + 1]
        da = haversine_km(a_lat, a_lng, final_lat, final_lng)
        db = haversine_km(b_lat, b_lng, final_lat, final_lng)
        if da >= target_km >= db and da > db:
            t = (da - target_km) / (da - db)
            lat = round(a_lat + t * (b_lat - a_lat), 6)
            lng = round(a_lng + t * (b_lng - a_lng), 6)
            if haversine_km(lat, lng, final_lat, final_lng) <= GEOFENCE_KM:
                return lat, lng, idx

    # 3. Fallback: nearest point before end strictly inside GEOFENCE_KM
    fallback_idx = max(0, len(polyline) - 2)
    return polyline[fallback_idx][0], polyline[fallback_idx][1], fallback_idx


@router.post("/demo/jump-end/{trip_id}")
async def jump_trip_near_end(trip_id: str, request: Request) -> dict:
    repo = request.app.state.repo
    route_service: RouteService = request.app.state.route_service
    ws_manager = request.app.state.ws_manager

    trip = await repo.get_trip(trip_id)
    if trip is None:
        raise ApiError(404, "NOT_FOUND", f"Trip '{trip_id}' not found.")
    if trip.status != "active":
        raise ApiError(
            409, "INVALID_STATE_TRANSITION", f"Trip '{trip_id}' is not active."
        )

    route = route_service.require_route(trip.route_id)
    final_stop = route.stops[-1]
    lat, lng, poly_idx = _find_jump_point(
        route.polyline, final_stop.lat, final_stop.lng
    )

    # Force geofence alert to re-fire for this demo jump
    trip.route_end_alert_sent = False
    await repo.save_trip(trip)

    loc = await request.app.state.matching_service.process_vehicle_location(
        trip_id=trip.trip_id, lat=lat, lng=lng, speed_kmh=40.0
    )

    ctrl_payload = {
        "trip_id": trip.trip_id,
        "action": "jump",
        "lat": lat,
        "lng": lng,
        "polyline_index": poly_idx,
    }
    await ws_manager.send_to_vehicle(trip.trip_id, "demo.control", ctrl_payload)
    await ws_manager.send_to_dashboards("demo.control", ctrl_payload)

    return {
        "trip_id": trip.trip_id,
        "lat": lat,
        "lng": lng,
        "polyline_index": poly_idx,
        "distance_to_end_km": loc.distance_to_final_stop_km,
    }
