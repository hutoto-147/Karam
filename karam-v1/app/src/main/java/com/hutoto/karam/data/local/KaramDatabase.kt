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
    version = 4,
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
        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1,2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN tagsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE tasks ADD COLUMN subtasks TEXT NOT NULL DEFAULT ''")
            }
        }
        val MIGRATION_2_3 = object : androidx.room.migration.Migration(2,3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN recurrence TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE notes ADD COLUMN manualOrder INTEGER NOT NULL DEFAULT 0")
            }
        }
        val MIGRATION_3_4 = object : androidx.room.migration.Migration(3,4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN recurrenceAnchor INTEGER")
                db.execSQL("ALTER TABLE tasks ADD COLUMN previousOccurrenceId INTEGER")
            }
        }
        @Volatile private var instance: KaramDatabase? = null
        fun get(context: Context): KaramDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                KaramDatabase::class.java,
                "karam.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { instance = it }
        }
    }
}
