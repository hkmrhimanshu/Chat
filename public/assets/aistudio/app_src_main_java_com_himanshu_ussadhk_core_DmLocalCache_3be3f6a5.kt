package com.himanshu.ussadhk.core

import android.content.Context
import com.himanshu.ussadhk.domain.model.DirectChat
import com.himanshu.ussadhk.domain.model.DirectMessage
import com.himanshu.ussadhk.domain.model.UserRole
import org.json.JSONArray
import org.json.JSONObject

data class PendingOutboxItem(
    val tempId: String,
    val targetUid: String,
    val chatId: String,
    val messageType: String,
    val messageText: String,
    val imageData: String,
    val createdAtMillis: Long
)

data class PendingBlockSyncItem(
    val chatId: String,
    val peerUid: String,
    val blocked: Boolean
)

data class SavedMessageItem(val id: String, val chatId: String, val senderName: String, val messageText: String, val createdAtMillis: Long, val savedAtMillis: Long)

object DmLocalCache {
    private const val DAY_MILLIS = 24 * 60 * 60 * 1000L

    private fun prefs(context: Context, myUid: String) =
        context.getSharedPreferences("ussadhk_dm_cache_$myUid", Context.MODE_PRIVATE)

    fun loadMessages(context: Context, myUid: String, chatId: String): List<DirectMessage> {
        if (myUid.isBlank() || chatId.isBlank()) return emptyList()
        val stored = prefs(context, myUid).getString("chat_$chatId", null) ?: return emptyList()
        val raw = E2eeCrypto.decryptLocal(context, myUid, stored) ?: return emptyList()
        val now = System.currentTimeMillis()
        return try {
            val arr = JSONArray(raw)
            val result = ArrayList<DirectMessage>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val createdAt = obj.optLong("createdAtMillis", 0L)
                val expiresAt = obj.optLong("expiresAtMillis", 0L)
                if ((expiresAt > 0L && expiresAt <= now) || (createdAt > 0L && now - createdAt >= DAY_MILLIS)) {
                    continue
                }
                val viewed = obj.optBoolean("viewed", false)
                val delivered = obj.optBoolean("delivered", false)
                val read = obj.optBoolean("read", false)
                result.add(
                    DirectMessage(
                        id = obj.optString("id", ""),
                        senderUid = obj.optString("senderUid", ""),
                        messageType = obj.optString("messageType", "TEXT"),
                        messageText = obj.optString("messageText", ""),
                        imageData = if (viewed) "" else obj.optString("imageData", ""),
                        isEncrypted = obj.optBoolean("isEncrypted", false),
                        viewed = viewed,
                        delivered = delivered,
                        read = read,
                        createdAtMillis = createdAt,
                        expiresAtMillis = expiresAt
                    )
                )
            }
            // Migrate legacy plaintext cache on successful parse.
            if (!stored.startsWith("LOCALENC:")) {
                prefs(context, myUid).edit().putString("chat_$chatId", E2eeCrypto.encryptLocal(context, myUid, raw)).apply()
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveMessages(context: Context, myUid: String, chatId: String, messages: List<DirectMessage>) {
        if (myUid.isBlank() || chatId.isBlank()) return
        val now = System.currentTimeMillis()
        val arr = JSONArray()
        messages.forEach { msg ->
            if ((msg.expiresAtMillis > 0L && msg.expiresAtMillis <= now) ||
                (msg.createdAtMillis > 0L && now - msg.createdAtMillis >= DAY_MILLIS)
            ) {
                return@forEach
            }
            val obj = JSONObject().apply {
                put("id", msg.id)
                put("senderUid", msg.senderUid)
                put("messageType", msg.messageType)
                put("messageText", msg.messageText)
                val safeImg = if (!msg.viewed && msg.imageData.length <= 450_000) msg.imageData else ""
                put("imageData", safeImg)
                put("isEncrypted", msg.isEncrypted)
                put("viewed", msg.viewed)
                put("delivered", msg.delivered)
                put("read", msg.read)
                put("createdAtMillis", msg.createdAtMillis)
                put("expiresAtMillis", msg.expiresAtMillis)
            }
            arr.put(obj)
        }
        prefs(context, myUid).edit().putString("chat_$chatId", E2eeCrypto.encryptLocal(context, myUid, arr.toString())).apply()
    }

    fun mergeServerMessages(
        context: Context,
        myUid: String,
        chatId: String,
        serverMessages: List<DirectMessage>
    ): List<DirectMessage> {
        val local = loadMessages(context, myUid, chatId)
        val offlineOnly = local.filter { it.id.startsWith("offline_") }
        val serverIds = serverMessages.map { it.id }.toSet()
        val merged = (serverMessages + offlineOnly.filterNot { it.id in serverIds })
            .sortedBy { it.createdAtMillis }
        saveMessages(context, myUid, chatId, merged)
        return merged
    }

    fun appendMessage(context: Context, myUid: String, chatId: String, message: DirectMessage): List<DirectMessage> {
        val current = loadMessages(context, myUid, chatId)
        if (current.any { it.id == message.id }) return current
        val updated = (current + message).sortedBy { it.createdAtMillis }
        saveMessages(context, myUid, chatId, updated)
        return updated
    }

    fun markPhotoViewed(context: Context, myUid: String, chatId: String, msgId: String) {
        if (myUid.isBlank() || chatId.isBlank() || msgId.isBlank()) return
        val current = loadMessages(context, myUid, chatId)
        if (current.isEmpty()) return
        val updated = current.map { msg ->
            if (msg.id == msgId) msg.copy(viewed = true, imageData = "") else msg
        }
        saveMessages(context, myUid, chatId, updated)
    }

    fun deleteChat(context: Context, myUid: String, chatId: String) {
        if (myUid.isBlank() || chatId.isBlank()) return
        prefs(context, myUid).edit().remove("chat_$chatId").apply()
        val offlineChats = loadOfflineChats(context, myUid).filterNot { it.id == chatId }
        saveOfflineChats(context, myUid, offlineChats)
    }

    // Local Recent Chats for offline-created conversations
    fun saveOfflineChatMeta(
        context: Context,
        myUid: String,
        chatId: String,
        peerUid: String,
        peerName: String,
        peerPid: String,
        lastPreview: String,
        lastUpdatedAtMillis: Long
    ) {
        if (myUid.isBlank() || chatId.isBlank() || peerUid.isBlank()) return
        val existing = loadOfflineChats(context, myUid).filterNot { it.id == chatId }
        val chat = DirectChat(
            id = chatId,
            participants = listOf(myUid, peerUid).sorted(),
            participantNames = mapOf(peerUid to peerName),
            participantIds = mapOf(peerUid to peerPid),
            participantRoles = mapOf(peerUid to UserRole.NORMAL_USER.name),
            lastMessagePreview = lastPreview,
            lastUpdatedAtMillis = lastUpdatedAtMillis
        )
        saveOfflineChats(context, myUid, listOf(chat) + existing)
    }

    fun loadOfflineChats(context: Context, myUid: String): List<DirectChat> {
        if (myUid.isBlank()) return emptyList()
        val stored = prefs(context, myUid).getString("offline_chats", null) ?: return emptyList()
        val raw = E2eeCrypto.decryptLocal(context, myUid, stored) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<DirectChat>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val pUid = o.optString("peerUid", "")
                val pName = o.optString("peerName", "User")
                val pPid = o.optString("peerPid", "")
                list.add(
                    DirectChat(
                        id = o.optString("id", ""),
                        participants = listOf(myUid, pUid).sorted(),
                        participantNames = mapOf(pUid to pName),
                        participantIds = mapOf(pUid to pPid),
                        participantRoles = mapOf(pUid to UserRole.NORMAL_USER.name),
                        lastMessagePreview = o.optString("lastMessagePreview", ""),
                        lastUpdatedAtMillis = o.optLong("lastUpdatedAtMillis", 0L)
                    )
                )
            }
            if (!stored.startsWith("LOCALENC:")) {
                prefs(context, myUid).edit().putString("offline_chats", E2eeCrypto.encryptLocal(context, myUid, raw)).apply()
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveOfflineChats(context: Context, myUid: String, chats: List<DirectChat>) {
        val arr = JSONArray()
        chats.forEach { c ->
            val pUid = c.participants.firstOrNull { it != myUid } ?: ""
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("peerUid", pUid)
                    put("peerName", c.participantNames[pUid] ?: "User")
                    put("peerPid", c.participantIds[pUid] ?: "")
                    put("lastMessagePreview", c.lastMessagePreview)
                    put("lastUpdatedAtMillis", c.lastUpdatedAtMillis)
                }
            )
        }
        prefs(context, myUid).edit().putString("offline_chats", E2eeCrypto.encryptLocal(context, myUid, arr.toString())).apply()
    }

    // Local + Syncable Block List
    fun setBlocked(context: Context, myUid: String, peerUid: String, blocked: Boolean) {
        if (myUid.isBlank() || peerUid.isBlank()) return
        val current = loadBlockedUids(context, myUid).toMutableSet()
        if (blocked) current.add(peerUid) else current.remove(peerUid)
        prefs(context, myUid).edit().putStringSet("blocked_uids", current).apply()
    }

    fun loadBlockedUids(context: Context, myUid: String): Set<String> {
        if (myUid.isBlank()) return emptySet()
        return prefs(context, myUid).getStringSet("blocked_uids", emptySet())?.toSet() ?: emptySet()
    }

    fun enqueueBlockSync(context: Context, myUid: String, item: PendingBlockSyncItem) {
        if (myUid.isBlank()) return
        val list = loadPendingBlockSyncs(context, myUid).filterNot { it.chatId == item.chatId } + item
        savePendingBlockSyncs(context, myUid, list)
    }

    fun loadPendingBlockSyncs(context: Context, myUid: String): List<PendingBlockSyncItem> {
        if (myUid.isBlank()) return emptyList()
        val raw = prefs(context, myUid).getString("pending_block_syncs", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<PendingBlockSyncItem>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    PendingBlockSyncItem(
                        chatId = o.optString("chatId", ""),
                        peerUid = o.optString("peerUid", ""),
                        blocked = o.optBoolean("blocked", false)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun removePendingBlockSync(context: Context, myUid: String, chatId: String) {
        if (myUid.isBlank()) return
        val updated = loadPendingBlockSyncs(context, myUid).filterNot { it.chatId == chatId }
        savePendingBlockSyncs(context, myUid, updated)
    }

    private fun savePendingBlockSyncs(context: Context, myUid: String, list: List<PendingBlockSyncItem>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("chatId", item.chatId)
                    put("peerUid", item.peerUid)
                    put("blocked", item.blocked)
                }
            )
        }
        prefs(context, myUid).edit().putString("pending_block_syncs", arr.toString()).apply()
    }

    // Pending Outbox Queue
    fun enqueueOutbox(context: Context, myUid: String, item: PendingOutboxItem) {
        if (myUid.isBlank()) return
        val list = loadOutbox(context, myUid).filterNot { it.tempId == item.tempId } + item
        saveOutbox(context, myUid, list)
    }

    fun loadOutbox(context: Context, myUid: String): List<PendingOutboxItem> {
        if (myUid.isBlank()) return emptyList()
        val stored = prefs(context, myUid).getString("pending_outbox", null) ?: return emptyList()
        val raw = E2eeCrypto.decryptLocal(context, myUid, stored) ?: return emptyList()
        val now = System.currentTimeMillis()
        return try {
            val arr = JSONArray(raw)
            val result = ArrayList<PendingOutboxItem>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val created = o.optLong("createdAtMillis", 0L)
                if (created > 0L && now - created >= DAY_MILLIS) continue
                result.add(
                    PendingOutboxItem(
                        tempId = o.optString("tempId", ""),
                        targetUid = o.optString("targetUid", ""),
                        chatId = o.optString("chatId", ""),
                        messageType = o.optString("messageType", "TEXT"),
                        messageText = o.optString("messageText", ""),
                        imageData = o.optString("imageData", ""),
                        createdAtMillis = created
                    )
                )
            }
            if (!stored.startsWith("LOCALENC:")) {
                prefs(context, myUid).edit().putString("pending_outbox", E2eeCrypto.encryptLocal(context, myUid, raw)).apply()
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun removeOutbox(context: Context, myUid: String, tempId: String) {
        if (myUid.isBlank()) return
        val updated = loadOutbox(context, myUid).filterNot { it.tempId == tempId }
        saveOutbox(context, myUid, updated)
    }

    private fun saveOutbox(context: Context, myUid: String, list: List<PendingOutboxItem>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("tempId", item.tempId)
                    put("targetUid", item.targetUid)
                    put("chatId", item.chatId)
                    put("messageType", item.messageType)
                    put("messageText", item.messageText)
                    put("imageData", item.imageData)
                    put("createdAtMillis", item.createdAtMillis)
                }
            )
        }
        prefs(context, myUid).edit().putString("pending_outbox", E2eeCrypto.encryptLocal(context, myUid, arr.toString())).apply()
    }

    private fun savedPrefs(context: Context, myUid: String) = context.getSharedPreferences("ussadhk_saved_vault_$myUid", Context.MODE_PRIVATE)
    fun loadSavedMessages(context: Context, myUid: String): List<SavedMessageItem> {
        if (myUid.isBlank()) return emptyList()
        val stored = savedPrefs(context, myUid).getString("saved_list", null) ?: return emptyList()
        val raw = E2eeCrypto.decryptLocal(context, myUid, stored) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SavedMessageItem(o.optString("id"), o.optString("chatId"), o.optString("senderName", "User"), o.optString("messageText"), o.optLong("createdAtMillis"), o.optLong("savedAtMillis"))
            }.sortedByDescending { it.savedAtMillis }
        }.getOrDefault(emptyList())
    }
    fun saveMessageLocally(context: Context, myUid: String, item: SavedMessageItem): List<SavedMessageItem> {
        if (myUid.isBlank() || item.id.isBlank()) return emptyList()
        val upd = listOf(item) + loadSavedMessages(context, myUid).filterNot { it.id == item.id }
        val arr = JSONArray()
        upd.forEach { x -> arr.put(JSONObject().apply { put("id", x.id); put("chatId", x.chatId); put("senderName", x.senderName); put("messageText", x.messageText); put("createdAtMillis", x.createdAtMillis); put("savedAtMillis", x.savedAtMillis) }) }
        savedPrefs(context, myUid).edit().putString("saved_list", E2eeCrypto.encryptLocal(context, myUid, arr.toString())).apply()
        return upd
    }
    fun removeSavedMessage(context: Context, myUid: String, msgId: String): List<SavedMessageItem> {
        if (myUid.isBlank()) return emptyList()
        val upd = loadSavedMessages(context, myUid).filterNot { it.id == msgId }
        val arr = JSONArray()
        upd.forEach { x -> arr.put(JSONObject().apply { put("id", x.id); put("chatId", x.chatId); put("senderName", x.senderName); put("messageText", x.messageText); put("createdAtMillis", x.createdAtMillis); put("savedAtMillis", x.savedAtMillis) }) }
        savedPrefs(context, myUid).edit().putString("saved_list", E2eeCrypto.encryptLocal(context, myUid, arr.toString())).apply()
        return upd
    }
}
