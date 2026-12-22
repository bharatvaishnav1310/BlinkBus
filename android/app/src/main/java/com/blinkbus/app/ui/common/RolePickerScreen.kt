package com.blinkbus.app.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.repository.AppRole
import com.blinkbus.app.data.repository.AppSessionHolder
import com.blinkbus.app.ui.strings.BlinkBusStrings
import com.blinkbus.app.ui.theme.AlertCrimson
import com.blinkbus.app.ui.theme.AmberCaution
import com.blinkbus.app.ui.theme.BrandPrimary
import com.blinkbus.app.ui.theme.SignalEmerald
import com.blinkbus.app.ui.theme.SurfaceCabCard
import com.blinkbus.app.ui.theme.SurfaceCabDark
import kotlinx.coroutines.launch

@Composable
fun RolePickerScreen(
    session: AppSessionHolder,
    onSelectRole: (AppRole) -> Unit
) {
    val scope = rememberCoroutineScope()
    val strings = remember(session.language) { BlinkBusStrings(session.language == "hi") }
    var showSettings by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }

    suspend fun pingHealth() {
        val result = session.apiClient.getHealth()
        result.onSuccess { h ->
            session.serverReachable = true
            session.serverStatusDetail = "${h.activeTrips} trips"
        }.onFailure {
            session.serverReachable = false
            session.serverStatusDetail = "Offline"
        }
    }

    LaunchedEffect(Unit) {
        pingHealth()
    }

    fun tryNavigate(role: AppRole) {
        if (session.displayName.trim().isEmpty()) {
            nameError = true
            return
        }
        session.displayName = session.displayName.trim()
        session.selectedRole = role
        onSelectRole(role)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with transit-blue accent bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BrandPrimary)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsBus,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandPrimary
                        )
                    }
                    Text(
                        text = strings.appSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilterChip(
                    selected = session.language == "hi",
                    onClick = { session.language = if (session.language == "en") "hi" else "en" },
                    label = { Text(if (session.language == "hi") "हिंदी" else "EN") }
                )
                IconButton(onClick = { showSettings = true }) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = strings.serverSettings,
                        tint = BrandPrimary
                    )
                }
            }

            // Quick Demo Name input
            OutlinedTextField(
                value = session.displayName,
                onValueChange = {
                    session.displayName = it
                    if (nameError && it.isNotBlank()) nameError = false
                },
                label = { Text(strings.quickDemoName) },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text(strings.nameRequired, color = AlertCrimson) }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // 3 Role Cards (min 72dp height)
            RoleCard(
                title = strings.roleRider,
                subtitle = strings.roleRiderSub,
                icon = Icons.Filled.Person,
                accentColor = BrandPrimary,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = { tryNavigate(AppRole.RIDER) }
            )

            RoleCard(
                title = strings.roleConductor,
                subtitle = strings.roleConductorSub,
                icon = Icons.Filled.ConfirmationNumber,
                accentColor = SignalEmerald,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = { tryNavigate(AppRole.BUS) }
            )

            RoleCard(
                title = strings.roleCab,
                subtitle = strings.roleCabSub,
                icon = Icons.Filled.LocalTaxi,
                accentColor = AmberCaution,
                containerColor = SurfaceCabDark,
                contentColor = Color(0xFFF8FAFC),
                subtitleColor = Color(0xFFCBD5E1),
                borderColor = SurfaceCabCard,
                onClick = { tryNavigate(AppRole.CAB) }
            )

            Spacer(Modifier.weight(1f))

            // Subtle bottom server status pill
            val dotColor = when (session.serverReachable) {
                true -> SignalEmerald
                false -> AlertCrimson
                null -> AmberCaution
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSettings = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = session.apiConfig.baseUrl,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = session.serverStatusDetail.ifBlank { "..." },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showSettings) {
        ServerSettingsDialog(
            currentBaseUrl = session.apiConfig.baseUrl,
            apiClient = session.apiClient,
            strings = strings,
            onDismiss = { showSettings = false },
            onSave = { newUrl ->
                session.apiConfig.baseUrl = newUrl
                showSettings = false
                scope.launch { pingHealth() }
            }
        )
    }
}

@Composable
private fun RoleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    contentColor: Color,
    subtitleColor: Color,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor
                )
            }
        }
    }
}
