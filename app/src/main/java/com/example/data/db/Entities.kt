package com.example.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "admin_users", indices = [Index(value = ["username"], unique = true)])
data class AdminUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val displayName: String,
    val pinHash: String,
    val salt: String,
    val role: String = "Owner",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories", indices = [Index(value = ["slug"], unique = true)])
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val slug: String,
    val subtitle: String,
    val accentHex: String,
    val previewRes: String = "",
    val bagStyle: String = "loop",
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)

@Entity(
    tableName = "products",
    indices = [Index(value = ["categoryId"])]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val categoryId: Int,
    val categoryName: String,
    val description: String,
    val availableColors: String,
    val material: String,
    val sizeDimensions: String,
    val gsm: String,
    val thickness: String,
    val handleType: String,
    val moq: String,
    val priceRate: Double,
    val rateUnit: String,
    val customPrintingAvailable: Boolean = true,
    val logoPrinting: Boolean = true,
    val inStock: Boolean = true,
    val isActive: Boolean = true,
    val isBestSeller: Boolean = false,
    val isNewArrival: Boolean = false,
    val isFeatured: Boolean = false,
    val primaryColorHex: String = "#E8B923",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "product_images",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"])]
)
data class ProductImageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val uriOrResName: String,
    val isResource: Boolean = false,
    val sortOrder: Int = 0,
    val label: String = ""
)

@Entity(
    tableName = "product_videos",
    indices = [Index(value = ["productId"])]
)
data class ProductVideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int? = null,
    val title: String,
    val description: String,
    val videoUri: String = "",
    val thumbnailUriOrRes: String,
    val isResourceThumb: Boolean = true,
    val instagramUrl: String = "",
    val categoryTag: String = "Reels",
    val durationLabel: String = "0:28",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "product_variations",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"])]
)
data class ProductVariationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val sizeLabel: String,
    val gsm: String,
    val priceRate: Double,
    val rateUnit: String,
    val moq: String,
    val colorName: String = ""
)

@Entity(tableName = "customer_enquiries")
data class EnquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int? = null,
    val productName: String,
    val customerName: String,
    val customerPhone: String,
    val size: String,
    val gsm: String,
    val color: String,
    val quantity: String,
    val notes: String,
    val status: String = "New",
    val sourceChannel: String = "WhatsApp",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "website_settings")
data class WebsiteSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "GIRIRAJ PRINTING PRESS",
    val tagline: String = "Premium Carry Bag Manufacturing & Custom Logo Printing",
    val whatsappNumber: String = "919876543210",
    val phoneDisplay: String = "+91 98765 43210",
    val email: String = "girirajprintingpress@gmail.com",
    val address: String = "Industrial Printing Hub, Main Market Road",
    val cityState: String = "India • Pan-India Bulk Dispatch",
    val instagramHandle: String = "@girirajprintingpress",
    val instagramUrl: String = "https://www.instagram.com/girirajprintingpress/",
    val facebookUrl: String = "https://www.facebook.com/",
    val workingHours: String = "Mon – Sat: 9:30 AM – 8:00 PM",
    val deliveryInfo: String = "Direct factory dispatch across India within 5–7 working days after artwork approval.",
    val aboutText: String = "Giriraj Printing Press exclusively manufactures and prints high-strength carry bags — from glossy BOPP and eco-friendly Non-Woven bags to boutique Loop Handle, D-Cut, W-Cut, and luxury foil-printed shopping bags.",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "homepage_banners")
data class BannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val ctaText: String,
    val ctaAction: String = "catalog",
    val imageUriOrRes: String,
    val isResource: Boolean = true,
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)

data class ProductWithDetails(
    @Embedded val product: ProductEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val images: List<ProductImageEntity> = emptyList(),
    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val videos: List<ProductVideoEntity> = emptyList(),
    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val variations: List<ProductVariationEntity> = emptyList()
) {
    val orderedImages: List<ProductImageEntity>
        get() = images.sortedBy { it.sortOrder }

    val coverImage: ProductImageEntity?
        get() = orderedImages.firstOrNull()

    val colorList: List<String>
        get() = product.availableColors.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

data class CustomerReview(
    val id: Int,
    val customerName: String,
    val businessName: String,
    val city: String,
    val rating: Int,
    val comment: String,
    val bagOrdered: String
)
