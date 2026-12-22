package com.blinkbus.app.ui.rider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.blinkbus.app.data.network.WsState
import com.blinkbus.app.data.repository.AppSessionHolder
import com.blinkbus.app.ui.strings.BlinkBusStrings
import com.blinkbus.app.ui.theme.AlertCrimson
import com.blinkbus.app.ui.theme.AmberCaution
import com.blinkbus.app.ui.theme.BrandPrimary
import com.blinkbus.app.ui.theme.SignalEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiderScreen(
    session: AppSessionHolder,
    onBack: () -> Unit
) {
    val vm: RiderViewModel = viewModel(factory = RiderViewModelFactory(session))
    val state by vm.uiState.collectAsState()
    val isHindi = session.language == "hi"
    val strings = remember(isHindi) { BlinkBusStrings(isHindi) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.consumeSnackbar()
    }

    val wsColor = when (state.wsState) {
        WsState.CONNECTED -> SignalEmerald
        WsState.CONNECTING, WsState.RECONNECTING -> AmberCaution
        WsState.DISCONNECTED -> AlertCrimson
    }
    val wsLabel = when (state.wsState) {
        WsState.CONNECTED -> strings.live
        WsState.CONNECTING -> "Connecting..."
        WsState.RECONNECTING -> "Reconnecting..."
        WsState.DISCONNECTED -> "Offline"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isHindi) "Blink Bus · यात्री" else "Blink Bus · Rider",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(wsColor)
                        )
                    }
                },
                actions = {
                    FilterChip(
                        selected = isHindi,
                        onClick = { session.language = if (isHindi) "en" else "hi" },
                        label = { Text(if (isHindi) "हिंदी" else "EN") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Top ~52% MapLibre map
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.52f)
            ) {
                RiderMapView(
                    routes = state.routes,
                    stops = state.availableStops,
                    selectedPickupStopId = state.selectedPickupStopId,
                    selectedDropStopId = state.selectedDropStopId,
                    matchedVehicles = state.matchedVehicles,
                    filteredVehicles = state.filteredOutVehicles,
                    showFiltered = state.showFilteredToggle,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(wsColor)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = wsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF0F172A)
                        )
                    }
                }
            }

            // Bottom ~48% scrollable control panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.48f)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    state.isTripCleared && state.activeHandshake != null -> {
                        BoardedCompletionCard(
                            vehicleCode = state.activeHandshake?.vehicleCode.orEmpty(),
                            strings = strings,
                            onNewSearch = vm::startNewSearch
                        )
                    }

                    state.isMatchedLocked && state.activeHandshake != null -> {
                        val hs = state.activeHandshake!!
                        val matched = state.matchedVehicles.firstOrNull { it.tripId == hs.tripId }
                        LockedConfirmedCard(
                            handshake = hs,
                            matchedVehicle = matched,
                            strings = strings,
                            onStillAtSpot = vm::confirmStillAtSpot,
                            onGotARide = vm::markGotARide
                        )
                    }

                    else -> {
                        // Pickup / Drop selectors
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StopDropdown(
                                label = strings.pickupStop,
                                stops = state.availableStops,
                                selectedStopId = state.selectedPickupStopId,
                                isHindi = isHindi,
                                onSelect = vm::selectPickupStop,
                                modifier = Modifier.weight(1f)
                            )
                            StopDropdown(
                                label = strings.dropStop,
                                stops = state.availableStops,
                                selectedStopId = state.selectedDropStopId,
                                isHindi = isHindi,
                                onSelect = vm::selectDropStop,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        state.errorMessage?.let { err ->
                            Text(
                                text = err,
                                color = AlertCrimson,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = vm::createOrUpdateSession,
                                enabled = !state.isLoading && state.availableStops.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                if (state.isLoading && state.riderSession == null) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text(
                                        text = if (state.riderSession == null) strings.findVehicles else strings.updateStops,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                            if (state.riderSession != null) {
                                OutlinedButton(
                                    onClick = vm::markGotARide,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(strings.gotARide, color = BrandPrimary)
                                }
                            }
                        }

                        // Pending 40s countdown card
                        if (state.activeHandshake?.status == "pending") {
                            PendingHandshakeCard(
                                handshake = state.activeHandshake!!,
                                countdownSeconds = state.countdownSeconds
                            )
                        }

                        if (state.riderSession != null) {
                            FilterSummaryBar(
                                summary = state.filteredOutSummary,
                                showFiltered = state.showFilteredToggle,
                                strings = strings,
                                onToggleShowFiltered = vm::toggleShowFiltered
                            )

                            if (state.matchedVehicles.isEmpty()) {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = strings.noVehiclesAhead,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else {
                                state.matchedVehicles.forEach { vehicle ->
                                    VehicleMatchCard(
                                        vehicle = vehicle,
                                        strings = strings,
                                        requestEnabled = state.activeHandshake?.status != "pending" && !state.isLoading,
                                        onRequestPickup = { vm.requestPickup(vehicle.tripId) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    state.incomingOffer?.let { offer ->
        IncomingOfferDialog(
            offer = offer,
            countdownSeconds = state.countdownSeconds,
            strings = strings,
            onAccept = { vm.respondToOffer(offer.handshakeId, "accept") },
            onReject = { vm.respondToOffer(offer.handshakeId, "reject") }
        )
    }
}
