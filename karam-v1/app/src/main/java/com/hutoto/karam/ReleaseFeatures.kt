package com.hutoto.karam

import android.icu.util.Calendar
import android.icu.util.ULocale
import androidx.room.withTransaction
import com.hutoto.karam.data.local.*

// Retain the original Persian day, even after a short month clamps it.
internal fun nextPersianDate(time: Long, recurrence: String, anchor: Long = time): Long {
    val locale = ULocale("fa_IR@calendar=persian")
    val original = Calendar.getInstance(locale).apply { timeInMillis = anchor }
    return Calendar.getInstance(locale).apply {
        timeInMillis = time
        when (recurrence) {
            "DAILY" -> add(Calendar.DATE, 1)
            "WEEKLY" -> add(Calendar.DATE, 7)
            "MONTHLY", "YEARLY" -> {
                set(Calendar.DAY_OF_MONTH, 1)
                add(if (recurrence == "MONTHLY") Calendar.MONTH else Calendar.YEAR, 1)
                set(Calendar.DAY_OF_MONTH, minOf(original.get(Calendar.DAY_OF_MONTH), getActualMaximum(Calendar.DAY_OF_MONTH)))
            }
        }
    }.timeInMillis
}

internal suspend fun createNextOccurrence(db: KaramDatabase, task: TaskEntity, now: Long): Long? {
    if (task.recurrence !in setOf("DAILY", "WEEKLY", "MONTHLY", "YEARLY")) return null
    if (db.taskDao().nextOccurrence(task.id) != null) return null
    val anchor = task.plannedAt ?: task.deadlineAt ?: now
    val original = task.recurrenceAnchor ?: anchor
    var next = nextPersianDate(anchor, task.recurrence, original)
    var attempts = 0
    while (next <= now && attempts++ < 10000) next = nextPersianDate(next, task.recurrence, original)
    if (next <= now) return null
    val delta = next - anchor
    val id = db.taskDao().upsert(task.copy(id = 0, recurrenceAnchor = original, previousOccurrenceId = task.id, status = "PLANNED", plannedAt = task.plannedAt?.plus(delta) ?: next, deadlineAt = task.deadlineAt?.plus(delta), expiresAt = task.expiresAt?.plus(delta), followUpAt = null, delegatedAt = null, delegatedTo = null, completedAt = null, deletedAt = null, createdAt = now, updatedAt = now, subtasks = task.subtasks.lines().joinToString("\n") { it.replaceFirst(Regex("^\\[x] "), "[ ] ") }))
    // Copy the latest configured reminder of each type, including a previously delivered reminder.
    db.reminderDao().getForTask(task.id).filter { it.status in setOf("PENDING", "SENT", "MISSED") }
        .groupBy { it.type }.values.mapNotNull { it.maxByOrNull { r -> r.id } }.forEach { r ->
            val at = r.remindAt + delta
            if (at > now) db.reminderDao().upsert(r.copy(id = 0, taskId = id, remindAt = at, status = "PENDING", sentAt = null, createdAt = now))
        }
    db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = "CREATED", newValue = "PLANNED"))
    return id
}

internal suspend fun scheduleOccurrence(context: android.content.Context, db: KaramDatabase, id: Long?) {
    if (id == null) return
    val task = db.taskDao().getById(id) ?: return
    db.reminderDao().getForTask(id).filter { it.status == "PENDING" }.forEach {
        com.hutoto.karam.notifications.ReminderScheduler.schedule(context, it.id, id, it.remindAt, task.title)
    }
}

internal suspend fun moveNote(db: KaramDatabase, note: NoteEntity, direction: Int) = db.withTransaction {
    val ordered = db.noteDao().getAll().filter { it.deletedAt == null && !it.isArchived && it.isPinned == note.isPinned }.sortedWith(compareByDescending<NoteEntity> { it.manualOrder }.thenByDescending { it.updatedAt }).toMutableList()
    val from = ordered.indexOfFirst { it.id == note.id }
    val to = from + direction
    if (from >= 0 && to in ordered.indices) {
        val item = ordered.removeAt(from); ordered.add(to, item)
        ordered.forEachIndexed { index, n -> db.noteDao().setOrder(n.id, (ordered.size - index).toLong()) }
    }
}

internal fun fixedIranHoliday(time: Long): String? {
    val c = Calendar.getInstance(ULocale("fa_IR@calendar=persian")).apply { timeInMillis = time }
    return when ((c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)) {
        101, 102, 103, 104 -> "نوروز"
        112 -> "روز جمهوری اسلامی"
        113 -> "روز طبیعت"
        314 -> "رحلت امام خمینی"
        315 -> "قیام ۱۵ خرداد"
        1122 -> "پیروزی انقلاب اسلامی"
        1229 -> "ملی شدن صنعت نفت"
        else -> null
    }
}

// Civil Islamic calendar is an estimate, not a declaration of Iranian public holidays.
internal fun iranHoliday(time: Long): String? {
    fixedIranHoliday(time)?.let { return it }
    val c = Calendar.getInstance(ULocale("fa_IR@calendar=islamic-civil")).apply { timeInMillis = time }
    val name = when ((c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)) {
        109 -> "تاسوعا"; 110 -> "عاشورا"; 220 -> "اربعین"; 228 -> "رحلت پیامبر و شهادت امام حسن"; 230 -> "شهادت امام رضا"; 308 -> "شهادت امام حسن عسکری"; 317 -> "میلاد پیامبر و امام صادق"; 603 -> "شهادت حضرت فاطمه"; 713 -> "ولادت امام علی"; 727 -> "مبعث"; 815 -> "نیمه شعبان"; 921 -> "شهادت امام علی"; 1001, 1002 -> "عید فطر"; 1025 -> "شهادت امام صادق"; 1210 -> "عید قربان"; 1218 -> "عید غدیر"; else -> null
    }
    return name?.let { "$it (تخمینی)" }
}
