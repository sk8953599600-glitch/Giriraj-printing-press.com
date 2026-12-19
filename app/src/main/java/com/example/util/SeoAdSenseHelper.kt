package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.example.data.db.AdSenseSettingsEntity
import com.example.data.db.BlogArticleEntity
import com.example.data.db.PolicyPageEntity
import com.example.data.db.WebsiteSettingsEntity

object SeoAdSenseHelper {

    private val PUBLISHER_ID_REGEX = Regex("^pub-\\d{10,20}$")
    private val AD_CLIENT_REGEX = Regex("^ca-pub-\\d{10,20}$")
    private val SLOT_ID_REGEX = Regex("^\\d{6,15}$")

    fun normalizePublisherId(raw: String): String {
        val trimmed = raw.trim().lowercase()
        return when {
            trimmed.startsWith("ca-pub-") -> trimmed.removePrefix("ca-")
            else -> trimmed
        }
    }

    fun normalizeAdClientId(rawPublisherOrClient: String): String {
        val pub = normalizePublisherId(rawPublisherOrClient)
        return if (pub.startsWith("pub-")) "ca-$pub" else pub
    }

    fun isValidPublisherId(raw: String): Boolean =
        PUBLISHER_ID_REGEX.matches(normalizePublisherId(raw))

    fun isValidAdClientId(raw: String): Boolean =
        AD_CLIENT_REGEX.matches(raw.trim().lowercase())

    fun isValidSlotId(raw: String): Boolean =
        SLOT_ID_REGEX.matches(raw.trim())

    /**
     * Strict policy-safe gate: never renders an ad unit unless the admin explicitly
     * enables ads AND supplies both a real valid Publisher ID and valid Slot ID.
     */
    fun canRenderAdSlot(
        settings: AdSenseSettingsEntity,
        placementEnabled: Boolean,
        slotId: String
    ): Boolean {
        if (!settings.adsEnabled || !placementEnabled) return false
        val pubOk = isValidPublisherId(settings.publisherId) || isValidAdClientId(settings.adClientId)
        return pubOk && isValidSlotId(slotId)
    }

    fun buildAdsTxt(settings: AdSenseSettingsEntity): String {
        val custom = settings.adsTxtContent.trim()
        if (custom.isNotEmpty()) return custom
        val pub = normalizePublisherId(settings.publisherId.ifBlank { settings.adClientId })
        if (!PUBLISHER_ID_REGEX.matches(pub)) {
            return "# Add your real Google AdSense Publisher ID (pub-xxxxxxxxxxxxxxxx) in AdSense Settings to generate ads.txt"
        }
        return "google.com, $pub, DIRECT, f08c47fec0942fa0"
    }

    fun buildRobotsTxt(siteDomainUrl: String): String {
        val base = cleanBaseUrl(siteDomainUrl)
        val sitemapLine = if (base.isNotEmpty()) {
            "Sitemap: $base/sitemap.xml"
        } else {
            "# Sitemap: https://your-domain.com/sitemap.xml"
        }
        return """
            User-agent: *
            Allow: /
            Disallow: /admin/
            Disallow: /customer-orders/
            Disallow: /checkout/

            $sitemapLine
        """.trimIndent()
    }

    fun buildXmlSitemap(
        siteDomainUrl: String,
        articles: List<BlogArticleEntity>,
        policies: List<PolicyPageEntity>
    ): String {
        val base = cleanBaseUrl(siteDomainUrl).ifEmpty { "https://your-domain.example" }
        val urls = buildList {
            add("$base/")
            add("$base/catalog")
            add("$base/guides")
            add("$base/reels")
            policies.forEach { add("$base/policy/${it.slug}") }
            articles.filter { it.isPublished }.forEach { add("$base/guides/${it.slug}") }
        }
        val entries = urls.joinToString("\n") { loc ->
            "  <url>\n    <loc>${escapeXml(loc)}</loc>\n  </url>"
        }
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
            $entries
            </urlset>
        """.trimIndent()
    }

    fun buildLocalBusinessJsonLd(
        siteSettings: WebsiteSettingsEntity,
        siteDomainUrl: String
    ): String {
        val base = cleanBaseUrl(siteDomainUrl).ifEmpty { "https://your-domain.example" }
        val safeName = escapeJson(siteSettings.businessName)
        val safeTagline = escapeJson(siteSettings.tagline)
        val safePhone = escapeJson(siteSettings.whatsappNumber)
        val safeInstagram = escapeJson(siteSettings.instagramUrl)
        val safeAddress = escapeJson(siteSettings.address)
        return """
            {
              "@context": "https://schema.org",
              "@type": "LocalBusiness",
              "name": "$safeName",
              "description": "$safeTagline",
              "url": "$base",
              "telephone": "$safePhone",
              "address": "$safeAddress",
              "sameAs": [
                "$safeInstagram"
              ]
            }
        """.trimIndent()
    }

    fun buildVerificationHeadSnippet(settings: AdSenseSettingsEntity): String {
        val custom = settings.verificationHeadSnippet.trim()
        if (custom.isNotEmpty()) return custom
        val client = normalizeAdClientId(settings.adClientId.ifBlank { settings.publisherId })
        if (!AD_CLIENT_REGEX.matches(client)) {
            return "<!-- Enter your real AdSense Publisher ID (ca-pub-...) to generate your <head> verification snippet -->"
        }
        return """
            <script async src="https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js?client=$client"
                 crossorigin="anonymous"></script>
        """.trimIndent()
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, title: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    private fun cleanBaseUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed else "https://$trimmed"
    }

    private fun escapeXml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

    private fun escapeJson(input: String): String =
        input.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", " ")
}
