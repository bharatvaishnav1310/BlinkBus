package com.blinkbus.app.ui.cab

import android.content.Context
import android.speech.tts.TextToSpeech
import com.blinkbus.app.data.model.ClusterItem
import java.util.Locale

class CabVoiceHelper(context: Context) {

    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var isMuted: Boolean = false
    private var lastClusterSignature: String = ""
    private var lastSpokenMs: Long = 0L

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                isReady = (status == TextToSpeech.SUCCESS)
            }
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            runCatching { tts?.stop() }
        }
    }

    private fun applyLocale(language: String) {
        val engine = tts ?: return
        val candidates = if (language == "hi") {
            listOf(Locale("hi", "IN"), Locale("en", "IN"), Locale.US)
        } else {
            listOf(Locale("en", "IN"), Locale.US)
        }
        for (locale in candidates) {
            val availability = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                runCatching { engine.language = locale }
                break
            }
        }
    }

    fun announceCluster(cluster: ClusterItem, language: String): String? {
        val signature = "${cluster.clusterId}:${cluster.waitingCount}"
        val now = System.currentTimeMillis()
        if (signature == lastClusterSignature && (now - lastSpokenMs) < COOLDOWN_MS) {
            return null
        }
        val distText = "%.1f".format(cluster.distanceAheadKm)
        val message = if (language == "hi") {
            "${cluster.stopName} के पास $distText किलोमीटर आगे ${cluster.waitingCount} यात्री इंतज़ार कर रहे हैं"
        } else {
            val word = if (cluster.waitingCount == 1) "rider" else "riders"
            "${cluster.waitingCount} $word waiting $distText kilometers ahead near ${cluster.stopName}"
        }
        lastClusterSignature = signature
        lastSpokenMs = now
        if (!isMuted && isReady) {
            applyLocale(language)
            runCatching { tts?.speak(message, TextToSpeech.QUEUE_ADD, null, "cluster_$signature") }
        }
        return message
    }

    fun announceUrgent(text: String, language: String = "en") {
        if (isMuted || !isReady) return
        applyLocale(language)
        runCatching {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "urgent_${System.currentTimeMillis()}")
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isReady = false
    }

    companion object {
        private const val COOLDOWN_MS = 25_000L
    }
}
