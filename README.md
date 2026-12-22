# Blink Bus (`com.blinkbus.app`)

Real-time, two-way roadside hailing MVP for Indian highway corridors (demo corridor: **NH 58 Udaipur ↔ Nathdwara**, ~48 km). One Kotlin Android APK switches cleanly between **Rider**, **Bus Conductor**, and **Cab Driver** roles, powered by a FastAPI + WebSocket backend and a 4-vehicle fleet simulator.

---

## 1. Folder Layout

```text
blinkbus-mvp/
├── docs/              # Architecture blueprint, frozen API contract, design system
├── backend/           # FastAPI REST + WebSocket server, NH 58 routes.json, /dashboard HTML
│   ├── app/
│   ├── data/routes.json
│   ├── static/dashboard.html
│   └── Procfile
├── simulator/         # 4-vehicle NH 58 Python fleet simulator (simulate_fleet.py)
├── android/           # Single Kotlin Jetpack Compose APK (Rider, Conductor, Cab Driver)
└── render.yaml        # One-click Render Web Service blueprint (free tier)
```

---

## 2. Backend Setup (Windows PowerShell)

Run inside `blinkbus-mvp\backend` (invokes the venv Python directly so you avoid PowerShell execution-policy errors and bare `uvicorn` PATH issues):

```powershell
cd blinkbus-mvp\backend
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Quick check: open `http://127.0.0.1:8000/health` in your browser.

---

## 3. NH 58 Simulator + Browser Debug Console

Open a **second** PowerShell terminal inside `blinkbus-mvp\simulator`:

```powershell
cd blinkbus-mvp\simulator
..\backend\.venv\Scripts\python.exe simulate_fleet.py --spawn-riders
```

Optional flags:
- `--bus-d-bypass` — moves Bus D onto the Express Bypass route (`nh58_udr_ntd_bypass`)
- `--speed 2.0` — speeds up vehicle movement

Open the live MapLibre console at: **`http://127.0.0.1:8000/dashboard`**

Useful one-click **Demo Edge Cases** controls on `/dashboard`:
- **Spawn Riders** — creates 3 waiting riders at Eklingji and 1 at Delwara heading to Nathdwara (`250 m` Cab clusters).
- **GPS Delayed (45s)** / **GPS Stale (150s)** / **Resume GPS** — pauses/resumes simulator ticks and updates freshness thresholds (`0–20s` Live, `>20–120s` Delayed, `>120s` Stale).
- **Jump Near End (0.8 km)** — jumps the selected vehicle ~0.5 km before its final stop to trigger the `route.end_approaching` geofence alert.
- **Show filtered vehicles** — toggles dimmed markers on the map showing exact filter reasons (`Opposite direction`, `Seats full`, `Bypass route`, `Stale GPS`, etc.).

---

## 4. Android App (`adb reverse` + Emulator)

1. Open `blinkbus-mvp\android` in **Android Studio** and run **Sync Project with Gradle Files** (debug cleartext HTTP/WS config for `127.0.0.1`, `localhost`, and `10.0.2.2` is already enabled in `app/src/debug/`).
2. **Physical phone via USB:**
   ```powershell
   adb devices
   adb reverse tcp:8000 tcp:8000
   ```
   *(Re-run `adb reverse tcp:8000 tcp:8000` if you unplug/reconnect the USB cable.)*
3. Tap the **Gear icon** on the Role Picker screen inside the app:
   - **USB phone:** select `USB (127.0.0.1)` → `http://127.0.0.1:8000`
   - **Android Emulator:** select `Emulator (10.0.2.2)` → `http://10.0.2.2:8000`
   - Tap **Test Connection** to confirm `GET /health` responds `OK`, then **Save**.

---

## 5. Cloud Deployment (Render / Railway)

- **Render:** Push this repo to GitHub and create a Blueprint using [render.yaml](render.yaml) (Python free tier, `rootDir: backend`, `healthCheckPath: /health`).
- **Railway / Procfile hosts:** Point the service root to `backend/`; it automatically runs [backend/Procfile](backend/Procfile).
- **Important Free-Tier Notes:**
  - Render free services typically spin down after ~15 minutes idle and take **~1 minute to wake up** — hit `GET /health` a couple of minutes before a live judge demo.
  - MVP state is stored in memory, so all active trips, riders, handshakes, and *hisab* entries reset on server restart or redeploy.

---

## 6. Live Judge Demo Checklist

1. **Reset clean state:** Click **Reset Demo** on `/dashboard` (or call `POST /demo/reset`) and start `simulate_fleet.py --spawn-riders`.
2. **Hybrid matching clarity:** Create a Rider at `Sukher` → `Nathdwara`; show only valid approaching **Bus A** matches while Bus B (opposite direction), Cab C (seats full), and Bus D (route mismatch) appear dimmed with reasons.
3. **Two-way 40s handshake:** Send a **Request Pickup** from Rider (or **Send Offer** from Conductor/Cab); accept it and verify atomic lock cancels any competing pending requests.
4. **Cab Dark HUD & TTS:** Switch role to **Cab Driver** (`RJ-27-TA-4409`), enable Indoor Demo Pin if indoors, inspect the oversized `250 m` Eklingji cluster bubble, and demonstrate voice alert + `>= 64dp` **Send Offer / Skip / Picked Up** controls.
5. **GPS freshness & 0.8 km geofence:** Use **GPS Delayed (45s)** → **GPS Stale (150s)** → **Resume GPS**, then **Jump Near End (0.8 km)** to show the **Flip Return Route** banner.
6. **Conductor *Hisab*:** Record a Cash + UPI ticket inside the **Hisab** drawer and preview the ready-to-share WhatsApp closing summary.
