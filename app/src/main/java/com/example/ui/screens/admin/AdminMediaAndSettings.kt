package com.example.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.BannerEntity
import com.example.data.db.CategoryEntity
import com.example.data.db.EnquiryEntity
import com.example.data.db.ProductImageEntity
import com.example.data.db.ProductVideoEntity
import com.example.data.db.ProductWithDetails
import com.example.data.db.WebsiteSettingsEntity
import com.example.ui.components.BrandMediaImage
import com.example.ui.components.SmallPillBadge
import com.example.ui.theme.PressBurgundy
import com.example.ui.theme.WhatsAppGreen
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.launch

@Composable
fun AdminCategoriesSection(
    categories: List<CategoryEntity>,
    onSave: (CategoryEntity) -> Unit,
    onDelete: (CategoryEntity) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var newSub by remember { mutableStateOf("") }
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Carry Bag Category", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Category Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = newSub, onValueChange = { newSub = it }, label = { Text("Short Description") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onSave(
                                CategoryEntity(
                                    name = newName.trim(),
                                    slug = newName.trim().lowercase().replace(" ", "-"),
                                    subtitle = newSub.trim().ifBlank { "Custom carry bag collection" },
                                    accentHex = "#5E1F26",
                                    previewRes = "bag_zari_aur_zewar",
                                    sortOrder = categories.size + 1
                                )
                            )
                            newName = ""
                            newSub = ""
                        }
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Add Category")
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 80.dp)) {
            items(categories, key = { it.id }) { cat ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleSmall)
                            Text(cat.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = cat.isActive, onCheckedChange = { onSave(cat.copy(isActive = it)) })
                        IconButton(onClick = { onDelete(cat) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete category", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminImageGallerySection(
    images: List<ProductImageEntity>,
    products: List<ProductWithDetails>,
    onAddImages: (productId: Int, List<Uri>) -> Unit,
    onDeleteImage: (ProductImageEntity) -> Unit
) {
    val defaultProductId = products.firstOrNull()?.product?.id ?: 0
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        if (uris.isNotEmpty() && defaultProductId > 0) {
            onAddImages(defaultProductId, uris)
        }
    }

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Upload Multiple Photos From Gallery")
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(images, key = { it.id }) { img ->
                Surface(shape = RoundedCornerShape(12.dp), tonalElevation = 2.dp) {
                    Column {
                        BrandMediaImage(
                            uriOrResName = img.uriOrResName,
                            isResource = img.isResource,
                            contentDescription = img.label,
                            modifier = Modifier.fillMaxWidth().height(100.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(img.label.ifBlank { "Photo" }, style = MaterialTheme.typography.labelSmall, maxLines = 1, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDeleteImage(img) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete photo", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminVideosSection(
    videos: List<ProductVideoEntity>,
    onImportImage: suspend (Uri) -> String?,
    onImportVideo: suspend (Uri) -> String?,
    onSave: (ProductVideoEntity) -> Unit,
    onDelete: (ProductVideoEntity) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var igUrl by remember { mutableStateOf("https://www.instagram.com/girirajprintingpress/") }
    var tag by remember { mutableStateOf("Reels") }
    var videoPath by remember { mutableStateOf("") }
    var thumbPath by remember { mutableStateOf("bag_zari_aur_zewar") }
    var thumbIsRes by remember { mutableStateOf(true) }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { onImportVideo(uri)?.let { videoPath = it } }
    }
    val thumbPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { onImportImage(uri)?.let { thumbPath = it; thumbIsRes = false } }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Upload Reel / Video", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Video Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = igUrl, onValueChange = { igUrl = it }, label = { Text("Instagram Reel URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Reels", "Product Demo", "Manufacturing", "Customer Orders").forEach { t ->
                            FilterChip(selected = tag == t, onClick = { tag = t }, label = { Text(t.take(8)) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (videoPath.isBlank()) "Video" else "Video ✓")
                        }
                        OutlinedButton(onClick = { thumbPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Thumb")
                        }
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    ProductVideoEntity(
                                        title = title.trim(),
                                        description = desc.trim().ifBlank { "Giriraj Printing Press showcase video." },
                                        videoUri = videoPath,
                                        thumbnailUriOrRes = thumbPath,
                                        isResourceThumb = thumbIsRes,
                                        instagramUrl = igUrl.trim(),
                                        categoryTag = tag,
                                        durationLabel = if (videoPath.isNotBlank()) "MP4" else "Reel"
                                    )
                                )
                                title = ""
                                desc = ""
                                videoPath = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PressBurgundy, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Publish to Video Gallery")
                    }
                }
            }
        }
        items(videos, key = { it.id }) { vid ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrandMediaImage(
                        uriOrResName = vid.thumbnailUriOrRes,
                        isResource = vid.isResourceThumb,
                        contentDescription = vid.title,
                        modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(vid.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        Text("${vid.categoryTag} • ${if (vid.videoUri.isNotBlank()) "Uploaded MP4" else "IG Reel Link"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    IconButton(onClick = { onDelete(vid) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete video", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminBannersSection(
    banners: List<BannerEntity>,
    onImportImage: suspend (Uri) -> String?,
    onSave: (BannerEntity) -> Unit,
    onDelete: (BannerEntity) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var cta by remember { mutableStateOf("View Products") }
    var imgPath by remember { mutableStateOf("bag_brand_addiction") }
    var isRes by remember { mutableStateOf(true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { onImportImage(uri)?.let { imgPath = it; isRes = false } }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add Homepage Banner", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cta, onValueChange = { cta = it }, label = { Text("Button Label") }, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Banner Image")
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(BannerEntity(title = title.trim(), subtitle = subtitle.trim(), ctaText = cta.trim(), imageUriOrRes = imgPath, isResource = isRes, sortOrder = banners.size))
                                title = ""; subtitle = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Add Banner") }
                }
            }
        }
        items(banners, key = { it.id }) { b ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrandMediaImage(b.imageUriOrRes, b.isResource, b.title, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(b.title.replace("\n", " "), style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        Text(b.ctaText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Switch(checked = b.isActive, onCheckedChange = { onSave(b.copy(isActive = it)) })
                    IconButton(onClick = { onDelete(b) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete banner", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminEnquiriesSection(
    enquiries: List<EnquiryEntity>,
    settings: WebsiteSettingsEntity,
    onUpdateStatus: (Int, String) -> Unit,
    onDelete: (EnquiryEntity) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 90.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (enquiries.isEmpty()) {
            item {
                Text("No customer enquiries logged yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp))
            }
        }
        items(enquiries, key = { it.id }) { enq ->
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        SmallPillBadge(
                            enq.status.uppercase(),
                            if (enq.status == "New") PressBurgundy else Color(0xFF1E6A42),
                            Color.White
                        )
                        Text(enq.sourceChannel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text(enq.productName, style = MaterialTheme.typography.titleSmall)
                    Text("${enq.customerName} ${if (enq.customerPhone.isNotBlank()) "• ${enq.customerPhone}" else ""}", style = MaterialTheme.typography.bodySmall)
                    Text("Size: ${enq.size} | GSM: ${enq.gsm} | Color: ${enq.color} | Qty: ${enq.quantity}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (enq.notes.isNotBlank()) {
                        Text(enq.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("New", "Quoted", "Done").forEach { st ->
                            FilterChip(selected = enq.status == st, onClick = { onUpdateStatus(enq.id, st) }, label = { Text(st) })
                        }
                        Spacer(Modifier.weight(1f))
                        if (enq.customerPhone.isNotBlank()) {
                            IconButton(onClick = {
                                WhatsAppHelper.openWhatsApp(
                                    context,
                                    enq.customerPhone,
                                    WhatsAppHelper.buildReplyMessage(settings.businessName, enq.customerName, enq.productName)
                                )
                            }) {
                                Icon(Icons.Rounded.Chat, contentDescription = "Reply on WhatsApp", tint = WhatsAppGreen)
                            }
                        }
                        IconButton(onClick = { onDelete(enq) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete enquiry", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsSection(
    settings: WebsiteSettingsEntity,
    adminOrderSettings: com.example.data.db.AdminSettingsEntity,
    focusMode: String,
    onSaveSettings: (WebsiteSettingsEntity) -> Unit,
    onSaveAdminOrderSettings: (com.example.data.db.AdminSettingsEntity) -> Unit,
    onChangePin: (currentPin: String, newPin: String) -> Unit
) {
    var businessName by remember(settings) { mutableStateOf(settings.businessName) }
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var whatsapp by remember(settings) { mutableStateOf(settings.whatsappNumber) }
    var phone by remember(settings) { mutableStateOf(settings.phoneDisplay) }
    var igHandle by remember(settings) { mutableStateOf(settings.instagramHandle) }
    var igUrl by remember(settings) { mutableStateOf(settings.instagramUrl) }
    var address by remember(settings) { mutableStateOf(settings.address) }
    var hours by remember(settings) { mutableStateOf(settings.workingHours) }
    var delivery by remember(settings) { mutableStateOf(settings.deliveryInfo) }

    var upiId by remember(adminOrderSettings) { mutableStateOf(adminOrderSettings.upiId) }
    var upiPayeeName by remember(adminOrderSettings) { mutableStateOf(adminOrderSettings.upiPayeeName) }
    var bankDetails by remember(adminOrderSettings) { mutableStateOf(adminOrderSettings.bankDetails) }

    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (focusMode == "whatsapp" || focusMode == "all") {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("WhatsApp Click-to-Chat Settings", style = MaterialTheme.typography.titleMedium, color = WhatsAppGreen)
                    OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp Number (with country code, e.g. 919876543210)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Display Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        if (focusMode == "instagram" || focusMode == "all") {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Instagram Link Settings", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = igHandle, onValueChange = { igHandle = it }, label = { Text("Instagram Handle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = igUrl, onValueChange = { igUrl = it }, label = { Text("Instagram Profile URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        if (focusMode == "all") {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("UPI & Bank Payment Settings", style = MaterialTheme.typography.titleMedium, color = PressBurgundy)
                    OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("Business UPI ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = upiPayeeName, onValueChange = { upiPayeeName = it }, label = { Text("UPI Payee Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bankDetails, onValueChange = { bankDetails = it }, label = { Text("Bank Transfer Instructions") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                }
            }
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Business & Website Settings", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = businessName, onValueChange = { businessName = it }, label = { Text("Business Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Factory / Shop Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Working Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = delivery, onValueChange = { delivery = it }, label = { Text("Dispatch & Delivery Info") }, modifier = Modifier.fillMaxWidth())
                }
            }
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Change Owner PIN", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = currentPin, onValueChange = { currentPin = it }, label = { Text("Current PIN") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newPin, onValueChange = { newPin = it }, label = { Text("New PIN (min 4 digits)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(onClick = { onChangePin(currentPin, newPin); currentPin = ""; newPin = "" }, modifier = Modifier.height(48.dp)) {
                        Text("Update PIN")
                    }
                }
            }
        }
        Button(
            onClick = {
                onSaveSettings(
                    settings.copy(
                        businessName = businessName.trim(),
                        tagline = tagline.trim(),
                        whatsappNumber = whatsapp.trim(),
                        phoneDisplay = phone.trim(),
                        instagramHandle = igHandle.trim(),
                        instagramUrl = igUrl.trim(),
                        address = address.trim(),
                        workingHours = hours.trim(),
                        deliveryInfo = delivery.trim()
                    )
                )
                onSaveAdminOrderSettings(
                    adminOrderSettings.copy(
                        upiId = upiId.trim(),
                        upiPayeeName = upiPayeeName.trim(),
                        bankDetails = bankDetails.trim()
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = PressBurgundy, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Save Settings", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(Modifier.height(80.dp))
    }
}
