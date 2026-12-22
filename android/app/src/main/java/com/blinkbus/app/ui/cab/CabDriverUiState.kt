package com.blinkbus.app.ui.cab

import com.blinkbus.app.data.model.ClusterItem
import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.data.model.RouteInfo
import com.blinkbus.app.data.model.TripInfo
import com.blinkbus.app.data.network.WsState
import com.blinkbus.app.service.location.LocationSnapshot
import com.blinkbus.app.ui.conductor.EndApproachingBanner

data class CabDriverUiState(
    // Setup
    val routes: List<RouteInfo> = emptyList(),
    val selectedRouteId: String = "",
    val vehicleCode: String = "RJ-27-TA-4409",
    val operatorName: String = "Aravali Shared Cab",
    val seatsAvailable: Boolean = true,
    val gpsEnabled: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val useIndoorFallbackPin: Boolean = false,

    // Active trip
    val activeTrip: TripInfo? = null,
    val wsState: WsState = WsState.DISCONNECTED,
    val locationSnapshot: LocationSnapshot? = null,
    val isTracking: Boolean = false,
    val clusters: List<ClusterItem> = emptyList(),
    val focusedClusterIndex: Int = 0,
    val skippedClusterIds: Set<String> = emptySet(),
    val incomingRequest: HandshakeData? = null,
    val countdownSeconds: Int = 0,
    val activeAcceptedHandshakes: List<HandshakeData> = emptyList(),
    val endApproachingEvent: EndApproachingBanner? = null,

    // Voice & UI
    val isVoiceMuted: Boolean = false,
    val lastSpokenSummary: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
) {
    val visibleClusters: List<ClusterItem>
        get() = clusters.filterNot { it.clusterId in skippedClusterIds }

    val focusedCluster: ClusterItem?
        get() {
            val list = visibleClusters
            if (list.isEmpty()) return null
            return list[focusedClusterIndex.coerceIn(0, list.lastIndex)]
        }
}
