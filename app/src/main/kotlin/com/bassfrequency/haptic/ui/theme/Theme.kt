package com.bassfrequency.haptic.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── Dark color scheme ──────────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary          = DeepPurple,
    onPrimary        = Color.White,
    primaryContainer = DeepPurpleDark,
    onPrimaryContainer = OnBackground,

    secondary        = CyanAccent,
    onSecondary      = BackgroundDark,
    secondaryContainer = CyanAccentDark,
    onSecondaryContainer = OnBackground,

    background       = BackgroundDark,
    onBackground     = OnBackground,

    surface          = SurfaceDark,
    onSurface        = OnSurface,
    surfaceVariant   = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,

    outline          = OutlineColor,
    error            = ErrorColor,
    onError          = Color.White,
)

// ── Light color scheme ─────────────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary          = DeepPurple,
    onPrimary        = Color.White,
    primaryContainer = DeepPurpleLight,
    onPrimaryContainer = OnBackgroundLight,

    secondary        = CyanAccentDark,
    onSecondary      = Color.White,
    secondaryContainer = CyanAccentLight,
    onSecondaryContainer = OnBackgroundLight,

    background       = BackgroundLight,
    onBackground     = OnBackgroundLight,

    surface          = SurfaceLight,
    onSurface        = OnBackgroundLight,
    surfaceVariant   = Color(0xFFEDE7F6),
    onSurfaceVariant = Color(0xFF49454F),

    outline          = Color(0xFF79747E),
    error            = ErrorColor,
    onError          = Color.White,
)

@Composable
fun BassFrequencyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        // Dynamic color (Material You) on Android 12+
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = BassFrequencyTypography,
        shapes      = BassFrequencyShapes,
        content     = content,
    )
}
