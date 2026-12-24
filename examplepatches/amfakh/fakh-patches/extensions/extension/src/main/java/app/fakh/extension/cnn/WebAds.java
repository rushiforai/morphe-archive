/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.cnn;

import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * The ad filter for article bodies and cnnindonesia.com pages, which keep a gray box with a caption ("Iklan - Scroll
 * untuk melanjutkan", "ADVERTISEMENT") between the paragraphs for each in-article ad.
 */
@SuppressWarnings("unused")
public final class WebAds {
    private WebAds() {
    }

    /** Called instead of the screen's setWebViewClient: wraps the app's client with the ad filter. */
    public static void setClient(WebView webView, WebViewClient client) {
        app.fakh.extension.shared.WebAds.setClient(webView, client, ",.staticdetail_container,.detail_ads", "");
    }
}
