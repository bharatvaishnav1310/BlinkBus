package com.blinkbus.app.ui.rider

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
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
import com.blinkbus.app.data.model.FilteredOutSummary
import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.data.model.MatchedVehicle
import com.blinkbus.app.data.model.StopInfo
import com.blinkbus.app.ui.strings.BlinkBusStrings
import com.blinkbus.app.ui.theme.AlertCrimson
import com.blinkbus.app.ui.theme.AmberCaution
import com.blinkbus.app.ui.theme.BrandPrimary
import com.blinkbus.app.ui.theme.SignalEmerald
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopDropdown(
    label: String,
    stops: List<StopInfo>,
    selectedStopId: String,
    isHindi: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = stops.firstOrNull { it.stopId == selectedStopId }
    val display = selected?.let {
        if (isHindi && it.nameHi.isNotBlank()) it.nameHi else it.name
    }.orEmpty()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = display,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            stops.forEach { stop ->
                val text = if (isHindi && stop.nameHi.isNotBlank()) stop.nameHi else stop.name
                DropdownMenuItem(
                    text = {
                        Text(if (stop.isBypass) "$text (Bypass)" else text)
                    },
                    onClick = {
                        onSelect(stop.stopId)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun VehicleMatchCard(
    vehicle: MatchedVehicle,
    strings: BlinkBusStrings,
    requestEnabled: Boolean,
    onRequestPickup: () -> Unit
) {
    val isDelayed = vehicle.freshness == "delayed"
    val freshnessColor = if (isDelayed) AmberCaution else SignalEmerald
    val freshnessBg = if (isDelayed) Color(0xFFFFFBEB) else Color(0xFFECFDF5)
    val freshnessText = if (isDelayed) {
        "${strings.delayed} · Last seen ${vehicle.lastSeenSeconds}s ago"
    } else {
        strings.live.uppercase(Locale.getDefault())
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (vehicle.vehicleType == "cab") Icons.Filled.LocalTaxi else Icons.Filled.DirectionsBus,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${vehicle.vehicleCode} · ${vehicle.vehicleType.uppercase(Locale.getDefault())}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${vehicle.variantLabel} · ${"%.1f".format(vehicle.distanceToPickupKm)} km · ${vehicle.etaMinutes} min",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(text = freshnessText, fg = freshnessColor, bg = freshnessBg)
                if (vehicle.isBypassRoute) {
                    StatusPill(
                        text = strings.bypass.uppercase(Locale.getDefault()),
                        fg = AmberCaution,
                        bg = Color(0xFFFFFBEB)
                    )
                }
            }

            Button(
                onClick = onRequestPickup,
                enabled = requestEnabled && vehicle.activeHandshakeId == null,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = vehicle.activeHandshakeStatus?.let { "Handshake: $it" } ?: strings.requestPickup,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun StatusPill(text: String, fg: Color, bg: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterSummaryBar(
    summary: FilteredOutSummary,
    showFiltered: Boolean,
    strings: BlinkBusStrings,
    onToggleShowFiltered: (Boolean) -> Unit
) {
    val parts = buildList {
        if (summary.wrongDirection > 0) add("${summary.wrongDirection} dir")
        if (summary.seatsFull > 0) add("${summary.seatsFull} full")
        if (summary.routeMismatch > 0) add("${summary.routeMismatch} route")
        if (summary.alreadyPassed > 0) add("${summary.alreadyPassed} passed")
        if (summary.staleGps > 0) add("${summary.staleGps} stale")
        if (summary.rejected > 0) add("${summary.rejected} rej")
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (parts.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFE2E8F0)
            ) {
                Text(
                    text = "Filtered: ${parts.joinToString(" · ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF334155),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        FilterChip(
            selected = showFiltered,
            onClick = { onToggleShowFiltered(!showFiltered) },
            label = { Text(strings.showFiltered, style = MaterialTheme.typography.labelSmall) }
        )
    }
}

@Composable
fun PendingHandshakeCard(
    handshake: HandshakeData,
    countdownSeconds: Int
) {
    val progress = (countdownSeconds / 40f).coerceIn(0f, 1f)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        border = BorderStroke(1.5.dp, AmberCaution),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Waiting for ${handshake.vehicleCode}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF92400E)
                )
                Text(
                    text = String.format(Locale.getDefault(), "00:%02d", countdownSeconds),
                    style = MaterialTheme.typography.displaySmall,
                    color = AmberCaution
                )
            }
            Text(
                text = "${handshake.pickupStopName} → ${handshake.dropStopName}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF78350F)
            )
            LinearProgressIndicator(
                progress = { progress },
                color = AmberCaution,
                trackColor = Color(0xFFFDE68A),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
fun LockedConfirmedCard(
    handshake: HandshakeData,
    matchedVehicle: MatchedVehicle?,
    strings: BlinkBusStrings,
    onStillAtSpot: () -> Unit,
    onGotARide: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
        border = BorderStroke(1.5.dp, SignalEmerald),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SignalEmerald,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Accepted — ${handshake.vehicleCode}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF065F46)
                    )
                    val etaText = matchedVehicle?.let {
                        "${"%.1f".format(it.distanceToPickupKm)} km · ${it.etaMinutes} min away"
                    } ?: "${handshake.pickupStopName} → ${handshake.dropStopName}"
                    Text(
                        text = etaText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF047857)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onStillAtSpot,
                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(strings.stillAtSpot)
                }
                OutlinedButton(
                    onClick = onGotARide,
                    border = BorderStroke(1.5.dp, BrandPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(strings.gotARide, color = BrandPrimary)
                }
            }
        }
    }
}

@Composable
fun IncomingOfferDialog(
    offer: HandshakeData,
    countdownSeconds: Int,
    strings: BlinkBusStrings,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(strings.driverOfferTitle, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${offer.vehicleCode} (${offer.vehicleType.uppercase(Locale.getDefault())})",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandPrimary
                )
                Text(
                    text = "${offer.operatorName} · ${offer.pickupStopName} → ${offer.dropStopName}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${countdownSeconds}s remaining",
                    style = MaterialTheme.typography.bodyLarge,
                    color = AmberCaution,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { (countdownSeconds / 40f).coerceIn(0f, 1f) },
                    color = AmberCaution,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        },
        dismissButton = {
            Button(
                onClick = onReject,
                colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.reject)
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.accept)
            }
        }
    )
}

@Composable
fun BoardedCompletionCard(
    vehicleCode: String,
    strings: BlinkBusStrings,
    onNewSearch: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
        border = BorderStroke(1.5.dp, SignalEmerald),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SignalEmerald.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SignalEmerald,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(strings.boardedTitle, style = MaterialTheme.typography.titleMedium, color = Color(0xFF065F46))
            Text(vehicleCode, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF047857))
            Button(
                onClick = onNewSearch,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(strings.findAnotherRide)
            }
        }
    }
}
