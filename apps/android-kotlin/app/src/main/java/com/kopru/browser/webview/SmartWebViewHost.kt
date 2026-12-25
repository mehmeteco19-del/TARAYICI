package com.kopru.browser.webview

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient

/**
 * Ortak shared/scripts/*.js betiklerini assets'ten okuyup WebView'a enjekte eden ince host.
 * Guvenlik: dosya/content erisimi kapali, rawModeDomains icinde enjeksiyon yapilmaz.
 */
object SmartWebViewHost {

    @SuppressLint("SetJavaScriptEnabled")
    fun configure(
        context: Context,
        webView: WebView,
        rawModeDomains: Set<String>
    ) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mediaPlaybackRequiresUserGesture = true
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val targetUrl = url ?: return
                val isRaw = rawModeDomains.any { targetUrl.contains(it, ignoreCase = true) }
                if (isRaw) return

                val scripts = listOf(
                    "shared/scripts/dom-cleaner.js",
                    "shared/scripts/translator-viewport.js",
                    "shared/scripts/reader-mode.js",
                    "shared/scripts/selection-mini-bar.js"
                )
                scripts.forEach { assetPath ->
                    runCatching {
                        context.assets.open(assetPath).bufferedReader().use { it.readText() }
                    }.getOrNull()?.let { js ->
                        view?.evaluateJavascript(js, null)
                    }
                }
            }
        }
    }
}
