package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.domain.model.BanRecord
import com.himanshu.ussadhk.ui.components.GradientButton
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.components.formatTimestamp
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkPurple
import com.himanshu.ussadhk.ui.theme.UssadhkSuccess
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens
import java.util.concurrent.TimeUnit

@Composable
fun BanAndAppealScreen(
    ban: BanRecord,
    serverTimeMillis: Long,
    hasSubmittedAppeal: Boolean,
    isBusy: Boolean,
    statusMessage: String?,
    onSubmitAppeal: (String) -> Unit,
    onRefreshStatus: () -> Unit,
    onSignOut: () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var showAppealForm by remember { mutableStateOf(false) }
    var appealText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = UssadhkOwnerRed.copy(alpha = 0.16f),
            shape = CircleShape,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = UssadhkOwnerRed, modifier = Modifier.size(34.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "You Are Banned",
            style = MaterialTheme.typography.headlineLarge,
            color = UssadhkOwnerRed,
            fontWeight = FontWeight.Bold
        )
        Text("Banned by Owner", color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))

        UssadhkCard {
            Column(Modifier.padding(16.dp)) {
                if (ban.reason.isNotBlank()) {
                    Text("Reason", color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                    Text(ban.reason, color = colors.textPrimary, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(10.dp))
                }
                Text("Banned On", color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                Text(formatTimestamp(ban.bannedAtMillis), color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                val remainingText = if (ban.permanent || ban.expiresAtMillis == null) {
                    "Permanent"
                } else {
                    val diff = (ban.expiresAtMillis - serverTimeMillis).coerceAtLeast(0L)
                    val days = TimeUnit.MILLISECONDS.toDays(diff)
                    val hrs = TimeUnit.MILLISECONDS.toHours(diff) % 24
                    val mins = TimeUnit.MILLISECONDS.toMinutes(diff) % 60
                    if (days > 0) "${days} Days ${hrs} Hours" else "${hrs} Hours ${mins} Minutes"
                }
                Text("Remaining Time", color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                Text(remainingText, color = UssadhkPurple, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(statusMessage, color = colors.brandAccentGreen, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(20.dp))

        if (hasSubmittedAppeal) {
            UssadhkCard {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "Appeal Submitted",
                        color = UssadhkSuccess,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Your appeal has been sent to the Owner. Only one appeal is permitted for this ban.",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else if (!showAppealForm) {
            GradientButton(
                text = "Appeal for Unban",
                onClick = { showAppealForm = true }
            )
        } else {
            OutlinedTextField(
                value = appealText,
                onValueChange = { if (it.length <= 500) appealText = it },
                label = { Text("Explain why you should be unbanned (${appealText.length}/500)") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            GradientButton(
                text = "Submit Appeal",
                enabled = !isBusy && appealText.trim().length >= 10,
                onClick = { onSubmitAppeal(appealText) }
            )
        }

        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onRefreshStatus,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Refresh Ban Status", color = colors.textPrimary)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign Out", color = colors.textSecondary)
        }
    }
}
