package com.blinkbus.app.ui.cab

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.view.WindowManager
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.blinkbus.app.ui.theme.BlinkBusDarkTheme
import com.blinkbus.app.ui.theme.SignalEmerald
import com.blinkbus.app.ui.theme.SurfaceCabCard
import com.blinkbus.app.ui.theme.SurfaceCabDark
import com.blinkbus.app.ui.theme.TextCabMuted
import com.blinkbus.app.ui.theme.TextCabPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CabDriverScreen(
    session: AppSessionHolder,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val vm: CabDriverViewModel = viewModel(factory = CabDriverViewModelFactory(session))
    val state by vm.uiState.collectAsState()
    val isHindi = session.language == "hi"
    val strings = remember(isHindi) { BlinkBusStrings(isHindi) }
    val snackbarHostState = remember { SnackbarHostState() }
    val voiceHelper = remember { CabVoiceHelper(context) }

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

    // Bind TTS callbacks & clean shutdown
    DisposableEffect(voiceHelper, isHindi) {
        vm.onClusterAlert = { cluster ->
            val spoken = voiceHelper.announceCluster(cluster, session.language)
            if (spoken != null) vm.setLastSpokenSummary(spoken)
        }
        vm.onUrgentAlert = { msg ->
            voiceHelper.announceUrgent(msg, session.language)
            vm.setLastSpokenSummary(msg)
        }
        onDispose {
            vm.onClusterAlert = null
            vm.onUrgentAlert = null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceHelper.shutdown()
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(state.isVoiceMuted) {
        voiceHelper.setMuted(state.isVoiceMuted)
    }

    LaunchedEffect(state.activeTrip != null) {
        if (state.activeTrip != null) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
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

    BlinkBusDarkTheme {
        Scaffold(
            containerColor = SurfaceCabDark,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SurfaceCabCard,
                        titleContentColor = TextCabPrimary,
                        navigationIconContentColor = TextCabPrimary
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(strings.cabHudTitle, style = MaterialTheme.typography.titleMedium)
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
                        IconButton(onClick = vm::toggleVoiceMuted) {
                            Icon(
                                imageVector = if (state.isVoiceMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (state.isVoiceMuted) strings.voiceMuted else strings.voiceOn,
                                tint = if (state.isVoiceMuted) TextCabMuted else SignalEmerald
                            )
                        }
                        FilterChip(
                            selected = isHindi,
                            onClick = { session.language = if (isHindi) "en" else "hi" },
                            label = { Text(if (isHindi) "हिंदी" else "EN") }
                        )
                        if (state.activeTrip != null) {
                            TextButton(onClick = { vm.endTrip(context) }) {
                                Text(strings.endTrip, color = Color(0xFFFCA5A5))
                            }
                        }
                    }
                )
            }
        ) { padding ->
            if (state.activeTrip == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    CabSetupCard(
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
                }
            } else {
                val activeRoute = state.routes.firstOrNull { it.routeId == state.activeTrip?.routeId }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    // Upper Dark MapLibre Map with 250 m cluster count bubbles
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        CabMapView(
                            activeRoute = activeRoute,
                            cabLocation = state.locationSnapshot,
                            clusters = state.visibleClusters,
                            focusedClusterId = state.focusedCluster?.clusterId,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            CabStatusStrip(
                                state = state,
                                strings = strings,
                                onToggleSeats = vm::toggleSeatsAvailable,
                                onFlipReturn = vm::flipReturnRoute,
                                onEndTrip = { vm.endTrip(context) }
                            )
                        }
                    }

                    // Oversized Bottom Thumb-Zone HUD
                    Surface(
                        color = SurfaceCabCard,
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        tonalElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            when {
                                state.incomingRequest != null -> {
                                    CabIncomingRequestPanel(
                                        handshake = state.incomingRequest!!,
                                        countdownSeconds = state.countdownSeconds,
                                        strings = strings,
                                        onAccept = { vm.respondRequest(state.incomingRequest!!.handshakeId, "accept") },
                                        onReject = { vm.respondRequest(state.incomingRequest!!.handshakeId, "reject") }
                                    )
                                }

                                state.activeAcceptedHandshakes.isNotEmpty() -> {
                                    val hs = state.activeAcceptedHandshakes.first()
                                    CabAcceptedPanel(
                                        handshake = hs,
                                        strings = strings,
                                        onPickedUp = { vm.completeHandshake(hs.handshakeId, "boarded") },
                                        onNoShow = { vm.completeHandshake(hs.handshakeId, "no_show") }
                                    )
                                }

                                state.focusedCluster != null -> {
                                    CabClusterPanel(
                                        cluster = state.focusedCluster!!,
                                        lastSpoken = state.lastSpokenSummary,
                                        strings = strings,
                                        onSendOffer = vm::sendOfferToFocusedCluster,
                                        onSkip = vm::skipFocusedCluster
                                    )
                                }

                                else -> {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = SurfaceCabDark),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                strings.noClustersAhead,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = TextCabMuted,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Button(
                                                onClick = { vm.refreshClusters(announce = false) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                                                modifier = Modifier.heightIn(min = 52.dp)
                                            ) {
                                                Text(strings.refresh)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
