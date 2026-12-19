package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthSessionStore
import com.example.data.GirirajRepository
import com.example.data.InstagramApiResult
import com.example.data.InstagramApiService
import com.example.data.InstagramSyncScheduler
import com.example.data.InstagramTokenVault
import com.example.data.OtpHelper
import com.example.data.db.AdSenseSettingsEntity
import com.example.data.db.AdminSettingsEntity
import com.example.data.db.BannerEntity
import com.example.data.db.BlogArticleEntity
import com.example.data.db.CategoryEntity
import com.example.data.db.CustomerAddressEntity
import com.example.data.db.CustomerEntity
import com.example.data.db.EnquiryEntity
import com.example.data.db.GirirajDatabase
import com.example.data.db.InstagramAccountEntity
import com.example.data.db.InstagramConnectionStatus
import com.example.data.db.InstagramReelEntity
import com.example.data.db.InstagramReelSource
import com.example.data.db.InstagramReelSyncStatus
import com.example.data.db.OrderBookingDraft
import com.example.data.db.OrderWithDetails
import com.example.data.db.PolicyPageEntity
import com.example.data.db.ProductEntity
import com.example.data.db.ProductImageEntity
import com.example.data.db.ProductVariationEntity
import com.example.data.db.ProductVideoEntity
import com.example.data.db.ProductWithDetails
import com.example.data.db.WebsiteSettingsEntity
import com.example.util.InstagramHelper
import com.example.util.InstagramUrlParser
import com.example.util.MediaStorageManager
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab { HOME, CATALOG, REELS, ORDERS, ADMIN }

sealed interface AppScreen {
    data object Root : AppScreen
    data class ProductDetail(val productId: Int) : AppScreen
    data class OrderBooking(
        val productId: Int,
        val initialSize: String,
        val initialGsm: String,
        val initialColor: String,
        val initialRate: Double,
        val initialRateUnit: String
    ) : AppScreen
    data object GuidesList : AppScreen
    data class ArticleDetail(val articleId: Int) : AppScreen
    data class PolicyPage(val slug: String) : AppScreen
}

data class OtpChallengeState(
    val mobileNumber: String = "",
    val generatedOtp: String = "",
    val expiresAtMillis: Long = 0L,
    val attemptsLeft: Int = 5,
    val isOtpSent: Boolean = false,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class GirirajViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val database = GirirajDatabase.getInstance(application)
    private val repository = GirirajRepository(
        database.dao(),
        database.orderDao(),
        database.contentDao(),
        database.instagramDao()
    )
    private val sessionStore = AuthSessionStore(application)
    private val tokenVault = InstagramTokenVault(application)

    init {
        viewModelScope.launch {
            repository.ensureContentSeeded()
        }
    }

    val allCategories: StateFlow<List<CategoryEntity>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCategories: StateFlow<List<CategoryEntity>> = repository.activeCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<ProductWithDetails>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProducts: StateFlow<List<ProductWithDetails>> = repository.activeProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allImages: StateFlow<List<ProductImageEntity>> = repository.allImages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVideos: StateFlow<List<ProductVideoEntity>> = repository.allVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEnquiries: StateFlow<List<EnquiryEntity>> = repository.allEnquiries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBanners: StateFlow<List<BannerEntity>> = repository.allBanners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeBanners: StateFlow<List<BannerEntity>> = repository.activeBanners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomers: StateFlow<List<CustomerEntity>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderWithDetails>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<WebsiteSettingsEntity> = MutableStateFlow(WebsiteSettingsEntity()).also { mapped ->
        viewModelScope.launch {
            repository.settings.collect { if (it != null) mapped.value = it }
        }
    }

    val adminSettings: StateFlow<AdminSettingsEntity> = MutableStateFlow(AdminSettingsEntity()).also { mapped ->
        viewModelScope.launch {
            repository.adminSettings.collect { if (it != null) mapped.value = it }
        }
    }

    val allArticles: StateFlow<List<BlogArticleEntity>> = repository.allArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishedArticles: StateFlow<List<BlogArticleEntity>> = repository.publishedArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val policyPages: StateFlow<List<PolicyPageEntity>> = repository.allPolicyPages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adSenseSettings: StateFlow<AdSenseSettingsEntity> = MutableStateFlow(AdSenseSettingsEntity()).also { mapped ->
        viewModelScope.launch {
            repository.adSenseSettings.collect { if (it != null) mapped.value = it }
        }
    }

    // Direct Instagram Integration Flows
    val instagramAccount: StateFlow<InstagramAccountEntity> = MutableStateFlow(InstagramAccountEntity()).also { mapped ->
        viewModelScope.launch {
            repository.instagramAccount.collect { if (it != null) mapped.value = it }
        }
    }

    val allInstagramReels: StateFlow<List<InstagramReelEntity>> = repository.allInstagramReels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visibleInstagramReels: StateFlow<List<InstagramReelEntity>> = repository.visibleInstagramReels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isSyncingInstagram = MutableStateFlow(false)
    val isSyncingInstagram: StateFlow<Boolean> = _isSyncingInstagram.asStateFlow()

    val isAdminLoggedIn: StateFlow<Boolean> = sessionStore.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // Customer Session Flows
    val activeCustomerId: StateFlow<Int?> = sessionStore.customerId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentCustomer: StateFlow<CustomerEntity?> = activeCustomerId
        .flatMapLatest { id -> if (id != null) repository.observeCustomer(id) else flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val customerAddresses: StateFlow<List<CustomerAddressEntity>> = activeCustomerId
        .flatMapLatest { id -> if (id != null) repository.observeCustomerAddresses(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerOrders: StateFlow<List<OrderWithDetails>> = activeCustomerId
        .flatMapLatest { id -> if (id != null) repository.observeCustomerOrders(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _otpState = MutableStateFlow(OtpChallengeState())
    val otpState: StateFlow<OtpChallengeState> = _otpState.asStateFlow()

    private val _showCustomerAuthModal = MutableStateFlow(false)
    val showCustomerAuthModal: StateFlow<Boolean> = _showCustomerAuthModal.asStateFlow()

    private val _lastCreatedOrder = MutableStateFlow<OrderWithDetails?>(null)
    val lastCreatedOrder: StateFlow<OrderWithDetails?> = _lastCreatedOrder.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _screenStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Root))
    val currentScreen: StateFlow<AppScreen> = MutableStateFlow<AppScreen>(AppScreen.Root).also { state ->
        viewModelScope.launch {
            _screenStack.collect { stack ->
                state.value = stack.lastOrNull() ?: AppScreen.Root
            }
        }
    }

    private val _selectedCategoryFilter = MutableStateFlow<Int?>(null)
    val selectedCategoryFilter: StateFlow<Int?> = _selectedCategoryFilter.asStateFlow()

    private val _catalogSearch = MutableStateFlow("")
    val catalogSearch: StateFlow<String> = _catalogSearch.asStateFlow()

    private val _compareProductIds = MutableStateFlow<Set<Int>>(emptySet())
    val compareProductIds: StateFlow<Set<Int>> = _compareProductIds.asStateFlow()

    private val _showCustomReqDialog = MutableStateFlow(false)
    val showCustomReqDialog: StateFlow<Boolean> = _showCustomReqDialog.asStateFlow()

    private val _customReqPrefillProduct = MutableStateFlow<ProductEntity?>(null)
    val customReqPrefillProduct: StateFlow<ProductEntity?> = _customReqPrefillProduct.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _isSubmittingOrder = MutableStateFlow(false)
    val isSubmittingOrder: StateFlow<Boolean> = _isSubmittingOrder.asStateFlow()

    private var onAuthSuccessCallback: (() -> Unit)? = null

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _screenStack.value = listOf(AppScreen.Root)
    }

    fun openCatalogWithCategory(categoryId: Int?) {
        _selectedCategoryFilter.value = categoryId
        _selectedTab.value = MainTab.CATALOG
        _screenStack.value = listOf(AppScreen.Root)
    }

    fun setCategoryFilter(categoryId: Int?) {
        _selectedCategoryFilter.value = categoryId
    }

    fun setCatalogSearch(query: String) {
        _catalogSearch.value = query
    }

    fun openProductDetail(productId: Int) {
        _screenStack.value = _screenStack.value + AppScreen.ProductDetail(productId)
    }

    fun openOrderBooking(
        productId: Int,
        size: String,
        gsm: String,
        color: String,
        rate: Double,
        rateUnit: String
    ) {
        _lastCreatedOrder.value = null
        _screenStack.value = _screenStack.value + AppScreen.OrderBooking(
            productId = productId,
            initialSize = size,
            initialGsm = gsm,
            initialColor = color,
            initialRate = rate,
            initialRateUnit = rateUnit
        )
    }

    fun openGuidesList() {
        _screenStack.value = _screenStack.value + AppScreen.GuidesList
    }

    fun openArticleDetail(articleId: Int) {
        _screenStack.value = _screenStack.value + AppScreen.ArticleDetail(articleId)
    }

    fun openPolicyPage(slug: String) {
        _screenStack.value = _screenStack.value + AppScreen.PolicyPage(slug)
    }

    fun navigateBack(): Boolean {
        val stack = _screenStack.value
        return if (stack.size > 1) {
            _screenStack.value = stack.dropLast(1)
            true
        } else if (_selectedTab.value != MainTab.HOME) {
            _selectedTab.value = MainTab.HOME
            true
        } else {
            false
        }
    }

    // Customer Mobile OTP Authentication
    fun openCustomerAuthModal(onSuccess: (() -> Unit)? = null) {
        onAuthSuccessCallback = onSuccess
        _otpState.value = OtpChallengeState()
        _showCustomerAuthModal.value = true
    }

    fun dismissCustomerAuthModal() {
        _showCustomerAuthModal.value = false
        onAuthSuccessCallback = null
    }

    fun requestCustomerOtp(rawMobile: String) {
        val cleaned = OtpHelper.sanitizeIndianMobile(rawMobile)
        if (!OtpHelper.isValidMobile(cleaned)) {
            _otpState.value = _otpState.value.copy(error = "Enter a valid 10-digit Indian mobile number.")
            return
        }
        val code = OtpHelper.generateSixDigitOtp()
        _otpState.value = OtpChallengeState(
            mobileNumber = cleaned,
            generatedOtp = code,
            expiresAtMillis = System.currentTimeMillis() + 5 * 60 * 1000L,
            attemptsLeft = 5,
            isOtpSent = true,
            error = null
        )
    }

    fun resetOtpStep() {
        _otpState.value = OtpChallengeState(mobileNumber = _otpState.value.mobileNumber)
    }

    fun verifyCustomerOtp(enteredOtp: String) {
        val current = _otpState.value
        if (!current.isOtpSent) {
            _otpState.value = current.copy(error = "Please request an OTP first.")
            return
        }
        if (System.currentTimeMillis() > current.expiresAtMillis) {
            _otpState.value = current.copy(error = "OTP expired. Please resend a new OTP.")
            return
        }
        if (current.attemptsLeft <= 0) {
            _otpState.value = current.copy(error = "Too many wrong attempts. Please resend OTP.")
            return
        }
        if (enteredOtp.trim() != current.generatedOtp) {
            _otpState.value = current.copy(
                attemptsLeft = current.attemptsLeft - 1,
                error = "Incorrect OTP. ${current.attemptsLeft - 1} attempt(s) remaining."
            )
            return
        }

        viewModelScope.launch {
            val customer = repository.getOrCreateCustomer(current.mobileNumber)
            sessionStore.setCustomerSession(customer.id, customer.mobileNumber)
            _otpState.value = OtpChallengeState()
            _showCustomerAuthModal.value = false
            emitToast("Welcome! Logged in as ${customer.customerCode} (${customer.mobileNumber})")
            val callback = onAuthSuccessCallback
            onAuthSuccessCallback = null
            callback?.invoke()
        }
    }

    fun logoutCustomer() {
        viewModelScope.launch {
            sessionStore.clearCustomerSession()
            emitToast("Signed out from customer account")
        }
    }

    fun updateCustomerProfile(fullName: String, businessName: String, defaultAddress: String) {
        val id = activeCustomerId.value ?: return
        viewModelScope.launch {
            repository.updateCustomerProfile(id, fullName, businessName, defaultAddress)
            emitToast("Customer profile updated!")
        }
    }

    fun addCustomerAddress(label: String, fullAddress: String, city: String, pincode: String, isDefault: Boolean) {
        val id = activeCustomerId.value ?: return
        viewModelScope.launch {
            repository.saveCustomerAddress(
                CustomerAddressEntity(
                    customerId = id,
                    label = label.trim().ifBlank { "Delivery Address" },
                    fullAddress = fullAddress.trim(),
                    city = city.trim(),
                    pincode = pincode.trim(),
                    isDefault = isDefault
                )
            )
            emitToast("Address saved!")
        }
    }

    fun setDefaultAddress(addressId: Int) {
        val id = activeCustomerId.value ?: return
        viewModelScope.launch {
            repository.setDefaultCustomerAddress(id, addressId)
            emitToast("Default delivery address updated.")
        }
    }

    fun deleteAddress(address: CustomerAddressEntity) {
        viewModelScope.launch {
            repository.deleteCustomerAddress(address)
            emitToast("Address removed.")
        }
    }

    // Complete Order Booking Flow
    fun submitOrder(
        context: Context,
        draft: OrderBookingDraft,
        onSuccess: (OrderWithDetails) -> Unit = {}
    ) {
        val custId = activeCustomerId.value
        if (custId == null) {
            openCustomerAuthModal {
                submitOrder(context, draft, onSuccess)
            }
            return
        }
        if (_isSubmittingOrder.value) return
        if (draft.quantity <= 0) {
            emitToast("Enter a valid order quantity.")
            return
        }
        if (draft.deliveryAddress.isBlank()) {
            emitToast("Please enter a delivery address.")
            return
        }

        viewModelScope.launch {
            _isSubmittingOrder.value = true
            try {
                // Re-verify rate from persisted product/variation table on repository side
                val productDetails = allProducts.value.firstOrNull { it.product.id == draft.productId }
                val matchedVar = productDetails?.variations?.firstOrNull {
                    it.sizeLabel == draft.size && it.gsm == draft.gsm
                }
                val verifiedRate = matchedVar?.priceRate ?: productDetails?.product?.priceRate ?: draft.rate
                val verifiedUnit = matchedVar?.rateUnit ?: productDetails?.product?.rateUnit ?: draft.rateUnit

                val savedOrder = repository.createOrder(
                    customerId = custId,
                    draft = draft,
                    serverVerifiedRate = verifiedRate,
                    serverVerifiedUnit = verifiedUnit
                )
                _lastCreatedOrder.value = savedOrder
                val currentSettings = settings.value
                val waMsg = WhatsAppHelper.buildOrderNotificationMessage(currentSettings.businessName, savedOrder)
                WhatsAppHelper.openWhatsApp(context, currentSettings.whatsappNumber, waMsg)
                emitToast("Order ${savedOrder.order.orderCode} saved & WhatsApp opened!")
                onSuccess(savedOrder)
            } catch (e: Exception) {
                emitToast("Could not place order: ${e.message ?: "Please try again."}")
            } finally {
                _isSubmittingOrder.value = false
            }
        }
    }

    fun sendOrderWhatsApp(context: Context, orderDetails: OrderWithDetails) {
        val s = settings.value
        val msg = WhatsAppHelper.buildOrderNotificationMessage(s.businessName, orderDetails)
        WhatsAppHelper.openWhatsApp(context, s.whatsappNumber, msg)
    }

    fun notifyCustomerWhatsApp(context: Context, orderDetails: OrderWithDetails) {
        val s = settings.value
        val msg = WhatsAppHelper.buildCustomerOrderStatusMessage(s.businessName, orderDetails)
        WhatsAppHelper.openWhatsApp(context, orderDetails.order.customerMobile, msg)
    }

    fun submitCustomerPaymentProof(orderId: Int, paymentId: Int, utr: String, screenshotUri: String) {
        viewModelScope.launch {
            repository.submitPaymentProof(orderId, paymentId, utr, screenshotUri)
            emitToast("Payment proof submitted! Status stays Pending until Admin verifies.")
        }
    }

    fun updateOrderStatusByAdmin(orderId: Int, newStatus: String, note: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus, note)
            emitToast("Order updated to $newStatus")
        }
    }

    fun verifyPaymentByAdmin(orderId: Int, paymentId: Int, newStatus: String, note: String) {
        viewModelScope.launch {
            repository.verifyPayment(orderId, paymentId, newStatus, note)
            emitToast("Payment marked as $newStatus")
        }
    }

    fun saveAdminOrderSettings(settings: AdminSettingsEntity) {
        viewModelScope.launch {
            repository.saveAdminSettings(settings)
            emitToast("UPI & Bank settings saved!")
        }
    }

    // Compare
    fun toggleCompareProduct(productId: Int) {
        val current = _compareProductIds.value
        if (current.contains(productId)) {
            _compareProductIds.value = current - productId
        } else if (current.size < 3) {
            _compareProductIds.value = current + productId
        } else {
            emitToast("You can compare up to 3 carry bags at a time.")
        }
    }

    fun clearCompare() {
        _compareProductIds.value = emptySet()
    }

    fun openCustomRequirement(product: ProductEntity? = null) {
        _customReqPrefillProduct.value = product
        _showCustomReqDialog.value = true
    }

    fun dismissCustomRequirement() {
        _showCustomReqDialog.value = false
    }

    fun submitCustomRequirement(
        context: Context,
        customerName: String,
        customerPhone: String,
        productName: String,
        size: String,
        gsm: String,
        color: String,
        quantity: String,
        notes: String
    ) {
        val currentSettings = settings.value
        viewModelScope.launch {
            repository.logEnquiry(
                EnquiryEntity(
                    productId = _customReqPrefillProduct.value?.id,
                    productName = productName.ifBlank { "Custom Carry Bag" },
                    customerName = customerName.ifBlank { currentCustomer.value?.fullName?.ifBlank { "Storefront Visitor" } ?: "Storefront Visitor" },
                    customerPhone = customerPhone.ifBlank { currentCustomer.value?.mobileNumber ?: "" },
                    size = size,
                    gsm = gsm,
                    color = color,
                    quantity = quantity,
                    notes = notes,
                    status = "New",
                    sourceChannel = "Custom Form + WhatsApp"
                )
            )
            _showCustomReqDialog.value = false
            val msg = WhatsAppHelper.buildCustomRequirementMessage(
                businessName = currentSettings.businessName,
                customerName = customerName,
                productName = productName,
                size = size,
                gsm = gsm,
                color = color,
                quantity = quantity,
                notes = notes
            )
            WhatsAppHelper.openWhatsApp(context, currentSettings.whatsappNumber, msg)
            emitToast("Requirement saved & opening WhatsApp…")
        }
    }

    fun enquireProductOnWhatsApp(
        context: Context,
        product: ProductEntity,
        selectedSize: String,
        selectedGsm: String,
        selectedColor: String,
        quantity: String
    ) {
        val currentSettings = settings.value
        viewModelScope.launch {
            repository.logEnquiry(
                EnquiryEntity(
                    productId = product.id,
                    productName = product.name,
                    customerName = currentCustomer.value?.fullName?.ifBlank { "WhatsApp Enquiry" } ?: "WhatsApp Enquiry",
                    customerPhone = currentCustomer.value?.mobileNumber ?: "",
                    size = selectedSize,
                    gsm = selectedGsm,
                    color = selectedColor,
                    quantity = quantity.ifBlank { product.moq },
                    notes = "Direct product WhatsApp enquiry",
                    status = "New",
                    sourceChannel = "WhatsApp"
                )
            )
        }
        val msg = WhatsAppHelper.buildProductMessage(
            businessName = currentSettings.businessName,
            product = product,
            selectedSize = selectedSize,
            selectedGsm = selectedGsm,
            selectedColor = selectedColor,
            quantity = quantity
        )
        WhatsAppHelper.openWhatsApp(context, currentSettings.whatsappNumber, msg)
    }

    fun openGeneralWhatsApp(context: Context) {
        val s = settings.value
        WhatsAppHelper.openWhatsApp(
            context,
            s.whatsappNumber,
            WhatsAppHelper.buildGeneralMessage(s.businessName)
        )
    }

    // Admin Auth
    fun loginAdmin(username: String, pin: String) {
        viewModelScope.launch {
            _authError.value = null
            if (username.isBlank() || pin.length < 4) {
                _authError.value = "Enter username and at least a 4-digit PIN."
                return@launch
            }
            val ok = repository.verifyAdminLogin(username, pin)
            if (ok) {
                sessionStore.setLoggedIn(username.trim().lowercase())
                emitToast("Welcome to Giriraj Admin Dashboard")
            } else {
                _authError.value = "Invalid username or PIN. Default: admin / 1984"
            }
        }
    }

    fun logoutAdmin() {
        viewModelScope.launch {
            sessionStore.logout()
            emitToast("Logged out from Admin Portal")
        }
    }

    fun changeAdminPin(currentPin: String, newPin: String) {
        viewModelScope.launch {
            if (newPin.trim().length < 4) {
                emitToast("New PIN must be at least 4 characters.")
                return@launch
            }
            val updated = repository.changeAdminPin(currentPin, newPin)
            if (updated) emitToast("Admin PIN updated securely!") else emitToast("Current PIN did not match.")
        }
    }

    // Media Helpers
    suspend fun importOptimizedImage(uri: Uri): String? {
        val path = MediaStorageManager.saveOptimizedImage(getApplication(), uri)
        if (path == null) emitToast("Could not load selected image.")
        return path
    }

    suspend fun importVideo(uri: Uri): String? {
        val path = MediaStorageManager.saveVideo(getApplication(), uri)
        if (path == null) emitToast("Video must be valid and under 80 MB.")
        return path
    }

    // Admin CRUD: Products, Categories, Media, Banners, Enquiries, Settings
    fun saveProduct(
        product: ProductEntity,
        images: List<ProductImageEntity>,
        variations: List<ProductVariationEntity>,
        video: ProductVideoEntity?,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveProduct(product, images, variations, video)
            emitToast(if (product.id == 0) "Product published!" else "Product updated!")
            onDone()
        }
    }

    fun deleteProduct(product: ProductWithDetails) {
        viewModelScope.launch {
            product.images.forEach { if (!it.isResource) MediaStorageManager.deleteLocalFileIfManaged(it.uriOrResName) }
            repository.deleteProduct(product.product.id)
            _compareProductIds.value = _compareProductIds.value - product.product.id
            emitToast("Product deleted.")
        }
    }

    fun toggleProductActive(productId: Int, isActive: Boolean) {
        viewModelScope.launch {
            repository.toggleProductActive(productId, isActive)
            emitToast(if (isActive) "Product set Active" else "Product hidden (Inactive)")
        }
    }

    fun toggleProductStock(productId: Int, inStock: Boolean) {
        viewModelScope.launch { repository.toggleProductStock(productId, inStock) }
    }

    fun saveCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.saveCategory(category)
            emitToast("Category saved!")
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            emitToast("Category removed.")
        }
    }

    fun addGalleryImages(productId: Int, uris: List<Uri>) {
        viewModelScope.launch {
            var count = 0
            uris.forEach { uri ->
                importOptimizedImage(uri)?.let {
                    repository.addGalleryImage(productId, it, "Gallery Upload")
                    count++
                }
            }
            if (count > 0) emitToast("$count photo(s) optimized & saved!")
        }
    }

    fun deleteGalleryImage(image: ProductImageEntity) {
        viewModelScope.launch {
            if (!image.isResource) MediaStorageManager.deleteLocalFileIfManaged(image.uriOrResName)
            repository.deleteImage(image.id)
            emitToast("Photo deleted.")
        }
    }

    fun saveVideo(video: ProductVideoEntity) {
        viewModelScope.launch {
            repository.saveVideo(video)
            emitToast("Video / Reel saved!")
        }
    }

    fun deleteVideo(video: ProductVideoEntity) {
        viewModelScope.launch {
            if (video.videoUri.isNotBlank()) MediaStorageManager.deleteLocalFileIfManaged(video.videoUri)
            if (!video.isResourceThumb) MediaStorageManager.deleteLocalFileIfManaged(video.thumbnailUriOrRes)
            repository.deleteVideo(video)
            emitToast("Video deleted.")
        }
    }

    fun updateEnquiryStatus(id: Int, status: String) {
        viewModelScope.launch { repository.updateEnquiryStatus(id, status) }
    }

    fun deleteEnquiry(enquiry: EnquiryEntity) {
        viewModelScope.launch {
            repository.deleteEnquiry(enquiry)
            emitToast("Enquiry removed.")
        }
    }

    fun saveSettings(settings: WebsiteSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            emitToast("Website settings saved!")
        }
    }

    fun saveBanner(banner: BannerEntity) {
        viewModelScope.launch {
            repository.saveBanner(banner)
            emitToast("Homepage banner saved!")
        }
    }

    fun deleteBanner(banner: BannerEntity) {
        viewModelScope.launch {
            if (!banner.isResource) MediaStorageManager.deleteLocalFileIfManaged(banner.imageUriOrRes)
            repository.deleteBanner(banner)
            emitToast("Banner deleted.")
        }
    }

    // Content CMS: Articles, Policy Pages & AdSense Settings
    fun saveArticle(article: BlogArticleEntity) {
        viewModelScope.launch {
            repository.saveArticle(article)
            emitToast(if (article.id == 0) "Guide published!" else "Guide updated!")
        }
    }

    fun toggleArticlePublished(articleId: Int, published: Boolean) {
        viewModelScope.launch {
            repository.toggleArticlePublished(articleId, published)
            emitToast(if (published) "Guide published" else "Guide moved to draft")
        }
    }

    fun deleteArticle(article: BlogArticleEntity) {
        viewModelScope.launch {
            repository.deleteArticle(article)
            emitToast("Guide deleted.")
        }
    }

    fun savePolicyPage(page: PolicyPageEntity) {
        viewModelScope.launch {
            repository.savePolicyPage(page)
            emitToast("${page.title} updated!")
        }
    }

    fun saveAdSenseSettings(settings: AdSenseSettingsEntity) {
        viewModelScope.launch {
            repository.saveAdSenseSettings(settings)
            emitToast("Google AdSense & SEO settings saved!")
        }
    }

    // Direct Instagram Business/Creator Account & Sync Actions
    fun startInstagramOAuth(context: Context) {
        val config = InstagramApiService.currentConfig()
        if (!config.isOAuthReady) {
            viewModelScope.launch {
                val cur = repository.getInstagramAccountOnce()
                repository.saveInstagramAccount(
                    cur.copy(
                        isConnected = false,
                        connectionStatus = InstagramConnectionStatus.CONFIGURATION_REQUIRED,
                        lastSyncError = config.missingRequirements.joinToString(" • ")
                    )
                )
            }
            emitToast("Instagram auto-sync is optional and disabled. Paste any public Reel URL below to add it manually.")
            return
        }
        val state = tokenVault.createAndStoreOAuthState()
        val authUrl = InstagramApiService.buildAuthorizationUrl(config, state)
        if (authUrl != null) {
            InstagramHelper.openUrl(context, authUrl, "Meta Instagram Login")
            emitToast("Opening official Instagram Login…")
        }
    }

    fun handleInstagramOAuthCallback(uri: Uri) {
        val error = uri.getQueryParameter("error_description") ?: uri.getQueryParameter("error")
        if (!error.isNullOrBlank()) {
            emitToast("Instagram login cancelled: $error")
            return
        }
        val code = uri.getQueryParameter("code") ?: return
        val receivedState = uri.getQueryParameter("state")
        if (!tokenVault.verifyAndConsumeOAuthState(receivedState)) {
            emitToast("Instagram OAuth state verification failed. Please retry Connect.")
            return
        }
        viewModelScope.launch {
            _isSyncingInstagram.value = true
            try {
                when (val res = InstagramApiService.exchangeCodeViaBackend(code, receivedState.orEmpty())) {
                    is InstagramApiResult.Success -> {
                        val data = res.data
                        tokenVault.saveAccessToken(data.accessToken)
                        val cur = repository.getInstagramAccountOnce()
                        repository.saveInstagramAccount(
                            cur.copy(
                                isConnected = true,
                                instagramUserId = data.profile.userId,
                                username = data.profile.username,
                                displayName = data.profile.displayName,
                                accountType = data.profile.accountType,
                                profilePictureUrl = data.profile.profilePictureUrl,
                                mediaCount = data.profile.mediaCount,
                                connectionStatus = InstagramConnectionStatus.CONNECTED,
                                tokenExpiresAt = System.currentTimeMillis() + data.expiresInSeconds * 1000L,
                                backendSyncedMode = true,
                                lastSyncError = ""
                            )
                        )
                        val syncMsg = InstagramSyncScheduler.performSyncNow(getApplication())
                        emitToast("Instagram @${data.profile.username} connected! $syncMsg")
                    }

                    is InstagramApiResult.Error -> emitToast(res.message)
                    is InstagramApiResult.PermissionMissing -> emitToast(res.message)
                    is InstagramApiResult.RateLimited -> emitToast(res.message)
                    is InstagramApiResult.TokenExpired -> emitToast(res.message)
                }
            } finally {
                _isSyncingInstagram.value = false
            }
        }
    }

    fun disconnectInstagram() {
        viewModelScope.launch {
            tokenVault.clearAccessToken()
            InstagramSyncScheduler.cancelPeriodicSync(getApplication())
            repository.saveInstagramAccount(
                InstagramAccountEntity(
                    isConnected = false,
                    connectionStatus = InstagramConnectionStatus.NOT_CONNECTED,
                    autoSyncEnabled = false,
                    lastSyncStatus = "Disconnected"
                )
            )
            emitToast("Instagram account disconnected.")
        }
    }

    fun syncInstagramNow() {
        if (_isSyncingInstagram.value) return
        viewModelScope.launch {
            _isSyncingInstagram.value = true
            try {
                val message = InstagramSyncScheduler.performSyncNow(getApplication())
                emitToast(message)
            } finally {
                _isSyncingInstagram.value = false
            }
        }
    }

    fun toggleInstagramAutoSync(enabled: Boolean) {
        viewModelScope.launch {
            val cur = repository.getInstagramAccountOnce()
            val config = InstagramApiService.currentConfig()
            if (enabled && !config.isOAuthReady && !cur.isConnected) {
                InstagramSyncScheduler.cancelPeriodicSync(getApplication())
                repository.saveInstagramAccount(cur.copy(autoSyncEnabled = false))
                emitToast("Optional Instagram auto-sync needs Meta OAuth backend config. Manual Reel URLs work anytime.")
                return@launch
            }
            repository.saveInstagramAccount(cur.copy(autoSyncEnabled = enabled))
            if (enabled) {
                InstagramSyncScheduler.schedulePeriodicSync(getApplication(), cur.syncIntervalHours)
                emitToast("Periodic Instagram sync enabled (every ${cur.syncIntervalHours} hours).")
            } else {
                InstagramSyncScheduler.cancelPeriodicSync(getApplication())
                emitToast("Periodic Instagram sync paused.")
            }
        }
    }

    fun addManualInstagramReel(rawUrl: String, caption: String) {
        val shortcode = InstagramUrlParser.extractShortcode(rawUrl)
        val permalink = InstagramUrlParser.normalizeReelPermalink(rawUrl)
        if (shortcode == null || permalink == null) {
            emitToast("Enter a valid public https://www.instagram.com/reel/... URL.")
            return
        }
        val mediaId = "manual_$shortcode"
        viewModelScope.launch {
            val existing = repository.findInstagramReel(mediaId, shortcode)
            if (existing != null) {
                emitToast("Duplicate blocked — this Reel is already in your gallery.")
                return@launch
            }
            val now = System.currentTimeMillis()
            val rowId = repository.insertInstagramReelIgnore(
                InstagramReelEntity(
                    instagramMediaId = mediaId,
                    shortcode = shortcode,
                    reelUrl = permalink,
                    caption = caption.trim(),
                    publishedAt = now,
                    syncedAt = now,
                    isVisible = true,
                    sourceType = InstagramReelSource.MANUAL_BACKUP,
                    syncStatus = InstagramReelSyncStatus.MANUAL
                )
            )
            if (rowId > 0L) emitToast("Instagram Reel added with official embed!") else emitToast("Duplicate Reel skipped.")
        }
    }

    fun toggleInstagramReelVisibility(id: Int, isVisible: Boolean) {
        viewModelScope.launch {
            repository.setInstagramReelVisibility(id, isVisible)
            emitToast(if (isVisible) "Reel visible in storefront gallery" else "Reel hidden from storefront gallery")
        }
    }

    fun deleteInstagramReel(reel: InstagramReelEntity) {
        viewModelScope.launch {
            repository.deleteInstagramReel(reel)
            emitToast("Instagram Reel removed.")
        }
    }

    fun refreshInstagramGallery() {
        syncInstagramNow()
    }

    private fun emitToast(msg: String) {
        viewModelScope.launch { _toastMessage.emit(msg) }
    }
}
