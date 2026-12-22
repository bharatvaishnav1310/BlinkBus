from __future__ import annotations

from fastapi import APIRouter, Query, Request, status

from app.config import ApiError, iso_utc, make_id, utc_now
from app.models.schemas import (
    RiderSessionCreateRequest,
    RiderSessionResponse,
    RiderSessionUpdateRequest,
    VehicleMatchResponse,
)
from app.repositories.interfaces import RiderRecord
from app.services.route_service import RouteService

router = APIRouter(tags=["rider"])


def _to_rider_response(rider: RiderRecord, route_service: RouteService) -> RiderSessionResponse:
    pickup = route_service.require_stop(rider.pickup_stop_id)
    drop = route_service.require_stop(rider.drop_stop_id)
    return RiderSessionResponse(
        rider_session_id=rider.rider_session_id,
        display_name=rider.display_name,
        pickup_stop_id=pickup.stop_id,
        pickup_stop_name=pickup.name,
        pickup_lat=pickup.lat,
        pickup_lng=pickup.lng,
        drop_stop_id=drop.stop_id,
        drop_stop_name=drop.name,
        active=rider.active,
        got_a_ride=rider.got_a_ride,
        confirmed_handshake_id=rider.confirmed_handshake_id,
        last_confirmed_at=iso_utc(rider.last_confirmed_at),
        created_at=iso_utc(rider.created_at),
    )


@router.post(
    "/rider/session",
    response_model=RiderSessionResponse,
    status_code=status.HTTP_201_CREATED,
)
async def create_rider_session(
    payload: RiderSessionCreateRequest, request: Request
) -> RiderSessionResponse:
    route_service: RouteService = request.app.state.route_service
    repo = request.app.state.repo

    if payload.pickup_stop_id == payload.drop_stop_id:
        raise ApiError(400, "INVALID_STOPS", "pickup_stop_id and drop_stop_id must differ.")
    route_service.require_stop(payload.pickup_stop_id)
    route_service.require_stop(payload.drop_stop_id)

    now = utc_now()
    rider = RiderRecord(
        rider_session_id=make_id("rider"),
        display_name=payload.display_name.strip(),
        pickup_stop_id=payload.pickup_stop_id,
        drop_stop_id=payload.drop_stop_id,
        active=True,
        got_a_ride=False,
        confirmed_handshake_id=None,
        last_confirmed_at=now,
        created_at=now,
    )
    await repo.save_rider(rider)
    await request.app.state.cluster_service.push_clusters_to_active_vehicles()
    return _to_rider_response(rider, route_service)


@router.patch("/rider/session/{rider_session_id}", response_model=RiderSessionResponse)
async def update_rider_session(
    rider_session_id: str, payload: RiderSessionUpdateRequest, request: Request
) -> RiderSessionResponse:
    route_service: RouteService = request.app.state.route_service
    repo = request.app.state.repo

    rider = await repo.get_rider(rider_session_id)
    if rider is None:
        raise ApiError(404, "NOT_FOUND", f"Rider session '{rider_session_id}' not found.")

    new_pickup = payload.pickup_stop_id or rider.pickup_stop_id
    new_drop = payload.drop_stop_id or rider.drop_stop_id
    if new_pickup == new_drop:
        raise ApiError(400, "INVALID_STOPS", "pickup_stop_id and drop_stop_id must differ.")
    route_service.require_stop(new_pickup)
    route_service.require_stop(new_drop)

    rider.pickup_stop_id = new_pickup
    rider.drop_stop_id = new_drop

    now = utc_now()
    if payload.still_at_spot:
        rider.last_confirmed_at = now
        if not rider.got_a_ride:
            rider.active = True

    if payload.got_a_ride is True:
        rider.got_a_ride = True
        rider.active = False
        rider.last_confirmed_at = now
    elif payload.got_a_ride is False:
        rider.got_a_ride = False
        rider.active = True
        rider.last_confirmed_at = now

    await repo.save_rider(rider)
    if payload.got_a_ride is True:
        await request.app.state.handshake_service.cancel_for_rider(
            rider_session_id, "Rider marked got a ride"
        )
    await request.app.state.cluster_service.push_clusters_to_active_vehicles()
    return _to_rider_response(rider, route_service)


@router.get("/vehicles/match", response_model=VehicleMatchResponse)
async def match_vehicles(
    request: Request,
    rider_session_id: str = Query(..., min_length=1),
    include_filtered: bool = Query(False),
) -> VehicleMatchResponse:
    return await request.app.state.matching_service.match_vehicles(
        rider_session_id, include_filtered=include_filtered
    )
