package com.himanshu.ussadhk.core

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AvatarColorOption(val name: String, val color: Color)

object AppPreferences {
    private const val PREFS = "ussadhk_app_prefs"

    val AVATAR_COLORS = listOf(
        AvatarColorOption("Blue", Color(0xFF3B82F6)),
        AvatarColorOption("Green", Color(0xFF1DB954)),
        AvatarColorOption("White", Color(0xFFF8FAFC)),
        AvatarColorOption("Red", Color(0xFFEF4444)),
        AvatarColorOption("Orange", Color(0xFFF97316)),
        AvatarColorOption("Purple", Color(0xFF8B5CF6)),
        AvatarColorOption("Brown", Color(0xFF92552F))
    )

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled = _notificationsEnabled.asStateFlow()

    private val _avatarColorMap = MutableStateFlow(mapOf("" to "").filterKeys { false })
    val avatarColorMap = _avatarColorMap.asStateFlow()

    fun init(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _isDarkMode.value = p.getBoolean("dark_mode", false)
        _notificationsEnabled.value = p.getBoolean("notifications_enabled", true)
        val map = mutableMapOf("" to "")
        map.clear()
        p.all.forEach { (k, v) ->
            if (k.startsWith("avatar_color_") && v is String) {
                map[k.removePrefix("avatar_color_")] = v
            }
        }
        _avatarColorMap.value = map
    }

    fun setDarkMode(context: Context, dark: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("dark_mode", dark).apply()
        _isDarkMode.value = dark
    }

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("notifications_enabled", enabled).apply()
        _notificationsEnabled.value = enabled
    }

    fun setAvatarColor(context: Context, uid: String, colorName: String) {
        if (uid.isBlank()) return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("avatar_color_$uid", colorName).apply()
        _avatarColorMap.value = _avatarColorMap.value + (uid to colorName)
    }

    fun resolveAvatarColor(uid: String, fallback: Color): Color {
        val name = _avatarColorMap.value[uid] ?: return fallback
        return AVATAR_COLORS.firstOrNull { it.name.equals(name, ignoreCase = true) }?.color ?: fallback
    }
}
