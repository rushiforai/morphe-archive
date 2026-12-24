package app.plexseek.extension;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps requests to telemetry hosts from leaving the device.
 *
 * The patch routes the app's network entry points through this class:
 *   - React Native's NetworkingModule and nitrofetch (everything JavaScript sends): {@link #filterUrl},
 *   - every URL.openConnection() call in the app (Sentry, Kochava, Mixpanel, ...): {@link #openConnection},
 *   - every InetAddress lookup in the app, which is what OkHttp resolves hosts with: {@link #getAllByName}.
 *
 * Uses only java.* so it builds without the Android SDK. The opt*() methods are placeholders:
 * the patch replaces their bodies with the option values.
 */
@SuppressWarnings("unused")
public final class TelemetryBlocker {
    private TelemetryBlocker() {
    }

    /**
     * Where a blocked URL is sent instead. The app forbids cleartext traffic, so the request
     * fails before a socket is opened; if it ever were allowed, nothing listens on this port.
     */
    private static final String BLOCKED_URL = "http://127.0.0.1:1/blocked-by-patch";

    // Plex's own event and impression collector.
    private static final String[] PLEX_ANALYTICS = {"analytics.plex.tv", "metrics.plex.tv"};
    // Crash, performance and replay reports.
    private static final String[] SENTRY = {"sentry.io", "sentry-cdn.com"};
    // Statsig exposure and event logging. Feature gate values come from other hosts.
    //
    // When a request fails, the Statsig client asks cloudflare-dns.com (DNS over HTTPS) for the
    // TXT records of featureassets.org and retries on the hosts listed there, so a blocked host
    // alone is bypassed. The lookup is blocked too, along with the fallback hosts known today
    // ("e=" entries: beyondwickedmapping.org, events.statsigapi.net). Nothing else in the app
    // uses cloudflare-dns.com.
    private static final String[] STATSIG_EVENTS = {
            "prodregistryv2.org", "statsigapi.net", "beyondwickedmapping.org", "cloudflare-dns.com",
    };
    // Statsig gate and experiment values, with the fallback hosts ("i=" and "d=" entries).
    private static final String[] STATSIG_CONFIG = {
            "featureassets.org", "assetsconfigcdn.org", "statsigcdn.com", "statsig.com",
    };
    // Plex does not call Statsig directly: the client is configured with this proxy as its API
    // (STATSIG_API = https://features.plex.tv/v1/), and the hosts above are only its fallbacks.
    // Both kinds of request go to it, told apart by path: /v1/initialize and /v1/rgstr.
    private static final String STATSIG_PROXY = "features.plex.tv";
    private static final String[] STATSIG_EVENT_PATHS = {"/rgstr", "/log_event", "/sdk_exception"};

    // Install attribution, including the tracker's alternative hosts.
    private static final String[] KOCHAVA = {
            "kochava.com", "smart.link",
            "vaicore.xyz", "vaicore.store", "vaicore.site", "kvaedit.site",
            "dewrain.world", "dewrain.site", "dewrain.life", "akisinn.site", "akisinn.info",
    };
    // Analytics of the Vizbee cast SDK. Its configuration hosts are left alone.
    private static final String[] VIZBEE = {"metrics.claspws.tv", "events.claspws.tv", "mixpanel.com"};
    private static final String[] GIPHY = {"pingback.giphy.com"};
    private static final String[] AD_MEASUREMENT = {"adsmeasurement.com"};
    // Firebase Installations sends the package name and the SHA-1 of the APK signing certificate
    // (X-Android-Cert) to Google, the others carry push registration and SDK logging.
    private static final String[] FIREBASE = {
            "firebaseinstallations.googleapis.com", "fcmregistrations.googleapis.com",
            "firebaselogging.googleapis.com", "firebaselogging-pa.googleapis.com",
            "firebase-settings.crashlytics.com", "app-measurement.com",
    };
    // Ad delivery itself. Blocking it can break ad supported content.
    private static final String[] ADS = {
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "imasdk.googleapis.com", "admob-gmats.uc.r.appspot.com",
    };

    private static final Set<String> logged = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    // ---- Options, replaced by the patch. ----

    private static boolean optBlockPlexAnalytics() {
        return true;
    }

    private static boolean optBlockSentry() {
        return true;
    }

    private static boolean optBlockStatsigEvents() {
        return true;
    }

    private static boolean optBlockStatsigConfig() {
        return true;
    }

    private static boolean optBlockKochava() {
        return true;
    }

    private static boolean optBlockVizbee() {
        return true;
    }

    private static boolean optBlockGiphy() {
        return true;
    }

    private static boolean optBlockAdMeasurement() {
        return true;
    }

    private static boolean optBlockAds() {
        return true;
    }

    private static boolean optBlockFirebase() {
        return true;
    }

    // ---- Hooks. ----

    /**
     * Whether the push token registration, which goes to Google Play services on the device and
     * not over HTTP, has to be refused.
     */
    public static boolean blockPushRegistration() {
        boolean block = optBlockFirebase();
        if (block) log("push registration (Google Play services)");
        return block;
    }

    /** Whether requests to this host are blocked by the enabled options. */
    public static boolean isBlockedHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String name = host.toLowerCase(Locale.ROOT);
        return optBlockPlexAnalytics() && matches(name, PLEX_ANALYTICS)
                || optBlockSentry() && matches(name, SENTRY)
                || optBlockStatsigEvents() && matches(name, STATSIG_EVENTS)
                || optBlockStatsigConfig() && matches(name, STATSIG_CONFIG)
                // Without the path only the flag request can be assumed.
                || optBlockStatsigConfig() && name.equals(STATSIG_PROXY)
                || optBlockKochava() && matches(name, KOCHAVA)
                || optBlockVizbee() && matches(name, VIZBEE)
                || optBlockGiphy() && matches(name, GIPHY)
                || optBlockAdMeasurement() && matches(name, AD_MEASUREMENT)
                || optBlockAds() && matches(name, ADS)
                || optBlockFirebase() && matches(name, FIREBASE);
    }

    /**
     * For URLs given to an HTTP stack as text.
     *
     * @return The URL, or one that cannot connect if its host is blocked.
     */
    public static String filterUrl(String url) {
        try {
            if (url == null) return null;
            String host = hostOf(url);
            if (host != null && host.equalsIgnoreCase(STATSIG_PROXY)) {
                boolean block = isStatsigEvent(url) ? optBlockStatsigEvents() : optBlockStatsigConfig();
                if (!block) return url;
                log(host + (isStatsigEvent(url) ? " (events)" : " (flags)"));
                return BLOCKED_URL;
            }
            if (!isBlockedHost(host)) return url;
            log(host);
            return BLOCKED_URL;
        } catch (Throwable t) {
            return url;
        }
    }

    /** Replaces URL.openConnection(). */
    public static URLConnection openConnection(URL url) throws IOException {
        check(url);
        return url.openConnection();
    }

    /** Replaces URL.openConnection(Proxy). */
    public static URLConnection openConnection(URL url, Proxy proxy) throws IOException {
        check(url);
        return url.openConnection(proxy);
    }

    /** Replaces InetAddress.getAllByName(). */
    public static InetAddress[] getAllByName(String host) throws UnknownHostException {
        checkLookup(host);
        return InetAddress.getAllByName(host);
    }

    /** Replaces InetAddress.getByName(). */
    public static InetAddress getByName(String host) throws UnknownHostException {
        checkLookup(host);
        return InetAddress.getByName(host);
    }

    // ---- Helpers. ----

    private static void check(URL url) throws IOException {
        String host = url == null ? null : url.getHost();
        if (isBlockedHost(host)) {
            log(host);
            throw new IOException("Blocked by patch: " + host);
        }
    }

    private static void checkLookup(String host) throws UnknownHostException {
        if (isBlockedHost(host)) {
            log(host);
            throw new UnknownHostException("Blocked by patch: " + host);
        }
    }

    private static boolean isStatsigEvent(String url) {
        int query = url.indexOf('?');
        String path = query < 0 ? url : url.substring(0, query);
        for (String eventPath : STATSIG_EVENT_PATHS) {
            if (path.endsWith(eventPath)) return true;
        }
        return false;
    }

    /** True if the host is one of the domains or a subdomain of one. */
    private static boolean matches(String host, String[] domains) {
        for (String domain : domains) {
            if (host.equals(domain) || host.endsWith("." + domain)) return true;
        }
        return false;
    }

    private static String hostOf(String url) {
        int scheme = url.indexOf("://");
        if (scheme < 0) return null;
        try {
            String host = URI.create(url).getHost();
            if (host != null) return host;
        } catch (Throwable ignored) {
            // Not a strict URI, for example an unescaped query. Cut the host out by hand.
        }
        int start = scheme + 3;
        int end = url.length();
        for (int i = start; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c == '/' || c == '?' || c == '#' || c == ':') {
                end = i;
                break;
            }
        }
        String authority = url.substring(start, end);
        int user = authority.lastIndexOf('@');
        return user >= 0 ? authority.substring(user + 1) : authority;
    }

    private static void log(String host) {
        // Once per host: ends up in logcat with the tag System.out.
        if (logged.add(host)) System.out.println("PlexSeek: blocked telemetry host " + host);
    }
}
