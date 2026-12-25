package net.elparadisogonzalo.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
import java.io.IOException

class MainActivity : Activity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val uri = request?.url ?: return null
                if (uri.host != ASSET_HOST) return null

                val assetPath = uri.path?.removePrefix("/assets/") ?: return null
                if (!assetPath.startsWith("www/") || assetPath.split("/").any { it == ".." }) {
                    return notFoundResponse()
                }

                val mimeType = when (assetPath.substringAfterLast('.', "").lowercase()) {
                    "html" -> "text/html"
                    "mp3" -> "audio/mpeg"
                    "css" -> "text/css"
                    "js" -> "application/javascript"
                    else -> "application/octet-stream"
                }
                return try {
                    WebResourceResponse(mimeType, null, assets.open(assetPath))
                } catch (_: IOException) {
                    notFoundResponse()
                }
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val uri = request?.url ?: return true
                if (uri.scheme == "https" || uri.scheme == "http") return false
                if (uri.scheme == "about" || uri.scheme == "blob" || uri.scheme == "data") return false

                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    true
                } catch (_: ActivityNotFoundException) {
                    true
                }
            }
        }

        webView.webChromeClient = WebChromeClient()
        setContentView(webView)
        webView.loadUrl("https://$ASSET_HOST/assets/www/index.html")
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }

    private fun notFoundResponse() = WebResourceResponse(
        "text/plain",
        "utf-8",
        404,
        "Not Found",
        emptyMap(),
        ByteArrayInputStream(ByteArray(0))
    )

    companion object {
        private const val ASSET_HOST = "appassets.androidplatform.net"
    }
}
