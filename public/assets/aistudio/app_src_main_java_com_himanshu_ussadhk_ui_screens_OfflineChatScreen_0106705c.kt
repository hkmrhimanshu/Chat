package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.core.NearbyPeerInfo
import com.himanshu.ussadhk.domain.model.*
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.theme.*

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
                        color = UssadhkGrey,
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
                        color = UssadhkGrey,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
        items(nearbyPeers, key = { "offline_peer_${it.uid}" }) { peer ->
            val isBlocked = peer.uid in blockedUids
            UssadhkCard(
                modifier = Modifier.clickable(enabled = !isBlocked) {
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
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(peer.displayName, color = UssadhkWhite, fontWeight = FontWeight.Bold)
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
