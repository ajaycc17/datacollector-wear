package com.example.datacoll2.presentation

import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import androidx.health.services.client.HealthServices
import androidx.health.services.client.PassiveListenerCallback
import androidx.health.services.client.clearPassiveListenerCallback
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.PassiveListenerConfig
import androidx.health.services.client.flush
import kotlinx.coroutines.*
import java.time.Instant

class HrPassiveService : Service(), PassiveListenerCallback {
    private val logtag = "HrPassiveService"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val passiveClient by lazy { HealthServices.getClient(this).passiveMonitoringClient }
    private val repo by lazy { HrRepository(this) }
    private val sender by lazy { DataLayerSender(this) }
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        NotificationHelper(this).startForeground(this, "Collecting health data…")
        acquireWakeLock()
        subscribeToData()
        startSendLoop()
    }

    // Subscribe to passive data monitoring.
    private fun subscribeToData() {
        val hrConfig = PassiveListenerConfig.builder()
            .setDataTypes(setOf(DataType.HEART_RATE_BPM))
            .build()
        val stepConfig = PassiveListenerConfig.builder()
            .setDataTypes(setOf(DataType.STEPS))
            .build()

        // Register this service as the callback
        scope.launch {
            try {
                passiveClient.setPassiveListenerCallback(hrConfig, hrListener)
                passiveClient.setPassiveListenerCallback(stepConfig, stepListener)
                Log.i(logtag, "Subscribed to passive data updates via Health Services API.")
            } catch (e: Exception) {
                Log.e(logtag, "Failed to subscribe to passive data", e)
            }
        }
    }

    // Called whenever new data points arrive.
    private val hrListener = object : PassiveListenerCallback {
        override fun onNewDataPointsReceived(dataPoints: DataPointContainer) {
            val hrPoints = dataPoints.getData(DataType.HEART_RATE_BPM)
            // val bootInstant = Instant.now().minusMillis(SystemClock.elapsedRealtime())
            hrPoints.forEach { dp ->
                val bpm = dp.value.toInt()
                // val ts = dp.getTimeInstant(bootInstant).toEpochMilli()
                if (bpm != 0) {
                    val ts = System.currentTimeMillis()
                    repo.addSample(ts, "hr", bpm)
                    Log.d(logtag, "HR: $bpm bpm at $ts")
                }
            }
        }
    }

    private val stepListener = object : PassiveListenerCallback {
        override fun onNewDataPointsReceived(dataPoints: DataPointContainer) {
            val stepPoints = dataPoints.getData(DataType.STEPS)
            // val bootInstant = Instant.now().minusMillis(SystemClock.elapsedRealtime())
            stepPoints.forEach { dp ->
                val steps = dp.value.toInt()
                // val ts = dp.getEndInstant(bootInstant).toEpochMilli()
                val ts = System.currentTimeMillis()
                repo.addSample(ts, "steps", steps)
                Log.d(logtag, "STEPS: $steps at $ts")
            }
        }
    }

    // Send 20-minute batches to the phone.
    // private fun startSendLoop() {
    //     scope.launch {
    //         while (isActive) {
    //             delay(2 * 60 * 1000L)
    //             repo.drainJson()?.let {
    //                 sender.send(it)
    //                 Log.i(logtag, "Sent 20 min batch to phone.")
    //             }
    //         }
    //     }
    // }
    private fun startSendLoop() {
        scope.launch(Dispatchers.Default) {
            var nextSendTime = SystemClock.elapsedRealtime() + 30 * 60 * 1000L

            while (isActive) {
                val now = SystemClock.elapsedRealtime()
                val delayMillis = nextSendTime - now

                if (delayMillis > 0) {
                    delay(delayMillis)
                }

                // Force Health Services to flush any pending HR data
                try {
                    wakeLock?.acquire(2 * 60 * 1000L)
                    passiveClient.flush()
                    Log.i(logtag, "Flushed pending passive data.")
                    delay(5 * 1000L)

                    val json = repo.drainJson()
                    if (json != null) {
                        sender.send(json)
                        Log.i(logtag, "Sent 30-min batch to phone at ${System.currentTimeMillis()}")
                    } else {
                        Log.i(logtag, "No data to send this cycle.")
                    }
                } catch (e: Exception) {
                    Log.e(logtag, "Flush failed", e)
                } finally {
                    if (wakeLock?.isHeld == true) wakeLock?.release()
                }
                // Schedule next cycle exactly 30 mins ahead of previous target
                nextSendTime += 30 * 60 * 1000L
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY // restart if killed
    }

    @SuppressLint("ServiceCast")
    private fun acquireWakeLock() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:HrWakelock")
        wakeLock?.setReferenceCounted(false)
        Log.i(logtag, "Wake lock acquired for background collection.")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i(logtag, "Service is being destroyed.")
        val cleanupJob = scope.launch {
            try {
                // Use the non-async version for cleaner coroutine integration
                passiveClient.clearPassiveListenerCallback()
                Log.i(logtag, "Successfully unregistered passive listener.")
            } catch (e: Exception) {
                // This will now only catch actual errors, not the cancellation itself.
                Log.e(logtag, "Failed to unregister passive listener", e)
            }
        }
        // Launch another coroutine to wait for the cleanup job to finish, then cancel the scope.
        // This prevents the main thread from blocking.
        CoroutineScope(Dispatchers.Default).launch {
            cleanupJob.join() // Wait for the cleanup to complete
            scope.cancel()    // Now it's safe to cancel the main service scope
            wakeLock?.release()
            Log.i(logtag, "Coroutine scope cancelled.")
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}