package com.blinkbus.app.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.ui.components.pressScale
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.SunsetOrange
import com.blinkbus.app.ui.theme.TextMuted
import com.blinkbus.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val HINT_CLUE_COST = 20
private const val WRONG_GUESS_PENALTY = 10
private const val WORDS_PER_LEVEL = 5

private val WsOrange = SunsetOrange
private val WsOrangeSoft = Color(0xFFFFF0DB)
private val WsOrangeText = Color(0xFFB45309)
private val WsScoreGold = Color(0xFFCA8A04)
private val WsLevelBlue = Color(0xFF2563EB)
private val WsSuccessGreen = Color(0xFF16A34A)
private val WsErrorRed = Color(0xFFDC2626)

private data class WsWordEntry(val word: String, val category: String, val clue: String)
private data class WsHistoryEntry(val word: String, val category: String, val status: String, val points: Int)
private data class WsBoxBounds(val topLeft: Offset, val size: IntSize)

private data class FlyingLetterSpec(
    val id: Long,
    val letter: String,
    val startTopLeft: Offset,
    val startSize: IntSize,
    val endTopLeft: Offset,
    val endSize: IntSize,
    val onDone: () -> Unit
)

private val WsWordBank = listOf(
    WsWordEntry("ROUTE", "TRANSIT", "The path a bus follows between stops."),
    WsWordEntry("TICKET", "PASS", "Confirms your reserved seat on a ride."),
    WsWordEntry("GUIDE", "TOURISM", "A local expert leading heritage tours."),
    WsWordEntry("DEPOT", "TRANSIT", "Where city buses park and begin shifts."),
    WsWordEntry("BRIDGE", "CITY", "Carries a road safely over water or traffic."),
    WsWordEntry("METRO", "TRANSIT", "High-frequency urban transit corridor."),
    WsWordEntry("DRIVER", "CREW", "Safely steers your bus along the route."),
    WsWordEntry("STATION", "TRANSIT", "Major hub where passengers board and transfer."),
    WsWordEntry("JOURNEY", "TRAVEL", "The full trip from pickup to destination."),
    WsWordEntry("CABIN", "VEHICLE", "Enclosed space where passengers sit comfortably."),
    WsWordEntry("TRAFFIC", "CITY", "Busy flow of vehicles along the highway."),
    WsWordEntry("PALACE", "TOURISM", "Historic royal landmark popular with visitors."),
    WsWordEntry("HARBOUR", "CITY", "Calm lakeside or coastal boarding zone."),
    WsWordEntry("WINDOW", "VEHICLE", "Offers panoramic views during your commute."),
    WsWordEntry("EXPRESS", "TRANSIT", "Direct service making very few stops.")
)

private fun scrambleDistinct(word: String): String {
    if (word.length <= 1) return word
    val chars = word.toList().toMutableList()
    repeat(10) {
        chars.shuffle()
        val candidate = chars.joinToString("")
        if (candidate != word) return candidate
    }
    return word.reversed()
}

private fun wsTileSizeDp(len: Int): Dp = when {
    len <= 5 -> 50.dp
    len == 6 -> 46.dp
    len == 7 -> 42.dp
    else -> 38.dp
}

/**
 * Faithful 1:1 replication of StudySphere_2's Word Scramble screen with BlinkBus branding:
 * - Centered header (squircle back, bold title, circular pause button)
 * - Unboxed SCORE / STREAK / LEVEL stat row with pop-bounce scale animation
 * - Smooth animated level progress bar
 * - 24dp puzzle card with category badge, History button, flying-letter animations,
 *   clue banner, and tap-to-remove answer slots
 * - Collapsible 3000ms feedback banner (zero gap when hidden)
 * - Exact button hierarchy: Check Answer, Get a Hint / Reveal Letter, Reshuffle / Skip Word
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudySphereWordScrambleScreen(onBack: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var solvedTotal by remember { mutableIntStateOf(0) }
    var wordCursor by remember { mutableIntStateOf(0) }

    val entry = WsWordBank[wordCursor % WsWordBank.size]
    val targetWord = entry.word
    val level = (solvedTotal / WORDS_PER_LEVEL) + 1
    val progressFrac = (solvedTotal % WORDS_PER_LEVEL) / WORDS_PER_LEVEL.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progressFrac,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "ws_prog"
    )

    var scrambled by remember(wordCursor) { mutableStateOf(scrambleDistinct(targetWord)) }
    var slotTileIndices by remember(wordCursor) { mutableStateOf(List<Int?>(targetWord.length) { null }) }
    var lockedSlots by remember(wordCursor) { mutableStateOf(emptySet<Int>()) }
    var clueRevealed by remember(wordCursor) { mutableStateOf(false) }
    var revealUsed by remember(wordCursor) { mutableStateOf(false) }
    var lastPenalizedGuess by remember(wordCursor) { mutableStateOf<String?>(null) }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackColor by remember { mutableStateOf(WsSuccessGreen) }
    var feedbackToken by remember { mutableIntStateOf(0) }

    var errorAllSlots by remember { mutableStateOf(false) }
    var errorEmptySlotsOnly by remember { mutableStateOf(false) }
    val shakeAnim = remember { Animatable(0f) }

    val history = remember { mutableStateListOf<WsHistoryEntry>() }
    var showHistoryModal by remember { mutableStateOf(false) }
    var showPauseModal by remember { mutableStateOf(false) }

    // Window-coordinate tracking for real flying-letter overlay animations
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    val tileBounds = remember { mutableStateMapOf<Int, WsBoxBounds>() }
    val slotBounds = remember { mutableStateMapOf<Int, WsBoxBounds>() }
    val hiddenSlotsDuringFlight = remember { mutableStateMapOf<Int, Boolean>() }
    val flyingLetters = remember { mutableStateListOf<FlyingLetterSpec>() }
    var nextFlyId by remember { mutableIntStateOf(1) }

    // Clear stale bounds when word changes
    LaunchedEffect(wordCursor) {
        tileBounds.clear()
        slotBounds.clear()
        hiddenSlotsDuringFlight.clear()
        flyingLetters.clear()
        errorAllSlots = false
        errorEmptySlotsOnly = false
    }

    // Exact 3000ms auto-dismiss for feedback banner
    LaunchedEffect(feedbackToken) {
        if (feedbackMessage != null) {
            delay(3000L)
            feedbackMessage = null
        }
    }

    fun showFeedback(msg: String, color: Color) {
        feedbackMessage = msg
        feedbackColor = color
        feedbackToken++
    }

    suspend fun shakeCard(emptyOnly: Boolean) {
        if (emptyOnly) errorEmptySlotsOnly = true else errorAllSlots = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val d = with(density) { 8.dp.toPx() }
        shakeAnim.snapTo(0f)
        shakeAnim.animateTo(
            0f,
            animationSpec = keyframes {
                durationMillis = 360
                -d at 45; d at 100; -d * 0.7f at 160; d * 0.7f at 215; -d * 0.35f at 275; d * 0.35f at 320; 0f at 360
            }
        )
        delay(900L)
        if (emptyOnly) errorEmptySlotsOnly = false else errorAllSlots = false
    }

    fun launchFlight(
        letter: Char,
        fromBounds: WsBoxBounds?,
        toBounds: WsBoxBounds?,
        onDone: () -> Unit
    ) {
        if (fromBounds == null || toBounds == null) {
            onDone()
            return
        }
        val id = (nextFlyId++).toLong()
        flyingLetters.add(
            FlyingLetterSpec(
                id = id,
                letter = letter.toString(),
                startTopLeft = fromBounds.topLeft - rootOrigin,
                startSize = fromBounds.size,
                endTopLeft = toBounds.topLeft - rootOrigin,
                endSize = toBounds.size,
                onDone = {
                    flyingLetters.removeAll { it.id == id }
                    onDone()
                }
            )
        )
    }

    val usedTileIndices = remember(slotTileIndices) { slotTileIndices.filterNotNull().toSet() }
    val boxSize = wsTileSizeDp(targetWord.length)

    fun onTileTap(tileIdx: Int) {
        if (tileIdx in usedTileIndices) return
        val openSlot = slotTileIndices.indexOfFirst { it == null }
        if (openSlot == -1) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorAllSlots = false
        errorEmptySlotsOnly = false

        val letter = scrambled[tileIdx]
        hiddenSlotsDuringFlight[openSlot] = true
        slotTileIndices = slotTileIndices.toMutableList().apply { this[openSlot] = tileIdx }

        launchFlight(
            letter = letter,
            fromBounds = tileBounds[tileIdx],
            toBounds = slotBounds[openSlot],
            onDone = { hiddenSlotsDuringFlight.remove(openSlot) }
        )
    }

    fun onSlotTap(slotIdx: Int) {
        if (slotIdx in lockedSlots) return
        val tileIdx = slotTileIndices[slotIdx] ?: return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorAllSlots = false
        errorEmptySlotsOnly = false

        val letter = scrambled[tileIdx]
        val from = slotBounds[slotIdx]
        val to = tileBounds[tileIdx]
        slotTileIndices = slotTileIndices.toMutableList().apply { this[slotIdx] = null }

        launchFlight(
            letter = letter,
            fromBounds = from,
            toBounds = to,
            onDone = {}
        )
    }

    fun onReshuffle() {
        val prev = scrambled
        val next = scrambleDistinct(targetWord)
        // Re-map currently placed tiles so locked/placed letters preserve their exact characters
        val remainingIndicesByChar = mutableMapOf<Char, ArrayDeque<Int>>()
        next.forEachIndexed { idx, ch -> remainingIndicesByChar.getOrPut(ch) { ArrayDeque() }.add(idx) }
        val newSlots = MutableList<Int?>(targetWord.length) { null }
        slotTileIndices.forEachIndexed { sIdx, oldTileIdx ->
            if (oldTileIdx != null) {
                val ch = prev[oldTileIdx]
                val mapped = remainingIndicesByChar[ch]?.removeFirstOrNull()
                newSlots[sIdx] = mapped
            }
        }
        scrambled = next
        slotTileIndices = newSlots
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun onSubmit() {
        if (slotTileIndices.any { it == null }) {
            scope.launch { shakeCard(emptyOnly = true) }
            showFeedback("Tap the remaining letters to fill all ${targetWord.length} slots.", WsErrorRed)
            return
        }
        val guess = slotTileIndices.map { scrambled[it!!] }.joinToString("")
        if (guess == targetWord) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val earned = if (revealUsed) 0 else 25 + streak * 5
            score += earned
            streak = if (revealUsed) 0 else streak + 1
            val prevLevel = level
            solvedTotal++
            val newLevel = (solvedTotal / WORDS_PER_LEVEL) + 1
            history.add(0, WsHistoryEntry(targetWord, entry.category, "Solved", earned))
            MockRepository.saveGameScore("word", "Best: $score pts")
            wordCursor++
            when {
                earned == 0 -> showFeedback("Solved $targetWord (0 pts — Reveal Letter used)", WsOrange)
                newLevel > prevLevel -> showFeedback("Level $newLevel! $targetWord (+$earned pts)", WsSuccessGreen)
                else -> showFeedback("Correct! $targetWord (+$earned pts)", WsSuccessGreen)
            }
        } else {
            val normalized = guess.trim().uppercase()
            if (normalized == lastPenalizedGuess) {
                scope.launch { shakeCard(emptyOnly = false) }
                showFeedback("Same wrong guess — rearrange the letters to try again.", WsErrorRed)
            } else {
                lastPenalizedGuess = normalized
                val hadStreak = streak > 0
                score = (score - WRONG_GUESS_PENALTY).coerceAtLeast(0)
                streak = 0
                scope.launch { shakeCard(emptyOnly = false) }
                val msg = if (hadStreak) {
                    "Wrong guess (−$WRONG_GUESS_PENALTY pts, streak reset). Try again!"
                } else {
                    "Wrong guess (−$WRONG_GUESS_PENALTY pts). Try rearranging!"
                }
                showFeedback(msg, WsErrorRed)
            }
        }
    }

    fun onGetHint() {
        if (clueRevealed) {
            showFeedback("Hint already used for this word.", WsOrange)
            return
        }
        clueRevealed = true
        score = (score - HINT_CLUE_COST).coerceAtLeast(0)
        showFeedback("Hint revealed (−$HINT_CLUE_COST pts).", WsOrange)
    }

    fun onRevealLetter() {
        val targetSlot = targetWord.indices.firstOrNull { s ->
            s !in lockedSlots && (slotTileIndices[s] == null || scrambled[slotTileIndices[s]!!] != targetWord[s])
        }
        if (targetSlot == null) {
            showFeedback("All letters are already revealed!", WsOrange)
            return
        }
        val needed = targetWord[targetSlot]
        val lockedTileSet = lockedSlots.mapNotNull { slotTileIndices[it] }.toSet()
        val matchingTile = scrambled.indices.firstOrNull { ti -> scrambled[ti] == needed && ti !in lockedTileSet }
            ?: return

        val hadStreak = streak > 0
        revealUsed = true
        streak = 0
        val updated = slotTileIndices.toMutableList()
        val prevHolder = updated.indexOf(matchingTile)
        if (prevHolder != -1 && prevHolder !in lockedSlots) updated[prevHolder] = null
        updated[targetSlot] = matchingTile
        slotTileIndices = updated
        lockedSlots = lockedSlots + targetSlot
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        showFeedback(
            if (hadStreak) "Letter revealed — 0 pts for this word & streak reset." else "Letter revealed — 0 pts for this word.",
            WsOrange
        )
    }

    fun onSkipWord() {
        history.add(0, WsHistoryEntry(targetWord, entry.category, "Skipped", 0))
        streak = 0
        wordCursor++
        showFeedback("Skipped $targetWord — streak reset.", WsOrange)
    }

    fun onRestartSession() {
        score = 0
        streak = 0
        solvedTotal = 0
        wordCursor = 0
        history.clear()
        clueRevealed = false
        revealUsed = false
        lockedSlots = emptySet()
        slotTileIndices = List(WsWordBank[0].word.length) { null }
        scrambled = scrambleDistinct(WsWordBank[0].word)
        feedbackMessage = null
        showPauseModal = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudGrey)
            .onGloballyPositioned { rootOrigin = it.positionInRoot() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Centered Header: Back (left) • Bold Title (center) • Circular Pause (right)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 18.dp, vertical = 4.dp)
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(13.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.size(40.dp).align(Alignment.CenterStart).pressScale(0.94f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back to Games", tint = MidnightNavy, modifier = Modifier.size(19.dp))
                    }
                }
                Text(
                    text = "Word Scramble",
                    color = MidnightNavy,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    modifier = Modifier.align(Alignment.Center)
                )
                Surface(
                    onClick = { showPauseModal = true },
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.size(40.dp).align(Alignment.CenterEnd).pressScale(0.94f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Pause, "Pause game", tint = WsOrange, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 26.dp)
            ) {
                // Clean Unboxed Top Stats Row with pop-bounce scale animation
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AnimatedStatColumn("SCORE", score, WsScoreGold, Modifier.weight(1f))
                    AnimatedStatColumn("STREAK", streak, WsOrange, Modifier.weight(1f))
                    AnimatedStatColumn("LEVEL", level, WsLevelBlue, Modifier.weight(1f))
                }

                // Level Progress Header + Smooth Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Level $level Progress", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MidnightNavy)
                    Text("${solvedTotal % WORDS_PER_LEVEL} / $WORDS_PER_LEVEL to Lv.${level + 1}", fontSize = 12.5.sp, color = TextSecondary)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE5E7EB))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(WsOrange)
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Main 24dp Puzzle Card (zero shadow, clean 1dp border)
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
                        // Category badge (left) + History button (right)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WsOrange.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = entry.category,
                                    color = WsOrange,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showHistoryModal = true }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Outlined.History, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("History", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            }
                        }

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

                        Spacer(Modifier.height(14.dp))

                        // Scrambled Warm Orange Letter Tiles
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            scrambled.forEachIndexed { tIdx, ch ->
                                val isUsed = tIdx in usedTileIndices
                                Surface(
                                    onClick = { onTileTap(tIdx) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isUsed) Color(0xFFF3F5F9) else WsOrangeSoft,
                                    border = BorderStroke(1.dp, if (isUsed) DividerSubtle else WsOrange),
                                    modifier = Modifier
                                        .size(boxSize)
                                        .onGloballyPositioned { coords ->
                                            tileBounds[tIdx] = WsBoxBounds(coords.positionInRoot(), coords.size)
                                        }
                                        .pressScale(if (isUsed) 1f else 0.90f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (isUsed) "" else ch.toString(),
                                            color = WsOrangeText,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Collapsible Clue Banner
                        AnimatedVisibility(
                            visible = clueRevealed,
                            enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                            exit = shrinkVertically(tween(200)) + fadeOut(tween(160))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WsOrange.copy(alpha = 0.11f))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = entry.clue,
                                    color = Color(0xFF9A3412),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Text(
                            text = "YOUR ANSWER • TAP A BOX TO REMOVE",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = TextSecondary
                        )

                        Spacer(Modifier.height(10.dp))

                        // Individual Answer Slots with Shake & Error Stroke
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { translationX = shakeAnim.value }
                        ) {
                            slotTileIndices.forEachIndexed { sIdx, tIdx ->
                                val isLocked = sIdx in lockedSlots
                                val isHidden = hiddenSlotsDuringFlight[sIdx] == true
                                val showErr = errorAllSlots || (errorEmptySlotsOnly && tIdx == null)
                                val displayChar = if (tIdx != null && !isHidden) scrambled[tIdx].toString() else ""
                                val stroke by animateColorAsState(
                                    targetValue = when {
                                        showErr -> WsErrorRed
                                        isLocked -> WsSuccessGreen
                                        tIdx != null && !isHidden -> WsOrange
                                        else -> DividerSubtle
                                    },
                                    animationSpec = tween(200),
                                    label = "ws_slot_stroke_$sIdx"
                                )
                                Surface(
                                    onClick = { onSlotTap(sIdx) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        isLocked -> Color(0xFFE7F6EF)
                                        tIdx != null && !isHidden -> WsOrangeSoft
                                        else -> CloudGrey
                                    },
                                    border = BorderStroke(if (showErr || tIdx != null) 1.6.dp else 1.dp, stroke),
                                    modifier = Modifier
                                        .size(boxSize)
                                        .onGloballyPositioned { coords ->
                                            slotBounds[sIdx] = WsBoxBounds(coords.positionInRoot(), coords.size)
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = displayChar,
                                            color = if (isLocked) WsSuccessGreen else WsOrangeText,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Collapsible Feedback Banner (zero height when hidden)
                AnimatedVisibility(
                    visible = feedbackMessage != null,
                    enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                    exit = shrinkVertically(tween(220)) + fadeOut(tween(180))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(feedbackColor.copy(alpha = 0.12f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = feedbackMessage.orEmpty(),
                            color = feedbackColor,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Primary Action: Check Answer (16dp rounded, 54dp)
                Surface(
                    onClick = { onSubmit() },
                    shape = RoundedCornerShape(16.dp),
                    color = WsOrange,
                    modifier = Modifier.fillMaxWidth().height(54.dp).pressScale(0.97f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Check Answer", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Hint Buttons Row (Get a Hint / Reveal Letter)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WsHintButton(
                        icon = Icons.Outlined.Lightbulb,
                        label = "Get a Hint",
                        sub = if (clueRevealed) "Shown" else "−$HINT_CLUE_COST pts",
                        tint = WsOrange,
                        onClick = { onGetHint() },
                        modifier = Modifier.weight(1f)
                    )
                    WsHintButton(
                        icon = Icons.Outlined.Visibility,
                        label = "Reveal Letter",
                        sub = "0 pts • resets streak",
                        tint = MidnightNavy,
                        onClick = { onRevealLetter() },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Colored Secondary Actions Row (Reshuffle = soft blue / Skip Word = soft rose)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { onReshuffle() },
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                        modifier = Modifier.weight(1f).height(46.dp).pressScale(0.96f)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = WsLevelBlue, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("Reshuffle", color = WsLevelBlue, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(
                        onClick = { onSkipWord() },
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                        modifier = Modifier.weight(1f).height(46.dp).pressScale(0.96f)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Skip Word", color = WsErrorRed, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = WsErrorRed, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }

        // Flying-letter animation overlay (exact StudySphere 210ms FastOutSlowInEasing flight!)
        flyingLetters.forEach { spec ->
            FlyingLetterView(spec = spec)
        }
    }

    // History Modal
    if (showHistoryModal) {
        Dialog(onDismissRequest = { showHistoryModal = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, DividerSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Word History", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MidnightNavy)
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier.size(22.dp).clickable { showHistoryModal = false }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    if (history.isEmpty()) {
                        Text("No words completed yet in this session.", fontSize = 13.5.sp, color = TextSecondary)
                    } else {
                        history.take(8).forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.word, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = MidnightNavy)
                                    Text(item.category, fontSize = 11.sp, color = TextMuted)
                                }
                                Text(
                                    text = if (item.status == "Solved") "+${item.points} pts" else "Skipped",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.status == "Solved") WsSuccessGreen else WsErrorRed
                                )
                            }
                            if (idx < history.lastIndex && idx < 7) HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }
            }
        }
    }

    // Pause Modal
    if (showPauseModal) {
        Dialog(onDismissRequest = { showPauseModal = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, DividerSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Game Paused", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MidnightNavy)
                    Text("Score $score  ·  Streak $streak  ·  Level $level", fontSize = 13.sp, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        onClick = { showPauseModal = false },
                        shape = RoundedCornerShape(14.dp),
                        color = WsOrange,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Resume", color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = { onRestartSession() },
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Restart Session", color = WsErrorRed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = { showPauseModal = false; onBack() },
                        shape = RoundedCornerShape(14.dp),
                        color = CloudGrey,
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Exit to Games", color = MidnightNavy, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedStatColumn(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    val scale = remember { Animatable(1f) }
    var lastVal by remember { mutableIntStateOf(value) }
    LaunchedEffect(value) {
        if (value != lastVal) {
            lastVal = value
            scale.snapTo(1f)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 320
                    1.24f at 110 using FastOutSlowInEasing
                    1f at 320 using FastOutSlowInEasing
                }
            )
        }
    }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$value",
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
        )
        Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = TextSecondary)
    }
}

@Composable
private fun WsHintButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    sub: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, DividerSubtle),
        modifier = modifier.height(62.dp).pressScale(0.96f)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(9.dp))
            Column {
                Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MidnightNavy, maxLines = 1)
                Text(sub, fontSize = 11.sp, color = TextSecondary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun FlyingLetterView(spec: FlyingLetterSpec) {
    val progress = remember(spec.id) { Animatable(0f) }
    val density = LocalDensity.current

    LaunchedEffect(spec.id) {
        progress.animateTo(1f, tween(durationMillis = 210, easing = FastOutSlowInEasing))
        spec.onDone()
    }

    val t = progress.value
    val curX = spec.startTopLeft.x + (spec.endTopLeft.x - spec.startTopLeft.x) * t
    val curY = spec.startTopLeft.y + (spec.endTopLeft.y - spec.startTopLeft.y) * t
    val curW = with(density) { (spec.startSize.width + (spec.endSize.width - spec.startSize.width) * t).toDp() }
    val curH = with(density) { (spec.startSize.height + (spec.endSize.height - spec.startSize.height) * t).toDp() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset { IntOffset(curX.roundToInt(), curY.roundToInt()) }
            .size(width = curW, height = curH)
            .clip(RoundedCornerShape(14.dp))
            .background(WsOrangeSoft)
            .border(1.2.dp, WsOrange, RoundedCornerShape(14.dp))
    ) {
        Text(spec.letter, color = WsOrangeText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

