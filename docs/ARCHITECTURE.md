# Blink Bus (`com.blinkbus.app`) — System Architecture Blueprint

> **Status:** Part 1 Frozen Blueprint  
> **Corridor MVP:** NH 58 (`Udaipur ↔ Nathdwara`, ~48 km road corridor, Rajasthan)

---

## 1. System Overview

Blink Bus is a real-time, two-way roadside hailing MVP built for Indian highway corridors and local roads served by private stage-carriage buses and shared cabs/jeeps. Instead of deploying GPS hardware inside every vehicle, Blink Bus runs on existing smartphones with a single role-switchable Android APK backed by a lightweight async FastAPI server.

```mermaid
flowchart LR
    subgraph Android["Single Kotlin APK (com.blinkbus.app)"]
        R["Rider Mode<br/>(Daylight UI)"]
        B["Bus Conductor Mode<br/>(Daylight + Hisab Drawer)"]
        C["Cab Driver Mode<br/>(Dark HUD + TTS)"]
    end

    subgraph Web["Ops & Demo"]
        SIM["4-Vehicle Python Simulator"]
        DASH["Browser Debug Console<br/>(/dashboard)"]
    end

    subgraph Backend["FastAPI 0.168.3 / Uvicorn 0.48.0"]
        API["REST API Layer<br/>(Frozen Contract)"]
        WS["WebSocket Hub<br/>(/ws/live)"]
        SVC["Domain Services<br/>Matching • Freshness • Handshake • Geofence • Hisab"]
        LOCK["asyncio.Lock<br/>(Atomic Match & State Guards)"]
        REPO["Repository Interfaces<br/>(In-Memory Async MVP)"]
    end

    subgraph Future["Phase 2 Scaling Bridge"]
        REDIS[("Redis<br/>(Pub/Sub + Ephemeral Geo/TTL)")]
        PG[("PostgreSQL + PostGIS<br/>(Trips, Hisab, Corridor Graphs)")]
        VLTD["AIS-140 VLTD<br/>Tracker Feed Ingestion"]
    end

    R & B & C <-->|HTTP JSON + WS| API
    R & B & C <-->|WS /ws/live| WS
    SIM -->|POST /trip/* + WS ticks| API
    DASH <-->|REST + WS| API
    API --> SVC
    WS --> SVC
    SVC --> LOCK
    SVC --> REPO
    REPO -.->|Drop-in swap| REDIS
    REPO -.->|Drop-in swap| PG
    VLTD -.->|Adapter feed| API
```

### Runtime Components

| Component | Stack / Compatibility | Responsibility |
| --- | --- | --- |
| **Android Client** | Single Kotlin APK (`com.blinkbus.app`), Jetpack Compose + Material 3, MapLibre Native Android (`android-v13.5.5` compatible), OpenFreeMap tiles | One binary with instant role switching (`Rider`, `Bus Conductor`, `Cab Driver`), configurable Server URL dialog, live map pins, bilingual EN/HI UI, TTS alerts in Cab Driver mode, and offline-friendly countdown timers synchronized to server `expires_at`. |
| **Backend API & WS Hub** | FastAPI (`0.168.3` compatible) + Uvicorn (`0.48.0` compatible), Python `asyncio` | Serves frozen REST endpoints, manages role-scoped WebSocket connections (`/ws/live`), runs background TTL expiry sweeps, enforces atomic handshake locks, and serves static `/dashboard`. |
| **Repository Layer** | Async ABC interfaces + in-memory `asyncio`-safe implementations | Stores routes, rider sessions, active trips, GPS history, handshakes, exclusions, and *hisab* ticket ledgers behind clean interfaces so Phase 2 can swap in Redis + PostgreSQL without modifying domain services or API handlers. |
| **4-Vehicle Simulator** | Standalone Python async script (`simulator/`) | Drives 4 NH 58 vehicles along `routes.json` polylines (town bus, express bypass bus, return bus, shared cab / short shuttle) with realistic speed jitter, pause/resume, and optional stale-GPS testing. |
| **Debug Console** | Single-page HTML/JS dashboard (`backend/static/`) served at `/dashboard` | Live judge/operator view showing corridor map, vehicle freshness states, waiting clusters, filtered-out match reasons, handshake events, and one-click `/demo/reset`. |

---

## 2. Core Algorithms & Invariants

All five invariants below are **strict backend rules**. The Android client renders server-computed states and never re-implements matching or lock arbitration locally.

### 2.1 Hybrid Route + Position Matching (All 5 Checks Required)

When a rider requests `GET /vehicles/match?rider_session_id={id}`, a trip is included in `matched_vehicles[]` **if and only if all 5 checks pass**. Every excluded active trip is counted in `filtered_out_summary` for judge/demo transparency.

1. **Active declared route:** Trip is active (`status == "active"`) and has a valid declared `route_id`.
2. **Both stops present on route:** Both `rider.pickup_stop_id` and `rider.drop_stop_id` exist in the route's `stops[]` array. *(Failing check → `route_mismatch`)*
3. **Correct travel direction:** `stop_index(pickup) < stop_index(drop)` on that declared route. *(Failing check → `wrong_direction`)*
4. **Vehicle strictly ahead of pickup (not yet passed):** `vehicle.current_progress_index < stop_index(pickup)`, where `current_progress_index` is a continuous float mapped along the ordered route stops (`0.0` at stop 0, `1.0` at stop 1, …, `N-1` at terminal). *(Failing check → `already_passed`)*
5. **Availability, freshness & exclusion:**
   - `trip.seats_available == true` *(Failing check → `seats_full`)*
   - `gps_freshness != "stale"` *(Failing check → `stale_gps`)*
   - `(rider_session_id, trip_id)` is **not** in the session-scoped exclusion set *(Failing check → `rejected`)*

> **Invariant — Stable `stop_id` Matching:** Route matching strictly compares canonical `stop_id` strings (`stop_udr_city`, `stop_sukher`, `stop_eklingji`, `stop_delwara`, `stop_nathdwara`, `stop_udr_bypass`, `stop_delwara_bypass`), never free-text display names. Shared stops keep identical IDs across `nh58_udr_ntd_town`, `nh58_ntd_udr_town`, and `nh58_udr_ekl_short`.

> **Note on Bypass Routes:** A rider waiting at `stop_eklingji` will **not** match `nh58_udr_ntd_bypass` (`route_mismatch`), whereas a rider traveling from `stop_udr_bypass` to `stop_nathdwara` matches with `is_bypass_route: true` so the UI surfaces the Amber `Bypass` badge.

---

### 2.2 GPS Freshness Thresholds (Strict, Non-Overlapping)

Freshness is computed dynamically on every read/broadcast from `age_seconds = max(0, (now_utc - last_location_at_utc).total_seconds())`:

| Freshness State | Condition (seconds) | Map Visual | Matching Behavior |
| --- | --- | --- | --- |
| `live` | `0 <= age_seconds <= 20` | Crisp full-opacity pin + Signal Emerald (`#0E9F6E`) badge | Eligible for matching & hail requests |
| `delayed` | `20 < age_seconds <= 120` | Dimmed pin + Amber (`#D97706`) badge (`"Last seen Xs ago"`) | Still eligible with caution indicator |
| `stale` | `age_seconds > 120` | Muted/red outline + Crimson (`#DC2626`) badge (`"Stale"`) | **Excluded** from new hail matching until fresh pings resume |

Boundary precision:
- `age_seconds == 20.0` → `live`
- `age_seconds == 20.1` → `delayed`
- `age_seconds == 120.0` → `delayed`
- `age_seconds == 120.1` → `stale`

When a `stale` vehicle sends a new valid `POST /trip/{trip_id}/location` or WS `location.tick`, `last_location_at_utc` resets to `now_utc`, immediately returning freshness to `live`.

---

### 2.3 Unified Two-Way Handshake State Machine

Blink Bus uses **one single handshake entity** for both directions:
- `initiated_by: "rider"` — Rider waves down / requests a pickup from an approaching vehicle.
- `initiated_by: "vehicle"` — Conductor or Cab Driver offers a pickup to a waiting rider ahead.

```mermaid
stateDiagram-v2
    [*] --> pending: POST /handshake/create<br/>(TTL = 40s)
    pending --> accepted: respond(accept)<br/>[atomic asyncio.Lock]
    pending --> rejected: respond(reject)<br/>[adds (rider, trip) exclusion]
    pending --> expired: TTL elapsed (>40s)
    pending --> cancelled: sibling handshake accepted<br/>or trip/rider closed
    accepted --> boarded: complete(boarded)
    accepted --> no_show: complete(no_show)
    rejected --> [*]
    expired --> [*]
    cancelled --> [*]
    boarded --> [*]
    no_show --> [*]
```

#### State Machine Rules & Safety Guards
1. **40-Second Auto-Expiry TTL:** Every newly created handshake sets `expires_at = created_at + 40s`. Responses after `expires_at` are rejected with HTTP `409 Conflict` (`HANDSHAKE_EXPIRED`). A background asyncio task sweeps expired handshakes every ~1s and broadcasts `handshake.expired`.
2. **Atomic Single-Confirmed-Match Lock:** Accepting a handshake acquires a per-rider `asyncio.Lock` (or global arbitration lock in the in-memory store). Inside the lock:
   - Verify the target handshake is still `pending` and unexpired.
   - Verify the rider does **not** already have another `accepted` handshake.
   - Transition target handshake to `accepted`.
   - Atomically transition **every other** `pending` handshake for the same `rider_session_id` to `cancelled` and emit `handshake.cancelled` to affected vehicles/rider.
   - Emit `handshake.accepted` to both parties.
3. **Session-Scoped Reject-to-Hide:** When either party calls `respond(decision="reject")`, the backend records `(rider_session_id, trip_id)` in the exclusion set. Subsequent `GET /vehicles/match` calls hide that trip for that rider session (counted in `filtered_out_summary.rejected`), and `GET /trip/{trip_id}/waiting` hides that rider from that trip for the remainder of the session.
4. **Role Validation:**
   - If `initiated_by == "rider"`, only `"bus"` or `"cab"` (the trip's role) may `respond`.
   - If `initiated_by == "vehicle"`, only `"rider"` may `respond`.
   - Mismatched actor roles fail with HTTP `403 Forbidden` (`INVALID_ACTOR_ROLE`).

---

### 2.4 Geofence End-of-Route & Waiting Cluster Aggregation

1. **End-of-Route Geofence (`0.8 km`):**
   - On every location update, calculate haversine distance from vehicle `(lat, lng)` to the route's final stop (`stops[-1]`).
   - When `distance_to_final_stop_km <= 0.8` and `route.reverse_route_id` is non-null (and alert hasn't fired yet for this trip), emit WS event `route.end_approaching` to that vehicle's role socket prompting a one-tap **Flip Return Route / वापसी रूट शुरू करें**.
   - Calling `PATCH /trip/{trip_id}/status` with `{"flip_return_route": true}` switches the trip's `route_id` to `reverse_route_id`, resets `current_progress_index` to `0.0`, and clears the end-of-route alert flag.
2. **Waiting-Rider Cluster Aggregation (`250 m`, Strictly Ahead):**
   - `GET /trip/{trip_id}/waiting` only considers riders whose:
     - session is active (`got_a_ride == false`),
     - `pickup_stop_id` and `drop_stop_id` match the trip's route in the forward direction,
     - `vehicle.current_progress_index < stop_index(rider.pickup_stop_id)` (**strictly ahead**),
     - `(rider_session_id, trip_id)` is **not** excluded.
   - **Privacy & Anti-Poaching Invariant:** Vehicles only receive counts/stops relevant to *their own* approaching route. **Never** leak rival operators' active rider counts, accepted bookings, or trip IDs.
   - **Role-Differentiated Projection:**
     - **Bus Conductor (`bus`):** Returns `riders[]` individually (with anonymized `display_name`, stop names, handshake state) so the conductor can offer or accept specific roadside hails.
     - **Cab Driver (`cab`):** Returns `clusters[]` grouped greedily within a `250 m` haversine radius (centroid `lat`/`lng`, `stop_id`, `stop_name`, `waiting_count`, `representative_rider_session_id`, `active_handshake_id`) to keep the dark HUD glanceable and safe while driving.

---

## 3. Zero-Hardware Adoption & Phase 2 Scaling Bridge

### Why Zero-Hardware Wins on Day 1 (MVP)
- **Zero CapEx barrier:** Private operators and shared-cab drivers refuse ₹8,000–₹15,000 dedicated GPS boxes unless forced by permits. Blink Bus uses the conductor's or driver's existing Android phone.
- **Built-in *Hisab* incentive:** Operators adopt apps that save them money, not just riders. The lightweight Cash/UPI *Hisab* ledger + one-tap WhatsApp summary gives conductors immediate daily closing value.
- **Graceful GPS degradation:** Mountain terrain along NH 58 (Eklingji / Delwara ghats) causes brief cellular dropouts. The `live` / `delayed` / `stale` model avoids phantom buses without kicking drivers off their shift.

### Phase 2 Scaling Bridge (Without Rewriting Domain Logic)
- **Repository Swap:** Replace in-memory `asyncio`-safe repositories with:
  - **Redis:** ephemeral GPS positions, TTL-backed handshakes, and cross-worker Pub/Sub fan-out for `/ws/live`.
  - **PostgreSQL + PostGIS:** corridor graphs, route variants, completed trips, and audit-ready *hisab* ledgers.
- **Optional AIS-140 VLTD Feed Ingestion:** For permit-mandated intercity buses already carrying Indian AIS-140 Vehicle Location Tracking Devices, deploy an ingestion adapter that parses vendor webhooks/TCP frames and calls the exact same `TripService.update_location()` path.
- **Exact OSRM Polylines:** Swap `backend/data/routes.json` approximate waypoints with OSRM/Valhalla road-snapped geometries without changing any API schema or matching logic.

---

## 4. Directory Ownership Map (Parts 2–8)

| Part | Scope | Owned Directories / Files |
| --- | --- | --- |
| **Part 1** | Blueprint, Frozen API Contract, Design System & NH 58 Seed Data *(current)* | `.gitignore`, `backend/data/routes.json`, `docs/ARCHITECTURE.md`, `docs/API_CONTRACT.md`, `docs/DESIGN_SYSTEM.md` |
| **Part 2** | Backend Foundation (Schemas, Repository Interfaces, In-Memory Store, App Skeleton) | `backend/requirements.txt`, `backend/app/main.py`, `backend/app/models/*`, `backend/app/repositories/*` |
| **Part 3** | Domain Services (Freshness, Matching, Handshake State Machine, Geofence, Clusters, Hisab) | `backend/app/services/*` |
| **Part 4** | REST Endpoints, WebSocket Hub & Automated Backend Tests | `backend/app/api/*`, `backend/tests/*` |
| **Part 5** | 4-Vehicle NH 58 Simulator & Browser Debug Console (`/dashboard`) | `simulator/*`, `backend/static/*` |
| **Part 6** | Android Project Scaffold, Networking, WS Client, Design Theme & Role Picker | `android/` (Gradle setup, DI/repo, API/WS models, `Theme.kt`, `RolePickerScreen`) |
| **Part 7** | Android Rider Mode + MapLibre Integration + Two-Way Handshake UX | `android/` (Rider screens, MapLibre wrapper, countdown timers, filter badges) |
| **Part 8** | Android Conductor Mode (+ Hisab Drawer), Cab Driver Dark HUD (+ TTS) & End-to-End Verification | `android/` (Conductor & Cab screens, TTS engine, bilingual strings, E2E checklist) |
