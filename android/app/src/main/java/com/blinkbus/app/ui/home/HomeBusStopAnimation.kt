package com.blinkbus.app.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.MidnightNavyLight
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusRed
import com.blinkbus.app.ui.theme.WarmAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val BusOrange = Color(0xFFF97316)
private val BusOrangeDark = Color(0xFFEA580C)
private val BusOrangeLight = Color(0xFFFB923C)
private val TreeDeep = Color(0xFF115E59)
private val TreeDark = Color(0xFF0F766E)
private val TreeMid = Color(0xFF14B8A6)
private val TreeHighlight = Color(0xFF5EEAD4)
private val SkinTone = Color(0xFFE0A37A)
private val TrunkBrown = Color(0xFF5C4033)
private val BenchWood = Color(0xFFB4835A)
private val HairDark = Color(0xFF1E293B)
private val PantsNavy = Color(0xFF1E3A5F)
private val NewspaperCream = Color(0xFFFDF8EE)
private val NewspaperInk = Color(0xFF94A3B8)
private val ReaderJacket = Color(0xFF334E68)
private val CommuterJacket = Color(0xFF1E3A5F)
private val ShelterAccent = MidnightNavy

/**
 * Home bus-stop animation sitting flush on the search bar's top edge:
 * - Massive dense multi-layered tree on the left + permanent covered bus stop shelter on the right
 * - Front-facing seated commuter on the bench reading a colorful newspaper (flips page every 10s)
 * - Larger orange BlinkBus glides in gently, stops before the stop, door opens,
 *   commuter walks over and boards cleanly, door closes, bus departs off the right edge
 * - A new commuter walks in from the right edge to wait; loops seamlessly
 */
@Composable
fun HomeBusStopAnimation(modifier: Modifier = Modifier) {
    val busXFrac = remember { Animatable(-0.38f) }
    val doorOpen = remember { Animatable(0f) }
    val exhaustPhase = remember { Animatable(0f) }
    val wheelAngle = remember { Animatable(0f) }
    val bouncePhase = remember { Animatable(0f) }

    val commuterXFrac = remember { Animatable(0.71f) }
    val commuterAlpha = remember { Animatable(1f) }
    val walkPhase = remember { Animatable(0f) }
    val isCommuterMoving = remember { Animatable(0f) }

    val brakeEase = CubicBezierEasing(0.22f, 0.56f, 0.36f, 1.0f)
    val pullAwayEase = CubicBezierEasing(0.42f, 0.0f, 0.85f, 1.0f)

    LaunchedEffect(Unit) {
        while (true) {
            busXFrac.snapTo(-0.38f)
            doorOpen.snapTo(0f)
            commuterXFrac.snapTo(0.71f)
            commuterAlpha.snapTo(1f)
            isCommuterMoving.snapTo(0f)
            exhaustPhase.snapTo(0f)
            bouncePhase.snapTo(0f)

            // 1. Bus glides in calmly and brakes gently before the stop (4.2s)
            val arriveExhaust = launch { exhaustPhase.animateTo(6f, tween(4200, easing = LinearEasing)) }
            val arriveWheel = launch { wheelAngle.animateTo(wheelAngle.value + 560f, tween(4200, easing = brakeEase)) }
            val arriveBounce = launch { bouncePhase.animateTo((8 * PI).toFloat(), tween(4200, easing = LinearEasing)) }
            busXFrac.animateTo(0.37f, tween(4200, easing = brakeEase))
            arriveExhaust.cancel()
            arriveWheel.cancel()
            arriveBounce.cancel()
            bouncePhase.snapTo(0f)

            // 2. Door opens
            doorOpen.animateTo(1f, tween(420))
            delay(300)

            // 3. Commuter walks steadily to the open door & boards simply (2.4s)
            isCommuterMoving.snapTo(1f)
            val wJob1 = launch { walkPhase.animateTo((6 * PI).toFloat(), tween(2400, easing = LinearEasing)) }
            commuterXFrac.animateTo(0.44f, tween(2400, easing = LinearEasing))
            wJob1.cancel()
            isCommuterMoving.snapTo(0f)

            commuterAlpha.animateTo(0f, tween(340))
            doorOpen.animateTo(0f, tween(420))
            delay(420)

            // 4. Bus accelerates smoothly off the right edge (4.2s)
            val departExhaust = launch {
                exhaustPhase.snapTo(0f)
                exhaustPhase.animateTo(6f, tween(4200, easing = LinearEasing))
            }
            val departWheel = launch {
                wheelAngle.animateTo(wheelAngle.value + 560f, tween(4200, easing = pullAwayEase))
            }
            val departBounce = launch {
                bouncePhase.animateTo((8 * PI).toFloat(), tween(4200, easing = LinearEasing))
            }
            busXFrac.animateTo(1.42f, tween(4200, easing = pullAwayEase))
            departExhaust.cancel()
            departWheel.cancel()
            departBounce.cancel()

            // 5. New commuter walks in from the right edge and waits at the stop
            commuterXFrac.snapTo(1.08f)
            commuterAlpha.snapTo(1f)
            delay(600)

            isCommuterMoving.snapTo(1f)
            val wJob2 = launch { walkPhase.animateTo(walkPhase.value + (6 * PI).toFloat(), tween(2600, easing = LinearEasing)) }
            commuterXFrac.animateTo(0.71f, tween(2600, easing = LinearEasing))
            wJob2.cancel()
            isCommuterMoving.snapTo(0f)
            delay(800)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val groundY = h

        // ─── Massive Dense Tree (Left Side) ─────────────────────────────────
        val treeCx = w * 0.145f
        // Wide sturdy trunk with subtle flared roots
        val trunkPath = Path().apply {
            moveTo(treeCx - 13f, groundY)
            quadraticTo(treeCx - 8f, groundY - 18f, treeCx - 7f, groundY - 58f)
            lineTo(treeCx + 7f, groundY - 58f)
            quadraticTo(treeCx + 8f, groundY - 18f, treeCx + 13f, groundY)
            close()
        }
        drawPath(trunkPath, color = TrunkBrown)
        // Small side branch accents
        drawLine(color = TrunkBrown, start = Offset(treeCx - 4f, groundY - 40f), end = Offset(treeCx - 24f, groundY - 56f), strokeWidth = 5.5f, cap = StrokeCap.Round)
        drawLine(color = TrunkBrown, start = Offset(treeCx + 4f, groundY - 42f), end = Offset(treeCx + 24f, groundY - 58f), strokeWidth = 5.5f, cap = StrokeCap.Round)

        // Dense layered multi-tone foliage crown
        drawCircle(color = TreeDeep, radius = 34f, center = Offset(treeCx - 24f, groundY - 68f))
        drawCircle(color = TreeDeep, radius = 34f, center = Offset(treeCx + 24f, groundY - 66f))
        drawCircle(color = TreeDeep, radius = 38f, center = Offset(treeCx, groundY - 82f))

        drawCircle(color = TreeDark, radius = 29f, center = Offset(treeCx - 34f, groundY - 58f))
        drawCircle(color = TreeDark, radius = 29f, center = Offset(treeCx + 34f, groundY - 58f))
        drawCircle(color = TreeDark, radius = 32f, center = Offset(treeCx - 10f, groundY - 88f))
        drawCircle(color = TreeDark, radius = 30f, center = Offset(treeCx + 18f, groundY - 84f))

        drawCircle(color = TreeMid, radius = 22f, center = Offset(treeCx - 18f, groundY - 76f))
        drawCircle(color = TreeMid, radius = 20f, center = Offset(treeCx + 12f, groundY - 72f))
        drawCircle(color = TreeMid, radius = 19f, center = Offset(treeCx + 2f, groundY - 94f))

        // Subtle sunlit leaf highlights
        drawCircle(color = TreeHighlight.copy(alpha = 0.35f), radius = 12f, center = Offset(treeCx - 14f, groundY - 90f))
        drawCircle(color = TreeHighlight.copy(alpha = 0.28f), radius = 10f, center = Offset(treeCx + 14f, groundY - 84f))

        // Small accent tree far right behind shelter
        drawRoundRect(color = TrunkBrown.copy(alpha = 0.78f), topLeft = Offset(w * 0.93f - 4f, groundY - 50f), size = Size(8f, 50f), cornerRadius = CornerRadius(2.5f, 2.5f))
        drawCircle(color = TreeDark.copy(alpha = 0.92f), radius = 22f, center = Offset(w * 0.93f, groundY - 62f))
        drawCircle(color = TreeMid.copy(alpha = 0.80f), radius = 16f, center = Offset(w * 0.91f, groundY - 55f))

        // ─── Covered Bus Stop Shelter + Bench + Sign Pole (permanent) ───────
        val shelterLeft = w * 0.74f
        val shelterW = (w * 0.16f).coerceIn(112f, 148f)
        val shelterH = 74f
        val roofY = groundY - shelterH

        // Back glass wall tint
        drawRoundRect(
            color = Color(0xFFDCE7F2).copy(alpha = 0.58f),
            topLeft = Offset(shelterLeft + 6f, roofY + 6f),
            size = Size(shelterW - 12f, shelterH - 8f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Support pillars
        drawLine(color = MidnightNavy, start = Offset(shelterLeft + 6f, groundY), end = Offset(shelterLeft + 6f, roofY + 4f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(color = MidnightNavy, start = Offset(shelterLeft + shelterW - 6f, groundY), end = Offset(shelterLeft + shelterW - 6f, roofY + 4f), strokeWidth = 4f, cap = StrokeCap.Round)
        // Angled roof cover
        val roofPath = Path().apply {
            moveTo(shelterLeft - 6f, roofY + 5f)
            lineTo(shelterLeft + shelterW + 6f, roofY + 1f)
            lineTo(shelterLeft + shelterW + 6f, roofY + 9f)
            lineTo(shelterLeft - 6f, roofY + 11f)
            close()
        }
        drawPath(roofPath, color = ShelterAccent)
        drawLine(color = BusOrange, start = Offset(shelterLeft - 6f, roofY + 5f), end = Offset(shelterLeft + shelterW + 6f, roofY + 1f), strokeWidth = 2.6f, cap = StrokeCap.Round)

        // Sitting bench
        val benchY = groundY - 21f
        drawRoundRect(color = BenchWood, topLeft = Offset(shelterLeft + 14f, benchY), size = Size(shelterW - 28f, 6f), cornerRadius = CornerRadius(2.5f, 2.5f))
        drawLine(color = MidnightNavy, start = Offset(shelterLeft + 22f, benchY + 6f), end = Offset(shelterLeft + 22f, groundY), strokeWidth = 3f)
        drawLine(color = MidnightNavy, start = Offset(shelterLeft + shelterW - 22f, benchY + 6f), end = Offset(shelterLeft + shelterW - 22f, groundY), strokeWidth = 3f)

        // Bus stop sign pole just left of shelter
        val stopPoleX = shelterLeft - 10f
        drawLine(color = MidnightNavy, start = Offset(stopPoleX, groundY), end = Offset(stopPoleX, groundY - 68f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        drawRoundRect(color = ShelterAccent, topLeft = Offset(stopPoleX - 11f, groundY - 84f), size = Size(22f, 18f), cornerRadius = CornerRadius(4f, 4f))
        drawRoundRect(color = PureWhite, topLeft = Offset(stopPoleX - 7f, groundY - 77f), size = Size(14f, 4.5f), cornerRadius = CornerRadius(2f, 2f))

        // ─── Front-Facing Seated Man Reading Colorful Newspaper ─────────────
        val rx = shelterLeft + shelterW * 0.50f

        // Both legs symmetrical facing the user (side-by-side knees & shins down to shoes)
        drawLine(color = PantsNavy, start = Offset(rx - 6f, benchY + 2f), end = Offset(rx - 7f, groundY - 3f), strokeWidth = 6.2f, cap = StrokeCap.Round)
        drawLine(color = PantsNavy, start = Offset(rx + 6f, benchY + 2f), end = Offset(rx + 7f, groundY - 3f), strokeWidth = 6.2f, cap = StrokeCap.Round)
        // Symmetrical shoes
        drawRoundRect(color = MidnightNavy, topLeft = Offset(rx - 10.5f, groundY - 4.5f), size = Size(7.5f, 4.5f), cornerRadius = CornerRadius(2f, 2f))
        drawRoundRect(color = MidnightNavy, topLeft = Offset(rx + 3f, groundY - 4.5f), size = Size(7.5f, 4.5f), cornerRadius = CornerRadius(2f, 2f))

        // Front-facing shoulders & torso
        drawRoundRect(color = ReaderJacket, topLeft = Offset(rx - 11f, benchY - 22f), size = Size(22f, 23f), cornerRadius = CornerRadius(6f, 6f))
        // Neck & head facing straight toward viewer
        drawLine(color = SkinTone, start = Offset(rx, benchY - 25f), end = Offset(rx, benchY - 21f), strokeWidth = 5f)
        drawCircle(color = SkinTone, radius = 6.5f, center = Offset(rx, benchY - 30f))
        drawArc(
            color = HairDark,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(rx - 6.8f, benchY - 36.8f),
            size = Size(13.6f, 9.8f)
        )

        // Open COLORFUL newspaper held right in front of chest (facing viewer)
        val npW = 28f
        val npH = 19f
        val npLeft = rx - npW * 0.5f
        val npTop = benchY - 21f

        drawRoundRect(color = NewspaperCream, topLeft = Offset(npLeft, npTop), size = Size(npW, npH), cornerRadius = CornerRadius(2f, 2f))
        drawRoundRect(color = MidnightNavy.copy(alpha = 0.28f), topLeft = Offset(npLeft, npTop), size = Size(npW, npH), cornerRadius = CornerRadius(2f, 2f), style = Stroke(width = 1f))
        // Center fold crease
        drawLine(color = NewspaperInk.copy(alpha = 0.55f), start = Offset(rx, npTop + 1f), end = Offset(rx, npTop + npH - 1f), strokeWidth = 0.9f)
        // Colorful newspaper masthead (Deep Navy)
        drawRoundRect(color = MidnightNavy, topLeft = Offset(npLeft + 2f, npTop + 2f), size = Size(npW - 4f, 3.2f), cornerRadius = CornerRadius(1f, 1f))
        // Warm Amber headline block on left page
        drawRoundRect(color = WarmAmber, topLeft = Offset(npLeft + 2.5f, npTop + 7f), size = Size(9.5f, 3f), cornerRadius = CornerRadius(0.8f, 0.8f))
        // Coral Red mini photo box on right page
        drawRoundRect(color = StatusRed.copy(alpha = 0.82f), topLeft = Offset(rx + 2.5f, npTop + 7f), size = Size(8.5f, 6.2f), cornerRadius = CornerRadius(1f, 1f))
        // Ink text lines
        drawLine(color = NewspaperInk, start = Offset(npLeft + 2.5f, npTop + 12.2f), end = Offset(rx - 2f, npTop + 12.2f), strokeWidth = 1.1f)
        drawLine(color = NewspaperInk, start = Offset(npLeft + 2.5f, npTop + 15.2f), end = Offset(rx - 3f, npTop + 15.2f), strokeWidth = 1.1f)
        drawLine(color = NewspaperInk, start = Offset(rx + 2.5f, npTop + 15.2f), end = Offset(npLeft + npW - 2.5f, npTop + 15.2f), strokeWidth = 1.1f)

        // Hands gripping left & right edges of newspaper
        drawCircle(color = SkinTone, radius = 2.6f, center = Offset(npLeft + 1f, npTop + 10.5f))
        drawCircle(color = SkinTone, radius = 2.6f, center = Offset(npLeft + npW - 1f, npTop + 10.5f))

        // ─── Larger Detailed Orange Side-View Bus ───────────────────────────
        val busW = (w * 0.56f).coerceIn(220f, 270f)
        val busH = 78f
        val wheelR = 15.5f
        val isBusMoving = busXFrac.value < 0.365f || busXFrac.value > 0.375f
        val bounceY = if (isBusMoving) sin(bouncePhase.value) * 1.4f else 0f
        val busLeft = w * busXFrac.value - busW * 0.5f
        val busTop = groundY - busH - wheelR * 0.62f + bounceY
        val doorLeft = busLeft + busW * 0.56f
        val doorW = busW * 0.12f
        val winY = busTop + 11f
        val winH = 26f

        // Crisp wind streaks trailing gently behind while moving
        if (isBusMoving) {
            val wp = exhaustPhase.value
            val streaks = listOf(
                Triple(busLeft - 42f - (wp * 12f % 24f), busTop + 18f, 34f),
                Triple(busLeft - 28f - (wp * 16f % 20f), busTop + 36f, 24f),
                Triple(busLeft - 50f - (wp * 10f % 28f), busTop + 56f, 38f)
            )
            streaks.forEachIndexed { idx, (sx, sy, slen) ->
                val a = (0.44f - idx * 0.08f) * (0.65f + 0.35f * sin(wp * 4f + idx))
                drawLine(
                    color = MidnightNavy.copy(alpha = (a * 0.65f).coerceIn(0.10f, 0.34f)),
                    start = Offset(sx, sy),
                    end = Offset(sx + slen, sy),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }

        drawRoundRect(color = BusOrangeLight, topLeft = Offset(busLeft + 40f, busTop - 8f), size = Size(busW * 0.42f, 11f), cornerRadius = CornerRadius(4.5f, 4.5f))

        val busPath = Path().apply {
            moveTo(busLeft + 14f, busTop)
            lineTo(busLeft + busW - 26f, busTop)
            cubicTo(busLeft + busW - 9f, busTop, busLeft + busW - 1f, busTop + 12f, busLeft + busW, busTop + 28f)
            lineTo(busLeft + busW + 2f, busTop + busH - 10f)
            cubicTo(busLeft + busW + 2f, busTop + busH - 4f, busLeft + busW - 2f, busTop + busH, busLeft + busW - 10f, busTop + busH)
            lineTo(busLeft + 10f, busTop + busH)
            cubicTo(busLeft + 4f, busTop + busH, busLeft, busTop + busH - 4f, busLeft, busTop + busH - 11f)
            lineTo(busLeft, busTop + 14f)
            cubicTo(busLeft, busTop + 6f, busLeft + 6f, busTop, busLeft + 14f, busTop)
            close()
        }
        drawPath(busPath, color = BusOrange)
        drawPath(busPath, color = BusOrangeDark, style = Stroke(width = 2.2f))

        drawRoundRect(color = BusOrangeDark, topLeft = Offset(busLeft + 2f, busTop + busH - 18f), size = Size(busW - 2f, 9f), cornerRadius = CornerRadius(2f, 2f))

        val rearWinLeft = busLeft + 14f
        val winW = busW * 0.19f
        val midWinLeft = rearWinLeft + busW * 0.22f
        val frontWinLeft = busLeft + busW - busW * 0.20f - 10f
        listOf(rearWinLeft to winW, midWinLeft to winW, frontWinLeft to busW * 0.20f).forEach { (wx, ww) ->
            drawRoundRect(color = MidnightNavy.copy(alpha = 0.88f), topLeft = Offset(wx, winY), size = Size(ww, winH), cornerRadius = CornerRadius(5f, 5f))
            val sheen = Path().apply {
                moveTo(wx + 7f, winY); lineTo(wx + 14f, winY)
                lineTo(wx + 6f, winY + winH); lineTo(wx - 1f, winY + winH); close()
            }
            drawPath(sheen, color = PureWhite.copy(alpha = 0.22f))
        }

        // Boarding door
        drawRoundRect(color = MidnightNavy.copy(alpha = 0.30f + 0.58f * doorOpen.value), topLeft = Offset(doorLeft, winY + 2f), size = Size(doorW, busH - 16f), cornerRadius = CornerRadius(3.5f, 3.5f))
        if (doorOpen.value > 0.15f) {
            drawRoundRect(color = WarmAmber.copy(alpha = 0.22f * doorOpen.value), topLeft = Offset(doorLeft + 3f, winY + 5f), size = Size(doorW - 6f, busH - 22f), cornerRadius = CornerRadius(2f, 2f))
        }

        drawRoundRect(color = StatusRed, topLeft = Offset(busLeft, busTop + busH - 25f), size = Size(6f, 13f), cornerRadius = CornerRadius(2f, 2f))
        drawRoundRect(color = WarmAmber, topLeft = Offset(busLeft + busW - 9f, busTop + busH - 18f), size = Size(11f, 7f), cornerRadius = CornerRadius(3f, 3f))

        val wheelY = groundY - wheelR
        listOf(busLeft + busW * 0.22f, busLeft + busW * 0.78f).forEach { wx ->
            val center = Offset(wx, wheelY)
            drawCircle(color = PureWhite, radius = wheelR + 2.8f, center = center)
            drawCircle(color = MidnightNavy, radius = wheelR, center = center)
            drawCircle(color = Color(0xFFE7EEF5), radius = wheelR * 0.56f, center = center)
            rotate(degrees = wheelAngle.value, pivot = center) {
                for (a in 0..2) {
                    rotate(degrees = a * 60f, pivot = center) {
                        drawLine(color = MidnightNavy.copy(alpha = 0.75f), start = Offset(center.x - wheelR * 0.45f, center.y), end = Offset(center.x + wheelR * 0.45f, center.y), strokeWidth = 2.2f, cap = StrokeCap.Round)
                    }
                }
            }
            drawCircle(color = BusOrange, radius = 3f, center = center)
        }

        // ─── Commuter Outside (walks from right edge, waits, walks to door & boards) ─
        val mAlpha = commuterAlpha.value
        if (mAlpha > 0.01f) {
            val mx = w * commuterXFrac.value
            val isWalking = isCommuterMoving.value > 0.5f
            val stride = if (isWalking) sin(walkPhase.value) * 8.5f else 0f
            val armSwing = if (isWalking) -sin(walkPhase.value) * 7f else 0f
            val headBob = if (isWalking) abs(sin(walkPhase.value)) * 1.8f else 0f

            val shoeY = groundY - 2f
            val hipY = groundY - 23f - headBob
            val shoulderY = groundY - 42f - headBob
            val headY = groundY - 52f - headBob

            drawLine(color = PantsNavy.copy(alpha = mAlpha * 0.85f), start = Offset(mx + 1f, hipY), end = Offset(mx - stride, shoeY), strokeWidth = 5.8f, cap = StrokeCap.Round)
            drawRoundRect(color = MidnightNavy.copy(alpha = mAlpha), topLeft = Offset(mx - stride - 5f, shoeY - 2f), size = Size(8.5f, 4f), cornerRadius = CornerRadius(2f, 2f))
            drawLine(color = PantsNavy.copy(alpha = mAlpha), start = Offset(mx - 1f, hipY), end = Offset(mx + stride, shoeY), strokeWidth = 5.8f, cap = StrokeCap.Round)
            drawRoundRect(color = MidnightNavy.copy(alpha = mAlpha), topLeft = Offset(mx + stride - 5f, shoeY - 2f), size = Size(8.5f, 4f), cornerRadius = CornerRadius(2f, 2f))
            drawRoundRect(color = MidnightNavy.copy(alpha = mAlpha * 0.9f), topLeft = Offset(mx + 5.5f, shoulderY + 1f), size = Size(7.5f, 16f), cornerRadius = CornerRadius(3f, 3f))
            drawRoundRect(color = CommuterJacket.copy(alpha = mAlpha), topLeft = Offset(mx - 8f, shoulderY - 1f), size = Size(15f, 23f), cornerRadius = CornerRadius(5f, 5f))
            drawLine(color = CommuterJacket.copy(alpha = mAlpha * 0.9f), start = Offset(mx - 1f, shoulderY + 3f), end = Offset(mx + armSwing, shoulderY + 19f), strokeWidth = 4.8f, cap = StrokeCap.Round)
            drawCircle(color = SkinTone.copy(alpha = mAlpha), radius = 2.8f, center = Offset(mx + armSwing, shoulderY + 20f))
            drawLine(color = SkinTone.copy(alpha = mAlpha), start = Offset(mx, shoulderY - 4f), end = Offset(mx, shoulderY + 1f), strokeWidth = 4.2f)
            drawCircle(color = SkinTone.copy(alpha = mAlpha), radius = 7f, center = Offset(mx, headY))
            drawArc(color = HairDark.copy(alpha = mAlpha), startAngle = 180f, sweepAngle = 210f, useCenter = true, topLeft = Offset(mx - 7.4f, headY - 7.6f), size = Size(14.8f, 11.8f))
        }
    }
}
