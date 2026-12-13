package com.hutoto.karam
import java.util.Calendar
internal fun parseQuickDate(text: String, now: Long): Long? {
    val normalized = text.map { c -> when(c) { in '۰'..'۹' -> '0'+(c-'۰'); in '٠'..'٩' -> '0'+(c-'٠'); else -> c } }.joinToString("")
    val weekdays = listOf("شنبه" to Calendar.SATURDAY, "یکشنبه" to Calendar.SUNDAY, "دوشنبه" to Calendar.MONDAY, "سه‌شنبه" to Calendar.TUESDAY, "چهارشنبه" to Calendar.WEDNESDAY, "پنجشنبه" to Calendar.THURSDAY, "جمعه" to Calendar.FRIDAY)
    val weekday = weekdays.sortedByDescending { it.first.length }.firstOrNull { normalized.contains(it.first + " آینده") || normalized.contains(it.first + " بعد") }
    val offset = when { normalized.contains("پس‌فردا") || normalized.contains("پس فردا") -> 2; normalized.contains("فردا") -> 1; normalized.contains("امروز") -> 0; normalized.contains("هفته آینده") -> 7; weekday != null -> ((weekday.second - Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.DAY_OF_WEEK) + 6) % 7) + 1; else -> return null }
    val cal = Calendar.getInstance().apply { timeInMillis=now; add(Calendar.DATE,offset); set(Calendar.HOUR_OF_DAY,9); set(Calendar.MINUTE,0); set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0) }
    val match = Regex("ساعت\\s*(\\d{1,2})(?::(\\d{2}))?").find(normalized)
    if(match != null) {
        var hour=match.groupValues[1].toInt(); val minute=match.groupValues[2].toIntOrNull() ?: 0
        if(hour in 1..11 && (normalized.contains("عصر") || normalized.contains("شب") || normalized.contains("بعدازظهر"))) hour+=12
        if(hour == 12 && normalized.contains("بامداد")) hour=0
        if(hour !in 0..23 || minute !in 0..59) return null
        cal.set(Calendar.HOUR_OF_DAY,hour); cal.set(Calendar.MINUTE,minute)
    }
    return cal.timeInMillis
}
