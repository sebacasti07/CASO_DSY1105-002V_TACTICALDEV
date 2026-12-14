package com.example.caso_dsy1105_002v_tacticaldev.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkGlassColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlue.copy(alpha = 0.2f),
    onPrimaryContainer = GlassTextPrimary,
    secondary = IceCyan,
    onSecondary = Color.White,
    secondaryContainer = IceCyan.copy(alpha = 0.2f),
    onSecondaryContainer = GlassTextPrimary,
    background = GlassDarkBaseStart,
    onBackground = GlassTextPrimary,
    surface = GlassDarkSurface,
    onSurface = GlassTextPrimary,
    surfaceVariant = GlassDarkSurface,
    onSurfaceVariant = GlassTextSecondary,
    outline = GlassBorder,
    error = RedSemantic,
    onError = Color.White
)

@Composable
fun TacticalDevTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = DarkGlassColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
