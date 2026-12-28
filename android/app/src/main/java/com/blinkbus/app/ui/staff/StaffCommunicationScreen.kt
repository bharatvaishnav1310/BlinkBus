package com.blinkbus.app.ui.staff

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.mock.ChatMessage
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkSecondaryButton
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.DemoModePill
import com.blinkbus.app.ui.components.InitialsAvatar
import com.blinkbus.app.ui.theme.BlinkRadii
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusAmberSoft
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft
import kotlinx.coroutines.delay

@Composable
fun ContactStaffScreen(onBack: () -> Unit) {
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.first()
    var activeChatName by remember { mutableStateOf<String?>(null) }
    var activeChatRole by remember { mutableStateOf("Conductor") }
    var activeCallName by remember { mutableStateOf<String?>(null) }

    if (activeCallName != null) {
        SimulatedCallScreen(
            name = activeCallName!!,
            role = "$activeChatRole • ${bus.busNumber} (Demo)",
            onEnd = { activeCallName = null }
        )
        return
    }
    if (activeChatName != null) {
        SimulatedChatScreen(
            name = activeChatName!!,
            subtitle = "$activeChatRole • ${bus.busNumber} (Demo)",
            quickReplies = listOf(
                "I am waiting at the next stop",
                "Is this bus going to my destination?",
                "I need assistance",
                "I have lost an item"
            ),
            onBack = { activeChatName = null },
            onCall = { activeCallName = activeChatName }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Contact Staff", subtitle = "${bus.busNumber} • ${bus.origin} → ${bus.destination}", onBack = onBack, trailing = { DemoModePill() })
        Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (bus.isMoving) {
                Surface(shape = RoundedCornerShape(14.dp), color = StatusAmberSoft, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, null, tint = MidnightNavy, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Safety first: Bus is currently moving, so direct driver chat is routed to the authorised conductor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MidnightNavy
                        )
                    }
                }
            }
            BlinkCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(bus.conductorInitials, size = 48.dp, backgroundColor = VibrantTealSoft)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bus.conductorName, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                        Text("Conductor • Available (Demo)", style = MaterialTheme.typography.bodySmall, color = VibrantTeal)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BlinkPrimaryButton("Message", icon = Icons.Rounded.Message, onClick = { activeChatRole = "Conductor"; activeChatName = bus.conductorName }, modifier = Modifier.weight(1f))
                    BlinkSecondaryButton("Call", icon = Icons.Rounded.Call, onClick = { activeChatRole = "Conductor"; activeCallName = bus.conductorName }, modifier = Modifier.weight(1f))
                }
            }
            BlinkCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(bus.driverInitials, size = 48.dp, backgroundColor = LightBlueGrey)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bus.driverName, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                        Text(if (bus.isMoving) "Driver • Restricted while moving" else "Driver • Parked (Demo)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BlinkPrimaryButton(
                        text = if (bus.isMoving) "Route via Conductor" else "Message",
                        onClick = { activeChatRole = if (bus.isMoving) "Conductor (on behalf)" else "Driver"; activeChatName = if (bus.isMoving) bus.conductorName else bus.driverName },
                        modifier = Modifier.weight(1f)
                    )
                    BlinkSecondaryButton(
                        text = "Call",
                        enabled = !bus.isMoving,
                        onClick = { activeChatRole = "Driver"; activeCallName = bus.driverName },
                        modifier = Modifier.weight(0.55f)
                    )
                }
            }
        }
    }
}

@Composable
fun SimulatedChatScreen(
    name: String,
    subtitle: String,
    quickReplies: List<String> = emptyList(),
    onBack: () -> Unit,
    onCall: (() -> Unit)? = null
) {
    var draft by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessage("1", "Hello! This is a simulated demo conversation with $name.", false, "Now")
            )
        )
    }

    fun sendText(text: String) {
        if (text.isBlank()) return
        messages = messages + ChatMessage("u_${System.currentTimeMillis()}", text.trim(), true, "Now")
        draft = ""
    }

    LaunchedEffect(messages.size) {
        if (messages.lastOrNull()?.isFromUser == true) {
            delay(1100)
            messages = messages + ChatMessage(
                "r_${System.currentTimeMillis()}",
                "Thanks for your message! (Simulated reply: noted and acknowledged.)",
                false, "Now"
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(
            title = name,
            subtitle = subtitle,
            onBack = onBack,
            trailing = {
                if (onCall != null) {
                    IconButton(onClick = onCall) { Icon(Icons.Rounded.Call, "Call", tint = VibrantTeal) }
                }
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            messages.forEach { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp, topEnd = 16.dp,
                            bottomStart = if (msg.isFromUser) 16.dp else 4.dp,
                            bottomEnd = if (msg.isFromUser) 4.dp else 16.dp
                        ),
                        color = if (msg.isFromUser) VibrantTeal else LightBlueGrey,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = if (msg.isFromUser) PureWhite else MidnightNavy)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                                Text(msg.timestamp, style = MaterialTheme.typography.labelSmall, color = if (msg.isFromUser) PureWhite.copy(alpha = 0.78f) else TextMuted)
                                if (msg.isFromUser) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.DoneAll, null, tint = PureWhite.copy(alpha = 0.85f), modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (quickReplies.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickReplies.forEach { q ->
                    Surface(
                        onClick = { sendText(q) },
                        shape = RoundedCornerShape(BlinkRadii.Pill),
                        color = PureWhite,
                        border = BorderStroke(1.dp, DividerSubtle)
                    ) {
                        Text(q, style = MaterialTheme.typography.labelSmall, color = MidnightNavy, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                }
            }
        }
        Surface(color = PureWhite, shadowElevation = 6.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) { Icon(Icons.Rounded.AttachFile, "Attach", tint = TextSecondary) }
                OutlinedTextField(
                    value = draft, onValueChange = { draft = it },
                    placeholder = { Text("Type a message...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = { sendText(draft) },
                    shape = CircleShape,
                    color = VibrantTeal,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.Send, "Send", tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SimulatedCallScreen(name: String, role: String, onEnd: () -> Unit) {
    var muted by remember { mutableStateOf(false) }
    var speaker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 48.dp)) {
            BlinkBadge("DEMO CALL • SIMULATED", tone = BadgeTone.TEAL)
            Spacer(Modifier.height(28.dp))
            InitialsAvatar(name.take(2), size = 96.dp, backgroundColor = VibrantTeal, textColor = PureWhite)
            Spacer(Modifier.height(18.dp))
            Text(name, style = MaterialTheme.typography.headlineMedium, color = PureWhite)
            Text(role, style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.72f))
            Spacer(Modifier.height(12.dp))
            Text("Connected (Simulated)", style = MaterialTheme.typography.labelMedium, color = VibrantTeal)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.padding(bottom = 32.dp)) {
            Surface(onClick = { muted = !muted }, shape = CircleShape, color = if (muted) VibrantTeal else Color.White.copy(alpha = 0.14f), modifier = Modifier.size(62.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.MicOff, "Mute", tint = PureWhite) }
            }
            Surface(onClick = onEnd, shape = CircleShape, color = StatusRed, modifier = Modifier.size(68.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.CallEnd, "End", tint = PureWhite, modifier = Modifier.size(28.dp)) }
            }
            Surface(onClick = { speaker = !speaker }, shape = CircleShape, color = if (speaker) VibrantTeal else Color.White.copy(alpha = 0.14f), modifier = Modifier.size(62.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.VolumeUp, "Speaker", tint = PureWhite) }
            }
        }
    }
}

