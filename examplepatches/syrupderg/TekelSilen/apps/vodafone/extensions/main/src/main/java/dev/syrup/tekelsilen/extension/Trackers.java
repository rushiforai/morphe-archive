package dev.syrup.tekelsilen.extension;

import android.app.Application;
import android.net.Uri;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;

import com.google.firebase.analytics.FirebaseAnalytics;

import app.reseam.runtime.Export;

import dev.syrup.tekelsilen.vodafone.settings.PrivacySettings;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Collections;

/**
 * Keeps the app and its web pages from reaching analytics, ad tracking and session recording services.
 *
 * <p>The app's connections, the pages its web views load, and the requests of the Vodafone Happy pages
 * all pass through here. Requests to the servers below are blocked. Firebase Analytics sends its data
 * through Google Play services instead, so it is switched off through its own setting.
 */
@SuppressWarnings("unused")
public final class Trackers {
    private static final String TAG = "TekelSilen";

    /** Each one also covers its subdomains. Netmera and Firebase Messaging are left out: notifications need them. */
    private static final String[] HOSTS = {
            // Tealium, which collects the app's events and loads the other tags.
            "tealiumiq.com", "tiqcdn.com",
            // Adobe Analytics and Adobe Target.
            "omtrdc.net", "demdex.net", "adobedc.net", "everesttech.net", "adobedtm.com",
            // Smartlook session recording.
            "smartlook.com", "smartlook.cloud",
            // Adjust install and ad attribution.
            "adjust.com", "adjust.io", "adjust.world",
            // Firebase Analytics, Crashlytics and Performance, and Google's tags.
            "app-measurement.com", "crashlytics.com", "crashlyticsreports-pa.googleapis.com",
            "firebaselogging-pa.googleapis.com", "firebaselogging.googleapis.com",
            "google-analytics.com", "googletagmanager.com", "doubleclick.net",
    };

    /** Connections to blocked servers go here instead. Nothing listens on it, so they fail when they connect. */
    private static final String NOWHERE = "0.0.0.0";
    private static final int NO_PORT = 9;

    private Trackers() {}

    private static boolean isOn() {
        return PrivacySettings.blockTrackers.getValue();
    }

    static boolean isBlocked(String host) {
        if (host == null || !isOn()) return false;
        String name = host.toLowerCase(java.util.Locale.ROOT);
        for (String blocked : HOSTS) {
            if (name.equals(blocked) || name.endsWith("." + blocked)) return true;
        }
        return false;
    }

    /** Called when the app starts. */
    @Export
    public static void start(Application application) {
        try {
            // The choice is kept by Firebase, so it follows the setting both ways.
            FirebaseAnalytics.getInstance(application).setAnalyticsCollectionEnabled(!isOn());
        } catch (Throwable e) {
            Log.e(TAG, "Could not change Firebase Analytics", e);
        }
    }

    /**
     * Instead of {@link URL#openConnection()}. A blocked connection is still made, to nowhere, so that the
     * app sees the usual network error when it connects, where it expects one.
     */
    @Export
    public static URLConnection openConnection(URL url) throws IOException {
        if (!isBlocked(url.getHost())) return url.openConnection();
        Log.i(TAG, "Blocked a tracker: " + url.getHost());
        return nowhere(url).openConnection();
    }

    /** Instead of {@link URL#openStream()}. */
    @Export
    public static InputStream openStream(URL url) throws IOException {
        if (!isBlocked(url.getHost())) return url.openStream();
        Log.i(TAG, "Blocked a tracker: " + url.getHost());
        return nowhere(url).openStream();
    }

    private static URL nowhere(URL url) throws IOException {
        return new URL(url.getProtocol(), NOWHERE, NO_PORT, "/");
    }

    /** Instead of {@link WebView#loadUrl(String)}. Tealium loads its tags in a web view of its own. */
    @Export
    public static void loadUrl(WebView view, String url) {
        if (url != null && isBlocked(Uri.parse(url).getHost())) {
            Log.i(TAG, "Blocked a tracker page: " + Uri.parse(url).getHost());
            return;
        }
        view.loadUrl(url);
    }

    /** Requests of the app's web pages, such as Vodafone Happy. Null lets them through. */
    @Export
    public static WebResourceResponse intercept(WebResourceRequest request) {
        if (request == null || !isBlocked(request.getUrl().getHost())) return null;
        return new WebResourceResponse("text/plain", "utf-8", 204, "No Content",
                Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
    }
}
