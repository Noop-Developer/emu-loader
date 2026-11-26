package com.example.aynthor

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import java.io.File

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("aynthor_settings", Context.MODE_PRIVATE)

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, THEME_MODE_SYSTEM) ?: THEME_MODE_SYSTEM
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var colorTheme: String
        get() = prefs.getString(KEY_COLOR_THEME, COLOR_THEME_DEFAULT) ?: COLOR_THEME_DEFAULT
        set(value) = prefs.edit().putString(KEY_COLOR_THEME, value).apply()

    var uiScale: Float
        get() = prefs.getFloat(KEY_UI_SCALE, 0.7f)
        set(value) = prefs.edit().putFloat(KEY_UI_SCALE, value).apply()

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATIONS, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATIONS, value).apply()

    var soundAlertsEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND_ALERTS, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND_ALERTS, value).apply()

    fun getFavorites(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }

    fun isFavorite(emulatorName: String): Boolean {
        return getFavorites().contains(emulatorName)
    }

    fun toggleFavorite(emulatorName: String): Boolean {
        val current = getFavorites().toMutableSet()
        val isFav = if (current.contains(emulatorName)) {
            current.remove(emulatorName)
            false
        } else {
            current.add(emulatorName)
            true
        }
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        return isFav
    }

    fun getCacheSize(context: Context): Long {
        var size = 0L
        val cacheDir = context.cacheDir
        if (cacheDir.exists()) {
            cacheDir.listFiles()?.forEach { file ->
                if (file.isFile) size += file.length()
            }
        }
        return size
    }

    fun clearCache(context: Context): Long {
        var cleared = 0L
        val cacheDir = context.cacheDir
        if (cacheDir.exists()) {
            cacheDir.listFiles()?.forEach { file ->
                if (file.isFile) {
                    cleared += file.length()
                    file.delete()
                }
            }
        }
        return cleared
    }

    fun applyThemeMode() {
        val mode = when (themeMode) {
            THEME_MODE_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            THEME_MODE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun getColorThemeResId(): Int {
        return when (colorTheme) {
            COLOR_THEME_CRIMSON -> R.style.Theme_AYNThorEmulatorSetup_Crimson
            COLOR_THEME_FOREST -> R.style.Theme_AYNThorEmulatorSetup_Forest
            COLOR_THEME_BLUE -> R.style.Theme_AYNThorEmulatorSetup_Blue
            COLOR_THEME_ORANGE -> R.style.Theme_AYNThorEmulatorSetup_Orange
            COLOR_THEME_PINK -> R.style.Theme_AYNThorEmulatorSetup_Pink
            COLOR_THEME_CYAN -> R.style.Theme_AYNThorEmulatorSetup_Cyan
            COLOR_THEME_AMBER -> R.style.Theme_AYNThorEmulatorSetup_Amber
            COLOR_THEME_VIOLET -> R.style.Theme_AYNThorEmulatorSetup_Violet
            COLOR_THEME_LIME -> R.style.Theme_AYNThorEmulatorSetup_Lime
            else -> R.style.Theme_AYNThorEmulatorSetup
        }
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_COLOR_THEME = "color_theme"
        private const val KEY_UI_SCALE = "ui_scale"
        private const val KEY_NOTIFICATIONS = "notifications_enabled"
        private const val KEY_SOUND_ALERTS = "sound_alerts_enabled"
        private const val KEY_FAVORITES = "favorite_emulators"

        const val THEME_MODE_SYSTEM = "system"
        const val THEME_MODE_LIGHT = "light"
        const val THEME_MODE_DARK = "dark"

        const val COLOR_THEME_DEFAULT = "default"
        const val COLOR_THEME_CRIMSON = "crimson"
        const val COLOR_THEME_FOREST = "forest"
        const val COLOR_THEME_BLUE = "blue"
        const val COLOR_THEME_ORANGE = "orange"
        const val COLOR_THEME_PINK = "pink"
        const val COLOR_THEME_CYAN = "cyan"
        const val COLOR_THEME_AMBER = "amber"
        const val COLOR_THEME_VIOLET = "violet"
        const val COLOR_THEME_LIME = "lime"
    }
}
