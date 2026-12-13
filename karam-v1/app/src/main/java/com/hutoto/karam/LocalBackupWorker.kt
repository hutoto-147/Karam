package com.hutoto.karam

import android.content.Context
import android.util.AtomicFile
import androidx.work.*
import com.hutoto.karam.data.local.*
import com.hutoto.karam.data.preferences.KaramPreferencesStore
import java.io.File
import java.util.concurrent.TimeUnit

class LocalBackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        val json = BackupManager(KaramDatabase.get(applicationContext), KaramPreferencesStore(applicationContext)).exportJson()
        val atomic = AtomicFile(File(applicationContext.filesDir, "karam-auto-backup.json"))
        val stream = atomic.startWrite()
        try { stream.write(json.toByteArray(Charsets.UTF_8)); atomic.finishWrite(stream) }
        catch (e: Exception) { atomic.failWrite(stream); throw e }
        Result.success()
    } catch (e: kotlinx.coroutines.CancellationException) { throw e }
      catch (e: Exception) { Result.retry() }
}
internal fun scheduleLocalBackup(context: Context) {
    val request = PeriodicWorkRequestBuilder<LocalBackupWorker>(24, TimeUnit.HOURS)
        .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).setRequiresStorageNotLow(true).build()).build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork("karam-local-backup", ExistingPeriodicWorkPolicy.KEEP, request)
}
