package app.x70ny0.extension.folha;

import android.net.Uri;
import android.webkit.WebResourceResponse;
import java.io.ByteArrayInputStream;
import java.util.Locale;

/**
 * Answers ad and tracker requests made inside Folha WebViews with an empty response. Third-party ad
 * and analytics hosts are matched by parsed host. A few first-party tracker scripts are served from
 * a Folha content host, so those are matched by host plus path prefix, which leaves the rest of that
 * host, and the paywall and login hosts, untouched. Folha and UOL content requests pass through.
 */
@SuppressWarnings("unused")
public final class RequestBlocker {
    // Ad network and analytics hosts. A request is dropped when its host equals one of these or is a
    // subdomain of one. None is a Folha or UOL content host, so the app's own traffic is left alone.
    private static final String[] BLOCKED_HOSTS = {
        // Google ad and measurement
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "googletagservices.com", "googletagmanager.com", "google-analytics.com",
        "app-measurement.com",
        // Meta pixel and Facebook SDK endpoints
        "connect.facebook.net", "facebook.net", "facebook.com",
        // Exchanges and ad servers
        "amazon-adsystem.com", "criteo.com", "criteo.net", "taboola.com", "outbrain.com",
        "adnxs.com", "pubmatic.com", "rubiconproject.com", "smartadserver.com", "sascdn.com",
        "adform.net", "casalemedia.com", "openx.net", "3lift.com", "indexww.com", "adsrvr.org",
        "moatads.com", "adsafeprotected.com",
        // Measurement and audience trackers
        "scorecardresearch.com", "comscore.com", "chartbeat.com", "chartbeat.net",
        "quantserve.com", "quantcount.com", "imrworldwide.com", "cxense.com", "hotjar.com",
        "krxd.net", "demdex.net", "omtrdc.net", "2o7.net", "adobedtm.com",
        "appsflyer.com", "adjust.com",
        // UOL tag manager used by the Folha website
        "tm.jsuol.com.br",
    };

    // First-party tracker scripts served from a Folha content host. That host also serves article
    // assets and the paywall config, so it is not blocked by host. Only these path prefixes are
    // dropped, as { host, path-prefix } pairs. The host is matched exactly and the path by prefix.
    private static final String[][] BLOCKED_PATHS = {
        { "static.folha.uol.com.br", "/library/propensity/" },
        { "static.folha.uol.com.br", "/plugins/stats/" },
    };

    private RequestBlocker() {}

    private static boolean isBlocked(String url) {
        if (url == null) return false;
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (host == null) return false;
            host = host.toLowerCase(Locale.ROOT);
            for (String blocked : BLOCKED_HOSTS) {
                if (host.equals(blocked) || host.endsWith("." + blocked)) return true;
            }
            String path = uri.getPath();
            if (path != null) {
                for (String[] pair : BLOCKED_PATHS) {
                    if (host.equals(pair[0]) && path.startsWith(pair[1])) return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** An empty response when the WebView URL is on a blocked host or path, otherwise null. */
    public static WebResourceResponse responseFor(String url) {
        if (!isBlocked(url)) return null;
        return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
    }
}
