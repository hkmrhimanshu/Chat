package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.R
import com.himanshu.ussadhk.domain.model.Department
import com.himanshu.ussadhk.ui.components.GradientButton
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.theme.*

@Composable
fun RoleSelectionScreen(
    departments: List<Department> = emptyList(),
    isBusy: Boolean,
    errorMessage: String?,
    onStartWithName: (displayName: String, termsAccepted: Boolean, privacyAccepted: Boolean, marketingAccepted: Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember { mutableStateOf("") }
    var acceptedPolicies by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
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
                Image(
                    painter = painterResource(id = R.drawable.ussadhk_logo),
                    contentDescription = "USSADHK",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Welcome to USSADHK",
                    color = UssadhkWhite,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Enter your name to start messaging",
                    color = UssadhkGrey,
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
                        color = UssadhkGrey,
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
                    Text("Sign Out", color = UssadhkGrey)
                }
            }
        }
    }
}
