package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

val BravoDarkColorScheme = darkColorScheme(
    primary = Color(0xFF34D399),
    onPrimary = Color(0xFF06281E),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = Color(0xFFC084FC),
    onTertiary = Color(0xFF2E1065),
    tertiaryContainer = Color(0xFF4C1D95),
    onTertiaryContainer = Color(0xFFF3E8FF),
    background = Color(0xFF0B0E14),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF12161F),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E2430),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF0B0E14),
    surfaceContainerLow = Color(0xFF12161F),
    surfaceContainer = Color(0xFF161B24),
    surfaceContainerHigh = Color(0xFF1F2633),
    surfaceContainerHighest = Color(0xFF283142),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF232B3A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val BravoLightColorScheme = lightColorScheme(
    primary = Color(0xFF059669),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFF0284C7),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3E8FF),
    onTertiaryContainer = Color(0xFF2E1065),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFE2E8F0),
    surfaceContainerHighest = Color(0xFFCBD5E1),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

val ObsidianShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

/**
 * Authoritative root theme for Bravo Browser.
 * Drives both [MaterialTheme] (`BravoDarkColorScheme` / `BravoLightColorScheme`) and
 * [LocalObsidianColors] (`ChromeDarkPalette` / `ChromeLightPalette`), while dynamically
 * synchronizing system status bar & navigation bar icon contrast.
 */
@Composable
fun BravoTheme(
    darkTheme: Boolean = true,
    isFullscreenVideo: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) ChromeDarkPalette else ChromeLightPalette
    val colorScheme = if (darkTheme) BravoDarkColorScheme else BravoLightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val barColor = if (isFullscreenVideo) {
                Color.Black.toArgb()
            } else {
                colorScheme.background.toArgb()
            }
            @Suppress("DEPRECATION")
            runCatching {
                window.statusBarColor = barColor
                window.navigationBarColor = barColor
            }
            val controller = WindowInsetsControllerCompat(window, view)
            val useLightBarIcons = if (isFullscreenVideo) false else !darkTheme
            controller.isAppearanceLightStatusBars = useLightBarIcons
            controller.isAppearanceLightNavigationBars = useLightBarIcons
        }
    }

    CompositionLocalProvider(LocalObsidianColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ObsidianTypography,
            shapes = ObsidianShapes,
            content = content
        )
    }
}

@Composable
fun ObsidianTheme(
    darkTheme: Boolean = true,
    isFullscreenVideo: Boolean = false,
    content: @Composable () -> Unit
) {
    BravoTheme(
        darkTheme = darkTheme,
        isFullscreenVideo = isFullscreenVideo,
        content = content
    )
}
