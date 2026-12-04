package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.himanshu.ussadhk.ui.components.BrandLogoVariant
import com.himanshu.ussadhk.ui.components.UssadhkBrandLogo
import com.himanshu.ussadhk.ui.theme.UssadhkBrandGreen
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens

@Composable
fun LoginScreen(
    isBusy: Boolean,
    errorMessage: String?,
    onGoogleSignInClick: () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .systemBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        UssadhkBrandLogo(
            variant = BrandLogoVariant.LOCK_BUBBLE,
            size = 96.dp
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "USSADHK",
            color = colors.brandTitleGreen,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Welcome to USSADHK",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Sign in to continue private encrypted messaging",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(30.dp))

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = UssadhkOwnerRed,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Button(
            onClick = onGoogleSignInClick,
            enabled = !isBusy,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UssadhkBrandGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("google_sign_in_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = "Continue with Google",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Secure sign-in with Google",
            color = colors.textSecondary,
            style = MaterialTheme.typography.labelMedium
        )
    }
}
