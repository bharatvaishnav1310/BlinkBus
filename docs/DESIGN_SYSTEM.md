# Blink Bus (`com.blinkbus.app`) — Design System & UX Blueprint

> **Stack:** Single Kotlin APK (`com.blinkbus.app`), Jetpack Compose + Material 3  
> **Map Engine:** MapLibre Native Android (`android-v13.5.5` compatible) + OpenFreeMap public vector tiles (no API key required)

---

## 1. Visual Theme & Color Palette

Blink Bus runs in two intentionally distinct surface modes inside the same APK:
- **Daylight Mode** (`Rider` & `Bus Conductor`) — crisp outdoor sunlight legibility on highways and bus stands.
- **High-Contrast Dark HUD** (`Cab Driver` **only**) — low-glare cockpit surface for moving drivers.

| Token | Name | Hex | Usage |
| --- | --- | --- | --- |
| `BrandPrimary` | Deep Transit Blue | `#0B3D91` | Primary brand actions, active route polyline, top app bar accents, Rider CTA headers |
| `SignalEmerald` | Signal Emerald | `#0E9F6E` | `Live` badge, `Seats Available`, `Accept / स्वीकार`, `Picked Up / बैठा लिया`, confirmed match card |
| `AmberCaution` | Amber Caution | `#D97706` | `Delayed` badge, `Express Bypass` badge, `Pending` handshake countdown ring, `End of Route` alert |
| `AlertCrimson` | Alert Crimson | `#DC2626` | `Reject / मना करें`, `Seats Full / सीट फुल`, `Stale` badge, `No Show`, error states |
| `SurfaceDaylight` | Daylight Off-White | `#F8FAFC` | Background for Role Picker, Rider Mode, and Bus Conductor Mode |
| `SurfaceCardLight` | Pure White | `#FFFFFF` | Elevated cards/sheets on Daylight background (`#E2E8F0` hairline border) |
| `TextDaylightPrimary` | Slate 900 | `#0F172A` | Primary headings & stop names (contrast > 14:1 on `#F8FAFC`) |
| `TextDaylightMuted` | Slate 600 | `#475569` | Secondary labels, ETA subtext, Hindi subtitle when paired with English |
| `SurfaceCabDark` | Midnight Slate | `#0F172A` | Exclusive background for **Cab Driver Mode** |
| `SurfaceCabCard` | Slate 800 | `#1E293B` | HUD cards & bottom thumb-zone drawer on Cab Driver Mode |
| `TextCabPrimary` | Off-White | `#F8FAFC` | Primary HUD labels & numbers (contrast > 15:1 on `#0F172A`) |
| `TextCabMuted` | Slate 300 | `#CBD5E1` | Secondary HUD labels & distance units |

---

## 2. Typography, Spacing & Touch Targets

### Type Scale (Outdoor Sunlight Optimized)
- **Display / HUD Number:** `28sp`, Bold, tabular numerals (`fontFeatureSettings = "tnum"`) — ETAs, countdown seconds (`40s → 0s`), waiting cluster counts, *Hisab* grand total.
- **Screen Title:** `22sp`, SemiBold.
- **Action Button Label:** `16sp` Bold (Daylight) / `18sp` ExtraBold (Cab Driver Mode), bilingual EN + HI stacked or separated cleanly (`Accept · स्वीकार`).
- **Body / Card Title:** `16sp`, Medium.
- **Badge / Chip:** `12sp`, Bold, uppercase tracking (`0.4sp`).
- **Minimum readable text:** `12sp` (never smaller on moving-vehicle screens).

### Spacing & Touch Target Rules
- **Base grid:** `4dp` unit (`8dp`, `12dp`, `16dp`, `20dp`, `24dp` standard steps).
- **Corner radius:** `16dp` cards, `14dp` action buttons, `999dp` status pills.
- **Touch targets:**
  - Role Picker / Rider Mode: `min 48dp` height.
  - Bus Conductor Mode: `min 56dp` height for frequent standing/crowded-bus use.
  - **Cab Driver Mode:** **Oversized `min 64dp` height** thumb-zone buttons spanning full half-width or full-width at the bottom edge of the screen with `12dp` separation to prevent accidental taps while driving.

### Status Badge System

| Badge | Surface Fill | Text / Icon Color | Visual Rule |
| --- | --- | --- | --- |
| `LIVE` | `#ECFDF5` (light) / `#064E3B` (dark) | `#0E9F6E` / `#6EE7B7` | Solid dot + `"LIVE"` (`0–20s`) |
| `DELAYED` | `#FFFBEB` (light) / `#78350F` (dark) | `#D97706` / `#FCD34D` | Hollow dot + `"Last seen Xs ago"` (`>20–120s`); map pin dimmed to `0.55f` alpha |
| `STALE` | `#FEF2F2` (light) / `#7F1D1D` (dark) | `#DC2626` / `#FCA5A5` | Slash dot + `"STALE"` (`>120s`); excluded from matching |
| `BYPASS` | `#FFFBEB` (light) / `#78350F` (dark) | `#B45309` / `#FCD34D` | Route chip indicating `is_bypass_route == true` |

---

## 3. Map Configuration (MapLibre + OpenFreeMap)

- **Library:** MapLibre Native Android (`org.maplibre.gl:android-sdk`, `android-v13.5.5` compatible).
- **Public Vector Tile Styles (no API key required):**
  - **Daylight (`Rider` & `Bus Conductor`):** `https://tiles.openfreemap.org/styles/liberty`
  - **Dark (`Cab Driver`):** `https://tiles.openfreemap.org/styles/dark` *(or fallback styled dark variant if offline/unavailable)*
- **Initial Camera Center:** Midpoint of NH 58 Udaipur ↔ Nathdwara corridor (`lat: 24.75, lng: 73.76`, `zoom: 10.2`).
- **Map Overlays:**
  - Declared route polyline rendered in `#0B3D91` (`4dp` width) or `#D97706` dashed/accent for Bypass routes.
  - Stop markers with compact label pills (`Udaipur`, `Sukher`, `Eklingji`, `Delwara`, `Nathdwara`).
  - Vehicle pins: color-coded by freshness, rotated/labeled with `vehicle_code` short tag (`1102`) and type glyph (Bus / Cab).
  - Cab Driver waiting clusters: oversized circular badge showing `waiting_count` (`2`, `3`, etc.) representing the `250 m` aggregated cluster strictly ahead.

---

## 4. Bilingual English / Hindi Copy Table

All operational controls in **Bus Conductor** and **Cab Driver** modes display clear English + Hindi labels so operators switch seamlessly without training.

| Key | English | Hindi | Usage |
| --- | --- | --- | --- |
| `start_route` | Start Route | रूट शुरू करें | Starts trip from selected route variant |
| `seats_available` | Seats Available | सीट उपलब्ध | Toggle ON (`#0E9F6E`) |
| `seats_full` | Seats Full | सीट फुल | Toggle OFF (`#DC2626`) |
| `accept` | Accept | स्वीकार | Accept incoming rider handshake |
| `reject` | Reject | मना करें | Reject & hide rider for this session |
| `skip` | Skip | छोड़ें | Dismiss/skip waiting cluster card in Cab HUD |
| `picked_up` | Picked Up | बैठा लिया | Complete accepted handshake (`boarded`) |
| `no_show` | No Show | नहीं आए | Complete accepted handshake (`no_show`) |
| `flip_return_route` | Flip Return Route | वापसी रूट शुरू करें | Switch to `reverse_route_id` at `0.8 km` geofence |
| `hisab` | Hisab | हिसाब | Open Cash/UPI ledger drawer |
| `got_a_ride` | Got a Ride | गाड़ी मिल गई | Rider self-clears waiting status |
| `still_at_spot` | Still at Spot | यहीं हूँ | Rider refreshes active waiting heartbeat |
| `end_early` | End Early | जल्दी खत्म करें | Terminate trip before final stop |
| `end_trip` | End Trip | ट्रिप खत्म करें | Normal trip completion |
| `offer_pickup` | Offer Pickup | पिकअप भेजें | Vehicle-initiated handshake |
| `request_ride` | Hail Vehicle | गाड़ी रोकें | Rider-initiated handshake |
| `waiting_ahead` | Waiting Ahead | आगे इंतज़ार | Section header for forward-only riders/clusters |
| `bypass_route` | Express Bypass | एक्सप्रेस बाईपास | Badge on bypass routes |
| `cash` | Cash | नकद | Payment mode in Hisab drawer |
| `upi` | UPI | यूपीआई | Payment mode in Hisab drawer |
| `share_whatsapp` | Share on WhatsApp | व्हाट्सऐप पर भेजें | Shares formatted `whatsapp_summary` string |

---

## 5. Screen-by-Screen Blueprint

### Screen 1: Role Picker + Quick Demo Sign-In + Server URL Settings Dialog
*Theme: Daylight (`#F8FAFC`)*

```text
+------------------------------------------+
|  BLINK BUS  [NH 58]            [⚙ Gear]  |
|  Real-Time Highway Hailing               |
+------------------------------------------+
|  Quick Demo Name                         |
|  [ Aarav / RJ-27-PA-1102              ]  |
|                                          |
|  +------------------------------------+  |
|  | [Icon]  RIDER                      |  |
|  |         Find buses & shared cabs   |  |
|  +------------------------------------+  |
|  +------------------------------------+  |
|  | [Icon]  BUS CONDUCTOR              |  |
|  |         रूट चलाएं • यात्रियों को लें  |  |
|  +------------------------------------+  |
|  +------------------------------------+  |
|  | [Icon]  CAB DRIVER (Dark HUD)      |  |
|  |         आसान मोड • आवाज़ अलर्ट       |  |
|  +------------------------------------+  |
|                                          |
|  Server: http://10.0.2.2:8000    (● OK)  |
+------------------------------------------+
```
- **Gear Icon Dialog:** Edits base backend URL (`http://<LAN-IP>:8000`), tests `GET /health`, displays connection latency & active trips count, and provides a demo convenience button for `POST /demo/reset`.

---

### Screen 2: Rider Mode
*Theme: Daylight (`#F8FAFC`), MapLibre `liberty` style*

```text
+------------------------------------------+
| [← Role]   Udaipur → Nathdwara   [● LIVE]|
+------------------------------------------+
| From: [ Sukher ▼ ]   To: [ Nathdwara ▼ ] |
| [ Update Stops ]     [ गाड़ी मिल गई ]     |
+------------------------------------------+
|                                          |
|         MapLibre (OpenFreeMap)           |
|      Route polyline + live vehicles      |
|    (dimmed pins if >20s, stop pills)     |
|                                          |
+------------------------------------------+
| Approaching Matches (1)   Filtered: 3 ▾  |
| +--------------------------------------+ |
| | RJ-27-PA-1102  [BUS] [LIVE] [6 min]  | |
| | Via Town Center • 4.2 km away        | |
| | [ Hail Vehicle / गाड़ी रोकें ]        | |
| +--------------------------------------+ |
| (When handshake active:)                 |
| | ⏱ 34s remaining • Waiting for Bus... | |
| | (When accepted:)                     | |
| | [✓ CONFIRMED] RJ-27-PA-1102 • 4 min  | |
| [ Still at Spot / यहीं हूँ ]              |
+------------------------------------------+
```
- **Filtered-out transparency chip (`Filtered: 3 ▾`):** Expandable mini-sheet displaying `filtered_out_summary` counts (wrong direction, seats full, route mismatch, already passed, stale GPS, rejected).
- **Synchronized countdown:** Uses server `expires_at` & `remaining_seconds` so the Amber progress ring counts down accurately even across WS reconnects.

---

### Screen 3: Bus Conductor Mode (+ Hisab Drawer)
*Theme: Daylight (`#F8FAFC`), MapLibre `liberty` style*

```text
+------------------------------------------+
| [← Role] RJ-27-PA-1102    [Hisab / हिसाब] |
| [● GPS Active]  NH58 Town • 42 km/h      |
+------------------------------------------+
|  [  सीट उपलब्ध / Seats Available (ON)  ]  |
+------------------------------------------+
|                                          |
|         MapLibre (Compact Top)           |
|     Vehicle + forward waiting pins       |
|                                          |
+------------------------------------------+
| (If <= 0.8 km from final stop:)          |
| [ ↺ Flip Return Route / वापसी रूट शुरू करें ] |
+------------------------------------------+
| Waiting Ahead / आगे इंतज़ार (2)          |
| +--------------------------------------+ |
| | Aarav • Sukher → Nathdwara (3.1 km)  | |
| | [ स्वीकार / Accept ] [ मना करें / Reject]|
| +--------------------------------------+ |
| (Accepted card: [ बैठा लिया / Picked Up ])|
+------------------------------------------+
| [ जल्दी खत्म करें ]       [ ट्रिप खत्म करें ] |
+------------------------------------------+
```
- **Hisab Bottom Drawer (`ModalBottomSheet`):**
  - Displays live totals: `Passengers`, `Cash ₹`, `UPI ₹`, `Grand Total ₹`.
  - Quick fare preset chips (`₹20`, `₹40`, `₹60`, `₹80`), quantity stepper (`1..5`), Cash / UPI toggle, **Add Ticket** button (`POST /trip/{trip_id}/ticket`).
  - **Share on WhatsApp / व्हाट्सऐप पर भेजें** button firing Android `ACTION_SEND` intent with the exact server-returned `whatsapp_summary`.

---

### Screen 4: Cab Driver Mode (Dark HUD + TTS)
*Theme: High-Contrast Midnight Slate (`#0F172A`), MapLibre `dark` style*

```text
+------------------------------------------+
| [←]  CAB HUD   [🔊 TTS ON]   [● LIVE]     |
| Udaipur → Nathdwara (Via Town)           |
+------------------------------------------+
|                                          |
|      MapLibre Dark (OpenFreeMap)         |
|  Oversized cluster bubbles:  (2)   (1)   |
|     Distance + forward route line        |
|                                          |
+------------------------------------------+
|  CLUSTER AHEAD: Sukher                   |
|  2 Riders  •  3.1 km  •  ⏱ 32s           |
+------------------------------------------+
|  +-----------------+  +---------------+  |
|  |  छोड़ें / SKIP  |  | स्वीकार/ACCEPT|  |
|  |   (min 64dp)    |  |  (min 64dp)   |  |
|  +-----------------+  +---------------+  |
|  +------------------------------------+  |
|  |      बैठा लिया / PICKED UP (64dp)   |  |
|  +------------------------------------+  |
|  [  सीट उपलब्ध / फुल  ]  [वापसी रूट]     |
+------------------------------------------+
```
- **Hands-Free TTS Indicator (`🔊 TTS ON`):** Uses Android `TextToSpeech` (EN/HI locale fallback) to announce incoming requests and cluster updates (e.g., *"Sukher mein 2 yaatri intezaar kar rahe hain"* / *"2 riders waiting ahead at Sukher"*) and allows instant one-tap mute/unmute.
- **Glanceable Safety Constraints:** No dense text lists, no manual fare typing on the driving HUD, and every primary thumb-zone control is **`>= 64dp`** tall with crisp high-contrast borders.
