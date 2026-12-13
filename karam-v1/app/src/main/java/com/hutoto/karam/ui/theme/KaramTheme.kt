package com.hutoto.karam.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.hutoto.karam.data.preferences.KaramPreferences

data class KaramSemanticColors(
    val q1: Color, val q2: Color, val q3: Color, val q4: Color,
    val noteYellow: Color, val noteGreen: Color, val noteBlue: Color,
    val noteLilac: Color, val notePink: Color
)

val LocalKaramColors = staticCompositionLocalOf {
    KaramSemanticColors(
        Color(0xFFC94B4B), Color(0xFFD89038), Color(0xFFC3A03D), Color(0xFF89929C),
        Color(0xFFF7E6AF), Color(0xFFDCE9D9), Color(0xFFDBE7F6), Color(0xFFE8DDF3), Color(0xFFF5DDE3)
    )
}

private fun color(hex: String, fallback: Color): Color = try {
    Color(AndroidColor.parseColor(if (hex.startsWith("#")) hex else "#$hex"))
} catch (_: Exception) { fallback }

@Composable
fun KaramTheme(prefs: KaramPreferences, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (prefs.themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        "CUSTOM" -> systemDark
        else -> systemDark
    }
    val accent = color(prefs.accent, Color(0xFF486B91))
    val bg = if (dark) color(prefs.backgroundDark, Color(0xFF15181D)) else color(prefs.backgroundLight, Color(0xFFF5F6F8))
    val surface = if (dark) color(prefs.cardDark, Color(0xFF232830)) else color(prefs.cardLight, Color.White)
    val onSurface = if (dark) color(prefs.textDark, Color(0xFFEDF0F5)) else color(prefs.textLight, Color(0xFF202B38))
    val secondary = if (dark) Color(0xFFB6C0CD) else color(prefs.secondaryText, Color(0xFF5C6878))
    val scheme = if (dark) darkColorScheme(
        primary = accent, onPrimary = if (accent.luminance() > .179f) Color.Black else Color.White, secondary = accent, secondaryContainer = accent.copy(alpha = 0.18f).compositeOver(surface), onSecondaryContainer = onSurface, primaryContainer = accent.copy(alpha = 0.18f).compositeOver(surface), onPrimaryContainer = onSurface, surfaceTint = accent,
        background = bg, onBackground = onSurface, surface = surface, onSurface = onSurface,
        surfaceVariant = surface, onSurfaceVariant = secondary, outline = secondary.copy(alpha = .55f),
        error = color(prefs.q1, Color(0xFFC94B4B))
    ) else lightColorScheme(
        primary = accent, onPrimary = if (accent.luminance() > .179f) Color.Black else Color.White, secondary = accent, secondaryContainer = accent.copy(alpha = 0.18f).compositeOver(surface), onSecondaryContainer = onSurface, primaryContainer = accent.copy(alpha = 0.18f).compositeOver(surface), onPrimaryContainer = onSurface, surfaceTint = accent,
        background = bg, onBackground = onSurface, surface = surface, onSurface = onSurface,
        surfaceVariant = surface, onSurfaceVariant = secondary, outline = secondary.copy(alpha = .55f),
        error = color(prefs.q1, Color(0xFFC94B4B))
    )
    val context = androidx.compose.ui.platform.LocalContext.current
    val font = androidx.compose.runtime.remember(context, prefs.fontFamily) { when (prefs.fontFamily) {
        "VAZIR", "VAZIR_BOLD" -> runCatching {
            FontFamily(android.graphics.Typeface.createFromAsset(context.assets, if (prefs.fontFamily == "VAZIR_BOLD") "fonts/Vazirmatn-Bold.ttf" else "fonts/Vazirmatn-Regular.ttf"))
        }.getOrDefault(FontFamily.SansSerif)
        "SERIF" -> FontFamily.Serif
        "MONO" -> FontFamily.Monospace
        "CONDENSED" -> FontFamily(android.graphics.Typeface.create("sans-serif-condensed", 0))
        "MEDIUM" -> FontFamily(android.graphics.Typeface.create("sans-serif-medium", 0))
        "LIGHT" -> FontFamily(android.graphics.Typeface.create("sans-serif-light", 0))
        else -> FontFamily.SansSerif
    } }
    val base = Typography()
    val scale = prefs.fontScale.coerceIn(.85f, 1.6f)
    val titleScale = prefs.titleScale.coerceIn(.85f, 1.6f)
    val typography = base.copy(
        displayMedium = base.displayMedium.copy(fontFamily = font, fontSize = base.displayMedium.fontSize * titleScale),
        displaySmall = base.displaySmall.copy(fontFamily = font, fontSize = base.displaySmall.fontSize * titleScale),
        headlineLarge = base.headlineLarge.copy(fontFamily = font, fontSize = base.headlineLarge.fontSize * titleScale),
        headlineSmall = base.headlineSmall.copy(fontFamily = font, fontSize = base.headlineSmall.fontSize * titleScale),
        titleSmall = base.titleSmall.copy(fontFamily = font, fontSize = base.titleSmall.fontSize * titleScale),
        labelSmall = base.labelSmall.copy(fontFamily = font, fontSize = base.labelSmall.fontSize * scale),
        displayLarge = base.displayLarge.copy(fontFamily = font, fontSize = base.displayLarge.fontSize * titleScale),
        headlineMedium = base.headlineMedium.copy(fontFamily = font, fontSize = base.headlineMedium.fontSize * titleScale),
        titleLarge = base.titleLarge.copy(fontFamily = font, fontSize = base.titleLarge.fontSize * titleScale),
        titleMedium = base.titleMedium.copy(fontFamily = font, fontSize = base.titleMedium.fontSize * titleScale),
        bodyLarge = base.bodyLarge.copy(fontFamily = font, fontSize = base.bodyLarge.fontSize * scale),
        bodyMedium = base.bodyMedium.copy(fontFamily = font, fontSize = base.bodyMedium.fontSize * scale),
        bodySmall = base.bodySmall.copy(fontFamily = font, fontSize = base.bodySmall.fontSize * scale),
        labelLarge = base.labelLarge.copy(fontFamily = font, fontSize = base.labelLarge.fontSize * scale),
        labelMedium = base.labelMedium.copy(fontFamily = font, fontSize = base.labelMedium.fontSize * scale)
    )
    val semantic = KaramSemanticColors(
        color(prefs.q1, Color(0xFFC94B4B)), color(prefs.q2, Color(0xFFD89038)),
        color(prefs.q3, Color(0xFFC3A03D)), color(prefs.q4, Color(0xFF89929C)),
        color(prefs.noteYellow, Color(0xFFF7E6AF)), color(prefs.noteGreen, Color(0xFFDCE9D9)),
        color(prefs.noteBlue, Color(0xFFDBE7F6)), color(prefs.noteLilac, Color(0xFFE8DDF3)),
        color(prefs.notePink, Color(0xFFF5DDE3))
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalKaramColors provides semantic) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}
