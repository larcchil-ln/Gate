package com.example.util

import android.content.Context

enum class GateThemeMode(val label: String, val description: String) {
    LIGHT("Terang", "Tampilan putih bersih dengan aksen emerald"),
    DARK("Gelap", "Mode gelap OLED hemat baterai"),
    SYSTEM("Otomatis", "Mengikuti pengaturan tema sistem HP")
}

class ThemePreferenceManager(context: Context) {
    private val prefs = context.getSharedPreferences("gate_theme_prefs", Context.MODE_PRIVATE)

    fun getThemeMode(): GateThemeMode {
        val stored = prefs.getString(KEY_THEME_MODE, null)
        if (stored != null) {
            return GateThemeMode.entries.firstOrNull { it.name == stored } ?: GateThemeMode.LIGHT
        }
        val legacyDark = prefs.getBoolean(KEY_OLED_DARK, false)
        return if (legacyDark) GateThemeMode.DARK else GateThemeMode.LIGHT
    }

    fun setThemeMode(mode: GateThemeMode) {
        prefs.edit()
            .putString(KEY_THEME_MODE, mode.name)
            .putBoolean(KEY_OLED_DARK, mode == GateThemeMode.DARK)
            .apply()
    }

    fun isOledDarkEnabled(): Boolean = getThemeMode() == GateThemeMode.DARK

    fun setOledDarkEnabled(enabled: Boolean) {
        setThemeMode(if (enabled) GateThemeMode.DARK else GateThemeMode.LIGHT)
    }

    private companion object {
        const val KEY_OLED_DARK = "is_oled_dark_default"
        const val KEY_THEME_MODE = "gate_theme_mode"
    }
}
