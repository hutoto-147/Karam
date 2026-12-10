package com.hutoto.karam.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class, TaskListEntity::class, GoalEntity::class, ProjectEntity::class,
        ReminderEntity::class, WeeklyFocusEntity::class, TaskHistoryEntity::class,
        NoteEntity::class, NoteChecklistItemEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class KaramDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun taskListDao(): TaskListDao
    abstract fun goalDao(): GoalDao
    abstract fun projectDao(): ProjectDao
    abstract fun reminderDao(): ReminderDao
    abstract fun weeklyFocusDao(): WeeklyFocusDao
    abstract fun historyDao(): TaskHistoryDao
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile private var instance: KaramDatabase? = null
        fun get(context: Context): KaramDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                KaramDatabase::class.java,
                "karam.db"
            ).build().also { instance = it }
        }
    }
}
