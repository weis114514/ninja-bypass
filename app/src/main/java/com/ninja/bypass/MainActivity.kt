package com.ninja.bypass

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ninja.bypass.ui.theme.NinjaBypassTheme

class MainActivity : ComponentActivity() {

    private var splashStartedAt = 0L
    private val splashAnimationDurationMs = 300L

    override fun onCreate(savedInstanceState: Bundle?) {
        // KernelSU 同款开屏：androidx.core:core-splashscreen
        val splashScreen = installSplashScreen()
        splashStartedAt = SystemClock.uptimeMillis()
        var contentReady = false

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        splashScreen.setKeepOnScreenCondition {
            !contentReady || SystemClock.uptimeMillis() - splashStartedAt < splashAnimationDurationMs
        }

        val themePrefs = ThemePrefs(this)

        setContent {
            var themeMode by remember { mutableStateOf(themePrefs.mode) }
            contentReady = true

            NinjaBypassTheme(themeMode = themeMode) {
                NinjaBypassScreen(
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        themePrefs.mode = mode
                    }
                )
            }
        }
    }
}
