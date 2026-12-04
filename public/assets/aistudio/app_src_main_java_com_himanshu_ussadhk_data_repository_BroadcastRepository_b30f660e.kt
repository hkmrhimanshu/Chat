package com.himanshu.ussadhk.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.himanshu.ussadhk.data.remote.BackendGateway
import com.himanshu.ussadhk.domain.model.BroadcastMessage
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class BroadcastPage(
    val items: List<BroadcastMessage>,
    val lastSnapshot: DocumentSnapshot?,
    val hasMore: Boolean
)

class BroadcastRepository(
    private val db: FirebaseFirestore,
    private val backend: BackendGateway
) {

    fun observeLatest(user: UserAccount, pageSize: Long = 30): Flow<BroadcastPage> = callbackFlow {
        val reg = db.collection("broadcasts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(pageSize)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val filtered = snap.documents.mapNotNull { docToBroadcast(it) }.filter { msg ->
                    user.role == UserRole.OWNER ||
                        msg.targetScope == "ALL" ||
                        user.departmentId in msg.targetDepartmentIds
                }
                trySend(
                    BroadcastPage(
                        items = filtered,
                        lastSnapshot = snap.documents.lastOrNull(),
                        hasMore = snap.size().toLong() >= pageSize
                    )
                )
            }
        awaitClose { reg.remove() }
    }

    suspend fun loadPage(
        user: UserAccount? = null,
        pageSize: Long = 30,
        startAfter: DocumentSnapshot? = null
    ): Result<BroadcastPage> = runCatching {
        var q = db.collection("broadcasts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(pageSize)
        if (startAfter != null) q = q.startAfter(startAfter)
        val snap = q.get().await()
        val items = snap.documents.mapNotNull { docToBroadcast(it) }.filter { msg ->
            user == null || user.role == UserRole.OWNER ||
                msg.targetScope == "ALL" ||
                user.departmentId in msg.targetDepartmentIds
        }
        BroadcastPage(
            items = items,
            lastSnapshot = snap.documents.lastOrNull(),
            hasMore = snap.size().toLong() >= pageSize
        )
    }

    suspend fun createBroadcast(
        sender: UserAccount,
        messageText: String,
        targetScope: String = "ALL",
        targetDepartmentIds: List<String> = emptyList()
    ): Result<String> = runCatching {
        val deptIds = if (targetScope == "ALL") {
            listOf("ALL")
        } else if (sender.role == UserRole.OWNER) {
            if (targetDepartmentIds.isEmpty()) listOf("ALL") else targetDepartmentIds
        } else {
            if (targetDepartmentIds.isEmpty()) listOf(sender.departmentId) else targetDepartmentIds
        }
        val ref = db.collection("broadcasts").document()
        ref.set(
            mapOf(
                "messageText" to messageText.trim(),
                "senderUid" to sender.uid,
                "senderDisplayName" to sender.displayName,
                "senderRole" to sender.role.name,
                "senderPermanentId" to sender.permanentId,
                "senderVerified" to sender.verified,
                "targetScope" to if ("ALL" in deptIds) "ALL" else "DEPARTMENT",
                "targetDepartmentIds" to deptIds,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        ref.id
    }

    suspend fun updateBroadcast(broadcastId: String, newText: String): Result<Unit> = runCatching {
        db.collection("broadcasts").document(broadcastId).update(
            mapOf(
                "messageText" to newText.trim(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteBroadcast(broadcastId: String): Result<Unit> = runCatching {
        db.collection("broadcasts").document(broadcastId).delete().await()
    }

    @Suppress("UNCHECKED_CAST")
    private fun docToBroadcast(doc: DocumentSnapshot): BroadcastMessage? {
        val d = doc.data ?: return null
        val deptList = (d["targetDepartmentIds"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val scope = d["targetScope"] as? String ?: if ("ALL" in deptList || deptList.isEmpty()) "ALL" else "DEPARTMENT"
        return BroadcastMessage(
            id = doc.id,
            messageText = d["messageText"] as? String ?: "",
            senderUid = d["senderUid"] as? String ?: "",
            senderDisplayName = d["senderDisplayName"] as? String ?: "Admin",
            senderRole = UserRole.fromString(d["senderRole"] as? String) ?: UserRole.ADMIN,
            senderPermanentId = d["senderPermanentId"] as? String ?: "",
            senderVerified = d["senderVerified"] as? Boolean ?: false,
            targetScope = scope,
            targetDepartmentIds = deptList,
            createdAtMillis = (d["createdAt"] as? Timestamp)?.toDate()?.time ?: System.currentTimeMillis(),
            updatedAtMillis = (d["updatedAt"] as? Timestamp)?.toDate()?.time
        )
    }
}
