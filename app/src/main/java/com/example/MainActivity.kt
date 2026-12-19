package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.InstagramReelEntity
import com.example.data.db.ProductVideoEntity
import com.example.ui.components.CustomRequirementDialog
import com.example.ui.components.FloatingWhatsAppButton
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CustomerAuthDialog
import com.example.ui.screens.CustomerProfileOrdersScreen
import com.example.ui.screens.GuidesListScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InstagramReelEmbedDialog
import com.example.ui.screens.OrderBookingScreen
import com.example.ui.screens.PolicyPageScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.VideoGalleryScreen
import com.example.ui.screens.VideoPlayerDialog
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminLoginScreen
import com.example.ui.theme.GirirajTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.GirirajViewModel
import com.example.viewmodel.MainTab
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    private val pendingOAuthUri = MutableStateFlow<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        captureOAuthIntent(intent)
        setContent {
            GirirajTheme {
                GirirajAppRoot(pendingOAuthUri = pendingOAuthUri)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureOAuthIntent(intent)
    }

    private fun captureOAuthIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "girirajbags" && data.host == "instagram-auth") {
            pendingOAuthUri.value = data
        }
    }
}

@Composable
private fun GirirajAppRoot(
    pendingOAuthUri: MutableStateFlow<Uri?>,
    viewModel: GirirajViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val adminOrderSettings by viewModel.adminSettings.collectAsStateWithLifecycle()
    val adSenseSettings by viewModel.adSenseSettings.collectAsStateWithLifecycle()
    val instagramAccount by viewModel.instagramAccount.collectAsStateWithLifecycle()
    val allInstagramReels by viewModel.allInstagramReels.collectAsStateWithLifecycle()
    val visibleInstagramReels by viewModel.visibleInstagramReels.collectAsStateWithLifecycle()
    val isSyncingInstagram by viewModel.isSyncingInstagram.collectAsStateWithLifecycle()
    val allArticles by viewModel.allArticles.collectAsStateWithLifecycle()
    val publishedArticles by viewModel.publishedArticles.collectAsStateWithLifecycle()
    val policyPages by viewModel.policyPages.collectAsStateWithLifecycle()
    val activeBanners by viewModel.activeBanners.collectAsStateWithLifecycle()
    val allBanners by viewModel.allBanners.collectAsStateWithLifecycle()
    val activeCategories by viewModel.activeCategories.collectAsStateWithLifecycle()
    val allCategories by viewModel.allCategories.collectAsStateWithLifecycle()
    val activeProducts by viewModel.activeProducts.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val allImages by viewModel.allImages.collectAsStateWithLifecycle()
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    val allEnquiries by viewModel.allEnquiries.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()

    val currentCustomer by viewModel.currentCustomer.collectAsStateWithLifecycle()
    val customerAddresses by viewModel.customerAddresses.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrders.collectAsStateWithLifecycle()
    val otpState by viewModel.otpState.collectAsStateWithLifecycle()
    val showCustomerAuthModal by viewModel.showCustomerAuthModal.collectAsStateWithLifecycle()
    val lastCreatedOrder by viewModel.lastCreatedOrder.collectAsStateWithLifecycle()
    val isSubmittingOrder by viewModel.isSubmittingOrder.collectAsStateWithLifecycle()

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val catalogSearch by viewModel.catalogSearch.collectAsStateWithLifecycle()
    val compareIds by viewModel.compareProductIds.collectAsStateWithLifecycle()
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val showCustomDialog by viewModel.showCustomReqDialog.collectAsStateWithLifecycle()
    val customPrefillProduct by viewModel.customReqPrefillProduct.collectAsStateWithLifecycle()

    var playingVideo by remember { mutableStateOf<ProductVideoEntity?>(null) }
    var playingInstagramReel by remember { mutableStateOf<InstagramReelEntity?>(null) }

    val oauthUri by pendingOAuthUri.collectAsStateWithLifecycle()
    LaunchedEffect(oauthUri) {
        oauthUri?.let { uri ->
            pendingOAuthUri.value = null
            viewModel.handleInstagramOAuthCallback(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (currentScreen == AppScreen.Root && selectedTab != MainTab.HOME) {
        BackHandler { viewModel.navigateBack() }
    }

    val navItems = remember {
        listOf(
            Triple(MainTab.HOME, "Home", Icons.Rounded.Home to Icons.Outlined.Home),
            Triple(MainTab.CATALOG, "Catalog", Icons.Rounded.GridView to Icons.Outlined.GridView),
            Triple(MainTab.REELS, "Reels", Icons.Rounded.VideoLibrary to Icons.Outlined.VideoLibrary),
            Triple(MainTab.ORDERS, "Orders", Icons.Rounded.ReceiptLong to Icons.Outlined.ReceiptLong),
            Triple(MainTab.ADMIN, "Admin", Icons.Rounded.AdminPanelSettings to Icons.Outlined.AdminPanelSettings)
        )
    }

    val isSubScreenOpen = currentScreen !is AppScreen.Root
    val showWhatsAppFab = !isSubScreenOpen && selectedTab != MainTab.ADMIN

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && !isSubScreenOpen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_${label.lowercase()}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showWhatsAppFab) {
                    FloatingWhatsAppButton(onClick = { viewModel.openGeneralWhatsApp(context) })
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isSubScreenOpen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(1f))
                        navItems.forEach { (tab, label, icons) ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${label.lowercase()}")
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                        targetState = Pair(currentScreen, selectedTab),
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                        },
                        label = "screen_transition"
                    ) { (screen, tab) ->
                        when (screen) {
                            is AppScreen.ProductDetail -> {
                                val detailItem = allProducts.firstOrNull { it.product.id == screen.productId }
                                if (detailItem != null) {
                                    ProductDetailScreen(
                                        item = detailItem,
                                        instagramFallbackUrl = settings.instagramUrl,
                                        onBack = { viewModel.navigateBack() },
                                        onPlayVideo = { playingVideo = it },
                                        onEnquireWhatsApp = { product, size, gsm, color, qty ->
                                            viewModel.enquireProductOnWhatsApp(context, product, size, gsm, color, qty)
                                        },
                                        onCustomRequirement = { viewModel.openCustomRequirement(it) },
                                        onBookOrder = { pid, size, gsm, color, rate, unit ->
                                            viewModel.openOrderBooking(pid, size, gsm, color, rate, unit)
                                        }
                                    )
                                } else {
                                    LaunchedEffect(Unit) { viewModel.navigateBack() }
                                }
                            }

                            is AppScreen.OrderBooking -> {
                                val item = allProducts.firstOrNull { it.product.id == screen.productId }
                                if (item != null) {
                                    OrderBookingScreen(
                                        productItem = item,
                                        initialSize = screen.initialSize,
                                        initialGsm = screen.initialGsm,
                                        initialColor = screen.initialColor,
                                        initialRate = screen.initialRate,
                                        initialRateUnit = screen.initialRateUnit,
                                        customer = currentCustomer,
                                        savedAddresses = customerAddresses,
                                        adminOrderSettings = adminOrderSettings,
                                        isSubmitting = isSubmittingOrder,
                                        confirmedOrder = lastCreatedOrder,
                                        onBack = { viewModel.navigateBack() },
                                        onImportImage = { viewModel.importOptimizedImage(it) },
                                        onRequireCustomerLogin = { onOk -> viewModel.openCustomerAuthModal(onOk) },
                                        onSubmitOrder = { draft -> viewModel.submitOrder(context, draft) },
                                        onOpenMyOrders = { viewModel.selectTab(MainTab.ORDERS) },
                                        onResendWhatsApp = { viewModel.sendOrderWhatsApp(context, it) }
                                    )
                                } else {
                                    LaunchedEffect(Unit) { viewModel.navigateBack() }
                                }
                            }

                            is AppScreen.GuidesList -> {
                                GuidesListScreen(
                                    articles = publishedArticles,
                                    adSenseSettings = adSenseSettings,
                                    onBack = { viewModel.navigateBack() },
                                    onArticleClick = { viewModel.openArticleDetail(it) }
                                )
                            }

                            is AppScreen.ArticleDetail -> {
                                val article = allArticles.firstOrNull { it.id == screen.articleId }
                                if (article != null) {
                                    ArticleDetailScreen(
                                        article = article,
                                        relatedArticles = publishedArticles.filter { it.id != article.id },
                                        adSenseSettings = adSenseSettings,
                                        onBack = { viewModel.navigateBack() },
                                        onSelectRelated = { viewModel.openArticleDetail(it) },
                                        onExploreCatalog = { viewModel.openCatalogWithCategory(null) }
                                    )
                                } else {
                                    LaunchedEffect(Unit) { viewModel.navigateBack() }
                                }
                            }

                            is AppScreen.PolicyPage -> {
                                val page = policyPages.firstOrNull { it.slug == screen.slug }
                                if (page != null) {
                                    PolicyPageScreen(
                                        page = page,
                                        allPolicies = policyPages,
                                        onBack = { viewModel.navigateBack() },
                                        onSwitchPolicy = { viewModel.openPolicyPage(it) }
                                    )
                                } else {
                                    LaunchedEffect(Unit) { viewModel.navigateBack() }
                                }
                            }

                            AppScreen.Root -> {
                                when (tab) {
                                    MainTab.HOME -> HomeScreen(
                                        settings = settings,
                                        banners = activeBanners,
                                        categories = activeCategories,
                                        products = activeProducts,
                                        videos = allVideos,
                                        instagramReels = visibleInstagramReels,
                                        articles = publishedArticles,
                                        policyPages = policyPages,
                                        adSenseSettings = adSenseSettings,
                                        onProductClick = { viewModel.openProductDetail(it) },
                                        onCategoryClick = { viewModel.openCatalogWithCategory(it) },
                                        onOpenReels = { viewModel.selectTab(MainTab.REELS) },
                                        onPlayVideo = { playingVideo = it },
                                        onOpenInstagramReel = { playingInstagramReel = it },
                                        onOpenGuides = { viewModel.openGuidesList() },
                                        onArticleClick = { viewModel.openArticleDetail(it) },
                                        onPolicyClick = { viewModel.openPolicyPage(it) },
                                        onOpenCustomRequirement = { viewModel.openCustomRequirement(null) },
                                        onWhatsAppGeneral = { viewModel.openGeneralWhatsApp(context) },
                                        onProductWhatsApp = { item ->
                                            val p = item.product
                                            viewModel.enquireProductOnWhatsApp(
                                                context = context,
                                                product = p,
                                                selectedSize = p.sizeDimensions,
                                                selectedGsm = p.gsm,
                                                selectedColor = item.colorList.firstOrNull() ?: "White",
                                                quantity = p.moq
                                            )
                                        }
                                    )

                                    MainTab.CATALOG -> CatalogScreen(
                                        categories = activeCategories,
                                        products = activeProducts,
                                        selectedCategoryId = categoryFilter,
                                        searchQuery = catalogSearch,
                                        compareIds = compareIds,
                                        onCategorySelected = { viewModel.setCategoryFilter(it) },
                                        onSearchChange = { viewModel.setCatalogSearch(it) },
                                        onProductClick = { viewModel.openProductDetail(it) },
                                        onProductWhatsApp = { item ->
                                            val p = item.product
                                            viewModel.enquireProductOnWhatsApp(
                                                context = context,
                                                product = p,
                                                selectedSize = p.sizeDimensions,
                                                selectedGsm = p.gsm,
                                                selectedColor = item.colorList.firstOrNull() ?: "White",
                                                quantity = p.moq
                                            )
                                        },
                                        onToggleCompare = { viewModel.toggleCompareProduct(it) },
                                        onClearCompare = { viewModel.clearCompare() }
                                    )

                                    MainTab.REELS -> VideoGalleryScreen(
                                        videos = allVideos,
                                        instagramReels = visibleInstagramReels,
                                        instagramAccount = instagramAccount,
                                        settings = settings,
                                        onPlayVideo = { playingVideo = it },
                                        onOpenInstagramReelFull = { playingInstagramReel = it },
                                        onWhatsAppGeneral = { viewModel.openGeneralWhatsApp(context) }
                                    )

                                    MainTab.ORDERS -> CustomerProfileOrdersScreen(
                                        customer = currentCustomer,
                                        addresses = customerAddresses,
                                        orders = customerOrders,
                                        otpState = otpState,
                                        onRequestOtp = { viewModel.requestCustomerOtp(it) },
                                        onVerifyOtp = { viewModel.verifyCustomerOtp(it) },
                                        onResetOtp = { viewModel.resetOtpStep() },
                                        onLogout = { viewModel.logoutCustomer() },
                                        onUpdateProfile = { n, b, a -> viewModel.updateCustomerProfile(n, b, a) },
                                        onAddAddress = { l, f, c, p, d -> viewModel.addCustomerAddress(l, f, c, p, d) },
                                        onSetDefaultAddress = { viewModel.setDefaultAddress(it) },
                                        onDeleteAddress = { viewModel.deleteAddress(it) },
                                        onImportImage = { viewModel.importOptimizedImage(it) },
                                        onSubmitPaymentProof = { oid, pid, utr, uri ->
                                            viewModel.submitCustomerPaymentProof(oid, pid, utr, uri)
                                        },
                                        onSendOrderWhatsApp = { viewModel.sendOrderWhatsApp(context, it) },
                                        onBrowseCatalog = { viewModel.selectTab(MainTab.CATALOG) }
                                    )

                                    MainTab.ADMIN -> {
                                        if (isAdminLoggedIn) {
                                            AdminDashboardScreen(
                                                settings = settings,
                                                adminOrderSettings = adminOrderSettings,
                                                adSenseSettings = adSenseSettings,
                                                instagramAccount = instagramAccount,
                                                instagramReels = allInstagramReels,
                                                isSyncingInstagram = isSyncingInstagram,
                                                articles = allArticles,
                                                policyPages = policyPages,
                                                categories = allCategories,
                                                products = allProducts,
                                                images = allImages,
                                                videos = allVideos,
                                                banners = allBanners,
                                                enquiries = allEnquiries,
                                                orders = allOrders,
                                                customers = allCustomers,
                                                onImportImage = { viewModel.importOptimizedImage(it) },
                                                onImportVideo = { viewModel.importVideo(it) },
                                                onSaveProduct = { p, imgs, vars, vid, done ->
                                                    viewModel.saveProduct(p, imgs, vars, vid, done)
                                                },
                                                onDeleteProduct = { viewModel.deleteProduct(it) },
                                                onToggleProductActive = { id, active -> viewModel.toggleProductActive(id, active) },
                                                onToggleProductStock = { id, stock -> viewModel.toggleProductStock(id, stock) },
                                                onSaveCategory = { viewModel.saveCategory(it) },
                                                onDeleteCategory = { viewModel.deleteCategory(it) },
                                                onAddGalleryImages = { pid, uris -> viewModel.addGalleryImages(pid, uris) },
                                                onDeleteGalleryImage = { viewModel.deleteGalleryImage(it) },
                                                onSaveVideo = { viewModel.saveVideo(it) },
                                                onDeleteVideo = { viewModel.deleteVideo(it) },
                                                onConnectInstagram = { viewModel.startInstagramOAuth(context) },
                                                onDisconnectInstagram = { viewModel.disconnectInstagram() },
                                                onSyncInstagramNow = { viewModel.syncInstagramNow() },
                                                onToggleInstagramAutoSync = { viewModel.toggleInstagramAutoSync(it) },
                                                onAddManualInstagramReel = { url, cap -> viewModel.addManualInstagramReel(url, cap) },
                                                onToggleInstagramReelVisibility = { id, vis -> viewModel.toggleInstagramReelVisibility(id, vis) },
                                                onDeleteInstagramReel = { viewModel.deleteInstagramReel(it) },
                                                onRefreshInstagramGallery = { viewModel.refreshInstagramGallery() },
                                                onSaveBanner = { viewModel.saveBanner(it) },
                                                onDeleteBanner = { viewModel.deleteBanner(it) },
                                                onUpdateEnquiryStatus = { id, st -> viewModel.updateEnquiryStatus(id, st) },
                                                onDeleteEnquiry = { viewModel.deleteEnquiry(it) },
                                                onUpdateOrderStatus = { oid, st, note -> viewModel.updateOrderStatusByAdmin(oid, st, note) },
                                                onVerifyPayment = { oid, pid, st, note -> viewModel.verifyPaymentByAdmin(oid, pid, st, note) },
                                                onNotifyCustomerWhatsApp = { viewModel.notifyCustomerWhatsApp(context, it) },
                                                onResendAdminWhatsApp = { viewModel.sendOrderWhatsApp(context, it) },
                                                onSaveSettings = { viewModel.saveSettings(it) },
                                                onSaveAdminOrderSettings = { viewModel.saveAdminOrderSettings(it) },
                                                onSaveAdSenseSettings = { viewModel.saveAdSenseSettings(it) },
                                                onSaveArticle = { viewModel.saveArticle(it) },
                                                onToggleArticlePublished = { id, pub -> viewModel.toggleArticlePublished(id, pub) },
                                                onDeleteArticle = { viewModel.deleteArticle(it) },
                                                onSavePolicyPage = { viewModel.savePolicyPage(it) },
                                                onChangePin = { cur, next -> viewModel.changeAdminPin(cur, next) },
                                                onLogout = { viewModel.logoutAdmin() }
                                            )
                                        } else {
                                            AdminLoginScreen(
                                                errorMessage = authError,
                                                onLogin = { u, p -> viewModel.loginAdmin(u, p) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomerAuthModal) {
        CustomerAuthDialog(
            otpState = otpState,
            onRequestOtp = { viewModel.requestCustomerOtp(it) },
            onVerifyOtp = { viewModel.verifyCustomerOtp(it) },
            onChangeMobile = { viewModel.resetOtpStep() },
            onDismiss = { viewModel.dismissCustomerAuthModal() }
        )
    }

    if (showCustomDialog) {
        CustomRequirementDialog(
            prefillProduct = customPrefillProduct,
            onDismiss = { viewModel.dismissCustomRequirement() },
            onSubmit = { name, phone, prodName, size, gsm, color, qty, notes ->
                viewModel.submitCustomRequirement(
                    context = context,
                    customerName = name,
                    customerPhone = phone,
                    productName = prodName,
                    size = size,
                    gsm = gsm,
                    color = color,
                    quantity = qty,
                    notes = notes
                )
            }
        )
    }

    playingVideo?.let { vid ->
        VideoPlayerDialog(
            video = vid,
            fallbackInstagramUrl = settings.instagramUrl,
            onDismiss = { playingVideo = null },
            onWhatsAppClick = { viewModel.openGeneralWhatsApp(context) }
        )
    }

    playingInstagramReel?.let { reel ->
        InstagramReelEmbedDialog(
            reel = reel,
            onDismiss = { playingInstagramReel = null },
            onWhatsAppClick = { viewModel.openGeneralWhatsApp(context) }
        )
    }
}
