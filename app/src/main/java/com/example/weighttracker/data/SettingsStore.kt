package com.example.weighttracker.data

import android.content.Context
import android.content.SharedPreferences

data class Settings(
    val heightCm: Float? = null,      // 身高 cm，用于计算 BMI
    val targetWeight: Float? = null,  // 目标体重 kg
    val name: String = ""
)

class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load(): Settings = Settings(
        heightCm = if (prefs.contains("height")) prefs.getFloat("height", 0f) else null,
        targetWeight = if (prefs.contains("target")) prefs.getFloat("target", 0f) else null,
        name = prefs.getString("name", "") ?: ""
    )

    fun save(s: Settings) {
        prefs.edit().apply {
            if (s.heightCm != null) putFloat("height", s.heightCm) else remove("height")
            if (s.targetWeight != null) putFloat("target", s.targetWeight) else remove("target")
            putString("name", s.name)
        }.apply()
    }
}
