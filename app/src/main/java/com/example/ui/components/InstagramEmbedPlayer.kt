package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.InstagramMagenta
import com.example.util.InstagramHelper
import com.example.util.InstagramUrlParser

/**
 * Official Instagram 9:16 Embed Player backed by Android WebView.
 *
 * Security & Policy Safeguards:
 * - Strictly allows only HTTPS Instagram/Meta CDN hosts inside the WebView.
 * - Blocks file://, content://, and javascript: navigation.
 * - Loads Instagram's official `/reel/{shortcode}/embed/captioned/` endpoint.
 * - Provides clean retry + "Watch on Instagram" fallback when offline or embed-restricted.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InstagramOfficialEmbedPlayer(
    shortcode: String,
    reelPermalink: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 9f / 15.2f
) {
    val context = LocalContext.current
    val embedUrl = remember(shortcode) { InstagramUrlParser.buildOfficialEmbedUrl(shortcode) }
    var isLoading by remember(shortcode) { mutableStateOf(true) }
    var hasError by remember(shortcode) { mutableStateOf(embedUrl == null) }
    var reloadKey by remember(shortcode) { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(16.dp))
            .background(EmeraldGreenDark)
            .testTag("ig_embed_$shortcode")
    ) {
        if (embedUrl != null && !hasError) {
            key(shortcode, reloadKey) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setBackgroundColor(android.graphics.Color.parseColor("#0B2622"))
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = true
                                allowFileAccess = false
                                allowContentAccess = false
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                setSupportMultipleWindows(false)
                            }
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    isLoading = false
                                    hasError = true
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val target = request?.url?.toString() ?: return true
                                if (InstagramUrlParser.isAllowedWebViewHost(target) &&
                                    target.contains("/embed")
                                ) {
                                    return false
                                }
                                // Send non-embed clicks (e.g., profile/follow) safely to Instagram app/browser
                                if (target.startsWith("https://")) {
                                    InstagramHelper.openUrl(ctx, target, "Instagram")
                                }
                                return true
                            }
                        }
                        loadUrl(embedUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            }
        }

        if (isLoading && !hasError) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(color = ChampagneGold, modifier = Modifier.size(32.dp))
                Text(
                    text = "Loading official Instagram Reel…",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        if (hasError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Instagram embed couldn't load right now",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Check internet connectivity or ensure this Reel is from a public Business/Creator account with embedding enabled.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        InstagramHelper.openUrl(context, reelPermalink, "Instagram Reel")
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InstagramMagenta,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Watch on Instagram")
                }
                if (embedUrl != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            hasError = false
                            isLoading = true
                            reloadKey++
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text(" Retry Embed", color = Color.White)
                    }
                }
            }
        }
    }
}
