package com.blinkbus.app.ui.cab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.model.ClusterItem
import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.ui.conductor.EndApproachingBanner
import com.blinkbus.app.ui.strings.BlinkBusStrings
import com.blinkbus.app.ui.theme.AlertCrimson
import com.blinkbus.app.ui.theme.AmberCaution
import com.blinkbus.app.ui.theme.BorderDark
import com.blinkbus.app.ui.theme.SignalEmerald
import com.blinkbus.app.ui.theme.SurfaceCabCard
import com.blinkbus.app.ui.theme.TextCabMuted
import com.blinkbus.app.ui.theme.TextCabPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CabSetupCard(
    state: CabDriverUiState,
    isHindi: Boolean,
    strings: BlinkBusStrings,
    onSelectRoute: (String) -> Unit,
    onVehicleCodeChange: (String) -> Unit,
    onOperatorNameChange: (String) -> Unit,
    onToggleIndoorFallback: (Boolean) -> Unit,
    onRequestPermissions: () -> Unit,
    onStartTrip: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedRoute = state.routes.firstOrNull { it.routeId == state.selectedRouteId }
    val routeDisplay = selectedRoute?.let {
        if (isHindi && it.displayNameHi.isNotBlank()) it.displayNameHi else it.displayName
    }.orEmpty()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCabCard),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = routeDisplay,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(strings.routeLabel) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    state.routes.forEach { route ->
                        val title = if (isHindi && route.displayNameHi.isNotBlank()) route.displayNameHi else route.displayName
                        DropdownMenuItem(
                            text = { Text("$title · ${route.variantLabel}") },
                            onClick = {
                                onSelectRoute(route.routeId)
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.vehicleCode,
                onValueChange = onVehicleCodeChange,
                label = { Text(strings.vehicleCode) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.operatorName,
                onValueChange = onOperatorNameChange,
                label = { Text(strings.operatorName) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            val gpsOk = state.hasLocationPermission && state.gpsEnabled
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (gpsOk) Color(0xFF064E3B) else Color(0xFF78350F),
                border = BorderStroke(1.dp, if (gpsOk) SignalEmerald else AmberCaution),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            gpsOk -> "GPS Ready"
                            !state.hasLocationPermission -> "Location permission needed"
                            else -> "Enable device GPS"
                        },
                        color = TextCabPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    if (!state.hasLocationPermission) {
                        OutlinedButton(onClick = onRequestPermissions) {
                            Text("Allow", color = TextCabPrimary)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.useIndoorFallbackPin,
                    onCheckedChange = onToggleIndoorFallback
                )
                Text(strings.indoorDemoPin, color = TextCabPrimary, style = MaterialTheme.typography.bodyMedium)
            }

            state.errorMessage?.let {
                Text(it, color = Color(0xFFFCA5A5), style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = onStartTrip,
                enabled = !state.isLoading && state.routes.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
            ) {
                Text(strings.startRoute, style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        }
    }
}

@Composable
fun CabStatusStrip(
    state: CabDriverUiState,
    strings: BlinkBusStrings,
    onToggleSeats: () -> Unit,
    onFlipReturn: () -> Unit,
    onEndTrip: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!state.gpsEnabled && !state.useIndoorFallbackPin) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF7F1D1D),
                border = BorderStroke(1.dp, AlertCrimson),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocationOff, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.gpsWarning, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onToggleSeats,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.seatsAvailable) SignalEmerald else AlertCrimson
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
            ) {
                Text(
                    text = if (state.seatsAvailable) strings.seatsAvailable else strings.seatsFull,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        state.endApproachingEvent?.let { banner: EndApproachingBanner ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF78350F),
                border = BorderStroke(1.5.dp, AmberCaution),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${"%.2f".format(banner.distanceToFinalStopKm)} km to end",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { if (banner.reverseRouteId != null) onFlipReturn() else onEndTrip() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (banner.reverseRouteId != null) AmberCaution else AlertCrimson
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(if (banner.reverseRouteId != null) strings.flipReturnRoute else strings.endTrip)
                    }
                }
            }
        }
    }
}

@Composable
fun CabIncomingRequestPanel(
    handshake: HandshakeData,
    countdownSeconds: Int,
    strings: BlinkBusStrings,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "${handshake.riderDisplayName} · ${handshake.pickupStopName} → ${handshake.dropStopName}",
            style = MaterialTheme.typography.titleMedium,
            color = TextCabPrimary
        )
        LinearProgressIndicator(
            progress = { (countdownSeconds / 40f).coerceIn(0f, 1f) },
            color = AmberCaution,
            trackColor = Color(0xFF334155),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Text("${countdownSeconds}s", style = MaterialTheme.typography.displaySmall, color = AmberCaution)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onReject,
                colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
            ) {
                Text(strings.skip, style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
            ) {
                Text(strings.accept, style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        }
    }
}

@Composable
fun CabAcceptedPanel(
    handshake: HandshakeData,
    strings: BlinkBusStrings,
    onPickedUp: () -> Unit,
    onNoShow: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "${handshake.riderDisplayName} · ${handshake.pickupStopName}",
            style = MaterialTheme.typography.titleMedium,
            color = SignalEmerald
        )
        Button(
            onClick = onPickedUp,
            colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
        ) {
            Text(strings.pickedUp, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        OutlinedButton(
            onClick = onNoShow,
            border = BorderStroke(1.dp, AlertCrimson),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text(strings.noShow, color = Color(0xFFFCA5A5))
        }
    }
}

@Composable
fun CabClusterPanel(
    cluster: ClusterItem,
    lastSpoken: String,
    strings: BlinkBusStrings,
    onSendOffer: () -> Unit,
    onSkip: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "${cluster.waitingCount} riders · ${cluster.stopName} · ${"%.1f".format(cluster.distanceAheadKm)} km",
            style = MaterialTheme.typography.titleMedium,
            color = TextCabPrimary
        )
        if (lastSpoken.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = AmberCaution)
                Spacer(Modifier.width(6.dp))
                Text(lastSpoken, style = MaterialTheme.typography.bodyMedium, color = TextCabMuted)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onSkip,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
            ) {
                Text(strings.skip, style = MaterialTheme.typography.titleMedium, color = TextCabPrimary)
            }
            Button(
                onClick = onSendOffer,
                enabled = cluster.activeHandshakeId == null,
                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
            ) {
                Text(
                    cluster.activeHandshakeStatus ?: strings.sendOfferCab,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}
