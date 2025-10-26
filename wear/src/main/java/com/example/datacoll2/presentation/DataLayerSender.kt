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
        const val PATH_HR = "/hd_batch"
        private const val TAG = "DataLayerSender"
    }

    // query for finding nodes
    private var cachedNodes: List<Node>? = null
    private var lastQueryTime = 0L

    private fun getConnectedNodes(): List<Node> {
        if (cachedNodes != null && System.currentTimeMillis() - lastQueryTime < 5 * 60 * 1000) {
            return cachedNodes!!
        }
        val nodes = Tasks.await(Wearable.getNodeClient(ctx).connectedNodes)
        cachedNodes = nodes
        lastQueryTime = System.currentTimeMillis()
        return nodes
    }

    private val ctx = context.applicationContext
    private val messageClient: MessageClient = Wearable.getMessageClient(ctx)

    // function to send data to phone
    fun send(json: String) {
        CoroutineScope(Dispatchers.IO).launch {
            // check if phone is connected
            try {
                val nodes = getConnectedNodes()
                if (nodes.isEmpty()) {
                    Log.w(TAG, "No connected nodes; batch saved for retry.")
                    return@launch
                }
                // if phone is connected then send data to it
                for (n: Node in nodes) {
                    try {
                        val id = Tasks.await(
                            messageClient.sendMessage(
                                n.id,
                                PATH_HR,
                                json.toByteArray()
                            )
                        )
                        Log.i(
                            TAG,
                            "Sent data batch (${json.length} bytes) to ${n.displayName}, id=$id"
                        )
                    } catch (e: Exception) {
                        // if not sent
                        Log.e(TAG, "Send failed to ${n.displayName}", e)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Node query failed", e)
            }
        }
    }
}
