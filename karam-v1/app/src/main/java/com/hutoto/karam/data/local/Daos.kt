package com.hutoto.karam.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE deletedAt IS NULL ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAll(): Flow<List<TaskEntity>>
    @Query("SELECT * FROM tasks") suspend fun getAll(): List<TaskEntity>
    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1") suspend fun getById(id: Long): TaskEntity?
    @Query("SELECT * FROM tasks WHERE previousOccurrenceId = :id AND deletedAt IS NULL LIMIT 1") suspend fun nextOccurrence(id: Long): TaskEntity?
    @Query("SELECT * FROM tasks WHERE deletedAt IS NULL AND status NOT IN ('DISCARDED','EXPIRED') ORDER BY status = 'COMPLETED', COALESCE(deadlineAt, 9223372036854775807)") suspend fun widgetTasks(): List<TaskEntity>
    @Upsert suspend fun upsert(task: TaskEntity): Long
    @Upsert suspend fun upsertAll(items: List<TaskEntity>)
    @Query("DELETE FROM tasks") suspend fun clearAll()
    @Query("UPDATE tasks SET listId = NULL, updatedAt = :time WHERE listId = :listId") suspend fun clearList(listId: Long, time: Long)
    @Query("UPDATE tasks SET projectId = NULL, updatedAt = :time WHERE projectId = :projectId") suspend fun clearProject(projectId: Long, time: Long)
    @Query("UPDATE tasks SET deletedAt = :time, updatedAt = :time WHERE id = :id") suspend fun softDelete(id: Long, time: Long)
}

@Dao
interface TaskListDao {
    @Query("SELECT * FROM task_lists ORDER BY sortOrder, name") fun observeAll(): Flow<List<TaskListEntity>>
    @Query("SELECT * FROM task_lists") suspend fun getAll(): List<TaskListEntity>
    @Upsert suspend fun upsert(item: TaskListEntity): Long
    @Upsert suspend fun upsertAll(items: List<TaskListEntity>)
    @Query("DELETE FROM task_lists WHERE id = :id") suspend fun delete(id: Long)
    @Query("DELETE FROM task_lists") suspend fun clearAll()
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY updatedAt DESC") fun observeAll(): Flow<List<GoalEntity>>
    @Query("SELECT * FROM goals") suspend fun getAll(): List<GoalEntity>
    @Upsert suspend fun upsert(item: GoalEntity): Long
    @Upsert suspend fun upsertAll(items: List<GoalEntity>)
    @Query("DELETE FROM goals WHERE id = :id") suspend fun delete(id: Long)
    @Query("DELETE FROM goals") suspend fun clearAll()
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC") fun observeAll(): Flow<List<ProjectEntity>>
    @Query("SELECT * FROM projects") suspend fun getAll(): List<ProjectEntity>
    @Upsert suspend fun upsert(item: ProjectEntity): Long
    @Upsert suspend fun upsertAll(items: List<ProjectEntity>)
    @Query("DELETE FROM projects WHERE id = :id") suspend fun delete(id: Long)
    @Query("DELETE FROM projects") suspend fun clearAll()
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE taskId = :taskId ORDER BY remindAt") fun observeForTask(taskId: Long): Flow<List<ReminderEntity>>
    @Query("SELECT * FROM reminders WHERE status = 'PENDING' AND remindAt >= :now") suspend fun getPending(now: Long): List<ReminderEntity>
    @Query("SELECT * FROM reminders") suspend fun getAll(): List<ReminderEntity>
    @Query("SELECT * FROM reminders WHERE taskId = :taskId") suspend fun getForTask(taskId: Long): List<ReminderEntity>
    @Upsert suspend fun upsert(item: ReminderEntity): Long
    @Upsert suspend fun upsertAll(items: List<ReminderEntity>)
    @Query("UPDATE reminders SET status = 'DISMISSED' WHERE taskId = :taskId") suspend fun dismissForTask(taskId: Long)
    @Query("UPDATE reminders SET status = 'DISMISSED' WHERE taskId = :taskId AND status = 'PENDING'") suspend fun dismissPendingForTask(taskId: Long)
    @Query("DELETE FROM reminders") suspend fun clearAll()
}

@Dao
interface WeeklyFocusDao {
    @Query("SELECT * FROM weekly_focus ORDER BY weekStart DESC, createdAt DESC") fun observeAll(): Flow<List<WeeklyFocusEntity>>
    @Query("SELECT * FROM weekly_focus") suspend fun getAll(): List<WeeklyFocusEntity>
    @Upsert suspend fun upsert(item: WeeklyFocusEntity): Long
    @Upsert suspend fun upsertAll(items: List<WeeklyFocusEntity>)
    @Query("UPDATE weekly_focus SET status = :status, completedAt = :completedAt WHERE id = :id") suspend fun setStatus(id: Long, status: String, completedAt: Long?)
    @Query("DELETE FROM weekly_focus WHERE id = :id") suspend fun delete(id: Long)
    @Query("DELETE FROM weekly_focus") suspend fun clearAll()
}

@Dao
interface TaskHistoryDao {
    @Query("SELECT * FROM task_history ORDER BY createdAt DESC") fun observeAll(): Flow<List<TaskHistoryEntity>>
    @Query("SELECT * FROM task_history WHERE taskId = :taskId ORDER BY createdAt DESC") fun observeForTask(taskId: Long): Flow<List<TaskHistoryEntity>>
    @Query("SELECT * FROM task_history") suspend fun getAll(): List<TaskHistoryEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(item: TaskHistoryEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(items: List<TaskHistoryEntity>)
    @Query("DELETE FROM task_history") suspend fun clearAll()
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE deletedAt IS NULL AND isArchived = 0 ORDER BY isPinned DESC, manualOrder DESC, updatedAt DESC") fun observeActive(): Flow<List<NoteEntity>>
    @Query("""SELECT DISTINCT notes.* FROM notes LEFT JOIN note_checklist_items ON notes.id = note_checklist_items.noteId
        WHERE notes.deletedAt IS NULL AND notes.isArchived = 0 AND
        (:query = '' OR notes.title LIKE '%' || :query || '%' OR notes.content LIKE '%' || :query || '%' OR notes.tagsCsv LIKE '%' || :query || '%' OR note_checklist_items.text LIKE '%' || :query || '%')
        ORDER BY notes.isPinned DESC, notes.manualOrder DESC, notes.updatedAt DESC""")
    fun searchActive(query: String): Flow<List<NoteEntity>>
    @Query("SELECT * FROM notes WHERE deletedAt IS NULL AND isArchived = 1 ORDER BY updatedAt DESC") fun observeArchived(): Flow<List<NoteEntity>>
    @Query("SELECT * FROM notes WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC") fun observeTrash(): Flow<List<NoteEntity>>
    @Query("UPDATE notes SET manualOrder = :position WHERE id = :id") suspend fun setOrder(id: Long, position: Long)
    @Query("SELECT * FROM notes WHERE deletedAt IS NULL AND isArchived = 0 ORDER BY isPinned DESC, manualOrder DESC, updatedAt DESC") suspend fun widgetNotes(): List<NoteEntity>
    @Query("SELECT * FROM note_checklist_items ORDER BY sortOrder, id") suspend fun allChecklist(): List<NoteChecklistItemEntity>
    @Query("SELECT * FROM notes") suspend fun getAll(): List<NoteEntity>
    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1") suspend fun getById(id: Long): NoteEntity?
    @Upsert suspend fun upsert(item: NoteEntity): Long
    @Upsert suspend fun upsertAll(items: List<NoteEntity>)
    @Query("UPDATE notes SET isArchived = :archived, updatedAt = :time WHERE id = :id") suspend fun setArchived(id: Long, archived: Boolean, time: Long)
    @Query("UPDATE notes SET deletedAt = :time, updatedAt = :time WHERE id = :id") suspend fun moveToTrash(id: Long, time: Long)
    @Query("UPDATE notes SET deletedAt = NULL, isArchived = 0, updatedAt = :time WHERE id = :id") suspend fun restore(id: Long, time: Long)
    @Query("DELETE FROM notes WHERE id = :id") suspend fun deletePermanently(id: Long)
    @Query("DELETE FROM notes") suspend fun clearAll()
    @Query("SELECT * FROM note_checklist_items WHERE noteId = :noteId ORDER BY sortOrder, id") fun observeChecklist(noteId: Long): Flow<List<NoteChecklistItemEntity>>
    @Query("SELECT * FROM note_checklist_items WHERE id = :id LIMIT 1") suspend fun getChecklistItem(id: Long): NoteChecklistItemEntity?
    @Query("SELECT * FROM note_checklist_items WHERE noteId = :noteId ORDER BY sortOrder, id") suspend fun getChecklist(noteId: Long): List<NoteChecklistItemEntity>
    @Upsert suspend fun upsertChecklist(item: NoteChecklistItemEntity): Long
    @Upsert suspend fun upsertChecklistAll(items: List<NoteChecklistItemEntity>)
    @Query("DELETE FROM note_checklist_items WHERE noteId = :noteId") suspend fun clearChecklist(noteId: Long)
    @Query("DELETE FROM note_checklist_items") suspend fun clearAllChecklist()
}
