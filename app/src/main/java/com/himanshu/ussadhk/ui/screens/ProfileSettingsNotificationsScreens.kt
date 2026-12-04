package com.himanshu.ussadhk.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.himanshu.ussadhk.BuildConfig
import com.himanshu.ussadhk.R
import com.himanshu.ussadhk.core.AppConfig
import com.himanshu.ussadhk.core.AppPreferences
import com.himanshu.ussadhk.core.SavedMessageItem
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.domain.model.DirectChat
import com.himanshu.ussadhk.domain.model.NotificationItem
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.ui.components.RoleAvatarBadge
import com.himanshu.ussadhk.ui.components.RolePill
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.components.formatTimestamp
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkBrightGreen
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens

@Composable
fun ProfileScreen(
    user: UserAccount,
    departments: List<Department>,
    isBusy: Boolean,
    onUpdateDisplayName: (String) -> Unit,
    onEditOwnUniqueId: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onDeleteAccount: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: androidx.compose.ui.unit.Dp = 92.dp
) {
    val colors = UssadhkThemeTokens.colors
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var showEditNameDialog by remember { mutableStateOf(false) }
    var displayName by remember(user.displayName) { mutableStateOf(user.displayName) }

    var showEditIdDialog by remember { mutableStateOf(false) }
    var uniqueIdText by remember(user.permanentId) { mutableStateOf(user.permanentId) }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var highlightAvatarPicker by remember { mutableStateOf(false) }

    val isOwner = user.role == UserRole.OWNER
    val isVerifiedUser = user.verified && !isOwner

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Edit Display Name", fontWeight = FontWeight.Bold) },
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
            title = { Text("Edit My Unique ID", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = uniqueIdText,
                    onValueChange = {
                        uniqueIdText = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' || c == '_' }
                    },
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
                    color = colors.textSecondary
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
                ) { Text("Continue", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        UssadhkCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "My Profile",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                    if (isOwner) {
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            RolePill(label = "Owner", isOwner = true)
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // 96dp Avatar with White Ring + Green Edit Badge
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clickable { highlightAvatarPicker = !highlightAvatarPicker },
                    contentAlignment = Alignment.Center
                ) {
                    RoleAvatarBadge(
                        role = if (isOwner) UserRole.OWNER else UserRole.NORMAL_USER,
                        sizeDp = 94,
                        colorKey = user.uid,
                        ringBorder = true
                    )
                    Surface(
                        color = UssadhkBrightGreen,
                        shape = CircleShape,
                        border = BorderStroke(2.dp, colors.cardBg),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(30.dp)
                            .clickable { showEditNameDialog = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Profile",
                                tint = Color(0xFF06210E),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.displayName,
                        color = if (isVerifiedUser) UssadhkBlue else colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isVerifiedUser) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified",
                            tint = UssadhkBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Copyable ID pill
                Surface(
                    color = colors.inputPillBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.clickable {
                        clipboard.setText(AnnotatedString(user.permanentId))
                        Toast.makeText(context, "Unique ID copied", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ID: ${user.permanentId}",
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Unique ID",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Display Name Editable Field Box
                ProfileEditableFieldCard(
                    icon = Icons.Default.Person,
                    label = "Display Name",
                    value = user.displayName,
                    testTag = "edit_display_name_field",
                    onEditClick = { showEditNameDialog = true }
                )

                Spacer(Modifier.height(12.dp))

                // Unique ID Editable Field Box
                ProfileEditableFieldCard(
                    icon = null,
                    prefixSymbol = "@",
                    label = "Unique ID",
                    value = user.permanentId,
                    testTag = "edit_unique_id_field",
                    onEditClick = { showEditIdDialog = true }
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (isOwner) {
                        "Owner Unique ID must be 3–24 characters and must be unique."
                    } else {
                        "Unique ID must be at least 8 characters and must be unique."
                    },
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = colors.dividerColor)
                Spacer(Modifier.height(14.dp))

                // Avatar Colour Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = colors.brandAccentGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Avatar Colour",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Choose a background colour for your avatar.",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))

                val colorMap by AppPreferences.avatarColorMap.collectAsState()
                val selectedColorName = colorMap[user.uid] ?: ""
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AppPreferences.AVATAR_COLORS.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { opt ->
                                val isSel = selectedColorName.equals(opt.name, ignoreCase = true)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            AppPreferences.setAvatarColor(context, user.uid, opt.name)
                                        }
                                ) {
                                    Surface(
                                        color = opt.color,
                                        shape = CircleShape,
                                        border = BorderStroke(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) UssadhkBrightGreen else colors.cardBorder
                                        ),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        if (isSel) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = if (opt.name == "White") Color.Black else Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        text = opt.name,
                                        color = if (isSel) colors.textPrimary else colors.textSecondary,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            }
                            if (rowItems.size < 4) {
                                repeat(4 - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Logout action card
        UssadhkCard(
            modifier = Modifier.testTag("logout_card"),
            onClick = onSignOut
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Logout",
                    tint = UssadhkOwnerRed,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Logout",
                    color = UssadhkOwnerRed,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ProfileEditableFieldCard(
    icon: ImageVector?,
    prefixSymbol: String? = null,
    label: String,
    value: String,
    testTag: String,
    onEditClick: () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    Surface(
        color = colors.cardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onEditClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                } else if (prefixSymbol != null) {
                    Text(
                        text = prefixSymbol,
                        color = colors.textSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                color = colors.inputPillBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = value,
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit $label",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(17.dp)
                    )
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
    blockedChats: List<DirectChat> = emptyList(),
    myUid: String = "",
    onUnblockChat: (String, String) -> Unit = { _, _ -> },
    onOpenSocialMedia: () -> Unit = {},
    modifier: Modifier = Modifier,
    bottomPadding: androidx.compose.ui.unit.Dp = 92.dp
) {
    val colors = UssadhkThemeTokens.colors
    val context = LocalContext.current

    var showWithdrawAllDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showBlockedDialog by remember { mutableStateOf(false) }
    var showConsentDialog by remember { mutableStateOf(false) }
    var showAppInfoDialog by remember { mutableStateOf(false) }

    val myBlocked = remember(blockedChats, myUid) {
        blockedChats.filter { it.blockedBy[myUid] == true }
    }

    if (showWithdrawAllDialog) {
        AlertDialog(
            onDismissRequest = { showWithdrawAllDialog = false },
            title = { Text("Withdraw All Consent?") },
            text = {
                Text(
                    "Withdrawing required Privacy Policy & Terms consent will log your withdrawal and sign you out. You can delete your account anytime.",
                    color = colors.textSecondary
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
                ) { Text("Withdraw & Sign Out", color = Color.White) }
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
                    color = colors.textSecondary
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
                ) { Text("Delete Permanently", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showBlockedDialog) {
        AlertDialog(
            onDismissRequest = { showBlockedDialog = false },
            title = { Text("Blocked Users (${myBlocked.size})", fontWeight = FontWeight.Bold) },
            text = {
                if (myBlocked.isEmpty()) {
                    Text("You haven't blocked anyone.", color = colors.textSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        myBlocked.forEach { c ->
                            val oUid = c.participants.firstOrNull { it != myUid } ?: ""
                            val oName = c.participantNames[oUid] ?: "User"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(oName, color = colors.textPrimary, fontWeight = FontWeight.Medium)
                                TextButton(onClick = { onUnblockChat(c.id, oUid) }) {
                                    Text("Unblock", color = colors.brandAccentGreen, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBlockedDialog = false }) { Text("Close") }
            }
        )
    }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            title = { Text("Privacy & Consent (DPDP Act)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Policy v${AppConfig.POLICY_VERSION} • Marketing: ${if (marketingConsent) "Opted In" else "Withdrawn / Not Opted In"}",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (marketingConsent) {
                        OutlinedButton(
                            enabled = !isBusy,
                            onClick = { onWithdrawMarketingConsent() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Withdraw Marketing Consent", color = colors.brandAccentGreen)
                        }
                    }
                    if (!isOwner) {
                        OutlinedButton(
                            enabled = !isBusy,
                            onClick = {
                                showConsentDialog = false
                                showWithdrawAllDialog = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Withdraw All Consent", color = UssadhkOwnerRed)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showConsentDialog = false }) { Text("Close") }
            }
        )
    }

    if (showAppInfoDialog) {
        AlertDialog(
            onDismissRequest = { showAppInfoDialog = false },
            title = { Text("App Information", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Account: Permanent ID locked & verified",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Version: ${AppConfig.APP_NAME} v${BuildConfig.VERSION_NAME}",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(
                        onClick = {
                            showAppInfoDialog = false
                            onOpenSocialMedia()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("USSADHK Social Media", color = colors.brandAccentGreen, fontWeight = FontWeight.SemiBold)
                    }
                    if (!isOwner) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.DELETE_ACCOUNT_URL)))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Web Account Deletion Page", color = colors.textSecondary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppInfoDialog = false }) { Text("Close") }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val isDark by AppPreferences.isDarkMode.collectAsState()
        val notifOn by AppPreferences.notificationsEnabled.collectAsState()

        // 1. Appearance Card
        UssadhkCard {
            Column(Modifier.padding(vertical = 12.dp)) {
                SettingsSectionHeader(icon = Icons.Default.Brush, title = "Appearance")
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("light_mode_row")
                        .clickable { AppPreferences.setDarkMode(context, false) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LightMode,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Light Mode",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    RadioButton(
                        selected = !isDark,
                        onClick = { AppPreferences.setDarkMode(context, false) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = colors.brandAccentGreen,
                            unselectedColor = colors.textSecondary
                        )
                    )
                }
                HorizontalDivider(color = colors.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dark_mode_row")
                        .clickable { AppPreferences.setDarkMode(context, true) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DarkMode,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Dark Mode",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    RadioButton(
                        selected = isDark,
                        onClick = { AppPreferences.setDarkMode(context, true) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = colors.brandAccentGreen,
                            unselectedColor = colors.textSecondary
                        )
                    )
                }
            }
        }

        // 2. Privacy Card
        UssadhkCard {
            Column(Modifier.padding(vertical = 12.dp)) {
                SettingsSectionHeader(icon = Icons.Default.VerifiedUser, title = "Privacy")
                Spacer(Modifier.height(6.dp))

                SettingsChevronRow(
                    icon = Icons.Default.Group,
                    title = if (myBlocked.isEmpty()) "Blocked Users" else "Blocked Users (${myBlocked.size})",
                    onClick = { showBlockedDialog = true }
                )
                HorizontalDivider(color = colors.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Sensors,
                        contentDescription = null,
                        tint = colors.brandAccentGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Online Status",
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Show when you're online",
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = !hideOnline,
                        onCheckedChange = { onToggleHideOnline(!it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.brandAccentGreen
                        )
                    )
                }
                HorizontalDivider(color = colors.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))

                SettingsChevronRow(
                    icon = Icons.Default.Shield,
                    title = "Privacy & Consent",
                    onClick = { showConsentDialog = true }
                )
                HorizontalDivider(color = colors.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))

                SettingsChevronRow(
                    icon = Icons.Default.Description,
                    title = "Privacy Policy",
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.PRIVACY_POLICY_URL)))
                        }
                    }
                )
                HorizontalDivider(color = colors.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))

                SettingsChevronRow(
                    icon = Icons.Default.Gavel,
                    title = "Terms and Conditions",
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.TERMS_URL)))
                        }
                    }
                )
            }
        }

        // 3. Notifications Card
        UssadhkCard {
            Column(Modifier.padding(vertical = 12.dp)) {
                SettingsSectionHeader(icon = Icons.Default.Notifications, title = "Notifications")
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notifications",
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Receive message notifications",
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = notifOn,
                        onCheckedChange = { AppPreferences.setNotificationsEnabled(context, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.brandAccentGreen
                        )
                    )
                }
            }
        }

        // 4. App Information Card
        UssadhkCard {
            Column(Modifier.padding(vertical = 12.dp)) {
                SettingsSectionHeader(icon = Icons.Default.Info, title = "App Information")
                Spacer(Modifier.height(6.dp))
                SettingsChevronRow(
                    icon = Icons.Default.Description,
                    title = "App Info",
                    onClick = { showAppInfoDialog = true }
                )
                HorizontalDivider(color = colors.dividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "App version",
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // 5. Account Deletion Card (non-owner)
        if (!isOwner) {
            UssadhkCard(onClick = { showDeleteConfirmDialog = true }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = "Delete Account",
                        tint = UssadhkOwnerRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Delete Account",
                            color = UssadhkOwnerRed,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Permanently remove account and Unique ID",
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(icon: ImageVector, title: String) {
    val colors = UssadhkThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.brandAccentGreen,
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SettingsChevronRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = colors.textPrimary,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SocialMediaScreen() {
    val colors = UssadhkThemeTokens.colors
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
            color = colors.textSecondary,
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
    val colors = UssadhkThemeTokens.colors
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
                color = colors.textPrimary,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = if (isAvailable) colors.brandAccentGreen else colors.textSecondary,
                style = MaterialTheme.typography.labelMedium
            )
        }
        if (isAvailable) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        } else {
            RolePill(label = "Coming Soon")
        }
    }
}

@Composable
fun NotificationsScreen(notifications: List<NotificationItem>) {
    val colors = UssadhkThemeTokens.colors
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
                    Text("Enable Android Notification Permission", color = colors.brandAccentGreen)
                }
            }
        }
        if (notifications.isEmpty()) {
            item {
                UssadhkCard {
                    Text("No notifications yet.", color = colors.textSecondary, modifier = Modifier.padding(20.dp))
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
                        tint = colors.brandAccentGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(item.body, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(formatTimestamp(item.createdAtMillis), color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun SavedMessagesScreen(
    items: List<SavedMessageItem>,
    onRemove: (String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (items.isEmpty()) {
            item {
                UssadhkCard {
                    Text(
                        "No saved messages yet. Long-press any chat message to save it locally (encrypted on this phone only).",
                        color = colors.textSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
        items(items, key = { it.id }) { item ->
            UssadhkCard {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.senderName,
                            color = colors.brandAccentGreen,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            item.messageText,
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            formatTimestamp(item.createdAtMillis),
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    TextButton(onClick = { onRemove(item.id) }) {
                        Text("Remove", color = UssadhkOwnerRed)
                    }
                }
            }
        }
    }
}
