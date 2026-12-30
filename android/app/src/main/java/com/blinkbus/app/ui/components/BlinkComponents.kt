package com.blinkbus.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.blinkbus.app.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.blinkbus.app.ui.theme.BlinkRadii
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusAmber
import com.blinkbus.app.ui.theme.StatusAmberSoft
import com.blinkbus.app.ui.theme.StatusBlue
import com.blinkbus.app.ui.theme.StatusBlueSoft
import com.blinkbus.app.ui.theme.StatusGreen
import com.blinkbus.app.ui.theme.StatusGreenSoft
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.StatusRedSoft
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextPrimary
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft
import com.blinkbus.app.ui.theme.WarmAmber

@Composable
fun CollapsibleHeaderContainer(
    scrollState: ScrollState,
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (topPadding: Dp) -> Unit
) {
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }
    var lastScrollValue by remember { mutableIntStateOf(0) }

    // React strictly to ACTUAL scroll position changes (never bare finger drags / overscroll)
    val canScroll by remember(scrollState) {
        derivedStateOf { scrollState.maxValue > 0 }
    }

    LaunchedEffect(scrollState.value, canScroll, headerHeightPx) {
        val current = scrollState.value
        val delta = current - lastScrollValue
        lastScrollValue = current

        if (!canScroll || current <= 0) {
            headerOffsetPx = 0f
            return@LaunchedEffect
        }
        if (headerHeightPx <= 0 || delta == 0) return@LaunchedEffect

        // Scrolling down (delta > 0) collapses header smoothly; slight upscroll (delta < 0) reveals it
        val target = (headerOffsetPx - delta).coerceIn(-headerHeightPx.toFloat(), 0f)
        headerOffsetPx = target
    }

    val topPaddingDp = with(density) { headerHeightPx.toDp() }

    Box(modifier = modifier.fillMaxSize()) {
        // Scrolling content fills the entire container and glides behind the status bar & header
        content(topPaddingDp)

        // Fixed header that translates smoothly out of view on real downward scroll
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .zIndex(2f)
                .onSizeChanged { headerHeightPx = it.height }
                .graphicsLayer {
                    translationY = headerOffsetPx
                }
        ) {
            header()
        }
    }
}

@Composable
fun BlinkTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    containerColor: Color = CloudGrey,
    contentColor: Color = MidnightNavy
) {
    Surface(color = containerColor) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(PureWhite)
                        .border(1.dp, DividerSubtle.copy(alpha = 0.7f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
            } else {
                Spacer(Modifier.width(4.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}

@Composable
fun BlinkPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = VibrantTeal,
    contentColor: Color = PureWhite,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(BlinkRadii.Button),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = LightBlueGrey,
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 50.dp)
            .pressScale(enabled = enabled)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun BlinkSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = DividerSubtle,
    contentColor: Color = MidnightNavy,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(BlinkRadii.Button),
        border = BorderStroke(1.2.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = PureWhite,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .pressScale(enabled = enabled)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun BlinkCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = PureWhite,
    borderColor: Color = DividerSubtle.copy(alpha = 0.65f),
    cornerRadius: Dp = BlinkRadii.Card,
    elevation: Dp = 1.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    if (onClick != null) {
        Card(
            onClick = onClick,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = BorderStroke(1.dp, borderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation),
            modifier = modifier.pressScale()
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Card(
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = BorderStroke(1.dp, borderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation),
            modifier = modifier
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

enum class BadgeTone {
    TEAL, NAVY, GREEN, AMBER, RED, BLUE, NEUTRAL
}

@Composable
fun BlinkBadge(
    text: String,
    tone: BadgeTone = BadgeTone.TEAL,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val (bg, fg) = when (tone) {
        BadgeTone.TEAL -> VibrantTealSoft to VibrantTeal
        BadgeTone.NAVY -> LightBlueGrey to MidnightNavy
        BadgeTone.GREEN -> StatusGreenSoft to StatusGreen
        BadgeTone.AMBER -> StatusAmberSoft to StatusAmber
        BadgeTone.RED -> StatusRedSoft to StatusRed
        BadgeTone.BLUE -> StatusBlueSoft to StatusBlue
        BadgeTone.NEUTRAL -> LightBlueGrey to TextSecondary
    }
    Surface(
        shape = RoundedCornerShape(BlinkRadii.Pill),
        color = bg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DemoModePill(text: String = "DEMO MODE", modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(BlinkRadii.Pill),
        color = StatusAmberSoft,
        border = BorderStroke(0.8.dp, WarmAmber.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(StatusAmber)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MidnightNavy
            )
        }
    }
}

@Composable
fun BlinkSectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MidnightNavy,
            modifier = Modifier.weight(1f)
        )
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelMedium,
                color = VibrantTeal,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun BlinkChipRow(
    items: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 0.dp)
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val isSelected = item == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) MidnightNavy else PureWhite,
                animationSpec = tween(BlinkMotion.MicroDurationMs),
                label = "chip_bg"
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) PureWhite else TextSecondary,
                animationSpec = tween(BlinkMotion.MicroDurationMs),
                label = "chip_fg"
            )
            Surface(
                onClick = { onSelect(item) },
                shape = RoundedCornerShape(BlinkRadii.Pill),
                color = bg,
                border = BorderStroke(1.dp, if (isSelected) MidnightNavy else DividerSubtle),
                modifier = Modifier.pressScale()
            ) {
                Text(
                    text = item,
                    style = MaterialTheme.typography.labelMedium,
                    color = fg,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun BlinkSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = LightBlueGrey,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val bg by animateColorAsState(
                    targetValue = if (selected) PureWhite else Color.Transparent,
                    animationSpec = tween(220),
                    label = "seg_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) MidnightNavy else TextSecondary,
                    animationSpec = tween(220),
                    label = "seg_fg"
                )
                val elev by animateDpAsState(
                    targetValue = if (selected) 1.5.dp else 0.dp,
                    animationSpec = spring(stiffness = 400f),
                    label = "seg_elev"
                )
                Surface(
                    onClick = { onSelect(index) },
                    shape = RoundedCornerShape(11.dp),
                    color = bg,
                    shadowElevation = elev,
                    modifier = Modifier
                        .weight(1f)
                        .pressScale(0.97f)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BlinkEmptyState(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Rounded.Inbox,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(LightBlueGrey),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MidnightNavy.copy(alpha = 0.7f), modifier = Modifier.size(30.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            BlinkPrimaryButton(text = actionText, onClick = onAction)
        }
    }
}

@Composable
fun BlinkBrandLogo(
    size: Dp = 64.dp,
    tint: Color = PureWhite,
    accent: Color = VibrantTeal,
    badgeBg: Color = PureWhite
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(badgeBg)
            .border(1.2.dp, DividerSubtle, RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_blinkbus_logo),
            contentDescription = "Blink Bus Logo",
            modifier = Modifier.size(size * 0.86f)
        )
    }
}

@Composable
fun InitialsAvatar(
    initials: String,
    size: Dp = 44.dp,
    backgroundColor: Color = LightBlueGrey,
    textColor: Color = MidnightNavy
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials.take(2).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Custom toggle switch with a smooth "rise up & glide across" knob arc animation.
 * Provides generous vertical canvas headroom (44.dp container around a 28.dp track)
 * so the elevated, scaled knob never gets clipped at the top or bottom edges.
 */
@Composable
fun BlinkRiseToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedTrackColor: Color = VibrantTeal,
    uncheckedTrackColor: Color = Color(0xFFD2DCE6)
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "rise_toggle_progress"
    )
    // Parabolic arc: 0 at rest on either side, peaks at 1.0 mid-travel
    val arc = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
    val trackColor = lerp(uncheckedTrackColor, checkedTrackColor, progress)
    val knobScale = 1f + 0.24f * arc
    val density = LocalDensity.current

    val trackWidth = 52.dp
    val trackHeight = 28.dp
    val knobSize = 22.dp
    val knobPadding = 3.dp
    val travelDistance = trackWidth - knobSize - (knobPadding * 2)

    // Generous outer canvas height (44.dp) prevents any clipping when the knob rises & scales
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(60.dp)
            .height(44.dp)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
    ) {
        // Track pill
        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(trackHeight)
                .clip(RoundedCornerShape(999.dp))
                .background(trackColor)
        )

        // Elevated sliding knob rendered OUTSIDE the clipped track so it can rise freely
        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(44.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .padding(start = knobPadding + travelDistance * progress)
                    .size(knobSize)
                    .graphicsLayer {
                        scaleX = knobScale
                        scaleY = knobScale
                        // Smooth upward rise mid-transition
                        translationY = with(density) { (-3.5).dp.toPx() * arc }
                        shadowElevation = with(density) { (2.5f + 7f * arc).dp.toPx() }
                        shape = CircleShape
                        clip = false
                    }
                    .clip(CircleShape)
                    .background(PureWhite)
            )
        }
    }
}

