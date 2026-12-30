package com.blinkbus.app.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.ui.components.BadgeTone
import com.blinkbus.app.ui.components.BlinkBadge
import com.blinkbus.app.ui.components.BlinkCard
import com.blinkbus.app.ui.components.BlinkChipRow
import com.blinkbus.app.ui.components.BlinkPrimaryButton
import com.blinkbus.app.ui.components.BlinkSecondaryButton
import com.blinkbus.app.ui.components.BlinkTopBar
import com.blinkbus.app.ui.components.pressScale
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.LightBlueGrey
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusAmber
import com.blinkbus.app.ui.theme.StatusBlue
import com.blinkbus.app.ui.theme.StatusGreen
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.VibrantTealSoft
import kotlinx.coroutines.delay

private data class GameItem(
    val id: String,
    val title: String,
    val category: String,
    val desc: String,
    val icon: ImageVector,
    val accent: Color,
    val bannerBg: Color,
    val chipBg: Color,
    val chipText: Color,
    val playable: Boolean
)

@Composable
fun OfflineGamesScreen(
    onBack: (() -> Unit)? = null,
    onOpenGame: ((String) -> Unit)? = null
) {
    val scores by MockRepository.gameScores.collectAsState()
    var localActiveGame by remember { mutableStateOf<String?>(null) }
    var category by remember { mutableStateOf("All Games") }

    if (onOpenGame == null && localActiveGame != null) {
        GameDetailScreen(gameId = localActiveGame!!, onBack = { localActiveGame = null })
        return
    }

    val openGame: (String) -> Unit = { id ->
        if (onOpenGame != null) onOpenGame(id) else localActiveGame = id
    }

    val games = remember {
        listOf(
            GameItem(
                id = "sudoku",
                title = "Sudoku 4×4",
                category = "Puzzle",
                desc = "Fill every row, column & box with 1–4.",
                icon = Icons.Rounded.GridOn,
                accent = Color(0xFF2053B8),
                bannerBg = Color(0xFFE5EEFC),
                chipBg = Color(0xFFE5EEFC),
                chipText = Color(0xFF1D4491),
                playable = true
            ),
            GameItem(
                id = "memory",
                title = "Memory Match",
                category = "Brain Training",
                desc = "Flip and pair transit symbol cards.",
                icon = Icons.Rounded.Psychology,
                accent = Color(0xFFE07A00),
                bannerBg = Color(0xFFFBE8D3),
                chipBg = Color(0xFFFBE8D3),
                chipText = Color(0xFF8F4E00),
                playable = true
            ),
            GameItem(
                id = "number",
                title = "Number Puzzle",
                category = "Puzzle",
                desc = "Slide tiles 1–8 back into order.",
                icon = Icons.Rounded.Apps,
                accent = Color(0xFF167A37),
                bannerBg = Color(0xFFE1F3E6),
                chipBg = Color(0xFFE1F3E6),
                chipText = Color(0xFF166534),
                playable = true
            ),
            GameItem(
                id = "word",
                title = "Word Scramble",
                category = "Brain Training",
                desc = "Unscramble transit & travel words.",
                icon = Icons.Rounded.Spellcheck,
                accent = Color(0xFF832DD0),
                bannerBg = Color(0xFFF0E4FC),
                chipBg = Color(0xFFF0E4FC),
                chipText = Color(0xFF6B21A8),
                playable = true
            ),
            GameItem(
                id = "quiz",
                title = "Quiz Packs",
                category = "Brain Training",
                desc = "5-question smart travel trivia pack.",
                icon = Icons.Rounded.Quiz,
                accent = Color(0xFF0B7394),
                bannerBg = Color(0xFFDDF0F5),
                chipBg = Color(0xFFDDF0F5),
                chipText = Color(0xFF0B5A73),
                playable = true
            ),
            GameItem(
                id = "chess",
                title = "Chess vs CPU",
                category = "Strategy",
                desc = "Tactical offline board play.",
                icon = Icons.Rounded.SportsEsports,
                accent = Color(0xFFC22B6B),
                bannerBg = Color(0xFFFCE6EE),
                chipBg = Color(0xFFEEF1F6),
                chipText = Color(0xFF3E4659),
                playable = false
            ),
            GameItem(
                id = "crossword",
                title = "Crossword",
                category = "Puzzle",
                desc = "Compact commuter crossword.",
                icon = Icons.Rounded.GridOn,
                accent = Color(0xFF475569),
                bannerBg = Color(0xFFE9EFF6),
                chipBg = Color(0xFFEEF1F6),
                chipText = Color(0xFF3E4659),
                playable = false
            )
        )
    }
    val visible = games.filter { category == "All Games" || it.category == category }
    val rows = remember(visible) { visible.chunked(2) }
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudGrey)
    ) {
        // Studio-rendered 3D Staunton chess pawn tucked diagonally in the top-right corner
        Image(
            painter = painterResource(id = R.drawable.ill_games_pawn),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(210.dp)
                .graphicsLayer {
                    translationX = 48.dp.toPx()
                    translationY = (-46).dp.toPx() - (scrollState.value * 0.4f)
                    alpha = 0.86f
                }
        )

        // Studio-rendered 3D tumbling dice clipping cleanly behind the left edge near Number Puzzle
        Image(
            painter = painterResource(id = R.drawable.ill_games_dice),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(250.dp)
                .graphicsLayer {
                    translationX = (-96).dp.toPx()
                    translationY = 340.dp.toPx() - (scrollState.value * 0.28f)
                    alpha = 0.64f
                }
        )

        // Studio-rendered 3D chess knight & rook on the right, mostly tucked behind Chess vs CPU
        // with its lower base visibly peeking out underneath the card
        Image(
            painter = painterResource(id = R.drawable.ill_games_chess),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(250.dp)
                .graphicsLayer {
                    translationX = 48.dp.toPx()
                    translationY = 745.dp.toPx() - (scrollState.value * 0.22f)
                    alpha = 0.62f
                }
        )

        // Scrollable canvas — header scrolls down with the rest of the screen!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 8.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left-aligned bold "Games" heading matching Profile screen (Offline pill removed)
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
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .size(40.dp)
                            .pressScale(0.94f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MidnightNavy,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                }

                Text(
                    text = "Games",
                    color = MidnightNavy,
                    fontSize = 31.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }

        BlinkChipRow(
            listOf("All Games", "Puzzle", "Brain Training", "Strategy"),
            category,
            { category = it },
            contentPadding = PaddingValues(horizontal = 16.dp)
        )

        Spacer(Modifier.height(2.dp))

        rows.forEach { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { game ->
                    StudySphereStyleGameCard(
                        game = game,
                        savedScore = scores[game.id],
                        onClick = { if (game.playable) openGame(game.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        }
    }
}

@Composable
fun GameDetailScreen(gameId: String, onBack: () -> Unit) {
    when (gameId) {
        "memory" -> MemoryMatchGame(onBack = onBack)
        "number" -> SlidingNumberGame(onBack = onBack)
        "sudoku" -> MiniSudokuGame(onBack = onBack)
        "quiz" -> TravelQuizGame(onBack = onBack)
        "word" -> StudySphereWordScrambleScreen(onBack = onBack)
        else -> OfflineGamesScreen(onBack = onBack)
    }
}

@Composable
private fun GameCenteredTopBar(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(56.dp)
            .padding(horizontal = 18.dp)
    ) {
        Surface(
            onClick = onBack,
            shape = RoundedCornerShape(13.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, DividerSubtle),
            shadowElevation = 0.dp,
            modifier = Modifier
                .size(40.dp)
                .align(Alignment.CenterStart)
                .pressScale(0.94f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Games",
                    tint = MidnightNavy,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Text(
            text = title,
            color = MidnightNavy,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
            maxLines = 1,
            modifier = Modifier.align(Alignment.Center)
        )

        if (trailing != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                trailing()
            }
        }
    }
}

@Composable
private fun StudySphereStyleGameCard(
    game: GameItem,
    savedScore: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = game.playable,
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, DividerSubtle),
        shadowElevation = 0.dp,
        modifier = modifier
            .height(232.dp)
            .pressScale(if (game.playable) 0.965f else 1f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Top rounded pastel illustration banner (96dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(game.bannerBg),
                    contentAlignment = Alignment.Center
                ) {
                    GameBannerArt(game = game)
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = game.title,
                    color = MidnightNavy,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = game.desc,
                    color = Color(0xFF5A6378),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Bottom live pill chips (StudySphere exact rhythm)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (game.playable) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(game.chipBg)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = savedScore ?: "Play",
                            color = game.chipText,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (savedScore == null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFFEEF1F6))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = game.category.substringBefore(" "),
                                color = Color(0xFF3E4659),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFEEF1F6))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Coming Soon",
                            color = Color(0xFF3E4659),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameBannerArt(game: GameItem) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Soft decorative corner rings matching StudySphere's pastel editorial banners
        drawCircle(
            color = game.accent.copy(alpha = 0.08f),
            radius = h * 0.62f,
            center = Offset(w * 0.14f, h * 0.88f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = h * 0.42f,
            center = Offset(w * 0.86f, h * 0.18f)
        )

        // Subtle geometric motif unique to each game
        when (game.id) {
            "sudoku" -> {
                val gx = w * 0.31f
                val gy = h * 0.18f
                val s = h * 0.16f
                for (r in 0..2) {
                    for (c in 0..2) {
                        drawRoundRect(
                            color = if ((r + c) % 2 == 0) Color.White else game.accent.copy(alpha = 0.22f),
                            topLeft = Offset(gx + c * (s + 4f), gy + r * (s + 4f)),
                            size = Size(s, s),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }
            }
            "memory" -> {
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.26f, h * 0.20f),
                    size = Size(w * 0.22f, h * 0.58f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = game.accent.copy(alpha = 0.88f),
                    topLeft = Offset(w * 0.52f, h * 0.24f),
                    size = Size(w * 0.22f, h * 0.58f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawCircle(color = game.accent, radius = 6f, center = Offset(w * 0.37f, h * 0.49f))
                drawCircle(color = Color.White, radius = 6f, center = Offset(w * 0.63f, h * 0.53f))
            }
            "number" -> {
                val startX = w * 0.24f
                val startY = h * 0.22f
                val bw = w * 0.16f
                val bh = h * 0.24f
                for (i in 0..2) {
                    drawRoundRect(
                        color = if (i == 1) game.accent else Color.White,
                        topLeft = Offset(startX + i * (bw + 6f), startY),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = if (i == 0) game.accent.copy(alpha = 0.35f) else Color.White,
                        topLeft = Offset(startX + i * (bw + 6f), startY + bh + 6f),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
            "word" -> {
                val startX = w * 0.18f
                val cy = h * 0.38f
                val tw = w * 0.13f
                val th = h * 0.28f
                for (i in 0..3) {
                    val yOff = if (i % 2 == 0) -6f else 6f
                    drawRoundRect(
                        color = if (i == 2) game.accent else Color.White,
                        topLeft = Offset(startX + i * (tw + 8f), cy + yOff),
                        size = Size(tw, th),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
            "quiz" -> {
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.22f, h * 0.20f),
                    size = Size(w * 0.56f, h * 0.60f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawLine(game.accent, Offset(w * 0.30f, h * 0.40f), Offset(w * 0.68f, h * 0.40f), 6f, StrokeCap.Round)
                drawLine(game.accent.copy(alpha = 0.35f), Offset(w * 0.30f, h * 0.58f), Offset(w * 0.56f, h * 0.58f), 6f, StrokeCap.Round)
            }
            else -> {
                drawCircle(color = Color.White, radius = h * 0.28f, center = Offset(w * 0.5f, h * 0.5f))
                drawCircle(color = game.accent.copy(alpha = 0.30f), radius = h * 0.28f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = 3f))
            }
        }
    }
    if (game.id != "sudoku" && game.id != "memory" && game.id != "number" && game.id != "word" && game.id != "quiz") {
        Icon(
            imageVector = game.icon,
            contentDescription = null,
            tint = game.accent,
            modifier = Modifier.size(30.dp)
        )
    }
}

// ─── 1. Memory Match 4×4 (Fully playable offline) ────────────────────────────
@Composable
private fun MemoryMatchGame(onBack: () -> Unit) {
    val symbols = listOf("BUS", "CAB", "MAP", "TAG", "SUN", "KEY", "CUP", "BAG")
    var deck by remember { mutableStateOf((symbols + symbols).shuffled()) }
    var flipped by remember { mutableStateOf<List<Int>>(emptyList()) }
    var matched by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            delay(550)
            if (deck[flipped[0]] == deck[flipped[1]]) {
                matched = matched + flipped[0] + flipped[1]
                if (matched.size == deck.size) {
                    won = true
                    MockRepository.saveGameScore("memory", "Best: $moves moves")
                }
            }
            flipped = emptyList()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey).navigationBarsPadding()) {
        GameCenteredTopBar(title = "Memory Match", onBack = onBack)
        Text(
            text = "Moves: $moves  ·  Matched: ${matched.size / 2}/8",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
        )
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (won) {
                BlinkCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = StatusGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Solved in $moves moves!", style = MaterialTheme.typography.titleSmall, color = MidnightNavy)
                    }
                }
            }
            for (r in 0..3) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    for (c in 0..3) {
                        val idx = r * 4 + c
                        val open = idx in flipped || idx in matched
                        Surface(
                            onClick = {
                                if (!open && flipped.size < 2) {
                                    flipped = flipped + idx
                                    if (flipped.size == 2) moves++
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                idx in matched -> VibrantTealSoft
                                open -> PureWhite
                                else -> MidnightNavy
                            },
                            border = BorderStroke(1.dp, if (open) VibrantTeal else MidnightNavy),
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (open) deck[idx] else "?",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (open) MidnightNavy else PureWhite
                                )
                            }
                        }
                    }
                }
            }
            BlinkSecondaryButton("Restart", icon = Icons.Rounded.Refresh, onClick = {
                deck = (symbols + symbols).shuffled()
                flipped = emptyList(); matched = emptySet(); moves = 0; won = false
            })
        }
    }
}

// ─── 2. Sliding Number Puzzle (3×3) ──────────────────────────────────────────
@Composable
private fun SlidingNumberGame(onBack: () -> Unit) {
    val solved = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)
    fun shuffledBoard(): List<Int> {
        val list = solved.toMutableList()
        var empty = 8
        repeat(40) {
            val neighbors = listOfNotNull(
                if (empty % 3 > 0) empty - 1 else null,
                if (empty % 3 < 2) empty + 1 else null,
                if (empty / 3 > 0) empty - 3 else null,
                if (empty / 3 < 2) empty + 3 else null
            )
            val pick = neighbors.random()
            val t = list[empty]; list[empty] = list[pick]; list[pick] = t
            empty = pick
        }
        return list
    }
    var board by remember { mutableStateOf(shuffledBoard()) }
    var moves by remember { mutableIntStateOf(0) }
    val isSolved = board == solved
    LaunchedEffect(isSolved) {
        if (isSolved && moves > 0) MockRepository.saveGameScore("number", "Best: $moves moves")
    }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey).navigationBarsPadding()) {
        GameCenteredTopBar(title = "Number Puzzle", onBack = onBack)
        Text(
            text = "Moves: $moves",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
        )
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (isSolved) Text("Completed in $moves moves!", style = MaterialTheme.typography.titleMedium, color = StatusGreen)
            for (r in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val value = board[idx]
                        Surface(
                            onClick = {
                                val empty = board.indexOf(0)
                                val adj = (kotlin.math.abs(empty / 3 - idx / 3) + kotlin.math.abs(empty % 3 - idx % 3)) == 1
                                if (adj) {
                                    val copy = board.toMutableList()
                                    copy[empty] = value; copy[idx] = 0
                                    board = copy; moves++
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (value == 0) LightBlueGrey else PureWhite,
                            border = BorderStroke(1.dp, if (value == 0) LightBlueGrey else DividerSubtle),
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (value != 0) Text("$value", style = MaterialTheme.typography.headlineMedium, color = MidnightNavy)
                            }
                        }
                    }
                }
            }
            BlinkPrimaryButton("Shuffle", icon = Icons.Rounded.Refresh, onClick = { board = shuffledBoard(); moves = 0 })
        }
    }
}

// ─── 3. Mini Sudoku 4×4 ──────────────────────────────────────────────────────
@Composable
private fun MiniSudokuGame(onBack: () -> Unit) {
    val solution = listOf(1, 2, 3, 4, 3, 4, 1, 2, 2, 1, 4, 3, 4, 3, 2, 1)
    val fixed = setOf(0, 3, 5, 6, 9, 10, 12, 15)
    var grid by remember { mutableStateOf(solution.mapIndexed { i, v -> if (i in fixed) v else 0 }) }
    val done = grid == solution
    LaunchedEffect(done) { if (done) MockRepository.saveGameScore("sudoku", "Solved: 1+") }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey).navigationBarsPadding()) {
        GameCenteredTopBar(title = "Sudoku 4×4", onBack = onBack)
        Text(
            text = "Tap empty cells to cycle 1–4",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
        )
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (done) BlinkBadge("Solved!", tone = BadgeTone.GREEN, icon = Icons.Rounded.CheckCircle)
            for (r in 0..3) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    for (c in 0..3) {
                        val i = r * 4 + c
                        val isFixed = i in fixed
                        val v = grid[i]
                        Surface(
                            onClick = {
                                if (!isFixed) {
                                    val copy = grid.toMutableList()
                                    copy[i] = if (v >= 4) 1 else v + 1
                                    grid = copy
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isFixed) LightBlueGrey else PureWhite,
                            border = BorderStroke(1.2.dp, if (v == solution[i] && !isFixed) VibrantTeal else DividerSubtle),
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (v == 0) "" else "$v", style = MaterialTheme.typography.titleLarge, color = if (isFixed) MidnightNavy else VibrantTeal, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            BlinkSecondaryButton("Reset", onClick = { grid = solution.mapIndexed { i, v -> if (i in fixed) v else 0 } })
        }
    }
}

// ─── 4. Offline Travel Quiz Pack ─────────────────────────────────────────────
@Composable
private fun TravelQuizGame(onBack: () -> Unit) {
    val questions = listOf(
        Triple("Which Indian city is known as the City of Lakes?", listOf("Udaipur", "Jaipur", "Pune"), 0),
        Triple("What does ETA stand for in transit apps?", listOf("Estimated Time of Arrival", "Express Track Alert", "Electric Ticket App"), 0),
        Triple("Which colour represents safety/success in Blink Bus?", listOf("Green", "Amber", "Grey"), 0),
        Triple("Which city is nicknamed the Pink City?", listOf("Jaipur", "Jodhpur", "Surat"), 0),
        Triple("Best practice before calling a moving bus driver?", listOf("Route via conductor", "Call repeatedly", "Ignore stops"), 0)
    )
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val finished = idx >= questions.size
    LaunchedEffect(finished) { if (finished) MockRepository.saveGameScore("quiz", "High: $score/${questions.size}") }

    Column(modifier = Modifier.fillMaxSize().background(CloudGrey).navigationBarsPadding()) {
        GameCenteredTopBar(title = "Quiz Pack", onBack = onBack)
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (finished) {
                BlinkCard {
                    Text("You scored $score / ${questions.size}!", style = MaterialTheme.typography.headlineMedium, color = MidnightNavy, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(14.dp))
                    BlinkPrimaryButton("Play Again", onClick = { idx = 0; score = 0 }, modifier = Modifier.fillMaxWidth())
                }
            } else {
                val q = questions[idx]
                Text("Question ${idx + 1} of ${questions.size}", style = MaterialTheme.typography.labelMedium, color = VibrantTeal)
                BlinkCard {
                    Text(q.first, style = MaterialTheme.typography.titleMedium, color = MidnightNavy)
                    Spacer(Modifier.height(14.dp))
                    q.second.forEachIndexed { oIdx, opt ->
                        BlinkSecondaryButton(
                            text = opt,
                            onClick = { if (oIdx == q.third) score++; idx++ },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─── 5. Word Scramble (StudySphere_2 replication with BlinkBus touch) ────────
private data class TransitWord(val word: String, val category: String, val clue: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordScrambleGame(onBack: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val wordBank = remember {
        listOf(
            TransitWord("ROUTE", "TRANSIT", "The path a bus follows between stops."),
            TransitWord("TICKET", "PASS", "Shows your confirmed seat for a ride."),
            TransitWord("GUIDE", "TOURISM", "A local expert who leads heritage walks."),
            TransitWord("DEPOT", "TRANSIT", "Where city buses park and start shifts."),
            TransitWord("BRIDGE", "CITY", "Crosses a river or busy junction."),
            TransitWord("SEAT", "PASS", "Reserved spot inside the coach."),
            TransitWord("METRO", "TRANSIT", "Fast urban rail or bus corridor."),
            TransitWord("STOP", "TRANSIT", "Designated place to board or alight."),
            TransitWord("LAKE", "CITY", "Famous scenic attraction in Udaipur."),
            TransitWord("DRIVER", "CREW", "Safely steers the bus along your route.")
        )
    }

    var wordIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var solvedCount by remember { mutableIntStateOf(0) }

    val currentItem = wordBank[wordIndex % wordBank.size]
    val targetWord = currentItem.word
    val level = (solvedCount / 3) + 1
    val progressInLevel = solvedCount % 3
    val animatedProgress by animateFloatAsState(
        targetValue = progressInLevel / 3f,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "ws_level_progress"
    )

    fun makeScrambled(word: String): List<Char> {
        val chars = word.toList().toMutableList()
        if (chars.size <= 1) return chars
        repeat(6) {
            chars.shuffle()
            if (chars.joinToString("") != word) return chars
        }
        return chars.reversed()
    }

    var scrambledChars by remember(wordIndex) { mutableStateOf(makeScrambled(targetWord)) }
    var slotToTile by remember(wordIndex) { mutableStateOf(List<Int?>(targetWord.length) { null }) }
    var lockedSlots by remember(wordIndex) { mutableStateOf(emptySet<Int>()) }
    var clueShown by remember(wordIndex) { mutableStateOf(false) }
    var feedbackText by remember(wordIndex) { mutableStateOf<String?>(null) }
    var feedbackIsSuccess by remember(wordIndex) { mutableStateOf(false) }
    var isErrorShake by remember(wordIndex) { mutableStateOf(false) }
    var isAdvancing by remember(wordIndex) { mutableStateOf(false) }
    val shakeAnim = remember { Animatable(0f) }

    val usedTiles = remember(slotToTile) { slotToTile.filterNotNull().toSet() }
    val currentGuess = remember(slotToTile, scrambledChars) {
        slotToTile.map { it?.let { idx -> scrambledChars[idx] } ?: '_' }.joinToString("")
    }

    suspend fun triggerWrongShake() {
        isErrorShake = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        shakeAnim.snapTo(0f)
        shakeAnim.animateTo(
            0f,
            animationSpec = keyframes {
                durationMillis = 360
                -18f at 50; 18f at 105; -12f at 165; 12f at 220; -6f at 275; 6f at 325; 0f at 360
            }
        )
        delay(900)
        isErrorShake = false
    }

    fun resetCurrentWord() {
        slotToTile = List(targetWord.length) { null }
        lockedSlots = emptySet()
        scrambledChars = makeScrambled(targetWord)
        feedbackText = null
        isErrorShake = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudGrey)
            .navigationBarsPadding()
    ) {
        // Centered header with squircle back button + circular refresh button
        GameCenteredTopBar(
            title = "Word Scramble",
            onBack = onBack,
            trailing = {
                Surface(
                    onClick = { resetCurrentWord() },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = PureWhite,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.size(40.dp).pressScale(0.92f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Restart word",
                            tint = VibrantTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Unboxed top-centered Stats Row (SCORE, STREAK, LEVEL — StudySphere exact)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WordStatItem("SCORE", "$score", Color(0xFFCA8A04), Modifier.weight(1f))
                WordStatItem("STREAK", "$streak", VibrantTeal, Modifier.weight(1f))
                WordStatItem("LEVEL", "$level", Color(0xFF2563EB), Modifier.weight(1f))
            }

            // Smooth animated level progress bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Level $level Progress", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MidnightNavy)
                    Text("$progressInLevel / 3 to Lv.${level + 1}", fontSize = 12.sp, color = TextSecondary)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE2E8F0))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(VibrantTeal)
                    )
                }
            }

            // Main Puzzle Card (24dp rounded, 1dp border, zero shadow — StudySphere exact)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, DividerSubtle),
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top row inside card: Category badge + Shuffle action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(VibrantTeal.copy(alpha = 0.12f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = currentItem.category,
                                color = VibrantTeal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    scrambledChars = makeScrambled(targetWord)
                                    slotToTile = List(targetWord.length) { s -> if (s in lockedSlots) slotToTile[s] else null }
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = TextSecondary, modifier = Modifier.size(15.dp))
                            Text("Shuffle", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = "UNSCRAMBLE THE WORD",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Tap the letters below to build your answer",
                        fontSize = 12.5.sp,
                        color = TextMuted
                    )

                    Spacer(Modifier.height(16.dp))

                    // Big warm Sunset Orange Scrambled Letter Tiles
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        scrambledChars.forEachIndexed { tileIdx, ch ->
                            val isUsed = tileIdx in usedTiles
                            Surface(
                                onClick = {
                                    if (!isUsed && !isAdvancing) {
                                        val openSlot = slotToTile.indexOfFirst { it == null }
                                        if (openSlot != -1) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            slotToTile = slotToTile.toMutableList().apply { this[openSlot] = tileIdx }
                                            feedbackText = null
                                            isErrorShake = false
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isUsed) Color(0xFFF1F5F9) else VibrantTeal,
                                border = if (isUsed) BorderStroke(1.dp, DividerSubtle) else null,
                                modifier = Modifier
                                    .size(46.dp)
                                    .pressScale(if (isUsed) 1f else 0.9f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = ch.toString(),
                                        color = if (isUsed) Color.Transparent else PureWhite,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Collapsible Clue Banner
                    AnimatedVisibility(
                        visible = clueShown,
                        enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(160))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF3E4))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentItem.clue,
                                color = Color(0xFF9A3412),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = "YOUR ANSWER  ·  TAP A BOX TO REMOVE",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = TextSecondary
                    )

                    Spacer(Modifier.height(10.dp))

                    // Individual Answer Slots (with shake + red error stroke on wrong guess)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationX = shakeAnim.value }
                    ) {
                        slotToTile.forEachIndexed { slotIdx, tileIdx ->
                            val isLocked = slotIdx in lockedSlots
                            val ch = tileIdx?.let { scrambledChars[it] }
                            val strokeColor by animateColorAsState(
                                targetValue = when {
                                    isErrorShake -> Color(0xFFEF4444)
                                    isLocked -> StatusGreen
                                    ch != null -> MidnightNavy
                                    else -> DividerSubtle
                                },
                                animationSpec = tween(220),
                                label = "slot_stroke_$slotIdx"
                            )
                            Surface(
                                onClick = {
                                    if (!isLocked && tileIdx != null && !isAdvancing) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        slotToTile = slotToTile.toMutableList().apply { this[slotIdx] = null }
                                        feedbackText = null
                                        isErrorShake = false
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    isLocked -> Color(0xFFE7F6EF)
                                    ch != null -> Color(0xFFF8FAFC)
                                    else -> CloudGrey
                                },
                                border = BorderStroke(if (ch != null || isErrorShake) 1.8.dp else 1.2.dp, strokeColor),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = ch?.toString() ?: "",
                                        color = if (isLocked) StatusGreen else MidnightNavy,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Collapsible Feedback Banner (zero empty gap when hidden)
            AnimatedVisibility(
                visible = feedbackText != null,
                enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(160))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (feedbackIsSuccess) Color(0xFFE7F6EF) else Color(0xFFFDECEC))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = feedbackText.orEmpty(),
                        color = if (feedbackIsSuccess) StatusGreen else Color(0xFFDC2626),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Clue & Reveal Action Buttons side-by-side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { clueShown = true },
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.weight(1f).height(52.dp).pressScale(0.96f)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Lightbulb, null, tint = StatusAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(if (clueShown) "Clue Shown" else "Clue", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MidnightNavy)
                    }
                }

                Surface(
                    onClick = {
                        if (isAdvancing) return@Surface
                        val targetSlot = slotToTile.indices.firstOrNull { s ->
                            s !in lockedSlots && (slotToTile[s] == null || scrambledChars[slotToTile[s]!!] != targetWord[s])
                        }
                        if (targetSlot != null) {
                            val neededChar = targetWord[targetSlot]
                            val matchTile = scrambledChars.indices.firstOrNull { ti ->
                                scrambledChars[ti] == neededChar && ti !in lockedSlots.mapNotNull { slotToTile[it] }
                            }
                            if (matchTile != null) {
                                val updated = slotToTile.toMutableList()
                                // If tile is currently sitting in another slot, clear it first
                                val prevSlot = updated.indexOf(matchTile)
                                if (prevSlot != -1 && prevSlot !in lockedSlots) updated[prevSlot] = null
                                updated[targetSlot] = matchTile
                                slotToTile = updated
                                lockedSlots = lockedSlots + targetSlot
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.weight(1f).height(52.dp).pressScale(0.96f)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Visibility, null, tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Reveal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MidnightNavy)
                    }
                }
            }

            // Full-width Check Answer Pill Button
            Surface(
                onClick = {
                    if (isAdvancing) return@Surface
                    if (slotToTile.any { it == null }) {
                        feedbackIsSuccess = false
                        feedbackText = "Fill all letter boxes first!"
                        scope.launch { triggerWrongShake() }
                        return@Surface
                    }
                    if (currentGuess == targetWord) {
                        isAdvancing = true
                        feedbackIsSuccess = true
                        feedbackText = "Correct! +${10 + streak * 5} pts"
                        score += 10 + streak * 5
                        streak++
                        solvedCount++
                        MockRepository.saveGameScore("word", "Best: $score pts")
                        scope.launch {
                            delay(850)
                            wordIndex++
                        }
                    } else {
                        streak = 0
                        feedbackIsSuccess = false
                        feedbackText = "Not quite — tap a box to rearrange!"
                        scope.launch { triggerWrongShake() }
                    }
                },
                shape = RoundedCornerShape(999.dp),
                color = VibrantTeal,
                modifier = Modifier.fillMaxWidth().height(54.dp).pressScale(0.97f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Check Answer", color = PureWhite, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun WordStatItem(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = TextSecondary)
    }
}

