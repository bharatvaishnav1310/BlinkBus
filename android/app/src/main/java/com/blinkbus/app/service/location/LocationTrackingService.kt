package com.blinkbus.app.service.location

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.blinkbus.app.BlinkBusApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LocationTrackingService : Service(), LocationListener {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var locationManager: LocationManager? = null
    private var activeTripId: String? = null
    private var fallbackJob: Job? = null
    private var gotRealFix = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopTrackingAndSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val tripId = intent.getStringExtra(EXTRA_TRIP_ID)
                if (tripId.isNullOrBlank()) {
                    stopTrackingAndSelf()
                    return START_NOT_STICKY
                }
                val hasFallback = intent.hasExtra(EXTRA_FALLBACK_LAT) && intent.hasExtra(EXTRA_FALLBACK_LNG)
                val fallbackLat = intent.getDoubleExtra(EXTRA_FALLBACK_LAT, 0.0)
                val fallbackLng = intent.getDoubleExtra(EXTRA_FALLBACK_LNG, 0.0)
                val role = intent.getStringExtra(EXTRA_VEHICLE_ROLE) ?: "bus"

                if (!startForegroundSafe(role)) {
                    stopTrackingAndSelf()
                    return START_NOT_STICKY
                }

                activeTripId = tripId
                gotRealFix = false
                LocationTrackerState.setTracking(true)
                LocationTrackerState.setError(null)
                registerLocationListeners()

                if (hasFallback) {
                    startIndoorFallbackHeartbeat(tripId, fallbackLat, fallbackLng)
                }
            }
        }
        return START_STICKY
    }

    private fun startForegroundSafe(vehicleRole: String): Boolean {
        val notification = buildNotification(vehicleRole)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
        } else {
            0
        }
        return try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
            true
        } catch (se: SecurityException) {
            LocationTrackerState.setError("Location permission required for foreground tracking.")
            false
        } catch (ex: Exception) {
            LocationTrackerState.setError(ex.message ?: "Could not start tracking service.")
            false
        }
    }

    private fun registerLocationListeners() {
        val lm = locationManager ?: return
        val hasFine = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            LocationTrackerState.setError("Missing location permission.")
            LocationTrackerState.setGpsEnabled(false)
            return
        }

        val gpsEnabled = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val netEnabled = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        LocationTrackerState.setGpsEnabled(gpsEnabled || netEnabled)

        try {
            if (hasFine && gpsEnabled) {
                lm.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    UPDATE_INTERVAL_MS,
                    MIN_DISTANCE_M,
                    this
                )
            }
            if (netEnabled) {
                lm.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    UPDATE_INTERVAL_MS,
                    MIN_DISTANCE_M,
                    this
                )
            }
        } catch (se: SecurityException) {
            LocationTrackerState.setError("Location permission revoked.")
        }
    }

    private fun startIndoorFallbackHeartbeat(tripId: String, lat: Double, lng: Double) {
        fallbackJob?.cancel()
        fallbackJob = serviceScope.launch {
            while (isActive && !gotRealFix && activeTripId == tripId) {
                val snap = LocationSnapshot(
                    lat = lat,
                    lng = lng,
                    speedKmh = 0.0,
                    timestampMs = System.currentTimeMillis(),
                    provider = "indoor_demo_pin"
                )
                LocationTrackerState.updateLocation(snap)
                pushLocation(tripId, lat, lng, 0.0)
                delay(8_000L)
            }
        }
    }

    override fun onLocationChanged(location: Location) {
        val tripId = activeTripId ?: return
        gotRealFix = true
        fallbackJob?.cancel()
        val speedKmh = if (location.hasSpeed()) (location.speed * 3.6).coerceAtLeast(0.0) else 0.0
        val snapshot = LocationSnapshot(
            lat = location.latitude,
            lng = location.longitude,
            speedKmh = speedKmh,
            timestampMs = System.currentTimeMillis(),
            provider = location.provider ?: "gps"
        )
        LocationTrackerState.updateLocation(snapshot)
        LocationTrackerState.setGpsEnabled(true)
        pushLocation(tripId, snapshot.lat, snapshot.lng, snapshot.speedKmh)
    }

    override fun onProviderEnabled(provider: String) {
        LocationTrackerState.setGpsEnabled(true)
        LocationTrackerState.setError(null)
    }

    override fun onProviderDisabled(provider: String) {
        LocationTrackerState.isDeviceGpsEnabled(this)
    }

    private fun pushLocation(tripId: String, lat: Double, lng: Double, speedKmh: Double) {
        val app = application as? BlinkBusApp ?: return
        val session = app.sessionHolder
        val sentViaWs = session.wsClient.sendLocationTick(lat, lng, speedKmh)
        if (!sentViaWs) {
            serviceScope.launch {
                session.apiClient.postLocation(tripId, lat, lng, speedKmh)
            }
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Blink Bus Live GPS",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shares vehicle location with waiting riders during active trips."
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(vehicleRole: String): Notification {
        val roleLabel = if (vehicleRole == "cab") "Cab" else "Bus"
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("Blink Bus · $roleLabel GPS Active")
            .setContentText("Sharing live trip location along NH 58")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun stopTrackingAndSelf() {
        fallbackJob?.cancel()
        fallbackJob = null
        activeTripId = null
        runCatching { locationManager?.removeUpdates(this) }
        LocationTrackerState.setTracking(false)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        fallbackJob?.cancel()
        runCatching { locationManager?.removeUpdates(this) }
        LocationTrackerState.setTracking(false)
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "blinkbus_tracking"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "com.blinkbus.app.action.START_TRACKING"
        const val ACTION_STOP = "com.blinkbus.app.action.STOP_TRACKING"
        const val EXTRA_TRIP_ID = "trip_id"
        const val EXTRA_VEHICLE_ROLE = "vehicle_role"
        const val EXTRA_FALLBACK_LAT = "fallback_lat"
        const val EXTRA_FALLBACK_LNG = "fallback_lng"

        private const val UPDATE_INTERVAL_MS = 6_000L
        private const val MIN_DISTANCE_M = 10f

        fun start(
            context: Context,
            tripId: String,
            vehicleRole: String,
            fallbackLat: Double? = null,
            fallbackLng: Double? = null
        ) {
            val intent = Intent(context, LocationTrackingService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_TRIP_ID, tripId)
                putExtra(EXTRA_VEHICLE_ROLE, vehicleRole)
                if (fallbackLat != null && fallbackLng != null) {
                    putExtra(EXTRA_FALLBACK_LAT, fallbackLat)
                    putExtra(EXTRA_FALLBACK_LNG, fallbackLng)
                }
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, LocationTrackingService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
