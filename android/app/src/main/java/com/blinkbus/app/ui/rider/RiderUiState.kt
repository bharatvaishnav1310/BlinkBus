package com.blinkbus.app.ui.rider

import com.blinkbus.app.data.model.FilteredOutSummary
import com.blinkbus.app.data.model.FilteredVehicle
import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.data.model.MatchedVehicle
import com.blinkbus.app.data.model.RiderSession
import com.blinkbus.app.data.model.RouteInfo
import com.blinkbus.app.data.model.StopInfo
import com.blinkbus.app.data.network.WsState

data class RiderUiState(
    val routes: List<RouteInfo> = emptyList(),
    val availableStops: List<StopInfo> = emptyList(),
    val selectedPickupStopId: String = "",
    val selectedDropStopId: String = "",
    val riderSession: RiderSession? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
    val matchedVehicles: List<MatchedVehicle> = emptyList(),
    val filteredOutSummary: FilteredOutSummary = FilteredOutSummary(),
    val filteredOutVehicles: List<FilteredVehicle> = emptyList(),
    val showFilteredToggle: Boolean = false,
    val locallyExcludedTripIds: Set<String> = emptySet(),
    val activeHandshake: HandshakeData? = null,
    val incomingOffer: HandshakeData? = null,
    val countdownSeconds: Int = 0,
    val wsState: WsState = WsState.DISCONNECTED,
    val isMatchedLocked: Boolean = false,
    val isTripCleared: Boolean = false
)
