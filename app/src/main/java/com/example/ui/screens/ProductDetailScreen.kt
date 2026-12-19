package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.ProductEntity
import com.example.data.db.ProductVideoEntity
import com.example.data.db.ProductWithDetails
import com.example.ui.components.BrandMediaImage
import com.example.ui.components.SmallPillBadge
import com.example.ui.components.colorSwatchForName
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.PressBurgundy
import com.example.ui.theme.VerifiedForest
import com.example.ui.theme.VerifiedForestBg
import com.example.ui.theme.WhatsAppGreen
import com.example.util.InstagramHelper
import com.example.util.MediaStorageManager
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
    item: ProductWithDetails,
    instagramFallbackUrl: String,
    onBack: () -> Unit,
    onPlayVideo: (ProductVideoEntity) -> Unit,
    onEnquireWhatsApp: (ProductEntity, String, String, String, String) -> Unit,
    onCustomRequirement: (ProductEntity) -> Unit,
    onBookOrder: (Int, String, String, String, Double, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val product = item.product
    val images = item.orderedImages
    val pagerState = rememberPagerState(pageCount = { images.size.coerceAtLeast(1) })

    val colorOptions = item.colorList.ifEmpty { listOf("Yellow", "White", "Black") }
    var selectedColor by remember(product.id) { mutableStateOf(colorOptions.first()) }
    var selectedVariationIndex by remember(product.id) { mutableStateOf(if (item.variations.isNotEmpty()) 0 else -1) }
    var quantityInput by remember(product.id) { mutableStateOf(product.moq) }

    val activeVariation = item.variations.getOrNull(selectedVariationIndex)
    val displaySize = activeVariation?.sizeLabel ?: product.sizeDimensions
    val displayGsm = activeVariation?.gsm ?: product.gsm
    val displayRate = activeVariation?.priceRate ?: product.priceRate
    val displayUnit = activeVariation?.rateUnit ?: product.rateUnit
    val displayMoq = activeVariation?.moq ?: product.moq

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1
                    )
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Multi-Photo Carousel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.22f)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { idx ->
                    val img = images.getOrNull(idx)
                    BrandMediaImage(
                        uriOrResName = img?.uriOrResName ?: "",
                        isResource = img?.isResource ?: false,
                        contentDescription = img?.label?.ifBlank { product.name } ?: product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (images.size > 1) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CharcoalInk.copy(alpha = 0.72f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${images.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Thumbnail selector strip
            if (images.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(images) { idx, img ->
                        val selected = idx == pagerState.currentPage
                        BrandMediaImage(
                            uriOrResName = img.uriOrResName,
                            isResource = img.isResource,
                            contentDescription = img.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Badges + Title + Price
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        SmallPillBadge(product.categoryName, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        SmallPillBadge(
                            if (product.inStock) "IN STOCK" else "MADE TO ORDER",
                            if (product.inStock) VerifiedForestBg else MaterialTheme.colorScheme.secondaryContainer,
                            if (product.inStock) VerifiedForest else CharcoalInk
                        )
                    }
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = MediaStorageManager.formatPrice(displayRate, displayUnit),
                            style = MaterialTheme.typography.displayMedium.copy(color = MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            text = "MOQ: $displayMoq",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                // Available Colors Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select Color: $selectedColor",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(colorOptions) { colorName ->
                            val isSelected = colorName == selectedColor
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedColor = colorName }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(colorSwatchForName(colorName))
                                            .border(0.8.dp, Color.Black.copy(alpha = 0.25f), CircleShape)
                                    )
                                    Text(
                                        text = colorName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Size / GSM Variations
                if (item.variations.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Select Size & GSM Option",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        item.variations.forEachIndexed { idx, v ->
                            val selected = idx == selectedVariationIndex
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedVariationIndex = idx }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("${v.sizeLabel} • ${v.gsm}", style = MaterialTheme.typography.titleSmall)
                                        Text("MOQ: ${v.moq}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = MediaStorageManager.formatPrice(v.priceRate, v.rateUnit),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (selected) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Preferred Order Quantity Input
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = { quantityInput = it },
                    label = { Text("Required Quantity for Quotation") },
                    placeholder = { Text("e.g. 2000 Pieces or 100 KG") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Technical Specifications Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Specifications", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        SpecRow("Material", product.material)
                        HorizontalDivider()
                        SpecRow("Size (W × H × G)", displaySize)
                        HorizontalDivider()
                        SpecRow("GSM", displayGsm)
                        HorizontalDivider()
                        SpecRow("Thickness", product.thickness)
                        HorizontalDivider()
                        SpecRow("Handle Type", product.handleType)
                        HorizontalDivider()
                        SpecRow("Custom Printing", if (product.customPrintingAvailable) "Available (Single & Multicolor)" else "Plain")
                        HorizontalDivider()
                        SpecRow("Logo Printing", if (product.logoPrinting) "Yes — Send Logo on WhatsApp" else "Optional")
                        HorizontalDivider()
                        SpecRow("Minimum Order", displayMoq)
                    }
                }

                // Description
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Product Description", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Product Videos Section
                if (item.videos.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Product Videos & Reels", style = MaterialTheme.typography.titleMedium)
                        item.videos.forEach { vid ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPlayVideo(vid) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    ) {
                                        BrandMediaImage(
                                            uriOrResName = vid.thumbnailUriOrRes,
                                            isResource = vid.isResourceThumb,
                                            contentDescription = vid.title,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(vid.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                        Text(vid.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Watch Video • ${vid.durationLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable {
                                                if (vid.videoUri.isBlank() && vid.instagramUrl.isNotBlank()) {
                                                    InstagramHelper.openUrl(context, vid.instagramUrl.ifBlank { instagramFallbackUrl })
                                                } else {
                                                    onPlayVideo(vid)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Dual CTA Bar — the two prominent requested buttons
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onEnquireWhatsApp(
                            product,
                            displaySize,
                            displayGsm,
                            selectedColor,
                            quantityInput
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("enquire_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ENQUIRE ON WHATSAPP", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
                OutlinedButton(
                    onClick = { onCustomRequirement(product) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, PressBurgundy),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PressBurgundy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("custom_requirement_button")
                ) {
                    Icon(Icons.Rounded.DesignServices, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("SEND CUSTOM REQUIREMENT", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.55f)
        )
    }
}
