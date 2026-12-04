package com.himanshu.ussadhk

import com.himanshu.ussadhk.core.OfflineNearbyManager
import com.himanshu.ussadhk.notifications.NotificationHelper

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himanshu.ussadhk.domain.model.AdminDirectMessage
import com.himanshu.ussadhk.domain.model.BroadcastMessage
import com.himanshu.ussadhk.domain.model.DirectChat
import com.himanshu.ussadhk.domain.model.DmRecipient
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.domain.model.Poll
import com.himanshu.ussadhk.domain.model.SessionState
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.ui.components.GradientButton
import com.himanshu.ussadhk.ui.components.RoleAvatarBadge
import com.himanshu.ussadhk.ui.components.RolePill
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.components.formatTimestamp
import com.himanshu.ussadhk.ui.screens.BanAndAppealScreen
import com.himanshu.ussadhk.ui.screens.BroadcastFeedScreen
import com.himanshu.ussadhk.ui.screens.CreateBroadcastScreen
import com.himanshu.ussadhk.ui.screens.ChatUserProfileScreen
import com.himanshu.ussadhk.ui.screens.CreatePollScreen
import com.himanshu.ussadhk.ui.screens.DirectChatListScreen
import com.himanshu.ussadhk.ui.screens.OfflineChatScreen
import com.himanshu.ussadhk.ui.screens.DirectChatThreadScreen
import com.himanshu.ussadhk.ui.screens.LoginScreen
import com.himanshu.ussadhk.ui.screens.NotificationsScreen
import com.himanshu.ussadhk.ui.screens.OwnerAdminMessagesScreen
import com.himanshu.ussadhk.ui.screens.OwnerAuditLogsScreen
import com.himanshu.ussadhk.ui.screens.OwnerBansAndAppealsScreen
import com.himanshu.ussadhk.ui.screens.OwnerDepartmentsScreen
import com.himanshu.ussadhk.ui.screens.OwnerInvitationsScreen
import com.himanshu.ussadhk.core.AppConfig
import com.himanshu.ussadhk.ui.screens.AppUpdatePopupDialog
import com.himanshu.ussadhk.ui.screens.ForceUpdateLockScreen
import com.himanshu.ussadhk.ui.screens.OwnerAnnouncementPopupDialog
import com.himanshu.ussadhk.ui.screens.OwnerAppUpdateManagerScreen
import com.himanshu.ussadhk.ui.screens.OwnerStartupPopupManagerScreen
import com.himanshu.ussadhk.ui.screens.OwnerUsersScreen
import com.himanshu.ussadhk.ui.screens.PollListScreen
import com.himanshu.ussadhk.ui.screens.ProfileScreen
import com.himanshu.ussadhk.ui.screens.RoleSelectionScreen
import com.himanshu.ussadhk.ui.screens.SenderBroadcastHistoryScreen
import com.himanshu.ussadhk.ui.screens.SettingsScreen
import com.himanshu.ussadhk.ui.screens.SocialMediaScreen
import com.himanshu.ussadhk.ui.screens.SplashScreen
import com.himanshu.ussadhk.ui.screens.VoterListScreen
import com.himanshu.ussadhk.ui.theme.UssadhkBlack
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkGrey
import com.himanshu.ussadhk.ui.theme.UssadhkOutline
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkPurple
import com.himanshu.ussadhk.ui.theme.UssadhkSuccess
import com.himanshu.ussadhk.ui.theme.UssadhkSurface
import com.himanshu.ussadhk.ui.theme.UssadhkTheme
import com.himanshu.ussadhk.ui.theme.UssadhkWarning
import com.himanshu.ussadhk.ui.theme.UssadhkWhite
import com.himanshu.ussadhk.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory((application as UssadhkApplication).container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.himanshu.ussadhk.core.AppPreferences.init(applicationContext)
        setContent {
            val isDark by com.himanshu.ussadhk.core.AppPreferences.isDarkMode.collectAsStateWithLifecycle()
            UssadhkTheme(darkTheme = isDark) {
                UssadhkAppRoot(viewModel)
            }
        }
    }
}

@Composable
private fun UssadhkAppRoot(viewModel: MainViewModel) {
    var splashDone by remember { mutableStateOf(false) }
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val departments by viewModel.departments.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val hasSubmittedAppeal by viewModel.hasSubmittedAppeal.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Start session sync in background during the ~2.5s splash animation
    LaunchedEffect(Unit) {
        viewModel.refreshSession()
    }

    if (!splashDone) {
        SplashScreen(onFinished = {
            splashDone = true
        })
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.syncOnResume()
                viewModel.setMyPresence(context, true)
            } else if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.setMyPresence(context, false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    NotificationPermissionOnLaunch()

    when (val state = sessionState) {
        SessionState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = UssadhkBlue)
            }
        }
        SessionState.Unauthenticated -> {
            LoginScreen(
                isBusy = isBusy,
                errorMessage = banner,
                onGoogleSignInClick = { viewModel.signInWithGoogle(context) }
            )
        }
        SessionState.NeedsRoleSelection -> {
            RoleSelectionScreen(
                departments = departments,
                isBusy = isBusy,
                errorMessage = banner,
                onStartWithName = { name, terms, privacy, mkt ->
                    viewModel.completeSimpleOnboarding(name, terms, privacy, mkt)
                },
                onSignOut = { viewModel.signOut() }
            )
        }
        is SessionState.Banned -> {
            BanAndAppealScreen(
                ban = state.ban,
                serverTimeMillis = state.serverTimeMillis,
                hasSubmittedAppeal = hasSubmittedAppeal,
                isBusy = isBusy,
                statusMessage = banner,
                onSubmitAppeal = { msg -> viewModel.submitAppeal(msg) {} },
                onRefreshStatus = { viewModel.refreshSession() },
                onSignOut = { viewModel.signOut() }
            )
        }
        is SessionState.VerificationError -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = UssadhkWhite)
                    TextButton(onClick = { viewModel.refreshSession() }) {
                        Text("Retry", color = UssadhkBlue)
                    }
                    TextButton(onClick = { viewModel.signOut() }) {
                        Text("Sign Out", color = UssadhkPurple)
                    }
                }
            }
        }
        is SessionState.Ready -> {
            LaunchedEffect(state.user.uid) {
                viewModel.ensureE2eeKeys(context)
            }
            RoleDashboardShell(user = state.user, viewModel = viewModel)
        }
    }
}

private enum class AppRoute(val title: String) {
    HOME("Owner Panel"),
    SAVED_MESSAGES("Saved Messages"),
    BROADCASTS("Broadcasts"),
    SENDER_HISTORY("Message History"),
    POLLS("Polls"),
    ALERTS("Notifications"),
    PROFILE("My Profile"),
    CREATE_BROADCAST("Send Broadcast"),
    CREATE_POLL("Create Poll"),
    VOTER_LIST("Voter List"),
    SETTINGS("Settings"),
    SOCIAL_MEDIA("USSADHK Social Media"),
    OWNER_USERS("User Management"),
    OWNER_DEPARTMENTS("Locations"),
    OWNER_ADMIN_MESSAGES("Admin Messages"),
    OWNER_INVITES("Invitation Codes"),
    OWNER_BANS_APPEALS("Ban & Appeals"),
    OWNER_AUDIT("Audit Logs"),
    MESSAGE_OWNER("Message Owner"),
    OWNER_STARTUP_POPUP("Startup Popup"),
    OWNER_APP_UPDATE("Push App Update"),
    DIRECT_CHATS("Personal Chat"),
    OFFLINE_CHAT("Offline Chat"),
    DIRECT_CHAT_THREAD("Personal Message"),
    CHAT_USER_PROFILE("Chat Privacy")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoleDashboardShell(user: UserAccount, viewModel: MainViewModel) {
    val backStack = remember { mutableStateListOf(AppRoute.DIRECT_CHATS) }
    val currentRoute = backStack.lastOrNull() ?: AppRoute.HOME
    var activeVoterPoll by remember { mutableStateOf<Poll?>(null) }
    var activeSenderSample by remember { mutableStateOf<BroadcastMessage?>(null) }
    var activeDmChatId by remember { mutableStateOf("") }
    var activeDmRecipient by remember { mutableStateOf<DmRecipient?>(null) }

    fun navigateTo(route: AppRoute) {
        if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    BackHandler(enabled = backStack.size > 1) {
        navigateBack()
    }

    val context = LocalContext.current
    val isSecureDmScreen = false

    DisposableEffect(currentRoute, activeDmChatId) {
        if (currentRoute == AppRoute.DIRECT_CHAT_THREAD && activeDmChatId.isNotBlank()) {
            NotificationHelper.activeDmChatId = activeDmChatId
            NotificationHelper.clearDirectMessageNotifications(context, activeDmChatId)
        } else {
            NotificationHelper.activeDmChatId = null
            if (currentRoute != AppRoute.CHAT_USER_PROFILE) {
                viewModel.closeDirectChatMessages()
            }
        }
        onDispose {
            NotificationHelper.activeDmChatId = null
        }
    }

    DisposableEffect(isSecureDmScreen) {
        val window = (context as? Activity)?.window
        if (isSecureDmScreen) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    val departments by viewModel.departments.collectAsStateWithLifecycle()
    val broadcasts by viewModel.broadcasts.collectAsStateWithLifecycle()
    val hasMoreBroadcasts by viewModel.hasMoreBroadcasts.collectAsStateWithLifecycle()
    val polls by viewModel.polls.collectAsStateWithLifecycle()
    val myVotes by viewModel.myVotesByPoll.collectAsStateWithLifecycle()
    val voters by viewModel.selectedPollVoters.collectAsStateWithLifecycle()
    val users by viewModel.users.collectAsStateWithLifecycle()
    val invitations by viewModel.invitations.collectAsStateWithLifecycle()
    val bans by viewModel.bans.collectAsStateWithLifecycle()
    val appeals by viewModel.appeals.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val adminMessages by viewModel.adminMessages.collectAsStateWithLifecycle()
    val myAdminMessages by viewModel.myAdminMessages.collectAsStateWithLifecycle()
    val directChats by viewModel.directChats.collectAsStateWithLifecycle()
    val activeDmMessages by viewModel.activeDmMessages.collectAsStateWithLifecycle()
    val pendingDmMessages by viewModel.pendingDmMessages.collectAsStateWithLifecycle()
    val unreadCounts by NotificationHelper.unreadCounts.collectAsStateWithLifecycle()
    val peerPresence by viewModel.peerPresence.collectAsStateWithLifecycle()
    val hideMyOnlineStatus by viewModel.hideMyOnlineStatus.collectAsStateWithLifecycle()
    var lastOpenedUnread by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { NotificationHelper.loadUnreadCounts(context); viewModel.setMyPresence(context, true) }
    val uploadProgressByTempId by viewModel.uploadProgressByTempId.collectAsStateWithLifecycle()
    val locallyViewedPhotoIds by viewModel.locallyViewedPhotoIds.collectAsStateWithLifecycle()
    val isDmMessagesLoading by viewModel.isDmMessagesLoading.collectAsStateWithLifecycle()
    val isOfflineNearbyRunning by viewModel.isOfflineNearbyRunning.collectAsStateWithLifecycle()
    val nearbyConnectedUids by viewModel.nearbyConnectedUids.collectAsStateWithLifecycle()
    val nearbyDiscoveredPeers by viewModel.nearbyDiscoveredPeers.collectAsStateWithLifecycle()
    val isScanningNearby by viewModel.isScanningNearby.collectAsStateWithLifecycle()
    val isDiscoverableInScan by viewModel.isDiscoverableInScan.collectAsStateWithLifecycle()
    val offlineChats by viewModel.offlineChats.collectAsStateWithLifecycle()
    val offlineBlockedUids by viewModel.offlineBlockedUids.collectAsStateWithLifecycle()
    val mergedDirectChats = remember(directChats, offlineChats) {
        val existingIds = directChats.map { it.id }.toSet()
        (directChats + offlineChats.filterNot { it.id in existingIds })
            .sortedByDescending { it.lastUpdatedAtMillis }
    }

    val startupPopup by viewModel.startupPopup.collectAsStateWithLifecycle()
    val appUpdate by viewModel.appUpdate.collectAsStateWithLifecycle()
    var dismissedStartupPopup by remember { mutableStateOf(false) }
    var dismissedUpdatePopup by remember { mutableStateOf(false) }
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    LaunchedEffect(isOnline, nearbyConnectedUids) {
        if (isOnline || nearbyConnectedUids.isNotEmpty()) {
            viewModel.flushPendingOutbox(context)
        }
    }

    LaunchedEffect(currentRoute, isOnline) {
        if (OfflineNearbyManager.isHardwareReady(context) && !isOfflineNearbyRunning) {
            viewModel.startOfflineMode(context, user)
        }
        if (currentRoute != AppRoute.DIRECT_CHATS && currentRoute != AppRoute.OFFLINE_CHAT && isScanningNearby) {
            viewModel.toggleNearbyScanning(context, false)
        }
    }
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(banner) {
        if (!banner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(banner!!)
            viewModel.clearBanner()
        }
    }

    val showStartupPopup = startupPopup.enabled &&
        (startupPopup.message.isNotBlank() || startupPopup.imageBase64.isNotBlank()) &&
        !dismissedStartupPopup
    val isUpdateAvailable = appUpdate.enabled &&
        AppConfig.isUpdateNewer(AppConfig.APP_VERSION, appUpdate.latestVersion)
    val isForceUpdateBlocked = isUpdateAvailable && appUpdate.forceUpdate && user.role != UserRole.OWNER
    if (isForceUpdateBlocked) {
        ForceUpdateLockScreen(update = appUpdate)
        return
    }
    val showUpdatePopup = !showStartupPopup && isUpdateAvailable && !dismissedUpdatePopup

    if (showStartupPopup) {
        OwnerAnnouncementPopupDialog(
            config = startupPopup,
            onDismiss = { dismissedStartupPopup = true }
        )
    } else if (showUpdatePopup) {
        AppUpdatePopupDialog(
            update = appUpdate,
            onDismiss = { dismissedUpdatePopup = true }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    if (currentRoute == AppRoute.HOME) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ussadhk_logo),
                                contentDescription = "USSADHK",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("USSADHK", color = UssadhkWhite, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(currentRoute.title, color = UssadhkWhite)
                    }
                },
                navigationIcon = {
                    if (backStack.size > 1) {
                        IconButton(onClick = { navigateBack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = UssadhkWhite
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                actions = {
                    // Profile is accessible directly from the bottom navigation bar else if (user.role != UserRole.NORMAL_USER && currentRoute == AppRoute.POLLS) {
                        IconButton(onClick = { navigateTo(AppRoute.CREATE_POLL) }) {
                            Icon(Icons.Default.PostAdd, contentDescription = "Create Poll", tint = UssadhkPurple)
                        }
                    }
                }
            )
        },
        bottomBar = {
            val topTabs = if (user.role == UserRole.OWNER) {
                listOf(AppRoute.DIRECT_CHATS to "Chats", AppRoute.PROFILE to "Profile", AppRoute.SETTINGS to "Settings", AppRoute.HOME to "Owner")
            } else {
                listOf(AppRoute.DIRECT_CHATS to "Chats", AppRoute.PROFILE to "Profile", AppRoute.SETTINGS to "Settings")
            }
            if (currentRoute in topTabs.map { it.first }) {
                Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 6.dp
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            topTabs.forEach { (route, label) ->
                                val selected = currentRoute == route
                                Surface(
                                    color = if (selected) UssadhkSuccess.copy(alpha = 0.20f) else Color.Transparent,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.clickable {
                                        backStack.clear()
                                        backStack.add(route)
                                    }
                                ) {
                                    val navIcon = when (route) {
                                        AppRoute.DIRECT_CHATS -> Icons.Default.Chat
                                        AppRoute.PROFILE -> Icons.Default.Person
                                        AppRoute.SETTINGS -> Icons.Default.Verified
                                        else -> Icons.Default.Gavel
                                    }
                                    Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(navIcon, contentDescription = label, tint = if (selected) UssadhkSuccess else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = label,
                                            color = if (selected) UssadhkSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (user.role != UserRole.NORMAL_USER && currentRoute == AppRoute.BROADCASTS) {
                FloatingActionButton(
                    onClick = { navigateTo(AppRoute.CREATE_BROADCAST) },
                    containerColor = UssadhkBlue
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = "New Broadcast", tint = UssadhkWhite)
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            if (!isOnline) {
                Surface(
                    color = if (isOfflineNearbyRunning) UssadhkSuccess.copy(alpha = 0.16f) else UssadhkWarning.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (!isOfflineNearbyRunning && currentRoute != AppRoute.OFFLINE_CHAT) {
                                navigateTo(AppRoute.OFFLINE_CHAT)
                            }
                        }
                ) {
                    Text(
                        text = if (isOfflineNearbyRunning) {
                            "Offline Mode • Nearby Chat Active (${nearbyConnectedUids.size} nearby connected)"
                        } else {
                            "Offline Mode • Tap here to enable Nearby Chat without internet"
                        },
                        color = if (isOfflineNearbyRunning) UssadhkSuccess else UssadhkWarning,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            Box(Modifier.weight(1f)) {
                when (currentRoute) {
                    AppRoute.HOME -> RoleHomeDashboard(
                        user = user,
                        departments = departments,
                        onNavigate = { navigateTo(it) }
                    )
                    AppRoute.BROADCASTS -> BroadcastFeedScreen(
                        currentUser = user,
                        broadcasts = broadcasts,
                        departments = departments,
                        hasMore = hasMoreBroadcasts,
                        onLoadMore = { viewModel.loadMoreBroadcasts() },
                        onSenderClick = { sample ->
                            activeSenderSample = sample
                            navigateTo(AppRoute.SENDER_HISTORY)
                        },
                        onEditBroadcast = { id, text -> viewModel.editBroadcast(id, text) },
                        onDeleteBroadcast = { id -> viewModel.deleteBroadcast(id) }
                    )
                    AppRoute.SENDER_HISTORY -> activeSenderSample?.let { sample ->
                        SenderBroadcastHistoryScreen(
                            currentUser = user,
                            senderSample = sample,
                            broadcasts = broadcasts,
                            departments = departments,
                            onEditBroadcast = { id, text -> viewModel.editBroadcast(id, text) },
                            onDeleteBroadcast = { id -> viewModel.deleteBroadcast(id) }
                        )
                    }
                    AppRoute.POLLS -> PollListScreen(
                        currentUser = user,
                        polls = polls,
                        departments = departments,
                        myVotesByPoll = myVotes,
                        isBusy = isBusy,
                        onConfirmVote = { id, opt -> viewModel.confirmVote(id, opt) },
                        onOpenVoterList = { poll ->
                            activeVoterPoll = poll
                            viewModel.loadPollVoters(poll.id)
                            navigateTo(AppRoute.VOTER_LIST)
                        },
                        onPublishResults = { poll -> viewModel.publishPollResults(poll) },
                        onClosePoll = { poll -> viewModel.closePoll(poll) },
                        onDeletePoll = { id -> viewModel.deletePoll(id) }
                    )
                    AppRoute.SAVED_MESSAGES -> {
                        val savedItems by viewModel.savedMessages.collectAsStateWithLifecycle()
                        LaunchedEffect(Unit) { viewModel.loadSavedMessages(context) }
                        com.himanshu.ussadhk.ui.screens.SavedMessagesScreen(
                            items = savedItems,
                            onRemove = { id -> viewModel.removeSavedMessage(context, id) }
                        )
                    }
                    AppRoute.ALERTS -> NotificationsScreen(notifications = notifications)
                    AppRoute.PROFILE -> ProfileScreen(
                        user = user,
                        departments = departments,
                        isBusy = isBusy,
                        onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                        onEditOwnUniqueId = { newId -> viewModel.updateOwnUniqueId(newId, user.role == UserRole.OWNER) },
                        onOpenSettings = { navigateTo(AppRoute.SETTINGS) },
                        onDeleteAccount = { viewModel.deleteOwnAccount() },
                        onSignOut = { viewModel.signOut() }
                    )
                    AppRoute.CREATE_BROADCAST -> CreateBroadcastScreen(
                        currentUser = user,
                        departments = departments,
                        isBusy = isBusy,
                        onSendBroadcast = { text, scope, deptIds ->
                            viewModel.sendBroadcast(text, scope, deptIds) { navigateBack() }
                        }
                    )
                    AppRoute.CREATE_POLL -> CreatePollScreen(
                        currentUser = user,
                        departments = departments,
                        isBusy = isBusy,
                        onCreatePoll = { q, opts, closesAt ->
                            viewModel.createPoll(q, opts, closesAt) { navigateBack() }
                        }
                    )
                    AppRoute.VOTER_LIST -> activeVoterPoll?.let { poll ->
                        VoterListScreen(poll = poll, voters = voters)
                    }
                    AppRoute.SETTINGS -> {
                        val mktConsent by viewModel.marketingConsent.collectAsStateWithLifecycle()
                        LaunchedEffect(Unit) { viewModel.loadConsentStatus() }
                        SettingsScreen(
                            isOwner = user.role == UserRole.OWNER,
                            isBusy = isBusy,
                            marketingConsent = mktConsent,
                            onWithdrawMarketingConsent = { viewModel.withdrawConsent("MARKETING") },
                            onWithdrawAllConsent = { viewModel.withdrawConsent("ALL") { viewModel.signOut() } },
                            onDeleteAccount = { viewModel.deleteOwnAccount() },
                            onBack = { navigateBack() },
                            hideOnline = hideMyOnlineStatus,
                            onToggleHideOnline = { hide -> viewModel.toggleHideOnlineStatus(context, hide) },
                            blockedChats = mergedDirectChats,
                            myUid = user.uid,
                            onUnblockChat = { cid, pUid -> viewModel.setDmBlocked(cid, false, pUid) },
                            onOpenSocialMedia = { navigateTo(AppRoute.SOCIAL_MEDIA) }
                        )
                    }
                    AppRoute.SOCIAL_MEDIA -> SocialMediaScreen()
                    AppRoute.OWNER_USERS -> OwnerUsersScreen(
                        owner = user,
                        users = users,
                        bans = bans,
                        departments = departments,
                        onSearchById = { id, cb -> viewModel.searchUserByPermanentId(id, cb) },
                        onSetRole = { uid, role -> viewModel.setUserRole(uid, role) },
                        onSetVerified = { uid, v -> viewModel.setAdminVerified(uid, v) },
                        onChangeDepartment = { uid, locId -> viewModel.changeUserDepartment(uid, locId) },
                        onEditUniqueId = { uid, newId -> viewModel.updateUserPermanentId(uid, newId) },
                        onBanUser = { uid, perm, mins, r -> viewModel.banUser(uid, perm, mins, r) },
                        onUnbanUser = { uid -> viewModel.unbanUser(uid) },
                        onDeleteUser = { uid -> viewModel.deleteUserByOwner(uid) }
                    )
                    AppRoute.OWNER_DEPARTMENTS -> OwnerDepartmentsScreen(
                        departments = departments,
                        onCreateDepartment = { name -> viewModel.createDepartment(name) },
                        onRenameDepartment = { id, name -> viewModel.renameDepartment(id, name) },
                        onDeleteDepartment = { id -> viewModel.deleteDepartment(id) }
                    )
                    AppRoute.OWNER_ADMIN_MESSAGES -> OwnerAdminMessagesScreen(
                        messages = adminMessages,
                        departments = departments,
                        onDeleteMessage = { msgId -> viewModel.deleteAdminDirectMessage(msgId) }
                    )
                    AppRoute.OWNER_INVITES -> OwnerInvitationsScreen(
                        invitations = invitations,
                        onCreateInvitation = { viewModel.createInvitation() },
                        onRevokeInvitation = { code -> viewModel.revokeInvitation(code) }
                    )
                    AppRoute.OWNER_BANS_APPEALS -> OwnerBansAndAppealsScreen(
                        bans = bans,
                        appeals = appeals,
                        onUnbanUser = { uid -> viewModel.unbanUser(uid) },
                        onDeleteInactiveBan = { uid -> viewModel.deleteInactiveBan(uid) },
                        onReviewAppeal = { id, acc, note -> viewModel.reviewAppeal(id, acc, note) },
                        onDeleteAppeal = { id -> viewModel.deleteAppeal(id) },
                        onClearReviewedAppeals = { viewModel.clearReviewedAppeals() }
                    )
                    AppRoute.OWNER_AUDIT -> OwnerAuditLogsScreen(
                        auditLogs = auditLogs,
                        onDeleteLogs = { ids, delAll, done -> viewModel.deleteAuditLogs(ids, delAll, done) }
                    )
                    AppRoute.OWNER_STARTUP_POPUP -> OwnerStartupPopupManagerScreen(
                        currentConfig = startupPopup,
                        isBusy = isBusy,
                        onSave = { en, msg, img, url, lbl ->
                            viewModel.saveStartupPopup(en, msg, img, url, lbl) { navigateBack() }
                        }
                    )
                    AppRoute.OWNER_APP_UPDATE -> OwnerAppUpdateManagerScreen(
                        currentUpdate = appUpdate,
                        isBusy = isBusy,
                        onPublishUpdate = { en, ver, url, force ->
                            viewModel.publishAppUpdate(en, ver, url, force) { navigateBack() }
                        }
                    )
                    AppRoute.MESSAGE_OWNER -> MessageOwnerScreen(
                        myMessages = myAdminMessages,
                        isBusy = isBusy,
                        onSend = { text -> viewModel.sendAdminDirectMessage(text) {} },
                        onDeleteMessage = { msgId -> viewModel.deleteAdminDirectMessage(msgId) }
                    )
                    AppRoute.OFFLINE_CHAT -> OfflineChatScreen(
                        currentUser = user,
                        chats = mergedDirectChats,
                        isOfflineRunning = isOfflineNearbyRunning,
                        isScanningNearby = isScanningNearby,
                        nearbyPeers = nearbyDiscoveredPeers,
                        connectedPeerUids = nearbyConnectedUids,
                        blockedUids = offlineBlockedUids,
                        onStartOffline = { viewModel.startOfflineMode(context, user) },
                        onStopOffline = { viewModel.stopOfflineMode(context) },
                        onToggleScanning = { en: Boolean -> viewModel.toggleNearbyScanning(context, en) },
                        onBlockPeer = { uid: String -> viewModel.toggleOfflineBlockUser(context, user.uid, uid, true) },
                        onUnblockPeer = { uid: String -> viewModel.toggleOfflineBlockUser(context, user.uid, uid, false) },
                        onStatusMessage = { msg: String -> viewModel.showTempBanner(msg) },
                        onOpenChat = { chatId: String, rec: DmRecipient ->
                            lastOpenedUnread = unreadCounts[chatId] ?: 0
                            activeDmChatId = chatId
                            activeDmRecipient = rec
                            viewModel.openDirectChatMessages(context, chatId, rec.uid)
                            navigateTo(AppRoute.DIRECT_CHAT_THREAD)
                        }
                    )
                    AppRoute.DIRECT_CHATS -> DirectChatListScreen(
                        currentUser = user,
                        chats = mergedDirectChats,
                        unreadCounts = unreadCounts,
                        isOfflineRunning = isOfflineNearbyRunning,
                        isScanningNearby = isScanningNearby,
                        isDiscoverableInScan = isDiscoverableInScan,
                        nearbyPeers = nearbyDiscoveredPeers,
                        connectedPeerUids = nearbyConnectedUids,
                        isBusy = isBusy,
                        onStartOffline = { viewModel.startOfflineMode(context, user) },
                        onStopOffline = { viewModel.stopOfflineMode(context) },
                        onToggleScanning = { en: Boolean -> viewModel.toggleNearbyScanning(context, en) },
                        onToggleDiscoverable = { en -> viewModel.toggleDiscoverableInScan(context, en) },
                        onStatusMessage = { msg: String -> viewModel.showTempBanner(msg) },
                        onSearchRecipient = { pid, cb -> viewModel.searchDmRecipient(pid, cb) },
                        onOpenChat = { chatId, rec ->
                            lastOpenedUnread = unreadCounts[chatId] ?: 0
                            activeDmChatId = chatId
                            activeDmRecipient = rec
                            viewModel.openDirectChatMessages(context, chatId, rec.uid)
                            navigateTo(AppRoute.DIRECT_CHAT_THREAD)
                        },
                        onDeleteChat = { chatId -> viewModel.deleteDirectChat(chatId) }
                    )
                    AppRoute.DIRECT_CHAT_THREAD -> activeDmRecipient?.let { rec ->
                        DirectChatThreadScreen(
                            currentUser = user,
                            chatId = activeDmChatId,
                            recipient = rec,
                            chatMeta = directChats.firstOrNull { it.id == activeDmChatId },
                            messages = activeDmMessages,
                            pendingMessages = pendingDmMessages,
                            uploadProgressByTempId = uploadProgressByTempId,
                            locallyViewedPhotoIds = locallyViewedPhotoIds,
                            isLoadingMessages = isDmMessagesLoading,
                            isOfflineRunning = isOfflineNearbyRunning,
                            isPeerNearbyConnected = rec.uid in nearbyConnectedUids,
                            isBusy = isBusy,
                            onStartOffline = { viewModel.startOfflineMode(context, user) },
                            onStopOffline = { viewModel.stopOfflineMode(context) },
                            onOpenUserProfile = { navigateTo(AppRoute.CHAT_USER_PROFILE) },
                            onSendMessage = { targetUid, text ->
                                viewModel.sendDirectMessage(context, targetUid, text) { chatId ->
                                    if (activeDmChatId != chatId) {
                                        activeDmChatId = chatId
                                        viewModel.openDirectChatMessages(context, chatId, targetUid)
                                    }
                                }
                            },
                            onSendPhoto = { targetUid, b64 ->
                                viewModel.sendDirectPhoto(context, targetUid, b64) { chatId ->
                                    if (activeDmChatId != chatId) {
                                        activeDmChatId = chatId
                                        viewModel.openDirectChatMessages(context, chatId, targetUid)
                                    }
                                }
                            },
                            onSendMediaBatch = { targetUid, items, maxViews, viewSecs ->
                                viewModel.sendDirectMediaPayloadAsync(
                                    context = context,
                                    targetUid = targetUid,
                                    uris = items.map { Triple(it.uri, it.name, it.mimeType) },
                                    maxViews = maxViews,
                                    viewSeconds = viewSecs
                                ) { chatId ->
                                    if (activeDmChatId != chatId) {
                                        activeDmChatId = chatId
                                        viewModel.openDirectChatMessages(context, chatId, targetUid)
                                    }
                                }
                            },
                            onPhotoError = { errMsg ->
                                viewModel.showTempBanner(errMsg)
                            },
                            onPhotoOpened = { msgId -> viewModel.markDmPhotoLocallyOpened(msgId) },
                            onMarkPhotoViewed = { msgId -> viewModel.markDmPhotoViewed(activeDmChatId, msgId) },
                            allChats = mergedDirectChats,
                            onDeleteMessagesForMe = { ids -> viewModel.deleteMessagesForMe(context, activeDmChatId, ids) },
                            onEditMessage = { msgId, newText -> viewModel.editDirectMessage(context, activeDmChatId, rec.uid, msgId, newText) },
                            onForwardMessage = { targetUid, msg -> viewModel.forwardDirectMessage(context, targetUid, msg) },
                            peerPresence = peerPresence,
                            initialUnreadCount = lastOpenedUnread,
                            onOpenSavedMessages = { viewModel.loadSavedMessages(context); navigateTo(AppRoute.SAVED_MESSAGES) },
                            onReactMessage = { mId, em -> viewModel.reactToMessage(activeDmChatId, mId, em) },
                            onSaveMessage = { m -> viewModel.saveMessageLocally(context, activeDmChatId, if (m.senderUid == user.uid) user.displayName else rec.displayName, m) },
                            onDeleteMessageWithinLimit = { m -> viewModel.deleteMessageWithinLimit(context, activeDmChatId, m) },
                            onToggleMute = { muted -> viewModel.setDmMuted(activeDmChatId, muted) },
                            onToggleBlock = { blocked -> viewModel.setDmBlocked(activeDmChatId, blocked, rec.uid) },
                            onDeleteChat = { viewModel.deleteDirectChat(activeDmChatId) { navigateBack() } }
                        )
                    }
                    AppRoute.CHAT_USER_PROFILE -> {
                        val rec = activeDmRecipient
                        val meta = mergedDirectChats.firstOrNull { it.id == activeDmChatId }
                            ?: rec?.let { r ->
                                DirectChat(
                                    id = activeDmChatId,
                                    participants = listOf(user.uid, r.uid).sorted(),
                                    participantNames = mapOf(r.uid to r.displayName),
                                    participantIds = mapOf(r.uid to r.permanentId),
                                    participantRoles = mapOf(r.uid to r.role.name),
                                    blockedBy = if (r.uid in offlineBlockedUids) mapOf(user.uid to true) else emptyMap()
                                )
                            }
                        if (meta != null && rec != null) {
                            ChatUserProfileScreen(
                                currentUser = user,
                                chat = meta,
                                recipient = rec,
                                onToggleMute = { muted -> viewModel.setDmMuted(meta.id, muted) },
                                onToggleBlock = { blocked -> viewModel.setDmBlocked(meta.id, blocked, rec.uid) },
                                onToggleOwnerReply = { allowed -> viewModel.setDmReplyPermission(meta.id, allowed) },
                                hideMyOnlineStatus = hideMyOnlineStatus,
                                onToggleHideOnline = { hide -> viewModel.toggleHideOnlineStatus(context, hide) },
                                onDeleteChat = {
                                    viewModel.deleteDirectChat(meta.id) {
                                        backStack.removeAll { it == AppRoute.CHAT_USER_PROFILE || it == AppRoute.DIRECT_CHAT_THREAD }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageOwnerScreen(
    myMessages: List<AdminDirectMessage>,
    isBusy: Boolean,
    onSend: (String) -> Unit,
    onDeleteMessage: (String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    "Send a direct message to the Owner. Only the Owner can view this message.",
                    color = UssadhkGrey,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { if (it.length <= 2000) message = it },
                    label = { Text("Message to Owner (${message.length}/2000)") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                GradientButton(
                    text = "Send to Owner",
                    enabled = !isBusy && message.trim().isNotEmpty(),
                    onClick = {
                        onSend(message)
                        message = ""
                    }
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "My Sent Messages (${myMessages.size})",
                    color = UssadhkWhite,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (myMessages.isEmpty()) {
            item {
                UssadhkCard {
                    Text("No messages sent to Owner yet.", color = UssadhkGrey, modifier = Modifier.padding(16.dp))
                }
            }
        }
        items(myMessages.size, key = { myMessages[it].id }) { idx ->
            val msg = myMessages[idx]
            UssadhkCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(msg.messageText, color = UssadhkWhite, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            formatTimestamp(msg.createdAtMillis),
                            color = UssadhkGrey,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    IconButton(onClick = { onDeleteMessage(msg.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = UssadhkOwnerRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleHomeDashboard(
    user: UserAccount,
    departments: List<Department>,
    onNavigate: (AppRoute) -> Unit
) {
    val isOwner = user.role == UserRole.OWNER
    val isVerifiedUser = user.verified && !isOwner

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            UssadhkCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoleAvatarBadge(role = if (isOwner) UserRole.OWNER else UserRole.NORMAL_USER, sizeDp = 50, colorKey = user.uid)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = user.displayName,
                                color = if (isVerifiedUser) UssadhkBlue else UssadhkWhite,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (isVerifiedUser) {
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = UssadhkBlue, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = user.permanentId,
                            color = UssadhkWhite.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.labelMedium
                        )
                        if (isOwner) {
                            Spacer(Modifier.height(6.dp))
                            RolePill(label = "Owner", isOwner = true, isAdmin = false)
                        }
                    }
                }
            }
        }

        if (isOwner) {
            item {
                DashboardGridRow(
right = GridTile("Offline Chat", Icons.Default.Bluetooth, UssadhkSuccess) { onNavigate(AppRoute.OFFLINE_CHAT) }
                )
            }
            item {
                DashboardGridRow(
                    left = GridTile("User Management", Icons.Default.Group, UssadhkBlue) { onNavigate(AppRoute.OWNER_USERS) },
                    right = GridTile("Ban & Appeals", Icons.Default.Gavel, UssadhkOwnerRed) { onNavigate(AppRoute.OWNER_BANS_APPEALS) }
                )
            }
            item {
                DashboardGridRow(
                    left = GridTile("Startup Popup", Icons.Default.NotificationsActive, UssadhkBlue) { onNavigate(AppRoute.OWNER_STARTUP_POPUP) },
                    right = GridTile("Push Update", Icons.Default.SystemUpdate, UssadhkOwnerRed) { onNavigate(AppRoute.OWNER_APP_UPDATE) }
                )
            }
            item {
                DashboardGridRow(
                    left = GridTile("Audit Logs", Icons.Default.History, UssadhkGrey) { onNavigate(AppRoute.OWNER_AUDIT) },
                    right = GridTile("Admin Messages", Icons.Default.Mail, UssadhkPurple) { onNavigate(AppRoute.OWNER_ADMIN_MESSAGES) }
                )
            }
        } else {
            item {
                DashboardGridRow(
                    left = GridTile("Personal Chat", Icons.Default.Chat, UssadhkBlue) { onNavigate(AppRoute.DIRECT_CHATS) },
                    right = GridTile("Offline Chat", Icons.Default.Bluetooth, UssadhkSuccess) { onNavigate(AppRoute.OFFLINE_CHAT) }
                )
            }
            item {
                DashboardTileCard(
                    tile = GridTile("Social Media", Icons.Default.Public, UssadhkPurple) { onNavigate(AppRoute.SOCIAL_MEDIA) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private data class GridTile(
    val title: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
private fun DashboardGridRow(left: GridTile, right: GridTile) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DashboardTileCard(tile = left)
        DashboardTileCard(tile = right)
    }
}

@Composable
private fun DashboardTileCard(tile: GridTile, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = tile.onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = tile.tint.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(tile.icon, contentDescription = tile.title, tint = tile.tint, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = tile.title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text("›", color = UssadhkGrey, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun NotificationPermissionOnLaunch() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    var showSettingsDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            val activity = context as? Activity
            val canAskAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)
            if (!canAskAgain) {
                showSettingsDialog = true
            }
        }
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Enable Notifications", color = UssadhkWhite) },
            text = {
                Text(
                    "Notifications are currently disabled. Please allow notifications in App Settings to receive broadcasts and poll alerts.",
                    color = UssadhkGrey
                )
            },
            confirmButton = {
                Button(onClick = {
                    showSettingsDialog = false
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                    context.startActivity(intent)
                }) { Text("Open Settings") }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Later", color = UssadhkGrey)
                }
            }
        )
    }
}
