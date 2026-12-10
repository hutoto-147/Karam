package com.hutoto147.karam.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.karamDataStore by preferencesDataStore(name = "karam_settings")

data class AppSettings(
    val themeMode: String = "system",
    val palette: String = "indigo",
    val fontScale: Float = 1f,
    val density: String = "normal",
    val accentHex: String = "",
    val backgroundHex: String = "",
    val surfaceHex: String = "",
    val textHex: String = "",
    val q1Hex: String = "",
    val q2Hex: String = "",
    val q3Hex: String = "",
    val q4Hex: String = ""
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val theme = stringPreferencesKey("theme_mode")
        val palette = stringPreferencesKey("palette")
        val fontScale = floatPreferencesKey("font_scale")
        val density = stringPreferencesKey("density")
        val accent = stringPreferencesKey("accent_hex")
        val background = stringPreferencesKey("background_hex")
        val surface = stringPreferencesKey("surface_hex")
        val text = stringPreferencesKey("text_hex")
        val q1 = stringPreferencesKey("q1_hex")
        val q2 = stringPreferencesKey("q2_hex")
        val q3 = stringPreferencesKey("q3_hex")
        val q4 = stringPreferencesKey("q4_hex")
    }

    val settings: Flow<AppSettings> = context.karamDataStore.data.map { p ->
        AppSettings(
            themeMode = p[Keys.theme] ?: "system",
            palette = p[Keys.palette] ?: "indigo",
            fontScale = p[Keys.fontScale] ?: 1f,
            density = p[Keys.density] ?: "normal",
            accentHex = p[Keys.accent] ?: "",
            backgroundHex = p[Keys.background] ?: "",
            surfaceHex = p[Keys.surface] ?: "",
            textHex = p[Keys.text] ?: "",
            q1Hex = p[Keys.q1] ?: "",
            q2Hex = p[Keys.q2] ?: "",
            q3Hex = p[Keys.q3] ?: "",
            q4Hex = p[Keys.q4] ?: ""
        )
    }

    suspend fun save(s: AppSettings) {
        context.karamDataStore.edit { p ->
            p[Keys.theme] = s.themeMode
            p[Keys.palette] = s.palette
            p[Keys.fontScale] = s.fontScale
            p[Keys.density] = s.density
            p[Keys.accent] = s.accentHex
            p[Keys.background] = s.backgroundHex
            p[Keys.surface] = s.surfaceHex
            p[Keys.text] = s.textHex
            p[Keys.q1] = s.q1Hex
            p[Keys.q2] = s.q2Hex
            p[Keys.q3] = s.q3Hex
            p[Keys.q4] = s.q4Hex
        }
    }
}
