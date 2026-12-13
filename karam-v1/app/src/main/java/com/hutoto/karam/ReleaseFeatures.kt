package com.hutoto.karam

import android.icu.util.Calendar
import android.icu.util.ULocale
import androidx.room.withTransaction
import com.hutoto.karam.data.local.*

internal fun nextPersianDate(time: Long, recurrence: String): Long = Calendar.getInstance(ULocale("fa_IR@calendar=persian")).apply {
    timeInMillis = time
    when (recurrence) {
        "DAILY" -> add(Calendar.DATE, 1)
        "WEEKLY" -> add(Calendar.DATE, 7)
        "MONTHLY" -> add(Calendar.MONTH, 1)
        "YEARLY" -> add(Calendar.YEAR, 1)
    }
}.timeInMillis

// Called inside the same transaction as completion. Skip missed occurrences.
internal suspend fun createNextOccurrence(db: KaramDatabase, task: TaskEntity, now: Long): Long? {
    if (task.recurrence !in setOf("DAILY", "WEEKLY", "MONTHLY", "YEARLY")) return null
    val anchor = task.plannedAt ?: task.deadlineAt ?: now
    var next = nextPersianDate(anchor, task.recurrence)
    var attempts = 0
    while (next <= now && attempts++ < 10000) next = nextPersianDate(next, task.recurrence)
    if (next <= now) return null
    val delta = next - anchor
    val id = db.taskDao().upsert(task.copy(id = 0, status = "PLANNED", plannedAt = task.plannedAt?.plus(delta) ?: next, deadlineAt = task.deadlineAt?.plus(delta), expiresAt = task.expiresAt?.plus(delta), followUpAt = null, delegatedAt = null, delegatedTo = null, completedAt = null, deletedAt = null, createdAt = now, updatedAt = now, subtasks = task.subtasks.lines().joinToString("\n") { it.replaceFirst(Regex("^\\[x] "), "[ ] ") }))
    db.historyDao().insert(TaskHistoryEntity(taskId = id, eventType = "CREATED", newValue = "PLANNED"))
    return id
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
