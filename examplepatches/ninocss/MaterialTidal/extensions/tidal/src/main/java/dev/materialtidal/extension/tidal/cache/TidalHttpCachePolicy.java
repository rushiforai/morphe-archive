package dev.materialtidal.extension.tidal.cache;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java HTTP endpoint classification, TTL policy, key canonicalization, and
 * mutation-scope extraction for TIDAL API requests.
 */
public final class TidalHttpCachePolicy {

    public enum Category {
        NONE(0L, 0L, false),
        PLAYLIST(45_000L, 15L * 60_000L, true),
        ALBUM_ARTIST(10L * 60_000L, 60L * 60_000L, true),
        EXPLORE_MIX(3L * 60_000L, 30L * 60_000L, true),
        HOME(60_000L, 15L * 60_000L, true),
        COLLECTION(30_000L, 10L * 60_000L, true),
        SEARCH(90_000L, 0L, false);

        public final long baseFreshMs;
        public final long baseSwrMs;
        public final boolean allowDisk;

        Category(long baseFreshMs, long baseSwrMs, boolean allowDisk) {
            this.baseFreshMs = baseFreshMs;
            this.baseSwrMs = baseSwrMs;
            this.allowDisk = allowDisk;
        }
    }

    public static final class Rule {
        public final Category category;
        public final long freshMs;
        public final long swrMs;
        public final boolean allowDisk;

        public Rule(Category category, long freshMs, long swrMs, boolean allowDisk) {
            this.category = category;
            this.freshMs = freshMs;
            this.swrMs = swrMs;
            this.allowDisk = allowDisk;
        }
    }

    public static final class MutationScope {
        public final boolean invalidateCollection;
        public final boolean invalidateHome;
        public final String entityToken; // e.g. playlist UUID, album/artist ID, or null

        public MutationScope(boolean invalidateCollection, boolean invalidateHome, String entityToken) {
            this.invalidateCollection = invalidateCollection;
            this.invalidateHome = invalidateHome;
            this.entityToken = entityToken;
        }
    }

    private static final String[] DENY_TOKENS = new String[]{
            "/playbackinfo",
            "/playbackinfopostpaywall",
            "/drm",
            "/oauth",
            "/token",
            "/login",
            "/logout",
            "/sessions",
            "/subscriptions",
            "/cloudqueue",
            "/tidalconnect",
            "/broadcast",
            "/live",
            "/events",
            "/telemetry",
            "/datadog",
            "/metrics",
            "/logs",
            "/devices",
            "/offline",
            "/purchases",
            "/checkout",
            "/stream",
            "resources.tidal.com",
            "images.tidal.com",
            "audio.",
            "video.",
            "sentry.io",
            "braze.com",
            "appsflyer"
    };

    private static final Pattern PLAYLIST_UUID_PATTERN = Pattern.compile(
            "/playlists/([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}|[A-Za-z0-9_-]{8,})"
    );
    private static final Pattern ALBUM_ID_PATTERN = Pattern.compile("/albums/([0-9]+)");
    private static final Pattern ARTIST_ID_PATTERN = Pattern.compile("/artists/([0-9]+)");
    private static final Pattern MIX_ID_PATTERN = Pattern.compile("/mixes/([A-Za-z0-9_-]+)");

    private TidalHttpCachePolicy() {
    }

    public static Rule classify(String method, String url, double ttlMultiplier) {
        if (method == null || !"GET".equalsIgnoreCase(method) || url == null || url.isEmpty()) {
            return new Rule(Category.NONE, 0L, 0L, false);
        }
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return new Rule(Category.NONE, 0L, 0L, false);
        }
        // Only cache TIDAL API hosts; never touch third-party SDKs, CDNs, or local proxies.
        if (!isTidalApiUrl(lower)) {
            return new Rule(Category.NONE, 0L, 0L, false);
        }
        for (String deny : DENY_TOKENS) {
            if (lower.contains(deny)) {
                return new Rule(Category.NONE, 0L, 0L, false);
            }
        }

        String path = extractPath(lower);
        Category cat = matchCategory(path, lower);
        if (cat == Category.NONE) {
            return new Rule(Category.NONE, 0L, 0L, false);
        }

        double mult = Math.max(0.25, Math.min(3.0, ttlMultiplier));
        long fresh = Math.round(cat.baseFreshMs * mult);
        long swr = Math.round(cat.baseSwrMs * mult);
        return new Rule(cat, fresh, swr, cat.allowDisk);
    }

    private static boolean isTidalApiUrl(String lowerUrl) {
        int schemeEnd = lowerUrl.indexOf("://");
        if (schemeEnd < 0) {
            return false;
        }
        int hostStart = schemeEnd + 3;
        int hostEnd = lowerUrl.indexOf('/', hostStart);
        String host = hostEnd >= 0 ? lowerUrl.substring(hostStart, hostEnd) : lowerUrl.substring(hostStart);
        int portIdx = host.indexOf(':');
        if (portIdx >= 0) {
            host = host.substring(0, portIdx);
        }
        if ("localhost".equals(host) || "127.0.0.1".equals(host)) {
            return false;
        }
        return host.endsWith("tidal.com") && !host.startsWith("resources.") && !host.startsWith("images.");
    }

    private static Category matchCategory(String path, String lowerFullUrl) {
        if (path.contains("/mixes")
                || path.contains("/pages/mix")
                || path.contains("/history")
                || path.contains("/listening")
                || path.contains("/most-listened")
                || path.contains("/most_listened")
                || path.contains("/recent")) {
            return Category.NONE;
        }
        if (path.contains("/pages/home") || path.contains("/v2/home") || path.equals("/home")) {
            return Category.HOME;
        }
        if (path.contains("/my-collection")
                || path.contains("/usercollections")
                || (path.contains("/users/") && (path.contains("/playlists")
                || path.contains("/favorites")
                || path.contains("/albums")
                || path.contains("/artists")
                || path.contains("/mixes")
                || path.contains("/tracks")))) {
            return Category.COLLECTION;
        }
        if (path.contains("/playlists/") || path.endsWith("/playlists")) {
            return Category.PLAYLIST;
        }
        if (path.contains("/pages/album")
                || path.contains("/pages/artist")
                || path.contains("/pages/contributor")
                || path.contains("/albums/")
                || path.contains("/artists/")) {
            return Category.ALBUM_ARTIST;
        }
        if (path.contains("/pages/explore")
                || path.contains("/pages/mix")
                || path.contains("/pages/genre")
                || path.contains("/pages/show_more")
                || path.contains("/pages/mood")
                || path.contains("/pages/new")
                || path.contains("/pages/rising")
                || path.contains("/pages/top")
                || path.contains("/pages/")
                || path.contains("/mixes/")) {
            return Category.EXPLORE_MIX;
        }
        if (path.contains("/search")) {
            return Category.SEARCH;
        }
        if (lowerFullUrl.contains("/dynamicpages")) {
            return Category.EXPLORE_MIX;
        }
        return Category.NONE;
    }

    /**
     * Produces a canonical cache key for an API GET URL by sorting query parameters
     * and removing volatile tracking params.
     */
    public static String canonicalKey(String method, String url) {
        if (url == null) {
            return "";
        }
        int qIdx = url.indexOf('?');
        String base = qIdx >= 0 ? url.substring(0, qIdx) : url;
        String m = method != null ? method.toUpperCase(Locale.ROOT) : "GET";
        if (qIdx < 0 || qIdx == url.length() - 1) {
            return m + " " + base;
        }
        String query = url.substring(qIdx + 1);
        int fragIdx = query.indexOf('#');
        if (fragIdx >= 0) {
            query = query.substring(0, fragIdx);
        }
        String[] parts = query.split("&");
        List<String> kept = new ArrayList<>(parts.length);
        for (String p : parts) {
            if (p.isEmpty()) {
                continue;
            }
            int eq = p.indexOf('=');
            String name = (eq >= 0 ? p.substring(0, eq) : p).toLowerCase(Locale.ROOT);
            if ("_".equals(name) || "ts".equals(name) || "timestamp".equals(name)
                    || "requestid".equals(name) || "traceid".equals(name)) {
                continue;
            }
            kept.add(p);
        }
        if (kept.isEmpty()) {
            return m + " " + base;
        }
        Collections.sort(kept);
        StringBuilder sb = new StringBuilder(m).append(' ').append(base).append('?');
        for (int i = 0; i < kept.size(); i++) {
            if (i > 0) sb.append('&');
            sb.append(kept.get(i));
        }
        return sb.toString();
    }

    public static MutationScope analyzeMutation(String method, String url) {
        if (method == null || url == null) {
            return new MutationScope(false, false, null);
        }
        String m = method.toUpperCase(Locale.ROOT);
        if ("GET".equals(m) || "HEAD".equals(m) || "OPTIONS".equals(m)) {
            return new MutationScope(false, false, null);
        }
        String lower = url.toLowerCase(Locale.ROOT);
        if (!isTidalApiUrl(lower)) {
            return new MutationScope(false, false, null);
        }
        for (String deny : DENY_TOKENS) {
            if (lower.contains(deny)) {
                return new MutationScope(false, false, null);
            }
        }

        Matcher pm = PLAYLIST_UUID_PATTERN.matcher(url);
        if (pm.find()) {
            return new MutationScope(true, true, pm.group(1).toLowerCase(Locale.ROOT));
        }
        Matcher am = ALBUM_ID_PATTERN.matcher(lower);
        if (am.find()) {
            return new MutationScope(true, true, am.group(1));
        }
        Matcher arm = ARTIST_ID_PATTERN.matcher(lower);
        if (arm.find()) {
            return new MutationScope(true, true, arm.group(1));
        }
        Matcher mm = MIX_ID_PATTERN.matcher(lower);
        if (mm.find()) {
            return new MutationScope(true, true, mm.group(1));
        }

        boolean collectionLike = lower.contains("/playlist")
                || lower.contains("/favorite")
                || lower.contains("/my-collection")
                || lower.contains("/usercollections")
                || lower.contains("/folder")
                || lower.contains("/mix")
                || lower.contains("/follow");
        return new MutationScope(collectionLike, collectionLike, null);
    }

    private static String extractPath(String lowerUrl) {
        int schemeEnd = lowerUrl.indexOf("://");
        int start = schemeEnd >= 0 ? lowerUrl.indexOf('/', schemeEnd + 3) : 0;
        if (start < 0) {
            return "/";
        }
        int q = lowerUrl.indexOf('?', start);
        return q >= 0 ? lowerUrl.substring(start, q) : lowerUrl.substring(start);
    }
}
