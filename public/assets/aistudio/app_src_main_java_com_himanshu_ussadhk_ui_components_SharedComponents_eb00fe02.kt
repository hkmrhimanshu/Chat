package com.himanshu.ussadhk.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himanshu.ussadhk.domain.model.UserRole
import com.himanshu.ussadhk.ui.theme.UssadhkBlue
import com.himanshu.ussadhk.ui.theme.UssadhkGrey
import com.himanshu.ussadhk.ui.theme.UssadhkOutline
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkPurple
import com.himanshu.ussadhk.ui.theme.UssadhkSurface
import com.himanshu.ussadhk.ui.theme.UssadhkWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val UssadhkGradient = Brush.horizontalGradient(listOf(UssadhkPurple, UssadhkBlue))

@Composable
fun UssadhkCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = UssadhkOutline
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (enabled) UssadhkGradient
                else Brush.horizontalGradient(listOf(UssadhkOutline, UssadhkOutline))
            )
    ) {
        Text(
            text = text,
            color = UssadhkWhite,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun RoleAvatarBadge(role: UserRole, sizeDp: Int = 44, colorKey: String = "") {
    val palette = listOf(
        Color(0xFF168BFF), // Blue
        Color(0xFF8B5CF6), // Purple
        Color(0xFF22C55E), // Green
        Color(0xFFEAB308), // Yellow
        Color(0xFF92400E), // Brown
        Color(0xFF38BDF8), // Sky Blue
        Color(0xFF9CA3AF)  // Grey
    )
    val isOwner = role == UserRole.OWNER
    val defaultTint = if (isOwner) UssadhkOwnerRed else palette[((if (colorKey.isNotBlank()) colorKey else role.name).hashCode() and 0x7FFFFFFF) % palette.size]
    val tint = if (colorKey.isNotBlank()) com.himanshu.ussadhk.core.AppPreferences.resolveAvatarColor(colorKey, defaultTint) else defaultTint
    Surface(
        color = tint,
        shape = CircleShape,
        modifier = Modifier.size(sizeDp.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isOwner) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.himanshu.ussadhk.R.drawable.ussadhk_logo),
                    contentDescription = "USSADHK",
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.size(sizeDp.dp).clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = if (tint == Color(0xFFF1F5F9)) Color(0xFF6B7280) else Color.White,
                    modifier = Modifier.size((sizeDp * 0.58f).dp)
                )
            }
        }
    }
}

@Composable
fun RolePill(label: String, isOwner: Boolean = false, isAdmin: Boolean = false) {
    val bg = when {
        isOwner -> UssadhkOwnerRed.copy(alpha = 0.16f)
        isAdmin -> UssadhkPurple.copy(alpha = 0.18f)
        else -> UssadhkBlue.copy(alpha = 0.15f)
    }
    val fg = when {
        isOwner -> UssadhkOwnerRed
        isAdmin -> UssadhkPurple
        else -> UssadhkBlue
    }
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) UssadhkPurple.copy(alpha = 0.25f) else UssadhkSurface,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (selected) UssadhkPurple else UssadhkOutline),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) UssadhkWhite else UssadhkGrey,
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onSenderClick != null) Modifier.clickable { onSenderClick() } else Modifier),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        androidx.compose.foundation.layout.Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = displayName,
                    color = if (verified) UssadhkBlue else UssadhkWhite,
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
                    color = UssadhkWhite.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Text(
            text = formatTimestamp(timestampMillis),
            color = UssadhkGrey,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
fun OwnerSenderHeader(
    timestampMillis: Long,
    onSenderClick: (() -> Unit)? = null
) {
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
            color = UssadhkGrey,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return "Just now"
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}
