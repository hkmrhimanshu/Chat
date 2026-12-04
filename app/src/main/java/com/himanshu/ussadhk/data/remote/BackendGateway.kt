package com.himanshu.ussadhk.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import com.himanshu.ussadhk.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class BootstrapResponse(
    val status: String,
    val role: String?,
    val permanentId: String?,
    val departmentId: String?,
    val needsRoleSelection: Boolean,
    val serverTimeMillis: Long
)

object PushRefreshBus {
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 32)
    val events: SharedFlow<String> = _events.asSharedFlow()
    fun emit(type: String) {
        _events.tryEmit(type)
    }
}

class BackendGateway(
    private val auth: FirebaseAuth,
    private val functions: FirebaseFunctions
) {
    private val adminServerUrl: String
        get() = BuildConfig.ADMIN_SERVER_URL.trim().trimEnd('/')

    private val useAdminServer: Boolean
        get() = adminServerUrl.isNotEmpty()

    private var cachedIdToken: String? = null
    private var cachedIdTokenExpiryMs: Long = 0L

    private suspend fun getFastIdToken(): String? {
        val now = System.currentTimeMillis()
        val cur = cachedIdToken
        if (!cur.isNullOrBlank() && now < cachedIdTokenExpiryMs) return cur
        val fresh = auth.currentUser?.getIdToken(false)?.await()?.token
        if (!fresh.isNullOrBlank()) {
            cachedIdToken = fresh
            cachedIdTokenExpiryMs = now + 45 * 60_000L
        }
        return fresh
    }

    private val _refreshSignal = MutableSharedFlow<Unit>(extraBufferCapacity = 16)
    val refreshSignal: SharedFlow<Unit> = _refreshSignal.asSharedFlow()

    fun triggerRefresh() {
        _refreshSignal.tryEmit(Unit)
    }

    suspend fun getJson(httpPath: String): JSONObject = requestRaw("GET", httpPath, null)

    suspend fun postJson(httpPath: String, payload: Map<String, Any?> = emptyMap()): JSONObject {
        val res = requestRaw("POST", httpPath, payload)
        _refreshSignal.tryEmit(Unit)
        return res
    }

    suspend fun deleteJson(httpPath: String): JSONObject {
        val res = requestRaw("DELETE", httpPath, null)
        _refreshSignal.tryEmit(Unit)
        return res
    }

    private suspend fun requestRaw(
        method: String,
        httpPath: String,
        payload: Map<String, Any?>?
    ): JSONObject = withContext(Dispatchers.IO) {
        val token = getFastIdToken()
        val url = URL(adminServerUrl + httpPath)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 25_000
            readTimeout = 25_000
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            if (!token.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Connection", "keep-alive")
            }
            if (method == "POST" || method == "PUT") {
                doOutput = true
            }
        }
        if (method == "POST" || method == "PUT") {
            val jsonBody = JSONObject().apply {
                payload?.forEach { (k, v) ->
                    when (v) {
                        is List<*> -> put(k, JSONArray(v))
                        else -> put(k, v)
                    }
                }
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(jsonBody.toString())
            }
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val bodyText = stream?.let { BufferedReader(InputStreamReader(it)).readText() }.orEmpty()
        if (code !in 200..299) {
            val errMsg = runCatching { JSONObject(bodyText).optString("error") }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: "Backend error ($code)"
            error(errMsg)
        }
        if (bodyText.isBlank()) JSONObject() else JSONObject(bodyText)
    }

    suspend fun bootstrapSession(): Result<BootstrapResponse> = runCatching {
        val data = callBackend(
            functionName = "bootstrapSession",
            httpPath = "/api/session/bootstrap",
            payload = emptyMap()
        )
        BootstrapResponse(
            status = data["status"] as? String ?: "NEEDS_ROLE_SELECTION",
            role = data["role"] as? String,
            permanentId = data["permanentId"] as? String,
            departmentId = data["departmentId"] as? String,
            needsRoleSelection = data["needsRoleSelection"] as? Boolean ?: false,
            serverTimeMillis = (data["serverTimeMillis"] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }

    suspend fun registerNormalUser(
        departmentId: String,
        termsAccepted: Boolean = true,
        privacyAccepted: Boolean = true,
        marketingAccepted: Boolean = false
    ): Result<Pair<String, String>> = runCatching {
        val data = callBackend(
            functionName = "registerNormalUser",
            httpPath = "/api/auth/register-normal",
            payload = mapOf(
                "departmentId" to departmentId,
                "termsAccepted" to termsAccepted,
                "privacyAccepted" to privacyAccepted,
                "marketingAccepted" to marketingAccepted,
                "policyVersion" to com.himanshu.ussadhk.core.AppConfig.POLICY_VERSION
            )
        )
        val role = data["role"] as? String ?: "NORMAL_USER"
        val pid = data["permanentId"] as? String ?: ""
        role to pid
    }

    suspend fun registerAdminWithInvitation(
        code: String,
        departmentId: String,
        termsAccepted: Boolean = true,
        privacyAccepted: Boolean = true,
        marketingAccepted: Boolean = false
    ): Result<Pair<String, String>> = runCatching {
        val data = callBackend(
            functionName = "registerAdminWithInvitation",
            httpPath = "/api/auth/register-admin",
            payload = mapOf(
                "inviteCode" to code.trim().uppercase(),
                "code" to code.trim().uppercase(),
                "departmentId" to departmentId,
                "termsAccepted" to termsAccepted,
                "privacyAccepted" to privacyAccepted,
                "marketingAccepted" to marketingAccepted,
                "policyVersion" to com.himanshu.ussadhk.core.AppConfig.POLICY_VERSION
            )
        )
        val role = data["role"] as? String ?: "ADMIN"
        val pid = data["permanentId"] as? String ?: ""
        role to pid
    }

    suspend fun getConsentStatus(): Result<Boolean> = runCatching {
        val resp = getJson("/api/consent/status")
        resp.optBoolean("marketingAccepted", false)
    }

    suspend fun withdrawConsent(scope: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "withdrawConsent",
            httpPath = "/api/consent/withdraw",
            payload = mapOf(
                "scope" to scope,
                "policyVersion" to com.himanshu.ussadhk.core.AppConfig.POLICY_VERSION
            )
        )
    }

    suspend fun deleteUserByOwner(targetUid: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "deleteUserByOwner",
            httpPath = "/api/owner/users/$targetUid/delete",
            payload = mapOf("targetUid" to targetUid)
        )
    }

    suspend fun deleteOwnAccount(): Result<Unit> = runCatching {
        callBackend(
            functionName = "deleteOwnAccount",
            httpPath = "/api/account/delete",
            payload = emptyMap()
        )
    }

    suspend fun updateUserPermanentId(targetUid: String, permanentId: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "updateUserPermanentId",
            httpPath = "/api/owner/users/$targetUid/permanent-id",
            payload = mapOf("permanentId" to permanentId.trim().uppercase())
        )
    }

    suspend fun saveStartupPopup(
        enabled: Boolean,
        message: String,
        imageBase64: String,
        linkUrl: String,
        linkLabel: String
    ): Result<Unit> = runCatching {
        callBackend(
            functionName = "saveStartupPopup",
            httpPath = "/api/owner/startup-popup",
            payload = mapOf(
                "enabled" to enabled,
                "message" to message.trim(),
                "imageBase64" to imageBase64,
                "linkUrl" to linkUrl.trim(),
                "linkLabel" to linkLabel.trim()
            )
        )
    }

    suspend fun publishAppUpdate(
        enabled: Boolean,
        latestVersion: String,
        downloadUrl: String,
        forceUpdate: Boolean = false
    ): Result<Unit> = runCatching {
        callBackend(
            functionName = "publishAppUpdate",
            httpPath = "/api/owner/app-update",
            payload = mapOf(
                "enabled" to enabled,
                "latestVersion" to latestVersion.trim(),
                "downloadUrl" to downloadUrl.trim(),
                "forceUpdate" to forceUpdate
            )
        )
    }

    suspend fun createDepartment(name: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "createDepartment",
            httpPath = "/api/owner/departments",
            payload = mapOf("name" to name.trim())
        )
    }

    suspend fun renameDepartment(deptId: String, name: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "renameDepartment",
            httpPath = "/api/owner/departments/$deptId/rename",
            payload = mapOf("name" to name.trim())
        )
    }

    suspend fun deleteDepartment(deptId: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "deleteDepartment",
            httpPath = "/api/owner/departments/$deptId/delete",
            payload = emptyMap()
        )
    }

    suspend fun changeUserDepartment(targetUid: String, departmentId: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "changeUserDepartment",
            httpPath = "/api/owner/users/$targetUid/department",
            payload = mapOf("departmentId" to departmentId)
        )
    }

    suspend fun createAdminInvitation(expiresInHours: Int = 72): Result<Pair<String, Long>> = runCatching {
        val data = callBackend(
            functionName = "createAdminInvitation",
            httpPath = "/api/owner/invitations",
            payload = mapOf("expiresInHours" to expiresInHours)
        )
        val code = data["code"] as? String ?: error("Missing invitation code")
        val expiresAt = (data["expiresAtMillis"] as? Number)?.toLong() ?: 0L
        code to expiresAt
    }

    suspend fun revokeAdminInvitation(code: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "revokeAdminInvitation",
            httpPath = "/api/owner/invitations/${code.trim().uppercase()}/revoke",
            payload = mapOf("code" to code.trim().uppercase())
        )
    }

    suspend fun updateUserRole(targetUid: String, newRole: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "updateUserRole",
            httpPath = "/api/owner/users/$targetUid/role",
            payload = mapOf("targetUid" to targetUid, "newRole" to newRole)
        )
    }

    suspend fun setAdminVerification(targetUid: String, verified: Boolean): Result<Unit> = runCatching {
        callBackend(
            functionName = "setAdminVerification",
            httpPath = "/api/owner/users/$targetUid/verify",
            payload = mapOf("targetUid" to targetUid, "verified" to verified)
        )
    }

    suspend fun banUser(
        targetUid: String,
        permanent: Boolean,
        durationMinutes: Long,
        reason: String
    ): Result<Unit> = runCatching {
        callBackend(
            functionName = "banUser",
            httpPath = "/api/owner/users/$targetUid/ban",
            payload = mapOf(
                "targetUid" to targetUid,
                "permanent" to permanent,
                "durationMinutes" to durationMinutes,
                "reason" to reason
            )
        )
    }

    suspend fun unbanUser(targetUid: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "unbanUser",
            httpPath = "/api/owner/users/$targetUid/unban",
            payload = mapOf("targetUid" to targetUid)
        )
    }

    suspend fun submitRoleRequest(message: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "submitRoleRequest",
            httpPath = "/api/requests",
            payload = mapOf("message" to message.trim())
        )
    }

    suspend fun reviewRoleRequest(requestId: String, decision: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "reviewRoleRequest",
            httpPath = "/api/owner/requests/$requestId/review",
            payload = mapOf("decision" to decision)
        )
    }

    suspend fun deleteAppeal(appealId: String): Result<Unit> = runCatching {
        callBackend("deleteAppeal", "/api/owner/appeals/$appealId/delete", emptyMap())
    }

    suspend fun clearReviewedAppeals(): Result<Unit> = runCatching {
        callBackend("clearReviewedAppeals", "/api/owner/appeals/clear-reviewed", emptyMap())
    }

    suspend fun deleteInactiveBan(uid: String): Result<Unit> = runCatching {
        callBackend("deleteInactiveBan", "/api/owner/bans/$uid/delete", emptyMap())
    }

    suspend fun deleteAuditLogs(ids: List<String>, deleteAll: Boolean): Result<Unit> = runCatching {
        callBackend(
            "deleteAuditLogs",
            "/api/owner/audit-logs/delete",
            mapOf("ids" to ids, "deleteAll" to deleteAll)
        )
    }

    suspend fun searchDmRecipient(permanentId: String): Result<Map<String, Any?>> = runCatching {
        callBackend(
            "searchDmRecipient",
            "/api/dm/search",
            mapOf("permanentId" to permanentId.trim().uppercase())
        )
    }

    suspend fun uploadMediaChunk(mediaId: String, chunkIdx: Int, totalChunks: Int, data: String): Result<Unit> = runCatching {
        callBackend(
            "uploadMediaChunk",
            "/api/media/chunk",
            mapOf(
                "mediaId" to mediaId,
                "chunkIdx" to chunkIdx,
                "totalChunks" to totalChunks,
                "data" to data
            )
        )
    }

    suspend fun downloadMediaFull(mediaId: String): Result<String> = runCatching {
        val res = callBackend("downloadMediaFull", "/api/media/get", mapOf("mediaId" to mediaId))
        res["data"] as? String ?: ""
    }

    suspend fun sendDirectMessage(
        targetUid: String,
        messageType: String,
        messageText: String,
        imageData: String,
        isEncrypted: Boolean
    ): Result<String> = runCatching {
        val res = callBackend(
            "sendDirectMessage",
            "/api/dm/send",
            mapOf(
                "targetUid" to targetUid,
                "messageType" to messageType,
                "messageText" to messageText.trim(),
                "imageData" to imageData,
                "isEncrypted" to isEncrypted
            )
        )
        res["chatId"] as? String ?: ""
    }

    suspend fun deleteDirectMessage(chatId: String, msgId: String): Result<Unit> = runCatching {
        callBackend("deleteDirectMessage", "/api/dm/$chatId/messages/$msgId/delete", emptyMap())
    }
    suspend fun reactDirectMessage(chatId: String, msgId: String, emoji: String): Result<Unit> = runCatching {
        callBackend("reactDirectMessage", "/api/dm/$chatId/messages/$msgId/react", mapOf("emoji" to emoji))
    }
    suspend fun updateOwnPermanentId(permanentId: String): Result<Unit> = runCatching {
        callBackend("updateOwnPermanentId", "/api/user/permanent-id", mapOf("permanentId" to permanentId.trim().uppercase()))
    }
    suspend fun editDirectMessage(chatId: String, msgId: String, messageText: String, isEncrypted: Boolean): Result<Unit> = runCatching {
        callBackend("editDirectMessage", "/api/dm/$chatId/messages/$msgId/edit", mapOf("messageText" to messageText, "isEncrypted" to isEncrypted))
    }

    suspend fun updatePresence(online: Boolean, hideOnline: Boolean? = null): Result<Unit> = runCatching {
        val map = mutableMapOf<String, Any?>("online" to online)
        if (hideOnline != null) map["hideOnline"] = hideOnline
        callBackend("updatePresence", "/api/presence/update", map)
    }

    suspend fun markDmDelivered(chatId: String, msgIds: List<String>): Result<Unit> = runCatching {
        if (msgIds.isEmpty()) return@runCatching
        callBackend("markDmDelivered", "/api/dm/$chatId/delivered", mapOf("msgIds" to msgIds))
    }

    suspend fun markDmRead(chatId: String, msgIds: List<String>): Result<Unit> = runCatching {
        if (msgIds.isEmpty()) return@runCatching
        callBackend("markDmRead", "/api/dm/$chatId/read", mapOf("msgIds" to msgIds))
    }

    suspend fun markDmPhotoViewed(chatId: String, msgId: String): Result<Unit> = runCatching {
        callBackend("markDmPhotoViewed", "/api/dm/$chatId/messages/$msgId/viewed", emptyMap())
    }

    suspend fun deleteDirectChat(chatId: String): Result<Unit> = runCatching {
        callBackend("deleteDirectChat", "/api/dm/$chatId/delete", emptyMap())
    }

    suspend fun setDmMuted(chatId: String, muted: Boolean): Result<Unit> = runCatching {
        callBackend("setDmMuted", "/api/dm/$chatId/mute", mapOf("muted" to muted))
    }

    suspend fun setDmBlocked(chatId: String, blocked: Boolean): Result<Unit> = runCatching {
        callBackend("setDmBlocked", "/api/dm/$chatId/block", mapOf("blocked" to blocked))
    }

    suspend fun setDmReplyPermission(chatId: String, allowed: Boolean): Result<Unit> = runCatching {
        callBackend(
            "setDmReplyPermission",
            "/api/dm/$chatId/reply-permission",
            mapOf("allowed" to allowed)
        )
    }

    suspend fun submitAppeal(message: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "submitAppeal",
            httpPath = "/api/appeals",
            payload = mapOf("message" to message)
        )
    }

    suspend fun reviewAppeal(appealId: String, decision: String, ownerNote: String): Result<Unit> = runCatching {
        callBackend(
            functionName = "reviewAppeal",
            httpPath = "/api/owner/appeals/$appealId/review",
            payload = mapOf(
                "appealId" to appealId,
                "decision" to decision,
                "ownerNote" to ownerNote
            )
        )
    }

    suspend fun getPollVoters(pollId: String): Result<List<com.himanshu.ussadhk.domain.model.PollVoter>> = runCatching {
        val resp = getJson("/api/polls/$pollId/voters")
        val arr = resp.optJSONArray("voters") ?: org.json.JSONArray()
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            com.himanshu.ussadhk.domain.model.PollVoter(
                uid = o.optString("uid"),
                voterName = o.optString("voterName", "User"),
                permanentId = o.optString("permanentId", ""),
                votedAtMillis = o.optLong("votedAtMillis", 0L)
            )
        }
    }

    suspend fun confirmPollVote(pollId: String, optionIndex: Int): Result<Unit> = runCatching {
        callBackend(
            functionName = "confirmPollVote",
            httpPath = "/api/polls/$pollId/vote",
            payload = mapOf("pollId" to pollId, "optionIndex" to optionIndex)
        )
    }

    suspend fun notifyBroadcast(
        title: String,
        body: String,
        targetScope: String,
        targetDepartmentIds: List<String>,
        broadcastId: String? = null
    ): Result<Unit> = runCatching {
        callBackend(
            functionName = "notifyBroadcast",
            httpPath = "/api/notify/broadcast",
            payload = mapOf(
                "title" to title,
                "body" to body,
                "targetScope" to targetScope,
                "targetDepartmentIds" to targetDepartmentIds,
                "broadcastId" to broadcastId
            )
        )
    }

    suspend fun notifyPoll(
        title: String,
        body: String,
        type: String = "POLL_NEW",
        departmentId: String = "ALL",
        pollId: String? = null
    ): Result<Unit> = runCatching {
        callBackend(
            functionName = "notifyPoll",
            httpPath = "/api/notify/poll",
            payload = mapOf(
                "title" to title,
                "body" to body,
                "type" to type,
                "departmentId" to departmentId,
                "pollId" to pollId
            )
        )
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun callBackend(
        functionName: String,
        httpPath: String,
        payload: Map<String, Any?>
    ): Map<String, Any?> {
        if (useAdminServer) {
            val res = postJsonWithAuth(adminServerUrl + httpPath, payload)
            _refreshSignal.tryEmit(Unit)
            return res
        }
        val result = functions
            .getHttpsCallable(functionName)
            .call(payload)
            .await()
        return (result.data as? Map<String, Any?>) ?: emptyMap()
    }

    private suspend fun postJsonWithAuth(
        urlString: String,
        payload: Map<String, Any?>
    ): Map<String, Any?> = withContext(Dispatchers.IO) {
        val token = getFastIdToken() ?: error("Not authenticated")
        val url = URL(urlString)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 65_000
            readTimeout = 65_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Connection", "keep-alive")
        }
        val jsonBody = JSONObject().apply {
            payload.forEach { (k, v) ->
                when (v) {
                    is List<*> -> put(k, JSONArray(v))
                    else -> put(k, v)
                }
            }
        }
        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
            writer.write(jsonBody.toString())
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val bodyText = stream?.let { BufferedReader(InputStreamReader(it)).readText() }.orEmpty()
        if (code !in 200..299) {
            val errMsg = runCatching { JSONObject(bodyText).optString("error") }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: "Backend error ($code)"
            error(errMsg)
        }
        val json = if (bodyText.isBlank()) JSONObject() else JSONObject(bodyText)
        json.keys().asSequence().associateWith { key -> json.opt(key) }
    }
}
