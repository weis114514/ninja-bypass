package com.ninja.bypass.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.isSystemInDarkTheme
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/**
 * 忍者绕过 MIUIX 主题。
 *
 * 用 MIUIX 官方提供的 [MiuixTheme] + [ThemeController]。
 * Android 12+ 走 [ColorSchemeMode.MonetSystem] 跟随壁纸取色（Monet），低版本自动回落 MIUIX 默认色板。
 */
@Composable
fun NinjaBypassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val controller = remember(darkTheme, dynamicColor) {
        if (dynamicColor) {
            ThemeController(
                colorSchemeMode = ColorSchemeMode.MonetSystem,
                lightColors = lightColorScheme(),
                darkColors = darkColorScheme(),
                isDark = darkTheme
            )
        } else {
            ThemeController(
                colorSchemeMode = ColorSchemeMode.System,
                lightColors = lightColorScheme(),
                darkColors = darkColorScheme(),
                isDark = darkTheme
            )
        }
    }

    MiuixTheme(controller = controller, content = content)
}
