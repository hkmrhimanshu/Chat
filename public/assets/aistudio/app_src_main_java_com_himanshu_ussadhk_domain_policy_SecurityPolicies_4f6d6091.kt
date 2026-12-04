package com.himanshu.ussadhk.domain.policy

import com.himanshu.ussadhk.core.AppConfig
import com.himanshu.ussadhk.domain.model.BroadcastMessage
import com.himanshu.ussadhk.domain.model.Poll
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole

object SecurityPolicies {

    private val PERMANENT_ID_REGEX = Regex("^[A-Z0-9_-]{3,24}$")

    fun isValidPermanentId(id: String): Boolean = PERMANENT_ID_REGEX.matches(id)

    fun isTrustedOwner(user: UserAccount): Boolean =
        user.role == UserRole.OWNER && user.email.equals(AppConfig.OWNER_GMAIL, ignoreCase = true)

    fun isVerifiedAdmin(user: UserAccount): Boolean =
        user.role == UserRole.ADMIN && user.verified

    fun canSendMultiDeptBroadcast(user: UserAccount): Boolean =
        isTrustedOwner(user) || isVerifiedAdmin(user)

    fun canSendDirectMessageToOwner(user: UserAccount): Boolean =
        isVerifiedAdmin(user)

    fun canCreateAllDeptPoll(user: UserAccount): Boolean =
        isTrustedOwner(user)

    fun canViewBroadcast(viewer: UserAccount, broadcast: BroadcastMessage): Boolean = when {
        isTrustedOwner(viewer) -> true
        broadcast.targetScope == "ALL" -> true
        else -> viewer.departmentId in broadcast.targetDepartmentIds
    }

    fun canViewPoll(viewer: UserAccount, poll: Poll): Boolean = when {
        isTrustedOwner(viewer) -> true
        poll.targetScope == "ALL" -> true
        else -> poll.departmentId == viewer.departmentId
    }

    fun canBanTarget(actor: UserAccount, target: UserAccount): Boolean {
        if (!isTrustedOwner(actor)) return false
        if (target.role == UserRole.OWNER || target.email.equals(AppConfig.OWNER_GMAIL, ignoreCase = true)) {
            return false
        }
        return actor.uid != target.uid
    }

    fun canChangeRole(actor: UserAccount, target: UserAccount): Boolean {
        if (!isTrustedOwner(actor)) return false
        if (target.role == UserRole.OWNER || target.email.equals(AppConfig.OWNER_GMAIL, ignoreCase = true)) {
            return false
        }
        return true
    }

    fun canModifyBroadcast(actor: UserAccount, broadcast: BroadcastMessage): Boolean = when {
        isTrustedOwner(actor) -> true
        actor.role == UserRole.ADMIN && broadcast.senderUid == actor.uid -> true
        else -> false
    }

    fun canViewVoterList(viewer: UserAccount, poll: Poll, hasViewerVoted: Boolean): Boolean = when {
        isTrustedOwner(viewer) -> true
        viewer.role == UserRole.ADMIN && poll.creatorUid == viewer.uid -> true
        else -> hasViewerVoted
    }

    fun canViewAggregateResults(viewer: UserAccount, poll: Poll): Boolean = when {
        isTrustedOwner(viewer) -> true
        else -> poll.resultsPublished
    }
}
