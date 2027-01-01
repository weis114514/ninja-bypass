package com.ninja.bypass.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.ninja.bypass.ThemeMode
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/**
 * 忍者绕过 MIUIX 主题（KernelSU 同款经典白蓝配色）。
 *
 * KernelSU 的 Miuix 界面用的就是 MIUIX 默认色板：
 *  - 浅色：primary = #3482FF（经典 MIUI 蓝），背景纯白
 *  - 深色：primary = #277AF7
 *
 * 这里刻意不启用 Monet 动态取色（ColorSchemeMode.MonetSystem），否则壁纸颜色会覆盖掉蓝色。
 *
 * @param themeMode 跟随系统 / 浅色 / 深色（右上角按钮切换）
 */
@Composable
fun NinjaBypassTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val controller = remember(darkTheme) {
        ThemeController(
            colorSchemeMode = ColorSchemeMode.System,
            lightColors = lightColorScheme(),
            darkColors = darkColorScheme(),
            isDark = darkTheme
        )
    }

    MiuixTheme(controller = controller, content = content)
}
