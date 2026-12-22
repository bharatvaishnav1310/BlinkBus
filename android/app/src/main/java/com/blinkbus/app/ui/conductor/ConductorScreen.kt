package com.blinkbus.app.ui.conductor

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.blinkbus.app.data.network.WsState
import com.blinkbus.app.data.repository.AppSessionHolder
import com.blinkbus.app.ui.strings.BlinkBusStrings
import com.blinkbus.app.ui.theme.AlertCrimson
import com.blinkbus.app.ui.theme.AmberCaution
import com.blinkbus.app.ui.theme.BrandPrimary
import com.blinkbus.app.ui.theme.SignalEmerald
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConductorScreen(
    session: AppSessionHolder,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val vm: ConductorViewModel = viewModel(factory = ConductorViewModelFactory(session))
    val state by vm.uiState.collectAsState()
    val isHindi = session.language == "hi"
    val strings = remember(isHindi) { BlinkBusStrings(isHindi) }
    val snackbarHostState = remember { SnackbarHostState() }

    val permissionsToRequest = remember {
        buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val locOk = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        vm.updatePermissionState(locOk, context)
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        vm.updatePermissionState(granted, context)
    }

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
                            text = if (isHindi) "Blink Bus · कंडक्टर" else "Blink Bus · Conductor",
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
        },
        floatingActionButton = {
            if (state.activeTrip != null) {
                FloatingActionButton(
                    onClick = { vm.setHisabOpen(true) },
                    containerColor = BrandPrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = strings.hisab)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.activeTrip == null) {
                ConductorSetupCard(
                    state = state,
                    isHindi = isHindi,
                    strings = strings,
                    onSelectRoute = vm::selectRoute,
                    onVehicleCodeChange = vm::updateVehicleCode,
                    onOperatorNameChange = vm::updateOperatorName,
                    onToggleIndoorFallback = vm::toggleIndoorFallback,
                    onRequestPermissions = { permissionLauncher.launch(permissionsToRequest) },
                    onStartTrip = { vm.startTrip(context) }
                )
            } else {
                ConductorLiveHeader(
                    state = state,
                    strings = strings,
                    onToggleSeats = vm::toggleSeatsAvailable,
                    onOpenHisab = { vm.setHisabOpen(true) },
                    onEndTrip = { vm.endTrip(context) }
                )

                state.endApproachingEvent?.let { banner ->
                    EndOfRouteBanner(
                        banner = banner,
                        strings = strings,
                        onFlipReturn = vm::flipReturnRoute,
                        onEndTrip = { vm.endTrip(context) }
                    )
                }

                if (state.incomingRequests.isNotEmpty()) {
                    Text(
                        "${strings.incomingRequests} (${state.incomingRequests.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmberCaution
                    )
                    state.incomingRequests.forEach { hs ->
                        IncomingRequestCard(
                            handshake = hs,
                            strings = strings,
                            onAccept = { vm.respondRequest(hs.handshakeId, "accept") },
                            onReject = { vm.respondRequest(hs.handshakeId, "reject") }
                        )
                    }
                }

                if (state.activeAcceptedHandshakes.isNotEmpty()) {
                    Text(
                        "${strings.confirmedPickups} (${state.activeAcceptedHandshakes.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = SignalEmerald
                    )
                    state.activeAcceptedHandshakes.forEach { hs ->
                        ConfirmedPickupCard(
                            handshake = hs,
                            strings = strings,
                            onPickedUp = { vm.completeHandshake(hs.handshakeId, "boarded") },
                            onNoShow = { vm.completeHandshake(hs.handshakeId, "no_show") }
                        )
                    }
                }

                Text(
                    "${strings.waitingAhead} (${state.waitingRiders.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandPrimary
                )
                if (state.waitingRiders.isEmpty()) {
                    Text(
                        "No waiting riders strictly ahead on this route.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    state.waitingRiders.forEach { rider ->
                        WaitingRiderRow(
                            rider = rider,
                            strings = strings,
                            onSendOffer = { vm.sendOffer(rider.riderSessionId) }
                        )
                    }
                }
            }
        }
    }

    if (state.isHisabOpen) {
        HisabDrawerSheet(
            state = state,
            strings = strings,
            onDismiss = { vm.setHisabOpen(false) },
            onRecordTicket = vm::recordTicket,
            onCopiedMessage = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
            }
        )
    }
}
