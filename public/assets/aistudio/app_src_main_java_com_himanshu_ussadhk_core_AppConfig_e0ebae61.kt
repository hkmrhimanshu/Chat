package com.himanshu.ussadhk.core

import com.himanshu.ussadhk.BuildConfig

object AppConfig {
    const val APP_NAME = "USSADHK"
    val APP_VERSION: String get() = com.himanshu.ussadhk.BuildConfig.VERSION_NAME
    const val POLICY_VERSION = "1.0"
    val PRIVACY_POLICY_URL: String get() = "${BuildConfig.ADMIN_SERVER_URL}/privacy"
    val TERMS_URL: String get() = "${BuildConfig.ADMIN_SERVER_URL}/terms"
    val DELETE_ACCOUNT_URL: String get() = "${BuildConfig.ADMIN_SERVER_URL}/delete-account"
    const val PACKAGE_NAME = "com.himanshu.ussadhk"
    const val OWNER_GMAIL = "hkmr.himanshu@gmail.com"
    const val FIREBASE_PROJECT_ID = "broadcast-app-l"
    const val ALL_DEPTS_TOPIC = "ussadhk_all_depts"
    const val DEPT_TOPIC_PREFIX = "ussadhk_dept_"
    const val DEFAULT_DEPT_ID = "dept_1"

    fun isUpdateNewer(currentVersion: String, latestVersion: String): Boolean {
        val curParts = currentVersion.trim().removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val latParts = latestVersion.trim().removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        if (latestVersion.isBlank()) return false
        val maxLen = maxOf(curParts.size, latParts.size)
        for (i in 0 until maxLen) {
            val c = curParts.getOrElse(i) { 0 }
            val l = latParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}
