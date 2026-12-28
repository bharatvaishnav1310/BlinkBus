package com.blinkbus.app.ui.ride

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.mock.BookingKind
import com.blinkbus.app.data.mock.BookingStatus
import com.blinkbus.app.data.mock.DemoBooking
import com.blinkbus.app.data.mock.DemoCabDriver
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.data.mock.RideRequestState
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkMotion
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkSecondaryButton
import com.blinkbus.app.ui.components.BlinkSegmentedTabs
import com.blinkbus.app.ui.components.DemoModePill
import com.blinkbus.app.ui.components.InitialsAvatar
import com.blinkbus.app.ui.components.MapPoint
import com.blinkbus.app.ui.components.MapVehicleMarker
import com.blinkbus.app.ui.components.VectorCityMap
import com.blinkbus.app.ui.theme.BlinkRadii
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusGreen
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft
import com.blinkbus.app.ui.theme.WarmAmber
import kotlinx.coroutines.delay

@Composable
fun BlinkRideScreen(
    onBack: () -> Unit,
    onMessageDriver: () -> Unit,
    onCallDriver: () -> Unit
) {
    val drivers by MockRepository.cabDrivers.collectAsState()
    val requestState by MockRepository.rideRequestState.collectAsState()
    var pickup by remember { mutableStateOf("City Centre") }
    var destination by remember { mutableStateOf("Airport") }
    var tab by remember { mutableIntStateOf(0) } // 0 = On Your Route, 1 = All Available Cabs
    var selectedDriver by remember { mutableStateOf<DemoCabDriver?>(null) }

    val filteredDrivers = remember(drivers, tab) {
        if (tab == 0) drivers.filter { it.isOnUserRoute } else drivers
    }

    LaunchedEffect(requestState) {
        if (requestState == RideRequestState.WAITING) {
            delay(2600)
            MockRepository.setRideRequestState(RideRequestState.ACCEPTED)
            selectedDriver?.let { d ->
                MockRepository.addBooking(
                    DemoBooking(
                        id = "BR-${(10000..99999).random()}",
                        kind = BookingKind.BLINK_RIDE,
                        title = "$pickup → $destination",
                        subtitle = "${if (d.isOnUserRoute) "Shared Route Match" else "Standard Cab"} • ${d.name}",
                        date = "25 Dec 2026",
                        time = "${d.pickupEtaMinutes} min ETA",
                        fare = d.estimatedFare,
                        status = BookingStatus.UPCOMING,
                        seatSummary = "1 seat"
                    )
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        // Full-screen map background
        val activeRoute = selectedDriver?.routePoints ?: listOf(MapPoint(0.24f, 0.62f), MapPoint(0.49f, 0.49f), MapPoint(0.84f, 0.22f))
        val markers = drivers.map { d ->
            MapVehicleMarker(
                id = d.id, x = d.mapX, y = d.mapY,
                color = if (d.isOnUserRoute) VibrantTeal else MidnightNavy,
                isBus = false,
                isSelected = selectedDriver?.id == d.id
            )
        }
        VectorCityMap(
            routePoints = activeRoute,
            vehicles = markers,
            passengerLocation = MapPoint(0.49f, 0.49f),
            modifier = Modifier.fillMaxSize().padding(bottom = 260.dp)
        )

        // Top Floating Search Panel
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        if (selectedDriver != null && requestState == RideRequestState.IDLE) selectedDriver = null
                        else {
                            MockRepository.setRideRequestState(RideRequestState.IDLE)
                            onBack()
                        }
                    }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MidnightNavy)
                    }
                    Text("Blink Ride", style = MaterialTheme.typography.titleMedium, color = MidnightNavy, modifier = Modifier.weight(1f))
                    DemoModePill("DEMO DRIVERS")
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = pickup, onValueChange = { pickup = it },
                            label = { Text("Pickup") }, singleLine = true,
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = destination, onValueChange = { destination = it },
                            label = { Text("Destination") }, singleLine = true,
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Surface(
                        onClick = { val t = pickup; pickup = destination; destination = t },
                        shape = CircleShape, color = VibrantTealSoft, modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.SwapVert, "Swap", tint = VibrantTeal)
                        }
                    }
                }
            }
        }

        // Bottom Booking Panel
        Surface(
            shape = RoundedCornerShape(topStart = BlinkRadii.SheetTop, topEnd = BlinkRadii.SheetTop),
            color = PureWhite,
            shadowElevation = 14.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(370.dp)
        ) {
            AnimatedContent(
                targetState = Triple(selectedDriver?.id, requestState, tab),
                transitionSpec = { BlinkMotion.expandFromBottom() },
                label = "ride_panel"
            ) { (_, state, currentTab) ->
                val d = selectedDriver
                when {
                    d != null && state == RideRequestState.WAITING -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = VibrantTeal)
                            Spacer(Modifier.height(16.dp))
                            Text("Waiting for ${d.name}...", style = MaterialTheme.typography.titleMedium, color = MidnightNavy)
                            Text("A ride is only confirmed after the simulated driver accepts.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(Modifier.height(20.dp))
                            BlinkSecondaryButton("Cancel Request", onClick = { MockRepository.setRideRequestState(RideRequestState.IDLE) })
                        }
                    }
                    d != null && state == RideRequestState.ACCEPTED -> {
                        Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BlinkBadge("Driver Accepted (Simulated)", tone = BadgeTone.GREEN, icon = Icons.Rounded.CheckCircle)
                                Spacer(Modifier.weight(1f))
                                Text("ETA ${d.pickupEtaMinutes}m", style = MaterialTheme.typography.titleSmall, color = VibrantTeal)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                InitialsAvatar(d.initials, size = 50.dp, backgroundColor = MidnightNavy, textColor = PureWhite)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(d.name, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                                    Text("${d.vehicleModel} • ${d.registrationMasked}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Text("₹${d.estimatedFare}", style = MaterialTheme.typography.titleMedium, color = MidnightNavy)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BlinkPrimaryButton("Call", icon = Icons.Rounded.Call, onClick = onCallDriver, modifier = Modifier.weight(1f))
                                BlinkSecondaryButton("Message", icon = Icons.Rounded.Message, onClick = onMessageDriver, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BlinkSecondaryButton("Share Trip", icon = Icons.Rounded.Share, onClick = {}, modifier = Modifier.weight(1f))
                                BlinkSecondaryButton(
                                    "Cancel", contentColor = StatusRed, borderColor = StatusRed.copy(alpha = 0.4f),
                                    onClick = { MockRepository.setRideRequestState(RideRequestState.IDLE); selectedDriver = null },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text("Demonstration driver only — not a real commercial cab.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                    d != null -> {
                        // Driver Route Preview
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BlinkBadge(
                                    if (d.isOnUserRoute) "${d.routeOverlapPercent}% Route Overlap" else "Direct Available Cab",
                                    tone = if (d.isOnUserRoute) BadgeTone.TEAL else BadgeTone.NAVY
                                )
                                Spacer(Modifier.weight(1f))
                                Text("Detour +${d.detourMinutes}m", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                InitialsAvatar(d.initials, size = 48.dp, backgroundColor = VibrantTealSoft, textColor = MidnightNavy)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(d.name, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.Rounded.Verified, null, tint = VibrantTeal, modifier = Modifier.size(16.dp))
                                    }
                                    Text("${d.vehicleModel} • ${d.registrationMasked}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("₹${d.estimatedFare}", style = MaterialTheme.typography.titleMedium, color = MidnightNavy)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Star, null, tint = WarmAmber, modifier = Modifier.size(14.dp))
                                        Text("${d.rating}", style = MaterialTheme.typography.labelSmall, color = MidnightNavy)
                                    }
                                }
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = CloudGrey, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Driver route: ${d.routeOrigin} → ${d.routeDestination}", style = MaterialTheme.typography.bodySmall, color = MidnightNavy)
                                    Text("${d.seatsAvailable} seats available • Pickup in ~${d.pickupEtaMinutes} min", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BlinkSecondaryButton("Back", onClick = { selectedDriver = null }, modifier = Modifier.weight(0.4f))
                                BlinkPrimaryButton("Request Ride", onClick = { MockRepository.setRideRequestState(RideRequestState.WAITING) }, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    else -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BlinkSegmentedTabs(
                                tabs = listOf("On Your Route", "All Available Cabs"),
                                selectedIndex = currentTab,
                                onSelect = { tab = it }
                            )
                            Column(
                                modifier = Modifier.verticalScroll(rememberScrollState()).animateContentSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                filteredDrivers.forEach { driver ->
                                    BlinkCard(
                                        onClick = { selectedDriver = driver },
                                        contentPadding = PaddingValues(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            InitialsAvatar(driver.initials, size = 44.dp, backgroundColor = if (driver.isOnUserRoute) VibrantTealSoft else LightBlueGrey)
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(driver.name, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                                                    Spacer(Modifier.width(6.dp))
                                                    if (driver.isOnUserRoute) BlinkBadge("${driver.routeOverlapPercent}% match", tone = BadgeTone.TEAL)
                                                }
                                                Text("${driver.vehicleModel} • ${driver.pickupEtaMinutes}m pickup", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                                Text(
                                                    if (driver.isOnUserRoute) "Detour +${driver.detourMinutes}m • ${driver.seatsAvailable} seats"
                                                    else "${driver.currentLocation} • Standard fare",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMuted
                                                )
                                            }
                                            Text("₹${driver.estimatedFare}", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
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

