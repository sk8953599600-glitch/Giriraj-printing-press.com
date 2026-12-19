package com.example.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.db.InstagramAccountEntity
import com.example.data.db.InstagramReelEntity
import com.example.data.db.ProductVideoEntity
import com.example.data.db.WebsiteSettingsEntity
import com.example.ui.components.BrandMediaImage
import com.example.ui.components.InstagramOfficialEmbedPlayer
import com.example.ui.components.VideoReelPreviewCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.InstagramMagenta
import com.example.ui.theme.InstagramOrange
import com.example.ui.theme.WhatsAppGreen
import com.example.util.InstagramHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VideoGalleryScreen(
    videos: List<ProductVideoEntity>,
    instagramReels: List<InstagramReelEntity>,
    instagramAccount: InstagramAccountEntity,
    settings: WebsiteSettingsEntity,
    onPlayVideo: (ProductVideoEntity) -> Unit,
    onOpenInstagramReelFull: (InstagramReelEntity) -> Unit,
    onWhatsAppGeneral: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val filters = listOf("All", "Instagram Reels", "Press Videos", "Product Demo", "Manufacturing", "Customer Orders")
    var selectedFilter by remember { mutableStateOf("All") }

    val showInstagramSection = selectedFilter == "All" || selectedFilter == "Instagram Reels"
    val filteredPressVideos = remember(videos, selectedFilter) {
        when (selectedFilter) {
            "Instagram Reels" -> emptyList()
            "All", "Press Videos" -> videos
            else -> videos.filter { it.categoryTag.equals(selectedFilter, ignoreCase = true) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Editorial Header
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(top = 14.dp, bottom = 10.dp)) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "GIRIRAJ PRINTING PRESS – VIDEO GALLERY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reels & Press Videos",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (instagramAccount.isConnected && instagramAccount.username.isNotBlank()) {
                                Text(
                                    text = "Connected: @${instagramAccount.username} • Official Embeds",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGreen
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .height(48.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(InstagramOrange, InstagramMagenta)),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { InstagramHelper.openUrl(context, settings.instagramUrl, "Instagram") }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text("Follow", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Official Embedded Instagram Reels Section (9:16 full official player)
            if (showInstagramSection) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "LIVE INSTAGRAM EMBEDS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = InstagramMagenta
                        )
                        Text(
                            text = "Official Instagram Reels (${instagramReels.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                if (instagramReels.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No synced Instagram Reels yet",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Admin can connect the official Instagram Business/Creator account via Meta API or paste a public Reel URL in Admin → Instagram Account & Reels Sync to embed full playable 9:16 Reels here. No dummy Reels are displayed.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = { InstagramHelper.openUrl(context, settings.instagramUrl, "Instagram") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Visit Instagram Profile")
                                }
                            }
                        }
                    }
                } else {
                    items(instagramReels, key = { "ig_${it.id}" }) { reel ->
                        EmbeddedInstagramReelCard(
                            reel = reel,
                            onExpand = { onOpenInstagramReelFull(reel) },
                            onWatchOnInstagram = { InstagramHelper.openUrl(context, reel.reelUrl, "Instagram Reel") },
                            onWhatsAppEnquire = onWhatsAppGeneral
                        )
                    }
                }
            }

            // 2. Existing Press Videos & Showcase Reels (preserved untouched!)
            if (filteredPressVideos.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "FACTORY & SHOWCASE ARCHIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Press Videos & Demos (${filteredPressVideos.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                items(filteredPressVideos.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { reel ->
                            VideoReelPreviewCard(
                                video = reel,
                                onPlayClick = { onPlayVideo(reel) },
                                onInstagramClick = {
                                    InstagramHelper.openUrl(
                                        context,
                                        reel.instagramUrl.ifBlank { settings.instagramUrl },
                                        "Instagram Reel"
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else if (!showInstagramSection) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), modifier = Modifier.size(56.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("No videos in this category yet", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmbeddedInstagramReelCard(
    reel: InstagramReelEntity,
    onExpand: () -> Unit,
    onWatchOnInstagram: () -> Unit,
    onWhatsAppEnquire: () -> Unit
) {
    val dateText = remember(reel.publishedAt, reel.syncedAt) {
        val ts = if (reel.publishedAt > 0L) reel.publishedAt else reel.syncedAt
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ts))
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("embedded_ig_reel_${reel.shortcode}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (reel.sourceType == "MANUAL_BACKUP") "OFFICIAL INSTAGRAM EMBED" else "AUTO-SYNCED REEL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.0.sp
                        ),
                        color = InstagramMagenta
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onExpand) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = "Expand Reel fullscreen",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            InstagramOfficialEmbedPlayer(
                shortcode = reel.shortcode,
                reelPermalink = reel.reelUrl,
                aspectRatio = 9f / 15.2f
            )

            if (reel.caption.isNotBlank()) {
                Text(
                    text = reel.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onWatchOnInstagram,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InstagramMagenta,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Watch on Instagram", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onWhatsAppEnquire,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = "Enquire on WhatsApp", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun InstagramReelEmbedDialog(
    reel: InstagramReelEntity,
    onDismiss: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldGreenDark,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
        ) {
            Column {
                Box {
                    InstagramOfficialEmbedPlayer(
                        shortcode = reel.shortcode,
                        reelPermalink = reel.reelUrl,
                        aspectRatio = 9f / 15.5f
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Reel", tint = Color.White)
                    }
                }
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "OFFICIAL INSTAGRAM REEL",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                    if (reel.caption.isNotBlank()) {
                        Text(
                            text = reel.caption,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { InstagramHelper.openUrl(context, reel.reelUrl, "Instagram Reel") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstagramMagenta, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Watch on Instagram", maxLines = 1)
                        }
                        Button(
                            onClick = {
                                onDismiss()
                                onWhatsAppClick()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = "Enquire on WhatsApp", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoPlayerDialog(
    video: ProductVideoEntity,
    fallbackInstagramUrl: String,
    onDismiss: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    val context = LocalContext.current
    val hasLocalVideo = remember(video.videoUri) {
        video.videoUri.isNotBlank() && File(video.videoUri).exists()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldGreenDark,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(9f / 14f)
                        .background(Color.Black)
                ) {
                    if (hasLocalVideo) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.fromFile(File(video.videoUri)))
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        BrandMediaImage(
                            uriOrResName = video.thumbnailUriOrRes,
                            isResource = video.isResourceThumb,
                            contentDescription = video.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.72f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Black.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = "Preview Thumbnail • Tap below to watch full Reel on Instagram",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close video", tint = Color.White)
                    }
                }

                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(video.categoryTag.uppercase(), style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Text(video.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(video.description, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                InstagramHelper.openUrl(
                                    context,
                                    video.instagramUrl.ifBlank { fallbackInstagramUrl },
                                    "Instagram Reel"
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstagramMagenta, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Watch on IG", maxLines = 1)
                        }
                        Button(
                            onClick = {
                                onDismiss()
                                onWhatsAppClick()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Enquire", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
