// Filename: NearbyMeshManager.kt
// Folder location: app/src/main/java/com/example/hopair/data/network/

package com.example.hopair.data.network

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.hopair.ui.screens.MeshMessage
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class DiscoveredNode(val endpointId: String, val endpointName: String, val status: String)

class NearbyMeshManager(private val context: Context) {

    private val serviceId = "com.example.hopair"
    private val userDeviceName = "${Build.MANUFACTURER} ${Build.MODEL}"
    private val connectionsClient = Nearby.getConnectionsClient(context)

    private val _discoveredNodes = MutableStateFlow<List<DiscoveredNode>>(emptyList())
    val discoveredNodes: StateFlow<List<DiscoveredNode>> = _discoveredNodes

    private val _messageLogs = MutableStateFlow<List<MeshMessage>>(emptyList())
    val messageLogs: StateFlow<List<MeshMessage>> = _messageLogs

    private val activeConnections = mutableSetOf<String>()

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            Log.d("HOPAIR_DEBUG", "Node found over the airwaves: ${info.endpointName} ($endpointId)")
            val newNode = DiscoveredNode(
                endpointId = endpointId,
                endpointName = info.endpointName,
                status = "Active & Available"
            )
            if (!_discoveredNodes.value.any { it.endpointId == endpointId }) {
                _discoveredNodes.value = _discoveredNodes.value + newNode
            }
        }

        override fun onEndpointLost(endpointId: String) {
            Log.d("HOPAIR_DEBUG", "Node lost signal range: $endpointId")
            _discoveredNodes.value = _discoveredNodes.value.filter { it.endpointId != endpointId }
            activeConnections.remove(endpointId)
        }
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, connectionInfo: ConnectionInfo) {
            Log.d("HOPAIR_DEBUG", "Connection initiated with: ${connectionInfo.endpointName}")
            updateNodeStatus(endpointId, "Authenticating...")
            connectionsClient.acceptConnection(endpointId, payloadCallbackReceiver)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            when (result.status.statusCode) {
                ConnectionsStatusCodes.STATUS_OK -> {
                    Log.d("HOPAIR_DEBUG", "Hardware link ESTABLISHED with node: $endpointId")
                    activeConnections.add(endpointId)
                    updateNodeStatus(endpointId, "Connected")
                }
                ConnectionsStatusCodes.STATUS_ALREADY_CONNECTED_TO_ENDPOINT -> {
                    Log.d("HOPAIR_DEBUG", "Already linked to: $endpointId. Storing fallback route.")
                    activeConnections.add(endpointId)
                    updateNodeStatus(endpointId, "Connected")
                }
                else -> {
                    Log.e("HOPAIR_DEBUG", "Handshake failed. Status: ${result.status.statusCode}")
                    activeConnections.remove(endpointId)
                    updateNodeStatus(endpointId, "Active & Available")
                }
            }
        }

        override fun onDisconnected(endpointId: String) {
            Log.d("HOPAIR_DEBUG", "Hardware node disconnected: $endpointId")
            activeConnections.remove(endpointId)
            updateNodeStatus(endpointId, "Active & Available")
        }
    }

    private val payloadCallbackReceiver = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type == Payload.Type.BYTES) {
                val receivedBytes = payload.asBytes() ?: return
                val messageText = String(receivedBytes, Charsets.UTF_8)
                Log.d("HOPAIR_DEBUG", "Packet successfully RECEIVED from $endpointId: $messageText")

                _messageLogs.value = _messageLogs.value + MeshMessage(
                    text = messageText,
                    isFromMe = false,
                    timestamp = "Now"
                )
            }
        }
        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    fun sendDataPacket(endpointId: String, text: String) {
        _messageLogs.value = _messageLogs.value + MeshMessage(
            text = text,
            isFromMe = true,
            timestamp = "Now"
        )

        if (endpointId == "test_id_01") {
            Handler(Looper.getMainLooper()).postDelayed({
                _messageLogs.value = _messageLogs.value + MeshMessage(
                    text = "Packet received! [Mesh Routing Simulation Loopback Active]",
                    isFromMe = false,
                    timestamp = "Now"
                )
            }, 1200)
            return
        }

        val transmissionTarget = if (activeConnections.contains(endpointId)) {
            endpointId
        } else {
            activeConnections.firstOrNull() ?: endpointId
        }

        val bytes = text.toByteArray(Charsets.UTF_8)
        val payload = Payload.fromBytes(bytes)

        Log.d("HOPAIR_DEBUG", "Attempting physical transmission to resolved route: $transmissionTarget")
        connectionsClient.sendPayload(transmissionTarget, payload)
            .addOnSuccessListener {
                Log.d("HOPAIR_DEBUG", "Packet successfully sent onto the radio link channel.")
            }
            .addOnFailureListener { e ->
                Log.e("HOPAIR_DEBUG", "Packet transmission dropped: ${e.message}")
            }
    }

    fun connectToNode(endpointId: String) {
        if (endpointId == "test_id_01") return
        if (activeConnections.contains(endpointId)) return

        updateNodeStatus(endpointId, "Connecting...")
        Log.d("HOPAIR_DEBUG", "Requesting direct handshake with node ID: $endpointId")
        connectionsClient.requestConnection(
            userDeviceName,
            endpointId,
            connectionLifecycleCallback
        ).addOnFailureListener { e ->
            if (e is ApiException && e.statusCode == ConnectionsStatusCodes.STATUS_ALREADY_CONNECTED_TO_ENDPOINT) {
                Log.d("HOPAIR_DEBUG", "Handshake safe catch: Already wired.")
                activeConnections.add(endpointId)
                updateNodeStatus(endpointId, "Connected")
            } else {
                Log.e("HOPAIR_DEBUG", "Handshake target unreachable: ${e.message}")
                updateNodeStatus(endpointId, "Active & Available")
            }
        }
    }

    // RESTORED METHOD: Updates the node state tracking layer
    private fun updateNodeStatus(endpointId: String, newStatus: String) {
        _discoveredNodes.value = _discoveredNodes.value.map { node ->
            if (node.endpointId == endpointId) node.copy(status = newStatus) else node
        }
    }

    fun startMeshEngine() {
        val advertisingOptions = AdvertisingOptions.Builder().setStrategy(Strategy.P2P_STAR).build()
        val discoveryOptions = DiscoveryOptions.Builder().setStrategy(Strategy.P2P_STAR).build()

        connectionsClient.startAdvertising(userDeviceName, serviceId, connectionLifecycleCallback, advertisingOptions)
            .addOnSuccessListener {
                Log.d("HOPAIR_DEBUG", "Advertising started successfully! Broadcasting as: $userDeviceName")
            }
            .addOnFailureListener { exception ->
                if (exception is ApiException && exception.statusCode != 8001) {
                    Log.e("HOPAIR_DEBUG", "Advertising FAILED: ${exception.message}")
                }
            }

        connectionsClient.startDiscovery(serviceId, endpointDiscoveryCallback, discoveryOptions)
            .addOnSuccessListener {
                Log.d("HOPAIR_DEBUG", "Discovery started successfully! Listening for beacons...")
            }
            .addOnFailureListener { exception ->
                if (exception is ApiException) {
                    Log.e("HOPAIR_DEBUG", "Discovery FAILED: ${exception.message}")
                }
            }
    }

    fun stopMeshEngine() {
        connectionsClient.stopAdvertising()
        connectionsClient.stopDiscovery()
        connectionsClient.stopAllEndpoints()
        activeConnections.clear()
        _discoveredNodes.value = emptyList()
        _messageLogs.value = emptyList()
    }
}