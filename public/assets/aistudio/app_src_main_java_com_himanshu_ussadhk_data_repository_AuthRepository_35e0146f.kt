package com.himanshu.ussadhk.data.repository

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.himanshu.ussadhk.BuildConfig
import com.himanshu.ussadhk.UssadhkApplication
import com.himanshu.ussadhk.core.AppConfig
import com.himanshu.ussadhk.data.remote.BackendGateway
import com.himanshu.ussadhk.domain.model.BanRecord
import com.himanshu.ussadhk.domain.model.SessionState
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val backend: BackendGateway
) {
    fun currentUid(): String? = auth.currentUser?.uid

    suspend fun refreshAuthToken() {
        runCatching { auth.currentUser?.getIdToken(true)?.await() }
    }

    suspend fun signInWithGoogle(context: Context): Result<Unit> = runCatching {
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (webClientId.isBlank() || webClientId == "REPLACE_WITH_WEB_CLIENT_ID") {
            error("Google Web Client ID is not configured.")
        }
        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val response = try {
            credentialManager.getCredential(context, request)
        } catch (_: GetCredentialCancellationException) {
            error("Sign-in cancelled.")
        } catch (_: NoCredentialException) {
            val activity = context as? Activity
                ?: error("No Google account found on this device.")
            val provider = OAuthProvider.newBuilder("google.com")
                .addCustomParameter("prompt", "select_account")
                .build()
            auth.startActivityForSignInWithProvider(activity, provider).await()
            return@runCatching
        }

        val credential = response.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
        } else {
            error("Unsupported credential type returned by Credential Manager.")
        }
    }

    fun observeCurrentUser(uid: String): Flow<UserAccount?> = callbackFlow {
        val reg = db.collection("users").document(uid).addSnapshotListener { snap, error ->
            if (error != null) return@addSnapshotListener
            trySend(if (snap != null && snap.exists()) docToUser(snap.id, snap.data.orEmpty()) else null)
        }
        awaitClose { reg.remove() }
    }

    fun observeCurrentBan(uid: String): Flow<BanRecord?> = callbackFlow {
        val reg = db.collection("bans").document(uid).addSnapshotListener { snap, error ->
            if (error != null) return@addSnapshotListener
            trySend(if (snap != null && snap.exists()) docToBan(uid, snap.data.orEmpty()) else null)
        }
        awaitClose { reg.remove() }
    }

    suspend fun resolveCachedSessionFast(): SessionState? {
        val currentUser = auth.currentUser ?: return SessionState.Unauthenticated
        val cached = resolveSessionFromSource(currentUser.uid, Source.CACHE)
        return if (cached is SessionState.Ready || cached is SessionState.Banned) cached else null
    }

    suspend fun resolveServerSessionFast(): SessionState? {
        val currentUser = auth.currentUser ?: return SessionState.Unauthenticated
        val server = resolveSessionFromSource(currentUser.uid, Source.SERVER)
        return if (server is SessionState.Ready || server is SessionState.Banned) server else null
    }

    suspend fun resolveSessionState(isOnline: Boolean = true): SessionState {
        val currentUser = auth.currentUser ?: return SessionState.Unauthenticated

        if (!isOnline) {
            return resolveSessionFromSource(currentUser.uid, Source.CACHE)
        }

        val bootstrap = backend.bootstrapSession().getOrElse { err ->
            val cached = resolveSessionFromSource(currentUser.uid, Source.CACHE)
            if (cached is SessionState.Ready || cached is SessionState.Banned) {
                return cached
            }
            return SessionState.VerificationError(
                err.message ?: "Unable to verify account authorization with trusted backend."
            )
        }

        runCatching { currentUser.getIdToken(true).await() }

        val preCheckProfile = runCatching { fetchUserAccount(currentUser.uid, Source.SERVER) }.getOrNull()
        val alreadyOnboarded = preCheckProfile != null && (
            preCheckProfile.role == UserRole.OWNER ||
                preCheckProfile.role == UserRole.ADMIN ||
                (preCheckProfile.departmentId.isNotBlank() && preCheckProfile.permanentId.isNotBlank())
            )
        if (bootstrap.needsRoleSelection && !alreadyOnboarded) {
            return SessionState.NeedsRoleSelection
        }

        val banCheck = runCatching {
            val banSnap = db.collection("bans").document(currentUser.uid).get(Source.SERVER).await()
            if (banSnap.exists()) docToBan(currentUser.uid, banSnap.data.orEmpty()) else null
        }.getOrElse {
            return SessionState.VerificationError("Unable to verify ban status. Please check your connection and retry.")
        }

        val userProfile = runCatching { fetchUserAccount(currentUser.uid, Source.SERVER) }.getOrNull()

        if (banCheck != null && banCheck.isCurrentlyEffective(bootstrap.serverTimeMillis)) {
            return SessionState.Banned(userProfile, banCheck, bootstrap.serverTimeMillis)
        }

        if (userProfile == null) {
            return SessionState.VerificationError("Account profile could not be loaded.")
        }

        return SessionState.Ready(userProfile)
    }

    private suspend fun resolveSessionFromSource(uid: String, source: Source): SessionState {
        val ban = runCatching {
            val banSnap = db.collection("bans").document(uid).get(source).await()
            if (banSnap.exists()) docToBan(uid, banSnap.data.orEmpty()) else null
        }.getOrNull()

        val user = runCatching {
            val snap = db.collection("users").document(uid).get(source).await()
            if (!snap.exists()) null else docToUser(snap.id, snap.data.orEmpty())
        }.getOrNull()

        val now = System.currentTimeMillis()
        if (ban != null && ban.isCurrentlyEffective(now)) {
            return SessionState.Banned(user, ban, now)
        }
        if (user != null) {
            return SessionState.Ready(user)
        }
        return SessionState.VerificationError("You are offline and no cached profile was found. Please connect to the internet and retry.")
    }

    suspend fun fetchUserAccount(uid: String, source: Source = Source.DEFAULT): UserAccount? {
        val snap = db.collection("users").document(uid).get(source).await()
        if (!snap.exists()) return null
        return docToUser(snap.id, snap.data.orEmpty())
    }

    private fun docToBan(uid: String, data: Map<String, Any?>): BanRecord = BanRecord(
        uid = uid,
        permanentId = data["permanentId"] as? String ?: "",
        active = data["active"] as? Boolean ?: false,
        permanent = data["permanent"] as? Boolean ?: false,
        reason = data["reason"] as? String ?: "",
        bannedByUid = data["bannedByUid"] as? String ?: "",
        bannedAtMillis = (data["bannedAt"] as? Timestamp)?.toDate()?.time ?: 0L,
        expiresAtMillis = (data["expiresAt"] as? Timestamp)?.toDate()?.time
    )

    private fun docToUser(id: String, d: Map<String, Any?>): UserAccount = UserAccount(
        uid = id,
        email = d["email"] as? String ?: "",
        displayName = d["displayName"] as? String ?: "",
        photoUrl = d["photoUrl"] as? String ?: "",
        permanentId = d["permanentId"] as? String ?: "",
        role = UserRole.fromString(d["role"] as? String) ?: UserRole.NORMAL_USER,
        departmentId = d["departmentId"] as? String ?: AppConfig.DEFAULT_DEPT_ID,
        verified = d["verified"] as? Boolean ?: false,
        createdAtMillis = (d["createdAt"] as? Timestamp)?.toDate()?.time ?: 0L,
        updatedAtMillis = (d["updatedAt"] as? Timestamp)?.toDate()?.time ?: 0L
    )

    suspend fun registerNormalUser(
        departmentId: String,
        termsAccepted: Boolean = true,
        privacyAccepted: Boolean = true,
        marketingAccepted: Boolean = false
    ): Result<Unit> = runCatching {
        backend.registerNormalUser(departmentId, termsAccepted, privacyAccepted, marketingAccepted).getOrThrow()
        auth.currentUser?.getIdToken(true)?.await()
    }

    suspend fun registerAdminWithInvitation(
        code: String,
        departmentId: String,
        termsAccepted: Boolean = true,
        privacyAccepted: Boolean = true,
        marketingAccepted: Boolean = false
    ): Result<Unit> = runCatching {
        backend.registerAdminWithInvitation(code, departmentId, termsAccepted, privacyAccepted, marketingAccepted).getOrThrow()
        auth.currentUser?.getIdToken(true)?.await()
    }

    suspend fun getMarketingConsentStatus(): Result<Boolean> = backend.getConsentStatus()

    suspend fun withdrawConsent(scope: String): Result<Unit> = backend.withdrawConsent(scope)

    suspend fun updateDisplayName(newName: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        val trimmed = newName.trim()
        require(trimmed.length in 2..40) { "Display name must be between 2 and 40 characters." }
        db.collection("users").document(uid).update(
            mapOf(
                "displayName" to trimmed,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun publishPublicKey(publicKey: String) {
        val uid = auth.currentUser?.uid ?: return
        if (publicKey.isBlank()) return
        runCatching {
            db.collection("users").document(uid).update(
                mapOf(
                    "publicKey" to publicKey,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun registerFcmToken(token: String) {
        val uid = auth.currentUser?.uid ?: return
        runCatching {
            db.collection("deviceTokens").document(uid).set(
                mapOf(
                    "uid" to uid,
                    "fcmToken" to token,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun deleteOwnAccount(): Result<Unit> = runCatching {
        backend.deleteOwnAccount().getOrThrow()
        auth.signOut()
    }

    fun signOut() {
        auth.signOut()
    }
}
