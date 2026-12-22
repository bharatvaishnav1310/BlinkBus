package com.blinkbus.app.ui.cab

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.blinkbus.app.data.model.ClusterItem
import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.data.model.WsEnvelope
import com.blinkbus.app.data.repository.AppSessionHolder
import com.blinkbus.app.service.location.LocationTrackerState
import com.blinkbus.app.service.location.LocationTrackingService
import com.blinkbus.app.ui.conductor.EndApproachingBanner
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

class CabDriverViewModel(
    private val session: AppSessionHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CabDriverUiState(
            routes = session.routes,
            selectedRouteId = session.routes.firstOrNull()?.routeId.orEmpty(),
            operatorName = session.displayName.ifBlank { "Aravali Shared Cab" }
        )
    )
    val uiState: StateFlow<CabDriverUiState> = _uiState.asStateFlow()

    var onClusterAlert: ((ClusterItem) -> Unit)? = null
    var onUrgentAlert: ((String) -> Unit)? = null

    private var countdownJob: Job? = null
    private var lastClusterCounts: Map<String, Int> = emptyMap()

    init {
        observeFlows()
        loadRoutesIfNeeded()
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

    fun toggleVoiceMuted() {
        _uiState.update { it.copy(isVoiceMuted = !it.isVoiceMuted) }
    }

    fun setLastSpokenSummary(text: String) {
        _uiState.update { it.copy(lastSpokenSummary = text) }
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
                    errorMessage = "Grant location permission & enable GPS, or enable Indoor Demo Pin."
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
                vehicleType = "cab",
                operatorName = state.operatorName.trim().ifBlank { "Shared Cab" },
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
                        skippedClusterIds = emptySet(),
                        focusedClusterIndex = 0,
                        snackbarMessage = "Cab active: ${trip.vehicleCode}"
                    )
                }
                session.wsClient.connect("cab", trip.tripId)
                LocationTrackingService.start(
                    context = context.applicationContext,
                    tripId = trip.tripId,
                    vehicleRole = "cab",
                    fallbackLat = if (state.useIndoorFallbackPin) startStop?.lat else null,
                    fallbackLng = if (state.useIndoorFallbackPin) startStop?.lng else null
                )
                refreshClusters(announce = true)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Could not start cab trip"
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
                            skippedClusterIds = emptySet(),
                            focusedClusterIndex = 0,
                            snackbarMessage = "Flipped to ${updated.routeDisplayName}"
                        )
                    }
                    refreshClusters(announce = true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Flip failed") }
                }
        }
    }

    fun endTrip(context: Context) {
        val trip = _uiState.value.activeTrip ?: return
        viewModelScope.launch {
            stopCountdown()
            session.apiClient.updateTripStatus(trip.tripId, endTrip = true)
            LocationTrackingService.stop(context.applicationContext)
            session.wsClient.disconnect()
            lastClusterCounts = emptyMap()
            _uiState.update {
                it.copy(
                    activeTrip = null,
                    clusters = emptyList(),
                    skippedClusterIds = emptySet(),
                    focusedClusterIndex = 0,
                    incomingRequest = null,
                    activeAcceptedHandshakes = emptyList(),
                    endApproachingEvent = null,
                    lastSpokenSummary = "",
                    snackbarMessage = "Trip ended"
                )
            }
        }
    }

    fun refreshClusters(announce: Boolean = false) {
        val tripId = _uiState.value.activeTrip?.tripId ?: return
        viewModelScope.launch {
            session.apiClient.getWaiting(tripId)
                .onSuccess { resp ->
                    val newClusters = resp.clusters
                    val currentState = _uiState.value
                    // Only un-skip clusters that are newly added or whose waiting count changed
                    val stillSkipped = currentState.skippedClusterIds.filter { cid ->
                        val prevCount = lastClusterCounts[cid]
                        val cur = newClusters.firstOrNull { it.clusterId == cid }
                        cur != null && prevCount != null && cur.waitingCount == prevCount
                    }.toSet()
                    lastClusterCounts = newClusters.associate { it.clusterId to it.waitingCount }

                    _uiState.update {
                        val visibleCount = newClusters.count { c -> c.clusterId !in stillSkipped }
                        it.copy(
                            clusters = newClusters,
                            skippedClusterIds = stillSkipped,
                            focusedClusterIndex = if (visibleCount == 0) 0 else it.focusedClusterIndex.coerceIn(0, visibleCount - 1)
                        )
                    }
                    if (announce) {
                        _uiState.value.focusedCluster?.let { nearest ->
                            onClusterAlert?.invoke(nearest)
                        }
                    }
                }
        }
    }

    fun sendOfferToFocusedCluster() {
        val tripId = _uiState.value.activeTrip?.tripId ?: return
        val cluster = _uiState.value.focusedCluster ?: return
        val riderId = cluster.representativeRiderSessionId
        if (riderId.isBlank()) return
        viewModelScope.launch {
            session.apiClient.createHandshake(
                riderSessionId = riderId,
                tripId = tripId,
                initiatedBy = "vehicle"
            ).onSuccess {
                _uiState.update {
                    it.copy(snackbarMessage = "Offer sent near ${cluster.stopName}")
                }
                refreshClusters()
            }.onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "Offer failed") }
            }
        }
    }

    fun skipFocusedCluster() {
        val focused = _uiState.value.focusedCluster ?: return
        _uiState.update { state ->
            val updatedSkipped = state.skippedClusterIds + focused.clusterId
            val remaining = state.clusters.filterNot { it.clusterId in updatedSkipped }
            state.copy(
                skippedClusterIds = updatedSkipped,
                focusedClusterIndex = if (remaining.isEmpty()) 0 else state.focusedClusterIndex % remaining.size
            )
        }
    }

    fun respondRequest(handshakeId: String, decision: String) {
        viewModelScope.launch {
            session.apiClient.respondHandshake(
                handshakeId = handshakeId,
                actorRole = "cab",
                decision = decision
            ).onSuccess { hs ->
                stopCountdown()
                _uiState.update { state ->
                    val accepted = if (decision == "accept") {
                        state.activeAcceptedHandshakes.filterNot { it.handshakeId == handshakeId } + hs
                    } else {
                        state.activeAcceptedHandshakes
                    }
                    state.copy(
                        incomingRequest = null,
                        activeAcceptedHandshakes = accepted,
                        snackbarMessage = if (decision == "accept") "Accepted ${hs.riderDisplayName}" else "Skipped ${hs.riderDisplayName}"
                    )
                }
                refreshClusters()
            }.onFailure { err ->
                stopCountdown()
                _uiState.update {
                    it.copy(
                        incomingRequest = null,
                        snackbarMessage = err.message ?: "Could not respond"
                    )
                }
                refreshClusters()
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
                            snackbarMessage = if (outcome == "boarded") "Picked up ${hs.riderDisplayName}" else "Marked no-show"
                        )
                    }
                    refreshClusters()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Could not complete") }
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

    private fun startCountdown(hs: HandshakeData) {
        countdownJob?.cancel()
        _uiState.update { it.copy(countdownSeconds = computeRemaining(hs)) }
        countdownJob = viewModelScope.launch {
            while (isActive) {
                val rem = computeRemaining(hs)
                _uiState.update { it.copy(countdownSeconds = rem) }
                if (rem <= 0) break
                delay(1_000L)
            }
        }
    }

    private fun stopCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _uiState.update { it.copy(countdownSeconds = 0) }
    }

    private fun decodeHandshake(env: WsEnvelope): HandshakeData? = runCatching {
        session.apiClient.json.decodeFromJsonElement<HandshakeData>(env.data)
    }.getOrNull()

    private fun handleWsEvent(env: WsEnvelope) {
        when (env.event) {
            "clusters.updated" -> {
                refreshClusters(announce = true)
            }
            "handshake.requested" -> {
                val hs = decodeHandshake(env) ?: return
                if (hs.initiatedBy == "rider") {
                    _uiState.update { it.copy(incomingRequest = hs) }
                    startCountdown(hs)
                    val alert = if (session.language == "hi") {
                        "${hs.pickupStopName} से नया पिकअप अनुरोध"
                    } else {
                        "New pickup request at ${hs.pickupStopName}"
                    }
                    onUrgentAlert?.invoke(alert)
                }
            }
            "handshake.accepted" -> {
                val hs = decodeHandshake(env) ?: return
                stopCountdown()
                _uiState.update { state ->
                    state.copy(
                        incomingRequest = if (state.incomingRequest?.handshakeId == hs.handshakeId) null else state.incomingRequest,
                        activeAcceptedHandshakes = state.activeAcceptedHandshakes.filterNot { it.handshakeId == hs.handshakeId } + hs,
                        snackbarMessage = "Confirmed: ${hs.riderDisplayName}"
                    )
                }
            }
            "handshake.rejected", "handshake.expired", "handshake.cancelled" -> {
                val hs = decodeHandshake(env) ?: return
                stopCountdown()
                _uiState.update { state ->
                    state.copy(
                        incomingRequest = if (state.incomingRequest?.handshakeId == hs.handshakeId) null else state.incomingRequest,
                        activeAcceptedHandshakes = state.activeAcceptedHandshakes.filterNot { it.handshakeId == hs.handshakeId },
                        snackbarMessage = hs.reason ?: "Request ${hs.status}"
                    )
                }
                refreshClusters()
            }
            "handshake.completed" -> {
                val hs = decodeHandshake(env) ?: return
                stopCountdown()
                _uiState.update { state ->
                    state.copy(
                        incomingRequest = if (state.incomingRequest?.handshakeId == hs.handshakeId) null else state.incomingRequest,
                        activeAcceptedHandshakes = state.activeAcceptedHandshakes.filterNot { it.handshakeId == hs.handshakeId }
                    )
                }
                refreshClusters()
            }
            "route.end_approaching" -> {
                val dist = env.data["distance_to_final_stop_km"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                val rev = env.data["reverse_route_id"]?.jsonPrimitive?.content
                _uiState.update { it.copy(endApproachingEvent = EndApproachingBanner(dist, rev)) }
                val msg = if (session.language == "hi") {
                    "अंतिम स्टॉप पास है, वापसी रूट शुरू करें"
                } else {
                    "Approaching final stop — flip return route?"
                }
                onUrgentAlert?.invoke(msg)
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
        stopCountdown()
        session.wsClient.disconnect()
        super.onCleared()
    }
}

class CabDriverViewModelFactory(
    private val session: AppSessionHolder
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CabDriverViewModel(session) as T
    }
}
