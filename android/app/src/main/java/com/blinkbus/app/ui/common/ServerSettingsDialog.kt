package com.blinkbus.app.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.network.ApiClient
import com.blinkbus.app.data.network.ApiConfig
import com.blinkbus.app.ui.strings.BlinkBusStrings
import com.blinkbus.app.ui.theme.AlertCrimson
import com.blinkbus.app.ui.theme.SignalEmerald
import kotlinx.coroutines.launch

@Composable
fun ServerSettingsDialog(
    currentBaseUrl: String,
    apiClient: ApiClient,
    strings: BlinkBusStrings,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf(currentBaseUrl) }
    var testing by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val wsPreview = remember(urlInput) {
        if (urlInput.isBlank()) "" else ApiConfig.deriveWsUrl(urlInput)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.serverSettings, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        feedback = null
                    },
                    label = { Text("Base HTTP URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "WS: $wsPreview",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {
                            urlInput = ApiConfig.PRESET_USB_URL
                            feedback = null
                        },
                        label = { Text("USB (127.0.0.1)") }
                    )
                    AssistChip(
                        onClick = {
                            urlInput = ApiConfig.PRESET_EMULATOR_URL
                            feedback = null
                        },
                        label = { Text("Emulator (10.0.2.2)") }
                    )
                }
                OutlinedButton(
                    onClick = {
                        val target = ApiConfig.normalizeBaseUrl(urlInput)
                        testing = true
                        feedback = null
                        scope.launch {
                            val res = apiClient.getHealth(baseUrlOverride = target)
                            testing = false
                            res.onSuccess { h ->
                                feedback = true to "OK — ${h.activeTrips} active trips, ${h.activeRiders} riders"
                            }.onFailure { err ->
                                feedback = false to "Error: ${err.message ?: "Unreachable"}"
                            }
                        }
                    },
                    enabled = !testing && urlInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (testing) "Checking..." else strings.testConnection)
                }
                feedback?.let { (ok, msg) ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = msg,
                        color = if (ok) SignalEmerald else AlertCrimson,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
        confirmButton = {
            Button(
                onClick = { onSave(ApiConfig.normalizeBaseUrl(urlInput)) },
                enabled = urlInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(strings.save)
            }
            Spacer(Modifier.width(4.dp))
        }
    )
}
