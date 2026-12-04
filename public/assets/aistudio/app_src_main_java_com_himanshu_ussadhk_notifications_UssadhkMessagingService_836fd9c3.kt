package com.himanshu.ussadhk.notifications

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.functions.FirebaseFunctions
import com.himanshu.ussadhk.BuildConfig
import com.himanshu.ussadhk.core.AppConfig
import com.himanshu.ussadhk.data.remote.PushRefreshBus
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class UssadhkMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection("deviceTokens")
            .document(uid)
            .set(
                mapOf(
                    "uid" to uid,
                    "fcmToken" to token,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid
        val senderUid = message.data["senderUid"]
        // Never notify the sender on their own device
        if (!senderUid.isNullOrBlank() && senderUid == currentUid) {
            return
        }

        val type = message.data["type"] ?: "BROADCAST"
        PushRefreshBus.emit(type)
        if (type == "APP_UPDATE") {
            val latestVer = message.data["latestVersion"] ?: ""
            if (!AppConfig.isUpdateNewer(BuildConfig.VERSION_NAME, latestVer)) {
                return
            }
        }
        val targetId = message.data["targetId"]
        if (type == "DIRECT_MESSAGE" && !targetId.isNullOrBlank() && targetId == NotificationHelper.activeDmChatId) {
            return
        }
        val senderRole = message.data["senderRole"] ?: ""
        val verified = message.data["verified"] == "true"
        val dedupKey = message.messageId ?: "${type}_${targetId ?: System.currentTimeMillis()}"

        val channelId = when {
            type.startsWith("POLL") -> NotificationHelper.CHANNEL_POLLS
            type == "APPEAL_DECISION" -> NotificationHelper.CHANNEL_ACCOUNT
            else -> NotificationHelper.CHANNEL_BROADCASTS
        }

        val title = message.data["title"] ?: message.notification?.title ?: "USSADHK"
        val body = message.data["body"] ?: message.notification?.body ?: ""
        if (type == "DIRECT_MESSAGE" && !targetId.isNullOrBlank()) {
            val msgId = message.data["msgId"] ?: ""
            markDirectDeliveredInBackground(targetId, msgId)
        }
        if (body.isNotBlank()) {
            NotificationHelper.showNotification(
                context = applicationContext,
                channelId = channelId,
                title = title,
                body = body,
                senderRole = senderRole,
                verified = verified,
                navType = type,
                targetId = targetId,
                dedupKey = dedupKey
            )
        }
    }
}


private object DirectReceiptDispatcher {
    private val executor = Executors.newSingleThreadExecutor()
    private val http = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    fun markDelivered(chatId: String, msgId: String) {
        if (chatId.isBlank() || msgId.isBlank()) return
        executor.execute {
            val baseUrl = BuildConfig.ADMIN_SERVER_URL.trim().trimEnd('/')
            if (baseUrl.isNotBlank()) {
                runCatching {
                    val user = FirebaseAuth.getInstance().currentUser ?: return@runCatching
                    val idToken = com.google.android.gms.tasks.Tasks.await(user.getIdToken(false)).token
                        ?: return@runCatching
                    val bodyJson = "{\"msgIds\":[\"$msgId\"]}".toRequestBody("application/json".toMediaType())
                    val req = Request.Builder()
                        .url("$baseUrl/api/dm/$chatId/delivered")
                        .addHeader("Authorization", "Bearer $idToken")
                        .post(bodyJson)
                        .build()
                    http.newCall(req).execute().use { response ->
                        if (!response.isSuccessful) error("Delivery receipt failed: ${response.code}")
                    }
                }
            } else {
                // Firebase-only deployments must still acknowledge delivery; previously this
                // attempted a relative URL and silently failed, leaving the sender's tick stale.
                runCatching {
                    com.google.android.gms.tasks.Tasks.await(
                        FirebaseFunctions.getInstance().getHttpsCallable("markDmDelivered")
                            .call(mapOf("chatId" to chatId, "msgIds" to listOf(msgId)))
                    )
                }
            }
        }
    }
}

private fun markDirectDeliveredInBackground(chatId: String, msgId: String) {
    DirectReceiptDispatcher.markDelivered(chatId, msgId)
}
