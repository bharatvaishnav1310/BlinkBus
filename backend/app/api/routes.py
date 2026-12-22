from __future__ import annotations

from fastapi import APIRouter, Request

from app.models.schemas import RoutesResponse

router = APIRouter(tags=["routes"])


@router.get("/routes", response_model=RoutesResponse)
async def get_routes(request: Request) -> RoutesResponse:
    return request.app.state.route_service.get_routes_response()
