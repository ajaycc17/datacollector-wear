package com.example.datacoll2

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.datacoll2.databinding.ActivityMainBinding
import com.google.android.gms.wearable.Wearable
import android.widget.TextView
import com.google.android.gms.wearable.MessageClient

import com.google.android.gms.wearable.MessageEvent
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity(), MessageClient.OnMessageReceivedListener {
    private lateinit var status: TextView
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        status = findViewById(R.id.status)
        status.text = "Ready to receive HR batches from watch."
        startForegroundService(Intent(this, HrReceiverService::class.java))



        Wearable.getMessageClient(this).addListener { event ->
            Log.i("MainActivity", "Got message: ${event.path}")
            if (event.path == "/hr_batch") {
                val payload = String(event.data)
                Log.i("MainActivity", "Payload: ${payload.take(100)}...")  // ✅ check
                saveJson(payload)
            }
        }

        // Optional: check nodes
        Wearable.getNodeClient(this).connectedNodes.addOnSuccessListener { nodes ->
            status.text = "Connected nodes: ${nodes.joinToString { it.displayName }}"
        }
    }
    override fun onMessageReceived(event: MessageEvent) {
        if (event.path == "/hr_batch") {
            val json = String(event.data)
            Log.i("HRReceiver", "Received batch: ${json.take(100)}")
            saveJson(json)
        } else {
            Log.w("HRReceiver", "Unknown path: ${event.path}")
        }
    }

    private fun saveJson(json: String) {
        val dir = File(filesDir, "hr").apply { if (!exists()) mkdirs() }
        val ts = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val file = File(dir, "hr-$ts.json")
        file.writeText(json)
        Log.i("HRReceiver", "Saved: ${file.absolutePath}")
    }

    override fun onDestroy() {
        super.onDestroy()
        Wearable.getMessageClient(this).removeListener(this)
    }
}