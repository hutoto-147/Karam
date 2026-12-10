package com.hutoto.karam.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.karamDataStore by preferencesDataStore(name = "karam_preferences")

data class KaramPreferences(
    val themeMode: String = "SYSTEM",
    val fontFamily: String = "SANS",
    val fontScale: Float = 1f,
    val titleScale: Float = 1f,
    val noteScale: Float = 1f,
    val accent: String = "#486B91",
    val backgroundLight: String = "#F5F6F8",
    val cardLight: String = "#FFFFFF",
    val textLight: String = "#202B38",
    val backgroundDark: String = "#15181D",
    val cardDark: String = "#232830",
    val textDark: String = "#EDF0F5",
    val secondaryText: String = "#5C6878",
    val q1: String = "#C94B4B",
    val q2: String = "#D89038",
    val q3: String = "#C3A03D",
    val q4: String = "#89929C",
    val noteYellow: String = "#F7E6AF",
    val noteGreen: String = "#DCE9D9",
    val noteBlue: String = "#DBE7F6",
    val noteLilac: String = "#E8DDF3",
    val notePink: String = "#F5DDE3",
    val density: String = "NORMAL",
    val completedStyle: String = "BOTH",
    val defaultTimeline: String = "WEEK",
    val calendarType: String = "PERSIAN",
    val weekStartsSaturday: Boolean = true,
    val strategicSlots: Int = 1,
    val hiddenTodayGroups: String = "",
    val stagnationDays: Int = 14
)

class KaramPreferencesStore(context: Context) {
    private val store = context.applicationContext.karamDataStore
    private object K {
        val theme = stringPreferencesKey("theme_mode")
        val font = stringPreferencesKey("font_family")
        val fontScale = floatPreferencesKey("font_scale")
        val titleScale = floatPreferencesKey("title_scale")
        val noteScale = floatPreferencesKey("note_scale")
        val accent = stringPreferencesKey("accent")
        val bgLight = stringPreferencesKey("background_light")
        val cardLight = stringPreferencesKey("card_light")
        val textLight = stringPreferencesKey("text_light")
        val bgDark = stringPreferencesKey("background_dark")
        val cardDark = stringPreferencesKey("card_dark")
        val textDark = stringPreferencesKey("text_dark")
        val secondary = stringPreferencesKey("secondary_text")
        val q1 = stringPreferencesKey("q1")
        val q2 = stringPreferencesKey("q2")
        val q3 = stringPreferencesKey("q3")
        val q4 = stringPreferencesKey("q4")
        val noteYellow = stringPreferencesKey("note_yellow")
        val noteGreen = stringPreferencesKey("note_green")
        val noteBlue = stringPreferencesKey("note_blue")
        val noteLilac = stringPreferencesKey("note_lilac")
        val notePink = stringPreferencesKey("note_pink")
        val density = stringPreferencesKey("density")
        val completed = stringPreferencesKey("completed_style")
        val timeline = stringPreferencesKey("default_timeline")
        val calendar = stringPreferencesKey("calendar_type")
        val saturday = booleanPreferencesKey("week_saturday")
        val hiddenGroups = stringPreferencesKey("hidden_today_groups")
        val strategic = androidx.datastore.preferences.core.intPreferencesKey("strategic_slots")
        val stagnation = androidx.datastore.preferences.core.intPreferencesKey("stagnation_days")
    }

    val flow: Flow<KaramPreferences> = store.data.catch { e ->
        if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw e
    }.map { p ->
        KaramPreferences(
            themeMode = p[K.theme] ?: "SYSTEM",
            fontFamily = p[K.font] ?: "SANS",
            fontScale = (p[K.fontScale] ?: 1f).coerceIn(.85f, 1.6f),
            titleScale = (p[K.titleScale] ?: 1f).coerceIn(.85f, 1.6f),
            noteScale = (p[K.noteScale] ?: 1f).coerceIn(.85f, 1.6f),
            accent = p[K.accent] ?: "#486B91",
            backgroundLight = p[K.bgLight] ?: "#F5F6F8",
            cardLight = p[K.cardLight] ?: "#FFFFFF",
            textLight = p[K.textLight] ?: "#202B38",
            backgroundDark = p[K.bgDark] ?: "#15181D",
            cardDark = p[K.cardDark] ?: "#232830",
            textDark = p[K.textDark] ?: "#EDF0F5",
            secondaryText = p[K.secondary] ?: "#5C6878",
            q1 = p[K.q1] ?: "#C94B4B", q2 = p[K.q2] ?: "#D89038",
            q3 = p[K.q3] ?: "#C3A03D", q4 = p[K.q4] ?: "#89929C",
            noteYellow = p[K.noteYellow] ?: "#F7E6AF", noteGreen = p[K.noteGreen] ?: "#DCE9D9",
            noteBlue = p[K.noteBlue] ?: "#DBE7F6", noteLilac = p[K.noteLilac] ?: "#E8DDF3",
            notePink = p[K.notePink] ?: "#F5DDE3", density = p[K.density] ?: "NORMAL",
            completedStyle = p[K.completed] ?: "BOTH", defaultTimeline = p[K.timeline] ?: "WEEK",
            calendarType = p[K.calendar] ?: "PERSIAN", weekStartsSaturday = p[K.saturday] ?: true,
            strategicSlots = (p[K.strategic] ?: 1).coerceIn(0, 3), hiddenTodayGroups = p[K.hiddenGroups] ?: "",
            stagnationDays = (p[K.stagnation] ?: 14).coerceIn(0, 365)
        )
    }

    suspend fun save(v: KaramPreferences) {
        store.edit { p ->
            p[K.theme] = v.themeMode; p[K.font] = v.fontFamily
            p[K.fontScale] = v.fontScale.coerceIn(.85f, 1.6f)
            p[K.titleScale] = v.titleScale.coerceIn(.85f, 1.6f)
            p[K.noteScale] = v.noteScale.coerceIn(.85f, 1.6f)
            p[K.accent] = v.accent; p[K.bgLight] = v.backgroundLight; p[K.cardLight] = v.cardLight
            p[K.textLight] = v.textLight; p[K.bgDark] = v.backgroundDark; p[K.cardDark] = v.cardDark
            p[K.textDark] = v.textDark; p[K.secondary] = v.secondaryText
            p[K.q1] = v.q1; p[K.q2] = v.q2; p[K.q3] = v.q3; p[K.q4] = v.q4
            p[K.noteYellow] = v.noteYellow; p[K.noteGreen] = v.noteGreen; p[K.noteBlue] = v.noteBlue
            p[K.noteLilac] = v.noteLilac; p[K.notePink] = v.notePink
            p[K.density] = v.density; p[K.completed] = v.completedStyle; p[K.timeline] = v.defaultTimeline
            p[K.calendar] = v.calendarType; p[K.saturday] = v.weekStartsSaturday
            p[K.hiddenGroups] = v.hiddenTodayGroups; p[K.strategic] = v.strategicSlots.coerceIn(0, 3); p[K.stagnation] = v.stagnationDays.coerceIn(0, 365)
        }
    }

    suspend fun reset() = save(KaramPreferences())
}
