from __future__ import annotations

from fastapi import APIRouter, Request

from app.config import iso_utc, utc_now
from app.models.schemas import HealthResponse

router = APIRouter(tags=["health"])


@router.get("/health", response_model=HealthResponse)
async def get_health(request: Request) -> HealthResponse:
    repo = request.app.state.repo
    active_trips = await repo.list_trips(active_only=True)
    active_riders = await repo.list_riders(active_only=True)
    active_handshakes = await repo.count_active_handshakes()
    return HealthResponse(
        status="ok",
        service="blinkbus-backend",
        timestamp=iso_utc(utc_now()),
        active_trips=len(active_trips),
        active_riders=len(active_riders),
        active_handshakes=active_handshakes,
        ws_connections=request.app.state.ws_manager.connection_count(),
    )
