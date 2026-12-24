/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.playback

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.metrolist.android.App
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.koin.core.context.GlobalContext
import java.util.concurrent.TimeUnit

/**
 * Keeps downloaded playlists up to date while the app is closed.
 *
 * Metrolist already syncs tracked playlists when the app starts, throttled by
 * [Settings.androidLastTrackedPlaylistSync]. That misses the case the feature exists for: a playlist
 * changes while the phone sits in a pocket, and the new songs only arrive the next time the app is
 * opened. This worker runs the same sync on a twelve hour cadence, so a twice-a-day update happens
 * without anyone opening the app.
 *
 * It defers to the same switch: when [Settings.autoDownloadPlaylistAdditions] is off it does nothing,
 * and it writes the same timestamp so the startup sync does not repeat the work.
 */
class PlaylistSyncWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        if (!awaitStartup()) return Result.retry()
        val settings = Settings.shared
        if (!settings.autoDownloadPlaylistAdditions) return Result.success()
        val manager = GlobalContext.get().get<SongDownloadManager>()
        if (!manager.syncTrackedPlaylists()) return Result.retry()
        settings.androidLastTrackedPlaylistSync = System.currentTimeMillis()
        runCatching { settings.flush() }
        return Result.success()
    }

    // A scheduled run can start the process before Koin and settings are ready. Crash recovery skips
    // startup, so it never completes and this retries later.
    private suspend fun awaitStartup(): Boolean {
        val app = applicationContext as App
        if (app.recovery.isRecovering) return false
        return try {
            app.startup.await()
            true
        } catch (error: CancellationException) {
            currentCoroutineContext().ensureActive()
            false
        }
    }

    companion object {
        private const val WORK_NAME = "tracked-playlist-sync"
        private const val INTERVAL_HOURS = 12L

        fun schedule(context: Context) {
            val request =
                PeriodicWorkRequestBuilder<PlaylistSyncWorker>(INTERVAL_HOURS, TimeUnit.HOURS)
                    .setConstraints(
                        Constraints
                            .Builder()
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build(),
                    )
                    .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
