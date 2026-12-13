package com.hutoto.karam

import android.icu.util.Calendar
import android.icu.util.ULocale
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.hutoto.karam.data.local.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReleaseTest {
    private fun date(y: Int, m: Int, d: Int): Long = Calendar.getInstance(ULocale("fa_IR@calendar=persian")).apply { clear(); set(y,m-1,d,9,0) }.timeInMillis
    private fun day(t: Long) = Calendar.getInstance(ULocale("fa_IR@calendar=persian")).apply { timeInMillis=t }.get(Calendar.DAY_OF_MONTH)
    @Test fun shortMonthDoesNotDrift() {
        val anchor=date(1405,6,31)
        val next=nextPersianDate(anchor,"MONTHLY",anchor)
        assertEquals(30,day(next))
        var current=next
        repeat(6) { current=nextPersianDate(current,"MONTHLY",anchor) }
        assertEquals(31,day(current))
    }
    @Test fun recurrenceCopiesReminderAndPreventsDuplicate() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext,KaramDatabase::class.java).build()
        try {
            val at=date(1405,6,31)
            val id=db.taskDao().upsert(TaskEntity(title="test",plannedAt=at,recurrence="MONTHLY"))
            val task=db.taskDao().getById(id)!!
            db.reminderDao().upsert(ReminderEntity(taskId=id,remindAt=at-3600000))
            val next=db.withTransaction { createNextOccurrence(db,task,at) }!!
            assertNull(db.withTransaction { createNextOccurrence(db,task,at) })
            val newTask=db.taskDao().getById(next)!!
            assertEquals(id,newTask.previousOccurrenceId!!)
            assertEquals(newTask.plannedAt!!-3600000,db.reminderDao().getForTask(next).single().remindAt)
        } finally { db.close() }
    }
    @Test fun migrationThreeToFourPreservesRows() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val factory=androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory()
        val helper=factory.create(androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context).name(null).callback(object: androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(1) {
            override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) { db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY, title TEXT NOT NULL)"); db.execSQL("INSERT INTO tasks VALUES (1,'old')") }
            override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion:Int,newVersion:Int) {}
        }).build())
        try {
            val db=helper.writableDatabase
            KaramDatabase.MIGRATION_3_4.migrate(db)
            db.query("SELECT title, recurrenceAnchor, previousOccurrenceId FROM tasks WHERE id=1").use { c -> assertTrue(c.moveToFirst()); assertEquals("old",c.getString(0)); assertTrue(c.isNull(1)); assertTrue(c.isNull(2)) }
        } finally { helper.close() }
    }
}
