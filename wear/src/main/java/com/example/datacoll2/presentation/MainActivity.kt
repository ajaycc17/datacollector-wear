/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package com.example.datacoll2.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.example.datacoll2.R
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.widget.Button
import android.widget.TextView
import androidx.annotation.RequiresApi


class MainActivity : ComponentActivity() {
    private lateinit var status: TextView

    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { startServiceIfOk() }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(android.R.style.Theme_DeviceDefault)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.status)
        findViewById<Button>(R.id.btnStart).setOnClickListener { ensurePermissions() }
        findViewById<Button>(R.id.btnStop).setOnClickListener {
            stopService(Intent(this, HeartRateService::class.java))
            status.text = "Service stopped"
        }
    }

    private fun ensurePermissions() {
        val perms = mutableListOf(
            Manifest.permission.BODY_SENSORS,
            Manifest.permission.WAKE_LOCK,
            Manifest.permission.FOREGROUND_SERVICE,
            Manifest.permission.FOREGROUND_SERVICE_HEALTH
        )
        if (Build.VERSION.SDK_INT >= 33)
            perms += Manifest.permission.POST_NOTIFICATIONS
        if (Build.VERSION.SDK_INT >= 34)
            perms += Manifest.permission.BODY_SENSORS_BACKGROUND

        val need = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (need.isNotEmpty()) requestPermissions.launch(need.toTypedArray())
        else startServiceIfOk()
    }

    private fun startServiceIfOk() {
        ContextCompat.startForegroundService(this, Intent(this, HeartRateService::class.java))
        status.text = "Heart rate service running..."
    }
}