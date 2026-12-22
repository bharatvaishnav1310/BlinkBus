from __future__ import annotations

import asyncio
import math
from datetime import datetime, timedelta
from typing import Any, Optional

from app.config import HANDSHAKE_TTL_SEC, ApiError, iso_utc, make_id, utc_now
from app.models.schemas import (
    ActorRole,
    HandshakeInitiator,
    HandshakeOutcome,
)
from app.repositories.interfaces import StateRepository
from app.services.cluster_service import ClusterService
from app.services.matching_service import classify_freshness
from app.services.route_service import RouteService
from app.services.ws_manager import WebSocketManager


class HandshakeService:
    """Unified two-way pickup handshake state machine with atomic lock & 40s TTL."""

    def __init__(
        self,
        repo: StateRepository,
        route_service: RouteService,
        cluster_service: ClusterService,
        ws_manager: WebSocketManager,
    ) -> None:
        self.repo = repo
        self.route_service = route_service
        self.cluster_service = cluster_service
        self.ws_manager = ws_manager
        self._lock = asyncio.Lock()
        self._expiry_tasks: dict[str, asyncio.Task[None]] = {}

    def _remaining_seconds(self, hs: dict[str, Any], now: Optional[datetime] = None) -> int:
        if hs["status"] != "pending":
            return 0
        ref = now or utc_now()
        exp = datetime.fromisoformat(hs["expires_at"].replace("Z", "+00:00"))
        delta = (exp - ref).total_seconds()
        return max(0, int(math.ceil(delta)))

    def _serialize(
        self,
        hs: dict[str, Any],
        now: Optional[datetime] = None,
        extra: Optional[dict[str, Any]] = None,
    ) -> dict[str, Any]:
        out = dict(hs)
        out["remaining_seconds"] = self._remaining_seconds(hs, now)
        if extra:
            out.update(extra)
        return out

    def _cancel_timer(self, handshake_id: str) -> None:
        task = self._expiry_tasks.pop(handshake_id, None)
        if task and not task.done() and task is not asyncio.current_task():
            task.cancel()

    def _schedule_expiry(self, handshake_id: str) -> None:
        self._cancel_timer(handshake_id)
        self._expiry_tasks[handshake_id] = asyncio.create_task(
            self._expire_after_ttl(handshake_id)
        )

    async def _expire_after_ttl(self, handshake_id: str) -> None:
        try:
            await asyncio.sleep(HANDSHAKE_TTL_SEC)
        except asyncio.CancelledError:
            return

        payload: Optional[dict[str, Any]] = None
        async with self._lock:
            self._expiry_tasks.pop(handshake_id, None)
            async with self.repo.lock:
                hs = self.repo.handshakes.get(handshake_id)
                if hs is None or hs["status"] != "pending":
                    return
                now = utc_now()
                hs["status"] = "expired"
                hs["updated_at"] = iso_utc(now)
                payload = self._serialize(hs, now)

        if payload:
            await self.ws_manager.send_to(
                "rider", payload["rider_session_id"], "handshake.expired", payload
            )
            await self.ws_manager.send_to_vehicle(
                payload["trip_id"], "handshake.expired", payload
            )
            await self.ws_manager.send_to_dashboards("handshake.expired", payload)
            await self.cluster_service.push_clusters_to_active_vehicles()

    async def create_handshake(
        self,
        rider_session_id: str,
        trip_id: str,
        initiated_by: HandshakeInitiator,
    ) -> dict[str, Any]:
        payload: dict[str, Any]
        async with self._lock:
            rider = await self.repo.get_rider(rider_session_id)
            if rider is None:
                raise ApiError(
                    404, "NOT_FOUND", f"Rider session '{rider_session_id}' not found."
                )
            trip = await self.repo.get_trip(trip_id)
            if trip is None:
                raise ApiError(404, "NOT_FOUND", f"Trip '{trip_id}' not found.")
            if trip.status != "active":
                raise ApiError(
                    409, "TRIP_NOT_MATCHABLE", f"Trip '{trip_id}' is not active."
                )
            if rider.got_a_ride or not rider.active:
                raise ApiError(
                    409, "RIDER_ALREADY_MATCHED", "Rider is no longer waiting for a ride."
                )
            if await self.repo.is_excluded(rider_session_id, trip_id):
                raise ApiError(
                    409,
                    "TRIP_NOT_MATCHABLE",
                    "This trip was previously rejected for this rider session.",
                )

            freshness, _ = classify_freshness(trip.last_location_at)
            if freshness == "stale":
                raise ApiError(
                    409, "TRIP_NOT_MATCHABLE", "Vehicle GPS is stale and not matchable."
                )
            if not trip.seats_available:
                raise ApiError(
                    409, "TRIP_NOT_MATCHABLE", "Vehicle has no seats available."
                )

            async with self.repo.lock:
                for existing in self.repo.handshakes.values():
                    if existing["rider_session_id"] == rider_session_id:
                        if existing["status"] == "accepted":
                            raise ApiError(
                                409,
                                "RIDER_ALREADY_MATCHED",
                                "Rider already has an accepted handshake.",
                            )
                        if (
                            existing["trip_id"] == trip_id
                            and existing["status"] == "pending"
                        ):
                            raise ApiError(
                                409,
                                "INVALID_STATE_TRANSITION",
                                "A pending handshake already exists for this rider and trip.",
                            )

                pickup = self.route_service.require_stop(rider.pickup_stop_id)
                drop = self.route_service.require_stop(rider.drop_stop_id)
                now = utc_now()
                expires = now + timedelta(seconds=HANDSHAKE_TTL_SEC)
                hs_id = make_id("hs")
                hs: dict[str, Any] = {
                    "handshake_id": hs_id,
                    "rider_session_id": rider.rider_session_id,
                    "rider_display_name": rider.display_name,
                    "trip_id": trip.trip_id,
                    "vehicle_code": trip.vehicle_code,
                    "vehicle_type": trip.vehicle_type,
                    "operator_name": trip.operator_name,
                    "route_id": trip.route_id,
                    "pickup_stop_id": pickup.stop_id,
                    "pickup_stop_name": pickup.name,
                    "drop_stop_id": drop.stop_id,
                    "drop_stop_name": drop.name,
                    "initiated_by": initiated_by,
                    "status": "pending",
                    "outcome": None,
                    "created_at": iso_utc(now),
                    "expires_at": iso_utc(expires),
                    "updated_at": iso_utc(now),
                }
                self.repo.handshakes[hs_id] = hs
                payload = self._serialize(hs, now)
                self._schedule_expiry(hs_id)

        # Notify receiving side (and dashboard)
        if initiated_by == "rider":
            await self.ws_manager.send_to_vehicle(trip_id, "handshake.requested", payload)
        else:
            await self.ws_manager.send_to(
                "rider", rider_session_id, "handshake.requested", payload
            )
        await self.ws_manager.send_to_dashboards("handshake.requested", payload)
        await self.cluster_service.push_clusters_to_active_vehicles()
        return payload

    async def respond_handshake(
        self, handshake_id: str, actor_role: ActorRole, decision: str
    ) -> dict[str, Any]:
        cancelled_payloads: list[dict[str, Any]] = []
        result_payload: dict[str, Any]

        async with self._lock:
            now = utc_now()
            async with self.repo.lock:
                hs = self.repo.handshakes.get(handshake_id)
                if hs is None:
                    raise ApiError(
                        404, "NOT_FOUND", f"Handshake '{handshake_id}' not found."
                    )

                if hs["status"] != "pending":
                    if hs["status"] == "expired":
                        raise ApiError(
                            409, "HANDSHAKE_EXPIRED", "Handshake has already expired."
                        )
                    raise ApiError(
                        409,
                        "INVALID_STATE_TRANSITION",
                        f"Cannot respond to handshake in state '{hs['status']}'.",
                    )

                exp = datetime.fromisoformat(hs["expires_at"].replace("Z", "+00:00"))
                if now >= exp:
                    self._cancel_timer(handshake_id)
                    hs["status"] = "expired"
                    hs["updated_at"] = iso_utc(now)
                    expired_payload = self._serialize(hs, now)
                else:
                    expired_payload = None

                if expired_payload is None:
                    expected_role = (
                        hs["vehicle_type"]
                        if hs["initiated_by"] == "rider"
                        else "rider"
                    )
                    if actor_role != expected_role:
                        raise ApiError(
                            403,
                            "INVALID_ACTOR_ROLE",
                            f"Only '{expected_role}' may respond to this handshake.",
                        )

                    self._cancel_timer(handshake_id)
                    rider_id = hs["rider_session_id"]

                    if decision == "accept":
                        for other in self.repo.handshakes.values():
                            if (
                                other["handshake_id"] != handshake_id
                                and other["rider_session_id"] == rider_id
                                and other["status"] == "accepted"
                            ):
                                raise ApiError(
                                    409,
                                    "RIDER_ALREADY_MATCHED",
                                    "Rider already has an accepted handshake.",
                                )

                        hs["status"] = "accepted"
                        hs["updated_at"] = iso_utc(now)
                        rider = self.repo.riders.get(rider_id)  # type: ignore[attr-defined]
                        if rider is not None:
                            rider.confirmed_handshake_id = handshake_id

                        cancelled_ids: list[str] = []
                        for other in self.repo.handshakes.values():
                            if (
                                other["handshake_id"] != handshake_id
                                and other["rider_session_id"] == rider_id
                                and other["status"] == "pending"
                            ):
                                self._cancel_timer(other["handshake_id"])
                                other["status"] = "cancelled"
                                other["updated_at"] = iso_utc(now)
                                cancelled_ids.append(other["handshake_id"])
                                cancelled_payloads.append(
                                    self._serialize(
                                        other,
                                        now,
                                        extra={"reason": "Rider confirmed another vehicle"},
                                    )
                                )

                        result_payload = self._serialize(
                            hs,
                            now,
                            extra={"cancelled_handshake_ids": cancelled_ids},
                        )
                    else:
                        hs["status"] = "rejected"
                        hs["updated_at"] = iso_utc(now)
                        self.repo.exclusions.add((rider_id, hs["trip_id"]))  # type: ignore[attr-defined]
                        result_payload = self._serialize(
                            hs, now, extra={"cancelled_handshake_ids": []}
                        )

        if expired_payload is not None:
            await self.ws_manager.send_to(
                "rider",
                expired_payload["rider_session_id"],
                "handshake.expired",
                expired_payload,
            )
            await self.ws_manager.send_to_vehicle(
                expired_payload["trip_id"], "handshake.expired", expired_payload
            )
            await self.ws_manager.send_to_dashboards("handshake.expired", expired_payload)
            raise ApiError(409, "HANDSHAKE_EXPIRED", "Handshake TTL (40s) elapsed.")

        event_name = (
            "handshake.accepted"
            if result_payload["status"] == "accepted"
            else "handshake.rejected"
        )
        await self.ws_manager.send_to(
            "rider", result_payload["rider_session_id"], event_name, result_payload
        )
        await self.ws_manager.send_to_vehicle(
            result_payload["trip_id"], event_name, result_payload
        )
        await self.ws_manager.send_to_dashboards(event_name, result_payload)

        for cp in cancelled_payloads:
            await self.ws_manager.send_to_vehicle(
                cp["trip_id"], "handshake.cancelled", cp
            )
            await self.ws_manager.send_to(
                "rider", cp["rider_session_id"], "handshake.cancelled", cp
            )
            await self.ws_manager.send_to_dashboards("handshake.cancelled", cp)

        await self.cluster_service.push_clusters_to_active_vehicles()
        return result_payload

    async def complete_handshake(
        self, handshake_id: str, outcome: HandshakeOutcome
    ) -> dict[str, Any]:
        payload: dict[str, Any]
        async with self._lock:
            now = utc_now()
            async with self.repo.lock:
                hs = self.repo.handshakes.get(handshake_id)
                if hs is None:
                    raise ApiError(
                        404, "NOT_FOUND", f"Handshake '{handshake_id}' not found."
                    )
                if hs["status"] != "accepted":
                    raise ApiError(
                        409,
                        "INVALID_STATE_TRANSITION",
                        f"Only accepted handshakes can be completed (got '{hs['status']}').",
                    )

                self._cancel_timer(handshake_id)
                hs["status"] = outcome
                hs["outcome"] = outcome
                hs["updated_at"] = iso_utc(now)

                rider = self.repo.riders.get(hs["rider_session_id"])  # type: ignore[attr-defined]
                if rider is not None:
                    if outcome == "boarded":
                        rider.got_a_ride = True
                        rider.active = False
                        rider.last_confirmed_at = now
                    else:
                        rider.confirmed_handshake_id = None

                payload = self._serialize(hs, now)

        await self.ws_manager.send_to(
            "rider", payload["rider_session_id"], "handshake.completed", payload
        )
        await self.ws_manager.send_to_vehicle(
            payload["trip_id"], "handshake.completed", payload
        )
        await self.ws_manager.send_to_dashboards("handshake.completed", payload)
        await self.cluster_service.push_clusters_to_active_vehicles()
        return payload

    async def cancel_for_rider(self, rider_session_id: str, reason: str) -> list[str]:
        cancelled_payloads: list[dict[str, Any]] = []
        async with self._lock:
            now = utc_now()
            async with self.repo.lock:
                for hs in self.repo.handshakes.values():
                    if hs["rider_session_id"] == rider_session_id and hs["status"] in (
                        "pending",
                        "accepted",
                    ):
                        self._cancel_timer(hs["handshake_id"])
                        hs["status"] = "cancelled"
                        hs["updated_at"] = iso_utc(now)
                        cancelled_payloads.append(
                            self._serialize(hs, now, extra={"reason": reason})
                        )

        for cp in cancelled_payloads:
            await self.ws_manager.send_to_vehicle(
                cp["trip_id"], "handshake.cancelled", cp
            )
            await self.ws_manager.send_to(
                "rider", cp["rider_session_id"], "handshake.cancelled", cp
            )
            await self.ws_manager.send_to_dashboards("handshake.cancelled", cp)
        return [cp["handshake_id"] for cp in cancelled_payloads]

    async def cancel_for_trip(self, trip_id: str, reason: str) -> list[str]:
        cancelled_payloads: list[dict[str, Any]] = []
        async with self._lock:
            now = utc_now()
            async with self.repo.lock:
                for hs in self.repo.handshakes.values():
                    if hs["trip_id"] == trip_id and hs["status"] in (
                        "pending",
                        "accepted",
                    ):
                        self._cancel_timer(hs["handshake_id"])
                        hs["status"] = "cancelled"
                        hs["updated_at"] = iso_utc(now)
                        cancelled_payloads.append(
                            self._serialize(hs, now, extra={"reason": reason})
                        )

        for cp in cancelled_payloads:
            await self.ws_manager.send_to(
                "rider", cp["rider_session_id"], "handshake.cancelled", cp
            )
            await self.ws_manager.send_to_vehicle(
                cp["trip_id"], "handshake.cancelled", cp
            )
            await self.ws_manager.send_to_dashboards("handshake.cancelled", cp)
        return [cp["handshake_id"] for cp in cancelled_payloads]

    async def cancel_all_tasks(self) -> None:
        async with self._lock:
            tasks = list(self._expiry_tasks.values())
            self._expiry_tasks.clear()
        for task in tasks:
            if not task.done():
                task.cancel()
        if tasks:
            await asyncio.gather(*tasks, return_exceptions=True)
