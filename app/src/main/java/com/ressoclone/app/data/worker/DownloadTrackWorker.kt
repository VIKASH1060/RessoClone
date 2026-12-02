package com.ressoclone.app.data.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.ressoclone.app.data.local.AppDatabase
import com.ressoclone.app.data.local.TrackEntity
import com.ressoclone.app.data.repository.MusicRepository
import dagger.hilt.android.worker.HiltWorker
import javax.inject.Inject

@HiltWorker
class DownloadTrackWorker @Inject constructor(
    context: Context,
    params: WorkerParameters,
    private val appDatabase: AppDatabase,
    private val musicRepository: MusicRepository
) : Worker(context, params) {

    override fun doWork(): Result {
        val trackId = inputData.getString("trackId") ?: return Result.failure()

        try {
            val trackEntity = appDatabase.trackDao().getTrackById(trackId)
            if (trackEntity == null || !trackEntity.isDownloaded) {
                // Simulate download - mark as downloaded
                appDatabase.trackDao().markDownloaded(trackId, System.currentTimeMillis())
            }
            return Result.success()
        } catch (e: Exception) {
            return Result.failure()
        }
    }
}
