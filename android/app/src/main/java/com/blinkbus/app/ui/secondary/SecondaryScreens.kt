package com.blinkbus.app.ui.secondary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Surface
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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeveloperMode
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.blinkbus.app.data.mock.BookingStatus
import com.blinkbus.app.data.mock.BusStatus
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.data.mock.RideRequestState
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkEmptyState
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkSecondaryButton
import com.blinkbus.app.ui.components.BlinkSectionHeader
import com.blinkbus.app.ui.components.BlinkSegmentedTabs
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.CollapsibleHeaderContainer
import com.blinkbus.app.ui.components.DemoModePill
import com.blinkbus.app.ui.components.InitialsAvatar
import com.blinkbus.app.ui.theme.BlinkRadii
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    val items by MockRepository.notifications.collectAsState()
    val grouped = items.groupBy { it.group }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(
            title = "Notifications",
            subtitle = "${items.count { it.isUnread }} unread updates",
            onBack = onBack,
            trailing = {
                TextButton(onClick = { MockRepository.markAllNotificationsRead() }) {
                    Icon(Icons.Rounded.DoneAll, null, tint = VibrantTeal, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Mark read", color = VibrantTeal, style = MaterialTheme.typography.labelSmall)
                }
            }
        )
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            grouped.forEach { (group, list) ->
                BlinkSectionHeader(group.label)
                list.forEach { n ->
                    BlinkCard(
                        onClick = {
                            MockRepository.markNotificationRead(n.id)
                            onNavigateRoute(n.targetRoute)
                        }
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(if (n.isUnread) VibrantTealSoft else LightBlueGrey),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Notifications, null, tint = if (n.isUnread) VibrantTeal else TextSecondary, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, color = MidnightNavy, modifier = Modifier.weight(1f))
                                    if (n.isUnread) Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(VibrantTeal))
                                }
                                Text(n.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(n.timestamp, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyBookingsScreen(
    onBack: (() -> Unit)? = null,
    onTrackBus: (String) -> Unit
) {
    val all by MockRepository.bookings.collectAsState()
    val tabs = remember { listOf("All", "Upcoming", "Completed", "Cancelled") }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    val bookingsScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudGrey)
            .verticalScroll(bookingsScroll)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Centered header on the SAME scrollable canvas (no subtext)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 16.dp)
        ) {
            if (onBack != null) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(13.dp),
                    color = PureWhite,
                    modifier = Modifier.size(40.dp).align(Alignment.CenterStart)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.ChevronRight, "Back", tint = MidnightNavy, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Text(
                text = "Bookings",
                style = MaterialTheme.typography.titleLarge,
                color = MidnightNavy,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                DemoModePill()
            }
        }
            // Exact StudySphere_2 liquid-stretch sliding capsule tab bar (tap OR drag!)
            StudySphereSlidingCapsuleTabs(
                tabs = tabs,
                pagerState = pagerState,
                onSelectTab = { index ->
                    scope.launch { pagerState.animateScrollToPage(index) }
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val filtered = remember(all, page) {
                    when (page) {
                        1 -> all.filter { it.status == BookingStatus.UPCOMING }
                        2 -> all.filter { it.status == BookingStatus.COMPLETED }
                        3 -> all.filter { it.status == BookingStatus.CANCELLED }
                        else -> all
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        BlinkEmptyState(
                            title = "No bookings here yet",
                            subtitle = "Your simulated tickets, Blink Rides, and tours will appear in this tab.",
                            icon = Icons.Rounded.ConfirmationNumber
                        )
                    } else {
                        filtered.forEach { b ->
                            val tone = when (b.status) {
                                BookingStatus.UPCOMING -> BadgeTone.TEAL
                                BookingStatus.COMPLETED -> BadgeTone.GREEN
                                BookingStatus.CANCELLED -> BadgeTone.RED
                            }
                            BlinkCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    BlinkBadge(b.kind.label, tone = BadgeTone.NAVY)
                                    Spacer(Modifier.width(8.dp))
                                    Text(b.id, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Spacer(Modifier.weight(1f))
                                    BlinkBadge(b.status.label, tone = tone)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(b.title, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                                Text("${b.subtitle} • ${b.date} • ${b.time}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("₹${b.fare}", style = MaterialTheme.typography.titleMedium, color = MidnightNavy, modifier = Modifier.weight(1f))
                                    if (b.status == BookingStatus.UPCOMING && b.busId != null) {
                                        BlinkPrimaryButton("Track Journey", onClick = { onTrackBus(b.busId) })
                                    } else {
                                        BlinkSecondaryButton("View Details", onClick = {})
                                    }
                                }
                            }
                        }
                    }
                }
            }
    }
}

/**
 * Exact 1:1 replication of StudySphere_2's TasksFragment sliding capsule tab bar:
 * - Liquid stretch leading/trailing edges (`leadT = t / 0.62`, `trailT = (t - 0.16) / 0.84`, 320ms)
 * - Direct horizontal drag across the capsule with nearest-tab snap on release
 * - Real-time color cross-fade synced with HorizontalPager scroll fraction
 */
@Composable
private fun StudySphereSlidingCapsuleTabs(
    tabs: List<String>,
    pagerState: androidx.compose.foundation.pager.PagerState,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val count = tabs.size
    val inactiveColor = Color(0xFF6B7C93)
    val activeTextColor = PureWhite

    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragPosFraction by remember { mutableFloatStateOf(0f) }

    // Programmatic liquid-stretch animator (exact StudySphere_2 timing)
    val animProgress = remember { Animatable(1f) }
    var animFromIdx by remember { mutableIntStateOf(0) }
    var animToIdx by remember { mutableIntStateOf(0) }
    var isStretchAnimating by remember { mutableStateOf(false) }

    fun triggerCapsuleStretch(target: Int) {
        val current = (pagerState.currentPage + pagerState.currentPageOffsetFraction).roundToInt().coerceIn(0, count - 1)
        animFromIdx = current
        animToIdx = target
        isStretchAnimating = true
        scope.launch {
            animProgress.snapTo(0f)
            animProgress.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
            isStretchAnimating = false
        }
        onSelectTab(target)
    }

    val livePos = when {
        isDragging -> dragPosFraction
        else -> (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, (count - 1).toFloat())
    }

    val tabWidthPx = if (containerWidthPx > 0f) containerWidthPx / count else 0f

    // Compute exact leading/trailing capsule bounds
    val (capLeftPx, capWidthPx) = if (isStretchAnimating && tabWidthPx > 0f && animFromIdx != animToIdx) {
        val t = animProgress.value
        val leadT = FastOutSlowInEasing.transform((t / 0.62f).coerceIn(0f, 1f))
        val trailT = FastOutSlowInEasing.transform(((t - 0.16f) / 0.84f).coerceIn(0f, 1f))
        val startL = animFromIdx * tabWidthPx
        val startR = startL + tabWidthPx
        val endL = animToIdx * tabWidthPx
        val endR = endL + tabWidthPx
        val movingRight = endR >= startR
        val newL = if (movingRight) startL + (endL - startL) * trailT else startL + (endL - startL) * leadT
        val newR = if (movingRight) startR + (endR - startR) * leadT else startR + (endR - startR) * trailT
        newL to (newR - newL).coerceAtLeast(1f)
    } else {
        (livePos * tabWidthPx) to tabWidthPx
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LightBlueGrey,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .height(42.dp)
                .onSizeChanged { containerWidthPx = it.width.toFloat() }
                .pointerInput(count, tabWidthPx) {
                    if (tabWidthPx <= 0f) return@pointerInput
                    detectTapGestures { offset ->
                        val idx = (offset.x / tabWidthPx).toInt().coerceIn(0, count - 1)
                        triggerCapsuleStretch(idx)
                    }
                }
                .pointerInput(count, tabWidthPx) {
                    if (tabWidthPx <= 0f) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isStretchAnimating = false
                            isDragging = true
                            dragPosFraction = ((startOffset.x / tabWidthPx) - 0.5f).coerceIn(0f, (count - 1).toFloat())
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragPosFraction = (dragPosFraction + dragAmount / tabWidthPx).coerceIn(0f, (count - 1).toFloat())
                        },
                        onDragEnd = {
                            val nearest = dragPosFraction.roundToInt().coerceIn(0, count - 1)
                            isDragging = false
                            triggerCapsuleStretch(nearest)
                        },
                        onDragCancel = {
                            isDragging = false
                        }
                    )
                }
        ) {
            // Sliding Vibrant Teal liquid-stretch capsule behind active tab
            if (tabWidthPx > 0f) {
                val offsetDp = with(density) { capLeftPx.toDp() }
                val widthDp = with(density) { capWidthPx.toDp() }
                Box(
                    modifier = Modifier
                        .padding(start = offsetDp)
                        .width(widthDp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VibrantTeal)
                )
            }

            // Tab labels with real-time color cross-fade
            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, label ->
                    val dist = abs(livePos - index).coerceIn(0f, 1f)
                    val labelColor = lerp(activeTextColor, inactiveColor, dist)
                    Box(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (dist < 0.5f) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    onOpenNotifications: () -> Unit,
    onOpenDemoManager: () -> Unit,
    onOpenLegacyRoles: () -> Unit,
    onLogout: () -> Unit
) {
    val profile by MockRepository.userProfile.collectAsState()
    val bookings by MockRepository.bookings.collectAsState()
    val recentSearches by MockRepository.recentSearches.collectAsState()
    val notifications by MockRepository.notifications.collectAsState()
    val unreadCount = remember(notifications) { notifications.count { it.isUnread } }
    val initials = remember(profile.fullName) {
        profile.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("").ifBlank { "B" }
    }
    val profileScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FA))
            .verticalScroll(profileScroll)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 8.dp, bottom = 108.dp, start = 18.dp, end = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Centered Profile Header on same scrollable canvas (no subtext)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "Profile",
                color = MidnightNavy,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Signature Midnight Navy Identity Hero Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MidnightNavy,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Subtle warm Sunset Orange ambient radial glow in upper-right corner
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.TopEnd)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(VibrantTeal.copy(alpha = 0.24f), Color.Transparent)
                            )
                        )
                )
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(VibrantTeal, Color(0xFFEA580C))
                                    )
                                )
                                .border(2.dp, PureWhite.copy(alpha = 0.72f), CircleShape)
                        ) {
                            Text(
                                text = initials,
                                color = PureWhite,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.fullName,
                                color = PureWhite,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = profile.email,
                                color = PureWhite.copy(alpha = 0.72f),
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = profile.phone,
                                color = PureWhite.copy(alpha = 0.58f),
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = PureWhite.copy(alpha = 0.12f))
                    Spacer(Modifier.height(14.dp))

                    // Live Profile Metric Strip
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ProfileHeroStat(value = "${bookings.size}", label = "TRIPS", modifier = Modifier.weight(1f))
                        Box(modifier = Modifier.width(1.dp).height(30.dp).background(PureWhite.copy(alpha = 0.14f)).align(Alignment.CenterVertically))
                        ProfileHeroStat(value = "${recentSearches.size}", label = "SAVED", modifier = Modifier.weight(1f))
                        Box(modifier = Modifier.width(1.dp).height(30.dp).background(PureWhite.copy(alpha = 0.14f)).align(Alignment.CenterVertically))
                        ProfileHeroStat(value = "Active", label = "STATUS", valueColor = Color(0xFF4ADE80), modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Quick Preference Summary Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Color(0xFFE3E8F0)),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Language, null, tint = VibrantTeal, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("LANGUAGE", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, color = TextMuted)
                        Text(profile.language, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MidnightNavy, maxLines = 1)
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Color(0xFFE3E8F0)),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Tune, null, tint = MidnightNavy, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("CONTACT", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, color = TextMuted)
                        Text(profile.communicationPref, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MidnightNavy, maxLines = 1)
                    }
                }
            }
        }

        // ACCOUNT section
        ProfileSectionGroup(title = "ACCOUNT") {
            ProfileSettingsRow(Icons.Outlined.Person, Color(0xFF2563EB), "Personal Information", profile.email)
            HorizontalDivider(color = Color(0xFFF0F4F8), modifier = Modifier.padding(start = 62.dp))
            ProfileSettingsRow(Icons.Outlined.LocationOn, VibrantTeal, "Saved Locations", profile.savedHome)
            HorizontalDivider(color = Color(0xFFF0F4F8), modifier = Modifier.padding(start = 62.dp))
            ProfileSettingsRow(
                icon = Icons.Outlined.Notifications,
                accent = Color(0xFFD97706),
                title = "Notifications",
                subtitle = if (unreadCount > 0) "$unreadCount unread updates" else "All caught up",
                badgeText = if (unreadCount > 0) "$unreadCount" else null,
                onClick = onOpenNotifications
            )
        }

        // PREFERENCES section
        ProfileSectionGroup(title = "PREFERENCES") {
            ProfileSettingsRow(Icons.Outlined.Security, Color(0xFF0F766E), "Privacy & Security", "Location hidden in Blink Connect")
            HorizontalDivider(color = Color(0xFFF0F4F8), modifier = Modifier.padding(start = 62.dp))
            ProfileSettingsRow(Icons.Outlined.Language, Color(0xFF4F46E5), "App Language", profile.language)
        }

        // DEVELOPER section
        ProfileSectionGroup(title = "DEVELOPER") {
            ProfileSettingsRow(Icons.Outlined.DeveloperMode, MidnightNavy, "Demo Data Manager", "Control simulated buses, ETAs & rides", onClick = onOpenDemoManager)
            HorizontalDivider(color = Color(0xFFF0F4F8), modifier = Modifier.padding(start = 62.dp))
            ProfileSettingsRow(Icons.Rounded.DirectionsBus, Color(0xFF0E7490), "NH 58 Live Backend Roles", "Legacy Rider, Conductor & Cab HUD", onClick = onOpenLegacyRoles)
        }

        // SUPPORT section
        ProfileSectionGroup(title = "SUPPORT") {
            ProfileSettingsRow(Icons.Outlined.HelpOutline, Color(0xFF475569), "Help & Support", "FAQ & safety guidance")
            HorizontalDivider(color = Color(0xFFF0F4F8), modifier = Modifier.padding(start = 62.dp))
            ProfileSettingsRow(Icons.Outlined.Info, Color(0xFF64748B), "About BlinkBus", "One App. Every Journey. · v1.0.0")
        }

        // Clean Standalone Logout Action
        Surface(
            onClick = onLogout,
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFFEF2F2),
            border = BorderStroke(1.dp, Color(0xFFFECACA)),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Logout, null, tint = StatusRed, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(9.dp))
                Text("Log Out", color = StatusRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfileHeroStat(
    value: String,
    label: String,
    valueColor: Color = PureWhite,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = valueColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(label, color = PureWhite.copy(alpha = 0.54f), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

@Composable
private fun ProfileSectionGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(start = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, Color(0xFFE3E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun ProfileSettingsRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(accent.copy(alpha = 0.11f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = MidnightNavy)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
        }
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(VibrantTeal)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(badgeText, color = PureWhite, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(6.dp))
        }
        Icon(Icons.Outlined.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(19.dp))
    }
}

@Composable
fun DemoDataManagerScreen(onBack: () -> Unit) {
    val buses by MockRepository.buses.collectAsState()
    var newBusNo by remember { mutableStateOf("BB-555") }
    var newBusOp by remember { mutableStateOf("SkyExpress") }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Demo Data Manager", subtitle = "Developer simulation controls", onBack = onBack, trailing = { DemoModePill("DEV ONLY") })
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BlinkCard {
                Text("Quick Simulation Actions", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BlinkPrimaryButton("Advance Buses", onClick = { MockRepository.tickBusSimulation() }, modifier = Modifier.weight(1f))
                    BlinkSecondaryButton("Accept Ride", onClick = { MockRepository.setRideRequestState(RideRequestState.ACCEPTED) }, modifier = Modifier.weight(1f))
                }
            }
            BlinkCard {
                Text("Add Sample Bus", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newBusNo, onValueChange = { newBusNo = it }, label = { Text("Bus No") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = newBusOp, onValueChange = { newBusOp = it }, label = { Text("Operator") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                BlinkPrimaryButton("Add to Demo Fleet", onClick = {
                    MockRepository.addDemoBus(newBusNo, newBusOp, "Central Bus Stand", "Airport", 75)
                }, modifier = Modifier.fillMaxWidth())
            }
            BlinkSectionHeader("Manage Fleet Status (${buses.size})")
            buses.forEach { b ->
                BlinkCard {
                    Text("${b.busNumber} • ${b.origin} → ${b.destination}", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    Text("Status: ${b.status.name} • ETA ${b.etaMinutes} min", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BlinkSecondaryButton("On Time", onClick = { MockRepository.updateBusStatus(b.id, BusStatus.ON_TIME) }, modifier = Modifier.weight(1f))
                        BlinkSecondaryButton("Delay", onClick = { MockRepository.updateBusStatus(b.id, BusStatus.DELAYED); MockRepository.adjustBusEta(b.id, 6) }, modifier = Modifier.weight(1f))
                        BlinkSecondaryButton("Cancel", contentColor = StatusRed, onClick = { MockRepository.updateBusStatus(b.id, BusStatus.CANCELLED) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

