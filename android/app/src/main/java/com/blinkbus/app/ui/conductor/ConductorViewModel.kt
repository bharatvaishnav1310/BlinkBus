package com.blinkbus.app.ui.conductor

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.data.model.WsEnvelope
import com.blinkbus.app.data.repository.AppSessionHolder
import com.blinkbus.app.service.location.LocationTrackerState
import com.blinkbus.app.service.location.LocationTrackingService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.time.Instant
import kotlin.math.ceil

class ConductorViewModel(
    private val session: AppSessionHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ConductorUiState(
            routes = session.routes,
            selectedRouteId = session.routes.firstOrNull()?.routeId.orEmpty(),
            operatorName = session.displayName.ifBlank { "Mewar Express" }
        )
    )
    val uiState: StateFlow<ConductorUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null

    init {
        observeFlows()
        loadRoutesIfNeeded()
        startRequestCountdownTicker()
    }

    private fun observeFlows() {
        viewModelScope.launch {
            session.wsClient.connectionState.collect { ws ->
                _uiState.update { it.copy(wsState = ws) }
            }
        }
        viewModelScope.launch {
            session.wsClient.events.collect { env ->
                handleWsEvent(env)
            }
        }
        viewModelScope.launch {
            LocationTrackerState.location.collect { snap ->
                _uiState.update { it.copy(locationSnapshot = snap) }
            }
        }
        viewModelScope.launch {
            LocationTrackerState.isTracking.collect { tracking ->
                _uiState.update { it.copy(isTracking = tracking) }
            }
        }
        viewModelScope.launch {
            LocationTrackerState.gpsEnabled.collect { enabled ->
                _uiState.update { it.copy(gpsEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            LocationTrackerState.lastError.collect { err ->
                if (!err.isNullOrBlank()) {
                    _uiState.update { it.copy(snackbarMessage = err) }
                }
            }
        }
    }

    private fun loadRoutesIfNeeded() {
        if (session.routes.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    routes = session.routes,
                    selectedRouteId = it.selectedRouteId.ifBlank { session.routes.first().routeId }
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            session.apiClient.getRoutes()
                .onSuccess { resp ->
                    session.routes = resp.routes
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            routes = resp.routes,
                            selectedRouteId = it.selectedRouteId.ifBlank { resp.routes.firstOrNull()?.routeId.orEmpty() }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Failed to load routes"
                        )
                    }
                }
        }
    }

    fun updatePermissionState(granted: Boolean, context: Context) {
        val gps = LocationTrackerState.isDeviceGpsEnabled(context)
        _uiState.update { it.copy(hasLocationPermission = granted, gpsEnabled = gps) }
    }

    fun selectRoute(routeId: String) {
        _uiState.update { it.copy(selectedRouteId = routeId, errorMessage = null) }
    }

    fun updateVehicleCode(code: String) {
        _uiState.update { it.copy(vehicleCode = code, errorMessage = null) }
    }

    fun updateOperatorName(name: String) {
        _uiState.update { it.copy(operatorName = name, errorMessage = null) }
    }

    fun toggleIndoorFallback(enabled: Boolean) {
        _uiState.update { it.copy(useIndoorFallbackPin = enabled, errorMessage = null) }
    }

    fun setHisabOpen(open: Boolean) {
        _uiState.update { it.copy(isHisabOpen = open, lastTicketError = null) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun startTrip(context: Context) {
        val state = _uiState.value
        if (state.selectedRouteId.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please select a route.") }
            return
        }
        if (state.vehicleCode.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vehicle code is required.") }
            return
        }
        val gpsOk = LocationTrackerState.isDeviceGpsEnabled(context)
        if (!state.useIndoorFallbackPin && (!state.hasLocationPermission || !gpsOk)) {
            _uiState.update {
                it.copy(
                    gpsEnabled = gpsOk,
                    errorMessage = "Grant location permission & enable GPS, or turn on Indoor Demo Pin."
                )
            }
            return
        }

        val route = state.routes.firstOrNull { it.routeId == state.selectedRouteId }
        val startStop = route?.stops?.firstOrNull()

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            session.apiClient.startTrip(
                vehicleCode = state.vehicleCode.trim(),
                vehicleType = "bus",
                operatorName = state.operatorName.trim().ifBlank { "Operator" },
                routeId = state.selectedRouteId,
                seatsAvailable = state.seatsAvailable,
                gpsActive = true
            ).onSuccess { trip ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        activeTrip = trip,
                        seatsAvailable = trip.seatsAvailable,
                        endApproachingEvent = null,
                        snackbarMessage = "Trip started: ${trip.vehicleCode}"
                    )
                }
                session.wsClient.connect("bus", trip.tripId)
                LocationTrackingService.start(
                    context = context.applicationContext,
                    tripId = trip.tripId,
                    vehicleRole = "bus",
                    fallbackLat = if (state.useIndoorFallbackPin) startStop?.lat else null,
                    fallbackLng = if (state.useIndoorFallbackPin) startStop?.lng else null
                )
                refreshWaiting()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Could not start trip"
                    )
                }
            }
        }
    }

    fun toggleSeatsAvailable() {
        val trip = _uiState.value.activeTrip ?: return
        val next = !_uiState.value.seatsAvailable
        viewModelScope.launch {
            session.apiClient.updateTripStatus(trip.tripId, seatsAvailable = next)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            activeTrip = updated,
                            seatsAvailable = updated.seatsAvailable,
                            snackbarMessage = if (updated.seatsAvailable) "Seats Available" else "Seats Full"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Seat update failed") }
                }
        }
    }

    fun flipReturnRoute() {
        val trip = _uiState.value.activeTrip ?: return
        viewModelScope.launch {
            session.apiClient.updateTripStatus(trip.tripId, flipReturnRoute = true)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            activeTrip = updated,
                            endApproachingEvent = null,
                            snackbarMessage = "Flipped to ${updated.routeDisplayName}"
                        )
                    }
                    refreshWaiting()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Could not flip route") }
                }
        }
    }

    fun endTrip(context: Context) {
        val trip = _uiState.value.activeTrip ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            session.apiClient.updateTripStatus(trip.tripId, endTrip = true)
            LocationTrackingService.stop(context.applicationContext)
            session.wsClient.disconnect()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    activeTrip = null,
                    waitingRiders = emptyList(),
                    incomingRequests = emptyList(),
                    activeAcceptedHandshakes = emptyList(),
                    endApproachingEvent = null,
                    isHisabOpen = false,
                    snackbarMessage = "Trip ended"
                )
            }
        }
    }

    fun refreshWaiting() {
        val tripId = _uiState.value.activeTrip?.tripId ?: return
        viewModelScope.launch {
            session.apiClient.getWaiting(tripId)
                .onSuccess { resp ->
                    _uiState.update { it.copy(waitingRiders = resp.riders) }
                }
        }
    }

    fun sendOffer(riderSessionId: String) {
        val tripId = _uiState.value.activeTrip?.tripId ?: return
        viewModelScope.launch {
            session.apiClient.createHandshake(
                riderSessionId = riderSessionId,
                tripId = tripId,
                initiatedBy = "vehicle"
            ).onSuccess { hs ->
                _uiState.update { it.copy(snackbarMessage = "Offer sent to ${hs.riderDisplayName}") }
                refreshWaiting()
            }.onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "Offer failed") }
            }
        }
    }

    fun respondRequest(handshakeId: String, decision: String) {
        viewModelScope.launch {
            session.apiClient.respondHandshake(
                handshakeId = handshakeId,
                actorRole = "bus",
                decision = decision
            ).onSuccess { hs ->
                _uiState.update { state ->
                    val remaining = state.incomingRequests.filterNot { it.handshakeId == handshakeId }
                    val accepted = if (decision == "accept") {
                        (state.activeAcceptedHandshakes.filterNot { it.handshakeId == handshakeId } + hs)
                    } else {
                        state.activeAcceptedHandshakes
                    }
                    state.copy(
                        incomingRequests = remaining,
                        activeAcceptedHandshakes = accepted,
                        snackbarMessage = if (decision == "accept") "Accepted ${hs.riderDisplayName}" else "Rejected ${hs.riderDisplayName}"
                    )
                }
                refreshWaiting()
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        incomingRequests = state.incomingRequests.filterNot { it.handshakeId == handshakeId },
                        snackbarMessage = err.message ?: "Could not respond"
                    )
                }
                refreshWaiting()
            }
        }
    }

    fun completeHandshake(handshakeId: String, outcome: String) {
        viewModelScope.launch {
            session.apiClient.completeHandshake(handshakeId, outcome)
                .onSuccess { hs ->
                    _uiState.update { state ->
                        state.copy(
                            activeAcceptedHandshakes = state.activeAcceptedHandshakes.filterNot { it.handshakeId == handshakeId },
                            snackbarMessage = if (outcome == "boarded") "Picked up ${hs.riderDisplayName}" else "Marked ${hs.riderDisplayName} no-show"
                        )
                    }
                    refreshWaiting()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Could not complete handshake") }
                }
        }
    }

    fun recordTicket(fareInr: Int, paymentMode: String, count: Int) {
        val tripId = _uiState.value.activeTrip?.tripId ?: return
        if (fareInr <= 0 || count < 1) {
            _uiState.update { it.copy(lastTicketError = "Enter a valid fare and count.") }
            return
        }
        viewModelScope.launch {
            session.apiClient.recordTicket(tripId, fareInr, paymentMode, count)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            cashTotal = res.totals.cashTotalInr,
                            upiTotal = res.totals.upiTotalInr,
                            grandTotal = res.totals.grandTotalInr,
                            passengerCount = res.totals.passengersCount,
                            whatsappSummary = res.whatsappSummary,
                            lastTicketError = null,
                            snackbarMessage = "Added ₹${res.entryTotalInr} ($paymentMode)"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(lastTicketError = err.message ?: "Ticket save failed") }
                }
        }
    }

    private fun computeRemaining(hs: HandshakeData): Int {
        val fromExp = runCatching {
            val expMs = Instant.parse(hs.expiresAt).toEpochMilli()
            ceil((expMs - System.currentTimeMillis()) / 1000.0).toInt()
        }.getOrNull()
        return (fromExp ?: hs.remainingSeconds).coerceAtLeast(0)
    }

    private fun startRequestCountdownTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                _uiState.update { state ->
                    if (state.incomingRequests.isEmpty()) return@update state
                    val updated = state.incomingRequests
                        .map { it.copy(remainingSeconds = computeRemaining(it)) }
                        .filter { it.remainingSeconds > 0 }
                    state.copy(incomingRequests = updated)
                }
            }
        }
    }

    private fun playBeep() {
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP, 220)
            viewModelScope.launch {
                delay(300L)
                runCatching { tone.release() }
            }
        }
    }

    private fun decodeHandshake(env: WsEnvelope): HandshakeData? = runCatching {
        session.apiClient.json.decodeFromJsonElement<HandshakeData>(env.data)
    }.getOrNull()

    private fun handleWsEvent(env: WsEnvelope) {
        when (env.event) {
            "handshake.requested" -> {
                val hs = decodeHandshake(env) ?: return
                if (hs.initiatedBy == "rider") {
                    _uiState.update { state ->
                        if (state.incomingRequests.any { it.handshakeId == hs.handshakeId }) state
                        else state.copy(incomingRequests = state.incomingRequests + hs.copy(remainingSeconds = computeRemaining(hs)))
                    }
                    playBeep()
                }
            }
            "handshake.accepted" -> {
                val hs = decodeHandshake(env) ?: return
                _uiState.update { state ->
                    state.copy(
                        incomingRequests = state.incomingRequests.filterNot { it.handshakeId == hs.handshakeId },
                        activeAcceptedHandshakes = state.activeAcceptedHandshakes.filterNot { it.handshakeId == hs.handshakeId } + hs,
                        snackbarMessage = "Confirmed pickup: ${hs.riderDisplayName}"
                    )
                }
            }
            "handshake.rejected", "handshake.expired", "handshake.cancelled" -> {
                val hs = decodeHandshake(env) ?: return
                _uiState.update { state ->
                    state.copy(
                        incomingRequests = state.incomingRequests.filterNot { it.handshakeId == hs.handshakeId },
                        activeAcceptedHandshakes = state.activeAcceptedHandshakes.filterNot { it.handshakeId == hs.handshakeId },
                        snackbarMessage = hs.reason ?: "Request ${hs.status}: ${hs.riderDisplayName}"
                    )
                }
                refreshWaiting()
            }
            "handshake.completed" -> {
                val hs = decodeHandshake(env) ?: return
                _uiState.update { state ->
                    state.copy(
                        incomingRequests = state.incomingRequests.filterNot { it.handshakeId == hs.handshakeId },
                        activeAcceptedHandshakes = state.activeAcceptedHandshakes.filterNot { it.handshakeId == hs.handshakeId }
                    )
                }
                refreshWaiting()
            }
            "clusters.updated" -> {
                refreshWaiting()
            }
            "route.end_approaching" -> {
                val dist = env.data["distance_to_final_stop_km"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                val rev = env.data["reverse_route_id"]?.jsonPrimitive?.content
                _uiState.update {
                    it.copy(
                        endApproachingEvent = EndApproachingBanner(dist, rev)
                    )
                }
                playBeep()
            }
            "vehicle.status" -> {
                val tripId = env.data["trip_id"]?.jsonPrimitive?.content ?: return
                val cur = _uiState.value.activeTrip ?: return
                if (tripId != cur.tripId) return
                val seats = env.data["seats_available"]?.jsonPrimitive?.booleanOrNull
                val routeId = env.data["route_id"]?.jsonPrimitive?.content
                _uiState.update {
                    it.copy(
                        seatsAvailable = seats ?: it.seatsAvailable,
                        activeTrip = cur.copy(
                            seatsAvailable = seats ?: cur.seatsAvailable,
                            routeId = routeId ?: cur.routeId
                        )
                    )
                }
            }
        }
    }

    override fun onCleared() {
        tickerJob?.cancel()
        session.wsClient.disconnect()
        super.onCleared()
    }
}

class ConductorViewModelFactory(
    private val session: AppSessionHolder
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ConductorViewModel(session) as T
    }
}
