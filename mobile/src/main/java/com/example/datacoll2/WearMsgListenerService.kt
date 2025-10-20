package com.example.datacoll2

import android.util.Log
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class WearMsgListenerService : WearableListenerService() {
    companion object {
        const val PATH_HR = "/hr_batch"
        private const val TAG = "WearMsgListener"
    }


    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == PATH_HR) {
            val payload = String(messageEvent.data)
            Log.i(TAG, "Received HR batch: ${payload.take(200)}...")
            saveJson(payload)
        } else {
            Log.w(TAG, "Unknown path: ${messageEvent.path}")
        }
    }


    private fun saveJson(json: String) {
        val dir = File(filesDir, "hr").apply { if (!exists()) mkdirs() }
        val ts = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val out = File(dir, "hr-$ts.json")
        out.writeText(json)
        Log.i(TAG, "Saved: ${out.absolutePath}")
    }
}