package com.ninja.bypass.ui.theme

import android.app.Activity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import com.ninja.bypass.ThemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/** 主题切换动画时长（毫秒） */
private const val THEME_ANIM_MS = 420

/**
 * 忍者绕过 MIUIX 主题（KernelSU 同款经典白蓝配色）。
 *
 * KernelSU 的 Miuix 界面用的就是 MIUIX 默认色板：
 *  - 浅色：primary = #3482FF（经典 MIUI 蓝），背景纯白
 *  - 深色：primary = #277AF7
 *
 * 不启用 Monet 动态取色，否则壁纸颜色会把蓝色冲掉。
 *
 * 深浅色切换不再“瞬间硬切”：这里用一条 0..1 的动画进度，把浅色/深色两套色板
 * 的 53 个颜色字段逐个插值（lerp），所以整个界面是渐变过去的，跟 MIUI 设置里
 * 切深浅色的观感一致。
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

    // 状态栏 / 导航栏图标跟着深浅切换（KernelSU 同款写法）
    val context = LocalContext.current
    LaunchedEffect(darkTheme) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val light = remember { lightColorScheme() }
    val dark = remember { darkColorScheme() }

    // 0 = 浅色，1 = 深色；切换时用动画推过去
    val progress by animateFloatAsState(
        targetValue = if (darkTheme) 1f else 0f,
        animationSpec = tween(
            durationMillis = THEME_ANIM_MS,
            easing = FastOutSlowInEasing
        ),
        label = "themeBlend"
    )

    val colors = remember(progress, light, dark) { blend(light, dark, progress) }

    MiuixTheme(colors = colors, content = content)
}

/** 按 t (0..1) 在两套色板之间逐字段插值 */
private fun blend(light: Colors, dark: Colors, t: Float): Colors {
    if (t <= 0f) return light
    if (t >= 1f) return dark
    return light.copy(
        primary = lerp(light.primary, dark.primary, t),
        onPrimary = lerp(light.onPrimary, dark.onPrimary, t),
        primaryVariant = lerp(light.primaryVariant, dark.primaryVariant, t),
        onPrimaryVariant = lerp(light.onPrimaryVariant, dark.onPrimaryVariant, t),
        error = lerp(light.error, dark.error, t),
        onError = lerp(light.onError, dark.onError, t),
        errorContainer = lerp(light.errorContainer, dark.errorContainer, t),
        onErrorContainer = lerp(light.onErrorContainer, dark.onErrorContainer, t),
        disabledPrimary = lerp(light.disabledPrimary, dark.disabledPrimary, t),
        disabledOnPrimary = lerp(light.disabledOnPrimary, dark.disabledOnPrimary, t),
        disabledPrimaryButton = lerp(light.disabledPrimaryButton, dark.disabledPrimaryButton, t),
        disabledOnPrimaryButton = lerp(light.disabledOnPrimaryButton, dark.disabledOnPrimaryButton, t),
        disabledPrimarySlider = lerp(light.disabledPrimarySlider, dark.disabledPrimarySlider, t),
        primaryContainer = lerp(light.primaryContainer, dark.primaryContainer, t),
        onPrimaryContainer = lerp(light.onPrimaryContainer, dark.onPrimaryContainer, t),
        secondary = lerp(light.secondary, dark.secondary, t),
        onSecondary = lerp(light.onSecondary, dark.onSecondary, t),
        secondaryVariant = lerp(light.secondaryVariant, dark.secondaryVariant, t),
        onSecondaryVariant = lerp(light.onSecondaryVariant, dark.onSecondaryVariant, t),
        disabledSecondary = lerp(light.disabledSecondary, dark.disabledSecondary, t),
        disabledOnSecondary = lerp(light.disabledOnSecondary, dark.disabledOnSecondary, t),
        disabledSecondaryVariant = lerp(light.disabledSecondaryVariant, dark.disabledSecondaryVariant, t),
        disabledOnSecondaryVariant = lerp(light.disabledOnSecondaryVariant, dark.disabledOnSecondaryVariant, t),
        secondaryContainer = lerp(light.secondaryContainer, dark.secondaryContainer, t),
        onSecondaryContainer = lerp(light.onSecondaryContainer, dark.onSecondaryContainer, t),
        secondaryContainerVariant = lerp(light.secondaryContainerVariant, dark.secondaryContainerVariant, t),
        onSecondaryContainerVariant = lerp(light.onSecondaryContainerVariant, dark.onSecondaryContainerVariant, t),
        tertiaryContainer = lerp(light.tertiaryContainer, dark.tertiaryContainer, t),
        onTertiaryContainer = lerp(light.onTertiaryContainer, dark.onTertiaryContainer, t),
        tertiaryContainerVariant = lerp(light.tertiaryContainerVariant, dark.tertiaryContainerVariant, t),
        background = lerp(light.background, dark.background, t),
        onBackground = lerp(light.onBackground, dark.onBackground, t),
        onBackgroundVariant = lerp(light.onBackgroundVariant, dark.onBackgroundVariant, t),
        surface = lerp(light.surface, dark.surface, t),
        onSurface = lerp(light.onSurface, dark.onSurface, t),
        surfaceVariant = lerp(light.surfaceVariant, dark.surfaceVariant, t),
        onSurfaceSecondary = lerp(light.onSurfaceSecondary, dark.onSurfaceSecondary, t),
        onSurfaceVariantSummary = lerp(light.onSurfaceVariantSummary, dark.onSurfaceVariantSummary, t),
        onSurfaceVariantActions = lerp(light.onSurfaceVariantActions, dark.onSurfaceVariantActions, t),
        disabledOnSurface = lerp(light.disabledOnSurface, dark.disabledOnSurface, t),
        surfaceContainer = lerp(light.surfaceContainer, dark.surfaceContainer, t),
        onSurfaceContainer = lerp(light.onSurfaceContainer, dark.onSurfaceContainer, t),
        onSurfaceContainerVariant = lerp(light.onSurfaceContainerVariant, dark.onSurfaceContainerVariant, t),
        surfaceContainerHigh = lerp(light.surfaceContainerHigh, dark.surfaceContainerHigh, t),
        onSurfaceContainerHigh = lerp(light.onSurfaceContainerHigh, dark.onSurfaceContainerHigh, t),
        surfaceContainerHighest = lerp(light.surfaceContainerHighest, dark.surfaceContainerHighest, t),
        onSurfaceContainerHighest = lerp(light.onSurfaceContainerHighest, dark.onSurfaceContainerHighest, t),
        outline = lerp(light.outline, dark.outline, t),
        dividerLine = lerp(light.dividerLine, dark.dividerLine, t),
        windowDimming = lerp(light.windowDimming, dark.windowDimming, t),
        sliderKeyPoint = lerp(light.sliderKeyPoint, dark.sliderKeyPoint, t),
        sliderKeyPointForeground = lerp(light.sliderKeyPointForeground, dark.sliderKeyPointForeground, t),
        sliderBackground = lerp(light.sliderBackground, dark.sliderBackground, t)
    )
}
