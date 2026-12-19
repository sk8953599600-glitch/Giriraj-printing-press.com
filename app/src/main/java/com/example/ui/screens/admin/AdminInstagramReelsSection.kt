package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.InstagramApiService
import com.example.data.db.InstagramAccountEntity
import com.example.data.db.InstagramConnectionStatus
import com.example.data.db.InstagramReelEntity
import com.example.data.db.InstagramReelSyncStatus
import com.example.ui.components.InstagramOfficialEmbedPlayer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.InstagramMagenta
import com.example.ui.theme.Terracotta
import com.example.util.InstagramHelper
import com.example.util.InstagramUrlParser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminInstagramReelsSection(
    account: InstagramAccountEntity,
    reels: List<InstagramReelEntity>,
    isSyncing: Boolean,
    onConnectInstagram: () -> Unit,
    onDisconnectInstagram: () -> Unit,
    onSyncNow: () -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onAddManualReel: (url: String, caption: String) -> Unit,
    onToggleReelVisibility: (Int, Boolean) -> Unit,
    onDeleteReel: (InstagramReelEntity) -> Unit,
    onRefreshGallery: () -> Unit
) {
    val context = LocalContext.current
    val config = remember { InstagramApiService.currentConfig() }

    var manualUrl by remember { mutableStateOf("") }
    var manualCaption by remember { mutableStateOf("") }
    var showPreview by remember { mutableStateOf(false) }
    var reelToDelete by remember { mutableStateOf<InstagramReelEntity?>(null) }

    val previewShortcode = remember(manualUrl) { InstagramUrlParser.extractShortcode(manualUrl) }
    val syncedCount = remember(reels) { reels.count { it.syncStatus == InstagramReelSyncStatus.SYNCED } }
    val failedCount = remember(reels) { reels.count { it.syncStatus == InstagramReelSyncStatus.FAILED } }
    val visibleCount = remember(reels) { reels.count { it.isVisible } }

    val lastSyncLabel = remember(account.lastSyncAt) {
        if (account.lastSyncAt <= 0L) "Never synced"
        else SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(account.lastSyncAt))
    }

    val statusColor = when (account.connectionStatus) {
        InstagramConnectionStatus.CONNECTED -> EmeraldGreen
        InstagramConnectionStatus.TOKEN_EXPIRED, InstagramConnectionStatus.SYNC_ERROR -> MaterialTheme.colorScheme.error
        else -> Terracotta
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Direct Meta Instagram Account Connection
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (account.profilePictureUrl.isNotBlank()) {
                                AsyncImage(
                                    model = account.profilePictureUrl,
                                    contentDescription = account.username,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(44.dp).clip(CircleShape)
                                )
                            } else {
                                Surface(shape = CircleShape, color = InstagramMagenta.copy(alpha = 0.14f), modifier = Modifier.size(44.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = InstagramMagenta)
                                    }
                                }
                            }
                            Column {
                                Text(
                                    text = if (account.username.isNotBlank()) "@${account.username}" else "Official Instagram Account",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = if (account.displayName.isNotBlank()) "${account.displayName} • ${account.accountType}"
                                    else "Business / Creator account via Meta API",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "Status: ${account.connectionStatus}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    if (!config.isOAuthReady) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = Terracotta, modifier = Modifier.size(18.dp))
                                    Text("Optional: Auto-Sync Disabled", style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    "No Instagram credentials are required to run this app or build the APK. Use the Manual Instagram Reel URL section below anytime, or configure optional Meta API variables later if you add an HTTPS backend.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                config.missingRequirements.forEach { req ->
                                    Text("• $req", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onConnectInstagram,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstagramMagenta, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("ig_connect_button")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when (account.connectionStatus) {
                                    InstagramConnectionStatus.TOKEN_EXPIRED,
                                    InstagramConnectionStatus.SYNC_ERROR -> "Reconnect Instagram"
                                    InstagramConnectionStatus.CONNECTED -> "Reconnect"
                                    else -> "Connect Instagram"
                                },
                                maxLines = 1
                            )
                        }
                        if (account.isConnected || account.username.isNotBlank()) {
                            OutlinedButton(
                                onClick = onDisconnectInstagram,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp).testTag("ig_disconnect_button")
                            ) {
                                Icon(Icons.Rounded.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Disconnect")
                            }
                        }
                    }
                }
            }
        }

        // 2. Sync Controls & Telemetry
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Automatic Reels Synchronization", style = MaterialTheme.typography.titleMedium)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        MiniStatChip("Synced", "$syncedCount", EmeraldGreen, Modifier.weight(1f))
                        MiniStatChip("Visible", "$visibleCount", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        MiniStatChip("Failed", "$failedCount", if (failedCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Automatic Sync (Every ${account.syncIntervalHours} Hours)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Periodic background check via Android JobScheduler — not instant.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = account.autoSyncEnabled && (config.isOAuthReady || account.isConnected),
                            enabled = config.isOAuthReady || account.isConnected,
                            onCheckedChange = onToggleAutoSync,
                            modifier = Modifier.testTag("ig_autosync_switch")
                        )
                    }

                    Text(
                        text = "Last Sync Time: $lastSyncLabel\nLast Status: ${account.lastSyncStatus}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (account.lastSyncError.isNotBlank()) {
                        Text(
                            text = "Last Error: ${account.lastSyncError}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onSyncNow,
                            enabled = !isSyncing,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("ig_sync_now_button")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(if (isSyncing) "Syncing…" else "Sync Now")
                        }
                        OutlinedButton(
                            onClick = onRefreshGallery,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("ig_refresh_gallery_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Refresh")
                        }
                    }
                }
            }
        }

        // 3. Manual Reel URL Backup with Live Official Embed Preview
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.AddLink, contentDescription = null, tint = EmeraldGreen)
                        Text("Manual Instagram Reel URL Backup", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Paste any public Instagram Reel URL to preview its official embed and publish directly to the gallery. Duplicates are blocked automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = manualUrl,
                        onValueChange = {
                            manualUrl = it
                            showPreview = false
                        },
                        label = { Text("Instagram Reel URL") },
                        placeholder = { Text("https://www.instagram.com/reel/ABC123xyz/") },
                        singleLine = true,
                        isError = manualUrl.isNotBlank() && previewShortcode == null,
                        supportingText = {
                            if (manualUrl.isNotBlank() && previewShortcode == null) {
                                Text("Enter a valid https://www.instagram.com/reel/... URL")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("ig_manual_url_input")
                    )
                    OutlinedTextField(
                        value = manualCaption,
                        onValueChange = { manualCaption = it },
                        label = { Text("Caption (optional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (showPreview && previewShortcode != null) {
                        InstagramOfficialEmbedPlayer(
                            shortcode = previewShortcode,
                            reelPermalink = InstagramUrlParser.normalizeReelPermalink(manualUrl) ?: manualUrl,
                            aspectRatio = 9f / 12f
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showPreview = true },
                            enabled = previewShortcode != null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Preview Embed")
                        }
                        Button(
                            onClick = {
                                onAddManualReel(manualUrl, manualCaption)
                                manualUrl = ""
                                manualCaption = ""
                                showPreview = false
                            },
                            enabled = previewShortcode != null,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("ig_add_manual_button")
                        ) {
                            Text("Add Reel")
                        }
                    }
                }
            }
        }

        // 4. Synced & Manual Reels Management List
        item {
            Text(
                text = "Synced & Backup Instagram Reels (${reels.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (reels.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No Instagram Reels synced yet. No dummy Reels are preloaded — connect your Meta Instagram Business/Creator account or paste a real Instagram Reel URL above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(reels, key = { it.id }) { reel ->
            val pubDate = remember(reel.publishedAt, reel.syncedAt) {
                val ts = if (reel.publishedAt > 0L) reel.publishedAt else reel.syncedAt
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ts))
            }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reel.caption.ifBlank { "Instagram Reel (${reel.shortcode})" },
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${reel.syncStatus} • ${reel.sourceType} • $pubDate",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onToggleReelVisibility(reel.id, !reel.isVisible) }) {
                            Icon(
                                imageVector = if (reel.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = if (reel.isVisible) "Hide Reel from website" else "Show Reel on website",
                                tint = if (reel.isVisible) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { InstagramHelper.openUrl(context, reel.reelUrl, "Instagram Reel") }) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = "Open on Instagram", tint = InstagramMagenta)
                        }
                        IconButton(onClick = { reelToDelete = reel }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete Reel", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    Text(
                        text = "ID: ${reel.instagramMediaId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (reel.lastError.isNotBlank()) {
                        Text(reel.lastError, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    reelToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { reelToDelete = null },
            title = { Text("Remove Reel?") },
            text = { Text("Remove this Instagram Reel (${target.shortcode}) from your gallery?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteReel(target)
                    reelToDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { reelToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MiniStatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
