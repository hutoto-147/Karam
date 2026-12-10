package com.hutoto147.karam.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.hutoto147.karam.data.AppSettings

private fun colorFromHex(value: String, fallback: Color): Color {
    if (value.isBlank()) return fallback
    return try {
        Color(AndroidColor.parseColor(if (value.startsWith("#")) value else "#$value"))
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun KaramTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (settings.themeMode) {
        "light" -> false
        "dark" -> true
        else -> systemDark
    }

    val accentDefault = when (settings.palette) {
        "ocean" -> if (dark) Color(0xFF6BC6DB) else Color(0xFF167C9A)
        "forest" -> if (dark) Color(0xFF6EC8A4) else Color(0xFF2F8062)
        "warm" -> if (dark) Color(0xFFE7A17C) else Color(0xFFB86D48)
        else -> if (dark) Color(0xFFA6AEFF) else Color(0xFF5967D8)
    }

    val backgroundDefault = if (dark) Color(0xFF10131B) else Color(0xFFF7F8FC)
    val surfaceDefault = if (dark) Color(0xFF181D28) else Color.White
    val textDefault = if (dark) Color(0xFFF1F4FA) else Color(0xFF202638)
    val accent = colorFromHex(settings.accentHex, accentDefault)
    val background = colorFromHex(settings.backgroundHex, backgroundDefault)
    val surface = colorFromHex(settings.surfaceHex, surfaceDefault)
    val text = colorFromHex(settings.textHex, textDefault)

    val scheme = if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF10131B),
            secondary = accent,
            background = background,
            onBackground = text,
            surface = surface,
            onSurface = text,
            surfaceVariant = if (dark) Color(0xFF222A39) else Color(0xFFEEF1F7),
            outline = if (dark) Color(0xFF343D4D) else Color(0xFFDDE2EA)
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = accent,
            background = background,
            onBackground = text,
            surface = surface,
            onSurface = text,
            surfaceVariant = Color(0xFFEEF1F7),
            outline = Color(0xFFDDE2EA)
        )
    }

    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = density.fontScale * settings.fontScale
        )
    ) {
        MaterialTheme(
            colorScheme = scheme,
            content = content
        )
    }
}
