package com.blinkbus.app.ui.home

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.unit.lerp as lerpDp
import kotlin.math.roundToInt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.blinkbus.app.R
import com.blinkbus.app.data.mock.BookingStatus
import com.blinkbus.app.data.mock.BusStatus
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkSectionHeader
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.pressScale
import com.blinkbus.app.ui.theme.BlinkRadii
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusAmber
import com.blinkbus.app.ui.theme.StatusGreen
import com.blinkbus.app.ui.theme.SunsetOrange
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.WarmAmber
import java.util.Calendar

// Refined editorial palette dedicated to the redesigned Home experience
private val HomeCanvas = Color(0xFFF4F6FA)
private val HomeCardBorder = Color(0xFFE3E8F0)
private val HomeHeroInk = Color(0xFF071525)
private val HomeSlateBody = Color(0xFF4B5D70)
private val HomeDarkCtaBase = Color(0xFF0B1C2E)

private fun timeAwareGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Welcome back"
    }
}

@Composable
fun HomeDashboardScreen(
    isActiveTab: Boolean = true,
    onOpenSearch: () -> Unit,
    onOpenBusSearch: () -> Unit,
    onOpenBlinkRide: () -> Unit,
    onOpenTourism: () -> Unit,
    onOpenLostFound: () -> Unit,
    onOpenContactStaff: () -> Unit,
    onOpenConnect: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenBookings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onTrackBus: (String) -> Unit,
    onOpenDestination: (String) -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val drivers by MockRepository.cabDrivers.collectAsState()
    val profile by MockRepository.userProfile.collectAsState()
    val bookings by MockRepository.bookings.collectAsState()
    val notifications by MockRepository.notifications.collectAsState()

    val hasUnread = remember(notifications) { notifications.any { it.isUnread } }
    val upcomingTrip = remember(bookings) {
        bookings.firstOrNull { it.status == BookingStatus.UPCOMING && !it.busId.isNullOrBlank() }
    }
    val greeting = remember { timeAwareGreeting() }
    val displayFirstName = remember(profile.firstName) {
        profile.firstName.trim().ifBlank { "Traveller" }
    }
    val initials = remember(displayFirstName) {
        displayFirstName.take(1).uppercase()
    }

    val scrollState = rememberScrollState()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val scope = rememberCoroutineScope()
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val statusBarTopDp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val heroHeight = (screenHeightDp * 0.45f).coerceIn(320f, 430f).dp
    val collapsedHeaderHeight = statusBarTopDp + 72.dp
    // Snap distance lands Bus/Blink Ride cleanly below the sticky bar while hero fades to 100% invisible
    val maxCollapsePx = with(density) { (heroHeight - collapsedHeaderHeight).toPx().coerceAtLeast(1f) }
    val collapseFraction = (scrollState.value / maxCollapsePx).coerceIn(0f, 1f)

    // Binary snap: either hero is completely visible (0) or completely collapsed (maxCollapsePx)
    LaunchedEffect(scrollState.isScrollInProgress, maxCollapsePx) {
        if (!scrollState.isScrollInProgress) {
            val maxInt = maxCollapsePx.roundToInt()
            val cur = scrollState.value
            if (cur in 1 until maxInt) {
                val target = if (cur >= (maxInt * 0.45f).roundToInt()) maxInt else 0
                scrollState.animateScrollTo(
                    value = target,
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 380f)
                )
            }
        }
    }

    // Dynamic status bar icons ONLY while Home is the actively visible tab
    val useLightStatusIcons = collapseFraction < 0.55f
    val view = LocalView.current
    DisposableEffect(view, useLightStatusIcons, isActiveTab) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (isActiveTab) {
            controller?.isAppearanceLightStatusBars = !useLightStatusIcons
        }
        onDispose { }
    }

    LaunchedEffect(view, isActiveTab, useLightStatusIcons) {
        if (isActiveTab) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = !useLightStatusIcons
            delay(150)
            controller?.isAppearanceLightStatusBars = !useLightStatusIcons
        }
    }

    // Subtle crisp fade-in on first entry only
    val shouldAnimate = remember { !MockRepository.hasPlayedHomeEntrance }
    var entered by remember { mutableStateOf(!shouldAnimate) }
    LaunchedEffect(Unit) {
        if (shouldAnimate) {
            MockRepository.hasPlayedHomeEntrance = true
            entered = true
        }
    }
    val contentAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "home_entry_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeCanvas)
    ) {
        // ─────────────────────────────────────────────────────────────────────
        // SCROLLABLE CONTENT: Full-bleed Hero (45%) + Feed
        // ─────────────────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 108.dp)
        ) {
            // Hero image clipped cleanly so parallax never leaks downward
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroHeight)
                    .clipToBounds()
                    .background(HomeHeroInk.copy(alpha = (1f - ((collapseFraction - 0.50f) / 0.42f).coerceIn(0f, 1f))))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.home_hero_ambient),
                    contentDescription = "BlinkBus city twilight flyover",
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = scrollState.value * 0.30f
                            alpha = (1f - ((collapseFraction - 0.50f) / 0.42f).coerceIn(0f, 1f))
                        }
                )

                // Top atmospheric scrim for greeting & status bar legibility
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    HomeHeroInk.copy(alpha = 0.78f),
                                    HomeHeroInk.copy(alpha = 0.34f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Subtle bottom gradient blending hero smoothly into page canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.50f to HomeCanvas.copy(alpha = 0.22f),
                                0.82f to HomeCanvas.copy(alpha = 0.72f),
                                1.0f to HomeCanvas
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = contentAlpha
                        val collapseTightenPx = with(density) { 42.dp.toPx() } * collapseFraction
                        translationY = -collapseTightenPx
                    }
                    .padding(top = 48.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
            // ─────────────────────────────────────────────────────────────────
            // LAYER 3: Compact Flagship CTAs — Bus & Blink Ride (Illustrated)
            // ─────────────────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IllustratedVehicleCtaCard(
                    title = "Bus",
                    subtitle = "Routes & seats",
                    illRes = R.drawable.ill_home_bus_cta,
                    containerColor = MidnightNavy,
                    titleColor = PureWhite,
                    subtitleColor = PureWhite.copy(alpha = 0.72f),
                    borderColor = MidnightNavy,
                    onClick = onOpenBusSearch,
                    modifier = Modifier.weight(1f)
                )
                IllustratedVehicleCtaCard(
                    title = "Blink Ride",
                    subtitle = "Shared cabs",
                    illRes = R.drawable.ill_home_ride_cta,
                    containerColor = PureWhite,
                    titleColor = MidnightNavy,
                    subtitleColor = HomeSlateBody,
                    borderColor = HomeCardBorder,
                    onClick = onOpenBlinkRide,
                    modifier = Modifier.weight(1f)
                )
            }

            // ─────────────────────────────────────────────────────────────────
            // LAYER 4: Quick Utility Strip with Personality Illustrations
            // ─────────────────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickUtilityTile(
                    label = "Bookings",
                    illRes = R.drawable.ill_home_bookings,
                    onClick = onOpenBookings,
                    modifier = Modifier.weight(1f)
                )
                QuickUtilityTile(
                    label = "Staff Help",
                    illRes = R.drawable.ill_home_staff,
                    onClick = onOpenContactStaff,
                    modifier = Modifier.weight(1f)
                )
                QuickUtilityTile(
                    label = "Play Games",
                    illRes = R.drawable.ill_home_games,
                    onClick = onOpenGames,
                    modifier = Modifier.weight(1f)
                )
            }

            // ─────────────────────────────────────────────────────────────────
            // LAYER 5: Contextual Upcoming Trip Shortcut (Dynamic Super-App)
            // ─────────────────────────────────────────────────────────────────
            if (upcomingTrip != null && upcomingTrip.busId != null) {
                val liveBus = buses.firstOrNull { it.id == upcomingTrip.busId }
                Surface(
                    onClick = { onTrackBus(upcomingTrip.busId) },
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightNavy,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .pressScale(0.98f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PureWhite.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsBus,
                                contentDescription = null,
                                tint = SunsetOrange,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "UPCOMING TRIP",
                                    color = SunsetOrange,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                if (liveBus != null) {
                                    Text(
                                        text = "·  ETA ${liveBus.etaMinutes} min",
                                        color = Color(0xFF4ADE80),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = upcomingTrip.title,
                                color = PureWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${upcomingTrip.seatSummary}  •  ${upcomingTrip.time}",
                                color = PureWhite.copy(alpha = 0.68f),
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Track trip",
                                tint = PureWhite,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            // ─────────────────────────────────────────────────────────────────
            // LAYER 6: Discover Udaipur — Editorial Feature + Destination Rail
            // ─────────────────────────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                HomeSectionHeading(
                    title = "Discover Udaipur",
                    actionLabel = "Explore all",
                    onAction = onOpenTourism,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )

                // Full-width editorial banner card
                Surface(
                    onClick = onOpenTourism,
                    shape = RoundedCornerShape(22.dp),
                    color = MidnightNavy,
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .height(166.dp)
                        .pressScale(0.98f)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.dest_lake_palace),
                            contentDescription = "Discover Udaipur",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            HomeHeroInk.copy(alpha = 0.18f),
                                            HomeHeroInk.copy(alpha = 0.56f),
                                            HomeHeroInk.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Explore,
                                        contentDescription = null,
                                        tint = WarmAmber,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "BLINK TOURISM",
                                        color = WarmAmber,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.1.sp
                                    )
                                }
                                Text(
                                    text = "City Loops & Heritage Guides",
                                    color = PureWhite,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.3).sp
                                )
                                Text(
                                    text = "Curated sightseeing passes & local experts",
                                    color = PureWhite.copy(alpha = 0.84f),
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Open tourism",
                                    tint = MidnightNavy,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                // Edge-to-edge Destination Photography Carousel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MockRepository.destinations.forEach { dest ->
                        Surface(
                            onClick = { onOpenDestination(dest.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, HomeCardBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .width(204.dp)
                                .pressScale(0.97f)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .background(dest.accentColor)
                                ) {
                                    if (dest.imageRes != null) {
                                        Image(
                                            painter = painterResource(id = dest.imageRes),
                                            contentDescription = dest.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color.Black.copy(alpha = 0.25f),
                                                            Color.Transparent,
                                                            Color.Black.copy(alpha = 0.42f)
                                                        )
                                                    )
                                                )
                                        )
                                    }
                                    // Top-left category pill
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = HomeHeroInk.copy(alpha = 0.72f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = dest.tag,
                                            color = PureWhite,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    // Top-right crisp rating pill
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = PureWhite.copy(alpha = 0.94f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = SunsetOrange,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "${dest.rating}",
                                                color = MidnightNavy,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = dest.name,
                                        color = MidnightNavy,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${dest.city}  ·  ${dest.suggestedDuration}",
                                        color = HomeSlateBody,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ─────────────────────────────────────────────────────────────────
            // LAYER 7: Nearby Right Now — Live Transit & Rides Carousel
            // ─────────────────────────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HomeSectionHeading(
                    title = "Nearby Right Now",
                    actionLabel = "See all",
                    onAction = onOpenBusSearch,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    buses.take(3).forEach { bus ->
                        val statusColor = when (bus.status) {
                            BusStatus.ON_TIME -> StatusGreen
                            BusStatus.DELAYED -> StatusAmber
                            else -> TextMuted
                        }
                        Surface(
                            onClick = { onTrackBus(bus.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, HomeCardBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .width(248.dp)
                                .pressScale(0.97f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MidnightNavy
                                    ) {
                                        Text(
                                            text = bus.busNumber,
                                            color = PureWhite,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(statusColor)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = when (bus.status) {
                                            BusStatus.ON_TIME -> "On time"
                                            BusStatus.DELAYED -> "Delayed"
                                            else -> "No signal"
                                        },
                                        color = statusColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${bus.etaMinutes} min",
                                        color = MidnightNavy,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${bus.origin} → ${bus.destination}",
                                        color = MidnightNavy,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${bus.distanceAwayKm} km away  ·  ${bus.busType}",
                                        color = HomeSlateBody,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    drivers.take(2).forEach { cab ->
                        Surface(
                            onClick = onOpenBlinkRide,
                            shape = RoundedCornerShape(18.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, HomeCardBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .width(236.dp)
                                .pressScale(0.97f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SunsetOrange.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "Blink Ride",
                                            color = SunsetOrange,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = "${cab.pickupEtaMinutes} min",
                                        color = MidnightNavy,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "To ${cab.routeDestination}",
                                        color = MidnightNavy,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${cab.vehicleModel}  ·  ${cab.seatsAvailable} seats",
                                        color = HomeSlateBody,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ─────────────────────────────────────────────────────────────────
            // LAYER 8: More Services — Refined Lost & Found / Blink Connect
            // ─────────────────────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeSectionHeading(title = "More Services")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EditorialServiceCard(
                        tag = "SAFE DESK",
                        title = "Lost & Found",
                        subtitle = "Track or report misplaced items",
                        illRes = R.drawable.ill_home_lost_found,
                        accent = SunsetOrange,
                        onClick = onOpenLostFound,
                        modifier = Modifier.weight(1f)
                    )
                    EditorialServiceCard(
                        tag = "PRIVACY FIRST",
                        title = "Blink Connect",
                        subtitle = "Meet travellers on your route",
                        illRes = R.drawable.ill_home_connect,
                        accent = MidnightNavy,
                        onClick = onOpenConnect,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        }

        // ─────────────────────────────────────────────────────────────────────
        // ALWAYS-VISIBLE STICKY OVERLAY: Morphing Pill Search + Bell + Profile
        // ─────────────────────────────────────────────────────────────────────
        val mistAlpha = ((collapseFraction - 0.55f) / 0.45f).coerceIn(0f, 1f)
        val greetingAlpha = (1f - collapseFraction * 2.4f).coerceIn(0f, 1f)
        val actionSizeDp = lerpDp(42.dp, 50.dp, collapseFraction)
        val bellBg = lerpColor(PureWhite.copy(alpha = 0.16f), PureWhite, collapseFraction)
        val bellBorder = lerpColor(PureWhite.copy(alpha = 0.30f), Color(0xFFE2E8F0), collapseFraction)
        val bellTint = lerpColor(PureWhite, MidnightNavy, collapseFraction)
        val actionElevation = lerpDp(0.dp, 4.dp, collapseFraction)

        // Subtle soft white mist behind the collapsed top row for clean contrast
        if (mistAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(collapsedHeaderHeight + 22.dp)
                    .background(
                        Brush.verticalGradient(
                            0.0f to HomeCanvas.copy(alpha = 0.90f * mistAlpha),
                            0.55f to HomeCanvas.copy(alpha = 0.68f * mistAlpha),
                            0.84f to HomeCanvas.copy(alpha = 0.28f * mistAlpha),
                            1.0f to Color.Transparent
                        )
                    )
            )
        }

        // Greeting (stacked: greeting line + large THIN user name below; no eyebrow label)
        if (greetingAlpha > 0.01f) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = statusBarTopDp + 14.dp, start = 20.dp, end = 126.dp)
                    .graphicsLayer {
                        alpha = greetingAlpha
                        translationY = -collapseFraction * 36f
                    }
            ) {
                Text(
                    text = "$greeting,",
                    color = PureWhite.copy(alpha = 0.88f),
                    fontSize = 17.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = (-0.1).sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = displayFirstName,
                    color = PureWhite,
                    fontSize = 36.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Thin,
                    letterSpacing = (-0.8).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Always-visible Bell & Profile buttons (smoothly grow 42dp -> 50dp as hero collapses)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = statusBarTopDp + 10.dp, end = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onOpenNotifications,
                shape = CircleShape,
                color = bellBg,
                shadowElevation = actionElevation,
                border = BorderStroke(0.9.dp, bellBorder),
                modifier = Modifier
                    .size(actionSizeDp)
                    .pressScale(0.92f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = bellTint,
                        modifier = Modifier.size(lerpDp(20.dp, 23.dp, collapseFraction))
                    )
                    if (hasUnread) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(
                                    top = lerpDp(9.dp, 11.dp, collapseFraction),
                                    end = lerpDp(9.dp, 11.dp, collapseFraction)
                                )
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(SunsetOrange)
                                .border(1.dp, lerpColor(HomeHeroInk, PureWhite, collapseFraction), CircleShape)
                        )
                    }
                }
            }

            Surface(
                onClick = onOpenProfile,
                shape = CircleShape,
                color = SunsetOrange,
                shadowElevation = actionElevation,
                border = BorderStroke(1.2.dp, lerpColor(PureWhite.copy(alpha = 0.72f), Color(0xFFE2E8F0), collapseFraction)),
                modifier = Modifier
                    .size(actionSizeDp)
                    .pressScale(0.92f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(SunsetOrange, Color(0xFFEA580C))
                        )
                    )
                ) {
                    Text(
                        text = initials,
                        color = PureWhite,
                        fontSize = lerpDp(16.dp, 18.dp, collapseFraction).value.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Dynamic Solid White Pill Search Bar: ascends, narrows from right, matches 50dp row height
        val searchTopDp = lerpDp(heroHeight - 26.dp, statusBarTopDp + 10.dp, collapseFraction)
        val searchEndDp = lerpDp(18.dp, 136.dp, collapseFraction)
        val searchHeightDp = lerpDp(52.dp, 50.dp, collapseFraction)
        val searchElevation = lerpDp(9.dp, 5.dp, collapseFraction)

        Surface(
            onClick = onOpenSearch,
            shape = CircleShape,
            color = PureWhite,
            shadowElevation = searchElevation,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = searchTopDp, start = 18.dp, end = searchEndDp)
                .height(searchHeightDp)
                .pressScale(0.985f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(lerpDp(32.dp, 28.dp, collapseFraction))
                        .clip(CircleShape)
                        .background(SunsetOrange.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = SunsetOrange,
                        modifier = Modifier.size(lerpDp(18.dp, 16.dp, collapseFraction))
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (collapseFraction > 0.65f) "Where to?" else "Where do you want to go?",
                    color = HomeSlateBody,
                    fontSize = lerpDp(15.dp, 14.dp, collapseFraction).value.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (collapseFraction < 0.45f) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.graphicsLayer {
                            alpha = (1f - collapseFraction / 0.45f).coerceIn(0f, 1f)
                        }
                    ) {
                        Text(
                            text = "Demo",
                            color = MidnightNavy,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IllustratedVehicleCtaCard(
    title: String,
    subtitle: String,
    illRes: Int,
    containerColor: Color,
    titleColor: Color,
    subtitleColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 3.dp,
        modifier = modifier
            .height(136.dp)
            .pressScale(0.965f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = illRes),
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(126.dp)
                    .height(82.dp)
                    .padding(end = 4.dp, bottom = 0.dp)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 14.dp, top = 14.dp, end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    color = titleColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickUtilityTile(
    label: String,
    illRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HomeCardBorder),
        shadowElevation = 1.dp,
        modifier = modifier.pressScale(0.96f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(id = illRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = label,
                color = MidnightNavy,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EditorialServiceCard(
    tag: String,
    title: String,
    subtitle: String,
    illRes: Int,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HomeCardBorder),
        shadowElevation = 1.dp,
        modifier = modifier
            .height(138.dp)
            .pressScale(0.97f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Image(
                    painter = painterResource(id = illRes),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(46.dp)
                )
                Text(
                    text = tag,
                    color = accent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = MidnightNavy,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    color = HomeSlateBody,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeSectionHeading(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = MidnightNavy,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp
        )
        if (actionLabel != null && onAction != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(
                    text = actionLabel,
                    color = SunsetOrange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = SunsetOrange,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

private data class HardcodedLocationSuggestion(
    val name: String,
    val subtitle: String,
    val category: String
)

private val HardcodedDestinations = listOf(
    // Primary Udaipur ↔ Chittorgarh stops (via Mangalwad)
    HardcodedLocationSuggestion("Udaipur City (Udiapole)", "Main Bus Stand, Udaipur", "Stop"),
    HardcodedLocationSuggestion("Debari", "Outskirts Stop, Udaipur", "Stop"),
    HardcodedLocationSuggestion("Dabok (Airport Rd)", "Maharana Pratap Airport, Udaipur", "Stop"),
    HardcodedLocationSuggestion("Bhatewar", "Via Mangalwad, Udaipur", "Stop"),
    HardcodedLocationSuggestion("Mangalwad", "Midway Stop, Chittorgarh", "Stop"),
    HardcodedLocationSuggestion("Bhadsora", "Sanwariya Seth Turn, Chittorgarh", "Stop"),
    HardcodedLocationSuggestion("Bansen", "Near Chittorgarh", "Stop"),
    HardcodedLocationSuggestion("Chittorgarh Bus Stand", "Main Bus Stand, Chittorgarh", "Stop"),
    // Alternate Udaipur ↔ Chittorgarh stops (via Fatehnagar)
    HardcodedLocationSuggestion("Mavli", "Via Fatehnagar, Udaipur", "Stop"),
    HardcodedLocationSuggestion("Fatehnagar", "Town Stop, Udaipur", "Stop"),
    HardcodedLocationSuggestion("Bhupalsagar", "Between Fatehnagar & Kapasan", "Stop"),
    HardcodedLocationSuggestion("Kapasan", "Town Stop, Chittorgarh", "Stop"),
    // Popular nearby stops & landmarks
    HardcodedLocationSuggestion("Udaipur City Railway Station", "Station Road, Udaipur", "Station"),
    HardcodedLocationSuggestion("Pratap Nagar Chauraha", "Pratap Nagar, Udaipur", "Stop"),
    HardcodedLocationSuggestion("MLSU University", "Pratap Nagar, Udaipur", "Landmark"),
    HardcodedLocationSuggestion("Hiran Magri Sector 4", "Residential Hub, Udaipur", "Area"),
    HardcodedLocationSuggestion("Fateh Sagar Lake", "Promenade, Udaipur", "Landmark"),
    HardcodedLocationSuggestion("City Palace", "Old City, Udaipur", "Landmark"),
    HardcodedLocationSuggestion("Sukher Circle", "Marble Market, Udaipur", "Stop"),
    HardcodedLocationSuggestion("Eklingji", "Temple Stop, Towards Nathdwara", "Stop"),
    HardcodedLocationSuggestion("Delwara", "Near Eklingji, Rajsamand", "Stop"),
    HardcodedLocationSuggestion("Chittorgarh Railway Station", "Station Road, Chittorgarh", "Station"),
    HardcodedLocationSuggestion("Chittorgarh Fort", "Heritage Landmark, Chittorgarh", "Landmark"),
    HardcodedLocationSuggestion("Nimbahera", "Via Chittorgarh (South-East)", "Stop"),
    HardcodedLocationSuggestion("Nathdwara", "Via Eklingji, Rajsamand", "Stop")
)

@Composable
fun DestinationSearchScreen(
    onBack: () -> Unit,
    onPickDestination: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val trimmedQuery = query.trim()
    val recents by MockRepository.recentSearches.collectAsState()
    val profile by MockRepository.userProfile.collectAsState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current

    // Enforce white status bar icons over the dark Midnight Navy header without racing Home's state
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        window?.let { WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = false }
        onDispose { }
    }

    LaunchedEffect(view) {
        val window = (view.context as? Activity)?.window
        window?.let { WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = false }
        delay(150)
        window?.let { WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = false }
    }

    LaunchedEffect(Unit) {
        delay(120)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    val filtered = remember(trimmedQuery) {
        if (trimmedQuery.isBlank()) {
            HardcodedDestinations
        } else {
            val q = trimmedQuery.lowercase()
            HardcodedDestinations
                .filter {
                    it.name.lowercase().contains(q) ||
                        it.subtitle.lowercase().contains(q) ||
                        it.category.lowercase().contains(q)
                }
                .sortedWith(
                    compareBy<HardcodedLocationSuggestion>(
                        { !it.name.lowercase().startsWith(q) },
                        { !it.name.lowercase().split(" ", "(", "-").any { w -> w.startsWith(q) } },
                        { !it.name.lowercase().contains(q) },
                        { it.name }
                    )
                )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6F9))
    ) {
        // Midnight Navy hero header fading seamlessly into the cloud canvas
        Box(modifier = Modifier.fillMaxWidth()) {
            // Ultra-smooth multi-stop vertical gradient (zero hard edges or abrupt blur lines)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0.00f to MidnightNavy,
                            0.42f to MidnightNavy,
                            0.58f to Color(0xFF1C3B57),
                            0.72f to Color(0xFF47647D),
                            0.84f to Color(0xFF9EB0C0),
                            0.93f to Color(0xFFDCE5ED),
                            1.00f to Color(0xFFF3F6F9)
                        )
                    )
            ) {
                // Soft full-width frosted sheen that ramps smoothly from 0 alpha (no hard top edge)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                0.00f to Color.Transparent,
                                0.48f to Color.Transparent,
                                0.74f to PureWhite.copy(alpha = 0.16f),
                                0.90f to PureWhite.copy(alpha = 0.36f),
                                1.00f to Color(0xFFF3F6F9)
                            )
                        )
                )

                // Subtle graphic route-line accent echoing a real transit corridor map
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(width = 190.dp, height = 140.dp)
                ) {
                    val arc = Path().apply {
                        moveTo(size.width * 0.12f, size.height * 0.85f)
                        cubicTo(
                            size.width * 0.35f, size.height * 0.18f,
                            size.width * 0.72f, size.height * 0.52f,
                            size.width * 0.90f, size.height * 0.14f
                        )
                    }
                    drawPath(
                        path = arc,
                        color = Color(0xFFFF9A4D).copy(alpha = 0.32f),
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    )
                    drawCircle(
                        color = Color(0xFF4FD1C5).copy(alpha = 0.65f),
                        radius = 5.dp.toPx(),
                        center = Offset(size.width * 0.12f, size.height * 0.85f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = SunsetOrange.copy(alpha = 0.90f),
                        radius = 5.5.dp.toPx(),
                        center = Offset(size.width * 0.90f, size.height * 0.14f)
                    )
                    drawCircle(
                        color = SunsetOrange.copy(alpha = 0.25f),
                        radius = 12.dp.toPx(),
                        center = Offset(size.width * 0.90f, size.height * 0.14f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 84.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.14f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Where to?",
                        color = PureWhite,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.8).sp
                    )
                }
            }

            // Elevated search pill nestled right across the frosted gradient transition
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, bottom = 2.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = MidnightNavy,
                        fontSize = 17.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    placeholder = {
                        Text(
                            text = "Search stop or city",
                            fontSize = 17.5.sp,
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(SunsetOrange.copy(alpha = 0.13f))
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = SunsetOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (trimmedQuery.isBlank()) {
                // Compact neutral pill buttons (minimal vertical footprint, no heavy colors)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { onPickDestination("Udaipur City (Udiapole)") },
                        shape = RoundedCornerShape(50),
                        color = PureWhite,
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = MidnightNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Current Location",
                                color = MidnightNavy,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        onClick = { onPickDestination(profile.savedHome) },
                        shape = RoundedCornerShape(50),
                        color = PureWhite,
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Home,
                                contentDescription = null,
                                tint = MidnightNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Home",
                                color = MidnightNavy,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Bus Class quick preference card (neutral — no demo route leaked before search)
                val selectedClass by MockRepository.selectedBusClass.collectAsState()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BUS CLASS",
                            color = Color(0xFF64748B),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = selectedClass?.subtitle ?: "All classes • UDR–CHG ₹130+",
                            color = TextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, Color(0xFFE5ECF2)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            com.blinkbus.app.data.mock.BusClass.entries.forEach { busClass ->
                                val isSelected = busClass == selectedClass
                                Surface(
                                    onClick = {
                                        MockRepository.setSelectedBusClass(
                                            if (isSelected) null else busClass
                                        )
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) SunsetOrange else Color(0xFFF3F6F9),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) SunsetOrange else Color(0xFFE2E8F0)
                                    )
                                ) {
                                    Text(
                                        text = busClass.shortLabel,
                                        color = if (isSelected) PureWhite else MidnightNavy,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Recent trips styled like a compact transit-timeline card
                if (recents.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "RECENT TRIPS",
                            color = Color(0xFF64748B),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, Color(0xFFE5ECF2)),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                recents.forEachIndexed { idx, r ->
                                    val hasArrow = r.contains("→")
                                    val fromLabel = if (hasArrow) r.substringBefore("→").trim() else null
                                    val toLabel = if (hasArrow) r.substringAfter("→").trim() else r

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onPickDestination(toLabel) }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                            modifier = Modifier.width(16.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .border(1.8.dp, MidnightNavy, CircleShape)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .width(1.8.dp)
                                                    .height(8.dp)
                                                    .background(Color(0xFFCBD5E1))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(SunsetOrange)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = toLabel,
                                                color = MidnightNavy,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (fromLabel != null) {
                                                Text(
                                                    text = "from $fromLabel",
                                                    color = TextSecondary,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    if (idx < recents.lastIndex) {
                                        HorizontalDivider(
                                            color = Color(0xFFF1F5F9),
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(start = 42.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Compact real-time search results so more items fit above the keyboard
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (filtered.isEmpty()) "NO MATCHES" else "RESULTS · ${filtered.size}",
                        color = Color(0xFF64748B),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    if (filtered.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, Color(0xFFE5ECF2)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Nothing found for \"$trimmedQuery\"",
                                    fontSize = 15.sp,
                                    color = MidnightNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Try Udaipur, Dabok, Bhatewar, or Chittorgarh.",
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, Color(0xFFE5ECF2)),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                filtered.forEachIndexed { idx, loc ->
                                    val annotatedName = remember(loc.name, trimmedQuery) {
                                        buildAnnotatedString {
                                            val matchIndex = loc.name.indexOf(trimmedQuery, ignoreCase = true)
                                            if (matchIndex >= 0) {
                                                append(loc.name.substring(0, matchIndex))
                                                withStyle(
                                                    SpanStyle(
                                                        color = SunsetOrange,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                ) {
                                                    append(loc.name.substring(matchIndex, matchIndex + trimmedQuery.length))
                                                }
                                                append(loc.name.substring(matchIndex + trimmedQuery.length))
                                            } else {
                                                append(loc.name)
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onPickDestination(loc.name) }
                                            .padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (loc.category == "Station") Color(0xFFFFF4E4) else Color(0xFFEAF7F4))
                                        ) {
                                            Icon(
                                                imageVector = if (loc.category == "Station") Icons.Rounded.DirectionsBus else Icons.Rounded.LocationOn,
                                                contentDescription = null,
                                                tint = if (loc.category == "Station") SunsetOrange else Color(0xFF0A8F7D),
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = annotatedName,
                                            fontSize = 14.5.sp,
                                            color = MidnightNavy,
                                            fontWeight = FontWeight.Normal,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = Color(0xFFF1F5F9)
                                        ) {
                                            Text(
                                                text = loc.category.uppercase(),
                                                color = Color(0xFF64748B),
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.4.sp,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    if (idx < filtered.lastIndex) {
                                        HorizontalDivider(
                                            color = Color(0xFFF1F5F9),
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(start = 58.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
