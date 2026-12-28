package com.blinkbus.app.ui.secondary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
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
        profile.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("").ifBlank { "AS" }
    }
    val profileScroll = rememberScrollState()
    val pageBg = Color(0xFFF3F6FA)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
            .verticalScroll(profileScroll)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 18.dp, bottom = 108.dp, start = 18.dp, end = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Left-aligned bold "Profile" heading (exact reference match)
        Text(
            text = "Profile",
            color = MidnightNavy,
            fontSize = 31.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
            modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
        )

        // Ticket-Style Midnight Navy Identity Card with Semicircular Side Notches & Dashed Line
        ProfileTicketCard(
            initials = initials,
            fullName = profile.fullName,
            email = profile.email,
            phone = profile.phone,
            tripsCount = bookings.size,
            savedPlacesCount = recentSearches.size,
            notchBgColor = pageBg
        )

        // Two Pastel Quick-Action Bento Tiles (Notifications & Saved places)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onOpenNotifications,
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFFCEAD7),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = Color(0xFFB45309),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Notifications",
                        color = MidnightNavy,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (unreadCount > 0) "$unreadCount new updates" else "All caught up",
                        color = Color(0xFF5A6577),
                        fontSize = 12.5.sp,
                        maxLines = 1
                    )
                }
            }

            Surface(
                onClick = {},
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFDEF1EB),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Saved places",
                        color = MidnightNavy,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = profile.savedHome,
                        color = Color(0xFF5A6577),
                        fontSize = 12.5.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // "Your account" Grouped White Card
        ProfileSectionGroup(title = "Your account") {
            ProfileSettingsRow(
                icon = Icons.Outlined.Person,
                badgeBg = Color(0xFFEAF1FE),
                iconTint = Color(0xFF2563EB),
                title = "Personal information",
                subtitle = "Name, email and phone"
            )
            HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
            ProfileSettingsRow(
                icon = Icons.Outlined.Language,
                badgeBg = Color(0xFFFCEBD8),
                iconTint = Color(0xFFB45309),
                title = "Language",
                subtitle = profile.language
            )
            HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
            ProfileSettingsRow(
                icon = Icons.Outlined.ChatBubbleOutline,
                badgeBg = Color(0xFFEEF2F6),
                iconTint = Color(0xFF1E293B),
                title = "Contact preference",
                subtitle = profile.communicationPref
            )
            HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
            ProfileSettingsRow(
                icon = Icons.Outlined.VerifiedUser,
                badgeBg = Color(0xFFE1F3EC),
                iconTint = Color(0xFF0F766E),
                title = "Privacy and security",
                subtitle = "Location hidden in Blink Connect"
            )
        }

        // "Support and more" Grouped White Card
        ProfileSectionGroup(title = "Support and more") {
            ProfileSettingsRow(
                icon = Icons.Outlined.HelpOutline,
                badgeBg = Color(0xFFEEF2F6),
                iconTint = Color(0xFF1E293B),
                title = "Help and support",
                subtitle = "FAQs and complaints"
            )
            HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
            ProfileSettingsRow(
                icon = Icons.Outlined.Description,
                badgeBg = Color(0xFFEEF2F6),
                iconTint = Color(0xFF1E293B),
                title = "Terms and conditions",
                subtitle = "How BlinkBus works"
            )
            HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
            ProfileSettingsRow(
                icon = Icons.Outlined.Storage,
                badgeBg = Color(0xFFEEF2F6),
                iconTint = Color(0xFF1E293B),
                title = "Demo data",
                subtitle = "For developers",
                onClick = onOpenDemoManager
            )
            HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
            ProfileSettingsRow(
                icon = Icons.Rounded.DirectionsBus,
                badgeBg = Color(0xFFEEF2F6),
                iconTint = Color(0xFF1E293B),
                title = "Backend roles",
                subtitle = "NH 58 live Rider, Conductor & Cab",
                onClick = onOpenLegacyRoles
            )
        }

        // Clean Outlined Log out Button
        Surface(
            onClick = onLogout,
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
            border = BorderStroke(1.2.dp, Color(0xFFE5CEC9)),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "Log out",
                    color = Color(0xFF993026),
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ProfileTicketCard(
    initials: String,
    fullName: String,
    email: String,
    phone: String,
    tripsCount: Int,
    savedPlacesCount: Int,
    notchBgColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MidnightNavy)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Identity Row: Orange Squircle Initials + Name, Email, Phone
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 22.dp, top = 24.dp, bottom = 22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(VibrantTeal)
                ) {
                    Text(
                        text = initials,
                        color = MidnightNavy,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                }
                Spacer(Modifier.width(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fullName,
                        color = PureWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = email,
                        color = PureWhite.copy(alpha = 0.78f),
                        fontSize = 13.5.sp,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = phone,
                        color = PureWhite.copy(alpha = 0.68f),
                        fontSize = 13.5.sp,
                        maxLines = 1
                    )
                }
            }

            // Perforation Divider Row: Left semicircular notch + dashed line + Right semicircular notch
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
            ) {
                val midY = size.height / 2f
                val notchRadius = 11.dp.toPx()

                // Dashed perforation line stretching between notches
                drawLine(
                    color = Color.White.copy(alpha = 0.25f),
                    start = Offset(notchRadius + 8.dp.toPx(), midY),
                    end = Offset(size.width - notchRadius - 8.dp.toPx(), midY),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                )

                // Left & right ticket cutout notches matching screen background
                drawCircle(
                    color = notchBgColor,
                    radius = notchRadius,
                    center = Offset(0f, midY)
                )
                drawCircle(
                    color = notchBgColor,
                    radius = notchRadius,
                    center = Offset(size.width, midY)
                )
            }

            // Lower Stats Row: Trips | Saved places | Active Account
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 24.dp),
                verticalAlignment = Alignment.Top
            ) {
                ProfileTicketStat(
                    value = "$tripsCount",
                    label = "Trips",
                    modifier = Modifier.weight(0.9f)
                )
                ProfileTicketStat(
                    value = "$savedPlacesCount",
                    label = "Saved places",
                    modifier = Modifier.weight(1.1f)
                )
                ProfileTicketStat(
                    value = "Active",
                    label = "Account",
                    valueColor = Color(0xFF4ADE80),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfileTicketStat(
    value: String,
    label: String,
    valueColor: Color = PureWhite,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            color = valueColor,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            maxLines = 1
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = PureWhite.copy(alpha = 0.62f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileSectionGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            color = Color(0xFF5A6577),
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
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
    badgeBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MidnightNavy
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = subtitle,
                fontSize = 12.5.sp,
                color = Color(0xFF64748B),
                maxLines = 1
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF64748B),
            modifier = Modifier.size(20.dp)
        )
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

