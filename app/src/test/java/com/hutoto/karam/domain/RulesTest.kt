package com.hutoto.karam.domain

import com.hutoto.karam.data.local.TaskEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesTest {
    @Test fun quadrantMappingIsDerivedFromImportanceAndUrgency() {
        assertEquals(Quadrant.Q1, quadrant("IMPORTANT", "URGENT"))
        assertEquals(Quadrant.Q2, quadrant("IMPORTANT", "NOT_URGENT"))
        assertEquals(Quadrant.Q3, quadrant("NOT_IMPORTANT", "URGENT"))
        assertEquals(Quadrant.Q4, quadrant("NOT_IMPORTANT", "NOT_URGENT"))
        assertEquals(null, quadrant("UNSET", "URGENT"))
        assertEquals(null, quadrant("IMPORTANT", "UNSET"))
    }

    @Test fun overdueIsDerivedAndTerminalTasksAreNotOverdue() {
        val now = 2_000_000L
        val overdue = TaskEntity(title = "A", deadlineAt = now - 1, status = "PLANNED")
        val completed = overdue.copy(status = "COMPLETED")
        assertTrue(isOverdue(overdue, now))
        assertFalse(isOverdue(completed, now))
    }

    @Test fun todayGroupsDoNotDuplicateTaskIds() {
        val now = 10L * 86_400_000L
        val task = TaskEntity(id = 1, title = "A", importance = "IMPORTANT", urgency = "URGENT", deadlineAt = now, plannedAt = now, isPinned = true)
        val groups = buildTodayGroups(listOf(task), now)
        val allIds = groups.values.flatten().map { it.id }
        assertEquals(1, allIds.size)
        assertEquals(1, allIds.distinct().size)
    }
}
