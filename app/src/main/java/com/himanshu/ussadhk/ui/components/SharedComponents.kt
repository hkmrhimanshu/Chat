package com.himanshu.ussadhk.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.himanshu.ussadhk.R
import com.himanshu.ussadhk.core.AppPreferences
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkBrandDarkGreen
import com.himanshu.ussadhk.ui.theme.UssadhkBrandGreen
import com.himanshu.ussadhk.ui.theme.UssadhkBrightGreen
import com.himanshu.ussadhk.ui.theme.UssadhkOnlineGreen
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkPurple
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

val UssadhkGradient = Brush.horizontalGradient(listOf(UssadhkBrandGreen, UssadhkBrandDarkGreen))

enum class BrandLogoVariant {
    LOCK_BUBBLE,
    SHIELD_BUBBLE,
    DOTS_OUTLINE
}

@Composable
fun UssadhkBrandLogo(
    @Suppress("UNUSED_PARAMETER") variant: BrandLogoVariant = BrandLogoVariant.LOCK_BUBBLE,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.ussadhk_logo),
        contentDescription = "USSADHK",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
    )
}

@Composable
fun UssadhkCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    val cardMod = modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    Card(
        modifier = cardMod,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 1.dp)
    ) {
        content()
    }
}

@Composable
fun GradientButton(
    text: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    val disabledBg = colors.cardBorder
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = disabledBg
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (enabled) UssadhkGradient
                else Brush.horizontalGradient(listOf(disabledBg, disabledBg))
            )
    ) {
        Text(
            text = text,
            color = if (enabled) Color.White else colors.textSecondary,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun RoleAvatarBadge(
    role: UserRole,
    sizeDp: Int = 46,
    colorKey: String = "",
    showOnlineDot: Boolean = false,
    ringBorder: Boolean = false
) {
    val palette = listOf(
        Color(0xFF3B82F6), // Blue
        Color(0xFF1DB954), // Green
        Color(0xFFEF4444), // Red
        Color(0xFF8B5CF6), // Purple
        Color(0xFFF97316), // Orange
        Color(0xFF92552F), // Brown
        Color(0xFFE2E8F0)  // Light Silver
    )
    val defaultTint = when (role) {
        UserRole.OWNER -> Color(0xFF109D2B)
        else -> palette[((if (colorKey.isNotBlank()) colorKey else role.name).hashCode() and 0x7FFFFFFF) % palette.size]
    }
    val tint = if (colorKey.isNotBlank()) AppPreferences.resolveAvatarColor(colorKey, defaultTint) else defaultTint
    val isWhiteAvatar = tint == Color(0xFFF8FAFC) || tint == Color(0xFFF1F5F9) || tint == Color(0xFFE2E8F0)

    Box(modifier = Modifier.size(sizeDp.dp)) {
        Surface(
            color = tint,
            shape = CircleShape,
            border = when {
                ringBorder -> BorderStroke(2.5.dp, Color.White)
                isWhiteAvatar -> BorderStroke(1.dp, Color(0xFFCBD5E1))
                else -> null
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = if (isWhiteAvatar) Color(0xFF94A3B8) else Color.White,
                    modifier = Modifier.size((sizeDp * 0.58f).dp)
                )
            }
        }
        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((sizeDp * 0.28f).coerceAtLeast(11f).dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(UssadhkOnlineGreen)
            )
        }
    }
}

@Composable
fun RolePill(label: String, isOwner: Boolean = false, isAdmin: Boolean = false) {
    val bg = when {
        isOwner -> UssadhkBrandGreen
        isAdmin -> UssadhkPurple.copy(alpha = 0.16f)
        else -> UssadhkBlue.copy(alpha = 0.14f)
    }
    val fg = when {
        isOwner -> Color.White
        isAdmin -> UssadhkPurple
        else -> UssadhkBlue
    }
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = UssadhkThemeTokens.colors
    Surface(
        color = if (selected) colors.navActivePillBg else colors.cardBg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (selected) colors.brandAccentGreen else colors.cardBorder),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) colors.navActiveContent else colors.textSecondary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun AdminSenderHeader(
    displayName: String,
    permanentId: String,
    verified: Boolean,
    timestampMillis: Long,
    onSenderClick: (() -> Unit)? = null
) {
    val colors = UssadhkThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onSenderClick != null) Modifier.clickable { onSenderClick() } else Modifier),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = displayName,
                    color = if (verified) UssadhkBlue else colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (verified) FontWeight.Bold else FontWeight.SemiBold
                )
                if (verified) {
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "Verified Admin",
                        tint = UssadhkBlue,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            if (permanentId.isNotBlank()) {
                Text(
                    text = permanentId,
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Text(
            text = formatTimestamp(timestampMillis),
            color = colors.textSecondary,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
fun OwnerSenderHeader(
    timestampMillis: Long,
    onSenderClick: (() -> Unit)? = null
) {
    val colors = UssadhkThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onSenderClick != null) Modifier.clickable { onSenderClick() } else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Message by Owner",
            color = UssadhkOwnerRed,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = formatTimestamp(timestampMillis),
            color = colors.textSecondary,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
fun DoodleWallpaperBackground(modifier: Modifier = Modifier) {
    val colors = UssadhkThemeTokens.colors
    val bg = colors.wallpaperBg
    val strokeColor = colors.wallpaperDoodle
    Canvas(modifier = modifier.background(bg)) {
        val step = 88.dp.toPx()
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * step + if (r % 2 == 0) 20.dp.toPx() else 52.dp.toPx()
                val cy = r * step + 26.dp.toPx()
                when ((r * 5 + c * 3) % 5) {
                    0 -> {
                        // Speech bubble
                        drawRoundRect(
                            color = strokeColor,
                            topLeft = Offset(cx - 12.dp.toPx(), cy - 9.dp.toPx()),
                            size = Size(24.dp.toPx(), 17.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                            style = stroke
                        )
                    }
                    1 -> {
                        // Smiley face
                        drawCircle(strokeColor, radius = 9.dp.toPx(), center = Offset(cx, cy), style = stroke)
                        drawCircle(strokeColor, radius = 1.4.dp.toPx(), center = Offset(cx - 3.dp.toPx(), cy - 2.dp.toPx()))
                        drawCircle(strokeColor, radius = 1.4.dp.toPx(), center = Offset(cx + 3.dp.toPx(), cy - 2.dp.toPx()))
                        drawArc(
                            color = strokeColor,
                            startAngle = 20f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(cx - 4.5.dp.toPx(), cy - 2.dp.toPx()),
                            size = Size(9.dp.toPx(), 7.dp.toPx()),
                            style = stroke
                        )
                    }
                    2 -> {
                        // Padlock
                        drawRoundRect(
                            color = strokeColor,
                            topLeft = Offset(cx - 8.dp.toPx(), cy - 2.dp.toPx()),
                            size = Size(16.dp.toPx(), 12.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            style = stroke
                        )
                        drawArc(
                            color = strokeColor,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(cx - 5.dp.toPx(), cy - 10.dp.toPx()),
                            size = Size(10.dp.toPx(), 10.dp.toPx()),
                            style = stroke
                        )
                    }
                    3 -> {
                        // Star
                        val star = Path()
                        val outerR = 9.dp.toPx()
                        val innerR = 4.dp.toPx()
                        for (i in 0 until 10) {
                            val angle = Math.toRadians((i * 36 - 90).toDouble())
                            val rad = if (i % 2 == 0) outerR else innerR
                            val px = cx + (rad * cos(angle)).toFloat()
                            val py = cy + (rad * sin(angle)).toFloat()
                            if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
                        }
                        star.close()
                        drawPath(star, color = strokeColor, style = stroke)
                    }
                    else -> {
                        // Heart
                        val hPath = Path().apply {
                            moveTo(cx, cy + 7.dp.toPx())
                            cubicTo(
                                cx - 12.dp.toPx(), cy - 1.dp.toPx(),
                                cx - 7.dp.toPx(), cy - 10.dp.toPx(),
                                cx, cy - 3.dp.toPx()
                            )
                            cubicTo(
                                cx + 7.dp.toPx(), cy - 10.dp.toPx(),
                                cx + 12.dp.toPx(), cy - 1.dp.toPx(),
                                cx, cy + 7.dp.toPx()
                            )
                        }
                        drawPath(hPath, color = strokeColor, style = stroke)
                    }
                }
            }
        }
    }
}

data class BottomNavItemSpec(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun UssadhkFloatingBottomBar(
    items: List<BottomNavItemSpec>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UssadhkThemeTokens.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Surface(
            color = colors.navPillBg,
            shape = RoundedCornerShape(30.dp),
            border = BorderStroke(1.dp, colors.navPillBorder),
            shadowElevation = if (colors.isDark) 8.dp else 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (selected) colors.navActivePillBg else Color.Transparent)
                            .clickable { onSelect(item.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = if (selected) colors.navActiveContent else colors.navInactiveContent,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (item.badgeCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 6.dp, y = (-3).dp)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(UssadhkOwnerRed),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (item.badgeCount > 9) "9+" else item.badgeCount.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                color = if (selected) colors.navActiveContent else colors.navInactiveContent,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return "Just now"
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}
