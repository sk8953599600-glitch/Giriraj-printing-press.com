package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.AdSenseSettingsEntity
import com.example.data.db.BlogArticleEntity
import com.example.data.db.PolicyPageEntity
import com.example.data.db.WebsiteSettingsEntity
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.HindiDevanagari
import com.example.ui.theme.Terracotta
import com.example.util.SeoAdSenseHelper

@Composable
fun AdminAdSenseSettingsSection(
    adSenseSettings: AdSenseSettingsEntity,
    websiteSettings: WebsiteSettingsEntity,
    articles: List<BlogArticleEntity>,
    policyPages: List<PolicyPageEntity>,
    onSaveAdSense: (AdSenseSettingsEntity) -> Unit
) {
    val context = LocalContext.current

    var adsEnabled by remember(adSenseSettings) { mutableStateOf(adSenseSettings.adsEnabled) }
    var publisherId by remember(adSenseSettings) { mutableStateOf(adSenseSettings.publisherId) }
    var adClientId by remember(adSenseSettings) { mutableStateOf(adSenseSettings.adClientId) }
    var headerSlotId by remember(adSenseSettings) { mutableStateOf(adSenseSettings.headerAdSlotId) }
    var homepageSlotId by remember(adSenseSettings) { mutableStateOf(adSenseSettings.homepageMidSlotId) }
    var articleSlotId by remember(adSenseSettings) { mutableStateOf(adSenseSettings.articleInContentSlotId) }
    var footerSlotId by remember(adSenseSettings) { mutableStateOf(adSenseSettings.footerAdSlotId) }
    var showHeader by remember(adSenseSettings) { mutableStateOf(adSenseSettings.showHeaderPlacement) }
    var showHomepage by remember(adSenseSettings) { mutableStateOf(adSenseSettings.showHomepagePlacement) }
    var showArticle by remember(adSenseSettings) { mutableStateOf(adSenseSettings.showArticlePlacement) }
    var showFooter by remember(adSenseSettings) { mutableStateOf(adSenseSettings.showFooterPlacement) }
    var siteDomain by remember(adSenseSettings) { mutableStateOf(adSenseSettings.siteDomainUrl) }
    var adsTxt by remember(adSenseSettings) { mutableStateOf(adSenseSettings.adsTxtContent) }
    var headSnippet by remember(adSenseSettings) { mutableStateOf(adSenseSettings.verificationHeadSnippet) }
    var verificationStatus by remember(adSenseSettings) { mutableStateOf(adSenseSettings.verificationStatus) }
    var previewTab by remember { mutableStateOf("ads.txt") }

    val draft = remember(
        adsEnabled, publisherId, adClientId, headerSlotId, homepageSlotId, articleSlotId,
        footerSlotId, showHeader, showHomepage, showArticle, showFooter, siteDomain,
        adsTxt, headSnippet, verificationStatus
    ) {
        adSenseSettings.copy(
            adsEnabled = adsEnabled,
            publisherId = publisherId.trim(),
            adClientId = adClientId.trim(),
            headerAdSlotId = headerSlotId.trim(),
            homepageMidSlotId = homepageSlotId.trim(),
            articleInContentSlotId = articleSlotId.trim(),
            footerAdSlotId = footerSlotId.trim(),
            showHeaderPlacement = showHeader,
            showHomepagePlacement = showHomepage,
            showArticlePlacement = showArticle,
            showFooterPlacement = showFooter,
            siteDomainUrl = siteDomain.trim(),
            adsTxtContent = adsTxt.trim(),
            verificationHeadSnippet = headSnippet.trim(),
            verificationStatus = verificationStatus
        )
    }

    val exportedText = remember(previewTab, draft, websiteSettings, articles, policyPages) {
        when (previewTab) {
            "ads.txt" -> SeoAdSenseHelper.buildAdsTxt(draft)
            "robots.txt" -> SeoAdSenseHelper.buildRobotsTxt(draft.siteDomainUrl)
            "sitemap.xml" -> SeoAdSenseHelper.buildXmlSitemap(draft.siteDomainUrl, articles, policyPages)
            "JSON-LD" -> SeoAdSenseHelper.buildLocalBusinessJsonLd(websiteSettings, draft.siteDomainUrl)
            else -> SeoAdSenseHelper.buildVerificationHeadSnippet(draft)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Policy-Ready AdSense & SEO Setup",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "No fake publisher IDs or demo ads are bundled. Ad slots stay hidden unless enabled with your real Google AdSense Publisher ID and Slot ID. AdSense approval requires submitting your live public web domain (note: native Android apps use AdMob separately).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        item {
            val statusOptions = listOf("Not Configured", "Pending Review", "Verified", "Needs Attention")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable Ad Placements", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Only active when valid Publisher ID & Slot ID are entered",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = adsEnabled,
                            onCheckedChange = { adsEnabled = it },
                            modifier = Modifier.testTag("adsense_enable_switch")
                        )
                    }

                    Text("Verification Status", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(statusOptions) { st ->
                            FilterChip(
                                selected = verificationStatus == st,
                                onClick = { verificationStatus = st },
                                label = { Text(st) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = siteDomain,
                        onValueChange = { siteDomain = it },
                        label = { Text("Live Website Domain URL") },
                        placeholder = { Text("https://girirajprintingpress.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = publisherId,
                        onValueChange = { publisherId = it },
                        label = { Text("AdSense Publisher ID (pub-...)") },
                        placeholder = { Text("pub-XXXXXXXXXXXXXXXX") },
                        singleLine = true,
                        isError = publisherId.isNotBlank() && !SeoAdSenseHelper.isValidPublisherId(publisherId),
                        supportingText = {
                            if (publisherId.isNotBlank() && !SeoAdSenseHelper.isValidPublisherId(publisherId)) {
                                Text("Expected format: pub- followed by 10–20 digits")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = adClientId,
                        onValueChange = { adClientId = it },
                        label = { Text("Ad Client ID (ca-pub-..., optional)") },
                        placeholder = { Text("Auto-derived from Publisher ID if blank") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Safe Placement Controls & Slot IDs", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Placements stay strictly clear of login/OTP, WhatsApp, Order Now, UPI payment, and private customer order screens.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PlacementConfigRow("Header Slot", headerSlotId, { headerSlotId = it }, showHeader, { showHeader = it })
                    PlacementConfigRow("Homepage Content Break", homepageSlotId, { homepageSlotId = it }, showHomepage, { showHomepage = it })
                    PlacementConfigRow("Blog Article In-Content", articleSlotId, { articleSlotId = it }, showArticle, { showArticle = it })
                    PlacementConfigRow("Public Footer Slot", footerSlotId, { footerSlotId = it }, showFooter, { showFooter = it })
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Custom ads.txt & Verification <head>", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = adsTxt,
                        onValueChange = { adsTxt = it },
                        label = { Text("Custom ads.txt Content (optional)") },
                        placeholder = { Text("Leave blank to auto-generate from Publisher ID") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = headSnippet,
                        onValueChange = { headSnippet = it },
                        label = { Text("HTML <head> Verification Snippet (optional)") },
                        placeholder = { Text("Paste Google AdSense verification tag for web export") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveAdSense(draft) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_adsense_button")
                    ) {
                        Text("Save AdSense & SEO Settings")
                    }
                }
            }
        }

        item {
            val exportTabs = listOf("ads.txt", "robots.txt", "sitemap.xml", "JSON-LD", "<head>")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SEO & Technical File Exports", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(exportTabs) { t ->
                            FilterChip(
                                selected = previewTab == t,
                                onClick = { previewTab = t },
                                label = { Text(t) }
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = exportedText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { SeoAdSenseHelper.copyToClipboard(context, previewTab, exportedText) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy $previewTab", maxLines = 1)
                        }
                        Button(
                            onClick = { SeoAdSenseHelper.shareText(context, "Giriraj $previewTab", exportedText) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlacementConfigRow(
    label: String,
    slotId: String,
    onSlotChange: (String) -> Unit,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Switch(checked = enabled, onCheckedChange = onEnabledChange)
        }
        OutlinedTextField(
            value = slotId,
            onValueChange = onSlotChange,
            label = { Text("$label Slot ID (digits)") },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AdminArticlesCmsSection(
    articles: List<BlogArticleEntity>,
    onSaveArticle: (BlogArticleEntity) -> Unit,
    onTogglePublished: (Int, Boolean) -> Unit,
    onDeleteArticle: (BlogArticleEntity) -> Unit
) {
    var editing by remember { mutableStateOf<BlogArticleEntity?>(null) }
    var isCreating by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<BlogArticleEntity?>(null) }

    if (isCreating || editing != null) {
        ArticleEditorForm(
            existing = editing,
            onSave = {
                onSaveArticle(it)
                isCreating = false
                editing = null
            },
            onCancel = {
                isCreating = false
                editing = null
            }
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(
                onClick = { isCreating = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add New Carry Bag Guide")
            }
        }
        items(articles, key = { it.id }) { article ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(article.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (article.hindiSubtitle.isNotBlank()) {
                                Text(
                                    article.hindiSubtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = HindiDevanagari),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                "${article.category} • ${article.readMinutes} min read",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { editing = article }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit guide", tint = EmeraldGreen)
                        }
                        IconButton(onClick = { toDelete = article }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete guide", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (article.isPublished) "Published" else "Draft",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (article.isPublished) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = article.isPublished,
                            onCheckedChange = { onTogglePublished(article.id, it) }
                        )
                    }
                }
            }
        }
    }

    toDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete Guide?") },
            text = { Text("Remove \"${target.title}\" permanently?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteArticle(target)
                    toDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ArticleEditorForm(
    existing: BlogArticleEntity?,
    onSave: (BlogArticleEntity) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var hindiSubtitle by remember { mutableStateOf(existing?.hindiSubtitle ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Buying Guide") }
    var summary by remember { mutableStateOf(existing?.summary ?: "") }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var metaDescription by remember { mutableStateOf(existing?.metaDescription ?: "") }
    var heroResName by remember { mutableStateOf(existing?.heroResName ?: "bag_zari_aur_zewar") }
    var readMinutesText by remember { mutableStateOf((existing?.readMinutes ?: 4).toString()) }
    var isPublished by remember { mutableStateOf(existing?.isPublished ?: true) }

    val heroOptions = listOf(
        "bag_zari_aur_zewar",
        "bag_krishna_textorium",
        "bag_brand_addiction",
        "bag_agarwal_zone",
        "bag_brothers_garments",
        "bag_brothers_art",
        "bag_brothers_sheet"
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                if (existing == null) "New Carry Bag Guide" else "Edit Guide",
                style = MaterialTheme.typography.headlineMedium,
                color = EmeraldGreen
            )
        }
        item { OutlinedTextField(title, { title = it }, label = { Text("Article Title") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(hindiSubtitle, { hindiSubtitle = it }, label = { Text("Hindi Subtitle (optional)") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(category, { category = it }, label = { Text("Category (e.g., Materials, Buying Guide)") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(readMinutesText, { readMinutesText = it.filter(Char::isDigit) }, label = { Text("Estimated Read Minutes") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
        item {
            Text("Cover Image", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(heroOptions) { opt ->
                    FilterChip(
                        selected = heroResName == opt,
                        onClick = { heroResName = opt },
                        label = { Text(opt.removePrefix("bag_").replace("_", " ")) }
                    )
                }
            }
        }
        item { OutlinedTextField(summary, { summary = it }, label = { Text("Short Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(content, { content = it }, label = { Text("Full Guide Content") }, minLines = 8, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(metaDescription, { metaDescription = it }, label = { Text("SEO Meta Description") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Publish Immediately", style = MaterialTheme.typography.titleSmall)
                Switch(checked = isPublished, onCheckedChange = { isPublished = it })
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onCancel, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(50.dp)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val slug = existing?.slug ?: title.lowercase()
                            .replace(Regex("[^a-z0-9]+"), "-")
                            .trim('-')
                            .ifBlank { "guide-${System.currentTimeMillis()}" }
                        onSave(
                            BlogArticleEntity(
                                id = existing?.id ?: 0,
                                slug = slug,
                                title = title.trim().ifBlank { "Carry Bag Guide" },
                                hindiSubtitle = hindiSubtitle.trim(),
                                category = category.trim().ifBlank { "Guide" },
                                summary = summary.trim(),
                                content = content.trim(),
                                readMinutes = readMinutesText.toIntOrNull()?.coerceAtLeast(1) ?: 4,
                                metaDescription = metaDescription.trim().ifBlank { summary.trim() },
                                heroResName = heroResName,
                                isPublished = isPublished,
                                sortOrder = existing?.sortOrder ?: 99,
                                createdAt = existing?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    },
                    enabled = title.isNotBlank() && content.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("Save Guide")
                }
            }
        }
    }
}

@Composable
fun AdminPolicyPagesEditorSection(
    policyPages: List<PolicyPageEntity>,
    onSavePolicyPage: (PolicyPageEntity) -> Unit
) {
    var selectedSlug by remember(policyPages) {
        mutableStateOf(policyPages.firstOrNull()?.slug ?: "")
    }
    val current = policyPages.firstOrNull { it.slug == selectedSlug } ?: policyPages.firstOrNull()

    var title by remember(current?.slug, current?.updatedAt) { mutableStateOf(current?.title ?: "") }
    var hindiTitle by remember(current?.slug, current?.updatedAt) { mutableStateOf(current?.hindiTitle ?: "") }
    var summary by remember(current?.slug, current?.updatedAt) { mutableStateOf(current?.summary ?: "") }
    var content by remember(current?.slug, current?.updatedAt) { mutableStateOf(current?.content ?: "") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Select Policy Page to Edit (7 Required Pages)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(policyPages, key = { it.slug }) { page ->
                    FilterChip(
                        selected = page.slug == current?.slug,
                        onClick = { selectedSlug = page.slug },
                        label = { Text(page.title) }
                    )
                }
            }
        }
        if (current != null) {
            item { OutlinedTextField(title, { title = it }, label = { Text("Page Title") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(hindiTitle, { hindiTitle = it }, label = { Text("Hindi Title") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(summary, { summary = it }, label = { Text("Short Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(content, { content = it }, label = { Text("Full Policy Content") }, minLines = 12, modifier = Modifier.fillMaxWidth()) }
            item {
                Button(
                    onClick = {
                        onSavePolicyPage(
                            current.copy(
                                title = title.trim().ifBlank { current.title },
                                hindiTitle = hindiTitle.trim(),
                                summary = summary.trim(),
                                content = content.trim()
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Save ${current.title}")
                }
            }
        }
    }
}
