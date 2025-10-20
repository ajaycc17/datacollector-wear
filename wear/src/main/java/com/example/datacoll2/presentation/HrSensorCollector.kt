package com.example.datacoll2.presentation

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArrayList

class HrSensorCollector(private val context: Context) : SensorEventListener {

    private val TAG = "HrCollector"
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val hrSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)
    private val buffer = CopyOnWriteArrayList<Pair<Long, Float>>()

    fun start() {
        if (hrSensor == null) {
            Log.e(TAG, "Heart rate sensor not available!")
            return
        }
        sensorManager.registerListener(this, hrSensor, SensorManager.SENSOR_DELAY_NORMAL)
        Log.i(TAG, "HR listener registered")
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        Log.i(TAG, "HR listener stopped")
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_HEART_RATE) {
            val bpm = event.values.firstOrNull() ?: return
            buffer.add(System.currentTimeMillis() to bpm)
            Log.d(TAG, "HR: $bpm bpm")
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun drainAsJson(): String? {
        if (buffer.isEmpty()) return null
        val arr = JSONArray()
        buffer.forEach { (t, v) ->
            val obj = JSONObject()
            obj.put("ts", t)
            obj.put("bpm", v)
            arr.put(obj)
        }
        buffer.clear()
        val root = JSONObject()
        root.put("type", "heart_rate_batch")
        root.put("count", arr.length())
        root.put("samples", arr)
        return root.toString()
    }
}
