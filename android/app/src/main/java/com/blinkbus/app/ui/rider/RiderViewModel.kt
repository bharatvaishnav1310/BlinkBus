package com.blinkbus.app.ui.rider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.data.model.RouteInfo
import com.blinkbus.app.data.model.StopInfo
import com.blinkbus.app.data.model.WsEnvelope
import com.blinkbus.app.data.repository.AppSessionHolder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.time.Instant
import kotlin.math.ceil

class RiderViewModel(
    private val session: AppSessionHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(RiderUiState(routes = session.routes))
    val uiState: StateFlow<RiderUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var pollingJob: Job? = null

    init {
        observeWebSocket()
        loadRoutesIfNeeded()
    }

    private fun observeWebSocket() {
        viewModelScope.launch {
            session.wsClient.connectionState.collect { wsState ->
                _uiState.update { it.copy(wsState = wsState) }
            }
        }
        viewModelScope.launch {
            session.wsClient.events.collect { envelope ->
                handleWsEvent(envelope)
            }
        }
    }

    private fun loadRoutesIfNeeded() {
        if (session.routes.isNotEmpty()) {
            applyLoadedRoutes(session.routes)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            session.apiClient.getRoutes()
                .onSuccess { resp ->
                    session.routes = resp.routes
                    applyLoadedRoutes(resp.routes)
                    _uiState.update { it.copy(isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Failed to load NH 58 routes"
                        )
                    }
                }
        }
    }

    private fun applyLoadedRoutes(routes: List<RouteInfo>) {
        val uniqueStops = LinkedHashMap<String, StopInfo>()
        routes.forEach { route ->
            route.stops.forEach { stop ->
                if (!uniqueStops.containsKey(stop.stopId)) {
                    uniqueStops[stop.stopId] = stop
                }
            }
        }
        val stopsList = uniqueStops.values.toList()
        val defaultPickup = when {
            uniqueStops.containsKey("stop_udr_city") -> "stop_udr_city"
            else -> stopsList.firstOrNull()?.stopId.orEmpty()
        }
        val defaultDrop = when {
            uniqueStops.containsKey("stop_nathdwara") -> "stop_nathdwara"
            stopsList.size > 1 -> stopsList.last().stopId
            else -> ""
        }
        _uiState.update { state ->
            state.copy(
                routes = routes,
                availableStops = stopsList,
                selectedPickupStopId = state.selectedPickupStopId.ifBlank { defaultPickup },
                selectedDropStopId = state.selectedDropStopId.ifBlank { defaultDrop }
            )
        }
    }

    fun selectPickupStop(stopId: String) {
        _uiState.update { it.copy(selectedPickupStopId = stopId, errorMessage = null) }
    }

    fun selectDropStop(stopId: String) {
        _uiState.update { it.copy(selectedDropStopId = stopId, errorMessage = null) }
    }

    fun toggleShowFiltered(enabled: Boolean) {
        _uiState.update { it.copy(showFilteredToggle = enabled) }
        if (_uiState.value.riderSession != null) {
            refreshMatches()
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun createOrUpdateSession() {
        val state = _uiState.value
        val pickup = state.selectedPickupStopId
        val drop = state.selectedDropStopId
        if (pickup.isBlank() || drop.isBlank() || pickup == drop) {
            _uiState.update {
                it.copy(
                    errorMessage = if (session.language == "hi") {
                        "पिकअप और ड्रॉप स्टॉप अलग होने चाहिए"
                    } else {
                        "Pickup and drop stops must be different"
                    }
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val existing = state.riderSession
            val result = if (existing == null || state.isTripCleared) {
                session.apiClient.createRiderSession(
                    displayName = session.displayName.ifBlank { "Rider" },
                    pickupStopId = pickup,
                    dropStopId = drop
                )
            } else {
                session.apiClient.updateRiderSession(
                    riderSessionId = existing.riderSessionId,
                    pickupStopId = pickup,
                    dropStopId = drop,
                    stillAtSpot = true,
                    gotARide = false
                )
            }

            result.onSuccess { rider ->
                _uiState.update {
                    it.copy(
                        riderSession = rider,
                        isLoading = false,
                        isTripCleared = false,
                        errorMessage = null,
                        snackbarMessage = if (existing == null) "Searching approaching vehicles" else "Stops updated"
                    )
                }
                session.wsClient.connect("rider", rider.riderSessionId)
                startSafetyPolling()
                refreshMatches()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Could not start rider session"
                    )
                }
            }
        }
    }

    private fun startSafetyPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(10_000L)
                val s = _uiState.value
                if (s.riderSession != null && !s.isTripCleared) {
                    refreshMatches()
                }
            }
        }
    }

    fun refreshMatches() {
        val riderId = _uiState.value.riderSession?.riderSessionId ?: return
        val includeFiltered = _uiState.value.showFilteredToggle
        viewModelScope.launch {
            session.apiClient.matchVehicles(riderId, includeFiltered = includeFiltered)
                .onSuccess { resp ->
                    val excluded = _uiState.value.locallyExcludedTripIds
                    val filteredMatched = resp.matchedVehicles.filterNot { it.tripId in excluded }
                    _uiState.update {
                        it.copy(
                            matchedVehicles = filteredMatched,
                            filteredOutSummary = resp.filteredOutSummary,
                            filteredOutVehicles = if (includeFiltered) resp.filteredOutVehicles else emptyList(),
                            errorMessage = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "Match refresh failed")
                    }
                }
        }
    }

    fun requestPickup(tripId: String) {
        val riderId = _uiState.value.riderSession?.riderSessionId ?: return
        if (_uiState.value.isMatchedLocked) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            session.apiClient.createHandshake(
                riderSessionId = riderId,
                tripId = tripId,
                initiatedBy = "rider"
            ).onSuccess { hs ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        activeHandshake = hs,
                        snackbarMessage = "Pickup request sent to ${hs.vehicleCode}"
                    )
                }
                startCountdown(hs)
                refreshMatches()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        snackbarMessage = err.message ?: "Could not request pickup"
                    )
                }
                refreshMatches()
            }
        }
    }

    fun respondToOffer(handshakeId: String, decision: String) {
        val offer = _uiState.value.incomingOffer
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            session.apiClient.respondHandshake(
                handshakeId = handshakeId,
                actorRole = "rider",
                decision = decision
            ).onSuccess { hs ->
                if (decision == "accept") {
                    stopCountdown()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            incomingOffer = null,
                            activeHandshake = hs,
                            isMatchedLocked = true,
                            snackbarMessage = "Confirmed with ${hs.vehicleCode}"
                        )
                    }
                } else {
                    stopCountdown()
                    val excludedTrip = offer?.tripId ?: hs.tripId
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            incomingOffer = null,
                            activeHandshake = null,
                            locallyExcludedTripIds = it.locallyExcludedTripIds + excludedTrip,
                            snackbarMessage = "Offer rejected — ${hs.vehicleCode} hidden"
                        )
                    }
                }
                refreshMatches()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        incomingOffer = null,
                        snackbarMessage = err.message ?: "Could not respond to offer"
                    )
                }
                refreshMatches()
            }
        }
    }

    fun confirmStillAtSpot() {
        val riderId = _uiState.value.riderSession?.riderSessionId ?: return
        viewModelScope.launch {
            session.apiClient.updateRiderSession(
                riderSessionId = riderId,
                stillAtSpot = true
            ).onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        riderSession = updated,
                        snackbarMessage = if (session.language == "hi") {
                            "पुष्टि हुई — आप अभी स्टॉप पर हैं"
                        } else {
                            "Confirmed — still waiting at pickup"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = err.message ?: "Update failed")
                }
            }
        }
    }

    fun markGotARide() {
        val riderId = _uiState.value.riderSession?.riderSessionId ?: return
        viewModelScope.launch {
            stopCountdown()
            pollingJob?.cancel()
            session.apiClient.updateRiderSession(
                riderSessionId = riderId,
                gotARide = true
            ).onSuccess {
                session.wsClient.disconnect()
                _uiState.update {
                    it.copy(
                        riderSession = null,
                        matchedVehicles = emptyList(),
                        filteredOutVehicles = emptyList(),
                        activeHandshake = null,
                        incomingOffer = null,
                        countdownSeconds = 0,
                        isMatchedLocked = false,
                        isTripCleared = false,
                        locallyExcludedTripIds = emptySet(),
                        snackbarMessage = if (session.language == "hi") {
                            "गाड़ी मिल गई — सुरक्षित यात्रा करें!"
                        } else {
                            "Marked got a ride — have a safe trip!"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = err.message ?: "Could not update status")
                }
            }
        }
    }

    fun startNewSearch() {
        stopCountdown()
        pollingJob?.cancel()
        session.wsClient.disconnect()
        _uiState.update {
            it.copy(
                riderSession = null,
                matchedVehicles = emptyList(),
                filteredOutVehicles = emptyList(),
                activeHandshake = null,
                incomingOffer = null,
                countdownSeconds = 0,
                isMatchedLocked = false,
                isTripCleared = false,
                locallyExcludedTripIds = emptySet(),
                errorMessage = null
            )
        }
    }

    private fun computeRemainingSeconds(hs: HandshakeData): Int {
        val fromExpires = runCatching {
            val expMs = Instant.parse(hs.expiresAt).toEpochMilli()
            val delta = (expMs - System.currentTimeMillis()) / 1000.0
            ceil(delta).toInt()
        }.getOrNull()
        return (fromExpires ?: hs.remainingSeconds).coerceAtLeast(0)
    }

    private fun startCountdown(hs: HandshakeData) {
        countdownJob?.cancel()
        _uiState.update { it.copy(countdownSeconds = computeRemainingSeconds(hs)) }
        countdownJob = viewModelScope.launch {
            while (isActive) {
                val rem = computeRemainingSeconds(hs)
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

    private fun decodeHandshake(envelope: WsEnvelope): HandshakeData? = runCatching {
        session.apiClient.json.decodeFromJsonElement<HandshakeData>(envelope.data)
    }.getOrNull()

    private fun handleWsEvent(envelope: WsEnvelope) {
        when (envelope.event) {
            "vehicle.moved" -> {
                val tripId = envelope.data["trip_id"]?.jsonPrimitive?.content ?: return
                val lat = envelope.data["lat"]?.jsonPrimitive?.doubleOrNull ?: return
                val lng = envelope.data["lng"]?.jsonPrimitive?.doubleOrNull ?: return
                val speed = envelope.data["speed_kmh"]?.jsonPrimitive?.doubleOrNull
                val freshness = envelope.data["freshness"]?.jsonPrimitive?.content
                _uiState.update { state ->
                    state.copy(
                        matchedVehicles = state.matchedVehicles.map { v ->
                            if (v.tripId == tripId) {
                                v.copy(
                                    lat = lat,
                                    lng = lng,
                                    speedKmh = speed ?: v.speedKmh,
                                    freshness = freshness ?: v.freshness
                                )
                            } else v
                        },
                        filteredOutVehicles = state.filteredOutVehicles.map { f ->
                            if (f.tripId == tripId) {
                                f.copy(
                                    lat = lat,
                                    lng = lng,
                                    freshness = freshness ?: f.freshness
                                )
                            } else f
                        }
                    )
                }
            }

            "vehicle.status" -> {
                refreshMatches()
            }

            "handshake.requested" -> {
                val hs = decodeHandshake(envelope) ?: return
                if (hs.initiatedBy == "vehicle" && !_uiState.value.isMatchedLocked) {
                    _uiState.update { it.copy(incomingOffer = hs) }
                    startCountdown(hs)
                }
            }

            "handshake.accepted" -> {
                val hs = decodeHandshake(envelope) ?: return
                stopCountdown()
                _uiState.update {
                    it.copy(
                        activeHandshake = hs,
                        incomingOffer = null,
                        isMatchedLocked = true,
                        snackbarMessage = "Accepted — ${hs.vehicleCode} is on the way"
                    )
                }
                refreshMatches()
            }

            "handshake.rejected" -> {
                val hs = decodeHandshake(envelope) ?: return
                stopCountdown()
                _uiState.update {
                    it.copy(
                        activeHandshake = null,
                        incomingOffer = null,
                        locallyExcludedTripIds = it.locallyExcludedTripIds + hs.tripId,
                        snackbarMessage = "${hs.vehicleCode} declined — showing other vehicles"
                    )
                }
                refreshMatches()
            }

            "handshake.expired" -> {
                val hs = decodeHandshake(envelope)
                stopCountdown()
                _uiState.update {
                    it.copy(
                        activeHandshake = null,
                        incomingOffer = null,
                        snackbarMessage = hs?.let { h -> "Request to ${h.vehicleCode} expired (40s)" }
                            ?: "Pickup request expired"
                    )
                }
                refreshMatches()
            }

            "handshake.cancelled" -> {
                val hs = decodeHandshake(envelope)
                stopCountdown()
                _uiState.update {
                    it.copy(
                        activeHandshake = null,
                        incomingOffer = null,
                        isMatchedLocked = false,
                        snackbarMessage = hs?.reason ?: "Handshake cancelled"
                    )
                }
                refreshMatches()
            }

            "handshake.completed" -> {
                val hs = decodeHandshake(envelope) ?: return
                stopCountdown()
                if (hs.outcome == "boarded") {
                    pollingJob?.cancel()
                    _uiState.update {
                        it.copy(
                            activeHandshake = hs,
                            incomingOffer = null,
                            isMatchedLocked = false,
                            isTripCleared = true,
                            snackbarMessage = "Boarded ${hs.vehicleCode} — safe journey!"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            activeHandshake = null,
                            incomingOffer = null,
                            isMatchedLocked = false,
                            snackbarMessage = "Marked no-show — finding other vehicles"
                        )
                    }
                    refreshMatches()
                }
            }
        }
    }

    override fun onCleared() {
        stopCountdown()
        pollingJob?.cancel()
        session.wsClient.disconnect()
        super.onCleared()
    }
}

class RiderViewModelFactory(
    private val session: AppSessionHolder
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RiderViewModel(session) as T
    }
}
