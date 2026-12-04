package com.himanshu.ussadhk

import com.himanshu.ussadhk.core.AppConfig
import com.himanshu.ussadhk.domain.model.BanRecord
import com.himanshu.ussadhk.domain.model.BroadcastMessage
import com.himanshu.ussadhk.domain.model.Poll
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.domain.policy.SecurityPolicies
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityPoliciesTest {

    private val owner = UserAccount(
        uid = "uid-owner",
        email = AppConfig.OWNER_GMAIL,
        displayName = "Himanshu",
        permanentId = "USR-7K29X8",
        role = UserRole.OWNER,
        departmentId = "ALL",
        verified = true
    )

    private val verifiedAdmin = UserAccount(
        uid = "uid-vadmin",
        email = "vadmin@gmail.com",
        displayName = "Verified Admin",
        permanentId = "USR-7K29X7",
        role = UserRole.ADMIN,
        departmentId = "dept_1",
        verified = true
    )

    private val unverifiedAdmin = UserAccount(
        uid = "uid-uadmin",
        email = "uadmin@gmail.com",
        displayName = "Normal Admin",
        permanentId = "USR-7K29X6",
        role = UserRole.ADMIN,
        departmentId = "dept_2",
        verified = false
    )

    private val normalUser = UserAccount(
        uid = "uid-user",
        email = "user@gmail.com",
        displayName = "Normal",
        permanentId = "USR-234567",
        role = UserRole.NORMAL_USER,
        departmentId = "dept_1"
    )

    @Test
    fun ownerCannotBeBannedOrDemoted() {
        assertFalse(SecurityPolicies.canBanTarget(owner, owner))
        assertFalse(SecurityPolicies.canBanTarget(verifiedAdmin, owner))
        assertFalse(SecurityPolicies.canChangeRole(owner, owner))
        assertFalse(SecurityPolicies.canChangeRole(verifiedAdmin, normalUser))
        assertTrue(SecurityPolicies.canBanTarget(owner, normalUser))
        assertTrue(SecurityPolicies.canChangeRole(owner, normalUser))
    }

    @Test
    fun displayNameOwnerNeverGrantsPrivileges() {
        val fakeOwner = verifiedAdmin.copy(displayName = "OWNER")
        assertFalse(SecurityPolicies.isTrustedOwner(fakeOwner))
        assertTrue(SecurityPolicies.isTrustedOwner(owner))
    }

    @Test
    fun permanentIdFormatValidation() {
        assertTrue(SecurityPolicies.isValidPermanentId("USR-7K29X8"))
        assertTrue(SecurityPolicies.isValidPermanentId("OWNER_01"))
        assertFalse(SecurityPolicies.isValidPermanentId("AB"))
        assertFalse(SecurityPolicies.isValidPermanentId("BAD ID"))
    }

    @Test
    fun verifiedAdminExclusivePermissions() {
        assertTrue(SecurityPolicies.isVerifiedAdmin(verifiedAdmin))
        assertFalse(SecurityPolicies.isVerifiedAdmin(unverifiedAdmin))
        assertTrue(SecurityPolicies.canSendMultiDeptBroadcast(verifiedAdmin))
        assertFalse(SecurityPolicies.canSendMultiDeptBroadcast(unverifiedAdmin))
        assertTrue(SecurityPolicies.canSendDirectMessageToOwner(verifiedAdmin))
        assertFalse(SecurityPolicies.canSendDirectMessageToOwner(unverifiedAdmin))
        assertTrue(SecurityPolicies.canCreateAllDeptPoll(owner))
        assertFalse(SecurityPolicies.canCreateAllDeptPoll(verifiedAdmin))
    }

    @Test
    fun departmentScopingForBroadcastsAndPolls() {
        val dept1Msg = BroadcastMessage(
            id = "b1",
            senderUid = verifiedAdmin.uid,
            senderRole = UserRole.ADMIN,
            targetScope = "DEPARTMENT",
            targetDepartmentIds = listOf("dept_1")
        )
        val allDeptMsg = BroadcastMessage(
            id = "b2",
            senderUid = owner.uid,
            senderRole = UserRole.OWNER,
            targetScope = "ALL",
            targetDepartmentIds = emptyList()
        )
        assertTrue(SecurityPolicies.canViewBroadcast(normalUser, dept1Msg))
        assertFalse(SecurityPolicies.canViewBroadcast(unverifiedAdmin, dept1Msg))
        assertTrue(SecurityPolicies.canViewBroadcast(owner, dept1Msg))
        assertTrue(SecurityPolicies.canViewBroadcast(unverifiedAdmin, allDeptMsg))

        val dept2Poll = Poll(
            id = "p2",
            question = "Dept 2 Poll?",
            options = listOf("Yes", "No"),
            creatorUid = unverifiedAdmin.uid,
            creatorRole = UserRole.ADMIN,
            targetScope = "DEPARTMENT",
            departmentId = "dept_2"
        )
        assertFalse(SecurityPolicies.canViewPoll(normalUser, dept2Poll))
        assertTrue(SecurityPolicies.canViewPoll(unverifiedAdmin, dept2Poll))
        assertTrue(SecurityPolicies.canViewPoll(owner, dept2Poll))
    }

    @Test
    fun pollVoterListAndResultVisibility() {
        val adminPoll = Poll(
            id = "p1",
            question = "Test?",
            options = listOf("A", "B"),
            creatorUid = verifiedAdmin.uid,
            creatorRole = UserRole.ADMIN,
            targetScope = "DEPARTMENT",
            departmentId = "dept_1",
            resultsPublished = false
        )

        assertTrue(SecurityPolicies.canViewVoterList(owner, adminPoll, hasViewerVoted = false))
        assertTrue(SecurityPolicies.canViewAggregateResults(owner, adminPoll))

        assertTrue(SecurityPolicies.canViewVoterList(verifiedAdmin, adminPoll, hasViewerVoted = false))
        assertFalse(SecurityPolicies.canViewAggregateResults(verifiedAdmin, adminPoll))

        assertFalse(SecurityPolicies.canViewVoterList(normalUser, adminPoll, hasViewerVoted = false))
        assertTrue(SecurityPolicies.canViewVoterList(normalUser, adminPoll, hasViewerVoted = true))
        assertFalse(SecurityPolicies.canViewAggregateResults(normalUser, adminPoll))

        val publishedPoll = adminPoll.copy(resultsPublished = true)
        assertTrue(SecurityPolicies.canViewAggregateResults(normalUser, publishedPoll))
    }

    @Test
    fun broadcastPermissionsEnforced() {
        val adminBroadcast = BroadcastMessage(id = "b1", senderUid = verifiedAdmin.uid, senderRole = UserRole.ADMIN)
        assertTrue(SecurityPolicies.canModifyBroadcast(owner, adminBroadcast))
        assertTrue(SecurityPolicies.canModifyBroadcast(verifiedAdmin, adminBroadcast))
        assertFalse(SecurityPolicies.canModifyBroadcast(normalUser, adminBroadcast))
    }

    @Test
    fun banServerTimeExpiration() {
        val now = 1_000_000L
        val activeTempBan = BanRecord(uid = "u1", active = true, permanent = false, expiresAtMillis = now + 60_000L)
        val expiredTempBan = BanRecord(uid = "u1", active = true, permanent = false, expiresAtMillis = now - 1_000L)
        val permBan = BanRecord(uid = "u1", active = true, permanent = true, expiresAtMillis = null)

        assertTrue(activeTempBan.isCurrentlyEffective(now))
        assertFalse(expiredTempBan.isCurrentlyEffective(now))
        assertTrue(permBan.isCurrentlyEffective(now))
    }
}
