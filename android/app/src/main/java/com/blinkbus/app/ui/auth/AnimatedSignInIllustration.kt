package com.blinkbus.app.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Navy = Color(0xFF102A43)
private val NavySoft = Color(0xFF1E3A5F)
private val Orange = Color(0xFFF97316)
private val Amber = Color(0xFFFFB547)
private val RedLight = Color(0xFFEF4444)
private val Skyline = Color(0xFFD4E1EE)
private val AcPodFill = Color(0xFFDCE6F0)
private val HubRim = Color(0xFFE7EEF5)
private val GlassBlue = Color(0xFF60A5FA)

private fun easeInOutCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).let { it * it * it } / 2f
}

/** Evaluates a point along the cubic Bézier route arc. */
private fun cubicPoint(t: Float, p0: Offset, p1: Offset, p2: Offset, p3: Offset): Offset {
    val u = 1f - t
    val tt = t * t
    val uu = u * u
    val uuu = uu * u
    val ttt = tt * t
    return Offset(
        x = uuu * p0.x + 3f * uu * t * p1.x + 3f * u * tt * p2.x + ttt * p3.x,
        y = uuu * p0.y + 3f * uu * t * p1.y + 3f * u * tt * p2.y + ttt * p3.y
    )
}

/**
 * Animated Sign-In bus illustration faithful to `ill_auth_signin.xml` (320×200 viewport):
 * - Location pin glides end-to-end along the route arc, pausing 3.0s at each end.
 * - Bus gently vibrates on its suspension with spinning wheel hubs and trailing wind streaks.
 * - Bus stop pole glides right-to-left, fades away cleanly at the left end, waits 3.0s,
 *   then physically re-enters from the right edge (no fade-in).
 */
@Composable
fun AnimatedSignInBusIllustration(modifier: Modifier = Modifier) {
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { frameNanos ->
                elapsedSec = (frameNanos - startNanos) / 1_000_000_000f
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Uniform aspect-fit mapping from 320×200 virtual artboard to actual Canvas size
        val vw = 320f
        val vh = 200f
        val scale = minOf(size.width / vw, size.height / vh)
        val dx = (size.width - vw * scale) / 2f
        val dy = (size.height - vh * scale) / 2f

        withTransform({
            translate(dx, dy)
            scale(scale, scale, Offset.Zero)
        }) {
            // 1. Soft warm ambient sun disc
            drawCircle(
                color = Orange.copy(alpha = 0.12f),
                radius = 30f,
                center = Offset(214f, 64f)
            )

            // 2. Minimal distant city skyline (very subtle parallax drift)
            val skylineShift = ((elapsedSec * 7f) % 320f)
            drawSkylineGroup(-skylineShift)
            drawSkylineGroup(320f - skylineShift)

            // 3. Curved transit route arc & origin dot
            val p0 = Offset(62f, 74f)
            val p1 = Offset(112f, 32f)
            val p2 = Offset(192f, 30f)
            val p3 = Offset(244f, 62f)

            val arcPath = Path().apply {
                moveTo(p0.x, p0.y)
                cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
            }
            drawPath(
                path = arcPath,
                color = Orange,
                style = Stroke(width = 2.4f, cap = StrokeCap.Round)
            )

            // Endpoint markers
            drawCircle(color = Color.White, radius = 4.6f, center = p0)
            drawCircle(color = Orange, radius = 4.6f, center = p0, style = Stroke(width = 2.3f))
            drawCircle(color = Color.White, radius = 4.6f, center = p3)
            drawCircle(color = Navy.copy(alpha = 0.45f), radius = 4.6f, center = p3, style = Stroke(width = 2.0f))

            // 4. Location Pin timeline: 1.4s move -> 3.0s pause -> 1.4s return -> 3.0s pause (8.8s loop)
            val pinCycle = elapsedSec % 8.8f
            val pinT = when {
                pinCycle < 1.4f -> easeInOutCubic(pinCycle / 1.4f)
                pinCycle < 4.4f -> 1f
                pinCycle < 5.8f -> 1f - easeInOutCubic((pinCycle - 4.4f) / 1.4f)
                else -> 0f
            }
            val pinPaused = (pinCycle in 1.4f..4.4f) || (pinCycle >= 5.8f)
            val pinAnchor = cubicPoint(pinT, p0, p1, p2, p3)
            val pinBob = if (pinPaused) sin(elapsedSec * 4.2f) * 1.4f else 0f

            // Subtle radar pulse while resting at either end
            if (pinPaused) {
                val pulseT = (elapsedSec * 1.1f) % 1f
                drawCircle(
                    color = Orange.copy(alpha = (1f - pulseT) * 0.34f),
                    radius = 5f + pulseT * 13f,
                    center = pinAnchor
                )
            }
            drawRoutePin(Offset(pinAnchor.x, pinAnchor.y + pinBob))

            // 5. Road baseline with subtle scrolling dashed lane ticks
            drawRoundRect(
                color = Navy.copy(alpha = 0.09f),
                topLeft = Offset(20f, 154f),
                size = Size(280f, 5f),
                cornerRadius = CornerRadius(2.5f, 2.5f)
            )
            val dashOffset = (elapsedSec * 92f) % 36f
            var dashX = 24f - dashOffset
            while (dashX < 292f) {
                val startX = dashX.coerceAtLeast(24f)
                val endX = (dashX + 14f).coerceAtMost(292f)
                if (endX > startX) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(startX, 156.5f),
                        end = Offset(endX, 156.5f),
                        strokeWidth = 1.6f,
                        cap = StrokeCap.Round
                    )
                }
                dashX += 36f
            }

            // 6. Bus stop pole loop:
            //    0.0s–2.9s: glides right-to-left (x: 342 -> 18) with identical fast 25f fade on arrival & departure
            //    2.9s–5.9s: off-screen pause for exact 3.0s
            val poleLoop = elapsedSec % 5.9f
            if (poleLoop < 2.9f) {
                val progress = poleLoop / 2.9f
                val poleX = 342f - progress * 324f
                val fadeSpan = 25f
                val enterAlpha = ((342f - poleX) / fadeSpan).coerceIn(0f, 1f)
                val exitAlpha = ((poleX - 18f) / fadeSpan).coerceIn(0f, 1f)
                val poleAlpha = minOf(enterAlpha, exitAlpha)
                if (poleAlpha > 0.01f) {
                    drawBusStopPole(x = poleX, alpha = poleAlpha)
                }
            }

            // 7. Wind streaks trailing behind & gently skimming above the roof
            drawWindStreaks(elapsedSec)

            // 8. Ground contact shadow beneath bus (steady while body vibrates gently)
            drawRoundRect(
                color = Navy.copy(alpha = 0.14f),
                topLeft = Offset(62f, 152f),
                size = Size(176f, 6f),
                cornerRadius = CornerRadius(3f, 3f)
            )

            // 9. Bus with subtle road vibration & spinning alloy wheels
            val vibY = sin(elapsedSec * 22f) * 0.65f + sin(elapsedSec * 11f) * 0.5f
            val wheelAngleDeg = (elapsedSec * 340f) % 360f
            drawBus(offsetY = vibY, wheelAngleDeg = wheelAngleDeg)
        }
    }
}

private fun DrawScope.drawSkylineGroup(offsetX: Float) {
    val buildings = listOf(
        Triple(46f, 52f, 26f),
        Triple(78f, 74f, 30f),
        Triple(114f, 38f, 22f),
        Triple(178f, 62f, 28f),
        Triple(212f, 44f, 24f)
    )
    buildings.forEach { (bx, bh, bw) ->
        val x = bx + offsetX
        if (x + bw < -10f || x > 330f) return@forEach
        drawRect(
            color = Skyline.copy(alpha = 0.62f),
            topLeft = Offset(x, 154f - bh),
            size = Size(bw, bh)
        )
    }
    // Window dashes on tallest towers
    val w1 = 86f + offsetX
    if (w1 + 14f > 0f && w1 < 320f) {
        for (wy in listOf(94f, 104f, 114f)) {
            drawRect(color = Color.White.copy(alpha = 0.68f), topLeft = Offset(w1, wy), size = Size(14f, 3f))
        }
    }
    val w2 = 186f + offsetX
    if (w2 + 12f > 0f && w2 < 320f) {
        for (wy in listOf(104f, 114f)) {
            drawRect(color = Color.White.copy(alpha = 0.68f), topLeft = Offset(w2, wy), size = Size(12f, 3f))
        }
    }
}

private fun DrawScope.drawRoutePin(tip: Offset) {
    val cx = tip.x
    val tipY = tip.y
    val pinPath = Path().apply {
        moveTo(cx, tipY - 34f)
        cubicTo(cx - 7f, tipY - 34f, cx - 12.5f, tipY - 28.5f, cx - 12.5f, tipY - 21.5f)
        cubicTo(cx - 12.5f, tipY - 12.5f, cx, tipY, cx, tipY)
        cubicTo(cx, tipY, cx + 12.5f, tipY - 12.5f, cx + 12.5f, tipY - 21.5f)
        cubicTo(cx + 12.5f, tipY - 28.5f, cx + 7f, tipY - 34f, cx, tipY - 34f)
        close()
    }
    drawPath(path = pinPath, color = Navy)
    drawCircle(color = Color.White, radius = 4.5f, center = Offset(cx, tipY - 21.5f))
    drawCircle(color = Orange, radius = 2.3f, center = Offset(cx, tipY - 21.5f))
}

private fun DrawScope.drawBusStopPole(x: Float, alpha: Float) {
    // Pole stem
    drawRect(
        color = Navy.copy(alpha = alpha),
        topLeft = Offset(x, 108f),
        size = Size(3f, 46f)
    )
    // Sign board
    drawRoundRect(
        color = Orange.copy(alpha = alpha),
        topLeft = Offset(x - 8f, 92f),
        size = Size(19f, 18f),
        cornerRadius = CornerRadius(3.5f, 3.5f)
    )
    // Crisp bus glyph rectangle inside sign
    drawRect(
        color = Color.White.copy(alpha = alpha),
        topLeft = Offset(x - 3f, 98.5f),
        size = Size(9f, 6f)
    )
}

private fun DrawScope.drawWindStreaks(t: Float) {
    // Rear speed lines pulsing & streaming left
    val s1 = (t * 1.9f) % 1f
    val x1 = 58f - s1 * 34f
    val a1 = sin(s1 * PI.toFloat()).coerceIn(0f, 1f)
    drawLine(
        color = Orange.copy(alpha = 0.85f * a1),
        start = Offset(x1, 118f),
        end = Offset(x1 - 22f, 118f),
        strokeWidth = 3.4f,
        cap = StrokeCap.Round
    )

    val s2 = (t * 1.9f + 0.45f) % 1f
    val x2 = 58f - s2 * 28f
    val a2 = sin(s2 * PI.toFloat()).coerceIn(0f, 1f)
    drawLine(
        color = Orange.copy(alpha = 0.50f * a2),
        start = Offset(x2, 128f),
        end = Offset(x2 - 16f, 128f),
        strokeWidth = 2.8f,
        cap = StrokeCap.Round
    )

    // Delicate roof airflow wind wisps
    val w1 = (t * 1.25f) % 1f
    val wx1 = 212f - w1 * 170f
    val wa1 = sin(w1 * PI.toFloat()).coerceIn(0f, 1f)
    drawLine(
        color = Navy.copy(alpha = 0.16f * wa1),
        start = Offset(wx1, 86f),
        end = Offset(wx1 - 28f, 86f),
        strokeWidth = 1.8f,
        cap = StrokeCap.Round
    )

    val w2 = (t * 1.1f + 0.55f) % 1f
    val wx2 = 196f - w2 * 160f
    val wa2 = sin(w2 * PI.toFloat()).coerceIn(0f, 1f)
    drawLine(
        color = GlassBlue.copy(alpha = 0.34f * wa2),
        start = Offset(wx2, 92f),
        end = Offset(wx2 - 20f, 92f),
        strokeWidth = 1.6f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawBus(offsetY: Float, wheelAngleDeg: Float) {
    withTransform({ translate(0f, offsetY) }) {
        // Roof AC pod
        val acPath = Path().apply {
            moveTo(98f, 90f)
            lineTo(172f, 90f)
            cubicTo(176f, 90f, 179f, 92.4f, 180.5f, 95f)
            lineTo(90.5f, 95f)
            cubicTo(92f, 92.4f, 94.5f, 90f, 98f, 90f)
            close()
        }
        drawPath(path = acPath, color = AcPodFill)
        drawPath(path = acPath, color = Navy, style = Stroke(width = 1.6f, join = StrokeJoin.Round))

        // Main low-floor electric bus body
        val bodyPath = Path().apply {
            moveTo(74f, 95f)
            lineTo(214f, 95f)
            cubicTo(226f, 95f, 234f, 102f, 238.5f, 113f)
            lineTo(244f, 127f)
            cubicTo(245.5f, 131f, 245.5f, 135f, 244.5f, 139f)
            cubicTo(243.5f, 143.5f, 239.5f, 147f, 234.5f, 147f)
            lineTo(74f, 147f)
            cubicTo(68.5f, 147f, 64f, 142.5f, 64f, 137f)
            lineTo(64f, 105f)
            cubicTo(64f, 99.5f, 68.5f, 95f, 74f, 95f)
            close()
        }
        drawPath(path = bodyPath, color = Color.White)

        // Lower Midnight Navy skirt
        val skirtPath = Path().apply {
            moveTo(65.5f, 131f)
            lineTo(243f, 131f)
            lineTo(243f, 138f)
            cubicTo(243f, 142.5f, 239.5f, 146f, 234.5f, 146f)
            lineTo(74f, 146f)
            cubicTo(69.5f, 146f, 65.5f, 142.5f, 65.5f, 138f)
            close()
        }
        drawPath(path = skirtPath, color = Navy)

        // Signature Sunset Orange transit stripe
        val stripePath = Path().apply {
            moveTo(65.5f, 124f)
            lineTo(241f, 124f)
            lineTo(243f, 131f)
            lineTo(65.5f, 131f)
            close()
        }
        drawPath(path = stripePath, color = Orange)

        // Body crisp outline
        drawPath(path = bodyPath, color = Navy, style = Stroke(width = 2.3f, join = StrokeJoin.Round))

        // Continuous panoramic window glass strip
        val glassPath = Path().apply {
            moveTo(75f, 101.5f)
            lineTo(213f, 101.5f)
            cubicTo(220f, 101.5f, 226f, 105.7f, 228.8f, 112f)
            lineTo(232f, 119.5f)
            cubicTo(232.5f, 120.7f, 231.6f, 122f, 230.2f, 122f)
            lineTo(75f, 122f)
            cubicTo(72.8f, 122f, 71f, 120.2f, 71f, 118f)
            lineTo(71f, 105.5f)
            cubicTo(71f, 103.3f, 72.8f, 101.5f, 75f, 101.5f)
            close()
        }
        drawPath(path = glassPath, color = Navy)

        // Diagonal specular sheen
        val sheen1 = Path().apply { moveTo(96f, 101.5f); lineTo(105f, 101.5f); lineTo(96f, 122f); lineTo(87f, 122f); close() }
        val sheen2 = Path().apply { moveTo(148f, 101.5f); lineTo(157f, 101.5f); lineTo(148f, 122f); lineTo(139f, 122f); close() }
        val sheen3 = Path().apply { moveTo(210f, 102.5f); lineTo(217f, 102.5f); lineTo(224.5f, 122f); lineTo(217f, 122f); close() }
        drawPath(sheen1, Color.White.copy(alpha = 0.22f))
        drawPath(sheen2, Color.White.copy(alpha = 0.16f))
        drawPath(sheen3, GlassBlue.copy(alpha = 0.26f))

        // Mullions & door seams
        drawRect(color = NavySoft, topLeft = Offset(114f, 101.5f), size = Size(2.4f, 20.5f))
        drawRect(color = NavySoft, topLeft = Offset(164f, 101.5f), size = Size(2.4f, 20.5f))
        drawLine(color = AcPodFill, start = Offset(180f, 123f), end = Offset(180f, 145f), strokeWidth = 1.4f)
        drawLine(color = AcPodFill, start = Offset(194f, 123f), end = Offset(194f, 145f), strokeWidth = 1.4f)

        // Side mirror winglet
        val mirrorPath = Path().apply {
            moveTo(234f, 105f)
            lineTo(240.5f, 105f)
            cubicTo(242f, 105f, 243f, 106f, 242.7f, 107.4f)
            lineTo(241.5f, 114.4f)
            lineTo(237.5f, 114.4f)
            lineTo(238.3f, 108.9f)
            lineTo(234f, 108.9f)
            close()
        }
        drawPath(mirrorPath, Navy)

        // Warm amber headlight LED & red taillight
        val headLight = Path().apply {
            moveTo(233f, 132f)
            lineTo(243f, 132f)
            cubicTo(244.2f, 132f, 244.6f, 134.2f, 243.8f, 136.6f)
            lineTo(233f, 136.6f)
            close()
        }
        drawPath(headLight, Amber)
        drawRect(color = RedLight, topLeft = Offset(64f, 128f), size = Size(4.2f, 7.2f))

        // Flush recessed spinning wheels
        drawSpinningWheel(center = Offset(104f, 145f), angleDeg = wheelAngleDeg)
        drawSpinningWheel(center = Offset(204f, 145f), angleDeg = wheelAngleDeg)
    }
}

private fun DrawScope.drawSpinningWheel(center: Offset, angleDeg: Float) {
    drawCircle(color = Color.White, radius = 13f, center = center)
    drawCircle(color = Navy, radius = 11f, center = center)
    drawCircle(color = HubRim, radius = 5.5f, center = center)

    // Subtle spinning hub spokes so the wheel motion reads cleanly
    rotate(degrees = angleDeg, pivot = center) {
        for (i in 0 until 3) {
            val rad = (i * 120.0) * PI / 180.0
            val sx = center.x + (cos(rad) * 4.8).toFloat()
            val sy = center.y + (sin(rad) * 4.8).toFloat()
            drawLine(
                color = Navy,
                start = center,
                end = Offset(sx, sy),
                strokeWidth = 1.4f,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(color = Orange, radius = 2.6f, center = center)
}

