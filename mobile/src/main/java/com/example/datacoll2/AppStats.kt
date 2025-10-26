package com.example.datacoll2

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.content.edit

object AppStats {
    private const val PREFS = "app_stats"
    private const val RECEIVED = "batches_received"
    private const val UPLOADED = "batches_uploaded"
    private const val EMOTIONS = "emotion_inputs"

    private const val LAST_RECEIVED = "last_received"
    private const val LAST_UPLOADED = "last_uploaded"
    private const val LAST_EMOTION = "last_emotion"

    private lateinit var prefs: SharedPreferences

    private val _received = MutableStateFlow(0)
    private val _uploaded = MutableStateFlow(0)
    private val _emotions = MutableStateFlow(0)

    private val _lastReceived = MutableStateFlow("")
    private val _lastUploaded = MutableStateFlow("")
    private val _lastEmotion = MutableStateFlow("")

    val received: StateFlow<Int> get() = _received
    val uploaded: StateFlow<Int> get() = _uploaded
    val emotions: StateFlow<Int> get() = _emotions

    val lastReceived: StateFlow<String> get() = _lastReceived
    val lastUploaded: StateFlow<String> get() = _lastUploaded
    val lastEmotion: StateFlow<String> get() = _lastEmotion

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _received.value = prefs.getInt(RECEIVED, 0)
        _uploaded.value = prefs.getInt(UPLOADED, 0)
        _emotions.value = prefs.getInt(EMOTIONS, 0)
        _lastReceived.value = prefs.getString(LAST_RECEIVED, "-") ?: "-"
        _lastUploaded.value = prefs.getString(LAST_UPLOADED, "-") ?: "-"
        _lastEmotion.value = prefs.getString(LAST_EMOTION, "-") ?: "-"
    }

    fun incrementReceived() = update(RECEIVED, _received, LAST_RECEIVED, _lastReceived)
    fun incrementUploaded() = update(UPLOADED, _uploaded, LAST_UPLOADED, _lastUploaded)
    fun incrementEmotion() = update(EMOTIONS, _emotions, LAST_EMOTION, _lastEmotion)

    private fun update(
        key: String,
        flow: MutableStateFlow<Int>,
        lastKey: String,
        lastFlow: MutableStateFlow<String>
    ) {
        val newVal = flow.value + 1
        val now = timestampNow()
        flow.value = newVal
        lastFlow.value = now
        prefs.edit {
            putInt(key, newVal)
                .putString(lastKey, now)
        }
    }

    private fun timestampNow(): String {
        val fmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return fmt.format(Date())
    }
}
