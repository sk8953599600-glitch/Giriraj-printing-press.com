package com.example.data

import com.example.data.db.AdSenseSettingsEntity
import com.example.data.db.AdminSettingsEntity
import com.example.data.db.BannerEntity
import com.example.data.db.BlogArticleEntity
import com.example.data.db.CategoryEntity
import com.example.data.db.ContentDao
import com.example.data.db.CustomerAddressEntity
import com.example.data.db.CustomerEntity
import com.example.data.db.EnquiryEntity
import com.example.data.db.GirirajDao
import com.example.data.db.GirirajDatabase
import com.example.data.db.InstagramAccountEntity
import com.example.data.db.InstagramDao
import com.example.data.db.InstagramReelEntity
import com.example.data.db.OrderBookingDraft
import com.example.data.db.OrderDao
import com.example.data.db.OrderWithDetails
import com.example.data.db.PolicyPageEntity
import com.example.data.db.ProductEntity
import com.example.data.db.ProductImageEntity
import com.example.data.db.ProductVariationEntity
import com.example.data.db.ProductVideoEntity
import com.example.data.db.ProductWithDetails
import com.example.data.db.WebsiteSettingsEntity
import kotlinx.coroutines.flow.Flow

class GirirajRepository(
    private val dao: GirirajDao,
    private val orderDao: OrderDao,
    private val contentDao: ContentDao,
    private val instagramDao: InstagramDao
) {

    val allCategories: Flow<List<CategoryEntity>> = dao.observeAllCategories()
    val activeCategories: Flow<List<CategoryEntity>> = dao.observeActiveCategories()

    val allProducts: Flow<List<ProductWithDetails>> = dao.observeAllProductsWithDetails()
    val activeProducts: Flow<List<ProductWithDetails>> = dao.observeActiveProductsWithDetails()

    val allImages: Flow<List<ProductImageEntity>> = dao.observeAllImages()
    val allVideos: Flow<List<ProductVideoEntity>> = dao.observeAllVideos()
    val allEnquiries: Flow<List<EnquiryEntity>> = dao.observeAllEnquiries()
    val settings: Flow<WebsiteSettingsEntity?> = dao.observeSettings()
    val adminSettings: Flow<AdminSettingsEntity?> = orderDao.observeAdminSettings()

    val allBanners: Flow<List<BannerEntity>> = dao.observeAllBanners()
    val activeBanners: Flow<List<BannerEntity>> = dao.observeActiveBanners()

    // Customers & Orders
    val allCustomers: Flow<List<CustomerEntity>> = orderDao.observeAllCustomers()
    val allOrders: Flow<List<OrderWithDetails>> = orderDao.observeAllOrdersWithDetails()

    fun observeCustomer(customerId: Int): Flow<CustomerEntity?> = orderDao.observeCustomerById(customerId)
    fun observeCustomerAddresses(customerId: Int): Flow<List<CustomerAddressEntity>> = orderDao.observeAddressesForCustomer(customerId)
    fun observeCustomerOrders(customerId: Int): Flow<List<OrderWithDetails>> = orderDao.observeOrdersForCustomer(customerId)

    fun observeProduct(id: Int): Flow<ProductWithDetails?> = dao.observeProductWithDetails(id)

    suspend fun getOrCreateCustomer(mobile: String): CustomerEntity = orderDao.getOrCreateCustomerByMobile(mobile)

    suspend fun updateCustomerProfile(
        customerId: Int,
        fullName: String,
        businessName: String,
        defaultAddress: String
    ): CustomerEntity? {
        val current = orderDao.getCustomerByIdOnce(customerId) ?: return null
        val updated = current.copy(
            fullName = fullName.trim(),
            businessName = businessName.trim(),
            defaultAddress = defaultAddress.trim()
        )
        orderDao.updateCustomer(updated)
        return updated
    }

    suspend fun saveCustomerAddress(address: CustomerAddressEntity) = orderDao.saveAddressWithDefault(address)
    suspend fun setDefaultCustomerAddress(customerId: Int, addressId: Int) = orderDao.setDefaultAddress(customerId, addressId)
    suspend fun deleteCustomerAddress(address: CustomerAddressEntity) = orderDao.deleteAddress(address)

    suspend fun createOrder(
        customerId: Int,
        draft: OrderBookingDraft,
        serverVerifiedRate: Double,
        serverVerifiedUnit: String
    ): OrderWithDetails = orderDao.createCompleteOrder(customerId, draft, serverVerifiedRate, serverVerifiedUnit)

    suspend fun updateOrderStatus(orderId: Int, newStatus: String, note: String) =
        orderDao.updateOrderStatusWithHistory(orderId, newStatus, note, "Admin")

    suspend fun verifyPayment(orderId: Int, paymentId: Int, newStatus: String, adminNote: String) =
        orderDao.verifyPaymentStatus(orderId, paymentId, newStatus, adminNote)

    suspend fun submitPaymentProof(orderId: Int, paymentId: Int, utr: String, screenshotUri: String) =
        orderDao.submitCustomerPaymentProof(orderId, paymentId, utr, screenshotUri)

    suspend fun saveAdminSettings(settings: AdminSettingsEntity) =
        orderDao.upsertAdminSettings(settings.copy(id = 1, updatedAt = System.currentTimeMillis()))

    // Admin Auth
    suspend fun verifyAdminLogin(username: String, pin: String): Boolean {
        val admin = dao.getAdminByUsername(username.trim().lowercase()) ?: return false
        return PinHasher.verify(pin.trim(), admin.salt, admin.pinHash)
    }

    suspend fun changeAdminPin(currentPin: String, newPin: String): Boolean {
        val admin = dao.getPrimaryAdmin() ?: return false
        if (!PinHasher.verify(currentPin.trim(), admin.salt, admin.pinHash)) return false
        val newSalt = PinHasher.generateSalt()
        dao.updateAdmin(admin.copy(pinHash = PinHasher.hashPin(newPin.trim(), newSalt), salt = newSalt))
        return true
    }

    suspend fun saveProduct(
        product: ProductEntity,
        images: List<ProductImageEntity>,
        variations: List<ProductVariationEntity>,
        video: ProductVideoEntity?
    ): Int = dao.saveProductComplete(product, images, variations, video)

    suspend fun deleteProduct(id: Int) = dao.deleteProductById(id)

    suspend fun toggleProductActive(id: Int, isActive: Boolean) = dao.setProductActive(id, isActive)

    suspend fun toggleProductStock(id: Int, inStock: Boolean) = dao.setProductStock(id, inStock)

    suspend fun saveCategory(category: CategoryEntity): Long {
        return if (category.id == 0) dao.insertCategory(category) else {
            dao.updateCategory(category)
            category.id.toLong()
        }
    }

    suspend fun deleteCategory(category: CategoryEntity) = dao.deleteCategory(category)

    suspend fun addGalleryImage(productId: Int, uri: String, label: String): Long {
        val existing = dao.getImagesForProduct(productId)
        return dao.insertImage(
            ProductImageEntity(
                productId = productId,
                uriOrResName = uri,
                isResource = false,
                sortOrder = existing.size,
                label = label
            )
        )
    }

    suspend fun deleteImage(imageId: Int) = dao.deleteImageById(imageId)

    suspend fun saveVideo(video: ProductVideoEntity): Long {
        return if (video.id == 0) dao.insertVideo(video) else {
            dao.updateVideo(video)
            video.id.toLong()
        }
    }

    suspend fun deleteVideo(video: ProductVideoEntity) = dao.deleteVideo(video)

    suspend fun logEnquiry(enquiry: EnquiryEntity): Long = dao.insertEnquiry(enquiry)

    suspend fun updateEnquiryStatus(id: Int, status: String) = dao.updateEnquiryStatus(id, status)

    suspend fun deleteEnquiry(enquiry: EnquiryEntity) = dao.deleteEnquiry(enquiry)

    suspend fun saveSettings(settings: WebsiteSettingsEntity) = dao.upsertSettings(
        settings.copy(id = 1, updatedAt = System.currentTimeMillis())
    )

    suspend fun saveBanner(banner: BannerEntity): Long {
        return if (banner.id == 0) dao.insertBanner(banner) else {
            dao.updateBanner(banner)
            banner.id.toLong()
        }
    }

    suspend fun deleteBanner(banner: BannerEntity) = dao.deleteBanner(banner)

    // Articles, Policy Pages & AdSense Settings
    val allArticles: Flow<List<BlogArticleEntity>> = contentDao.observeAllArticles()
    val publishedArticles: Flow<List<BlogArticleEntity>> = contentDao.observePublishedArticles()
    val allPolicyPages: Flow<List<PolicyPageEntity>> = contentDao.observeAllPolicyPages()
    val adSenseSettings: Flow<AdSenseSettingsEntity?> = contentDao.observeAdSenseSettings()

    suspend fun ensureContentSeeded() = GirirajDatabase.seedContentIfEmpty(contentDao)

    suspend fun saveArticle(article: BlogArticleEntity): Long {
        val now = System.currentTimeMillis()
        return if (article.id == 0) {
            contentDao.insertArticle(article.copy(createdAt = now, updatedAt = now))
        } else {
            contentDao.updateArticle(article.copy(updatedAt = now))
            article.id.toLong()
        }
    }

    suspend fun toggleArticlePublished(id: Int, published: Boolean) =
        contentDao.setArticlePublished(id, published)

    suspend fun deleteArticle(article: BlogArticleEntity) = contentDao.deleteArticle(article)

    suspend fun savePolicyPage(page: PolicyPageEntity) =
        contentDao.upsertPolicyPage(page.copy(updatedAt = System.currentTimeMillis()))

    suspend fun saveAdSenseSettings(settings: AdSenseSettingsEntity) =
        contentDao.upsertAdSenseSettings(settings.copy(id = 1, updatedAt = System.currentTimeMillis()))

    // Direct Instagram Integration
    val instagramAccount: Flow<InstagramAccountEntity?> = instagramDao.observeAccount()
    val allInstagramReels: Flow<List<InstagramReelEntity>> = instagramDao.observeAllReels()
    val visibleInstagramReels: Flow<List<InstagramReelEntity>> = instagramDao.observeVisibleReels()

    suspend fun getInstagramAccountOnce(): InstagramAccountEntity =
        instagramDao.getAccountOnce() ?: InstagramAccountEntity()

    suspend fun saveInstagramAccount(account: InstagramAccountEntity) =
        instagramDao.upsertAccount(account.copy(id = 1, updatedAt = System.currentTimeMillis()))

    suspend fun findInstagramReel(mediaId: String, shortcode: String): InstagramReelEntity? =
        instagramDao.findByMediaIdOrShortcode(mediaId, shortcode)

    suspend fun insertInstagramReelIgnore(reel: InstagramReelEntity): Long =
        instagramDao.insertReelIgnore(reel)

    suspend fun setInstagramReelVisibility(id: Int, isVisible: Boolean) =
        instagramDao.setReelVisibility(id, isVisible)

    suspend fun deleteInstagramReel(reel: InstagramReelEntity) =
        instagramDao.deleteReel(reel)
}
