package com.blinkbus.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.StatusBlue
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.theme.WarmAmber

data class MapPoint(val x: Float, val y: Float, val label: String = "")

data class MapVehicleMarker(
    val id: String,
    val x: Float,
    val y: Float,
    val color: Color = VibrantTeal,
    val isBus: Boolean = true,
    val isSelected: Boolean = false
)

/**
 * High-craft offline vector city map canvas showing subtle roads, city blocks,
 * parks, water channel, route polylines, stop pins, passenger dot, and animated vehicle markers.
 * Works 100% offline with zero external map tile dependencies.
 */
@Composable
fun VectorCityMap(
    routePoints: List<MapPoint> = emptyList(),
    secondaryRoutePoints: List<MapPoint> = emptyList(),
    vehicles: List<MapVehicleMarker> = emptyList(),
    passengerLocation: MapPoint? = null,
    activeStopIndex: Int = -1,
    satelliteTint: Boolean = false,
    modifier: Modifier = Modifier
) {
    val pulse = rememberInfiniteTransition(label = "map_pulse")
    val pulseRadius by pulse.animateFloat(
        initialValue = 12f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_r"
    )
    val pulseAlpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_a"
    )

    val bg = if (satelliteTint) Color(0xFFDCE6DE) else Color(0xFFEBF0F5)
    val blockColor = if (satelliteTint) Color(0xFFCDE0D2) else Color(0xFFE1E8F0)
    val parkColor = if (satelliteTint) Color(0xFFB5D6BE) else Color(0xFFD4ECDD)
    val waterColor = Color(0xFFC7E2F4)
    val roadColor = if (satelliteTint) Color(0xFFF6F7F4) else PureWhite
    val majorRoadColor = if (satelliteTint) Color(0xFFF9EED8) else Color(0xFFFAFBFD)

    Box(modifier = modifier.background(bg)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Parks
            drawRoundRect(
                color = parkColor,
                topLeft = Offset(w * 0.08f, h * 0.14f),
                size = Size(w * 0.22f, h * 0.16f),
                cornerRadius = CornerRadius(22f, 22f)
            )
            drawRoundRect(
                color = parkColor,
                topLeft = Offset(w * 0.68f, h * 0.58f),
                size = Size(w * 0.24f, h * 0.18f),
                cornerRadius = CornerRadius(24f, 24f)
            )

            // Water body / canal
            val waterPath = Path().apply {
                moveTo(w * 0.72f, 0f)
                cubicTo(w * 0.66f, h * 0.22f, w * 0.88f, h * 0.34f, w * 0.96f, h * 0.52f)
                lineTo(w, h * 0.45f)
                lineTo(w, 0f)
                close()
            }
            drawPath(waterPath, color = waterColor)

            // Subtle city building blocks
            val blocks = listOf(
                Triple(0.05f, 0.36f, Size(0.18f, 0.12f)),
                Triple(0.28f, 0.36f, Size(0.16f, 0.11f)),
                Triple(0.49f, 0.36f, Size(0.15f, 0.12f)),
                Triple(0.10f, 0.54f, Size(0.15f, 0.16f)),
                Triple(0.32f, 0.53f, Size(0.18f, 0.14f)),
                Triple(0.42f, 0.12f, Size(0.19f, 0.14f)),
                Triple(0.16f, 0.77f, Size(0.22f, 0.13f)),
                Triple(0.46f, 0.74f, Size(0.16f, 0.16f))
            )
            blocks.forEach { (bx, by, bs) ->
                drawRoundRect(
                    color = blockColor,
                    topLeft = Offset(w * bx, h * by),
                    size = Size(w * bs.width, h * bs.height),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }

            // Secondary grid roads
            for (i in 1..4) {
                drawLine(
                    color = roadColor,
                    start = Offset(0f, h * (i * 0.2f)),
                    end = Offset(w, h * (i * 0.2f)),
                    strokeWidth = 10f
                )
                drawLine(
                    color = roadColor,
                    start = Offset(w * (i * 0.22f), 0f),
                    end = Offset(w * (i * 0.22f), h),
                    strokeWidth = 10f
                )
            }

            // Major arterial boulevard
            val boulevard = Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.28f, h * 0.62f, w * 0.52f, h * 0.45f, w, h * 0.28f)
            }
            drawPath(
                path = boulevard,
                color = majorRoadColor,
                style = Stroke(width = 24f, cap = StrokeCap.Round)
            )
            drawPath(
                path = boulevard,
                color = Color(0xFFD6DFE8),
                style = Stroke(
                    width = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                )
            )

            // Secondary route overlay (e.g. driver's existing route in Blink Ride)
            if (secondaryRoutePoints.size >= 2) {
                val p = Path().apply {
                    moveTo(secondaryRoutePoints.first().x * w, secondaryRoutePoints.first().y * h)
                    secondaryRoutePoints.drop(1).forEach { pt ->
                        lineTo(pt.x * w, pt.y * h)
                    }
                }
                drawPath(
                    path = p,
                    color = MidnightNavy.copy(alpha = 0.55f),
                    style = Stroke(
                        width = 8f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
                    )
                )
            }

            // Primary route polyline
            if (routePoints.size >= 2) {
                val p = Path().apply {
                    moveTo(routePoints.first().x * w, routePoints.first().y * h)
                    routePoints.drop(1).forEach { pt ->
                        lineTo(pt.x * w, pt.y * h)
                    }
                }
                drawPath(
                    path = p,
                    color = MidnightNavy.copy(alpha = 0.16f),
                    style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = p,
                    color = VibrantTeal,
                    style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Stop pins
                routePoints.forEachIndexed { idx, pt ->
                    val center = Offset(pt.x * w, pt.y * h)
                    val completed = activeStopIndex >= 0 && idx < activeStopIndex
                    val isNext = idx == activeStopIndex
                    drawCircle(
                        color = PureWhite,
                        radius = if (isNext) 11f else 8f,
                        center = center
                    )
                    drawCircle(
                        color = when {
                            completed -> VibrantTeal
                            isNext -> MidnightNavy
                            else -> Color(0xFF94A3B8)
                        },
                        radius = if (isNext) 7f else 5f,
                        center = center
                    )
                }
            }

            // Passenger location marker with pulse ring
            if (passengerLocation != null) {
                val pCenter = Offset(passengerLocation.x * w, passengerLocation.y * h)
                drawCircle(
                    color = StatusBlue.copy(alpha = pulseAlpha),
                    radius = pulseRadius,
                    center = pCenter
                )
                drawCircle(color = PureWhite, radius = 11f, center = pCenter)
                drawCircle(color = StatusBlue, radius = 7f, center = pCenter)
            }

            // Vehicle markers
            vehicles.forEach { v ->
                val center = Offset(v.x * w, v.y * h)
                if (v.isSelected) {
                    drawCircle(
                        color = v.color.copy(alpha = pulseAlpha),
                        radius = pulseRadius + 4f,
                        center = center
                    )
                }
                drawCircle(
                    color = MidnightNavy.copy(alpha = 0.18f),
                    radius = if (v.isSelected) 20f else 15f,
                    center = center + Offset(0f, 3f)
                )
                drawCircle(
                    color = PureWhite,
                    radius = if (v.isSelected) 19f else 14f,
                    center = center
                )
                drawCircle(
                    color = v.color,
                    radius = if (v.isSelected) 15f else 11f,
                    center = center
                )
                if (v.isBus) {
                    drawRoundRect(
                        color = PureWhite,
                        topLeft = center - Offset(6f, 4.5f),
                        size = Size(12f, 9f),
                        cornerRadius = CornerRadius(2.5f, 2.5f)
                    )
                } else {
                    rotate(degrees = 20f, pivot = center) {
                        drawRoundRect(
                            color = WarmAmber,
                            topLeft = center - Offset(5f, 3f),
                            size = Size(10f, 6f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }
        }
    }
}

