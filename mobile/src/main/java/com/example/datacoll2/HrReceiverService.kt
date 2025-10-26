package com.example.datacoll2

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class HrReceiverService : Service(), MessageClient.OnMessageReceivedListener {
    companion object {
        private const val CHANNEL_ID = "hd_receiver_channel"
        private const val TAG = "HDReceiverService"
        private const val PATH_HR = "/hd_batch"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(101, buildNotification("Listening for health data..."))
        Wearable.getMessageClient(this).addListener(this)
        Log.i(TAG, "Service created and listener registered")
    }

    override fun onDestroy() {
        super.onDestroy()
        Wearable.getMessageClient(this).removeListener(this)
        Log.i(TAG, "Service destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onMessageReceived(event: MessageEvent) {
        if (event.path == PATH_HR) {
            val json = String(event.data)
            Log.i(TAG, "Received data batch (${json.length} bytes)")
            // saveJson(json)
            AppStats.incrementReceived()
            val tempFile = File(cacheDir, "hd_batch_${System.currentTimeMillis()}.json")
            tempFile.writeText(json)
            ServerUploader.uploadJsonFile(this, tempFile)
        }
    }

    private fun saveJson(json: String) {
        try {
            val dir = File(getExternalFilesDir(null), "hr").apply { if (!exists()) mkdirs() }
            val ts = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val out = File(dir, "hr-$ts.json")
            out.writeText(json)
            Log.i(TAG, "✅ HR batch saved: ${out.absolutePath}")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to save JSON", e)
        }
    }

    private fun createNotificationChannel() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val ch = NotificationChannel(
            CHANNEL_ID,
            "Health data receiver",
            NotificationManager.IMPORTANCE_LOW
        )
        nm.createNotificationChannel(ch)
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("DataColl Running")
            .setContentText(text)
            .setOngoing(true)
            .build()
    }
}
