from __future__ import annotations

import asyncio
from typing import Any, Optional

from app.repositories.interfaces import (
    RiderRecord,
    StateRepository,
    TicketRecord,
    TripRecord,
)


class InMemoryRepository(StateRepository):
    """Asyncio-safe in-memory state store for the Blink Bus MVP."""

    def __init__(self) -> None:
        self.lock: asyncio.Lock = asyncio.Lock()
        self.trips: dict[str, TripRecord] = {}
        self.riders: dict[str, RiderRecord] = {}
        self.tickets: dict[str, list[TicketRecord]] = {}
        self.exclusions: set[tuple[str, str]] = set()
        # Ready for Part 3 two-way handshake engine
        self.handshakes: dict[str, dict[str, Any]] = {}

    async def save_trip(self, trip: TripRecord) -> TripRecord:
        async with self.lock:
            self.trips[trip.trip_id] = trip
            return trip

    async def get_trip(self, trip_id: str) -> Optional[TripRecord]:
        async with self.lock:
            return self.trips.get(trip_id)

    async def list_trips(self, active_only: bool = False) -> list[TripRecord]:
        async with self.lock:
            items = list(self.trips.values())
            if active_only:
                return [t for t in items if t.status == "active"]
            return items

    async def save_rider(self, rider: RiderRecord) -> RiderRecord:
        async with self.lock:
            self.riders[rider.rider_session_id] = rider
            return rider

    async def get_rider(self, rider_session_id: str) -> Optional[RiderRecord]:
        async with self.lock:
            return self.riders.get(rider_session_id)

    async def list_riders(self, active_only: bool = False) -> list[RiderRecord]:
        async with self.lock:
            items = list(self.riders.values())
            if active_only:
                return [r for r in items if r.active and not r.got_a_ride]
            return items

    async def add_ticket(self, ticket: TicketRecord) -> TicketRecord:
        async with self.lock:
            self.tickets.setdefault(ticket.trip_id, []).append(ticket)
            return ticket

    async def list_tickets_for_trip(self, trip_id: str) -> list[TicketRecord]:
        async with self.lock:
            return list(self.tickets.get(trip_id, []))

    async def add_exclusion(self, rider_session_id: str, trip_id: str) -> None:
        async with self.lock:
            self.exclusions.add((rider_session_id, trip_id))

    async def is_excluded(self, rider_session_id: str, trip_id: str) -> bool:
        async with self.lock:
            return (rider_session_id, trip_id) in self.exclusions

    async def list_handshakes(self) -> list[dict[str, Any]]:
        async with self.lock:
            return list(self.handshakes.values())

    async def count_active_handshakes(self) -> int:
        async with self.lock:
            return sum(
                1
                for h in self.handshakes.values()
                if h.get("status") in ("pending", "accepted")
            )

    async def reset_all(self) -> dict[str, int]:
        async with self.lock:
            cleared = {
                "riders": len(self.riders),
                "trips": len(self.trips),
                "handshakes": len(self.handshakes),
                "tickets": sum(len(v) for v in self.tickets.values()),
            }
            self.riders.clear()
            self.trips.clear()
            self.tickets.clear()
            self.exclusions.clear()
            self.handshakes.clear()
            return cleared
