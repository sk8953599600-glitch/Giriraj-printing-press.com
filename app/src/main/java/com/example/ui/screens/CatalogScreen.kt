package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.db.CategoryEntity
import com.example.data.db.ProductWithDetails
import com.example.ui.components.ProductShowcaseCard
import com.example.util.MediaStorageManager

@Composable
fun CatalogScreen(
    categories: List<CategoryEntity>,
    products: List<ProductWithDetails>,
    selectedCategoryId: Int?,
    searchQuery: String,
    compareIds: Set<Int>,
    onCategorySelected: (Int?) -> Unit,
    onSearchChange: (String) -> Unit,
    onProductClick: (Int) -> Unit,
    onProductWhatsApp: (ProductWithDetails) -> Unit,
    onToggleCompare: (Int) -> Unit,
    onClearCompare: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sortMode by remember { mutableStateOf("Featured") }
    var showCompareDialog by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, selectedCategoryId, searchQuery, sortMode) {
        val base = products.filter { item ->
            val p = item.product
            val matchesCat = selectedCategoryId == null || p.categoryId == selectedCategoryId
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.categoryName.lowercase().contains(q) ||
                p.material.lowercase().contains(q) ||
                p.gsm.lowercase().contains(q) ||
                p.availableColors.lowercase().contains(q)
            matchesCat && matchesQuery
        }
        when (sortMode) {
            "Price ↑" -> base.sortedBy { it.product.priceRate }
            "Price ↓" -> base.sortedByDescending { it.product.priceRate }
            "GSM ↓" -> base.sortedByDescending { it.product.gsm.filter { c -> c.isDigit() }.toIntOrNull() ?: 0 }
            else -> base
        }
    }

    val comparedProducts = remember(products, compareIds) {
        products.filter { compareIds.contains(it.product.id) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(top = 12.dp, bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Carry Bag Catalog",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${filteredProducts.size} carry bags • Tap ⇄ to compare sizes & GSM",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search BOPP, Non-Woven, 80 GSM, Yellow…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("catalog_search_input")
                )
                Spacer(Modifier.height(10.dp))
                // 10 Category Filter Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { onCategorySelected(null) },
                            label = { Text("All Bags") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                    items(categories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { onCategorySelected(if (selectedCategoryId == cat.id) null else cat.id) },
                            label = { Text(cat.name.removeSuffix(" Carry Bags")) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                // Sort row
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf("Featured", "Price ↑", "Price ↓", "GSM ↓")) { option ->
                        FilterChip(
                            selected = sortMode == option,
                            onClick = { sortMode = option },
                            label = { Text(option, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                        Icon(
                            Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("No carry bags match your filter", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("Try clearing your search or selecting another category.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            onCategorySelected(null)
                            onSearchChange("")
                        }) {
                            Text("Show All Carry Bags")
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 168.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 14.dp,
                        bottom = if (comparedProducts.isNotEmpty()) 164.dp else 110.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts, key = { it.product.id }) { item ->
                        ProductShowcaseCard(
                            item = item,
                            onClick = { onProductClick(item.product.id) },
                            onWhatsAppClick = { onProductWhatsApp(item) },
                            isCompared = compareIds.contains(item.product.id),
                            onToggleCompare = { onToggleCompare(item.product.id) }
                        )
                    }
                }
            }
        }

        // Floating Compare Sizes & GSM Tray
        if (comparedProducts.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Compare ${comparedProducts.size}/3 Bags",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                        Text(
                            text = comparedProducts.joinToString(" vs ") { it.product.gsm },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onClearCompare) {
                            Text("Clear", color = Color.White)
                        }
                        Button(
                            onClick = { showCompareDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Compare")
                        }
                    }
                }
            }
        }
    }

    if (showCompareDialog && comparedProducts.isNotEmpty()) {
        CompareBagsDialog(
            items = comparedProducts,
            onDismiss = { showCompareDialog = false },
            onSelectBag = {
                showCompareDialog = false
                onProductClick(it)
            }
        )
    }
}

@Composable
private fun CompareBagsDialog(
    items: List<ProductWithDetails>,
    onDismiss: () -> Unit,
    onSelectBag: (Int) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Compare Sizes & GSM", style = MaterialTheme.typography.headlineMedium)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close comparison")
                    }
                }
                Spacer(Modifier.height(10.dp))
                Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    CompareRow("Product", items.map { it.product.name }, isHeader = true)
                    HorizontalDivider()
                    CompareRow("Category", items.map { it.product.categoryName.removeSuffix(" Carry Bags") })
                    HorizontalDivider()
                    CompareRow("Size", items.map { it.product.sizeDimensions })
                    HorizontalDivider()
                    CompareRow("GSM", items.map { it.product.gsm })
                    HorizontalDivider()
                    CompareRow("Material", items.map { it.product.material })
                    HorizontalDivider()
                    CompareRow("Handle", items.map { it.product.handleType })
                    HorizontalDivider()
                    CompareRow("MOQ", items.map { it.product.moq })
                    HorizontalDivider()
                    CompareRow("Rate", items.map { MediaStorageManager.formatPrice(it.product.priceRate, it.product.rateUnit) })
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Spacer(Modifier.width(92.dp))
                        items.forEach { item ->
                            Button(
                                onClick = { onSelectBag(item.product.id) },
                                modifier = Modifier.width(136.dp).height(48.dp)
                            ) {
                                Text("View Bag", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareRow(label: String, values: List<String>, isHeader: Boolean = false) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.width(92.dp)
        )
        values.forEach { v ->
            Text(
                text = v,
                style = if (isHeader) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .width(144.dp)
                    .padding(end = 8.dp)
            )
        }
    }
}
