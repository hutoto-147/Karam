package com.hutoto147.karam

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hutoto147.karam.data.AppSettings
import com.hutoto147.karam.data.GoalEntity
import com.hutoto147.karam.data.KaramDatabase
import com.hutoto147.karam.data.NoteEntity
import com.hutoto147.karam.data.ProjectEntity
import com.hutoto147.karam.data.SettingsRepository
import com.hutoto147.karam.data.TaskEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KaramViewModel(application: Application) : AndroidViewModel(application) {
    private val database = KaramDatabase.get(application)
    private val settingsRepository = SettingsRepository(application)

    val tasks = database.taskDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val notes = database.noteDao().observeActive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val archivedNotes = database.noteDao().observeArchived()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val goals = database.goalDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val projects = database.projectDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val settings = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun saveTask(task: TaskEntity) = viewModelScope.launch {
        if (task.id == 0L) database.taskDao().insert(task)
        else database.taskDao().update(task.copy(updatedAt = System.currentTimeMillis()))
    }

    fun deleteTask(task: TaskEntity) = viewModelScope.launch { database.taskDao().delete(task) }

    fun toggleTask(task: TaskEntity, done: Boolean) = viewModelScope.launch {
        database.taskDao().update(
            task.copy(
                status = if (done) "COMPLETED" else "PLANNED",
                completedAt = if (done) System.currentTimeMillis() else null,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun saveNote(note: NoteEntity) = viewModelScope.launch {
        if (note.id == 0L) database.noteDao().insert(note)
        else database.noteDao().update(note.copy(updatedAt = System.currentTimeMillis()))
    }

    fun deleteNote(note: NoteEntity) = viewModelScope.launch { database.noteDao().delete(note) }
    fun toggleNotePin(note: NoteEntity) = saveNote(note.copy(isPinned = !note.isPinned))
    fun toggleNoteArchive(note: NoteEntity) = saveNote(note.copy(isArchived = !note.isArchived))

    fun saveGoal(goal: GoalEntity) = viewModelScope.launch {
        if (goal.id == 0L) database.goalDao().insert(goal) else database.goalDao().update(goal)
    }

    fun toggleGoal(goal: GoalEntity) = saveGoal(goal.copy(isCompleted = !goal.isCompleted))
    fun deleteGoal(goal: GoalEntity) = viewModelScope.launch { database.goalDao().delete(goal) }

    fun saveProject(project: ProjectEntity) = viewModelScope.launch {
        if (project.id == 0L) database.projectDao().insert(project) else database.projectDao().update(project)
    }

    fun deleteProject(project: ProjectEntity) = viewModelScope.launch { database.projectDao().delete(project) }

    fun saveSettings(settings: AppSettings) = viewModelScope.launch {
        settingsRepository.save(settings)
    }
}
