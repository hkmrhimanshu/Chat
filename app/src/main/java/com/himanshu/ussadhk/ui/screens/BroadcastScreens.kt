package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.domain.model.BroadcastMessage
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.domain.policy.SecurityPolicies
import com.himanshu.ussadhk.ui.components.AdminSenderHeader
import com.himanshu.ussadhk.ui.components.FilterChipPill
import com.himanshu.ussadhk.ui.components.GradientButton
import com.himanshu.ussadhk.ui.components.OwnerSenderHeader
import com.himanshu.ussadhk.ui.components.RolePill
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens
import java.util.Calendar

private enum class TimeFilter(val label: String) {
    TODAY("Today"),
    WEEK("Week"),
    YEAR("Year"),
    ALL_TIME("All Time")
}

private fun matchesTimeFilter(timestampMillis: Long, filter: TimeFilter): Boolean {
    if (filter == TimeFilter.ALL_TIME) return true
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val startMillis = when (filter) {
        TimeFilter.TODAY -> cal.timeInMillis
        TimeFilter.WEEK -> {
            cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
            cal.timeInMillis
        }
        TimeFilter.YEAR -> {
            cal.set(Calendar.DAY_OF_YEAR, 1)
            cal.timeInMillis
        }
        TimeFilter.ALL_TIME -> 0L
    }
    return timestampMillis >= startMillis
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BroadcastFeedScreen(
    currentUser: UserAccount,
    broadcasts: List<BroadcastMessage>,
    departments: List<Department>,
    hasMore: Boolean,
    onLoadMore: () -> Unit,
    onSenderClick: (BroadcastMessage) -> Unit,
    onEditBroadcast: (String, String) -> Unit,
    onDeleteBroadcast: (String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var roleFilter by remember { mutableStateOf("ALL") }
    var timeFilter by remember { mutableStateOf(TimeFilter.TODAY) }
    var editingBroadcast by remember { mutableStateOf<BroadcastMessage?>(null) }
    var editedText by remember { mutableStateOf("") }
    val locationNameMap = remember(departments) { departments.associate { it.id to it.name } }

    if (editingBroadcast != null) {
        AlertDialog(
            onDismissRequest = { editingBroadcast = null },
            title = { Text("Edit Broadcast") },
            text = {
                OutlinedTextField(
                    value = editedText,
                    onValueChange = { editedText = it },
                    minLines = 3,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val target = editingBroadcast!!
                    editingBroadcast = null
                    onEditBroadcast(target.id, editedText)
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingBroadcast = null }) { Text("Cancel") }
            }
        )
    }

    val filtered = remember(broadcasts, roleFilter, timeFilter) {
        broadcasts.filter { item ->
            val roleOk = when (roleFilter) {
                "OWNER" -> item.senderRole == UserRole.OWNER
                "ADMIN" -> item.senderRole == UserRole.ADMIN
                else -> true
            }
            roleOk && matchesTimeFilter(item.createdAtMillis, timeFilter)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChipPill("All", roleFilter == "ALL") { roleFilter = "ALL" }
                    FilterChipPill("Owner", roleFilter == "OWNER") { roleFilter = "OWNER" }
                    FilterChipPill("Admin", roleFilter == "ADMIN") { roleFilter = "ADMIN" }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimeFilter.entries.forEach { tf ->
                        FilterChipPill(tf.label, timeFilter == tf) { timeFilter = tf }
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                UssadhkCard {
                    Text(
                        text = "No broadcasts for ${timeFilter.label.lowercase()}.",
                        color = colors.textSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { item ->
            BroadcastCardItem(
                currentUser = currentUser,
                item = item,
                locationNameMap = locationNameMap,
                onSenderClick = { onSenderClick(item) },
                onStartEdit = {
                    editingBroadcast = item
                    editedText = item.messageText
                },
                onDelete = { onDeleteBroadcast(item.id) }
            )
        }
        if (hasMore && timeFilter == TimeFilter.ALL_TIME) {
            item {
                OutlinedButton(
                    onClick = onLoadMore,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Load Older Broadcasts", color = colors.brandAccentGreen)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SenderBroadcastHistoryScreen(
    currentUser: UserAccount,
    senderSample: BroadcastMessage,
    broadcasts: List<BroadcastMessage>,
    departments: List<Department>,
    onEditBroadcast: (String, String) -> Unit,
    onDeleteBroadcast: (String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var timeFilter by remember { mutableStateOf(TimeFilter.TODAY) }
    var editingBroadcast by remember { mutableStateOf<BroadcastMessage?>(null) }
    var editedText by remember { mutableStateOf("") }
    val locationNameMap = remember(departments) { departments.associate { it.id to it.name } }
    val allBySender = remember(broadcasts, senderSample.senderUid) {
        broadcasts.filter { it.senderUid == senderSample.senderUid }
    }
    val filteredByTime = remember(allBySender, timeFilter) {
        allBySender.filter { matchesTimeFilter(it.createdAtMillis, timeFilter) }
    }

    if (editingBroadcast != null) {
        AlertDialog(
            onDismissRequest = { editingBroadcast = null },
            title = { Text("Edit Broadcast") },
            text = {
                OutlinedTextField(
                    value = editedText,
                    onValueChange = { editedText = it },
                    minLines = 3,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val target = editingBroadcast!!
                    editingBroadcast = null
                    onEditBroadcast(target.id, editedText)
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingBroadcast = null }) { Text("Cancel") }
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
                    if (senderSample.senderRole == UserRole.OWNER) {
                        Text("Message by Owner", color = UssadhkOwnerRed, fontWeight = FontWeight.Bold)
                    } else {
                        AdminSenderHeader(
                            displayName = senderSample.senderDisplayName,
                            permanentId = senderSample.senderPermanentId,
                            verified = senderSample.senderVerified,
                            timestampMillis = senderSample.createdAtMillis
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${filteredByTime.size} message(s) in ${timeFilter.label} • ${allBySender.size} total",
                        color = colors.brandAccentGreen,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimeFilter.entries.forEach { tf ->
                            val count = allBySender.count { matchesTimeFilter(it.createdAtMillis, tf) }
                            FilterChipPill("${tf.label} ($count)", timeFilter == tf) { timeFilter = tf }
                        }
                    }
                }
            }
        }
        if (filteredByTime.isEmpty()) {
            item {
                UssadhkCard {
                    Text(
                        text = "No messages from this sender in ${timeFilter.label.lowercase()}.",
                        color = colors.textSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
        items(filteredByTime, key = { it.id }) { item ->
            BroadcastCardItem(
                currentUser = currentUser,
                item = item,
                locationNameMap = locationNameMap,
                onSenderClick = null,
                onStartEdit = {
                    editingBroadcast = item
                    editedText = item.messageText
                },
                onDelete = { onDeleteBroadcast(item.id) }
            )
        }
    }
}

@Composable
private fun BroadcastCardItem(
    currentUser: UserAccount,
    item: BroadcastMessage,
    locationNameMap: Map<String, String>,
    onSenderClick: (() -> Unit)?,
    onStartEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    val scopeLabel = if (item.targetScope == "ALL") {
        "All Locations"
    } else {
        item.targetDepartmentIds.joinToString(", ") { locationNameMap[it] ?: it }
    }

    UssadhkCard {
        Column(Modifier.padding(16.dp)) {
            if (item.senderRole == UserRole.OWNER) {
                OwnerSenderHeader(item.createdAtMillis, onSenderClick = onSenderClick)
            } else {
                AdminSenderHeader(
                    displayName = item.senderDisplayName,
                    permanentId = item.senderPermanentId,
                    verified = item.senderVerified,
                    timestampMillis = item.createdAtMillis,
                    onSenderClick = onSenderClick
                )
            }
            if (scopeLabel.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                RolePill(
                    label = scopeLabel,
                    isOwner = item.senderRole == UserRole.OWNER,
                    isAdmin = item.senderRole == UserRole.ADMIN
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.messageText,
                color = colors.textPrimary,
                style = MaterialTheme.typography.bodyLarge
            )
            if (item.updatedAtMillis != null) {
                Spacer(Modifier.height(6.dp))
                Text("Edited", color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
            }
            if (SecurityPolicies.canModifyBroadcast(currentUser, item)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onStartEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = colors.brandAccentGreen)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = UssadhkOwnerRed)
                    }
                }
            }
        }
    }
}

@Composable
fun CreateBroadcastScreen(
    currentUser: UserAccount,
    departments: List<Department>,
    isBusy: Boolean,
    onSendBroadcast: (text: String, targetScope: String, targetDepartmentIds: List<String>) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var message by remember { mutableStateOf("") }
    val isOwner = SecurityPolicies.isTrustedOwner(currentUser)
    val isVerifiedAdmin = SecurityPolicies.isVerifiedAdmin(currentUser)

    var scopeMode by remember { mutableStateOf(if (isOwner) "ALL_DEPTS" else "MY_DEPT") }
    val selectedLocationIds = remember(currentUser.departmentId) {
        mutableStateListOf<String>().apply {
            if (currentUser.departmentId.isNotBlank()) add(currentUser.departmentId)
        }
    }
    val myLocationName = departments.firstOrNull { it.id == currentUser.departmentId }?.name ?: currentUser.departmentId

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "Supports English, Hindi, Hinglish, emojis, and Unicode.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
        Spacer(Modifier.height(12.dp))

        if (isOwner) {
            UssadhkCard {
                Column(Modifier.padding(14.dp)) {
                    Text("Target Audience", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Owner broadcasts are delivered to All Locations as \"Message by Owner\".",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        } else if (isVerifiedAdmin) {
            UssadhkCard {
                Column(Modifier.padding(14.dp)) {
                    Text("Select Target Locations", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChipPill("My Location", scopeMode == "MY_DEPT") { scopeMode = "MY_DEPT" }
                        FilterChipPill("Select", scopeMode == "MULTI_DEPT") { scopeMode = "MULTI_DEPT" }
                        FilterChipPill("All Locations", scopeMode == "ALL_DEPTS") { scopeMode = "ALL_DEPTS" }
                    }
                    if (scopeMode == "MULTI_DEPT") {
                        Spacer(Modifier.height(10.dp))
                        departments.forEach { loc ->
                            val checked = loc.id in selectedLocationIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked) selectedLocationIds.remove(loc.id) else selectedLocationIds.add(loc.id)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked && loc.id !in selectedLocationIds) selectedLocationIds.add(loc.id)
                                        else if (!isChecked) selectedLocationIds.remove(loc.id)
                                    }
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(loc.name, color = colors.textPrimary)
                            }
                        }
                    } else if (scopeMode == "MY_DEPT") {
                        Spacer(Modifier.height(6.dp))
                        Text("Sending to: $myLocationName", color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                    } else {
                        Spacer(Modifier.height(6.dp))
                        Text("Sending to: All Locations (Text Broadcast)", color = colors.brandAccentGreen, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        } else {
            UssadhkCard {
                Column(Modifier.padding(14.dp)) {
                    Text("Target Location: $myLocationName", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Your broadcasts are sent to your assigned location.",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = message,
            onValueChange = { if (it.length <= 4000) message = it },
            label = { Text("Type your message here... (${message.length}/4000)") },
            minLines = 6,
            maxLines = 12,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        val canSend = !isBusy && message.trim().isNotEmpty() &&
            !(isVerifiedAdmin && scopeMode == "MULTI_DEPT" && selectedLocationIds.isEmpty())

        GradientButton(
            text = "Send Broadcast",
            enabled = canSend,
            onClick = {
                val (targetScope, deptIds) = when {
                    isOwner || (isVerifiedAdmin && scopeMode == "ALL_DEPTS") -> "ALL" to emptyList()
                    isVerifiedAdmin && scopeMode == "MULTI_DEPT" -> "DEPARTMENT" to selectedLocationIds.distinct()
                    else -> "DEPARTMENT" to listOf(currentUser.departmentId)
                }
                onSendBroadcast(message, targetScope, deptIds)
            }
        )
    }
}
