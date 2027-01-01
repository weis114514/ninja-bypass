package com.ninja.bypass.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/**
 * 忍者绕过 MIUIX 主题（KernelSU 同款经典白蓝配色）。
 *
 * KernelSU 的 Miuix 界面用的就是 MIUIX 默认色板：
 *  - 浅色：primary = #3482FF（经典 MIUI 蓝），背景为纯白（surface = #FFFFFF）
 *  - 深色：primary = #277AF7
 *
 * 这里刻意**不**启用 Monet 动态取色（ColorSchemeMode.MonetSystem），否则壁纸颜色会
 * 把蓝色冲掉 —— KernelSU 的 Miuix 模式同样默认关掉 miuixMonet。
 */
@Composable
fun NinjaBypassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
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