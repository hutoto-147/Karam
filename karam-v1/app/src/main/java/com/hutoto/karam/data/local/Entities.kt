package com.hutoto.karam.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(entity = ProjectEntity::class, parentColumns = ["id"], childColumns = ["projectId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = TaskListEntity::class, parentColumns = ["id"], childColumns = ["listId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index(value = ["status"]), Index(value = ["deadlineAt"]), Index(value = ["plannedAt"]), Index(value = ["projectId"]), Index(value = ["listId"])]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long? = null,
    val listId: Long? = null,
    val title: String,
    val note: String? = null,
    @androidx.room.ColumnInfo(defaultValue = "''") val tagsCsv: String = "",
    @androidx.room.ColumnInfo(defaultValue = "''") val subtasks: String = "",
    @androidx.room.ColumnInfo(defaultValue = "'NONE'") val recurrence: String = "NONE",
    val recurrenceAnchor: Long? = null,
    val previousOccurrenceId: Long? = null,
    val importance: String = "UNSET",
    val urgency: String = "UNSET",
    val impact: String = "NORMAL",
    val horizon: String? = null,
    val status: String = "INBOX",
    val plannedAt: Long? = null,
    val deadlineAt: Long? = null,
    val expiresAt: Long? = null,
    val estimatedMinutes: Int? = null,
    val isPinned: Boolean = false,
    val delegatedTo: String? = null,
    val delegatedAt: Long? = null,
    val followUpAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val deletedAt: Long? = null
)

@Entity(tableName = "task_lists", indices = [Index(value = ["name"])])
data class TaskListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String = "#486B91",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals", indices = [Index(value = ["status"])])
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val impact: String = "STRATEGIC",
    val horizon: String = "YEAR",
    val targetDate: Long? = null,
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "projects",
    foreignKeys = [ForeignKey(entity = GoalEntity::class, parentColumns = ["id"], childColumns = ["goalId"], onDelete = ForeignKey.SET_NULL)],
    indices = [Index(value = ["goalId"]), Index(value = ["status"])]
)
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long? = null,
    val title: String,
    val description: String = "",
    val status: String = "ACTIVE",
    val targetDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reminders",
    foreignKeys = [ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["taskId"]), Index(value = ["remindAt"]), Index(value = ["status"])]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val remindAt: Long,
    val type: String = "CUSTOM",
    val status: String = "PENDING",
    val createdAt: Long = System.currentTimeMillis(),
    val sentAt: Long? = null
)

@Entity(
    tableName = "weekly_focus",
    foreignKeys = [
        ForeignKey(entity = GoalEntity::class, parentColumns = ["id"], childColumns = ["goalId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = ProjectEntity::class, parentColumns = ["id"], childColumns = ["projectId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index(value = ["weekStart"]), Index(value = ["goalId"]), Index(value = ["projectId"]), Index(value = ["taskId"])]
)
data class WeeklyFocusEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekStart: Long,
    val goalId: Long? = null,
    val projectId: Long? = null,
    val taskId: Long? = null,
    val commitmentText: String,
    val targetMinutes: Int? = null,
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(
    tableName = "task_history",
    foreignKeys = [ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["taskId"]), Index(value = ["createdAt"])]
)
data class TaskHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val eventType: String,
    val oldValue: String? = null,
    val newValue: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["linkedTaskId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = ProjectEntity::class, parentColumns = ["id"], childColumns = ["linkedProjectId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index(value = ["updatedAt"]), Index(value = ["isArchived"]), Index(value = ["deletedAt"]), Index(value = ["linkedTaskId"]), Index(value = ["linkedProjectId"])]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String? = null,
    val content: String? = null,
    val type: String = "TEXT",
    val colorHex: String = "#F7E6AF",
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "0") val manualOrder: Long = 0,
    val tagsCsv: String = "",
    val linkedTaskId: Long? = null,
    val linkedProjectId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null
)

@Entity(
    tableName = "note_checklist_items",
    foreignKeys = [ForeignKey(entity = NoteEntity::class, parentColumns = ["id"], childColumns = ["noteId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["noteId"]), Index(value = ["sortOrder"])]
)
data class NoteChecklistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long,
    val text: String,
    val isChecked: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
