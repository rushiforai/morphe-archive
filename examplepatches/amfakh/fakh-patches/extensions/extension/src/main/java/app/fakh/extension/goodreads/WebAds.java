/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.goodreads;

import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * The ad filter for the goodreads.com pages the app opens in a WebView (such as Giveaways), which keep their banners and
 * in-list ads in slots of the class Ad.
 */
@SuppressWarnings("unused")
public final class WebAds {
    private WebAds() {
    }

    /** Called instead of the screen's setWebViewClient: wraps the app's client with the ad filter. */
    public static void setClient(WebView webView, WebViewClient client) {
        app.fakh.extension.shared.WebAds.setClient(webView, client, ",.Ad", "");
    }
}
