package com.blinkbus.app.ui.lostfound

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.mock.LostFoundReport
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.data.mock.ReportStatus
import com.blinkbus.app.data.mock.ReportType
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkSecondaryButton
import com.blinkbus.app.ui.components.BlinkSectionHeader
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.DemoModePill
import com.blinkbus.app.ui.theme.BlinkRadii
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusGreen
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft

@Composable
fun LostFoundScreen(
    onBack: () -> Unit,
    onContactStaff: () -> Unit
) {
    val reports by MockRepository.lostReports.collectAsState()
    var activeForm by remember { mutableStateOf<ReportType?>(null) }
    var submittedReport by remember { mutableStateOf<LostFoundReport?>(null) }
    var showMatches by remember { mutableStateOf(false) }

    when {
        submittedReport != null -> {
            ReportConfirmationView(
                report = submittedReport!!,
                onBack = { submittedReport = null; activeForm = null }
            )
            return
        }
        activeForm != null -> {
            ReportFormView(
                type = activeForm!!,
                onBack = { activeForm = null },
                onSubmit = { report ->
                    MockRepository.submitLostFoundReport(report)
                    submittedReport = report
                }
            )
            return
        }
        showMatches -> {
            PossibleMatchesView(onBack = { showMatches = false }, onContactStaff = onContactStaff)
            return
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Lost & Found", subtitle = "Trusted recovery desk", onBack = onBack, trailing = { DemoModePill() })
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Let's help you find what you've lost.",
                style = MaterialTheme.typography.headlineMedium,
                color = MidnightNavy
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionCard("I Lost Something", "Report misplaced item", Icons.Rounded.SearchOff, MidnightNavy, { activeForm = ReportType.LOST }, Modifier.weight(1f))
                ActionCard("I Found Something", "Help return an item", Icons.Rounded.FindInPage, VibrantTeal, { activeForm = ReportType.FOUND }, Modifier.weight(1f))
            }

            BlinkSectionHeader("Possible Matches", actionText = "View all", onAction = { showMatches = true })
            MockRepository.possibleMatches.take(1).forEach { match ->
                BlinkCard(onClick = { showMatches = true }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BlinkBadge("${match.matchScorePercent}% Match", tone = BadgeTone.GREEN)
                        Spacer(Modifier.width(8.dp))
                        Text(match.category, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(match.generalSummary, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    Text("${match.matchingRoute} • ${match.matchingDate}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            BlinkSectionHeader("My Reports (${reports.size})")
            reports.forEach { r ->
                BlinkCard(onClick = { submittedReport = r }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BlinkBadge(if (r.type == ReportType.LOST) "LOST" else "FOUND", tone = if (r.type == ReportType.LOST) BadgeTone.AMBER else BadgeTone.TEAL)
                        Spacer(Modifier.width(8.dp))
                        Text(r.id, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Spacer(Modifier.weight(1f))
                        Text(r.status.label, style = MaterialTheme.typography.labelSmall, color = VibrantTeal)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(r.itemName, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    Text("${r.busNumber} • ${r.route} • ${r.date}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            BlinkSectionHeader("Recently Recovered (Demo)")
            BlinkCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = StatusGreen, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Blue backpack returned at Central Bus Stand", style = MaterialTheme.typography.bodyMedium, color = MidnightNavy)
                }
            }
        }
    }
}

@Composable
private fun ActionCard(
    title: String, subtitle: String, icon: ImageVector, bg: Color, onClick: () -> Unit, modifier: Modifier = Modifier
) {
    Surface(onClick = onClick, shape = RoundedCornerShape(18.dp), color = bg, modifier = modifier.height(132.dp)) {
        Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = PureWhite, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = PureWhite.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
private fun ReportFormView(
    type: ReportType,
    onBack: () -> Unit,
    onSubmit: (LostFoundReport) -> Unit
) {
    var category by remember { mutableStateOf("Electronics") }
    var itemName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var busNumber by remember { mutableStateOf("BB-101") }
    var route by remember { mutableStateOf("Central Bus Stand → Railway Station") }
    var locationNote by remember { mutableStateOf("") }
    var photoAttached by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = if (type == ReportType.LOST) "Report Lost Item" else "Report Found Item", onBack = onBack)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BlinkCard {
                Text("Item Details", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(8.dp))
                Surface(
                    onClick = { photoAttached = !photoAttached },
                    shape = RoundedCornerShape(12.dp),
                    color = if (photoAttached) VibrantTealSoft else CloudGrey,
                    border = BorderStroke(1.dp, if (photoAttached) VibrantTeal else DividerSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.AddAPhoto, null, tint = VibrantTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (photoAttached) "Sample Photo Attached" else "Attach Item Photo (Simulated)", color = MidnightNavy, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, shape = RoundedCornerShape(BlinkRadii.Input), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = itemName, onValueChange = { itemName = it }, label = { Text("Item Name") }, singleLine = true, shape = RoundedCornerShape(BlinkRadii.Input), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Identifying Description (kept private)") }, minLines = 2, shape = RoundedCornerShape(BlinkRadii.Input), modifier = Modifier.fillMaxWidth())
            }
            BlinkCard {
                Text("Journey Information", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = busNumber, onValueChange = { busNumber = it }, label = { Text("Bus Number") }, singleLine = true, shape = RoundedCornerShape(BlinkRadii.Input), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = route, onValueChange = { route = it }, label = { Text("Route") }, singleLine = true, shape = RoundedCornerShape(BlinkRadii.Input), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = locationNote, onValueChange = { locationNote = it }, label = { Text("Last Known Location / Seat") }, singleLine = true, shape = RoundedCornerShape(BlinkRadii.Input), modifier = Modifier.fillMaxWidth())
            }
            BlinkPrimaryButton(
                text = "Submit Demo Report",
                enabled = itemName.isNotBlank(),
                onClick = {
                    onSubmit(
                        LostFoundReport(
                            id = "LF-${(2000..9999).random()}",
                            type = type, category = category, itemName = itemName.trim(),
                            description = description.ifBlank { "No additional notes." },
                            busNumber = busNumber, route = route, date = "25 Dec 2026", approxTime = "Just now",
                            locationNote = locationNote.ifBlank { "Not specified" },
                            status = ReportStatus.SUBMITTED
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ReportConfirmationView(report: LostFoundReport, onBack: () -> Unit) {
    val statuses = ReportStatus.entries
    val currentIdx = statuses.indexOf(report.status)
    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Report ${report.id}", subtitle = report.itemName, onBack = onBack)
        Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BlinkCard {
                Text("Recovery Status Timeline", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(14.dp))
                statuses.forEachIndexed { idx, st ->
                    val reached = idx <= currentIdx
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(26.dp)) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(if (reached) VibrantTeal else DividerSubtle))
                            if (idx < statuses.lastIndex) Box(modifier = Modifier.width(2.dp).height(32.dp).background(if (idx < currentIdx) VibrantTeal else LightBlueGrey))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(st.label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (idx == currentIdx) FontWeight.Bold else FontWeight.Normal, color = if (reached) MidnightNavy else TextMuted)
                    }
                }
            }
            BlinkCard {
                Text("Privacy Notice", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Text("Sensitive details, phone numbers, and exact recovery locations are never displayed publicly.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            BlinkPrimaryButton("Back to Lost & Found", onClick = onBack, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun PossibleMatchesView(onBack: () -> Unit, onContactStaff: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Possible Matches", subtitle = "Private details masked", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MockRepository.possibleMatches.forEach { m ->
                BlinkCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BlinkBadge("${m.matchScorePercent}% Match", tone = BadgeTone.GREEN)
                        Spacer(Modifier.width(8.dp))
                        Text(m.category, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(m.generalSummary, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    Text("${m.matchingRoute} • ${m.matchingDate}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    BlinkSecondaryButton("Contact Authorised Staff", onClick = onContactStaff, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

