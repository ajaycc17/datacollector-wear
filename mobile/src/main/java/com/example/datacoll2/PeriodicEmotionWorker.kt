package com.example.datacoll2

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PeriodicEmotionWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    companion object {
        private var counter = 0
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        counter++
        NotificationHelper.showPeriodicEmotionPrompt(context, 3000 + counter)
        Result.success()
    }
}
