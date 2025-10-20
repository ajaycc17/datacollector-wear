package com.example.datacoll2
//
//import android.content.Context
//import android.util.Log
//import androidx.work.CoroutineWorker
//import androidx.work.WorkerParameters
//import okhttp3.MediaType.Companion.toMediaType
//import okhttp3.OkHttpClient
//import okhttp3.Request
//import okhttp3.RequestBody.Companion.toRequestBody
//import java.util.concurrent.TimeUnit
//
//class UploadWorker(appContext: Context, workerParams: WorkerParameters) :
//    CoroutineWorker(appContext, workerParams) {
//
//    companion object {
//        const val KEY_DATA = "heart_rate_json_data"
//        private const val TAG = "UploadWorker"
//        // IMPORTANT: Replace this with your actual server endpoint
//        private const val SERVER_ENDPOINT = "https://your-server-endpoint.com/api/heartrate"
//    }
//
//    override suspend fun doWork(): Result {
//        val jsonData = inputData.getString(KEY_DATA)
//
//        if (jsonData.isNullOrEmpty()) {
//            Log.e(TAG, "No data to upload.")
//            return Result.failure()
//        }
//
//        Log.d(TAG, "Starting upload of data: $jsonData")
//
//        return try {
//            val client = OkHttpClient.Builder()
//                .connectTimeout(30, TimeUnit.SECONDS)
//                .readTimeout(30, TimeUnit.SECONDS)
//                .build()
//
//            val requestBody = jsonData.toRequestBody("application/json; charset=utf-8".toMediaType())
//
//            val request = Request.Builder()
//                .url(SERVER_ENDPOINT)
//                .post(requestBody)
//                .build()
//
//            val response = client.newCall(request).execute()
//
//            if (response.isSuccessful) {
//                Log.d(TAG, "Upload successful! Server response: ${response.body?.string()}")
//                Result.success()
//            } else {
//                Log.e(TAG, "Upload failed! Server code: ${response.code}")
//                Result.retry() // Retry if the server fails
//            }
//        } catch (e: Exception) {
//            Log.e(TAG, "Upload failed with exception.", e)
//            Result.retry() // Retry on network exceptions
//        }
//    }
//}
