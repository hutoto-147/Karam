package com.hutoto.karam.domain

import com.hutoto.karam.data.local.TaskEntity
import java.util.Calendar

enum class Quadrant { Q1, Q2, Q3, Q4 }

fun quadrant(importance: String, urgency: String): Quadrant? = when {
    importance == "UNSET" || urgency == "UNSET" -> null
    importance == "IMPORTANT" && urgency == "URGENT" -> Quadrant.Q1
    importance == "IMPORTANT" && urgency == "NOT_URGENT" -> Quadrant.Q2
    importance == "NOT_IMPORTANT" && urgency == "URGENT" -> Quadrant.Q3
    importance == "NOT_IMPORTANT" && urgency == "NOT_URGENT" -> Quadrant.Q4
    else -> null
}

fun isOverdue(task: TaskEntity, now: Long = System.currentTimeMillis()): Boolean {
    val terminal = task.status in setOf("COMPLETED", "DISCARDED", "EXPIRED")
    return !terminal && task.deletedAt == null && task.deadlineAt != null && task.deadlineAt < now
}

fun startOfDay(time: Long): Long = Calendar.getInstance().apply {
    timeInMillis = time
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun endOfDay(time: Long): Long = Calendar.getInstance().apply { timeInMillis = startOfDay(time); add(Calendar.DAY_OF_MONTH, 1) }.timeInMillis - 1L

fun buildTodayGroups(tasks: List<TaskEntity>, now: Long = System.currentTimeMillis()): LinkedHashMap<String, List<TaskEntity>> {
    val active = tasks.filter {
        it.deletedAt == null && it.status !in setOf("COMPLETED", "DISCARDED", "EXPIRED") &&
            !(it.status == "POSTPONED" && it.plannedAt != null && it.plannedAt > now)
    }
    val assigned = mutableSetOf<Long>()
    val groups = linkedMapOf<String, List<TaskEntity>>()
    fun add(key: String, values: List<TaskEntity>) {
        val unique = values.filter { assigned.add(it.id) }
        if (unique.isNotEmpty()) groups[key] = unique
    }
    add("عقب‌افتاده", active.filter { isOverdue(it, now) }.sortedBy { it.deadlineAt })
    add("مهلت امروز", active.filter { it.deadlineAt != null && it.deadlineAt in startOfDay(now)..endOfDay(now) })
    add("مهم و فوری", active.filter { quadrant(it.importance, it.urgency) == Quadrant.Q1 })
    add("برنامه امروز", active.filter { it.plannedAt != null && it.plannedAt in startOfDay(now)..endOfDay(now) }.sortedBy { it.plannedAt })
    add("نیازمند پیگیری", active.filter { it.status == "DELEGATED" && it.followUpAt != null && it.followUpAt <= endOfDay(now) }.sortedBy { it.followUpAt })
    add("سنجاق‌شده", active.filter { it.isPinned })
    add("کارهای دیگر", active.filter {
        it.status == "IN_PROGRESS" || (it.status == "PLANNED" && (it.plannedAt == null || it.plannedAt <= endOfDay(now)))
    })
    return groups
}
