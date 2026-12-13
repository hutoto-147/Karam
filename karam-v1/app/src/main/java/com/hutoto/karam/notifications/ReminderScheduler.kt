package com.hutoto.karam.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.hutoto.karam.MainActivity
import com.hutoto.karam.R
import com.hutoto.karam.data.local.KaramDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object ReminderScheduler {
    const val CHANNEL_ID = "karam_reminders"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "یادآوری‌های کارام", NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = "یادآوری محلی کارها"
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun schedule(context: Context, reminderId: Long, taskId: Long, at: Long, title: String) {
        if (at <= System.currentTimeMillis()) return
        createChannel(context)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("reminderId", reminderId)
            putExtra("taskId", taskId)
            putExtra("title", title)
        }
        val pending = PendingIntent.getBroadcast(
            context, reminderId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT < 31 || alarm.canScheduleExactAlarms()) alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            else alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        } catch (_: SecurityException) { alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending) }
    }

    fun cancel(context: Context, reminderId: Long) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, reminderId.toInt(), intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
        pending.cancel()
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("reminderId", -1L)
        val taskId = intent.getLongExtra("taskId", -1L)
        if (id <= 0 || taskId <= 0) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = KaramDatabase.get(context)
                val task = db.taskDao().getById(taskId) ?: return@launch
                val reminder = db.reminderDao().getForTask(taskId).firstOrNull { it.id == id && it.status == "PENDING" } ?: return@launch
                if (task.deletedAt != null || task.status in setOf("COMPLETED", "DISCARDED", "EXPIRED")) return@launch
                if (reminder.remindAt > System.currentTimeMillis()) {
                    ReminderScheduler.schedule(context, id, taskId, reminder.remindAt, task.title)
                    return@launch
                }
                ReminderScheduler.createChannel(context)
                val manager = context.getSystemService(NotificationManager::class.java)
                if (!manager.areNotificationsEnabled() || manager.getNotificationChannel(ReminderScheduler.CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) { db.reminderDao().upsert(reminder.copy(status = "MISSED")); return@launch }
                if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) { db.reminderDao().upsert(reminder.copy(status = "MISSED")); return@launch }
                val openApp = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                val snooze = PendingIntent.getBroadcast(context, id.toInt(), Intent(context, SnoozeReceiver::class.java).putExtra("reminderId",id).putExtra("taskId",taskId), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_karam).setContentTitle("یادآوری کارام")
                    .setContentText(if (com.hutoto.karam.appLockEnabled(context)) "یک کار نیاز به توجه دارد" else task.title).setStyle(NotificationCompat.BigTextStyle().bigText(if (com.hutoto.karam.appLockEnabled(context)) "یک کار نیاز به توجه دارد" else task.title))
                    .addAction(R.drawable.ic_stat_karam, "۱۵ دقیقه دیگر", snooze).setAutoCancel(true).setContentIntent(openApp).build()
                manager.notify(id.toInt(), notification)
                db.reminderDao().upsert(reminder.copy(status = "SENT", sentAt = System.currentTimeMillis()))
            } catch (_: SecurityException) { } finally { pending.finish() }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = KaramDatabase.get(context)
                val pending = db.reminderDao().getPending(System.currentTimeMillis())
                for (reminder in pending) {
                    val task = db.taskDao().getById(reminder.taskId) ?: continue
                    ReminderScheduler.schedule(context, reminder.id, reminder.taskId, reminder.remindAt, task.title)
                }
            } finally { pendingResult.finish() }
        }
    }
}

class SnoozeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("reminderId",-1)
        val taskId = intent.getLongExtra("taskId",-1)
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = KaramDatabase.get(context)
                val task = db.taskDao().getById(taskId) ?: return@launch
                if(task.deletedAt != null || task.status in setOf("COMPLETED","DISCARDED","EXPIRED")) return@launch
                val reminder = db.reminderDao().getForTask(taskId).firstOrNull { it.id == id && it.status == "SENT" } ?: return@launch
                val at = System.currentTimeMillis()+15*60_000L
                db.reminderDao().upsert(reminder.copy(remindAt=at,status="PENDING",sentAt=null))
                ReminderScheduler.schedule(context,id,taskId,at,task.title)
                context.getSystemService(NotificationManager::class.java).cancel(id.toInt())
            } finally { pending.finish() }
        }
    }
}
