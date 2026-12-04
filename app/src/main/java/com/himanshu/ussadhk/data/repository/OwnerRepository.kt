package com.himanshu.ussadhk.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.himanshu.ussadhk.core.AppConfig
import com.himanshu.ussadhk.data.remote.BackendGateway
import com.himanshu.ussadhk.domain.model.AdminDirectMessage
import com.himanshu.ussadhk.domain.model.AdminInvitation
import com.himanshu.ussadhk.domain.model.AppUpdateConfig
import com.himanshu.ussadhk.domain.model.AppealRecord
import com.himanshu.ussadhk.domain.model.AppealStatus
import com.himanshu.ussadhk.domain.model.AuditLogEntry
import com.himanshu.ussadhk.domain.model.BanRecord
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.domain.model.DirectChat
import com.himanshu.ussadhk.domain.model.DirectMessage
import com.himanshu.ussadhk.domain.model.DmRecipient
import com.himanshu.ussadhk.domain.model.InvitationStatus
import com.himanshu.ussadhk.domain.model.NotificationItem
import com.himanshu.ussadhk.domain.model.RoleRequest
import com.himanshu.ussadhk.domain.model.RoleRequestStatus
import com.himanshu.ussadhk.domain.model.StartupPopupConfig
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class OwnerRepository(
    private val db: FirebaseFirestore,
    private val backend: BackendGateway
) {
    fun observeDepartments(): Flow<List<Department>> = callbackFlow {
        val reg = db.collection("departments")
            .orderBy("order", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { d ->
                    Department(
                        id = d.id,
                        name = d.getString("name") ?: d.id,
                        order = (d.getLong("order") ?: 0L).toInt()
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun loadDepartments(): Result<List<Department>> = runCatching {
        val snap = db.collection("departments").orderBy("order", Query.Direction.ASCENDING).get().await()
        snap.documents.map { d ->
            Department(
                id = d.id,
                name = d.getString("name") ?: d.id,
                order = (d.getLong("order") ?: 0L).toInt()
            )
        }
    }

    fun observeAdminDirectMessages(): Flow<List<AdminDirectMessage>> = callbackFlow {
        val reg = db.collection("adminMessages")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { d ->
                    AdminDirectMessage(
                        id = d.id,
                        senderUid = d.getString("senderUid") ?: "",
                        senderName = d.getString("senderName") ?: "Admin",
                        senderPermanentId = d.getString("senderPermanentId") ?: "",
                        messageText = d.getString("messageText") ?: "",
                        createdAtMillis = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun sendAdminDirectMessage(sender: UserAccount, text: String): Result<Unit> = runCatching {
        db.collection("adminMessages").add(
            mapOf(
                "senderUid" to sender.uid,
                "senderName" to sender.displayName,
                "senderPermanentId" to sender.permanentId,
                "messageText" to text.trim(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    fun observeUsers(limit: Long = 100): Flow<List<UserAccount>> = callbackFlow {
        val reg = db.collection("users")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { d ->
                    val data = d.data.orEmpty()
                    UserAccount(
                        uid = d.id,
                        email = data["email"] as? String ?: "",
                        displayName = data["displayName"] as? String ?: "",
                        photoUrl = data["photoUrl"] as? String ?: "",
                        permanentId = data["permanentId"] as? String ?: "",
                        role = UserRole.fromString(data["role"] as? String) ?: UserRole.NORMAL_USER,
                        departmentId = data["departmentId"] as? String ?: AppConfig.DEFAULT_DEPT_ID,
                        verified = data["verified"] as? Boolean ?: false,
                        createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L,
                        updatedAtMillis = (data["updatedAt"] as? Timestamp)?.toDate()?.time ?: 0L
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeInvitations(): Flow<List<AdminInvitation>> = callbackFlow {
        val reg = db.collection("invitations")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { d ->
                    val data = d.data.orEmpty()
                    AdminInvitation(
                        code = d.id,
                        status = InvitationStatus.fromString(data["status"] as? String),
                        createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L,
                        expiresAtMillis = (data["expiresAt"] as? Timestamp)?.toDate()?.time ?: 0L,
                        usedByEmail = data["usedByEmail"] as? String,
                        usedByPermanentId = data["usedByPermanentId"] as? String,
                        usedAtMillis = (data["usedAt"] as? Timestamp)?.toDate()?.time
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeBans(): Flow<List<BanRecord>> = callbackFlow {
        val reg = db.collection("bans")
            .orderBy("bannedAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { d ->
                    val data = d.data.orEmpty()
                    BanRecord(
                        uid = d.id,
                        permanentId = data["permanentId"] as? String ?: "",
                        active = data["active"] as? Boolean ?: false,
                        permanent = data["permanent"] as? Boolean ?: false,
                        reason = data["reason"] as? String ?: "",
                        bannedByUid = data["bannedByUid"] as? String ?: "",
                        bannedAtMillis = (data["bannedAt"] as? Timestamp)?.toDate()?.time ?: 0L,
                        expiresAtMillis = (data["expiresAt"] as? Timestamp)?.toDate()?.time
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAppeals(): Flow<List<AppealRecord>> = callbackFlow {
        val reg = db.collection("appeals")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { d ->
                    val data = d.data.orEmpty()
                    AppealRecord(
                        id = d.id,
                        uid = data["uid"] as? String ?: "",
                        permanentId = data["permanentId"] as? String ?: "",
                        displayName = data["displayName"] as? String ?: "",
                        message = data["message"] as? String ?: "",
                        status = AppealStatus.fromString(data["status"] as? String),
                        ownerNote = data["ownerNote"] as? String ?: "",
                        createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L,
                        reviewedAtMillis = (data["reviewedAt"] as? Timestamp)?.toDate()?.time
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAuditLogs(): Flow<List<AuditLogEntry>> = callbackFlow {
        val reg = db.collection("auditLogs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { d ->
                    val data = d.data.orEmpty()
                    @Suppress("UNCHECKED_CAST")
                    val rawDetails = data["details"] as? Map<String, Any?> ?: emptyMap()
                    AuditLogEntry(
                        id = d.id,
                        actorUid = data["actorUid"] as? String ?: "",
                        actorRole = data["actorRole"] as? String ?: "",
                        action = data["action"] as? String ?: "",
                        targetUid = data["targetUid"] as? String,
                        details = rawDetails.mapValues { it.value?.toString() ?: "" },
                        createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeNotifications(user: UserAccount): Flow<List<NotificationItem>> = callbackFlow {
        var broadcastItems = emptyList<NotificationItem>()
        var pollItems = emptyList<NotificationItem>()

        fun emitMerged() {
            trySend((broadcastItems + pollItems).sortedByDescending { it.createdAtMillis }.take(40))
        }

        val bcReg = db.collection("broadcasts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                broadcastItems = snap.documents.mapNotNull { d ->
                    val data = d.data ?: return@mapNotNull null
                    val depts = (data["targetDepartmentIds"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    val scope = data["targetScope"] as? String ?: "ALL"
                    if (user.role != UserRole.OWNER && scope != "ALL" && user.departmentId !in depts) return@mapNotNull null
                    NotificationItem(
                        id = "bc_${d.id}",
                        title = data["senderDisplayName"] as? String ?: "Broadcast",
                        body = data["messageText"] as? String ?: "",
                        type = "BROADCAST",
                        createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L
                    )
                }
                emitMerged()
            }

        val pollReg = db.collection("polls")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(15)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                pollItems = snap.documents.mapNotNull { d ->
                    val data = d.data ?: return@mapNotNull null
                    val scope = data["targetScope"] as? String ?: "ALL"
                    val dept = data["departmentId"] as? String ?: "ALL"
                    if (user.role != UserRole.OWNER && scope != "ALL" && dept != user.departmentId) return@mapNotNull null
                    NotificationItem(
                        id = "poll_${d.id}",
                        title = "Poll",
                        body = data["question"] as? String ?: "",
                        type = "POLL",
                        createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L
                    )
                }
                emitMerged()
            }

        awaitClose {
            bcReg.remove()
            pollReg.remove()
        }
    }

    suspend fun searchByPermanentId(permanentId: String): Result<UserAccount?> = runCatching {
        val clean = permanentId.trim().uppercase()
        val snap = db.collection("users").whereEqualTo("permanentId", clean).limit(1).get().await()
        val d = snap.documents.firstOrNull() ?: return@runCatching null
        val data = d.data.orEmpty()
        UserAccount(
            uid = d.id,
            email = data["email"] as? String ?: "",
            displayName = data["displayName"] as? String ?: "",
            photoUrl = data["photoUrl"] as? String ?: "",
            permanentId = data["permanentId"] as? String ?: "",
            role = UserRole.fromString(data["role"] as? String) ?: UserRole.NORMAL_USER,
            departmentId = data["departmentId"] as? String ?: AppConfig.DEFAULT_DEPT_ID,
            verified = data["verified"] as? Boolean ?: false,
            createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L,
            updatedAtMillis = (data["updatedAt"] as? Timestamp)?.toDate()?.time ?: 0L
        )
    }

    suspend fun loadAppealsForUser(uid: String): Result<List<AppealRecord>> = runCatching {
        val snap = db.collection("appeals")
            .whereEqualTo("uid", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .get().await()
        snap.documents.map { d ->
            val data = d.data.orEmpty()
            AppealRecord(
                id = d.id,
                uid = data["uid"] as? String ?: "",
                permanentId = data["permanentId"] as? String ?: "",
                displayName = data["displayName"] as? String ?: "",
                message = data["message"] as? String ?: "",
                status = AppealStatus.fromString(data["status"] as? String),
                ownerNote = data["ownerNote"] as? String ?: "",
                createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L,
                reviewedAtMillis = (data["reviewedAt"] as? Timestamp)?.toDate()?.time
            )
        }
    }

    fun observeStartupPopup(): Flow<StartupPopupConfig> = callbackFlow {
        val reg = db.collection("appConfig").document("startupPopup")
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null || !snap.exists()) return@addSnapshotListener
                val d = snap.data.orEmpty()
                trySend(
                    StartupPopupConfig(
                        enabled = d["enabled"] as? Boolean ?: false,
                        message = d["message"] as? String ?: "",
                        imageBase64 = d["imageBase64"] as? String ?: "",
                        linkUrl = d["linkUrl"] as? String ?: "",
                        linkLabel = d["linkLabel"] as? String ?: "Open Link"
                    )
                )
            }
        awaitClose { reg.remove() }
    }

    fun observeAppUpdate(): Flow<AppUpdateConfig> = callbackFlow {
        val reg = db.collection("appConfig").document("appUpdate")
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null || !snap.exists()) return@addSnapshotListener
                val d = snap.data.orEmpty()
                trySend(
                    AppUpdateConfig(
                        enabled = d["enabled"] as? Boolean ?: false,
                        latestVersion = d["latestVersion"] as? String ?: "",
                        downloadUrl = d["downloadUrl"] as? String ?: "",
                        forceUpdate = d["forceUpdate"] as? Boolean ?: false
                    )
                )
            }
        awaitClose { reg.remove() }
    }

    suspend fun saveStartupPopup(
        enabled: Boolean,
        message: String,
        imageBase64: String,
        linkUrl: String,
        linkLabel: String
    ) = backend.saveStartupPopup(enabled, message, imageBase64, linkUrl, linkLabel)

    suspend fun publishAppUpdate(enabled: Boolean, latestVersion: String, downloadUrl: String, forceUpdate: Boolean = false) =
        backend.publishAppUpdate(enabled, latestVersion, downloadUrl, forceUpdate)

    suspend fun createDepartment(name: String) = backend.createDepartment(name)
    suspend fun renameDepartment(deptId: String, name: String) = backend.renameDepartment(deptId, name)
    suspend fun deleteDepartment(deptId: String) = backend.deleteDepartment(deptId)
    suspend fun changeUserDepartment(targetUid: String, departmentId: String) = backend.changeUserDepartment(targetUid, departmentId)
    suspend fun updateUserPermanentId(targetUid: String, permanentId: String) = backend.updateUserPermanentId(targetUid, permanentId)
    suspend fun deleteUserByOwner(targetUid: String) = backend.deleteUserByOwner(targetUid)
    suspend fun createInvitation(expiresInHours: Int = 72) = backend.createAdminInvitation(expiresInHours)
    suspend fun revokeInvitation(code: String) = backend.revokeAdminInvitation(code)
    suspend fun updateUserRole(targetUid: String, newRole: UserRole) = backend.updateUserRole(targetUid, newRole.name)
    suspend fun setAdminVerification(targetUid: String, verified: Boolean) = backend.setAdminVerification(targetUid, verified)
    suspend fun banUser(targetUid: String, permanent: Boolean, durationMinutes: Long, reason: String) =
        backend.banUser(targetUid, permanent, durationMinutes, reason)
    suspend fun unbanUser(targetUid: String) = backend.unbanUser(targetUid)

    fun observeMyRoleRequests(uid: String): Flow<List<RoleRequest>> = callbackFlow {
        val reg = db.collection("roleRequests")
            .whereEqualTo("uid", uid)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                trySend(snap.documents.map { docToRoleRequest(it.id, it.data.orEmpty()) })
            }
        awaitClose { reg.remove() }
    }

    fun observeAllRoleRequests(): Flow<List<RoleRequest>> = callbackFlow {
        val reg = db.collection("roleRequests")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                trySend(snap.documents.map { docToRoleRequest(it.id, it.data.orEmpty()) })
            }
        awaitClose { reg.remove() }
    }

    private fun docToRoleRequest(id: String, d: Map<String, Any?>): RoleRequest = RoleRequest(
        id = id,
        uid = d["uid"] as? String ?: "",
        displayName = d["displayName"] as? String ?: "User",
        permanentId = d["permanentId"] as? String ?: "",
        message = d["message"] as? String ?: "",
        status = RoleRequestStatus.fromString(d["status"] as? String),
        createdAtMillis = (d["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L
    )

    suspend fun submitRoleRequest(message: String) = backend.submitRoleRequest(message)
    suspend fun reviewRoleRequest(requestId: String, accepted: Boolean) =
        backend.reviewRoleRequest(requestId, if (accepted) "ACCEPTED" else "REJECTED")

    fun observeMyAdminDirectMessages(uid: String): Flow<List<AdminDirectMessage>> = callbackFlow {
        val reg = db.collection("adminMessages")
            .whereEqualTo("senderUid", uid)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { d ->
                    AdminDirectMessage(
                        id = d.id,
                        senderUid = d.getString("senderUid") ?: "",
                        senderName = d.getString("senderName") ?: "Admin",
                        senderPermanentId = d.getString("senderPermanentId") ?: "",
                        messageText = d.getString("messageText") ?: "",
                        createdAtMillis = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    )
                }.sortedByDescending { it.createdAtMillis }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun deleteAdminDirectMessage(msgId: String): Result<Unit> = runCatching {
        db.collection("adminMessages").document(msgId).delete().await()
    }

    fun observeDirectChats(uid: String): Flow<List<DirectChat>> = callbackFlow {
        val reg = db.collection("directChats")
            .whereArrayContains("participants", uid)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { d ->
                    val data = d.data.orEmpty()
                    @Suppress("UNCHECKED_CAST")
                    DirectChat(
                        id = d.id,
                        participants = (data["participants"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        ownerUid = data["ownerUid"] as? String,
                        ownerReplyAllowed = data["ownerReplyAllowed"] as? Boolean ?: true,
                        participantNames = (data["participantNames"] as? Map<String, Any?>)?.mapValues { it.value?.toString() ?: "" } ?: emptyMap(),
                        participantIds = (data["participantIds"] as? Map<String, Any?>)?.mapValues { it.value?.toString() ?: "" } ?: emptyMap(),
                        participantRoles = (data["participantRoles"] as? Map<String, Any?>)?.mapValues { it.value?.toString() ?: "" } ?: emptyMap(),
                        participantVerified = (data["participantVerified"] as? Map<String, Any?>)?.mapValues { it.value as? Boolean ?: false } ?: emptyMap(),
                        mutedBy = (data["mutedBy"] as? Map<String, Any?>)?.mapValues { it.value as? Boolean ?: false } ?: emptyMap(),
                        blockedBy = (data["blockedBy"] as? Map<String, Any?>)?.mapValues { it.value as? Boolean ?: false } ?: emptyMap(),
                        hiddenBefore = (data["hiddenBefore"] as? Map<String, Any?>)?.mapValues { (it.value as? Number)?.toLong() ?: 0L } ?: emptyMap(),
                        lastMessagePreview = data["lastMessagePreview"] as? String ?: "",
                        lastUpdatedAtMillis = (data["lastUpdatedAt"] as? Timestamp)?.toDate()?.time ?: 0L
                    )
                }.sortedByDescending { it.lastUpdatedAtMillis }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeDirectMessages(chatId: String): Flow<List<DirectMessage>> = callbackFlow {
        val reg = db.collection("directChats").document(chatId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val now = System.currentTimeMillis()
                val list = snap.documents.mapNotNull { d ->
                    val data = d.data ?: return@mapNotNull null
                    val expiresAt = (data["expiresAt"] as? Timestamp)?.toDate()?.time ?: Long.MAX_VALUE
                    if (expiresAt <= now) return@mapNotNull null
                    DirectMessage(
                        id = d.id,
                        senderUid = data["senderUid"] as? String ?: "",
                        messageType = data["messageType"] as? String ?: "TEXT",
                        messageText = data["messageText"] as? String ?: "",
                        imageData = data["imageData"] as? String ?: "",
                        isEncrypted = data["isEncrypted"] as? Boolean ?: false,
                        viewed = data["viewed"] as? Boolean ?: false,
                        delivered = data["delivered"] as? Boolean ?: false,
                        read = data["read"] as? Boolean ?: false,
                        createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time ?: now,
                        expiresAtMillis = expiresAt,
                        reactions = (data["reactions"] as? Map<*, *>)?.entries?.mapNotNull { (k, v) -> if (k is String && v is String) k to v else null }?.toMap() ?: emptyMap(),
                        deleted = data["deleted"] as? Boolean ?: false
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun fetchUserPublicKey(uid: String): String {
        return runCatching {
            db.collection("users").document(uid).get().await().getString("publicKey") ?: ""
        }.getOrDefault("")
    }

    suspend fun searchDmRecipient(permanentId: String): Result<DmRecipient> = runCatching {
        val data = backend.searchDmRecipient(permanentId).getOrThrow()
        DmRecipient(
            uid = data["uid"] as? String ?: "",
            displayName = data["displayName"] as? String ?: "User",
            permanentId = data["permanentId"] as? String ?: "",
            role = UserRole.fromString(data["role"] as? String) ?: UserRole.NORMAL_USER,
            verified = data["verified"] as? Boolean ?: false
        )
    }

    suspend fun uploadMediaChunk(mediaId: String, chunkIdx: Int, totalChunks: Int, data: String): Result<Unit> =
        backend.uploadMediaChunk(mediaId, chunkIdx, totalChunks, data)

    suspend fun downloadMediaFull(mediaId: String): Result<String> =
        backend.downloadMediaFull(mediaId)

    suspend fun sendDirectMessage(
        targetUid: String,
        messageType: String,
        messageText: String,
        imageData: String,
        isEncrypted: Boolean
    ): Result<String> = backend.sendDirectMessage(targetUid, messageType, messageText, imageData, isEncrypted)

    suspend fun markDmPhotoViewed(chatId: String, msgId: String) = backend.markDmPhotoViewed(chatId, msgId)
    suspend fun deleteDirectChat(chatId: String) = backend.deleteDirectChat(chatId)
    suspend fun setDmMuted(chatId: String, muted: Boolean) = backend.setDmMuted(chatId, muted)
    suspend fun setDmBlocked(chatId: String, blocked: Boolean) = backend.setDmBlocked(chatId, blocked)
    suspend fun setDmReplyPermission(chatId: String, allowed: Boolean) =
        backend.setDmReplyPermission(chatId, allowed)

    suspend fun deleteAppeal(appealId: String) = backend.deleteAppeal(appealId)
    suspend fun clearReviewedAppeals() = backend.clearReviewedAppeals()
    suspend fun deleteInactiveBan(uid: String) = backend.deleteInactiveBan(uid)
    suspend fun deleteAuditLogs(ids: List<String>, deleteAll: Boolean) = backend.deleteAuditLogs(ids, deleteAll)
    suspend fun deleteOwnerAdminMessage(msgId: String): Result<Unit> = runCatching {
        db.collection("adminMessages").document(msgId).delete().await()
    }

    suspend fun submitAppeal(message: String) = backend.submitAppeal(message)
    suspend fun reviewAppeal(appealId: String, accepted: Boolean, note: String) =
        backend.reviewAppeal(appealId, if (accepted) "APPROVED" else "REJECTED", note)
}
