package com.himanshu.ussadhk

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
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himanshu.ussadhk.core.AppConfig
import com.himanshu.ussadhk.core.AppPreferences
import com.himanshu.ussadhk.core.OfflineNearbyManager
import com.himanshu.ussadhk.domain.model.AdminDirectMessage
import com.himanshu.ussadhk.domain.model.AppealStatus
import com.himanshu.ussadhk.domain.model.BroadcastMessage
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.domain.model.DirectChat
import com.himanshu.ussadhk.domain.model.DmRecipient
import com.himanshu.ussadhk.domain.model.Poll
import com.himanshu.ussadhk.domain.model.SessionState
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.notifications.NotificationHelper
import com.himanshu.ussadhk.ui.components.BottomNavItemSpec
import com.himanshu.ussadhk.ui.components.BrandLogoVariant
import com.himanshu.ussadhk.ui.components.GradientButton
import com.himanshu.ussadhk.ui.components.RoleAvatarBadge
import com.himanshu.ussadhk.ui.components.RolePill
import com.himanshu.ussadhk.ui.components.UssadhkBrandLogo
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.components.UssadhkFloatingBottomBar
import com.himanshu.ussadhk.ui.components.formatTimestamp
import com.himanshu.ussadhk.ui.screens.AppUpdatePopupDialog
import com.himanshu.ussadhk.ui.screens.BanAndAppealScreen
import com.himanshu.ussadhk.ui.screens.BroadcastFeedScreen
import com.himanshu.ussadhk.ui.screens.ChatUserProfileScreen
import com.himanshu.ussadhk.ui.screens.CreateBroadcastScreen
import com.himanshu.ussadhk.ui.screens.CreatePollScreen
import com.himanshu.ussadhk.ui.screens.DirectChatListScreen
import com.himanshu.ussadhk.ui.screens.DirectChatThreadScreen
import com.himanshu.ussadhk.ui.screens.ForceUpdateLockScreen
import com.himanshu.ussadhk.ui.screens.LoginScreen
import com.himanshu.ussadhk.ui.screens.NotificationsScreen
import com.himanshu.ussadhk.ui.screens.OfflineChatScreen
import com.himanshu.ussadhk.ui.screens.OwnerAdminMessagesScreen
import com.himanshu.ussadhk.ui.screens.OwnerAnnouncementPopupDialog
import com.himanshu.ussadhk.ui.screens.OwnerAppUpdateManagerScreen
import com.himanshu.ussadhk.ui.screens.OwnerAuditLogsScreen
import com.himanshu.ussadhk.ui.screens.OwnerBansAndAppealsScreen
import com.himanshu.ussadhk.ui.screens.OwnerDepartmentsScreen
import com.himanshu.ussadhk.ui.screens.OwnerInvitationsScreen
import com.himanshu.ussadhk.ui.screens.OwnerStartupPopupManagerScreen
import com.himanshu.ussadhk.ui.screens.OwnerUsersScreen
import com.himanshu.ussadhk.ui.screens.PollListScreen
import com.himanshu.ussadhk.ui.screens.ProfileScreen
import com.himanshu.ussadhk.ui.screens.RoleSelectionScreen
import com.himanshu.ussadhk.ui.screens.SavedMessagesScreen
import com.himanshu.ussadhk.ui.screens.SenderBroadcastHistoryScreen
import com.himanshu.ussadhk.ui.screens.SettingsScreen
import com.himanshu.ussadhk.ui.screens.SocialMediaScreen
import com.himanshu.ussadhk.ui.screens.SplashScreen
import com.himanshu.ussadhk.ui.screens.VoterListScreen
import com.himanshu.ussadhk.ui.theme.UssadhkBadgeRed
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkBrandGreen
import com.himanshu.ussadhk.ui.theme.UssadhkGold
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkPurple
import com.himanshu.ussadhk.ui.theme.UssadhkSuccess
import com.himanshu.ussadhk.ui.theme.UssadhkTheme
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens
import com.himanshu.ussadhk.ui.theme.UssadhkWarning
import com.himanshu.ussadhk.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory((application as UssadhkApplication).container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AppPreferences.init(applicationContext)
        setContent {
            val isDark by AppPreferences.isDarkMode.collectAsStateWithLifecycle()
            UssadhkTheme(darkTheme = isDark) {
                UssadhkAppRoot(viewModel)
            }
        }
    }
}

@Composable
private fun UssadhkAppRoot(viewModel: MainViewModel) {
    val colors = UssadhkThemeTokens.colors
    var splashDone by remember { mutableStateOf(false) }
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val departments by viewModel.departments.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val hasSubmittedAppeal by viewModel.hasSubmittedAppeal.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val context = LocalContext.current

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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = UssadhkBrandGreen)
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = colors.textPrimary)
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = { viewModel.refreshSession() }) {
                        Text("Retry", color = colors.brandAccentGreen)
                    }
                    TextButton(onClick = { viewModel.signOut() }) {
                        Text("Sign Out", color = UssadhkOwnerRed)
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
    DIRECT_CHATS("Chats"),
    OFFLINE_CHAT("Offline Chat"),
    DIRECT_CHAT_THREAD("Personal Message"),
    CHAT_USER_PROFILE("Chat Privacy")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoleDashboardShell(user: UserAccount, viewModel: MainViewModel) {
    val colors = UssadhkThemeTokens.colors
    val backStack = remember { mutableStateListOf(AppRoute.DIRECT_CHATS) }
    val currentRoute = backStack.lastOrNull() ?: AppRoute.DIRECT_CHATS
    var activeVoterPoll by remember { mutableStateOf<Poll?>(null) }
    var activeSenderSample by remember { mutableStateOf<BroadcastMessage?>(null) }
    var activeDmChatId by remember { mutableStateOf("") }
    var activeDmRecipient by remember { mutableStateOf<DmRecipient?>(null) }
    var ownerSearchOpen by remember { mutableStateOf(false) }
    var ownerSearchQuery by remember { mutableStateOf("") }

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
    val view = LocalView.current
    val hasDarkHeader = currentRoute == AppRoute.DIRECT_CHAT_THREAD ||
        currentRoute == AppRoute.HOME ||
        (currentRoute !in listOf(AppRoute.DIRECT_CHATS, AppRoute.PROFILE, AppRoute.SETTINGS))

    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val lightIconsOnStatusBar = !colors.isDark && !hasDarkHeader
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = lightIconsOnStatusBar
    }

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

    val totalUnreadChats = remember(unreadCounts) { unreadCounts.values.sum() }
    val pendingAppealsCount = remember(appeals) { appeals.count { it.status == AppealStatus.PENDING } }

    val topLevelRoutes = remember(user.role) {
        if (user.role == UserRole.OWNER) {
            listOf(AppRoute.DIRECT_CHATS, AppRoute.PROFILE, AppRoute.SETTINGS, AppRoute.HOME)
        } else {
            listOf(AppRoute.DIRECT_CHATS, AppRoute.PROFILE, AppRoute.SETTINGS)
        }
    }
    val isTopLevel = currentRoute in topLevelRoutes

    val bottomNavItems = remember(user.role, totalUnreadChats, pendingAppealsCount) {
        buildList {
            add(
                BottomNavItemSpec(
                    id = AppRoute.DIRECT_CHATS.name,
                    label = "Chats",
                    selectedIcon = Icons.Filled.ChatBubble,
                    unselectedIcon = Icons.Outlined.ChatBubbleOutline,
                    badgeCount = totalUnreadChats
                )
            )
            add(
                BottomNavItemSpec(
                    id = AppRoute.PROFILE.name,
                    label = "Profile",
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person
                )
            )
            add(
                BottomNavItemSpec(
                    id = AppRoute.SETTINGS.name,
                    label = "Settings",
                    selectedIcon = Icons.Filled.Settings,
                    unselectedIcon = Icons.Outlined.Settings
                )
            )
            if (user.role == UserRole.OWNER) {
                add(
                    BottomNavItemSpec(
                        id = AppRoute.HOME.name,
                        label = "Owner Panel",
                        selectedIcon = Icons.Filled.WorkspacePremium,
                        unselectedIcon = Icons.Outlined.WorkspacePremium,
                        badgeCount = pendingAppealsCount
                    )
                )
            }
        }
    }

    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = if (isTopLevel) Modifier.padding(bottom = 86.dp) else Modifier.navigationBarsPadding()
            )
        },
        topBar = {
            when (currentRoute) {
                AppRoute.DIRECT_CHAT_THREAD -> Unit // Thread renders its own emerald header & back button
                AppRoute.DIRECT_CHATS -> {
                    // Screenshot 1 Header: Lock Bubble + USSADHK + 3-dot Menu
                    Surface(
                        color = colors.headerBgLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UssadhkBrandLogo(variant = BrandLogoVariant.LOCK_BUBBLE, size = 34.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "USSADHK",
                                    color = colors.brandTitleGreen,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            var overflowOpen by remember { mutableStateOf(false) }
                            Box {
                                IconButton(
                                    onClick = { overflowOpen = true },
                                    modifier = Modifier.testTag("chats_overflow_menu")
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = colors.textPrimary)
                                }
                                DropdownMenu(expanded = overflowOpen, onDismissRequest = { overflowOpen = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Broadcasts") },
                                        leadingIcon = { Icon(Icons.Default.Campaign, null, tint = colors.brandAccentGreen) },
                                        onClick = { overflowOpen = false; navigateTo(AppRoute.BROADCASTS) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Polls") },
                                        leadingIcon = { Icon(Icons.Default.Poll, null, tint = UssadhkBlue) },
                                        onClick = { overflowOpen = false; navigateTo(AppRoute.POLLS) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Offline Nearby Chat") },
                                        leadingIcon = { Icon(Icons.Default.Bluetooth, null, tint = UssadhkSuccess) },
                                        onClick = { overflowOpen = false; navigateTo(AppRoute.OFFLINE_CHAT) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Saved Messages") },
                                        leadingIcon = { Icon(Icons.Default.Description, null, tint = UssadhkPurple) },
                                        onClick = {
                                            overflowOpen = false
                                            viewModel.loadSavedMessages(context)
                                            navigateTo(AppRoute.SAVED_MESSAGES)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Notifications") },
                                        leadingIcon = { Icon(Icons.Default.History, null, tint = colors.textPrimary) },
                                        onClick = { overflowOpen = false; navigateTo(AppRoute.ALERTS) }
                                    )
                                    if (user.role != UserRole.OWNER) {
                                        DropdownMenuItem(
                                            text = { Text("Message Owner") },
                                            leadingIcon = { Icon(Icons.Default.Mail, null, tint = UssadhkOwnerRed) },
                                            onClick = { overflowOpen = false; navigateTo(AppRoute.MESSAGE_OWNER) }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Social Media") },
                                        leadingIcon = { Icon(Icons.Default.Public, null, tint = UssadhkBlue) },
                                        onClick = { overflowOpen = false; navigateTo(AppRoute.SOCIAL_MEDIA) }
                                    )
                                }
                            }
                        }
                    }
                }
                AppRoute.HOME -> {
                    // Screenshot 2 Left Panel Header: Emerald Green + Shield Bubble + USSADHK + Search + 3-dot Menu
                    Surface(
                        color = colors.headerEmerald,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UssadhkBrandLogo(variant = BrandLogoVariant.SHIELD_BUBBLE, size = 34.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "USSADHK",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {
                                    ownerSearchOpen = !ownerSearchOpen
                                    if (!ownerSearchOpen) ownerSearchQuery = ""
                                }) {
                                    Icon(Icons.Default.Search, contentDescription = "Search Owner Tools", tint = Color.White)
                                }
                                var ownerMenuOpen by remember { mutableStateOf(false) }
                                Box {
                                    IconButton(onClick = { ownerMenuOpen = true }) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "Owner Menu", tint = Color.White)
                                    }
                                    DropdownMenu(expanded = ownerMenuOpen, onDismissRequest = { ownerMenuOpen = false }) {
                                        DropdownMenuItem(
                                            text = { Text("Broadcasts") },
                                            onClick = { ownerMenuOpen = false; navigateTo(AppRoute.BROADCASTS) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Polls") },
                                            onClick = { ownerMenuOpen = false; navigateTo(AppRoute.POLLS) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Offline Nearby Chat") },
                                            onClick = { ownerMenuOpen = false; navigateTo(AppRoute.OFFLINE_CHAT) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Saved Messages") },
                                            onClick = {
                                                ownerMenuOpen = false
                                                viewModel.loadSavedMessages(context)
                                                navigateTo(AppRoute.SAVED_MESSAGES)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Notifications") },
                                            onClick = { ownerMenuOpen = false; navigateTo(AppRoute.ALERTS) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Social Media") },
                                            onClick = { ownerMenuOpen = false; navigateTo(AppRoute.SOCIAL_MEDIA) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                AppRoute.PROFILE, AppRoute.SETTINGS -> {
                    // Screenshot 3 Header: Dots Outline Bubble + USSADHK / Messaging App + Profile|Settings Tab Bar
                    Surface(
                        color = colors.headerBgLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UssadhkBrandLogo(variant = BrandLogoVariant.DOTS_OUTLINE, size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "USSADHK",
                                        color = colors.brandTitleGreen,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Messaging App",
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                val profileActive = currentRoute == AppRoute.PROFILE
                                val settingsActive = currentRoute == AppRoute.SETTINGS
                                TopAccountSubTab(
                                    label = "Profile",
                                    icon = Icons.Outlined.Person,
                                    selected = profileActive,
                                    onClick = {
                                        backStack.clear()
                                        backStack.add(AppRoute.PROFILE)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                TopAccountSubTab(
                                    label = "Settings",
                                    icon = Icons.Outlined.Settings,
                                    selected = settingsActive,
                                    onClick = {
                                        backStack.clear()
                                        backStack.add(AppRoute.SETTINGS)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            HorizontalDivider(color = colors.dividerColor)
                        }
                    }
                }
                else -> {
                    TopAppBar(
                        title = {
                            Text(
                                text = currentRoute.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            if (backStack.size > 1) {
                                IconButton(onClick = { navigateBack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.headerEmerald),
                        actions = {
                            if (user.role != UserRole.NORMAL_USER && currentRoute == AppRoute.POLLS) {
                                IconButton(onClick = { navigateTo(AppRoute.CREATE_POLL) }) {
                                    Icon(Icons.Default.PostAdd, contentDescription = "Create Poll", tint = Color.White)
                                }
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            if (user.role != UserRole.NORMAL_USER && currentRoute == AppRoute.BROADCASTS) {
                FloatingActionButton(
                    onClick = { navigateTo(AppRoute.CREATE_BROADCAST) },
                    containerColor = UssadhkBrandGreen,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = "New Broadcast")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (!isOnline && currentRoute != AppRoute.DIRECT_CHAT_THREAD) {
                    Surface(
                        color = if (isOfflineNearbyRunning) colors.mintHighlightBg else UssadhkWarning.copy(alpha = 0.16f),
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
                            color = if (isOfflineNearbyRunning) colors.brandAccentGreen else UssadhkWarning,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentRoute) {
                        AppRoute.HOME -> RoleHomeDashboard(
                            user = user,
                            departments = departments,
                            pendingAppealsCount = pendingAppealsCount,
                            showSearch = ownerSearchOpen,
                            searchQuery = ownerSearchQuery,
                            onSearchQueryChange = { ownerSearchQuery = it },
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
                            SavedMessagesScreen(
                                items = savedItems,
                                onRemove = { id -> viewModel.removeSavedMessage(context, id) }
                            )
                        }
                        AppRoute.ALERTS -> NotificationsScreen(notifications = notifications)
                        AppRoute.PROFILE, AppRoute.SETTINGS -> {
                            val mktConsent by viewModel.marketingConsent.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) { viewModel.loadConsentStatus() }
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                if (maxWidth >= 600.dp) {
                                    // Tablet / Wide screen 2-column layout matching Screenshot 3
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ProfileScreen(
                                            user = user,
                                            departments = departments,
                                            isBusy = isBusy,
                                            onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                            onEditOwnUniqueId = { newId -> viewModel.updateOwnUniqueId(newId, user.role == UserRole.OWNER) },
                                            onOpenSettings = {
                                                backStack.clear()
                                                backStack.add(AppRoute.SETTINGS)
                                            },
                                            onDeleteAccount = { viewModel.deleteOwnAccount() },
                                            onSignOut = { viewModel.signOut() },
                                            modifier = Modifier.weight(1f)
                                        )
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
                                            onOpenSocialMedia = { navigateTo(AppRoute.SOCIAL_MEDIA) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else if (currentRoute == AppRoute.PROFILE) {
                                    ProfileScreen(
                                        user = user,
                                        departments = departments,
                                        isBusy = isBusy,
                                        onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                        onEditOwnUniqueId = { newId -> viewModel.updateOwnUniqueId(newId, user.role == UserRole.OWNER) },
                                        onOpenSettings = {
                                            backStack.clear()
                                            backStack.add(AppRoute.SETTINGS)
                                        },
                                        onDeleteAccount = { viewModel.deleteOwnAccount() },
                                        onSignOut = { viewModel.signOut() }
                                    )
                                } else {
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
                            }
                        }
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
                            onToggleScanning = { en -> viewModel.toggleNearbyScanning(context, en) },
                            onBlockPeer = { uid -> viewModel.toggleOfflineBlockUser(context, user.uid, uid, true) },
                            onUnblockPeer = { uid -> viewModel.toggleOfflineBlockUser(context, user.uid, uid, false) },
                            onStatusMessage = { msg -> viewModel.showTempBanner(msg) },
                            onOpenChat = { chatId, rec ->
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
                            onToggleScanning = { en -> viewModel.toggleNearbyScanning(context, en) },
                            onToggleDiscoverable = { en -> viewModel.toggleDiscoverableInScan(context, en) },
                            onStatusMessage = { msg -> viewModel.showTempBanner(msg) },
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
                                onDeleteChat = { viewModel.deleteDirectChat(activeDmChatId) { navigateBack() } },
                                onNavigateBack = { navigateBack() }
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

            if (isTopLevel) {
                UssadhkFloatingBottomBar(
                    items = bottomNavItems,
                    selectedId = currentRoute.name,
                    onSelect = { selectedId ->
                        val target = AppRoute.entries.firstOrNull { it.name == selectedId } ?: AppRoute.DIRECT_CHATS
                        backStack.clear()
                        backStack.add(target)
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun TopAccountSubTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UssadhkThemeTokens.colors
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) colors.brandAccentGreen else colors.textSecondary,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = label,
                color = if (selected) colors.brandAccentGreen else colors.textSecondary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(if (selected) colors.brandAccentGreen else Color.Transparent)
        )
    }
}

@Composable
private fun MessageOwnerScreen(
    myMessages: List<AdminDirectMessage>,
    isBusy: Boolean,
    onSend: (String) -> Unit,
    onDeleteMessage: (String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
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
                    color = colors.textSecondary,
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
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (myMessages.isEmpty()) {
            item {
                UssadhkCard {
                    Text("No messages sent to Owner yet.", color = colors.textSecondary, modifier = Modifier.padding(16.dp))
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
                        Text(msg.messageText, color = colors.textPrimary, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            formatTimestamp(msg.createdAtMillis),
                            color = colors.textSecondary,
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

private data class OwnerPanelActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val badgeCount: Int = 0,
    val onClick: () -> Unit
)

@Composable
private fun RoleHomeDashboard(
    user: UserAccount,
    departments: List<Department>,
    pendingAppealsCount: Int,
    showSearch: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNavigate: (AppRoute) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    val isOwner = user.role == UserRole.OWNER

    val ownerItems = remember(pendingAppealsCount) {
        listOf(
            OwnerPanelActionItem(
                title = "User Management",
                subtitle = "View, search and manage all users",
                icon = Icons.Default.Group,
                tint = UssadhkBrandGreen
            ) { onNavigate(AppRoute.OWNER_USERS) },
            OwnerPanelActionItem(
                title = "Verify / Unverify Users",
                subtitle = "Verify or remove verification from users",
                icon = Icons.Default.Verified,
                tint = UssadhkBrandGreen
            ) { onNavigate(AppRoute.OWNER_USERS) },
            OwnerPanelActionItem(
                title = "Edit Unique ID",
                subtitle = "Change any user's Unique ID (min 3 characters)",
                icon = Icons.Default.Edit,
                tint = UssadhkBrandGreen
            ) { onNavigate(AppRoute.OWNER_USERS) },
            OwnerPanelActionItem(
                title = "Delete User ID",
                subtitle = "Permanently delete a user's Unique ID",
                icon = Icons.Default.Delete,
                tint = UssadhkOwnerRed
            ) { onNavigate(AppRoute.OWNER_USERS) },
            OwnerPanelActionItem(
                title = "Ban Users",
                subtitle = "Ban or unban users from the app",
                icon = Icons.Default.Block,
                tint = UssadhkOwnerRed
            ) { onNavigate(AppRoute.OWNER_USERS) },
            OwnerPanelActionItem(
                title = "Ban Appeals",
                subtitle = "Review and manage ban appeal requests",
                icon = Icons.Default.Description,
                tint = UssadhkBrandGreen,
                badgeCount = pendingAppealsCount
            ) { onNavigate(AppRoute.OWNER_BANS_APPEALS) },
            OwnerPanelActionItem(
                title = "Startup Popup Management",
                subtitle = "Create, edit or remove app startup popups",
                icon = Icons.Default.Image,
                tint = UssadhkBrandGreen
            ) { onNavigate(AppRoute.OWNER_STARTUP_POPUP) },
            OwnerPanelActionItem(
                title = "Push Update",
                subtitle = "Send a force or optional update notification to users",
                icon = Icons.Default.CloudUpload,
                tint = UssadhkBrandGreen
            ) { onNavigate(AppRoute.OWNER_APP_UPDATE) },
            OwnerPanelActionItem(
                title = "Broadcasts",
                subtitle = "Send or manage announcements across locations",
                icon = Icons.Default.Campaign,
                tint = UssadhkBlue
            ) { onNavigate(AppRoute.BROADCASTS) },
            OwnerPanelActionItem(
                title = "Polls",
                subtitle = "Create, publish and review polls",
                icon = Icons.Default.Poll,
                tint = UssadhkPurple
            ) { onNavigate(AppRoute.POLLS) },
            OwnerPanelActionItem(
                title = "Invitation Codes",
                subtitle = "Generate and revoke single-use admin invites",
                icon = Icons.Default.ConfirmationNumber,
                tint = UssadhkBlue
            ) { onNavigate(AppRoute.OWNER_INVITES) },
            OwnerPanelActionItem(
                title = "Locations",
                subtitle = "Manage app locations and departments (${departments.size})",
                icon = Icons.Default.LocationOn,
                tint = UssadhkBrandGreen
            ) { onNavigate(AppRoute.OWNER_DEPARTMENTS) },
            OwnerPanelActionItem(
                title = "Admin Messages",
                subtitle = "Read direct messages from verified admins",
                icon = Icons.Default.Mail,
                tint = UssadhkPurple
            ) { onNavigate(AppRoute.OWNER_ADMIN_MESSAGES) },
            OwnerPanelActionItem(
                title = "Audit Logs",
                subtitle = "View and manage owner security audit logs",
                icon = Icons.Default.History,
                tint = colors.textSecondary
            ) { onNavigate(AppRoute.OWNER_AUDIT) },
            OwnerPanelActionItem(
                title = "Offline Chat",
                subtitle = "Connect with nearby USSADHK phones without internet",
                icon = Icons.Default.Bluetooth,
                tint = UssadhkSuccess
            ) { onNavigate(AppRoute.OFFLINE_CHAT) }
        )
    }

    val filteredOwnerItems = remember(ownerItems, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) ownerItems
        else ownerItems.filter {
            it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 98.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showSearch) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search owner controls...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Soft Mint Owner Summary Card matching Screenshot 2 Left Panel
        item {
            Surface(
                color = colors.ownerCardBg,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, colors.brandAccentGreen.copy(alpha = 0.20f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = colors.brandAccentGreen,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .size(92.dp)
                            .alpha(0.10f)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoleAvatarBadge(
                            role = if (isOwner) UserRole.OWNER else UserRole.NORMAL_USER,
                            sizeDp = 56,
                            colorKey = user.uid
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isOwner) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = null,
                                        tint = UssadhkGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = if (isOwner) "Owner" else user.displayName,
                                    color = colors.textPrimary,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isOwner) {
                                    RolePill(label = "Owner", isOwner = true)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "ID: ${user.permanentId}",
                                color = colors.textSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }

        if (isOwner) {
            item {
                Column(modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = UssadhkGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Owner Panel",
                            color = colors.textPrimary,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Manage users, verification, bans, updates and app controls",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            items(filteredOwnerItems, key = { it.title }) { action ->
                OwnerPanelCard(item = action)
            }
        } else {
            item {
                OwnerPanelCard(
                    item = OwnerPanelActionItem(
                        title = "Chats",
                        subtitle = "Direct encrypted conversations",
                        icon = Icons.Default.ChatBubble,
                        tint = UssadhkBrandGreen
                    ) { onNavigate(AppRoute.DIRECT_CHATS) }
                )
            }
            item {
                OwnerPanelCard(
                    item = OwnerPanelActionItem(
                        title = "Offline Chat",
                        subtitle = "Nearby P2P messaging without internet",
                        icon = Icons.Default.Bluetooth,
                        tint = UssadhkSuccess
                    ) { onNavigate(AppRoute.OFFLINE_CHAT) }
                )
            }
            item {
                OwnerPanelCard(
                    item = OwnerPanelActionItem(
                        title = "Broadcasts",
                        subtitle = "View announcements from Owner & Admins",
                        icon = Icons.Default.Campaign,
                        tint = UssadhkBlue
                    ) { onNavigate(AppRoute.BROADCASTS) }
                )
            }
            item {
                OwnerPanelCard(
                    item = OwnerPanelActionItem(
                        title = "Polls",
                        subtitle = "Participate in active polls",
                        icon = Icons.Default.Poll,
                        tint = UssadhkPurple
                    ) { onNavigate(AppRoute.POLLS) }
                )
            }
            item {
                OwnerPanelCard(
                    item = OwnerPanelActionItem(
                        title = "Social Media",
                        subtitle = "Follow official USSADHK channels",
                        icon = Icons.Default.Public,
                        tint = UssadhkBlue
                    ) { onNavigate(AppRoute.SOCIAL_MEDIA) }
                )
            }
        }
    }
}

@Composable
private fun OwnerPanelCard(item: OwnerPanelActionItem) {
    val colors = UssadhkThemeTokens.colors
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = item.onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = item.tint.copy(alpha = 0.14f),
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (item.badgeCount > 0) {
                Surface(
                    color = UssadhkBadgeRed,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun NotificationPermissionOnLaunch() {
    val colors = UssadhkThemeTokens.colors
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
            title = { Text("Enable Notifications", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Notifications are currently disabled. Please allow notifications in App Settings to receive broadcasts and poll alerts.",
                    color = colors.textSecondary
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
                    Text("Later", color = colors.textSecondary)
                }
            }
        )
    }
}
