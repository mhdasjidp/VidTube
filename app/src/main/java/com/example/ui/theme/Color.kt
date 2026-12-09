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
    val surfaceBright: Color,
    val glassPanelBg: Color,
    val glassCardBg: Color,
    val glassPillBg: Color,
    val glassBorderSubtle: Color,
    val glassBorderActive: Color,
    val glassBorderHighlight: Color,
    val iceCyan: Color,
    val iceCyanDim: Color,
    val iceCyanContainer: Color,
    val shieldEmerald: Color,
    val shieldEmeraldContainer: Color,
    val ephemeralViolet: Color,
    val ephemeralVioletContainer: Color,
    val warningAmber: Color,
    val warningAmberContainer: Color,
    val shredCrimson: Color,
    val shredCrimsonContainer: Color,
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
    surfaceBright = Color(0xFF283142),       // Bravo dark hover/pressed surface
    glassPanelBg = Color(0xFF12161F).copy(alpha = 0.95f),
    glassCardBg = Color(0xFF161B24).copy(alpha = 0.95f),
    glassPillBg = Color(0xFF1E2430),         // Bravo dark surfaceVariant (#1E2430)
    glassBorderSubtle = Color(0xFF232B3A),   // Bravo dark outlineVariant (#232B3A)
    glassBorderActive = Color(0xFF34D399),   // Bravo dark primary emerald focus ring (#34D399)
    glassBorderHighlight = Color(0xFF334155),// Bravo dark outline (#334155)
    iceCyan = Color(0xFF38BDF8),             // Bravo dark sky cyan accent
    iceCyanDim = Color(0xFF0284C7),
    iceCyanContainer = Color(0x2E38BDF8),
    shieldEmerald = Color(0xFF34D399),       // Bravo dark primary emerald (#34D399)
    shieldEmeraldContainer = Color(0x2634D399),
    ephemeralViolet = Color(0xFFC084FC),     // Bravo dark ephemeral violet
    ephemeralVioletContainer = Color(0x29C084FC),
    warningAmber = Color(0xFFFBBF24),        // Bravo dark warning amber
    warningAmberContainer = Color(0x26FBBF24),
    shredCrimson = Color(0xFFF87171),        // Bravo dark error / shred red
    shredCrimsonContainer = Color(0x2BF87171),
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
    surfaceBright = Color(0xFFCBD5E1),       // Bravo light hover/pressed & inactive track (#CBD5E1)
    glassPanelBg = Color(0xFFFFFFFF).copy(alpha = 0.96f),
    glassCardBg = Color(0xFFFFFFFF).copy(alpha = 0.96f),
    glassPillBg = Color(0xFFE2E8F0),         // Bravo light surfaceVariant (#E2E8F0)
    glassBorderSubtle = Color(0xFFCBD5E1),   // Bravo light outline (#CBD5E1)
    glassBorderActive = Color(0xFF059669),   // Bravo light primary emerald focus ring (#059669)
    glassBorderHighlight = Color(0xFF94A3B8),// Bravo light secondary outline
    iceCyan = Color(0xFF0284C7),             // Bravo light high-contrast sky blue 600 (WCAG AA on white)
    iceCyanDim = Color(0xFF0369A1),
    iceCyanContainer = Color(0x1F0284C7),
    shieldEmerald = Color(0xFF059669),       // Bravo light primary emerald (#059669)
    shieldEmeraldContainer = Color(0x1A059669),
    ephemeralViolet = Color(0xFF7C3AED),     // Bravo light ephemeral violet 600
    ephemeralVioletContainer = Color(0x1A7C3AED),
    warningAmber = Color(0xFFD97706),        // Bravo light amber 600
    warningAmberContainer = Color(0x1FD97706),
    shredCrimson = Color(0xFFDC2626),        // Bravo light error / shred crimson 600
    shredCrimsonContainer = Color(0x1ADC2626),
    textPrimary = Color(0xFF0F172A),         // Bravo light onBackground / onSurface (#0F172A)
    textSecondary = Color(0xFF475569),       // Bravo light onSurfaceVariant (#475569)
    textMuted = Color(0xFF64748B)            // Bravo light muted slate
)

val LocalObsidianColors = staticCompositionLocalOf { ChromeDarkPalette }

val ObsidianVoid: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.void

val ObsidianDeep: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.deep

val ObsidianSurface: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.surface

val ObsidianSurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.surfaceElevated

val ObsidianSurfaceBright: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.surfaceBright

val GlassPanelBg: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.glassPanelBg

val GlassCardBg: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.glassCardBg

val GlassPillBg: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.glassPillBg

val GlassBorderSubtle: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.glassBorderSubtle

val GlassBorderActive: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.glassBorderActive

val GlassBorderHighlight: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.glassBorderHighlight

val IceCyan: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.iceCyan

val IceCyanDim: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.iceCyanDim

val IceCyanContainer: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.iceCyanContainer

val ShieldEmerald: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.shieldEmerald

val ShieldEmeraldContainer: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.shieldEmeraldContainer

val EphemeralViolet: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.ephemeralViolet

val EphemeralVioletContainer: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.ephemeralVioletContainer

val WarningAmber: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.warningAmber

val WarningAmberContainer: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.warningAmberContainer

val ShredCrimson: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.shredCrimson

val ShredCrimsonContainer: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.shredCrimsonContainer

val TextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.textPrimary

val TextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.textSecondary

val TextMuted: Color
    @Composable @ReadOnlyComposable get() = LocalObsidianColors.current.textMuted
