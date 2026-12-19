package com.example.data

import com.example.BuildConfig
import com.example.data.db.InstagramReelEntity
import com.example.data.db.InstagramReelSource
import com.example.data.db.InstagramReelSyncStatus
import com.example.util.InstagramUrlParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class InstagramConfigStatus(
    val appId: String,
    val redirectUri: String,
    val backendUrl: String
) {
    val hasAppId: Boolean
        get() = appId.isNotBlank() && !appId.startsWith("CONFIGURE_") && appId.all(Char::isDigit)
    val hasRedirectUri: Boolean
        get() = redirectUri.isNotBlank() && !redirectUri.startsWith("CONFIGURE_")
    val hasBackendUrl: Boolean
        get() = backendUrl.startsWith("https://") && !backendUrl.contains("CONFIGURE_")
    val isOAuthReady: Boolean get() = hasAppId && hasRedirectUri && hasBackendUrl

    val missingRequirements: List<String>
        get() = buildList {
            if (!hasAppId) add("Optional: INSTAGRAM_APP_ID not configured (auto-sync disabled)")
            if (!hasRedirectUri) add("Optional: INSTAGRAM_REDIRECT_URI not configured (default: girirajbags://instagram-auth)")
            if (!hasBackendUrl) add("Optional: HTTPS INSTAGRAM_BACKEND_URL not configured (Meta App Secret must stay server-side)")
        }
}

data class InstagramProfileResponse(
    val userId: String,
    val username: String,
    val displayName: String,
    val accountType: String,
    val profilePictureUrl: String,
    val mediaCount: Int
)

data class InstagramTokenExchangeResult(
    val accessToken: String,
    val expiresInSeconds: Long,
    val profile: InstagramProfileResponse
)

sealed interface InstagramApiResult<out T> {
    data class Success<T>(val data: T) : InstagramApiResult<T>
    data class TokenExpired(val message: String) : InstagramApiResult<Nothing>
    data class RateLimited(val message: String) : InstagramApiResult<Nothing>
    data class PermissionMissing(val message: String) : InstagramApiResult<Nothing>
    data class Error(val message: String, val httpCode: Int = 0) : InstagramApiResult<Nothing>
}

/**
 * Official Meta Instagram API with Instagram Login integration client.
 * - Uses official Meta OAuth endpoint (`https://www.instagram.com/oauth/authorize`).
 * - Exchanges OAuth authorization codes exclusively through the owner's HTTPS backend
 *   (`INSTAGRAM_BACKEND_URL/oauth/exchange`) so the Meta App Secret never enters the APK.
 * - Reads Business/Creator Reels strictly from `graph.instagram.com` (or backend proxy).
 * - Never scrapes Instagram and never emits dummy/fabricated data.
 */
object InstagramApiService {

    const val GRAPH_BASE = "https://graph.instagram.com/v21.0"
    const val OAUTH_AUTHORIZE_BASE = "https://www.instagram.com/oauth/authorize"
    const val REQUIRED_SCOPE = "instagram_business_basic"

    fun currentConfig(): InstagramConfigStatus = InstagramConfigStatus(
        appId = BuildConfig.INSTAGRAM_APP_ID.trim(),
        redirectUri = BuildConfig.INSTAGRAM_REDIRECT_URI.trim(),
        backendUrl = BuildConfig.INSTAGRAM_BACKEND_URL.trim().trimEnd('/')
    )

    fun buildAuthorizationUrl(
        config: InstagramConfigStatus = currentConfig(),
        state: String
    ): String? {
        if (!config.hasAppId || !config.hasRedirectUri) return null
        val encRedirect = URLEncoder.encode(config.redirectUri, "UTF-8")
        val encScope = URLEncoder.encode(REQUIRED_SCOPE, "UTF-8")
        val encState = URLEncoder.encode(state, "UTF-8")
        return "$OAUTH_AUTHORIZE_BASE?enable_fb_login=0&force_authentication=1" +
            "&client_id=${config.appId}" +
            "&redirect_uri=$encRedirect" +
            "&response_type=code" +
            "&scope=$encScope" +
            "&state=$encState"
    }

    suspend fun exchangeCodeViaBackend(
        code: String,
        state: String,
        config: InstagramConfigStatus = currentConfig()
    ): InstagramApiResult<InstagramTokenExchangeResult> = withContext(Dispatchers.IO) {
        if (!config.hasBackendUrl) {
            return@withContext InstagramApiResult.Error(
                "Configure HTTPS INSTAGRAM_BACKEND_URL to exchange OAuth codes safely without embedding your Meta App Secret."
            )
        }
        val endpoint = "${config.backendUrl}/oauth/exchange"
        val body = JSONObject().apply {
            put("code", code)
            put("state", state)
            put("redirect_uri", config.redirectUri)
        }.toString()

        when (val res = executeRequest(endpoint, method = "POST", jsonBody = body)) {
            is HttpOutcome.Ok -> runCatching {
                val json = JSONObject(res.body)
                val token = json.getString("access_token")
                val expiresIn = json.optLong("expires_in", 5_184_000L)
                val pJson = json.optJSONObject("profile") ?: JSONObject()
                val profile = InstagramProfileResponse(
                    userId = pJson.optString("user_id", pJson.optString("id", "")),
                    username = pJson.optString("username", ""),
                    displayName = pJson.optString("name", pJson.optString("username", "")),
                    accountType = pJson.optString("account_type", "BUSINESS"),
                    profilePictureUrl = pJson.optString("profile_picture_url", ""),
                    mediaCount = pJson.optInt("media_count", 0)
                )
                InstagramApiResult.Success(InstagramTokenExchangeResult(token, expiresIn, profile))
            }.getOrElse {
                InstagramApiResult.Error("Invalid response from Instagram backend proxy.")
            }

            is HttpOutcome.Failure -> mapApiError(res.code, res.body)
        }
    }

    suspend fun fetchProfile(
        accessToken: String,
        config: InstagramConfigStatus = currentConfig()
    ): InstagramApiResult<InstagramProfileResponse> = withContext(Dispatchers.IO) {
        val url = if (config.hasBackendUrl) {
            "${config.backendUrl}/instagram/profile"
        } else {
            val fields = "user_id,username,name,account_type,profile_picture_url,media_count"
            "$GRAPH_BASE/me?fields=$fields"
        }
        when (val res = executeRequest(url, method = "GET", bearerToken = accessToken)) {
            is HttpOutcome.Ok -> runCatching {
                val json = JSONObject(res.body)
                InstagramApiResult.Success(
                    InstagramProfileResponse(
                        userId = json.optString("user_id", json.optString("id", "")),
                        username = json.optString("username", ""),
                        displayName = json.optString("name", json.optString("username", "")),
                        accountType = json.optString("account_type", ""),
                        profilePictureUrl = json.optString("profile_picture_url", ""),
                        mediaCount = json.optInt("media_count", 0)
                    )
                )
            }.getOrElse {
                InstagramApiResult.Error("Unable to parse Instagram profile response.")
            }

            is HttpOutcome.Failure -> mapApiError(res.code, res.body)
        }
    }

    suspend fun fetchReels(
        accessToken: String,
        config: InstagramConfigStatus = currentConfig()
    ): InstagramApiResult<List<InstagramReelEntity>> = withContext(Dispatchers.IO) {
        val url = if (config.hasBackendUrl) {
            "${config.backendUrl}/instagram/reels"
        } else {
            val fields = "id,caption,media_type,media_product_type,media_url,thumbnail_url,permalink,timestamp"
            "$GRAPH_BASE/me/media?fields=$fields&limit=25"
        }
        when (val res = executeRequest(url, method = "GET", bearerToken = accessToken)) {
            is HttpOutcome.Ok -> runCatching {
                val root = JSONObject(res.body)
                val data = root.optJSONArray("data")
                val parsed = mutableListOf<InstagramReelEntity>()
                if (data != null) {
                    val now = System.currentTimeMillis()
                    for (i in 0 until data.length()) {
                        val item = data.optJSONObject(i) ?: continue
                        val mediaType = item.optString("media_type", "")
                        val productType = item.optString("media_product_type", "")
                        val isReel = productType.equals("REELS", true) || mediaType.equals("VIDEO", true)
                        if (!isReel) continue

                        val id = item.optString("id", "").trim()
                        val rawPermalink = item.optString("permalink", "").trim()
                        val shortcode = InstagramUrlParser.extractShortcode(rawPermalink) ?: continue
                        val canonicalPermalink = InstagramUrlParser.normalizeReelPermalink(rawPermalink) ?: continue
                        if (id.isBlank()) continue

                        parsed.add(
                            InstagramReelEntity(
                                instagramMediaId = id,
                                shortcode = shortcode,
                                reelUrl = canonicalPermalink,
                                caption = item.optString("caption", "").trim(),
                                thumbnailUrl = item.optString("thumbnail_url", "").trim(),
                                mediaUrl = item.optString("media_url", "").trim(),
                                publishedAt = parseIsoTimestamp(item.optString("timestamp", "")),
                                syncedAt = now,
                                isVisible = true,
                                sourceType = InstagramReelSource.API,
                                syncStatus = InstagramReelSyncStatus.SYNCED,
                                lastError = ""
                            )
                        )
                    }
                }
                InstagramApiResult.Success(parsed)
            }.getOrElse {
                InstagramApiResult.Error("Unable to parse Instagram Reels response.")
            }

            is HttpOutcome.Failure -> mapApiError(res.code, res.body)
        }
    }

    suspend fun refreshLongLivedToken(
        accessToken: String,
        config: InstagramConfigStatus = currentConfig()
    ): InstagramApiResult<Pair<String, Long>> = withContext(Dispatchers.IO) {
        val url = if (config.hasBackendUrl) {
            "${config.backendUrl}/instagram/refresh"
        } else {
            "$GRAPH_BASE/refresh_access_token?grant_type=ig_refresh_token"
        }
        val method = if (config.hasBackendUrl) "POST" else "GET"
        when (val res = executeRequest(url, method = method, bearerToken = accessToken)) {
            is HttpOutcome.Ok -> runCatching {
                val json = JSONObject(res.body)
                val newToken = json.getString("access_token")
                val expiresIn = json.optLong("expires_in", 5_184_000L)
                InstagramApiResult.Success(newToken to expiresIn)
            }.getOrElse {
                InstagramApiResult.Error("Unable to refresh Instagram token.")
            }

            is HttpOutcome.Failure -> mapApiError(res.code, res.body)
        }
    }

    internal fun mapApiError(httpCode: Int, responseBody: String): InstagramApiResult<Nothing> {
        val errorObj = runCatching { JSONObject(responseBody).optJSONObject("error") }.getOrNull()
        val apiCode = errorObj?.optInt("code", 0) ?: 0
        val apiMessage = errorObj?.optString("message", "").orEmpty()

        return when {
            httpCode == 429 || apiCode in setOf(4, 17, 32, 613) -> InstagramApiResult.RateLimited(
                "Instagram API rate limit reached. Sync will retry automatically later."
            )

            apiCode == 190 || httpCode == 401 -> InstagramApiResult.TokenExpired(
                "Instagram authorization expired or revoked. Tap Reconnect Instagram to continue syncing."
            )

            apiCode in setOf(10, 200) || httpCode == 403 -> InstagramApiResult.PermissionMissing(
                "Missing required Meta permission ($REQUIRED_SCOPE). Ensure your Instagram Business/Creator account has granted access."
            )

            else -> InstagramApiResult.Error(
                apiMessage.ifBlank { "Instagram API request failed (HTTP $httpCode). Verify network and Meta app configuration." },
                httpCode
            )
        }
    }

    internal fun parseIsoTimestamp(raw: String): Long {
        if (raw.isBlank()) return 0L
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ"
        )
        val normalized = if (raw.endsWith("Z")) raw.dropLast(1) + "+0000" else raw.replace(Regex("([+-]\\d\\d):(\\d\\d)$"), "$1$2")
        for (pattern in formats) {
            runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
                fmt.parse(normalized)?.time
            }.getOrNull()?.let { return it }
        }
        return 0L
    }

    private sealed interface HttpOutcome {
        data class Ok(val body: String) : HttpOutcome
        data class Failure(val code: Int, val body: String) : HttpOutcome
    }

    private fun executeRequest(
        urlString: String,
        method: String,
        bearerToken: String? = null,
        jsonBody: String? = null
    ): HttpOutcome {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            if (url.protocol.lowercase() != "https") {
                return HttpOutcome.Failure(0, "Only HTTPS endpoints are permitted for Instagram API calls.")
            }
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 12_000
                readTimeout = 15_000
                setRequestProperty("Accept", "application/json")
                if (!bearerToken.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                }
                if (jsonBody != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    OutputStreamWriter(outputStream, Charsets.UTF_8).use { writer ->
                        writer.write(jsonBody)
                    }
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use(BufferedReader::readText) }.orEmpty()
            if (code in 200..299) HttpOutcome.Ok(body) else HttpOutcome.Failure(code, body)
        } catch (e: Exception) {
            HttpOutcome.Failure(0, e.message ?: "Network error contacting Instagram API.")
        } finally {
            conn?.disconnect()
        }
    }
}
