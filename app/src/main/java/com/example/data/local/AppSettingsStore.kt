package com.example.data.local

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val id: String, val label: String) {
    SYSTEM("SYSTEM", "Sistem"),
    LIGHT("LIGHT", "Açık"),
    DARK("DARK", "Koyu");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val soundEffectsEnabled: Boolean = true,
    val slowSpeechEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val autoShowMemoryHints: Boolean = false
)

val LocalAppSettings = compositionLocalOf { AppSettings() }

class AppSettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadFromPrefs())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadFromPrefs(): AppSettings = AppSettings(
        themeMode = AppThemeMode.fromId(prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.id)),
        dynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, false),
        soundEffectsEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
        slowSpeechEnabled = prefs.getBoolean(KEY_SLOW_SPEECH, false),
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS_ENABLED, true),
        autoShowMemoryHints = prefs.getBoolean(KEY_AUTO_HINTS, false)
    )

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.id).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        _settings.value = _settings.value.copy(dynamicColor = enabled)
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(soundEffectsEnabled = enabled)
    }

    fun setSlowSpeechEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SLOW_SPEECH, enabled).apply()
        _settings.value = _settings.value.copy(slowSpeechEnabled = enabled)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(hapticsEnabled = enabled)
    }

    fun setAutoShowMemoryHints(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_HINTS, enabled).apply()
        _settings.value = _settings.value.copy(autoShowMemoryHints = enabled)
    }

    fun resetDefaults() {
        val defaults = AppSettings()
        prefs.edit()
            .putString(KEY_THEME_MODE, defaults.themeMode.id)
            .putBoolean(KEY_DYNAMIC_COLOR, defaults.dynamicColor)
            .putBoolean(KEY_SOUND_ENABLED, defaults.soundEffectsEnabled)
            .putBoolean(KEY_SLOW_SPEECH, defaults.slowSpeechEnabled)
            .putBoolean(KEY_HAPTICS_ENABLED, defaults.hapticsEnabled)
            .putBoolean(KEY_AUTO_HINTS, defaults.autoShowMemoryHints)
            .apply()
        _settings.value = defaults
    }

    companion object {
        private const val PREFS_NAME = "m3lingo_app_settings"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_SLOW_SPEECH = "slow_speech"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_AUTO_HINTS = "auto_hints"
    }
}
