package com.example.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.BeltLedgerApp
import com.example.data.repository.SyncResult
import java.util.concurrent.TimeUnit

/**
 * Battery-friendly Jetpack WorkManager worker that refreshes UFC events,
 * completed fights, headlines/app info, and missing fighter photos every 12 hours.
 */
class AutoSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? BeltLedgerApp ?: return Result.failure()
        app.repository.ensureSeeded()

        return when (app.repository.refreshLiveFeed(refreshPhotos = true)) {
            is SyncResult.Success -> Result.success()
            is SyncResult.OfflineFallback -> {
                if (runAttemptCount < 2) Result.retry() else Result.success()
            }
        }
    }
}

object AutoSyncScheduler {
    const val UNIQUE_PERIODIC_NAME = "ufc_its_time_auto_sync_12h"
    const val UNIQUE_ONETIME_NAME = "ufc_its_time_sync_now"
    const val INTERVAL_HOURS = 12L

    private val networkConstraints: Constraints
        get() = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    fun scheduleEvery12Hours(context: Context) {
        val request = PeriodicWorkRequestBuilder<AutoSyncWorker>(
            repeatInterval = INTERVAL_HOURS,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
        )
            .setConstraints(networkConstraints)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            UNIQUE_PERIODIC_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(UNIQUE_PERIODIC_NAME)
    }

    fun syncNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<AutoSyncWorker>()
            .setConstraints(networkConstraints)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            UNIQUE_ONETIME_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }
}
