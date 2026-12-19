package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.PinHasher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        AdminUserEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        ProductImageEntity::class,
        ProductVideoEntity::class,
        ProductVariationEntity::class,
        EnquiryEntity::class,
        WebsiteSettingsEntity::class,
        BannerEntity::class,
        CustomerEntity::class,
        CustomerAddressEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        OrderSpecificationEntity::class,
        PaymentEntity::class,
        OrderStatusHistoryEntity::class,
        UploadedFileEntity::class,
        AdminSettingsEntity::class,
        BlogArticleEntity::class,
        PolicyPageEntity::class,
        AdSenseSettingsEntity::class,
        InstagramAccountEntity::class,
        InstagramReelEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class GirirajDatabase : RoomDatabase() {
    abstract fun dao(): GirirajDao
    abstract fun orderDao(): OrderDao
    abstract fun contentDao(): ContentDao
    abstract fun instagramDao(): InstagramDao

    companion object {
        @Volatile
        private var INSTANCE: GirirajDatabase? = null

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `articles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `slug` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `hindiSubtitle` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `authorName` TEXT NOT NULL,
                        `readMinutes` INTEGER NOT NULL,
                        `metaDescription` TEXT NOT NULL,
                        `heroResName` TEXT NOT NULL,
                        `isPublished` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_articles_slug` ON `articles` (`slug`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `policy_pages` (
                        `slug` TEXT NOT NULL PRIMARY KEY,
                        `title` TEXT NOT NULL,
                        `hindiTitle` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `adsense_settings` (
                        `id` INTEGER NOT NULL PRIMARY KEY,
                        `adsEnabled` INTEGER NOT NULL,
                        `publisherId` TEXT NOT NULL,
                        `adClientId` TEXT NOT NULL,
                        `headerAdSlotId` TEXT NOT NULL,
                        `homepageMidSlotId` TEXT NOT NULL,
                        `articleInContentSlotId` TEXT NOT NULL,
                        `footerAdSlotId` TEXT NOT NULL,
                        `showHeaderPlacement` INTEGER NOT NULL,
                        `showHomepagePlacement` INTEGER NOT NULL,
                        `showArticlePlacement` INTEGER NOT NULL,
                        `showFooterPlacement` INTEGER NOT NULL,
                        `adsTxtContent` TEXT NOT NULL,
                        `verificationHeadSnippet` TEXT NOT NULL,
                        `siteDomainUrl` TEXT NOT NULL,
                        `verificationStatus` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `instagram_account` (
                        `id` INTEGER NOT NULL PRIMARY KEY,
                        `isConnected` INTEGER NOT NULL,
                        `instagramUserId` TEXT NOT NULL,
                        `username` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `accountType` TEXT NOT NULL,
                        `profilePictureUrl` TEXT NOT NULL,
                        `mediaCount` INTEGER NOT NULL,
                        `connectionStatus` TEXT NOT NULL,
                        `autoSyncEnabled` INTEGER NOT NULL,
                        `syncIntervalHours` INTEGER NOT NULL,
                        `lastSyncAt` INTEGER NOT NULL,
                        `lastSyncStatus` TEXT NOT NULL,
                        `lastSyncError` TEXT NOT NULL,
                        `tokenExpiresAt` INTEGER NOT NULL,
                        `backendSyncedMode` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `instagram_reels` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `instagramMediaId` TEXT NOT NULL,
                        `shortcode` TEXT NOT NULL,
                        `reelUrl` TEXT NOT NULL,
                        `caption` TEXT NOT NULL,
                        `thumbnailUrl` TEXT NOT NULL,
                        `mediaUrl` TEXT NOT NULL,
                        `publishedAt` INTEGER NOT NULL,
                        `syncedAt` INTEGER NOT NULL,
                        `isVisible` INTEGER NOT NULL,
                        `sourceType` TEXT NOT NULL,
                        `syncStatus` TEXT NOT NULL,
                        `lastError` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_instagram_reels_instagramMediaId` ON `instagram_reels` (`instagramMediaId`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_instagram_reels_shortcode` ON `instagram_reels` (`shortcode`)"
                )
            }
        }

        fun getInstance(context: Context): GirirajDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GirirajDatabase::class.java,
                    "giriraj_printing_press.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun seedContentIfEmpty(contentDao: ContentDao) {
            if (contentDao.getArticlesCount() == 0) {
                contentDao.insertArticlesIgnore(defaultSeedArticles())
            }
            if (contentDao.getPolicyPagesCount() == 0) {
                contentDao.insertPolicyPagesIgnore(defaultSeedPolicyPages())
            }
            if (contentDao.getAdSenseSettingsOnce() == null) {
                contentDao.insertDefaultAdSenseSettings(AdSenseSettingsEntity())
            }
        }
    }

    private class SeedCallback(private val appContext: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val instance = getInstance(appContext)
                seedInitialData(instance.dao())
                instance.orderDao().upsertAdminSettings(AdminSettingsEntity())
                seedContentIfEmpty(instance.contentDao())
            }
        }

        private suspend fun seedInitialData(dao: GirirajDao) {
            // 1. Default Owner Account (PIN: 1984 — hashed with random salt, changeable in Admin Settings)
            val salt = PinHasher.generateSalt()
            dao.insertAdmin(
                AdminUserEntity(
                    username = "admin",
                    displayName = "Giriraj Owner",
                    pinHash = PinHasher.hashPin("1984", salt),
                    salt = salt,
                    role = "Owner"
                )
            )

            // 2. Website Settings
            dao.upsertSettings(WebsiteSettingsEntity())

            // 3. All 10 exclusive Carry Bag Categories
            val categories = listOf(
                CategoryEntity(1, "BOPP Carry Bags", "bopp-carry-bags", "High-gloss laminated print clarity", "#5E1F26", "bag_agarwal_zone", "loop", 1),
                CategoryEntity(2, "Non-Woven Carry Bags", "non-woven-carry-bags", "Eco-friendly reusable daily carriers", "#1E6A42", "bag_zari_aur_zewar", "dcut", 2),
                CategoryEntity(3, "White Carry Bags", "white-carry-bags", "Crisp bright canvas for sharp ink", "#7C746D", "bag_brothers_sheet", "dcut", 3),
                CategoryEntity(4, "Colorful Carry Bags", "colorful-carry-bags", "Vibrant yellow, maroon, teal & black", "#D9A10C", "bag_brand_addiction", "loop", 4),
                CategoryEntity(5, "Loop Handle Carry Bags", "loop-handle-carry-bags", "Reinforced retail & boutique handles", "#4A2C2A", "bag_krishna_textorium", "loop", 5),
                CategoryEntity(6, "D-Cut Carry Bags", "d-cut-carry-bags", "Lightweight punched-handle value bags", "#335C67", "bag_brothers_garments", "dcut", 6),
                CategoryEntity(7, "W-Cut Carry Bags", "w-cut-carry-bags", "U-style gusseted grocery & mart bags", "#2D6A4F", "bag_brothers_art", "wcut", 7),
                CategoryEntity(8, "Printed Carry Bags", "printed-carry-bags", "Single & multicolor offset/flexo print", "#83323B", "bag_zari_aur_zewar", "loop", 8),
                CategoryEntity(9, "Customized Logo Carry Bags", "customized-logo-carry-bags", "Tailored branding for shops & showrooms", "#C69B4F", "bag_brand_addiction", "loop", 9),
                CategoryEntity(10, "Shopping Carry Bags", "shopping-carry-bags", "Heavy-duty garments & footwear carriers", "#1F1A18", "bag_agarwal_zone", "loop", 10)
            )
            categories.forEach { dao.insertCategory(it) }

            // 4. Homepage Hero Banners using real Giriraj bag mockups
            dao.insertBanners(
                listOf(
                    BannerEntity(
                        title = "Crafted Carry Bags.\nUnforgettable Brands.",
                        subtitle = "Direct carry bag manufacturing & custom logo printing — BOPP, Non-Woven, Loop Handle, D-Cut & W-Cut.",
                        ctaText = "View Products",
                        ctaAction = "catalog",
                        imageUriOrRes = "bag_zari_aur_zewar",
                        isResource = true,
                        sortOrder = 0
                    ),
                    BannerEntity(
                        title = "Matte Black & Metallic\nGold Foil Editions",
                        subtitle = "Elevate your garments, jewellery, and footwear showroom packaging with razor-sharp custom print.",
                        ctaText = "Get Best Price",
                        ctaAction = "whatsapp",
                        imageUriOrRes = "bag_krishna_textorium",
                        isResource = true,
                        sortOrder = 1
                    ),
                    BannerEntity(
                        title = "Vibrant Colorful Bags\nBuilt for Bulk Retail",
                        subtitle = "Factory-direct MOQ rates, crisp multi-color ink registration, and pan-India dispatch in 5–7 days.",
                        ctaText = "Customize Your Bag",
                        ctaAction = "custom",
                        imageUriOrRes = "bag_brand_addiction",
                        isResource = true,
                        sortOrder = 2
                    )
                )
            )

            // 5. Seed 10 Authentic Products using ALL 7 real user bag photographs
            val now = System.currentTimeMillis()

            val p1 = ProductEntity(
                name = "Zari Aur Zewar Gold-Print Loop Bag",
                categoryId = 9,
                categoryName = "Customized Logo Carry Bags",
                description = "Signature marigold yellow non-woven loop handle carry bag engineered for jewellery boutiques and ethnic wear showrooms. Features ultra-crisp charcoal botanical crest printing with zero ink smudge, reinforced heat-sealed loop handles, and wide bottom gusset.",
                availableColors = "Yellow, Maroon, Cream, Black, Red, Royal Blue",
                material = "Virgin Non-Woven Fabric (PP)",
                sizeDimensions = "14 × 10 × 4 in",
                gsm = "80 GSM",
                thickness = "Heavy Boutique Grade",
                handleType = "Soft Reinforced Loop Handle",
                moq = "1000 Pieces",
                priceRate = 6.80,
                rateUnit = "Per Piece",
                isBestSeller = true,
                isFeatured = true,
                primaryColorHex = "#E8B923",
                createdAt = now - 10_000_000,
                updatedAt = now
            )
            val p1Id = dao.insertProduct(p1).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p1Id, uriOrResName = "bag_zari_aur_zewar", isResource = true, sortOrder = 0, label = "Front Showcase"),
                    ProductImageEntity(productId = p1Id, uriOrResName = "bag_brand_addiction", isResource = true, sortOrder = 1, label = "Yellow Series Companion")
                )
            )
            dao.insertVariations(
                listOf(
                    ProductVariationEntity(productId = p1Id, sizeLabel = "12 × 9 × 3 in", gsm = "70 GSM", priceRate = 5.40, rateUnit = "Per Piece", moq = "1000 Pieces", colorName = "Yellow"),
                    ProductVariationEntity(productId = p1Id, sizeLabel = "14 × 10 × 4 in", gsm = "80 GSM", priceRate = 6.80, rateUnit = "Per Piece", moq = "1000 Pieces", colorName = "Yellow"),
                    ProductVariationEntity(productId = p1Id, sizeLabel = "16 × 12 × 4 in", gsm = "90 GSM", priceRate = 8.50, rateUnit = "Per Piece", moq = "500 Pieces", colorName = "Maroon")
                )
            )

            val p2 = ProductEntity(
                name = "Krishna Textorium Matte Black Foil Bag",
                categoryId = 5,
                categoryName = "Loop Handle Carry Bags",
                description = "Luxury matte-charcoal loop handle shopping bag printed with metallic antique gold artwork. Built for men's, ladies' and kids' garment showrooms & footwear outlets looking for unmistakable shelf prestige.",
                availableColors = "Charcoal Black, Deep Maroon, Navy Blue, Forest Green",
                material = "Laminated Non-Woven / BOPP Matte",
                sizeDimensions = "16 × 12 × 4 in",
                gsm = "100 GSM",
                thickness = "100 GSM + Matte Coating",
                handleType = "Die-Cut Box Loop Handle",
                moq = "500 Pieces",
                priceRate = 9.50,
                rateUnit = "Per Piece",
                isBestSeller = true,
                isNewArrival = true,
                isFeatured = true,
                primaryColorHex = "#242120",
                createdAt = now - 9_000_000,
                updatedAt = now - 100_000
            )
            val p2Id = dao.insertProduct(p2).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p2Id, uriOrResName = "bag_krishna_textorium", isResource = true, sortOrder = 0, label = "Gold Foil Artwork"),
                    ProductImageEntity(productId = p2Id, uriOrResName = "bag_agarwal_zone", isResource = true, sortOrder = 1, label = "Matching Black Series")
                )
            )
            dao.insertVariations(
                listOf(
                    ProductVariationEntity(productId = p2Id, sizeLabel = "14 × 10 × 4 in", gsm = "90 GSM", priceRate = 8.20, rateUnit = "Per Piece", moq = "500 Pieces", colorName = "Black"),
                    ProductVariationEntity(productId = p2Id, sizeLabel = "16 × 12 × 4 in", gsm = "100 GSM", priceRate = 9.50, rateUnit = "Per Piece", moq = "500 Pieces", colorName = "Black"),
                    ProductVariationEntity(productId = p2Id, sizeLabel = "18 × 14 × 5 in", gsm = "120 GSM", priceRate = 12.40, rateUnit = "Per Piece", moq = "500 Pieces", colorName = "Maroon")
                )
            )

            val p3 = ProductEntity(
                name = "Brand Addiction Retail Loop Carry Bag",
                categoryId = 4,
                categoryName = "Colorful Carry Bags",
                description = "High-visibility retail yellow carry bag with balanced decorative dividers, crisp serif typography, and contact footer printing. Ideal for fixed-price garment stores, boutiques, and franchise shops.",
                availableColors = "Yellow, White, Orange, Pink, Sky Blue",
                material = "Non-Woven Polypropylene",
                sizeDimensions = "14 × 11 × 4 in",
                gsm = "80 GSM",
                thickness = "Standard Retail Strength",
                handleType = "Heat-Sealed Loop Handle",
                moq = "1000 Pieces",
                priceRate = 6.25,
                rateUnit = "Per Piece",
                isBestSeller = true,
                isFeatured = true,
                primaryColorHex = "#E8B923",
                createdAt = now - 8_000_000,
                updatedAt = now - 200_000
            )
            val p3Id = dao.insertProduct(p3).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p3Id, uriOrResName = "bag_brand_addiction", isResource = true, sortOrder = 0, label = "Custom Brand Layout"),
                    ProductImageEntity(productId = p3Id, uriOrResName = "bag_zari_aur_zewar", isResource = true, sortOrder = 1, label = "Color Reference")
                )
            )
            dao.insertVariations(
                listOf(
                    ProductVariationEntity(productId = p3Id, sizeLabel = "12 × 10 × 3 in", gsm = "70 GSM", priceRate = 5.10, rateUnit = "Per Piece", moq = "1000 Pieces"),
                    ProductVariationEntity(productId = p3Id, sizeLabel = "14 × 11 × 4 in", gsm = "80 GSM", priceRate = 6.25, rateUnit = "Per Piece", moq = "1000 Pieces")
                )
            )

            val p4 = ProductEntity(
                name = "Agarwal Zone Heavy BOPP Shopping Bag",
                categoryId = 1,
                categoryName = "BOPP Carry Bags",
                description = "Heavy-duty laminated BOPP shopping carry bag designed for sports accessories, denim, footwear boxes, and apparel retail. Scratch-resistant sheen with deep black ink coverage and bright metallic gold typography.",
                availableColors = "Black, Burgundy, Navy, White, Silver",
                material = "BOPP Laminated Non-Woven",
                sizeDimensions = "16 × 13 × 5 in",
                gsm = "110 GSM",
                thickness = "32 Micron Film + 80 GSM Base",
                handleType = "Strong Gusset Loop Handle",
                moq = "500 Pieces",
                priceRate = 10.20,
                rateUnit = "Per Piece",
                isBestSeller = true,
                isNewArrival = true,
                isFeatured = true,
                primaryColorHex = "#242120",
                createdAt = now - 7_000_000,
                updatedAt = now - 300_000
            )
            val p4Id = dao.insertProduct(p4).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p4Id, uriOrResName = "bag_agarwal_zone", isResource = true, sortOrder = 0, label = "BOPP Matte Finish"),
                    ProductImageEntity(productId = p4Id, uriOrResName = "bag_krishna_textorium", isResource = true, sortOrder = 1, label = "Gold Print Close-Up")
                )
            )
            dao.insertVariations(
                listOf(
                    ProductVariationEntity(productId = p4Id, sizeLabel = "10 × 14 in", gsm = "80 GSM", priceRate = 7.40, rateUnit = "Per Piece", moq = "1000 Pieces"),
                    ProductVariationEntity(productId = p4Id, sizeLabel = "14 × 18 × 4 in", gsm = "100 GSM", priceRate = 9.20, rateUnit = "Per Piece", moq = "500 Pieces"),
                    ProductVariationEntity(productId = p4Id, sizeLabel = "16 × 13 × 5 in", gsm = "110 GSM", priceRate = 10.20, rateUnit = "Per Piece", moq = "500 Pieces")
                )
            )

            val p5 = ProductEntity(
                name = "Brother's Garments Printed Carry Bag",
                categoryId = 8,
                categoryName = "Printed Carry Bags",
                description = "High-contrast custom printed men's wear carry bag with dual-contact header, bold brand wordmark, social icons, and crisp street address footer. Ideal for readymade garment counters.",
                availableColors = "Yellow, White, Cream, Grey, Blue",
                material = "Non-Woven / BOPP Gloss",
                sizeDimensions = "12 × 16 × 3 in",
                gsm = "70 GSM",
                thickness = "High-Tear Flexo Grade",
                handleType = "Loop / D-Cut Optional",
                moq = "1000 Pieces",
                priceRate = 215.0,
                rateUnit = "Per KG",
                isNewArrival = true,
                primaryColorHex = "#F0DC19",
                createdAt = now - 6_000_000,
                updatedAt = now - 400_000
            )
            val p5Id = dao.insertProduct(p5).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p5Id, uriOrResName = "bag_brothers_garments", isResource = true, sortOrder = 0, label = "Men's Wear Layout"),
                    ProductImageEntity(productId = p5Id, uriOrResName = "bag_brothers_sheet", isResource = true, sortOrder = 1, label = "Twin Print Proof")
                )
            )
            dao.insertVariations(
                listOf(
                    ProductVariationEntity(productId = p5Id, sizeLabel = "10 × 14 in", gsm = "60 GSM", priceRate = 198.0, rateUnit = "Per KG", moq = "50 KG"),
                    ProductVariationEntity(productId = p5Id, sizeLabel = "12 × 16 in", gsm = "70 GSM", priceRate = 215.0, rateUnit = "Per KG", moq = "50 KG")
                )
            )

            val p6 = ProductEntity(
                name = "Brother's Art Gallery Gift D-Cut Bag",
                categoryId = 6,
                categoryName = "D-Cut Carry Bags",
                description = "Compact, economical D-Cut punched handle bag with sharp single-color print registration for gift shops, photo studios, mobile stores, and boutique counters.",
                availableColors = "Yellow, White, Light Green, Peach, Blue",
                material = "Virgin Non-Woven PP",
                sizeDimensions = "10 × 14 in",
                gsm = "60 GSM",
                thickness = "Standard D-Cut Sheet",
                handleType = "Reinforced D-Cut Handle",
                moq = "2000 Pieces",
                priceRate = 2850.0,
                rateUnit = "Per 1000 Pieces",
                isNewArrival = true,
                primaryColorHex = "#F0DC19",
                createdAt = now - 5_000_000,
                updatedAt = now - 500_000
            )
            val p6Id = dao.insertProduct(p6).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p6Id, uriOrResName = "bag_brothers_art", isResource = true, sortOrder = 0, label = "Art Studio Print"),
                    ProductImageEntity(productId = p6Id, uriOrResName = "bag_brothers_sheet", isResource = true, sortOrder = 1, label = "Proof Sheet")
                )
            )

            val p7 = ProductEntity(
                name = "Classic Non-Woven Box Gusset Bag",
                categoryId = 2,
                categoryName = "Non-Woven Carry Bags",
                description = "Reusable ultrasonic-welded Non-Woven carry bag with generous side & bottom gusset. Perfect everyday carrier for apparel showrooms, sweet shops, and festive hampers.",
                availableColors = "Yellow, Cream, White, Red, Bottle Green, Black",
                material = "100% Recyclable Non-Woven",
                sizeDimensions = "13 × 16 × 4 in",
                gsm = "80 GSM",
                thickness = "Tear-Proof Stitched/Sealed",
                handleType = "Soft Loop Handle",
                moq = "1000 Pieces",
                priceRate = 5.90,
                rateUnit = "Per Piece",
                isBestSeller = true,
                primaryColorHex = "#C69B4F",
                createdAt = now - 4_000_000,
                updatedAt = now - 600_000
            )
            val p7Id = dao.insertProduct(p7).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p7Id, uriOrResName = "bag_zari_aur_zewar", isResource = true, sortOrder = 0, label = "Non-Woven Sample")
                )
            )

            val p8 = ProductEntity(
                name = "Crystal White Offset Printed Carry Bag",
                categoryId = 3,
                categoryName = "White Carry Bags",
                description = "Pure snow-white carry bag ideal for vibrant logo colors, sharp barcode/QR printing, and medical/pharmacy/cosmetic retail chains seeking a spotless clean look.",
                availableColors = "Pure White, Ivory White, Off-White",
                material = "Virgin White Non-Woven / BOPP",
                sizeDimensions = "10 × 14 in",
                gsm = "70 GSM",
                thickness = "Crisp Smooth Finish",
                handleType = "D-Cut or Loop Handle",
                moq = "2000 Pieces",
                priceRate = 3100.0,
                rateUnit = "Per 1000 Pieces",
                primaryColorHex = "#F5F2EC",
                createdAt = now - 3_000_000,
                updatedAt = now - 700_000
            )
            val p8Id = dao.insertProduct(p8).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p8Id, uriOrResName = "bag_brothers_sheet", isResource = true, sortOrder = 0, label = "Double Print Spec")
                )
            )

            val p9 = ProductEntity(
                name = "Heavy-Duty W-Cut Grocery & Mart Bag",
                categoryId = 7,
                categoryName = "W-Cut Carry Bags",
                description = "Deep side-gusset W-Cut (U-Cut) carry bag engineered to carry heavy supermarkets, vegetable, kirana, and bakery orders effortlessly with balanced weight distribution.",
                availableColors = "White, Yellow, Green, Orange, Light Blue",
                material = "Eco Non-Woven Fabric",
                sizeDimensions = "13 × 17 × 4 in",
                gsm = "60 GSM",
                thickness = "High Load Tensile",
                handleType = "W-Cut / U-Cut Vest Handle",
                moq = "100 KG",
                priceRate = 178.0,
                rateUnit = "Per KG",
                primaryColorHex = "#2D6A4F",
                createdAt = now - 2_000_000,
                updatedAt = now - 800_000
            )
            val p9Id = dao.insertProduct(p9).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p9Id, uriOrResName = "bag_brand_addiction", isResource = true, sortOrder = 0, label = "Custom Mart Print")
                )
            )

            val p10 = ProductEntity(
                name = "Executive BOPP Gloss Shopping Bag",
                categoryId = 10,
                categoryName = "Shopping Carry Bags",
                description = "Flagship showroom shopping carry bag with panoramic multicolor print capability, moisture-resistant BOPP film lamination, and ultra-strong reinforced gussets.",
                availableColors = "Black, Burgundy, Gold, White, Royal Blue",
                material = "BOPP Laminated PP Woven/Non-Woven",
                sizeDimensions = "18 × 14 × 5 in",
                gsm = "120 GSM",
                thickness = "Showroom Heavy Grade",
                handleType = "Twisted / Soft Loop Handle",
                moq = "500 Pieces",
                priceRate = 12.80,
                rateUnit = "Per Piece",
                isNewArrival = true,
                primaryColorHex = "#5E1F26",
                createdAt = now - 1_000_000,
                updatedAt = now - 900_000
            )
            val p10Id = dao.insertProduct(p10).toInt()
            dao.insertImages(
                listOf(
                    ProductImageEntity(productId = p10Id, uriOrResName = "bag_agarwal_zone", isResource = true, sortOrder = 0, label = "Flagship Black Edition"),
                    ProductImageEntity(productId = p10Id, uriOrResName = "bag_krishna_textorium", isResource = true, sortOrder = 1, label = "Boutique Gold Foil")
                )
            )

            // 6. Seed Video Gallery / Instagram Reels (9:16 vertical cards)
            dao.insertVideos(
                listOf(
                    ProductVideoEntity(
                        productId = p1Id,
                        title = "Zari Aur Zewar Gold Crest Print",
                        description = "Watch sharp marigold-yellow non-woven loop bags roll off the press with crisp floral branding.",
                        thumbnailUriOrRes = "bag_zari_aur_zewar",
                        isResourceThumb = true,
                        instagramUrl = "https://www.instagram.com/girirajprintingpress/",
                        categoryTag = "Reels",
                        durationLabel = "0:24",
                        createdAt = now - 100_000
                    ),
                    ProductVideoEntity(
                        productId = p2Id,
                        title = "Matte Black & Metallic Gold Foil Bags",
                        description = "Custom showroom finish for Krishna Textorium — deep matte black paired with gleaming gold artwork.",
                        thumbnailUriOrRes = "bag_krishna_textorium",
                        isResourceThumb = true,
                        instagramUrl = "https://www.instagram.com/girirajprintingpress/",
                        categoryTag = "Product Demo",
                        durationLabel = "0:32",
                        createdAt = now - 200_000
                    ),
                    ProductVideoEntity(
                        productId = p3Id,
                        title = "Bulk Brand Addiction Batch Dispatch",
                        description = "Freshly stacked 5,000-piece yellow retail carry bag order inspected and packed for Delhi dispatch.",
                        thumbnailUriOrRes = "bag_brand_addiction",
                        isResourceThumb = true,
                        instagramUrl = "https://www.instagram.com/girirajprintingpress/",
                        categoryTag = "Customer Orders",
                        durationLabel = "0:19",
                        createdAt = now - 300_000
                    ),
                    ProductVideoEntity(
                        productId = p4Id,
                        title = "BOPP Lamination & Handle Welding Line",
                        description = "Inside our manufacturing press: high-strength ultrasonic loop welding and zero-bubble BOPP bonding.",
                        thumbnailUriOrRes = "bag_agarwal_zone",
                        isResourceThumb = true,
                        instagramUrl = "https://www.instagram.com/girirajprintingpress/",
                        categoryTag = "Manufacturing",
                        durationLabel = "0:41",
                        createdAt = now - 400_000
                    ),
                    ProductVideoEntity(
                        productId = p5Id,
                        title = "Dual-Brand Sheet Layout Preview",
                        description = "Precision artwork proofing for Brother's Garments & Brother's Art Gallery before final screen printing.",
                        thumbnailUriOrRes = "bag_brothers_sheet",
                        isResourceThumb = true,
                        instagramUrl = "https://www.instagram.com/girirajprintingpress/",
                        categoryTag = "Reels",
                        durationLabel = "0:27",
                        createdAt = now - 500_000
                    )
                )
            )

            // 7. Seed a sample Customer Enquiry so the Admin Inbox immediately demonstrates live workflow
            dao.insertEnquiry(
                EnquiryEntity(
                    productId = p1Id,
                    productName = "Zari Aur Zewar Gold-Print Loop Bag",
                    customerName = "Rajesh Gupta",
                    customerPhone = "9876501234",
                    size = "14 × 10 × 4 in",
                    gsm = "80 GSM",
                    color = "Yellow",
                    quantity = "2000 Pieces",
                    notes = "Need 2-side logo printing in deep maroon ink with phone number on back.",
                    status = "New",
                    sourceChannel = "WhatsApp"
                )
            )
        }
    }
}

val DefaultCustomerReviews = listOf(
    CustomerReview(
        id = 1,
        customerName = "Ankit Arora",
        businessName = "Zari Aur Zewar",
        city = "New Delhi",
        rating = 5,
        comment = "The yellow loop-handle bags came out brighter and cleaner than our design mockup. Zero ink smudge and strong handles!",
        bagOrdered = "80 GSM Loop Handle Bag"
    ),
    CustomerReview(
        id = 2,
        customerName = "Gourav Sharma",
        businessName = "Brother's Garments",
        city = "Karnal",
        rating = 5,
        comment = "Best bulk rate and timely dispatch. Our shop logo and Instagram handle printed razor sharp on every single bag.",
        bagOrdered = "70 GSM Printed Carry Bag"
    ),
    CustomerReview(
        id = 3,
        customerName = "Vikas Agarwal",
        businessName = "Agarwal Zone",
        city = "Sonitpur, Assam",
        rating = 5,
        comment = "Matte black bags with gold ink elevated our showroom look immediately. Customers actually reuse our bags everywhere.",
        bagOrdered = "110 GSM BOPP Shopping Bag"
    ),
    CustomerReview(
        id = 4,
        customerName = "Deepak Malhotra",
        businessName = "Brand Addiction",
        city = "Mahipalpur, Delhi",
        rating = 5,
        comment = "Very easy WhatsApp ordering and instant proof approval. Delivered 3,000 customized bags right on schedule.",
        bagOrdered = "80 GSM Colorful Loop Bag"
    )
)
