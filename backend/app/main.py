from __future__ import annotations

from contextlib import asynccontextmanager
from pathlib import Path

from fastapi import FastAPI, HTTPException, Request
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse, JSONResponse

from app.api import demo, handshakes, health, rider, routes, trips, ws
from app.config import ApiError
from app.models.schemas import ErrorResponse
from app.repositories.memory import InMemoryRepository
from app.services.cluster_service import ClusterService
from app.services.handshake_service import HandshakeService
from app.services.hisab_service import HisabService
from app.services.matching_service import MatchingService
from app.services.route_service import RouteService
from app.services.ws_manager import WebSocketManager


def _error_response(status_code: int, error_code: str, message: str) -> JSONResponse:
    return JSONResponse(
        status_code=status_code,
        content=ErrorResponse(error_code=error_code, message=message).model_dump(),
    )


def create_app() -> FastAPI:
    repo = InMemoryRepository()
    route_service = RouteService()
    ws_manager = WebSocketManager()
    cluster_service = ClusterService(repo, route_service, ws_manager)
    matching_service = MatchingService(repo, route_service, cluster_service, ws_manager)
    handshake_service = HandshakeService(repo, route_service, cluster_service, ws_manager)
    hisab_service = HisabService(repo, route_service)

    @asynccontextmanager
    async def lifespan(app: FastAPI):
        route_service.load()
        try:
            yield
        finally:
            await handshake_service.cancel_all_tasks()

    app = FastAPI(title="Blink Bus API", version="1.0.0", lifespan=lifespan)

    app.state.repo = repo
    app.state.route_service = route_service
    app.state.ws_manager = ws_manager
    app.state.cluster_service = cluster_service
    app.state.matching_service = matching_service
    app.state.handshake_service = handshake_service
    app.state.hisab_service = hisab_service

    app.add_middleware(
        CORSMiddleware,
        allow_origins=["*"],
        allow_credentials=True,
        allow_methods=["*"],
        allow_headers=["*"],
    )

    @app.exception_handler(ApiError)
    async def api_error_handler(_: Request, exc: ApiError) -> JSONResponse:
        return _error_response(exc.status_code, exc.error_code, exc.message)

    @app.exception_handler(RequestValidationError)
    async def validation_error_handler(
        _: Request, exc: RequestValidationError
    ) -> JSONResponse:
        first = exc.errors()[0] if exc.errors() else {}
        loc = ".".join(str(x) for x in first.get("loc", []))
        msg = first.get("msg", "Invalid request payload.")
        detail = f"{loc}: {msg}" if loc else msg
        return _error_response(400, "VALIDATION_ERROR", detail)

    @app.exception_handler(HTTPException)
    async def http_error_handler(_: Request, exc: HTTPException) -> JSONResponse:
        code = "NOT_FOUND" if exc.status_code == 404 else f"HTTP_{exc.status_code}"
        return _error_response(exc.status_code, code, str(exc.detail))

    app.include_router(health.router)
    app.include_router(routes.router)
    app.include_router(rider.router)
    app.include_router(trips.router)
    app.include_router(handshakes.router)
    app.include_router(ws.router)
    app.include_router(demo.router)

    dashboard_path = Path(__file__).resolve().parent.parent / "static" / "dashboard.html"

    @app.get("/dashboard", include_in_schema=False)
    async def get_dashboard() -> FileResponse:
        return FileResponse(dashboard_path, media_type="text/html")

    return app


app = create_app()
