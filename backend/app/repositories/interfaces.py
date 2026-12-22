from __future__ import annotations

import asyncio
from abc import ABC, abstractmethod
from dataclasses import dataclass
from datetime import datetime
from typing import Any, Optional

from app.models.schemas import EndReason, PaymentMode, TripStatus, VehicleType


@dataclass
class TripRecord:
    trip_id: str
    vehicle_code: str
    vehicle_type: VehicleType
    operator_name: str
    route_id: str
    status: TripStatus
    seats_available: bool
    gps_active: bool
    lat: float
    lng: float
    speed_kmh: float
    current_progress_index: float
    last_location_at: datetime
    started_at: datetime
    ended_at: Optional[datetime] = None
    end_reason: Optional[EndReason] = None
    route_end_alert_sent: bool = False


@dataclass
class RiderRecord:
    rider_session_id: str
    display_name: str
    pickup_stop_id: str
    drop_stop_id: str
    active: bool
    got_a_ride: bool
    confirmed_handshake_id: Optional[str]
    last_confirmed_at: datetime
    created_at: datetime


@dataclass
class TicketRecord:
    ticket_id: str
    trip_id: str
    fare_inr: int
    payment_mode: PaymentMode
    count: int
    entry_total_inr: int
    created_at: datetime


class StateRepository(ABC):
    """Async repository abstraction (in-memory MVP; swappable to Redis/PostgreSQL)."""

    lock: asyncio.Lock

    @abstractmethod
    async def save_trip(self, trip: TripRecord) -> TripRecord: ...

    @abstractmethod
    async def get_trip(self, trip_id: str) -> Optional[TripRecord]: ...

    @abstractmethod
    async def list_trips(self, active_only: bool = False) -> list[TripRecord]: ...

    @abstractmethod
    async def save_rider(self, rider: RiderRecord) -> RiderRecord: ...

    @abstractmethod
    async def get_rider(self, rider_session_id: str) -> Optional[RiderRecord]: ...

    @abstractmethod
    async def list_riders(self, active_only: bool = False) -> list[RiderRecord]: ...

    @abstractmethod
    async def add_ticket(self, ticket: TicketRecord) -> TicketRecord: ...

    @abstractmethod
    async def list_tickets_for_trip(self, trip_id: str) -> list[TicketRecord]: ...

    @abstractmethod
    async def add_exclusion(self, rider_session_id: str, trip_id: str) -> None: ...

    @abstractmethod
    async def is_excluded(self, rider_session_id: str, trip_id: str) -> bool: ...

    @abstractmethod
    async def list_handshakes(self) -> list[dict[str, Any]]: ...

    @abstractmethod
    async def count_active_handshakes(self) -> int: ...

    @abstractmethod
    async def reset_all(self) -> dict[str, int]: ...
