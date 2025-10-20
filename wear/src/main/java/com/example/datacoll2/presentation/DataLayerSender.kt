package com.example.datacoll2.presentation

import android.content.Context
import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Node
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DataLayerSender(context: Context) {
    companion object {
        const val PATH_HR = "/hr_batch"
        private const val TAG = "DataLayerSender"
    }

    private val ctx = context.applicationContext
    private val messageClient: MessageClient = Wearable.getMessageClient(ctx)

    fun send(json: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val nodes = Tasks.await(Wearable.getNodeClient(ctx).connectedNodes)
                if (nodes.isEmpty()) {
                    Log.w(TAG, "No connected nodes")
                    return@launch
                }
                for (n: Node in nodes) {
                    try {
                        val id = Tasks.await(messageClient.sendMessage(n.id, PATH_HR, json.toByteArray()))
                        Log.i(TAG, "Sent HR batch (${json.length} bytes) to ${n.displayName}, id=$id")
                    } catch (e: Exception) {
                        Log.e(TAG, "Send failed to ${n.displayName}", e)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Node query failed", e)
            }
        }
    }
}
