package com.himanshu.ussadhk.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.text.HtmlCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.himanshu.ussadhk.MainActivity
import com.himanshu.ussadhk.R
import com.himanshu.ussadhk.core.AppConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NotificationHelper {
    const val CHANNEL_BROADCASTS = "ussadhk_broadcasts"
    const val CHANNEL_POLLS = "ussadhk_polls"
    const val CHANNEL_ACCOUNT = "ussadhk_account"
    const val EXTRA_NAV_TYPE = "nav_type"
    const val EXTRA_TARGET_ID = "target_id"

    @Volatile
    var activeDmChatId: String? = null

    private const val PREFS_UNREAD = "ussadhk_unread_dm"
    private val _unreadCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val unreadCounts: StateFlow<Map<String, Int>> = _unreadCounts.asStateFlow()

    fun loadUnreadCounts(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_UNREAD, Context.MODE_PRIVATE)
        val map = mutableMapOf<String, Int>()
        prefs.all.forEach { (k, v) -> if (v is Int && v > 0) map[k] = v }
        _unreadCounts.value = map
    }

    fun incrementUnread(context: Context, chatId: String): Int {
        if (chatId.isBlank()) return 1
        val prefs = context.getSharedPreferences(PREFS_UNREAD, Context.MODE_PRIVATE)
        val next = prefs.getInt(chatId, 0) + 1
        prefs.edit().putInt(chatId, next).apply()
        _unreadCounts.value = _unreadCounts.value + (chatId to next)
        return next
    }

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_BROADCASTS,
                    context.getString(R.string.channel_broadcasts_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = context.getString(R.string.channel_broadcasts_desc) },
                NotificationChannel(
                    CHANNEL_POLLS,
                    context.getString(R.string.channel_polls_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = context.getString(R.string.channel_polls_desc) },
                NotificationChannel(
                    CHANNEL_ACCOUNT,
                    context.getString(R.string.channel_account_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = context.getString(R.string.channel_account_desc) }
            )
            nm.createNotificationChannels(channels)
        }
    }

    fun subscribeDefaultTopics() {
        FirebaseMessaging.getInstance().subscribeToTopic(AppConfig.ALL_DEPTS_TOPIC)
    }

    fun syncDepartmentTopics(
        isOwner: Boolean,
        userDepartmentId: String,
        allDepartmentIds: List<String>
    ) {
        val fcm = FirebaseMessaging.getInstance()
        fcm.unsubscribeFromTopic("ussadhk_broadcasts")
        fcm.unsubscribeFromTopic("ussadhk_polls")
        if (isOwner) {
            fcm.unsubscribeFromTopic(AppConfig.ALL_DEPTS_TOPIC)
            allDepartmentIds.forEach { deptId ->
                fcm.unsubscribeFromTopic("${AppConfig.DEPT_TOPIC_PREFIX}$deptId")
            }
            return
        }
        fcm.subscribeToTopic(AppConfig.ALL_DEPTS_TOPIC)
        if (userDepartmentId.isNotBlank()) {
            fcm.subscribeToTopic("${AppConfig.DEPT_TOPIC_PREFIX}$userDepartmentId")
        }
        allDepartmentIds.filter { it != userDepartmentId }.forEach { otherId ->
            fcm.unsubscribeFromTopic("${AppConfig.DEPT_TOPIC_PREFIX}$otherId")
        }
    }

    fun clearDirectMessageNotifications(context: Context, chatId: String) {
        if (chatId.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS_UNREAD, Context.MODE_PRIVATE)
        prefs.edit().remove(chatId).apply()
        _unreadCounts.value = _unreadCounts.value - chatId
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val targetTag = "dm_$chatId"
        nm.activeNotifications.forEach { sbn ->
            if (sbn.tag == targetTag) {
                nm.cancel(sbn.tag, sbn.id)
            }
        }
    }

    fun showNotification(
        context: Context,
        channelId: String,
        title: String,
        body: String,
        senderRole: String = "",
        verified: Boolean = false,
        navType: String,
        targetId: String?,
        dedupKey: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_TYPE, navType)
            putExtra(EXTRA_TARGET_ID, targetId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            dedupKey.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val effectiveBody = if (navType == "DIRECT_MESSAGE" && !targetId.isNullOrBlank()) {
            val cnt = incrementUnread(context, targetId)
            when {
                cnt <= 1 -> "You received a personal message"
                cnt > 99 -> "You received 99+ personal messages"
                else -> "You received $cnt personal messages"
            }
        } else body

        val isVerifiedUser = verified && !senderRole.equals("OWNER", ignoreCase = true)
        if (isVerifiedUser) {
            val customView = RemoteViews(context.packageName, R.layout.notification_verified_admin).apply {
                setTextViewText(R.id.notif_title, title)
                setTextColor(R.id.notif_title, android.graphics.Color.parseColor("#168BFF"))
                setTextViewText(R.id.notif_body, effectiveBody)
                setImageViewResource(R.id.notif_verified_badge, R.drawable.ic_verified_badge)
            }
            builder
                .setContentTitle(title)
                .setContentText(effectiveBody)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setCustomContentView(customView)
                .setCustomBigContentView(customView)
        } else {
            val formattedTitle: CharSequence = if (senderRole.equals("OWNER", ignoreCase = true) && navType == "BROADCAST") {
                HtmlCompat.fromHtml(
                    "<font color='#FF4D4F'><b>Message by Owner</b></font>",
                    HtmlCompat.FROM_HTML_MODE_LEGACY
                )
            } else {
                title
            }
            builder
                .setContentTitle(formattedTitle)
                .setContentText(effectiveBody)
                .setStyle(NotificationCompat.BigTextStyle().bigText(effectiveBody))
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notifId = dedupKey.hashCode()
        if (navType == "DIRECT_MESSAGE" && !targetId.isNullOrBlank()) {
            nm.notify("dm_$targetId", ("dm_$targetId").hashCode(), builder.build())
        } else {
            nm.notify(notifId, builder.build())
        }
    }
}
