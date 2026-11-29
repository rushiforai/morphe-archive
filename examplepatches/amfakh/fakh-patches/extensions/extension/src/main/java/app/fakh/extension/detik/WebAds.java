/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.detik;

import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * The web filter for the detik.com pages the app shows. Covers Milidetik's #ads-template cards, 20detik's vertical
 * video ad slides, and 20detik's related product cards.
 */
@SuppressWarnings("unused")
public final class WebAds {
    private static final String AD_SELECTORS = ",.holding-ads,.itp__productAdsContainer";
    private static final String AD_SCRIPT =
            "(function(){"
            + "var t=document.getElementById('ads-template');if(t)t.innerHTML='';"
            + "if(typeof VideoVertical!=='undefined'){"
            + "VideoVertical.insertAds=function(){};"
            + "VideoVertical.moveProductAdsToIndex=function(){};"
            + "if(Array.isArray(VideoVertical.relatedVideos)){"
            + "var s=document.querySelectorAll('.vertical-video-snap__slide');"
            + "for(var i=VideoVertical.relatedVideos.length-1;i>=0;i--){"
            + "if(VideoVertical.relatedVideos[i]&&VideoVertical.relatedVideos[i].ads){"
            + "VideoVertical.relatedVideos.splice(i,1);"
            + "if(s[i])s[i].remove();"
            + "}}"
            + "if(VideoVertical.latestObserveIndex>=VideoVertical.relatedVideos.length)"
            + "VideoVertical.latestObserveIndex=VideoVertical.relatedVideos.length-1;"
            + "if(typeof VideoVertical.updateSlideData==='function')VideoVertical.updateSlideData();"
            + "}"
            + "}"
            + "})();";

    private static final String PRODUCT_SELECTORS = ",[data-itp-widget=\"product\"],.rekomendit-pill";
    private static final String PRODUCT_SCRIPT =
            "(function(){"
            + "if(typeof VideoVertical!=='undefined'){"
            + "VideoVertical.appendProduct=function(){return Promise.resolve();};"
            + "VideoVertical.appendRekomendit=function(){return Promise.resolve();};"
            + "VideoVertical.renderRekomendit=function(){};"
            + "}"
            + "})();";

    private WebAds() {
    }

    /** Patched to return true by HideAdsPatch. */
    private static boolean hideAds() {
        return false;
    }

    /** Patched to return true by HideRelatedProductsPatch. */
    private static boolean hideProducts() {
        return false;
    }

    /** Called instead of the screen's setWebViewClient: wraps the app's client with the active filters. */
    public static void setClient(WebView webView, WebViewClient client) {
        boolean ads = hideAds();
        boolean products = hideProducts();
        if (!ads && !products) {
            webView.setWebViewClient(client);
            return;
        }
        String selectors = (ads ? AD_SELECTORS : "") + (products ? PRODUCT_SELECTORS : "");
        String script = (ads ? AD_SCRIPT : "") + (products ? PRODUCT_SCRIPT : "");
        app.fakh.extension.shared.WebAds.setClient(webView, client, selectors, script, ads);
    }
}
