from __future__ import annotations

from fastapi import APIRouter, Query, WebSocket, WebSocketDisconnect

from app.config import ApiError, iso_utc, utc_now
from app.services.ws_manager import ALLOWED_WS_ROLES, build_envelope

router = APIRouter(tags=["websocket"])


@router.websocket("/ws/live")
async def ws_live(
    websocket: WebSocket,
    role: str = Query(...),
    id: str = Query(..., min_length=1),
) -> None:
    if role not in ALLOWED_WS_ROLES:
        await websocket.close(code=1008, reason="Invalid role")
        return

    ws_manager = websocket.app.state.ws_manager
    matching_service = websocket.app.state.matching_service

    await ws_manager.connect(role, id, websocket)
    try:
        while True:
            message = await websocket.receive_json()
            if not isinstance(message, dict):
                continue
            event = message.get("event")
            data = message.get("data") or {}

            if event == "ping":
                await websocket.send_json(
                    build_envelope("pong", {"server_time": iso_utc(utc_now())})
                )
            elif event == "location.tick" and role in ("bus", "cab"):
                trip_id = data.get("trip_id") or id
                if trip_id != id:
                    continue
                lat = data.get("lat")
                lng = data.get("lng")
                speed_kmh = data.get("speed_kmh", 0.0)
                if (
                    isinstance(lat, (int, float))
                    and isinstance(lng, (int, float))
                    and isinstance(speed_kmh, (int, float))
                ):
                    try:
                        await matching_service.process_vehicle_location(
                            trip_id=trip_id,
                            lat=float(lat),
                            lng=float(lng),
                            speed_kmh=float(speed_kmh),
                        )
                    except ApiError as exc:
                        await websocket.send_json(
                            build_envelope(
                                "error",
                                {"error_code": exc.error_code, "message": exc.message},
                            )
                        )
    except WebSocketDisconnect:
        pass
    except Exception:
        pass
    finally:
        await ws_manager.disconnect(role, id, websocket)
