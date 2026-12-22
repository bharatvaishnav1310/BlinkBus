package com.blinkbus.app.service.location

import android.content.Context
import android.location.LocationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LocationSnapshot(
    val lat: Double,
    val lng: Double,
    val speedKmh: Double,
    val timestampMs: Long,
    val provider: String
)

object LocationTrackerState {
    private val _location = MutableStateFlow<LocationSnapshot?>(null)
    val location: StateFlow<LocationSnapshot?> = _location.asStateFlow()

    private val _isTracking = MutableStateFlow(false)
    val isTracking: StateFlow<Boolean> = _isTracking.asStateFlow()

    private val _gpsEnabled = MutableStateFlow(false)
    val gpsEnabled: StateFlow<Boolean> = _gpsEnabled.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    fun updateLocation(snapshot: LocationSnapshot) {
        _location.value = snapshot
        _lastError.value = null
    }

    fun setTracking(tracking: Boolean) {
        _isTracking.value = tracking
    }

    fun setGpsEnabled(enabled: Boolean) {
        _gpsEnabled.value = enabled
    }

    fun setError(message: String?) {
        _lastError.value = message
    }

    fun isDeviceGpsEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        val gps = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val network = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        val enabled = gps || network
        _gpsEnabled.value = enabled
        return enabled
    }
}
