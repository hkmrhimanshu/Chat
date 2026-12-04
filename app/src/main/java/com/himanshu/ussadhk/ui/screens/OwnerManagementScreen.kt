package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.domain.model.AdminDirectMessage
import com.himanshu.ussadhk.domain.model.AdminInvitation
import com.himanshu.ussadhk.domain.model.AppealRecord
import com.himanshu.ussadhk.domain.model.AppealStatus
import com.himanshu.ussadhk.domain.model.AuditLogEntry
import com.himanshu.ussadhk.domain.model.BanDurationPreset
import com.himanshu.ussadhk.domain.model.BanRecord
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.domain.model.InvitationStatus
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.domain.policy.SecurityPolicies
import com.himanshu.ussadhk.ui.components.FilterChipPill
import com.himanshu.ussadhk.ui.components.GradientButton
import com.himanshu.ussadhk.ui.components.RoleAvatarBadge
import com.himanshu.ussadhk.ui.components.RolePill
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.components.formatTimestamp
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkSuccess
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerUsersScreen(
    owner: UserAccount,
    users: List<UserAccount>,
    bans: List<BanRecord>,
    departments: List<Department>,
    onSearchById: (String, (UserAccount?) -> Unit) -> Unit,
    onSetRole: (String, UserRole) -> Unit,
    onSetVerified: (String, Boolean) -> Unit,
    onChangeDepartment: (String, String) -> Unit,
    onEditUniqueId: (String, String) -> Unit,
    onBanUser: (String, Boolean, Long, String) -> Unit,
    onUnbanUser: (String) -> Unit,
    onDeleteUser: (String) -> Unit = {}
) {
    val colors = UssadhkThemeTokens.colors
    var searchQuery by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<UserAccount?>(null) }
    var roleFilter by remember { mutableStateOf("ALL") }

    var banTarget by remember { mutableStateOf<UserAccount?>(null) }
    var deleteUserTarget by remember { mutableStateOf<UserAccount?>(null) }
    var banReason by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf(BanDurationPreset.TWENTY_FOUR_HOURS) }
    var customMinutes by remember { mutableStateOf("60") }

    var locTarget by remember { mutableStateOf<UserAccount?>(null) }
    var selectedLocId by remember { mutableStateOf("") }

    var editIdTarget by remember { mutableStateOf<UserAccount?>(null) }
    var editIdValue by remember { mutableStateOf("") }

    val bannedUids = remember(bans) {
        val now = System.currentTimeMillis()
        bans.filter { it.isCurrentlyEffective(now) }.map { it.uid }.toSet()
    }

    if (editIdTarget != null) {
        AlertDialog(
            onDismissRequest = { editIdTarget = null },
            title = { Text("Edit Unique ID") },
            text = {
                Column {
                    Text(
                        "Set custom Unique ID (3–24 chars: A-Z, 0-9, -, _)",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editIdValue,
                        onValueChange = { editIdValue = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' || c == '_' } },
                        label = { Text("Unique ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = SecurityPolicies.isValidPermanentId(editIdValue.trim()),
                    onClick = {
                        val target = editIdTarget!!
                        editIdTarget = null
                        onEditUniqueId(target.uid, editIdValue.trim())
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editIdTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (locTarget != null) {
        AlertDialog(
            onDismissRequest = { locTarget = null },
            title = { Text("Change Location (${locTarget!!.permanentId})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    departments.forEach { loc ->
                        FilterChipPill(
                            label = loc.name,
                            selected = selectedLocId == loc.id,
                            onClick = { selectedLocId = loc.id }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = selectedLocId.isNotBlank(),
                    onClick = {
                        val target = locTarget!!
                        locTarget = null
                        onChangeDepartment(target.uid, selectedLocId)
                    }
                ) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { locTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (deleteUserTarget != null) {
        val target = deleteUserTarget!!
        AlertDialog(
            onDismissRequest = { deleteUserTarget = null },
            title = { Text("Delete Account Permanently?") },
            text = {
                Text(
                    "This will permanently delete ${target.displayName} (${target.permanentId}) from the server to free storage. They can log in again with the same Gmail as a new Normal User.",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                    onClick = {
                        deleteUserTarget = null
                        onDeleteUser(target.uid)
                    }
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { deleteUserTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (banTarget != null) {
        AlertDialog(
            onDismissRequest = { banTarget = null },
            title = { Text("Ban ${banTarget!!.permanentId}") },
            text = {
                Column {
                    BanDurationPreset.entries.forEach { preset ->
                        TextButton(onClick = { selectedPreset = preset }) {
                            val prefix = if (selectedPreset == preset) "● " else "○ "
                            Text(prefix + preset.label, color = colors.textPrimary)
                        }
                    }
                    if (selectedPreset == BanDurationPreset.CUSTOM) {
                        OutlinedTextField(
                            value = customMinutes,
                            onValueChange = { customMinutes = it.filter { c -> c.isDigit() } },
                            label = { Text("Custom minutes") },
                            singleLine = true
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = banReason,
                        onValueChange = { banReason = it },
                        label = { Text("Optional ban reason") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                    onClick = {
                        val target = banTarget!!
                        val mins = if (selectedPreset == BanDurationPreset.CUSTOM) {
                            customMinutes.toLongOrNull() ?: 60L
                        } else selectedPreset.minutes
                        banTarget = null
                        onBanUser(target.uid, selectedPreset.permanent, mins, banReason)
                    }
                ) { Text("Confirm Ban", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { banTarget = null }) { Text("Cancel") }
            }
        )
    }

    val baseList = searchResult?.let { listOf(it) } ?: users
    val displayed = remember(baseList, roleFilter) {
        when (roleFilter) {
            "VERIFIED" -> baseList.filter { it.verified && it.role != UserRole.OWNER }
            else -> baseList
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it.uppercase()
                        if (searchQuery.isBlank()) searchResult = null
                    },
                    label = { Text("Search by Unique ID") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    if (searchQuery.isBlank()) searchResult = null
                    else onSearchById(searchQuery) { searchResult = it }
                }) { Text("Find") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChipPill("All (${users.size})", roleFilter == "ALL") { roleFilter = "ALL" }
                FilterChipPill("Verified (${users.count { it.verified && it.role != UserRole.OWNER }})", roleFilter == "VERIFIED") { roleFilter = "VERIFIED" }
            }
        }
        items(displayed, key = { it.uid }) { user ->
            val isOwnerUser = user.role == UserRole.OWNER
            val isVerifiedUser = user.verified && !isOwnerUser

            UssadhkCard {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoleAvatarBadge(role = if (isOwnerUser) UserRole.OWNER else UserRole.NORMAL_USER, sizeDp = 40, colorKey = user.uid)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = user.displayName,
                                        color = if (isVerifiedUser) UssadhkBlue else colors.textPrimary,
                                        fontWeight = if (isVerifiedUser) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                    if (isVerifiedUser) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Verified",
                                            tint = UssadhkBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = user.permanentId,
                                    color = colors.textSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        if (isOwnerUser) {
                            RolePill(label = "Owner", isOwner = true, isAdmin = false)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = {
                            editIdTarget = user
                            editIdValue = user.permanentId
                        }) {
                            Text("Edit ID", color = colors.brandAccentGreen)
                        }
                        if (!isOwnerUser) {
                            OutlinedButton(onClick = { onSetVerified(user.uid, !user.verified) }) {
                                Text(if (user.verified) "Revoke Badge" else "Verify", color = UssadhkBlue)
                            }
                            if (SecurityPolicies.canBanTarget(owner, user)) {
                                if (user.uid in bannedUids) {
                                    OutlinedButton(onClick = { onUnbanUser(user.uid) }) {
                                        Text("Unban", color = UssadhkSuccess)
                                    }
                                } else {
                                    OutlinedButton(onClick = { banTarget = user }) {
                                        Text("Ban", color = UssadhkOwnerRed)
                                    }
                                }
                                OutlinedButton(onClick = { deleteUserTarget = user }) {
                                    Text("Delete Account", color = UssadhkOwnerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerDepartmentsScreen(
    departments: List<Department>,
    onCreateDepartment: (String) -> Unit,
    onRenameDepartment: (String, String) -> Unit,
    onDeleteDepartment: (String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var newLocName by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<Department?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<Department?>(null) }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete Location") },
            text = {
                Text(
                    "Delete \"${deleteTarget!!.name}\"? Any users in this location will be moved to the default location.",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                    onClick = {
                        val target = deleteTarget!!
                        deleteTarget = null
                        onDeleteDepartment(target.id)
                    }
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (renameTarget != null) {
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Location") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Location Name (2–40 chars)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = renameText.trim().length in 2..40,
                    onClick = {
                        val target = renameTarget!!
                        renameTarget = null
                        onRenameDepartment(target.id, renameText.trim())
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            UssadhkCard {
                Column(Modifier.padding(14.dp)) {
                    Text("Create New Location", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newLocName,
                        onValueChange = { newLocName = it },
                        label = { Text("e.g., Naugarh, Deo, Patna...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    GradientButton(
                        text = "Add Location",
                        enabled = newLocName.trim().length in 2..40,
                        onClick = {
                            onCreateDepartment(newLocName.trim())
                            newLocName = ""
                        }
                    )
                }
            }
        }
        items(departments, key = { it.id }) { loc ->
            UssadhkCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(loc.name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                        Text("ID: ${loc.id}", color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = {
                                renameTarget = loc
                                renameText = loc.name
                            }
                        ) {
                            Text("Rename", color = colors.brandAccentGreen, maxLines = 1, softWrap = false)
                        }
                        if (departments.size > 1) {
                            OutlinedButton(
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                onClick = { deleteTarget = loc }
                            ) {
                                Text("Delete", color = UssadhkOwnerRed, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerAdminMessagesScreen(
    messages: List<AdminDirectMessage>,
    departments: List<Department>,
    onDeleteMessage: (String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    val locationNameMap = remember(departments) { departments.associate { it.id to it.name } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (messages.isEmpty()) {
            item {
                UssadhkCard {
                    Text(
                        "No messages from Verified Admins yet.",
                        color = colors.textSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
        items(messages, key = { it.id }) { msg ->
            val locName = locationNameMap[msg.departmentId] ?: msg.departmentId
            UssadhkCard {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = msg.senderName.ifBlank { msg.senderPermanentId },
                                color = UssadhkBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified Admin",
                                tint = UssadhkBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RolePill(label = locName, isAdmin = true)
                            IconButton(onClick = { onDeleteMessage(msg.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = UssadhkOwnerRed)
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${msg.senderPermanentId} • ${formatTimestamp(msg.createdAtMillis)}",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(msg.messageText, color = colors.textPrimary, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun OwnerInvitationsScreen(
    invitations: List<AdminInvitation>,
    onCreateInvitation: () -> Unit,
    onRevokeInvitation: (String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GradientButton(
                text = "Generate Single-Use Admin Code",
                onClick = onCreateInvitation
            )
        }
        items(invitations, key = { it.code }) { inv ->
            UssadhkCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(inv.code, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                        Text("Status: ${inv.status.name}", color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                        if (!inv.usedByPermanentId.isNullOrBlank()) {
                            Text("Used by: ${inv.usedByPermanentId}", color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (inv.status == InvitationStatus.ACTIVE) {
                        TextButton(onClick = { onRevokeInvitation(inv.code) }) {
                            Text("Revoke", color = UssadhkOwnerRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerBansAndAppealsScreen(
    bans: List<BanRecord>,
    appeals: List<AppealRecord>,
    onUnbanUser: (String) -> Unit,
    onDeleteInactiveBan: (String) -> Unit,
    onReviewAppeal: (String, Boolean, String) -> Unit,
    onDeleteAppeal: (String) -> Unit,
    onClearReviewedAppeals: () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var appealFilter by remember { mutableStateOf("PENDING") }
    val filteredAppeals = remember(appeals, appealFilter) {
        when (appealFilter) {
            "ACCEPTED" -> appeals.filter { it.status == AppealStatus.ACCEPTED }
            "REJECTED" -> appeals.filter { it.status == AppealStatus.REJECTED }
            else -> appeals.filter { it.status == AppealStatus.PENDING }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Appeals (${appeals.size})", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                if (appeals.any { it.status != AppealStatus.PENDING }) {
                    TextButton(onClick = onClearReviewedAppeals) {
                        Text("Clear Reviewed", color = UssadhkOwnerRed)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChipPill("Pending (${appeals.count { it.status == AppealStatus.PENDING }})", appealFilter == "PENDING") {
                    appealFilter = "PENDING"
                }
                FilterChipPill("Accepted (${appeals.count { it.status == AppealStatus.ACCEPTED }})", appealFilter == "ACCEPTED") {
                    appealFilter = "ACCEPTED"
                }
                FilterChipPill("Rejected (${appeals.count { it.status == AppealStatus.REJECTED }})", appealFilter == "REJECTED") {
                    appealFilter = "REJECTED"
                }
            }
        }
        items(filteredAppeals, key = { it.id }) { appeal ->
            UssadhkCard {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoleAvatarBadge(role = UserRole.NORMAL_USER, sizeDp = 36)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(appeal.displayName, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text(appeal.permanentId, color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RolePill(label = appeal.status.name, isAdmin = appeal.status == AppealStatus.PENDING)
                            if (appeal.status != AppealStatus.PENDING) {
                                IconButton(onClick = { onDeleteAppeal(appeal.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Appeal", tint = UssadhkOwnerRed)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Reason: ${appeal.message}", color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                    if (appeal.status == AppealStatus.PENDING) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                colors = ButtonDefaults.buttonColors(containerColor = UssadhkSuccess),
                                onClick = { onReviewAppeal(appeal.id, true, "Accepted by Owner") },
                                modifier = Modifier.weight(1f)
                            ) { Text("✓ Accept", color = Color.White) }
                            Button(
                                colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                                onClick = { onReviewAppeal(appeal.id, false, "Rejected by Owner") },
                                modifier = Modifier.weight(1f)
                            ) { Text("✕ Reject", color = Color.White) }
                        }
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            Text("Ban Records (${bans.size})", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        }
        items(bans, key = { it.uid }) { ban ->
            UssadhkCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${ban.permanentId} • ${if (ban.active) "ACTIVE" else "INACTIVE"}", color = colors.textPrimary)
                        if (ban.reason.isNotBlank()) Text(ban.reason, color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                    if (ban.active) {
                        TextButton(onClick = { onUnbanUser(ban.uid) }) {
                            Text("Unban", color = UssadhkSuccess)
                        }
                    } else {
                        IconButton(onClick = { onDeleteInactiveBan(ban.uid) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Ban Record", tint = UssadhkOwnerRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerAuditLogsScreen(
    auditLogs: List<AuditLogEntry>,
    onDeleteLogs: (ids: List<String>, deleteAll: Boolean, onDone: () -> Unit) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    val selectedIds = remember { mutableStateListOf<String>() }
    val allSelected = auditLogs.isNotEmpty() && selectedIds.size == auditLogs.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (auditLogs.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        if (allSelected) {
                            selectedIds.clear()
                        } else {
                            selectedIds.clear()
                            selectedIds.addAll(auditLogs.map { it.id })
                        }
                    }) {
                        Text(if (allSelected) "Unselect All" else "Select All (${auditLogs.size})", color = colors.brandAccentGreen)
                    }
                    if (selectedIds.isNotEmpty()) {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                            onClick = {
                                val idsToDelete = selectedIds.toList()
                                onDeleteLogs(idsToDelete, allSelected) {
                                    selectedIds.clear()
                                }
                            }
                        ) {
                            Text("Delete (${selectedIds.size})", color = Color.White)
                        }
                    }
                }
            }
        }
        if (auditLogs.isEmpty()) {
            item {
                UssadhkCard {
                    Text("No audit logs yet.", color = colors.textSecondary, modifier = Modifier.padding(20.dp))
                }
            }
        }
        items(auditLogs, key = { it.id }) { log ->
            val checked = log.id in selectedIds
            UssadhkCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { isChecked ->
                            if (isChecked && log.id !in selectedIds) selectedIds.add(log.id)
                            else if (!isChecked) selectedIds.remove(log.id)
                        }
                    )
                    Spacer(Modifier.width(6.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${log.action} • ${log.actorRole}", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                        Text(formatTimestamp(log.createdAtMillis), color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                        if (log.details.isNotEmpty()) {
                            Text(log.details.toString(), color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
