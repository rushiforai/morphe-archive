/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.shared;

import android.net.Uri;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;

import java.io.ByteArrayInputStream;
import java.util.Locale;

/**
 * Answers the requests of an app's WebViews to ad and tracker hosts with an empty response.
 * The patches add a shouldInterceptRequest hook to every WebViewClient of the app, and turn on
 * the lists they need by making {@link #blockAds()} or {@link #blockTracking()} return true.
 */
@SuppressWarnings("unused")
public final class WebBlocker {
    private static final String TAG = "MorpheWebBlocker";

    /** Ad servers, ad exchanges and content recommendation networks. */
    private static final String[] AD_DOMAINS = {
            "doubleclick.net",
            "googlesyndication.com",
            "googleadservices.com",
            "googletagservices.com",
            "adservice.google.com",
            "imasdk.googleapis.com",
            "outbrain.com",
            "outbrainimg.com",
            "teads.tv",
            "teads.com",
            "taboola.com",
            "taboolasyndication.com",
            "amazon-adsystem.com",
            "criteo.com",
            "criteo.net",
            "adnxs.com",
            "smartadserver.com",
            "rubiconproject.com",
            "pubmatic.com",
            "casalemedia.com",
            "openx.net",
            "seedtag.com",
            "sddan.com",
            "quantserve.com",
            "moatads.com",
            "adsafeprotected.com",
            "doubleverify.com",
            "ayads.co",
            "seenthis.se",
    };

    /** Analytics, audience measurement, session replay and attribution services. */
    private static final String[] TRACKING_DOMAINS = {
            "google-analytics.com",
            "googletagmanager.com",
            "app-measurement.com",
            "amplitude.com",
            "appsflyer.com",
            "appsflyersdk.com",
            "xiti.com",
            "ati-host.net",
            "piano.io",
            "tinypass.com",
            "cxense.com",
            "chartbeat.com",
            "chartbeat.net",
            "scorecardresearch.com",
            "mediametrie-estat.com",
            "estat.com",
            "connect.facebook.net",
            "clarity.ms",
            "hotjar.com",
            "contentsquare.net",
            "sentry.io",
            "bat.bing.com",
            "forecast.lemonde.fr",
    };

    private WebBlocker() {
    }

    /** Replaced by the patches that remove ads to return true. */
    private static boolean blockAds() {
        return false;
    }

    /** Replaced by the patches that disable tracking to return true. */
    private static boolean blockTracking() {
        return false;
    }

    /** Called first by the shouldInterceptRequest of every WebViewClient of the app. */
    public static WebResourceResponse interceptWebRequest(WebResourceRequest request) {
        try {
            Uri url = request.getUrl();
            String host = url.getHost();
            if (host != null && isBlocked(host.toLowerCase(Locale.ROOT))) {
                Log.d(TAG, "Blocked " + url.getScheme() + "://" + host);
                return new WebResourceResponse("text/plain", "utf-8", 204, "No Content", null,
                        new ByteArrayInputStream(new byte[0]));
            }
        } catch (Throwable e) {
            Log.w(TAG, "Cannot check web request", e);
        }
        return null;
    }

    static boolean isBlocked(String host) {
        return (blockAds() && matches(host, AD_DOMAINS))
                || (blockTracking() && matches(host, TRACKING_DOMAINS));
    }

    private static boolean matches(String host, String[] domains) {
        for (String domain : domains) {
            if (host.equals(domain) || host.endsWith("." + domain)) return true;
        }
        return false;
    }
}
