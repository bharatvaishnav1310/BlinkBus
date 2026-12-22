from __future__ import annotations

import asyncio
from typing import Any

from fastapi import WebSocket

from app.config import iso_utc, utc_now

ALLOWED_WS_ROLES = {"rider", "bus", "cab", "dashboard"}


def build_envelope(event: str, data: dict[str, Any]) -> dict[str, Any]:
    return {
        "event": event,
        "timestamp": iso_utc(utc_now()),
        "data": data,
    }


class WebSocketManager:
    """Asyncio-safe connection hub keyed by (role, entity_id)."""

    def __init__(self) -> None:
        self._lock = asyncio.Lock()
        self._connections: dict[tuple[str, str], set[WebSocket]] = {}

    async def connect(self, role: str, entity_id: str, websocket: WebSocket) -> None:
        await websocket.accept()
        async with self._lock:
            self._connections.setdefault((role, entity_id), set()).add(websocket)

    async def disconnect(self, role: str, entity_id: str, websocket: WebSocket) -> None:
        async with self._lock:
            key = (role, entity_id)
            sockets = self._connections.get(key)
            if not sockets:
                return
            sockets.discard(websocket)
            if not sockets:
                self._connections.pop(key, None)

    def connection_count(self) -> int:
        return sum(len(s) for s in self._connections.values())

    async def _send_batch(
        self, targets: list[tuple[tuple[str, str], WebSocket]], payload: dict[str, Any]
    ) -> None:
        stale: list[tuple[tuple[str, str], WebSocket]] = []
        for key, ws in targets:
            try:
                await ws.send_json(payload)
            except Exception:
                stale.append((key, ws))
        if stale:
            async with self._lock:
                for key, ws in stale:
                    sockets = self._connections.get(key)
                    if sockets:
                        sockets.discard(ws)
                        if not sockets:
                            self._connections.pop(key, None)

    async def send_to(
        self, role: str, entity_id: str, event: str, data: dict[str, Any]
    ) -> None:
        async with self._lock:
            sockets = list(self._connections.get((role, entity_id), ()))
            targets = [((role, entity_id), ws) for ws in sockets]
        if targets:
            await self._send_batch(targets, build_envelope(event, data))

    async def send_to_dashboards(self, event: str, data: dict[str, Any]) -> None:
        async with self._lock:
            targets = [
                (key, ws)
                for key, sockets in self._connections.items()
                if key[0] == "dashboard"
                for ws in sockets
            ]
        if targets:
            await self._send_batch(targets, build_envelope(event, data))

    async def send_to_vehicle(
        self, trip_id: str, event: str, data: dict[str, Any]
    ) -> None:
        async with self._lock:
            targets = [
                (key, ws)
                for key, sockets in self._connections.items()
                if key[0] in ("bus", "cab") and key[1] == trip_id
                for ws in sockets
            ]
        if targets:
            await self._send_batch(targets, build_envelope(event, data))

    async def broadcast_to_riders(self, event: str, data: dict[str, Any]) -> None:
        async with self._lock:
            targets = [
                (key, ws)
                for key, sockets in self._connections.items()
                if key[0] == "rider"
                for ws in sockets
            ]
        if targets:
            await self._send_batch(targets, build_envelope(event, data))

    async def reset(self) -> None:
        async with self._lock:
            all_sockets = [
                ws for sockets in self._connections.values() for ws in sockets
            ]
            self._connections.clear()
        for ws in all_sockets:
            try:
                await ws.close(code=1000, reason="demo_reset")
            except Exception:
                pass
