package com.hutoto.karam.data.local

import androidx.room.withTransaction
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.hutoto.karam.data.preferences.KaramPreferences
import com.hutoto.karam.data.preferences.KaramPreferencesStore
import kotlinx.coroutines.flow.first

class BackupManager(private val db: KaramDatabase, private val preferences: KaramPreferencesStore) {
    private val gson = Gson()

    suspend fun exportJson(): String {
        val settings = preferences.flow.first()
        val root = db.withTransaction { JsonObject().apply {
            addProperty("app", "Karam")
            addProperty("schemaVersion", 1)
            addProperty("exportedAt", System.currentTimeMillis())
            add("tasks", gson.toJsonTree(db.taskDao().getAll()))
            add("lists", gson.toJsonTree(db.taskListDao().getAll()))
            add("goals", gson.toJsonTree(db.goalDao().getAll()))
            add("projects", gson.toJsonTree(db.projectDao().getAll()))
            add("reminders", gson.toJsonTree(db.reminderDao().getAll()))
            add("weeklyFocus", gson.toJsonTree(db.weeklyFocusDao().getAll()))
            add("history", gson.toJsonTree(db.historyDao().getAll()))
            add("notes", gson.toJsonTree(db.noteDao().getAll()))
            val checklist = db.noteDao().getAll().flatMap { db.noteDao().getChecklist(it.id) }
            add("checklistItems", gson.toJsonTree(checklist))
            add("settings", gson.toJsonTree(settings))
        } }
        return gson.toJson(root)
    }

    suspend fun importJson(json: String) {
        val root = JsonParser.parseString(json).asJsonObject
        require(root.get("app")?.asString == "Karam") { "این فایل پشتیبان متعلق به کارام نیست." }
        require(root.get("schemaVersion")?.asInt == 1) { "نسخه فایل پشتیبان پشتیبانی نمی‌شود." }

        fun <T> parse(key: String, type: TypeToken<List<T>>): List<T> =
            run { require(root.has(key) && root.get(key).isJsonArray) { "بخش $key در فایل پشتیبان وجود ندارد." }; gson.fromJson(root.getAsJsonArray(key), type.type) }

        root.getAsJsonArray("tasks").forEach { item -> listOf("tagsCsv","subtasks").forEach { key -> if (!item.asJsonObject.has(key) || item.asJsonObject.get(key).isJsonNull) item.asJsonObject.addProperty(key, "") } }
        root.getAsJsonArray("tasks").forEach { item -> if (!item.asJsonObject.has("recurrence") || item.asJsonObject.get("recurrence").isJsonNull) item.asJsonObject.addProperty("recurrence", "NONE") }
        val tasks = parse("tasks", object : TypeToken<List<TaskEntity>>() {})
        val lists = parse("lists", object : TypeToken<List<TaskListEntity>>() {})
        val goals = parse("goals", object : TypeToken<List<GoalEntity>>() {})
        val projects = parse("projects", object : TypeToken<List<ProjectEntity>>() {})
        val reminders = parse("reminders", object : TypeToken<List<ReminderEntity>>() {})
        val weekly = parse("weeklyFocus", object : TypeToken<List<WeeklyFocusEntity>>() {})
        val history = parse("history", object : TypeToken<List<TaskHistoryEntity>>() {})
        val notes = parse("notes", object : TypeToken<List<NoteEntity>>() {})
        val checklist = parse("checklistItems", object : TypeToken<List<NoteChecklistItemEntity>>() {})
        require(root.has("settings") && root.get("settings").isJsonObject) { "تنظیمات پشتیبان نامعتبر است." }
        val settingsObject = root.getAsJsonObject("settings")
        val defaults = gson.toJsonTree(KaramPreferences()).asJsonObject
        defaults.entrySet().forEach { (key, value) -> if (!settingsObject.has(key)) settingsObject.add(key, value) }
        val settings = gson.fromJson(settingsObject, KaramPreferences::class.java)
        require(settings.themeMode in setOf("SYSTEM", "LIGHT", "DARK", "CUSTOM") && settings.fontScale in .85f..1.6f && settings.strategicSlots in 0..3) { "تنظیمات پشتیبان نامعتبر است." }
        val colors = listOf(settings.accent, settings.backgroundLight, settings.cardLight, settings.textLight, settings.backgroundDark, settings.cardDark, settings.textDark, settings.secondaryText, settings.q1, settings.q2, settings.q3, settings.q4, settings.noteYellow, settings.noteGreen, settings.noteBlue, settings.noteLilac, settings.notePink)
        require(colors.all { Regex("^#[0-9A-Fa-f]{6}$").matches(it) }) { "رنگ‌های پشتیبان نامعتبر است." }

        require(tasks.all { it.title.isNotBlank() }) { "یکی از عنوان‌های کار در فایل پشتیبان خالی است." }
        require(notes.all { !it.title.isNullOrBlank() || !it.content.isNullOrBlank() || it.type == "CHECKLIST" }) {
            "یادداشت نامعتبر در فایل پشتیبان وجود دارد."
        }
        listOf(lists.map { it.id }, goals.map { it.id }, projects.map { it.id }, reminders.map { it.id }, weekly.map { it.id }, history.map { it.id }, notes.map { it.id }, checklist.map { it.id }).forEach { ids ->
            require(ids.all { it > 0 } && ids.distinct().size == ids.size) { "شناسه تکراری یا نامعتبر در پشتیبان" }
        }
        val taskIds = tasks.map { it.id }.toSet()
        require(taskIds.size == tasks.size && taskIds.all { it > 0 }) { "شناسه کار تکراری یا نامعتبر است." }
        val listIds = lists.map { it.id }.toSet()
        val goalIds = goals.map { it.id }.toSet()
        val projectIds = projects.map { it.id }.toSet()
        require(tasks.all { (it.projectId == null || it.projectId in projectIds) && (it.listId == null || it.listId in listIds) }) { "پیوند پروژه یا لیست یک کار در فایل پشتیبان معتبر نیست." }
        require(projects.all { it.goalId == null || it.goalId in goalIds }) { "پروژه‌ای به هدف ناموجود متصل شده است." }
        require(notes.all { (it.linkedTaskId == null || it.linkedTaskId in taskIds) && (it.linkedProjectId == null || it.linkedProjectId in projectIds) }) { "پیوند یادداشت در فایل پشتیبان معتبر نیست." }
        require(reminders.all { it.taskId in taskIds }) { "یادآوری بدون کار مرتبط در فایل وجود دارد." }
        require(weekly.all { (it.goalId == null || it.goalId in goalIds) && (it.projectId == null || it.projectId in projectIds) && (it.taskId == null || it.taskId in taskIds) }) { "پیوند تعهد هفتگی در فایل پشتیبان معتبر نیست." }
        require(history.all { it.taskId in taskIds }) { "رویداد تاریخچه بدون کار مرتبط در فایل وجود دارد." }
        require(checklist.all { item -> notes.any { it.id == item.noteId } }) { "آیتم چک‌لیست بدون یادداشت مرتبط وجود دارد." }

        db.withTransaction {
            // Remove children before parents, then restore parents before children.
            db.reminderDao().clearAll()
            db.historyDao().clearAll()
            db.noteDao().clearAllChecklist()
            db.weeklyFocusDao().clearAll()
            db.noteDao().clearAll()
            db.taskDao().clearAll()
            db.projectDao().clearAll()
            db.goalDao().clearAll()
            db.taskListDao().clearAll()

            if (lists.isNotEmpty()) db.taskListDao().upsertAll(lists)
            if (goals.isNotEmpty()) db.goalDao().upsertAll(goals)
            if (projects.isNotEmpty()) db.projectDao().upsertAll(projects)
            if (tasks.isNotEmpty()) db.taskDao().upsertAll(tasks)
            if (notes.isNotEmpty()) db.noteDao().upsertAll(notes)
            if (checklist.isNotEmpty()) db.noteDao().upsertChecklistAll(checklist)
            if (reminders.isNotEmpty()) db.reminderDao().upsertAll(reminders)
            if (weekly.isNotEmpty()) db.weeklyFocusDao().upsertAll(weekly)
            if (history.isNotEmpty()) db.historyDao().insertAll(history)
        }
        preferences.save(settings)
    }
}

