package semicoloncolonel.mobilestream.extension.bjs.ads;

import android.util.Log;

import java.net.URL;

/**
 * BJ's Wholesale Club: "Hide sponsored products".
 *
 * The app's JavaScript asks two ad servers for its sponsored placements: Criteo's retail
 * media API for the sponsored products in search, category, and product pages, and Microsoft
 * PromoteIQ (tagdelivery.com) for the sponsored banners. Each of those requests is swapped for
 * a closed local port, so the JavaScript gets the network error it already handles and shows
 * the page without them. No other request is changed.
 *
 * Everything is decided on-device; nothing is sent anywhere by this class.
 */
@SuppressWarnings("unused")
public final class SponsoredRequestBlocker {
    private static final String TAG = "MSP-ADS";

    /** A closed local port: a request sent here fails the way an offline one does. */
    private static final String BLOCKED_URL = "http://127.0.0.1:9/";

    private static boolean logged;

    private SponsoredRequestBlocker() {
    }

    static boolean isSponsoredRequest(String host, String path) {
        if (host == null) {
            return false;
        }
        String h = host.toLowerCase(java.util.Locale.US);
        if (h.equals("tagdelivery.com") || h.endsWith(".tagdelivery.com")) {
            return true;
        }
        return h.endsWith("criteo.com") && path != null && path.startsWith("/delivery/retailmedia");
    }

    private static boolean blocked(URL url) {
        if (!isSponsoredRequest(url.getHost(), url.getPath())) {
            return false;
        }
        if (!logged) {
            logged = true;
            Log.i(TAG, "BJ's: blocked a sponsored placement request to " + url.getHost());
        }
        return true;
    }

    public static String filterJsRequestUrl(String url) {
        try {
            if (url != null && blocked(new URL(url))) {
                return BLOCKED_URL;
            }
        } catch (Throwable ignored) {
            // Not an http(s) URL: React Native handles those itself.
        }
        return url;
    }

    public static URL filterJsRequestUrl(URL url) {
        try {
            if (url != null && blocked(url)) {
                return new URL(BLOCKED_URL);
            }
        } catch (Throwable ignored) {
            // Leave the request as it is.
        }
        return url;
    }
}
