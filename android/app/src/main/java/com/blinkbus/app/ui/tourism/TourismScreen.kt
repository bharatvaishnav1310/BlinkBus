package com.blinkbus.app.ui.tourism

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blinkbus.app.R
import com.blinkbus.app.data.mock.BookingKind
import com.blinkbus.app.data.mock.BookingStatus
import com.blinkbus.app.data.mock.DemoBooking
import com.blinkbus.app.data.mock.ItineraryStop
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.data.mock.TourGuide
import com.blinkbus.app.data.mock.TouristDestination
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkChipRow
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkSecondaryButton
import com.blinkbus.app.ui.components.BlinkSectionHeader
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.CollapsibleHeaderContainer
import com.blinkbus.app.ui.components.DemoModePill
import com.blinkbus.app.ui.components.InitialsAvatar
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
import com.blinkbus.app.ui.theme.WarmAmber

@Composable
fun TourismScreen(
    onBack: (() -> Unit)? = null,
    onOpenDestination: (String) -> Unit = {},
    onOpenGuide: (String) -> Unit = {},
    onOpenPlanner: () -> Unit = {},
    onOpenSavedTrips: () -> Unit = {}
) {
    var selectedCity by remember { mutableStateOf("All Cities") }
    val destinations = MockRepository.destinations.filter { selectedCity == "All Cities" || it.city == selectedCity }
    val touristBuses = MockRepository.touristBuses.filter { selectedCity == "All Cities" || it.city == selectedCity }
    val guides = MockRepository.tourGuides.filter { selectedCity == "All Cities" || it.city == selectedCity }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudGrey)
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Left-aligned bold "Explore" heading matching Profile screen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, start = 18.dp, end = 18.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(13.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MidnightNavy, modifier = Modifier.size(19.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = "Explore",
                color = MidnightNavy,
                fontSize = 31.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp,
                modifier = Modifier.padding(start = 2.dp).weight(1f)
            )
            Surface(
                onClick = onOpenSavedTrips,
                shape = RoundedCornerShape(BlinkRadii.Pill),
                color = LightBlueGrey
            ) {
                Text("My Trips", style = MaterialTheme.typography.labelSmall, color = MidnightNavy, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
            }
        }
            BlinkChipRow(
                items = listOf("All Cities", "Udaipur", "Jaipur"),
                selected = selectedCity,
                onSelect = { selectedCity = it },
                contentPadding = PaddingValues(horizontal = 16.dp)
            )

            // Plan Your Tour Hero Card
            Surface(
                onClick = onOpenPlanner,
                shape = RoundedCornerShape(20.dp),
                color = MidnightNavy,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BlinkBadge("AI-Style Planner (Demo)", tone = BadgeTone.TEAL, icon = Icons.Rounded.AutoAwesome)
                    Spacer(Modifier.height(8.dp))
                    Text("Your Perfect Tour Starts Here", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    Spacer(Modifier.height(4.dp))
                    Text("Pick interests, pace & budget for a custom day itinerary.", style = MaterialTheme.typography.bodySmall, color = PureWhite.copy(alpha = 0.8f))
                    Spacer(Modifier.height(12.dp))
                    BlinkPrimaryButton(text = "Plan My Tour", onClick = onOpenPlanner)
                }
            }

            // Tourist Buses (edge-to-edge scrolling)
            BlinkSectionHeader("Tourist Buses", modifier = Modifier.padding(horizontal = 16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                touristBuses.forEach { tb ->
                    val bannerRes = if (tb.city == "Udaipur") R.drawable.dest_city_palace else R.drawable.dest_monsoon_palace
                    BlinkCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.width(260.dp)) {
                        Box(modifier = Modifier.fillMaxWidth().height(108.dp).background(tb.accentColor)) {
                            Image(
                                painter = painterResource(id = bannerRes),
                                contentDescription = tb.tourName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier.fillMaxSize().background(
                                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.55f)))
                                )
                            )
                            Box(modifier = Modifier.padding(10.dp)) {
                                BlinkBadge(tb.duration, tone = BadgeTone.TEAL)
                            }
                            Text(tb.city, color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomStart).padding(10.dp))
                        }
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(tb.tourName, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                            Text("${tb.duration} • Next: ${tb.nextDeparture}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Text("From ₹${tb.price}", style = MaterialTheme.typography.titleSmall, color = MidnightNavy, modifier = Modifier.weight(1f))
                                BlinkBadge("View Tour", tone = BadgeTone.TEAL)
                            }
                        }
                    }
                }
            }

            // Popular Destinations (real Udaipur photos)
            BlinkSectionHeader("Popular Destinations in Udaipur", modifier = Modifier.padding(horizontal = 16.dp))
            destinations.forEach { d ->
                BlinkCard(
                    onClick = { onOpenDestination(d.id) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.width(120.dp).height(118.dp).background(d.accentColor)) {
                            if (d.imageRes != null) {
                                Image(
                                    painter = painterResource(id = d.imageRes),
                                    contentDescription = d.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier.fillMaxSize().background(
                                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)))
                                    )
                                )
                            }
                            Text(
                                d.tag,
                                color = PureWhite,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                            )
                        }
                        Column(modifier = Modifier.padding(12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(d.name, style = MaterialTheme.typography.titleSmall, color = MidnightNavy, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Icon(Icons.Rounded.Star, null, tint = WarmAmber, modifier = Modifier.size(14.dp))
                                Text("${d.rating}", style = MaterialTheme.typography.labelSmall, color = MidnightNavy)
                            }
                            Text("${d.city} • ${d.suggestedDuration}", style = MaterialTheme.typography.labelSmall, color = VibrantTeal)
                            Text(d.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Tour Guides
            BlinkSectionHeader("Tour Guides (Demo Profiles)", modifier = Modifier.padding(horizontal = 16.dp))
            guides.forEach { g ->
                BlinkCard(onClick = { onOpenGuide(g.id) }, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (g.avatarRes != null) {
                            Image(
                                painter = painterResource(id = g.avatarRes),
                                contentDescription = g.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(LightBlueGrey)
                            )
                        } else {
                            InitialsAvatar(g.initials, size = 50.dp, backgroundColor = VibrantTealSoft)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(g.name, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Rounded.Verified, null, tint = VibrantTeal, modifier = Modifier.size(15.dp))
                            }
                            Text("${g.expertise} • ${g.languages.joinToString()}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("₹${g.hourlyPrice}/hr • ★ ${g.rating}", style = MaterialTheme.typography.labelSmall, color = MidnightNavy)
                        }
                        BlinkBadge(if (g.availableToday) "Available" else "Booked", tone = if (g.availableToday) BadgeTone.GREEN else BadgeTone.NEUTRAL)
                    }
                }
            }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DestinationDetailScreen(
    destId: String,
    onBack: () -> Unit,
    onPlanTour: () -> Unit,
    onFindBus: () -> Unit
) {
    val dest = MockRepository.destinations.find { it.id == destId } ?: MockRepository.destinations.first()
    var saved by remember { mutableStateOf(false) }
    val gallery = remember(dest) { dest.galleryRes.ifEmpty { listOfNotNull(dest.imageRes) } }
    var fullScreenIndex by remember { mutableIntStateOf(-1) }
    var selectedHighlight by remember { mutableStateOf<String?>(null) }

    val warmOrange = Color(0xFFF97316)
    val warmCreamBg = Color(0xFFFFF3E4)
    val highlightPillBg = Color(0xFFECF1F7)

    if (fullScreenIndex >= 0 && gallery.isNotEmpty()) {
        FullScreenImageGalleryDialog(
            images = gallery,
            initialIndex = fullScreenIndex,
            title = dest.name,
            onDismiss = { fullScreenIndex = -1 }
        )
    }

    if (selectedHighlight != null) {
        val hlName = selectedHighlight!!
        val hlIndex = dest.highlights.indexOf(hlName).coerceAtLeast(0)
        val hlImage = gallery.getOrNull((hlIndex + 1).coerceAtMost(gallery.lastIndex)) ?: dest.imageRes
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedHighlight = null },
            sheetState = sheetState,
            containerColor = PureWhite,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (hlImage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        Image(
                            painter = painterResource(id = hlImage),
                            contentDescription = hlName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, MidnightNavy.copy(alpha = 0.7f)))
                                )
                        )
                        Surface(
                            shape = RoundedCornerShape(BlinkRadii.Pill),
                            color = WarmAmber,
                            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
                        ) {
                            Text(
                                dest.name,
                                color = MidnightNavy,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(hlName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MidnightNavy)
                    Text(
                        highlightDescriptionFor(hlName, dest.name),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = warmCreamBg,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Schedule, null, tint = warmOrange, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Timing: ${dest.bestTime}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MidnightNavy)
                            Text(dest.entryNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
                Surface(
                    onClick = {
                        selectedHighlight = null
                        onPlanTour()
                    },
                    shape = RoundedCornerShape(28.dp),
                    color = warmOrange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Add to My Tour Plan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = PureWhite)
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp)
        ) {
            // Full-bleed real photo hero extending cleanly behind the transparent status bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(318.dp)
                    .background(dest.accentColor)
            ) {
                if (dest.imageRes != null) {
                    Image(
                        painter = painterResource(id = dest.imageRes),
                        contentDescription = dest.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { if (gallery.isNotEmpty()) fullScreenIndex = 0 }
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.28f),
                                    Color.Transparent,
                                    Color(0xFF0A1D33).copy(alpha = 0.86f)
                                )
                            )
                        )
                )

                // Floating top bar with visible Midnight Navy arrow on crisp Pure White circle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(PureWhite)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MidnightNavy,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = { saved = !saved },
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(PureWhite)
                    ) {
                        Icon(
                            imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (saved) warmOrange else MidnightNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {},
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(PureWhite)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share",
                            tint = MidnightNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Bottom hero title overlay matching reference
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 32.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(BlinkRadii.Pill),
                        color = WarmAmber
                    ) {
                        Text(
                            text = dest.tag,
                            color = MidnightNavy,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(dest.name, style = MaterialTheme.typography.displaySmall, color = PureWhite, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, null, tint = warmOrange, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${dest.city}, Rajasthan", style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.92f))
                    }
                }
            }

            // Clean Pure White Rounded Sheet (cardless editorial layout matching reference!)
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-22).dp)
            ) {
                Column(
                    modifier = Modifier.padding(top = 20.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // 1. Flat 3-column metrics strip with thin subtle vertical dividers (NO cards!)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlatDestStat(Icons.Rounded.Star, "${dest.rating}", "Rating", warmOrange, Modifier.weight(1f))
                        Box(modifier = Modifier.width(1.dp).height(42.dp).background(Color(0xFFE5ECF3)))
                        FlatDestStat(Icons.Outlined.Schedule, dest.suggestedDuration, "Duration", warmOrange, Modifier.weight(1f))
                        Box(modifier = Modifier.width(1.dp).height(42.dp).background(Color(0xFFE5ECF3)))
                        FlatDestStat(Icons.Outlined.WbSunny, dest.bestTime.substringBefore(" –"), "Ideal Start", warmOrange, Modifier.weight(1f))
                    }

                    // 2. Cardless About Section directly on Pure White
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "About ${dest.name}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MidnightNavy
                        )
                        Text(
                            dest.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }

                    // 3. Soft Warm Cream Viewing Window Strip (exact reference callout)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = warmCreamBg,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Schedule, null, tint = warmOrange, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Hours: ${dest.bestTime}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MidnightNavy
                                )
                                Text(
                                    dest.entryNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    // 4. Cardless Top Highlights Section with "See All ->" link
                    if (dest.highlights.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Top Highlights",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MidnightNavy,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "See All →",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = warmOrange,
                                    modifier = Modifier.clickable(onClick = onPlanTour)
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                dest.highlights.forEach { h ->
                                    Surface(
                                        onClick = { selectedHighlight = h },
                                        shape = RoundedCornerShape(BlinkRadii.Pill),
                                        color = highlightPillBg
                                    ) {
                                        Text(
                                            h,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MidnightNavy,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Edge-to-Edge Images Strip (18 real photos, tap for full-screen zoomable lightbox!)
                    if (gallery.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "Images (${gallery.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MidnightNavy,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(gallery) { idx, resId ->
                                    Surface(
                                        onClick = { fullScreenIndex = idx },
                                        shape = RoundedCornerShape(14.dp),
                                        shadowElevation = 1.dp,
                                        modifier = Modifier.width(142.dp).height(100.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = resId),
                                            contentDescription = "${dest.name} photo ${idx + 1}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Pill Buttons — NO separate bottom white canvas bar!
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onFindBus,
                shape = RoundedCornerShape(28.dp),
                color = PureWhite,
                shadowElevation = 8.dp,
                border = BorderStroke(1.3.dp, warmOrange.copy(alpha = 0.8f)),
                modifier = Modifier.weight(0.42f).height(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Find Bus", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MidnightNavy)
                }
            }
            Surface(
                onClick = onPlanTour,
                shape = RoundedCornerShape(28.dp),
                color = warmOrange,
                shadowElevation = 8.dp,
                modifier = Modifier.weight(0.58f).height(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Plan This Stop", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = PureWhite)
                }
            }
        }
    }
}

private fun highlightDescriptionFor(highlight: String, place: String): String = when (highlight) {
    "Crystal Gallery" -> "Located inside Fateh Prakash Palace within the City Palace complex, showcasing a rare royal collection of Osler crystal furniture, chandeliers, and tableware. Note: closes around 06:30 PM."
    "Moti Chowk Murals" -> "Ornate courtyard famed for delicate traditional Mewar murals, mirror-work inlays, and painted arches reflecting centuries of royal artistry."
    "Panoramic Terrace" -> "Sweeping upper terrace overlooking Lake Pichola, Jag Mandir, and the whitewashed lanes of old Udaipur."
    "Museum" -> "Multi-gallery royal museum exhibiting historic weaponry, ceremonial textiles, miniature paintings, and preserved palace chambers."
    "Lake Pichola Views" -> "Iconic lakeside panorama framed by the Aravalli hills, marble ghats, and warm golden-hour reflections on the water."
    "Marble Courtyards" -> "Quiet sculpted pavilions and lily ponds crafted in luminous white Makrana marble."
    "Sunset Boat Ride" -> "Relaxing evening boat loop departing from Rameshwar Ghat or Bansi Ghat with uninterrupted views of the island palaces."
    "Lotus Pools" -> "Serene marble-rimmed pools filled with blooming lotuses, shaded by lush heritage trees."
    "Marble Fountains" -> "Signature rainwater-fed fountains sculpted around elephants and ornate kiosks throughout Saheliyon-ki-Bari."
    "Quiet Trails" -> "Gentle paved garden walkways ideal for peaceful morning strolls and photography."
    "Botanical Shade" -> "Mature canopy trees and flowering bougainvillea offering cool comfort even on warm afternoons."
    "Aravalli Views" -> "High-altitude 360° vistas stretching across the Aravalli mountain range from Bansdara Peak."
    "Fateh Sagar Panorama" -> "Dramatic aerial perspective of Fateh Sagar Lake and Udaipur's sparkling city lights toward dusk."
    "Sunset Point" -> "Udaipur's most celebrated hilltop viewpoint as the sun dips behind the western hills. Arrive before 05:00 PM."
    "Wildlife Sanctuary" -> "Forested sanctuary surrounding the palace ascent, home to deer, peacocks, and native Aravalli birdlife."
    else -> "A signature highlight inside $place, well worth setting aside dedicated time to explore and photograph."
}

@Composable
private fun FlatDestStat(
    icon: ImageVector,
    value: String,
    label: String,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MidnightNavy, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

/**
 * Complete full-screen image viewer supporting BOTH pinch-to-zoom AND double-tap to zoom in/out.
 * Automatically locks pager swipe while zoomed so panning across the zoomed photo feels buttery.
 */
@Composable
private fun FullScreenImageGalleryDialog(
    images: List<Int>,
    initialIndex: Int,
    title: String,
    onDismiss: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, images.lastIndex), pageCount = { images.size })
    var isCurrentZoomed by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isCurrentZoomed,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                var scale by remember(page) { mutableFloatStateOf(1f) }
                var offsetX by remember(page) { mutableFloatStateOf(0f) }
                var offsetY by remember(page) { mutableFloatStateOf(0f) }
                val animatedScale by animateFloatAsState(
                    targetValue = scale,
                    animationSpec = tween(180),
                    label = "zoom_scale_$page"
                )

                // Keep pager lock in sync with active page zoom state
                if (pagerState.currentPage == page) {
                    isCurrentZoomed = scale > 1.02f
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1.2f) {
                                        scale = 1f
                                        offsetX = 0f
                                        offsetY = 0f
                                    } else {
                                        scale = 2.6f
                                    }
                                }
                            )
                        }
                        .pointerInput(page) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 4f)
                                if (nextScale <= 1.02f) {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    val maxX = (size.width * (nextScale - 1f)) / 2f
                                    val maxY = (size.height * (nextScale - 1f)) / 2f
                                    scale = nextScale
                                    offsetX = (offsetX + pan.x).coerceIn(-maxX, maxX)
                                    offsetY = (offsetY + pan.y).coerceIn(-maxY, maxY)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = images[page]),
                        contentDescription = "$title photo ${page + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = animatedScale
                                scaleY = animatedScale
                                translationX = offsetX
                                translationY = offsetY
                            }
                    )
                }
            }

            // Minimal translucent overlay header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    Text("${pagerState.currentPage + 1} / ${images.size} • Double-tap or pinch to zoom", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.72f))
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Rounded.Close, "Close", tint = PureWhite, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TourPlannerScreen(onBack: () -> Unit) {
    val allInterests = listOf("Historical Places", "Architecture", "Nature", "Adventure", "Shopping", "Food", "Museums", "Photography")
    var selectedInterests by remember { mutableStateOf(setOf("Architecture", "Nature", "Food")) }
    var destination by remember { mutableStateOf("Udaipur") }
    var itinerary by remember { mutableStateOf<List<ItineraryStop>?>(null) }
    var saved by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "Tour Planner", subtitle = "Custom sample itinerary", onBack = onBack, trailing = { DemoModePill() })
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BlinkCard {
                Text("Destination", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(8.dp))
                BlinkChipRow(listOf("Udaipur", "Jaipur"), destination, { destination = it })
                Spacer(Modifier.height(14.dp))
                Text("Interests", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    allInterests.forEach { chip ->
                        val sel = chip in selectedInterests
                        Surface(
                            onClick = { selectedInterests = if (sel) selectedInterests - chip else selectedInterests + chip },
                            shape = RoundedCornerShape(BlinkRadii.Pill),
                            color = if (sel) VibrantTeal else LightBlueGrey
                        ) {
                            Text(chip, style = MaterialTheme.typography.labelSmall, color = if (sel) PureWhite else MidnightNavy, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                BlinkPrimaryButton(
                    text = "Generate Itinerary",
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = { itinerary = MockRepository.generateItinerary(destination, selectedInterests); saved = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            itinerary?.let { stops ->
                BlinkSectionHeader("Suggested Schedule ($destination)")
                stops.forEachIndexed { idx, s ->
                    BlinkCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(s.accentColor))
                            Spacer(Modifier.width(8.dp))
                            Text(s.time, style = MaterialTheme.typography.labelMedium, color = VibrantTeal)
                            Spacer(Modifier.weight(1f))
                            Text(s.durationLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(s.placeName, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                        Text(s.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        if (idx > 0) Text("${s.distanceFromPrev} from previous • ~${s.travelTime}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
                BlinkPrimaryButton(
                    text = if (saved) "Itinerary Saved" else "Save Itinerary",
                    enabled = !saved,
                    onClick = { MockRepository.saveItinerary("$destination Custom Plan (${selectedInterests.take(2).joinToString()})"); saved = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private val GuidePageBg = Color(0xFFF3F6F9)
private val GuideTeal = Color(0xFF006B68)
private val GuideMintBg = Color(0xFFEAF5F3)
private val GuideMintBorder = Color(0xFFD2E8E4)
private val GuideAmber = Color(0xFFD98A16)
private val GuideCreamBg = Color(0xFFFFF6E8)
private val GuideCreamBorder = Color(0xFFF4DEC0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuideProfileScreen(guideId: String, onBack: () -> Unit) {
    val guide = MockRepository.tourGuides.find { it.id == guideId } ?: MockRepository.tourGuides.first()
    var booked by remember { mutableStateOf(false) }
    var favorite by remember { mutableStateOf(false) }

    LaunchedEffect(booked) {
        if (booked) {
            delay(4000L)
            booked = false
        }
    }
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val statusBarHeightPx = with(density) { WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx() }
    val photoTopOffsetPx = statusBarHeightPx + with(density) { 66.dp.toPx() }
    val photoHeightPx = with(density) { 368.dp.toPx() }

    val guideBitmap: Bitmap? = remember(guide.avatarRes) {
        guide.avatarRes?.let { resId ->
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                BitmapFactory.decodeResource(context.resources, resId, opts)
            }.getOrNull()
        }
    }

    // Dynamically pick dark or white status bar icons based on the luminance of whatever sits behind the status bar
    val useLightStatusBarIcons by remember(guideBitmap, photoTopOffsetPx, photoHeightPx, statusBarHeightPx) {
        derivedStateOf {
            val scrollY = scrollState.value.toFloat()
            val sampleY = scrollY + statusBarHeightPx * 0.5f
            val inPhoto = sampleY in photoTopOffsetPx..(photoTopOffsetPx + photoHeightPx)
            if (!inPhoto) {
                // Cloud Grey top area or Pure White sheet below -> dark icons
                true
            } else {
                val fracY = ((sampleY - photoTopOffsetPx) / photoHeightPx).coerceIn(0f, 1f)
                val bmp = guideBitmap
                val rawLum = if (bmp != null && bmp.width > 0 && bmp.height > 0) {
                    val py = (fracY * (bmp.height - 1)).toInt().coerceIn(0, bmp.height - 1)
                    var sum = 0.0
                    val samples = 16
                    for (i in 0 until samples) {
                        val px = ((i + 0.5f) / samples * bmp.width).toInt().coerceIn(0, bmp.width - 1)
                        val c = bmp.getPixel(px, py)
                        val r = android.graphics.Color.red(c) / 255.0
                        val g = android.graphics.Color.green(c) / 255.0
                        val b = android.graphics.Color.blue(c) / 255.0
                        sum += 0.299 * r + 0.587 * g + 0.114 * b
                    }
                    (sum / samples).toFloat()
                } else {
                    0.15f
                }
                // Account for the Midnight Navy bottom gradient scrim applied over the lower half of the photo
                val scrimAlpha = when {
                    fracY <= 0.50f -> 0f
                    fracY <= 0.76f -> (fracY - 0.50f) / 0.26f * 0.45f
                    else -> 0.45f + (fracY - 0.76f) / 0.24f * 0.41f
                }
                val effectiveLum = rawLum * (1f - scrimAlpha) + 0.12f * scrimAlpha
                effectiveLum >= 0.55f
            }
        }
    }

    DisposableEffect(view, useLightStatusBarIcons) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = useLightStatusBarIcons
        onDispose {
            if (previous != null) {
                controller.isAppearanceLightStatusBars = previous
            }
        }
    }

    val specialities = remember(guide.expertise) {
        guide.expertise
            .split(",", "&", "•", "/")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf(guide.expertise) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GuidePageBg)
    ) {
        // Scrollable body — white sheet extends all the way to the bottom with no abrupt edge
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Reserve space so the hero photo starts neatly below the floating top buttons
            Spacer(
                modifier = Modifier
                    .statusBarsPadding()
                    .height(66.dp)
            )

            // Rounded-rectangle hero photo card with ONLY the name in the bottom row
            Surface(
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 6.dp,
                color = MidnightNavy,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(368.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (guide.avatarRes != null) {
                        Image(
                            painter = painterResource(id = guide.avatarRes),
                            contentDescription = guide.name,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(MidnightNavy, Color(0xFF1D3E58))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = guide.initials,
                                color = PureWhite.copy(alpha = 0.22f),
                                fontSize = 96.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Smooth Midnight Navy gradient overlay for crisp name legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.50f to Color.Transparent,
                                    0.76f to MidnightNavy.copy(alpha = 0.45f),
                                    1.0f to MidnightNavy.copy(alpha = 0.86f)
                                )
                            )
                    )

                    Text(
                        text = guide.name,
                        color = PureWhite,
                        fontSize = 31.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 22.dp, vertical = 20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Clean rounded content sheet extending seamlessly past the bottom booking pill
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = PureWhite,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Location, specialty & Demo Profile capsule
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = guide.city,
                                color = MidnightNavy,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = guide.expertise,
                                color = TextSecondary,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GuideCreamBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(GuideAmber)
                                )
                                Text(
                                    text = "DEMO",
                                    color = GuideAmber,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp
                                )
                            }
                        }
                    }

                    // Open, cardless stats row separated by subtle hairlines
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GuideStatItem(
                            icon = Icons.Outlined.WorkOutline,
                            iconTint = GuideTeal,
                            value = "${guide.experienceYears} yrs",
                            label = "Experience",
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(Color(0xFFE9EFF4))
                        )
                        GuideStatItem(
                            icon = Icons.Rounded.Star,
                            iconTint = GuideAmber,
                            value = "${guide.rating}",
                            label = "Rating",
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(Color(0xFFE9EFF4))
                        )
                        GuideStatItem(
                            icon = Icons.Rounded.Translate,
                            iconTint = MidnightNavy,
                            value = "${guide.languages.size}",
                            label = "Languages",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF0F4F7), thickness = 1.dp)

                    // About section
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GuideSectionHeading("About")
                        Text(
                            text = guide.bio,
                            color = Color(0xFF475569),
                            fontSize = 14.5.sp,
                            lineHeight = 21.sp
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF0F4F7), thickness = 1.dp)

                    // Languages section (soft borderless chips)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GuideSectionHeading("Languages")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            guide.languages.forEach { lang ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GuideMintBg
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Language,
                                            contentDescription = null,
                                            tint = GuideTeal,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = lang,
                                            color = MidnightNavy,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Specialises in section (soft borderless chips)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GuideSectionHeading("Specialises in")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            specialities.forEach { item ->
                                val icon = when {
                                    item.contains("photo", ignoreCase = true) -> Icons.Outlined.CameraAlt
                                    item.contains("craft", ignoreCase = true) || item.contains("art", ignoreCase = true) -> Icons.Outlined.Palette
                                    else -> Icons.Outlined.AccountBalance
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GuideCreamBg
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = GuideAmber,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = item,
                                            color = MidnightNavy,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF0F4F7), thickness = 1.dp)

                    // Clean open Hourly Rate row with Rupee icon
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GuideCreamBg)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CurrencyRupee,
                                contentDescription = null,
                                tint = GuideAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hourly rate",
                                color = MidnightNavy,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Minimum 2-hour booking",
                                color = TextSecondary,
                                fontSize = 12.5.sp
                            )
                        }
                        Text(
                            text = "₹${guide.hourlyPrice} / hr",
                            color = MidnightNavy,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Floating top buttons (stay permanently fixed with NO opaque bar canvas behind them)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = PureWhite,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, Color(0xFFE6ECF2)),
                modifier = Modifier.size(42.dp)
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

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = { },
                    shape = CircleShape,
                    color = PureWhite,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, Color(0xFFE6ECF2)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share",
                            tint = MidnightNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    onClick = { favorite = !favorite },
                    shape = CircleShape,
                    color = PureWhite,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, Color(0xFFE6ECF2)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (favorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (favorite) Color(0xFFE04848) else MidnightNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Soft bottom fade scrim behind the floating booking pill
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(104.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            PureWhite.copy(alpha = 0.90f),
                            PureWhite
                        )
                    )
                )
        )

        // Floating pill booking bar with smooth transition & auto-reset after 4000ms
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            AnimatedContent(
                targetState = booked,
                transitionSpec = {
                    (fadeIn(tween(280)) + scaleIn(tween(280), initialScale = 0.96f))
                        .togetherWith(fadeOut(tween(220)) + scaleOut(tween(220), targetScale = 0.96f))
                },
                label = "book_guide_pill_transition"
            ) { isBooked ->
                if (isBooked) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GuideMintBg,
                        border = BorderStroke(1.dp, GuideMintBorder),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = GuideTeal, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Guide booked! Added to My Bookings.",
                                color = MidnightNavy,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MidnightNavy,
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 24.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "₹${guide.hourlyPrice * 2}",
                                        color = PureWhite,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = (-0.3).sp
                                    )
                                    Text(
                                        text = "· 2 hours",
                                        color = PureWhite.copy(alpha = 0.72f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(bottom = 1.dp)
                                    )
                                }
                                Text(
                                    text = if (guide.availableToday) "Available today" else "Unavailable today",
                                    color = if (guide.availableToday) Color(0xFF6EE7D8) else PureWhite.copy(alpha = 0.5f),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Surface(
                                onClick = {
                                    if (guide.availableToday) {
                                        MockRepository.addBooking(
                                            DemoBooking(
                                                id = "TG-${(1000..9999).random()}",
                                                kind = BookingKind.TOUR_GUIDE,
                                                title = "Guide: ${guide.name}",
                                                subtitle = "${guide.city} • ${guide.expertise}",
                                                date = "26 Dec 2026",
                                                time = "10:00 AM (2 hrs)",
                                                fare = guide.hourlyPrice * 2,
                                                status = BookingStatus.UPCOMING
                                            )
                                        )
                                        booked = true
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = if (guide.availableToday) GuideTeal else TextMuted,
                                modifier = Modifier.height(50.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                ) {
                                    Text(
                                        text = "Book Guide",
                                        color = PureWhite,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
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

@Composable
private fun GuideSectionHeading(title: String) {
    Text(
        text = title,
        color = MidnightNavy,
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.3).sp
    )
}

@Composable
private fun GuideStatItem(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = value,
                color = MidnightNavy,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.3).sp
            )
        }
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SavedTouristTripsScreen(onBack: () -> Unit) {
    val savedItineraries by MockRepository.savedItineraries.collectAsState()
    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "My Tourist Trips", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BlinkSectionHeader("Saved Itineraries")
            savedItineraries.forEach { title ->
                BlinkCard {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    Text("Saved locally for offline viewing", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
}
