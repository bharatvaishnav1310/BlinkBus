package com.blinkbus.app.ui.bus

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import kotlinx.coroutines.launch
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.blinkbus.app.data.mock.BookingKind
import com.blinkbus.app.data.mock.BookingStatus
import com.blinkbus.app.data.mock.BusClass
import com.blinkbus.app.data.mock.MatchedTripSegment
import com.blinkbus.app.data.mock.StopTimelineState
import com.blinkbus.app.data.mock.TripPhase
import com.blinkbus.app.data.mock.parseMinutesOfDay
import com.blinkbus.app.data.mock.stopCode
import com.blinkbus.app.data.mock.BusStatus
import com.blinkbus.app.data.mock.DemoBooking
import com.blinkbus.app.data.mock.DemoBus
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkEmptyState
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkSecondaryButton
import com.blinkbus.app.ui.components.BlinkSectionHeader
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.DemoModePill
import com.blinkbus.app.ui.components.MapPoint
import com.blinkbus.app.ui.components.MapVehicleMarker
import com.blinkbus.app.ui.components.VectorCityMap
import com.blinkbus.app.ui.components.pressScale
import com.blinkbus.app.ui.theme.BlinkRadii
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusAmber
import com.blinkbus.app.ui.theme.StatusGreen
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft
import kotlinx.coroutines.delay

private enum class FindBusSearchPhase {
    IDLE,
    DEBOUNCING,
    SKELETON,
    SEARCHING_EMPTY,
    RESULTS,
    EMPTY
}

@Composable
private fun BusResultSkeletonCard() {
    val shimmerTransition = rememberInfiniteTransition(label = "bus_skeleton_shimmer")
    val shimmerX by shimmerTransition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE9EEF4),
            Color(0xFFF6F8FB),
            Color(0xFFE9EEF4)
        ),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 260f, 0f)
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(shimmerBrush)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.width(64.dp).height(14.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                        Box(modifier = Modifier.width(52.dp).height(10.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                    }
                    Box(modifier = Modifier.width(58.dp).height(20.dp).clip(RoundedCornerShape(999.dp)).background(shimmerBrush))
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.width(64.dp).height(14.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                        Box(modifier = Modifier.width(52.dp).height(10.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                    }
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.width(110.dp).height(12.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                        Box(modifier = Modifier.width(82.dp).height(10.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(modifier = Modifier.width(54.dp).height(18.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                        Box(modifier = Modifier.width(72.dp).height(9.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                    }
                }
            }
        }
    }
}

@Composable
fun FindBusScreen(
    onBack: () -> Unit,
    onSelectBusDetails: (String, String, String) -> Unit,
    onTrackBus: (String) -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val selectedBusClass by MockRepository.selectedBusClass.collectAsState()
    val from by MockRepository.searchOrigin.collectAsState()
    val to by MockRepository.searchDestination.collectAsState()
    val selectedDate by MockRepository.searchDate.collectAsState()

    // Future bookings allowed strictly from today up to 3 months in advance
    val today = remember { LocalDate.now() }
    val maxDate = remember(today) { today.plusMonths(3) }
    val quickDates = remember(today) { listOf(today, today.plusDays(1), today.plusDays(2)) }
    val pillFormatter = remember { DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH) }
    val shortFormatter = remember { DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH) }
    var showDatePicker by remember { mutableStateOf(false) }

    var swapRot by remember { mutableStateOf(0f) }
    var showClassMenu by remember { mutableStateOf(false) }

    val animRot by animateFloatAsState(
        targetValue = swapRot,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 400f),
        label = "swap_rot"
    )

    val nowMinutes = remember {
        val now = LocalTime.now()
        now.hour * 60 + now.minute
    }
    val hasRouteQuery = from.isNotBlank() && to.isNotBlank()
    val matchedSegments = remember(buses, from, to, hasRouteQuery, selectedBusClass, selectedDate, today, nowMinutes) {
        if (!hasRouteQuery) {
            emptyList()
        } else {
            buses
                .mapNotNull { it.matchSegment(from, to) }
            .filter { seg ->
                if (selectedDate == today) {
                    val depMin = parseMinutesOfDay(seg.fromStop.scheduledTime)
                    depMin == null || depMin >= nowMinutes
                } else {
                    true
                }
            }
            .filter { seg ->
                selectedBusClass == null || seg.bus.actualBusClass == selectedBusClass
            }
            .sortedBy { parseMinutesOfDay(it.fromStop.scheduledTime) ?: Int.MAX_VALUE }
        }
    }

    // Wait 200ms after input, then show 1s shimmer skeletons (for matches) or 800ms "Searching" spinner (for empty).
    // If returning via Back to the exact same completed search, restore results immediately with zero flicker.
    val currentSearchKey = "$from|$to|${selectedBusClass?.name}|$selectedDate"
    var searchPhase by remember {
        mutableStateOf(
            if (hasRouteQuery && MockRepository.lastCompletedBusSearchKey == currentSearchKey) {
                if (matchedSegments.isNotEmpty()) FindBusSearchPhase.RESULTS else FindBusSearchPhase.EMPTY
            } else if (!hasRouteQuery) {
                FindBusSearchPhase.IDLE
            } else {
                FindBusSearchPhase.DEBOUNCING
            }
        )
    }
    LaunchedEffect(currentSearchKey, matchedSegments.size) {
        if (!hasRouteQuery) {
            MockRepository.lastCompletedBusSearchKey = null
            searchPhase = FindBusSearchPhase.IDLE
            return@LaunchedEffect
        }
        if (MockRepository.lastCompletedBusSearchKey == currentSearchKey) {
            searchPhase = if (matchedSegments.isNotEmpty()) FindBusSearchPhase.RESULTS else FindBusSearchPhase.EMPTY
            return@LaunchedEffect
        }
        searchPhase = FindBusSearchPhase.DEBOUNCING
        delay(200L)
        if (matchedSegments.isNotEmpty()) {
            searchPhase = FindBusSearchPhase.SKELETON
            delay(1000L)
            MockRepository.lastCompletedBusSearchKey = currentSearchKey
            searchPhase = FindBusSearchPhase.RESULTS
        } else {
            searchPhase = FindBusSearchPhase.SEARCHING_EMPTY
            delay(800L)
            MockRepository.lastCompletedBusSearchKey = currentSearchKey
            searchPhase = FindBusSearchPhase.EMPTY
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudGrey)
            .verticalScroll(rememberScrollState())
    ) {
        // Light sky-blue hero header fading smoothly via gradient into CloudGrey (no solid line)
        Box(modifier = Modifier.fillMaxWidth()) {
            // Soft light-blue backdrop gradient dissolving seamlessly into CloudGrey
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFFCDE3FA),
                            0.48f to Color(0xFFDCEBFA),
                            0.78f to Color(0xFFEBF3FC),
                            1.0f to CloudGrey
                        )
                    )
            ) {
                // Subtle light-blue hills + stylized BlinkBus silhouette on the right
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Distant layered soft sky-blue hills
                    val backHill = Path().apply {
                        moveTo(w * 0.25f, h * 0.78f)
                        quadraticTo(w * 0.55f, h * 0.24f, w * 0.85f, h * 0.48f)
                        quadraticTo(w * 0.94f, h * 0.40f, w, h * 0.44f)
                        lineTo(w, h)
                        lineTo(w * 0.25f, h)
                        close()
                    }
                    drawPath(backHill, color = Color(0xFFA6C8EA).copy(alpha = 0.35f))

                    val frontHill = Path().apply {
                        moveTo(w * 0.42f, h * 0.80f)
                        quadraticTo(w * 0.72f, h * 0.44f, w, h * 0.58f)
                        lineTo(w, h)
                        lineTo(w * 0.42f, h)
                        close()
                    }
                    drawPath(frontHill, color = Color(0xFF8FB8E2).copy(alpha = 0.32f))

                    // Stylized white BlinkBus coach silhouette with Sunset Orange stripe
                    val bx = w * 0.64f
                    val by = h * 0.40f
                    val bw = w * 0.28f
                    val bh = 38.dp.toPx()
                    drawRoundRect(
                        color = PureWhite.copy(alpha = 0.96f),
                        topLeft = Offset(bx, by),
                        size = Size(bw, bh),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(9.dp.toPx(), 9.dp.toPx())
                    )
                    // Window band
                    drawRoundRect(
                        color = MidnightNavy.copy(alpha = 0.85f),
                        topLeft = Offset(bx + 6.dp.toPx(), by + 6.dp.toPx()),
                        size = Size(bw - 12.dp.toPx(), 13.dp.toPx()),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Signature Sunset Orange side stripe
                    drawRoundRect(
                        color = VibrantTeal,
                        topLeft = Offset(bx + 4.dp.toPx(), by + 23.dp.toPx()),
                        size = Size(bw - 8.dp.toPx(), 4.5.dp.toPx()),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    // Wheels
                    drawCircle(MidnightNavy, radius = 5.5.dp.toPx(), center = Offset(bx + 18.dp.toPx(), by + bh))
                    drawCircle(PureWhite, radius = 2.2.dp.toPx(), center = Offset(bx + 18.dp.toPx(), by + bh))
                    drawCircle(MidnightNavy, radius = 5.5.dp.toPx(), center = Offset(bx + bw - 18.dp.toPx(), by + bh))
                    drawCircle(PureWhite, radius = 2.2.dp.toPx(), center = Offset(bx + bw - 18.dp.toPx(), by + bh))
                }

                // Bottom fade veil blending the hills & bus edge softly into CloudGrey
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.56f to Color.Transparent,
                                0.84f to CloudGrey.copy(alpha = 0.78f),
                                1.0f to CloudGrey
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp)
            ) {
                Spacer(Modifier.height(10.dp))
                // Circular white back button
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = PureWhite,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MidnightNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Title: "Bus" (MidnightNavy) + "Search" (Sunset Orange)
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = MidnightNavy)) { append("Bus ") }
                        withStyle(SpanStyle(color = VibrantTeal)) { append("Search") }
                    },
                    fontSize = 31.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.6).sp
                )

                Spacer(Modifier.height(20.dp))

                // Floating Route Input Card overlapping the navy hero edge
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PureWhite,
                    shadowElevation = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Vertical route connector: Open orange circle — line — open orange circle
                        Canvas(
                            modifier = Modifier
                                .width(18.dp)
                                .height(62.dp)
                        ) {
                            val cx = size.width / 2f
                            drawLine(
                                color = VibrantTeal,
                                start = Offset(cx, 12.dp.toPx()),
                                end = Offset(cx, size.height - 12.dp.toPx()),
                                strokeWidth = 2.4.dp.toPx()
                            )
                            drawCircle(PureWhite, radius = 6.dp.toPx(), center = Offset(cx, 8.dp.toPx()))
                            drawCircle(
                                VibrantTeal,
                                radius = 6.dp.toPx(),
                                center = Offset(cx, 8.dp.toPx()),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.6.dp.toPx())
                            )
                            drawCircle(PureWhite, radius = 6.dp.toPx(), center = Offset(cx, size.height - 8.dp.toPx()))
                            drawCircle(
                                VibrantTeal,
                                radius = 6.dp.toPx(),
                                center = Offset(cx, size.height - 8.dp.toPx()),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.6.dp.toPx())
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            BasicTextField(
                                value = from,
                                onValueChange = { MockRepository.setSearchOrigin(it) },
                                singleLine = true,
                                cursorBrush = SolidColor(VibrantTeal),
                                textStyle = TextStyle(
                                    color = MidnightNavy,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                decorationBox = { innerTextField ->
                                    Box {
                                        if (from.isEmpty()) {
                                            Text(
                                                text = "From",
                                                color = TextMuted,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                            HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
                            BasicTextField(
                                value = to,
                                onValueChange = { MockRepository.setSearchDestination(it) },
                                singleLine = true,
                                cursorBrush = SolidColor(VibrantTeal),
                                textStyle = TextStyle(
                                    color = MidnightNavy,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                decorationBox = { innerTextField ->
                                    Box {
                                        if (to.isEmpty()) {
                                            Text(
                                                text = "To",
                                                color = TextMuted,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        // Simple crisp swap button
                        Surface(
                            onClick = {
                                val tmp = from
                                MockRepository.setSearchOrigin(to)
                                MockRepository.setSearchDestination(tmp)
                                swapRot += 180f
                            },
                            shape = CircleShape,
                            color = LightBlueGrey,
                            modifier = Modifier
                                .size(42.dp)
                                .rotate(animRot)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = "Swap",
                                    tint = MidnightNavy,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Floating Date Pill Selector Row with elastic leading/trailing pill travel animation
        val isCustomDate = selectedDate !in quickDates
        val selectedQuickIdx = quickDates.indexOf(selectedDate)
        val pillLeft = remember { Animatable(0f) }
        val pillRight = remember { Animatable(1f) }
        val pillAlpha by animateFloatAsState(
            targetValue = if (isCustomDate) 0f else 1f,
            animationSpec = tween(160),
            label = "pill_alpha"
        )
        var lastQuickIdx by remember { mutableIntStateOf(0) }

        LaunchedEffect(selectedQuickIdx) {
            if (selectedQuickIdx in 0..2) {
                val targetL = selectedQuickIdx.toFloat()
                val targetR = selectedQuickIdx + 1f
                if (selectedQuickIdx > lastQuickIdx) {
                    // Moving right: right (leading) edge goes first, left (trailing) catches up
                    launch {
                        pillRight.animateTo(
                            targetValue = targetR,
                            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        pillLeft.animateTo(
                            targetValue = targetL,
                            animationSpec = tween(durationMillis = 250, delayMillis = 45, easing = FastOutSlowInEasing)
                        )
                    }
                } else if (selectedQuickIdx < lastQuickIdx) {
                    // Moving left: left (leading) edge goes first, right (trailing) catches up
                    launch {
                        pillLeft.animateTo(
                            targetValue = targetL,
                            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        pillRight.animateTo(
                            targetValue = targetR,
                            animationSpec = tween(durationMillis = 250, delayMillis = 45, easing = FastOutSlowInEasing)
                        )
                    }
                } else {
                    pillLeft.snapTo(targetL)
                    pillRight.snapTo(targetR)
                }
                lastQuickIdx = selectedQuickIdx
            }
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = PureWhite,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    // Traveling elastic orange pill behind the 3 quick date labels
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                    ) {
                        val slotW = size.width / quickDates.size.toFloat()
                        val leftX = (pillLeft.value * slotW).coerceIn(0f, size.width)
                        val rightX = (pillRight.value * slotW).coerceIn(leftX, size.width)
                        val pillW = (rightX - leftX).coerceAtLeast(0f)
                        if (pillW > 0f && pillAlpha > 0.01f) {
                            drawRoundRect(
                                color = VibrantTeal.copy(alpha = pillAlpha),
                                topLeft = Offset(leftX, 0f),
                                size = Size(pillW, size.height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f, size.height / 2f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        quickDates.forEachIndexed { idx, d ->
                            val selected = d == selectedDate
                            val interactionSource = remember { MutableInteractionSource() }
                            val fg by animateColorAsState(
                                targetValue = if (selected) PureWhite else MidnightNavy,
                                animationSpec = tween(180),
                                label = "date_fg_$idx"
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null
                                    ) { MockRepository.setSearchDate(d) }
                                    .padding(vertical = 11.dp, horizontal = 4.dp)
                            ) {
                                Text(
                                    text = d.format(pillFormatter),
                                    color = fg,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Future date calendar button with slightly thicker orange outline
                val calBg by animateColorAsState(
                    targetValue = if (isCustomDate) VibrantTeal else PureWhite,
                    animationSpec = tween(240),
                    label = "cal_bg"
                )
                val calFg by animateColorAsState(
                    targetValue = if (isCustomDate) PureWhite else MidnightNavy,
                    animationSpec = tween(240),
                    label = "cal_fg"
                )
                Surface(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(999.dp),
                    color = calBg,
                    border = BorderStroke(2.2.dp, VibrantTeal)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = if (isCustomDate) 12.dp else 10.dp, vertical = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Pick future date",
                            tint = calFg,
                            modifier = Modifier.size(17.dp)
                        )
                        if (isCustomDate) {
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = selectedDate.format(shortFormatter),
                                color = calFg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (showDatePicker) {
            BoundedThreeMonthDatePickerDialog(
                today = today,
                maxDate = maxDate,
                initialSelected = selectedDate,
                onDismiss = { showDatePicker = false },
                onConfirm = { picked ->
                    MockRepository.setSearchDate(picked)
                    showDatePicker = false
                }
            )
        }

        Spacer(Modifier.height(20.dp))

        // "Available buses" Header + Bus Class Mini Dropdown (Filters removed)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Available buses",
                color = MidnightNavy,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Custom animated Bus Class mini dropdown pill (no heading, no "All Classes", no fare/km hints)
            Box {
                val classChevronRot by animateFloatAsState(
                    targetValue = if (showClassMenu) 180f else 0f,
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    label = "class_chevron"
                )
                val classMenuState = remember { MutableTransitionState(false) }
                classMenuState.targetState = showClassMenu

                Surface(
                    onClick = { showClassMenu = !showClassMenu },
                    shape = RoundedCornerShape(999.dp),
                    color = if (showClassMenu || selectedBusClass != null) VibrantTealSoft else PureWhite,
                    border = BorderStroke(
                        1.dp,
                        if (showClassMenu || selectedBusClass != null) VibrantTeal.copy(alpha = 0.55f) else DividerSubtle.copy(alpha = 0.65f)
                    ),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(start = 13.dp, end = 9.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedBusClass?.shortLabel ?: "Class",
                            color = MidnightNavy,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change bus class",
                            tint = VibrantTeal,
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(classChevronRot)
                        )
                    }
                }

                if (classMenuState.currentState || classMenuState.targetState) {
                    Popup(
                        alignment = Alignment.TopEnd,
                        offset = IntOffset(0, 114),
                        onDismissRequest = { showClassMenu = false },
                        properties = PopupProperties(focusable = true)
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visibleState = classMenuState,
                            enter = fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                scaleIn(
                                    initialScale = 0.88f,
                                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.92f, 0f),
                                    animationSpec = tween(220, easing = FastOutSlowInEasing)
                                ),
                            exit = fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing)) +
                                scaleOut(
                                    targetScale = 0.90f,
                                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.92f, 0f),
                                    animationSpec = tween(160, easing = FastOutSlowInEasing)
                                )
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = PureWhite,
                                shadowElevation = 10.dp,
                                border = BorderStroke(1.dp, Color(0xFFE7EDF4)),
                                modifier = Modifier.width(156.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    BusClass.entries.forEach { busClass ->
                                        val isSelected = busClass == selectedBusClass
                                        val displayName = when (busClass) {
                                            BusClass.ORDINARY -> "Ordinary"
                                            BusClass.EXPRESS -> "Express"
                                            BusClass.DELUXE_NON_AC -> "Deluxe"
                                            BusClass.DELUXE_AC -> "AC"
                                        }
                                        Surface(
                                            onClick = {
                                                // Tapping the active class unselects it (shows all classes)
                                                MockRepository.setSelectedBusClass(
                                                    if (isSelected) null else busClass
                                                )
                                                showClassMenu = false
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) VibrantTealSoft else Color.Transparent,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = displayName,
                                                    color = MidnightNavy,
                                                    fontSize = 13.5.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                    modifier = Modifier.weight(1f),
                                                    maxLines = 1
                                                )
                                                if (isSelected) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .size(18.dp)
                                                            .clip(CircleShape)
                                                            .background(VibrantTeal)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            tint = PureWhite,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Bus Results List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (searchPhase) {
                FindBusSearchPhase.IDLE -> {
                    BlinkEmptyState(
                        title = "Enter your route",
                        subtitle = "Type your starting stop and destination above to see available buses.",
                        icon = Icons.Rounded.DirectionsBus
                    )
                }
                FindBusSearchPhase.DEBOUNCING -> {
                    Spacer(Modifier.height(12.dp))
                }
                FindBusSearchPhase.SKELETON -> {
                    repeat(3) {
                        BusResultSkeletonCard()
                    }
                }
                FindBusSearchPhase.SEARCHING_EMPTY -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = VibrantTeal,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "Searching",
                            color = MidnightNavy,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                FindBusSearchPhase.EMPTY -> {
                    BlinkEmptyState(
                        title = "No results found",
                        subtitle = "We couldn't find any buses from $from to $to with this filter.",
                        icon = Icons.Rounded.DirectionsBus
                    )
                }
                FindBusSearchPhase.RESULTS -> {
                    matchedSegments.forEach { segment ->
                        val effectiveClass = selectedBusClass ?: segment.bus.actualBusClass
                        val fare = if (segment.distanceKm > 0f) {
                            effectiveClass.computeFare(segment.distanceKm)
                        } else {
                            segment.bus.fare
                        }
                        BusResultCard(
                            segment = segment,
                            busClass = effectiveClass,
                            displayFare = fare,
                            onViewRoute = { onTrackBus(segment.bus.id) },
                            onSelectBus = { onSelectBusDetails(segment.bus.id, segment.fromStop.name, segment.toStop.name) }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(34.dp))
    }
}

@Composable
private fun BoundedThreeMonthDatePickerDialog(
    today: LocalDate,
    maxDate: LocalDate,
    initialSelected: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val minMonth = remember(today) { YearMonth.from(today) }
    val maxMonth = remember(maxDate) { YearMonth.from(maxDate) }
    var currentMonth by remember(initialSelected) {
        mutableStateOf(YearMonth.from(initialSelected).coerceIn(minMonth, maxMonth))
    }
    var pendingDate by remember(initialSelected) {
        mutableStateOf(initialSelected.coerceIn(today, maxDate))
    }
    val monthTitleFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH) }
    val canPrev = currentMonth.isAfter(minMonth)
    val canNext = currentMonth.isBefore(maxMonth)

    val daysInMonth = currentMonth.lengthOfMonth()
    // Monday = 0 .. Sunday = 6
    val firstDayOffset = (currentMonth.atDay(1).dayOfWeek.value - 1)
    val totalSlots = firstDayOffset + daysInMonth
    val weeks = (totalSlots + 6) / 7

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Select travel date",
                    color = MidnightNavy,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Up to 3 months in advance",
                    color = TextMuted,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Strictly bounded month navigation header (cannot move before today or past 3 months)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { if (canPrev) currentMonth = currentMonth.minusMonths(1) },
                        enabled = canPrev,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (canPrev) LightBlueGrey else Color.Transparent)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Previous month",
                            tint = if (canPrev) MidnightNavy else DividerSubtle
                        )
                    }
                    Text(
                        text = currentMonth.format(monthTitleFormatter),
                        color = MidnightNavy,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { if (canNext) currentMonth = currentMonth.plusMonths(1) },
                        enabled = canNext,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (canNext) LightBlueGrey else Color.Transparent)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Next month",
                            tint = if (canNext) MidnightNavy else DividerSubtle
                        )
                    }
                }

                // Weekday labels
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                        Text(
                            text = day,
                            color = TextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Calendar day grid
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (w in 0 until weeks) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (d in 0 until 7) {
                                val cellIndex = w * 7 + d
                                val dayNum = cellIndex - firstDayOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val date = currentMonth.atDay(dayNum)
                                    val selectable = !date.isBefore(today) && !date.isAfter(maxDate)
                                    val isSelected = date == pendingDate
                                    val isToday = date == today
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) VibrantTeal else Color.Transparent)
                                            .then(
                                                if (isToday && !isSelected) {
                                                    Modifier.border(1.2.dp, VibrantTeal, CircleShape)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable(enabled = selectable) { pendingDate = date }
                                    ) {
                                        Text(
                                            text = "$dayNum",
                                            color = when {
                                                isSelected -> PureWhite
                                                selectable -> MidnightNavy
                                                else -> DividerSubtle
                                            },
                                            fontSize = 13.5.sp,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).height(38.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(pendingDate) }) {
                Text("Select", color = VibrantTeal, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun BusResultCard(
    segment: MatchedTripSegment,
    busClass: BusClass,
    displayFare: Int,
    onViewRoute: () -> Unit,
    onSelectBus: () -> Unit
) {
    val bus = segment.bus
    val lowSeats = bus.availableSeats <= 10
    val cleanOperator = remember(bus.operator) { bus.operator.replace(" (Demo)", "") }

    Surface(
        onClick = onSelectBus,
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(0.985f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Real Operator Logo Badge
            val logoRes = bus.logoRes
            val isRsrtc = logoRes == com.blinkbus.app.R.drawable.logo_rsrtc
            if (isRsrtc && logoRes != null) {
                Image(
                    painter = painterResource(id = logoRes),
                    contentDescription = "$cleanOperator logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, Color(0xFFE7EDF4)),
                    modifier = Modifier.size(50.dp)
                ) {
                    if (logoRes != null) {
                        Image(
                            painter = painterResource(id = logoRes),
                            contentDescription = "$cleanOperator logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(5.dp)
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(VibrantTealSoft)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsBus,
                                contentDescription = null,
                                tint = VibrantTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            // Right: Card content (times, timeline, operator, fare)
            Column(modifier = Modifier.weight(1f)) {
                // Times + Dotted Bus Timeline
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = segment.fromStop.scheduledTime,
                            color = MidnightNavy,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = segment.fromStop.name,
                            color = TextSecondary,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Center dotted route line + Sunset Orange circle bus badge + duration
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Canvas(modifier = Modifier.width(16.dp).height(2.dp)) {
                                drawLine(
                                    color = Color(0xFFD0DAE5),
                                    start = Offset(0f, size.height / 2f),
                                    end = Offset(size.width, size.height / 2f),
                                    strokeWidth = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 5f), 0f)
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(VibrantTealSoft)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DirectionsBus,
                                    contentDescription = null,
                                    tint = VibrantTeal,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Canvas(modifier = Modifier.width(16.dp).height(2.dp)) {
                                drawLine(
                                    color = Color(0xFFD0DAE5),
                                    start = Offset(0f, size.height / 2f),
                                    end = Offset(size.width, size.height / 2f),
                                    strokeWidth = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 5f), 0f)
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${segment.durationText} · Direct",
                            color = TextMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = segment.toStop.scheduledTime,
                            color = MidnightNavy,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = segment.toStop.name,
                            color = TextSecondary,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(11.dp))
                HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
                Spacer(Modifier.height(10.dp))

                // Bottom Row: Operator & Seat availability | Fare & Per Person
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val mainRouteCode = remember(segment.fromStop.name, segment.toStop.name) {
                            "${stopCode(segment.fromStop.name)}–${stopCode(segment.toStop.name)}"
                        }
                        val fullRouteCode = remember(bus.origin, bus.destination) {
                            "${stopCode(bus.origin)}–${stopCode(bus.destination)}"
                        }
                        val isPartialTrip = mainRouteCode != fullRouteCode

                        Text(
                            text = cleanOperator,
                            color = MidnightNavy,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = mainRouteCode,
                                color = MidnightNavy,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            if (isPartialTrip) {
                                Text(
                                    text = "($fullRouteCode)",
                                    color = TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                            if (bus.viaLabel.isNotBlank()) {
                                Text(
                                    text = "· ${bus.viaLabel}",
                                    color = Color(0xFF1A6FB5),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = if (lowSeats) "Only ${bus.availableSeats} seats left" else "${bus.availableSeats} seats filling fast",
                            color = if (lowSeats) VibrantTeal else TextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = if (lowSeats) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "₹$displayFare",
                            color = VibrantTeal,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${busClass.shortLabel} · Per Person",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatCompactStopTime(timeStr: String): String {
    val m = Regex("""(\d{1,2}):(\d{2})""").find(timeStr.trim()) ?: return timeStr
    val h = m.groupValues[1].toIntOrNull() ?: return timeStr
    val min = m.groupValues[2]
    return "$h:$min"
}

private fun formatReadableDuration(durationStr: String): String {
    val hMatch = Regex("""(\d+)\s*h""").find(durationStr)
    val mMatch = Regex("""(\d+)\s*m""").find(durationStr)
    val h = hMatch?.groupValues?.get(1)?.toIntOrNull() ?: 0
    val m = mMatch?.groupValues?.get(1)?.toIntOrNull() ?: 0
    return when {
        h > 0 && m > 0 -> "$h hr $m min"
        h > 0 -> "$h hr"
        m > 0 -> "$m min"
        else -> durationStr
    }
}

private fun formatHeroWait(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return when {
        safe == 0 -> "Leaving now"
        h == 0 -> "Leaves in $m min"
        m == 0 -> "Leaves in $h hr"
        else -> "Leaves in $h hr $m min"
    }
}

private data class ExactBusClockProgress(
    val phase: TripPhase,
    val overallFraction: Float,          // 0f..1f across the entire bus route
    val currentStopIndex: Int,           // last passed stop (or 0 if NOT_STARTED)
    val nextStopIndex: Int?,             // null if COMPLETED
    val progressBetweenStops: Float,     // 0f..1f between currentStopIndex and nextStopIndex
    val scheduledStartSec: Double,
    val scheduledEndSec: Double,
    val effectiveNowSec: Double
)

/**
 * Single source of truth used by BOTH BusRouteDetailsScreen (timeline) and LiveBusTrackingScreen (map).
 * Synchronized directly to the device's real wall-clock time down to the millisecond, so a 2h 30m
 * Udaipur -> Chittorgarh trip literally takes 2h 30m in real time and both screens always match.
 */
private fun computeExactBusClockProgress(bus: DemoBus, nowMillis: Long = System.currentTimeMillis()): ExactBusClockProgress {
    val stops = bus.stops
    if (stops.size < 2) {
        return ExactBusClockProgress(TripPhase.NOT_STARTED, 0f, 0, null, 0f, 0.0, 1.0, 0.0)
    }

    val monoSecs = mutableListOf<Double>()
    for (s in stops) {
        val rawMin = parseMinutesOfDay(s.scheduledTime)
            ?: if (monoSecs.isNotEmpty()) (monoSecs.last() / 60.0 + 15.0).toInt() else 0
        var sec = rawMin * 60.0
        if (monoSecs.isNotEmpty()) {
            while (sec < monoSecs.last()) sec += 86_400.0
        }
        monoSecs.add(sec)
    }

    val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
    val nowSecOfDay = cal.get(java.util.Calendar.HOUR_OF_DAY) * 3600.0 +
        cal.get(java.util.Calendar.MINUTE) * 60.0 +
        cal.get(java.util.Calendar.SECOND) +
        cal.get(java.util.Calendar.MILLISECOND) / 1000.0

    val firstSec = monoSecs.first()
    val lastSec = monoSecs.last()
    val effNow = if (lastSec >= 86_400.0 && nowSecOfDay < (lastSec - 86_400.0)) {
        nowSecOfDay + 86_400.0
    } else {
        nowSecOfDay
    }

    return when {
        effNow < firstSec -> ExactBusClockProgress(
            phase = TripPhase.NOT_STARTED,
            overallFraction = 0f,
            currentStopIndex = 0,
            nextStopIndex = 0,
            progressBetweenStops = 0f,
            scheduledStartSec = firstSec,
            scheduledEndSec = lastSec,
            effectiveNowSec = effNow
        )
        effNow >= lastSec -> ExactBusClockProgress(
            phase = TripPhase.COMPLETED,
            overallFraction = 1f,
            currentStopIndex = stops.lastIndex,
            nextStopIndex = null,
            progressBetweenStops = 1f,
            scheduledStartSec = firstSec,
            scheduledEndSec = lastSec,
            effectiveNowSec = effNow
        )
        else -> {
            val totalDur = (lastSec - firstSec).coerceAtLeast(1.0)
            val overall = ((effNow - firstSec) / totalDur).toFloat().coerceIn(0f, 1f)
            val lastPassed = monoSecs.indexOfLast { it <= effNow }.coerceIn(0, (stops.lastIndex - 1).coerceAtLeast(0))
            val upcoming = (lastPassed + 1).coerceAtMost(stops.lastIndex)
            val segStart = monoSecs[lastPassed]
            val segEnd = monoSecs[upcoming]
            val segFrac = ((effNow - segStart) / (segEnd - segStart).coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
            ExactBusClockProgress(
                phase = TripPhase.IN_TRANSIT,
                overallFraction = overall,
                currentStopIndex = lastPassed,
                nextStopIndex = upcoming,
                progressBetweenStops = segFrac,
                scheduledStartSec = firstSec,
                scheduledEndSec = lastSec,
                effectiveNowSec = effNow
            )
        }
    }
}

@Composable
fun BusRouteDetailsScreen(
    busId: String,
    userFrom: String = "",
    userTo: String = "",
    onBack: () -> Unit,
    onTrackLive: () -> Unit,
    onBookTicket: () -> Unit,
    onNotifyConductor: () -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()
    val selectedBusClass by MockRepository.selectedBusClass.collectAsState()

    // Ensure status bar icons are crisp white over the dark MidnightNavy hero
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? android.app.Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars ?: true
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = previous
        }
    }

    // Synchronized wall-clock ticker so the timeline bus icon moves in exact lockstep with the Bus Tracker screen
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val nowMinutes = remember(nowMillis) {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
        cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
    }
    val exactProgress = remember(bus, nowMillis) {
        computeExactBusClockProgress(bus, nowMillis)
    }

    val liveStatus = remember(bus, nowMinutes) {
        bus.computeLiveTripStatus(nowMinutes)
    }

    val matchedSegment = remember(bus, userFrom, userTo) {
        if (userFrom.isNotBlank() || userTo.isNotBlank()) bus.matchSegment(userFrom, userTo) else null
    }

    val displayOrigin = matchedSegment?.fromStop?.name ?: bus.origin
    val displayDestination = matchedSegment?.toStop?.name ?: bus.destination
    val displayDuration = remember(matchedSegment, bus.duration) {
        formatReadableDuration(matchedSegment?.durationText ?: bus.duration)
    }

    val userOriginIdx = remember(bus.stops, displayOrigin) {
        bus.stops.indexOfFirst { it.name.equals(displayOrigin, ignoreCase = true) }.coerceAtLeast(0)
    }
    val userDestIdx = remember(bus.stops, displayDestination) {
        bus.stops.indexOfLast { it.name.equals(displayDestination, ignoreCase = true) }
            .takeIf { it >= 0 } ?: bus.stops.lastIndex
    }

    val heroHeadline = remember(liveStatus, bus.stops, userOriginIdx, userDestIdx, nowMinutes) {
        val userDepMin = liveStatus.stopStatuses.getOrNull(userOriginIdx)?.scheduledMinutes
            ?: parseMinutesOfDay(bus.departureTime)
        val userArrMin = liveStatus.stopStatuses.getOrNull(userDestIdx)?.scheduledMinutes
            ?: parseMinutesOfDay(bus.arrivalTime)
        val lastMin = liveStatus.stopStatuses.lastOrNull()?.scheduledMinutes ?: 0
        val effNow = if (lastMin >= 1440 && nowMinutes < (lastMin - 1440)) nowMinutes + 1440 else nowMinutes

        when {
            userDepMin != null && effNow < userDepMin -> formatHeroWait(userDepMin - effNow)
            userArrMin != null && effNow < userArrMin -> {
                val minsLeft = userArrMin - effNow
                val h = minsLeft / 60
                val m = minsLeft % 60
                when {
                    h > 0 && m > 0 -> "Arrives in $h hr $m min"
                    h > 0 -> "Arrives in $h hr"
                    else -> "Arrives in $m min"
                }
            }
            liveStatus.phase == TripPhase.IN_TRANSIT && liveStatus.nextStopIndex != null -> {
                "Next: ${bus.stops[liveStatus.nextStopIndex].name}"
            }
            else -> "Trip completed"
        }
    }

    val effectiveClass = selectedBusClass ?: bus.actualBusClass
    val displayFare = remember(matchedSegment, effectiveClass, bus.fare) {
        if (matchedSegment != null && matchedSegment.distanceKm > 0f) {
            effectiveClass.computeFare(matchedSegment.distanceKm)
        } else {
            bus.fare
        }
    }

    val headerRouteCode = remember(displayOrigin, displayDestination) {
        "${stopCode(displayOrigin)} – ${stopCode(displayDestination)}"
    }
    val destRippleTransition = rememberInfiniteTransition(label = "dest_ripple")
    val destRipple1 by destRippleTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dest_ripple_1"
    )
    val destRipple2 by destRippleTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
            initialStartOffset = StartOffset(850)
        ),
        label = "dest_ripple_2"
    )

    val accentOrange = Color(0xFFD96413)
    val softPeachBg = Color(0xFFFFEDE0)
    val softPeachFg = Color(0xFFB85210)
    val mutedSlate = Color(0xFF6B7C90)
    val mutedLine = Color(0xFFD4DCE6)
    val mutedRing = Color(0xFF8C9BB0)
    val demoGold = Color(0xFFE0B45A)

    Box(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        // Dark navy backdrop behind the top hero so overscroll down shows navy above, white below
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(MidnightNavy)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ── Dark Midnight Navy Hero Section ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightNavy)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 26.dp)
            ) {
                // Top row: reserve space on left for fixed circular back button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(Modifier.width(54.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headerRouteCode,
                            color = PureWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${bus.operator.replace(" (Demo)", "")} • ${bus.busNumber}",
                            color = PureWhite.copy(alpha = 0.72f),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, demoGold.copy(alpha = 0.8f))
                    ) {
                        Text(
                            text = "Demo data",
                            color = demoGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Big bold live status headline
                Text(
                    text = heroHeadline,
                    color = PureWhite,
                    fontSize = 33.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.7).sp,
                    lineHeight = 38.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "$displayOrigin to $displayDestination, $displayDuration",
                    color = PureWhite.copy(alpha = 0.82f),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(20.dp))

                // Dual action buttons: solid white "Track bus" + outlined "Notify conductor"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = onTrackLive,
                        shape = RoundedCornerShape(14.dp),
                        color = PureWhite,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Track bus",
                                color = MidnightNavy,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        onClick = onNotifyConductor,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.30f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Notify conductor",
                                color = PureWhite,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ── White Rounded-Top Sheet: All stops ──
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .padding(top = 24.dp)
                        .navigationBarsPadding()
                        .padding(bottom = 110.dp)
                ) {
                    Text(
                        text = "All stops",
                        color = MidnightNavy,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp
                    )
                    Spacer(Modifier.height(18.dp))

                    bus.stops.forEachIndexed { idx, stop ->
                        val isOrigin = idx == userOriginIdx
                        val isDest = idx == userDestIdx
                        val isInSegment = idx in userOriginIdx..userDestIdx
                        val isLineInSegment = idx >= userOriginIdx && idx < userDestIdx
                        val isLastStop = idx == bus.stops.lastIndex
                        val compactTime = formatCompactStopTime(stop.scheduledTime)

                        // Exact live bus position synced with LiveBusTrackingScreen
                        val isStopPassed = exactProgress.phase == TripPhase.COMPLETED ||
                            (exactProgress.phase == TripPhase.IN_TRANSIT && idx <= exactProgress.currentStopIndex)
                        val isLineFullyPassed = exactProgress.phase == TripPhase.COMPLETED ||
                            (exactProgress.phase == TripPhase.IN_TRANSIT && idx < exactProgress.currentStopIndex)
                        val isBusOnThisSegment = exactProgress.phase == TripPhase.IN_TRANSIT &&
                            idx == exactProgress.currentStopIndex && !isLastStop
                        val rowHeightDp = if (isLastStop) 34.dp else 54.dp

                        val timeColor = when {
                            isDest -> accentOrange
                            isInSegment -> MidnightNavy
                            else -> mutedSlate
                        }
                        val nameColor = when {
                            isDest -> softPeachFg
                            isInSegment -> MidnightNavy
                            else -> mutedSlate
                        }
                        val ringColor = when {
                            isOrigin || isDest -> accentOrange
                            isStopPassed -> accentOrange
                            isInSegment -> MidnightNavy
                            else -> mutedRing
                        }
                        val ringSize = if (isOrigin || isDest) 17.dp else 13.dp
                        val ringStroke = if (isOrigin || isDest) 4.dp else 2.8.dp
                        val lineColor = if (isLineInSegment) MidnightNavy else mutedLine
                        val animSegProgress by animateFloatAsState(
                            targetValue = if (isBusOnThisSegment) exactProgress.progressBetweenStops else if (isLineFullyPassed) 1f else 0f,
                            animationSpec = tween(durationMillis = 850, easing = LinearEasing),
                            label = "timeline_seg_prog_$idx"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeightDp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Left: Scheduled time
                            Text(
                                text = compactTime,
                                color = timeColor,
                                fontSize = 14.5.sp,
                                fontWeight = if (isDest) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .width(46.dp)
                                    .padding(top = 0.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            // Center: Vertical timeline track + live progress line + animated mini bus marker
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(if (isLastStop) 26.dp else rowHeightDp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                if (!isLastStop) {
                                    // Base segment line
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 10.dp)
                                            .width(3.dp)
                                            .height(46.dp)
                                            .background(lineColor)
                                    )
                                    // Filled orange live progress overlay synced with the bus tracker
                                    if (animSegProgress > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 10.dp)
                                                .width(3.5.dp)
                                                .height((46f * animSegProgress).dp)
                                                .background(accentOrange)
                                        )
                                    }
                                }
                                if (isDest) {
                                    // Smooth concentric orange ripple pulses around the destination stop
                                    Canvas(
                                        modifier = Modifier
                                            .padding(top = 10.5.dp)
                                            .size(1.dp)
                                    ) {
                                        val c = Offset(size.width / 2f, 0f)
                                        val r1 = (8.5.dp.toPx() + destRipple1 * 18.dp.toPx())
                                        val a1 = (1f - destRipple1) * 0.45f
                                        drawCircle(
                                            color = accentOrange.copy(alpha = a1),
                                            radius = r1,
                                            center = c
                                        )
                                        val r2 = (8.5.dp.toPx() + destRipple2 * 18.dp.toPx())
                                        val a2 = (1f - destRipple2) * 0.35f
                                        drawCircle(
                                            color = accentOrange.copy(alpha = a2),
                                            radius = r2,
                                            center = c
                                        )
                                    }
                                }
                                // Stop marker ring
                                Box(
                                    modifier = Modifier
                                        .padding(top = if (isOrigin || isDest) 2.dp else 4.dp)
                                        .size(ringSize)
                                        .clip(CircleShape)
                                        .background(if (isStopPassed && !isOrigin && !isDest) accentOrange else PureWhite)
                                        .border(
                                            width = ringStroke,
                                            color = ringColor,
                                            shape = CircleShape
                                        )
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            // Right: Stop name
                            Text(
                                text = stop.name,
                                color = nameColor,
                                fontSize = 15.5.sp,
                                fontWeight = when {
                                    isOrigin || isDest -> FontWeight.Bold
                                    isInSegment -> FontWeight.Medium
                                    else -> FontWeight.Normal
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            // Far right: Origin / Destination soft peach pill
                            if (isOrigin || isDest) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = softPeachBg
                                ) {
                                    Text(
                                        text = if (isOrigin) "Origin" else "Destination",
                                        color = softPeachFg,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fixed circular back button (always accessible while scrolling)
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = Color(0xFFE5EAF0),
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 18.dp, top = 12.dp)
                .size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MidnightNavy,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Floating Bottom Booking Card (overlays scrollable content)
        Surface(
            color = PureWhite,
            shadowElevation = 10.dp,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.padding(end = 18.dp)) {
                    Text(
                        text = "₹$displayFare",
                        color = MidnightNavy,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = "${bus.availableSeats} seats left",
                        color = mutedSlate,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Surface(
                    onClick = onBookTicket,
                    shape = RoundedCornerShape(14.dp),
                    color = accentOrange,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Book ticket",
                            color = PureWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun buildCumulativeDistances(poly: List<org.maplibre.android.geometry.LatLng>): DoubleArray {
    val cum = DoubleArray(poly.size)
    for (i in 1 until poly.size) {
        cum[i] = cum[i - 1] + approxDistanceMeters(poly[i - 1], poly[i])
    }
    return cum
}

private fun interpolateAlongPolyline(
    poly: List<org.maplibre.android.geometry.LatLng>,
    cumMeters: DoubleArray,
    distanceMeters: Double
): org.maplibre.android.geometry.LatLng {
    if (poly.isEmpty()) return org.maplibre.android.geometry.LatLng(24.57581, 73.70090)
    if (poly.size == 1 || distanceMeters <= 0.0) return poly.first()
    val total = cumMeters.lastOrNull() ?: 0.0
    if (total <= 0.0 || distanceMeters >= total) return poly.last()

    var lo = 0
    var hi = cumMeters.lastIndex
    while (lo < hi - 1) {
        val mid = (lo + hi) ushr 1
        if (cumMeters[mid] <= distanceMeters) lo = mid else hi = mid
    }
    val segStart = cumMeters[lo]
    val segLen = (cumMeters[lo + 1] - segStart).coerceAtLeast(1e-6)
    val t = ((distanceMeters - segStart) / segLen).coerceIn(0.0, 1.0)
    val a = poly[lo]
    val b = poly[lo + 1]
    return org.maplibre.android.geometry.LatLng(
        a.latitude + (b.latitude - a.latitude) * t,
        a.longitude + (b.longitude - a.longitude) * t
    )
}

private fun computeBearingDegrees(
    from: org.maplibre.android.geometry.LatLng,
    to: org.maplibre.android.geometry.LatLng
): Float {
    val lat1 = Math.toRadians(from.latitude)
    val lat2 = Math.toRadians(to.latitude)
    val dLon = Math.toRadians(to.longitude - from.longitude)
    val y = kotlin.math.sin(dLon) * kotlin.math.cos(lat2)
    val x = kotlin.math.cos(lat1) * kotlin.math.sin(lat2) -
        kotlin.math.sin(lat1) * kotlin.math.cos(lat2) * kotlin.math.cos(dLon)
    return ((Math.toDegrees(kotlin.math.atan2(y, x)) + 360.0) % 360.0).toFloat()
}

private fun drawableToBitmap(context: android.content.Context, resId: Int, sizePx: Int = 160): android.graphics.Bitmap? {
    val drawable = androidx.core.content.ContextCompat.getDrawable(context, resId) ?: return null
    val bmp = android.graphics.Bitmap.createBitmap(sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    drawable.setBounds(0, 0, sizePx, sizePx)
    drawable.draw(canvas)
    return bmp
}

private fun angleDeltaDegrees(a: Float, b: Float): Float {
    val diff = ((b - a + 540f) % 360f) - 180f
    return kotlin.math.abs(diff)
}

private fun updateLiveBusMarker(
    style: org.maplibre.android.maps.Style,
    context: android.content.Context,
    position: org.maplibre.android.geometry.LatLng,
    bearingDeg: Float
) {
    val srcId = "live-bus-marker-src"
    val iconLyrId = "live-bus-marker-icon"
    val imgId = "live-bus-marker-vec"
    val point = org.maplibre.geojson.Point.fromLngLat(position.longitude, position.latitude)
    val feature = org.maplibre.geojson.Feature.fromGeometry(point).apply {
        addNumberProperty("bearing", bearingDeg)
    }

    val existing = style.getSourceAs<org.maplibre.android.style.sources.GeoJsonSource>(srcId)
    if (existing != null) {
        existing.setGeoJson(feature)
        return
    }

    if (style.getImage(imgId) == null) {
        drawableToBitmap(context, com.blinkbus.app.R.drawable.bus_marker, 220)?.let { bmp ->
            style.addImage(imgId, bmp)
        }
    }

    style.addSource(org.maplibre.android.style.sources.GeoJsonSource(srcId, feature))
    style.addLayer(
        org.maplibre.android.style.layers.SymbolLayer(iconLyrId, srcId)
            .withProperties(
                org.maplibre.android.style.layers.PropertyFactory.iconImage(imgId),
                org.maplibre.android.style.layers.PropertyFactory.iconSize(
                    org.maplibre.android.style.expressions.Expression.interpolate(
                        org.maplibre.android.style.expressions.Expression.linear(),
                        org.maplibre.android.style.expressions.Expression.zoom(),
                        org.maplibre.android.style.expressions.Expression.stop(10, 0.56f),
                        org.maplibre.android.style.expressions.Expression.stop(15, 0.78f),
                        org.maplibre.android.style.expressions.Expression.stop(18, 0.96f),
                        org.maplibre.android.style.expressions.Expression.stop(20, 1.12f)
                    )
                ),
                org.maplibre.android.style.layers.PropertyFactory.iconRotate(
                    org.maplibre.android.style.expressions.Expression.get("bearing")
                ),
                org.maplibre.android.style.layers.PropertyFactory.iconRotationAlignment(
                    org.maplibre.android.style.layers.Property.ICON_ROTATION_ALIGNMENT_MAP
                ),
                org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap(true),
                org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement(true)
            )
    )
}

private fun updateLiveRouteSplitSources(
    style: org.maplibre.android.maps.Style,
    passedRoad: List<org.maplibre.android.geometry.LatLng>,
    remainingRoad: List<org.maplibre.android.geometry.LatLng>
) {
    val passedCollection = if (passedRoad.size >= 2) {
        org.maplibre.geojson.FeatureCollection.fromFeature(
            org.maplibre.geojson.Feature.fromGeometry(
                org.maplibre.geojson.LineString.fromLngLats(
                    passedRoad.map { org.maplibre.geojson.Point.fromLngLat(it.longitude, it.latitude) }
                )
            )
        )
    } else {
        org.maplibre.geojson.FeatureCollection.fromFeatures(emptyList())
    }
    style.getSourceAs<org.maplibre.android.style.sources.GeoJsonSource>("pickup-route-all-src")
        ?.setGeoJson(passedCollection)

    val activeCollection = if (remainingRoad.size >= 2) {
        org.maplibre.geojson.FeatureCollection.fromFeature(
            org.maplibre.geojson.Feature.fromGeometry(
                org.maplibre.geojson.LineString.fromLngLats(
                    remainingRoad.map { org.maplibre.geojson.Point.fromLngLat(it.longitude, it.latitude) }
                )
            )
        )
    } else {
        org.maplibre.geojson.FeatureCollection.fromFeatures(emptyList())
    }
    style.getSourceAs<org.maplibre.android.style.sources.GeoJsonSource>("pickup-route-active-src")
        ?.setGeoJson(activeCollection)
}

private data class MotionSegment(
    val startTimeSec: Double,
    val endTimeSec: Double,
    val startDistM: Double,
    val endDistM: Double,
    val speedKmh: Double,
    val haltedStopName: String? = null
)

private data class BusMotionSample(
    val distanceMeters: Double,
    val speedKmh: Double,
    val haltedStopName: String? = null,
    val haltSecondsRemaining: Int = 0
)

private const val STOP_HALT_SECONDS = 30.0

/**
 * Builds a deterministic, wall-clock-synchronized motion profile over the dense OSRM road polyline:
 * - Normal brisk pace on straight highway segments
 * - Smooth slowdown on curves & roundabouts based on true road curvature
 * - Smooth braking & acceleration ramps around every intermediate stop
 * - Exact 30-second total halt at each intermediate stop (Debari, Dabok, Bhatewar, Kir Ki Chowki,
 *   Mangalwad Chauraha, Bhadsoda, Bansen)
 * - Scaled so total elapsed time matches the exact scheduled duration (e.g., 2h 30m Udaipur -> Chittorgarh)
 */
private fun buildBusMotionProfile(
    poly: List<org.maplibre.android.geometry.LatLng>,
    cumMeters: DoubleArray,
    stops: List<com.blinkbus.app.data.mock.BusStop>,
    stopCoords: List<org.maplibre.android.geometry.LatLng>,
    scheduledStartSec: Double,
    scheduledEndSec: Double
): List<MotionSegment> {
    if (poly.size < 2 || cumMeters.size < 2) return emptyList()
    val totalDist = cumMeters.last()
    val totalSchedSec = (scheduledEndSec - scheduledStartSec).coerceAtLeast(60.0)
    if (totalDist <= 0.0) return emptyList()

    // Locate each intermediate stop's exact distance index along the polyline (strictly increasing)
    data class StopAnchor(val name: String, val polyIdx: Int, val distM: Double)
    val anchors = mutableListOf<StopAnchor>()
    if (stops.size >= 3 && stopCoords.size == stops.size) {
        var minIdx = 1
        for (i in 1 until stops.lastIndex) {
            var bestIdx = minIdx
            var bestD = Double.MAX_VALUE
            for (j in minIdx until (poly.lastIndex)) {
                val d = approxDistanceMeters(stopCoords[i], poly[j])
                if (d < bestD) {
                    bestD = d
                    bestIdx = j
                }
            }
            if (bestIdx in minIdx until poly.lastIndex) {
                anchors.add(StopAnchor(stops[i].name, bestIdx, cumMeters[bestIdx]))
                minIdx = bestIdx + 1
            }
        }
    }

    val haltIndices = anchors.associate { it.polyIdx to it.name }
    val haltDists = anchors.map { it.distM }
    val maxTotalHalt = (totalSchedSec * 0.35).coerceAtLeast(0.0)
    val effectiveHaltSec = if (anchors.isEmpty()) 0.0 else STOP_HALT_SECONDS.coerceAtMost(maxTotalHalt / anchors.size)
    val totalHaltSec = anchors.size * effectiveHaltSec
    val totalMovingSec = (totalSchedSec - totalHaltSec).coerceAtLeast(30.0)

    // Precompute relative speed weight per road sub-segment (curvature + stop approach/departure ramps)
    val segCount = poly.lastIndex
    val rawDurations = DoubleArray(segCount)
    var rawSum = 0.0
    for (i in 0 until segCount) {
        val len = (cumMeters[i + 1] - cumMeters[i]).coerceAtLeast(0.0)
        if (len <= 0.001) {
            rawDurations[i] = 0.0
            continue
        }
        val prevIdx = (i - 1).coerceAtLeast(0)
        val nextIdx = (i + 2).coerceAtMost(poly.lastIndex)
        val turnDeg = angleDeltaDegrees(
            computeBearingDegrees(poly[prevIdx], poly[i + 1]),
            computeBearingDegrees(poly[i], poly[nextIdx])
        )
        val curveFactor = when {
            turnDeg >= 35f -> 0.38
            turnDeg >= 20f -> 0.58
            turnDeg >= 8f -> 0.80
            else -> 1.05
        }
        // Smooth deceleration/acceleration within 260m of any halting stop
        val midDist = (cumMeters[i] + cumMeters[i + 1]) * 0.5
        var minDistToStop = Double.MAX_VALUE
        for (hd in haltDists) {
            val d = kotlin.math.abs(midDist - hd)
            if (d < minDistToStop) minDistToStop = d
        }
        val stopRampFactor = if (minDistToStop < 260.0) {
            (0.28 + 0.72 * (minDistToStop / 260.0)).coerceIn(0.28, 1.0)
        } else {
            1.0
        }
        val speedFactor = (curveFactor * stopRampFactor).coerceAtLeast(0.20)
        val dt = len / speedFactor
        rawDurations[i] = dt
        rawSum += dt
    }

    val scale = if (rawSum > 0.0) totalMovingSec / rawSum else 1.0
    val timeline = ArrayList<MotionSegment>(segCount + anchors.size)
    var cursorTime = scheduledStartSec
    for (i in 0 until segCount) {
        val len = (cumMeters[i + 1] - cumMeters[i]).coerceAtLeast(0.0)
        val dt = rawDurations[i] * scale
        if (dt > 0.0 && len > 0.0) {
            val kmh = (len / dt) * 3.6
            timeline.add(
                MotionSegment(
                    startTimeSec = cursorTime,
                    endTimeSec = cursorTime + dt,
                    startDistM = cumMeters[i],
                    endDistM = cumMeters[i + 1],
                    speedKmh = kmh,
                    haltedStopName = null
                )
            )
            cursorTime += dt
        }
        // Insert exact 30-second total halt at each intermediate stop
        val stopName = haltIndices[i + 1]
        if (stopName != null && effectiveHaltSec > 0.0) {
            val stopDist = cumMeters[i + 1]
            timeline.add(
                MotionSegment(
                    startTimeSec = cursorTime,
                    endTimeSec = cursorTime + effectiveHaltSec,
                    startDistM = stopDist,
                    endDistM = stopDist,
                    speedKmh = 0.0,
                    haltedStopName = stopName
                )
            )
            cursorTime += effectiveHaltSec
        }
    }
    return timeline
}

private fun sampleBusMotionProfile(
    profile: List<MotionSegment>,
    effectiveNowSec: Double,
    totalMeters: Double
): BusMotionSample {
    if (profile.isEmpty()) {
        return BusMotionSample(0.0, 0.0, null, 0)
    }
    if (effectiveNowSec <= profile.first().startTimeSec) {
        return BusMotionSample(0.0, 0.0, null, 0)
    }
    if (effectiveNowSec >= profile.last().endTimeSec) {
        return BusMotionSample(totalMeters, 0.0, null, 0)
    }
    var lo = 0
    var hi = profile.lastIndex
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        val seg = profile[mid]
        when {
            effectiveNowSec < seg.startTimeSec -> hi = mid - 1
            effectiveNowSec > seg.endTimeSec -> lo = mid + 1
            else -> {
                if (seg.haltedStopName != null) {
                    val rem = kotlin.math.ceil((seg.endTimeSec - effectiveNowSec).coerceAtLeast(0.0)).toInt()
                    return BusMotionSample(seg.startDistM, 0.0, seg.haltedStopName, rem)
                }
                val dur = (seg.endTimeSec - seg.startTimeSec).coerceAtLeast(1e-6)
                val t = ((effectiveNowSec - seg.startTimeSec) / dur).coerceIn(0.0, 1.0)
                val dist = seg.startDistM + (seg.endDistM - seg.startDistM) * t
                return BusMotionSample(dist, seg.speedKmh, null, 0)
            }
        }
    }
    return BusMotionSample(totalMeters, 0.0, null, 0)
}

@Composable
fun LiveBusTrackingScreen(
    busId: String,
    onBack: () -> Unit,
    onNotifyConductor: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()
    val stopCoords = remember(bus.stops) { bus.stops.map { stopLatLng(it) } }

    var isSatellite by remember { mutableStateOf(false) }
    var isFollowingBus by remember { mutableStateOf(false) }
    var sheetExpanded by remember { mutableStateOf(false) }
    var isUiHidden by remember { mutableStateOf(false) }
    var mapRef by remember { mutableStateOf<org.maplibre.android.maps.MapLibreMap?>(null) }

    // Fetch exact real highway geometry (reuses Notify Conductor helpers & cache)
    var fullRoadCoords by remember(stopCoords) { mutableStateOf(stopCoords) }
    LaunchedEffect(bus.id, bus.stops, stopCoords) {
        val anchors = highwayAnchorWaypoints(bus, bus.stops, stopCoords)
        fullRoadCoords = fetchOsrmRoadGeometry(anchors)
    }

    val cumMeters = remember(fullRoadCoords) { buildCumulativeDistances(fullRoadCoords) }
    val totalMeters = remember(cumMeters) { cumMeters.lastOrNull() ?: 0.0 }

    // Calm 500ms Compose UI ticker (drives bottom sheet text without recomposing the whole screen 60x/sec)
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(bus.id) {
        while (true) {
            delay(500L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val nowMinutes = remember(nowMillis / 15_000L) {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
        cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
    }
    val liveStatus = remember(bus, nowMinutes) { bus.computeLiveTripStatus(nowMinutes) }
    val exactProgress = remember(bus, nowMillis) { computeExactBusClockProgress(bus, nowMillis) }

    // Precompute deterministic highway-pace + turn-slowdown + 30s stop-halt motion profile
    val motionProfile = remember(fullRoadCoords, cumMeters, bus.stops, stopCoords, exactProgress.scheduledStartSec, exactProgress.scheduledEndSec) {
        buildBusMotionProfile(
            poly = fullRoadCoords,
            cumMeters = cumMeters,
            stops = bus.stops,
            stopCoords = stopCoords,
            scheduledStartSec = exactProgress.scheduledStartSec,
            scheduledEndSec = exactProgress.scheduledEndSec
        )
    }
    val motionSample = remember(motionProfile, exactProgress.phase, exactProgress.effectiveNowSec, totalMeters) {
        when (exactProgress.phase) {
            TripPhase.NOT_STARTED -> BusMotionSample(0.0, 0.0, null, 0)
            TripPhase.COMPLETED -> BusMotionSample(totalMeters, 0.0, null, 0)
            TripPhase.IN_TRANSIT -> {
                if (motionProfile.isNotEmpty()) {
                    sampleBusMotionProfile(motionProfile, exactProgress.effectiveNowSec, totalMeters)
                } else {
                    BusMotionSample((totalMeters * exactProgress.overallFraction.toDouble()).coerceIn(0.0, totalMeters), 0.0, null, 0)
                }
            }
        }
    }

    val busDistanceMeters = motionSample.distanceMeters.coerceIn(0.0, totalMeters)
    val hasReachedDestination = exactProgress.phase == TripPhase.COMPLETED
    val haltedStopName = motionSample.haltedStopName
    val currentSpeedKmh = motionSample.speedKmh

    val liveBusLatLng = remember(fullRoadCoords, cumMeters, busDistanceMeters) {
        interpolateAlongPolyline(fullRoadCoords, cumMeters, busDistanceMeters)
    }
    val latestBusLatLng by androidx.compose.runtime.rememberUpdatedState(liveBusLatLng)
    val liveBusBearing = remember(fullRoadCoords, cumMeters, busDistanceMeters, totalMeters) {
        if (fullRoadCoords.size < 2 || totalMeters <= 0.0) {
            0f
        } else {
            val aheadDist = (busDistanceMeters + 25.0).coerceAtMost(totalMeters)
            val behindDist = (busDistanceMeters - 25.0).coerceAtLeast(0.0)
            val p1 = interpolateAlongPolyline(fullRoadCoords, cumMeters, behindDist)
            val p2 = interpolateAlongPolyline(fullRoadCoords, cumMeters, aheadDist)
            if (approxDistanceMeters(p1, p2) > 1.0) computeBearingDegrees(p1, p2) else 0f
        }
    }

    // Split route cleanly into already-traveled (grey) and remaining (thick orange)
    val passedCount = remember(cumMeters, busDistanceMeters, hasReachedDestination) {
        if (hasReachedDestination) return@remember fullRoadCoords.size
        val idx = cumMeters.indexOfFirst { it > busDistanceMeters }
        if (idx < 0) fullRoadCoords.size else idx.coerceAtLeast(0)
    }
    val passedRoadCoords = remember(fullRoadCoords, passedCount, liveBusLatLng) {
        if (fullRoadCoords.size < 2 || passedCount <= 0) emptyList()
        else buildList {
            addAll(fullRoadCoords.subList(0, passedCount.coerceAtMost(fullRoadCoords.size)))
            add(liveBusLatLng)
        }
    }
    val remainingRoadCoords = remember(fullRoadCoords, passedCount, liveBusLatLng, hasReachedDestination) {
        if (hasReachedDestination || fullRoadCoords.size < 2) emptyList()
        else buildList {
            add(liveBusLatLng)
            if (passedCount < fullRoadCoords.size) {
                addAll(fullRoadCoords.subList(passedCount, fullRoadCoords.size))
            }
        }
    }

    val passedStopIds = remember(liveStatus) {
        liveStatus.stopStatuses
            .filter { it.state == StopTimelineState.COMPLETED }
            .map { it.stop.id }
            .toSet()
    }

    // Keep route layers fresh whenever geometry arrives
    LaunchedEffect(mapRef, fullRoadCoords, passedStopIds) {
        val style = mapRef?.style ?: return@LaunchedEffect
        if (style.isFullyLoaded) {
            val initPassed = if (hasReachedDestination) fullRoadCoords else passedRoadCoords
            val initRem = if (hasReachedDestination) emptyList() else remainingRoadCoords.ifEmpty { fullRoadCoords }
            applyPickupRouteLayers(style, initPassed, initRem, bus.stops, stopCoords, passedStopIds)
            // Always remove & re-add bus marker layer after route layers so the bus renders ON TOP of the orange line
            style.removeLayer("live-bus-marker-icon")
            style.removeSource("live-bus-marker-src")
            updateLiveBusMarker(style, context, liveBusLatLng, liveBusBearing)
        }
    }

    // Keep fresh references for the 60/120fps vsync loop without restarting or recomposing
    val latestFullRoad by androidx.compose.runtime.rememberUpdatedState(fullRoadCoords)
    val latestCumMeters by androidx.compose.runtime.rememberUpdatedState(cumMeters)
    val latestTotalMeters by androidx.compose.runtime.rememberUpdatedState(totalMeters)
    val latestMotionProfile by androidx.compose.runtime.rememberUpdatedState(motionProfile)
    val latestFollowing by androidx.compose.runtime.rememberUpdatedState(isFollowingBus)
    val latestPhase by androidx.compose.runtime.rememberUpdatedState(exactProgress.phase)
    val latestSchedStart by androidx.compose.runtime.rememberUpdatedState(exactProgress.scheduledStartSec)
    val latestSchedEnd by androidx.compose.runtime.rememberUpdatedState(exactProgress.scheduledEndSec)

    // Smooth monotonic 60/120fps vsync bus marker driver (zero Compose recomposition thrash, zero stop-motion!)
    LaunchedEffect(mapRef, bus.id) {
        val map = mapRef ?: return@LaunchedEffect
        val baseWallMs = System.currentTimeMillis()
        var baseFrameNanos = 0L
        var lastSplitMs = 0L

        while (true) {
            androidx.compose.runtime.withFrameNanos { frameNanos ->
                if (baseFrameNanos == 0L) baseFrameNanos = frameNanos
                val elapsedMs = (frameNanos - baseFrameNanos) / 1_000_000.0
                val smoothNowMs = baseWallMs + elapsedMs

                val road = latestFullRoad
                val cum = latestCumMeters
                val total = latestTotalMeters
                val prof = latestMotionProfile
                val phase = latestPhase
                if (road.size < 2 || total <= 0.0) return@withFrameNanos

                val cal = java.util.Calendar.getInstance().apply { timeInMillis = smoothNowMs.toLong() }
                val fracMs = (smoothNowMs - smoothNowMs.toLong()) / 1000.0
                val nowSecOfDay = cal.get(java.util.Calendar.HOUR_OF_DAY) * 3600.0 +
                    cal.get(java.util.Calendar.MINUTE) * 60.0 +
                    cal.get(java.util.Calendar.SECOND) +
                    cal.get(java.util.Calendar.MILLISECOND) / 1000.0 + fracMs
                val endSec = latestSchedEnd
                val startSec = latestSchedStart
                val effNowSec = if (endSec >= 86_400.0 && nowSecOfDay < (endSec - 86_400.0)) {
                    nowSecOfDay + 86_400.0
                } else {
                    nowSecOfDay
                }

                val distM = when (phase) {
                    TripPhase.NOT_STARTED -> 0.0
                    TripPhase.COMPLETED -> total
                    TripPhase.IN_TRANSIT -> {
                        if (prof.isNotEmpty()) {
                            sampleBusMotionProfile(prof, effNowSec, total).distanceMeters
                        } else {
                            val dur = (endSec - startSec).coerceAtLeast(1.0)
                            (((effNowSec - startSec) / dur).coerceIn(0.0, 1.0)) * total
                        }
                    }
                }.coerceIn(0.0, total)

                val pos = interpolateAlongPolyline(road, cum, distM)
                val p1 = interpolateAlongPolyline(road, cum, (distM - 25.0).coerceAtLeast(0.0))
                val p2 = interpolateAlongPolyline(road, cum, (distM + 25.0).coerceAtMost(total))
                val brg = if (approxDistanceMeters(p1, p2) > 1.0) computeBearingDegrees(p1, p2) else 0f

                val style = map.style
                if (style != null && style.isFullyLoaded) {
                    updateLiveBusMarker(style, context, pos, brg)

                    // Update the heavy 1,300-point grey/orange trail only every 1.5s so it never stalls the bus marker
                    val nowMsLong = smoothNowMs.toLong()
                    if (nowMsLong - lastSplitMs >= 1500L) {
                        lastSplitMs = nowMsLong
                        val idx = cum.indexOfFirst { it > distM }
                        val splitIdx = if (phase == TripPhase.COMPLETED || idx < 0) road.size else idx
                        val pRoad = if (splitIdx <= 0) emptyList() else buildList {
                            addAll(road.subList(0, splitIdx.coerceAtMost(road.size)))
                            add(pos)
                        }
                        val rRoad = if (phase == TripPhase.COMPLETED) emptyList() else buildList {
                            add(pos)
                            if (splitIdx < road.size) addAll(road.subList(splitIdx, road.size))
                        }
                        updateLiveRouteSplitSources(style, pRoad, rRoad)
                    }
                }

                if (latestFollowing) {
                    map.moveCamera(
                        org.maplibre.android.camera.CameraUpdateFactory.newLatLng(pos)
                    )
                }
            }
        }
    }

    // Switch cleanly between OpenFreeMap vector tiles and Esri World Imagery HD Satellite Hybrid
    LaunchedEffect(mapRef, isSatellite) {
        val map = mapRef ?: return@LaunchedEffect
        val builder = if (isSatellite) {
            org.maplibre.android.maps.Style.Builder().fromJson(com.blinkbus.app.ui.common.MapStyles.SATELLITE_JSON)
        } else {
            org.maplibre.android.maps.Style.Builder().fromUri(com.blinkbus.app.ui.common.MapStyles.LIBERTY)
        }
        map.setStyle(builder) { style ->
            val initPassed = if (hasReachedDestination) fullRoadCoords else passedRoadCoords
            val initRem = if (hasReachedDestination) emptyList() else remainingRoadCoords.ifEmpty { fullRoadCoords }
            applyPickupRouteLayers(style, initPassed, initRem, bus.stops, stopCoords, passedStopIds)
            // Always remove & re-add bus marker layer after route layers so the bus renders ON TOP of the orange line
            style.removeLayer("live-bus-marker-icon")
            style.removeSource("live-bus-marker-src")
            updateLiveBusMarker(style, context, liveBusLatLng, liveBusBearing)
        }
    }

    val screenWidthDp = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp
    val collapsedPillWidth = ((screenWidthDp - 28.dp) * 0.52f).coerceIn(168.dp, 224.dp)
    val cardEndPadding by animateDpAsState(
        targetValue = if (isUiHidden) (screenWidthDp - 14.dp - collapsedPillWidth).coerceAtLeast(14.dp) else 14.dp,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 320f),
        label = "sheet_end_pad"
    )
    val cardCornerRadius by animateDpAsState(
        targetValue = if (isUiHidden) 26.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 320f),
        label = "sheet_corner"
    )
    val cardElevation by animateDpAsState(
        targetValue = if (isUiHidden) 8.dp else 12.dp,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "sheet_elev"
    )
    val sheetHeight by animateDpAsState(
        targetValue = when {
            isUiHidden -> 50.dp
            sheetExpanded -> 430.dp
            else -> 240.dp
        },
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 320f),
        label = "sheet_h"
    )
    val accentOrange = Color(0xFFD96413)

    // Use TextureView mode so screen exit & predictive back animations match the rest of the app
    val mapView = remember {
        val options = org.maplibre.android.maps.MapLibreMapOptions.createFromAttributes(context)
            .textureMode(true)
        org.maplibre.android.maps.MapView(context, options).apply { onCreate(null) }
    }
    DisposableEffect(lifecycleOwner, mapView) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> mapView.onStart()
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> mapView.onResume()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(obs)
            mapView.onDestroy()
        }
    }

    fun focusOnBus(zoom: Double = 13.5) {
        mapRef?.animateCamera(
            org.maplibre.android.camera.CameraUpdateFactory.newCameraPosition(
                org.maplibre.android.camera.CameraPosition.Builder()
                    .target(liveBusLatLng)
                    .zoom(zoom)
                    .build()
            ),
            450
        )
    }

    val remainingKm = ((totalMeters - busDistanceMeters).coerceAtLeast(0.0)) / 1000.0
    val headlineTitle = when {
        hasReachedDestination || liveStatus.phase == TripPhase.COMPLETED -> "Arrived at ${bus.destination}"
        liveStatus.phase == TripPhase.NOT_STARTED -> "At ${bus.origin} Bus Stand"
        haltedStopName != null -> "Halted at $haltedStopName"
        else -> liveStatus.headlineLabel
    }
    val headlineSubtitle = when {
        hasReachedDestination || liveStatus.phase == TripPhase.COMPLETED ->
            "Trip completed • Reached at ${bus.arrivalTime}"
        liveStatus.phase == TripPhase.NOT_STARTED ->
            "Stationed • Scheduled departure ${bus.departureTime}"
        haltedStopName != null ->
            "30s stop halt • Resumes in ${motionSample.haltSecondsRemaining}s"
        else ->
            String.format(Locale.US, "Live • %.0f km/h • %.1f km remaining", currentSpeedKmh, remainingKm)
    }
    val statusBadgeText = when {
        hasReachedDestination || liveStatus.phase == TripPhase.COMPLETED -> "ARRIVED"
        liveStatus.phase == TripPhase.NOT_STARTED -> "STATIONED"
        haltedStopName != null -> "HALTED"
        else -> "MOVING"
    }
    val collapsedStopName = when {
        hasReachedDestination || liveStatus.phase == TripPhase.COMPLETED -> bus.destination
        liveStatus.phase == TripPhase.NOT_STARTED -> bus.origin
        haltedStopName != null -> haltedStopName
        else -> liveStatus.nextStopIndex?.let { bus.stops.getOrNull(it)?.name } ?: bus.destination
    }
    val collapsedTimeLabel = when {
        hasReachedDestination || liveStatus.phase == TripPhase.COMPLETED -> "Arrived"
        liveStatus.phase == TripPhase.NOT_STARTED -> {
            liveStatus.etaToNextMinutes?.let { if (it <= 1) "1 min" else "$it min" } ?: bus.departureTime
        }
        haltedStopName != null -> "${motionSample.haltSecondsRemaining}s"
        else -> liveStatus.etaToNextMinutes?.let { if (it <= 0) "Due" else if (it == 1) "1 min" else "$it min" }
            ?: bus.arrivalTime
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFEBF0F5))) {
        if (bus.trackingAvailable) {
            androidx.compose.ui.viewinterop.AndroidView(
                factory = {
                    mapView.getMapAsync { map ->
                        mapRef = map
                        map.setMinZoomPreference(8.5)
                        map.setMaxZoomPreference(20.0)
                        map.uiSettings.isRotateGesturesEnabled = true
                        map.uiSettings.isTiltGesturesEnabled = false
                        map.uiSettings.isCompassEnabled = false
                        map.uiSettings.isAttributionEnabled = false
                        map.uiSettings.isLogoEnabled = false

                        map.cameraPosition = org.maplibre.android.camera.CameraPosition.Builder()
                            .target(liveBusLatLng)
                            .zoom(12.8)
                            .build()

                        val initialStyle = if (isSatellite) {
                            org.maplibre.android.maps.Style.Builder().fromJson(com.blinkbus.app.ui.common.MapStyles.SATELLITE_JSON)
                        } else {
                            org.maplibre.android.maps.Style.Builder().fromUri(com.blinkbus.app.ui.common.MapStyles.LIBERTY)
                        }
                        map.setStyle(initialStyle) { style ->
                            val initPassed = if (hasReachedDestination) fullRoadCoords else passedRoadCoords
                            val initRem = if (hasReachedDestination) emptyList() else remainingRoadCoords.ifEmpty { fullRoadCoords }
                            applyPickupRouteLayers(style, initPassed, initRem, bus.stops, stopCoords, passedStopIds)
                            style.removeLayer("live-bus-marker-icon")
                            style.removeSource("live-bus-marker-src")
                            updateLiveBusMarker(style, context, liveBusLatLng, liveBusBearing)
                        }
                        // Any finger pan/drag immediately releases Follow Bus mode (pure two-finger rotate stays locked)
                        map.addOnMoveListener(object : org.maplibre.android.maps.MapLibreMap.OnMoveListener {
                            override fun onMoveBegin(detector: org.maplibre.android.gestures.MoveGestureDetector) {
                                isFollowingBus = false
                            }
                            override fun onMove(detector: org.maplibre.android.gestures.MoveGestureDetector) {
                                isFollowingBus = false
                            }
                            override fun onMoveEnd(detector: org.maplibre.android.gestures.MoveGestureDetector) = Unit
                        })
                        // Tap anywhere on the map to smoothly hide/restore overlays and morph the bottom card
                        map.addOnMapClickListener {
                            isUiHidden = !isUiHidden
                            true
                        }
                    }
                    mapView
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { isUiHidden = !isUiHidden }
                    .padding(bottom = 220.dp)
                    .background(CloudGrey),
                contentAlignment = Alignment.Center
            ) {
                BlinkEmptyState(
                    title = "Live Location Unavailable",
                    subtitle = "No GPS signal is included for ${bus.busNumber} in the demo dataset. Showing scheduled timeline below.",
                    icon = Icons.Rounded.GpsOff
                )
            }
        }

        // Flashing pulse for the MOVING badge
        val statusPulseTransition = rememberInfiniteTransition(label = "moving_pill_pulse")
        val movingAlpha by statusPulseTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "moving_pill_alpha"
        )
        val compactBusNumber = remember(bus.busNumber) { bus.busNumber.replace("-", "") }
        val isMovingStatus = statusBadgeText == "MOVING"

        // Top floating header bar (smooth fade + gentle slide on tap-to-hide)
        AnimatedVisibility(
            visible = !isUiHidden,
            enter = fadeIn(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)) +
                slideInVertically(animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)) { -it / 3 },
            exit = fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) +
                slideOutVertically(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) { -it / 3 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = PureWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MidnightNavy, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PureWhite,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(compactBusNumber, style = MaterialTheme.typography.titleSmall, color = MidnightNavy, maxLines = 1)
                        Spacer(Modifier.width(7.dp))
                        Box(modifier = Modifier.graphicsLayer { alpha = if (isMovingStatus) movingAlpha else 1f }) {
                            DemoModePill(statusBadgeText)
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                // Follow Bus icon button right next to the current location button
                Surface(
                    onClick = {
                        val enable = !isFollowingBus
                        isFollowingBus = enable
                        if (enable) focusOnBus(zoom = (mapRef?.cameraPosition?.zoom ?: 14.5).coerceAtLeast(13.5))
                    },
                    shape = CircleShape,
                    color = if (isFollowingBus) accentOrange else PureWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.DirectionsBus,
                            "Follow bus",
                            tint = if (isFollowingBus) PureWhite else MidnightNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        onClick = {
                            isFollowingBus = false
                            focusOnBus(zoom = 13.5)
                        },
                        shape = CircleShape,
                        color = PureWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.MyLocation, "Center on bus", tint = MidnightNavy, modifier = Modifier.size(20.dp))
                        }
                    }
                    // Satellite view toggle right below the current location button
                    Surface(
                        onClick = { isSatellite = !isSatellite },
                        shape = CircleShape,
                        color = if (isSatellite) accentOrange else PureWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Layers,
                                "Toggle satellite view",
                                tint = if (isSatellite) PureWhite else MidnightNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Detached Floating Bottom Card smoothly morphing into a bottom-left pill when UI is hidden
        Surface(
            shape = RoundedCornerShape(cardCornerRadius),
            color = PureWhite,
            shadowElevation = cardElevation,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 14.dp, end = cardEndPadding, top = 12.dp, bottom = 12.dp)
                .height(sheetHeight)
        ) {
            AnimatedContent(
                targetState = isUiHidden,
                transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 220, delayMillis = 60, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing))
                },
                label = "sheet_pill_morph"
            ) { hidden ->
                if (hidden) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { isUiHidden = false }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = collapsedStopName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MidnightNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = collapsedTimeLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentOrange,
                            maxLines = 1
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(42.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(DividerSubtle)
                                .clickable { sheetExpanded = !sheetExpanded }
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(headlineTitle, style = MaterialTheme.typography.titleLarge, color = MidnightNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(headlineSubtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { sheetExpanded = !sheetExpanded }) {
                                Icon(
                                    if (sheetExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                    "Expand", tint = MidnightNavy
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoMetric(
                                label = if (liveStatus.phase == TripPhase.NOT_STARTED) "Status" else "Next Stop",
                                value = when {
                                    hasReachedDestination || liveStatus.phase == TripPhase.COMPLETED -> "Arrived"
                                    liveStatus.phase == TripPhase.NOT_STARTED -> "Stationed"
                                    else -> liveStatus.nextStopIndex?.let { bus.stops.getOrNull(it)?.name } ?: bus.destination
                                },
                                modifier = Modifier.weight(1f)
                            )
                            InfoMetric(
                                label = when {
                                    liveStatus.phase == TripPhase.NOT_STARTED -> "Departs"
                                    hasReachedDestination || liveStatus.phase == TripPhase.COMPLETED -> "Destination"
                                    else -> "Speed"
                                },
                                value = when {
                                    liveStatus.phase == TripPhase.NOT_STARTED -> bus.departureTime
                                    hasReachedDestination || liveStatus.phase == TripPhase.COMPLETED -> bus.destination
                                    haltedStopName != null -> "0 km/h"
                                    else -> "${kotlin.math.round(currentSpeedKmh).toInt()} km/h"
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        BlinkPrimaryButton(
                            text = "Share your pickup location",
                            icon = Icons.Rounded.NotificationsActive,
                            onClick = onNotifyConductor,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AnimatedVisibility(visible = sheetExpanded) {
                            Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                HorizontalDivider(color = LightBlueGrey)
                                Text("Full Route Stops", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                                liveStatus.stopStatuses.forEach { stopStatus ->
                                    val reached = stopStatus.state == StopTimelineState.COMPLETED || hasReachedDestination
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier.size(10.dp).clip(CircleShape)
                                                .background(if (reached) VibrantTeal else DividerSubtle)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(stopStatus.stop.name, style = MaterialTheme.typography.bodyMedium, color = MidnightNavy, modifier = Modifier.weight(1f))
                                        Text(stopStatus.stop.scheduledTime, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(14.dp), color = CloudGrey, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MidnightNavy, maxLines = 1)
        }
    }
}

@Composable
fun SeatSelectionScreen(
    busId: String,
    onBack: () -> Unit,
    onContinue: (String, Int) -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()
    var selectedSeats by remember { mutableStateOf(setOf<Int>()) }
    var passengerCount by remember { mutableIntStateOf(1) }
    val totalFare = if (bus.supportsSeatMap) selectedSeats.size * bus.fare else passengerCount * bus.fare

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Select Seats", subtitle = "${bus.busNumber} • ₹${bus.fare}/seat", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (bus.supportsSeatMap) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    SeatLegend("Available", PureWhite, VibrantTeal)
                    SeatLegend("Selected", VibrantTeal, VibrantTeal)
                    SeatLegend("Occupied", LightBlueGrey, DividerSubtle)
                }
                BlinkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        BlinkBadge("Driver", tone = BadgeTone.NAVY)
                    }
                    Spacer(Modifier.height(14.dp))
                    val rows = (bus.totalSeats + 3) / 4
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        for (r in 0 until rows) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                for (c in 0 until 4) {
                                    if (c == 2) Spacer(Modifier.width(24.dp))
                                    val seatNo = r * 4 + c + 1
                                    if (seatNo <= bus.totalSeats) {
                                        val occupied = seatNo in bus.occupiedSeatNumbers
                                        val selected = seatNo in selectedSeats
                                        val bg by animateColorAsState(
                                            when {
                                                occupied -> LightBlueGrey
                                                selected -> VibrantTeal
                                                else -> PureWhite
                                            },
                                            label = "seat_$seatNo"
                                        )
                                        Surface(
                                            onClick = {
                                                if (!occupied) {
                                                    selectedSeats = if (selected) selectedSeats - seatNo else selectedSeats + seatNo
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = bg,
                                            border = BorderStroke(1.4.dp, if (occupied) DividerSubtle else VibrantTeal),
                                            modifier = Modifier.size(46.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    "$seatNo",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = when {
                                                        occupied -> TextMuted
                                                        selected -> PureWhite
                                                        else -> MidnightNavy
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                BlinkCard {
                    Text("Passenger-Count Booking", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    Text("This demo operator does not provide individual seat maps.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        BlinkSecondaryButton("-", onClick = { if (passengerCount > 1) passengerCount-- })
                        Text("$passengerCount passenger(s)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 20.dp))
                        BlinkSecondaryButton("+", onClick = { if (passengerCount < 6) passengerCount++ })
                    }
                }
            }
        }
        Surface(color = PureWhite, shadowElevation = 8.dp, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (bus.supportsSeatMap) "Seats: ${if (selectedSeats.isEmpty()) "None" else selectedSeats.sorted().joinToString()}"
                        else "$passengerCount Passenger(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text("₹$totalFare", style = MaterialTheme.typography.headlineMedium, color = MidnightNavy)
                }
                BlinkPrimaryButton(
                    text = "Continue",
                    enabled = !bus.supportsSeatMap || selectedSeats.isNotEmpty(),
                    onClick = {
                        val summary = if (bus.supportsSeatMap) "Seats ${selectedSeats.sorted().joinToString()}" else "$passengerCount Passenger(s)"
                        onContinue(summary, totalFare)
                    }
                )
            }
        }
    }
}

@Composable
private fun SeatLegend(label: String, fill: Color, stroke: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(fill).border(1.2.dp, stroke, RoundedCornerShape(4.dp)))
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

private data class CheckoutMethodOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private data class UpiAppOption(
    val name: String,
    val subtitle: String,
    val badgeText: String,
    val badgeColor: Color
)

@Composable
fun PaymentAndConfirmScreen(
    busId: String,
    seatSummary: String,
    fare: Int,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()
    val profile by MockRepository.userProfile.collectAsState()

    // 0 = Method, 1 = UPI App Picker, 2 = Waiting/Timer, 3 = Success
    var step by remember { mutableIntStateOf(0) }
    var showFareDetails by remember { mutableStateOf(false) }
    var selectedMethodId by remember { mutableStateOf("upi") }
    var selectedUpiApp by remember { mutableStateOf("PhonePe") }
    var transactionId by remember { mutableStateOf("TXN${(100000000..999999999).random()}") }
    var remainingSeconds by remember { mutableIntStateOf(299) } // 04:59 countdown

    val methods = remember {
        listOf(
            CheckoutMethodOption("upi", "UPI", "Pay using any UPI app (PhonePe, GPay, Paytm)", Icons.Rounded.AccountBalanceWallet),
            CheckoutMethodOption("card", "Credit / Debit Card", "Visa, Mastercard, RuPay & more", Icons.Rounded.CreditCard),
            CheckoutMethodOption("net", "Net Banking", "All major banks supported", Icons.Rounded.AccountBalance),
            CheckoutMethodOption("wallet", "Wallets", "Paytm, Amazon Pay & more", Icons.Rounded.AccountBalanceWallet)
        )
    }
    val upiApps = remember {
        listOf(
            UpiAppOption("PhonePe", "Pay securely using PhonePe", "पे", Color(0xFF5F259F)),
            UpiAppOption("Google Pay", "Pay using your Google Pay account", "G", Color(0xFF1A73E8)),
            UpiAppOption("Paytm", "Pay using Paytm UPI", "P", Color(0xFF00BAF2)),
            UpiAppOption("Amazon Pay", "Pay using Amazon Pay UPI", "a", Color(0xFFF59E0B)),
            UpiAppOption("Other UPI Apps", "BHIM, WhatsApp, CRED & more", "↗", VibrantTeal)
        )
    }
    val activeUpi = remember(selectedUpiApp) { upiApps.firstOrNull { it.name == selectedUpiApp } ?: upiApps.first() }
    val paidViaLabel = if (selectedMethodId == "upi") selectedUpiApp else methods.firstOrNull { it.id == selectedMethodId }?.title ?: "UPI"

    // Live countdown ticking when on Step 2 (Waiting screen)
    LaunchedEffect(step) {
        if (step == 2) {
            remainingSeconds = 299
            while (remainingSeconds > 0 && step == 2) {
                delay(1000L)
                remainingSeconds--
            }
        }
    }

    fun finalizeBooking() {
        val bookingId = "BB-${(10000..99999).random()}"
        transactionId = "TXN${(100000000..999999999).random()}"
        MockRepository.addBooking(
            DemoBooking(
                id = bookingId,
                kind = BookingKind.BUS,
                title = "${bus.origin} → ${bus.destination}",
                subtitle = "${bus.operator} • ${bus.busNumber}",
                date = "25 Dec 2026",
                time = "${bus.departureTime} – ${bus.arrivalTime}",
                fare = fare,
                status = BookingStatus.UPCOMING,
                seatSummary = seatSummary,
                passengerName = profile.fullName,
                busId = bus.id
            )
        )
        step = 3
    }

    val headerTitle = when (step) {
        0 -> "Complete Payment"
        1 -> "Pay via UPI"
        2 -> "Complete Payment"
        else -> "Payment Successful"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudGrey)
    ) {
        // Shared soft light sky-blue hero gradient dissolving into CloudGrey (matches Find a Bus)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFFCDE3FA),
                        0.50f to Color(0xFFDCEBFA),
                        0.82f to Color(0xFFEBF3FC),
                        1.0f to CloudGrey
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val hill = Path().apply {
                    moveTo(0f, h * 0.70f)
                    quadraticTo(w * 0.30f, h * 0.44f, w * 0.60f, h * 0.60f)
                    quadraticTo(w * 0.85f, h * 0.46f, w, h * 0.56f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(hill, color = Color(0xFF9AC0E6).copy(alpha = 0.28f))

                // Stylized white BlinkBus coach silhouette with Sunset Orange stripe
                val bx = w * 0.66f
                val by = h * 0.40f
                val bw = w * 0.26f
                val bh = 32.dp.toPx()
                drawRoundRect(
                    color = PureWhite.copy(alpha = 0.94f),
                    topLeft = Offset(bx, by),
                    size = Size(bw, bh),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                drawRoundRect(
                    color = MidnightNavy.copy(alpha = 0.82f),
                    topLeft = Offset(bx + 5.dp.toPx(), by + 5.dp.toPx()),
                    size = Size(bw - 10.dp.toPx(), 11.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawRoundRect(
                    color = VibrantTeal,
                    topLeft = Offset(bx + 4.dp.toPx(), by + 19.dp.toPx()),
                    size = Size(bw - 8.dp.toPx(), 4.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                drawCircle(MidnightNavy, radius = 4.8.dp.toPx(), center = Offset(bx + 16.dp.toPx(), by + bh))
                drawCircle(MidnightNavy, radius = 4.8.dp.toPx(), center = Offset(bx + bw - 16.dp.toPx(), by + bh))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            1.0f to CloudGrey
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Centered Header Row
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Surface(
                    onClick = {
                        when (step) {
                            3 -> onDone()
                            2 -> step = if (selectedMethodId == "upi") 1 else 0
                            1 -> step = 0
                            else -> onBack()
                        }
                    },
                    shape = CircleShape,
                    color = PureWhite,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.CenterStart)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MidnightNavy, modifier = Modifier.size(20.dp))
                    }
                }
                Text(
                    text = headerTitle,
                    color = MidnightNavy,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (step == 0 || step == 1) {
                    // Journey Summary Card
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PureWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bus.origin, color = MidnightNavy, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(bus.departureTime, color = TextSecondary, fontSize = 12.sp)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                ) {
                                    Canvas(modifier = Modifier.width(20.dp).height(2.dp)) {
                                        drawLine(Color(0xFFC8D6E6), Offset(0f, 1f), Offset(size.width, 1f), 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 6f), 0f))
                                    }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .padding(horizontal = 4.dp)
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(VibrantTeal)
                                    ) {
                                        Icon(Icons.Rounded.DirectionsBus, null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                    }
                                    Canvas(modifier = Modifier.width(20.dp).height(2.dp)) {
                                        drawLine(Color(0xFFC8D6E6), Offset(0f, 1f), Offset(size.width, 1f), 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 6f), 0f))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                    Text(bus.destination, color = MidnightNavy, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(bus.arrivalTime, color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CalendarMonth, null, tint = VibrantTeal, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("25 Dec 2026", color = MidnightNavy, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Group, null, tint = VibrantTeal, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(profile.firstName, color = MidnightNavy, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.EventSeat, null, tint = VibrantTeal, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(seatSummary, color = MidnightNavy, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }
                        }
                    }

                    // Amount to Pay Card with expandable fare breakdown
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PureWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showFareDetails = !showFareDetails },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Amount to Pay", color = TextSecondary, fontSize = 12.5.sp)
                                    Text("₹$fare.00", color = MidnightNavy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Text("View Details", color = VibrantTeal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Icon(
                                    imageVector = if (showFareDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = VibrantTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            AnimatedVisibility(visible = showFareDetails) {
                                Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
                                    Spacer(Modifier.height(2.dp))
                                    Row {
                                        Text("Base Fare ($seatSummary)", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                        Text("₹$fare.00", color = MidnightNavy, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Row {
                                        Text("Convenience Fee (Demo)", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                        Text("FREE", color = StatusGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (step == 0) {
                        Text("Choose Payment Method", color = MidnightNavy, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 2.dp, top = 4.dp))
                        methods.forEach { method ->
                            val selected = method.id == selectedMethodId
                            Surface(
                                onClick = { selectedMethodId = method.id },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) VibrantTealSoft.copy(alpha = 0.72f) else PureWhite,
                                border = BorderStroke(1.2.dp, if (selected) VibrantTeal else Color(0xFFE3E9F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) PureWhite else LightBlueGrey)
                                    ) {
                                        Icon(method.icon, null, tint = if (selected) VibrantTeal else MidnightNavy, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(method.title, color = MidnightNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Text(method.subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, if (selected) VibrantTeal else Color(0xFFB8C4D4), CircleShape)
                                    ) {
                                        if (selected) {
                                            Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(VibrantTeal))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Step 1: Choose UPI App
                        Text("Choose a UPI App", color = MidnightNavy, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 2.dp, top = 4.dp))
                        upiApps.forEach { app ->
                            val selected = app.name == selectedUpiApp
                            Surface(
                                onClick = { selectedUpiApp = app.name },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) VibrantTealSoft.copy(alpha = 0.72f) else PureWhite,
                                border = BorderStroke(1.2.dp, if (selected) VibrantTeal else Color(0xFFE3E9F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(app.badgeColor)
                                    ) {
                                        Text(app.badgeText, color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(app.name, color = MidnightNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Text(app.subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, if (selected) VibrantTeal else Color(0xFFB8C4D4), CircleShape)
                                    ) {
                                        if (selected) {
                                            Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(VibrantTeal))
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (step == 2) {
                    // Step 2: Waiting / Timer Screen
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = PureWhite,
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(activeUpi.badgeColor)
                            ) {
                                Text(activeUpi.badgeText, color = PureWhite, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(Modifier.height(18.dp))
                            Text(
                                text = "Open $paidViaLabel and\npay ₹$fare.00",
                                color = MidnightNavy,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                lineHeight = 28.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Simulated demo payment via $paidViaLabel",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(20.dp))

                            // Live countdown timer strip
                            val mm = (remainingSeconds / 60).toString().padStart(2, '0')
                            val ss = (remainingSeconds % 60).toString().padStart(2, '0')
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = LightBlueGrey,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Timer, null, tint = VibrantTeal, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Payment expires in", color = TextSecondary, fontSize = 11.5.sp)
                                        Text("$mm : $ss", color = MidnightNavy, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    CircularProgressIndicator(
                                        progress = { (remainingSeconds / 299f).coerceIn(0f, 1f) },
                                        color = VibrantTeal,
                                        trackColor = PureWhite,
                                        strokeWidth = 3.5.dp,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            Surface(
                                onClick = { finalizeBooking() },
                                shape = RoundedCornerShape(999.dp),
                                color = VibrantTeal
                            ) {
                                Text(
                                    text = "Open $paidViaLabel  →",
                                    color = PureWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
                                )
                            }

                            Spacer(Modifier.height(22.dp))
                            HorizontalDivider(color = Color(0xFFEEF2F6), thickness = 1.dp)
                            Spacer(Modifier.height(16.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("After payment", color = MidnightNavy, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                CheckoutTimelineStep("Complete the payment in $paidViaLabel", active = true)
                                CheckoutTimelineStep("Wait for confirmation (usually a few seconds)", active = false)
                                CheckoutTimelineStep("We'll automatically verify and show your ticket", active = false)
                            }

                            Spacer(Modifier.height(22.dp))
                            Surface(
                                onClick = { finalizeBooking() },
                                shape = RoundedCornerShape(16.dp),
                                color = PureWhite,
                                border = BorderStroke(1.3.dp, VibrantTeal),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 14.dp)) {
                                    Text("I've Paid, Check Status", color = VibrantTeal, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    // Step 3: Payment Successful Card
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = PureWhite,
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Multi-ring glowing green check halo
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(116.dp)
                                    .clip(CircleShape)
                                    .background(StatusGreen.copy(alpha = 0.12f))
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(CircleShape)
                                        .background(StatusGreen.copy(alpha = 0.24f))
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(StatusGreen)
                                    ) {
                                        Icon(Icons.Rounded.Check, null, tint = PureWhite, modifier = Modifier.size(36.dp))
                                    }
                                }
                            }

                            Spacer(Modifier.height(22.dp))
                            Text(
                                text = "Payment Successful!",
                                color = MidnightNavy,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = buildAnnotatedString {
                                    append("Your payment of ")
                                    withStyle(SpanStyle(color = StatusGreen, fontWeight = FontWeight.Bold)) {
                                        append("₹$fare.00")
                                    }
                                    append("\nhas been completed.")
                                },
                                color = TextSecondary,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 22.sp
                            )

                            Spacer(Modifier.height(24.dp))

                            // Transaction ID & Paid via strip
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = LightBlueGrey,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1.2f)) {
                                        Text("Transaction ID", color = TextSecondary, fontSize = 11.5.sp)
                                        Spacer(Modifier.height(2.dp))
                                        Text(transactionId, color = MidnightNavy, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Box(modifier = Modifier.width(1.dp).height(30.dp).background(DividerSubtle))
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Paid via", color = TextSecondary, fontSize = 11.5.sp)
                                        Spacer(Modifier.height(2.dp))
                                        Text(paidViaLabel, color = MidnightNavy, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(Modifier.height(24.dp))

                            // Download Receipt green button
                            Surface(
                                onClick = onDone,
                                shape = RoundedCornerShape(999.dp),
                                color = StatusGreen,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 14.dp)
                                ) {
                                    Icon(Icons.Rounded.Download, null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Download Receipt", color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    onClick = onDone,
                                    shape = RoundedCornerShape(999.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.2.dp, VibrantTeal),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                        Text("View Ticket", color = VibrantTeal, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(
                                    onClick = onDone,
                                    shape = RoundedCornerShape(999.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.2.dp, DividerSubtle),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                        Text("Return Home", color = MidnightNavy, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Bottom Pinned Pay Bar on Steps 0 & 1
            if (step == 0 || step == 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CloudGrey)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            if (step == 0 && selectedMethodId == "upi") {
                                step = 1
                            } else {
                                step = 2
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = VibrantTeal,
                        shadowElevation = 3.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 15.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, null, tint = PureWhite, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pay ₹$fare.00", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = {
                            if (step == 0 && selectedMethodId == "upi") {
                                step = 1
                            } else {
                                step = 2
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ChevronRight, "Continue", tint = VibrantTeal, modifier = Modifier.size(26.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutTimelineStep(text: String, active: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (active) VibrantTeal else Color.Transparent)
                .border(1.6.dp, if (active) VibrantTeal else DividerSubtle, CircleShape)
        ) {
            if (active) {
                Icon(Icons.Rounded.Check, null, tint = PureWhite, modifier = Modifier.size(12.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            color = if (active) MidnightNavy else TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private fun formatPickupTime(timeStr: String): String {
    val m = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)""", RegexOption.IGNORE_CASE).find(timeStr.trim()) ?: return timeStr
    val h = m.groupValues[1].toIntOrNull() ?: return timeStr
    val min = m.groupValues[2]
    val ampm = m.groupValues[3].uppercase()
    return "$h:$min $ampm"
}

// Verified directly from OpenStreetMap (Overpass / Nominatim) & projected onto exact highway centerlines
// so OSRM routes cleanly along NH-27 (via Kir Ki Chowki & Mangalwad Chauraha), SH-9, NH-58, and NH-79.
private val REAL_STOP_COORDS: Map<String, Pair<Double, Double>> = mapOf(
    "udaipur" to (24.57581 to 73.70090),             // Exact OSM node/356482573: Udaipur Bus Stand (Udiapole)
    "debari" to (24.59897 to 73.78749),              // NH-27 projected (9.48 km from Udiapole)
    "dabok" to (24.62477 to 73.86464),               // NH-27 projected (18.21 km from Udiapole)
    "bhatewar" to (24.61994 to 74.00815),            // NH-27 projected (33.06 km from Udiapole)
    "kir ki chowki" to (24.61425 to 74.18637),       // Exact OSM node/10143058305 (Kir ki Chauki) projected onto NH-27 (51.56 km)
    "mangalwad chauraha" to (24.60798 to 74.29915),  // Exact OSM node/5396309999 & way/907958706 roundabout (63.18 km)
    "mangalwad" to (24.60798 to 74.29915),           // Alias for Mangalwad Chauraha
    "bhadsoda" to (24.71304 to 74.36655),            // Exact OSM node/8264885390 (Bhadsora) projected onto NH-27 (77.59 km)
    "bhadsora" to (24.71304 to 74.36655),            // Alias for Bhadsoda
    "bansen" to (24.7334243 to 74.4484386),          // Exact OSM way/216796539 town road through Bansen (near node/8264917062)
    "mavli" to (24.79271 to 73.97459),               // Mavli on SH-9
    "fatehnagar" to (24.81587 to 74.09496),          // Fatehnagar on SH-9
    "bhupalsagar" to (24.84849 to 74.21399),         // Bhupalsagar on SH-9
    "kapasan" to (24.87548 to 74.30841),             // Exact OSM way/1248141908: Bus stand Kapasan (SH-9)
    "chittorgarh" to (24.88832 to 74.62759),         // Exact OSM way/1240474584: Chittorgarh RSRTC Bus Stand (114.15 km)
    "nimbahera" to (24.62033 to 74.68641),           // Exact OSM way/562433404: Nimbahera Bus Stand (NH-79)
    "sukher" to (24.63350 to 73.70240),              // Sukher on NH-58
    "eklingji" to (24.74693 to 73.72330),            // Eklingji on NH-58
    "delwara" to (24.77456 to 73.74905),             // Delwara on NH-58
    "nathdwara" to (24.92052 to 73.81427),           // Exact OSM way/894118653: Nathdwara Bus Stand (NH-58)
    "central bus stand" to (24.57581 to 73.70090),
    "old market square" to (24.58650 to 73.68800),
    "city centre" to (24.58950 to 73.69800),
    "civil hospital" to (24.59300 to 73.70700),
    "railway station" to (24.57350 to 73.69900),
    "lakefront promenade" to (24.57900 to 73.68100),
    "tech park gate 2" to (24.59900 to 73.72000),
    "university" to (24.60200 to 73.73600),
    "heritage museum" to (24.58000 to 73.69000),
    "ring road flyover" to (24.60700 to 73.80000),
    "airport" to (24.61770 to 73.89610)
)

private fun stopLatLng(stop: com.blinkbus.app.data.mock.BusStop): org.maplibre.android.geometry.LatLng {
    val norm = com.blinkbus.app.data.mock.normalizeStopQuery(stop.name)
    val coords = REAL_STOP_COORDS[norm]
        ?: REAL_STOP_COORDS.entries.firstOrNull { norm.contains(it.key) }?.value
        ?: (24.55 + (1f - stop.mapY) * 0.35 to 73.65 + stop.mapX * 0.55)
    return org.maplibre.android.geometry.LatLng(coords.first, coords.second)
}

private data class SnappedPickupInfo(
    val latLng: org.maplibre.android.geometry.LatLng,
    val title: String,
    val estimatedMinutes: Int?,
    val formattedDueTime: String,
    val distanceFromRouteMeters: Double,
    val isOnRoute: Boolean
)

private fun approxDistanceMeters(
    a: org.maplibre.android.geometry.LatLng,
    b: org.maplibre.android.geometry.LatLng
): Double {
    val latScale = 111_132.0
    val lngScale = 111_320.0 * kotlin.math.cos(Math.toRadians((a.latitude + b.latitude) * 0.5))
    val dy = (b.latitude - a.latitude) * latScale
    val dx = (b.longitude - a.longitude) * lngScale
    return kotlin.math.sqrt(dx * dx + dy * dy)
}

private fun formatMinutesOfDayCompact(totalMinutes: Int): String {
    val safe = ((totalMinutes % 1440) + 1440) % 1440
    val h24 = safe / 60
    val m = safe % 60
    val ampm = if (h24 >= 12) "PM" else "AM"
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    return String.format(Locale.US, "%d:%02d %s", h12, m, ampm)
}

private fun formatOffRouteDistance(meters: Double): String = when {
    meters >= 1000.0 -> String.format(Locale.US, "%.1f km", meters / 1000.0)
    else -> "${kotlin.math.round(meters).toInt()} m"
}

/**
 * Validates the user's pin against the actual dense orange road polyline (`eligibleRoad`).
 * Returns the nearest point on the orange route, exact off-route distance, nearest stop/segment label,
 * and whether the pin is strictly within the allowed roadside tolerance for buses.
 */
private fun validatePinOnOrangeRoute(
    target: org.maplibre.android.geometry.LatLng,
    eligibleRoad: List<org.maplibre.android.geometry.LatLng>,
    stops: List<com.blinkbus.app.data.mock.BusStop>,
    coords: List<org.maplibre.android.geometry.LatLng>,
    monoMins: List<Int>,
    firstSelectableIdx: Int,
    lastSelectableIdx: Int,
    mapZoom: Double = 12.5
): SnappedPickupInfo {
    if (stops.isEmpty() || coords.isEmpty()) {
        return SnappedPickupInfo(target, "Pickup point", null, "--:--", Double.MAX_VALUE, false)
    }
    val safeFirst = firstSelectableIdx.coerceIn(0, stops.lastIndex)
    val safeLast = lastSelectableIdx.coerceIn(safeFirst, stops.lastIndex)

    // Use the real dense OSRM road polyline for validation when available
    val poly = if (eligibleRoad.size >= 2) eligibleRoad else coords.subList(safeFirst, (safeLast + 1).coerceAtMost(coords.size))
    val allowedMeters = (160.0 + ((15.0 - mapZoom).coerceAtLeast(0.0) * 85.0)).coerceAtMost(750.0)

    if (poly.size < 2) {
        val c = coords[safeFirst]
        val d = approxDistanceMeters(target, c)
        val min = monoMins.getOrNull(safeFirst)
        return SnappedPickupInfo(
            latLng = c,
            title = "At ${stops[safeFirst].name}",
            estimatedMinutes = min,
            formattedDueTime = min?.let { formatMinutesOfDayCompact(it) } ?: formatPickupTime(stops[safeFirst].scheduledTime),
            distanceFromRouteMeters = d,
            isOnRoute = d <= allowedMeters
        )
    }

    var bestDist = Double.MAX_VALUE
    var bestPoint = poly.first()
    for (i in 0 until poly.lastIndex) {
        val a = poly[i]
        val b = poly[i + 1]
        val ax = a.longitude
        val ay = a.latitude
        val bx = b.longitude
        val by = b.latitude
        val dx = bx - ax
        val dy = by - ay
        val lenSq = dx * dx + dy * dy
        val t = if (lenSq <= 1e-12) 0.0 else {
            (((target.longitude - ax) * dx + (target.latitude - ay) * dy) / lenSq).coerceIn(0.0, 1.0)
        }
        val proj = org.maplibre.android.geometry.LatLng(ay + t * dy, ax + t * dx)
        val d = approxDistanceMeters(target, proj)
        if (d < bestDist) {
            bestDist = d
            bestPoint = proj
        }
    }

    // Map the nearest road point back to the stop segment for ETA & human-readable label
    var bestSegIdx = safeFirst
    var bestSegT = 0.0
    var bestSegDist = Double.MAX_VALUE
    for (i in safeFirst until safeLast) {
        val a = coords[i]
        val b = coords[i + 1]
        val dx = b.longitude - a.longitude
        val dy = b.latitude - a.latitude
        val lenSq = dx * dx + dy * dy
        val t = if (lenSq <= 1e-12) 0.0 else {
            (((bestPoint.longitude - a.longitude) * dx + (bestPoint.latitude - a.latitude) * dy) / lenSq).coerceIn(0.0, 1.0)
        }
        val proj = org.maplibre.android.geometry.LatLng(a.latitude + t * dy, a.longitude + t * dx)
        val d = approxDistanceMeters(bestPoint, proj)
        if (d < bestSegDist) {
            bestSegDist = d
            bestSegIdx = i
            bestSegT = t
        }
    }

    val startMin = monoMins.getOrNull(bestSegIdx)
    val endMin = monoMins.getOrNull((bestSegIdx + 1).coerceAtMost(stops.lastIndex))
    val interpMin = if (startMin != null && endMin != null) {
        kotlin.math.round(startMin + (endMin - startMin) * bestSegT).toInt()
    } else {
        startMin
    }

    val nextIdx = (bestSegIdx + 1).coerceAtMost(stops.lastIndex)
    val dStart = approxDistanceMeters(bestPoint, coords[bestSegIdx])
    val dEnd = approxDistanceMeters(bestPoint, coords[nextIdx])
    val title = when {
        dStart <= 700.0 -> "At ${stops[bestSegIdx].name}"
        dEnd <= 700.0 -> "At ${stops[nextIdx].name}"
        else -> "Between ${stops[bestSegIdx].name} & ${stops[nextIdx].name}"
    }

    return SnappedPickupInfo(
        latLng = bestPoint,
        title = title,
        estimatedMinutes = interpMin,
        formattedDueTime = interpMin?.let { formatMinutesOfDayCompact(it) } ?: "--:--",
        distanceFromRouteMeters = bestDist,
        isOnRoute = bestDist <= allowedMeters
    )
}

private val OSRM_CLIENT: okhttp3.OkHttpClient by lazy {
    okhttp3.OkHttpClient.Builder()
        .connectTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
        .build()
}

private val OSRM_ROUTE_CACHE = mutableMapOf<String, List<org.maplibre.android.geometry.LatLng>>()

/**
 * Fetches real road-following highway geometry (NH-27, SH-9 via Fatehnagar, NH-58, NH-79, etc.)
 * from OSRM for the given ordered stop coordinates. Falls back to the raw stop coords if offline.
 */
private suspend fun fetchOsrmRoadGeometry(
    waypoints: List<org.maplibre.android.geometry.LatLng>
): List<org.maplibre.android.geometry.LatLng> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    if (waypoints.size < 2) return@withContext waypoints
    val cacheKey = waypoints.joinToString(";") {
        String.format(Locale.US, "%.4f,%.4f", it.longitude, it.latitude)
    }
    OSRM_ROUTE_CACHE[cacheKey]?.let { return@withContext it }

    runCatching {
        val url = "https://router.project-osrm.org/route/v1/driving/$cacheKey?overview=full&geometries=geojson"
        val req = okhttp3.Request.Builder()
            .url(url)
            .header("User-Agent", "BlinkBus-Android/1.0")
            .build()
        OSRM_CLIENT.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext waypoints
            val body = resp.body?.string() ?: return@withContext waypoints
            val root = org.json.JSONObject(body)
            val routes = root.optJSONArray("routes") ?: return@withContext waypoints
            if (routes.length() == 0) return@withContext waypoints
            val coords = routes.getJSONObject(0)
                .getJSONObject("geometry")
                .getJSONArray("coordinates")
            val result = ArrayList<org.maplibre.android.geometry.LatLng>(coords.length())
            for (i in 0 until coords.length()) {
                val pair = coords.getJSONArray(i)
                result.add(org.maplibre.android.geometry.LatLng(pair.getDouble(1), pair.getDouble(0)))
            }
            if (result.size >= 2) {
                OSRM_ROUTE_CACHE[cacheKey] = result
                result
            } else {
                waypoints
            }
        }
    }.getOrElse { waypoints }
}

private fun nearestPolyIndex(
    target: org.maplibre.android.geometry.LatLng,
    poly: List<org.maplibre.android.geometry.LatLng>
): Int {
    var bestIdx = 0
    var bestD = Double.MAX_VALUE
    for (i in poly.indices) {
        val d = approxDistanceMeters(target, poly[i])
        if (d < bestD) {
            bestD = d
            bestIdx = i
        }
    }
    return bestIdx
}

/**
 * Chooses clean highway anchor waypoints (avoiding village centroid detours) so OSRM
 * traces the exact real highway (NH-27 113.1 km, SH-9 via Fatehnagar 127.7 km, NH-58, NH-79).
 */
private val MANGALWAD_WEST_YELLOW = org.maplibre.android.geometry.LatLng(24.60821, 74.29260) // way/572378897
private val MANGALWAD_ROUNDABOUT = org.maplibre.android.geometry.LatLng(24.60798, 74.29915)  // way/907958706
private val MANGALWAD_NORTH_BLUE = org.maplibre.android.geometry.LatLng(24.61812, 74.30052)  // way/907958708

// Bansen town detour off NH-27 (way/216796539 west entry -> town center stop -> way/572378844 east rejoin)
private val BANSEN_WEST_ENTRY = org.maplibre.android.geometry.LatLng(24.7304312, 74.4362508)
private val BANSEN_TOWN_STOP = org.maplibre.android.geometry.LatLng(24.7334243, 74.4484386)
private val BANSEN_EAST_EXIT = org.maplibre.android.geometry.LatLng(24.73784, 74.46325)

private fun highwayAnchorWaypoints(
    bus: DemoBus,
    segmentStops: List<com.blinkbus.app.data.mock.BusStop>,
    stopCoords: List<org.maplibre.android.geometry.LatLng>
): List<org.maplibre.android.geometry.LatLng> {
    if (segmentStops.size < 2) return stopCoords
    val names = bus.stops.map { com.blinkbus.app.data.mock.normalizeStopQuery(it.name) }
    val segNames = segmentStops.map { com.blinkbus.app.data.mock.normalizeStopQuery(it.name) }
    val via = bus.viaLabel.lowercase()
    val isSh9 = via.contains("fatehnagar") || names.contains("fatehnagar") || names.contains("mavli")
    val isNh58 = via.contains("eklingji") || names.contains("nathdwara")
    val isNh79 = names.contains("nimbahera")
    val isNh27 = names.any { it.contains("mangalwad") || it.contains("kir ki chowki") } ||
        (names.contains("udaipur") && names.contains("chittorgarh") && !isSh9)

    val first = stopCoords.first()
    val last = stopCoords.last()
    val isEastbound = last.longitude >= first.longitude
    val mgdIdx = segNames.indexOfFirst { it.contains("mangalwad") }
    val bansenIdx = segNames.indexOfFirst { it.contains("bansen") }

    return when {
        isSh9 -> {
            // Keep SH-9 corridor waypoints (Mavli, Fatehnagar, Bhupalsagar, Kapasan) so OSRM stays on SH-9
            val keep = setOf("mavli", "fatehnagar", "bhupalsagar", "kapasan")
            buildList {
                add(first)
                for (i in 1 until segmentStops.lastIndex) {
                    val n = segNames[i]
                    if (n in keep) add(stopCoords[i])
                }
                add(last)
            }
        }
        isNh79 -> {
            buildList {
                add(first)
                val chgIdx = segNames.indexOf("chittorgarh")
                if (isEastbound) {
                    if (mgdIdx in 1..segmentStops.lastIndex) {
                        add(MANGALWAD_WEST_YELLOW)
                        add(MANGALWAD_ROUNDABOUT)
                        if (mgdIdx < segmentStops.lastIndex) add(MANGALWAD_NORTH_BLUE)
                    }
                    if (bansenIdx >= 0) {
                        if (bansenIdx > 0) {
                            add(BANSEN_WEST_ENTRY)
                            add(BANSEN_TOWN_STOP)
                        }
                        if (bansenIdx < segmentStops.lastIndex) add(BANSEN_EAST_EXIT)
                    }
                    if (chgIdx in 1 until segmentStops.lastIndex) add(stopCoords[chgIdx])
                } else {
                    if (chgIdx in 1 until segmentStops.lastIndex) add(stopCoords[chgIdx])
                    if (bansenIdx >= 0) {
                        if (bansenIdx > 0) {
                            add(BANSEN_EAST_EXIT)
                            add(BANSEN_TOWN_STOP)
                        }
                        if (bansenIdx < segmentStops.lastIndex) add(BANSEN_WEST_ENTRY)
                    }
                    if (mgdIdx in 1..segmentStops.lastIndex) {
                        if (mgdIdx > 0 && !segNames.first().contains("mangalwad")) add(MANGALWAD_NORTH_BLUE)
                        add(MANGALWAD_ROUNDABOUT)
                        if (mgdIdx < segmentStops.lastIndex) add(MANGALWAD_WEST_YELLOW)
                    }
                }
                if (!segNames.last().contains("mangalwad") && !segNames.last().contains("bansen")) add(last)
            }
        }
        isNh27 -> {
            // Take the Mangalwad town approach/roundabout AND Bansen town road (way/216796539 -> way/572378844)
            if (mgdIdx < 0 && bansenIdx < 0) {
                listOf(first, last)
            } else {
                buildList {
                    add(first)
                    if (isEastbound) {
                        if (mgdIdx >= 0) {
                            if (mgdIdx > 0) {
                                add(MANGALWAD_WEST_YELLOW)
                                add(MANGALWAD_ROUNDABOUT)
                            }
                            if (mgdIdx < segmentStops.lastIndex) add(MANGALWAD_NORTH_BLUE)
                        }
                        if (bansenIdx >= 0) {
                            if (bansenIdx > 0) {
                                add(BANSEN_WEST_ENTRY)
                                add(BANSEN_TOWN_STOP)
                            }
                            if (bansenIdx < segmentStops.lastIndex) add(BANSEN_EAST_EXIT)
                        }
                    } else {
                        if (bansenIdx >= 0) {
                            if (bansenIdx > 0) {
                                add(BANSEN_EAST_EXIT)
                                add(BANSEN_TOWN_STOP)
                            }
                            if (bansenIdx < segmentStops.lastIndex) add(BANSEN_WEST_ENTRY)
                        }
                        if (mgdIdx >= 0) {
                            if (mgdIdx > 0) {
                                add(MANGALWAD_NORTH_BLUE)
                                add(MANGALWAD_ROUNDABOUT)
                            }
                            if (mgdIdx < segmentStops.lastIndex) add(MANGALWAD_WEST_YELLOW)
                        }
                    }
                    if (!segNames.last().contains("mangalwad") && !segNames.last().contains("bansen")) {
                        add(last)
                    }
                }
            }
        }
        isNh58 -> listOf(first, last)
        else -> stopCoords
    }
}

private fun applyPickupRouteLayers(
    style: org.maplibre.android.maps.Style,
    passedRoad: List<org.maplibre.android.geometry.LatLng>,
    activeBusPath: List<org.maplibre.android.geometry.LatLng>,
    segmentStops: List<com.blinkbus.app.data.mock.BusStop>,
    stopCoords: List<org.maplibre.android.geometry.LatLng>,
    passedIds: Set<String>
) {
    // Remove previous layers/sources if re-applying
    listOf(
        "pickup-stops-label",
        "pickup-stops-circle",
        "pickup-route-active-lyr",
        "pickup-route-active-casing",
        "pickup-route-all-lyr"
    ).forEach { style.removeLayer(it) }
    listOf(
        "pickup-stops-src",
        "pickup-route-active-src",
        "pickup-route-all-src"
    ).forEach { style.removeSource(it) }

    // Already-departed portion of the user's route (muted grey)
    val passedPoints = passedRoad.map { org.maplibre.geojson.Point.fromLngLat(it.longitude, it.latitude) }
    if (passedPoints.size >= 2) {
        style.addSource(
            org.maplibre.android.style.sources.GeoJsonSource(
                "pickup-route-all-src",
                org.maplibre.geojson.Feature.fromGeometry(
                    org.maplibre.geojson.LineString.fromLngLats(passedPoints)
                )
            )
        )
        style.addLayer(
            org.maplibre.android.style.layers.LineLayer("pickup-route-all-lyr", "pickup-route-all-src")
                .withProperties(
                    org.maplibre.android.style.layers.PropertyFactory.lineColor(android.graphics.Color.parseColor("#8A99A8")),
                    org.maplibre.android.style.layers.PropertyFactory.lineWidth(
                        org.maplibre.android.style.expressions.Expression.interpolate(
                            org.maplibre.android.style.expressions.Expression.linear(),
                            org.maplibre.android.style.expressions.Expression.zoom(),
                            org.maplibre.android.style.expressions.Expression.stop(10, 5.0f),
                            org.maplibre.android.style.expressions.Expression.stop(15, 6.2f),
                            org.maplibre.android.style.expressions.Expression.stop(18.5, 7.6f),
                            org.maplibre.android.style.expressions.Expression.stop(22, 8.8f)
                        )
                    ),
                    org.maplibre.android.style.layers.PropertyFactory.lineCap(org.maplibre.android.style.layers.Property.LINE_CAP_ROUND),
                    org.maplibre.android.style.layers.PropertyFactory.lineJoin(org.maplibre.android.style.layers.Property.LINE_JOIN_ROUND)
                )
        )
    }

    // Active bus path ALL the way to the user's destination (bold orange with dark navy casing)
    val activePoints = activeBusPath.map { org.maplibre.geojson.Point.fromLngLat(it.longitude, it.latitude) }
    if (activePoints.size >= 2) {
        style.addSource(
            org.maplibre.android.style.sources.GeoJsonSource(
                "pickup-route-active-src",
                org.maplibre.geojson.Feature.fromGeometry(
                    org.maplibre.geojson.LineString.fromLngLats(activePoints)
                )
            )
        )
        style.addLayer(
            org.maplibre.android.style.layers.LineLayer("pickup-route-active-casing", "pickup-route-active-src")
                .withProperties(
                    org.maplibre.android.style.layers.PropertyFactory.lineColor(android.graphics.Color.parseColor("#0B213A")),
                    org.maplibre.android.style.layers.PropertyFactory.lineWidth(
                        org.maplibre.android.style.expressions.Expression.interpolate(
                            org.maplibre.android.style.expressions.Expression.linear(),
                            org.maplibre.android.style.expressions.Expression.zoom(),
                            org.maplibre.android.style.expressions.Expression.stop(10, 13.0f),
                            org.maplibre.android.style.expressions.Expression.stop(15, 18.5f),
                            org.maplibre.android.style.expressions.Expression.stop(18.5, 23.0f),
                            org.maplibre.android.style.expressions.Expression.stop(22, 27.0f)
                        )
                    ),
                    org.maplibre.android.style.layers.PropertyFactory.lineCap(org.maplibre.android.style.layers.Property.LINE_CAP_ROUND),
                    org.maplibre.android.style.layers.PropertyFactory.lineJoin(org.maplibre.android.style.layers.Property.LINE_JOIN_ROUND)
                )
        )
        style.addLayer(
            org.maplibre.android.style.layers.LineLayer("pickup-route-active-lyr", "pickup-route-active-src")
                .withProperties(
                    org.maplibre.android.style.layers.PropertyFactory.lineColor(android.graphics.Color.parseColor("#FF5A00")),
                    org.maplibre.android.style.layers.PropertyFactory.lineWidth(
                        org.maplibre.android.style.expressions.Expression.interpolate(
                            org.maplibre.android.style.expressions.Expression.linear(),
                            org.maplibre.android.style.expressions.Expression.zoom(),
                            org.maplibre.android.style.expressions.Expression.stop(10, 9.0f),
                            org.maplibre.android.style.expressions.Expression.stop(15, 13.5f),
                            org.maplibre.android.style.expressions.Expression.stop(18.5, 17.5f),
                            org.maplibre.android.style.expressions.Expression.stop(22, 21.0f)
                        )
                    ),
                    org.maplibre.android.style.layers.PropertyFactory.lineCap(org.maplibre.android.style.layers.Property.LINE_CAP_ROUND),
                    org.maplibre.android.style.layers.PropertyFactory.lineJoin(org.maplibre.android.style.layers.Property.LINE_JOIN_ROUND)
                )
        )
    }

    // Stop markers snapped cleanly onto the drawn highway centerline
    val fullPath = activeBusPath.ifEmpty { stopCoords }
    val stopFeatures = segmentStops.mapIndexed { idx, s ->
        val raw = stopCoords[idx]
        val snapped = if (fullPath.size >= 2 && s.id !in passedIds) {
            val nearest = fullPath[nearestPolyIndex(raw, fullPath)]
            if (approxDistanceMeters(raw, nearest) < 1200.0) nearest else raw
        } else {
            raw
        }
        val isDest = idx == segmentStops.lastIndex
        val isPassed = s.id in passedIds
        val displayName = when {
            isDest -> "${s.name} (Dest)"
            com.blinkbus.app.data.mock.normalizeStopQuery(s.name) == "udaipur" -> "Udaipur Bus Stand (Udiapole)"
            else -> s.name
        }
        org.maplibre.geojson.Feature.fromGeometry(
            org.maplibre.geojson.Point.fromLngLat(snapped.longitude, snapped.latitude)
        ).apply {
            addStringProperty("name", displayName)
            addStringProperty("color", if (isDest) "#FF5A00" else if (isPassed) "#9AA9B8" else "#0B213A")
        }
    }
    style.addSource(
        org.maplibre.android.style.sources.GeoJsonSource(
            "pickup-stops-src",
            org.maplibre.geojson.FeatureCollection.fromFeatures(stopFeatures)
        )
    )
    style.addLayer(
        org.maplibre.android.style.layers.CircleLayer("pickup-stops-circle", "pickup-stops-src")
            .withProperties(
                org.maplibre.android.style.layers.PropertyFactory.circleRadius(7f),
                org.maplibre.android.style.layers.PropertyFactory.circleColor(android.graphics.Color.WHITE),
                org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth(3.4f),
                org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor(org.maplibre.android.style.expressions.Expression.get("color"))
            )
    )
    style.addLayer(
        org.maplibre.android.style.layers.SymbolLayer("pickup-stops-label", "pickup-stops-src")
            .withProperties(
                org.maplibre.android.style.layers.PropertyFactory.textField(org.maplibre.android.style.expressions.Expression.get("name")),
                org.maplibre.android.style.layers.PropertyFactory.textSize(12.5f),
                org.maplibre.android.style.layers.PropertyFactory.textColor(android.graphics.Color.parseColor("#FFFFFF")),
                org.maplibre.android.style.layers.PropertyFactory.textHaloColor(android.graphics.Color.parseColor("#0B213A")),
                org.maplibre.android.style.layers.PropertyFactory.textHaloWidth(2.6f),
                org.maplibre.android.style.layers.PropertyFactory.textOffset(arrayOf(0f, 1.45f)),
                org.maplibre.android.style.layers.PropertyFactory.textAllowOverlap(true)
            )
    )
}

private enum class NotifyButtonState {
    IDLE,
    SENDING,
    NOTIFIED,
    CHANGE
}

private fun updateConfirmedPickupPin(
    style: org.maplibre.android.maps.Style,
    latLng: org.maplibre.android.geometry.LatLng?
) {
    val srcId = "confirmed-pickup-pin-src"
    val haloId = "confirmed-pickup-pin-halo"
    val outerId = "confirmed-pickup-pin-outer"
    val coreId = "confirmed-pickup-pin-core"
    val labelId = "confirmed-pickup-pin-label"

    if (latLng == null) {
        listOf(labelId, coreId, outerId, haloId).forEach { style.removeLayer(it) }
        style.removeSource(srcId)
        return
    }

    val point = org.maplibre.geojson.Point.fromLngLat(latLng.longitude, latLng.latitude)
    val feature = org.maplibre.geojson.Feature.fromGeometry(point)
    val existing = style.getSourceAs<org.maplibre.android.style.sources.GeoJsonSource>(srcId)
    if (existing != null) {
        existing.setGeoJson(feature)
        return
    }

    style.addSource(org.maplibre.android.style.sources.GeoJsonSource(srcId, feature))
    style.addLayer(
        org.maplibre.android.style.layers.CircleLayer(haloId, srcId)
            .withProperties(
                org.maplibre.android.style.layers.PropertyFactory.circleRadius(18f),
                org.maplibre.android.style.layers.PropertyFactory.circleColor(android.graphics.Color.parseColor("#10B981")),
                org.maplibre.android.style.layers.PropertyFactory.circleOpacity(0.24f)
            )
    )
    style.addLayer(
        org.maplibre.android.style.layers.CircleLayer(outerId, srcId)
            .withProperties(
                org.maplibre.android.style.layers.PropertyFactory.circleRadius(10.5f),
                org.maplibre.android.style.layers.PropertyFactory.circleColor(android.graphics.Color.WHITE)
            )
    )
    style.addLayer(
        org.maplibre.android.style.layers.CircleLayer(coreId, srcId)
            .withProperties(
                org.maplibre.android.style.layers.PropertyFactory.circleRadius(7.5f),
                org.maplibre.android.style.layers.PropertyFactory.circleColor(android.graphics.Color.parseColor("#10B981")),
                org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth(2.2f),
                org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor(android.graphics.Color.parseColor("#0B213A"))
            )
    )
    style.addLayer(
        org.maplibre.android.style.layers.SymbolLayer(labelId, srcId)
            .withProperties(
                org.maplibre.android.style.layers.PropertyFactory.textField("Your pickup"),
                org.maplibre.android.style.layers.PropertyFactory.textSize(12f),
                org.maplibre.android.style.layers.PropertyFactory.textColor(android.graphics.Color.WHITE),
                org.maplibre.android.style.layers.PropertyFactory.textHaloColor(android.graphics.Color.parseColor("#0B213A")),
                org.maplibre.android.style.layers.PropertyFactory.textHaloWidth(2.4f),
                org.maplibre.android.style.layers.PropertyFactory.textOffset(arrayOf(0f, -1.75f)),
                org.maplibre.android.style.layers.PropertyFactory.textAllowOverlap(true)
            )
    )
}

@Composable
fun PickupNotificationScreen(
    busId: String,
    userFrom: String = "",
    userTo: String = "",
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val buses by MockRepository.buses.collectAsState()
    val bus = buses.find { it.id == busId } ?: buses.first()

    val matchedSegment = remember(bus, userFrom, userTo) {
        if (userFrom.isNotBlank() || userTo.isNotBlank()) bus.matchSegment(userFrom, userTo) else null
    }
    val segmentStops = remember(bus.stops, matchedSegment) {
        if (matchedSegment != null) {
            val fromIdx = bus.stops.indexOfFirst { it.id == matchedSegment.fromStop.id }.coerceAtLeast(0)
            val toIdx = bus.stops.indexOfLast { it.id == matchedSegment.toStop.id }
                .takeIf { it >= fromIdx } ?: bus.stops.lastIndex
            bus.stops.subList(fromIdx, toIdx + 1)
        } else {
            bus.stops
        }
    }
    val stopCoords = remember(segmentStops) { segmentStops.map { stopLatLng(it) } }

    // Track real local time so departed stops are excluded from the pickup corridor
    var nowMinutes by remember {
        val now = LocalTime.now()
        mutableIntStateOf(now.hour * 60 + now.minute)
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            val now = LocalTime.now()
            val updated = now.hour * 60 + now.minute
            if (updated != nowMinutes) nowMinutes = updated
        }
    }

    val liveStatus = remember(bus, nowMinutes) { bus.computeLiveTripStatus(nowMinutes) }
    val monoMins = remember(segmentStops) {
        val list = mutableListOf<Int>()
        for (s in segmentStops) {
            val raw = parseMinutesOfDay(s.scheduledTime) ?: if (list.isNotEmpty()) list.last() + 15 else 0
            var m = raw
            if (list.isNotEmpty()) {
                while (m < list.last()) m += 1440
            }
            list.add(m)
        }
        list
    }
    val passedIds = remember(liveStatus) {
        liveStatus.stopStatuses
            .filter { it.state == StopTimelineState.COMPLETED }
            .map { it.stop.id }
            .toSet()
    }
    val lastBoardingIdx = (segmentStops.lastIndex - 1).coerceAtLeast(0)
    val firstSelectableIdx = remember(segmentStops, passedIds, lastBoardingIdx) {
        segmentStops.indexOfFirst { it.id !in passedIds }.takeIf { it in 0..lastBoardingIdx } ?: 0
    }
    val hasUpcomingPickup = remember(segmentStops, passedIds) {
        segmentStops.dropLast(1).any { it.id !in passedIds }
    }

    var isDragging by remember { mutableStateOf(false) }
    var isSatellite by remember { mutableStateOf(false) }
    var landmarkNote by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var mapRef by remember { mutableStateOf<org.maplibre.android.maps.MapLibreMap?>(null) }

    // Fetch clean highway geometry ALL the way from user origin to user destination (never stops early at Bhatewar!)
    var fullRoadCoords by remember(stopCoords) { mutableStateOf(stopCoords) }
    LaunchedEffect(bus.id, segmentStops, stopCoords) {
        val anchors = highwayAnchorWaypoints(bus, segmentStops, stopCoords)
        fullRoadCoords = fetchOsrmRoadGeometry(anchors)
    }

    // Split dense highway geometry into: already-passed (grey) and active upcoming path all the way to destination (orange)
    val splitIndex = remember(fullRoadCoords, stopCoords, firstSelectableIdx) {
        if (firstSelectableIdx <= 0 || fullRoadCoords.size < 2) 0
        else nearestPolyIndex(stopCoords[firstSelectableIdx], fullRoadCoords)
    }
    val passedRoadCoords = remember(fullRoadCoords, splitIndex) {
        if (splitIndex > 0) fullRoadCoords.subList(0, (splitIndex + 1).coerceAtMost(fullRoadCoords.size))
        else emptyList()
    }
    val activeBusPath = remember(fullRoadCoords, splitIndex) {
        if (fullRoadCoords.size < 2) fullRoadCoords
        else fullRoadCoords.subList(splitIndex.coerceIn(0, (fullRoadCoords.size - 2).coerceAtLeast(0)), fullRoadCoords.size)
    }

    var currentPinTarget by remember(stopCoords, firstSelectableIdx) {
        mutableStateOf(stopCoords.getOrElse(firstSelectableIdx) { org.maplibre.android.geometry.LatLng(24.57581, 73.70090) })
    }
    var snappedPickup by remember(segmentStops, stopCoords, monoMins, firstSelectableIdx, activeBusPath) {
        mutableStateOf(
            validatePinOnOrangeRoute(
                target = currentPinTarget,
                eligibleRoad = activeBusPath,
                stops = segmentStops,
                coords = stopCoords,
                monoMins = monoMins,
                firstSelectableIdx = firstSelectableIdx,
                lastSelectableIdx = segmentStops.lastIndex.coerceAtLeast(0),
                mapZoom = 12.2
            )
        )
    }

    // Re-apply polyline & markers whenever OSRM geometry or live passed stops update
    LaunchedEffect(mapRef, passedRoadCoords, activeBusPath, passedIds) {
        val map = mapRef ?: return@LaunchedEffect
        val style = map.style
        if (style != null && style.isFullyLoaded) {
            applyPickupRouteLayers(style, passedRoadCoords, activeBusPath, segmentStops, stopCoords, passedIds)
        }
    }

    var notifyState by remember { mutableStateOf(NotifyButtonState.IDLE) }
    var confirmedPickup by remember { mutableStateOf<SnappedPickupInfo?>(null) }
    var pendingConfirmPickup by remember { mutableStateOf<SnappedPickupInfo?>(null) }
    var showConfirmNotifyDialog by remember { mutableStateOf(false) }
    var showConfirmChangeDialog by remember { mutableStateOf(false) }

    // Switch cleanly between OpenFreeMap vector tiles and HD Satellite Hybrid (Esri Imagery + OpenFreeMap vector text)
    LaunchedEffect(mapRef, isSatellite) {
        val map = mapRef ?: return@LaunchedEffect
        val builder = if (isSatellite) {
            org.maplibre.android.maps.Style.Builder().fromJson(com.blinkbus.app.ui.common.MapStyles.SATELLITE_JSON)
        } else {
            org.maplibre.android.maps.Style.Builder().fromUri(com.blinkbus.app.ui.common.MapStyles.LIBERTY)
        }
        map.setStyle(builder) { style ->
            applyPickupRouteLayers(style, passedRoadCoords, activeBusPath, segmentStops, stopCoords, passedIds)
            updateConfirmedPickupPin(style, confirmedPickup?.latLng)
        }
    }

    LaunchedEffect(notifyState) {
        when (notifyState) {
            NotifyButtonState.SENDING -> {
                delay(2500L)
                confirmedPickup = pendingConfirmPickup ?: snappedPickup
                notifyState = NotifyButtonState.NOTIFIED
            }
            NotifyButtonState.NOTIFIED -> {
                delay(3500L)
                notifyState = NotifyButtonState.CHANGE
            }
            else -> Unit
        }
    }

    // Keep confirmed pickup pin synced on the map across style changes / satellite toggles
    LaunchedEffect(mapRef, confirmedPickup, isSatellite) {
        val style = mapRef?.style ?: return@LaunchedEffect
        if (style.isFullyLoaded) {
            updateConfirmedPickupPin(style, confirmedPickup?.latLng)
        }
    }

    val accentOrange = Color(0xFFD96413)
    val mutedSlate = Color(0xFF5F7185)
    val pinLiftDp by animateDpAsState(
        targetValue = if (isDragging) (-10).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "pin_lift"
    )

    // Use TextureView mode so MapLibre scales, clips, and fades smoothly inside Compose screen exit & back transitions
    val mapView = remember {
        val options = org.maplibre.android.maps.MapLibreMapOptions.createFromAttributes(context)
            .textureMode(true)
        org.maplibre.android.maps.MapView(context, options).apply { onCreate(null) }
    }
    DisposableEffect(lifecycleOwner, mapView) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> mapView.onStart()
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> mapView.onResume()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(obs)
            mapView.onDestroy()
        }
    }

    // Center camera helper
    fun focusLatLng(target: org.maplibre.android.geometry.LatLng, zoom: Double = 12.6) {
        mapRef?.animateCamera(
            org.maplibre.android.camera.CameraUpdateFactory.newCameraPosition(
                org.maplibre.android.camera.CameraPosition.Builder()
                    .target(target)
                    .zoom(zoom)
                    .build()
            ),
            450
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFEBF0F5))) {
        // Full-screen interactive MapLibre map
        androidx.compose.ui.viewinterop.AndroidView(
            factory = {
                mapView.getMapAsync { map ->
                    mapRef = map
                    map.setMinZoomPreference(8.5)
                    map.setMaxZoomPreference(20.0)
                    map.uiSettings.isRotateGesturesEnabled = true
                    map.uiSettings.isTiltGesturesEnabled = false
                    map.uiSettings.isCompassEnabled = false
                    map.uiSettings.isAttributionEnabled = false
                    map.uiSettings.isLogoEnabled = false

                    val initial = stopCoords.getOrElse(firstSelectableIdx) {
                        org.maplibre.android.geometry.LatLng(24.57581, 73.70090)
                    }
                    map.cameraPosition = org.maplibre.android.camera.CameraPosition.Builder()
                        .target(initial)
                        .zoom(11.6)
                        .build()

                    val initialStyle = if (isSatellite) {
                        org.maplibre.android.maps.Style.Builder().fromJson(com.blinkbus.app.ui.common.MapStyles.SATELLITE_JSON)
                    } else {
                        org.maplibre.android.maps.Style.Builder().fromUri(com.blinkbus.app.ui.common.MapStyles.LIBERTY)
                    }
                    map.setStyle(initialStyle) { style ->
                        applyPickupRouteLayers(style, passedRoadCoords, activeBusPath, segmentStops, stopCoords, passedIds)
                    }

                    map.addOnCameraMoveStartedListener {
                        isDragging = true
                        // Clear any previous submit-time error as soon as the user adjusts the pin
                        validationError = null
                    }
                    map.addOnCameraIdleListener {
                        isDragging = false
                        val center = map.cameraPosition.target ?: return@addOnCameraIdleListener
                        currentPinTarget = center
                        // Do NOT show real-time validation errors while panning — validate strictly on button tap
                        val info = validatePinOnOrangeRoute(
                            target = center,
                            eligibleRoad = activeBusPath,
                            stops = segmentStops,
                            coords = stopCoords,
                            monoMins = monoMins,
                            firstSelectableIdx = firstSelectableIdx,
                            lastSelectableIdx = segmentStops.lastIndex.coerceAtLeast(0),
                            mapZoom = map.cameraPosition.zoom
                        )
                        snappedPickup = info
                    }
                }
                mapView
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 220.dp)
        )

        // Center pickup pin overlay (hidden once a pin is confirmed and dropped on the map)
        val pinColor = if (validationError != null) StatusRed else accentOrange
        if (confirmedPickup == null) Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 220.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Pin head + stem
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .graphicsLayer { translationY = pinLiftDp.toPx() }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(pinColor)
                                .border(3.dp, PureWhite, CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(14.dp)
                                .background(pinColor)
                        )
                    }
                }
            }
            // Tiny ground shadow dot directly under the pin tip
            Box(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .size(if (isDragging) 10.dp else 7.dp)
                    .clip(CircleShape)
                    .background(MidnightNavy.copy(alpha = if (isDragging) 0.25f else 0.45f))
            )
        }

        // Top floating header bar (Back button + title pill + recenter & satellite toggle column)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = PureWhite,
                shadowElevation = 4.dp,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MidnightNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = PureWhite,
                shadowElevation = 4.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text(
                        text = "Drop pickup pin",
                        color = MidnightNavy,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "Bus ${bus.busNumber} • Move map to place",
                        color = mutedSlate,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    onClick = {
                        validationError = null
                        focusLatLng(stopCoords.getOrElse(firstSelectableIdx) { org.maplibre.android.geometry.LatLng(24.57581, 73.70090) }, zoom = 12.6)
                    },
                    shape = CircleShape,
                    color = PureWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Recenter on route",
                            tint = MidnightNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                // Satellite view toggle right below the current location button
                Surface(
                    onClick = { isSatellite = !isSatellite },
                    shape = CircleShape,
                    color = if (isSatellite) accentOrange else PureWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = "Toggle satellite view",
                            tint = if (isSatellite) PureWhite else MidnightNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Fixed rounded-top bottom confirmation sheet
        Surface(
            color = PureWhite,
            shadowElevation = 14.dp,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .animateContentSize()
            ) {
                Text(
                    text = when {
                        !hasUpcomingPickup -> "No upcoming pickup spots"
                        validationError != null -> "Invalid pickup location"
                        else -> snappedPickup.title
                    },
                    color = if (!hasUpcomingPickup || validationError != null) StatusRed else MidnightNavy,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.3).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = when {
                        !hasUpcomingPickup -> "This bus has already passed your boarding stops"
                        validationError != null -> validationError!!
                        else -> "Est. arrival ${snappedPickup.formattedDueTime} • ${String.format(Locale.US, "%.4f, %.4f", currentPinTarget.latitude, currentPinTarget.longitude)}"
                    },
                    color = if (validationError != null) StatusRed else mutedSlate,
                    fontSize = 12.5.sp,
                    fontWeight = if (validationError != null) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (hasUpcomingPickup) {
                    Spacer(Modifier.height(10.dp))
                    // Quick jump chips to upcoming stops (excludes destination and passed stops)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        segmentStops.forEachIndexed { idx, stop ->
                            if (idx < segmentStops.lastIndex && stop.id !in passedIds) {
                                Surface(
                                    onClick = { focusLatLng(stopCoords[idx], zoom = 13.6) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = CloudGrey,
                                    border = BorderStroke(1.dp, Color(0xFFDCE4EC))
                                ) {
                                    Text(
                                        text = stop.name,
                                        color = MidnightNavy,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = landmarkNote,
                        onValueChange = { landmarkNote = it },
                        placeholder = { Text("Landmark note (optional)", fontSize = 13.sp, color = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(14.dp))
                val buttonBg by animateColorAsState(
                    targetValue = when {
                        !hasUpcomingPickup -> Color(0xFFD5DDE5)
                        notifyState == NotifyButtonState.NOTIFIED -> StatusGreen
                        notifyState == NotifyButtonState.CHANGE -> MidnightNavy
                        else -> accentOrange
                    },
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                    label = "notify_btn_bg"
                )
                Surface(
                    onClick = {
                        if (!hasUpcomingPickup) return@Surface
                        if (notifyState == NotifyButtonState.CHANGE) {
                            showConfirmChangeDialog = true
                            return@Surface
                        }
                        if (notifyState != NotifyButtonState.IDLE) return@Surface

                        val map = mapRef
                        val target = map?.cameraPosition?.target ?: currentPinTarget
                        val zoom = map?.cameraPosition?.zoom ?: 15.0
                        // Match validation half-width exactly to the thicker filled orange line at the current zoom
                        val halfWidthDp = (4.5 + ((zoom - 10.0).coerceIn(0.0, 12.0) * 0.5))
                        val metersPerPx = (156_543.03392 * kotlin.math.cos(Math.toRadians(target.latitude))) /
                            Math.pow(2.0, zoom)
                        val strictAllowedMeters = (metersPerPx * halfWidthDp).coerceIn(5.0, 85.0)

                        // Strictly validate ONLY against THIS bus's filled orange line (ignores base-map roads!)
                        val check = validatePinOnOrangeRoute(
                            target = target,
                            eligibleRoad = activeBusPath,
                            stops = segmentStops,
                            coords = stopCoords,
                            monoMins = monoMins,
                            firstSelectableIdx = firstSelectableIdx,
                            lastSelectableIdx = segmentStops.lastIndex.coerceAtLeast(0),
                            mapZoom = zoom
                        )
                        val destCoord = stopCoords.lastOrNull()
                        val distToDest = destCoord?.let { approxDistanceMeters(target, it) } ?: Double.MAX_VALUE
                        when {
                            check.distanceFromRouteMeters > strictAllowedMeters -> {
                                validationError = "Place the pin directly on the orange filled route line (${formatOffRouteDistance(check.distanceFromRouteMeters)} off)."
                            }
                            distToDest <= 180.0 -> {
                                validationError = "Pickup cannot be set at your destination (${segmentStops.last().name})."
                            }
                            else -> {
                                validationError = null
                                snappedPickup = check
                                pendingConfirmPickup = check.copy(latLng = target)
                                showConfirmNotifyDialog = true
                            }
                        }
                    },
                    enabled = hasUpcomingPickup,
                    shape = RoundedCornerShape(14.dp),
                    color = buttonBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        androidx.compose.animation.AnimatedContent(
                            targetState = notifyState,
                            transitionSpec = {
                                (fadeIn(tween(220)) + scaleIn(initialScale = 0.85f, animationSpec = tween(220)))
                                    .togetherWith(fadeOut(tween(160)) + scaleOut(targetScale = 0.85f, animationSpec = tween(160)))
                            },
                            label = "notify_btn_content"
                        ) { state ->
                            when (state) {
                                NotifyButtonState.IDLE -> {
                                    Text(
                                        text = "Notify conductor",
                                        color = if (hasUpcomingPickup) PureWhite else Color(0xFF8392A2),
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                NotifyButtonState.SENDING -> {
                                    CircularProgressIndicator(
                                        color = PureWhite,
                                        strokeWidth = 2.6.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                NotifyButtonState.NOTIFIED -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Conductor notified!",
                                            color = PureWhite,
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                NotifyButtonState.CHANGE -> {
                                    Text(
                                        text = "Change pickup point",
                                        color = PureWhite,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // First confirmation popup: confirm dropping pin & notifying the conductor
        if (showConfirmNotifyDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmNotifyDialog = false },
                containerColor = PureWhite,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = "Confirm pickup location?",
                        color = MidnightNavy,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    val label = pendingConfirmPickup?.title ?: snappedPickup.title
                    Text(
                        text = "You're alerting the conductor of ${bus.busNumber} to stop at $label. Please make sure you'll be waiting at this exact spot.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showConfirmNotifyDialog = false
                            notifyState = NotifyButtonState.SENDING
                        }
                    ) {
                        Text("Notify conductor", color = accentOrange, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmNotifyDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }

        // Second confirmation popup: confirm changing an already-dropped pickup location
        if (showConfirmChangeDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmChangeDialog = false },
                containerColor = PureWhite,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = "Change pickup location?",
                        color = MidnightNavy,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to change your pickup point? Your current pin will be cleared until you notify the conductor again.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showConfirmChangeDialog = false
                            confirmedPickup = null
                            pendingConfirmPickup = null
                            notifyState = NotifyButtonState.IDLE
                            validationError = null
                        }
                    ) {
                        Text("Change location", color = accentOrange, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmChangeDialog = false }) {
                        Text("Keep current", color = TextSecondary)
                    }
                }
            )
        }
    }
}

