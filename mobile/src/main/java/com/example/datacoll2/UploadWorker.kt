package com.example.datacoll2

import android.content.Context
import android.util.Log
import okhttp3.*
import okhttp3.logging.HttpLoggingInterceptor
import java.io.File
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.IOException

object ServerUploader {
    private const val TAG = "ServerUploader"
    private const val UPLOAD_URL = "https://datacoll.app/uploader/upload/" // endpoint
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    fun uploadJsonFile(context: Context, jsonFile: File) {
        val androidId = UserIdentity.getOrCreateId(context)
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file", jsonFile.name,
                jsonFile.asRequestBody("application/json".toMediaTypeOrNull())
            )
            .addFormDataPart("userid", androidId)
            .build()

        val request = Request.Builder()
            .url(UPLOAD_URL)
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "Upload failed: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                response.close()
                jsonFile.delete()
                if (response.isSuccessful) {
                    AppStats.incrementUploaded()
                    Log.i(TAG, "Upload success: ${response.code}")
                    if (body?.contains("\"opportune\": true") == true) {
                        // trigger prompt for valence & arousal
                        NotificationHelper.showEmotionPrompt(context)
                    }
                } else {
                    Log.e(TAG, "Server error: ${response.code}")
                }
            }
        })
    }
}
