package com.blinkbus.app.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInParent
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blinkbus.app.R
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.ui.components.BlinkBrandLogo
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.pressScale
import com.blinkbus.app.ui.components.BlinkMotion
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.InitialsAvatar
import com.blinkbus.app.ui.theme.BlinkRadii
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusGreen
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val ValidationErrorRed = Color(0xFFEF4444)

@Composable
private fun MovingAmbientGradientBackground(
    modifier: Modifier = Modifier,
    intensity: Float = 1f
) {
    val transition = rememberInfiniteTransition(label = "ambient_gradient")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 17000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_drift"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FB))
    ) {
        val w = size.width
        val h = size.height

        // Orb 1: Faint Sunset Orange drifting smoothly across right / lower-center
        val orangeCenter = Offset(
            x = w * (0.72f + 0.22f * kotlin.math.cos(phase)),
            y = h * (0.64f + 0.16f * kotlin.math.sin(drift))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFF97316).copy(alpha = 0.20f * intensity),
                    Color(0xFFFB923C).copy(alpha = 0.08f * intensity),
                    Color.Transparent
                ),
                center = orangeCenter,
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = orangeCenter
        )

        // Orb 2: Faint Transit Blue drifting smoothly across left / lower-left
        val blueCenter = Offset(
            x = w * (0.24f + 0.22f * kotlin.math.sin(phase * 1.0f + 1.2f)),
            y = h * (0.70f + 0.18f * kotlin.math.cos(drift * 1.0f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF3B82F6).copy(alpha = 0.18f * intensity),
                    Color(0xFF60A5FA).copy(alpha = 0.08f * intensity),
                    Color.Transparent
                ),
                center = blueCenter,
                radius = w * 0.82f
            ),
            radius = w * 0.82f,
            center = blueCenter
        )

        // Orb 3: Very soft top-center cool highlight balancing the header & illustration
        val topCenter = Offset(
            x = w * (0.50f + 0.18f * kotlin.math.cos(drift + 2.1f)),
            y = h * (0.26f + 0.08f * kotlin.math.sin(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF93C5FD).copy(alpha = 0.14f * intensity),
                    Color.Transparent
                ),
                center = topCenter,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = topCenter
        )
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scaleAnim = remember { Animatable(0.86f) }
    val alphaAnim = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launchFadeAndProgress(scaleAnim, alphaAnim, progressAnim)
        onFinished()
    }

    val pulse = rememberInfiniteTransition(label = "splash_pulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "splash_ring"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Matching moving blue + orange ambient background
        MovingAmbientGradientBackground(intensity = 1.15f)

        // Centered frosted-glass logo vessel + editorial wordmark
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    alpha = alphaAnim.value
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Soft breathing aura ring
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .graphicsLayer {
                            scaleX = ringScale
                            scaleY = ringScale
                        }
                        .clip(RoundedCornerShape(40.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF3B82F6).copy(alpha = 0.14f),
                                    Color(0xFFF97316).copy(alpha = 0.14f)
                                )
                            )
                        )
                )

                // Frosted glass card framing the BlinkBus mark
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    PureWhite.copy(alpha = 0.82f),
                                    PureWhite.copy(alpha = 0.56f)
                                )
                            )
                        )
                        .border(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    PureWhite.copy(alpha = 0.95f),
                                    PureWhite.copy(alpha = 0.45f)
                                )
                            ),
                            shape = RoundedCornerShape(30.dp)
                        )
                ) {
                    BlinkBrandLogo(size = 64.dp, badgeBg = MidnightNavy)
                }
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "BlinkBus",
                color = MidnightNavy,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "ONE APP  ·  EVERY JOURNEY",
                color = VibrantTeal,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp
            )
        }

        // Clean frosted bottom progress line
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 44.dp)
                .graphicsLayer { alpha = alphaAnim.value },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(124.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MidnightNavy.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressAnim.value.coerceIn(0f, 1f))
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(MidnightNavy, VibrantTeal)
                            )
                        )
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Endless Possibilities",
                color = TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp
            )
        }
    }
}

private suspend fun launchFadeAndProgress(
    scaleAnim: Animatable<Float, *>,
    alphaAnim: Animatable<Float, *>,
    progressAnim: Animatable<Float, *>
) {
    kotlinx.coroutines.coroutineScope {
        scaleAnim.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 260f))
        alphaAnim.animateTo(1f, tween(380))
    }
    progressAnim.animateTo(1f, tween(1350, easing = FastOutSlowInEasing))
    delay(150)
}

private data class OnboardingPageData(
    val eyebrow: String,
    val title: String,
    val description: String,
    val highlights: List<String>,
    @param:DrawableRes val illustrationRes: Int
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pages = remember {
        listOf(
            OnboardingPageData(
                eyebrow = "LIVE TRACKING",
                title = "Track every bus\nbefore you step out",
                description = "Follow live route progress, check reliable arrival windows, and get stop alerts before your bus arrives.",
                highlights = listOf(
                    "Real-time stop-by-stop route view",
                    "Arrival alerts right when you need them"
                ),
                illustrationRes = R.drawable.ill_onboarding_track
            ),
            OnboardingPageData(
                eyebrow = "MULTI-MODAL",
                title = "One tap for buses,\nrides & city tours",
                description = "Reserve bus seats in seconds, share a Blink Ride heading your way, or explore curated sightseeing loops.",
                highlights = listOf(
                    "Instant seat selection & passes",
                    "Shared rides & local sightseeing routes"
                ),
                illustrationRes = R.drawable.ill_onboarding_move
            ),
            OnboardingPageData(
                eyebrow = "ALL-IN-ONE",
                title = "Everything else\nyour journey needs",
                description = "Report and recover lost items, unwind with offline games, and connect with fellow travellers privately.",
                highlights = listOf(
                    "Verified Lost & Found recovery desk",
                    "Offline games & privacy-first chat"
                ),
                illustrationRes = R.drawable.ill_onboarding_connect
            )
        )
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == pages.lastIndex

    val ctaBg by animateColorAsState(
        targetValue = if (isLastPage) VibrantTeal else MidnightNavy,
        animationSpec = tween(260),
        label = "onboarding_cta_bg"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Living faint blue + orange moving ambient gradient behind BOTH illustration & glass panel
        MovingAmbientGradientBackground(intensity = 1.0f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // 1. Clean Top Header Bar — always over clear open background, never touching illustrations
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BlinkBrandLogo(size = 32.dp, badgeBg = MidnightNavy)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "BlinkBus",
                    style = MaterialTheme.typography.titleSmall,
                    color = MidnightNavy,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp
                )
                Spacer(Modifier.weight(1f))
                AnimatedVisibility(
                    visible = !isLastPage,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(180))
                ) {
                    Text(
                        text = "Skip",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                MockRepository.completeOnboarding()
                                onComplete()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // 2. Illustration zone — slightly higher and bigger, still clear of top header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.42f)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { idx ->
                    val pageOffset = (pagerState.currentPage - idx) + pagerState.currentPageOffsetFraction
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = pages[idx].illustrationRes),
                            contentDescription = pages[idx].title,
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = 1.12f
                                    scaleY = 1.12f
                                    translationY = -12f
                                    translationX = pageOffset * -48f
                                    alpha = (1f - kotlin.math.abs(pageOffset) * 0.35f).coerceIn(0.35f, 1f)
                                }
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // 3. Frosted Glass Content Card over the drifting faint blue + orange gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.58f)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PureWhite.copy(alpha = 0.66f),
                                PureWhite.copy(alpha = 0.46f),
                                PureWhite.copy(alpha = 0.58f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                PureWhite.copy(alpha = 0.90f),
                                PureWhite.copy(alpha = 0.38f)
                            )
                        ),
                        shape = RoundedCornerShape(30.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 26.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    AnimatedContent(
                        targetState = currentPage,
                        transitionSpec = {
                            (fadeIn(tween(260)) + androidx.compose.animation.slideInVertically(tween(260)) { it / 14 }) togetherWith
                                (fadeOut(tween(170)))
                        },
                        label = "onboarding_copy"
                    ) { idx ->
                        val item = pages[idx]
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(VibrantTeal)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = item.eyebrow,
                                    color = VibrantTeal,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.4.sp
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = "0${idx + 1} / 0${pages.size}",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            Text(
                                text = item.title,
                                color = MidnightNavy,
                                fontSize = 29.sp,
                                lineHeight = 35.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.6).sp
                            )

                            Spacer(Modifier.height(14.dp))

                            Text(
                                text = item.description,
                                color = TextSecondary,
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.Normal
                            )

                            Spacer(Modifier.height(24.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                item.highlights.forEach { line ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(PureWhite.copy(alpha = 0.78f))
                                                .border(0.8.dp, PureWhite, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MidnightNavy,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = line,
                                            color = MidnightNavy,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Navigation Row: Capsule indicators (left) + Primary CTA (right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(pages.size) { index ->
                                val active = index == currentPage
                                val width by animateDpAsState(
                                    targetValue = if (active) 26.dp else 7.dp,
                                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                                    label = "onboarding_dot_$index"
                                )
                                val color by animateColorAsState(
                                    targetValue = if (active) VibrantTeal else MidnightNavy.copy(alpha = 0.16f),
                                    animationSpec = tween(220),
                                    label = "onboarding_dot_color_$index"
                                )
                                Box(
                                    modifier = Modifier
                                        .height(7.dp)
                                        .width(width)
                                        .clip(CircleShape)
                                        .background(color)
                                        .clickable {
                                            scope.launch {
                                                pagerState.animateScrollToPage(index)
                                            }
                                        }
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                if (!isLastPage) {
                                    scope.launch {
                                        pagerState.animateScrollToPage(currentPage + 1)
                                    }
                                } else {
                                    MockRepository.completeOnboarding()
                                    onComplete()
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = ctaBg,
                            modifier = Modifier
                                .height(52.dp)
                                .pressScale(0.96f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isLastPage) "Get Started" else "Continue",
                                    color = PureWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
    onSignedIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val isImeVisible = WindowInsets.isImeVisible

    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    var usernameError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val usernameShake = remember { Animatable(0f) }
    val passwordShake = remember { Animatable(0f) }

    // Smooth keyboard-driven illustration collapse (keeps header anchored neatly under status bar!)
    val imeProgress by animateFloatAsState(
        targetValue = if (isImeVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "login_ime_progress"
    )

    LaunchedEffect(usernameError) {
        if (usernameError != null) {
            delay(3000L)
            usernameError = null
        }
    }
    LaunchedEffect(passwordError) {
        if (passwordError != null) {
            delay(3000L)
            passwordError = null
        }
    }

    suspend fun triggerShake(anim: Animatable<Float, *>) {
        val d = with(density) { 8.dp.toPx() }
        ValidationHaptics.pulse(view)
        anim.snapTo(0f)
        anim.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 380
                -d at 50
                d at 105
                -d * 0.75f at 165
                d * 0.75f at 220
                -d * 0.4f at 275
                d * 0.4f at 325
                0f at 380
            }
        )
    }

    fun handleLogin() {
        val trimmed = identifier.trim()
        if (trimmed.isEmpty()) {
            usernameError = "Enter email or phone number"
            scope.launch { triggerShake(usernameShake) }
            return
        }
        if (password.isEmpty()) {
            passwordError = "Please enter your password"
            scope.launch { triggerShake(passwordShake) }
            return
        }
        focusManager.clearFocus()
        val displayFirst = trimmed.substringBefore("@").substringBefore(" ").replaceFirstChar { it.uppercase() }
        MockRepository.resetHomeEntranceFlag()
        MockRepository.signIn(name = displayFirst.ifBlank { "Aarav Sharma" }, email = trimmed)
        onSignedIn()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
    ) {
        // Full-bleed living background never translates or clips behind status bar / keyboard
        MovingAmbientGradientBackground(intensity = 1.05f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height((18f * (1f - imeProgress)).dp))

            // Centered App Icon + Name (no outer white box, no subtitle underneath!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                BlinkBrandLogo(size = 40.dp, badgeBg = MidnightNavy)
                Spacer(Modifier.width(11.dp))
                Text(
                    text = "BlinkBus",
                    color = MidnightNavy,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp
                )
            }

            // Illustration #1 — gracefully shrinks & fades as keyboard opens
            val illHeight = (212f * (1f - imeProgress)).dp
            if (illHeight > 1.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(illHeight)
                        .graphicsLayer {
                            alpha = (1f - imeProgress * 1.25f).coerceIn(0f, 1f)
                            val s = 1.06f - imeProgress * 0.14f
                            scaleX = s
                            scaleY = s
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedSignInBusIllustration(
                        modifier = Modifier.fillMaxSize().padding(top = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height((10f + 4f * imeProgress).dp))

            // Centered "Welcome Back" title (no sub-text paragraph!)
            Text(
                text = "Welcome Back",
                color = MidnightNavy,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height((20f - 4f * imeProgress).dp))

            // Frosted Glass Form Card
            FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    StudySphereInputCard(
                        value = identifier,
                        onValueChange = {
                            identifier = it
                            if (usernameError != null) usernameError = null
                        },
                        placeholder = "Email or phone number",
                        leadingIcon = Icons.Outlined.Person,
                        errorText = usernameError,
                        shakeOffsetPx = usernameShake.value,
                        imeAction = ImeAction.Next,
                        onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                    )

                    Spacer(Modifier.height(14.dp))

                    StudySphereInputCard(
                        value = password,
                        onValueChange = {
                            password = it
                            if (passwordError != null) passwordError = null
                        },
                        placeholder = "Password",
                        leadingIcon = Icons.Outlined.Lock,
                        errorText = passwordError,
                        shakeOffsetPx = passwordShake.value,
                        isPassword = true,
                        isPasswordVisible = isPasswordVisible,
                        onTogglePassword = { isPasswordVisible = !isPasswordVisible },
                        imeAction = ImeAction.Done,
                        onImeAction = { handleLogin() }
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 18.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = "Forgot Password?",
                            color = VibrantTeal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onForgotPassword)
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        onClick = { handleLogin() },
                        shape = RoundedCornerShape(999.dp),
                        color = MidnightNavy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .pressScale(0.97f)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sign In", color = PureWhite, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = PureWhite, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MidnightNavy.copy(alpha = 0.12f))
                        Text(
                            text = "or continue with",
                            color = TextMuted,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MidnightNavy.copy(alpha = 0.12f))
                    }

                    Spacer(Modifier.height(14.dp))

                    Surface(
                        onClick = {
                            MockRepository.resetHomeEntranceFlag()
                            MockRepository.signIn(name = "Aarav Sharma", email = "aarav.demo@blinkbus.app")
                            onSignedIn()
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = PureWhite.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.95f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .pressScale(0.97f)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_google_g),
                                contentDescription = "Continue with Google",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Continue with Google",
                                color = MidnightNavy,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Bottom Sign Up link
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "New to BlinkBus? ", color = TextSecondary, fontSize = 14.sp)
                Text(
                    text = "Create account",
                    color = VibrantTeal,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onCreateAccount)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun FrostedGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = 0.70f),
                        PureWhite.copy(alpha = 0.48f),
                        PureWhite.copy(alpha = 0.62f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(PureWhite.copy(alpha = 0.92f), PureWhite.copy(alpha = 0.42f))
                ),
                shape = RoundedCornerShape(30.dp)
            )
            .padding(horizontal = 22.dp, vertical = 24.dp)
    ) {
        content()
    }
}

@Composable
private fun StudySphereInputCard(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    errorText: String?,
    shakeOffsetPx: Float,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {}
) {
    var hasFocus by remember { mutableStateOf(false) }
    val hasError = errorText != null

    val targetStrokeColor = when {
        hasError -> ValidationErrorRed
        hasFocus -> VibrantTeal
        else -> PureWhite.copy(alpha = 0.92f)
    }
    val strokeColor by animateColorAsState(
        targetValue = targetStrokeColor,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "stroke_color"
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            hasError -> ValidationErrorRed
            hasFocus -> VibrantTeal
            else -> MidnightNavy.copy(alpha = 0.55f)
        },
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "icon_tint"
    )
    val strokeWidth by animateDpAsState(
        targetValue = if (hasError || hasFocus) 1.8.dp else 1.dp,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "stroke_w"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite.copy(alpha = if (hasFocus) 0.90f else 0.68f),
            border = BorderStroke(strokeWidth, strokeColor),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = shakeOffsetPx }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(start = 16.dp, end = if (isPassword) 6.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = TextMuted,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = MidnightNavy,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(VibrantTeal),
                        visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
                            imeAction = imeAction
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { onImeAction() },
                            onDone = { onImeAction() }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { hasFocus = it.isFocused }
                    )
                }
                if (isPassword && onTogglePassword != null) {
                    IconButton(onClick = onTogglePassword, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = "Toggle password visibility",
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = hasError,
            enter = expandVertically(tween(260, easing = FastOutSlowInEasing)) + fadeIn(tween(220)),
            exit = shrinkVertically(tween(220, easing = FastOutSlowInEasing)) + fadeOut(tween(180))
        ) {
            Text(
                text = errorText.orEmpty(),
                color = ValidationErrorRed,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 6.dp, top = 5.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onContinueOtp: () -> Unit
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val successGreen = Color(0xFF22A559)
    val isImeVisible = WindowInsets.isImeVisible

    var step by remember { mutableIntStateOf(1) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var showConfirmPass by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }
    var flashUnmetCriteria by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    val nameShake = remember { Animatable(0f) }
    val emailShake = remember { Animatable(0f) }
    val phoneShake = remember { Animatable(0f) }
    val passShake = remember { Animatable(0f) }
    val confirmShake = remember { Animatable(0f) }

    val imeProgress by animateFloatAsState(
        targetValue = if (isImeVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "signup_ime_progress"
    )

    val step2Progress by animateFloatAsState(
        targetValue = if (step == 2) 1f else 0f,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "step2_bar"
    )
    val submitBtnColor by animateColorAsState(
        targetValue = if (isSuccess) successGreen else VibrantTeal,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "signup_btn_color"
    )

    val criteriaDefs = remember {
        listOf<Pair<String, (String) -> Boolean>>(
            "8+ characters" to { it.length >= 8 },
            "Uppercase letter" to { s -> s.any { it.isUpperCase() } },
            "A number" to { s -> s.any { it.isDigit() } },
            "A symbol" to { s -> s.any { !it.isLetterOrDigit() } }
        )
    }

    suspend fun shakeField(anim: Animatable<Float, *>) {
        val d = with(density) { 8.dp.toPx() }
        ValidationHaptics.pulse(view)
        anim.snapTo(0f)
        anim.animateTo(
            0f,
            animationSpec = keyframes {
                durationMillis = 380
                -d at 50; d at 105; -d * 0.75f at 165; d * 0.75f at 220; -d * 0.4f at 275; d * 0.4f at 325; 0f at 380
            }
        )
    }

    LaunchedEffect(nameError) { if (nameError != null) { delay(3000L); nameError = null } }
    LaunchedEffect(emailError) { if (emailError != null) { delay(3000L); emailError = null } }
    LaunchedEffect(phoneError) { if (phoneError != null) { delay(3000L); phoneError = null } }
    LaunchedEffect(passError) {
        if (passError != null) {
            delay(3000L)
            passError = null
            flashUnmetCriteria = false
        }
    }
    LaunchedEffect(confirmError) { if (confirmError != null) { delay(3000L); confirmError = null } }

    LaunchedEffect(pass) {
        if (flashUnmetCriteria && criteriaDefs.all { it.second(pass) }) {
            flashUnmetCriteria = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
    ) {
        MovingAmbientGradientBackground(intensity = 1.05f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar anchored cleanly beneath status bar (never drifts or leaves blank gaps!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (!isSubmitting) { if (step == 2) step = 1 else onBack() } },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.72f))
                        .border(1.dp, PureWhite.copy(alpha = 0.9f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MidnightNavy, modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "0$step / 02",
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp
                )
            }

            Spacer(Modifier.height(28.dp))

            // Capsule 2-step progress indicator
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f).height(4.dp).clip(CircleShape).background(VibrantTeal))
                Box(modifier = Modifier.weight(1f).height(4.dp).clip(CircleShape).background(MidnightNavy.copy(alpha = 0.12f))) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = step2Progress
                                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                            }
                            .background(VibrantTeal)
                    )
                }
            }

            // Illustrations #3 (Step 1) and #4 (Step 2) — matching companion pair that morphs smoothly!
            val illHeight = (158f * (1f - imeProgress)).dp
            if (illHeight > 1.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(illHeight)
                        .graphicsLayer {
                            alpha = (1f - imeProgress * 1.25f).coerceIn(0f, 1f)
                            val s = 1f - imeProgress * 0.14f
                            scaleX = s
                            scaleY = s
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = { fadeIn(tween(340)) togetherWith fadeOut(tween(260)) },
                        label = "signup_illustration_morph"
                    ) { s ->
                        Image(
                            painter = painterResource(
                                id = if (s == 1) R.drawable.ill_auth_signup_1 else R.drawable.ill_auth_signup_2
                            ),
                            contentDescription = "Create account step $s illustration",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(top = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height((8f + 6f * imeProgress).dp))

            // Centered step title (no cluttered sub-text)
            Text(
                text = if (step == 1) "Create Account" else "Secure Account",
                color = MidnightNavy,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height((18f - 4f * imeProgress).dp))

            // Frosted Glass Form Card
            FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { BlinkMotion.slideHorizontal(forward = targetState > initialState) },
                    label = "signup_steps"
                ) { currentStep ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (currentStep == 1) {
                            StudySphereInputCard(
                                value = name,
                                onValueChange = { name = it; if (nameError != null) nameError = null },
                                placeholder = "Full Name",
                                leadingIcon = Icons.Outlined.Person,
                                errorText = nameError,
                                shakeOffsetPx = nameShake.value,
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                            StudySphereInputCard(
                                value = email,
                                onValueChange = { email = it; if (emailError != null) emailError = null },
                                placeholder = "Email Address",
                                leadingIcon = Icons.Outlined.Email,
                                errorText = emailError,
                                shakeOffsetPx = emailShake.value,
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                            StudySphereInputCard(
                                value = phone,
                                onValueChange = { phone = it; if (phoneError != null) phoneError = null },
                                placeholder = "Phone Number (Optional)",
                                leadingIcon = Icons.Outlined.Phone,
                                errorText = phoneError,
                                shakeOffsetPx = phoneShake.value,
                                imeAction = ImeAction.Done,
                                onImeAction = { focusManager.clearFocus() }
                            )
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                onClick = {
                                    if (name.trim().isEmpty()) {
                                        nameError = "Please enter your full name"
                                        scope.launch { shakeField(nameShake) }
                                        return@Surface
                                    }
                                    val eErr = AuthInputValidator.validateEmail(email)
                                    if (eErr != null) {
                                        emailError = eErr
                                        scope.launch { shakeField(emailShake) }
                                        return@Surface
                                    }
                                    val pErr = AuthInputValidator.validateOptionalPhone(phone)
                                    if (pErr != null) {
                                        phoneError = pErr
                                        scope.launch { shakeField(phoneShake) }
                                        return@Surface
                                    }
                                    focusManager.clearFocus()
                                    step = 2
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = MidnightNavy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .pressScale(0.97f)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Continue", color = PureWhite, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                }
                            }
                        } else {
                            StudySphereInputCard(
                                value = pass,
                                onValueChange = {
                                    pass = it
                                    if (passError != null) { passError = null; flashUnmetCriteria = false }
                                },
                                placeholder = "Password",
                                leadingIcon = Icons.Outlined.Lock,
                                errorText = passError,
                                shakeOffsetPx = passShake.value,
                                isPassword = true,
                                isPasswordVisible = showPass,
                                onTogglePassword = { showPass = !showPass },
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                            )

                            Column(
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                criteriaDefs.forEach { (label, matcher) ->
                                    val met = matcher(pass)
                                    val rowColor by animateColorAsState(
                                        targetValue = when {
                                            met -> successGreen
                                            flashUnmetCriteria -> ValidationErrorRed
                                            else -> TextSecondary
                                        },
                                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                                        label = "crit_color_$label"
                                    )
                                    val checkScale by animateFloatAsState(
                                        targetValue = if (met) 1f else 0f,
                                        animationSpec = spring(dampingRatio = 0.68f, stiffness = 460f),
                                        label = "crit_check_scale_$label"
                                    )
                                    val checkAlpha by animateFloatAsState(
                                        targetValue = if (met) 1f else 0f,
                                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                                        label = "crit_check_alpha_$label"
                                    )
                                    val dotScale by animateFloatAsState(
                                        targetValue = if (met) 0f else 1f,
                                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                                        label = "crit_dot_scale_$label"
                                    )
                                    val circleSize by animateDpAsState(
                                        targetValue = if (met) 20.dp else 18.dp,
                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                                        label = "crit_size_$label"
                                    )
                                    val badgeTopColor by animateColorAsState(
                                        targetValue = when {
                                            met -> successGreen.copy(alpha = 0.72f)
                                            flashUnmetCriteria -> ValidationErrorRed.copy(alpha = 0.16f)
                                            else -> PureWhite.copy(alpha = 0.72f)
                                        },
                                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                                        label = "crit_bg_top_$label"
                                    )
                                    val badgeBottomColor by animateColorAsState(
                                        targetValue = when {
                                            met -> successGreen.copy(alpha = 0.48f)
                                            flashUnmetCriteria -> ValidationErrorRed.copy(alpha = 0.10f)
                                            else -> PureWhite.copy(alpha = 0.52f)
                                        },
                                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                                        label = "crit_bg_bot_$label"
                                    )
                                    val badgeBorderColor by animateColorAsState(
                                        targetValue = when {
                                            met -> PureWhite.copy(alpha = 0.78f)
                                            flashUnmetCriteria -> ValidationErrorRed.copy(alpha = 0.42f)
                                            else -> PureWhite.copy(alpha = 0.85f)
                                        },
                                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                                        label = "crit_border_$label"
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(circleSize)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(badgeTopColor, badgeBottomColor)
                                                        )
                                                    )
                                                    .border(0.9.dp, badgeBorderColor, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                // Unmet dot smoothly shrinks out
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .graphicsLayer {
                                                            scaleX = dotScale
                                                            scaleY = dotScale
                                                            alpha = dotScale
                                                        }
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (flashUnmetCriteria) ValidationErrorRed else MidnightNavy.copy(alpha = 0.28f)
                                                        )
                                                )
                                                // Crisp white checkmark smoothly springs in over frosted green circle
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = PureWhite,
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .graphicsLayer {
                                                            scaleX = checkScale
                                                            scaleY = checkScale
                                                            alpha = checkAlpha
                                                        }
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = rowColor)
                                    }
                                }
                            }

                            StudySphereInputCard(
                                value = confirm,
                                onValueChange = { confirm = it; if (confirmError != null) confirmError = null },
                                placeholder = "Confirm Password",
                                leadingIcon = Icons.Outlined.Lock,
                                errorText = confirmError,
                                shakeOffsetPx = confirmShake.value,
                                isPassword = true,
                                isPasswordVisible = showConfirmPass,
                                onTogglePassword = { showConfirmPass = !showConfirmPass },
                                imeAction = ImeAction.Done,
                                onImeAction = { focusManager.clearFocus() }
                            )
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                onClick = {
                                    if (isSubmitting) return@Surface
                                    val allMet = criteriaDefs.all { it.second(pass) }
                                    if (!allMet) {
                                        passError = "Please meet all password requirements"
                                        flashUnmetCriteria = true
                                        scope.launch { shakeField(passShake) }
                                        return@Surface
                                    }
                                    if (confirm != pass) {
                                        confirmError = "Passwords do not match"
                                        scope.launch { shakeField(confirmShake) }
                                        return@Surface
                                    }
                                    focusManager.clearFocus()
                                    isSubmitting = true
                                    MockRepository.updateProfile {
                                        it.copy(
                                            fullName = name.trim(),
                                            firstName = name.trim().substringBefore(" "),
                                            email = email.trim(),
                                            phone = phone.trim().ifBlank { "+91 98XXX XX410" }
                                        )
                                    }
                                    scope.launch {
                                        delay(550L)
                                        isSuccess = true
                                        delay(650L)
                                        onContinueOtp()
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = submitBtnColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .pressScale(0.97f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        isSuccess -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.CheckCircle, null, tint = PureWhite, modifier = Modifier.size(20.dp))
                                            Text("Account Created", color = PureWhite, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        isSubmitting -> CircularProgressIndicator(color = PureWhite, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                                        else -> Text("Create Account", color = PureWhite, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun OtpVerificationScreen(onBack: () -> Unit, onVerified: () -> Unit) {
    var code by remember { mutableStateOf("4281") }
    var countdown by remember { mutableIntStateOf(30) }
    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown--
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey)) {
        BlinkTopBar(title = "OTP Verification", subtitle = "Demo code pre-filled", onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(16.dp))
            Text("Enter Verification Code", style = MaterialTheme.typography.titleLarge, color = MidnightNavy)
            Spacer(Modifier.height(8.dp))
            Text("Enter the 4-digit demonstration code to continue setup.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { idx ->
                    val ch = code.getOrNull(idx)?.toString() ?: ""
                    Box(
                        modifier = Modifier.size(58.dp).clip(RoundedCornerShape(14.dp)).background(PureWhite).border(1.5.dp, if (ch.isNotEmpty()) VibrantTeal else DividerSubtle, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ch, style = MaterialTheme.typography.headlineMedium, color = MidnightNavy)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            OutlinedTextField(
                value = code,
                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) code = it },
                label = { Text("4-digit code") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(BlinkRadii.Input), modifier = Modifier.width(180.dp)
            )
            Spacer(Modifier.height(12.dp))
            if (countdown > 0) {
                Text("Resend code in ${countdown}s", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            } else {
                TextButton(onClick = { countdown = 30 }) { Text("Resend Demo Code", color = VibrantTeal) }
            }
            Spacer(Modifier.height(24.dp))
            BlinkPrimaryButton(text = "Verify & Continue", enabled = code.length == 4, onClick = onVerified, modifier = Modifier.fillMaxWidth())
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    val view = LocalView.current
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val successGreen = Color(0xFF22A559)
    val isImeVisible = WindowInsets.isImeVisible

    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var isAnimatingReset by remember { mutableStateOf(false) }
    var showSentMessage by remember { mutableStateOf(false) }
    val shakeAnim = remember { Animatable(0f) }

    val imeProgress by animateFloatAsState(
        targetValue = if (isImeVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "forgot_ime_progress"
    )

    val buttonColor by animateColorAsState(
        targetValue = if (isAnimatingReset) successGreen else MidnightNavy,
        animationSpec = tween(400, easing = FastOutSlowInEasing),
        label = "reset_btn_color"
    )

    LaunchedEffect(emailError) {
        if (emailError != null) {
            delay(3000L)
            emailError = null
        }
    }

    LaunchedEffect(isAnimatingReset) {
        if (isAnimatingReset) {
            delay(2950L)
            isAnimatingReset = false
        }
    }

    suspend fun pulseAndShake() {
        val d = with(density) { 8.dp.toPx() }
        ValidationHaptics.pulse(view)
        shakeAnim.snapTo(0f)
        shakeAnim.animateTo(
            0f,
            animationSpec = keyframes {
                durationMillis = 380
                -d at 50; d at 105; -d * 0.75f at 165; d * 0.75f at 220; -d * 0.4f at 275; d * 0.4f at 325; 0f at 380
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
    ) {
        MovingAmbientGradientBackground(intensity = 1.05f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top back button anchored cleanly under status bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.72f))
                        .border(1.dp, PureWhite.copy(alpha = 0.9f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MidnightNavy, modifier = Modifier.size(19.dp))
                }
            }

            Spacer(Modifier.height((10f * (1f - imeProgress)).dp))

            // Centered App Icon + Name (no outer white box, no subtitle underneath!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                BlinkBrandLogo(size = 40.dp, badgeBg = MidnightNavy)
                Spacer(Modifier.width(11.dp))
                Text(
                    text = "BlinkBus",
                    color = MidnightNavy,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp
                )
            }

            // Illustration #2 — gracefully shrinks & fades as keyboard opens
            val illHeight = (182f * (1f - imeProgress)).dp
            if (illHeight > 1.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(illHeight)
                        .graphicsLayer {
                            alpha = (1f - imeProgress * 1.25f).coerceIn(0f, 1f)
                            val s = 1f - imeProgress * 0.14f
                            scaleX = s
                            scaleY = s
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ill_auth_forgot),
                        contentDescription = "Forgot Password Illustration",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(top = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height((12f + 6f * imeProgress).dp))

            // Centered "Forgot Password" title (no sub-text paragraph!)
            Text(
                text = "Forgot Password",
                color = MidnightNavy,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height((22f - 4f * imeProgress).dp))

            // Frosted Glass Reset Card
            FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    StudySphereInputCard(
                        value = email,
                        onValueChange = { email = it; if (emailError != null) emailError = null },
                        placeholder = "Email Address",
                        leadingIcon = Icons.Outlined.Email,
                        errorText = emailError,
                        shakeOffsetPx = shakeAnim.value,
                        imeAction = ImeAction.Done,
                        onImeAction = { focusManager.clearFocus() }
                    )

                    Spacer(Modifier.height(18.dp))

                    Surface(
                        onClick = {
                            if (isAnimatingReset) return@Surface
                            val validationErr = AuthInputValidator.validateEmail(email)
                            if (validationErr != null) {
                                emailError = validationErr
                                scope.launch { pulseAndShake() }
                                return@Surface
                            }
                            emailError = null
                            focusManager.clearFocus()
                            isAnimatingReset = true
                            showSentMessage = true
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = buttonColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .pressScale(0.97f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = isAnimatingReset,
                                contentAlignment = Alignment.Center,
                                transitionSpec = {
                                    val transform = if (targetState) {
                                        (androidx.compose.animation.slideInVertically(tween(280, delayMillis = 90, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(240, delayMillis = 90))) togetherWith
                                            (androidx.compose.animation.slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { -it } + fadeOut(tween(180)))
                                    } else {
                                        (androidx.compose.animation.slideInVertically(tween(280, delayMillis = 110, easing = FastOutSlowInEasing)) { -it } + fadeIn(tween(240, delayMillis = 110))) togetherWith
                                            (androidx.compose.animation.slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(180)))
                                    }
                                    transform.using(androidx.compose.animation.SizeTransform(clip = false))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = "reset_btn_label"
                            ) { isSent ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSent) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.CheckCircle, null, tint = PureWhite, modifier = Modifier.size(20.dp))
                                            Text("Link Sent", color = PureWhite, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    } else {
                                        Text("Send Reset Link", color = PureWhite, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = showSentMessage,
                        enter = fadeIn(tween(260, delayMillis = 140)) + expandVertically(tween(260))
                    ) {
                        Text(
                            text = "We've sent a password reset link to your email address (simulated).",
                            style = MaterialTheme.typography.bodySmall,
                            color = successGreen,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Bottom Return to Sign In link
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Remember your password? ", color = TextSecondary, fontSize = 14.sp)
                Text(
                    text = "Sign In",
                    color = VibrantTeal,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ProfileSetupScreen(onFinish: () -> Unit) {
    var selectedLang by remember { mutableStateOf("English") }
    var commPref by remember { mutableStateOf("Text preferred") }
    val langs = listOf("English", "Hindi", "Regional")
    val prefs = listOf("Text preferred", "Voice & Text", "Quiet mode")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudGrey)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Personalize Your Experience", style = MaterialTheme.typography.headlineMedium, color = MidnightNavy, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text("You can update these preferences anytime in Profile.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.height(24.dp))
        InitialsAvatar("AS", size = 84.dp, backgroundColor = VibrantTealSoft, textColor = MidnightNavy)
        Spacer(Modifier.height(20.dp))

        BlinkCard(modifier = Modifier.fillMaxWidth()) {
            Text("Preferred Language", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                langs.forEach { l ->
                    val sel = l == selectedLang
                    Surface(onClick = { selectedLang = l }, shape = RoundedCornerShape(BlinkRadii.Pill), color = if (sel) MidnightNavy else LightBlueGrey) {
                        Text(l, color = if (sel) PureWhite else MidnightNavy, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Communication Style (Optional)", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                prefs.forEach { p ->
                    val sel = p == commPref
                    Surface(
                        onClick = { commPref = p },
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) VibrantTealSoft else CloudGrey,
                        border = BorderStroke(1.dp, if (sel) VibrantTeal else DividerSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(p, style = MaterialTheme.typography.bodyMedium, color = MidnightNavy, modifier = Modifier.weight(1f))
                            if (sel) Icon(Icons.Rounded.CheckCircle, null, tint = VibrantTeal, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        BlinkPrimaryButton(
            text = "Enter BlinkBus",
            onClick = {
                MockRepository.updateProfile { it.copy(language = selectedLang, communicationPref = commPref) }
                MockRepository.resetHomeEntranceFlag()
                MockRepository.signIn()
                onFinish()
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
