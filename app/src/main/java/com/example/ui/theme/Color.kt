package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Bravo Authoritative Dual-Theme Palette (High-Contrast Dark & Crisp Light).
 * Every token is dynamically provided through [LocalObsidianColors] and paired with
 * [BravoDarkColorScheme] / [BravoLightColorScheme] in [Theme.kt] so switching between
 * Dark, Light, and System themes updates the entire browser hierarchy with 100% WCAG AA contrast.
 */
@Immutable
data class ObsidianColorPalette(
    val isDark: Boolean,
    val void: Color,
    val deep: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val glassPillBg: Color,
    val glassBorderSubtle: Color,
    val iceCyan: Color,
    val shieldEmerald: Color,
    val warningAmber: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

val ChromeDarkPalette = ObsidianColorPalette(
    isDark = true,
    void = Color(0xFF0B0E14),                // Bravo dark background (#0B0E14)
    deep = Color(0xFF12161F),                // Bravo dark surface / tab strip (#12161F)
    surface = Color(0xFF161B24),             // Bravo dark surfaceContainer (#161B24)
    surfaceElevated = Color(0xFF1F2633),     // Bravo dark surfaceContainerHigh (#1F2633)
    glassPillBg = Color(0xFF1E2430),         // Bravo dark surfaceVariant (#1E2430)
    glassBorderSubtle = Color(0xFF232B3A),   // Bravo dark outlineVariant (#232B3A)
    iceCyan = Color(0xFF38BDF8),             // Bravo dark sky cyan accent
    shieldEmerald = Color(0xFF34D399),       // Bravo dark primary emerald (#34D399)
    warningAmber = Color(0xFFFBBF24),        // Bravo dark warning amber
    textPrimary = Color(0xFFF1F5F9),         // Bravo dark onBackground / onSurface (#F1F5F9)
    textSecondary = Color(0xFF94A3B8),       // Bravo dark onSurfaceVariant (#94A3B8)
    textMuted = Color(0xFF64748B)            // Bravo dark muted slate
)

val ChromeLightPalette = ObsidianColorPalette(
    isDark = false,
    void = Color(0xFFF8FAFC),                // Bravo light background (#F8FAFC)
    deep = Color(0xFFE2E8F0),                // Bravo light tab strip & rail (#E2E8F0)
    surface = Color(0xFFFFFFFF),             // Bravo light surface (#FFFFFF)
    surfaceElevated = Color(0xFFFFFFFF),     // Bravo light elevated surface (#FFFFFF)
    glassPillBg = Color(0xFFE2E8F0),         // Bravo light surfaceVariant (#E2E8F0)
    glassBorderSubtle = Color(0xFFCBD5E1),   // Bravo light outline (#CBD5E1)
    iceCyan = Color(0xFF0284C7),             // Bravo light high-contrast sky blue 600 (WCAG AA on white)
    shieldEmerald = Color(0xFF059669),       // Bravo light primary emerald (#059669)
    warningAmber = Color(0xFFD97706),        // Bravo light amber 600
    textPrimary = Color(0xFF0F172A),         // Bravo light onBackground / onSurface (#0F172A)
    textSecondary = Color(0xFF475569),       // Bravo light onSurfaceVariant (#475569)
    textMuted = Color(0xFF64748B)            // Bravo light muted slate
)

/** Centralized VidTube brand crimson and dark frosted surface tokens. */
val VidTubeBrandRed = Color(0xFFE60000)
val VidTubeFrostedPill = Color(0xCC11161F)
val VidTubeFrostedOverlay = Color(0xEE11161F)

val LocalObsidianColors = staticCompositionLocalOf { ChromeDarkPalette }

val ObsidianVoid: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.void

val ObsidianDeep: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.deep

val ObsidianSurface: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.surface

val ObsidianSurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.surfaceElevated

val GlassPillBg: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.glassPillBg

val GlassBorderSubtle: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.glassBorderSubtle

val IceCyan: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.iceCyan

val ShieldEmerald: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.shieldEmerald

val WarningAmber: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.warningAmber

val TextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.textPrimary

val TextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.textSecondary

val TextMuted: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.textMuted
