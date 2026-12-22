package com.blinkbus.app.ui.conductor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.data.model.RiderWaitingItem
import com.blinkbus.app.ui.strings.BlinkBusStrings
import com.blinkbus.app.ui.theme.AlertCrimson
import com.blinkbus.app.ui.theme.AmberCaution
import com.blinkbus.app.ui.theme.BrandPrimary
import com.blinkbus.app.ui.theme.SignalEmerald
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConductorSetupCard(
    state: ConductorUiState,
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
        val name = if (isHindi && it.displayNameHi.isNotBlank()) it.displayNameHi else it.displayName
        "$name"
    }.orEmpty()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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

            // GPS status + permission trigger
            val gpsOk = state.hasLocationPermission && state.gpsEnabled
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (gpsOk) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                border = BorderStroke(1.dp, if (gpsOk) SignalEmerald else AmberCaution),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when {
                            gpsOk -> "GPS Ready"
                            !state.hasLocationPermission -> "Location permission needed"
                            else -> "Enable device GPS"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (gpsOk) Color(0xFF065F46) else Color(0xFF92400E),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!state.hasLocationPermission) {
                        OutlinedButton(onClick = onRequestPermissions) {
                            Text("Allow")
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.useIndoorFallbackPin,
                    onCheckedChange = onToggleIndoorFallback
                )
                Text(strings.indoorDemoPin, style = MaterialTheme.typography.bodyMedium)
            }

            state.errorMessage?.let {
                Text(it, color = AlertCrimson, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = onStartTrip,
                enabled = !state.isLoading && state.routes.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Text(strings.startRoute, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ConductorLiveHeader(
    state: ConductorUiState,
    strings: BlinkBusStrings,
    onToggleSeats: () -> Unit,
    onOpenHisab: () -> Unit,
    onEndTrip: () -> Unit
) {
    val trip = state.activeTrip ?: return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!state.gpsEnabled && !state.useIndoorFallbackPin) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFEF2F2),
                border = BorderStroke(1.dp, AlertCrimson),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocationOff, contentDescription = null, tint = AlertCrimson)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.gpsWarning, color = AlertCrimson, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(trip.vehicleCode, style = MaterialTheme.typography.titleMedium, color = BrandPrimary)
                        Text(trip.routeDisplayName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = onOpenHisab) {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = BrandPrimary)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.hisab, color = BrandPrimary)
                    }
                }

                // Huge high-contrast Seats toggle button
                Button(
                    onClick = onToggleSeats,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.seatsAvailable) SignalEmerald else AlertCrimson
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Text(
                        text = if (state.seatsAvailable) strings.seatsAvailable else strings.seatsFull,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                OutlinedButton(
                    onClick = onEndTrip,
                    border = BorderStroke(1.dp, AlertCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.endTrip, color = AlertCrimson)
                }
            }
        }
    }
}

@Composable
fun EndOfRouteBanner(
    banner: EndApproachingBanner,
    strings: BlinkBusStrings,
    onFlipReturn: () -> Unit,
    onEndTrip: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        border = BorderStroke(1.5.dp, AmberCaution),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${strings.endApproaching} (${"%.2f".format(banner.distanceToFinalStopKm)} km)",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF92400E)
            )
            if (banner.reverseRouteId != null) {
                Button(
                    onClick = onFlipReturn,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberCaution),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Text(strings.flipReturnRoute)
                }
            } else {
                Button(
                    onClick = onEndTrip,
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Text(strings.endTrip)
                }
            }
        }
    }
}

@Composable
fun IncomingRequestCard(
    handshake: HandshakeData,
    strings: BlinkBusStrings,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val progress = (handshake.remainingSeconds / 40f).coerceIn(0f, 1f)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        border = BorderStroke(1.5.dp, AmberCaution),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = handshake.riderDisplayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = String.format(Locale.getDefault(), "%ds", handshake.remainingSeconds),
                    style = MaterialTheme.typography.displaySmall,
                    color = AmberCaution
                )
            }
            Text(
                text = "${handshake.pickupStopName} → ${handshake.dropStopName}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF475569)
            )
            LinearProgressIndicator(
                progress = { progress },
                color = AmberCaution,
                trackColor = Color(0xFFFDE68A),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onReject,
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                ) {
                    Text(strings.reject, style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                ) {
                    Text(strings.accept, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ConfirmedPickupCard(
    handshake: HandshakeData,
    strings: BlinkBusStrings,
    onPickedUp: () -> Unit,
    onNoShow: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
        border = BorderStroke(1.5.dp, SignalEmerald),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = handshake.riderDisplayName,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF065F46)
            )
            Text(
                text = "${handshake.pickupStopName} → ${handshake.dropStopName}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF047857)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onNoShow,
                    border = BorderStroke(1.dp, AlertCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                ) {
                    Text(strings.noShow, color = AlertCrimson)
                }
                Button(
                    onClick = onPickedUp,
                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                ) {
                    Text(strings.pickedUp)
                }
            }
        }
    }
}

@Composable
fun WaitingRiderRow(
    rider: RiderWaitingItem,
    strings: BlinkBusStrings,
    onSendOffer: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(rider.displayName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = "${rider.pickupStopName} → ${rider.dropStopName} · ${"%.1f".format(rider.distanceAheadKm)} km",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onSendOffer,
                enabled = rider.activeHandshakeId == null,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(rider.activeHandshakeStatus ?: strings.sendOffer)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HisabDrawerSheet(
    state: ConductorUiState,
    strings: BlinkBusStrings,
    onDismiss: () -> Unit,
    onRecordTicket: (fareInr: Int, paymentMode: String, count: Int) -> Unit,
    onCopiedMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fareText by remember { mutableStateOf("50") }
    var count by remember { mutableIntStateOf(1) }
    var mode by remember { mutableStateOf("cash") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(strings.hisab, style = MaterialTheme.typography.titleLarge, color = BrandPrimary)

            // Quick fare preset chips
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20, 30, 50, 100).forEach { preset ->
                    FilterChip(
                        selected = fareText == preset.toString(),
                        onClick = { fareText = preset.toString() },
                        label = { Text("₹$preset") }
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fareText,
                    onValueChange = { fareText = it.filter(Char::isDigit) },
                    label = { Text("Fare ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { if (count > 1) count -= 1 },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("-") }
                Text("$count", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(
                    onClick = { count += 1 },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("+") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == "cash",
                    onClick = { mode = "cash" },
                    label = { Text(strings.cash) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = mode == "upi",
                    onClick = { mode = "upi" },
                    label = { Text(strings.upi) },
                    modifier = Modifier.weight(1f)
                )
            }

            state.lastTicketError?.let {
                Text(it, color = AlertCrimson, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = {
                    val fare = fareText.toIntOrNull() ?: 0
                    onRecordTicket(fare, mode, count)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Text(strings.addTicket, style = MaterialTheme.typography.labelLarge)
            }

            // Running Totals Grid
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${strings.cash}: ₹${state.cashTotal}", style = MaterialTheme.typography.bodyLarge)
                        Text("${strings.upi}: ₹${state.upiTotal}", style = MaterialTheme.typography.bodyLarge)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Pax: ${state.passengerCount}", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Total: ₹${state.grandTotal}",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandPrimary
                        )
                    }
                }
            }

            if (state.whatsappSummary.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, SignalEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(state.whatsappSummary, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Hisab", state.whatsappSummary))
                                    onCopiedMessage("Summary copied")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(strings.copySummary)
                            }
                            Button(
                                onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, state.whatsappSummary)
                                    }
                                    context.startActivity(Intent.createChooser(send, strings.shareSummary))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(strings.shareSummary)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
