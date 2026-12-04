package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.ui.components.BrandLogoVariant
import com.himanshu.ussadhk.ui.components.GradientButton
import com.himanshu.ussadhk.ui.components.UssadhkBrandLogo
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens

@Composable
fun RoleSelectionScreen(
    departments: List<Department> = emptyList(),
    isBusy: Boolean,
    errorMessage: String?,
    onStartWithName: (displayName: String, termsAccepted: Boolean, privacyAccepted: Boolean, marketingAccepted: Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var displayName by remember { mutableStateOf("") }
    var acceptedPolicies by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .systemBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        UssadhkCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                UssadhkBrandLogo(
                    variant = BrandLogoVariant.LOCK_BUBBLE,
                    size = 64.dp
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Welcome to USSADHK",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Enter your name to start messaging",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { if (it.length <= 40) displayName = it },
                    label = { Text("Your Name") },
                    placeholder = { Text("Enter your name...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = acceptedPolicies,
                        onCheckedChange = { acceptedPolicies = it }
                    )
                    Text(
                        text = "I accept the Terms of Service & Privacy Policy",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = UssadhkOwnerRed,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(16.dp))
                GradientButton(
                    text = if (isBusy) "Starting..." else "Start",
                    enabled = !isBusy && displayName.trim().length >= 2 && acceptedPolicies,
                    onClick = {
                        onStartWithName(displayName.trim(), acceptedPolicies, acceptedPolicies, false)
                    }
                )

                Spacer(Modifier.height(10.dp))
                TextButton(onClick = onSignOut, enabled = !isBusy) {
                    Text("Sign Out", color = colors.textSecondary)
                }
            }
        }
    }
}
