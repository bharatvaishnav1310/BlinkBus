#!/usr/bin/env python3
"""Blink Bus — 4-vehicle NH 58 fleet simulator.

Streams smooth polyline-interpolated GPS ticks over WebSocket (/ws/live)
with automatic reconnect and HTTP POST fallback.
"""

from __future__ import annotations

import argparse
import asyncio
import json
import math
import random
import urllib.error
import urllib.request
from dataclasses import dataclass
from datetime import datetime, timezone
from typing import Any

import websockets

INTERESTING_EVENTS = {
    "handshake.requested",
    "handshake.accepted",
    "handshake.rejected",
    "handshake.cancelled",
    "handshake.expired",
    "handshake.completed",
    "clusters.updated",
    "route.end_approaching",
    "demo.control",
}


def utc_iso() -> str:
    return datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def haversine_km(p1: list[float], p2: list[float]) -> float:
    r = 6371.0
    lat1, lon1 = math.radians(p1[0]), math.radians(p1[1])
    lat2, lon2 = math.radians(p2[0]), math.radians(p2[1])
    dlat, dlon = lat2 - lat1, lon2 - lon1
    a = (
        math.sin(dlat / 2.0) ** 2
        + math.cos(lat1) * math.cos(lat2) * math.sin(dlon / 2.0) ** 2
    )
    return r * 2.0 * math.atan2(math.sqrt(a), math.sqrt(1.0 - a))


def build_cum_dist(polyline: list[list[float]]) -> list[float]:
    cum = [0.0]
    for i in range(1, len(polyline)):
        cum.append(cum[-1] + haversine_km(polyline[i - 1], polyline[i]))
    return cum


def interpolate_at_km(
    polyline: list[list[float]], cum_km: list[float], dist_km: float
) -> tuple[float, float]:
    if not polyline:
        return 0.0, 0.0
    total = cum_km[-1]
    if total <= 0.0 or dist_km <= 0.0:
        return polyline[0][0], polyline[0][1]
    if dist_km >= total:
        return polyline[-1][0], polyline[-1][1]
    for i in range(len(cum_km) - 1):
        d0, d1 = cum_km[i], cum_km[i + 1]
        if d0 <= dist_km <= d1:
            span = max(1e-9, d1 - d0)
            t = (dist_km - d0) / span
            lat = polyline[i][0] + t * (polyline[i + 1][0] - polyline[i][0])
            lng = polyline[i][1] + t * (polyline[i + 1][1] - polyline[i][1])
            return round(lat, 6), round(lng, 6)
    return polyline[-1][0], polyline[-1][1]


def http_json(
    method: str, url: str, payload: dict[str, Any] | None = None, timeout: float = 10.0
) -> dict[str, Any]:
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    headers = {"Content-Type": "application/json"} if data is not None else {}
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as exc:
        body = exc.read().decode("utf-8", errors="replace")
        raise RuntimeError(f"{method} {url} -> HTTP {exc.code}: {body}") from exc


def http_to_ws_url(base_url: str, role: str, entity_id: str) -> str:
    clean = base_url.rstrip("/")
    if clean.startswith("https://"):
        ws_base = "wss://" + clean[len("https://") :]
    elif clean.startswith("http://"):
        ws_base = "ws://" + clean[len("http://") :]
    else:
        ws_base = "ws://" + clean
    return f"{ws_base}/ws/live?role={role}&id={entity_id}"


@dataclass
class VehicleSpec:
    label: str
    vehicle_code: str
    vehicle_type: str
    operator_name: str
    route_id: str
    seats_available: bool
    base_speed_kmh: float
    start_fraction: float


def format_event_log(label: str, code: str, msg: dict[str, Any]) -> str:
    event = msg.get("event", "unknown")
    data = msg.get("data") or {}
    if event == "clusters.updated":
        total = data.get("total_waiting_ahead", 0)
        if "clusters" in data:
            summary = ", ".join(
                f"{c.get('stop_name')}({c.get('waiting_count')})"
                for c in data.get("clusters", [])
            )
            return f"[{label} {code}] clusters.updated -> ahead={total} [{summary}]"
        return f"[{label} {code}] clusters.updated -> ahead={total}"
    if event == "route.end_approaching":
        return (
            f"[{label} {code}] route.end_approaching -> "
            f"dist={data.get('distance_to_final_stop_km')}km "
            f"reverse={data.get('reverse_route_id')}"
        )
    if event.startswith("handshake."):
        return (
            f"[{label} {code}] {event} -> hs={data.get('handshake_id')} "
            f"rider={data.get('rider_display_name')} status={data.get('status')} "
            f"rem={data.get('remaining_seconds')}s"
            + (f" reason={data.get('reason')}" if data.get("reason") else "")
        )
    return f"[{label} {code}] {event} -> {data}"


async def spawn_demo_riders(base_url: str) -> None:
    riders = [
        ("Aarav", "stop_eklingji", "stop_nathdwara"),
        ("Priya", "stop_eklingji", "stop_nathdwara"),
        ("Rohan", "stop_eklingji", "stop_nathdwara"),
        ("Meera", "stop_delwara", "stop_nathdwara"),
    ]
    for name, pickup, drop in riders:
        res = await asyncio.to_thread(
            http_json,
            "POST",
            f"{base_url}/rider/session",
            {"display_name": name, "pickup_stop_id": pickup, "drop_stop_id": drop},
        )
        print(
            f"[RIDER] Spawned {name} ({res['rider_session_id']}): {pickup} -> {drop}"
        )


async def run_vehicle(
    base_url: str,
    spec: VehicleSpec,
    trip_id: str,
    route: dict[str, Any],
    speed_mult: float,
    tick_seconds: float,
) -> None:
    polyline = route["polyline"]
    cum_km = build_cum_dist(polyline)
    total_km = cum_km[-1]
    dist_km = total_km * spec.start_fraction
    pause_ticks = 0
    paused = False

    ws_url = http_to_ws_url(base_url, spec.vehicle_type, trip_id)

    def jump_to(lat: float | None, lng: float | None, polyline_index: int | None) -> int:
        nonlocal dist_km, pause_ticks
        if (
            isinstance(polyline_index, int)
            and 0 <= polyline_index < len(cum_km)
        ):
            idx = polyline_index
        elif isinstance(lat, (int, float)) and isinstance(lng, (int, float)):
            target = [float(lat), float(lng)]
            idx = min(
                range(len(polyline)),
                key=lambda i: haversine_km(polyline[i], target),
            )
        else:
            idx = max(0, len(polyline) - 2)
        dist_km = cum_km[idx]
        pause_ticks = 0
        return idx

    async def send_http_fallback(lat: float, lng: float, spd: float) -> None:
        try:
            await asyncio.to_thread(
                http_json,
                "POST",
                f"{base_url}/trip/{trip_id}/location",
                {"lat": lat, "lng": lng, "speed_kmh": round(spd, 1)},
            )
        except Exception as exc:
            print(f"[{spec.label} {spec.vehicle_code}] HTTP fallback failed: {exc}")

    def advance() -> tuple[float, float, float]:
        nonlocal dist_km, pause_ticks
        if pause_ticks > 0:
            pause_ticks -= 1
            if pause_ticks == 0:
                dist_km = 0.0
            lat, lng = interpolate_at_km(polyline, cum_km, dist_km)
            return lat, lng, 0.0

        jitter = random.uniform(-4.0, 4.0)
        kmh = max(18.0, (spec.base_speed_kmh + jitter))
        step_km = (kmh * speed_mult) * (tick_seconds / 3600.0)
        dist_km += step_km
        if dist_km >= total_km:
            dist_km = total_km
            pause_ticks = 2
            print(
                f"[{spec.label} {spec.vehicle_code}] Reached end of {spec.route_id}; looping after brief pause."
            )
        lat, lng = interpolate_at_km(polyline, cum_km, dist_km)
        return lat, lng, round(kmh, 1)

    while True:
        try:
            async with websockets.connect(ws_url, ping_interval=20) as ws:
                print(f"[{spec.label} {spec.vehicle_code}] WS connected ({trip_id})")

                async def listener() -> None:
                    nonlocal paused
                    async for raw in ws:
                        try:
                            msg = json.loads(raw)
                        except json.JSONDecodeError:
                            continue
                        event = msg.get("event")
                        if event == "demo.control":
                            ctrl = msg.get("data") or {}
                            action = ctrl.get("action")
                            if action == "pause_gps":
                                paused = True
                                print(
                                    f"[{spec.label} {spec.vehicle_code}] demo.control -> GPS PAUSED"
                                )
                            elif action == "resume_gps":
                                paused = False
                                print(
                                    f"[{spec.label} {spec.vehicle_code}] demo.control -> GPS RESUMED"
                                )
                            elif action == "jump":
                                idx = jump_to(
                                    ctrl.get("lat"),
                                    ctrl.get("lng"),
                                    ctrl.get("polyline_index"),
                                )
                                print(
                                    f"[{spec.label} {spec.vehicle_code}] demo.control -> JUMPED to poly_idx={idx} ({dist_km:.2f} km)"
                                )
                            continue
                        if event in INTERESTING_EVENTS:
                            print(format_event_log(spec.label, spec.vehicle_code, msg))

                async def sender() -> None:
                    while True:
                        if not paused:
                            lat, lng, spd = advance()
                            envelope = {
                                "event": "location.tick",
                                "timestamp": utc_iso(),
                                "data": {
                                    "trip_id": trip_id,
                                    "lat": lat,
                                    "lng": lng,
                                    "speed_kmh": spd,
                                },
                            }
                            await ws.send(json.dumps(envelope))
                        await asyncio.sleep(tick_seconds)

                listen_task = asyncio.create_task(listener())
                send_task = asyncio.create_task(sender())
                done, pending = await asyncio.wait(
                    {listen_task, send_task}, return_when=asyncio.FIRST_COMPLETED
                )
                for task in pending:
                    task.cancel()
                await asyncio.gather(*pending, return_exceptions=True)
                for task in done:
                    exc = task.exception()
                    if exc:
                        raise exc
        except asyncio.CancelledError:
            raise
        except Exception as exc:
            print(
                f"[{spec.label} {spec.vehicle_code}] WS disconnected ({exc}); reconnecting..."
            )
            if not paused:
                lat, lng, spd = advance()
                await send_http_fallback(lat, lng, spd)
            await asyncio.sleep(tick_seconds)


async def main_async(args: argparse.Namespace) -> None:
    base_url = args.base_url.rstrip("/")
    print(f"Fetching routes from {base_url}/routes ...")
    routes_resp = await asyncio.to_thread(http_json, "GET", f"{base_url}/routes")
    routes_by_id = {r["route_id"]: r for r in routes_resp["routes"]}

    bus_d_route = "nh58_udr_ntd_bypass" if args.bus_d_bypass else "nh58_udr_ekl_short"
    specs = [
        VehicleSpec(
            label="Bus A",
            vehicle_code="RJ-27-PA-1042",
            vehicle_type="bus",
            operator_name="Mewar Express",
            route_id="nh58_udr_ntd_town",
            seats_available=True,
            base_speed_kmh=46.0,
            start_fraction=0.05,
        ),
        VehicleSpec(
            label="Bus B",
            vehicle_code="RJ-27-PB-2218",
            vehicle_type="bus",
            operator_name="Shreenath Travels",
            route_id="nh58_ntd_udr_town",
            seats_available=True,
            base_speed_kmh=44.0,
            start_fraction=0.10,
        ),
        VehicleSpec(
            label="Cab C",
            vehicle_code="RJ-27-TA-4409",
            vehicle_type="cab",
            operator_name="Aravali Shared Cab",
            route_id="nh58_udr_ntd_town",
            seats_available=False,
            base_speed_kmh=54.0,
            start_fraction=0.12,
        ),
        VehicleSpec(
            label="Bus D",
            vehicle_code="RJ-27-PC-3391",
            vehicle_type="bus",
            operator_name="Eklingji Shuttle",
            route_id=bus_d_route,
            seats_available=True,
            base_speed_kmh=48.0,
            start_fraction=0.08,
        ),
    ]

    if args.spawn_riders:
        await spawn_demo_riders(base_url)

    tasks: list[asyncio.Task[None]] = []
    for spec in specs:
        res = await asyncio.to_thread(
            http_json,
            "POST",
            f"{base_url}/trip/start",
            {
                "vehicle_code": spec.vehicle_code,
                "vehicle_type": spec.vehicle_type,
                "operator_name": spec.operator_name,
                "route_id": spec.route_id,
                "seats_available": spec.seats_available,
                "gps_active": True,
            },
        )
        trip_id = res["trip_id"]
        print(
            f"[{spec.label}] Started {spec.vehicle_code} ({trip_id}) "
            f"route={spec.route_id} seats={spec.seats_available}"
        )
        tasks.append(
            asyncio.create_task(
                run_vehicle(
                    base_url=base_url,
                    spec=spec,
                    trip_id=trip_id,
                    route=routes_by_id[spec.route_id],
                    speed_mult=args.speed,
                    tick_seconds=args.tick_seconds,
                )
            )
        )

    print(
        f"\nFleet simulator running (speed={args.speed}x, tick={args.tick_seconds}s). Press Ctrl+C to stop."
    )
    try:
        await asyncio.gather(*tasks)
    except asyncio.CancelledError:
        pass
    finally:
        for task in tasks:
            task.cancel()
        await asyncio.gather(*tasks, return_exceptions=True)


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Blink Bus NH 58 4-vehicle simulator")
    parser.add_argument(
        "--base-url", default="http://127.0.0.1:8000", help="Backend HTTP base URL"
    )
    parser.add_argument(
        "--speed", type=float, default=1.0, help="Speed multiplier (default: 1.0)"
    )
    parser.add_argument(
        "--tick-seconds",
        type=float,
        default=2.0,
        help="Seconds between GPS ticks (default: 2.0)",
    )
    parser.add_argument(
        "--bus-d-bypass",
        action="store_true",
        help="Run Bus D on nh58_udr_ntd_bypass instead of nh58_udr_ekl_short",
    )
    parser.add_argument(
        "--spawn-riders",
        action="store_true",
        help="Spawn 3 riders at Eklingji and 1 at Delwara heading to Nathdwara",
    )
    return parser.parse_args()


def main() -> None:
    args = parse_args()
    try:
        asyncio.run(main_async(args))
    except KeyboardInterrupt:
        print("\nSimulator stopped cleanly.")


if __name__ == "__main__":
    main()
