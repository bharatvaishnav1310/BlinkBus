package com.blinkbus.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 1. Home Icon — roof jumps slightly upward and settles cleanly on tap.
 */
@Composable
fun AnimatedHomeNavIcon(
    tint: Color,
    filled: Boolean,
    tapCount: Int,
    modifier: Modifier = Modifier
) {
    val roofJump = remember { Animatable(0f) }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            roofJump.snapTo(0f)
            roofJump.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 480
                    -0.18f at 130 using FastOutSlowInEasing
                    0.04f at 280 using FastOutSlowInEasing
                    -0.05f at 380 using FastOutSlowInEasing
                    0f at 480
                }
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.088f
        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Grounded house base (does not jump)
        val bodyPath = Path().apply {
            moveTo(w * 0.22f, h * 0.46f)
            lineTo(w * 0.22f, h * 0.84f)
            lineTo(w * 0.78f, h * 0.84f)
            lineTo(w * 0.78f, h * 0.46f)
        }
        if (filled) {
            drawRect(
                color = tint.copy(alpha = 0.20f),
                topLeft = Offset(w * 0.22f, h * 0.46f),
                size = Size(w * 0.56f, h * 0.38f)
            )
        }
        drawPath(bodyPath, tint, style = stroke)

        // Minimal centered doorway
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.42f, h * 0.62f),
            size = Size(w * 0.16f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            style = if (filled) Stroke(width = strokeW * 0.85f) else stroke
        )

        // Roof jumps up & comes back cleanly
        withTransform({ translate(0f, roofJump.value * h) }) {
            val roofPath = Path().apply {
                moveTo(w * 0.10f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.16f)
                lineTo(w * 0.90f, h * 0.50f)
            }
            if (filled) {
                val fillRoof = Path().apply {
                    moveTo(w * 0.14f, h * 0.48f)
                    lineTo(w * 0.50f, h * 0.18f)
                    lineTo(w * 0.86f, h * 0.48f)
                    close()
                }
                drawPath(fillRoof, tint.copy(alpha = 0.20f))
            }
            drawPath(roofPath, tint, style = stroke)
        }
    }
}

/**
 * 2. Explore Compass Icon — needle spins smoothly and locks back onto North on tap.
 */
@Composable
fun AnimatedExploreNavIcon(
    tint: Color,
    filled: Boolean,
    tapCount: Int,
    modifier: Modifier = Modifier
) {
    val needleAngle = remember { Animatable(0f) }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            needleAngle.snapTo(0f)
            needleAngle.animateTo(
                targetValue = 360f,
                animationSpec = keyframes {
                    durationMillis = 720
                    220f at 280 using FastOutSlowInEasing
                    388f at 480 using FastOutSlowInEasing
                    348f at 600 using FastOutSlowInEasing
                    360f at 720
                }
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.5f, h * 0.5f)
        val radius = w * 0.40f
        val strokeW = w * 0.085f

        if (filled) {
            drawCircle(color = tint.copy(alpha = 0.18f), radius = radius, center = center)
        }
        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = Stroke(width = strokeW)
        )

        rotate(degrees = needleAngle.value, pivot = center) {
            // North pointer (solid diamond half)
            val north = Path().apply {
                moveTo(w * 0.50f, h * 0.24f)
                lineTo(w * 0.60f, h * 0.50f)
                lineTo(w * 0.40f, h * 0.50f)
                close()
            }
            drawPath(north, tint)

            // South pointer (lighter / outlined)
            val south = Path().apply {
                moveTo(w * 0.50f, h * 0.76f)
                lineTo(w * 0.60f, h * 0.50f)
                lineTo(w * 0.40f, h * 0.50f)
                close()
            }
            drawPath(south, tint.copy(alpha = if (filled) 0.55f else 0.35f))
            drawCircle(color = Color.White, radius = w * 0.055f, center = center)
        }
    }
}

/**
 * 3. Bookings Ticket Icon — sways left & right while its middle dotted perforation strip scrolls downward.
 */
@Composable
fun AnimatedBookingsNavIcon(
    tint: Color,
    filled: Boolean,
    tapCount: Int,
    modifier: Modifier = Modifier
) {
    val swayDeg = remember { Animatable(0f) }
    val dashScroll = remember { Animatable(0f) }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            launch {
                swayDeg.snapTo(0f)
                swayDeg.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 760
                        -12f at 140 using FastOutSlowInEasing
                        10f at 300 using FastOutSlowInEasing
                        -6f at 460 using FastOutSlowInEasing
                        3f at 610 using FastOutSlowInEasing
                        0f at 760
                    }
                )
            }
            launch {
                dashScroll.snapTo(0f)
                dashScroll.animateTo(
                    targetValue = 2f,
                    animationSpec = tween(durationMillis = 760, easing = LinearEasing)
                )
                dashScroll.snapTo(0f)
            }
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.082f
        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val center = Offset(w * 0.5f, h * 0.5f)

        rotate(degrees = swayDeg.value, pivot = center) {
            val left = w * 0.10f
            val right = w * 0.90f
            val top = h * 0.24f
            val bottom = h * 0.76f
            val notchR = h * 0.095f
            val midY = h * 0.50f
            val cr = w * 0.09f

            val ticketPath = Path().apply {
                moveTo(left + cr, top)
                lineTo(right - cr, top)
                quadraticTo(right, top, right, top + cr)
                lineTo(right, midY - notchR)
                arcTo(
                    rect = Rect(right - notchR, midY - notchR, right + notchR, midY + notchR),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = -180f,
                    forceMoveTo = false
                )
                lineTo(right, bottom - cr)
                quadraticTo(right, bottom, right - cr, bottom)
                lineTo(left + cr, bottom)
                quadraticTo(left, bottom, left, bottom - cr)
                lineTo(left, midY + notchR)
                arcTo(
                    rect = Rect(left - notchR, midY - notchR, left + notchR, midY + notchR),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = -180f,
                    forceMoveTo = false
                )
                lineTo(left, top + cr)
                quadraticTo(left, top, left + cr, top)
                close()
            }

            if (filled) {
                drawPath(ticketPath, tint.copy(alpha = 0.18f))
            }
            drawPath(ticketPath, tint, style = stroke)

            // Scrolling dotted perforation strip clipped cleanly inside the ticket
            clipPath(path = ticketPath, clipOp = ClipOp.Intersect) {
                val sepX = w * 0.62f
                val step = h * 0.17f
                val offset = (dashScroll.value % 1f) * step
                var y = top - step + offset
                while (y < bottom + step) {
                    drawCircle(
                        color = tint,
                        radius = w * 0.036f,
                        center = Offset(sepX, y)
                    )
                    y += step
                }
            }
        }
    }
}

/**
 * 4. Play Game Controller Icon — the 4 action buttons shuffle around their positions
 *    and smoothly return to normal at the end of the animation.
 */
@Composable
fun AnimatedPlayNavIcon(
    tint: Color,
    filled: Boolean,
    tapCount: Int,
    modifier: Modifier = Modifier
) {
    val shufflePhase = remember { Animatable(0f) }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            shufflePhase.snapTo(0f)
            shufflePhase.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
            )
            shufflePhase.snapTo(0f)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.082f
        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Rounded game controller body
        val controllerRectTop = Offset(w * 0.10f, h * 0.28f)
        val controllerSize = Size(w * 0.80f, h * 0.44f)
        if (filled) {
            drawRoundRect(
                color = tint.copy(alpha = 0.18f),
                topLeft = controllerRectTop,
                size = controllerSize,
                cornerRadius = CornerRadius(h * 0.22f, h * 0.22f)
            )
        }
        drawRoundRect(
            color = tint,
            topLeft = controllerRectTop,
            size = controllerSize,
            cornerRadius = CornerRadius(h * 0.22f, h * 0.22f),
            style = stroke
        )

        // Left D-pad (+)
        val dCx = w * 0.31f
        val dCy = h * 0.50f
        val arm = w * 0.085f
        drawLine(tint, Offset(dCx - arm, dCy), Offset(dCx + arm, dCy), strokeWidth = strokeW * 0.92f, cap = StrokeCap.Round)
        drawLine(tint, Offset(dCx, dCy - arm), Offset(dCx, dCy + arm), strokeWidth = strokeW * 0.92f, cap = StrokeCap.Round)

        // Right 4 buttons shuffling smoothly around their diamond orbit and returning home
        val bCenter = Offset(w * 0.68f, h * 0.50f)
        val orbitR = w * 0.095f
        val angleRad = shufflePhase.value * 2.0 * PI
        val dotR = w * 0.038f
        val alphas = floatArrayOf(1f, 0.72f, 0.95f, 0.68f)
        for (i in 0 until 4) {
            val theta = (i * PI / 2.0) + angleRad
            val bx = bCenter.x + (cos(theta) * orbitR).toFloat()
            val by = bCenter.y + (sin(theta) * orbitR).toFloat()
            drawCircle(
                color = tint.copy(alpha = alphas[i]),
                radius = dotR,
                center = Offset(bx, by)
            )
        }
    }
}

/**
 * 5. Profile Person Icon — gentle human sigh (inhale shoulders rise slightly,
 *    brief pause, soft exhale drop + tiny head nod) on tap.
 */
@Composable
fun AnimatedProfileNavIcon(
    tint: Color,
    filled: Boolean,
    tapCount: Int,
    modifier: Modifier = Modifier
) {
    val breathY = remember { Animatable(0f) }
    val headNod = remember { Animatable(0f) }

    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            launch {
                breathY.snapTo(0f)
                breathY.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 820
                        // Slow gentle inhale up
                        -0.075f at 240 using FastOutSlowInEasing
                        // Brief soft hold
                        -0.065f at 360 using FastOutSlowInEasing
                        // Relaxed sigh exhale down
                        0.065f at 610 using FastOutSlowInEasing
                        // Settle back neutrally
                        0f at 820 using FastOutSlowInEasing
                    }
                )
            }
            launch {
                headNod.snapTo(0f)
                headNod.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 820
                        -0.03f at 240 using FastOutSlowInEasing
                        0.045f at 590 using FastOutSlowInEasing
                        0f at 820 using FastOutSlowInEasing
                    }
                )
            }
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.085f
        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val center = Offset(w * 0.5f, h * 0.5f)
        val radius = w * 0.40f

        if (filled) {
            drawCircle(color = tint.copy(alpha = 0.16f), radius = radius, center = center)
        }
        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = Stroke(width = strokeW)
        )

        // Subtle inner clip so sighing shoulders never escape the circle bezel
        val clipCircle = Path().apply {
            addOval(Rect(center.x - radius + strokeW * 0.35f, center.y - radius + strokeW * 0.35f, center.x + radius - strokeW * 0.35f, center.y + radius - strokeW * 0.35f))
        }
        clipPath(clipCircle) {
            // Head (tiny inhale lift + gentle exhale nod)
            val headCenter = Offset(w * 0.50f, h * (0.40f + breathY.value * 0.65f + headNod.value))
            if (filled) {
                drawCircle(color = tint, radius = w * 0.125f, center = headCenter)
            } else {
                drawCircle(color = tint, radius = w * 0.125f, center = headCenter, style = stroke)
            }

            // Shoulders (rising on inhale, relaxing downward on exhale sigh)
            val sY = breathY.value * h
            val shoulders = Path().apply {
                moveTo(w * 0.24f, h * 0.84f + sY)
                cubicTo(
                    w * 0.26f, h * 0.60f + sY,
                    w * 0.74f, h * 0.60f + sY,
                    w * 0.76f, h * 0.84f + sY
                )
            }
            if (filled) {
                val fillShoulders = Path().apply {
                    addPath(shoulders)
                    lineTo(w * 0.76f, h * 1.05f)
                    lineTo(w * 0.24f, h * 1.05f)
                    close()
                }
                drawPath(fillShoulders, tint)
            } else {
                drawPath(shoulders, tint, style = stroke)
            }
        }
    }
}

