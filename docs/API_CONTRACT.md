# Blink Bus — Frozen API Contract (Source of Truth)

> **Version:** `1.0.0-frozen` (Part 1)  
> **Rule:** Backend (FastAPI `0.168.3` / Uvicorn `0.48.0`) and Android (`com.blinkbus.app`) **must** conform strictly to these schemas, status codes, and event envelopes. Do not drift field names or types without updating this document first.

---

## 1. Conventions

- **Base URL (Local/LAN):** `http://<host>:8000` (configurable inside Android Server URL Settings Dialog; Android emulator default: `http://10.0.2.2:8000`).
- **Content-Type:** `application/json; charset=utf-8`.
- **Timestamps:** ISO-8601 UTC strings ending in `Z`, e.g., `"2026-12-21T16:56:51Z"`.
- **IDs:** Stable human-readable prefixes generated server-side: `rider_<shortid>`, `trip_<shortid>`, `hs_<shortid>`, `tkt_<shortid>`.
- **Freshness Enum:** `"live" | "delayed" | "stale"` (`0–20s`, `>20–120s`, `>120s`).
- **Vehicle Type Enum:** `"bus" | "cab"`.
- **Role Enum:** `"rider" | "bus" | "cab"`.
- **Handshake Initiator Enum:** `"rider" | "vehicle"`.
- **Handshake Status Enum:** `"pending" | "accepted" | "rejected" | "expired" | "cancelled" | "boarded" | "no_show"`.

### Standard Error Shape (All `4xx` / `5xx`)

```json
{
  "error_code": "GPS_REQUIRED",
  "message": "GPS must be active to start a trip."
}
```

Common `error_code` values:
| HTTP Status | `error_code` | Meaning |
| --- | --- | --- |
| `400` | `VALIDATION_ERROR` | Missing/invalid request field or enum value |
| `400` | `GPS_REQUIRED` | `POST /trip/start` called with `gps_active: false` |
| `400` | `INVALID_STOPS` | Unknown `stop_id` or `pickup_stop_id == drop_stop_id` |
| `400` | `NO_REVERSE_ROUTE` | `flip_return_route: true` called on a route where `reverse_route_id` is `null` |
| `403` | `INVALID_ACTOR_ROLE` | Wrong role attempting to respond to or complete a handshake |
| `404` | `NOT_FOUND` | Unknown `rider_session_id`, `trip_id`, `route_id`, or `handshake_id` |
| `409` | `HANDSHAKE_EXPIRED` | Attempted to accept/reject after the 40s TTL elapsed |
| `409` | `INVALID_STATE_TRANSITION` | Illegal handshake or trip status transition |
| `409` | `RIDER_ALREADY_MATCHED` | Rider already has an `accepted` handshake |
| `409` | `TRIP_NOT_MATCHABLE` | Trip ended, seats full, stale GPS, or excluded for this rider |

### Standardized Handshake Object (Embedded in REST & WS)

Every REST response and WebSocket event returning a handshake **must** include `expires_at` and server-computed `remaining_seconds` so Android countdown timers remain synchronized without clock-drift bugs.

```json
{
  "handshake_id": "hs_9f2c1a",
  "rider_session_id": "rider_4a8b12",
  "rider_display_name": "Aarav",
  "trip_id": "trip_7d3e91",
  "vehicle_code": "RJ-27-PA-1102",
  "vehicle_type": "bus",
  "operator_name": "Mewar Express",
  "route_id": "nh58_udr_ntd_town",
  "pickup_stop_id": "stop_sukher",
  "pickup_stop_name": "Sukher",
  "drop_stop_id": "stop_nathdwara",
  "drop_stop_name": "Nathdwara",
  "initiated_by": "rider",
  "status": "pending",
  "outcome": null,
  "created_at": "2026-12-21T16:56:11Z",
  "expires_at": "2026-12-21T16:56:51Z",
  "remaining_seconds": 36,
  "updated_at": "2026-12-21T16:56:15Z"
}
```

*(Note: For terminal states `accepted`, `rejected`, `expired`, `cancelled`, `boarded`, `no_show`, `remaining_seconds` is `0`.)*

---

## 2. REST Endpoints

### 2.1 `GET /health`
Liveness check and active entity counts for debugging.

- **Response `200 OK`:**
```json
{
  "status": "ok",
  "service": "blinkbus-backend",
  "timestamp": "2026-12-21T16:56:51Z",
  "active_trips": 4,
  "active_riders": 3,
  "active_handshakes": 1,
  "ws_connections": 5
}
```

---

### 2.2 `GET /routes`
Returns the seeded NH 58 corridor routes, ordered stops, and smooth polylines from `backend/data/routes.json`.

- **Response `200 OK`:**
```json
{
  "coordinates_note": "Approximate seed waypoints for hackathon MVP; replaceable with exact OSRM road-following polylines.",
  "routes": [
    {
      "route_id": "nh58_udr_ntd_town",
      "display_name": "Udaipur → Nathdwara (Via Town Center)",
      "display_name_hi": "उदयपुर → नाथद्वारा (शहर होकर)",
      "variant_label": "Via Town Center",
      "is_bypass_route": false,
      "reverse_route_id": "nh58_ntd_udr_town",
      "approx_distance_km": 48.0,
      "stops": [
        {
          "stop_id": "stop_udr_city",
          "name": "Udaipur City",
          "name_hi": "उदयपुर सिटी",
          "lat": 24.5854,
          "lng": 73.7125,
          "order_index": 0,
          "is_bypass": false
        }
      ],
      "polyline": [
        [24.5854, 73.7125],
        [24.590264, 73.713892]
      ]
    }
  ]
}
```

---

### 2.3 `POST /rider/session`
Creates an active rider waiting session.

- **Request:**
```json
{
  "display_name": "Aarav",
  "pickup_stop_id": "stop_sukher",
  "drop_stop_id": "stop_nathdwara"
}
```
- **Response `201 Created`:**
```json
{
  "rider_session_id": "rider_4a8b12",
  "display_name": "Aarav",
  "pickup_stop_id": "stop_sukher",
  "pickup_stop_name": "Sukher",
  "pickup_lat": 24.6401,
  "pickup_lng": 73.7182,
  "drop_stop_id": "stop_nathdwara",
  "drop_stop_name": "Nathdwara",
  "active": true,
  "got_a_ride": false,
  "confirmed_handshake_id": null,
  "last_confirmed_at": "2026-12-21T16:56:51Z",
  "created_at": "2026-12-21T16:56:51Z"
}
```
- **Errors:** `400 VALIDATION_ERROR`, `400 INVALID_STOPS`

---

### 2.4 `PATCH /rider/session/{rider_session_id}`
Updates rider pickup/drop stops, confirms rider is still waiting at the spot (`still_at_spot: true`), or marks `got_a_ride: true` (which cancels any pending handshakes and removes the rider from waiting lists/clusters). All fields are optional.

- **Request:**
```json
{
  "pickup_stop_id": "stop_eklingji",
  "drop_stop_id": "stop_nathdwara",
  "still_at_spot": true,
  "got_a_ride": false
}
```
- **Response `200 OK`:** Same schema as `POST /rider/session` with updated fields and `last_confirmed_at`.
- **Errors:** `404 NOT_FOUND`, `400 INVALID_STOPS`

---

### 2.5 `GET /vehicles/match?rider_session_id={id}`
Runs the 5-check Hybrid Route + Position Matching algorithm and returns eligible approaching vehicles plus a transparent breakdown of filtered-out active trips for demo clarity.

- **Query Param:** `rider_session_id` (required string)
- **Response `200 OK`:**
```json
{
  "rider_session_id": "rider_4a8b12",
  "pickup_stop_id": "stop_sukher",
  "drop_stop_id": "stop_nathdwara",
  "evaluated_at": "2026-12-21T16:56:51Z",
  "matched_vehicles": [
    {
      "trip_id": "trip_7d3e91",
      "vehicle_code": "RJ-27-PA-1102",
      "vehicle_type": "bus",
      "operator_name": "Mewar Express",
      "route_id": "nh58_udr_ntd_town",
      "route_display_name": "Udaipur → Nathdwara (Via Town Center)",
      "variant_label": "Via Town Center",
      "is_bypass_route": false,
      "seats_available": true,
      "lat": 24.6021,
      "lng": 73.7155,
      "speed_kmh": 42.0,
      "current_progress_index": 0.31,
      "distance_to_pickup_km": 4.2,
      "eta_minutes": 6,
      "freshness": "live",
      "last_seen_seconds": 4,
      "last_location_at": "2026-12-21T16:56:47Z",
      "active_handshake_id": null,
      "active_handshake_status": null
    }
  ],
  "filtered_out_summary": {
    "total_active_trips": 4,
    "matched": 1,
    "wrong_direction": 1,
    "seats_full": 0,
    "route_mismatch": 1,
    "already_passed": 1,
    "stale_gps": 0,
    "rejected": 0
  }
}
```
- **Errors:** `404 NOT_FOUND`

---

### 2.6 `POST /trip/start`
Starts a Bus or Cab trip on a declared `route_id`. **Hard invariant:** rejects trips if `gps_active` is `false`.

- **Request:**
```json
{
  "vehicle_code": "RJ-27-PA-1102",
  "vehicle_type": "bus",
  "operator_name": "Mewar Express",
  "route_id": "nh58_udr_ntd_town",
  "seats_available": true,
  "gps_active": true
}
```
- **Response `201 Created`:**
```json
{
  "trip_id": "trip_7d3e91",
  "vehicle_code": "RJ-27-PA-1102",
  "vehicle_type": "bus",
  "operator_name": "Mewar Express",
  "route_id": "nh58_udr_ntd_town",
  "route_display_name": "Udaipur → Nathdwara (Via Town Center)",
  "variant_label": "Via Town Center",
  "is_bypass_route": false,
  "reverse_route_id": "nh58_ntd_udr_town",
  "status": "active",
  "seats_available": true,
  "gps_active": true,
  "lat": 24.5854,
  "lng": 73.7125,
  "speed_kmh": 0.0,
  "current_progress_index": 0.0,
  "freshness": "live",
  "last_seen_seconds": 0,
  "last_location_at": "2026-12-21T16:56:51Z",
  "started_at": "2026-12-21T16:56:51Z",
  "ended_at": null
}
```
- **Errors:** `400 GPS_REQUIRED` (when `gps_active` is `false`), `404 NOT_FOUND` (unknown `route_id`), `400 VALIDATION_ERROR`

---

### 2.7 `PATCH /trip/{trip_id}/status`
Updates seat availability, flips the trip onto `reverse_route_id`, or ends the trip early / normally. All fields optional.

- **Request:**
```json
{
  "seats_available": false,
  "flip_return_route": false,
  "end_early": false,
  "end_trip": false
}
```
- **Response `200 OK`:** Same trip object schema as `POST /trip/start`, plus:
```json
{
  "end_reason": null
}
```
  - When `flip_return_route: true`: `route_id` switches to previous `reverse_route_id`, `current_progress_index` resets to `0.0`, and `lat`/`lng` snap to the new route's stop 0 until the next GPS ping.
  - When `end_early: true`: `status` becomes `"ended"`, `end_reason` becomes `"ended_early"`, pending handshakes are `cancelled`.
  - When `end_trip: true`: `status` becomes `"ended"`, `end_reason` becomes `"completed"`, pending handshakes are `cancelled`.
- **Errors:** `404 NOT_FOUND`, `400 NO_REVERSE_ROUTE`, `409 INVALID_STATE_TRANSITION`

---

### 2.8 `POST /trip/{trip_id}/location`
Ingests a GPS location ping for an active trip, recomputes `current_progress_index`, sets freshness to `live`, checks the `0.8 km` end-of-route geofence, and broadcasts `vehicle.moved` (plus `route.end_approaching` and `clusters.updated` when applicable).

- **Request:**
```json
{
  "lat": 24.6142,
  "lng": 73.7198,
  "speed_kmh": 44.5
}
```
- **Response `200 OK`:**
```json
{
  "trip_id": "trip_7d3e91",
  "lat": 24.6142,
  "lng": 73.7198,
  "speed_kmh": 44.5,
  "current_progress_index": 0.52,
  "freshness": "live",
  "last_seen_seconds": 0,
  "distance_to_final_stop_km": 38.4,
  "route_end_approaching": false,
  "timestamp": "2026-12-21T16:56:51Z"
}
```
- **Errors:** `404 NOT_FOUND`, `409 INVALID_STATE_TRANSITION` (trip already ended), `400 VALIDATION_ERROR`

---

### 2.9 `GET /trip/{trip_id}/waiting`
Returns waiting riders **strictly ahead** of the vehicle on its declared route, excluding riders with `(rider_session_id, trip_id)` rejections or `got_a_ride: true`. Never exposes rival vehicles' data.

- **Response `200 OK` (Bus Conductor — `vehicle_type: "bus"`):**
```json
{
  "trip_id": "trip_7d3e91",
  "vehicle_type": "bus",
  "route_id": "nh58_udr_ntd_town",
  "total_waiting_ahead": 2,
  "riders": [
    {
      "rider_session_id": "rider_4a8b12",
      "display_name": "Aarav",
      "pickup_stop_id": "stop_sukher",
      "pickup_stop_name": "Sukher",
      "pickup_order_index": 1,
      "drop_stop_id": "stop_nathdwara",
      "drop_stop_name": "Nathdwara",
      "distance_ahead_km": 3.1,
      "pickup_lat": 24.6401,
      "pickup_lng": 73.7182,
      "active_handshake_id": null,
      "active_handshake_status": null
    }
  ],
  "clusters": []
}
```
- **Response `200 OK` (Cab Driver — `vehicle_type: "cab"`):**
```json
{
  "trip_id": "trip_3c8f02",
  "vehicle_type": "cab",
  "route_id": "nh58_udr_ntd_town",
  "total_waiting_ahead": 3,
  "riders": [],
  "clusters": [
    {
      "cluster_id": "cluster_stop_sukher_0",
      "stop_id": "stop_sukher",
      "stop_name": "Sukher",
      "lat": 24.6401,
      "lng": 73.7182,
      "waiting_count": 2,
      "distance_ahead_km": 3.1,
      "radius_m": 250,
      "representative_rider_session_id": "rider_4a8b12",
      "active_handshake_id": null,
      "active_handshake_status": null
    },
    {
      "cluster_id": "cluster_stop_eklingji_1",
      "stop_id": "stop_eklingji",
      "stop_name": "Eklingji (Kailashpuri)",
      "lat": 24.7459,
      "lng": 73.7223,
      "waiting_count": 1,
      "distance_ahead_km": 15.2,
      "radius_m": 250,
      "representative_rider_session_id": "rider_9b11c0",
      "active_handshake_id": null,
      "active_handshake_status": null
    }
  ]
}
```
- **Errors:** `404 NOT_FOUND`

---

### 2.10 `POST /trip/{trip_id}/ticket`
Records a quick ticket sale into the trip's *hisab* ledger and returns updated totals plus a ready-to-share WhatsApp summary string.

- **Request:**
```json
{
  "fare_inr": 60,
  "payment_mode": "upi",
  "count": 2
}
```
- **Response `201 Created`:**
```json
{
  "ticket_id": "tkt_5e1a9d",
  "trip_id": "trip_7d3e91",
  "fare_inr": 60,
  "payment_mode": "upi",
  "count": 2,
  "entry_total_inr": 120,
  "totals": {
    "passengers_count": 14,
    "cash_total_inr": 480,
    "upi_total_inr": 360,
    "grand_total_inr": 840
  },
  "whatsapp_summary": "Blink Bus Hisab | RJ-27-PA-1102 | Udaipur → Nathdwara (Via Town Center) | Pax: 14 | Cash: ₹480 | UPI: ₹360 | Total: ₹840"
}
```
- **Errors:** `404 NOT_FOUND`, `400 VALIDATION_ERROR` (`fare_inr <= 0`, `count < 1`, invalid `payment_mode`)

---

### 2.11 `POST /handshake/create`
Creates a unified two-way pickup handshake with a `40s` auto-expiry TTL. Emits `handshake.requested` to both rider and vehicle sockets.

- **Request:**
```json
{
  "rider_session_id": "rider_4a8b12",
  "trip_id": "trip_7d3e91",
  "initiated_by": "rider"
}
```
- **Response `201 Created`:** Standardized Handshake Object (`status: "pending"`, `remaining_seconds: 40`).
- **Errors:** `404 NOT_FOUND`, `409 TRIP_NOT_MATCHABLE`, `409 RIDER_ALREADY_MATCHED`

---

### 2.12 `POST /handshake/{handshake_id}/respond`
Accepts or rejects a `pending` handshake.
- `decision: "accept"` acquires atomic `asyncio.Lock`, confirms the match, and auto-cancels all other `pending` handshakes for the same rider.
- `decision: "reject"` records `(rider_session_id, trip_id)` in the session-scoped exclusion set.

- **Request:**
```json
{
  "actor_role": "bus",
  "decision": "accept"
}
```
- **Response `200 OK`:** Standardized Handshake Object (`status: "accepted"` or `"rejected"`, `remaining_seconds: 0`), plus `cancelled_handshake_ids`:
```json
{
  "handshake_id": "hs_9f2c1a",
  "rider_session_id": "rider_4a8b12",
  "rider_display_name": "Aarav",
  "trip_id": "trip_7d3e91",
  "vehicle_code": "RJ-27-PA-1102",
  "vehicle_type": "bus",
  "operator_name": "Mewar Express",
  "route_id": "nh58_udr_ntd_town",
  "pickup_stop_id": "stop_sukher",
  "pickup_stop_name": "Sukher",
  "drop_stop_id": "stop_nathdwara",
  "drop_stop_name": "Nathdwara",
  "initiated_by": "rider",
  "status": "accepted",
  "outcome": null,
  "created_at": "2026-12-21T16:56:11Z",
  "expires_at": "2026-12-21T16:56:51Z",
  "remaining_seconds": 0,
  "updated_at": "2026-12-21T16:56:19Z",
  "cancelled_handshake_ids": ["hs_2b7d44"]
}
```
- **Errors:** `403 INVALID_ACTOR_ROLE`, `404 NOT_FOUND`, `409 HANDSHAKE_EXPIRED`, `409 INVALID_STATE_TRANSITION`, `409 RIDER_ALREADY_MATCHED`

---

### 2.13 `POST /handshake/{handshake_id}/complete`
Finalizes an `accepted` handshake as `"boarded"` or `"no_show"`.

- **Request:**
```json
{
  "outcome": "boarded"
}
```
- **Response `200 OK`:** Standardized Handshake Object (`status: "boarded"` or `"no_show"`, `outcome: "boarded"` or `"no_show"`, `remaining_seconds: 0`).
- **Errors:** `404 NOT_FOUND`, `409 INVALID_STATE_TRANSITION`

---

### 2.14 `POST /demo/reset`
Clears all in-memory riders, trips, handshakes, exclusions, and *hisab* entries so a fresh hackathon demo run can start cleanly (preserves loaded `routes.json`).

- **Response `200 OK`:**
```json
{
  "status": "reset_complete",
  "timestamp": "2026-12-21T16:56:51Z",
  "cleared": {
    "riders": 3,
    "trips": 4,
    "handshakes": 2,
    "tickets": 12
  }
}
```

---

## 3. WebSocket Contract

- **URL:** `WS /ws/live?role={rider|bus|cab}&id={entity_id}`
  - `rider` passes `id={rider_session_id}`
  - `bus` / `cab` pass `id={trip_id}`
  - Special debug/console subscription (used by `/dashboard`): `role=dashboard&id=console` receives corridor-wide telemetry.
- **Standard Envelope (both directions):**
```json
{
  "event": "handshake.requested",
  "timestamp": "2026-12-21T16:56:51Z",
  "data": {}
}
```

### 3.1 Client → Server Events

| Event | `data` Payload Example | Behavior |
| --- | --- | --- |
| `location.tick` | `{"trip_id": "trip_7d3e91", "lat": 24.6142, "lng": 73.7198, "speed_kmh": 44.5}` | Equivalent to `POST /trip/{trip_id}/location`; refreshes freshness to `live`, broadcasts `vehicle.moved`. |
| `ping` | `{}` | Server replies with `pong`. |

### 3.2 Server → Client Events

| Event | Recipients | `data` Payload Example |
| --- | --- | --- |
| `vehicle.moved` | Relevant riders + vehicle + dashboard | `{"trip_id": "trip_7d3e91", "vehicle_code": "RJ-27-PA-1102", "vehicle_type": "bus", "route_id": "nh58_udr_ntd_town", "lat": 24.6142, "lng": 73.7198, "speed_kmh": 44.5, "current_progress_index": 0.52, "freshness": "live", "last_seen_seconds": 0}` |
| `vehicle.status` | Relevant riders + vehicle + dashboard | `{"trip_id": "trip_7d3e91", "status": "active", "seats_available": false, "route_id": "nh58_ntd_udr_town", "freshness": "delayed", "last_seen_seconds": 35, "end_reason": null}` |
| `handshake.requested` | Rider + target vehicle + dashboard | Standardized Handshake Object (`status: "pending"`, `expires_at`, `remaining_seconds`) |
| `handshake.accepted` | Rider + target vehicle + dashboard | Standardized Handshake Object (`status: "accepted"`, `remaining_seconds: 0`, `cancelled_handshake_ids: [...]`) |
| `handshake.rejected` | Rider + target vehicle + dashboard | Standardized Handshake Object (`status: "rejected"`, `remaining_seconds: 0`) |
| `handshake.expired` | Rider + target vehicle + dashboard | Standardized Handshake Object (`status: "expired"`, `remaining_seconds: 0`) |
| `handshake.cancelled` | Affected rider + vehicle + dashboard | Standardized Handshake Object (`status: "cancelled"`, `remaining_seconds: 0`, `reason: "superseded_by_accepted_handshake"`) |
| `handshake.completed` | Rider + target vehicle + dashboard | Standardized Handshake Object (`status: "boarded" | "no_show"`, `outcome: "boarded" | "no_show"`, `remaining_seconds: 0`) |
| `clusters.updated` | Affected vehicle only + dashboard | `{"trip_id": "trip_3c8f02", "total_waiting_ahead": 3, "clusters": [...]}` (or `riders: [...]` for `bus`) |
| `route.end_approaching` | Affected vehicle only + dashboard | `{"trip_id": "trip_7d3e91", "current_route_id": "nh58_udr_ntd_town", "reverse_route_id": "nh58_ntd_udr_town", "distance_to_final_stop_km": 0.62}` |
| `pong` | Sender | `{"server_time": "2026-12-21T16:56:51Z"}` |
