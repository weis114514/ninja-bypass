package com.ninja.bypass.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DarkScheme = darkColorScheme(
    primary = BrandPurple,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    background = NightDeep,
    onBackground = androidx.compose.ui.graphics.Color.White,
    surface = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f),
    onSurface = androidx.compose.ui.graphics.Color.White,
    surfaceVariant = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f),
    onSurfaceVariant = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.72f),
    error = ErrorRose,
    outline = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.20f)
)

private val LightScheme = lightColorScheme(
    primary = BrandPurple,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    background = LightBg,
    onBackground = LightText,
    surface = LightCard,
    onSurface = LightText,
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFEDE7FF),
    onSurfaceVariant = LightTextSoft,
    error = androidx.compose.ui.graphics.Color(0xFFB3261E),
    outline = androidx.compose.ui.graphics.Color(0x2020163D)
)

private val NinjaTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    ),
    titleMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun NinjaBypassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = NinjaTypography,
        content = content
    )
}
