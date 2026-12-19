package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GirirajDao {

    // Admin Users
    @Query("SELECT * FROM admin_users WHERE username = :username LIMIT 1")
    suspend fun getAdminByUsername(username: String): AdminUserEntity?

    @Query("SELECT * FROM admin_users LIMIT 1")
    suspend fun getPrimaryAdmin(): AdminUserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdmin(admin: AdminUserEntity): Long

    @Update
    suspend fun updateAdmin(admin: AdminUserEntity)

    // Categories
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE isActive = 1 ORDER BY sortOrder ASC, name ASC")
    fun observeActiveCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    // Products with details
    @Transaction
    @Query("SELECT * FROM products ORDER BY isFeatured DESC, updatedAt DESC")
    fun observeAllProductsWithDetails(): Flow<List<ProductWithDetails>>

    @Transaction
    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY isFeatured DESC, updatedAt DESC")
    fun observeActiveProductsWithDetails(): Flow<List<ProductWithDetails>>

    @Transaction
    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    fun observeProductWithDetails(productId: Int): Flow<ProductWithDetails?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: Int)

    @Query("UPDATE products SET isActive = :isActive, updatedAt = :updatedAt WHERE id = :productId")
    suspend fun setProductActive(productId: Int, isActive: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE products SET inStock = :inStock, updatedAt = :updatedAt WHERE id = :productId")
    suspend fun setProductStock(productId: Int, inStock: Boolean, updatedAt: Long = System.currentTimeMillis())

    // Product Images
    @Query("SELECT * FROM product_images ORDER BY productId ASC, sortOrder ASC")
    fun observeAllImages(): Flow<List<ProductImageEntity>>

    @Query("SELECT * FROM product_images WHERE productId = :productId ORDER BY sortOrder ASC")
    suspend fun getImagesForProduct(productId: Int): List<ProductImageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImages(images: List<ProductImageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImage(image: ProductImageEntity): Long

    @Query("DELETE FROM product_images WHERE productId = :productId")
    suspend fun deleteImagesForProduct(productId: Int)

    @Query("DELETE FROM product_images WHERE id = :imageId")
    suspend fun deleteImageById(imageId: Int)

    // Product Videos / Reels
    @Query("SELECT * FROM product_videos ORDER BY createdAt DESC")
    fun observeAllVideos(): Flow<List<ProductVideoEntity>>

    @Query("DELETE FROM product_videos WHERE productId = :productId AND videoUri != ''")
    suspend fun clearUploadedVideosForProduct(productId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: ProductVideoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<ProductVideoEntity>)

    @Update
    suspend fun updateVideo(video: ProductVideoEntity)

    @Delete
    suspend fun deleteVideo(video: ProductVideoEntity)

    // Product Variations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariations(variations: List<ProductVariationEntity>)

    @Query("DELETE FROM product_variations WHERE productId = :productId")
    suspend fun deleteVariationsForProduct(productId: Int)

    // Enquiries
    @Query("SELECT * FROM customer_enquiries ORDER BY createdAt DESC")
    fun observeAllEnquiries(): Flow<List<EnquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnquiry(enquiry: EnquiryEntity): Long

    @Query("UPDATE customer_enquiries SET status = :status WHERE id = :id")
    suspend fun updateEnquiryStatus(id: Int, status: String)

    @Delete
    suspend fun deleteEnquiry(enquiry: EnquiryEntity)

    // Settings
    @Query("SELECT * FROM website_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<WebsiteSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: WebsiteSettingsEntity)

    // Banners
    @Query("SELECT * FROM homepage_banners ORDER BY sortOrder ASC")
    fun observeAllBanners(): Flow<List<BannerEntity>>

    @Query("SELECT * FROM homepage_banners WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun observeActiveBanners(): Flow<List<BannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanner(banner: BannerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanners(banners: List<BannerEntity>)

    @Update
    suspend fun updateBanner(banner: BannerEntity)

    @Delete
    suspend fun deleteBanner(banner: BannerEntity)

    @Transaction
    suspend fun saveProductComplete(
        product: ProductEntity,
        images: List<ProductImageEntity>,
        variations: List<ProductVariationEntity>,
        video: ProductVideoEntity?
    ): Int {
        val savedId = if (product.id == 0) {
            insertProduct(product).toInt()
        } else {
            updateProduct(product.copy(updatedAt = System.currentTimeMillis()))
            product.id
        }
        deleteImagesForProduct(savedId)
        if (images.isNotEmpty()) {
            insertImages(
                images.mapIndexed { idx, img ->
                    img.copy(id = 0, productId = savedId, sortOrder = idx)
                }
            )
        }
        deleteVariationsForProduct(savedId)
        if (variations.isNotEmpty()) {
            insertVariations(
                variations.map { it.copy(id = 0, productId = savedId) }
            )
        }
        if (video != null) {
            clearUploadedVideosForProduct(savedId)
            insertVideo(video.copy(id = 0, productId = savedId))
        }
        return savedId
    }
}
