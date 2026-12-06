package com.os2027.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Identité visuelle : verre dépoli sur ciel pastel. Cartes translucides, boutons noirs en pilule,
 * grande typographie sans-serif, un dégradé irisé réservé à la carte principale.
 */
enum class AccentChoice(val label: String, val light: Color, val dark: Color) {
    Encre("Encre", Color(0xFF101418), Color(0xFFF2F6FA)),
    Lagon("Lagon", Color(0xFF0E7C8B), Color(0xFF4FC3D1)),
    Indigo("Indigo", Color(0xFF4A55C8), Color(0xFF9AA3FF)),
    Laterite("Latérite", Color(0xFFB84A32), Color(0xFFFF8F73)),
    Prune("Prune", Color(0xFF8A3B7A), Color(0xFFE59BD6)),
    Aloes("Aloès", Color(0xFF2E7D5B), Color(0xFF6FD3A3))
}

@Immutable
class OsPalette(
    val dark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val solid: Color,        // fond opaque (feuilles, boîtes de dialogue)
    val surface: Color,      // verre : blanc translucide
    val surfaceHigh: Color,  // voile discret (pistes de progression, pastilles)
    val outline: Color,      // liseré de verre
    val line: Color,         // traits fins et bordures de champs
    val ink: Color,
    val inkSoft: Color,
    val accent: Color,
    val onAccent: Color,
    val good: Color,
    val warn: Color,
    val bad: Color,
    val purple: Color,
    val teal: Color
) {
    val bg: Color get() = bgMid
}

val LocalOs = staticCompositionLocalOf<OsPalette> { error("OsTheme manquant") }
val LocalDateFmt = compositionLocalOf { "dd/MM/yyyy" }
val LocalCurrency = compositionLocalOf { "MGA" }
val LocalHide = compositionLocalOf { false }

object Os {
    val c: OsPalette
        @Composable @ReadOnlyComposable get() = LocalOs.current
}

private val AppTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 52.sp, lineHeight = 56.sp, letterSpacing = (-1.5).sp),
    displayMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 42.sp, lineHeight = 46.sp, letterSpacing = (-1).sp),
    displaySmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 33.sp, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun OsTheme(dark: Boolean, accent: AccentChoice, content: @Composable () -> Unit) {
    val a = if (dark) accent.dark else accent.light
    val p = if (dark) {
        OsPalette(
            dark = true, bgTop = Color(0xFF0D0E11), bgMid = Color(0xFF0D0E11), bgBottom = Color(0xFF0D0E11),
            solid = Color(0xFF181A1F), surface = Color(0xFF181A1F), surfaceHigh = Color(0xFF23262D),
            outline = Color(0xFF282B33), line = Color(0xFF353944),
            ink = Color(0xFFF3F4F6), inkSoft = Color(0xFF9298A4),
            accent = a, onAccent = Color(0xFF0B121A),
            good = Color(0xFF32D583), warn = Color(0xFFF0B84A), bad = Color(0xFFFF6B5E),
            purple = Color(0xFF8D93FF), teal = Color(0xFF3DDCB4)
        )
    } else {
        OsPalette(
            dark = false, bgTop = Color(0xFFF1F2F4), bgMid = Color(0xFFF1F2F4), bgBottom = Color(0xFFF1F2F4),
            solid = Color(0xFFFFFFFF), surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFF0F1F5),
            outline = Color(0xFFE8E9EE), line = Color(0xFFD9DBE2),
            ink = Color(0xFF101217), inkSoft = Color(0xFF7B808C),
            accent = a, onAccent = Color(0xFFFFFFFF),
            good = Color(0xFF12B76A), warn = Color(0xFFD9910A), bad = Color(0xFFF04438),
            purple = Color(0xFF6C74E8), teal = Color(0xFF1DC8A0)
        )
    }
    val container = if (dark) Color(0xFF1E2D40) else Color(0xFFE9EEF3)
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            primaryContainer = container, onPrimaryContainer = p.ink,
            secondary = p.accent, onSecondary = p.onAccent,
            secondaryContainer = container, onSecondaryContainer = p.ink,
            background = p.bgMid, onBackground = p.ink,
            surface = p.solid, onSurface = p.ink,
            surfaceVariant = container, onSurfaceVariant = p.inkSoft,
            outline = p.line, outlineVariant = p.line,
            error = p.bad, surfaceTint = p.accent
        )
    } else {
        lightColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            primaryContainer = container, onPrimaryContainer = p.ink,
            secondary = p.accent, onSecondary = p.onAccent,
            secondaryContainer = container, onSecondaryContainer = p.ink,
            background = p.bgMid, onBackground = p.ink,
            surface = p.solid, onSurface = p.ink,
            surfaceVariant = container, onSurfaceVariant = p.inkSoft,
            outline = p.line, outlineVariant = p.line,
            error = p.bad, surfaceTint = p.accent
        )
    }
    CompositionLocalProvider(LocalOs provides p) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, shapes = AppShapes, content = content)
    }
}
