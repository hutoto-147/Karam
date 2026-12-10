package com.focustask.preview.ui.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.focustask.preview.data.preferences.Appearance
private val Light = lightColorScheme(primary=Color(0xFF486B91), onPrimary=Color.White, background=Color(0xFFF5F6F8), surface=Color.White, onBackground=Color(0xFF202B38), onSurface=Color(0xFF202B38), onSurfaceVariant=Color(0xFF5C6878), outline=Color(0xFF788595))
private val Dark = darkColorScheme(primary=Color(0xFFA8C7E8), onPrimary=Color(0xFF15181D), background=Color(0xFF15181D), surface=Color(0xFF232830), onBackground=Color(0xFFEDF0F5), onSurface=Color(0xFFEDF0F5), onSurfaceVariant=Color(0xFFB6C0CD), outline=Color(0xFF8794A5))
@Composable fun FocusTheme(appearance: Appearance, content: @Composable () -> Unit) {
    val dark = when(appearance.mode) { "LIGHT" -> false; "DARK" -> true; else -> isSystemInDarkTheme() }
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * appearance.scale)) {
        MaterialTheme(colorScheme=if(dark) Dark else Light, content=content)
    }
}
