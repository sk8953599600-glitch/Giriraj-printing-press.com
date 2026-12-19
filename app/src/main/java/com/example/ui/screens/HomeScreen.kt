package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.AdSenseSettingsEntity
import com.example.data.db.BannerEntity
import com.example.data.db.BlogArticleEntity
import com.example.data.db.CategoryEntity
import com.example.data.db.DefaultCustomerReviews
import com.example.data.db.InstagramReelEntity
import com.example.data.db.PolicyPageEntity
import com.example.data.db.ProductVideoEntity
import com.example.data.db.ProductWithDetails
import com.example.data.db.WebsiteSettingsEntity
import com.example.ui.components.AdSensePlacementSlot
import com.example.ui.components.BrandMediaImage
import com.example.ui.components.RatingStars
import com.example.ui.components.SectionHeader
import com.example.ui.components.ProductShowcaseCard
import com.example.ui.components.VideoReelPreviewCard
import com.example.ui.components.parseHexColor
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.HindiDevanagari
import com.example.ui.theme.InstagramMagenta
import com.example.ui.theme.InstagramOrange
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MetallicGoldLight
import com.example.ui.theme.PressBurgundy
import com.example.ui.theme.PressBurgundyDark
import com.example.ui.theme.WhatsAppGreen
import com.example.util.InstagramHelper

@Composable
fun HomeScreen(
    settings: WebsiteSettingsEntity,
    banners: List<BannerEntity>,
    categories: List<CategoryEntity>,
    products: List<ProductWithDetails>,
    videos: List<ProductVideoEntity>,
    instagramReels: List<InstagramReelEntity>,
    articles: List<BlogArticleEntity>,
    policyPages: List<PolicyPageEntity>,
    adSenseSettings: AdSenseSettingsEntity,
    onProductClick: (Int) -> Unit,
    onCategoryClick: (Int?) -> Unit,
    onOpenReels: () -> Unit,
    onPlayVideo: (ProductVideoEntity) -> Unit,
    onOpenInstagramReel: (InstagramReelEntity) -> Unit,
    onOpenGuides: () -> Unit,
    onArticleClick: (Int) -> Unit,
    onPolicyClick: (String) -> Unit,
    onOpenCustomRequirement: () -> Unit,
    onWhatsAppGeneral: () -> Unit,
    onProductWhatsApp: (ProductWithDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val bestSellers = remember(products) { products.filter { it.product.isBestSeller }.ifEmpty { products.take(4) } }
    val newArrivals = remember(products) { products.filter { it.product.isNewArrival }.ifEmpty { products.take(4) } }
    val boppBags = remember(products) {
        products.filter { it.product.categoryName.contains("BOPP", ignoreCase = true) }.ifEmpty { products.take(2) }
    }
    val nonWovenBags = remember(products) {
        products.filter {
            it.product.categoryName.contains("Non-Woven", ignoreCase = true) ||
                it.product.material.contains("Non-Woven", ignoreCase = true)
        }.take(6)
    }
    val colorfulBags = remember(products) {
        products.filter {
            it.product.categoryName.contains("Colorful", ignoreCase = true) ||
                it.product.primaryColorHex.equals("#E8B923", true) ||
                it.product.primaryColorHex.equals("#F0DC19", true)
        }.ifEmpty { products.take(4) }
    }

    val printingGallery = remember {
        listOf(
            Triple("Zari Aur Zewar", "Gold-on-Marigold Boutique Loop Bag", "bag_zari_aur_zewar"),
            Triple("Krishna Textorium", "Matte Black & Metallic Gold Foil", "bag_krishna_textorium"),
            Triple("Brand Addiction", "Vibrant Retail Yellow Loop Bag", "bag_brand_addiction"),
            Triple("Agarwal Zone", "Heavy-Duty BOPP Showroom Bag", "bag_agarwal_zone"),
            Triple("Brother's Garments", "Crisp Men's Wear Printed Bag", "bag_brothers_garments"),
            Triple("Brother's Art Gallery", "Custom Gift Studio D-Cut Print", "bag_brothers_art")
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        // 1. Editorial Brand Top Header + Hero Banner Carousel
        item {
            Column {
                BrandTopMasthead(
                    settings = settings,
                    onInstagramClick = { InstagramHelper.openUrl(context, settings.instagramUrl, "Instagram") },
                    onWhatsAppClick = onWhatsAppGeneral
                )
                HeroBannerCarousel(
                    businessName = settings.businessName,
                    banners = banners,
                    onViewProducts = { onCategoryClick(null) },
                    onGetBestPrice = onWhatsAppGeneral,
                    onCustomizeBag = onOpenCustomRequirement,
                    onWhatsApp = onWhatsAppGeneral
                )
                Spacer(Modifier.height(14.dp))
                // Quick Primary Action Strip (4 requested CTAs)
                QuickHeroActionRow(
                    onViewProducts = { onCategoryClick(null) },
                    onBestPrice = onWhatsAppGeneral,
                    onCustomize = onOpenCustomRequirement,
                    onWhatsApp = onWhatsAppGeneral
                )
            }
        }

        // 2. Explore Our Carry Bags (All 10 Categories)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    eyebrow = "10 Specialized Categories",
                    title = "Explore Our Carry Bags",
                    actionText = "All Bags",
                    onAction = { onCategoryClick(null) }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categories, key = { it.id }) { cat ->
                        CategoryShowcaseTile(
                            category = cat,
                            onClick = { onCategoryClick(cat.id) }
                        )
                    }
                }
            }
        }

        // 3. Best Selling Products
        item {
            ProductRailSection(
                eyebrow = "Most Ordered Bulk Styles",
                title = "Best Selling Products",
                items = bestSellers,
                onViewAll = { onCategoryClick(null) },
                onProductClick = onProductClick,
                onProductWhatsApp = onProductWhatsApp
            )
        }

        // 4. New Arrivals
        item {
            ProductRailSection(
                eyebrow = "Fresh Off The Press",
                title = "New Arrivals",
                items = newArrivals,
                onViewAll = { onCategoryClick(null) },
                onProductClick = onProductClick,
                onProductWhatsApp = onProductWhatsApp
            )
        }

        // 5. BOPP Carry Bags Collection
        item {
            CollectionHighlightBand(
                eyebrow = "Gloss & Matte Lamination",
                title = "BOPP Carry Bags Collection",
                subtitle = "Scratch-resistant laminated finish with crisp photographic print clarity for apparel, footwear & retail chains.",
                accentColor = PressBurgundy,
                items = boppBags,
                onExplore = {
                    val boppId = categories.firstOrNull { it.name.contains("BOPP", true) }?.id
                    onCategoryClick(boppId)
                },
                onProductClick = onProductClick,
                onProductWhatsApp = onProductWhatsApp
            )
        }

        // 6. Non-Woven Carry Bags Collection
        item {
            ProductRailSection(
                eyebrow = "Eco-Friendly & Reusable",
                title = "Non-Woven Carry Bags Collection",
                items = nonWovenBags,
                onViewAll = {
                    val id = categories.firstOrNull { it.name.contains("Non-Woven", true) }?.id
                    onCategoryClick(id)
                },
                onProductClick = onProductClick,
                onProductWhatsApp = onProductWhatsApp
            )
        }

        // 7. Colorful Carry Bags Collection
        item {
            ProductRailSection(
                eyebrow = "Vibrant Retail Shades",
                title = "Colorful Carry Bags Collection",
                items = colorfulBags,
                onViewAll = {
                    val id = categories.firstOrNull { it.name.contains("Colorful", true) }?.id
                    onCategoryClick(id)
                },
                onProductClick = onProductClick,
                onProductWhatsApp = onProductWhatsApp
            )
        }

        // 8. Customized Printing Gallery (Real Giriraj Client Mockups)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    eyebrow = "Real Client Print Showcase",
                    title = "Customized Printing Gallery",
                    actionText = "Order Yours",
                    onAction = onOpenCustomRequirement
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(printingGallery) { (brand, desc, resName) ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .width(248.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(onClick = onOpenCustomRequirement)
                        ) {
                            Column {
                                BrandMediaImage(
                                    uriOrResName = resName,
                                    isResource = true,
                                    contentDescription = brand,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1.38f)
                                )
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = brand,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. Latest Instagram Reels Preview
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    eyebrow = "GIRIRAJ PRINTING PRESS – VIDEO GALLERY",
                    title = "Latest Instagram Reels",
                    actionText = "See All",
                    onAction = onOpenReels
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(instagramReels.take(6), key = { "home_ig_${it.id}" }) { igReel ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = PressBurgundyDark),
                            modifier = Modifier
                                .width(178.dp)
                                .aspectRatio(9f / 16f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenInstagramReel(igReel) }
                                .testTag("home_ig_reel_${igReel.shortcode}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(InstagramMagenta.copy(alpha = 0.25f), PressBurgundyDark)
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = InstagramMagenta,
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Text(
                                        text = if (igReel.sourceType == "MANUAL_BACKUP") "IG EMBED" else "SYNCED REEL",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = "Open official Instagram Reel embed",
                                        tint = MetallicGoldLight,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = "Tap to Play\nOfficial Reel",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = igReel.caption.ifBlank { "Instagram Reel (${igReel.shortcode})" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.align(Alignment.BottomStart)
                                )
                            }
                        }
                    }
                    items(videos.take(5), key = { it.id }) { reel ->
                        VideoReelPreviewCard(
                            video = reel,
                            onPlayClick = { onPlayVideo(reel) },
                            onInstagramClick = {
                                InstagramHelper.openUrl(
                                    context,
                                    reel.instagramUrl.ifBlank { settings.instagramUrl },
                                    "Instagram Reel"
                                )
                            },
                            modifier = Modifier.width(178.dp)
                        )
                    }
                }
            }
        }

        // 10. Why Choose Giriraj Printing Press?
        item {
            WhyChooseSection()
        }

        // 11. Customer Reviews
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    eyebrow = "Trusted By Retail Brands",
                    title = "Customer Reviews"
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(DefaultCustomerReviews, key = { it.id }) { rev ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.width(268.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                RatingStars(rev.rating)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "\"${rev.comment}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "${rev.customerName} • ${rev.businessName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${rev.city} — ${rev.bagOrdered}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 11.5 Carry Bag Knowledge Guides & Policy-Safe Content Break Slot
        if (articles.isNotEmpty()) {
            item {
                AdSensePlacementSlot(
                    settings = adSenseSettings,
                    placementEnabled = adSenseSettings.showHomepagePlacement,
                    slotId = adSenseSettings.homepageMidSlotId,
                    placementLabel = "Homepage Content Break"
                )
            }
            item {
                CarryBagGuidesHomeSection(
                    articles = articles,
                    onSeeAll = onOpenGuides,
                    onArticleClick = onArticleClick
                )
            }
        }

        // 12. Contact Us Card
        item {
            ContactSection(
                settings = settings,
                onCallClick = { InstagramHelper.dialPhone(context, settings.phoneDisplay) },
                onInstagramClick = { InstagramHelper.openUrl(context, settings.instagramUrl, "Instagram") },
                onWhatsAppClick = onWhatsAppGeneral
            )
        }

        // 13. WhatsApp Enquiry Banner CTA
        item {
            WhatsAppEnquiryBanner(
                businessName = settings.businessName,
                onWhatsAppClick = onWhatsAppGeneral,
                onCustomClick = onOpenCustomRequirement
            )
        }

        // 14. Editorial Brand Footer with all 7 Policy Pages
        item {
            BrandPolicyFooter(
                businessName = settings.businessName,
                policyPages = policyPages,
                onOpenGuides = onOpenGuides,
                onPolicyClick = onPolicyClick
            )
        }

        item {
            AdSensePlacementSlot(
                settings = adSenseSettings,
                placementEnabled = adSenseSettings.showFooterPlacement,
                slotId = adSenseSettings.footerAdSlotId,
                placementLabel = "Footer"
            )
        }
    }
}

@Composable
private fun BrandTopMasthead(
    settings: WebsiteSettingsEntity,
    onInstagramClick: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PressBurgundy,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = null,
                        tint = MetallicGoldLight,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = settings.businessName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "प्रीमियम कैरी बैग निर्माण एवं प्रिंटिंग",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = HindiDevanagari,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(InstagramOrange, InstagramMagenta)))
                    .clickable(onClick = onInstagramClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = "Open Instagram",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = WhatsAppGreen,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onWhatsAppClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "Contact on WhatsApp",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCarousel(
    businessName: String,
    banners: List<BannerEntity>,
    onViewProducts: () -> Unit,
    onGetBestPrice: () -> Unit,
    onCustomizeBag: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val active = banners.ifEmpty {
        listOf(
            BannerEntity(
                title = "Crafted Carry Bags.\nUnforgettable Brands.",
                subtitle = "BOPP, Non-Woven, Loop Handle, D-Cut, W-Cut & Custom Logo Printing.",
                ctaText = "View Products",
                ctaAction = "catalog",
                imageUriOrRes = "bag_zari_aur_zewar",
                isResource = true
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { active.size })

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val banner = active[page]
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    BrandMediaImage(
                        uriOrResName = banner.imageUriOrRes,
                        isResource = banner.isResource,
                        contentDescription = banner.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Deep burgundy & charcoal editorial gradient overlay for crisp text legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        PressBurgundyDark.copy(alpha = 0.94f),
                                        PressBurgundyDark.copy(alpha = 0.72f),
                                        Color.Black.copy(alpha = 0.25f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MetallicGold.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, MetallicGoldLight.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = businessName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = MetallicGoldLight,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth(0.88f)) {
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 26.sp,
                                    lineHeight = 31.sp
                                ),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = banner.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    when (banner.ctaAction) {
                                        "whatsapp" -> onGetBestPrice()
                                        "custom" -> onCustomizeBag()
                                        else -> onViewProducts()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MetallicGold,
                                    contentColor = CharcoalInk
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("hero_cta_button")
                            ) {
                                Text(
                                    text = banner.ctaText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(active.size) { index ->
                val selected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (selected) 22.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }
    }
}

@Composable
private fun QuickHeroActionRow(
    onViewProducts: () -> Unit,
    onBestPrice: () -> Unit,
    onCustomize: () -> Unit,
    onWhatsApp: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            QuickActionPill("View Products", Icons.Rounded.ShoppingBag, PressBurgundy, Color.White, onViewProducts)
        }
        item {
            QuickActionPill("Get Best Price", Icons.Rounded.LocalOffer, MetallicGold, CharcoalInk, onBestPrice)
        }
        item {
            QuickActionPill("Customize Your Bag", Icons.Rounded.DesignServices, MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface, onCustomize)
        }
        item {
            QuickActionPill("WhatsApp Us", Icons.Rounded.Chat, WhatsAppGreen, Color.White, onWhatsApp)
        }
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: ImageVector,
    container: Color,
    content: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = container,
        border = if (container == MaterialTheme.colorScheme.surface) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        shadowElevation = 1.dp,
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = content,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CategoryShowcaseTile(
    category: CategoryEntity,
    onClick: () -> Unit
) {
    val accent = remember(category.accentHex) { parseHexColor(category.accentHex) }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("category_card_${category.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .background(accent.copy(alpha = 0.14f))
            ) {
                if (category.previewRes.isNotBlank()) {
                    BrandMediaImage(
                        uriOrResName = category.previewRes,
                        isResource = true,
                        contentDescription = category.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(accent.copy(alpha = 0.18f))
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProductRailSection(
    eyebrow: String,
    title: String,
    items: List<ProductWithDetails>,
    onViewAll: () -> Unit,
    onProductClick: (Int) -> Unit,
    onProductWhatsApp: (ProductWithDetails) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(eyebrow = eyebrow, title = title, actionText = "View All", onAction = onViewAll)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.product.id }) { item ->
                ProductShowcaseCard(
                    item = item,
                    onClick = { onProductClick(item.product.id) },
                    onWhatsAppClick = { onProductWhatsApp(item) },
                    modifier = Modifier.width(214.dp)
                )
            }
        }
    }
}

@Composable
private fun CollectionHighlightBand(
    eyebrow: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    items: List<ProductWithDetails>,
    onExplore: () -> Unit,
    onProductClick: (Int) -> Unit,
    onProductWhatsApp: (ProductWithDetails) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(accentColor.copy(alpha = 0.08f), accentColor.copy(alpha = 0.02f))
                )
            )
            .padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(eyebrow = eyebrow, title = title, actionText = "Explore", onAction = onExplore)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { "band_${it.product.id}" }) { item ->
                ProductShowcaseCard(
                    item = item,
                    onClick = { onProductClick(item.product.id) },
                    onWhatsAppClick = { onProductWhatsApp(item) },
                    modifier = Modifier.width(220.dp)
                )
            }
        }
    }
}

@Composable
private fun WhyChooseSection() {
    val pillars = listOf(
        Triple("Direct Factory Rates", "No middlemen — wholesale pricing per piece, per KG, or per 1000 bags.", Icons.Outlined.Factory),
        Triple("Razor-Sharp Printing", "High-contrast single, multicolor & metallic gold logo registration.", Icons.Outlined.Palette),
        Triple("Quality Checked GSM", "Strict fabric weight, ultrasonic loop welding & tear-strength checks.", Icons.Outlined.Verified),
        Triple("Pan-India Dispatch", "Fast 5–7 working day delivery after artwork proof approval.", Icons.Outlined.LocalShipping)
    )
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "THE GIRIRAJ ADVANTAGE",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = "Why Choose Giriraj Printing Press?",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            pillars.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { (title, desc, icon) ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.height(4.dp))
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactSection(
    settings: WebsiteSettingsEntity,
    onCallClick: () -> Unit,
    onInstagramClick: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "CONTACT US",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = settings.businessName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = settings.aboutText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ContactInfoRow(Icons.Outlined.LocationOn, "${settings.address} • ${settings.cityState}")
            ContactInfoRow(Icons.Outlined.Phone, settings.phoneDisplay)
            ContactInfoRow(Icons.Outlined.Schedule, settings.workingHours)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Call Now")
                }
                OutlinedButton(
                    onClick = onInstagramClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Instagram")
                }
            }
            Button(
                onClick = onWhatsAppClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Chat on WhatsApp (${settings.phoneDisplay})")
            }
        }
    }
}

@Composable
private fun ContactInfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun WhatsAppEnquiryBanner(
    businessName: String,
    onWhatsAppClick: () -> Unit,
    onCustomClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PressBurgundyDark),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(PressBurgundyDark, PressBurgundy)
                    )
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "NEED CUSTOM LOGO CARRY BAGS?",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold),
                color = MetallicGoldLight
            )
            Text(
                text = "Send Your Logo & Get Instant Factory Quotation",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )
            Text(
                text = "Share your bag size, GSM, color, and reference artwork directly with $businessName on WhatsApp.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onWhatsAppClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp", maxLines = 1)
                }
                Button(
                    onClick = onCustomClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = CharcoalInk),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Icon(Icons.Rounded.DesignServices, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Custom Spec", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun CarryBagGuidesHomeSection(
    articles: List<BlogArticleEntity>,
    onSeeAll: () -> Unit,
    onArticleClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = "Knowledge & Buying Guides",
            title = "Carry Bag Guides",
            actionText = "All Guides",
            onAction = onSeeAll
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(articles.take(6), key = { it.id }) { article ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .width(246.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onArticleClick(article.id) }
                        .testTag("home_guide_card_${article.slug}")
                ) {
                    Column {
                        BrandMediaImage(
                            uriOrResName = article.heroResName,
                            isResource = true,
                            contentDescription = article.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2.0f)
                        )
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${article.category.uppercase()} • ${article.readMinutes} MIN READ",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = article.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                minLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (article.hindiSubtitle.isNotBlank()) {
                                Text(
                                    text = article.hindiSubtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = HindiDevanagari),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandPolicyFooter(
    businessName: String,
    policyPages: List<PolicyPageEntity>,
    onOpenGuides: () -> Unit,
    onPolicyClick: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PressBurgundyDark,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = businessName,
                style = MaterialTheme.typography.headlineMedium,
                color = MetallicGoldLight
            )
            Text(
                text = "गिरिराज प्रिंटिंग प्रेस — कस्टम कैरी बैग मैन्युफैक्चरिंग और प्रिंटिंग",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = HindiDevanagari),
                color = Color.White.copy(alpha = 0.85f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "POLICIES & INFORMATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MetallicGold
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MetallicGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenGuides)
                ) {
                    Text(
                        text = "Read All Guides",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MetallicGoldLight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            policyPages.chunked(2).forEach { rowPages ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowPages.forEach { page ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPolicyClick(page.slug) }
                                .testTag("footer_policy_${page.slug}")
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = page.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.92f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (rowPages.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            Text(
                text = "© ${businessName} • Dedicated Carry Bag Manufacturing & Printing",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.62f)
            )
        }
    }
}
