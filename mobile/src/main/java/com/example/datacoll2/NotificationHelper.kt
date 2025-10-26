package com.example.datacoll2

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

object NotificationHelper {
    private const val CHANNEL_ID = "emotion_prompt"
    private const val CHANNEL_NAME = "Emotion Input"
    private const val NOTIF_ID = 2001
    private var randomCounter = 0

    //    for asking for emotion at opportune moments
    fun showEmotionPrompt(context: Context) {
        val intent = Intent(context, EmotionInputActivity::class.java)
        intent.putExtra("type", "opportune")
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        randomCounter++
        val pendingIntent = PendingIntent.getActivity(
            context, NOTIF_ID + randomCounter, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH)
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Opportune emotion check-in")
            .setContentText("Please rate your valence and arousal (0–5)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIF_ID + randomCounter, notif)
    }

    // for periodic emotions collection
    fun showPeriodicEmotionPrompt(context: Context, notificationId: Int) {
        val intent = Intent(context, EmotionInputActivity::class.java).apply {
            putExtra("type", "periodic")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,  // different ID so stacking works
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH)
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Periodic emotion check-in")
            .setContentText("Please rate your valence and arousal (0–5)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // use unique IDs so notifications stack
        manager.notify(notificationId, notif)
    }

}
