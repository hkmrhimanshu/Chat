package com.himanshu.ussadhk.ui.screens

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forward
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.himanshu.ussadhk.core.NearbyPeerInfo
import com.himanshu.ussadhk.core.OfflineNearbyManager
import com.himanshu.ussadhk.domain.model.DirectChat
import com.himanshu.ussadhk.domain.model.DirectMessage
import com.himanshu.ussadhk.domain.model.DmRecipient
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.ui.components.DoodleWallpaperBackground
import com.himanshu.ussadhk.ui.components.RoleAvatarBadge
import com.himanshu.ussadhk.ui.components.RolePill
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.theme.UssadhkBlack
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkBrandGreen
import com.himanshu.ussadhk.ui.theme.UssadhkBrightGreen
import com.himanshu.ussadhk.ui.theme.UssadhkOnlineGreen
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkPurple
import com.himanshu.ussadhk.ui.theme.UssadhkSuccess
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens
import com.himanshu.ussadhk.ui.theme.UssadhkWhite
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class StagedMediaItem(
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long
)

data class DecodedMediaPayload(
    val kind: String, // "IMAGE", "VIDEO", "FILE"
    val maxViews: Int, // 0 = Unlimited, 1 = 1-View, 2 = 2-View
    val viewSeconds: Int,
    val fileName: String,
    val mimeType: String,
    val rawBase64: String
)

private fun encodeMediaPayload(
    kind: String,
    maxViews: Int,
    viewSeconds: Int,
    fileName: String,
    mimeType: String,
    rawBase64: String
): String {
    val safeName = fileName.replace("|", "_")
    return "USSADHK_MEDIA|$kind|$maxViews|$viewSeconds|$safeName|$mimeType|$rawBase64"
}

private fun decodeMediaPayload(imageData: String, messageType: String): DecodedMediaPayload? {
    if (imageData.isBlank() || imageData.startsWith("MEDIA_REF|") || imageData.startsWith("🔒")) return null
    if (imageData.startsWith("USSADHK_MEDIA|")) {
        val parts = imageData.split("|", limit = 7)
        if (parts.size == 7) {
            return DecodedMediaPayload(
                kind = parts[1],
                maxViews = parts[2].toIntOrNull() ?: 0,
                viewSeconds = parts[3].toIntOrNull() ?: 5,
                fileName = parts[4],
                mimeType = parts[5],
                rawBase64 = parts[6]
            )
        }
    }
    if (messageType == "IMAGE") {
        return DecodedMediaPayload(
            kind = "IMAGE",
            maxViews = 1,
            viewSeconds = 5,
            fileName = "Photo.jpg",
            mimeType = "image/jpeg",
            rawBase64 = imageData
        )
    }
    return null
}

@Composable
fun OfflineModeControlBar(
    isOfflineRunning: Boolean,
    connectedCount: Int,
    onStartOffline: () -> Unit,
    onStopOffline: () -> Unit,
    onStatusMessage: (String) -> Unit = {}
) {
    val colors = UssadhkThemeTokens.colors
    val context = LocalContext.current
    val ready = isOfflineRunning && OfflineNearbyManager.isHardwareReady(context)
    Surface(
        color = if (ready) colors.mintHighlightBg else colors.cardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (ready) colors.mintHighlightBorder else colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (ready) onStopOffline() else onStartOffline() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    Icons.Default.Bluetooth,
                    contentDescription = null,
                    tint = if (ready) UssadhkBrandGreen else UssadhkBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        if (ready) "Offline Mode Active ($connectedCount nearby)" else "Enable Offline Chat (No Internet)",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (ready) "Auto-connects within ~15-30m. Tap to pause." else "Tap to enable Bluetooth & Wi-Fi Direct",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            Text(
                if (ready) "ON" else "Enable",
                color = if (ready) UssadhkBrandGreen else UssadhkBlue,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun DirectChatListScreen(
    currentUser: UserAccount,
    chats: List<DirectChat>,
    unreadCounts: Map<String, Int> = emptyMap(),
    isOfflineRunning: Boolean = false,
    isScanningNearby: Boolean = false,
    isDiscoverableInScan: Boolean = false,
    nearbyPeers: List<NearbyPeerInfo> = emptyList(),
    connectedPeerUids: Set<String> = emptySet(),
    isBusy: Boolean,
    onStartOffline: () -> Unit = {},
    onStopOffline: () -> Unit = {},
    onToggleScanning: (Boolean) -> Unit = {},
    onToggleDiscoverable: (Boolean) -> Unit = {},
    onStatusMessage: (String) -> Unit = {},
    onSearchRecipient: (String, (DmRecipient) -> Unit) -> Unit,
    onOpenChat: (chatId: String, recipient: DmRecipient) -> Unit,
    onDeleteChat: (chatId: String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var searchId by remember { mutableStateOf("") }
    var foundRecipient by remember { mutableStateOf<DmRecipient?>(null) }
    var deleteConfirmChatId by remember { mutableStateOf<String?>(null) }
    val isOwner = currentUser.role == UserRole.OWNER

    if (deleteConfirmChatId != null) {
        AlertDialog(
            onDismissRequest = { deleteConfirmChatId = null },
            title = { Text("Delete Chat?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isOwner) "Owner delete: This chat will be deleted from BOTH your phone and the recipient's phone."
                    else "This chat will be deleted from your phone only.",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                    onClick = {
                        val cid = deleteConfirmChatId!!
                        deleteConfirmChatId = null
                        onDeleteChat(cid)
                    }
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmChatId = null }) { Text("Cancel") }
            }
        )
    }

    var chatFilter by remember { mutableStateOf("") }
    var showAddUserDialog by remember { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf("") }
    val filteredChats = remember(chats, chatFilter, currentUser.uid) {
        val q = chatFilter.trim()
        if (q.isEmpty()) chats else chats.filter { c ->
            val oUid = c.participants.firstOrNull { it != currentUser.uid } ?: ""
            val oName = c.participantNames[oUid] ?: ""
            val oPid = c.participantIds[oUid] ?: ""
            oName.contains(q, ignoreCase = true) ||
                oPid.contains(q, ignoreCase = true) ||
                c.lastMessagePreview.contains(q, ignoreCase = true)
        }
    }

    if (showAddUserDialog) {
        AlertDialog(
            onDismissRequest = { showAddUserDialog = false; searchId = ""; foundRecipient = null; dialogError = "" },
            title = { Text("Start New Conversation", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = searchId,
                            onValueChange = { searchId = it.uppercase(); dialogError = ""; if (searchId.isBlank()) foundRecipient = null },
                            placeholder = { Text("Enter Unique ID...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            enabled = searchId.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = UssadhkBrandGreen),
                            onClick = { dialogError = ""; onSearchRecipient(searchId) { rec -> foundRecipient = rec } }
                        ) { Text("Find", color = Color.White) }
                    }
                    if (dialogError.isNotBlank()) {
                        Text(dialogError, color = UssadhkOwnerRed, style = MaterialTheme.typography.bodySmall)
                    }
                    foundRecipient?.let { rec ->
                        Surface(
                            color = colors.searchPillBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val participants = listOf(currentUser.uid, rec.uid).sorted()
                                    showAddUserDialog = false; searchId = ""; foundRecipient = null
                                    onOpenChat("${participants[0]}_${participants[1]}", rec)
                                }
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                RoleAvatarBadge(role = rec.role, sizeDp = 40, colorKey = rec.uid)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(rec.displayName, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                    Text(rec.permanentId, color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                                }
                                Text("Chat →", color = UssadhkBrandGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showAddUserDialog = false }) { Text("Close") } }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 98.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Pill Search Bar matching Screenshot 1
            item {
                Surface(
                    color = colors.searchPillBg,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("search_conversations_input")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (chatFilter.isEmpty()) {
                                Text(
                                    text = "Search users or conversations",
                                    color = colors.textSecondary,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            BasicTextField(
                                value = chatFilter,
                                onValueChange = { chatFilter = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                                cursorBrush = SolidColor(colors.brandAccentGreen),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (chatFilter.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = colors.textSecondary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { chatFilter = "" }
                            )
                        }
                    }
                }
            }

            if (filteredChats.isEmpty()) {
                item {
                    UssadhkCard {
                        Text(
                            text = if (chatFilter.isNotBlank()) "No chats match '$chatFilter'."
                            else "No conversations yet. Tap the green + button to add a user by Unique ID.",
                            color = colors.textSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            items(filteredChats, key = { it.id }) { chat ->
                val otherUid = chat.participants.firstOrNull { it != currentUser.uid } ?: ""
                val otherName = chat.participantNames[otherUid] ?: "User"
                val otherPid = chat.participantIds[otherUid] ?: ""
                val otherRole = UserRole.fromString(chat.participantRoles[otherUid]) ?: UserRole.NORMAL_USER
                val otherVerified = chat.participantVerified[otherUid] ?: false
                val isOtherOwner = otherRole == UserRole.OWNER || (!chat.ownerUid.isNullOrBlank() && chat.ownerUid == otherUid)
                val isPeerConnected = otherUid in connectedPeerUids
                val cardRecipient = DmRecipient(
                    uid = otherUid,
                    displayName = if (isOtherOwner) "Owner" else otherName,
                    permanentId = if (isOtherOwner) "" else otherPid,
                    role = otherRole,
                    verified = otherVerified
                )

                ChatCardLongPressWrapper(
                    displayName = cardRecipient.displayName,
                    onOpenProfile = { onOpenChat(chat.id, cardRecipient) },
                    onSendMessage = { onOpenChat(chat.id, cardRecipient) },
                    onDeleteChat = { deleteConfirmChatId = chat.id }
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                        border = BorderStroke(1.dp, colors.cardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_item_${chat.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoleAvatarBadge(
                                role = otherRole,
                                sizeDp = 48,
                                colorKey = otherUid,
                                showOnlineDot = isPeerConnected
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (isOtherOwner) "Owner" else otherName,
                                        color = when {
                                            isOtherOwner -> UssadhkOwnerRed
                                            otherVerified && !isOtherOwner -> UssadhkBlue
                                            else -> colors.textPrimary
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (otherVerified && !isOtherOwner) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Verified",
                                            tint = UssadhkBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    if (isOtherOwner && !chat.ownerReplyAllowed) {
                                        Spacer(Modifier.width(6.dp))
                                        RolePill(label = "Locked", isOwner = true)
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                val rawPreview = chat.lastMessagePreview.trim()
                                val previewIcon = when {
                                    rawPreview.contains("Photo", ignoreCase = true) || rawPreview.startsWith("📷") -> Icons.Default.Image
                                    rawPreview.contains("Video", ignoreCase = true) || rawPreview.startsWith("🎥") -> Icons.Default.Videocam
                                    rawPreview.contains("File", ignoreCase = true) || rawPreview.contains("Document", ignoreCase = true) -> Icons.Default.Description
                                    else -> null
                                }
                                val displayPreview = rawPreview.ifBlank {
                                    if (!isOtherOwner && otherPid.isNotBlank()) "ID: $otherPid" else "Tap to start chatting"
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (previewIcon != null) {
                                        Icon(
                                            imageVector = previewIcon,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                    }
                                    Text(
                                        text = displayPreview,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (chat.lastUpdatedAtMillis > 0L) {
                                    Text(
                                        text = formatChatListTime(chat.lastUpdatedAtMillis),
                                        color = colors.textSecondary,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                                val unread = unreadCounts[chat.id] ?: 0
                                if (unread > 0) {
                                    Surface(
                                        color = UssadhkBrandGreen,
                                        shape = CircleShape,
                                        modifier = Modifier.defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (unread > 99) "99+" else unread.toString(),
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Circular Green '+' FAB above floating pill bottom bar
        FloatingActionButton(
            onClick = { showAddUserDialog = true },
            containerColor = UssadhkBrandGreen,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 92.dp)
                .size(56.dp)
                .testTag("add_chat_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Chat", modifier = Modifier.size(28.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DirectChatThreadScreen(
    currentUser: UserAccount,
    chatId: String,
    recipient: DmRecipient,
    chatMeta: DirectChat?,
    messages: List<DirectMessage>,
    pendingMessages: List<DirectMessage>,
    uploadProgressByTempId: Map<String, Int> = emptyMap(),
    locallyViewedPhotoIds: Set<String>,
    isLoadingMessages: Boolean = false,
    isOfflineRunning: Boolean = false,
    isPeerNearbyConnected: Boolean = false,
    isBusy: Boolean,
    onStartOffline: () -> Unit = {},
    onStopOffline: () -> Unit = {},
    onOpenUserProfile: () -> Unit,
    onSendMessage: (targetUid: String, text: String) -> Unit,
    onSendPhoto: (targetUid: String, base64Jpeg: String) -> Unit,
    onSendMediaBatch: (targetUid: String, items: List<StagedMediaItem>, maxViews: Int, viewSeconds: Int) -> Unit = { _, _, _, _ -> },
    onPhotoError: (String) -> Unit,
    onPhotoOpened: (msgId: String) -> Unit,
    onMarkPhotoViewed: (msgId: String) -> Unit,
    allChats: List<DirectChat> = emptyList(),
    onDeleteMessagesForMe: (Set<String>) -> Unit = {},
    onEditMessage: (msgId: String, newText: String) -> Unit = { _, _ -> },
    onForwardMessage: (targetUid: String, msg: DirectMessage) -> Unit = { _, _ -> },
    peerPresence: String = "OFFLINE",
    initialUnreadCount: Int = 0,
    onOpenSavedMessages: () -> Unit = {},
    onReactMessage: (msgId: String, emoji: String) -> Unit = { _, _ -> },
    onSaveMessage: (DirectMessage) -> Unit = {},
    onDeleteMessageWithinLimit: (DirectMessage) -> Unit = {},
    onToggleMute: (Boolean) -> Unit = {},
    onToggleBlock: (Boolean) -> Unit = {},
    onDeleteChat: () -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    val colors = UssadhkThemeTokens.colors
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var timedMediaViewer by remember { mutableStateOf<DecodedMediaPayload?>(null) }
    var timedMediaMsgId by remember { mutableStateOf<String?>(null) }
    var fullScreenMediaViewer by remember { mutableStateOf<DecodedMediaPayload?>(null) }
    val listState = rememberLazyListState()

    var stagedMedia by remember { mutableStateOf<List<StagedMediaItem>>(emptyList()) }
    var showMediaPreviewEditor by remember { mutableStateOf(false) }
    var selectedMaxViews by remember { mutableStateOf(0) } // 0 = Unlimited, 1 = 1-View, 2 = 2-View
    var selectedViewSeconds by remember { mutableStateOf(5) }
    var selectedAutoDeleteLabel by remember { mutableStateOf("Never") }
    var showTenMinBanner by remember(chatId) { mutableStateOf(true) }
    var attachMenuOpen by remember { mutableStateOf(false) }

    val isCurrentOwner = currentUser.role == UserRole.OWNER
    val isOtherOwner = recipient.role == UserRole.OWNER || (!chatMeta?.ownerUid.isNullOrBlank() && chatMeta?.ownerUid != currentUser.uid)
    val replyAllowed = if (isOtherOwner) (chatMeta?.ownerReplyAllowed ?: false) else true
    val iBlockedThem = chatMeta?.blockedBy?.get(currentUser.uid) == true
    val theyBlockedMe = chatMeta?.blockedBy?.get(recipient.uid) == true

    val multiMediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val added = uris.mapNotNull { uri ->
                val size = getUriSizeBytes(context, uri)
                if (size > 5L * 1024 * 1024 * 1024) {
                    onPhotoError("Selected file exceeds 5 GB limit.")
                    null
                } else {
                    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                    val name = queryDisplayName(context, uri) ?: "Media_${System.currentTimeMillis()}"
                    StagedMediaItem(uri, name, mime, size)
                }
            }
            stagedMedia = stagedMedia + added
            if (added.isNotEmpty()) showMediaPreviewEditor = true
        }
    }

    val galleryMediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val added = uris.mapNotNull { uri ->
                val size = getUriSizeBytes(context, uri)
                if (size > 5L * 1024 * 1024 * 1024) {
                    onPhotoError("Selected file exceeds 5 GB limit.")
                    null
                } else {
                    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                    val name = queryDisplayName(context, uri) ?: "Media_${System.currentTimeMillis()}"
                    StagedMediaItem(uri, name, mime, size)
                }
            }
            stagedMedia = stagedMedia + added
            if (added.isNotEmpty()) showMediaPreviewEditor = true
        }
    }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            val size = getUriSizeBytes(context, uri)
            stagedMedia = stagedMedia + StagedMediaItem(uri, "CAM_${System.currentTimeMillis()}.jpg", "image/jpeg", size)
            showMediaPreviewEditor = true
        }
    }

    fun launchCamera() {
        runCatching {
            val f = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
            val u = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
            pendingCameraUri = u
            cameraLauncher.launch(u)
        }.onFailure { onPhotoError("Camera unavailable: ${it.message}") }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera()
        else onPhotoError("Camera permission required to take photos.")
    }

    val combinedMessages = remember(messages, pendingMessages) {
        val filteredPending = pendingMessages.filterNot { p ->
            messages.any { m ->
                m.senderUid == p.senderUid &&
                    m.messageType == p.messageType &&
                    kotlin.math.abs(m.createdAtMillis - p.createdAtMillis) < 45_000L &&
                    ((p.messageType == "TEXT" && m.messageText == p.messageText) ||
                        (p.messageType == "IMAGE" && m.imageData == p.imageData))
            }
        }
        messages + filteredPending
    }

    var selectedMsgIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var multiSelectMode by remember { mutableStateOf(false) }
    var deleteTargetMsg by remember { mutableStateOf<DirectMessage?>(null) }
    var showInChatSearch by remember { mutableStateOf(false) }
    var inChatQuery by remember { mutableStateOf("") }
    var replyingToMsg by remember { mutableStateOf<DirectMessage?>(null) }
    val chatScope = rememberCoroutineScope()
    var editingMsg by remember { mutableStateOf<DirectMessage?>(null) }
    var editDraft by remember { mutableStateOf("") }
    var forwardingMsgs by remember { mutableStateOf<List<DirectMessage>>(emptyList()) }
    val imeBottomPx = WindowInsets.ime.getBottom(LocalDensity.current)
    var didInitialScroll by remember(chatId) { mutableStateOf(false) }

    LaunchedEffect(chatId, combinedMessages.size, imeBottomPx) {
        if (combinedMessages.isNotEmpty()) {
            val idx = if (!didInitialScroll && initialUnreadCount > 0) (combinedMessages.size - initialUnreadCount).coerceAtLeast(0) else combinedMessages.size - 1
            didInitialScroll = true
            listState.scrollToItem(idx)
        }
    }

    if (deleteTargetMsg != null) {
        val dMsg = deleteTargetMsg!!
        val canDeleteEveryone = dMsg.senderUid == currentUser.uid && !dMsg.id.startsWith("pending_") && (dMsg.createdAtMillis <= 0L || System.currentTimeMillis() - dMsg.createdAtMillis <= 600_000L)
        AlertDialog(
            onDismissRequest = { deleteTargetMsg = null },
            title = { Text("Delete message?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (canDeleteEveryone) "Choose how you want to delete this message (available within 10 minutes)."
                    else "10-minute window expired. You can only delete this message for yourself.",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (canDeleteEveryone) {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                            onClick = { val m = dMsg; deleteTargetMsg = null; onDeleteMessageWithinLimit(m) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Delete for everyone", color = Color.White) }
                    }
                    OutlinedButton(
                        onClick = { val m = dMsg; deleteTargetMsg = null; onDeleteMessagesForMe(setOf(m.id)) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Delete for me") }
                }
            },
            dismissButton = { TextButton(onClick = { deleteTargetMsg = null }) { Text("Cancel") } }
        )
    }

    if (editingMsg != null) {
        AlertDialog(
            onDismissRequest = { editingMsg = null },
            title = { Text("Edit Message", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editDraft,
                    onValueChange = { if (it.length <= 2000) editDraft = it },
                    label = { Text("Message") },
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = editDraft.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkBrandGreen),
                    onClick = { val m = editingMsg!!; editingMsg = null; onEditMessage(m.id, editDraft.trim()) }
                ) { Text("Save", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { editingMsg = null }) { Text("Cancel") } }
        )
    }

    if (forwardingMsgs.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { forwardingMsgs = emptyList() },
            title = { Text("Forward to...", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                if (allChats.isEmpty()) Text("No other chats available.", color = colors.textSecondary)
                else LazyColumn(modifier = Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allChats, key = { it.id }) { c ->
                        val oUid = c.participants.firstOrNull { it != currentUser.uid } ?: ""
                        val oName = c.participantNames[oUid] ?: "User"
                        if (oUid.isNotBlank()) {
                            Surface(
                                color = colors.searchPillBg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val toFwd = forwardingMsgs; forwardingMsgs = emptyList(); selectedMsgIds = emptySet()
                                        toFwd.forEach { m -> onForwardMessage(oUid, m) }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(oName, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Forward", tint = UssadhkBrandGreen, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { forwardingMsgs = emptyList() }) { Text("Cancel") } }
        )
    }

    if (timedMediaViewer != null) {
        val payload = timedMediaViewer!!
        ViewOnceMediaViewerDialog(
            payload = payload,
            durationMillis = payload.viewSeconds * 1000,
            onFinishedOrClosed = {
                val idToMark = timedMediaMsgId
                timedMediaViewer = null
                timedMediaMsgId = null
                if (idToMark != null) onMarkPhotoViewed(idToMark)
            }
        )
    }

    if (showMediaPreviewEditor && stagedMedia.isNotEmpty()) {
        MediaSendPreviewDialog(
            items = stagedMedia,
            onRemoveItem = { idx ->
                stagedMedia = stagedMedia.filterIndexed { i, _ -> i != idx }
                if (stagedMedia.isEmpty()) showMediaPreviewEditor = false
            },
            onSendAll = { finalItems ->
                showMediaPreviewEditor = false
                stagedMedia = emptyList()
                onSendMediaBatch(recipient.uid, finalItems, selectedMaxViews, selectedViewSeconds)
            },
            onDismiss = { showMediaPreviewEditor = false }
        )
    }

    if (fullScreenMediaViewer != null) {
        val payload = fullScreenMediaViewer!!
        UnlimitedMediaPreviewDialog(
            payload = payload,
            onSaveToGallery = { savePayloadToGallery(context, payload) },
            onClose = { fullScreenMediaViewer = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.wallpaperBg)
            .imePadding()
    ) {
        // Dark Emerald Header matching Screenshot 2 Right Panel
        Surface(
            color = colors.headerEmerald,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("chat_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = chatMeta != null) { onOpenUserProfile() }
                        .padding(vertical = 2.dp)
                ) {
                    RoleAvatarBadge(
                        role = recipient.role,
                        sizeDp = 38,
                        colorKey = recipient.uid,
                        showOnlineDot = peerPresence == "ONLINE" || isPeerNearbyConnected
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isOtherOwner) "Owner" else recipient.displayName,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (recipient.verified && !isOtherOwner) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified",
                                    tint = Color(0xFF93C5FD),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        val statusText = when {
                            isPeerNearbyConnected -> "Nearby Connected"
                            peerPresence == "ONLINE" -> "Online"
                            peerPresence == "HIDE" -> "Hide"
                            else -> "Offline"
                        }
                        Text(
                            text = statusText,
                            color = Color(0xFFD1FAE5),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                IconButton(onClick = { showInChatSearch = !showInChatSearch; if (!showInChatSearch) inChatQuery = "" }) {
                    Icon(Icons.Default.Search, contentDescription = "Search in chat", tint = Color.White)
                }
                IconButton(onClick = onOpenSavedMessages) {
                    Icon(Icons.Default.BookmarkBorder, contentDescription = "Saved Messages", tint = Color.White)
                }
                var menuOpen by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Saved Messages") },
                            onClick = { menuOpen = false; onOpenSavedMessages() }
                        )
                        if (chatMeta != null) {
                            DropdownMenuItem(
                                text = { Text("Chat Profile & Privacy") },
                                onClick = { menuOpen = false; onOpenUserProfile() }
                            )
                        }
                        if (!isOtherOwner) {
                            val isMutedNow = chatMeta?.mutedBy?.get(currentUser.uid) == true
                            DropdownMenuItem(
                                text = { Text(if (isMutedNow) "Unmute" else "Mute") },
                                onClick = { menuOpen = false; onToggleMute(!isMutedNow) }
                            )
                            DropdownMenuItem(
                                text = { Text(if (iBlockedThem) "Unblock" else "Block") },
                                onClick = { menuOpen = false; onToggleBlock(!iBlockedThem) }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Delete Chat", color = UssadhkOwnerRed) },
                            onClick = { menuOpen = false; onDeleteChat() }
                        )
                    }
                }
            }
        }

        if (showInChatSearch) {
            Surface(color = colors.cardBg, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = inChatQuery,
                    onValueChange = { inChatQuery = it },
                    placeholder = { Text("Search messages in this chat...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showInChatSearch = false; inChatQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        val visibleMessages = remember(combinedMessages, inChatQuery) {
            val q = inChatQuery.trim()
            if (q.isEmpty()) combinedMessages else combinedMessages.filter { it.messageText.contains(q, ignoreCase = true) }
        }

        if (multiSelectMode && selectedMsgIds.isNotEmpty()) {
            val picked = combinedMessages.filter { it.id in selectedMsgIds }
            Surface(color = colors.cardBg, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { multiSelectMode = false; selectedMsgIds = emptySet() }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel", tint = colors.textPrimary)
                        }
                        Text("${selectedMsgIds.size} selected", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                    }
                    Row {
                        IconButton(onClick = { forwardingMsgs = picked; multiSelectMode = false }) {
                            Icon(Icons.Default.Forward, contentDescription = "Forward", tint = colors.brandAccentGreen)
                        }
                        IconButton(onClick = {
                            val ids = selectedMsgIds
                            selectedMsgIds = emptySet()
                            multiSelectMode = false
                            onDeleteMessagesForMe(ids)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete for me", tint = UssadhkOwnerRed)
                        }
                    }
                }
            }
        } else if (selectedMsgIds.isNotEmpty()) {
            // Long-Press Floating Emoji + Action Card matching Screenshot 2 Right Panel
            val popupMsg = combinedMessages.firstOrNull { it.id in selectedMsgIds }
            if (popupMsg != null && !popupMsg.id.startsWith("pending_")) {
                val within10MinPop = popupMsg.senderUid == currentUser.uid &&
                    (popupMsg.createdAtMillis <= 0L || System.currentTimeMillis() - popupMsg.createdAtMillis <= 600_000L)
                val clipboard = LocalClipboardManager.current
                var showMoreReactions by remember(popupMsg.id) { mutableStateOf(false) }

                Dialog(onDismissRequest = { selectedMsgIds = emptySet() }) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Floating Emoji Pill
                        Surface(
                            color = colors.cardBg,
                            shape = RoundedCornerShape(50),
                            shadowElevation = 10.dp,
                            border = BorderStroke(1.dp, colors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf("❤️", "😂", "😮", "😡", "😭").forEach { em ->
                                    Text(
                                        text = em,
                                        fontSize = 24.sp,
                                        modifier = Modifier.clickable {
                                            onReactMessage(popupMsg.id, em)
                                            selectedMsgIds = emptySet()
                                        }
                                    )
                                }
                            }
                        }

                        // Action Sheet Card
                        Surface(
                            color = colors.cardBg,
                            shape = RoundedCornerShape(18.dp),
                            shadowElevation = 10.dp,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)) {
                                ContextMenuActionRow(
                                    icon = Icons.AutoMirrored.Filled.Reply,
                                    title = "Reply",
                                    subtitle = null,
                                    highlighted = false,
                                    onClick = { replyingToMsg = popupMsg; selectedMsgIds = emptySet() }
                                )

                                if (within10MinPop && popupMsg.messageType != "IMAGE") {
                                    Spacer(Modifier.height(4.dp))
                                    ContextMenuActionRow(
                                        icon = Icons.Default.Edit,
                                        title = "Edit",
                                        subtitle = "Available for 10 minutes after sending",
                                        highlighted = true,
                                        onClick = { editDraft = popupMsg.messageText; editingMsg = popupMsg; selectedMsgIds = emptySet() }
                                    )
                                }

                                Spacer(Modifier.height(4.dp))
                                ContextMenuActionRow(
                                    icon = Icons.Default.Delete,
                                    title = "Delete",
                                    subtitle = if (within10MinPop) "Available for 10 minutes after sending" else "Delete for me",
                                    highlighted = within10MinPop,
                                    tint = if (within10MinPop) colors.textPrimary else UssadhkOwnerRed,
                                    onClick = { deleteTargetMsg = popupMsg; selectedMsgIds = emptySet() }
                                )

                                HorizontalDivider(color = colors.dividerColor, modifier = Modifier.padding(vertical = 4.dp))

                                ContextMenuActionRow(
                                    icon = Icons.Default.BookmarkBorder,
                                    title = "Save Message",
                                    subtitle = null,
                                    highlighted = false,
                                    onClick = { onSaveMessage(popupMsg); selectedMsgIds = emptySet() }
                                )

                                if (popupMsg.messageText.isNotBlank()) {
                                    ContextMenuActionRow(
                                        icon = Icons.Default.ContentCopy,
                                        title = "Copy",
                                        subtitle = null,
                                        highlighted = false,
                                        onClick = {
                                            clipboard.setText(AnnotatedString(parseReplyMessage(popupMsg.messageText)?.body ?: popupMsg.messageText))
                                            selectedMsgIds = emptySet()
                                            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }

                                ContextMenuActionRow(
                                    icon = Icons.Default.Forward,
                                    title = "Forward",
                                    subtitle = null,
                                    highlighted = false,
                                    onClick = { forwardingMsgs = listOf(popupMsg); selectedMsgIds = emptySet() }
                                )

                                ContextMenuActionRow(
                                    icon = Icons.Default.CheckCircle,
                                    title = "Select",
                                    subtitle = null,
                                    highlighted = false,
                                    onClick = { multiSelectMode = true; selectedMsgIds = setOf(popupMsg.id) }
                                )

                                ContextMenuActionRow(
                                    icon = Icons.Default.SentimentSatisfied,
                                    title = "React",
                                    subtitle = null,
                                    highlighted = false,
                                    onClick = { showMoreReactions = !showMoreReactions }
                                )

                                if (showMoreReactions) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        listOf("👍", "🙏", "🔥", "🎉", "😍").forEach { extra ->
                                            Text(
                                                text = extra,
                                                fontSize = 22.sp,
                                                modifier = Modifier.clickable {
                                                    onReactMessage(popupMsg.id, extra)
                                                    selectedMsgIds = emptySet()
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Messages + Doodle Wallpaper Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            DoodleWallpaperBackground(modifier = Modifier.fillMaxSize())

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (combinedMessages.isEmpty()) {
                    item {
                        if (isLoadingMessages) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(color = UssadhkBrandGreen, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(10.dp))
                                Text("Loading messages...", color = colors.textSecondary)
                            }
                        } else {
                            UssadhkCard {
                                Text(
                                    "End-to-End Encrypted. Direct P2P delivery — messages save locally on each phone.",
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }

                itemsIndexed(visibleMessages, key = { _, it -> it.id }) { index, msg ->
                    val prevMsg = visibleMessages.getOrNull(index - 1)
                    val showDateHeader = prevMsg == null || !isSameDay(prevMsg.createdAtMillis, msg.createdAtMillis)
                    if (showDateHeader && msg.createdAtMillis > 0L) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = colors.cardBg.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 1.dp,
                                border = BorderStroke(0.5.dp, colors.cardBorder)
                            ) {
                                Text(
                                    text = formatDateHeader(msg.createdAtMillis),
                                    color = colors.textSecondary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    val isMine = msg.senderUid == currentUser.uid
                    val isPending = msg.id.startsWith("pending_")
                    val decoded = remember(msg.imageData, msg.messageType) {
                        decodeMediaPayload(msg.imageData, msg.messageType)
                    }
                    val isSelected = msg.id in selectedMsgIds
                    var rightSwipePx by remember(msg.id) { mutableStateOf(0f) }
                    var leftSwipePx by remember(msg.id) { mutableStateOf(0f) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(msg.id) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (rightSwipePx > 45f) replyingToMsg = msg
                                        rightSwipePx = 0f
                                        leftSwipePx = 0f
                                    },
                                    onDragCancel = {
                                        rightSwipePx = 0f
                                        leftSwipePx = 0f
                                    },
                                    onHorizontalDrag = { _, dragAmount ->
                                        if (dragAmount > 0f && leftSwipePx == 0f) {
                                            rightSwipePx = (rightSwipePx + dragAmount).coerceIn(0f, 110f)
                                        } else if (rightSwipePx > 0f) {
                                            rightSwipePx = (rightSwipePx + dragAmount).coerceIn(0f, 110f)
                                        } else {
                                            leftSwipePx = (leftSwipePx + dragAmount).coerceIn(-165f, 0f)
                                        }
                                    }
                                )
                            }
                    ) {
                        // Swipe right reply indicator
                        if (rightSwipePx > 12f) {
                            Surface(
                                color = colors.cardBg.copy(alpha = 0.92f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 8.dp)
                                    .size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Reply,
                                        contentDescription = "Reply",
                                        tint = UssadhkBrandGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Swipe left time reveal pill matching Screenshot 4
                        if (leftSwipePx < -8f && msg.createdAtMillis > 0L) {
                            Surface(
                                color = colors.timeRevealPill,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 4.dp)
                            ) {
                                Text(
                                    text = formatTimeOnly(msg.createdAtMillis),
                                    color = colors.textPrimary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { translationX = (leftSwipePx + rightSwipePx) }
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) UssadhkBrandGreen.copy(alpha = 0.20f) else Color.Transparent)
                                .combinedClickable(
                                    onClick = {
                                        if (selectedMsgIds.isNotEmpty()) {
                                            selectedMsgIds = if (isSelected) selectedMsgIds - msg.id else selectedMsgIds + msg.id
                                        }
                                    },
                                    onLongClick = {
                                        if (!isPending) {
                                            selectedMsgIds = if (isSelected) selectedMsgIds - msg.id else selectedMsgIds + msg.id
                                        }
                                    }
                                )
                                .padding(vertical = 1.dp),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            val bubbleShape = if (isMine) {
                                RoundedCornerShape(topStart = 14.dp, topEnd = 4.dp, bottomStart = 14.dp, bottomEnd = 14.dp)
                            } else {
                                RoundedCornerShape(topStart = 4.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 14.dp)
                            }
                            Surface(
                                color = if (isMine) colors.bubbleSent else colors.bubbleReceived,
                                shape = bubbleShape,
                                shadowElevation = 1.dp
                            ) {
                                if (decoded != null && decoded.maxViews == 0) {
                                    val previewBmp = remember(decoded.rawBase64, decoded.kind) {
                                        if (decoded.kind == "IMAGE") {
                                            runCatching {
                                                val b = Base64.decode(decoded.rawBase64, Base64.DEFAULT)
                                                BitmapFactory.decodeByteArray(b, 0, b.size)
                                            }.getOrNull()
                                        } else null
                                    }
                                    Column(
                                        modifier = Modifier
                                            .widthIn(max = 265.dp)
                                            .clickable { fullScreenMediaViewer = decoded }
                                            .padding(8.dp)
                                    ) {
                                        if (decoded.kind == "IMAGE" && previewBmp != null) {
                                            Image(
                                                bitmap = previewBmp.asImageBitmap(),
                                                contentDescription = decoded.fileName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(195.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(120.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(UssadhkBlack.copy(alpha = 0.78f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Icon(
                                                        imageVector = if (decoded.kind == "VIDEO") Icons.Default.PlayCircleFilled else Icons.Default.InsertDriveFile,
                                                        contentDescription = "Open Media",
                                                        tint = UssadhkBrightGreen,
                                                        modifier = Modifier.size(44.dp)
                                                    )
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        decoded.fileName,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        modifier = Modifier.padding(horizontal = 8.dp)
                                                    )
                                                    Text(
                                                        if (decoded.kind == "VIDEO") "Tap to Play Video" else "Tap to Open File",
                                                        color = Color(0xFFD1D5DB),
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            TextButton(
                                                onClick = { savePayloadToGallery(context, decoded) },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                            ) {
                                                Icon(Icons.Default.Download, contentDescription = "Save to Gallery", tint = UssadhkBrandGreen, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Save", color = UssadhkBrandGreen, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                if (isPending) {
                                                    val pct = uploadProgressByTempId[msg.id]
                                                    Text(if (pct != null) "$pct%" else "...", color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                                                } else if (msg.createdAtMillis > 0L) {
                                                    Text(formatTimeOnly(msg.createdAtMillis), color = colors.textSecondary, fontSize = 11.sp)
                                                }
                                                if (isMine) ReadReceiptTicks(msg = msg, isPending = isPending)
                                            }
                                        }
                                    }
                                } else if (decoded != null) {
                                    val isOpened = msg.viewed || msg.id in locallyViewedPhotoIds
                                    val canOpen = !isPending && !isMine && !isOpened
                                    Row(
                                        modifier = Modifier
                                            .clickable(enabled = canOpen) {
                                                onPhotoOpened(msg.id)
                                                timedMediaMsgId = msg.id
                                                timedMediaViewer = decoded
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (decoded.kind == "VIDEO") Icons.Default.Videocam else Icons.Default.PhotoCamera,
                                            contentDescription = "Timed Media",
                                            tint = if (isOpened) colors.textSecondary else UssadhkBrandGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            val labelKind = if (decoded.kind == "VIDEO") "Video" else "Photo"
                                            Text(
                                                text = when {
                                                    isPending -> "Sending $labelKind..."
                                                    isOpened -> "Opened"
                                                    isMine -> "$labelKind Sent (${decoded.maxViews}x • ${decoded.viewSeconds}s)"
                                                    else -> "$labelKind • Tap to view (${decoded.maxViews}x • ${decoded.viewSeconds}s)"
                                                },
                                                color = if (isOpened) colors.textSecondary else colors.textPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                if (isPending) {
                                                    val pct = uploadProgressByTempId[msg.id]
                                                    Text(if (pct != null) "Sending $pct%" else "Sending...", color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                                                } else if (msg.createdAtMillis > 0L) {
                                                    Text(formatTimeOnly(msg.createdAtMillis), color = colors.textSecondary, fontSize = 11.sp)
                                                }
                                                if (isMine) ReadReceiptTicks(msg = msg, isPending = isPending)
                                            }
                                        }
                                    }
                                } else if (msg.messageType == "IMAGE") {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(color = UssadhkBrandGreen, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            if (isPending) {
                                                val pct = uploadProgressByTempId[msg.id]
                                                if (pct != null) "Sending $pct%..." else "Sending media..."
                                            } else "Loading media...",
                                            color = colors.textPrimary,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .widthIn(min = 84.dp, max = 285.dp)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        val parsedRep = remember(msg.messageText) { parseReplyMessage(msg.messageText) }
                                        if (parsedRep != null) {
                                            Surface(
                                                color = if (colors.isDark) Color.Black.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.06f),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 5.dp)
                                                    .clickable {
                                                        val tIdx = combinedMessages.indexOfFirst { it.id == parsedRep.replyId }
                                                        if (tIdx >= 0) chatScope.launch { listState.animateScrollToItem(tIdx) }
                                                    }
                                            ) {
                                                Row(modifier = Modifier.padding(end = 8.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(3.5.dp)
                                                            .height(40.dp)
                                                            .background(UssadhkBrandGreen)
                                                    )
                                                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                                        Text(
                                                            parsedRep.senderName,
                                                            color = UssadhkBrandGreen,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            parsedRep.preview,
                                                            color = colors.textSecondary,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        LinkifiedMessageText(text = parsedRep?.body ?: msg.messageText)

                                        Spacer(Modifier.height(2.dp))
                                        Row(
                                            modifier = Modifier.align(Alignment.End),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (isPending) {
                                                val pct = uploadProgressByTempId[msg.id]
                                                Text(
                                                    if (pct != null) "Sending $pct%" else "Sending...",
                                                    color = colors.textSecondary,
                                                    fontSize = 11.sp
                                                )
                                            } else if (msg.createdAtMillis > 0L) {
                                                Text(
                                                    text = formatTimeOnly(msg.createdAtMillis),
                                                    color = colors.textSecondary,
                                                    fontSize = 11.sp
                                                )
                                            }
                                            if (isMine) {
                                                ReadReceiptTicks(msg = msg, isPending = isPending)
                                            }
                                        }

                                        if (msg.reactions.isNotEmpty()) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                msg.reactions.values.groupingBy { it }.eachCount().forEach { (em, cnt) ->
                                                    Surface(
                                                        color = colors.cardBg.copy(alpha = 0.9f),
                                                        shape = RoundedCornerShape(10.dp),
                                                        border = BorderStroke(0.5.dp, colors.cardBorder)
                                                    ) {
                                                        Text(
                                                            text = if (cnt > 1) "$em $cnt" else em,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        when {
            iBlockedThem -> BlockedBanner("You blocked this user. Unblock from their profile to message.")
            theyBlockedMe -> BlockedBanner("You cannot send messages to this user.")
            !replyAllowed && !isCurrentOwner -> BlockedBanner("Replies are disabled until the Owner grants permission.")
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.headerBgLight)
                        .navigationBarsPadding()
                ) {
                    // 10-Minute Limit green-bordered banner (Screenshot 2 Right Panel)
                    if (showTenMinBanner && replyingToMsg == null && stagedMedia.isEmpty()) {
                        Surface(
                            color = colors.mintHighlightBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, colors.mintHighlightBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = colors.mintHighlightBorder,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "10-Minute Limit",
                                        color = colors.textPrimary,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "You can Edit or Delete your own message only within 10 minutes of sending it.",
                                        color = colors.textSecondary,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                IconButton(
                                    onClick = { showTenMinBanner = false },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss limit note",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Reply Preview Bar matching Screenshot 4
                    replyingToMsg?.let { rep ->
                        val repSender = if (rep.senderUid == currentUser.uid) "You" else recipient.displayName.ifBlank { "User" }
                        Surface(
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.dividerColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(UssadhkBrandGreen)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = repSender,
                                        color = UssadhkBrandGreen,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = replySnippet(rep),
                                        color = colors.textSecondary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { replyingToMsg = null }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Cancel Reply",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Staged media thumbnails + view-once controls when media is staged
                    if (stagedMedia.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            stagedMedia.forEachIndexed { index, item ->
                                val thumb = remember(item.uri) {
                                    if (item.mimeType.startsWith("image/")) {
                                        runCatching {
                                            context.contentResolver.openInputStream(item.uri)?.use { BitmapFactory.decodeStream(it) }
                                        }.getOrNull()
                                    } else if (item.mimeType.startsWith("video/")) {
                                        runCatching {
                                            val r = MediaMetadataRetriever()
                                            r.setDataSource(context, item.uri)
                                            val f = r.getFrameAtTime(0)
                                            r.release()
                                            f
                                        }.getOrNull()
                                    } else null
                                }
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(UssadhkBlack)
                                ) {
                                    if (thumb != null) {
                                        Image(
                                            bitmap = thumb.asImageBitmap(),
                                            contentDescription = item.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (item.mimeType.startsWith("video/")) {
                                            Icon(
                                                Icons.Default.PlayCircleFilled,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .size(24.dp)
                                            )
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(6.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Default.InsertDriveFile, contentDescription = null, tint = UssadhkBrightGreen, modifier = Modifier.size(22.dp))
                                            Text(item.name, color = Color.White, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    Surface(
                                        color = UssadhkOwnerRed,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(20.dp)
                                            .clickable { stagedMedia = stagedMedia.filterIndexed { i, _ -> i != index } }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.padding(2.dp))
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = {
                                selectedMaxViews = when (selectedMaxViews) { 0 -> 1; 1 -> 2; else -> 0 }
                            }) {
                                Text(
                                    when (selectedMaxViews) {
                                        0 -> "👁 Unlimited (Show & Save)"
                                        1 -> "👁 1-View"
                                        else -> "👁 2-View"
                                    },
                                    color = if (selectedMaxViews == 0) UssadhkBrandGreen else UssadhkBlue,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (selectedMaxViews > 0) {
                                TextButton(onClick = {
                                    selectedViewSeconds = when (selectedViewSeconds) { 5 -> 10; 10 -> 15; else -> 5 }
                                }) {
                                    Text("⏱ ${selectedViewSeconds}s", color = UssadhkPurple, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            TextButton(onClick = {
                                selectedAutoDeleteLabel = when (selectedAutoDeleteLabel) {
                                    "Never" -> "24h"
                                    "24h" -> "7d"
                                    else -> "Never"
                                }
                            }) {
                                Text("🗑 $selectedAutoDeleteLabel", color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    // Bottom Input Bar matching Screenshots 2 & 4 (Camera + Attach + Pill + Green Send)
                    HorizontalDivider(color = colors.dividerColor)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            enabled = !isBusy,
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    launchCamera()
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Take Photo",
                                tint = colors.textSecondary
                            )
                        }

                        Box {
                            IconButton(
                                enabled = !isBusy,
                                onClick = { attachMenuOpen = true }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "Attach Media or File",
                                    tint = colors.textSecondary
                                )
                            }
                            DropdownMenu(
                                expanded = attachMenuOpen,
                                onDismissRequest = { attachMenuOpen = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Photos & Videos") },
                                    leadingIcon = { Icon(Icons.Default.PhotoLibrary, null, tint = UssadhkBrandGreen) },
                                    onClick = {
                                        attachMenuOpen = false
                                        galleryMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Documents & Files") },
                                    leadingIcon = { Icon(Icons.Default.InsertDriveFile, null, tint = UssadhkBlue) },
                                    onClick = {
                                        attachMenuOpen = false
                                        multiMediaPicker.launch(arrayOf("*/*"))
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (selectedMaxViews) {
                                                0 -> "Media Mode: Unlimited"
                                                1 -> "Media Mode: 1-View (${selectedViewSeconds}s)"
                                                else -> "Media Mode: 2-View (${selectedViewSeconds}s)"
                                            }
                                        )
                                    },
                                    leadingIcon = { Icon(Icons.Default.Schedule, null, tint = UssadhkPurple) },
                                    onClick = {
                                        selectedMaxViews = when (selectedMaxViews) { 0 -> 1; 1 -> 2; else -> 0 }
                                    }
                                )
                            }
                        }

                        Surface(
                            color = colors.inputPillBg,
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                            ) {
                                if (draft.isEmpty()) {
                                    Text(
                                        text = if (stagedMedia.isNotEmpty()) "Tap Send (${stagedMedia.size} selected)..." else "Type a message...",
                                        color = colors.textSecondary,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                BasicTextField(
                                    value = draft,
                                    onValueChange = { if (it.length <= 2000) draft = it },
                                    maxLines = 4,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                                    cursorBrush = SolidColor(UssadhkBrandGreen),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("message_input_field")
                                )
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        val canSend = !isBusy && (draft.trim().isNotEmpty() || stagedMedia.isNotEmpty())
                        Surface(
                            color = if (canSend) UssadhkBrandGreen else UssadhkBrandGreen.copy(alpha = 0.55f),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(46.dp)
                                .testTag("send_message_button")
                        ) {
                            IconButton(
                                enabled = canSend,
                                onClick = {
                                    val text = draft.trim()
                                    val toSend = stagedMedia
                                    draft = ""
                                    stagedMedia = emptyList()

                                    if (text.isNotEmpty()) {
                                        val finalMsg = replyingToMsg?.let { rep ->
                                            val rName = if (rep.senderUid == currentUser.uid) currentUser.displayName.ifBlank { "You" } else recipient.displayName.ifBlank { "User" }
                                            "⟦REPLY|${rep.id}|${rName.replace("|", " ")}|${replySnippet(rep).replace("|", " ")}⟧\n$text"
                                        } ?: text
                                        replyingToMsg = null
                                        onSendMessage(recipient.uid, finalMsg)
                                    }
                                    if (toSend.isNotEmpty()) {
                                        onSendMediaBatch(recipient.uid, toSend, selectedMaxViews, selectedViewSeconds)
                                    }
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextMenuActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String?,
    highlighted: Boolean,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    val rowTint = tint ?: colors.textPrimary
    Surface(
        color = if (highlighted) colors.mintHighlightBg else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (subtitle != null) 10.dp else 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = rowTint,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = rowTint,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = subtitle,
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnlimitedMediaPreviewDialog(
    payload: DecodedMediaPayload,
    onSaveToGallery: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val bmp = remember(payload.rawBase64, payload.kind) {
        if (payload.kind == "IMAGE") {
            runCatching {
                val bytes = Base64.decode(payload.rawBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }.getOrNull()
        } else null
    }
    var tempVideoUri by remember(payload.rawBase64, payload.kind) { mutableStateOf<Uri?>(null) }
    LaunchedEffect(payload.rawBase64, payload.kind) {
        if (payload.kind == "VIDEO") {
            tempVideoUri = withContext(Dispatchers.IO) {
                runCatching {
                    val f = File(context.cacheDir, "vid_play_${payload.rawBase64.hashCode()}.mp4")
                    if (!f.exists() || f.length() == 0L) f.writeBytes(Base64.decode(payload.rawBase64, Base64.DEFAULT))
                    Uri.fromFile(f)
                }.getOrNull()
            }
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            if (payload.kind == "IMAGE" && bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = payload.fileName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (payload.kind == "VIDEO" && tempVideoUri != null) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            val mc = MediaController(ctx); mc.setAnchorView(this); setMediaController(mc)
                            setVideoURI(tempVideoUri)
                            setOnPreparedListener { mp -> mp.isLooping = false; start() }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.InsertDriveFile, contentDescription = null, tint = UssadhkBrightGreen, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(payload.fileName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text("Tap Save to Gallery/Downloads to open", color = Color(0xFFB0B8C1), style = MaterialTheme.typography.bodySmall)
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSaveToGallery,
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkBrandGreen)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text("Save to Gallery", color = Color.White, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

private fun savePayloadToGallery(context: Context, payload: DecodedMediaPayload) {
    runCatching {
        val bytes = Base64.decode(payload.rawBase64, Base64.DEFAULT)
        val isVideo = payload.kind == "VIDEO"
        val isImage = payload.kind == "IMAGE"
        val ext = when {
            isVideo -> ".mp4"
            isImage -> ".jpg"
            else -> ""
        }
        val cleanName = if (payload.fileName.contains(".")) payload.fileName else "USSADHK_${System.currentTimeMillis()}$ext"

        if (isImage) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, cleanName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/USSADHK")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                Toast.makeText(context, "Photo saved to Gallery!", Toast.LENGTH_SHORT).show()
            }
        } else if (isVideo) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, cleanName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/USSADHK")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                Toast.makeText(context, "Video saved to Gallery!", Toast.LENGTH_SHORT).show()
            }
        } else {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, cleanName)
                put(MediaStore.Downloads.MIME_TYPE, payload.mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/USSADHK")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                Toast.makeText(context, "File saved to Downloads/USSADHK!", Toast.LENGTH_SHORT).show()
            }
        }
    }.onFailure {
        Toast.makeText(context, "Save failed: ${it.message}", Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatCardLongPressWrapper(
    displayName: String,
    onOpenProfile: () -> Unit,
    onSendMessage: () -> Unit,
    onDeleteChat: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var showMenu by remember { mutableStateOf(false) }

    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            title = { Text(displayName, color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showMenu = false; onOpenProfile() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Open Profile", color = colors.textPrimary) }
                    Button(
                        onClick = { showMenu = false; onSendMessage() },
                        colors = ButtonDefaults.buttonColors(containerColor = UssadhkBrandGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Send Message", color = Color.White) }
                    Button(
                        onClick = { showMenu = false; onDeleteChat() },
                        colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Delete", color = Color.White) }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMenu = false }) { Text("Back", color = colors.textSecondary) }
            }
        )
    }

    Box(
        modifier = Modifier.combinedClickable(
            onClick = { onSendMessage() },
            onLongClick = { showMenu = true }
        )
    ) {
        content()
    }
}

@Composable
fun ChatUserProfileScreen(
    currentUser: UserAccount,
    chat: DirectChat,
    recipient: DmRecipient,
    onToggleMute: (Boolean) -> Unit,
    onToggleBlock: (Boolean) -> Unit,
    onToggleOwnerReply: (Boolean) -> Unit,
    onDeleteChat: () -> Unit,
    hideMyOnlineStatus: Boolean = false,
    onToggleHideOnline: (Boolean) -> Unit = {}
) {
    val colors = UssadhkThemeTokens.colors
    val isCurrentOwner = currentUser.role == UserRole.OWNER
    val isOtherOwner = recipient.role == UserRole.OWNER || (!chat.ownerUid.isNullOrBlank() && chat.ownerUid != currentUser.uid)
    val isMuted = chat.mutedBy[currentUser.uid] == true
    val isBlocked = chat.blockedBy[currentUser.uid] == true
    var localMuted by remember(chat.id, isMuted) { mutableStateOf(isMuted) }
    var localBlocked by remember(chat.id, isBlocked) { mutableStateOf(isBlocked) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Chat?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isCurrentOwner) "Owner delete: This chat will be deleted from BOTH phones and server."
                    else "This chat will be deleted from your phone only.",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                    onClick = { showDeleteConfirm = false; onDeleteChat() }
                ) { Text("Delete", color = Color.White) }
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
                RoleAvatarBadge(role = recipient.role, sizeDp = 72, colorKey = recipient.uid, ringBorder = true)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isOtherOwner) "Owner" else recipient.displayName,
                        color = when {
                            isOtherOwner -> UssadhkOwnerRed
                            recipient.verified && !isOtherOwner -> UssadhkBlue
                            else -> colors.textPrimary
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (recipient.verified && !isOtherOwner) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = UssadhkBlue, modifier = Modifier.size(20.dp))
                    }
                }
                if (!isOtherOwner && recipient.permanentId.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("ID: ${recipient.permanentId}", color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        UssadhkCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (!isOtherOwner) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = colors.brandAccentGreen)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Mute Notifications", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text("Hide alerts from this user", color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Switch(checked = localMuted, onCheckedChange = { localMuted = it; onToggleMute(it) })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Block, contentDescription = null, tint = UssadhkOwnerRed)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Block User", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text("Stop receiving personal messages", color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Switch(checked = localBlocked, onCheckedChange = { localBlocked = it; onToggleBlock(it) })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = UssadhkPurple)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Hide Online Status", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text("Show 'Hide' instead of Online/Offline", color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Switch(checked = hideMyOnlineStatus, onCheckedChange = onToggleHideOnline)
                    }
                } else {
                    Text(
                        "Owner messages and notifications cannot be muted or blocked.",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                if (isCurrentOwner) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = UssadhkPurple)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Allow User to Reply", color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text("Toggle reply permission", color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Switch(checked = chat.ownerReplyAllowed, onCheckedChange = onToggleOwnerReply)
                    }
                }
            }
        }

        Button(
            onClick = { showDeleteConfirm = true },
            colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(
                if (isCurrentOwner) "Delete Chat (Both Sides)" else "Delete Chat (My Phone Only)",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ViewOnceMediaViewerDialog(
    payload: DecodedMediaPayload,
    durationMillis: Int = 5000,
    onFinishedOrClosed: () -> Unit
) {
    val context = LocalContext.current
    val progress = remember { Animatable(1f) }
    val bitmap = remember(payload.rawBase64, payload.kind) {
        if (payload.kind == "IMAGE") {
            runCatching {
                val bytes = Base64.decode(payload.rawBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }.getOrNull()
        } else null
    }
    val videoUri = remember(payload.rawBase64, payload.kind) {
        if (payload.kind == "VIDEO") {
            runCatching {
                val bytes = Base64.decode(payload.rawBase64, Base64.DEFAULT)
                val f = File(context.cacheDir, "timed_${System.currentTimeMillis()}.mp4")
                f.writeBytes(bytes)
                Uri.fromFile(f)
            }.getOrNull()
        } else null
    }

    LaunchedEffect(Unit) {
        progress.animateTo(0f, animationSpec = tween(durationMillis = durationMillis, easing = LinearEasing))
        onFinishedOrClosed()
    }

    Dialog(
        onDismissRequest = onFinishedOrClosed,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            if (payload.kind == "IMAGE" && bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Timed Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (payload.kind == "VIDEO" && videoUri != null) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(videoUri)
                            setOnPreparedListener { start() }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            LinearProgressIndicator(
                progress = { progress.value },
                color = UssadhkBrightGreen,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .align(Alignment.TopCenter)
            )
            IconButton(
                onClick = onFinishedOrClosed,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(12.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }
    }
}

@Composable
private fun BlockedBanner(text: String) {
    Surface(color = UssadhkOwnerRed.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
        Text(text, color = UssadhkOwnerRed, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(14.dp))
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')
}

private fun getUriSizeBytes(context: Context, uri: Uri): Long {
    return runCatching {
        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
    }.getOrDefault(0L)
}

private fun compressDmPhotoToBase64(context: Context, uri: Uri): String? {
    return runCatching {
        val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
        val maxDim = 1600
        val scale = minOf(1f, maxDim.toFloat() / maxOf(raw.width, raw.height).toFloat())
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
        } else raw
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 92, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }.getOrNull()
}

@Composable
private fun MediaSendPreviewDialog(
    items: List<StagedMediaItem>,
    onRemoveItem: (Int) -> Unit,
    onSendAll: (List<StagedMediaItem>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeIdx by remember(items.size) { mutableStateOf(0.coerceAtMost((items.size - 1).coerceAtLeast(0))) }
    val activeItem = items.getOrNull(activeIdx) ?: return
    val isVideo = activeItem.mimeType.startsWith("video/")
    val isImage = activeItem.mimeType.startsWith("image/")
    var videoDurationMs by remember(activeItem.uri) { mutableStateOf(0L) }
    var trimRange by remember(activeItem.uri) { mutableStateOf(0f..1f) }
    var isTrimming by remember { mutableStateOf(false) }
    var videoViewRef by remember(activeItem.uri) { mutableStateOf<VideoView?>(null) }

    LaunchedEffect(isVideo, videoDurationMs, trimRange, videoViewRef) {
        val vv = videoViewRef ?: return@LaunchedEffect
        if (!isVideo || videoDurationMs <= 1000L) return@LaunchedEffect
        val startMs = (trimRange.start * videoDurationMs).toInt()
        val endMs = (trimRange.endInclusive * videoDurationMs).toInt().coerceAtLeast(startMs + 500)
        runCatching {
            vv.seekTo(startMs)
            if (!vv.isPlaying) vv.start()
        }
        while (true) {
            kotlinx.coroutines.delay(150L)
            val pos = runCatching { vv.currentPosition }.getOrDefault(startMs)
            if (pos >= endMs || pos < startMs - 300) {
                runCatching {
                    vv.seekTo(startMs)
                    if (!vv.isPlaying) vv.start()
                }
            }
        }
    }

    LaunchedEffect(activeItem.uri, isVideo) {
        if (isVideo) {
            videoDurationMs = withContext(Dispatchers.IO) {
                runCatching {
                    val r = MediaMetadataRetriever(); r.setDataSource(context, activeItem.uri)
                    val d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                    r.release(); d
                }.getOrDefault(0L)
            }
            trimRange = 0f..1f
        }
    }
    val previewBmp = remember(activeItem.uri, isImage) {
        if (isImage) runCatching { context.contentResolver.openInputStream(activeItem.uri)?.use { BitmapFactory.decodeStream(it) } }.getOrNull() else null
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)) {
        Scaffold(
            containerColor = Color.Black,
            topBar = {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White) }
                    Text("${activeIdx + 1} / ${items.size}", color = Color.White, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { onRemoveItem(activeIdx) }) { Icon(Icons.Default.Delete, contentDescription = "Remove", tint = UssadhkOwnerRed) }
                }
            },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.95f)).navigationBarsPadding().padding(bottom = 24.dp)) {
                    if (isVideo && videoDurationMs > 1000L) {
                        val sSec = ((trimRange.start * videoDurationMs) / 1000f).toInt()
                        val eSec = ((trimRange.endInclusive * videoDurationMs) / 1000f).toInt()
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                            Text("Trim Video: ${sSec}s - ${eSec}s (Total ${videoDurationMs / 1000}s)", color = UssadhkBrightGreen, style = MaterialTheme.typography.labelMedium)
                            RangeSlider(value = trimRange, onValueChange = { if (it.endInclusive - it.start >= 0.05f) trimRange = it }, valueRange = 0f..1f)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items.forEachIndexed { i, _ ->
                                Surface(color = if (i == activeIdx) UssadhkBrandGreen else Color(0xFF1F2937), shape = RoundedCornerShape(8.dp), modifier = Modifier.clickable { activeIdx = i }) {
                                    Text(" #${i + 1} ", color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            enabled = !isTrimming,
                            onClick = {
                                val needsTrim = isVideo && videoDurationMs > 1000L && (trimRange.start > 0.02f || trimRange.endInclusive < 0.98f)
                                if (!needsTrim) onSendAll(items)
                                else {
                                    isTrimming = true
                                    scope.launch(Dispatchers.IO) {
                                        val tUri = trimVideoUri(context, activeItem.uri, (trimRange.start * videoDurationMs * 1000L).toLong(), (trimRange.endInclusive * videoDurationMs * 1000L).toLong())
                                        val upd = if (tUri != null) items.mapIndexed { i, it -> if (i == activeIdx) it.copy(uri = tUri) else it } else items
                                        withContext(Dispatchers.Main) { isTrimming = false; onSendAll(upd) }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = UssadhkBrandGreen)
                        ) { Text(if (isTrimming) "Trimming..." else "Send (${items.size})", color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                if (isImage && previewBmp != null) {
                    Image(bitmap = previewBmp.asImageBitmap(), contentDescription = activeItem.name, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                } else if (isVideo) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                tag = activeItem.uri
                                setVideoURI(activeItem.uri)
                                setOnPreparedListener { mp ->
                                    mp.isLooping = false
                                    val sMs = (trimRange.start * videoDurationMs).toInt()
                                    if (sMs > 0) seekTo(sMs)
                                    start()
                                }
                                videoViewRef = this
                            }
                        },
                        update = { vv ->
                            videoViewRef = vv
                            if (vv.tag != activeItem.uri) {
                                vv.tag = activeItem.uri
                                vv.setVideoURI(activeItem.uri)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.InsertDriveFile, contentDescription = null, tint = UssadhkBrightGreen, modifier = Modifier.size(64.dp))
                        Text(activeItem.name, color = Color.White)
                    }
                }
            }
        }
    }
}

private fun trimVideoUri(context: Context, uri: Uri, startUs: Long, endUs: Long): Uri? = runCatching {
    val outFile = File(context.cacheDir, "trim_${System.currentTimeMillis()}.mp4")
    val ex = MediaExtractor(); ex.setDataSource(context, uri, null)
    val mx = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
    val tMap = mutableMapOf<Int, Int>()
    for (i in 0 until ex.trackCount) {
        val fmt = ex.getTrackFormat(i); val mime = fmt.getString(android.media.MediaFormat.KEY_MIME) ?: ""
        if (mime.startsWith("video/") || mime.startsWith("audio/")) { ex.selectTrack(i); tMap[i] = mx.addTrack(fmt) }
    }
    mx.start(); ex.seekTo(startUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
    val buf = ByteBuffer.allocate(512 * 1024); val info = MediaCodec.BufferInfo()
    while (true) {
        info.offset = 0; info.size = ex.readSampleData(buf, 0); if (info.size < 0) break
        val st = ex.sampleTime; if (st > endUs) break
        info.presentationTimeUs = (st - startUs).coerceAtLeast(0L); info.flags = ex.sampleFlags
        tMap[ex.sampleTrackIndex]?.let { mx.writeSampleData(it, buf, info) }; ex.advance()
    }
    mx.stop(); mx.release(); ex.release(); Uri.fromFile(outFile)
}.getOrNull()

@Composable
private fun LinkifiedMessageText(text: String) {
    val colors = UssadhkThemeTokens.colors
    val context = LocalContext.current
    val urlRegex = remember { Regex("(https?://[^\\s]+|www\\.[^\\s]+)", RegexOption.IGNORE_CASE) }
    val annotated = remember(text) {
        buildAnnotatedString {
            var last = 0
            urlRegex.findAll(text).forEach { m ->
                if (m.range.first > last) append(text.substring(last, m.range.first))
                val raw = m.value
                val url = if (raw.startsWith("http", ignoreCase = true)) raw else "https://$raw"
                pushStringAnnotation(tag = "URL", annotation = url)
                withStyle(SpanStyle(color = UssadhkBlue, textDecoration = TextDecoration.Underline)) {
                    append(raw)
                }
                pop()
                last = m.range.last + 1
            }
            if (last < text.length) append(text.substring(last))
        }
    }
    ClickableText(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
        onClick = { offset ->
            annotated.getStringAnnotations(tag = "URL", start = offset, end = offset).firstOrNull()?.let { ann ->
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ann.item)))
                }
            }
        }
    )
}

@Composable
private fun ReadReceiptTicks(msg: DirectMessage, isPending: Boolean) {
    val colors = UssadhkThemeTokens.colors
    val isRead = msg.read
    val isDelivered = msg.delivered || isRead
    val tint = if (isRead) UssadhkOnlineGreen else colors.textSecondary
    if (isDelivered && !isPending) {
        Icon(
            imageVector = Icons.Default.DoneAll,
            contentDescription = if (isRead) "Read" else "Delivered",
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
    } else {
        Icon(
            imageVector = Icons.Default.Done,
            contentDescription = "Sent",
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
    }
}

private fun isSameDay(t1: Long, t2: Long): Boolean {
    if (t1 <= 0L || t2 <= 0L) return true
    val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
    val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}

private fun formatDateHeader(millis: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = millis }
    if (now.get(Calendar.YEAR) == target.get(Calendar.YEAR)) {
        val diff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)
        if (diff == 0) return "Today"
        if (diff == 1) return "Yesterday"
    }
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
}

private fun formatChatListTime(millis: Long): String {
    if (millis <= 0L) return ""
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = millis }
    if (now.get(Calendar.YEAR) == target.get(Calendar.YEAR)) {
        val diff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)
        if (diff == 0) return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
        if (diff == 1) return "Yesterday"
    }
    return SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(millis))
}

private fun formatTimeOnly(millis: Long): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))

private data class ParsedReply(val replyId: String, val senderName: String, val preview: String, val body: String)

private fun replySnippet(m: DirectMessage): String {
    if (m.messageType == "IMAGE") {
        return when {
            m.imageData.startsWith("VIDEO|") || m.imageData.contains("|VIDEO|") -> "Video"
            m.imageData.startsWith("FILE|") || m.imageData.contains("|FILE|") -> "Document"
            else -> "Photo"
        }
    }
    val raw = parseReplyMessage(m.messageText)?.body ?: m.messageText
    return raw.replace("\n", " ").take(60).ifBlank { "Message" }
}

private fun parseReplyMessage(text: String): ParsedReply? {
    if (!text.startsWith("⟦REPLY|")) return null
    val end = text.indexOf("⟧\n")
    if (end == -1) return null
    val parts = text.substring(7, end).split("|", limit = 3)
    if (parts.size < 3) return null
    return ParsedReply(parts[0], parts[1], parts[2], text.substring(end + 2))
}
