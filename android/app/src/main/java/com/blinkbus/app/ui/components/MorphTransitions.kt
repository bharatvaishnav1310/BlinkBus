package com.blinkbus.app.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset

/**
 * Replicated StudySphere_2 X (Twitter)-style navigation transition specs:
 *
 * 1. Forward entry (going inside a screen):
 *    - Entering: scale 0.94 -> 1.0 (pivot 50%, 0%), 220ms + alpha 0.35 -> 1.0, 165ms
 *    - Exiting underneath: scale 1.0 -> 0.985 (pivot 50%, 0%), 220ms + alpha 1.0 -> 0.96, 220ms
 *
 * 2. Back-arrow exit (exact reverse zoom-out):
 *    - Exiting on top: scale 1.0 -> 0.94 (pivot 50%, 0%), 200ms + alpha 1.0 -> 0.0, 175ms
 *    - Entering underneath: scale 0.985 -> 1.0 (pivot 50%, 0%), 210ms + alpha 0.96 -> 1.0, 210ms
 *
 * 3. Predictive edge-back gesture commit:
 *    - Zero-animation instant swap (the interactive floating card drag already completed visually).
 */
object BlinkMotion {
    private val TopCenterPivot = TransformOrigin(0.5f, 0f)

    val ScreenSpring = spring<IntOffset>(
        dampingRatio = 0.86f,
        stiffness = 380f
    )
    val FloatSpring = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = 360f
    )
    val SheetSpring = spring<Float>(
        dampingRatio = 0.80f,
        stiffness = 340f
    )
    val MicroSpring = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 520f
    )

    const val MajorDurationMs = 220
    const val MicroDurationMs = 200

    /** StudySphere_2 `screen_enter_zoom` + `screen_hold_under` */
    fun zoomForward(): ContentTransform {
        val enter = scaleIn(
            initialScale = 0.94f,
            transformOrigin = TopCenterPivot,
            animationSpec = tween(220, easing = FastOutSlowInEasing)
        ) + fadeIn(
            initialAlpha = 0.35f,
            animationSpec = tween(165, easing = FastOutSlowInEasing)
        )

        val exit = scaleOut(
            targetScale = 0.985f,
            transformOrigin = TopCenterPivot,
            animationSpec = tween(220, easing = FastOutSlowInEasing)
        ) + fadeOut(
            targetAlpha = 0.96f,
            animationSpec = tween(220, easing = FastOutSlowInEasing)
        )

        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            targetContentZIndex = 1f,
            sizeTransform = SizeTransform(clip = false)
        )
    }

    /** StudySphere_2 `screen_pop_enter_under` + `screen_pop_exit_zoom` (Back arrow button) */
    fun zoomBackArrow(): ContentTransform {
        val enter = scaleIn(
            initialScale = 0.985f,
            transformOrigin = TopCenterPivot,
            animationSpec = tween(210, easing = FastOutSlowInEasing)
        ) + fadeIn(
            initialAlpha = 0.96f,
            animationSpec = tween(210, easing = FastOutSlowInEasing)
        )

        val exit = scaleOut(
            targetScale = 0.94f,
            transformOrigin = TopCenterPivot,
            animationSpec = tween(200, easing = FastOutSlowInEasing)
        ) + fadeOut(
            targetAlpha = 0f,
            animationSpec = tween(175, easing = FastOutSlowInEasing)
        )

        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            targetContentZIndex = 0f,
            sizeTransform = SizeTransform(clip = false)
        )
    }

    /** Used after an interactive predictive edge-back gesture finishes so no animation double-plays. */
    fun instantCommit(): ContentTransform =
        ContentTransform(
            targetContentEnter = EnterTransition.None,
            initialContentExit = ExitTransition.None,
            sizeTransform = SizeTransform(clip = false)
        )

    /** Clean left-right horizontal slide for Onboarding steps & bottom navigation tabs. */
    fun slideHorizontal(forward: Boolean): ContentTransform {
        val dir = if (forward) 1 else -1
        return ContentTransform(
            targetContentEnter = slideInHorizontally(
                animationSpec = tween(280, easing = FastOutSlowInEasing),
                initialOffsetX = { dir * it }
            ) + fadeIn(tween(180, easing = FastOutSlowInEasing)),
            initialContentExit = slideOutHorizontally(
                animationSpec = tween(260, easing = FastOutSlowInEasing),
                targetOffsetX = { -dir * (it * 0.35f).toInt() }
            ) + fadeOut(tween(160, easing = FastOutSlowInEasing)),
            sizeTransform = SizeTransform(clip = false)
        )
    }

    // Convenience aliases kept for any inner view transitions
    fun spatialForward(): ContentTransform = slideHorizontal(forward = true)
    fun spatialBackward(): ContentTransform = slideHorizontal(forward = false)
    fun expandFromBottom(): ContentTransform = zoomForward()
    fun collapseToBottom(): ContentTransform = zoomBackArrow()

    fun tabSwitch(forward: Boolean): ContentTransform = slideHorizontal(forward = forward)
}

/**
 * Tactile press-scale feedback for cards and primary buttons.
 */
fun Modifier.pressScale(
    pressedScale: Float = 0.965f,
    enabled: Boolean = true
): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = BlinkMotion.MicroSpring,
        label = "press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    waitForUpOrCancellation()
                    pressed = false
                }
            }
        }
}

/**
 * Staggered spatial entrance modifier for list items and dashboard cards.
 */
@Composable
fun rememberEntranceProgress(index: Int = 0): Float {
    var shown by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay((index * 35L).coerceAtMost(280L))
        shown = true
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.84f,
            stiffness = 380f
        ),
        label = "entrance_$index"
    )
    return progress
}

fun Modifier.staggeredEntrance(progress: Float, offsetY: Float = 34f): Modifier = this.graphicsLayer {
    alpha = progress.coerceIn(0f, 1f)
    translationY = (1f - progress) * offsetY
    val s = 0.97f + 0.03f * progress
    scaleX = s
    scaleY = s
}
