package com.example.core.data.repository

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(private val securePrefs: SharedPreferences) {

    // 1. General theme option: "BLUE", "DARK_BLUE", "NIGHT_BLUE"
    private val _theme = MutableStateFlow(securePrefs.getString("app_theme", "DARK_BLUE") ?: "DARK_BLUE")
    val theme: StateFlow<String> = _theme.asStateFlow()

    // 2. Player OSD disappear delay: 3, 6, 9 seconds
    private val _osdDelaySeconds = MutableStateFlow(securePrefs.getInt("osd_delay_seconds", 6))
    val osdDelaySeconds: StateFlow<Int> = _osdDelaySeconds.asStateFlow()

    // 3. Hardware decoding toggle
    private val _hardwareDecodingEnabled = MutableStateFlow(securePrefs.getBoolean("hardware_decoding_enabled", true))
    val hardwareDecodingEnabled: StateFlow<Boolean> = _hardwareDecodingEnabled.asStateFlow()

    // 4. Buffer preset size: "LOW_LATENCY", "BALANCED", "HIGH_BUFFER"
    private val _bufferPreset = MutableStateFlow(securePrefs.getString("buffer_preset", "BALANCED") ?: "BALANCED")
    val bufferPreset: StateFlow<String> = _bufferPreset.asStateFlow()

    // 5. Auto update playlist via WorkManager
    private val _autoUpdatePlaylist = MutableStateFlow(securePrefs.getBoolean("auto_update_playlist", false))
    val autoUpdatePlaylist: StateFlow<Boolean> = _autoUpdatePlaylist.asStateFlow()

    fun setTheme(value: String) {
        securePrefs.edit().putString("app_theme", value).apply()
        _theme.value = value
    }

    fun setOsdDelaySeconds(value: Int) {
        securePrefs.edit().putInt("osd_delay_seconds", value).apply()
        _osdDelaySeconds.value = value
    }

    fun setHardwareDecodingEnabled(value: Boolean) {
        securePrefs.edit().putBoolean("hardware_decoding_enabled", value).apply()
        _hardwareDecodingEnabled.value = value
    }

    fun setBufferPreset(value: String) {
        securePrefs.edit().putString("buffer_preset", value).apply()
        _bufferPreset.value = value
    }

    fun setAutoUpdatePlaylist(value: Boolean) {
        securePrefs.edit().putBoolean("auto_update_playlist", value).apply()
        _autoUpdatePlaylist.value = value
    }
}
