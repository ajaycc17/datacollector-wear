package com.example.datacoll2

import android.content.Context
import java.util.UUID
import androidx.core.content.edit

object UserIdentity {
    private const val PREFS = "user_identity"
    private const val KEY_ID = "unique_user_id"

    fun getOrCreateId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var id = prefs.getString(KEY_ID, null)
        if (id == null) {
            // Generate a new random alphanumeric string (UUID shortened)
            id = UUID.randomUUID().toString().replace("-", "").take(16)
            prefs.edit { putString(KEY_ID, id) }
        }
        return id
    }
}
