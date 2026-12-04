package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.core.NearbyPeerInfo
import com.himanshu.ussadhk.domain.model.DirectChat
import com.himanshu.ussadhk.domain.model.DmRecipient
import com.himanshu.ussadhk.domain.model.UserAccount
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkSuccess
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens

@Composable
fun OfflineChatScreen(
    currentUser: UserAccount,
    chats: List<DirectChat>,
    isOfflineRunning: Boolean,
    isScanningNearby: Boolean,
    nearbyPeers: List<NearbyPeerInfo>,
    connectedPeerUids: Set<String>,
    blockedUids: Set<String>,
    onStartOffline: () -> Unit,
    onStopOffline: () -> Unit,
    onToggleScanning: (Boolean) -> Unit,
    onBlockPeer: (String) -> Unit,
    onUnblockPeer: (String) -> Unit,
    onStatusMessage: (String) -> Unit,
    onOpenChat: (chatId: String, recipient: DmRecipient) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    LaunchedEffect(Unit) {
        if (!isOfflineRunning) onStartOffline()
        onToggleScanning(true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OfflineModeControlBar(
                isOfflineRunning = isOfflineRunning,
                connectedCount = connectedPeerUids.size,
                onStartOffline = onStartOffline,
                onStopOffline = onStopOffline,
                onStatusMessage = onStatusMessage
            )
        }
        item {
            UssadhkCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Offline Chat • Zero Internet & No Unique ID Needed",
                        color = UssadhkSuccess,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Nearby USSADHK users appear automatically below. Tap any user to chat offline or block them.",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
        if (nearbyPeers.isEmpty()) {
            item {
                UssadhkCard {
                    Text(
                        "Scanning for nearby USSADHK phones via Bluetooth & Wi-Fi Direct...",
                        color = colors.textSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
        items(nearbyPeers, key = { "offline_peer_${it.uid}" }) { peer ->
            val isBlocked = peer.uid in blockedUids
            UssadhkCard(
                onClick = if (!isBlocked) {
                    {
                        val participants = listOf(currentUser.uid, peer.uid).sorted()
                        val chatId = "${participants[0]}_${participants[1]}"
                        onOpenChat(
                            chatId,
                            DmRecipient(
                                uid = peer.uid,
                                displayName = peer.displayName,
                                permanentId = "",
                                role = UserRole.NORMAL_USER,
                                verified = false
                            )
                        )
                    }
                } else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(peer.displayName, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            when {
                                isBlocked -> "Blocked"
                                peer.isConnected -> "Connected • Tap to Message"
                                else -> "Nearby • Tap to Connect"
                            },
                            color = if (isBlocked) UssadhkOwnerRed else UssadhkSuccess,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    TextButton(
                        onClick = {
                            if (isBlocked) onUnblockPeer(peer.uid) else onBlockPeer(peer.uid)
                        }
                    ) {
                        Text(
                            if (isBlocked) "Unblock" else "Block",
                            color = if (isBlocked) UssadhkBlue else UssadhkOwnerRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
