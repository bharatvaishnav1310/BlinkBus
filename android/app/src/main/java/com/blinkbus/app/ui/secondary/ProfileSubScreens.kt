package com.blinkbus.app.ui.secondary

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.blinkbus.app.R
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkChipRow
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkRiseToggle
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusGreen
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft

// Shared visual tokens matching ProfileScreen exactly
private val ProfilePageBg = Color(0xFFF3F6FA)
private val ProfileRowDivider = Color(0xFFEEF2F6)
private val ProfileSubtitleInk = Color(0xFF64748B)
private val ProfileSectionInk = Color(0xFF5A6577)

// Soft pastel icon badge colors matching ProfileScreen
private val BlueBadgeBg = Color(0xFFEAF1FE)
private val BlueBadgeInk = Color(0xFF2563EB)
private val AmberBadgeBg = Color(0xFFFCEBD8)
private val AmberBadgeInk = Color(0xFFB45309)
private val PeachCardBg = Color(0xFFFCEAD7)
private val WarmCreamBg = Color(0xFFFFF7ED)
private val WarmCreamBorder = Color(0xFFFED7AA)
private val SoftSkyBorder = Color(0xFFCFE0FC)
private val MintBadgeBg = Color(0xFFE1F3EC)
private val MintCardBg = Color(0xFFDEF1EB)
private val MintBadgeInk = Color(0xFF0F766E)
private val SlateBadgeBg = Color(0xFFEEF2F6)
private val SlateBadgeInk = Color(0xFF1E293B)
private val RedBorder = Color(0xFFE5CEC9)
private val RedInk = Color(0xFF993026)

// ─────────────────────────────────────────────────────────────────────────────
// Shared Profile Sub-Screen Building Blocks
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ProfileSubScreenShell(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    // Header is inside the SAME scrollable canvas so it scrolls smoothly with content
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfilePageBg)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        BlinkTopBar(
            title = title,
            subtitle = subtitle,
            onBack = onBack,
            trailing = trailing,
            containerColor = ProfilePageBg,
            contentColor = MidnightNavy
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            content()
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SubSectionCard(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = ProfileSectionInk,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            if (actionText != null && onAction != null) {
                Text(
                    text = actionText,
                    color = VibrantTeal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onAction)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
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
private fun SquircleIconBadge(
    icon: ImageVector,
    badgeBg: Color,
    iconTint: Color,
    sizeDp: Int = 40
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(badgeBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ProfileSwitchRow(
    icon: ImageVector,
    badgeBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SquircleIconBadge(icon = icon, badgeBg = badgeBg, iconTint = iconTint)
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
                color = ProfileSubtitleInk
            )
        }
        Spacer(Modifier.width(8.dp))
        BlinkRiseToggle(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun ProfileOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    supportingText: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                leadingIcon,
                null,
                tint = if (isError) StatusRed else ProfileSubtitleInk,
                modifier = Modifier.size(18.dp)
            )
        },
        isError = isError,
        supportingText = if (supportingText != null) {
            {
                Text(
                    text = supportingText,
                    color = if (isError) StatusRed else ProfileSubtitleInk,
                    fontSize = 12.sp
                )
            }
        } else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VibrantTeal,
            unfocusedBorderColor = DividerSubtle,
            errorBorderColor = StatusRed,
            focusedLabelColor = VibrantTeal,
            unfocusedLabelColor = ProfileSubtitleInk,
            errorLabelColor = StatusRed,
            focusedTextColor = MidnightNavy,
            unfocusedTextColor = MidnightNavy,
            cursorColor = VibrantTeal
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// 1. Saved Places Screen (Modern visual hierarchy + top-right header canvas)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SavedPlacesScreen(
    onBack: () -> Unit,
    onOpenSearch: () -> Unit
) {
    val profile by MockRepository.userProfile.collectAsState()
    val recentSearches by MockRepository.recentSearches.collectAsState()
    var editingTarget by remember { mutableStateOf<String?>(null) }
    var draftAddress by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfilePageBg)
    ) {
        // Semi-realistic ambient-lit 3D home illustration tucked diagonally in the top-right corner
        Image(
            painter = painterResource(id = R.drawable.ill_saved_home),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(215.dp)
                .graphicsLayer {
                    translationX = 44.dp.toPx()
                    translationY = (-30).dp.toPx() - (scrollState.value * 0.35f)
                    alpha = 0.90f
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header row scrolling on the same canvas
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(1.dp, DividerSubtle.copy(alpha = 0.7f)),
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
            }

            // Large bold editorial heading with clear hierarchy
            Column(modifier = Modifier.padding(start = 2.dp)) {
                Text(
                    text = "Saved places",
                    color = MidnightNavy,
                    fontSize = 31.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Daily commute stops & recent routes",
                    color = ProfileSubtitleInk,
                    fontSize = 14.sp
                )
            }

            // Floating Search Route Trigger Card
            Surface(
                onClick = onOpenSearch,
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, ProfileRowDivider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VibrantTealSoft)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = VibrantTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Where are you heading?",
                        color = ProfileSubtitleInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Primary 2-Column Pinned Commute Bento Cards (Home & Work)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pinned stops",
                    color = ProfileSectionInk,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PinnedPlaceBentoCard(
                        icon = Icons.Outlined.Home,
                        badgeBg = PeachCardBg,
                        iconTint = AmberBadgeInk,
                        label = "Home",
                        address = profile.savedHome,
                        onClick = {
                            editingTarget = "home"
                            draftAddress = profile.savedHome
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PinnedPlaceBentoCard(
                        icon = Icons.Outlined.WorkOutline,
                        badgeBg = BlueBadgeBg,
                        iconTint = BlueBadgeInk,
                        label = "Work",
                        address = profile.savedWork,
                        onClick = {
                            editingTarget = "work"
                            draftAddress = profile.savedWork
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Pick Popular Stops
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick set Home",
                    color = ProfileSectionInk,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 4.dp)
                )
                BlinkChipRow(
                    items = MockRepository.allLocations.take(6),
                    selected = profile.savedHome,
                    onSelect = { stop ->
                        MockRepository.updateProfile { it.copy(savedHome = stop) }
                    }
                )
            }

            // Recent Routes Card
            SubSectionCard(
                title = "Recent routes",
                actionText = if (recentSearches.isNotEmpty()) "Clear all" else null,
                onAction = { MockRepository.clearRecentSearches() }
            ) {
                if (recentSearches.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SlateBadgeBg)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "No recent routes yet",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MidnightNavy
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Your searched trips will show up here.",
                            fontSize = 12.5.sp,
                            color = ProfileSubtitleInk
                        )
                    }
                } else {
                    recentSearches.forEachIndexed { idx, entry ->
                        val parts = entry.split("→").map { it.trim() }
                        val from = parts.getOrElse(0) { entry }
                        val to = parts.getOrElse(1) { "" }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenSearch)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SquircleIconBadge(
                                icon = Icons.Outlined.LocationOn,
                                badgeBg = MintBadgeBg,
                                iconTint = MintBadgeInk
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (to.isNotBlank()) to else from,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MidnightNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (to.isNotBlank()) {
                                    Text(
                                        text = "From $from",
                                        fontSize = 12.5.sp,
                                        color = ProfileSubtitleInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { MockRepository.removeRecentSearch(entry) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove",
                                    tint = TextMuted,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        if (idx < recentSearches.lastIndex) {
                            HorizontalDivider(
                                color = ProfileRowDivider,
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    if (editingTarget != null) {
        val label = if (editingTarget == "home") "Home" else "Work"
        AlertDialog(
            onDismissRequest = { editingTarget = null },
            containerColor = PureWhite,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text("Edit $label address", fontWeight = FontWeight.Bold, color = MidnightNavy)
            },
            text = {
                ProfileOutlinedField(
                    value = draftAddress,
                    onValueChange = { draftAddress = it },
                    label = "$label location",
                    leadingIcon = Icons.Outlined.LocationOn
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = draftAddress.trim()
                        if (trimmed.isNotEmpty()) {
                            MockRepository.updateProfile {
                                if (editingTarget == "home") it.copy(savedHome = trimmed)
                                else it.copy(savedWork = trimmed)
                            }
                        }
                        editingTarget = null
                    }
                ) {
                    Text("Save", color = VibrantTeal, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTarget = null }) {
                    Text("Cancel", color = ProfileSubtitleInk)
                }
            }
        )
    }
}

@Composable
private fun PinnedPlaceBentoCard(
    icon: ImageVector,
    badgeBg: Color,
    iconTint: Color,
    label: String,
    address: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        shadowElevation = 1.dp,
        modifier = modifier.height(142.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SquircleIconBadge(
                    icon = icon,
                    badgeBg = badgeBg,
                    iconTint = iconTint,
                    sizeDp = 42
                )
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit $label",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = label,
                    color = MidnightNavy,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = address,
                    color = ProfileSubtitleInk,
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. Personal Information Screen (Unified BlinkBus Palette & Typography)
// ─────────────────────────────────────────────────────────────────────────────

private val PersonalDetailsBg = Color(0xFFF3F6FA)
private val PersonalAccent = VibrantTeal // Sunset Orange (#F97316)
private val PersonalCardBorder = Color(0xFFFCD9B6)
private val PersonalDivider = Color(0xFFEEF2F6)
private val PersonalLabelInk = Color(0xFF5A6577)

@Composable
fun PersonalInfoScreen(
    onBack: () -> Unit
) {
    val profile by MockRepository.userProfile.collectAsState()

    // Editing modal state: "name", "email", "phone", "emergency", or null
    var editingField by remember { mutableStateOf<String?>(null) }
    var draftValue by remember { mutableStateOf("") }
    var draftEmergencyName by remember { mutableStateOf("") }
    var draftEmergencyPhone by remember { mutableStateOf("") }
    var fieldError by remember { mutableStateOf<String?>(null) }

    val cleanDigits = remember(profile.phone) {
        val d = profile.phone.filter { it.isDigit() }.takeLast(10)
        if (d.length == 10) d else "9829041573"
    }
    val formattedPhone = remember(cleanDigits) {
        if (cleanDigits.length == 10) "${cleanDigits.substring(0, 5)} ${cleanDigits.substring(5)}"
        else cleanDigits
    }
    val initials = remember(profile.fullName) {
        profile.fullName.trim().split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("").ifBlank { "AS" }
    }
    val hasEmergency = profile.emergencyContactName.isNotBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PersonalDetailsBg)
    ) {
        // Entire screen including header scrolls smoothly on the same canvas
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header Row: Circular White Back Arrow + Centered "Personal details"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(1.dp, DividerSubtle.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .size(42.dp)
                        .align(Alignment.CenterStart)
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
                Text(
                    text = "Personal details",
                    color = MidnightNavy,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(Modifier.height(18.dp))

            // Hero Card: Bold Sans-Serif Name + Verified Badge + BlinkBus Sunset-Hills Road Illustration
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = PureWhite,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(26.dp))
                    Text(
                        text = profile.fullName.ifBlank { "Aarav Sharma" },
                        color = MidnightNavy,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = "✓ Verified (Demo)",
                        color = StatusGreen,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(10.dp))

                    // Harmonized Cloud-Blue Hills + Sunset Orange Sun Initials + Midnight-Slate Road
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val horizonY = h * 0.44f

                            // Soft sunrise aura directly behind the sun
                            drawCircle(
                                color = Color(0xFFFFF3E4),
                                radius = 78.dp.toPx(),
                                center = Offset(w / 2f, horizonY - 12.dp.toPx())
                            )

                            // Back hills (soft cloud blue-grey matching CloudGrey / LightBlueGrey)
                            val backLeft = Path().apply {
                                moveTo(0f, h * 0.48f)
                                quadraticTo(w * 0.22f, h * 0.16f, w * 0.48f, h * 0.48f)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(backLeft, color = Color(0xFFE7EFF7))

                            val backRight = Path().apply {
                                moveTo(w * 0.52f, h * 0.48f)
                                quadraticTo(w * 0.80f, h * 0.14f, w, h * 0.42f)
                                lineTo(w, h)
                                lineTo(w * 0.52f, h)
                                close()
                            }
                            drawPath(backRight, color = Color(0xFFE7EFF7))

                            // Front hills (deeper cool slate-blue harmonizing with MidnightNavy)
                            val frontHill = Path().apply {
                                moveTo(0f, h * 0.58f)
                                quadraticTo(w * 0.30f, h * 0.30f, w * 0.58f, h * 0.44f)
                                quadraticTo(w * 0.82f, h * 0.54f, w, h * 0.52f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(frontHill, color = Color(0xFFD2E0EE))

                            // Perspective highway trapezoid in MidnightNavy-tinted slate
                            val roadTopHalf = w * 0.045f
                            val roadBottomHalf = w * 0.27f
                            val roadPath = Path().apply {
                                moveTo(w / 2f - roadTopHalf, horizonY)
                                lineTo(w / 2f + roadTopHalf, horizonY)
                                lineTo(w / 2f + roadBottomHalf, h)
                                lineTo(w / 2f - roadBottomHalf, h)
                                close()
                            }
                            drawPath(roadPath, color = Color(0xFF47607A))

                            // Dashed white center lane stripes tapering toward horizon
                            val dashFractions = listOf(0.06f to 0.15f, 0.24f to 0.37f, 0.48f to 0.65f, 0.78f to 1.0f)
                            dashFractions.forEach { (startT, endT) ->
                                val y1 = horizonY + (h - horizonY) * startT
                                val y2 = horizonY + (h - horizonY) * endT
                                val stroke = (2.2f + 4.0f * startT).dp.toPx()
                                drawLine(
                                    color = PureWhite,
                                    start = Offset(w / 2f, y1),
                                    end = Offset(w / 2f, y2),
                                    strokeWidth = stroke
                                )
                            }
                        }

                        // Sunset Orange sun circle with crisp white bold sans-serif initials
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(VibrantTeal)
                        ) {
                            Text(
                                text = initials,
                                color = PureWhite,
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Grouped Details Card: FULL NAME | EMAIL | PHONE
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PersonalDetailEditRow(
                        label = "FULL NAME",
                        value = profile.fullName,
                        onClick = {
                            editingField = "name"
                            draftValue = profile.fullName
                            fieldError = null
                        }
                    )
                    HorizontalDivider(
                        color = PersonalDivider,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    PersonalDetailEditRow(
                        label = "EMAIL",
                        value = profile.email,
                        onClick = {
                            editingField = "email"
                            draftValue = profile.email
                            fieldError = null
                        }
                    )
                    HorizontalDivider(
                        color = PersonalDivider,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    PersonalDetailEditRow(
                        label = "PHONE",
                        value = formattedPhone,
                        onClick = {
                            editingField = "phone"
                            draftValue = cleanDigits
                            fieldError = null
                        }
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Soft Sunset-Orange-Outlined Emergency Contact Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFFFF8F1),
                border = BorderStroke(1.2.dp, PersonalCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "EMERGENCY CONTACT",
                            color = PersonalLabelInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (hasEmergency) profile.emergencyContactName else "Someone you trust",
                            color = MidnightNavy,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.2).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hasEmergency && profile.emergencyContactPhone.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            val emDigits = profile.emergencyContactPhone.filter { it.isDigit() }
                            val emDisplay = if (emDigits.length == 10) "${emDigits.substring(0, 5)} ${emDigits.substring(5)}" else profile.emergencyContactPhone
                            Text(
                                text = emDisplay,
                                color = ProfileSubtitleInk,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        onClick = {
                            editingField = "emergency"
                            draftEmergencyName = profile.emergencyContactName
                            draftEmergencyPhone = profile.emergencyContactPhone.filter { it.isDigit() }.take(10)
                            fieldError = null
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = PersonalAccent
                    ) {
                        Text(
                            text = if (hasEmergency) "Edit" else "Add",
                            color = PureWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Footer Caption
            Text(
                text = "Your email and phone are used only for ticket receipts\nand trip alerts.",
                color = ProfileSubtitleInk,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(Modifier.height(28.dp))
        }
    }

    // Modal edit dialogs — phone validation runs ONLY when user taps "Save Changes"
    if (editingField != null) {
        val isEmergency = editingField == "emergency"
        val dialogTitle = when (editingField) {
            "name" -> "Edit full name"
            "email" -> "Edit email"
            "phone" -> "Edit phone number"
            else -> if (hasEmergency) "Edit emergency contact" else "Add emergency contact"
        }

        AlertDialog(
            onDismissRequest = {
                editingField = null
                fieldError = null
            },
            containerColor = PureWhite,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(dialogTitle, fontWeight = FontWeight.Bold, color = MidnightNavy, fontSize = 18.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (editingField) {
                        "name" -> ProfileOutlinedField(
                            value = draftValue,
                            onValueChange = { draftValue = it; fieldError = null },
                            label = "Full name",
                            leadingIcon = Icons.Outlined.Person,
                            isError = fieldError != null,
                            supportingText = fieldError
                        )
                        "email" -> ProfileOutlinedField(
                            value = draftValue,
                            onValueChange = { draftValue = it; fieldError = null },
                            label = "Email address",
                            leadingIcon = Icons.Outlined.Email,
                            keyboardType = KeyboardType.Email,
                            isError = fieldError != null,
                            supportingText = fieldError
                        )
                        "phone" -> ProfileOutlinedField(
                            value = draftValue,
                            onValueChange = { input ->
                                draftValue = input.filter { it.isDigit() }
                                fieldError = null
                            },
                            label = "Phone number",
                            leadingIcon = Icons.Outlined.Phone,
                            keyboardType = KeyboardType.Number,
                            isError = fieldError != null,
                            supportingText = fieldError
                        )
                        "emergency" -> {
                            ProfileOutlinedField(
                                value = draftEmergencyName,
                                onValueChange = { draftEmergencyName = it; fieldError = null },
                                label = "Contact name",
                                leadingIcon = Icons.Outlined.Person
                            )
                            ProfileOutlinedField(
                                value = draftEmergencyPhone,
                                onValueChange = { input ->
                                    draftEmergencyPhone = input.filter { it.isDigit() }
                                    fieldError = null
                                },
                                label = "Phone number",
                                leadingIcon = Icons.Outlined.Phone,
                                keyboardType = KeyboardType.Number,
                                isError = fieldError != null,
                                supportingText = fieldError
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (editingField) {
                            "name" -> {
                                val trimmed = draftValue.trim()
                                if (trimmed.isEmpty()) {
                                    fieldError = "Name cannot be empty"
                                } else {
                                    MockRepository.updateProfile {
                                        it.copy(
                                            fullName = trimmed,
                                            firstName = trimmed.substringBefore(" ")
                                        )
                                    }
                                    editingField = null
                                    fieldError = null
                                }
                            }
                            "email" -> {
                                val trimmed = draftValue.trim()
                                if (trimmed.isEmpty() || !trimmed.contains("@")) {
                                    fieldError = "Enter a valid email address"
                                } else {
                                    MockRepository.updateProfile { it.copy(email = trimmed) }
                                    editingField = null
                                    fieldError = null
                                }
                            }
                            "phone" -> {
                                val digits = draftValue.filter { it.isDigit() }
                                // Strict validation ONLY when tapping Save Changes
                                if (digits.length != 10) {
                                    fieldError = "Phone number must be exactly 10 digits"
                                } else {
                                    MockRepository.updateProfile { it.copy(phone = digits) }
                                    editingField = null
                                    fieldError = null
                                }
                            }
                            "emergency" -> {
                                val nameTrimmed = draftEmergencyName.trim()
                                val digits = draftEmergencyPhone.filter { it.isDigit() }
                                if (nameTrimmed.isEmpty()) {
                                    fieldError = "Enter a contact name"
                                } else if (digits.length != 10) {
                                    fieldError = "Phone number must be exactly 10 digits"
                                } else {
                                    MockRepository.updateProfile {
                                        it.copy(
                                            emergencyContactName = nameTrimmed,
                                            emergencyContactPhone = digits
                                        )
                                    }
                                    editingField = null
                                    fieldError = null
                                }
                            }
                        }
                    }
                ) {
                    Text("Save Changes", color = PersonalAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        editingField = null
                        fieldError = null
                    }
                ) {
                    Text("Cancel", color = ProfileSubtitleInk)
                }
            }
        )
    }
}

@Composable
private fun PersonalDetailEditRow(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = PersonalLabelInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = value,
                color = MidnightNavy,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(12.dp))
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = "Edit $label",
            tint = PersonalAccent,
            modifier = Modifier.size(19.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. Language Settings Screen
// ─────────────────────────────────────────────────────────────────────────────

private data class LanguageOption(
    val name: String,
    val nativeLabel: String,
    val region: String
)

@Composable
fun LanguageSettingsScreen(
    onBack: () -> Unit
) {
    val profile by MockRepository.userProfile.collectAsState()

    val options = remember {
        listOf(
            LanguageOption("English", "English", "India • Default"),
            LanguageOption("Hindi", "हिन्दी", "Hindi"),
            LanguageOption("Gujarati", "ગુજરાતી", "Gujarati"),
            LanguageOption("Marathi", "मराठी", "Marathi"),
            LanguageOption("Tamil", "தமிழ்", "Tamil"),
            LanguageOption("Telugu", "తెలుగు", "Telugu")
        )
    }

    ProfileSubScreenShell(
        title = "Language",
        subtitle = "Currently ${profile.language}",
        onBack = onBack
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = PeachCardBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureWhite.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Language, null, tint = AmberBadgeInk, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "App display language",
                        color = MidnightNavy,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Updates route labels, alerts, and ticket summaries.",
                        color = ProfileSectionInk,
                        fontSize = 12.5.sp
                    )
                }
            }
        }

        SubSectionCard(title = "Choose a language") {
            options.forEachIndexed { idx, option ->
                val selected = profile.language.equals(option.name, ignoreCase = true)
                val rowBg by animateColorAsState(
                    targetValue = if (selected) VibrantTealSoft.copy(alpha = 0.65f) else Color.Transparent,
                    animationSpec = tween(180),
                    label = "lang_bg_$idx"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .clickable {
                            MockRepository.updateProfile { it.copy(language = option.name) }
                        }
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.nativeLabel,
                            fontSize = 15.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            color = MidnightNavy
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = option.region,
                            fontSize = 12.5.sp,
                            color = ProfileSubtitleInk
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (selected) VibrantTeal else SlateBadgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                if (idx < options.lastIndex) {
                    HorizontalDivider(color = ProfileRowDivider, thickness = 1.dp)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, ProfileRowDivider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Info, null, tint = BlueBadgeInk, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Regional translations are previewed in demo mode. English remains the fallback for live alerts.",
                    color = ProfileSubtitleInk,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. Contact Preference Screen (Exact reference layout: 4-tile selector + 2x2 grid)
// ─────────────────────────────────────────────────────────────────────────────

private data class ContactChannelTile(
    val storedValue: String,
    val shortLabel: String,
    val description: String,
    val icon: ImageVector
)

private val ContactTeal = Color(0xFF0A8F7D)
private val ContactMintStrip = Color(0xFFEAF7F4)

@Composable
fun ContactPreferenceScreen(
    onBack: () -> Unit
) {
    val profile by MockRepository.userProfile.collectAsState()
    var arrivalAlerts by remember { mutableStateOf(true) }
    var delayAlerts by remember { mutableStateOf(true) }
    var bookingReceipts by remember { mutableStateOf(true) }
    var promoUpdates by remember { mutableStateOf(false) }

    val channels = remember {
        listOf(
            ContactChannelTile(
                "Text preferred",
                "Text",
                "Text messages and in-app chat come first.",
                Icons.Outlined.ChatBubbleOutline
            ),
            ContactChannelTile(
                "Phone call",
                "Call",
                "Direct call from your conductor for urgent pickups.",
                Icons.Outlined.Call
            ),
            ContactChannelTile(
                "Push alerts only",
                "Push",
                "Quiet push alerts without calls or SMS.",
                Icons.Outlined.Notifications
            ),
            ContactChannelTile(
                "Silent mode",
                "Silent",
                "Check trip updates only inside BlinkBus.",
                Icons.Outlined.NotificationsOff
            )
        )
    }

    val activeChannel = remember(profile.communicationPref) {
        channels.firstOrNull { it.storedValue.equals(profile.communicationPref, ignoreCase = true) } ?: channels.first()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfilePageBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Hero Area: Hero Illustration tucked cleanly behind on right + Back Arrow & Title on top
            Box(modifier = Modifier.fillMaxWidth()) {
                // Generated Hero illustration (bus + ringing notification phone)
                Image(
                    painter = painterResource(id = R.drawable.ill_contact_hero),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .graphicsLayer {
                            translationX = 16.dp.toPx()
                        }
                        .size(width = 168.dp, height = 132.dp)
                        .clip(RoundedCornerShape(20.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.60f)
                        .padding(start = 2.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = PureWhite,
                        border = BorderStroke(1.dp, DividerSubtle.copy(alpha = 0.7f)),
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
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Contact\nPreferences",
                        color = MidnightNavy,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 31.sp,
                        letterSpacing = (-0.6).sp
                    )
                }
            }

            // Section 1: Preferred channel Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VibrantTealSoft)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = VibrantTeal,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Preferred channel",
                                color = MidnightNavy,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Choose how BlinkBus reaches you first.",
                                color = ProfileSubtitleInk,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // 4-tile horizontal selector with floating Sunset Orange check badge on active tile
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        channels.forEach { channel ->
                            val selected = channel.storedValue == activeChannel.storedValue
                            val tileBg by animateColorAsState(
                                targetValue = if (selected) MidnightNavy else PureWhite,
                                animationSpec = tween(200),
                                label = "ch_bg_${channel.shortLabel}"
                            )
                            val contentTint by animateColorAsState(
                                targetValue = if (selected) Color(0xFFFF9A4D) else MidnightNavy,
                                animationSpec = tween(200),
                                label = "ch_tint_${channel.shortLabel}"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 6.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        MockRepository.updateProfile { it.copy(communicationPref = channel.storedValue) }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = tileBg,
                                    border = if (selected) null else BorderStroke(1.dp, Color(0xFFE3E9F0)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(72.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = channel.icon,
                                            contentDescription = channel.shortLabel,
                                            tint = contentTint,
                                            modifier = Modifier.size(21.dp)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = channel.shortLabel,
                                            color = contentTint,
                                            fontSize = 12.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (selected) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(22.dp)
                                            .graphicsLayer {
                                                translationX = 4.dp.toPx()
                                                translationY = (-7).dp.toPx()
                                            }
                                            .clip(CircleShape)
                                            .background(PureWhite)
                                            .padding(2.dp)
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

                    // Soft mint info strip with (i) icon
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ContactMintStrip,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = ContactTeal,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(15.dp)
                                    .background(Color(0xFFC7E3DD))
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = activeChannel.description,
                                color = MidnightNavy,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Journey updates section
            AlertGroupHorizontalCard(
                title = "Journey updates",
                row1Icon = Icons.Outlined.LocationOn,
                row1Bg = MintBadgeBg,
                row1Tint = ContactTeal,
                row1Title = "Bus arrival",
                row1Subtitle = "5 minutes before your stop",
                row1Checked = arrivalAlerts,
                onRow1Change = { arrivalAlerts = it },
                row2Icon = Icons.Outlined.Schedule,
                row2Bg = AmberBadgeBg,
                row2Tint = AmberBadgeInk,
                row2Title = "Delays",
                row2Subtitle = "Route slows or detours",
                row2Checked = delayAlerts,
                onRow2Change = { delayAlerts = it }
            )

            // Booking updates section
            AlertGroupHorizontalCard(
                title = "Booking updates",
                row1Icon = Icons.Outlined.Description,
                row1Bg = MintBadgeBg,
                row1Tint = ContactTeal,
                row1Title = "Receipts",
                row1Subtitle = "Booking summary after payment",
                row1Checked = bookingReceipts,
                onRow1Change = { bookingReceipts = it },
                row2Icon = Icons.Outlined.BookmarkBorder,
                row2Bg = SlateBadgeBg,
                row2Tint = MidnightNavy,
                row2Title = "Offers",
                row2Subtitle = "Tours, passes and occasional deals",
                row2Checked = promoUpdates,
                onRow2Change = { promoUpdates = it }
            )

            // Footer note
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = ProfileSubtitleInk,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "You can change these choices anytime in Profile.",
                    color = ProfileSubtitleInk,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun AlertGroupHorizontalCard(
    title: String,
    row1Icon: ImageVector,
    row1Bg: Color,
    row1Tint: Color,
    row1Title: String,
    row1Subtitle: String,
    row1Checked: Boolean,
    onRow1Change: (Boolean) -> Unit,
    row2Icon: ImageVector,
    row2Bg: Color,
    row2Tint: Color,
    row2Title: String,
    row2Subtitle: String,
    row2Checked: Boolean,
    onRow2Change: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            color = MidnightNavy,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.2).sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = PureWhite,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                AlertSettingToggleRow(
                    icon = row1Icon,
                    badgeBg = row1Bg,
                    iconTint = row1Tint,
                    title = row1Title,
                    subtitle = row1Subtitle,
                    checked = row1Checked,
                    onCheckedChange = onRow1Change
                )

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = ProfileRowDivider.copy(alpha = 0.7f), thickness = 1.dp)
                Spacer(Modifier.height(10.dp))

                AlertSettingToggleRow(
                    icon = row2Icon,
                    badgeBg = row2Bg,
                    iconTint = row2Tint,
                    title = row2Title,
                    subtitle = row2Subtitle,
                    checked = row2Checked,
                    onCheckedChange = onRow2Change
                )
            }
        }
    }
}

@Composable
private fun AlertSettingToggleRow(
    icon: ImageVector,
    badgeBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SquircleIconBadge(
            icon = icon,
            badgeBg = badgeBg,
            iconTint = iconTint,
            sizeDp = 38
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
        ) {
            Text(
                text = title,
                color = MidnightNavy,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = ProfileSubtitleInk,
                fontSize = 12.5.sp,
                lineHeight = 16.sp
            )
        }
        BlinkRiseToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            checkedTrackColor = ContactTeal
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5. Privacy and Security Screen
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PrivacySecurityScreen(
    onBack: () -> Unit
) {
    var hideLocationConnect by remember { mutableStateOf(true) }
    var shareEtaWithConductor by remember { mutableStateOf(true) }
    var anonymousAnalytics by remember { mutableStateOf(false) }
    var biometricLock by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfilePageBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Hero Area: Shield illustration in top-right + Back Arrow & Title on left
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.ill_privacy_hero),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .graphicsLayer {
                            translationX = 10.dp.toPx()
                        }
                        .size(width = 166.dp, height = 130.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.58f)
                        .padding(start = 2.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = PureWhite,
                        border = BorderStroke(1.dp, DividerSubtle.copy(alpha = 0.7f)),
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
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Privacy and\nSecurity",
                        color = MidnightNavy,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 31.sp,
                        letterSpacing = (-0.6).sp
                    )
                }
            }

            SubSectionCard(title = "Location & visibility") {
            ProfileSwitchRow(
                icon = Icons.Outlined.VisibilityOff,
                badgeBg = MintBadgeBg,
                iconTint = MintBadgeInk,
                title = "Hide location in Blink Connect",
                subtitle = "Show only general city label",
                checked = hideLocationConnect,
                onCheckedChange = { hideLocationConnect = it }
            )
            HorizontalDivider(color = ProfileRowDivider, thickness = 1.dp)
            ProfileSwitchRow(
                icon = Icons.Outlined.LocationOn,
                badgeBg = BlueBadgeBg,
                iconTint = BlueBadgeInk,
                title = "Share pickup ETA",
                subtitle = "Let your boarding conductor see arrival time",
                checked = shareEtaWithConductor,
                onCheckedChange = { shareEtaWithConductor = it }
            )
            HorizontalDivider(color = ProfileRowDivider, thickness = 1.dp)
            ProfileSwitchRow(
                icon = Icons.Outlined.Security,
                badgeBg = SlateBadgeBg,
                iconTint = SlateBadgeInk,
                title = "Anonymous diagnostics",
                subtitle = "Help improve demo route reliability",
                checked = anonymousAnalytics,
                onCheckedChange = { anonymousAnalytics = it }
            )
        }

        SubSectionCard(title = "Account security") {
            ProfileSwitchRow(
                icon = Icons.Outlined.Fingerprint,
                badgeBg = AmberBadgeBg,
                iconTint = AmberBadgeInk,
                title = "Biometric app lock",
                subtitle = "Require fingerprint to open bookings (demo)",
                checked = biometricLock,
                onCheckedChange = { biometricLock = it }
            )
            HorizontalDivider(color = ProfileRowDivider, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquircleIconBadge(
                    icon = Icons.Outlined.Lock,
                    badgeBg = MintBadgeBg,
                    iconTint = MintBadgeInk
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Two-step OTP login", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MidnightNavy)
                    Text("Enabled for phone sign-in", fontSize = 12.5.sp, color = ProfileSubtitleInk)
                }
                BlinkBadge(text = "Active", tone = BadgeTone.GREEN)
            }
        }

        SubSectionCard(title = "Your data") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquircleIconBadge(
                    icon = Icons.Outlined.Download,
                    badgeBg = BlueBadgeBg,
                    iconTint = BlueBadgeInk
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Download my data", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MidnightNavy)
                    Text("Export bookings & profile summary", fontSize = 12.5.sp, color = ProfileSubtitleInk)
                }
            }
            HorizontalDivider(color = ProfileRowDivider, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquircleIconBadge(
                    icon = Icons.Outlined.DeleteOutline,
                    badgeBg = Color(0xFFFDECEC),
                    iconTint = RedInk
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Clear local cache", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = RedInk)
                    Text("Does not delete your bookings", fontSize = 12.5.sp, color = ProfileSubtitleInk)
                }
            }
        }
    }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 6. Help and Support Screen
// ─────────────────────────────────────────────────────────────────────────────

private data class FaqItem(val question: String, val answer: String)

@Composable
fun HelpSupportScreen(
    onBack: () -> Unit,
    onOpenContactStaff: () -> Unit
) {
    val faqs = remember {
        listOf(
            FaqItem(
                "How accurate is the live bus tracking?",
                "In this demo build, bus positions and ETAs are simulated so you can test the full tracking experience offline."
            ),
            FaqItem(
                "How do I cancel or change a booking?",
                "Open the Bookings tab, select your upcoming ticket, and view details. Demo cancellations update instantly."
            ),
            FaqItem(
                "What if I leave an item on a bus?",
                "Use the Lost & Found section from Home to submit a report and check possible matches held at the depot."
            ),
            FaqItem(
                "Is Blink Ride safe for shared commutes?",
                "All Blink Ride drivers in this prototype display ratings, route overlap, and verified badges. Exact personal details stay hidden."
            )
        )
    }

    var expandedIndex by remember { mutableStateOf<Int?>(0) }
    val categories = remember { listOf("Bus Delay", "Booking", "Lost Item", "App Issue") }
    var selectedCategory by remember { mutableStateOf("Bus Delay") }
    var issueText by remember { mutableStateOf("") }

    ProfileSubScreenShell(
        title = "Help and support",
        subtitle = "FAQs and complaints",
        onBack = onBack
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onOpenContactStaff,
                shape = RoundedCornerShape(22.dp),
                color = BlueBadgeBg,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    Icon(Icons.Outlined.SupportAgent, null, tint = BlueBadgeInk, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Contact staff", color = MidnightNavy, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text("Chat with crew", color = ProfileSectionInk, fontSize = 12.5.sp)
                }
            }
            Surface(
                onClick = { },
                shape = RoundedCornerShape(22.dp),
                color = PeachCardBg,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    Icon(Icons.Outlined.Call, null, tint = AmberBadgeInk, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Helpline", color = MidnightNavy, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text("1800-000-2546", color = ProfileSectionInk, fontSize = 12.5.sp)
                }
            }
        }

        SubSectionCard(title = "Frequently asked questions") {
            faqs.forEachIndexed { idx, faq ->
                val expanded = expandedIndex == idx
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedIndex = if (expanded) null else idx }
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = faq.question,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MidnightNavy,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = ProfileSubtitleInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Text(
                            text = faq.answer,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                if (idx < faqs.lastIndex) {
                    HorizontalDivider(color = ProfileRowDivider, thickness = 1.dp)
                }
            }
        }

        SubSectionCard(title = "Raise a complaint") {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BlinkChipRow(
                    items = categories,
                    selected = selectedCategory,
                    onSelect = { selectedCategory = it }
                )
                OutlinedTextField(
                    value = issueText,
                    onValueChange = { issueText = it },
                    placeholder = { Text("Describe the issue you faced...") },
                    minLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VibrantTeal,
                        unfocusedBorderColor = DividerSubtle,
                        focusedTextColor = MidnightNavy,
                        unfocusedTextColor = MidnightNavy,
                        cursorColor = VibrantTeal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                BlinkPrimaryButton(
                    text = "Submit feedback",
                    enabled = issueText.isNotBlank(),
                    onClick = {
                        issueText = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 7. Terms and Conditions Screen (Light sky blue policy card, no navy blue card)
// ─────────────────────────────────────────────────────────────────────────────

private data class PolicySection(
    val icon: ImageVector,
    val badgeBg: Color,
    val iconTint: Color,
    val title: String,
    val body: String
)

@Composable
fun TermsConditionsScreen(
    onBack: () -> Unit
) {
    val sections = remember {
        listOf(
            PolicySection(
                Icons.Outlined.Info,
                AmberBadgeBg,
                AmberBadgeInk,
                "1. Demo Mode Notice",
                "BlinkBus is currently operating in an interactive demonstration environment. Bus locations, ETAs, fares, cab matches, and payments shown are fictional and for showcase purposes only."
            ),
            PolicySection(
                Icons.Outlined.Description,
                BlueBadgeBg,
                BlueBadgeInk,
                "2. Ticketing & Fares",
                "All seat reservations and fare calculations displayed in the prototype reflect sample city routes. No real financial transaction is processed when confirming a demo booking."
            ),
            PolicySection(
                Icons.Outlined.LocationOn,
                MintBadgeBg,
                MintBadgeInk,
                "3. Tracking & Arrival Estimates",
                "Estimated arrival times are generated dynamically to demonstrate commuter alerts. In production, arrival estimates depend on live vehicle GPS and road conditions."
            ),
            PolicySection(
                Icons.Outlined.Shield,
                MintBadgeBg,
                MintBadgeInk,
                "4. Privacy & Blink Connect",
                "Personal contact details and precise locations are hidden by default. Blink Connect profiles use display names and general city labels to keep commuters safe."
            ),
            PolicySection(
                Icons.Outlined.Gavel,
                SlateBadgeBg,
                SlateBadgeInk,
                "5. Acceptable Use",
                "Users agree to use messaging, Lost & Found reports, and staff communication respectfully and accurately. Misuse may result in restricted access."
            ),
            PolicySection(
                Icons.Outlined.Policy,
                SlateBadgeBg,
                SlateBadgeInk,
                "6. Updates & Contact",
                "These terms may be updated as new features are added to BlinkBus. For questions, reach out via Help and support inside your Profile."
            )
        )
    }

    ProfileSubScreenShell(
        title = "Terms and conditions",
        subtitle = "How BlinkBus works",
        onBack = onBack
    ) {
        // Light blue/sky policy header card (replaces previous navy blue card)
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = BlueBadgeBg,
            border = BorderStroke(1.dp, SoftSkyBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PureWhite.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = BlueBadgeInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    BlinkBadge(text = "VERSION 2.4 DEMO", tone = BadgeTone.TEAL)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Dec 2026",
                        color = ProfileSubtitleInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "BlinkBus Policies & Terms",
                    color = MidnightNavy,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "A plain-language overview of how simulated tracking, bookings, and passenger privacy work in this app.",
                    color = ProfileSectionInk,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        SubSectionCard(title = "Summary of terms") {
            sections.forEachIndexed { idx, section ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    SquircleIconBadge(
                        icon = section.icon,
                        badgeBg = section.badgeBg,
                        iconTint = section.iconTint
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = section.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MidnightNavy
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = section.body,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 19.sp
                        )
                    }
                }
                if (idx < sections.lastIndex) {
                    HorizontalDivider(color = ProfileRowDivider, thickness = 1.dp)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, RedBorder.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.HelpOutline, null, tint = RedInk, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "All demo data stays strictly on your device.",
                    color = MidnightNavy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
