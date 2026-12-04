package com.himanshu.ussadhk.domain.model

enum class UserRole {
    OWNER,
    ADMIN,
    NORMAL_USER;

    companion object {
        fun fromString(value: String?): UserRole? = when (value?.uppercase()) {
            "OWNER" -> OWNER
            "ADMIN" -> ADMIN
            "NORMAL_USER" -> NORMAL_USER
            else -> null
        }
    }
}

data class Department(
    val id: String = "",
    val name: String = "",
    val order: Int = 0
)

data class UserAccount(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val permanentId: String = "",
    val role: UserRole = UserRole.NORMAL_USER,
    val departmentId: String = "dept_1",
    val verified: Boolean = false,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class BroadcastMessage(
    val id: String = "",
    val messageText: String = "",
    val senderUid: String = "",
    val senderDisplayName: String = "",
    val senderRole: UserRole = UserRole.ADMIN,
    val senderPermanentId: String = "",
    val senderVerified: Boolean = false,
    val targetScope: String = "ALL",
    val targetDepartmentIds: List<String> = emptyList(),
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long? = null
)

enum class PollStatus {
    OPEN,
    CLOSED;

    companion object {
        fun fromString(value: String?): PollStatus =
            if (value?.uppercase() == "CLOSED") CLOSED else OPEN
    }
}

data class Poll(
    val id: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val optionCounts: List<Int> = emptyList(),
    val totalVotes: Int = 0,
    val creatorUid: String = "",
    val creatorName: String = "",
    val creatorRole: UserRole = UserRole.ADMIN,
    val targetScope: String = "ALL",
    val departmentId: String = "ALL",
    val status: PollStatus = PollStatus.OPEN,
    val resultsPublished: Boolean = false,
    val createdAtMillis: Long = 0L,
    val closesAtMillis: Long? = null
)

data class PollVoter(
    val uid: String = "",
    val voterName: String = "",
    val permanentId: String = "",
    val votedAtMillis: Long = 0L
)

data class AdminDirectMessage(
    val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderPermanentId: String = "",
    val departmentId: String = "",
    val messageText: String = "",
    val createdAtMillis: Long = 0L
)

data class BanRecord(
    val uid: String = "",
    val permanentId: String = "",
    val active: Boolean = false,
    val permanent: Boolean = false,
    val reason: String = "",
    val bannedByUid: String = "",
    val bannedAtMillis: Long = 0L,
    val expiresAtMillis: Long? = null
) {
    fun isCurrentlyEffective(trustedServerNowMillis: Long): Boolean {
        if (!active) return false
        if (permanent) return true
        val exp = expiresAtMillis ?: return true
        return exp > trustedServerNowMillis
    }
}

enum class AppealStatus {
    PENDING,
    ACCEPTED,
    REJECTED;

    companion object {
        fun fromString(value: String?): AppealStatus = when (value?.uppercase()) {
            "ACCEPTED" -> ACCEPTED
            "REJECTED" -> REJECTED
            else -> PENDING
        }
    }
}

data class AppealRecord(
    val id: String = "",
    val uid: String = "",
    val permanentId: String = "",
    val displayName: String = "",
    val message: String = "",
    val status: AppealStatus = AppealStatus.PENDING,
    val ownerNote: String = "",
    val createdAtMillis: Long = 0L,
    val reviewedAtMillis: Long? = null
)

enum class InvitationStatus {
    ACTIVE,
    USED,
    REVOKED,
    EXPIRED;

    companion object {
        fun fromString(value: String?): InvitationStatus = when (value?.uppercase()) {
            "USED" -> USED
            "REVOKED" -> REVOKED
            "EXPIRED" -> EXPIRED
            else -> ACTIVE
        }
    }
}

data class AdminInvitation(
    val code: String = "",
    val status: InvitationStatus = InvitationStatus.ACTIVE,
    val createdAtMillis: Long = 0L,
    val expiresAtMillis: Long = 0L,
    val usedByEmail: String? = null,
    val usedByPermanentId: String? = null,
    val usedAtMillis: Long? = null
)

data class AuditLogEntry(
    val id: String = "",
    val actorUid: String = "",
    val actorRole: String = "",
    val action: String = "",
    val targetUid: String? = null,
    val details: Map<String, String> = emptyMap(),
    val createdAtMillis: Long = 0L
)

data class NotificationItem(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "",
    val targetId: String? = null,
    val createdAtMillis: Long = 0L
)

enum class BanDurationPreset(val label: String, val minutes: Long, val permanent: Boolean = false) {
    ONE_HOUR("1 Hour", 60),
    TWENTY_FOUR_HOURS("24 Hours", 24 * 60),
    SEVEN_DAYS("7 Days", 7 * 24 * 60),
    THIRTY_DAYS("30 Days", 30 * 24 * 60),
    CUSTOM("Custom (Minutes)", 0),
    PERMANENT("Permanent", 0, permanent = true)
}


enum class RoleRequestType {
    ADMIN_PROMOTION,
    ADMIN_VERIFICATION;

    companion object {
        fun fromString(value: String?): RoleRequestType =
            if (value?.uppercase() == "ADMIN_VERIFICATION") ADMIN_VERIFICATION else ADMIN_PROMOTION
    }
}

enum class RoleRequestStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    EXPIRED;

    companion object {
        fun fromString(value: String?): RoleRequestStatus = when (value?.uppercase()) {
            "ACCEPTED" -> ACCEPTED
            "REJECTED" -> REJECTED
            "EXPIRED" -> EXPIRED
            else -> PENDING
        }
    }
}

data class RoleRequest(
    val id: String = "",
    val uid: String = "",
    val permanentId: String = "",
    val displayName: String = "",
    val departmentId: String = "",
    val requestType: RoleRequestType = RoleRequestType.ADMIN_PROMOTION,
    val message: String = "",
    val status: RoleRequestStatus = RoleRequestStatus.PENDING,
    val createdAtMillis: Long = 0L,
    val expiresAtMillis: Long = 0L,
    val reviewedAtMillis: Long? = null,
    val cooldownUntilMillis: Long? = null
)


data class StartupPopupConfig(
    val enabled: Boolean = false,
    val message: String = "",
    val imageBase64: String = "",
    val linkUrl: String = "",
    val linkLabel: String = "Open Link"
)

data class AppUpdateConfig(
    val enabled: Boolean = false,
    val latestVersion: String = "",
    val downloadUrl: String = "",
    val forceUpdate: Boolean = false
)


data class DmRecipient(
    val uid: String = "",
    val displayName: String = "",
    val permanentId: String = "",
    val role: UserRole = UserRole.NORMAL_USER,
    val verified: Boolean = false,
    val publicKey: String = ""
)

data class DirectChat(
    val id: String = "",
    val participants: List<String> = emptyList(),
    val ownerUid: String? = null,
    val ownerReplyAllowed: Boolean = true,
    val participantNames: Map<String, String> = emptyMap(),
    val participantIds: Map<String, String> = emptyMap(),
    val participantRoles: Map<String, String> = emptyMap(),
    val participantVerified: Map<String, Boolean> = emptyMap(),
    val mutedBy: Map<String, Boolean> = emptyMap(),
    val blockedBy: Map<String, Boolean> = emptyMap(),
    val hiddenBefore: Map<String, Long> = emptyMap(),
    val lastMessagePreview: String = "",
    val lastUpdatedAtMillis: Long = 0L
)

data class DirectMessage(
    val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderPermanentId: String = "",
    val senderRole: UserRole = UserRole.NORMAL_USER,
    val senderVerified: Boolean = false,
    val messageType: String = "TEXT",
    val messageText: String = "",
    val imageData: String = "",
    val isEncrypted: Boolean = false,
    val viewed: Boolean = false,
    val viewCount: Int = 0,
    val maxViewsAllowed: Int = 0,
    val viewDurationSec: Int = 5,
    val autoDeletePolicy: String = "NEVER",
    val mediaFileName: String = "",
    val mediaSizeBytes: Long = 0L,
    val localMediaUri: String = "",
    val createdAtMillis: Long = 0L,
    val expiresAtMillis: Long = 0L,
    val delivered: Boolean = false,
    val read: Boolean = false,
    val reactions: Map<String, String> = emptyMap(),
    val deleted: Boolean = false
)

sealed interface SessionState {
    data object Loading : SessionState
    data object Unauthenticated : SessionState
    data object NeedsRoleSelection : SessionState
    data class Banned(val user: UserAccount?, val ban: BanRecord, val serverTimeMillis: Long) : SessionState
    data class Ready(val user: UserAccount) : SessionState
    data class VerificationError(val message: String) : SessionState
}
