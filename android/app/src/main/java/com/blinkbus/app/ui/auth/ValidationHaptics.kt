package com.blinkbus.app.ui.auth

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.View

/**
 * Replicated from StudySphere_2's ValidationHaptics:
 * One crisp short pulse per validation failure, respecting system touch-feedback settings.
 */
object ValidationHaptics {
    @Suppress("DEPRECATION")
    fun pulse(view: View) {
        val context = view.context
        if (!view.isHapticFeedbackEnabled || Settings.System.getInt(
                context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1
            ) == 0
        ) return
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() != true) return
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .build()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(20L, VibrationEffect.DEFAULT_AMPLITUDE), attributes)
            } else {
                vibrator.vibrate(20L, attributes)
            }
        } catch (_: Throwable) {
            // Gracefully skip if device denies vibration permission
        }
    }
}

