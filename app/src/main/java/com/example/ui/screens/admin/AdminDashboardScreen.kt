package com.example.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.AdSenseSettingsEntity
import com.example.data.db.AdminSettingsEntity
import com.example.data.db.BannerEntity
import com.example.data.db.BlogArticleEntity
import com.example.data.db.CategoryEntity
import com.example.data.db.CustomerEntity
import com.example.data.db.EnquiryEntity
import com.example.data.db.InstagramAccountEntity
import com.example.data.db.InstagramReelEntity
import com.example.data.db.OrderStatus
import com.example.data.db.OrderWithDetails
import com.example.data.db.PolicyPageEntity
import com.example.data.db.ProductEntity
import com.example.data.db.ProductImageEntity
import com.example.data.db.ProductVariationEntity
import com.example.data.db.ProductVideoEntity
import com.example.data.db.ProductWithDetails
import com.example.data.db.WebsiteSettingsEntity
import com.example.ui.components.BrandMediaImage
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.PressBurgundy
import com.example.ui.theme.WhatsAppGreen
import com.example.util.MediaStorageManager

private enum class AdminModule(val title: String) {
    OVERVIEW("Dashboard Overview"),
    ORDERS("Order Management"),
    ADD_PRODUCT("Add New Product"),
    MANAGE_PRODUCTS("Manage Products"),
    CATEGORIES("Product Categories"),
    IMAGE_GALLERY("Image Gallery"),
    INSTAGRAM_SYNC("Instagram Account & Reels Sync"),
    VIDEOS("Video / Reels Management"),
    ARTICLES("Carry Bag Guides CMS"),
    POLICIES("Policy Pages Editor"),
    ADSENSE("Google AdSense & SEO"),
    WHATSAPP("WhatsApp Settings"),
    INSTAGRAM("Instagram Settings"),
    BANNERS("Homepage Banners"),
    ENQUIRIES("Customer Enquiries"),
    SETTINGS("Website & UPI Settings")
}

@Composable
fun AdminDashboardScreen(
    settings: WebsiteSettingsEntity,
    adminOrderSettings: AdminSettingsEntity,
    adSenseSettings: AdSenseSettingsEntity,
    instagramAccount: InstagramAccountEntity,
    instagramReels: List<InstagramReelEntity>,
    isSyncingInstagram: Boolean,
    articles: List<BlogArticleEntity>,
    policyPages: List<PolicyPageEntity>,
    categories: List<CategoryEntity>,
    products: List<ProductWithDetails>,
    images: List<ProductImageEntity>,
    videos: List<ProductVideoEntity>,
    banners: List<BannerEntity>,
    enquiries: List<EnquiryEntity>,
    orders: List<OrderWithDetails>,
    customers: List<CustomerEntity>,
    onImportImage: suspend (Uri) -> String?,
    onImportVideo: suspend (Uri) -> String?,
    onSaveProduct: (ProductEntity, List<ProductImageEntity>, List<ProductVariationEntity>, ProductVideoEntity?, () -> Unit) -> Unit,
    onDeleteProduct: (ProductWithDetails) -> Unit,
    onToggleProductActive: (Int, Boolean) -> Unit,
    onToggleProductStock: (Int, Boolean) -> Unit,
    onSaveCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onAddGalleryImages: (Int, List<Uri>) -> Unit,
    onDeleteGalleryImage: (ProductImageEntity) -> Unit,
    onSaveVideo: (ProductVideoEntity) -> Unit,
    onDeleteVideo: (ProductVideoEntity) -> Unit,
    onConnectInstagram: () -> Unit,
    onDisconnectInstagram: () -> Unit,
    onSyncInstagramNow: () -> Unit,
    onToggleInstagramAutoSync: (Boolean) -> Unit,
    onAddManualInstagramReel: (String, String) -> Unit,
    onToggleInstagramReelVisibility: (Int, Boolean) -> Unit,
    onDeleteInstagramReel: (InstagramReelEntity) -> Unit,
    onRefreshInstagramGallery: () -> Unit,
    onSaveBanner: (BannerEntity) -> Unit,
    onDeleteBanner: (BannerEntity) -> Unit,
    onUpdateEnquiryStatus: (Int, String) -> Unit,
    onDeleteEnquiry: (EnquiryEntity) -> Unit,
    onUpdateOrderStatus: (Int, String, String) -> Unit,
    onVerifyPayment: (Int, Int, String, String) -> Unit,
    onNotifyCustomerWhatsApp: (OrderWithDetails) -> Unit,
    onResendAdminWhatsApp: (OrderWithDetails) -> Unit,
    onSaveSettings: (WebsiteSettingsEntity) -> Unit,
    onSaveAdminOrderSettings: (AdminSettingsEntity) -> Unit,
    onSaveAdSenseSettings: (AdSenseSettingsEntity) -> Unit,
    onSaveArticle: (BlogArticleEntity) -> Unit,
    onToggleArticlePublished: (Int, Boolean) -> Unit,
    onDeleteArticle: (BlogArticleEntity) -> Unit,
    onSavePolicyPage: (PolicyPageEntity) -> Unit,
    onChangePin: (String, String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeModule by remember { mutableStateOf(AdminModule.OVERVIEW) }
    var editingProduct by remember { mutableStateOf<ProductWithDetails?>(null) }
    var productToDelete by remember { mutableStateOf<ProductWithDetails?>(null) }

    if (activeModule != AdminModule.OVERVIEW) {
        BackHandler {
            editingProduct = null
            activeModule = AdminModule.OVERVIEW
        }
    }

    if (activeModule == AdminModule.ADD_PRODUCT) {
        AdminProductEditorScreen(
            existing = editingProduct,
            categories = categories,
            onImportImage = onImportImage,
            onImportVideo = onImportVideo,
            onSave = { p, imgs, vars, vid ->
                onSaveProduct(p, imgs, vars, vid) {
                    editingProduct = null
                    activeModule = AdminModule.MANAGE_PRODUCTS
                }
            },
            onCancel = {
                editingProduct = null
                activeModule = AdminModule.OVERVIEW
            },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = PressBurgundy, contentColor = Color.White) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    if (activeModule != AdminModule.OVERVIEW) {
                        IconButton(onClick = { activeModule = AdminModule.OVERVIEW }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Overview", tint = Color.White)
                        }
                    } else {
                        Icon(Icons.Rounded.Dashboard, contentDescription = null, tint = MetallicGold, modifier = Modifier.padding(horizontal = 8.dp))
                    }
                    Column {
                        Text(activeModule.title, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Giriraj Printing Press • Admin", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                }
                IconButton(onClick = onLogout, modifier = Modifier.testTag("admin_logout_button")) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Log out", tint = Color.White)
                }
            }
        }

        when (activeModule) {
            AdminModule.OVERVIEW -> {
                val activeCount = products.count { it.product.isActive }
                val newOrders = orders.count { it.order.orderStatus == OrderStatus.NEW_ORDER }
                val newEnquiries = enquiries.count { it.status == "New" }

                val menuItems = listOf(
                    Triple("Order Management & Customers", "${orders.size} orders ($newOrders new) • ${customers.size} customers", AdminModule.ORDERS to Icons.Rounded.ReceiptLong),
                    Triple("Add New Product", "Upload bag photos, video & rates", AdminModule.ADD_PRODUCT to Icons.Rounded.AddBox),
                    Triple("Manage Products", "${products.size} bags ($activeCount active)", AdminModule.MANAGE_PRODUCTS to Icons.Rounded.Inventory2),
                    Triple("Product Categories", "${categories.size} carry bag categories", AdminModule.CATEGORIES to Icons.Rounded.Category),
                    Triple("Image Gallery", "${images.size} photos uploaded", AdminModule.IMAGE_GALLERY to Icons.Rounded.Collections),
                    Triple("Instagram Account & Reels Sync", "${instagramAccount.connectionStatus} • ${instagramReels.size} Reels", AdminModule.INSTAGRAM_SYNC to Icons.Rounded.CameraAlt),
                    Triple("Video / Reels Management", "${videos.size} press & demo videos", AdminModule.VIDEOS to Icons.Rounded.VideoLibrary),
                    Triple("Carry Bag Guides CMS", "${articles.count { it.isPublished }} published • ${articles.size} total", AdminModule.ARTICLES to Icons.AutoMirrored.Rounded.MenuBook),
                    Triple("Policy Pages Editor", "${policyPages.size} AdSense-required pages", AdminModule.POLICIES to Icons.Rounded.Policy),
                    Triple("Google AdSense & SEO", "${adSenseSettings.verificationStatus} • ads.txt / sitemap.xml", AdminModule.ADSENSE to Icons.Rounded.Campaign),
                    Triple("WhatsApp Number Settings", settings.whatsappNumber, AdminModule.WHATSAPP to Icons.Rounded.Chat),
                    Triple("Instagram Link Settings", settings.instagramHandle, AdminModule.INSTAGRAM to Icons.Rounded.CameraAlt),
                    Triple("Homepage Banner Management", "${banners.size} hero banners", AdminModule.BANNERS to Icons.Rounded.ViewCarousel),
                    Triple("Customer Enquiries", "$newEnquiries new • ${enquiries.size} total", AdminModule.ENQUIRIES to Icons.Rounded.Inbox),
                    Triple("Website, UPI & PIN Settings", "UPI: ${adminOrderSettings.upiId}", AdminModule.SETTINGS to Icons.Rounded.Settings)
                )

                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiCard("Orders", "${orders.size}", "$newOrders New", Modifier.weight(1f))
                            KpiCard("Customers", "${customers.size}", "Registered", Modifier.weight(1f))
                            KpiCard("Products", "${products.size}", "$activeCount Active", Modifier.weight(1f))
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Local Room SQLite database & app media storage active. All orders, payments, customers, and status history persist permanently on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    items(menuItems) { (title, sub, targetAndIcon) ->
                        AdminHubRow(
                            title = title,
                            subtitle = sub,
                            icon = targetAndIcon.second,
                            onClick = {
                                if (targetAndIcon.first == AdminModule.ADD_PRODUCT) editingProduct = null
                                activeModule = targetAndIcon.first
                            }
                        )
                    }
                }
            }

            AdminModule.ORDERS -> AdminOrderManagementSection(
                orders = orders,
                customers = customers,
                onUpdateOrderStatus = onUpdateOrderStatus,
                onVerifyPayment = onVerifyPayment,
                onNotifyCustomerWhatsApp = onNotifyCustomerWhatsApp,
                onResendAdminWhatsApp = onResendAdminWhatsApp
            )

            AdminModule.MANAGE_PRODUCTS -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                editingProduct = null
                                activeModule = AdminModule.ADD_PRODUCT
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PressBurgundy, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Rounded.AddBox, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Add New Carry Bag")
                        }
                    }
                    items(products, key = { it.product.id }) { item ->
                        val p = item.product
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    BrandMediaImage(
                                        uriOrResName = item.coverImage?.uriOrResName ?: "",
                                        isResource = item.coverImage?.isResource ?: false,
                                        contentDescription = p.name,
                                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${p.categoryName} • ${p.gsm}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                        Text(MediaStorageManager.formatPrice(p.priceRate, p.rateUnit), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = {
                                        editingProduct = item
                                        activeModule = AdminModule.ADD_PRODUCT
                                    }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit ${p.name}", tint = PressBurgundy)
                                    }
                                    IconButton(onClick = { productToDelete = item }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete ${p.name}", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Active", style = MaterialTheme.typography.labelSmall)
                                        Switch(checked = p.isActive, onCheckedChange = { onToggleProductActive(p.id, it) })
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("In Stock", style = MaterialTheme.typography.labelSmall)
                                        Switch(checked = p.inStock, onCheckedChange = { onToggleProductStock(p.id, it) })
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AdminModule.CATEGORIES -> AdminCategoriesSection(categories, onSaveCategory, onDeleteCategory)
            AdminModule.IMAGE_GALLERY -> AdminImageGallerySection(images, products, onAddGalleryImages, onDeleteGalleryImage)
            AdminModule.INSTAGRAM_SYNC -> AdminInstagramReelsSection(
                account = instagramAccount,
                reels = instagramReels,
                isSyncing = isSyncingInstagram,
                onConnectInstagram = onConnectInstagram,
                onDisconnectInstagram = onDisconnectInstagram,
                onSyncNow = onSyncInstagramNow,
                onToggleAutoSync = onToggleInstagramAutoSync,
                onAddManualReel = onAddManualInstagramReel,
                onToggleReelVisibility = onToggleInstagramReelVisibility,
                onDeleteReel = onDeleteInstagramReel,
                onRefreshGallery = onRefreshInstagramGallery
            )
            AdminModule.INSTAGRAM_SYNC -> AdminInstagramReelsSection(
                account = instagramAccount,
                reels = instagramReels,
                isSyncing = isSyncingInstagram,
                onConnectInstagram = onConnectInstagram,
                onDisconnectInstagram = onDisconnectInstagram,
                onSyncNow = onSyncInstagramNow,
                onToggleAutoSync = onToggleInstagramAutoSync,
                onAddManualReel = onAddManualInstagramReel,
                onToggleReelVisibility = onToggleInstagramReelVisibility,
                onDeleteReel = onDeleteInstagramReel,
                onRefreshGallery = onRefreshInstagramGallery
            )
            AdminModule.VIDEOS -> AdminVideosSection(videos, onImportImage, onImportVideo, onSaveVideo, onDeleteVideo)
            AdminModule.ARTICLES -> AdminArticlesCmsSection(articles, onSaveArticle, onToggleArticlePublished, onDeleteArticle)
            AdminModule.POLICIES -> AdminPolicyPagesEditorSection(policyPages, onSavePolicyPage)
            AdminModule.ADSENSE -> AdminAdSenseSettingsSection(adSenseSettings, settings, articles, policyPages, onSaveAdSenseSettings)
            AdminModule.WHATSAPP -> AdminSettingsSection(settings, adminOrderSettings, "whatsapp", onSaveSettings, onSaveAdminOrderSettings, onChangePin)
            AdminModule.INSTAGRAM -> AdminSettingsSection(settings, adminOrderSettings, "instagram", onSaveSettings, onSaveAdminOrderSettings, onChangePin)
            AdminModule.BANNERS -> AdminBannersSection(banners, onImportImage, onSaveBanner, onDeleteBanner)
            AdminModule.ENQUIRIES -> AdminEnquiriesSection(enquiries, settings, onUpdateEnquiryStatus, onDeleteEnquiry)
            AdminModule.SETTINGS -> AdminSettingsSection(settings, adminOrderSettings, "all", onSaveSettings, onSaveAdminOrderSettings, onChangePin)
            AdminModule.ADD_PRODUCT -> Unit
        }
    }

    productToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Delete Carry Bag?") },
            text = { Text("This will permanently remove \"${target.product.name}\" and its saved photos.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteProduct(target)
                    productToDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun KpiCard(label: String, value: String, sub: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineLarge.copy(color = PressBurgundy))
            Text(sub, style = MaterialTheme.typography.labelSmall, color = WhatsAppGreen)
        }
    }
}

@Composable
private fun AdminHubRow(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = PressBurgundy, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
