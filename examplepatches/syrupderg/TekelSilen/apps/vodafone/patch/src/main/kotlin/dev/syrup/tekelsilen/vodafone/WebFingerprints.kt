package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*

/** The web client of the screens that show a website, such as Vodafone Happy. */
internal val webClient =
    klass("webClient") {
        extends("android.webkit.WebViewClient")
        hasInstanceField("com.vodafone.selfservis.core.ui.components.webview.WebClientListener")
    }

internal val pageStarted = webClient.method("onPageStarted")
