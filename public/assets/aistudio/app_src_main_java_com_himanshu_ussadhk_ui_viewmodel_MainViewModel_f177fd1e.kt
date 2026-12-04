package com.himanshu.ussadhk.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.messaging.FirebaseMessaging
import com.himanshu.ussadhk.AppContainer
import com.himanshu.ussadhk.core.DmLocalCache
import com.himanshu.ussadhk.core.PendingBlockSyncItem
import com.himanshu.ussadhk.core.PendingOutboxItem
import com.himanshu.ussadhk.core.OfflineNearbyManager
import com.himanshu.ussadhk.core.E2eeCrypto
import com.himanshu.ussadhk.domain.model.AdminDirectMessage
import com.himanshu.ussadhk.domain.model.AdminInvitation
import com.himanshu.ussadhk.domain.model.AppealRecord
import com.himanshu.ussadhk.domain.model.AuditLogEntry
import com.himanshu.ussadhk.domain.model.BanRecord
import com.himanshu.ussadhk.domain.model.BroadcastMessage
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.domain.model.DirectChat
import com.himanshu.ussadhk.domain.model.DirectMessage
import com.himanshu.ussadhk.domain.model.DmRecipient
import com.himanshu.ussadhk.domain.model.NotificationItem
import com.himanshu.ussadhk.domain.model.Poll
import com.himanshu.ussadhk.domain.model.PollVoter
import com.himanshu.ussadhk.domain.model.RoleRequest
import com.himanshu.ussadhk.domain.model.SessionState
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.AppUpdateConfig
import com.himanshu.ussadhk.domain.model.StartupPopupConfig
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.notifications.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await

class MainViewModel(private val container: AppContainer) : ViewModel() {

    val isOnline: StateFlow<Boolean> = container.networkMonitor.onlineFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, container.networkMonitor.isOnlineNow())

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Loading)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _marketingConsent = MutableStateFlow(false)
    val marketingConsent: StateFlow<Boolean> = _marketingConsent.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _departments = MutableStateFlow<List<Department>>(emptyList())
    val departments: StateFlow<List<Department>> = _departments.asStateFlow()

    private val _broadcasts = MutableStateFlow<List<BroadcastMessage>>(emptyList())
    val broadcasts: StateFlow<List<BroadcastMessage>> = _broadcasts.asStateFlow()
    private val _hasMoreBroadcasts = MutableStateFlow(false)
    val hasMoreBroadcasts: StateFlow<Boolean> = _hasMoreBroadcasts.asStateFlow()
    private var lastBroadcastSnapshot: DocumentSnapshot? = null
    private val _olderBroadcasts = MutableStateFlow<List<BroadcastMessage>>(emptyList())

    private val _polls = MutableStateFlow<List<Poll>>(emptyList())
    val polls: StateFlow<List<Poll>> = _polls.asStateFlow()

    private val _selectedPollVoters = MutableStateFlow<List<PollVoter>>(emptyList())
    val selectedPollVoters: StateFlow<List<PollVoter>> = _selectedPollVoters.asStateFlow()

    private val _myVotesByPoll = MutableStateFlow<Map<String, Int>>(emptyMap())
    val myVotesByPoll: StateFlow<Map<String, Int>> = _myVotesByPoll.asStateFlow()

    private val _users = MutableStateFlow<List<UserAccount>>(emptyList())
    val users: StateFlow<List<UserAccount>> = _users.asStateFlow()

    private val _invitations = MutableStateFlow<List<AdminInvitation>>(emptyList())
    val invitations: StateFlow<List<AdminInvitation>> = _invitations.asStateFlow()

    private val _bans = MutableStateFlow<List<BanRecord>>(emptyList())
    val bans: StateFlow<List<BanRecord>> = _bans.asStateFlow()

    private val _appeals = MutableStateFlow<List<AppealRecord>>(emptyList())
    val appeals: StateFlow<List<AppealRecord>> = _appeals.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLogEntry>>(emptyList())
    val auditLogs: StateFlow<List<AuditLogEntry>> = _auditLogs.asStateFlow()

    private val _myRoleRequests = MutableStateFlow<List<RoleRequest>>(emptyList())
    val myRoleRequests: StateFlow<List<RoleRequest>> = _myRoleRequests.asStateFlow()

    private val _allRoleRequests = MutableStateFlow<List<RoleRequest>>(emptyList())
    val allRoleRequests: StateFlow<List<RoleRequest>> = _allRoleRequests.asStateFlow()

    private val _startupPopup = MutableStateFlow(StartupPopupConfig())
    val startupPopup: StateFlow<StartupPopupConfig> = _startupPopup.asStateFlow()

    private val _appUpdate = MutableStateFlow(AppUpdateConfig())
    val appUpdate: StateFlow<AppUpdateConfig> = _appUpdate.asStateFlow()

    private val _adminMessages = MutableStateFlow<List<AdminDirectMessage>>(emptyList())
    val adminMessages: StateFlow<List<AdminDirectMessage>> = _adminMessages.asStateFlow()

    private val _myAdminMessages = MutableStateFlow<List<AdminDirectMessage>>(emptyList())
    val myAdminMessages: StateFlow<List<AdminDirectMessage>> = _myAdminMessages.asStateFlow()

    private val _directChats = MutableStateFlow<List<DirectChat>>(emptyList())
    val directChats: StateFlow<List<DirectChat>> = _directChats.asStateFlow()

    private val _activeDmMessages = MutableStateFlow<List<DirectMessage>>(emptyList())
    val activeDmMessages: StateFlow<List<DirectMessage>> = _activeDmMessages.asStateFlow()

    private val _locallyViewedPhotoIds = MutableStateFlow<Set<String>>(emptySet())
    val locallyViewedPhotoIds: StateFlow<Set<String>> = _locallyViewedPhotoIds.asStateFlow()

    private val _pendingDmMessages = MutableStateFlow<List<DirectMessage>>(emptyList())
    val pendingDmMessages: StateFlow<List<DirectMessage>> = _pendingDmMessages.asStateFlow()

    private val _uploadProgressByTempId = MutableStateFlow<Map<String, Int>>(emptyMap())
    val uploadProgressByTempId: StateFlow<Map<String, Int>> = _uploadProgressByTempId.asStateFlow()


    private val _isDmMessagesLoading = MutableStateFlow(false)
    val isDmMessagesLoading: StateFlow<Boolean> = _isDmMessagesLoading.asStateFlow()

    private val dmMessagesCache = mutableMapOf<String, List<DirectMessage>>()
    private val pendingByChat = mutableMapOf<String, List<DirectMessage>>()
    private val decryptedMsgCache = mutableMapOf<String, DirectMessage>()
    private val decryptedRawHashCache = mutableMapOf<String, Int>()
    private val markedDeliveredIds = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    private val markedReadIds = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    private val inFlightDeliveredIds = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    private val inFlightReadIds = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    private fun getLocallyDeletedMsgIds(context: Context, chatId: String): Set<String> =
        context.getSharedPreferences("ussadhk_deleted_dm_msgs", Context.MODE_PRIVATE).getStringSet("del_$chatId", emptySet()) ?: emptySet()

    fun deleteMessagesForMe(context: Context, chatId: String, msgIds: Set<String>) {
        if (msgIds.isEmpty()) return
        val appCtx = context.applicationContext.also { cachedAppContext = it }
        val prefs = appCtx.getSharedPreferences("ussadhk_deleted_dm_msgs", Context.MODE_PRIVATE)
        val updatedSet = (prefs.getStringSet("del_$chatId", emptySet()) ?: emptySet()) + msgIds
        prefs.edit().putStringSet("del_$chatId", updatedSet).apply()
        dmMessagesCache[chatId] = dmMessagesCache[chatId].orEmpty().filterNot { it.id in updatedSet }
        if (activeOpenChatId == chatId) _activeDmMessages.value = _activeDmMessages.value.filterNot { it.id in updatedSet }
        _statusBanner.value = if (msgIds.size == 1) "Message deleted for you." else "${msgIds.size} messages deleted for you."
    }

    fun editDirectMessage(context: Context, chatId: String, peerUid: String, msgId: String, newText: String) {
        val targetMsg = _activeDmMessages.value.firstOrNull { it.id == msgId }
        if (targetMsg != null && targetMsg.createdAtMillis > 0L && System.currentTimeMillis() - targetMsg.createdAtMillis > 600_000L) {
            _statusBanner.value = "Edit time limit (10 minutes) has expired."
            return
        }
        val clean = newText.trim()
        if (clean.isEmpty() || !requireOnline()) return
        val appCtx = context.applicationContext.also { cachedAppContext = it }
        val myUid = container.authRepository.currentUid() ?: return
        val updatedLocal = _activeDmMessages.value.map { if (it.id == msgId) it.copy(messageText = clean) else it }
        _activeDmMessages.value = updatedLocal
        dmMessagesCache[chatId] = updatedLocal
        viewModelScope.launch {
            E2eeCrypto.ensureLocalKeyPair(appCtx, myUid)
            val peerPub = peerPublicKeyCache[peerUid] ?: container.ownerRepository.fetchUserPublicKey(peerUid).also { if (it.isNotBlank()) peerPublicKeyCache[peerUid] = it }
            val (payload, encrypted) = E2eeCrypto.encryptForPeer(appCtx, myUid, peerPub, clean)
            if (!encrypted || !payload.startsWith("E2EE:")) {
                _statusBanner.value = "Message not sent: secure encryption could not be established."
                return@launch
            }
            container.backendGateway.editDirectMessage(chatId, msgId, payload, encrypted)
                .onSuccess { decryptedMsgCache.remove(msgId); decryptedRawHashCache.remove(msgId) }
                .onFailure { _statusBanner.value = it.message ?: "Failed to edit message." }
        }
    }

    fun forwardDirectMessage(context: Context, targetUid: String, msg: DirectMessage) {
        if (msg.messageType == "IMAGE" && msg.imageData.isNotBlank()) {
            sendDirectPhoto(context, targetUid, msg.imageData) {}
            _statusBanner.value = "Media forwarded!"
        } else if (msg.messageText.isNotBlank()) {
            sendDirectMessage(context, targetUid, msg.messageText) {}
            _statusBanner.value = "Message forwarded!"
        }
    }

    private fun addPendingMsg(chatId: String, msg: DirectMessage) {
        val updated = (pendingByChat[chatId].orEmpty() + msg)
        pendingByChat[chatId] = updated
        if (activeOpenChatId == chatId) _pendingDmMessages.value = updated
    }

    private fun removePendingMsg(chatId: String, tempId: String) {
        val updated = pendingByChat[chatId].orEmpty().filterNot { it.id == tempId }
        pendingByChat[chatId] = updated
        if (activeOpenChatId == chatId) _pendingDmMessages.value = updated
    }

    /** Receipt writes are de-duplicated while in flight and retried after failures. */
    private fun markDeliveredAsync(chatId: String, ids: List<String>) {
        val fresh = ids.filter { it.isNotBlank() && it !in markedDeliveredIds && inFlightDeliveredIds.add(it) }
        if (fresh.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.backendGateway.markDmDelivered(chatId, fresh)
            if (result.isSuccess) markedDeliveredIds.addAll(fresh)
            inFlightDeliveredIds.removeAll(fresh.toSet())
        }
    }

    private fun markReadAsync(chatId: String, ids: List<String>) {
        val fresh = ids.filter { it.isNotBlank() && it !in markedReadIds && inFlightReadIds.add(it) }
        if (fresh.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.backendGateway.markDmRead(chatId, fresh)
            if (result.isSuccess) {
                markedReadIds.addAll(fresh)
                markedDeliveredIds.addAll(fresh)
            }
            inFlightReadIds.removeAll(fresh.toSet())
        }
    }
    private val peerPublicKeyCache = mutableMapOf<String, String>()
    private val resolvedMediaCache = mutableMapOf<String, String>()

    private fun readMediaDiskCache(context: Context, uid: String, mediaId: String): String? {
        return runCatching {
            val f = File(File(context.filesDir, "media_cache"), "$mediaId.txt")
            if (!f.exists() || f.length() <= 0L) return null
            val stored = f.readText()
            val plain = E2eeCrypto.decryptLocal(context, uid, stored) ?: return null
            if (!stored.startsWith("LOCALENC:")) f.writeText(E2eeCrypto.encryptLocal(context, uid, plain))
            plain
        }.getOrNull()
    }

    private fun writeMediaDiskCache(context: Context, uid: String, mediaId: String, data: String) {
        runCatching {
            val dir = File(context.filesDir, "media_cache")
            if (!dir.exists()) dir.mkdirs()
            File(dir, "$mediaId.txt").writeText(E2eeCrypto.encryptLocal(context, uid, data))
        }
    }
    private var cachedAppContext: Context? = null
    private var activeOpenChatId: String = ""
    val isOfflineNearbyRunning: StateFlow<Boolean> = OfflineNearbyManager.isRunning
    val isScanningNearby: StateFlow<Boolean> = OfflineNearbyManager.isScanning
    val isDiscoverableInScan: StateFlow<Boolean> = OfflineNearbyManager.isDiscoverableInScan
    val nearbyConnectedUids: StateFlow<Set<String>> = OfflineNearbyManager.connectedPeerUids
    val nearbyDiscoveredPeers = OfflineNearbyManager.nearbyPeers
    private val _offlineChats = MutableStateFlow<List<DirectChat>>(emptyList())
    val offlineChats: StateFlow<List<DirectChat>> = _offlineChats.asStateFlow()
    private val _offlineBlockedUids = MutableStateFlow<Set<String>>(emptySet())
    val offlineBlockedUids: StateFlow<Set<String>> = _offlineBlockedUids.asStateFlow()

    private var dmMessagesJob: Job? = null
    private var peerPresenceReg: com.google.firebase.firestore.ListenerRegistration? = null
    private val _peerPresence = MutableStateFlow("OFFLINE")
    val peerPresence: StateFlow<String> = _peerPresence.asStateFlow()
    private val _hideMyOnlineStatus = MutableStateFlow(false)
    val hideMyOnlineStatus: StateFlow<Boolean> = _hideMyOnlineStatus.asStateFlow()

    fun setMyPresence(context: Context, online: Boolean) {
        val prefs = context.getSharedPreferences("ussadhk_presence", Context.MODE_PRIVATE)
        val hidden = prefs.getBoolean("hide_online", false)
        _hideMyOnlineStatus.value = hidden
        if (!isOnline.value || container.authRepository.currentUid().isNullOrBlank()) return
        viewModelScope.launch { container.backendGateway.updatePresence(online, hidden) }
    }

    fun toggleHideOnlineStatus(context: Context, hide: Boolean) {
        context.getSharedPreferences("ussadhk_presence", Context.MODE_PRIVATE).edit().putBoolean("hide_online", hide).apply()
        _hideMyOnlineStatus.value = hide
        if (!isOnline.value || container.authRepository.currentUid().isNullOrBlank()) return
        viewModelScope.launch {
            container.backendGateway.updatePresence(true, hide)
            _statusBanner.value = if (hide) "Online status hidden." else "Online status visible."
        }
    }


    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _hasSubmittedAppeal = MutableStateFlow(false)
    val hasSubmittedAppeal: StateFlow<Boolean> = _hasSubmittedAppeal.asStateFlow()

    private var realtimeJob: Job? = null
    private var deptJob: Job? = null
    private var selfSyncJob: Job? = null

    private fun requireOnline(): Boolean {
        if (!container.networkMonitor.isOnlineNow()) {
            _statusBanner.value = "Internet is off. Please turn on internet to perform this action."
            return false
        }
        return true
    }

    fun ensureE2eeKeys(context: Context) {
        val uid = container.authRepository.currentUid() ?: return
        viewModelScope.launch {
            val pub = runCatching { E2eeCrypto.ensureLocalKeyPair(context, uid) }.getOrNull() ?: return@launch
            container.authRepository.publishPublicKey(pub)
        }
    }

    fun showTempBanner(message: String) {
        _statusBanner.value = message
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun refreshSession() {
        viewModelScope.launch {
            val online = container.networkMonitor.isOnlineNow()
            val uid = container.authRepository.currentUid()

            // 1. Instant launch from cache (< 50ms)
            val fastCached = container.authRepository.resolveCachedSessionFast()
            if (fastCached != null) {
                _sessionState.value = fastCached
                if (fastCached is SessionState.Ready) {
                    startDepartmentObserver()
                    startRealtimeListeners(fastCached.user)
                } else if (fastCached is SessionState.Banned) {
                    checkExistingAppeal(fastCached.ban.uid, fastCached.ban.bannedAtMillis)
                }
                if (!online) return@launch
            } else {
                _sessionState.value = SessionState.Loading
            }

            // 2. Attach real-time Firestore listeners on own user & ban docs (1-2s live updates)
            if (uid != null && online) {
                startSelfProfileAndBanObserver(uid)
                // 3. Direct Firestore SERVER read (~300ms, 0ms cold start) before Render wakes up
                launch {
                    val serverFast = container.authRepository.resolveServerSessionFast()
                    if (serverFast != null) {
                        applySessionTransition(serverFast, online)
                    }
                }
            }

            // 4. Full backend bootstrap (custom claims & migration)
            val liveState = container.authRepository.resolveSessionState(isOnline = online)
            applySessionTransition(liveState, online)
        }
    }

    fun syncOnResume() {
        val online = container.networkMonitor.isOnlineNow()
        val uid = container.authRepository.currentUid() ?: return
        if (!online) return
        viewModelScope.launch {
            startSelfProfileAndBanObserver(uid)
            val serverFast = container.authRepository.resolveServerSessionFast()
            if (serverFast != null) {
                applySessionTransition(serverFast, isOnline = true)
            }
        }
    }

    private fun applySessionTransition(newState: SessionState, isOnline: Boolean) {
        val previousReady = (_sessionState.value as? SessionState.Ready)?.user
        _sessionState.value = newState
        when (newState) {
            is SessionState.Ready -> {
                startDepartmentObserver()
                if (isOnline) {
                    viewModelScope.launch {
                        runCatching {
                            val token = FirebaseMessaging.getInstance().token.await()
                            container.authRepository.registerFcmToken(token)
                        }
                    }
                }
                val scopeChanged = previousReady == null ||
                    previousReady.role != newState.user.role ||
                    previousReady.departmentId != newState.user.departmentId
                if (scopeChanged) {
                    viewModelScope.launch { container.authRepository.refreshAuthToken() }
                    startRealtimeListeners(newState.user)
                }
            }
            is SessionState.NeedsRoleSelection -> {
                stopRealtimeListeners()
                startDepartmentObserver()
                viewModelScope.launch {
                    container.ownerRepository.loadDepartments().onSuccess { _departments.value = it }
                }
            }
            is SessionState.Banned -> {
                stopRealtimeListeners()
                checkExistingAppeal(newState.ban.uid, newState.ban.bannedAtMillis)
            }
            else -> stopRealtimeListeners()
        }
    }

    private fun startSelfProfileAndBanObserver(uid: String) {
        if (selfSyncJob?.isActive == true) return
        selfSyncJob = viewModelScope.launch {
            launch {
                container.authRepository.observeCurrentUser(uid).collect { updatedUser ->
                    if (updatedUser == null) return@collect
                    val cur = _sessionState.value
                    if (cur is SessionState.Ready && cur.user != updatedUser) {
                        val scopeChanged = cur.user.role != updatedUser.role ||
                            cur.user.departmentId != updatedUser.departmentId
                        _sessionState.value = SessionState.Ready(updatedUser)
                        if (scopeChanged) {
                            container.authRepository.refreshAuthToken()
                            startRealtimeListeners(updatedUser)
                        }
                    }
                }
            }
            launch {
                container.authRepository.observeCurrentBan(uid).collect { ban ->
                    val now = System.currentTimeMillis()
                    if (ban != null && ban.isCurrentlyEffective(now)) {
                        val user = (_sessionState.value as? SessionState.Ready)?.user
                        stopRealtimeListeners()
                        _sessionState.value = SessionState.Banned(user, ban, now)
                        checkExistingAppeal(ban.uid, ban.bannedAtMillis)
                    } else if (_sessionState.value is SessionState.Banned) {
                        val fresh = container.authRepository.resolveServerSessionFast()
                        if (fresh is SessionState.Ready) {
                            applySessionTransition(fresh, isOnline = true)
                        }
                    }
                }
            }
        }
    }

    private fun startDepartmentObserver() {
        if (deptJob?.isActive == true) return
        deptJob = viewModelScope.launch {
            container.ownerRepository.observeDepartments().collect { depts ->
                _departments.value = depts
                val user = (_sessionState.value as? SessionState.Ready)?.user
                if (user != null) {
                    NotificationHelper.syncDepartmentTopics(
                        isOwner = user.role == UserRole.OWNER,
                        userDepartmentId = user.departmentId,
                        allDepartmentIds = depts.map { it.id }
                    )
                }
            }
        }
    }

    private fun checkExistingAppeal(uid: String, bannedAtMillis: Long) {
        viewModelScope.launch {
            val appeals = container.ownerRepository.loadAppealsForUser(uid).getOrDefault(emptyList())
            _hasSubmittedAppeal.value = appeals.any {
                it.status.name == "PENDING" || (bannedAtMillis > 0L && it.createdAtMillis >= bannedAtMillis)
            }
        }
    }

    private fun startRealtimeListeners(user: UserAccount) {
        realtimeJob?.cancel()
        _olderBroadcasts.value = emptyList()
        NotificationHelper.syncDepartmentTopics(
            isOwner = user.role == UserRole.OWNER,
            userDepartmentId = user.departmentId,
            allDepartmentIds = _departments.value.map { it.id }
        )

        realtimeJob = viewModelScope.launch {
            launch {
                container.broadcastRepository.observeLatest(user, pageSize = 30).collect { page ->
                    val existingIds = page.items.map { it.id }.toSet()
                    val combined = page.items + _olderBroadcasts.value.filterNot { it.id in existingIds }
                    _broadcasts.value = combined
                    if (lastBroadcastSnapshot == null) lastBroadcastSnapshot = page.lastSnapshot
                    _hasMoreBroadcasts.value = page.hasMore
                }
            }
            launch {
                container.pollRepository.observePolls(user, limit = 30).collect { list ->
                    _polls.value = list
                    val map = mutableMapOf<String, Int>()
                    list.forEach { poll ->
                        val choice = runCatching {
                            container.pollRepository.getMyConfirmedOption(poll.id, user.uid)
                        }.getOrNull()
                        if (choice != null) map[poll.id] = choice
                    }
                    _myVotesByPoll.value = map
                }
            }
            launch { container.ownerRepository.observeStartupPopup().collect { _startupPopup.value = it } }
            launch {
                container.ownerRepository.observeDirectChats(user.uid).collect { chats ->
                    _directChats.value = chats
                    // Delivery is acknowledged by the high-priority FCM handler when the app
                    // is backgrounded, or by the active chat listener when it is foregrounded.
                    // Do not scan every message in every chat whenever the chat list changes.
                }
            }
            if (user.role == UserRole.ADMIN && user.verified) {
                launch { container.ownerRepository.observeMyAdminDirectMessages(user.uid).collect { _myAdminMessages.value = it } }
            }
            launch { container.ownerRepository.observeAppUpdate().collect { _appUpdate.value = it } }
            launch {
                container.ownerRepository.observeNotifications(user).collect {
                    _notifications.value = it
                }
            }
            if (user.role != UserRole.OWNER) {
                launch { container.ownerRepository.observeMyRoleRequests(user.uid).collect { _myRoleRequests.value = it } }
            }
            if (user.role == UserRole.OWNER) {
                launch { container.ownerRepository.observeAllRoleRequests().collect { _allRoleRequests.value = it } }
                launch { container.ownerRepository.observeUsers().collect { _users.value = it } }
                launch { container.ownerRepository.observeInvitations().collect { _invitations.value = it } }
                launch { container.ownerRepository.observeBans().collect { _bans.value = it } }
                launch { container.ownerRepository.observeAppeals().collect { _appeals.value = it } }
                launch { container.ownerRepository.observeAuditLogs().collect { _auditLogs.value = it } }
                launch { container.ownerRepository.observeAdminDirectMessages().collect { _adminMessages.value = it } }
            }
        }
    }

    private fun stopRealtimeListeners() {
        realtimeJob?.cancel()
        realtimeJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopRealtimeListeners()
        deptJob?.cancel()
        selfSyncJob?.cancel()
        dmMessagesJob?.cancel()
    }

    fun signInWithGoogle(context: Context) {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            _statusBanner.value = null
            val res = container.authRepository.signInWithGoogle(context)
            _isBusy.value = false
            res.onSuccess { refreshSession() }
                .onFailure { _statusBanner.value = it.message ?: "Google Sign-In failed." }
        }
    }

    fun completeSimpleOnboarding(
        displayName: String,
        termsAccepted: Boolean = true,
        privacyAccepted: Boolean = true,
        marketingAccepted: Boolean = false
    ) {
        if (!requireOnline() || _isBusy.value) return
        val cleanName = displayName.trim()
        if (cleanName.length < 2) {
            _statusBanner.value = "Please enter a valid name (min 2 characters)."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            container.authRepository.registerNormalUser("dept_1", termsAccepted, privacyAccepted, marketingAccepted)
                .onSuccess {
                    container.authRepository.updateDisplayName(cleanName)
                    _marketingConsent.value = marketingAccepted
                    refreshSession()
                }
                .onFailure { _statusBanner.value = it.message ?: "Setup failed." }
            _isBusy.value = false
        }
    }

    fun continueAsNormalUser(
        departmentId: String,
        termsAccepted: Boolean = true,
        privacyAccepted: Boolean = true,
        marketingAccepted: Boolean = false
    ) {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            container.authRepository.registerNormalUser(departmentId, termsAccepted, privacyAccepted, marketingAccepted)
                .onSuccess {
                    _marketingConsent.value = marketingAccepted
                    refreshSession()
                }
                .onFailure { _statusBanner.value = it.message ?: "Registration failed." }
            _isBusy.value = false
        }
    }

    fun joinAsAdmin(
        invitationCode: String,
        departmentId: String,
        termsAccepted: Boolean = true,
        privacyAccepted: Boolean = true,
        marketingAccepted: Boolean = false
    ) {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            container.authRepository.registerAdminWithInvitation(invitationCode, departmentId, termsAccepted, privacyAccepted, marketingAccepted)
                .onSuccess {
                    _marketingConsent.value = marketingAccepted
                    refreshSession()
                }
                .onFailure { _statusBanner.value = it.message ?: "Invalid or expired invitation code." }
            _isBusy.value = false
        }
    }

    fun loadConsentStatus() {
        viewModelScope.launch {
            container.authRepository.getMarketingConsentStatus()
                .onSuccess { _marketingConsent.value = it }
        }
    }

    fun withdrawConsent(scope: String, onDone: () -> Unit = {}) {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            container.authRepository.withdrawConsent(scope)
                .onSuccess {
                    _marketingConsent.value = false
                    _statusBanner.value = if (scope == "MARKETING") {
                        "Marketing consent withdrawn."
                    } else {
                        "Consent withdrawn."
                    }
                    onDone()
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to withdraw consent." }
            _isBusy.value = false
        }
    }

    fun signOut() {
        stopRealtimeListeners()
        deptJob?.cancel()
        selfSyncJob?.cancel()
        container.authRepository.signOut()
        _broadcasts.value = emptyList()
        _olderBroadcasts.value = emptyList()
        _polls.value = emptyList()
        _users.value = emptyList()
        _adminMessages.value = emptyList()
        _sessionState.value = SessionState.Unauthenticated
    }

    fun loadMoreBroadcasts() {
        val snap = lastBroadcastSnapshot ?: return
        if (!_hasMoreBroadcasts.value || _isBusy.value || !requireOnline()) return
        viewModelScope.launch {
            _isBusy.value = true
            container.broadcastRepository.loadPage(pageSize = 20, startAfter = snap).onSuccess { page ->
                _olderBroadcasts.value = _olderBroadcasts.value + page.items
                val existingIds = _broadcasts.value.map { it.id }.toSet()
                _broadcasts.value = _broadcasts.value + page.items.filterNot { it.id in existingIds }
                lastBroadcastSnapshot = page.lastSnapshot
                _hasMoreBroadcasts.value = page.hasMore
            }
            _isBusy.value = false
        }
    }

    fun sendBroadcast(
        text: String,
        targetScope: String,
        targetDepartmentIds: List<String>,
        onDone: () -> Unit
    ) {
        if (!requireOnline() || _isBusy.value) return
        val user = (_sessionState.value as? SessionState.Ready)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            container.broadcastRepository.createBroadcast(user, text, targetScope, targetDepartmentIds)
                .onSuccess { broadcastId ->
                    val senderLabel = when {
                        user.role == UserRole.OWNER -> "Message by Owner"
                        user.verified -> user.displayName
                        else -> "Admin • ${user.displayName}"
                    }
                    launch {
                        container.backendGateway.notifyBroadcast(
                            title = senderLabel,
                            body = text.trim().take(160),
                            targetScope = targetScope,
                            targetDepartmentIds = targetDepartmentIds,
                            broadcastId = broadcastId
                        )
                    }
                    _statusBanner.value = "Broadcast published."
                    onDone()
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to send broadcast." }
            _isBusy.value = false
        }
    }

    fun editBroadcast(broadcastId: String, newText: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.broadcastRepository.updateBroadcast(broadcastId, newText)
                .onSuccess { _statusBanner.value = "Broadcast updated." }
                .onFailure { _statusBanner.value = it.message ?: "Failed to update broadcast." }
        }
    }

    fun deleteBroadcast(broadcastId: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.broadcastRepository.deleteBroadcast(broadcastId)
                .onSuccess { _statusBanner.value = "Broadcast deleted." }
                .onFailure { _statusBanner.value = it.message ?: "Failed to delete broadcast." }
        }
    }

    fun createPoll(question: String, options: List<String>, closesAtMillis: Long?, onDone: () -> Unit) {
        if (!requireOnline() || _isBusy.value) return
        val user = (_sessionState.value as? SessionState.Ready)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            container.pollRepository.createPoll(user, question, options, closesAtMillis)
                .onSuccess { pollId ->
                    launch {
                        container.backendGateway.notifyPoll(
                            title = if (user.role == UserRole.OWNER) "New Poll by Owner" else "New Poll in USSADHK",
                            body = question.trim().take(160),
                            type = "POLL_NEW",
                            departmentId = if (user.role == UserRole.OWNER) "ALL" else user.departmentId,
                            pollId = pollId
                        )
                    }
                    _statusBanner.value = "Poll created."
                    onDone()
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to create poll." }
            _isBusy.value = false
        }
    }

    fun confirmVote(pollId: String, optionIndex: Int) {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            container.pollRepository.confirmVote(pollId, optionIndex)
                .onSuccess {
                    _myVotesByPoll.value = _myVotesByPoll.value + (pollId to optionIndex)
                    _statusBanner.value = "Vote confirmed and locked."
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to confirm vote." }
            _isBusy.value = false
        }
    }

    fun loadPollVoters(pollId: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.pollRepository.loadVoterList(pollId)
                .onSuccess { _selectedPollVoters.value = it }
                .onFailure { _statusBanner.value = it.message ?: "Voter list unavailable." }
        }
    }

    fun publishPollResults(poll: Poll) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.pollRepository.publishResults(poll.id)
                .onSuccess {
                    launch {
                        container.backendGateway.notifyPoll(
                            title = "Poll Results Published",
                            body = "Tap to view the published poll results in USSADHK.",
                            type = "POLL_PUBLISHED",
                            departmentId = poll.departmentId,
                            pollId = poll.id
                        )
                    }
                    _statusBanner.value = "Poll results published."
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun closePoll(poll: Poll) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.pollRepository.closePoll(poll.id)
                .onSuccess {
                    launch {
                        container.backendGateway.notifyPoll(
                            title = "Poll Closed",
                            body = "Voting has closed for a poll in USSADHK.",
                            type = "POLL_CLOSED",
                            departmentId = poll.departmentId,
                            pollId = poll.id
                        )
                    }
                    _statusBanner.value = "Poll closed."
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun deletePoll(pollId: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.pollRepository.deletePoll(pollId)
                .onSuccess { _statusBanner.value = "Poll deleted." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun deleteAdminDirectMessage(msgId: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.deleteAdminDirectMessage(msgId)
                .onSuccess { _statusBanner.value = "Message deleted." }
                .onFailure { _statusBanner.value = it.message ?: "Failed to delete message." }
        }
    }

    fun closeDirectChatMessages() {
        dmMessagesJob?.cancel()
        dmMessagesJob = null
        peerPresenceReg?.remove()
        peerPresenceReg = null
        activeOpenChatId = ""
        _isDmMessagesLoading.value = false
        _activeDmMessages.value = emptyList()
        _pendingDmMessages.value = emptyList()
    }

    fun openDirectChatMessages(context: Context, chatId: String, peerUid: String) {
        NotificationHelper.clearDirectMessageNotifications(context, chatId)
        dmMessagesJob?.cancel()
        peerPresenceReg?.remove()
        _peerPresence.value = "OFFLINE"
        if (peerUid.isNotBlank()) {
            peerPresenceReg = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(peerUid)
                .addSnapshotListener { snap, _ ->
                    val hide = snap?.getBoolean("hideOnline") == true
                    val online = snap?.getBoolean("online") == true
                    _peerPresence.value = when {
                        hide -> "HIDE"
                        online -> "ONLINE"
                        else -> "OFFLINE"
                    }
                }
        }
        activeOpenChatId = chatId
        val appCtx = context.applicationContext.also { cachedAppContext = it }
        val myUid = container.authRepository.currentUid() ?: ""
        val hiddenAtInit = _directChats.value.firstOrNull { it.id == chatId }?.hiddenBefore?.get(myUid) ?: 0L
        val rawLocal = dmMessagesCache[chatId]
            ?: if (myUid.isNotBlank()) DmLocalCache.loadMessages(appCtx, myUid, chatId) else emptyList()
        val deletedIdsInit = getLocallyDeletedMsgIds(appCtx, chatId)
        val visibleLocal = rawLocal.filter { (hiddenAtInit <= 0L || it.createdAtMillis > hiddenAtInit) && it.id !in deletedIdsInit }
        if (visibleLocal.isNotEmpty()) {
            dmMessagesCache[chatId] = visibleLocal
        }
        _activeDmMessages.value = visibleLocal
        _pendingDmMessages.value = pendingByChat[chatId].orEmpty()
        _isDmMessagesLoading.value = visibleLocal.isEmpty()
        dmMessagesJob = viewModelScope.launch {
            val peerPub = peerPublicKeyCache[peerUid]
                ?: container.ownerRepository.fetchUserPublicKey(peerUid).also { key ->
                    if (key.isNotBlank()) peerPublicKeyCache[peerUid] = key
                }
            container.ownerRepository.observeDirectMessages(chatId).collect { list ->
                val hiddenAt = _directChats.value.firstOrNull { it.id == chatId }?.hiddenBefore?.get(myUid) ?: 0L
                val merged = withContext(Dispatchers.Default) {
                    val decrypted = list
                        .filter { hiddenAt <= 0L || it.createdAtMillis > hiddenAt }
                        .map { msg ->
                            val rawHash = msg.messageText.hashCode() * 31 + msg.imageData.hashCode()
                            val cached = decryptedMsgCache[msg.id]
                            if (cached != null && decryptedRawHashCache[msg.id] == rawHash && cached.viewed == msg.viewed && !cached.imageData.startsWith("MEDIA_REF|")) return@map cached
                            val resultMsg = if (msg.isEncrypted && peerPub.isNotBlank() && myUid.isNotBlank()) {
                            msg.copy(
                                messageText = if (msg.messageText.isNotBlank()) {
                                    E2eeCrypto.decryptFromPeer(appCtx, myUid, peerPub, msg.messageText)
                                } else "",
                                imageData = if (msg.imageData.isNotBlank()) {
                                    val decImg = E2eeCrypto.decryptFromPeer(appCtx, myUid, peerPub, msg.imageData)
                                    if (decImg.startsWith("MEDIA_REF|")) {
                                        val mId = decImg.removePrefix("MEDIA_REF|")
                                        resolvedMediaCache[mId]
                                            ?: readMediaDiskCache(appCtx, myUid, mId)?.also { resolvedMediaCache[mId] = it }
                                            ?: run {
                                                val fetchedCiphertext = container.ownerRepository.downloadMediaFull(mId).getOrNull()
                                                val fetched = if (!fetchedCiphertext.isNullOrBlank()) {
                                                    E2eeCrypto.decryptFromPeer(appCtx, myUid, peerPub, fetchedCiphertext)
                                                } else ""
                                                if (fetched.isNotBlank() && !fetched.startsWith("🔒")) {
                                                    resolvedMediaCache[mId] = fetched
                                                    writeMediaDiskCache(appCtx, myUid, mId, fetched)
                                                    fetched
                                                } else "🔒 Encrypted media could not be decrypted"
                                            }
                                    } else decImg
                                } else ""
                            )
                            } else msg
                            if (!resultMsg.imageData.startsWith("MEDIA_REF|")) {
                                decryptedMsgCache[msg.id] = resultMsg
                                decryptedRawHashCache[msg.id] = rawHash
                            }
                            resultMsg
                        }
                    val deletedIds = getLocallyDeletedMsgIds(appCtx, chatId)
                    val liveStatusById = list.associateBy { it.id }
                    val syncedDecrypted = decrypted.map { m ->
                        val live = liveStatusById[m.id]
                        if (live != null) m.copy(delivered = live.delivered || m.delivered, read = live.read || m.read) else m
                    }
                    val mergedAll = if (myUid.isNotBlank()) DmLocalCache.mergeServerMessages(appCtx, myUid, chatId, syncedDecrypted) else syncedDecrypted
                    mergedAll.filterNot { it.id in deletedIds }
                }
                dmMessagesCache[chatId] = merged
                _activeDmMessages.value = merged
                if (myUid.isNotBlank() && isOnline.value) {
                    val toRead = if (activeOpenChatId == chatId) list.filter { it.senderUid != myUid && !it.read && it.id !in markedReadIds && it.id !in inFlightReadIds }.map { it.id } else emptyList()
                    val toDeliver = list.filter { it.senderUid != myUid && !it.delivered && it.id !in markedDeliveredIds && it.id !in inFlightDeliveredIds && it.id !in toRead }.map { it.id }
                    if (toRead.isNotEmpty()) markReadAsync(chatId, toRead)
                    if (toDeliver.isNotEmpty()) markDeliveredAsync(chatId, toDeliver)
                }
                val remainingPending = pendingByChat[chatId].orEmpty().filterNot { pending ->
                    merged.any { real ->
                        real.senderUid == pending.senderUid &&
                            real.messageType == pending.messageType &&
                            kotlin.math.abs(real.createdAtMillis - pending.createdAtMillis) < 45_000L &&
                            (
                                (pending.messageType == "TEXT" && real.messageText == pending.messageText) ||
                                (pending.messageType == "IMAGE" && real.imageData == pending.imageData)
                            )
                    }
                }
                pendingByChat[chatId] = remainingPending
                _pendingDmMessages.value = remainingPending
                _isDmMessagesLoading.value = false
            }
        }
    }

    fun searchDmRecipient(permanentId: String, onFound: (DmRecipient) -> Unit) {
        val cleanId = permanentId.trim().uppercase()
        if (cleanId.isEmpty()) return
        // Instant local match first so user appears immediately without waiting
        val existingChat = _directChats.value.firstOrNull { chat ->
            chat.participantIds.values.any { it.equals(cleanId, ignoreCase = true) }
        }
        if (existingChat != null) {
            val uid = existingChat.participantIds.entries.firstOrNull { it.value.equals(cleanId, ignoreCase = true) }?.key ?: ""
            if (uid.isNotBlank()) {
                onFound(
                    DmRecipient(
                        uid = uid,
                        displayName = existingChat.participantNames[uid] ?: cleanId,
                        permanentId = cleanId,
                        role = UserRole.fromString(existingChat.participantRoles[uid]) ?: UserRole.NORMAL_USER,
                        verified = existingChat.participantVerified[uid] ?: false
                    )
                )
                return
            }
        }
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.searchDmRecipient(cleanId)
                .onSuccess { onFound(it) }
                .onFailure { _statusBanner.value = it.message ?: "User not found." }
        }
    }

    fun toggleNearbyScanning(context: Context, enabled: Boolean) {
        OfflineNearbyManager.setScanning(context.applicationContext, enabled)
    }

    fun toggleDiscoverableInScan(context: Context, enabled: Boolean) {
        OfflineNearbyManager.setDiscoverableInScan(context.applicationContext, enabled)
    }

    fun startOfflineMode(context: Context, user: UserAccount) {
        val appCtx = context.applicationContext.also { cachedAppContext = it }
        _offlineChats.value = DmLocalCache.loadOfflineChats(appCtx, user.uid)
        _offlineBlockedUids.value = DmLocalCache.loadBlockedUids(appCtx, user.uid)
        OfflineNearbyManager.start(
            context = appCtx,
            uid = user.uid,
            permanentId = user.permanentId,
            displayName = user.displayName
        ) { chatId, msg, senderName, senderPid ->
            val updated = DmLocalCache.appendMessage(appCtx, user.uid, chatId, msg)
            dmMessagesCache[chatId] = updated
            val preview = if (msg.messageType == "IMAGE") "Photo (1x)" else msg.messageText.take(60)
            DmLocalCache.saveOfflineChatMeta(
                appCtx,
                user.uid,
                chatId,
                msg.senderUid,
                senderName,
                senderPid,
                preview,
                msg.createdAtMillis
            )
            _offlineChats.value = DmLocalCache.loadOfflineChats(appCtx, user.uid)
            if (activeOpenChatId == chatId) {
                _activeDmMessages.value = updated
            } else {
                val title = if (senderPid.isNotBlank()) "$senderName ($senderPid)" else senderName
                NotificationHelper.showNotification(
                    context = appCtx,
                    channelId = NotificationHelper.CHANNEL_BROADCASTS,
                    title = title,
                    body = "You received a personal message",
                    navType = "DIRECT_MESSAGE",
                    targetId = chatId,
                    dedupKey = msg.id
                )
                if (isOnline.value && msg.id.isNotBlank() && !msg.id.startsWith("offline_") && msg.id !in markedDeliveredIds) {
                    markDeliveredAsync(chatId, listOf(msg.id))
                }
            }
        }
        flushPendingOutbox(appCtx)
    }

    fun stopOfflineMode(context: Context) {
        OfflineNearbyManager.stop(context.applicationContext)
    }

    fun flushPendingOutbox(context: Context) {
        val appCtx = context.applicationContext.also { cachedAppContext = it }
        val myUid = container.authRepository.currentUid() ?: return
        val blockSyncs = DmLocalCache.loadPendingBlockSyncs(appCtx, myUid)
        if (isOnline.value && blockSyncs.isNotEmpty()) {
            viewModelScope.launch {
                blockSyncs.forEach { b ->
                    container.ownerRepository.setDmBlocked(b.chatId, b.blocked)
                        .onSuccess { DmLocalCache.removePendingBlockSync(appCtx, myUid, b.chatId) }
                }
            }
        }
        val outbox = DmLocalCache.loadOutbox(appCtx, myUid)
        if (outbox.isEmpty()) return

        viewModelScope.launch {
            outbox.forEach { item ->
                if (OfflineNearbyManager.isPeerConnected(item.targetUid) || (!isOnline.value && OfflineNearbyManager.hasMeshPath())) {
                    val sent = OfflineNearbyManager.sendOfflineMessage(
                        context = appCtx,
                        targetUid = item.targetUid,
                        chatId = item.chatId,
                        messageType = item.messageType,
                        messageText = item.messageText,
                        imageBase64 = item.imageData,
                        createdAt = item.createdAtMillis
                    )
                    if (sent != null) {
                        val updated = DmLocalCache.appendMessage(appCtx, myUid, item.chatId, sent)
                        dmMessagesCache[item.chatId] = updated
                        if (activeOpenChatId == item.chatId) _activeDmMessages.value = updated
                        DmLocalCache.removeOutbox(appCtx, myUid, item.tempId)
                        _pendingDmMessages.value = _pendingDmMessages.value.filterNot { it.id == item.tempId }
                    }
                } else if (isOnline.value) {
                    E2eeCrypto.ensureLocalKeyPair(appCtx, myUid)
                    val peerPub = peerPublicKeyCache[item.targetUid]
                        ?: container.ownerRepository.fetchUserPublicKey(item.targetUid).also { k ->
                            if (k.isNotBlank()) peerPublicKeyCache[item.targetUid] = k
                        }
                    val rawContent = if (item.messageType == "IMAGE") item.imageData else item.messageText
                    val (payload, encrypted) = E2eeCrypto.encryptForPeer(appCtx, myUid, peerPub, rawContent)
                    if (!encrypted || !payload.startsWith("E2EE:")) {
                        _statusBanner.value = "Queued message not sent: secure encryption could not be established."
                        return@forEach
                    }
                    val res = if (item.messageType == "IMAGE") {
                        container.ownerRepository.sendDirectMessage(item.targetUid, "IMAGE", "", payload, encrypted)
                    } else {
                        container.ownerRepository.sendDirectMessage(item.targetUid, "TEXT", payload, "", encrypted)
                    }
                    res.onSuccess {
                        DmLocalCache.removeOutbox(appCtx, myUid, item.tempId)
                        _pendingDmMessages.value = _pendingDmMessages.value.filterNot { it.id == item.tempId }
                    }
                }
            }
        }
    }

    fun sendDirectMessage(context: Context, targetUid: String, text: String, onChatReady: (String) -> Unit) {
        val appCtx = context.applicationContext.also { cachedAppContext = it }
        val myUid = container.authRepository.currentUid() ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val participants = listOf(myUid, targetUid).sorted()
        val computedChatId = "${participants[0]}_${participants[1]}"
        val tempId = "pending_${System.currentTimeMillis()}"
        val now = System.currentTimeMillis()

        // 1. If peer is in Nearby range -> send directly over Bluetooth/Wi-Fi Direct (works even if receiver is offline)!
        if (OfflineNearbyManager.isPeerConnected(targetUid) || (!isOnline.value && OfflineNearbyManager.hasMeshPath())) {
            val sent = OfflineNearbyManager.sendOfflineMessage(
                context = appCtx,
                targetUid = targetUid,
                chatId = computedChatId,
                messageType = "TEXT",
                messageText = clean,
                imageBase64 = "",
                createdAt = now
            )
            if (sent != null) {
                val updated = DmLocalCache.appendMessage(appCtx, myUid, computedChatId, sent)
                dmMessagesCache[computedChatId] = updated
                if (activeOpenChatId == computedChatId) _activeDmMessages.value = updated
                onChatReady(computedChatId)
                return
            }
        }

        val optimistic = DirectMessage(
            id = tempId,
            senderUid = myUid,
            messageType = "TEXT",
            messageText = clean,
            createdAtMillis = now
        )
        addPendingMsg(computedChatId, optimistic)

        // 2. If offline & out of range -> queue in outbox until online or peer comes in range
        if (!isOnline.value) {
            DmLocalCache.enqueueOutbox(
                appCtx,
                myUid,
                PendingOutboxItem(tempId, targetUid, computedChatId, "TEXT", clean, "", now)
            )
            _statusBanner.value = "Offline: Message queued. Will send automatically when online or nearby."
            return
        }

        // 3. Online -> send via server
        viewModelScope.launch {
            E2eeCrypto.ensureLocalKeyPair(appCtx, myUid)
            val peerPub = peerPublicKeyCache[targetUid]
                ?: container.ownerRepository.fetchUserPublicKey(targetUid).also { k ->
                    if (k.isNotBlank()) peerPublicKeyCache[targetUid] = k
                }
            val (payload, encrypted) = E2eeCrypto.encryptForPeer(appCtx, myUid, peerPub, clean)
            if (!encrypted || !payload.startsWith("E2EE:")) {
                removePendingMsg(computedChatId, tempId)
                _statusBanner.value = "Message not sent: secure encryption could not be established."
                return@launch
            }
            container.ownerRepository.sendDirectMessage(targetUid, "TEXT", payload, "", encrypted)
                .onSuccess { chatId ->
                    removePendingMsg(computedChatId, tempId)
                    _uploadProgressByTempId.value = _uploadProgressByTempId.value - tempId
                    onChatReady(chatId)
                }
                .onFailure { err ->
                    val msg = err.message ?: ""
                    val isNetErr = msg.contains("resolve host", ignoreCase = true) ||
                        msg.contains("connect", ignoreCase = true) ||
                        msg.contains("timeout", ignoreCase = true) ||
                        msg.contains("network", ignoreCase = true)
                    if (isNetErr) {
                        DmLocalCache.enqueueOutbox(
                            appCtx,
                            myUid,
                            PendingOutboxItem(tempId, targetUid, computedChatId, "TEXT", clean, "", now)
                        )
                        _statusBanner.value = "Offline: Message queued. Will send automatically when online or nearby."
                    } else {
                        removePendingMsg(computedChatId, tempId)
                        _statusBanner.value = msg.ifBlank { "Unable to send message." }
                    }
                }
        }
    }

    fun sendDirectMediaPayloadAsync(
        context: Context,
        targetUid: String,
        uris: List<Triple<android.net.Uri, String, String>>,
        maxViews: Int,
        viewSeconds: Int,
        onChatReady: (String) -> Unit
    ) {
        val appCtx = context.applicationContext.also { cachedAppContext = it }
        viewModelScope.launch(Dispatchers.IO) {
            uris.forEach { (uri, name, mimeType) ->
                val encoded = if (mimeType.startsWith("image/")) {
                    runCatching {
                        val raw = appCtx.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it) } ?: return@runCatching null
                        val maxDim = 1600
                        val scale = minOf(1f, maxDim.toFloat() / maxOf(raw.width, raw.height).toFloat())
                        val scaled = if (scale < 1f) {
                            android.graphics.Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
                        } else raw
                        val out = java.io.ByteArrayOutputStream()
                        scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, out)
                        val b64 = android.util.Base64.encodeToString(out.toByteArray(), android.util.Base64.NO_WRAP)
                        val safeName = name.replace("|", "_")
                        "USSADHK_MEDIA|IMAGE|$maxViews|$viewSeconds|$safeName|$mimeType|$b64"
                    }.getOrNull()
                } else {
                    runCatching {
                        val bytes = appCtx.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@runCatching null
                        val b64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                        val kind = if (mimeType.startsWith("video/")) "VIDEO" else "FILE"
                        val safeName = name.replace("|", "_")
                        "USSADHK_MEDIA|$kind|$maxViews|$viewSeconds|$safeName|$mimeType|$b64"
                    }.getOrNull()
                }
                if (encoded != null) {
                    sendDirectPhoto(appCtx, targetUid, encoded, onChatReady)
                }
            }
        }
    }

    fun sendDirectPhoto(context: Context, targetUid: String, base64Jpeg: String, onChatReady: (String) -> Unit) {
        val appCtx = context.applicationContext.also { cachedAppContext = it }
        val myUid = container.authRepository.currentUid() ?: return
        val participants = listOf(myUid, targetUid).sorted()
        val computedChatId = "${participants[0]}_${participants[1]}"
        val tempId = "pending_img_${System.currentTimeMillis()}"
        val now = System.currentTimeMillis()

        if (OfflineNearbyManager.isPeerConnected(targetUid) || (!isOnline.value && OfflineNearbyManager.hasMeshPath())) {
            val sent = OfflineNearbyManager.sendOfflineMessage(
                context = appCtx,
                targetUid = targetUid,
                chatId = computedChatId,
                messageType = "IMAGE",
                messageText = "",
                imageBase64 = base64Jpeg,
                createdAt = now
            )
            if (sent != null) {
                val updated = DmLocalCache.appendMessage(appCtx, myUid, computedChatId, sent)
                dmMessagesCache[computedChatId] = updated
                if (activeOpenChatId == computedChatId) _activeDmMessages.value = updated
                onChatReady(computedChatId)
                return
            }
        }

        val optimistic = DirectMessage(id = tempId, senderUid = myUid, messageType = "IMAGE", messageText = "", imageData = base64Jpeg, createdAtMillis = now)
        addPendingMsg(computedChatId, optimistic)

        if (!isOnline.value) {
            DmLocalCache.enqueueOutbox(
                appCtx,
                myUid,
                PendingOutboxItem(tempId, targetUid, computedChatId, "IMAGE", "", base64Jpeg, now)
            )
            _statusBanner.value = "Offline: Photo queued. Will send automatically when online or nearby."
            return
        }

        viewModelScope.launch {
            E2eeCrypto.ensureLocalKeyPair(appCtx, myUid)
            val peerPub = peerPublicKeyCache[targetUid]
                ?: container.ownerRepository.fetchUserPublicKey(targetUid).also { k ->
                    if (k.isNotBlank()) peerPublicKeyCache[targetUid] = k
                }
            val chunkSize = 450_000
            val finalMediaString = if (base64Jpeg.length > chunkSize) {
                val mediaId = "m_${myUid.take(6)}_${System.currentTimeMillis()}"
                // Encrypt media BEFORE uploading chunks. The backend must only ever receive ciphertext.
                val (encryptedMedia, mediaEncrypted) = E2eeCrypto.encryptForPeer(appCtx, myUid, peerPub, base64Jpeg)
                if (!mediaEncrypted || !encryptedMedia.startsWith("E2EE:")) {
                    removePendingMsg(computedChatId, tempId)
                    _uploadProgressByTempId.value = _uploadProgressByTempId.value - tempId
                    _statusBanner.value = "Media not uploaded: secure encryption could not be established."
                    return@launch
                }
                val chunks = encryptedMedia.chunked(chunkSize)
                var uploadErr: String? = null
                _uploadProgressByTempId.value = _uploadProgressByTempId.value + (tempId to 5)
                for ((idx, part) in chunks.withIndex()) {
                    val res = container.ownerRepository.uploadMediaChunk(mediaId, idx, chunks.size, part)
                    res.onFailure { err -> uploadErr = err.message ?: "Chunk upload failed" }
                    if (uploadErr != null) break
                    val pct = 10 + (((idx + 1) * 85) / chunks.size)
                    _uploadProgressByTempId.value = _uploadProgressByTempId.value + (tempId to pct.coerceIn(10, 95))
                }
                if (uploadErr != null) {
                    removePendingMsg(computedChatId, tempId)
                    _uploadProgressByTempId.value = _uploadProgressByTempId.value - tempId
                    _statusBanner.value = uploadErr!!
                    return@launch
                }
                resolvedMediaCache[mediaId] = base64Jpeg
                writeMediaDiskCache(appCtx, myUid, mediaId, base64Jpeg)
                _uploadProgressByTempId.value = _uploadProgressByTempId.value + (tempId to 98)
                "MEDIA_REF|$mediaId"
            } else {
                base64Jpeg
            }
            val (payload, encrypted) = E2eeCrypto.encryptForPeer(appCtx, myUid, peerPub, finalMediaString)
            if (!encrypted || !payload.startsWith("E2EE:")) {
                removePendingMsg(computedChatId, tempId)
                _uploadProgressByTempId.value = _uploadProgressByTempId.value - tempId
                _statusBanner.value = "Media not sent: secure encryption could not be established."
                return@launch
            }
            container.ownerRepository.sendDirectMessage(targetUid, "IMAGE", "", payload, encrypted)
                .onSuccess { chatId ->
                    removePendingMsg(computedChatId, tempId)
                    _uploadProgressByTempId.value = _uploadProgressByTempId.value - tempId
                    onChatReady(chatId)
                }
                .onFailure { err ->
                    val msg = err.message ?: ""
                    val isNetErr = msg.contains("resolve host", ignoreCase = true) ||
                        msg.contains("connect", ignoreCase = true) ||
                        msg.contains("timeout", ignoreCase = true) ||
                        msg.contains("network", ignoreCase = true)
                    if (isNetErr) {
                        DmLocalCache.enqueueOutbox(
                            appCtx,
                            myUid,
                            PendingOutboxItem(tempId, targetUid, computedChatId, "IMAGE", "", base64Jpeg, now)
                        )
                        _statusBanner.value = "Offline: Photo queued. Will send automatically when online or nearby."
                    } else {
                        removePendingMsg(computedChatId, tempId)
                        _statusBanner.value = msg.ifBlank { "Unable to send photo." }
                    }
                }
        }
    }

    fun markDmPhotoLocallyOpened(msgId: String) {
        _locallyViewedPhotoIds.value = _locallyViewedPhotoIds.value + msgId
    }

    fun markDmPhotoViewed(chatId: String, msgId: String) {
        _locallyViewedPhotoIds.value = _locallyViewedPhotoIds.value + msgId
        dmMessagesCache[chatId] = dmMessagesCache[chatId]?.map { msg ->
            if (msg.id == msgId) msg.copy(viewed = true, imageData = "") else msg
        } ?: emptyList()
        cachedAppContext?.let { ctx ->
            val uid = container.authRepository.currentUid()
            if (!uid.isNullOrBlank()) {
                DmLocalCache.markPhotoViewed(ctx, uid, chatId, msgId)
            }
        }
        viewModelScope.launch {
            container.ownerRepository.markDmPhotoViewed(chatId, msgId)
        }
    }

    fun deleteDirectChat(chatId: String, onDone: () -> Unit = {}) {
        dmMessagesCache.remove(chatId)
        cachedAppContext?.let { ctx ->
            val uid = container.authRepository.currentUid()
            if (!uid.isNullOrBlank()) {
                DmLocalCache.deleteChat(ctx, uid, chatId)
            }
        }
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.deleteDirectChat(chatId)
                .onSuccess {
                    _statusBanner.value = "Chat deleted."
                    onDone()
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to delete chat." }
        }
    }

    fun setDmMuted(chatId: String, muted: Boolean) {
        val myUid = container.authRepository.currentUid() ?: return
        _directChats.value = _directChats.value.map { c -> if (c.id == chatId) c.copy(mutedBy = c.mutedBy + (myUid to muted)) else c }
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.setDmMuted(chatId, muted)
                .onSuccess { _statusBanner.value = if (muted) "Notifications muted for this user." else "Notifications enabled for this user." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun setDmBlocked(chatId: String, blocked: Boolean, peerUid: String = "") {
        val myUid = container.authRepository.currentUid() ?: return
        _directChats.value = _directChats.value.map { c -> if (c.id == chatId) c.copy(blockedBy = c.blockedBy + (myUid to blocked)) else c }
        val resolvedPeer = peerUid.ifBlank {
            chatId.split("_").firstOrNull { it != myUid } ?: ""
        }
        cachedAppContext?.let { ctx ->
            if (resolvedPeer.isNotBlank()) {
                DmLocalCache.setBlocked(ctx, myUid, resolvedPeer, blocked)
                _offlineBlockedUids.value = DmLocalCache.loadBlockedUids(ctx, myUid)
            }
        }
        if (!isOnline.value) {
            cachedAppContext?.let { ctx ->
                DmLocalCache.enqueueBlockSync(ctx, myUid, PendingBlockSyncItem(chatId, resolvedPeer, blocked))
            }
            _statusBanner.value = if (blocked) {
                "User blocked offline. Will sync to server when internet is back."
            } else {
                "User unblocked offline. Will sync to server when internet is back."
            }
            return
        }
        viewModelScope.launch {
            container.ownerRepository.setDmBlocked(chatId, blocked)
                .onSuccess { _statusBanner.value = if (blocked) "User blocked." else "User unblocked." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun setDmReplyPermission(chatId: String, allowed: Boolean) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.setDmReplyPermission(chatId, allowed)
                .onSuccess {
                    _statusBanner.value = if (allowed) "Reply allowed for this user." else "Reply disabled for this user."
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun deleteAppeal(appealId: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.deleteAppeal(appealId)
                .onSuccess { _statusBanner.value = "Appeal deleted." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun clearReviewedAppeals() {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.clearReviewedAppeals()
                .onSuccess { _statusBanner.value = "Reviewed appeals cleared." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun deleteInactiveBan(uid: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.deleteInactiveBan(uid)
                .onSuccess { _statusBanner.value = "Ban record deleted." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun deleteAuditLogs(ids: List<String>, deleteAll: Boolean = false, onDone: () -> Unit = {}) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.deleteAuditLogs(ids, deleteAll)
                .onSuccess {
                    _statusBanner.value = "Audit logs deleted."
                    onDone()
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun sendAdminDirectMessage(text: String, onDone: () -> Unit) {
        if (!requireOnline() || _isBusy.value) return
        val user = (_sessionState.value as? SessionState.Ready)?.user ?: return
        viewModelScope.launch {
            _isBusy.value = true
            container.ownerRepository.sendAdminDirectMessage(user, text)
                .onSuccess {
                    _statusBanner.value = "Message sent to Owner."
                    onDone()
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to send message." }
            _isBusy.value = false
        }
    }

    fun saveStartupPopup(
        enabled: Boolean,
        message: String,
        imageBase64: String,
        linkUrl: String,
        linkLabel: String,
        onDone: () -> Unit = {}
    ) {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            container.ownerRepository.saveStartupPopup(enabled, message, imageBase64, linkUrl, linkLabel)
                .onSuccess {
                    _statusBanner.value = if (enabled) "Startup Popup enabled!" else "Startup Popup disabled & image cleared."
                    onDone()
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to save popup." }
            _isBusy.value = false
        }
    }

    fun publishAppUpdate(enabled: Boolean, latestVersion: String, downloadUrl: String, forceUpdate: Boolean = false, onDone: () -> Unit = {}) {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            container.ownerRepository.publishAppUpdate(enabled, latestVersion, downloadUrl, forceUpdate)
                .onSuccess {
                    _statusBanner.value = if (enabled) "Update v$latestVersion published & users notified!" else "Update alert disabled."
                    onDone()
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to publish update." }
            _isBusy.value = false
        }
    }

    fun createDepartment(name: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.createDepartment(name)
                .onSuccess { _statusBanner.value = "Department created." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun deleteDepartment(deptId: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.deleteDepartment(deptId)
                .onSuccess { _statusBanner.value = "Department deleted." }
                .onFailure { _statusBanner.value = it.message ?: "Failed to delete department." }
        }
    }

    fun renameDepartment(deptId: String, name: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.renameDepartment(deptId, name)
                .onSuccess { _statusBanner.value = "Department renamed." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun changeUserDepartment(uid: String, deptId: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.changeUserDepartment(uid, deptId)
                .onSuccess {
                    _users.value = _users.value.map { if (it.uid == uid) it.copy(departmentId = deptId) else it }
                    _statusBanner.value = "User department updated."
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun deleteOwnAccount() {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            container.authRepository.deleteOwnAccount()
                .onSuccess {
                    stopRealtimeListeners()
                    deptJob?.cancel()
                    selfSyncJob?.cancel()
                    _broadcasts.value = emptyList()
                    _olderBroadcasts.value = emptyList()
                    _polls.value = emptyList()
                    _users.value = emptyList()
                    _adminMessages.value = emptyList()
                    _sessionState.value = SessionState.Unauthenticated
                }
                .onFailure { _statusBanner.value = it.message ?: "Unable to delete account." }
            _isBusy.value = false
        }
    }

    fun deleteUserByOwner(targetUid: String) {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            container.ownerRepository.deleteUserByOwner(targetUid)
                .onSuccess {
                    _users.value = _users.value.filterNot { it.uid == targetUid }
                    _statusBanner.value = "User account permanently deleted."
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to delete user account." }
            _isBusy.value = false
        }
    }

    fun updateUserPermanentId(uid: String, newPermanentId: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.updateUserPermanentId(uid, newPermanentId)
                .onSuccess {
                    val cleanId = newPermanentId.trim().uppercase()
                    _users.value = _users.value.map { if (it.uid == uid) it.copy(permanentId = cleanId) else it }
                    _statusBanner.value = "Unique ID updated."
                    if (uid == container.authRepository.currentUid()) {
                        container.authRepository.resolveServerSessionFast()?.let {
                            applySessionTransition(it, isOnline = true)
                        }
                    }
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to update Unique ID." }
        }
    }

    fun updateDisplayName(newName: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            _isBusy.value = true
            container.authRepository.updateDisplayName(newName)
                .onSuccess {
                    refreshSession()
                    _statusBanner.value = "Display name updated."
                }
                .onFailure { _statusBanner.value = it.message ?: "Unable to update name." }
            _isBusy.value = false
        }
    }

    fun searchUserByPermanentId(id: String, onResult: (UserAccount?) -> Unit) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.searchByPermanentId(id)
                .onSuccess { onResult(it) }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun createInvitation(hours: Int = 72) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.createInvitation(hours)
                .onSuccess { (code, _) -> _statusBanner.value = "Generated Admin Code: $code" }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun revokeInvitation(code: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.revokeInvitation(code)
                .onSuccess { _statusBanner.value = "Revoked $code" }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun setUserRole(uid: String, role: UserRole) {
        if (!requireOnline()) return
        val prev = _users.value
        _users.value = prev.map { if (it.uid == uid) it.copy(role = role, verified = false) else it }
        viewModelScope.launch {
            container.ownerRepository.updateUserRole(uid, role)
                .onSuccess { _statusBanner.value = "Role updated to ${role.name}." }
                .onFailure {
                    _users.value = prev
                    _statusBanner.value = it.message
                }
        }
    }

    fun setAdminVerified(uid: String, verified: Boolean) {
        if (!requireOnline()) return
        val prev = _users.value
        _users.value = prev.map { if (it.uid == uid) it.copy(verified = verified) else it }
        viewModelScope.launch {
            container.ownerRepository.setAdminVerification(uid, verified)
                .onSuccess { _statusBanner.value = if (verified) "Blue badge granted." else "Blue badge revoked." }
                .onFailure {
                    _users.value = prev
                    _statusBanner.value = it.message
                }
        }
    }

    fun banUser(uid: String, permanent: Boolean, durationMinutes: Long, reason: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.banUser(uid, permanent, durationMinutes, reason)
                .onSuccess {
                    val now = System.currentTimeMillis()
                    _bans.value = listOf(BanRecord(uid = uid, active = true, permanent = permanent, reason = reason, bannedAtMillis = now, expiresAtMillis = if (permanent) null else now + durationMinutes * 60_000L)) + _bans.value.filterNot { it.uid == uid && it.active }
                    _statusBanner.value = "User banned."
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun unbanUser(uid: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.unbanUser(uid)
                .onSuccess {
                    _bans.value = _bans.value.map { if (it.uid == uid) it.copy(active = false) else it }
                    _statusBanner.value = "User unbanned."
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun submitRoleRequest(message: String, onDone: () -> Unit) {
        if (!requireOnline() || _isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            container.ownerRepository.submitRoleRequest(message)
                .onSuccess {
                    _statusBanner.value = "Request submitted to Owner."
                    onDone()
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to submit request." }
            _isBusy.value = false
        }
    }

    fun reviewRoleRequest(requestId: String, accepted: Boolean) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.reviewRoleRequest(requestId, accepted)
                .onSuccess {
                    _statusBanner.value = if (accepted) "Request accepted." else "Request cancelled."
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to review request." }
        }
    }

    fun submitAppeal(message: String, onDone: () -> Unit) {
        if (!requireOnline()) return
        viewModelScope.launch {
            _isBusy.value = true
            container.ownerRepository.submitAppeal(message)
                .onSuccess {
                    _hasSubmittedAppeal.value = true
                    _statusBanner.value = "Appeal submitted for Owner review."
                    onDone()
                }
                .onFailure { err ->
                    if ((err.message ?: "").contains("already submitted", ignoreCase = true)) {
                        _hasSubmittedAppeal.value = true
                    }
                    _statusBanner.value = err.message ?: "Could not submit appeal."
                }
            _isBusy.value = false
        }
    }

    fun reviewAppeal(appealId: String, accepted: Boolean, note: String) {
        if (!requireOnline()) return
        viewModelScope.launch {
            container.ownerRepository.reviewAppeal(appealId, accepted, note)
                .onSuccess {
                    _statusBanner.value = if (accepted) "Appeal accepted & user unbanned." else "Appeal rejected."
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(container) as T
    }
    fun toggleOfflineBlockUser(context: android.content.Context, currentUid: String, peerUid: String, block: Boolean) {
        if (currentUid.isNotBlank() && peerUid.isNotBlank()) {
            com.himanshu.ussadhk.core.DmLocalCache.setBlocked(context, currentUid, peerUid, block)
            _offlineBlockedUids.value = com.himanshu.ussadhk.core.DmLocalCache.loadBlockedUids(context, currentUid)
        }
    }

    private val _savedMessages = MutableStateFlow<List<com.himanshu.ussadhk.core.SavedMessageItem>>(emptyList())
    val savedMessages: StateFlow<List<com.himanshu.ussadhk.core.SavedMessageItem>> = _savedMessages.asStateFlow()

    fun loadSavedMessages(context: Context) {
        val myUid = container.authRepository.currentUid() ?: return
        _savedMessages.value = DmLocalCache.loadSavedMessages(context.applicationContext, myUid)
    }

    fun saveMessageLocally(context: Context, chatId: String, senderName: String, msg: DirectMessage) {
        val myUid = container.authRepository.currentUid() ?: return
        val item = com.himanshu.ussadhk.core.SavedMessageItem(msg.id, chatId, senderName, msg.messageText.ifBlank { "[Media]" }, msg.createdAtMillis, System.currentTimeMillis())
        _savedMessages.value = DmLocalCache.saveMessageLocally(context.applicationContext, myUid, item)
        _statusBanner.value = "Message saved locally (encrypted)."
    }

    fun removeSavedMessage(context: Context, msgId: String) {
        val myUid = container.authRepository.currentUid() ?: return
        _savedMessages.value = DmLocalCache.removeSavedMessage(context.applicationContext, myUid, msgId)
        _statusBanner.value = "Removed from Saved Messages."
    }

    fun deleteMessageWithinLimit(context: Context, chatId: String, msg: DirectMessage) {
        val myUid = container.authRepository.currentUid() ?: return
        if (msg.senderUid != myUid) { _statusBanner.value = "You can only delete your own messages."; return }
        if (msg.createdAtMillis > 0L && System.currentTimeMillis() - msg.createdAtMillis > 600_000L) {
            _statusBanner.value = "Delete time limit (10 minutes) has expired."; return
        }
        if (!requireOnline()) return
        viewModelScope.launch {
            container.backendGateway.deleteDirectMessage(chatId, msg.id)
                .onSuccess { deleteMessagesForMe(context, chatId, setOf(msg.id)); _statusBanner.value = "Message deleted." }
                .onFailure { _statusBanner.value = it.message ?: "Delete time limit expired." }
        }
    }

    fun reactToMessage(chatId: String, msgId: String, emoji: String) {
        if (!requireOnline()) return
        val myUid = container.authRepository.currentUid() ?: return
        val upd = _activeDmMessages.value.map { m ->
            if (m.id == msgId) {
                val r = m.reactions.toMutableMap()
                if (r[myUid] == emoji) r.remove(myUid) else r[myUid] = emoji
                m.copy(reactions = r)
            } else m
        }
        _activeDmMessages.value = upd
        dmMessagesCache[chatId] = upd
        viewModelScope.launch {
            container.backendGateway.reactDirectMessage(chatId, msgId, emoji)
                .onFailure { _statusBanner.value = it.message ?: "Failed to react." }
        }
    }

    fun updateOwnUniqueId(newPermanentId: String, isOwner: Boolean) {
        val clean = newPermanentId.trim().uppercase()
        val minLen = if (isOwner) 3 else 8
        if (clean.length < minLen || clean.length > 24) { _statusBanner.value = "Unique ID must be $minLen-24 characters."; return }
        if (!requireOnline()) return
        viewModelScope.launch {
            val res = if (isOwner) container.ownerRepository.updateUserPermanentId(container.authRepository.currentUid() ?: return@launch, clean)
                      else container.backendGateway.updateOwnPermanentId(clean)
            res.onSuccess {
                _statusBanner.value = "Unique ID updated to $clean."
                container.authRepository.resolveServerSessionFast()?.let { applySessionTransition(it, isOnline = true) }
            }.onFailure { _statusBanner.value = it.message ?: "Unique ID unavailable." }
        }
    }
}
