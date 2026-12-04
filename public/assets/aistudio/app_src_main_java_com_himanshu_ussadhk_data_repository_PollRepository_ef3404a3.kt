package com.himanshu.ussadhk.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.himanshu.ussadhk.data.remote.BackendGateway
import com.himanshu.ussadhk.domain.model.Poll
import com.himanshu.ussadhk.domain.model.PollStatus
import com.himanshu.ussadhk.domain.model.PollVoter
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class PollRepository(
    private val db: FirebaseFirestore,
    private val backend: BackendGateway
) {

    fun observePolls(user: UserAccount, limit: Long = 30): Flow<List<Poll>> = callbackFlow {
        val reg = db.collection("polls")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                val filtered = snap.documents.mapNotNull { docToPoll(it) }.filter { p ->
                    user.role == UserRole.OWNER ||
                        p.targetScope == "ALL" ||
                        p.departmentId == user.departmentId
                }
                trySend(filtered)
            }
        awaitClose { reg.remove() }
    }

    suspend fun createPoll(
        creator: UserAccount,
        question: String,
        options: List<String>,
        closesAtMillis: Long?
    ): Result<String> = runCatching {
        val cleanOpts = options.map { it.trim() }.filter { it.isNotEmpty() }
        val scope = if (creator.role == UserRole.OWNER) "ALL" else "DEPARTMENT"
        val deptId = if (creator.role == UserRole.OWNER) "ALL" else creator.departmentId
        val ref = db.collection("polls").document()
        ref.set(
            mapOf(
                "question" to question.trim(),
                "options" to cleanOpts,
                "optionCounts" to List(cleanOpts.size) { 0 },
                "totalVotes" to 0,
                "creatorUid" to creator.uid,
                "creatorName" to creator.displayName,
                "creatorRole" to creator.role.name,
                "targetScope" to scope,
                "departmentId" to deptId,
                "status" to PollStatus.OPEN.name,
                "resultsPublished" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "closesAt" to closesAtMillis?.let { Timestamp(java.util.Date(it)) }
            )
        ).await()
        ref.id
    }

    suspend fun getMyConfirmedOption(pollId: String, uid: String): Int? {
        return runCatching {
            val doc = db.collection("polls").document(pollId)
                .collection("privateVotes").document(uid).get().await()
            if (doc.exists()) (doc.getLong("optionIndex"))?.toInt() else null
        }.getOrNull()
    }

    suspend fun confirmVote(pollId: String, optionIndex: Int): Result<Unit> =
        backend.confirmPollVote(pollId, optionIndex)

    suspend fun loadVoterList(pollId: String): Result<List<PollVoter>> =
        backend.getPollVoters(pollId).recoverCatching {
            val snap = db.collection("polls").document(pollId)
                .collection("voters")
                .orderBy("votedAt", Query.Direction.DESCENDING)
                .get().await()
            snap.documents.map { d ->
                PollVoter(
                    uid = d.id,
                    voterName = d.getString("voterName") ?: "User",
                    permanentId = d.getString("permanentId") ?: "",
                    votedAtMillis = d.getTimestamp("votedAt")?.toDate()?.time ?: 0L
                )
            }
        }

    suspend fun publishResults(pollId: String): Result<Unit> = runCatching {
        db.collection("polls").document(pollId).update(
            mapOf("resultsPublished" to true, "status" to PollStatus.CLOSED.name)
        ).await()
    }

    suspend fun closePoll(pollId: String): Result<Unit> = runCatching {
        db.collection("polls").document(pollId).update("status", PollStatus.CLOSED.name).await()
    }

    suspend fun deletePoll(pollId: String): Result<Unit> = runCatching {
        db.collection("polls").document(pollId).delete().await()
    }

    private fun docToPoll(doc: DocumentSnapshot): Poll? {
        val d = doc.data ?: return null
        val opts = (d["options"] as? List<*>)?.mapNotNull { it as? String } ?: return null
        val counts = (d["optionCounts"] as? List<*>)?.map { (it as? Number)?.toInt() ?: 0 } ?: List(opts.size) { 0 }
        val closesAt = (d["closesAt"] as? Timestamp)?.toDate()?.time
        val rawStatus = PollStatus.fromString(d["status"] as? String)
        val status = if (closesAt != null && closesAt <= System.currentTimeMillis()) PollStatus.CLOSED else rawStatus
        return Poll(
            id = doc.id,
            question = d["question"] as? String ?: "",
            options = opts,
            optionCounts = counts,
            totalVotes = (d["totalVotes"] as? Number)?.toInt() ?: counts.sum(),
            creatorUid = d["creatorUid"] as? String ?: "",
            creatorName = d["creatorName"] as? String ?: "Admin",
            creatorRole = UserRole.fromString(d["creatorRole"] as? String) ?: UserRole.ADMIN,
            targetScope = d["targetScope"] as? String ?: "ALL",
            departmentId = d["departmentId"] as? String ?: "ALL",
            status = status,
            resultsPublished = d["resultsPublished"] as? Boolean ?: false,
            createdAtMillis = (d["createdAt"] as? Timestamp)?.toDate()?.time ?: System.currentTimeMillis(),
            closesAtMillis = closesAt
        )
    }
}
