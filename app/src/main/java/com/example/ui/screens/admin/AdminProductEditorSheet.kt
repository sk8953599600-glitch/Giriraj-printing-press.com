package com.example.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.db.CategoryEntity
import com.example.data.db.ProductEntity
import com.example.data.db.ProductImageEntity
import com.example.data.db.ProductVariationEntity
import com.example.data.db.ProductVideoEntity
import com.example.data.db.ProductWithDetails
import com.example.ui.components.BrandMediaImage
import com.example.ui.theme.PressBurgundy
import kotlinx.coroutines.launch

@Composable
fun AdminProductEditorScreen(
    existing: ProductWithDetails?,
    categories: List<CategoryEntity>,
    onImportImage: suspend (Uri) -> String?,
    onImportVideo: suspend (Uri) -> String?,
    onSave: (ProductEntity, List<ProductImageEntity>, List<ProductVariationEntity>, ProductVideoEntity?) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onCancel)
    val scope = rememberCoroutineScope()
    val defaultCat = categories.firstOrNull { it.id == existing?.product?.categoryId } ?: categories.firstOrNull()

    var name by remember { mutableStateOf(existing?.product?.name ?: "") }
    var selectedCategory by remember { mutableStateOf(defaultCat) }
    var catMenuExpanded by remember { mutableStateOf(false) }

    var description by remember { mutableStateOf(existing?.product?.description ?: "") }
    var availableColors by remember { mutableStateOf(existing?.product?.availableColors ?: "Yellow, White, Black, Maroon") }
    var material by remember { mutableStateOf(existing?.product?.material ?: "Non-Woven Fabric (PP)") }
    var sizeDimensions by remember { mutableStateOf(existing?.product?.sizeDimensions ?: "14 × 10 × 4 in") }
    var gsm by remember { mutableStateOf(existing?.product?.gsm ?: "80 GSM") }
    var thickness by remember { mutableStateOf(existing?.product?.thickness ?: "Standard Boutique Grade") }
    var handleType by remember { mutableStateOf(existing?.product?.handleType ?: "Soft Loop Handle") }
    var moq by remember { mutableStateOf(existing?.product?.moq ?: "1000 Pieces") }
    var priceRate by remember { mutableStateOf(existing?.product?.priceRate?.toString() ?: "6.50") }
    var rateUnit by remember { mutableStateOf(existing?.product?.rateUnit ?: "Per Piece") }

    var customPrinting by remember { mutableStateOf(existing?.product?.customPrintingAvailable ?: true) }
    var logoPrinting by remember { mutableStateOf(existing?.product?.logoPrinting ?: true) }
    var inStock by remember { mutableStateOf(existing?.product?.inStock ?: true) }
    var isActive by remember { mutableStateOf(existing?.product?.isActive ?: true) }
    var isBestSeller by remember { mutableStateOf(existing?.product?.isBestSeller ?: false) }
    var isNewArrival by remember { mutableStateOf(existing?.product?.isNewArrival ?: true) }

    val images = remember {
        mutableStateListOf<ProductImageEntity>().apply {
            addAll(existing?.orderedImages ?: emptyList())
        }
    }
    val variations = remember {
        mutableStateListOf<ProductVariationEntity>().apply {
            addAll(existing?.variations ?: emptyList())
        }
    }
    var attachedVideoPath by remember { mutableStateOf(existing?.videos?.firstOrNull { it.videoUri.isNotBlank() }?.videoUri ?: "") }
    var attachedVideoTitle by remember { mutableStateOf(existing?.videos?.firstOrNull()?.title ?: "") }
    var videoInstagramUrl by remember { mutableStateOf(existing?.videos?.firstOrNull()?.instagramUrl ?: "") }

    var formError by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    // Variation quick-add fields
    var varSize by remember { mutableStateOf("") }
    var varGsm by remember { mutableStateOf("80 GSM") }
    var varRate by remember { mutableStateOf("") }
    var varMoq by remember { mutableStateOf("1000 Pieces") }

    // Zero-permission Android Photo Picker — Multiple images
    val multiImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                isUploading = true
                uris.forEach { uri ->
                    val savedPath = onImportImage(uri)
                    if (savedPath != null) {
                        images.add(
                            ProductImageEntity(
                                productId = existing?.product?.id ?: 0,
                                uriOrResName = savedPath,
                                isResource = false,
                                sortOrder = images.size,
                                label = "Photo ${images.size + 1}"
                            )
                        )
                    }
                }
                isUploading = false
            }
        }
    }

    // Zero-permission Android Photo Picker — Video only
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isUploading = true
                val savedPath = onImportVideo(uri)
                if (savedPath != null) {
                    attachedVideoPath = savedPath
                    if (attachedVideoTitle.isBlank()) attachedVideoTitle = name.ifBlank { "Product Video" }
                }
                isUploading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCancel) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Cancel")
                }
                Text(
                    text = if (existing == null) "Add New Carry Bag" else "Edit Carry Bag",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Multiple Image Upload + Preview + Reorder + Delete
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Product Images (${images.size})", style = MaterialTheme.typography.titleSmall)
                            Text("First photo is cover • Reorder with arrows", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = {
                                multiImagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isUploading,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isUploading) "Saving…" else "Add Photos")
                        }
                    }

                    if (images.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(images) { idx, img ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(96.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(
                                                width = if (idx == 0) 2.dp else 1.dp,
                                                color = if (idx == 0) PressBurgundy else MaterialTheme.colorScheme.outlineVariant,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                    ) {
                                        BrandMediaImage(
                                            uriOrResName = img.uriOrResName,
                                            isResource = img.isResource,
                                            contentDescription = img.label,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (idx == 0) {
                                            Surface(
                                                color = PressBurgundy,
                                                shape = RoundedCornerShape(bottomEnd = 8.dp),
                                                modifier = Modifier.align(Alignment.TopStart)
                                            ) {
                                                Text("COVER", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            enabled = idx > 0,
                                            onClick = {
                                                val item = images.removeAt(idx)
                                                images.add(idx - 1, item)
                                            }
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Move left", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { images.removeAt(idx) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete image", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            enabled = idx < images.size - 1,
                                            onClick = {
                                                val item = images.removeAt(idx)
                                                images.add(idx + 1, item)
                                            }
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Move right", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // Quick bundled sample picker helper if admin wants to test fast
                    if (images.isEmpty()) {
                        Text("Or pick a real Giriraj sample:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("bag_zari_aur_zewar", "bag_krishna_textorium", "bag_brand_addiction", "bag_agarwal_zone")) { res ->
                                BrandMediaImage(
                                    uriOrResName = res,
                                    isResource = true,
                                    contentDescription = res,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            images.add(ProductImageEntity(productId = existing?.product?.id ?: 0, uriOrResName = res, isResource = true, sortOrder = images.size, label = res))
                                        }
                                )
                            }
                        }
                    }
                }
            }

            // Product Video Upload
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Product Video / Reel", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (attachedVideoPath.isNotBlank()) "Video attached & ready" else "Upload MP4 demo or add Instagram Reel link",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                videoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            enabled = !isUploading,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pick Video")
                        }
                    }
                    if (attachedVideoPath.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("✓ Saved video file", style = MaterialTheme.typography.labelMedium, color = Color(0xFF1E6A42))
                            IconButton(onClick = { attachedVideoPath = "" }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove video", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = videoInstagramUrl,
                        onValueChange = { videoInstagramUrl = it },
                        label = { Text("Instagram Reel URL (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Core Product Details
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Product Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_product_name_input")
            )

            Box {
                OutlinedTextField(
                    value = selectedCategory?.name ?: "Select Category",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Product Category *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { catMenuExpanded = true }
                )
                Box(modifier = Modifier.matchParentSize().clickable { catMenuExpanded = true })
                DropdownMenu(expanded = catMenuExpanded, onDismissRequest = { catMenuExpanded = false }) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name) },
                            onClick = {
                                selectedCategory = cat
                                catMenuExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Product Description") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = availableColors,
                onValueChange = { availableColors = it },
                label = { Text("Available Colors (comma-separated)") },
                placeholder = { Text("Yellow, White, Black, Maroon, Royal Blue") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = material, onValueChange = { material = it }, label = { Text("Bag Material") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = handleType, onValueChange = { handleType = it }, label = { Text("Handle Type") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = sizeDimensions, onValueChange = { sizeDimensions = it }, label = { Text("Size (W×H×G)") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = gsm, onValueChange = { gsm = it }, label = { Text("GSM") }, singleLine = true, modifier = Modifier.weight(0.7f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Thickness") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = moq, onValueChange = { moq = it }, label = { Text("MOQ") }, singleLine = true, modifier = Modifier.weight(0.9f))
            }
            OutlinedTextField(
                value = priceRate,
                onValueChange = { priceRate = it },
                label = { Text("Price / Rate (₹) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Rate Unit", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Per Piece", "Per KG", "Per 1000 Pieces").forEach { unit ->
                    FilterChip(
                        selected = rateUnit == unit,
                        onClick = { rateUnit = unit },
                        label = { Text(unit, maxLines = 1) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Status Toggles
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    ToggleRow("Custom Printing Available", customPrinting) { customPrinting = it }
                    ToggleRow("Logo Printing", logoPrinting) { logoPrinting = it }
                    ToggleRow("In Stock", inStock) { inStock = it }
                    ToggleRow("Active (Visible on Storefront)", isActive) { isActive = it }
                    ToggleRow("Best Seller Badge", isBestSeller) { isBestSeller = it }
                    ToggleRow("New Arrival Badge", isNewArrival) { isNewArrival = it }
                }
            }

            // Variations Section
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Size & GSM Price Tiers (${variations.size})", style = MaterialTheme.typography.titleSmall)
                    variations.forEachIndexed { idx, v ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${v.sizeLabel} • ${v.gsm} — ₹${v.priceRate} (${v.rateUnit})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { variations.removeAt(idx) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove variation", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(value = varSize, onValueChange = { varSize = it }, label = { Text("Size") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = varGsm, onValueChange = { varGsm = it }, label = { Text("GSM") }, singleLine = true, modifier = Modifier.weight(0.8f))
                        OutlinedTextField(value = varRate, onValueChange = { varRate = it }, label = { Text("₹ Rate") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.8f))
                    }
                    OutlinedButton(
                        onClick = {
                            val r = varRate.toDoubleOrNull()
                            if (varSize.isNotBlank() && r != null) {
                                variations.add(
                                    ProductVariationEntity(
                                        productId = existing?.product?.id ?: 0,
                                        sizeLabel = varSize.trim(),
                                        gsm = varGsm.trim(),
                                        priceRate = r,
                                        rateUnit = rateUnit,
                                        moq = varMoq.ifBlank { moq }
                                    )
                                )
                                varSize = ""
                                varRate = ""
                            }
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Variation Tier")
                    }
                }
            }

            if (!formError.isNullOrBlank()) {
                Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val rate = priceRate.toDoubleOrNull()
                    val cat = selectedCategory
                    when {
                        name.isBlank() -> formError = "Please enter a product name."
                        cat == null -> formError = "Please select a category."
                        rate == null || rate <= 0.0 -> formError = "Please enter a valid numeric rate."
                        else -> {
                            val entity = ProductEntity(
                                id = existing?.product?.id ?: 0,
                                name = name.trim(),
                                categoryId = cat.id,
                                categoryName = cat.name,
                                description = description.trim().ifBlank { "High-quality custom printed ${cat.name} manufactured by Giriraj Printing Press." },
                                availableColors = availableColors.trim().ifBlank { "Yellow, White" },
                                material = material.trim(),
                                sizeDimensions = sizeDimensions.trim(),
                                gsm = gsm.trim(),
                                thickness = thickness.trim(),
                                handleType = handleType.trim(),
                                moq = moq.trim(),
                                priceRate = rate,
                                rateUnit = rateUnit,
                                customPrintingAvailable = customPrinting,
                                logoPrinting = logoPrinting,
                                inStock = inStock,
                                isActive = isActive,
                                isBestSeller = isBestSeller,
                                isNewArrival = isNewArrival,
                                isFeatured = existing?.product?.isFeatured ?: isBestSeller,
                                primaryColorHex = existing?.product?.primaryColorHex ?: cat.accentHex,
                                createdAt = existing?.product?.createdAt ?: System.currentTimeMillis()
                            )
                            val video = if (attachedVideoPath.isNotBlank() || videoInstagramUrl.isNotBlank()) {
                                ProductVideoEntity(
                                    title = attachedVideoTitle.ifBlank { "${entity.name} Demo" },
                                    description = entity.description.take(120),
                                    videoUri = attachedVideoPath,
                                    thumbnailUriOrRes = images.firstOrNull()?.uriOrResName ?: "bag_zari_aur_zewar",
                                    isResourceThumb = images.firstOrNull()?.isResource ?: true,
                                    instagramUrl = videoInstagramUrl.trim(),
                                    categoryTag = "Product Demo",
                                    durationLabel = "0:30"
                                )
                            } else null
                            onSave(entity, images.toList(), variations.toList(), video)
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PressBurgundy, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_product_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (existing == null) "Publish Carry Bag" else "Save Changes", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
