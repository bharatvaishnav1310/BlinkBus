from __future__ import annotations

from fastapi import APIRouter, Request, status

from app.config import ApiError, iso_utc, make_id, utc_now
from app.models.schemas import (
    TicketCreateRequest,
    TicketResponse,
    TripLocationResponse,
    TripLocationUpdateRequest,
    TripResponse,
    TripStartRequest,
    TripStatusResponse,
    TripStatusUpdateRequest,
    WaitingResponse,
)
from app.repositories.interfaces import TripRecord
from app.services.matching_service import classify_freshness
from app.services.route_service import RouteService

router = APIRouter(tags=["trips"])


def _to_trip_response(
    trip: TripRecord, route_service: RouteService, include_end_reason: bool = False
) -> TripResponse | TripStatusResponse:
    route = route_service.require_route(trip.route_id)
    freshness, last_seen_sec = classify_freshness(trip.last_location_at)
    common = dict(
        trip_id=trip.trip_id,
        vehicle_code=trip.vehicle_code,
        vehicle_type=trip.vehicle_type,
        operator_name=trip.operator_name,
        route_id=route.route_id,
        route_display_name=route.display_name,
        variant_label=route.variant_label,
        is_bypass_route=route.is_bypass_route,
        reverse_route_id=route.reverse_route_id,
        status=trip.status,
        seats_available=trip.seats_available,
        gps_active=trip.gps_active,
        lat=trip.lat,
        lng=trip.lng,
        speed_kmh=trip.speed_kmh,
        current_progress_index=trip.current_progress_index,
        freshness=freshness,
        last_seen_seconds=last_seen_sec,
        last_location_at=iso_utc(trip.last_location_at),
        started_at=iso_utc(trip.started_at),
        ended_at=iso_utc(trip.ended_at) if trip.ended_at else None,
    )
    if include_end_reason:
        return TripStatusResponse(**common, end_reason=trip.end_reason)
    return TripResponse(**common)


@router.post(
    "/trip/start",
    response_model=TripResponse,
    status_code=status.HTTP_201_CREATED,
)
async def start_trip(payload: TripStartRequest, request: Request) -> TripResponse:
    if not payload.gps_active:
        raise ApiError(400, "GPS_REQUIRED", "GPS must be active to start a trip.")

    route_service: RouteService = request.app.state.route_service
    repo = request.app.state.repo
    route = route_service.require_route(payload.route_id)

    now = utc_now()
    origin = route.stops[0]
    trip = TripRecord(
        trip_id=make_id("trip"),
        vehicle_code=payload.vehicle_code.strip(),
        vehicle_type=payload.vehicle_type,
        operator_name=payload.operator_name.strip(),
        route_id=route.route_id,
        status="active",
        seats_available=payload.seats_available,
        gps_active=True,
        lat=origin.lat,
        lng=origin.lng,
        speed_kmh=0.0,
        current_progress_index=0.0,
        last_location_at=now,
        started_at=now,
    )
    await repo.save_trip(trip)
    return _to_trip_response(trip, route_service)  # type: ignore[return-value]


@router.patch("/trip/{trip_id}/status", response_model=TripStatusResponse)
async def update_trip_status(
    trip_id: str, payload: TripStatusUpdateRequest, request: Request
) -> TripStatusResponse:
    route_service: RouteService = request.app.state.route_service
    repo = request.app.state.repo

    trip = await repo.get_trip(trip_id)
    if trip is None:
        raise ApiError(404, "NOT_FOUND", f"Trip '{trip_id}' not found.")

    if trip.status != "active":
        raise ApiError(
            409, "INVALID_STATE_TRANSITION", f"Trip '{trip_id}' is already ended."
        )

    if payload.seats_available is not None:
        trip.seats_available = payload.seats_available

    if payload.flip_return_route:
        current_route = route_service.require_route(trip.route_id)
        if not current_route.reverse_route_id:
            raise ApiError(
                400,
                "NO_REVERSE_ROUTE",
                f"Route '{current_route.route_id}' has no reverse_route_id.",
            )
        reverse_route = route_service.require_route(current_route.reverse_route_id)
        origin = reverse_route.stops[0]
        trip.route_id = reverse_route.route_id
        trip.current_progress_index = 0.0
        trip.lat = origin.lat
        trip.lng = origin.lng
        trip.route_end_alert_sent = False

    if payload.end_early:
        trip.status = "ended"
        trip.end_reason = "ended_early"
        trip.ended_at = utc_now()
    elif payload.end_trip:
        trip.status = "ended"
        trip.end_reason = "completed"
        trip.ended_at = utc_now()

    await repo.save_trip(trip)
    freshness, last_seen_sec = classify_freshness(trip.last_location_at)
    status_payload = {
        "trip_id": trip.trip_id,
        "status": trip.status,
        "seats_available": trip.seats_available,
        "route_id": trip.route_id,
        "freshness": freshness,
        "last_seen_seconds": last_seen_sec,
        "end_reason": trip.end_reason,
    }
    ws_manager = request.app.state.ws_manager
    await ws_manager.broadcast_to_riders("vehicle.status", status_payload)
    await ws_manager.send_to_vehicle(trip.trip_id, "vehicle.status", status_payload)
    await ws_manager.send_to_dashboards("vehicle.status", status_payload)

    if trip.status == "ended":
        await request.app.state.handshake_service.cancel_for_trip(
            trip.trip_id, f"Trip ended ({trip.end_reason})"
        )
    elif payload.flip_return_route:
        await request.app.state.cluster_service.push_clusters_for_trip(trip)

    return _to_trip_response(trip, route_service, include_end_reason=True)  # type: ignore[return-value]


@router.post("/trip/{trip_id}/location", response_model=TripLocationResponse)
async def update_trip_location(
    trip_id: str, payload: TripLocationUpdateRequest, request: Request
) -> TripLocationResponse:
    return await request.app.state.matching_service.process_vehicle_location(
        trip_id=trip_id,
        lat=payload.lat,
        lng=payload.lng,
        speed_kmh=payload.speed_kmh,
    )


@router.get("/trip/{trip_id}/waiting", response_model=WaitingResponse)
async def get_trip_waiting(trip_id: str, request: Request) -> WaitingResponse:
    return await request.app.state.matching_service.get_waiting_ahead(trip_id)


@router.post(
    "/trip/{trip_id}/ticket",
    response_model=TicketResponse,
    status_code=status.HTTP_201_CREATED,
)
async def create_ticket(
    trip_id: str, payload: TicketCreateRequest, request: Request
) -> TicketResponse:
    return await request.app.state.hisab_service.record_ticket(
        trip_id=trip_id,
        fare_inr=payload.fare_inr,
        payment_mode=payload.payment_mode,
        count=payload.count,
    )
