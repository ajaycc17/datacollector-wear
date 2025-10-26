package com.example.datacoll2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.datacoll2.databinding.ActivityMainBinding
import com.google.android.gms.wearable.Wearable
import android.widget.TextView
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import androidx.lifecycle.lifecycleScope
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest

class MainActivity : AppCompatActivity(), MessageClient.OnMessageReceivedListener {
    private lateinit var status: TextView
    private var logtag: String = "MainActivity"
    private lateinit var androidId: TextView
    private lateinit var binding: ActivityMainBinding
    private lateinit var txtReceived: TextView
    private lateinit var txtUploaded: TextView
    private lateinit var txtEmotions: TextView
    private lateinit var txtLastReceived: TextView
    private lateinit var txtLastUploaded: TextView
    private lateinit var txtLastEmotion: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        AppStats.init(this) // increments counts of operations

        status = findViewById(R.id.status)
        status.text = "Ready to receive data from watch."

        androidId = findViewById(R.id.androidId)
        androidId.text = UserIdentity.getOrCreateId(this)

        txtReceived = findViewById(R.id.txtBatchesReceived)
        txtUploaded = findViewById(R.id.txtBatchesUploaded)
        txtEmotions = findViewById(R.id.txtEmotionInputs)

        txtLastReceived = findViewById(R.id.txtLastReceived)
        txtLastUploaded = findViewById(R.id.txtLastUploaded)
        txtLastEmotion = findViewById(R.id.txtLastEmotion)

        startForegroundService(Intent(this, HrReceiverService::class.java))
        Wearable.getMessageClient(this).addListener { event ->
            Log.i(logtag, "Got message: ${event.path}")
        }

        // Optional: check nodes
        Wearable.getNodeClient(this).connectedNodes.addOnSuccessListener { nodes ->
            status.text = "Connected watch: ${nodes.joinToString { it.displayName }}"
        }

        // Schedule periodic emotion prompt
        val periodicRequest = PeriodicWorkRequestBuilder<PeriodicEmotionWorker>(
            60, java.util.concurrent.TimeUnit.MINUTES
        ).setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build()).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "PeriodicEmotionPrompt", ExistingPeriodicWorkPolicy.KEEP, periodicRequest
        )

        // update app stats
        lifecycleScope.launch {
            AppStats.received.collectLatest {
                txtReceived.text = it.toString()
            }
        }
        lifecycleScope.launch {
            AppStats.uploaded.collectLatest {
                txtUploaded.text = it.toString()
            }
        }
        lifecycleScope.launch {
            AppStats.emotions.collectLatest {
                txtEmotions.text = it.toString()
            }
        }
        lifecycleScope.launch {
            AppStats.lastReceived.collectLatest {
                txtLastReceived.text = "Last: $it"
            }
        }
        lifecycleScope.launch {
            AppStats.lastUploaded.collectLatest {
                txtLastUploaded.text = "Last: $it"
            }
        }
        lifecycleScope.launch {
            AppStats.lastEmotion.collectLatest {
                txtLastEmotion.text = "Last: $it"
            }
        }
    }

    override fun onMessageReceived(event: MessageEvent) {
        if (event.path == "/hd_batch") {
//            val json = String(event.data)
            Log.i(logtag, "Received a batch.")
//            saveJson(json)
//            val tempFile = File(cacheDir, "hd_batch_${System.currentTimeMillis()}.json")
//            tempFile.writeText(json)
//            ServerUploader.uploadJsonFile(this, tempFile)
        } else {
            Log.w(logtag, "Unknown path: ${event.path}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Wearable.getMessageClient(this).removeListener(this)
    }
}