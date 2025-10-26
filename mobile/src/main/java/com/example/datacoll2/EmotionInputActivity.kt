package com.example.datacoll2

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class EmotionInputActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_emotion_input)

        val type = intent.getStringExtra("type")
        val valenceSeek = findViewById<SeekBar>(R.id.valenceSeek)
        val arousalSeek = findViewById<SeekBar>(R.id.arousalSeek)
        val submit = findViewById<Button>(R.id.btnSubmit)
        val valenceValue = findViewById<TextView>(R.id.valenceValue)
        val arousalValue = findViewById<TextView>(R.id.arousalValue)

        // Set up the listener for the Valence SeekBar
        valenceSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val floatValue = progress / 10.0f
                valenceValue.text = String.format("Valence (0.0 to 5.0) - %.1f", floatValue)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Set up the listener for the Arousal SeekBar
        arousalSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val floatValue = progress / 10.0f
                arousalValue.text = String.format("Arousal (0.0 to 5.0) - %.1f", floatValue)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        submit.setOnClickListener {
            val valence = valenceSeek.progress.toFloat() / 10.0f
            val arousal = arousalSeek.progress.toFloat() / 10.0f
            sendEmotionData(valence, arousal, type)
            finish()
        }
    }

    private fun sendEmotionData(valence: Float, arousal: Float, type: String?) {
        val userId = UserIdentity.getOrCreateId(this)
        val data = JSONObject().apply {
            put("userid", userId)
            put("timestamp", System.currentTimeMillis())
            put("valence", valence)
            put("arousal", arousal)
            put("type", type)
        }
        val body = data.toString().toRequestBody("application/json".toMediaTypeOrNull())
        val req = Request.Builder()
            .url("https://datacoll.app/uploader/emotion_input/")
            .post(body)
            .build()

        OkHttpClient().newCall(req).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {
                Log.e("EmotionInput", "Failed: ${e.message}")
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                if (response.isSuccessful) {
                    AppStats.incrementEmotion()
                    Log.i("EmotionInput", "Sent emotion data successfully: ${response.code}.")
                }
                response.close()
            }
        })
    }
}
