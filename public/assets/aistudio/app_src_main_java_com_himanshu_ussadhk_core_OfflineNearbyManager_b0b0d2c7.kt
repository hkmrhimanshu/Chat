package com.himanshu.ussadhk.core

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import com.himanshu.ussadhk.domain.model.DirectMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class NearbyPeerInfo(
    val uid: String,
    val permanentId: String,
    val displayName: String,
    val endpointId: String,
    val isConnected: Boolean,
    val scanVisible: Boolean = false
)

object OfflineNearbyManager {
    private const val SERVICE_ID = "com.himanshu.ussadhk.nearby.v1"
    private const val MAX_MESH_HOPS = 25

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _isDiscoverableInScan = MutableStateFlow(false)
    val isDiscoverableInScan: StateFlow<Boolean> = _isDiscoverableInScan.asStateFlow()

    private val _connectedPeerUids = MutableStateFlow<Set<String>>(emptySet())
    val connectedPeerUids: StateFlow<Set<String>> = _connectedPeerUids.asStateFlow()

    private val _nearbyPeers = MutableStateFlow<List<NearbyPeerInfo>>(emptyList())
    val nearbyPeers: StateFlow<List<NearbyPeerInfo>> = _nearbyPeers.asStateFlow()

    private val endpointToPeer = ConcurrentHashMap<String, NearbyPeerInfo>()
    private val uidToEndpoint = ConcurrentHashMap<String, String>()
    private val incomingFilePayloads = ConcurrentHashMap<Long, Payload>()
    private val seenPacketIds: MutableSet<String> = Collections.synchronizedSet(LinkedHashSet())

    private var appContext: Context? = null
    private var myUid: String = ""
    private var myPermanentId: String = ""
    private var myName: String = ""
    private var onIncomingMessage: ((chatId: String, msg: DirectMessage, senderName: String, senderPid: String) -> Unit)? = null

    fun requiredPermissions(): Array<String> {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.NEARBY_WIFI_DEVICES,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            else -> arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    fun hasAllPermissions(context: Context): Boolean {
        return requiredPermissions().all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun isBluetoothEnabled(context: Context): Boolean {
        val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return bm?.adapter?.isEnabled == true
    }

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return LocationManagerCompat.isLocationEnabled(lm)
    }

    fun isWifiEnabled(context: Context): Boolean {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        return wm?.isWifiEnabled == true
    }

    fun isHardwareReady(context: Context): Boolean {
        return hasAllPermissions(context) && isBluetoothEnabled(context) && isLocationEnabled(context)
    }

    fun isPeerConnected(peerUid: String): Boolean {
        return uidToEndpoint.containsKey(peerUid)
    }

    fun hasMeshPath(): Boolean {
        return uidToEndpoint.isNotEmpty()
    }

    fun setScanning(context: Context, enabled: Boolean) {
        _isScanning.value = enabled
        setDiscoverableInScan(context, enabled)
        refreshPeerFlows()
    }

    fun setDiscoverableInScan(context: Context, enabled: Boolean) {
        _isDiscoverableInScan.value = enabled
        if (_isRunning.value && myUid.isNotBlank()) {
            val client = Nearby.getConnectionsClient(context.applicationContext)
            client.stopAdvertising()
            val endpointName = buildEndpointName()
            client.startAdvertising(
                endpointName,
                SERVICE_ID,
                connectionLifecycleCallback,
                AdvertisingOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
            )
        }
    }

    private fun buildEndpointName(): String {
        val vis = if (_isDiscoverableInScan.value) "1" else "0"
        return "${myUid}|${myPermanentId}|${myName.replace("|", " ")}|$vis"
    }

    fun start(
        context: Context,
        uid: String,
        permanentId: String,
        displayName: String,
        onMessage: (chatId: String, msg: DirectMessage, senderName: String, senderPid: String) -> Unit
    ) {
        if (uid.isBlank() || !isHardwareReady(context)) return
        appContext = context.applicationContext
        myUid = uid
        myPermanentId = permanentId
        myName = displayName.ifBlank { "User" }
        onIncomingMessage = onMessage

        if (_isRunning.value) return
        val client = Nearby.getConnectionsClient(context.applicationContext)
        val endpointName = buildEndpointName()

        client.startAdvertising(
            endpointName,
            SERVICE_ID,
            connectionLifecycleCallback,
            AdvertisingOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        )
        client.startDiscovery(
            SERVICE_ID,
            endpointDiscoveryCallback,
            DiscoveryOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        )
        _isRunning.value = true
    }

    fun stop(context: Context) {
        val client = Nearby.getConnectionsClient(context.applicationContext)
        client.stopAdvertising()
        client.stopDiscovery()
        client.stopAllEndpoints()
        endpointToPeer.clear()
        uidToEndpoint.clear()
        incomingFilePayloads.clear()
        _connectedPeerUids.value = emptySet()
        _nearbyPeers.value = emptyList()
        _isScanning.value = false
        _isRunning.value = false
    }

    fun sendOfflineMessage(
        context: Context,
        targetUid: String,
        chatId: String,
        messageType: String,
        messageText: String,
        imageBase64: String,
        msgId: String = "offline_${UUID.randomUUID().toString().take(12)}",
        createdAt: Long = System.currentTimeMillis()
    ): DirectMessage? {
        if (uidToEndpoint.isEmpty()) return null
        // Fail closed: Nearby mesh must never relay plaintext. Until a verified peer-key
        // handshake is available, only authenticated E2EE payloads are accepted here.
        val hasEncryptedContent = (messageText.isBlank() || messageText.startsWith("E2EE:")) &&
            (imageBase64.isBlank() || imageBase64.startsWith("E2EE:"))
        if (!hasEncryptedContent || (messageText.isBlank() && imageBase64.isBlank())) return null
        val expiresAt = createdAt + 24 * 60 * 60 * 1000L
        seenPacketIds.add(msgId)
        val packet = JSONObject().apply {
            put("id", msgId)
            put("chatId", chatId)
            put("targetUid", targetUid)
            put("hopsLeft", MAX_MESH_HOPS)
            put("senderUid", myUid)
            put("senderName", myName)
            put("senderPermanentId", myPermanentId)
            put("messageType", messageType)
            put("messageText", messageText)
            put("imageData", imageBase64)
            put("createdAtMillis", createdAt)
            put("expiresAtMillis", expiresAt)
        }
        val bytes = packet.toString().toByteArray(StandardCharsets.UTF_8)
        val directEndpoint = uidToEndpoint[targetUid]
        if (directEndpoint != null) {
            sendBytesToEndpoint(context, directEndpoint, bytes)
        } else {
            // Multi-hop mesh relay: forward to all connected nearby USSADHK phones
            uidToEndpoint.values.toSet().forEach { epId ->
                sendBytesToEndpoint(context, epId, bytes)
            }
        }

        return DirectMessage(
            id = msgId,
            senderUid = myUid,
            messageType = messageType,
            messageText = messageText,
            imageData = imageBase64,
            isEncrypted = true,
            viewed = false,
            createdAtMillis = createdAt,
            expiresAtMillis = expiresAt
        )
    }

    private fun sendBytesToEndpoint(context: Context, endpointId: String, bytes: ByteArray) {
        val client = Nearby.getConnectionsClient(context.applicationContext)
        if (bytes.size <= 28_000) {
            client.sendPayload(endpointId, Payload.fromBytes(bytes))
        } else {
            val tmpFile = File(context.cacheDir, "nearby_${System.currentTimeMillis()}_${endpointId}.json")
            tmpFile.writeBytes(bytes)
            client.sendPayload(endpointId, Payload.fromFile(tmpFile))
        }
    }

    private fun parseEndpointName(endpointId: String, raw: String, connected: Boolean): NearbyPeerInfo {
        val parts = raw.split("|", limit = 4)
        return NearbyPeerInfo(
            uid = parts.getOrElse(0) { "" },
            permanentId = parts.getOrElse(1) { "" },
            displayName = parts.getOrElse(2) { "User" },
            endpointId = endpointId,
            isConnected = connected,
            scanVisible = parts.getOrElse(3) { "0" } == "1"
        )
    }

    private fun refreshPeerFlows() {
        _connectedPeerUids.value = uidToEndpoint.keys.toSet()
        _nearbyPeers.value = if (_isScanning.value) {
            endpointToPeer.values
                .filter { it.scanVisible && it.uid.isNotBlank() && it.uid != myUid }
                .distinctBy { it.uid }
        } else {
            emptyList()
        }
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            val ctx = appContext ?: return
            val peer = parseEndpointName(endpointId, info.endpointName, connected = false)
            if (peer.uid.isBlank() || peer.uid == myUid) return
            endpointToPeer[endpointId] = peer
            refreshPeerFlows()

            if (!uidToEndpoint.containsKey(peer.uid) && myUid < peer.uid) {
                Nearby.getConnectionsClient(ctx).requestConnection(
                    buildEndpointName(),
                    endpointId,
                    connectionLifecycleCallback
                )
            }
        }

        override fun onEndpointLost(endpointId: String) {
            val existing = endpointToPeer[endpointId]
            if (existing != null && !existing.isConnected) {
                endpointToPeer.remove(endpointId)
                refreshPeerFlows()
            }
        }
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            val ctx = appContext ?: return
            val peer = parseEndpointName(endpointId, info.endpointName, connected = false)
            endpointToPeer[endpointId] = peer
            Nearby.getConnectionsClient(ctx).acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            val peer = endpointToPeer[endpointId] ?: return
            if (result.status.isSuccess && peer.uid.isNotBlank()) {
                endpointToPeer[endpointId] = peer.copy(isConnected = true)
                uidToEndpoint[peer.uid] = endpointId
            } else {
                endpointToPeer.remove(endpointId)
            }
            refreshPeerFlows()
        }

        override fun onDisconnected(endpointId: String) {
            val peer = endpointToPeer.remove(endpointId)
            if (peer != null) {
                uidToEndpoint.remove(peer.uid, endpointId)
            }
            refreshPeerFlows()
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            when (payload.type) {
                Payload.Type.BYTES -> {
                    val bytes = payload.asBytes() ?: return
                    handleIncomingBytes(endpointId, bytes)
                }
                Payload.Type.FILE -> {
                    incomingFilePayloads[payload.id] = payload
                }
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
            if (update.status == PayloadTransferUpdate.Status.SUCCESS) {
                val filePayload = incomingFilePayloads.remove(update.payloadId) ?: return
                val ctx = appContext ?: return
                val bytes = filePayload.asFile()?.asUri()?.let { uri ->
                    ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                } ?: @Suppress("DEPRECATION") filePayload.asFile()?.asJavaFile()?.readBytes()
                if (bytes != null) {
                    handleIncomingBytes(endpointId, bytes)
                }
            } else if (update.status == PayloadTransferUpdate.Status.FAILURE ||
                update.status == PayloadTransferUpdate.Status.CANCELED
            ) {
                incomingFilePayloads.remove(update.payloadId)
            }
        }
    }

    private fun handleIncomingBytes(fromEndpointId: String, bytes: ByteArray) {
        try {
            val ctx = appContext ?: return
            val json = JSONObject(String(bytes, StandardCharsets.UTF_8))
            val msgId = json.optString("id", "")
            if (msgId.isBlank() || !seenPacketIds.add(msgId)) return

            val targetUid = json.optString("targetUid", "")
            val hopsLeft = json.optInt("hopsLeft", 0)
            val senderUid = json.optString("senderUid", "")
            val senderName = json.optString("senderName", "User")
            val senderPid = json.optString("senderPermanentId", "")
            val chatId = json.optString("chatId", "")
            val incomingText = json.optString("messageText", "")
            val incomingImage = json.optString("imageData", "")
            if (senderUid.isBlank() || chatId.isBlank()) return
            if ((incomingText.isNotBlank() && !incomingText.startsWith("E2EE:")) ||
                (incomingImage.isNotBlank() && !incomingImage.startsWith("E2EE:")) ||
                (incomingText.isBlank() && incomingImage.isBlank())) return

            // If meant for another user, silently relay via Mesh without storing locally!
            if (targetUid.isNotBlank() && targetUid != myUid) {
                if (hopsLeft > 0) {
                    json.put("hopsLeft", hopsLeft - 1)
                    val relayBytes = json.toString().toByteArray(StandardCharsets.UTF_8)
                    val directTargetEp = uidToEndpoint[targetUid]
                    if (directTargetEp != null && directTargetEp != fromEndpointId) {
                        sendBytesToEndpoint(ctx, directTargetEp, relayBytes)
                    } else {
                        uidToEndpoint.values.toSet().forEach { epId ->
                            if (epId != fromEndpointId) {
                                sendBytesToEndpoint(ctx, epId, relayBytes)
                            }
                        }
                    }
                }
                return
            }

            // Drop if sender is blocked locally!
            if (senderUid in DmLocalCache.loadBlockedUids(ctx, myUid)) {
                return
            }

            val msg = DirectMessage(
                id = msgId,
                senderUid = senderUid,
                messageType = json.optString("messageType", "TEXT"),
                messageText = incomingText,
                imageData = incomingImage,
                isEncrypted = true,
                viewed = false,
                createdAtMillis = json.optLong("createdAtMillis", System.currentTimeMillis()),
                expiresAtMillis = json.optLong("expiresAtMillis", System.currentTimeMillis() + 24 * 60 * 60 * 1000L)
            )
            onIncomingMessage?.invoke(chatId, msg, senderName, senderPid)
        } catch (_: Exception) {
        }
    }

    fun sendOfflineMediaUri(
        context: Context,
        targetUid: String,
        chatId: String,
        uri: android.net.Uri,
        fileName: String,
        mimeType: String,
        maxViews: Int,
        viewSeconds: Int,
        autoDeleteLabel: String
    ): DirectMessage? {
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull() ?: return null
        val b64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        val metaPrefix = "MEDIA_META|$maxViews|$viewSeconds|$autoDeleteLabel|$fileName|$mimeType|"
        val msgType = when {
            mimeType.startsWith("video/") -> "VIDEO"
            mimeType.startsWith("image/") -> "IMAGE"
            else -> "FILE"
        }
        return sendOfflineMessage(
            context = context,
            targetUid = targetUid,
            chatId = chatId,
            messageType = msgType,
            messageText = metaPrefix,
            imageBase64 = b64
        )
    }

}
