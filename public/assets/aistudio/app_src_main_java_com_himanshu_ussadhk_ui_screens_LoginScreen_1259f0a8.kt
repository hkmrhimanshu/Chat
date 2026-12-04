package com.himanshu.ussadhk.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.himanshu.ussadhk.R
import com.himanshu.ussadhk.ui.theme.UssadhkBlack
import com.himanshu.ussadhk.ui.theme.UssadhkGrey
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkWhite

@Composable
fun LoginScreen(
    isBusy: Boolean,
    errorMessage: String?,
    onGoogleSignInClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UssadhkBlack)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ussadhk_logo),
            contentDescription = "USSADHK Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(136.dp)
                .clip(CircleShape)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "USSADHK",
            color = UssadhkWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Welcome to USSADHK",
            style = MaterialTheme.typography.headlineMedium,
            color = UssadhkWhite
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Sign in to continue",
            style = MaterialTheme.typography.bodyMedium,
            color = UssadhkGrey,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))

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
            colors = ButtonDefaults.buttonColors(containerColor = UssadhkWhite),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    color = UssadhkBlack,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = "Continue with Google",
                    color = UssadhkBlack,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Secure sign-in with Google",
            color = UssadhkGrey,
            style = MaterialTheme.typography.labelMedium
        )
    }
}
