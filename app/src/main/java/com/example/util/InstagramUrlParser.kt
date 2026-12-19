package com.example.util

import java.net.URI

/**
 * Strict allowlist URL parser for official Instagram Reels & Posts.
 * Prevents untrusted schemes (javascript:, file:, data:) and builds safe
 * official Instagram embed URLs.
 */
object InstagramUrlParser {

    private val ALLOWED_INSTAGRAM_HOSTS = setOf(
        "instagram.com",
        "www.instagram.com",
        "m.instagram.com"
    )

    private val ALLOWED_EMBED_HOSTS = ALLOWED_INSTAGRAM_HOSTS + setOf(
        "cdninstagram.com",
        "fbcdn.net"
    )

    private val SHORTCODE_REGEX = Regex("^[A-Za-z0-9_-]{5,40}$")
    private val REEL_PATH_REGEX = Regex("^/(reel|reels|p|tv)/([A-Za-z0-9_-]{5,40})(/.*)?$")

    fun extractShortcode(rawUrl: String): String? {
        val cleaned = rawUrl.trim()
        if (cleaned.isEmpty()) return null
        val uri = runCatching { URI(cleaned) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "https" && scheme != "http") return null
        val host = uri.host?.lowercase() ?: return null
        if (host !in ALLOWED_INSTAGRAM_HOSTS) return null
        val match = REEL_PATH_REGEX.matchEntire(uri.path ?: "") ?: return null
        val code = match.groupValues[2]
        return if (SHORTCODE_REGEX.matches(code)) code else null
    }

    fun normalizeReelPermalink(rawUrl: String): String? {
        val code = extractShortcode(rawUrl) ?: return null
        return "https://www.instagram.com/reel/$code/"
    }

    fun buildOfficialEmbedUrl(shortcode: String): String? {
        val clean = shortcode.trim()
        if (!SHORTCODE_REGEX.matches(clean)) return null
        return "https://www.instagram.com/reel/$clean/embed/captioned/"
    }

    fun buildOfficialEmbedHtml(shortcode: String): String? {
        val permalink = normalizeReelPermalink("https://www.instagram.com/reel/$shortcode/") ?: return null
        val embedUrl = buildOfficialEmbedUrl(shortcode) ?: return null
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
              <style>
                * { box-sizing: border-box; margin: 0; padding: 0; }
                html, body { width: 100%; height: 100%; background: #0E1F1C; overflow: hidden; }
                iframe {
                  width: 100%;
                  height: 100%;
                  border: 0;
                  display: block;
                  background: #0E1F1C;
                }
              </style>
            </head>
            <body>
              <iframe
                src="$embedUrl"
                title="Instagram Reel"
                data-permalink="$permalink"
                allow="autoplay; clipboard-write; encrypted-media; picture-in-picture; web-share"
                allowfullscreen="true"
                scrolling="yes">
              </iframe>
            </body>
            </html>
        """.trimIndent()
    }

    fun isAllowedWebViewHost(rawUrl: String): Boolean {
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https") return false
        val host = uri.host?.lowercase() ?: return false
        return ALLOWED_EMBED_HOSTS.any { allowed -> host == allowed || host.endsWith(".$allowed") }
    }
}
