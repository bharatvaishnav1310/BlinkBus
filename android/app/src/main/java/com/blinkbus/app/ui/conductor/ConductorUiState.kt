package com.blinkbus.app.ui.conductor

import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.data.model.RiderWaitingItem
import com.blinkbus.app.data.model.RouteInfo
import com.blinkbus.app.data.model.TripInfo
import com.blinkbus.app.data.network.WsState
import com.blinkbus.app.service.location.LocationSnapshot

data class EndApproachingBanner(
    val distanceToFinalStopKm: Double,
    val reverseRouteId: String?
)

data class ConductorUiState(
    // Setup
    val routes: List<RouteInfo> = emptyList(),
    val selectedRouteId: String = "",
    val vehicleCode: String = "RJ-27-PA-1042",
    val operatorName: String = "Mewar Express",
    val seatsAvailable: Boolean = true,
    val gpsEnabled: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val useIndoorFallbackPin: Boolean = false,

    // Active trip
    val activeTrip: TripInfo? = null,
    val wsState: WsState = WsState.DISCONNECTED,
    val locationSnapshot: LocationSnapshot? = null,
    val isTracking: Boolean = false,
    val waitingRiders: List<RiderWaitingItem> = emptyList(),
    val incomingRequests: List<HandshakeData> = emptyList(),
    val activeAcceptedHandshakes: List<HandshakeData> = emptyList(),
    val endApproachingEvent: EndApproachingBanner? = null,

    // Hisab drawer
    val isHisabOpen: Boolean = false,
    val cashTotal: Int = 0,
    val upiTotal: Int = 0,
    val grandTotal: Int = 0,
    val passengerCount: Int = 0,
    val whatsappSummary: String = "",
    val lastTicketError: String? = null,

    // Feedback
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)
