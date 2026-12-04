package com.himanshu.ussadhk.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.himanshu.ussadhk.R
import com.himanshu.ussadhk.ui.theme.UssadhkBlack
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkGrey
import com.himanshu.ussadhk.ui.theme.UssadhkPurple
import com.himanshu.ussadhk.ui.theme.UssadhkWhite
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val swooshProgress = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.86f) }
    var showTitle by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        swooshProgress.animateTo(1f, animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing))
        logoAlpha.animateTo(1f, animationSpec = tween(durationMillis = 650))
        logoScale.animateTo(1f, animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing))
        showTitle = true
        delay(950)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UssadhkBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sweep = 270f * swooshProgress.value
                    drawArc(
                        brush = Brush.sweepGradient(listOf(UssadhkPurple, UssadhkBlue, UssadhkPurple)),
                        startAngle = 140f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = 6f, cap = StrokeCap.Round),
                        alpha = 1f - (logoAlpha.value * 0.7f)
                    )
                    if (swooshProgress.value > 0.1f && logoAlpha.value < 0.9f) {
                        val t = swooshProgress.value
                        drawCircle(
                            color = UssadhkBlue,
                            radius = 6f,
                            center = Offset(size.width * (0.25f + 0.55f * t), size.height * (0.70f - 0.50f * t)),
                            alpha = 1f - logoAlpha.value
                        )
                    }
                }

                Image(
                    painter = painterResource(id = R.drawable.ussadhk_logo),
                    contentDescription = "USSADHK Official Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(164.dp)
                        .clip(CircleShape)
                        .graphicsLayer {
                            alpha = logoAlpha.value
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                        }
                )
            }

            Spacer(Modifier.height(20.dp))

            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 3 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "USSADHK",
                        color = UssadhkWhite,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Loading...",
                        color = UssadhkGrey,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
