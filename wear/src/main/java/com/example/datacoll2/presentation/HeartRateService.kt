package com.example.datacoll2.presentation

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log

class HeartRateService : Service() {

    private val TAG = "HeartRateService"
    private lateinit var collector: HrSensorCollector
    private lateinit var sender: DataLayerSender
    private val handler = Handler(Looper.getMainLooper())

    private val sendRunnable = object : Runnable {
        override fun run() {
            val json = collector.drainAsJson()
            if (json != null) {
                sender.send(json)
                Log.i(TAG, "Sent HR batch to phone")
            }
            handler.postDelayed(this, 2 * 60 * 1000L) // every 2 mins
        }
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper(this).startForeground(this, "Collecting heart rate...")
        collector = HrSensorCollector(this)
        sender = DataLayerSender(this)
        collector.start()
        handler.post(sendRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(sendRunnable)
        collector.stop()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
