package com.nightmarehospital.game.core

import android.content.Context

class GameConfig(context: Context) {
    private val prefs = context.getSharedPreferences("nh_settings", Context.MODE_PRIVATE)

    var difficulty: Difficulty
        get() = Difficulty.entries.getOrNull(prefs.getInt("difficulty", Difficulty.NORMAL.ordinal))
            ?: Difficulty.NORMAL
        set(value) { prefs.edit().putInt("difficulty", value.ordinal).apply() }

    var graphicsQuality: GraphicsQuality
        get() = GraphicsQuality.entries.getOrNull(prefs.getInt("graphics", GraphicsQuality.HIGH.ordinal))
            ?: GraphicsQuality.HIGH
        set(value) { prefs.edit().putInt("graphics", value.ordinal).apply() }

    var masterVolume: Float
        get() = prefs.getFloat("volume", 0.85f).coerceIn(0f, 1f)
        set(value) { prefs.edit().putFloat("volume", value.coerceIn(0f, 1f)).apply() }

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) { prefs.edit().putBoolean("sound_enabled", value).apply() }

    var touchSensitivity: Float
        get() = prefs.getFloat("sensitivity", 1.0f).coerceIn(0.4f, 2.2f)
        set(value) { prefs.edit().putFloat("sensitivity", value.coerceIn(0.4f, 2.2f)).apply() }
}
