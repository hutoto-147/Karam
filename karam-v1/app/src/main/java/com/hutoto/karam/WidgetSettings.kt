package com.hutoto.karam

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun WidgetSettings() {
    val context = LocalContext.current
    val store = remember { context.getSharedPreferences("widget_config", Context.MODE_PRIVATE) }
    var alpha by remember { mutableFloatStateOf(store.getInt("alpha", 230).toFloat()) }
    var pinned by remember { mutableStateOf(store.getBoolean("pinned", false)) }
    var hide by remember { mutableStateOf(store.getBoolean("hide_done", false)) }
    Text("برای افزودن ویجت، صفحه اصلی گوشی را نگه دارید و از بخش ویجت‌ها، کارام را انتخاب کنید.")
    Row(verticalAlignment = Alignment.CenterVertically) { Switch(pinned, { pinned = it }); Text("فقط یادداشت‌های سنجاق‌شده") }
    Row(verticalAlignment = Alignment.CenterVertically) { Switch(hide, { hide = it }); Text("مخفی کردن کارهای انجام‌شده") }
    Text("شفافیت پس‌زمینه")
    Slider(alpha, { alpha = it }, valueRange = 80f..255f)
    Button(onClick = {
        store.edit().putInt("alpha", alpha.toInt()).putBoolean("pinned", pinned).putBoolean("hide_done", hide).apply()
        val manager = AppWidgetManager.getInstance(context)
        TasksWidget().onUpdate(context, manager, manager.getAppWidgetIds(ComponentName(context, TasksWidget::class.java)))
        NotesWidget().onUpdate(context, manager, manager.getAppWidgetIds(ComponentName(context, NotesWidget::class.java)))
    }) { Text("اعمال تنظیمات ویجت‌ها") }
}
