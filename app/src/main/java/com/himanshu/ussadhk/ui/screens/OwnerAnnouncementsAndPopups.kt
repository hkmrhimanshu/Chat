package com.himanshu.ussadhk.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.himanshu.ussadhk.domain.model.AppUpdateConfig
import com.himanshu.ussadhk.domain.model.StartupPopupConfig
import com.himanshu.ussadhk.ui.components.GradientButton
import com.himanshu.ussadhk.ui.components.UssadhkCard
import com.himanshu.ussadhk.ui.theme.UssadhkBlack
import com.himanshu.ussadhk.ui.theme.UssadhkOutline
import com.himanshu.ussadhk.ui.theme.UssadhkOwnerRed
import com.himanshu.ussadhk.ui.theme.UssadhkSuccess
import com.himanshu.ussadhk.ui.theme.UssadhkThemeTokens
import com.himanshu.ussadhk.ui.theme.UssadhkWhite
import java.io.ByteArrayOutputStream

@Composable
fun OwnerStartupPopupManagerScreen(
    currentConfig: StartupPopupConfig,
    isBusy: Boolean,
    onSave: (enabled: Boolean, message: String, imageBase64: String, linkUrl: String, linkLabel: String) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    val context = LocalContext.current
    var message by remember(currentConfig.message) { mutableStateOf(currentConfig.message) }
    var linkUrl by remember(currentConfig.linkUrl) { mutableStateOf(currentConfig.linkUrl) }
    var linkLabel by remember(currentConfig.linkLabel) { mutableStateOf(currentConfig.linkLabel.ifBlank { "Follow / Open Link" }) }
    var imageBase64 by remember(currentConfig.imageBase64) { mutableStateOf(currentConfig.imageBase64) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            compressImageToBase64(context, uri)?.let { encoded ->
                imageBase64 = encoded
            }
        }
    }

    val previewBitmap = remember(imageBase64) { decodeBase64Bitmap(imageBase64) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        UssadhkCard {
            Column(Modifier.padding(14.dp)) {
                Text(
                    text = if (currentConfig.enabled) "Status: ACTIVE (Showing to all users on app open)" else "Status: Disabled",
                    color = if (currentConfig.enabled) UssadhkSuccess else colors.textSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Disabling or clearing this popup automatically deletes the image from the server.",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        OutlinedTextField(
            value = message,
            onValueChange = { if (it.length <= 2000) message = it },
            label = { Text("Popup Message / Meme Caption (${message.length}/2000)") },
            minLines = 3,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = linkUrl,
            onValueChange = { linkUrl = it },
            label = { Text("Optional Link URL (e.g. Instagram / YouTube)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (linkUrl.isNotBlank()) {
            OutlinedTextField(
                value = linkLabel,
                onValueChange = { linkLabel = it },
                label = { Text("Link Button Text") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = colors.brandAccentGreen)
                Spacer(Modifier.width(6.dp))
                Text(if (imageBase64.isBlank()) "Add Meme / Photo" else "Change Photo", color = colors.brandAccentGreen)
            }
            if (imageBase64.isNotBlank()) {
                OutlinedButton(onClick = { imageBase64 = "" }) {
                    Text("Remove Photo", color = UssadhkOwnerRed)
                }
            }
        }

        if (previewBitmap != null) {
            Image(
                bitmap = previewBitmap.asImageBitmap(),
                contentDescription = "Popup Preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }

        GradientButton(
            text = if (currentConfig.enabled) "Update & Keep Enabled" else "Enable Startup Popup",
            enabled = !isBusy && (message.trim().isNotEmpty() || imageBase64.isNotBlank()),
            onClick = { onSave(true, message, imageBase64, linkUrl, linkLabel) }
        )

        if (currentConfig.enabled || currentConfig.imageBase64.isNotBlank()) {
            Button(
                onClick = {
                    imageBase64 = ""
                    message = ""
                    linkUrl = ""
                    onSave(false, "", "", "", "")
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Disable & Delete Image from Server", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun OwnerAppUpdateManagerScreen(
    currentUpdate: AppUpdateConfig,
    isBusy: Boolean,
    onPublishUpdate: (enabled: Boolean, latestVersion: String, downloadUrl: String, forceUpdate: Boolean) -> Unit
) {
    val colors = UssadhkThemeTokens.colors
    var version by remember(currentUpdate.latestVersion) { mutableStateOf(currentUpdate.latestVersion) }
    var downloadUrl by remember(currentUpdate.downloadUrl) { mutableStateOf(currentUpdate.downloadUrl) }
    var forceUpdate by remember(currentUpdate.forceUpdate) { mutableStateOf(currentUpdate.forceUpdate) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        UssadhkCard {
            Column(Modifier.padding(14.dp)) {
                Text(
                    text = if (currentUpdate.enabled) {
                        val mode = if (currentUpdate.forceUpdate) " (Force Lock ON)" else ""
                        "Active Update Alert: v${currentUpdate.latestVersion}$mode"
                    } else {
                        "No Active Update Alert"
                    },
                    color = if (currentUpdate.enabled) UssadhkOwnerRed else colors.textSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Enter the new Version and optional Download Link. All users on older versions will get a Push Notification + Red Glass Update Popup.",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        OutlinedTextField(
            value = version,
            onValueChange = { version = it },
            label = { Text("New Version (e.g. 2.3.1)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = downloadUrl,
            onValueChange = { downloadUrl = it },
            label = { Text("APK Download Link (Optional if Force Lock)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        UssadhkCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        "Block Old Versions (Force Update)",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Lock old app versions with an update-required screen until users install the new version.",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Switch(checked = forceUpdate, onCheckedChange = { forceUpdate = it })
            }
        }

        GradientButton(
            text = "Publish Update & Notify All",
            enabled = !isBusy && version.trim().isNotEmpty() && (downloadUrl.trim().isNotEmpty() || forceUpdate),
            onClick = { onPublishUpdate(true, version, downloadUrl, forceUpdate) }
        )

        if (currentUpdate.enabled) {
            OutlinedButton(
                onClick = { onPublishUpdate(false, "", "", false) },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Disable Update Alert", color = UssadhkOwnerRed)
            }
        }
    }
}

@Composable
fun ForceUpdateLockScreen(update: AppUpdateConfig) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UssadhkBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xF514080A),
            border = BorderStroke(1.2.dp, UssadhkOwnerRed.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "App Version Outdated",
                    color = UssadhkOwnerRed,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Your app was running on an older version, so it has been closed. Please update to v${update.latestVersion} and enjoy using USSADHK!",
                    color = UssadhkWhite,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Check our official social media channels for the latest download link.",
                    color = Color(0xFF9CA3AF),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
                if (update.downloadUrl.isNotBlank()) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.downloadUrl)))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Update Now", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerAnnouncementPopupDialog(
    config: StartupPopupConfig,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val bitmap = remember(config.imageBase64) { decodeBase64Bitmap(config.imageBase64) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xF2060609),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(UssadhkOutline, Color(0xFF343846), UssadhkOutline))
            )
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notice from Owner",
                        color = UssadhkWhite,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = Color(0xFF1A1A22),
                        shape = CircleShape
                    ) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = UssadhkWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (bitmap != null) {
                    Spacer(Modifier.height(12.dp))
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Owner Image",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                if (config.message.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = config.message,
                        color = UssadhkWhite,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (config.linkUrl.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    GradientButton(
                        text = config.linkLabel.ifBlank { "Open Link" },
                        onClick = {
                            runCatching {
                                val raw = config.linkUrl.trim()
                                val url = if (raw.startsWith("http://") || raw.startsWith("https://")) raw else "https://$raw"
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UssadhkOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close", color = Color(0xFFB0B8C1), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun AppUpdatePopupDialog(
    update: AppUpdateConfig,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xEB24080B),
            border = BorderStroke(
                1.5.dp,
                Brush.linearGradient(
                    listOf(
                        UssadhkOwnerRed.copy(alpha = 0.85f),
                        Color(0xFFFF7A7C).copy(alpha = 0.55f),
                        UssadhkOwnerRed.copy(alpha = 0.85f)
                    )
                )
            )
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                UssadhkOwnerRed.copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = UssadhkOwnerRed,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "New Update Available",
                                color = UssadhkWhite,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = UssadhkWhite, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "USSADHK v${update.latestVersion} aa gaya hai! Naye features aur improvements ke liye abhi update karein.",
                        color = Color(0xFFFFD6D7),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            runCatching {
                                val raw = update.downloadUrl.trim()
                                val url = if (raw.startsWith("http://") || raw.startsWith("https://")) raw else "https://$raw"
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UssadhkOwnerRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Update Now (v${update.latestVersion})", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, UssadhkOwnerRed.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Later", color = Color(0xFFFFB3B4))
                    }
                }
            }
        }
    }
}

private fun compressImageToBase64(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val original = BitmapFactory.decodeStream(stream) ?: return@runCatching null
            val maxDim = 900
            val scale = minOf(1f, maxDim.toFloat() / maxOf(original.width, original.height))
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * scale).toInt().coerceAtLeast(1),
                    (original.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else original
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 78, out)
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }
    }.getOrNull()
}

private fun decodeBase64Bitmap(base64: String): Bitmap? {
    if (base64.isBlank()) return null
    return runCatching {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
}
