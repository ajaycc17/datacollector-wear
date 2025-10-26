package com.example.datacoll2.presentation

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArrayList

data class HealthSample(
    val ts: Long,
    val type: String,
    val value: Int
)

class HrRepository(private val ctx: Context) {
    private val buffer = CopyOnWriteArrayList<HealthSample>()

    fun addSample(ts: Long, type: String, value: Int) {
        val sample = HealthSample(ts = ts, type = type, value = value)
        buffer.add(sample)
    }

    @Synchronized
    fun drainJson(): String? {
        if (buffer.isEmpty()) return null
        val arr = JSONArray()
        buffer.forEach { (ts, type, cnt) ->
            val o = JSONObject()
            o.put("type", type)
            o.put("ts", ts)
            o.put("value", cnt)
            arr.put(o)
        }
        buffer.clear()
        val root = JSONObject()
        root.put("type", "health_data_batch")
        root.put("count", arr.length())
        root.put("samples", arr)
        return root.toString()
    }
}
