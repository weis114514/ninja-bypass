package com.ninja.bypass

import android.content.Context

/** 主题模式：跟随系统 / 浅色 / 深色 */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** 主题偏好存储（SharedPreferences） */
class ThemePrefs(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("ninja_theme", Context.MODE_PRIVATE)

    var mode: ThemeMode
        get() = runCatching {
            ThemeMode.valueOf(prefs.getString(KEY, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
        set(value) { prefs.edit().putString(KEY, value.name).apply() }

    private companion object { const val KEY = "mode" }
}
