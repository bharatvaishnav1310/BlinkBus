from __future__ import annotations

import math
from datetime import datetime
from typing import Optional

from app.config import (
    DELAYED_MAX_SEC,
    GEOFENCE_KM,
    LIVE_MAX_SEC,
    ApiError,
    iso_utc,
    utc_now,
)
from app.models.schemas import (
    FilteredOutSummary,
    FilteredVehicle,
    FreshnessState,
    MatchedVehicle,
    TripLocationResponse,
    VehicleMatchResponse,
    WaitingResponse,
)
from app.repositories.interfaces import StateRepository, TripRecord
from app.services.cluster_service import ClusterService
from app.services.route_service import RouteService
from app.services.ws_manager import WebSocketManager


def classify_freshness(
    last_location_at: datetime, now: Optional[datetime] = None
) -> tuple[FreshnessState, int]:
    """Strict non-overlapping thresholds: live [0..20s], delayed (20..120s], stale (>120s)."""
    ref = now or utc_now()
    age_sec = max(0.0, (ref - last_location_at).total_seconds())
    if age_sec <= LIVE_MAX_SEC:
        return "live", int(age_sec)
    if age_sec <= DELAYED_MAX_SEC:
        return "delayed", max(LIVE_MAX_SEC + 1, int(math.ceil(age_sec)))
    return "stale", max(DELAYED_MAX_SEC + 1, int(math.ceil(age_sec)))


class MatchingService:
    def __init__(
        self,
        repo: StateRepository,
        route_service: RouteService,
        cluster_service: Optional[ClusterService] = None,
        ws_manager: Optional[WebSocketManager] = None,
    ) -> None:
        self.repo = repo
        self.route_service = route_service
        self.cluster_service = cluster_service
        self.ws_manager = ws_manager

    async def _find_active_handshake(
        self, rider_session_id: str, trip_id: str
    ) -> tuple[Optional[str], Optional[str]]:
        for hs in await self.repo.list_handshakes():
            if (
                hs.get("rider_session_id") == rider_session_id
                and hs.get("trip_id") == trip_id
                and hs.get("status") in ("pending", "accepted")
            ):
                return hs.get("handshake_id"), hs.get("status")
        return None, None

    async def process_vehicle_location(
        self, trip_id: str, lat: float, lng: float, speed_kmh: float
    ) -> TripLocationResponse:
        """Shared GPS update path for REST POST /trip/{trip_id}/location and WS location.tick."""
        trip = await self.repo.get_trip(trip_id)
        if trip is None:
            raise ApiError(404, "NOT_FOUND", f"Trip '{trip_id}' not found.")
        if trip.status != "active":
            raise ApiError(
                409, "INVALID_STATE_TRANSITION", f"Trip '{trip_id}' is already ended."
            )

        now = utc_now()
        trip.lat = lat
        trip.lng = lng
        trip.speed_kmh = speed_kmh
        trip.last_location_at = now
        trip.current_progress_index = self.route_service.project_to_route(
            trip.route_id, lat, lng
        )
        route = self.route_service.require_route(trip.route_id)
        dist_final_km = self.route_service.distance_to_final_stop_km(
            trip.route_id, lat, lng
        )
        approaching_end = dist_final_km <= GEOFENCE_KM
        should_emit_geofence = approaching_end and not trip.route_end_alert_sent
        if should_emit_geofence:
            trip.route_end_alert_sent = True

        await self.repo.save_trip(trip)
        freshness, last_seen_sec = classify_freshness(trip.last_location_at, now)

        if self.ws_manager is not None:
            moved_payload = {
                "trip_id": trip.trip_id,
                "vehicle_code": trip.vehicle_code,
                "vehicle_type": trip.vehicle_type,
                "route_id": trip.route_id,
                "lat": trip.lat,
                "lng": trip.lng,
                "speed_kmh": trip.speed_kmh,
                "current_progress_index": trip.current_progress_index,
                "freshness": freshness,
                "last_seen_seconds": last_seen_sec,
            }
            await self.ws_manager.broadcast_to_riders("vehicle.moved", moved_payload)
            await self.ws_manager.send_to_vehicle(
                trip.trip_id, "vehicle.moved", moved_payload
            )
            await self.ws_manager.send_to_dashboards("vehicle.moved", moved_payload)

            if should_emit_geofence:
                geo_payload = {
                    "trip_id": trip.trip_id,
                    "current_route_id": route.route_id,
                    "reverse_route_id": route.reverse_route_id,
                    "distance_to_final_stop_km": dist_final_km,
                }
                await self.ws_manager.send_to_vehicle(
                    trip.trip_id, "route.end_approaching", geo_payload
                )
                await self.ws_manager.send_to_dashboards(
                    "route.end_approaching", geo_payload
                )

        if self.cluster_service is not None:
            await self.cluster_service.push_clusters_for_trip(trip)

        return TripLocationResponse(
            trip_id=trip.trip_id,
            lat=trip.lat,
            lng=trip.lng,
            speed_kmh=trip.speed_kmh,
            current_progress_index=trip.current_progress_index,
            freshness=freshness,
            last_seen_seconds=last_seen_sec,
            distance_to_final_stop_km=dist_final_km,
            route_end_approaching=approaching_end,
            timestamp=iso_utc(now),
        )

    async def match_vehicles(
        self,
        rider_session_id: str,
        now: Optional[datetime] = None,
        include_filtered: bool = False,
    ) -> VehicleMatchResponse:
        rider = await self.repo.get_rider(rider_session_id)
        if rider is None:
            raise ApiError(404, "NOT_FOUND", f"Rider session '{rider_session_id}' not found.")

        ref = now or utc_now()
        active_trips: list[TripRecord] = await self.repo.list_trips(active_only=True)

        matched: list[MatchedVehicle] = []
        filtered_items: list[FilteredVehicle] = []
        counts = {
            "wrong_direction": 0,
            "seats_full": 0,
            "route_mismatch": 0,
            "already_passed": 0,
            "stale_gps": 0,
            "rejected": 0,
        }

        def record_filtered(
            trip: TripRecord,
            freshness_state: FreshnessState,
            variant_label: str,
            filter_code: str,
            filter_reason: str,
        ) -> None:
            counts[filter_code] += 1
            if include_filtered:
                filtered_items.append(
                    FilteredVehicle(
                        trip_id=trip.trip_id,
                        vehicle_code=trip.vehicle_code,
                        vehicle_type=trip.vehicle_type,
                        route_id=trip.route_id,
                        variant_label=variant_label,
                        lat=trip.lat,
                        lng=trip.lng,
                        freshness=freshness_state,
                        filter_code=filter_code,
                        filter_reason=filter_reason,
                    )
                )

        for trip in active_trips:
            freshness, last_seen_sec = classify_freshness(trip.last_location_at, ref)
            route = self.route_service.get_route(trip.route_id)
            variant_label = route.variant_label if route else trip.route_id

            # Rule 5c: session-scoped reject-to-hide exclusion
            if await self.repo.is_excluded(rider.rider_session_id, trip.trip_id):
                record_filtered(trip, freshness, variant_label, "rejected", "Rejected by rider")
                continue

            # Rule 5b: GPS freshness must not be stale
            if freshness == "stale":
                record_filtered(trip, freshness, variant_label, "stale_gps", "Stale GPS (>120s)")
                continue

            # Rule 5a: seats must be available
            if not trip.seats_available:
                record_filtered(trip, freshness, variant_label, "seats_full", "Seats full")
                continue

            # Rule 1 & 2: active declared route containing both pickup & drop stop_ids
            if route is None:
                record_filtered(
                    trip, freshness, variant_label, "route_mismatch", "Route mismatch / ends early"
                )
                continue
            pickup_idx = self.route_service.get_stop_order_index(
                route.route_id, rider.pickup_stop_id
            )
            drop_idx = self.route_service.get_stop_order_index(
                route.route_id, rider.drop_stop_id
            )
            if pickup_idx is None or drop_idx is None:
                reason = "Bypass route" if route.is_bypass_route else "Route mismatch / ends early"
                record_filtered(trip, freshness, variant_label, "route_mismatch", reason)
                continue

            # Rule 3: travel direction index(pickup) < index(drop)
            if pickup_idx >= drop_idx:
                record_filtered(
                    trip, freshness, variant_label, "wrong_direction", "Opposite direction"
                )
                continue

            # Rule 4: vehicle strictly ahead of pickup stop
            if trip.current_progress_index >= pickup_idx:
                record_filtered(
                    trip, freshness, variant_label, "already_passed", "Already passed pickup"
                )
                continue

            dist_km = self.route_service.distance_to_stop_ahead_km(
                route.route_id, trip.lat, trip.lng, rider.pickup_stop_id
            )
            eta_min = self.route_service.estimate_eta_minutes(
                dist_km, trip.speed_kmh, trip.vehicle_type
            )
            hs_id, hs_status = await self._find_active_handshake(
                rider.rider_session_id, trip.trip_id
            )

            matched.append(
                MatchedVehicle(
                    trip_id=trip.trip_id,
                    vehicle_code=trip.vehicle_code,
                    vehicle_type=trip.vehicle_type,
                    operator_name=trip.operator_name,
                    route_id=route.route_id,
                    route_display_name=route.display_name,
                    variant_label=route.variant_label,
                    is_bypass_route=route.is_bypass_route,
                    seats_available=trip.seats_available,
                    lat=trip.lat,
                    lng=trip.lng,
                    speed_kmh=trip.speed_kmh,
                    current_progress_index=trip.current_progress_index,
                    distance_to_pickup_km=dist_km,
                    eta_minutes=eta_min,
                    freshness=freshness,
                    last_seen_seconds=last_seen_sec,
                    last_location_at=iso_utc(trip.last_location_at),
                    active_handshake_id=hs_id,
                    active_handshake_status=hs_status,  # type: ignore[arg-type]
                )
            )

        matched.sort(key=lambda v: (v.eta_minutes, v.distance_to_pickup_km, v.trip_id))

        return VehicleMatchResponse(
            rider_session_id=rider.rider_session_id,
            pickup_stop_id=rider.pickup_stop_id,
            drop_stop_id=rider.drop_stop_id,
            evaluated_at=iso_utc(ref),
            matched_vehicles=matched,
            filtered_out_summary=FilteredOutSummary(
                total_active_trips=len(active_trips),
                matched=len(matched),
                **counts,
            ),
            filtered_out_vehicles=filtered_items,
        )

    async def get_waiting_ahead(self, trip_id: str) -> WaitingResponse:
        trip = await self.repo.get_trip(trip_id)
        if trip is None:
            raise ApiError(404, "NOT_FOUND", f"Trip '{trip_id}' not found.")

        assert self.cluster_service is not None
        waiting_items = await self.cluster_service.get_eligible_riders_ahead(trip)

        if trip.vehicle_type == "cab":
            clusters = await self.cluster_service.build_clusters_for_riders(waiting_items)
            return WaitingResponse(
                trip_id=trip.trip_id,
                vehicle_type=trip.vehicle_type,
                route_id=trip.route_id,
                total_waiting_ahead=len(waiting_items),
                riders=[],
                clusters=clusters,
            )

        return WaitingResponse(
            trip_id=trip.trip_id,
            vehicle_type=trip.vehicle_type,
            route_id=trip.route_id,
            total_waiting_ahead=len(waiting_items),
            riders=waiting_items,
            clusters=[],
        )
