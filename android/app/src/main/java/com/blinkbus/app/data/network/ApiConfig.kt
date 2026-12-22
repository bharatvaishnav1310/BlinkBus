package com.blinkbus.app.data.network

import android.content.Context
import android.content.SharedPreferences
import com.blinkbus.app.BuildConfig

class ApiConfig(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var baseUrl: String
        get() = normalizeBaseUrl(prefs.getString(KEY_BASE_URL, BuildConfig.DEFAULT_BASE_URL) ?: BuildConfig.DEFAULT_BASE_URL)
        set(value) {
            prefs.edit().putString(KEY_BASE_URL, normalizeBaseUrl(value)).apply()
        }

    val wsUrl: String
        get() = deriveWsUrl(baseUrl)

    companion object {
        private const val PREFS_NAME = "blinkbus_prefs"
        private const val KEY_BASE_URL = "base_url"

        const val PRESET_USB_URL = "http://127.0.0.1:8000"
        const val PRESET_EMULATOR_URL = "http://10.0.2.2:8000"

        fun normalizeBaseUrl(raw: String): String {
            return raw.trim().trimEnd('/')
        }

        fun deriveWsUrl(httpBaseUrl: String): String {
            val clean = normalizeBaseUrl(httpBaseUrl)
            val wsBase = when {
                clean.startsWith("https://", ignoreCase = true) -> "wss://" + clean.substring(8)
                clean.startsWith("http://", ignoreCase = true) -> "ws://" + clean.substring(7)
                else -> "ws://$clean"
            }
            return "$wsBase/ws/live"
        }
    }
}
