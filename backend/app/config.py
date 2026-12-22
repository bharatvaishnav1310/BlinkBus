from __future__ import annotations

from datetime import datetime, timezone
from pathlib import Path
from uuid import uuid4

LIVE_MAX_SEC: int = 20
DELAYED_MAX_SEC: int = 120
GEOFENCE_KM: float = 0.8
CLUSTER_RADIUS_M: float = 250.0
HANDSHAKE_TTL_SEC: int = 40

DEFAULT_BUS_SPEED_KMH: float = 35.0
DEFAULT_CAB_SPEED_KMH: float = 45.0

BASE_DIR: Path = Path(__file__).resolve().parent.parent
ROUTES_FILE: Path = BASE_DIR / "data" / "routes.json"


class ApiError(Exception):
    """Domain/API exception serialized as {"error_code": ..., "message": ...}."""

    def __init__(self, status_code: int, error_code: str, message: str) -> None:
        super().__init__(message)
        self.status_code = status_code
        self.error_code = error_code
        self.message = message


def utc_now() -> datetime:
    return datetime.now(timezone.utc)


def iso_utc(dt: datetime) -> str:
    return dt.astimezone(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def make_id(prefix: str) -> str:
    return f"{prefix}_{uuid4().hex[:8]}"
