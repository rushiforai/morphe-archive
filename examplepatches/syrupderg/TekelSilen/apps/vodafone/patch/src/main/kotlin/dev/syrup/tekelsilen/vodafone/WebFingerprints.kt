package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*

private const val WEB_LISTENERS = "com.vodafone.selfservis.core.ui.components.webview"

/** The web client of the screens that show a website, such as Vodafone Happy. */
internal val webClient =
    klass("webClient") {
        extends("android.webkit.WebViewClient")
        hasInstanceField("$WEB_LISTENERS.WebClientListener")
        hasInstanceField("$WEB_LISTENERS.UrlLoadingListener")
    }
