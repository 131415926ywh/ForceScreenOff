package com.forcescreenoff.app

import android.content.Context
import java.util.Locale

class AppPrefs(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var idleTimeoutMinutes: Int
        get() = prefs.getInt(KEY_IDLE_MINUTES, DEFAULT_IDLE_MINUTES).coerceIn(1, 999)
        set(value) = prefs.edit().putInt(KEY_IDLE_MINUTES, value.coerceIn(1, 999)).apply()

    var quietPeriodEnabled: Boolean
        get() = prefs.getBoolean(KEY_QUIET_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_QUIET_ENABLED, value).apply()

    var quietStartMinutes: Int
        get() = prefs.getInt(KEY_QUIET_START, DEFAULT_QUIET_START).coerceIn(0, 1438)
        set(value) = prefs.edit().putInt(KEY_QUIET_START, value.coerceIn(0, 1438)).apply()

    var quietEndMinutes: Int
        get() = prefs.getInt(KEY_QUIET_END, DEFAULT_QUIET_END).coerceIn(1, 1439)
        set(value) = prefs.edit().putInt(KEY_QUIET_END, value.coerceIn(1, 1439)).apply()

    fun formatMinutes(totalMinutes: Int): String {
        val h = (totalMinutes / 60).coerceIn(0, 23)
        val m = (totalMinutes % 60).coerceIn(0, 59)
        return String.format(Locale.getDefault(), "%02d:%02d", h, m)
    }

    companion object {
        private const val PREFS_NAME = "force_screen_off_prefs"
        private const val KEY_IDLE_MINUTES = "idle_timeout_minutes"
        private const val KEY_QUIET_ENABLED = "quiet_period_enabled"
        private const val KEY_QUIET_START = "quiet_start_minutes"
        private const val KEY_QUIET_END = "quiet_end_minutes"

        const val DEFAULT_IDLE_MINUTES = 5
        const val DEFAULT_QUIET_START = 7 * 60     // 07:00
        const val DEFAULT_QUIET_END = 21 * 60      // 21:00
    }
}
