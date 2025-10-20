package com.example.datacoll2.presentation

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat

class NotificationHelper(private val context: Context) {
    private val CHANNEL_ID = "hr_channel"

    fun startForeground(service: android.app.Service, text: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(CHANNEL_ID, "Heart Rate", NotificationManager.IMPORTANCE_LOW)
        nm.createNotificationChannel(channel)

        val notif: Notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("HR Collector Running")
            .setContentText(text)
            .setOngoing(true)
            .build()

        service.startForeground(1, notif)
    }
}

