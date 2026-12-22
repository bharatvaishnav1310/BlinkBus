from __future__ import annotations

import json
import math
from pathlib import Path
from typing import Optional

from app.config import ROUTES_FILE, ApiError
from app.models.schemas import RouteModel, RoutesResponse, StopModel

EARTH_RADIUS_KM = 6371.0


def haversine_km(lat1: float, lng1: float, lat2: float, lng2: float) -> float:
    rlat1, rlng1 = math.radians(lat1), math.radians(lng1)
    rlat2, rlng2 = math.radians(lat2), math.radians(lng2)
    dlat = rlat2 - rlat1
    dlng = rlng2 - rlng1
    a = (
        math.sin(dlat / 2.0) ** 2
        + math.cos(rlat1) * math.cos(rlat2) * math.sin(dlng / 2.0) ** 2
    )
    return EARTH_RADIUS_KM * 2.0 * math.atan2(math.sqrt(a), math.sqrt(1.0 - a))


def haversine_m(lat1: float, lng1: float, lat2: float, lng2: float) -> float:
    return haversine_km(lat1, lng1, lat2, lng2) * 1000.0


class RouteService:
    """Loads NH 58 routes.json once and provides stop lookup, distance, and GPS projection."""

    def __init__(self, routes_file: Path = ROUTES_FILE) -> None:
        self._routes_file = routes_file
        self.coordinates_note: str = ""
        self.routes: list[RouteModel] = []
        self._routes_by_id: dict[str, RouteModel] = {}
        self._stops_by_id: dict[str, StopModel] = {}
        self._stop_index_map: dict[str, dict[str, int]] = {}
        self._stop_poly_index: dict[str, list[int]] = {}
        self._poly_cum_km: dict[str, list[float]] = {}
        self._loaded: bool = False

    def load(self) -> None:
        raw = json.loads(self._routes_file.read_text(encoding="utf-8"))
        self.coordinates_note = raw["coordinates_note"]
        self.routes = [RouteModel.model_validate(r) for r in raw["routes"]]
        self._routes_by_id.clear()
        self._stops_by_id.clear()
        self._stop_index_map.clear()
        self._stop_poly_index.clear()
        self._poly_cum_km.clear()

        for route in self.routes:
            self._routes_by_id[route.route_id] = route
            self._stop_index_map[route.route_id] = {}
            for stop in route.stops:
                self._stops_by_id.setdefault(stop.stop_id, stop)
                self._stop_index_map[route.route_id][stop.stop_id] = stop.order_index

            cum = [0.0]
            for i in range(1, len(route.polyline)):
                p0, p1 = route.polyline[i - 1], route.polyline[i]
                cum.append(cum[-1] + haversine_km(p0[0], p0[1], p1[0], p1[1]))
            self._poly_cum_km[route.route_id] = cum

            stop_pi: list[int] = []
            search_from = 0
            for stop in route.stops:
                best_idx = search_from
                best_d = float("inf")
                for pi in range(search_from, len(route.polyline)):
                    pt = route.polyline[pi]
                    d = haversine_km(stop.lat, stop.lng, pt[0], pt[1])
                    if d < best_d:
                        best_d = d
                        best_idx = pi
                stop_pi.append(best_idx)
                search_from = best_idx
            self._stop_poly_index[route.route_id] = stop_pi

        self._loaded = True

    def ensure_loaded(self) -> None:
        if not self._loaded:
            self.load()

    def get_routes_response(self) -> RoutesResponse:
        self.ensure_loaded()
        return RoutesResponse(coordinates_note=self.coordinates_note, routes=self.routes)

    def get_route(self, route_id: str) -> Optional[RouteModel]:
        self.ensure_loaded()
        return self._routes_by_id.get(route_id)

    def require_route(self, route_id: str) -> RouteModel:
        route = self.get_route(route_id)
        if route is None:
            raise ApiError(404, "NOT_FOUND", f"Route '{route_id}' not found.")
        return route

    def get_stop(self, stop_id: str) -> Optional[StopModel]:
        self.ensure_loaded()
        return self._stops_by_id.get(stop_id)

    def require_stop(self, stop_id: str) -> StopModel:
        stop = self.get_stop(stop_id)
        if stop is None:
            raise ApiError(400, "INVALID_STOPS", f"Unknown stop_id '{stop_id}'.")
        return stop

    def get_stop_order_index(self, route_id: str, stop_id: str) -> Optional[int]:
        self.ensure_loaded()
        return self._stop_index_map.get(route_id, {}).get(stop_id)

    def _closest_poly_pos(self, route: RouteModel, lat: float, lng: float) -> float:
        """Return fractional polyline index in [0, len(polyline)-1]."""
        poly = route.polyline
        if len(poly) <= 1:
            return 0.0

        cos_lat = max(0.1, math.cos(math.radians(lat)))
        best_dist_sq = float("inf")
        best_pos = 0.0

        for i in range(len(poly) - 1):
            ax, ay = poly[i][1] * cos_lat, poly[i][0]
            bx, by = poly[i + 1][1] * cos_lat, poly[i + 1][0]
            px, py = lng * cos_lat, lat

            dx, dy = bx - ax, by - ay
            seg_len_sq = dx * dx + dy * dy
            if seg_len_sq == 0.0:
                t = 0.0
            else:
                t = max(0.0, min(1.0, ((px - ax) * dx + (py - ay) * dy) / seg_len_sq))

            cx, cy = ax + t * dx, ay + t * dy
            dist_sq = (px - cx) ** 2 + (py - cy) ** 2
            if dist_sq < best_dist_sq:
                best_dist_sq = dist_sq
                best_pos = i + t

        return best_pos

    def _poly_pos_to_stop_progress(self, route_id: str, poly_pos: float) -> float:
        stop_pi = self._stop_poly_index[route_id]
        if len(stop_pi) <= 1 or poly_pos <= stop_pi[0]:
            return 0.0
        if poly_pos >= stop_pi[-1]:
            return float(len(stop_pi) - 1)

        for i in range(len(stop_pi) - 1):
            lo, hi = stop_pi[i], stop_pi[i + 1]
            if lo <= poly_pos <= hi:
                span = max(1, hi - lo)
                return i + (poly_pos - lo) / span

        return float(len(stop_pi) - 1)

    def _distance_at_poly_pos(self, route_id: str, poly_pos: float) -> float:
        cum = self._poly_cum_km[route_id]
        if len(cum) <= 1 or poly_pos <= 0.0:
            return 0.0
        max_idx = len(cum) - 1
        if poly_pos >= max_idx:
            return cum[-1]
        lo = int(math.floor(poly_pos))
        frac = poly_pos - lo
        return cum[lo] + frac * (cum[lo + 1] - cum[lo])

    def project_to_route(self, route_id: str, lat: float, lng: float) -> float:
        route = self.require_route(route_id)
        poly_pos = self._closest_poly_pos(route, lat, lng)
        return round(self._poly_pos_to_stop_progress(route_id, poly_pos), 4)

    def distance_to_stop_ahead_km(
        self, route_id: str, lat: float, lng: float, stop_id: str
    ) -> float:
        route = self.require_route(route_id)
        idx = self.get_stop_order_index(route_id, stop_id)
        if idx is None:
            stop = self.require_stop(stop_id)
            return round(haversine_km(lat, lng, stop.lat, stop.lng), 2)

        poly_pos = self._closest_poly_pos(route, lat, lng)
        stop_pi = float(self._stop_poly_index[route_id][idx])
        veh_km = self._distance_at_poly_pos(route_id, poly_pos)
        stop_km = self._distance_at_poly_pos(route_id, stop_pi)
        return round(max(0.0, stop_km - veh_km), 2)

    def estimate_eta_minutes(
        self, distance_km: float, speed_kmh: float, vehicle_type: str
    ) -> int:
        if distance_km <= 0.0:
            return 0
        fallback = 45.0 if vehicle_type == "cab" else 35.0
        effective_speed = speed_kmh if speed_kmh >= 5.0 else fallback
        return max(1, int(round((distance_km / effective_speed) * 60.0)))

    def distance_to_final_stop_km(self, route_id: str, lat: float, lng: float) -> float:
        route = self.require_route(route_id)
        final_stop = route.stops[-1]
        return round(haversine_km(lat, lng, final_stop.lat, final_stop.lng), 2)
