package com.himanshu.ussadhk.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.BuildConfig
import com.himanshu.ussadhk.R
import com.himanshu.ussadhk.core.AppConfig
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.domain.model.NotificationItem
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.domain.policy.SecurityPolicies
import com.himanshu.ussadhk.ui.components.RoleAvatarBadge
import com.himanshu.ussadhk.ui.components.RolePill
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.components.formatTimestamp
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkGrey
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkWhite

@Composable
fun ProfileScreen(
    user: UserAccount,
    departments: List<Department>,
    isBusy: Boolean,
    onUpdateDisplayName: (String) -> Unit,
    onEditOwnUniqueId: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onDeleteAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var displayName by remember(user.displayName) { mutableStateOf(user.displayName) }

    var showEditIdDialog by remember { mutableStateOf(false) }
    var uniqueIdText by remember(user.permanentId) { mutableStateOf(user.permanentId) }

    var showDeleteConfirm by remember { mutableStateOf(false) }

    val isOwner = user.role == UserRole.OWNER
    val isVerifiedUser = user.verified && !isOwner

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Edit Display Name") },
            text = {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Public Display Name (2–40 chars)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = !isBusy && displayName.trim().length in 2..40,
                    onClick = {
                        showEditNameDialog = false
                        onUpdateDisplayName(displayName)
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showEditIdDialog) {
        AlertDialog(
            onDismissRequest = { showEditIdDialog = false },
            title = { Text("Edit My Unique ID") },
            text = {
                OutlinedTextField(
                    value = uniqueIdText,
                    onValueChange = { uniqueIdText = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' || c == '_' } },
                    label = { Text(if (isOwner) "Unique ID (3–24 chars)" else "Unique ID (8–24 chars)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = !isBusy && uniqueIdText.trim().length >= (if (isOwner) 3 else 8) && uniqueIdText.trim().length <= 24,
                    onClick = {
                        showEditIdDialog = false
                        onEditOwnUniqueId(uniqueIdText.trim())
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditIdDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account Permanently?") },
            text = {
                Text(
                    "Your account and Unique ID will be permanently deleted and you will return to the Login screen.",
                    color = UssadhkGrey
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                    enabled = !isBusy,
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    }
                ) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        UssadhkCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RoleAvatarBadge(role = if (isOwner) UserRole.OWNER else UserRole.NORMAL_USER, sizeDp = 64, colorKey = user.uid)
                Spacer(Modifier.height(12.dp))
                if (isVerifiedUser) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.displayName,
                            color = UssadhkBlue,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified",
                            tint = UssadhkBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(user.permanentId, color = UssadhkWhite.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
                } else {
                    Text(
                        text = user.displayName,
                        color = UssadhkWhite,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(user.permanentId, color = UssadhkGrey, style = MaterialTheme.typography.bodyMedium)
                }
                if (isOwner) {
                    Spacer(Modifier.height(8.dp))
                    RolePill(label = "Owner", isOwner = true, isAdmin = false)
                }
                Spacer(Modifier.height(14.dp))
                Text("Avatar Color", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))
                val ctxProf = LocalContext.current
                val colorMap by com.himanshu.ussadhk.core.AppPreferences.avatarColorMap.collectAsState()
                val selectedColorName = colorMap[user.uid] ?: ""
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    com.himanshu.ussadhk.core.AppPreferences.AVATAR_COLORS.chunked(4).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            rowItems.forEach { opt ->
                                val isSel = selectedColorName.equals(opt.name, ignoreCase = true)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    androidx.compose.material3.Surface(
                                        color = opt.color,
                                        shape = androidx.compose.foundation.shape.CircleShape,
                                        border = androidx.compose.foundation.BorderStroke(if (isSel) 2.5.dp else 1.dp, if (isSel) com.himanshu.ussadhk.ui.theme.UssadhkSuccess else MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.size(36.dp).clickable {
                                            com.himanshu.ussadhk.core.AppPreferences.setAvatarColor(ctxProf, user.uid, opt.name)
                                        }
                                    ) {
                                        if (isSel) {
                                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                                Text("✓", color = if (opt.name == "White") androidx.compose.ui.graphics.Color.Black else androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(opt.name, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        UssadhkCard {
            Column {
                ProfileMenuRow(
                    icon = Icons.Default.Edit,
                    title = "Edit Display Name",
                    onClick = { showEditNameDialog = true }
                )
                ProfileMenuRow(
                    icon = Icons.Default.Badge,
                    title = "Edit My Unique ID",
                    onClick = { showEditIdDialog = true }
                )


                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = "Logout",
                    isDestructive = true,
                    onClick = onSignOut
                )
            }
        }
    }
}

@Composable
fun SocialMediaScreen() {
    val context = LocalContext.current
    val instagramUrl = "https://www.instagram.com/ussadhk?jplx=MW9wZDZ4c2loZ3k1dg=="

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Follow USSADHK official channels",
            color = UssadhkGrey,
            style = MaterialTheme.typography.bodyMedium
        )
        UssadhkCard {
            Column {
                SocialLinkRow(
                    iconRes = R.drawable.ic_social_instagram,
                    platform = "Instagram",
                    subtitle = "@ussadhk • Tap to open",
                    isAvailable = true,
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(instagramUrl)))
                        }
                    }
                )
                SocialLinkRow(
                    iconRes = R.drawable.ic_social_youtube,
                    platform = "YouTube",
                    subtitle = "Coming Soon",
                    isAvailable = false,
                    onClick = {}
                )
                SocialLinkRow(
                    iconRes = R.drawable.ic_social_telegram,
                    platform = "Telegram",
                    subtitle = "Coming Soon",
                    isAvailable = false,
                    onClick = {}
                )
                SocialLinkRow(
                    iconRes = R.drawable.ic_social_facebook,
                    platform = "Facebook",
                    subtitle = "Coming Soon",
                    isAvailable = false,
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun SocialLinkRow(
    @DrawableRes iconRes: Int,
    platform: String,
    subtitle: String,
    isAvailable: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isAvailable, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = platform,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = platform,
                color = UssadhkWhite,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = if (isAvailable) UssadhkBlue else UssadhkGrey,
                style = MaterialTheme.typography.labelMedium
            )
        }
        if (isAvailable) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = UssadhkGrey,
                modifier = Modifier.size(14.dp)
            )
        } else {
            RolePill(label = "Coming Soon")
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isDestructive) UssadhkOwnerRed else UssadhkBlue,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            color = if (isDestructive) UssadhkOwnerRed else UssadhkWhite,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = UssadhkGrey,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun NotificationsScreen(notifications: List<NotificationItem>) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                OutlinedButton(
                    onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enable Android Notification Permission", color = UssadhkBlue)
                }
            }
        }
        if (notifications.isEmpty()) {
            item {
                UssadhkCard {
                    Text("No notifications yet.", color = UssadhkGrey, modifier = Modifier.padding(20.dp))
                }
            }
        }
        items(notifications, key = { it.id }) { item ->
            UssadhkCard {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = UssadhkBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, color = UssadhkWhite, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(item.body, color = UssadhkGrey, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(formatTimestamp(item.createdAtMillis), color = UssadhkGrey, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    isOwner: Boolean,
    isBusy: Boolean,
    marketingConsent: Boolean,
    onWithdrawMarketingConsent: () -> Unit,
    onWithdrawAllConsent: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit,
    hideOnline: Boolean = false,
    onToggleHideOnline: (Boolean) -> Unit = {},
    blockedChats: List<com.himanshu.ussadhk.domain.model.DirectChat> = emptyList(),
    myUid: String = "",
    onUnblockChat: (String, String) -> Unit = { _, _ -> },
    onOpenSocialMedia: () -> Unit = {}
) {
    val context = LocalContext.current
    var showWithdrawAllDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    if (showWithdrawAllDialog) {
        AlertDialog(
            onDismissRequest = { showWithdrawAllDialog = false },
            title = { Text("Withdraw All Consent?") },
            text = {
                Text(
                    "Withdrawing required Privacy Policy & Terms consent will log your withdrawal and sign you out. You can delete your account anytime.",
                    color = UssadhkGrey
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                    enabled = !isBusy,
                    onClick = {
                        showWithdrawAllDialog = false
                        onWithdrawAllConsent()
                    }
                ) { Text("Withdraw & Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawAllDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Delete Account Permanently?") },
            text = {
                Text(
                    "This permanently deletes your profile, Unique ID, device token, consent logs, and personal data. This cannot be undone.",
                    color = UssadhkGrey
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                    enabled = !isBusy,
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccount()
                    }
                ) { Text("Delete Permanently") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val isDark by com.himanshu.ussadhk.core.AppPreferences.isDarkMode.collectAsState()
        val notifOn by com.himanshu.ussadhk.core.AppPreferences.notificationsEnabled.collectAsState()
        UssadhkCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Appearance & Controls", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth().clickable { com.himanshu.ussadhk.core.AppPreferences.setDarkMode(context, false) }, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Light Mode", color = MaterialTheme.colorScheme.onSurface)
                    androidx.compose.material3.RadioButton(selected = !isDark, onClick = { com.himanshu.ussadhk.core.AppPreferences.setDarkMode(context, false) })
                }
                Row(Modifier.fillMaxWidth().clickable { com.himanshu.ussadhk.core.AppPreferences.setDarkMode(context, true) }, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Dark Mode", color = MaterialTheme.colorScheme.onSurface)
                    androidx.compose.material3.RadioButton(selected = isDark, onClick = { com.himanshu.ussadhk.core.AppPreferences.setDarkMode(context, true) })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Notifications", color = MaterialTheme.colorScheme.onSurface)
                    androidx.compose.material3.Switch(checked = notifOn, onCheckedChange = { com.himanshu.ussadhk.core.AppPreferences.setNotificationsEnabled(context, it) })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Online Status Visible", color = MaterialTheme.colorScheme.onSurface)
                    androidx.compose.material3.Switch(checked = !hideOnline, onCheckedChange = { onToggleHideOnline(!it) })
                }
            }
        }
        val myBlocked = blockedChats.filter { it.blockedBy[myUid] == true }
        if (myBlocked.isNotEmpty()) {
            UssadhkCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Blocked Users (${myBlocked.size})", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    myBlocked.forEach { c ->
                        val oUid = c.participants.firstOrNull { it != myUid } ?: ""
                        val oName = c.participantNames[oUid] ?: "User"
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(oName, color = MaterialTheme.colorScheme.onSurface)
                            TextButton(onClick = { onUnblockChat(c.id, oUid) }) { Text("Unblock", color = UssadhkBlue) }
                        }
                    }
                }
            }
        }
        UssadhkCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = UssadhkBlue)
                    Spacer(Modifier.width(10.dp))
                    Text("Account: Permanent ID locked & verified", color = UssadhkWhite)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = UssadhkBlue)
                    Spacer(Modifier.width(10.dp))
                    Text("App: ${AppConfig.APP_NAME} v${BuildConfig.VERSION_NAME}", color = UssadhkGrey)
                }
                OutlinedButton(onClick = onOpenSocialMedia, modifier = Modifier.fillMaxWidth()) {
                    Text("USSADHK Social Media", color = UssadhkBlue)
                }
            }
        }

        UssadhkCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Privacy & Consent (DPDP Act)", color = UssadhkWhite, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Policy v${AppConfig.POLICY_VERSION} • Marketing: ${if (marketingConsent) "Opted In" else "Withdrawn / Not Opted In"}",
                    color = UssadhkGrey,
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.PRIVACY_POLICY_URL))) }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Privacy Policy", color = UssadhkBlue) }
                    OutlinedButton(
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.TERMS_URL))) }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Terms", color = UssadhkBlue) }
                }
                if (marketingConsent) {
                    OutlinedButton(
                        enabled = !isBusy,
                        onClick = onWithdrawMarketingConsent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Withdraw Marketing Consent", color = UssadhkBlue)
                    }
                }
                if (!isOwner) {
                    OutlinedButton(
                        enabled = !isBusy,
                        onClick = { showWithdrawAllDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Withdraw All Consent", color = UssadhkOwnerRed)
                    }
                }
            }
        }

        if (!isOwner) {
            UssadhkCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Account Deletion", color = UssadhkWhite, style = MaterialTheme.typography.titleMedium)
                    Button(
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                        onClick = { showDeleteConfirmDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Delete Account")
                    }
                    TextButton(
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.DELETE_ACCOUNT_URL))) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Web Account Deletion Page", color = UssadhkGrey)
                    }
                }
            }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back", color = UssadhkBlue)
        }
    }
}

@Composable
fun SavedMessagesScreen(
    items: List<com.himanshu.ussadhk.core.SavedMessageItem>,
    onRemove: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (items.isEmpty()) {
            item {
                UssadhkCard {
                    Text("No saved messages yet. Long-press any chat message to save it locally (encrypted on this phone only).", color = UssadhkGrey, modifier = Modifier.padding(20.dp))
                }
            }
        }
        items(items, key = { it.id }) { item ->
            UssadhkCard {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(item.senderName, color = UssadhkBlue, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(item.messageText, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(formatTimestamp(item.createdAtMillis), color = UssadhkGrey, style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = { onRemove(item.id) }) { Text("Remove", color = UssadhkOwnerRed) }
                }
            }
        }
    }
}
