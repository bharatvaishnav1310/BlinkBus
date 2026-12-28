package com.blinkbus.app.ui.bus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.mock.BookingKind
import com.blinkbus.app.data.mock.BookingStatus
import com.blinkbus.app.data.mock.BusStatus
import com.blinkbus.app.data.mock.DemoBooking
import com.blinkbus.app.data.mock.DemoBus
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkEmptyState
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkSecondaryButton
import com.blinkbus.app.ui.components.BlinkSectionHeader
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.DemoModePill
import com.blinkbus.app.ui.components.MapPoint
import com.blinkbus.app.ui.components.MapVehicleMarker
import com.blinkbus.app.ui.components.VectorCityMap
import com.blinkbus.app.ui.components.pressScale
import com.blinkbus.app.ui.theme.BlinkRadii
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusAmber
import com.blinkbus.app.ui.theme.StatusGreen
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft
import kotlinx.coroutines.delay

@Composable
fun FindBusScreen(
    onBack: () -> Unit,
    onSelectBusDetails: (String) -> Unit,
    onTrackBus: (String) -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val recents by MockRepository.recentSearches.collectAsState()
    var from by remember { mutableStateOf("Central Bus Stand") }
    var to by remember { mutableStateOf("Railway Station") }
    var date by remember { mutableStateOf("25 Dec 2026") }
    var passengers by remember { mutableIntStateOf(1) }
    var swapRot by remember { mutableStateOf(0f) }
    var showResults by remember { mutableStateOf(true) }

    val animRot by animateFloatAsState(swapRot, animationSpec = spring(dampingRatio = 0.72f, stiffness = 400f), label = "swap_rot")
    val matchingBuses = remember(buses, from, to) {
        val exact = buses.filter {
            (from.isBlank() || it.origin.contains(from, true) || it.stops.any { s -> s.name.contains(from, true) }) &&
                (to.isBlank() || it.destination.contains(to, true) || it.stops.any { s -> s.name.contains(to, true) })
        }
        if (exact.isNotEmpty()) exact else buses
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Find a Bus", subtitle = "Demo corridor schedules", onBack = onBack, trailing = { DemoModePill() })
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BlinkCard {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = from, onValueChange = { from = it },
                            label = { Text("From") }, singleLine = true,
                            shape = RoundedCornerShape(BlinkRadii.Input),
                            modifier = Modifier.fillMaxWidth().padding(end = 50.dp)
                        )
                        OutlinedTextField(
                            value = to, onValueChange = { to = it },
                            label = { Text("To") }, singleLine = true,
                            shape = RoundedCornerShape(BlinkRadii.Input),
                            modifier = Modifier.fillMaxWidth().padding(end = 50.dp)
                        )
                    }
                    Surface(
                        onClick = {
                            val tmp = from; from = to; to = tmp
                            swapRot += 180f
                        },
                        shape = CircleShape,
                        color = VibrantTealSoft,
                        border = BorderStroke(1.dp, VibrantTeal.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(42.dp)
                            .rotate(animRot)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.SwapVert, "Swap", tint = VibrantTeal)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = date, onValueChange = { date = it },
                        label = { Text("Travel Date") }, singleLine = true,
                        shape = RoundedCornerShape(BlinkRadii.Input),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(BlinkRadii.Input),
                        color = CloudGrey,
                        border = BorderStroke(1.dp, DividerSubtle),
                        modifier = Modifier.height(56.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            IconButton(onClick = { if (passengers > 1) passengers-- }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Remove, "Less", tint = MidnightNavy, modifier = Modifier.size(18.dp))
                            }
                            Text("$passengers", style = MaterialTheme.typography.titleSmall, color = MidnightNavy, modifier = Modifier.padding(horizontal = 6.dp))
                            IconButton(onClick = { if (passengers < 6) passengers++ }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Add, "More", tint = MidnightNavy, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                BlinkPrimaryButton(
                    text = "Search Buses",
                    onClick = {
                        if (from.isNotBlank() && to.isNotBlank()) {
                            MockRepository.addRecentSearch(from, to)
                        }
                        showResults = true
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (showResults) {
                BlinkSectionHeader("Available Buses (${matchingBuses.size})")
                if (matchingBuses.isEmpty()) {
                    BlinkEmptyState(
                        title = "No buses found for this search",
                        subtitle = "Try one of the popular demonstration corridors below.",
                        icon = Icons.Rounded.DirectionsBus
                    )
                } else {
                    matchingBuses.forEach { bus ->
                        BusResultCard(
                            bus = bus,
                            onViewRoute = { onTrackBus(bus.id) },
                            onSelectBus = { onSelectBusDetails(bus.id) }
                        )
                    }
                }
            }

            BlinkSectionHeader("Popular Demo Routes")
            MockRepository.popularRoutes.forEach { (rFrom, rTo) ->
                Surface(
                    onClick = { from = rFrom; to = rTo; showResults = true },
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.fillMaxWidth().pressScale(0.98f)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DirectionsBus, null, tint = VibrantTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("$rFrom → $rTo", style = MaterialTheme.typography.bodyMedium, color = MidnightNavy, modifier = Modifier.weight(1f))
                        Text("Demo", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }

            if (recents.isNotEmpty()) {
                BlinkSectionHeader("Recent Searches")
                recents.forEach { r ->
                    Text("• $r", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun BusResultCard(
    bus: DemoBus,
    onViewRoute: () -> Unit,
    onSelectBus: () -> Unit
) {
    val statusTone = when (bus.status) {
        BusStatus.ON_TIME -> BadgeTone.GREEN
        BusStatus.DELAYED -> BadgeTone.AMBER
        BusStatus.CANCELLED -> BadgeTone.RED
        BusStatus.NO_SIGNAL -> BadgeTone.NEUTRAL
    }
    val statusText = when (bus.status) {
        BusStatus.ON_TIME -> "On Time"
        BusStatus.DELAYED -> "Delayed"
        BusStatus.CANCELLED -> "Cancelled"
        BusStatus.NO_SIGNAL -> "No Live GPS"
    }

    BlinkCard(onClick = onSelectBus) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(bus.operator, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Text("${bus.busNumber} • ${bus.busType}", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
            }
            BlinkBadge(statusText, tone = statusTone)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(bus.departureTime, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Text(bus.origin, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(bus.duration, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(VibrantTeal.copy(alpha = 0.5f)))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(bus.arrivalTime, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Text(bus.destination, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = LightBlueGrey)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("₹${bus.fare}", style = MaterialTheme.typography.titleMedium, color = MidnightNavy, fontWeight = FontWeight.Bold)
                Text("${bus.availableSeats} seats left", style = MaterialTheme.typography.bodySmall, color = VibrantTeal)
            }
            BlinkSecondaryButton(text = "View Route", onClick = onViewRoute)
            Spacer(Modifier.width(8.dp))
            BlinkPrimaryButton(text = "Select Bus", onClick = onSelectBus, enabled = bus.status != BusStatus.CANCELLED)
        }
    }
}

@Composable
fun BusRouteDetailsScreen(
    busId: String,
    onBack: () -> Unit,
    onTrackLive: () -> Unit,
    onBookTicket: () -> Unit,
    onNotifyConductor: () -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "${bus.busNumber} Route", subtitle = bus.operator, onBack = onBack, trailing = { DemoModePill() })
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(shape = RoundedCornerShape(20.dp), color = MidnightNavy, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(bus.busType, style = MaterialTheme.typography.labelMedium, color = VibrantTeal)
                        Spacer(Modifier.weight(1f))
                        Text("${bus.availableSeats}/${bus.totalSeats} seats", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.8f))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("${bus.origin} → ${bus.destination}", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    Spacer(Modifier.height(4.dp))
                    Text("${bus.departureTime} – ${bus.arrivalTime} • ${bus.duration}", style = MaterialTheme.typography.bodySmall, color = PureWhite.copy(alpha = 0.78f))
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BlinkPrimaryButton(text = "Live Track", onClick = onTrackLive, modifier = Modifier.weight(1f))
                        BlinkSecondaryButton(text = "Notify Conductor", onClick = onNotifyConductor, borderColor = PureWhite.copy(alpha = 0.4f), modifier = Modifier.weight(1f))
                    }
                }
            }

            BlinkCard {
                Text("Route Timeline (Simulated)", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(14.dp))
                bus.stops.forEachIndexed { idx, stop ->
                    val completed = idx < bus.currentStopIndex
                    val isNext = idx == bus.currentStopIndex
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(28.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(if (isNext) 16.dp else 12.dp)
                                    .clip(CircleShape)
                                    .background(if (completed) VibrantTeal else PureWhite)
                                    .border(
                                        width = if (isNext) 3.dp else 2.dp,
                                        color = if (completed || isNext) VibrantTeal else DividerSubtle,
                                        shape = CircleShape
                                    )
                            )
                            if (idx < bus.stops.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(44.dp)
                                        .background(if (completed) VibrantTeal else LightBlueGrey)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f).padding(bottom = 12.dp)) {
                            Text(
                                stop.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                color = if (completed || isNext) MidnightNavy else TextSecondary
                            )
                            Text("Scheduled ${stop.scheduledTime} • Sim ${stop.simulatedTime}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        if (isNext) BlinkBadge("Next", tone = BadgeTone.TEAL)
                    }
                }
            }
        }

        // Fixed Bottom Booking Panel
        Surface(
            color = PureWhite,
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Fare per passenger", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("₹${bus.fare}", style = MaterialTheme.typography.headlineMedium, color = MidnightNavy)
                }
                BlinkPrimaryButton(text = "Book Ticket", onClick = onBookTicket)
            }
        }
    }
}

@Composable
fun LiveBusTrackingScreen(
    busId: String,
    onBack: () -> Unit,
    onNotifyConductor: () -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()
    var satellite by remember { mutableStateOf(false) }
    var sheetExpanded by remember { mutableStateOf(false) }

    // Controlled simulated movement ticks
    LaunchedEffect(bus.id) {
        while (true) {
            delay(2800)
            MockRepository.tickBusSimulation()
        }
    }

    val pt = bus.currentMapPoint()
    val busX by animateFloatAsState(pt.x, tween(1200), label = "bus_x")
    val busY by animateFloatAsState(pt.y, tween(1200), label = "bus_y")
    val sheetHeight by animateDpAsState(
        targetValue = if (sheetExpanded) 430.dp else 235.dp,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 340f),
        label = "sheet_h"
    )

    Box(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        if (bus.trackingAvailable) {
            VectorCityMap(
                routePoints = bus.routePoints,
                vehicles = listOf(MapVehicleMarker(bus.id, busX, busY, color = VibrantTeal, isBus = true, isSelected = true)),
                passengerLocation = MapPoint(0.49f, 0.49f),
                activeStopIndex = bus.currentStopIndex,
                satelliteTint = satellite,
                modifier = Modifier.fillMaxSize().padding(bottom = 190.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 220.dp)
                    .background(CloudGrey),
                contentAlignment = Alignment.Center
            ) {
                BlinkEmptyState(
                    title = "Live Location Unavailable",
                    subtitle = "No GPS signal is included for ${bus.busNumber} in the demo dataset. Showing scheduled timeline below.",
                    icon = Icons.Rounded.GpsOff
                )
            }
        }

        // Floating top controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(42.dp).clip(CircleShape).background(PureWhite)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MidnightNavy)
            }
            Spacer(Modifier.width(10.dp))
            Surface(shape = RoundedCornerShape(BlinkRadii.Pill), color = PureWhite, shadowElevation = 2.dp) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(bus.busNumber, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    Spacer(Modifier.width(8.dp))
                    DemoModePill("SIMULATED")
                }
            }
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = { satellite = !satellite },
                modifier = Modifier.size(42.dp).clip(CircleShape).background(PureWhite)
            ) {
                Icon(Icons.Rounded.Layers, "Layer", tint = if (satellite) VibrantTeal else MidnightNavy)
            }
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = { MockRepository.tickBusSimulation() },
                modifier = Modifier.size(42.dp).clip(CircleShape).background(PureWhite)
            ) {
                Icon(Icons.Rounded.MyLocation, "Recenter", tint = MidnightNavy)
            }
        }

        // Smooth Spring Bottom Information Sheet
        Surface(
            shape = RoundedCornerShape(topStart = BlinkRadii.SheetTop, topEnd = BlinkRadii.SheetTop),
            color = PureWhite,
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(sheetHeight)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(DividerSubtle)
                        .clickable { sheetExpanded = !sheetExpanded }
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Simulated ETA: ${bus.etaMinutes} min", style = MaterialTheme.typography.titleLarge, color = MidnightNavy)
                        Text("Simulated bus location • ${bus.lastSimulatedUpdate}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    IconButton(onClick = { sheetExpanded = !sheetExpanded }) {
                        Icon(
                            if (sheetExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                            "Expand", tint = MidnightNavy
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoMetric("Next Stop", bus.nextStopName, Modifier.weight(1f))
                    InfoMetric("Current", bus.currentLocationLabel, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                BlinkPrimaryButton(
                    text = "Notify Conductor at Stop",
                    icon = Icons.Rounded.NotificationsActive,
                    onClick = onNotifyConductor,
                    modifier = Modifier.fillMaxWidth()
                )
                AnimatedVisibility(visible = sheetExpanded) {
                    Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = LightBlueGrey)
                        Text("Full Route Stops", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                        bus.stops.forEachIndexed { idx, s ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(10.dp).clip(CircleShape)
                                        .background(if (idx <= bus.currentStopIndex) VibrantTeal else DividerSubtle)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(s.name, style = MaterialTheme.typography.bodyMedium, color = MidnightNavy, modifier = Modifier.weight(1f))
                                Text(s.simulatedTime, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(14.dp), color = CloudGrey, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MidnightNavy, maxLines = 1)
        }
    }
}

@Composable
fun SeatSelectionScreen(
    busId: String,
    onBack: () -> Unit,
    onContinue: (String, Int) -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()
    var selectedSeats by remember { mutableStateOf(setOf<Int>()) }
    var passengerCount by remember { mutableIntStateOf(1) }
    val totalFare = if (bus.supportsSeatMap) selectedSeats.size * bus.fare else passengerCount * bus.fare

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Select Seats", subtitle = "${bus.busNumber} • ₹${bus.fare}/seat", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (bus.supportsSeatMap) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    SeatLegend("Available", PureWhite, VibrantTeal)
                    SeatLegend("Selected", VibrantTeal, VibrantTeal)
                    SeatLegend("Occupied", LightBlueGrey, DividerSubtle)
                }
                BlinkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        BlinkBadge("Driver", tone = BadgeTone.NAVY)
                    }
                    Spacer(Modifier.height(14.dp))
                    val rows = (bus.totalSeats + 3) / 4
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        for (r in 0 until rows) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                for (c in 0 until 4) {
                                    if (c == 2) Spacer(Modifier.width(24.dp))
                                    val seatNo = r * 4 + c + 1
                                    if (seatNo <= bus.totalSeats) {
                                        val occupied = seatNo in bus.occupiedSeatNumbers
                                        val selected = seatNo in selectedSeats
                                        val bg by animateColorAsState(
                                            when {
                                                occupied -> LightBlueGrey
                                                selected -> VibrantTeal
                                                else -> PureWhite
                                            },
                                            label = "seat_$seatNo"
                                        )
                                        Surface(
                                            onClick = {
                                                if (!occupied) {
                                                    selectedSeats = if (selected) selectedSeats - seatNo else selectedSeats + seatNo
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = bg,
                                            border = BorderStroke(1.4.dp, if (occupied) DividerSubtle else VibrantTeal),
                                            modifier = Modifier.size(46.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    "$seatNo",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = when {
                                                        occupied -> TextMuted
                                                        selected -> PureWhite
                                                        else -> MidnightNavy
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                BlinkCard {
                    Text("Passenger-Count Booking", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    Text("This demo operator does not provide individual seat maps.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        BlinkSecondaryButton("-", onClick = { if (passengerCount > 1) passengerCount-- })
                        Text("$passengerCount passenger(s)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 20.dp))
                        BlinkSecondaryButton("+", onClick = { if (passengerCount < 6) passengerCount++ })
                    }
                }
            }
        }
        Surface(color = PureWhite, shadowElevation = 8.dp, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (bus.supportsSeatMap) "Seats: ${if (selectedSeats.isEmpty()) "None" else selectedSeats.sorted().joinToString()}"
                        else "$passengerCount Passenger(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text("₹$totalFare", style = MaterialTheme.typography.headlineMedium, color = MidnightNavy)
                }
                BlinkPrimaryButton(
                    text = "Continue",
                    enabled = !bus.supportsSeatMap || selectedSeats.isNotEmpty(),
                    onClick = {
                        val summary = if (bus.supportsSeatMap) "Seats ${selectedSeats.sorted().joinToString()}" else "$passengerCount Passenger(s)"
                        onContinue(summary, totalFare)
                    }
                )
            }
        }
    }
}

@Composable
private fun SeatLegend(label: String, fill: Color, stroke: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(fill).border(1.2.dp, stroke, RoundedCornerShape(4.dp)))
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
fun PaymentAndConfirmScreen(
    busId: String,
    seatSummary: String,
    fare: Int,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()
    val profile by MockRepository.userProfile.collectAsState()
    var passengerName by remember { mutableStateOf(profile.fullName) }
    var paymentMethod by remember { mutableStateOf("UPI (Simulated)") }
    var confirmedBookingId by remember { mutableStateOf<String?>(null) }

    if (confirmedBookingId != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CloudGrey)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier.size(80.dp).clip(CircleShape).background(StatusGreen.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = StatusGreen, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text("Booking Confirmed!", style = MaterialTheme.typography.headlineMedium, color = MidnightNavy)
            Text("Simulated demo ticket • No payment charged", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(20.dp))
            BlinkCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ID: $confirmedBookingId", style = MaterialTheme.typography.titleSmall, color = VibrantTeal)
                    Spacer(Modifier.weight(1f))
                    DemoModePill()
                }
                Spacer(Modifier.height(8.dp))
                Text("${bus.origin} → ${bus.destination}", style = MaterialTheme.typography.titleMedium, color = MidnightNavy)
                Text("${bus.operator} • ${bus.busNumber}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(12.dp))
                Text("Passenger: $passengerName • $seatSummary", style = MaterialTheme.typography.bodyMedium, color = MidnightNavy)
                Text("Departure: ${bus.departureTime} • Fare: ₹$fare", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(16.dp))
                // Drawn deterministic QR matrix placeholder
                Box(modifier = Modifier.align(Alignment.CenterHorizontally).size(120.dp).clip(RoundedCornerShape(12.dp)).background(CloudGrey).padding(12.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val grid = 9
                        val cell = size.width / grid
                        for (r in 0 until grid) {
                            for (c in 0 until grid) {
                                val draw = (r in 0..2 && c in 0..2) || (r in 0..2 && c in 6..8) || (r in 6..8 && c in 0..2) || ((r * 7 + c * 3) % 2 == 0)
                                if (draw) drawRect(MidnightNavy, Offset(c * cell, r * cell), Size(cell - 1f, cell - 1f))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Sample QR Ticket", style = MaterialTheme.typography.labelSmall, color = TextMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BlinkSecondaryButton("Download", icon = Icons.Rounded.Download, onClick = {}, modifier = Modifier.weight(1f))
                    BlinkSecondaryButton("Share", icon = Icons.Rounded.Share, onClick = {}, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(20.dp))
            BlinkPrimaryButton("Done", onClick = onDone, modifier = Modifier.fillMaxWidth())
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Checkout (Demo)", subtitle = "Simulated payment flow", onBack = onBack, trailing = { DemoModePill() })
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BlinkCard {
                Text("Passenger Details", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = passengerName, onValueChange = { passengerName = it },
                    label = { Text("Full Name") }, singleLine = true,
                    shape = RoundedCornerShape(BlinkRadii.Input), modifier = Modifier.fillMaxWidth()
                )
            }
            BlinkCard {
                Text("Journey Summary", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(6.dp))
                Text("${bus.origin} → ${bus.destination}", style = MaterialTheme.typography.bodyLarge, color = MidnightNavy)
                Text("${bus.busNumber} • $seatSummary • ${bus.departureTime}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = LightBlueGrey)
                Spacer(Modifier.height(10.dp))
                Row { Text("Total Fare (Demo)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f)); Text("₹$fare", style = MaterialTheme.typography.titleMedium, color = MidnightNavy) }
            }
            BlinkCard {
                Text("Payment Method (Simulated)", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(8.dp))
                listOf("UPI (Simulated)", "Demo Card (No Real Info)", "Wallet Balance (Demo)").forEach { method ->
                    val sel = method == paymentMethod
                    Surface(
                        onClick = { paymentMethod = method },
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) VibrantTealSoft else CloudGrey,
                        border = BorderStroke(1.dp, if (sel) VibrantTeal else DividerSubtle),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(method, style = MaterialTheme.typography.bodyMedium, color = MidnightNavy, modifier = Modifier.weight(1f))
                            if (sel) Icon(Icons.Rounded.CheckCircle, null, tint = VibrantTeal, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        Surface(color = PureWhite, shadowElevation = 8.dp) {
            BlinkPrimaryButton(
                text = "Pay Now (Demo ₹$fare)",
                enabled = passengerName.isNotBlank(),
                onClick = {
                    val id = "BB-${(10000..99999).random()}"
                    MockRepository.addBooking(
                        DemoBooking(
                            id = id, kind = BookingKind.BUS,
                            title = "${bus.origin} → ${bus.destination}",
                            subtitle = "${bus.operator} • ${bus.busNumber}",
                            date = "25 Dec 2026", time = "${bus.departureTime} – ${bus.arrivalTime}",
                            fare = fare, status = BookingStatus.UPCOMING, seatSummary = seatSummary,
                            passengerName = passengerName, busId = bus.id
                        )
                    )
                    confirmedBookingId = id
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
        }
    }
}

@Composable
fun PickupNotificationScreen(busId: String, onBack: () -> Unit) {
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()
    var selectedStop by remember { mutableStateOf(bus.nextStopName) }
    val stages = listOf("Notification Sent", "Acknowledged", "Bus Approaching", "Bus Arrived")
    var activeStage by remember { mutableIntStateOf(-1) }

    LaunchedEffect(activeStage) {
        if (activeStage in 0..2) {
            delay(1800)
            activeStage++
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Notify Conductor", subtitle = "${bus.busNumber} • Simulated alerts", onBack = onBack, trailing = { DemoModePill() })
        Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BlinkCard {
                Text("Select Authorised Boarding Stop", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(10.dp))
                bus.stops.forEach { stop ->
                    val sel = stop.name == selectedStop
                    Surface(
                        onClick = { selectedStop = stop.name },
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) VibrantTealSoft else CloudGrey,
                        border = BorderStroke(1.dp, if (sel) VibrantTeal else DividerSubtle),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(stop.name, style = MaterialTheme.typography.bodyMedium, color = MidnightNavy, modifier = Modifier.weight(1f))
                            if (sel) Icon(Icons.Rounded.CheckCircle, null, tint = VibrantTeal, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                BlinkPrimaryButton(
                    text = if (activeStage < 0) "Notify Conductor" else "Restart Demo Alert",
                    onClick = { activeStage = 0 },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (activeStage >= 0) {
                BlinkCard(modifier = Modifier.animateContentSize()) {
                    Text("Simulated Acknowledgement Status", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    Spacer(Modifier.height(12.dp))
                    stages.forEachIndexed { idx, label ->
                        val reached = idx <= activeStage
                        Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.CheckCircle, null,
                                tint = if (reached) StatusGreen else DividerSubtle,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (idx == activeStage) FontWeight.Bold else FontWeight.Normal,
                                color = if (reached) MidnightNavy else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

