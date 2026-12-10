package com.example.util

import android.content.Context

class ThemePreferenceManager(context: Context) {
    private val prefs = context.getSharedPreferences("gate_theme_prefs", Context.MODE_PRIVATE)

    fun isOledDarkEnabled(): Boolean = prefs.getBoolean(KEY_OLED_DARK, true)

    fun setOledDarkEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_OLED_DARK, enabled).apply()
    }

    private companion object {
        const val KEY_OLED_DARK = "is_oled_dark_default"
    }
}
