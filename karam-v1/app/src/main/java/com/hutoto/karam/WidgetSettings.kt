package com.hutoto.karam
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hutoto.karam.data.local.KaramDatabase
internal fun widgetConfig(context: Context, id: Int): android.content.SharedPreferences {
    val p = context.getSharedPreferences("widget_$id", Context.MODE_PRIVATE)
    if (!p.contains("alpha")) {
        val old = context.getSharedPreferences("widget_config", Context.MODE_PRIVATE)
        p.edit().putInt("alpha", old.getInt("alpha",230)).putBoolean("pinned",old.getBoolean("pinned",false)).putBoolean("hide_done",old.getBoolean("hide_done",false)).apply()
    }
    return p
}
@Composable internal fun WidgetSettings() {
    val context = LocalContext.current
    val manager = AppWidgetManager.getInstance(context)
    val providers = listOf(TasksWidget::class.java to "کارها", NotesWidget::class.java to "یادداشت‌ها", SingleNoteWidget::class.java to "یادداشت منتخب")
    val instances = providers.flatMap { (cls,label) -> manager.getAppWidgetIds(ComponentName(context,cls)).map { Triple(it,cls,label) } }
    var selected by remember { mutableStateOf(instances.firstOrNull()?.first ?: -1) }
    Text("ابتدا ویجت را به صفحه اصلی گوشی اضافه کنید؛ سپس تنظیمات هر ویجت را جداگانه تغییر دهید.")
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        instances.forEach { (id,_,label) -> FilterChip(selected == id, { selected = id }, { Text("$label $id") }) }
    }
    val instance = instances.firstOrNull { it.first == selected } ?: return
    key(selected) {
        val store = widgetConfig(context, selected)
        var alpha by remember { mutableFloatStateOf(store.getInt("alpha",230).toFloat()) }
        var font by remember { mutableFloatStateOf(store.getInt("font",13).toFloat()) }
        var pinned by remember { mutableStateOf(store.getBoolean("pinned",false)) }
        var hide by remember { mutableStateOf(store.getBoolean("hide_done",false)) }
        var noteId by remember { mutableLongStateOf(store.getLong("note_id",-1)) }
        val notes by KaramDatabase.get(context).noteDao().observeActive().collectAsState(initial=emptyList())
        if(instance.second == SingleNoteWidget::class.java) notes.forEach { n -> FilterChip(noteId == n.id, { noteId = n.id }, { Text(n.title ?: "یادداشت ${n.id}") }) }
        if(instance.second == NotesWidget::class.java) Row(verticalAlignment=Alignment.CenterVertically) { Switch(pinned,{pinned=it}); Text("فقط سنجاق‌شده‌ها") }
        if(instance.second == TasksWidget::class.java) Row(verticalAlignment=Alignment.CenterVertically) { Switch(hide,{hide=it}); Text("مخفی کردن انجام‌شده‌ها") }
        Text("اندازه متن"); Slider(font,{font=it},valueRange=11f..18f)
        Text("شفافیت"); Slider(alpha,{alpha=it},valueRange=80f..255f)
        Button(onClick={
            store.edit().putInt("alpha",alpha.toInt()).putInt("font",font.toInt()).putBoolean("pinned",pinned).putBoolean("hide_done",hide).putLong("note_id",noteId).apply()
            val provider = when(instance.second) { TasksWidget::class.java -> TasksWidget(); NotesWidget::class.java -> NotesWidget(); else -> SingleNoteWidget() }
            provider.onUpdate(context,manager,intArrayOf(selected))
        }) { Text("ذخیره تنظیمات ویجت") }
    }
}
