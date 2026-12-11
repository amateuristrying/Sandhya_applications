package com.sandhya.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.sandhya.app.R

/** Paper-and-ink palette from the Sandhya brand (cream paper, walnut ink, sindoor accent). */
@Immutable
data class Palette(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val ink: Color,
    val inkSoft: Color,
    val muted: Color,
    val line: Color,
    val accent: Color,      // sindoor — festivals
    val gold: Color,        // Ekadashi / highlights
    val saffron: Color,     // vrats
    val leaf: Color,        // positive
    val onInk: Color,       // text on ink-filled buttons
)

val LightPalette = Palette(
    dark = false,
    bg = Color(0xFFF3ECDF), surface = Color(0xFFFAF5EC), surface2 = Color(0xFFEDE3D2),
    ink = Color(0xFF3B2418), inkSoft = Color(0xFF6B523F), muted = Color(0xFF9C8771), line = Color(0xFFDDCFBA),
    accent = Color(0xFFA2392A), gold = Color(0xFFAE8034), saffron = Color(0xFFC86B22), leaf = Color(0xFF5D7A3A),
    onInk = Color(0xFFF6EFE3),
)

val DarkPalette = Palette(
    dark = true,
    bg = Color(0xFF15100C), surface = Color(0xFF201812), surface2 = Color(0xFF2A2019),
    ink = Color(0xFFEFE3CF), inkSoft = Color(0xFFCDB9A0), muted = Color(0xFF8E7A65), line = Color(0xFF3A2E24),
    accent = Color(0xFFDD6E54), gold = Color(0xFFD9AF63), saffron = Color(0xFFE3914B), leaf = Color(0xFF9DBA72),
    onInk = Color(0xFF1A130E),
)

val LocalPalette = staticCompositionLocalOf { LightPalette }

val Serif = FontFamily(
    Font(R.font.cormorant_light, FontWeight.Light),
    Font(R.font.cormorant_regular, FontWeight.Normal),
    Font(R.font.cormorant_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.cormorant_medium, FontWeight.Medium),
    Font(R.font.cormorant_medium_italic, FontWeight.Medium, FontStyle.Italic),
    Font(R.font.cormorant_semibold, FontWeight.SemiBold),
    Font(R.font.cormorant_bold, FontWeight.Bold),
)

val Sans = FontFamily(
    Font(R.font.outfit_light, FontWeight.Light),
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
)

/**
 * Cormorant and Outfit cover Latin only. Devanagari, Gujarati, Bengali, Tamil, Telugu and Kannada text falls back
 * glyph by glyph to the phone's Noto fonts, so every script renders. Those scripts have no italic and are joined by
 * a headline or ligatures that letter-spacing would break, so neither is applied when the UI is in an Indic language.
 * Set from [SandhyaTheme]; the Activity is recreated on every language change.
 */
@Volatile var latinUi: Boolean = true

/** Line heights tuned for Latin are too tight for stacked Indic matras; give those scripts ~18% more room. */
private fun lh(lineHeight: TextUnit) = if (latinUi || lineHeight == TextUnit.Unspecified) lineHeight else lineHeight * 1.18f

fun serif(size: TextUnit, color: Color, weight: FontWeight = FontWeight.Medium, italic: Boolean = false, lineHeight: TextUnit = TextUnit.Unspecified) =
    TextStyle(fontFamily = Serif, fontSize = size, color = color, fontWeight = weight,
        fontStyle = if (italic && latinUi) FontStyle.Italic else FontStyle.Normal, lineHeight = lh(lineHeight))

fun sans(size: TextUnit, color: Color, weight: FontWeight = FontWeight.Normal, lineHeight: TextUnit = TextUnit.Unspecified, spacing: TextUnit = TextUnit.Unspecified) =
    TextStyle(fontFamily = Sans, fontSize = size, color = color, fontWeight = weight, lineHeight = lh(lineHeight),
        letterSpacing = if (latinUi) spacing else TextUnit.Unspecified)

val Caps = 1.4.sp

@Composable
fun SandhyaTheme(dark: Boolean, content: @Composable () -> Unit) {
    latinUi = LocalConfiguration.current.locales[0].language == "en"
    val target = if (dark) DarkPalette else LightPalette
    // Theme switch cross-fades every colour instead of snapping.
    @Composable fun a(c: Color) = animateColorAsState(c, tween(450), label = "palette").value
    val p = target.copy(
        bg = a(target.bg), surface = a(target.surface), surface2 = a(target.surface2), ink = a(target.ink),
        inkSoft = a(target.inkSoft), muted = a(target.muted), line = a(target.line), onInk = a(target.onInk),
    )
    val scheme = if (dark) darkColorScheme(primary = p.ink, onPrimary = p.onInk, background = p.bg, surface = p.surface, onSurface = p.ink)
    else lightColorScheme(primary = p.ink, onPrimary = p.onInk, background = p.bg, surface = p.surface, onSurface = p.ink)
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

val pal: Palette @Composable get() = LocalPalette.current
