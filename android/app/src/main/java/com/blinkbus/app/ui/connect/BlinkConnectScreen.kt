package com.blinkbus.app.ui.connect

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.data.mock.SocialProfile
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkChipRow
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkSecondaryButton
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.DemoModePill
import com.blinkbus.app.ui.components.InitialsAvatar
import com.blinkbus.app.ui.staff.SimulatedCallScreen
import com.blinkbus.app.ui.staff.SimulatedChatScreen
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft

@Composable
fun BlinkConnectScreen(onBack: () -> Unit) {
    val user by MockRepository.userProfile.collectAsState()
    val blockedIds by MockRepository.blockedProfileIds.collectAsState()
    var interestFilter by remember { mutableStateOf("All") }
    var activeProfile by remember { mutableStateOf<SocialProfile?>(null) }
    var chattingWith by remember { mutableStateOf<SocialProfile?>(null) }
    var callingWith by remember { mutableStateOf<SocialProfile?>(null) }

    if (callingWith != null) {
        SimulatedCallScreen(callingWith!!.displayName, "Blink Connect Voice (Simulated)", onEnd = { callingWith = null })
        return
    }
    if (chattingWith != null) {
        SimulatedChatScreen(
            name = chattingWith!!.displayName,
            subtitle = "Shared interests • Demo chat",
            quickReplies = listOf("Hi! Nice to connect.", "What book/playlist are you enjoying?"),
            onBack = { chattingWith = null },
            onCall = if (chattingWith!!.prefersVoice) { { callingWith = chattingWith } } else null
        )
        return
    }

    val profiles = MockRepository.socialProfiles.filter {
        it.id !in blockedIds && (interestFilter == "All" || interestFilter in it.interests)
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Connect Your Way", subtitle = "Optional • Privacy first", onBack = onBack, trailing = { DemoModePill("FICTIONAL") })
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BlinkCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PrivacyTip, null, tint = VibrantTeal, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Allow Incoming Messages", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                        Text("You stay in control. Exact locations & phone numbers are never shared.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = user.connectConsentGiven,
                        onCheckedChange = { checked -> MockRepository.updateProfile { it.copy(connectConsentGiven = checked) } },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = VibrantTeal)
                    )
                }
            }

            BlinkChipRow(
                items = listOf("All") + MockRepository.socialInterests,
                selected = interestFilter,
                onSelect = { interestFilter = it },
                contentPadding = PaddingValues(horizontal = 16.dp)
            )

            profiles.forEach { sp ->
                BlinkCard(onClick = { activeProfile = sp }, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(sp.initials, size = 48.dp, backgroundColor = sp.accentColor.copy(alpha = 0.14f), textColor = sp.accentColor)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sp.displayName, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                            Text(sp.cityLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        BlinkBadge(if (sp.availableNow) "Open" else "Away", tone = if (sp.availableNow) BadgeTone.GREEN else BadgeTone.NEUTRAL)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(sp.bio, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        sp.interests.forEach { i -> BlinkBadge(i, tone = BadgeTone.NAVY) }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (sp.prefersText) {
                            BlinkPrimaryButton("Text", icon = Icons.Rounded.Chat, onClick = { chattingWith = sp }, modifier = Modifier.weight(1f))
                        }
                        if (sp.prefersVoice) {
                            BlinkSecondaryButton("Voice", icon = Icons.Rounded.Call, onClick = { callingWith = sp }, modifier = Modifier.weight(1f))
                        }
                        Surface(
                            onClick = { MockRepository.blockProfile(sp.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = CloudGrey,
                            border = BorderStroke(1.dp, StatusRed.copy(alpha = 0.25f))
                        ) {
                            Icon(Icons.Rounded.Block, "Block", tint = StatusRed, modifier = Modifier.padding(12.dp).size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

