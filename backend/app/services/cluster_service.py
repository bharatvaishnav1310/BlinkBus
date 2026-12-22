from __future__ import annotations

from typing import Any, Optional

from app.config import CLUSTER_RADIUS_M, ApiError
from app.models.schemas import WaitingClusterItem, WaitingRiderItem
from app.repositories.interfaces import StateRepository, TripRecord
from app.services.route_service import RouteService, haversine_m
from app.services.ws_manager import WebSocketManager


class ClusterService:
    """Aggregates waiting riders strictly ahead within CLUSTER_RADIUS_M (250 m)."""

    def __init__(
        self,
        repo: StateRepository,
        route_service: RouteService,
        ws_manager: WebSocketManager,
    ) -> None:
        self.repo = repo
        self.route_service = route_service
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

    async def _rider_has_locked_handshake(self, rider_session_id: str) -> bool:
        for hs in await self.repo.list_handshakes():
            if (
                hs.get("rider_session_id") == rider_session_id
                and hs.get("status") in ("accepted", "boarded")
            ):
                return True
        return False

    async def get_eligible_riders_ahead(self, trip: TripRecord) -> list[WaitingRiderItem]:
        route = self.route_service.require_route(trip.route_id)
        active_riders = await self.repo.list_riders(active_only=True)
        items: list[WaitingRiderItem] = []

        for rider in active_riders:
            if await self.repo.is_excluded(rider.rider_session_id, trip.trip_id):
                continue
            if await self._rider_has_locked_handshake(rider.rider_session_id):
                # Still surface the rider only for the specific trip holding their accepted lock
                hs_id, hs_status = await self._find_active_handshake(
                    rider.rider_session_id, trip.trip_id
                )
                if hs_status != "accepted":
                    continue
            else:
                hs_id, hs_status = await self._find_active_handshake(
                    rider.rider_session_id, trip.trip_id
                )

            pickup_idx = self.route_service.get_stop_order_index(
                route.route_id, rider.pickup_stop_id
            )
            drop_idx = self.route_service.get_stop_order_index(
                route.route_id, rider.drop_stop_id
            )
            if pickup_idx is None or drop_idx is None:
                continue
            if pickup_idx >= drop_idx:
                continue
            # Strictly ahead of vehicle
            if pickup_idx <= trip.current_progress_index:
                continue

            pickup_stop = self.route_service.require_stop(rider.pickup_stop_id)
            drop_stop = self.route_service.require_stop(rider.drop_stop_id)
            dist_km = self.route_service.distance_to_stop_ahead_km(
                route.route_id, trip.lat, trip.lng, rider.pickup_stop_id
            )

            items.append(
                WaitingRiderItem(
                    rider_session_id=rider.rider_session_id,
                    display_name=rider.display_name,
                    pickup_stop_id=pickup_stop.stop_id,
                    pickup_stop_name=pickup_stop.name,
                    pickup_order_index=pickup_idx,
                    drop_stop_id=drop_stop.stop_id,
                    drop_stop_name=drop_stop.name,
                    distance_ahead_km=dist_km,
                    pickup_lat=pickup_stop.lat,
                    pickup_lng=pickup_stop.lng,
                    active_handshake_id=hs_id,
                    active_handshake_status=hs_status,  # type: ignore[arg-type]
                )
            )

        items.sort(key=lambda r: (r.pickup_order_index, r.distance_ahead_km, r.display_name))
        return items

    async def build_clusters_for_riders(
        self, riders: list[WaitingRiderItem]
    ) -> list[WaitingClusterItem]:
        """Greedy clustering within CLUSTER_RADIUS_M (250 m), keeping API_CONTRACT fields exact."""
        groups: list[list[WaitingRiderItem]] = []
        for rider in riders:
            placed = False
            for group in groups:
                anchor = group[0]
                dist_m = haversine_m(
                    anchor.pickup_lat,
                    anchor.pickup_lng,
                    rider.pickup_lat,
                    rider.pickup_lng,
                )
                if dist_m <= CLUSTER_RADIUS_M:
                    group.append(rider)
                    placed = True
                    break
            if not placed:
                groups.append([rider])

        clusters: list[WaitingClusterItem] = []
        for idx, group in enumerate(groups):
            anchor = group[0]
            avg_lat = round(sum(r.pickup_lat for r in group) / len(group), 6)
            avg_lng = round(sum(r.pickup_lng for r in group) / len(group), 6)
            min_dist = round(min(r.distance_ahead_km for r in group), 2)
            # Prefer a rider with an active handshake as representative
            rep = next((r for r in group if r.active_handshake_id), anchor)
            clusters.append(
                WaitingClusterItem(
                    cluster_id=f"cluster_{anchor.pickup_stop_id}_{idx}",
                    stop_id=anchor.pickup_stop_id,
                    stop_name=anchor.pickup_stop_name,
                    lat=avg_lat,
                    lng=avg_lng,
                    waiting_count=len(group),
                    distance_ahead_km=min_dist,
                    radius_m=int(CLUSTER_RADIUS_M),
                    representative_rider_session_id=rep.rider_session_id,
                    active_handshake_id=rep.active_handshake_id,
                    active_handshake_status=rep.active_handshake_status,
                )
            )
        return clusters

    async def get_clusters_for_trip(self, trip_id: str) -> list[WaitingClusterItem]:
        trip = await self.repo.get_trip(trip_id)
        if trip is None:
            raise ApiError(404, "NOT_FOUND", f"Trip '{trip_id}' not found.")
        riders = await self.get_eligible_riders_ahead(trip)
        return await self.build_clusters_for_riders(riders)

    async def push_clusters_for_trip(self, trip: TripRecord) -> None:
        riders = await self.get_eligible_riders_ahead(trip)
        if trip.vehicle_type == "cab":
            clusters = await self.build_clusters_for_riders(riders)
            payload: dict[str, Any] = {
                "trip_id": trip.trip_id,
                "total_waiting_ahead": len(riders),
                "clusters": [c.model_dump() for c in clusters],
            }
        else:
            payload = {
                "trip_id": trip.trip_id,
                "total_waiting_ahead": len(riders),
                "riders": [r.model_dump() for r in riders],
            }
        await self.ws_manager.send_to_vehicle(trip.trip_id, "clusters.updated", payload)
        await self.ws_manager.send_to_dashboards("clusters.updated", payload)

    async def push_clusters_to_active_vehicles(self) -> None:
        active_trips = await self.repo.list_trips(active_only=True)
        for trip in active_trips:
            await self.push_clusters_for_trip(trip)
