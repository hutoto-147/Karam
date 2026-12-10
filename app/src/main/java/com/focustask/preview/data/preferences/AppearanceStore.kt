package com.focustask.preview.data.preferences
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import androidx.datastore.preferences.core.emptyPreferences
import java.io.IOException
private val Context.appearanceStore by preferencesDataStore(name = "appearance")
data class Appearance(val mode: String = "SYSTEM", val scale: Float = 1f)
class AppearanceStore(context: Context) {
    private val store = context.applicationContext.appearanceStore
    private val modeKey = stringPreferencesKey("theme_mode")
    private val scaleKey = floatPreferencesKey("font_scale")
    val flow = store.data.catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }.map {
        Appearance(it[modeKey] ?: "SYSTEM", (it[scaleKey] ?: 1f).coerceIn(0.85f, 1.6f))
    }
    suspend fun save(value: Appearance) { store.edit { it[modeKey] = value.mode; it[scaleKey] = value.scale.coerceIn(0.85f, 1.6f) } }
}
