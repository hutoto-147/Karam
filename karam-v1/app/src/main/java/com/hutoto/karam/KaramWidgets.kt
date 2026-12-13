package com.hutoto.karam

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.hutoto.karam.data.local.*
import com.hutoto.karam.notifications.ReminderScheduler
import kotlinx.coroutines.*
import androidx.room.withTransaction

private const val ACTION_ROW = "com.hutoto.karam.WIDGET_ROW"
private const val EXTRA_KIND = "widget_kind"
private const val EXTRA_ID = "widget_item"
private const val EXTRA_TOGGLE = "widget_toggle"

class TasksWidget : KaramWidgetProvider(false)
class NotesWidget : KaramWidgetProvider(true)
class SingleNoteWidget : KaramWidgetProvider(true)
open class KaramWidgetProvider(private val notes: Boolean) : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id ->
            val kind = if (notes) "NOTES" else "TASKS"
            val views = RemoteViews(context.packageName, R.layout.karam_widget)
            val config = widgetConfig(context, id)
            val alpha = config.getInt("alpha", 230)
            views.setInt(R.id.widget_root, "setBackgroundColor", android.graphics.Color.argb(alpha, 35, 40, 48))
            views.setTextViewText(R.id.widget_title, if (this is SingleNoteWidget) "یادداشت منتخب" else if (notes) "یادداشت‌ها" else "کارها")
            fun open(add: Boolean) = PendingIntent.getActivity(context, id * 2 + if (add) 1 else 0, Intent(context, MainActivity::class.java).putExtra(EXTRA_KIND, kind).putExtra("widget_add", add).setData(Uri.parse("karam://widget/$id/$add")), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_title, open(false))
            views.setOnClickPendingIntent(R.id.widget_add, open(true))
            views.setRemoteAdapter(R.id.widget_list, Intent(context, KaramWidgetService::class.java).putExtra(EXTRA_KIND, kind).putExtra("instance", id).putExtra("single", this is SingleNoteWidget).setData(Uri.parse("karam://list/$id")))
            views.setEmptyView(R.id.widget_list, R.id.widget_empty)
            val template = Intent(context, javaClass).setAction(ACTION_ROW).setData(Uri.parse("karam://row/$id"))
            views.setPendingIntentTemplate(R.id.widget_list, PendingIntent.getBroadcast(context, id, template, PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)))
            manager.updateAppWidget(id, views)
            manager.notifyAppWidgetViewDataChanged(id, R.id.widget_list)
        }
    }
    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        appWidgetIds.forEach { context.getSharedPreferences("widget_$it", Context.MODE_PRIVATE).edit().clear().apply() }
        super.onDeleted(context,appWidgetIds)
    }
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != ACTION_ROW || appLockEnabled(context)) return
        val id = intent.getLongExtra(EXTRA_ID, -1)
        if (id <= 0) return
        val toggle = intent.getBooleanExtra(EXTRA_TOGGLE, false)
        if (!toggle) {
            val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra(EXTRA_KIND, if (notes) "NOTES" else "TASKS").putExtra(EXTRA_ID, id)
            runCatching { context.startActivity(open) }
            return
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = KaramDatabase.get(context)
                if (notes) {
                    val item = db.noteDao().getChecklistItem(id)?.takeIf { row -> db.noteDao().getById(row.noteId)?.let { it.deletedAt == null && !it.isArchived } == true }
                    item?.let { db.noteDao().upsertChecklist(it.copy(isChecked = !it.isChecked, updatedAt = System.currentTimeMillis())) }
                } else {
                    val task = db.taskDao().getById(id)
                    if (task != null && task.deletedAt == null && task.status !in setOf("DISCARDED", "EXPIRED")) {
                        val now = System.currentTimeMillis(); val done = task.status != "COMPLETED"
                        val nextId = db.withTransaction {
                            db.taskDao().upsert(task.copy(status = if (done) "COMPLETED" else "PLANNED", completedAt = if (done) now else null, updatedAt = now))
                            db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = if (done) "COMPLETED" else "STATUS_CHANGED", oldValue = task.status, newValue = if (done) "COMPLETED" else "PLANNED"))
                            if (done) { val next = createNextOccurrence(db, task, now); db.reminderDao().dismissPendingForTask(id); next } else null
                        }
                        scheduleOccurrence(context, db, nextId)
                        if (done) db.reminderDao().getForTask(id).forEach { ReminderScheduler.cancel(context, it.id) }
                    }
                }
            } finally { refreshKaramWidgets(context); pending.finish() }
        }
    }
}

internal fun refreshKaramWidgets(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    listOf(TasksWidget::class.java, NotesWidget::class.java, SingleNoteWidget::class.java).forEach { cls ->
        val ids = manager.getAppWidgetIds(ComponentName(context, cls))
        if (ids.isNotEmpty()) manager.notifyAppWidgetViewDataChanged(ids, R.id.widget_list)
    }
}

class KaramWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory = Factory(applicationContext, intent.getStringExtra(EXTRA_KIND) == "NOTES", intent.getIntExtra("instance", -1), intent.getBooleanExtra("single", false))
    private data class Entry(val id: Long, val text: String, val checked: Boolean? = null, val noteId: Long = id, val color: Int = 0)
    private class Factory(val context: Context, val notes: Boolean, val id: Int, val single: Boolean) : RemoteViewsFactory {
        private var rows = emptyList<Entry>()
        override fun onCreate() {}
        override fun onDataSetChanged() { rows = runBlocking(Dispatchers.IO) {
            if (appLockEnabled(context)) return@runBlocking emptyList<Entry>()
            val db = KaramDatabase.get(context)
            val config = widgetConfig(context, id)
            if (notes) {
                val result = mutableListOf<Entry>()
                val checklist = db.noteDao().allChecklist().groupBy { it.noteId }
                for (note in db.noteDao().widgetNotes().filter { it.deletedAt == null && !it.isArchived && (single || !config.getBoolean("pinned", false) || it.isPinned) && (!single || it.id == config.getLong("note_id", -1)) }.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.manualOrder }.thenByDescending { it.updatedAt })) {
                    val color = runCatching { android.graphics.Color.parseColor(note.colorHex) }.getOrDefault(0)
                    result.add(Entry(note.id, (if (note.isPinned) "📌 " else "") + (note.title ?: "یادداشت") + (note.content?.let { "\n" + it.take(180) } ?: ""), color = color))
                    if (note.type == "CHECKLIST") {
                        val items = checklist[note.id].orEmpty()
                        items.filter { !it.isChecked }.sortedBy { it.sortOrder }.forEach { result.add(Entry(it.id, it.text, it.isChecked, note.id, color)) }
                        val done = items.count { it.isChecked }
                        if(done > 0) result.add(Entry(note.id, "$done مورد انجام‌شده", noteId=note.id, color=color))
                    }
                }; result
            } else db.taskDao().widgetTasks().filter { it.deletedAt == null && it.status !in setOf("DISCARDED", "EXPIRED") && (!config.getBoolean("hide_done", false) || it.status != "COMPLETED") }.sortedWith(compareBy<TaskEntity> { it.status == "COMPLETED" }.thenBy { it.deadlineAt ?: Long.MAX_VALUE }).map { Entry(it.id, it.title, it.status == "COMPLETED") }
        } }
        override fun getCount() = rows.size
        override fun getViewAt(position: Int): RemoteViews? {
            val item = rows.getOrNull(position) ?: return null
            return RemoteViews(context.packageName, R.layout.karam_widget_row).apply {
                setTextViewText(R.id.widget_text, if (!notes) item.text.replace("\n", " ").take(42) else item.text)
                setTextViewTextSize(R.id.widget_text, android.util.TypedValue.COMPLEX_UNIT_SP, widgetConfig(context, id).getInt("font", 13).toFloat())
                setTextViewText(R.id.widget_check, if (item.checked == true) "☑" else "☐")
                setViewVisibility(R.id.widget_check, if (item.checked == null) View.GONE else View.VISIBLE)
                val ink = if (notes && item.color != 0 && android.graphics.Color.luminance(item.color) > .179f) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                setTextColor(R.id.widget_text, ink); setTextColor(R.id.widget_check, ink)
                setInt(R.id.widget_row, "setBackgroundColor", if (notes && item.color != 0) item.color else 0x00000000)
                setOnClickFillInIntent(R.id.widget_text, Intent().putExtra(EXTRA_ID, item.noteId).putExtra(EXTRA_TOGGLE, false))
                setOnClickFillInIntent(R.id.widget_check, Intent().putExtra(EXTRA_ID, item.id).putExtra(EXTRA_TOGGLE, true))
            }
        }
        override fun getLoadingView(): RemoteViews? = null
        override fun getViewTypeCount() = 1
        override fun getItemId(position: Int) = position.toLong()
        override fun hasStableIds() = false
        override fun onDestroy() { rows = emptyList() }
    }
}
