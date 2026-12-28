package app.tubestream.extension.stremio;

import android.content.Context;
import android.util.LruCache;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * Zero-dependency Stremio addon protocol client using Android's built-in org.json.
 * Features in-memory LRU + disk TTL caching (catalogs: 15 min, meta/manifests: 1 hr; streams never cached),
 * tight connect/read timeouts so one slow addon never stalls the UI, proxyHeaders forwarding,
 * and strict direct HTTP/HTTPS filtering (torrents/infoHash skipped).
 * Manifest URLs and private headers/tokens are never logged.
 */
public final class StremioClient {
    private static final int CONNECT_TIMEOUT_MS = 3500;
    private static final int READ_TIMEOUT_MS = 6000;
    private static final int STREAM_CONNECT_TIMEOUT_MS = 5000;
    private static final int STREAM_READ_TIMEOUT_MS = 60000; // scrapers are slow on a cold episode
    private static final long TTL_MANIFEST_MS = 60L * 60L * 1000L;
    private static final long TTL_CATALOG_MS = 15L * 60L * 1000L;
    private static final long TTL_META_MS = 60L * 60L * 1000L;
    private static final String CACHE_DIR = "tubestream_json_cache";
    private static final int MAX_REDIRECTS = 5;
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private static final class MemEntry {
        final JSONObject data;
        final long storedAtMs;
        MemEntry(JSONObject data, long storedAtMs) {
            this.data = data;
            this.storedAtMs = storedAtMs;
        }
    }

    private static final LruCache<String, MemEntry> MEM_CACHE = new LruCache<>(48);
    private static final LruCache<String, String> COLLECTIONS_RAW_CACHE = new LruCache<>(24);
    private static final LruCache<String, Long> COLLECTIONS_MISS_CACHE = new LruCache<>(64);
    private static final long COLLECTIONS_MISS_TTL_MS = 30L * 60L * 1000L;
    private static final int PROBE_CONNECT_TIMEOUT_MS = 2500;
    private static final int PROBE_READ_TIMEOUT_MS = 3500;
    private File cacheDir;
    private volatile boolean cacheDirReady = false;
    private volatile long expireBeforeMs = 0L;

    /** Makes the next requests go to the network; saved copies remain the offline fallback. */
    public void expireCached() {
        expireBeforeMs = System.currentTimeMillis();
        STREAM_CACHE.evictAll();
        COLLECTIONS_RAW_CACHE.evictAll();
        COLLECTIONS_MISS_CACHE.evictAll();
    }

    public StremioClient() {}

    public StremioClient(Context context) {
        if (context != null) {
            this.cacheDir = new File(context.getApplicationContext().getCacheDir(), CACHE_DIR);
            if (this.cacheDir.exists() || this.cacheDir.mkdirs()) this.cacheDirReady = true;
        }
    }

    public static void clearCache(Context context) {
        MEM_CACHE.evictAll();
        STREAM_CACHE.evictAll();
        COLLECTIONS_RAW_CACHE.evictAll();
        COLLECTIONS_MISS_CACHE.evictAll();
        try {
            File dir = new File(context.getCacheDir(), CACHE_DIR);
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) f.delete();
            }
        } catch (Throwable ignored) {}
    }

    /** Returns {fileCount, totalBytes} for the disk JSON cache. */
    public static long[] getCacheStats(Context context) {
        long count = 0L;
        long bytes = 0L;
        try {
            File dir = new File(context.getCacheDir(), CACHE_DIR);
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.isFile()) {
                        count++;
                        bytes += f.length();
                    }
                }
            }
        } catch (Throwable ignored) {}
        return new long[]{count, bytes};
    }

    public static final class Result<T> {
        public final T data;
        public final String error;
        public final boolean fromStaleCache;

        private Result(T data, String error, boolean fromStaleCache) {
            this.data = data;
            this.error = error;
            this.fromStaleCache = fromStaleCache;
        }

        public static <T> Result<T> ok(T data) { return new Result<>(data, null, false); }
        public static <T> Result<T> stale(T data) { return new Result<>(data, null, true); }
        public static <T> Result<T> fail(String msg) { return new Result<>(null, msg, false); }
    }

    public static final class StreamCandidate {
        public final String addonName;
        public final String title;
        public final String url;
        public final String quality;
        public final String tags;
        public final long sizeBytes;
        public final String proxyHeadersJson;
        public final String languages;

        public StreamCandidate(String addonName, String title, String url, String quality, String tags, long sizeBytes, String proxyHeadersJson) {
            this(addonName, title, url, quality, tags, sizeBytes, proxyHeadersJson, "");
        }

        public StreamCandidate(String addonName, String title, String url, String quality, String tags, long sizeBytes, String proxyHeadersJson, String languages) {
            this.addonName = addonName;
            this.title = title;
            this.url = url;
            this.quality = quality;
            this.tags = tags != null ? tags : "";
            this.sizeBytes = sizeBytes;
            this.proxyHeadersJson = proxyHeadersJson != null ? proxyHeadersJson : "";
            this.languages = languages != null ? languages : "";
        }

        public String formattedSize() {
            if (sizeBytes <= 0) return "";
            double gb = sizeBytes / (1024.0 * 1024.0 * 1024.0);
            if (gb >= 1.0) return String.format(java.util.Locale.US, "%.2f GB", gb);
            return Math.round(sizeBytes / (1024.0 * 1024.0)) + " MB";
        }
    }

    public static final class StreamBatch {
        public final List<StreamCandidate> httpStreams = new ArrayList<>();
        /** Web pages the addon links to; they open in a browser, not in the player. */
        public final List<StreamCandidate> externalStreams = new ArrayList<>();
        public int skippedNonHttp = 0;
        public int skippedTorrents = 0;
        public int skippedExternal = 0;
    }

    public static String formatSkippedSummary(int skippedTorrents, int skippedExternal) {
        if (skippedTorrents <= 0 && skippedExternal <= 0) return "";
        if (skippedTorrents > 0 && skippedExternal > 0) {
            return skippedTorrents + " P2P · " + skippedExternal + " external skipped";
        }
        if (skippedTorrents > 0) {
            return skippedTorrents + " P2P skipped";
        }
        return skippedExternal + " external skipped";
    }

    public static final class SubtitleCandidate {
        public final String addonName;
        public final String lang;
        public final String url;

        public SubtitleCandidate(String addonName, String lang, String url) {
            this.addonName = addonName;
            this.lang = lang;
            this.url = url;
        }
    }

    public Result<JSONObject> fetchManifest(String manifestUrl) {
        String normalized = AddonStore.normalizeManifestUrl(manifestUrl);
        if (normalized.isEmpty()) return Result.fail("Invalid HTTP/HTTPS or stremio:// manifest link.");
        return getJsonCached(normalized, TTL_MANIFEST_MS);
    }

    /** Saved manifest of any age, or null. Never touches the network. */
    public JSONObject peekManifest(String manifestUrl) {
        String normalized = AddonStore.normalizeManifestUrl(manifestUrl);
        return normalized.isEmpty() ? null : peek(normalized);
    }

    /** Saved first page of a catalog of any age, or null. Never touches the network. */
    public JSONObject peekCatalog(String baseUrl, String type, String catalogId) {
        try {
            return peek(buildResourceUrl(baseUrl,
                String.format("/catalog/%s/%s.json", encodeSegment(type), encodeSegment(catalogId))));
        } catch (Throwable t) {
            return null;
        }
    }

    private JSONObject peek(String url) {
        MemEntry mem = MEM_CACHE.get(url);
        if (mem != null) return mem.data;
        File f = cacheFile(url);
        if (f != null && f.exists()) {
            JSONObject disk = readCacheFile(f);
            if (disk != null) MEM_CACHE.put(url, new MemEntry(disk, f.lastModified()));
            return disk;
        }
        return null;
    }

    public Result<JSONObject> testManifestConnection(String manifestUrl) {
        String normalized = AddonStore.normalizeManifestUrl(manifestUrl);
        if (normalized.isEmpty()) return Result.fail("Invalid manifest URL.");
        return getJson(normalized);
    }

    public Result<JSONObject> fetchCatalog(String baseUrl, String type, String catalogId, String genre, String search) {
        try {
            StringBuilder extra = new StringBuilder();
            if (genre != null && !genre.isEmpty() && !"All".equalsIgnoreCase(genre)) {
                extra.append("genre=").append(encodeSegment(genre));
            }
            if (search != null && !search.isEmpty()) {
                if (extra.length() > 0) extra.append("&");
                extra.append("search=").append(encodeSegment(search));
            }
            String encodedType = encodeSegment(type);
            String encodedCatalogId = encodeSegment(catalogId);
            String path = extra.length() > 0
                ? String.format("/catalog/%s/%s/%s.json", encodedType, encodedCatalogId, extra)
                : String.format("/catalog/%s/%s.json", encodedType, encodedCatalogId);
            String url = buildResourceUrl(baseUrl, path);
            // Don't cache active search queries for long
            long ttl = (search != null && !search.isEmpty()) ? 0L : TTL_CATALOG_MS;
            return ttl > 0L ? getJsonCached(url, ttl) : getJson(url);
        } catch (Throwable t) {
            return Result.fail("Catalog request failed.");
        }
    }

    /** A later page of a catalog, using the Stremio "skip" extra. */
    public Result<JSONObject> fetchCatalogPage(String baseUrl, String type, String catalogId, int skip) {
        try {
            String path = String.format(java.util.Locale.US, "/catalog/%s/%s/skip=%d.json",
                encodeSegment(type), encodeSegment(catalogId), skip);
            return getJsonCached(buildResourceUrl(baseUrl, path), TTL_CATALOG_MS);
        } catch (Throwable t) {
            return Result.fail("Catalog request failed.");
        }
    }

    public Result<JSONObject> fetchMeta(String baseUrl, String type, String id) {
        try {
            String encodedType = encodeSegment(type);
            String encodedId = encodeSegment(id);
            // Long series have large episode lists, so allow more time than for catalogs
            return getJsonCached(buildResourceUrl(baseUrl, String.format("/meta/%s/%s.json", encodedType, encodedId)),
                TTL_META_MS, STREAM_CONNECT_TIMEOUT_MS, 15000);
        } catch (Throwable t) {
            return Result.fail("Details request failed.");
        }
    }

    /** Optional Nuvio/addon collections endpoint (/collections.json). */
    public Result<JSONObject> fetchCollections(String baseUrl) {
        try {
            return getJsonCached(buildResourceUrl(baseUrl, "/collections.json"), TTL_MANIFEST_MS);
        } catch (Throwable t) {
            return Result.fail("Collections request failed.");
        }
    }

    /**
     * Fetches Nuvio / Xperience collections JSON (object OR top-level array) from an addon.
     * Probes explicitUrl (if provided), /collections.json, and /nuvio/collections.json with a
     * 30-minute negative cache so addons without collections are only probed once.
     */
    public Result<String> fetchCollectionsRaw(String baseUrl, String explicitUrl) {
        String key = (baseUrl != null ? baseUrl : "") + "|" + (explicitUrl != null ? explicitUrl : "");
        String cachedHit = COLLECTIONS_RAW_CACHE.get(key);
        if (cachedHit != null) return Result.ok(cachedHit);
        Long missAt = COLLECTIONS_MISS_CACHE.get(key);
        if (missAt != null && (System.currentTimeMillis() - missAt) < COLLECTIONS_MISS_TTL_MS) {
            return Result.fail("No collections endpoint.");
        }

        List<String> candidates = new ArrayList<>();
        if (explicitUrl != null && !explicitUrl.trim().isEmpty()) {
            String eu = explicitUrl.trim();
            if (eu.startsWith("https://") || eu.startsWith("http://")) {
                candidates.add(eu);
            } else {
                candidates.add(buildResourceUrl(baseUrl, eu));
            }
        }
        if (baseUrl != null && !baseUrl.trim().isEmpty()) {
            for (String suffix : new String[]{"/collections.json", "/nuvio/collections.json", "/collection.json"}) {
                String u = buildResourceUrl(baseUrl, suffix);
                if (!candidates.contains(u)) candidates.add(u);
            }
        }

        String deadBaseHost = null;
        for (String url : candidates) {
            if (url == null || url.isEmpty()) continue;
            String candHost = safeHostOf(url);
            if (deadBaseHost != null && deadBaseHost.equalsIgnoreCase(candHost)) continue;
            Result<String> res = fetchRawJsonUrl(url, PROBE_CONNECT_TIMEOUT_MS, PROBE_READ_TIMEOUT_MS);
            if (res != null && res.data != null) {
                String body = res.data.trim();
                if (body.startsWith("{") || body.startsWith("[")) {
                    if (looksLikeCollectionsPayload(body)) {
                        COLLECTIONS_RAW_CACHE.put(key, body);
                        COLLECTIONS_MISS_CACHE.remove(key);
                        return Result.ok(body);
                    }
                }
            } else if (res != null && res.error != null && isUnreachableError(res.error)) {
                // Avoid waiting through multiple sequential timeouts on the same dead host
                deadBaseHost = candHost;
            }
        }
        COLLECTIONS_MISS_CACHE.put(key, System.currentTimeMillis());
        return Result.fail("No collections found.");
    }

    private static String safeHostOf(String url) {
        try {
            return new URL(url).getHost();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean isUnreachableError(String err) {
        return err.contains("timed out")
            || err.contains("Blocked ")
            || err.contains("Could not fetch collections URL");
    }

    private static boolean looksLikeCollectionsPayload(String body) {
        return body.contains("folders")
            || body.contains("collections")
            || body.contains("nuvioCollections")
            || body.contains("homeCollections")
            || body.contains("collectionGroups")
            || body.contains("catalogSources")
            || body.contains("catalog_sources")
            || body.contains("coverImage")
            || body.contains("cover_image")
            || body.contains("tileShape")
            || body.contains("hideTitle")
            || body.contains("pinToTop");
    }

    /** Fetches an arbitrary HTTP/HTTPS JSON URL (object or array wrapped into {collections:[...]}). */
    public Result<String> fetchRawJsonUrl(String url) {
        return fetchRawJsonUrl(url, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
    }

    private Result<String> fetchRawJsonUrl(String url, int connectTimeoutMs, int readTimeoutMs) {
        if (url == null) return Result.fail("Invalid URL.");
        String trimmed = url.trim();
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
            return Result.fail("URL must start with https:// or http://");
        }
        String current = trimmed;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            HttpURLConnection conn = null;
            boolean reusable = false;
            try {
                URL parsed = new URL(current);
                // Throws when offline or the name is unknown, which is reported as unreachable below
                java.net.InetAddress.getByName(parsed.getHost());
                if (!isSafeRedirectTarget(parsed)) {
                    return Result.fail("Blocked private or reserved network address.");
                }
                conn = (HttpURLConnection) parsed.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(connectTimeoutMs);
                conn.setReadTimeout(readTimeoutMs);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty("User-Agent", "TubeStream-Stremio/1.0");
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    if (loc == null || loc.isEmpty()) return Result.fail("Invalid redirect.");
                    URL redirected = new URL(parsed, loc);
                    if ("https".equalsIgnoreCase(parsed.getProtocol())
                        && "http".equalsIgnoreCase(redirected.getProtocol())) {
                        return Result.fail("Blocked HTTPS-to-HTTP redirect.");
                    }
                    if (!isSafeRedirectTarget(redirected)) {
                        return Result.fail("Blocked redirect to a private or reserved network address.");
                    }
                    current = redirected.toString();
                    continue;
                }
                if (code < 200 || code >= 300) return Result.fail("HTTP " + code);
                StringBuilder body = new StringBuilder(16384);
                try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8), 16384
                )) {
                    char[] buf = new char[8192];
                    int n;
                    int total = 0;
                    int maxChars = 4 * 1024 * 1024;
                    while ((n = reader.read(buf)) != -1) {
                        total += n;
                        if (total > maxChars) return Result.fail("Response exceeded 4 MB limit.");
                        body.append(buf, 0, n);
                    }
                }
                reusable = true;
                return Result.ok(body.toString());
            } catch (SocketTimeoutException e) {
                return Result.fail("Request timed out.");
            } catch (Throwable t) {
                return Result.fail("Could not fetch collections URL.");
            } finally {
                if (conn != null && !reusable) conn.disconnect();
            }
        }
        return Result.fail("Too many redirects.");
    }

    // Debrid links expire, so a source list is only reused for a few minutes
    private static final long TTL_STREAMS_MS = 5L * 60L * 1000L;
    private static final long TTL_SHORT_LIST_MS = 30L * 1000L;
    private static final LruCache<String, StreamEntry> STREAM_CACHE = new LruCache<>(24);

    private static final class StreamEntry {
        final StreamBatch batch;
        final long storedAtMs = System.currentTimeMillis();
        StreamEntry(StreamBatch batch) { this.batch = batch; }
    }

    /** For Retry, Reload and pull-to-refresh, which must ask the addons again. */
    public static void clearStreamCache() {
        STREAM_CACHE.evictAll();
    }

    public Result<StreamBatch> fetchHttpStreams(String baseUrl, String addonName, String type, String videoId) {
        try {
            String encodedType = encodeSegment(type);
            // A colon is legal in a path, and some addons do not decode "%3A" in episode ids
            String encodedId = encodeSegment(videoId).replace("%3A", ":");
            String url_ = buildResourceUrl(baseUrl, String.format("/stream/%s/%s.json", encodedType, encodedId));
            StreamEntry saved = STREAM_CACHE.get(url_);
            // A short list is often a scraper's first, partial answer, so it is not kept for long
            if (saved != null && System.currentTimeMillis() - saved.storedAtMs
                    < (saved.batch.httpStreams.size() < 5 ? TTL_SHORT_LIST_MS : TTL_STREAMS_MS)) {
                return Result.ok(saved.batch);
            }
            Result<JSONObject> res = getJson(
                url_,
                STREAM_CONNECT_TIMEOUT_MS,
                STREAM_READ_TIMEOUT_MS
            );
            // Some hosts refuse clients they do not recognise
            if (res.error != null && res.error.contains("HTTP 403")) {
                res = getJson(url_, STREAM_CONNECT_TIMEOUT_MS, STREAM_READ_TIMEOUT_MS,
                    YouTubeStyledPlayerActivity.BROWSER_AGENT);
            }
            if (res.error != null || res.data == null) return Result.fail(res.error);

            StreamBatch batch = new StreamBatch();
            JSONArray streams = res.data.optJSONArray("streams");
            if (streams == null) return Result.ok(batch);

            for (int i = 0; i < streams.length(); i++) {
                JSONObject obj = streams.optJSONObject(i);
                if (obj == null) continue;
                String url = obj.optString("url", "").trim();
                if (!isWebLink(url)) {
                    String page = obj.optString("externalUrl", "").trim();
                    String ytId = obj.optString("ytId", "").trim();
                    if (!isWebLink(page) && ytId.matches("[A-Za-z0-9_-]{6,20}")) {
                        page = "https://www.youtube.com/watch?v=" + ytId;
                    }
                    if (isWebLink(page)) {
                        String name = (obj.optString("name", "") + " " + obj.optString("title",
                            obj.optString("description", ""))).replace("\n", " · ").trim();
                        batch.externalStreams.add(new StreamCandidate(addonName,
                            name.isEmpty() ? "Web link" : name, page, detectQuality(name), "", 0L, ""));
                        continue;
                    }
                    // Debrid addons may send infoHash with a playable link, so only link-less ones are torrents
                    if (!obj.optString("infoHash", "").trim().isEmpty() || url.startsWith("magnet:")) {
                        batch.skippedTorrents++;
                    } else {
                        batch.skippedExternal++;
                    }
                    batch.skippedNonHttp++;
                    continue;
                }
                String title = obj.has("title")
                    ? obj.optString("title", "Direct HTTP Stream")
                    : obj.optString("description", obj.optString("name", "Direct HTTP Stream"));
                JSONObject hints = obj.optJSONObject("behaviorHints");
                String headersJson = "";
                if (hints != null) {
                    JSONObject ph = hints.optJSONObject("proxyHeaders");
                    if (ph != null && ph.optJSONObject("request") != null) {
                        headersJson = ph.optJSONObject("request").toString();
                    }
                }
                String combinedMeta = title + " " + obj.optString("name", "") + " " + obj.optString("description", "") + " " + (hints != null ? hints.optString("filename", "") : "");
                long size = hints != null ? hints.optLong("videoSize", 0L) : 0L;
                if (size < MIN_VIDEO_BYTES) size = parseSizeBytesFromText(combinedMeta);
                batch.httpStreams.add(new StreamCandidate(
                    addonName,
                    title.replace("\n", " · "),
                    url,
                    detectQuality(combinedMeta),
                    detectMediaTags(combinedMeta),
                    size,
                    headersJson,
                    detectLanguages(combinedMeta)
                ));
            }
            if (!batch.httpStreams.isEmpty() || !batch.externalStreams.isEmpty()) STREAM_CACHE.put(url_, new StreamEntry(batch));
            return Result.ok(batch);
        } catch (Throwable t) {
            return Result.fail("Stream lookup failed.");
        }
    }

    /**
     * Asks a second time when an addon fails or answers with nothing: scraper addons often do
     * on the first, cold request and answer properly moments later.
     */
    public Result<StreamBatch> fetchHttpStreamsWithRetry(String baseUrl, String addonName, String type, String videoId) {
        long startedMs = System.currentTimeMillis();
        Result<StreamBatch> first = fetchHttpStreams(baseUrl, addonName, type, videoId);
        boolean answered = first.data != null
            && (!first.data.httpStreams.isEmpty() || !first.data.externalStreams.isEmpty()
                    || first.data.skippedNonHttp > 0);
        // Only retry empty 200 responses (cold scrapers) or transient network/5xx failures
        // A slow first answer leaves no room for a second one inside the caller's time limit
        if (answered || isNonRetryableStreamError(first.error)
                || System.currentTimeMillis() - startedMs > 10_000L) return first;
        try {
            Thread.sleep(1500L);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return first;
        }
        Result<StreamBatch> second = fetchHttpStreams(baseUrl, addonName, type, videoId);
        return second.data != null ? second : first;
    }

    private static boolean isNonRetryableStreamError(String err) {
        if (err == null || err.isEmpty()) return false;
        String lower = err.toLowerCase(java.util.Locale.US);
        return lower.contains("timed out")
            || lower.contains("blocked ")
            || lower.contains("invalid ")
            || lower.contains("too many redirects")
            || lower.contains("exceeded ")
            || lower.contains("http 4");
    }

    private static boolean isWebLink(String url) {
        return url.regionMatches(true, 0, "https://", 0, 8) || url.regionMatches(true, 0, "http://", 0, 7);
    }

    private static final java.util.regex.Pattern EPISODE_ID = java.util.regex.Pattern.compile(":(\\d+):(\\d+)$");
    private static final java.util.regex.Pattern EPISODE_LABEL = java.util.regex.Pattern.compile("^S(\\d+)E(\\d+)");

    /**
     * The same title or episode under its IMDb id, for addons that don't accept the catalog's id.
     * The season and episode come from the id, or else from a label such as "S1E2 · Title".
     */
    public static String imdbVideoId(String imdbId, String type, String videoId, String episodeLabel) {
        if (imdbId == null || !imdbId.startsWith("tt") || videoId == null || videoId.startsWith("tt")) return null;
        if (!"series".equals(type)) return imdbId;
        java.util.regex.Matcher m = EPISODE_ID.matcher(videoId);
        if (!m.find()) {
            if (episodeLabel == null) return null;
            m = EPISODE_LABEL.matcher(episodeLabel);
            if (!m.find()) return null;
        }
        return imdbId + ":" + m.group(1) + ":" + m.group(2);
    }

    public Result<List<SubtitleCandidate>> fetchSubtitles(String baseUrl, String addonName, String type, String videoId) {
        try {
            String encodedType = encodeSegment(type);
            String encodedId = encodeSegment(videoId);
            Result<JSONObject> res = getJson(buildResourceUrl(baseUrl, String.format("/subtitles/%s/%s.json", encodedType, encodedId)));
            if (res.error != null || res.data == null) return Result.fail(res.error);

            List<SubtitleCandidate> out = new ArrayList<>();
            JSONArray arr = res.data.optJSONArray("subtitles");
            if (arr == null) return Result.ok(out);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String url = obj.optString("url", "").trim();
                if (!url.startsWith("https://") && !url.startsWith("http://")) continue;
                String lang = obj.optString("lang", "UNKNOWN").toUpperCase();
                out.add(new SubtitleCandidate(addonName, lang, url));
            }
            return Result.ok(out);
        } catch (Throwable t) {
            return Result.fail("Subtitle lookup failed.");
        }
    }

    public static boolean supportsResource(JSONObject manifest, String resourceName) {
        return supportsResource(manifest, resourceName, null, null);
    }

    public static boolean supportsResource(JSONObject manifest, String resourceName, String type, String id) {
        if (manifest == null) return false;
        JSONArray resources = manifest.optJSONArray("resources");
        if (resources == null) return false;
        JSONArray manifestTypes = manifest.optJSONArray("types");
        for (int i = 0; i < resources.length(); i++) {
            Object item = resources.opt(i);
            if (item instanceof String) {
                if (!resourceName.equals(item)) continue;
                if (type != null && !type.isEmpty() && manifestTypes != null && manifestTypes.length() > 0) {
                    if (!jsonArrayContains(manifestTypes, type)) continue;
                }
                return true;
            }
            if (item instanceof JSONObject) {
                JSONObject obj = (JSONObject) item;
                if (!resourceName.equals(obj.optString("name", ""))) continue;
                JSONArray resTypes = obj.optJSONArray("types");
                JSONArray effectiveTypes = (resTypes != null && resTypes.length() > 0) ? resTypes : manifestTypes;
                if (type != null && !type.isEmpty() && effectiveTypes != null && effectiveTypes.length() > 0) {
                    if (!jsonArrayContains(effectiveTypes, type)) continue;
                }
                JSONArray idPrefixes = obj.optJSONArray("idPrefixes");
                if (id != null && !id.isEmpty() && idPrefixes != null && idPrefixes.length() > 0) {
                    boolean matched = false;
                    for (int p = 0; p < idPrefixes.length(); p++) {
                        String prefix = idPrefixes.optString(p, "");
                        if (!prefix.isEmpty() && id.startsWith(prefix)) { matched = true; break; }
                    }
                    if (!matched) continue;
                }
                return true;
            }
        }
        return false;
    }

    private static boolean jsonArrayContains(JSONArray arr, String target) {
        for (int i = 0; i < arr.length(); i++) {
            if (target.equals(arr.optString(i, ""))) return true;
        }
        return false;
    }

    private Result<JSONObject> getJsonCached(String url, long ttlMs) {
        return getJsonCached(url, ttlMs, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
    }

    private Result<JSONObject> getJsonCached(String url, long ttlMs, int connectTimeoutMs, int readTimeoutMs) {
        long now = System.currentTimeMillis();
        MemEntry mem = MEM_CACHE.get(url);
        if (mem != null && mem.storedAtMs >= expireBeforeMs && (now - mem.storedAtMs) < ttlMs) {
            return Result.ok(mem.data);
        }
        File f = cacheFile(url);
        if (f != null && f.exists()) {
            long mod = f.lastModified();
            if (mod >= expireBeforeMs && (now - mod) < ttlMs) {
                JSONObject cached = readCacheFile(f);
                if (cached != null) {
                    MEM_CACHE.put(url, new MemEntry(cached, mod));
                    return Result.ok(cached);
                }
            }
        }
        Result<JSONObject> fresh = getJson(url, connectTimeoutMs, readTimeoutMs);
        if (fresh.data != null) {
            MEM_CACHE.put(url, new MemEntry(fresh.data, System.currentTimeMillis()));
            if (f != null) writeCacheFile(f, fresh.data.toString());
        } else if (mem != null) {
            return Result.stale(mem.data);
        } else if (f != null && f.exists()) {
            // Serve stale cache gracefully if addon is temporarily offline
            JSONObject stale = readCacheFile(f);
            if (stale != null) {
                MEM_CACHE.put(url, new MemEntry(stale, f.lastModified()));
                return Result.stale(stale);
            }
        }
        return fresh;
    }

    private File cacheFile(String url) {
        if (cacheDir == null) return null;
        try {
            if (!cacheDirReady) {
                if (cacheDir.exists() || cacheDir.mkdirs()) cacheDirReady = true;
            }
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(url.getBytes(StandardCharsets.UTF_8));
            char[] hex = new char[32];
            for (int i = 0; i < 16; i++) {
                int v = digest[i] & 0xFF;
                hex[i * 2] = HEX[v >>> 4];
                hex[i * 2 + 1] = HEX[v & 0x0F];
            }
            return new File(cacheDir, new String(hex) + ".json");
        } catch (Throwable t) {
            return null;
        }
    }

    private JSONObject readCacheFile(File f) {
        try (BufferedReader r = new BufferedReader(
            new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8), 16384
        )) {
            int est = (int) Math.min(Math.max(f.length(), 1024L), 256 * 1024L);
            StringBuilder sb = new StringBuilder(est);
            char[] buf = new char[8192];
            int n;
            while ((n = r.read(buf)) != -1) sb.append(buf, 0, n);
            return new JSONObject(sb.toString());
        } catch (Throwable t) {
            return null;
        }
    }

    private void writeCacheFile(File f, String body) {
        // Write beside the target and rename, so a parallel reader never sees half a file
        File tmp = new File(f.getPath() + "." + Thread.currentThread().getId() + ".tmp");
        try {
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(body.getBytes(StandardCharsets.UTF_8));
            }
            if (!tmp.renameTo(f)) tmp.delete();
        } catch (Throwable ignored) {
            tmp.delete();
        }
    }

    private static boolean isSafeRedirectTarget(URL target) {
        String protocol = target.getProtocol();
        if (!"http".equalsIgnoreCase(protocol) && !"https".equalsIgnoreCase(protocol)) return false;
        if (target.getUserInfo() != null) return false;
        String host = target.getHost().replace("[", "").replace("]", "").toLowerCase(java.util.Locale.US);
        if (host.equals("localhost") || host.endsWith(".localhost")
            || host.endsWith(".local") || host.endsWith(".internal")) return false;
        try {
            java.net.InetAddress[] addresses = java.net.InetAddress.getAllByName(host);
            if (addresses.length == 0) return false;
            for (java.net.InetAddress address : addresses) {
                if (isRestrictedAddress(address)) return false;
            }
            return true;
        } catch (java.net.UnknownHostException uhe) {
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isRestrictedIpv4(int a, int b, int c) {
        return a == 0 || a == 10 || a == 127
            || (a == 100 && b >= 64 && b <= 127)
            || (a == 169 && b == 254) || (a == 172 && b >= 16 && b <= 31)
            || (a == 192 && (b == 0 || b == 168))
            || (a == 198 && (b == 18 || b == 19 || (b == 51 && c == 100)))
            || (a == 203 && b == 0 && c == 113) || a >= 224;
    }

    private static boolean isRestrictedAddress(java.net.InetAddress address) {
        if (address.isAnyLocalAddress() || address.isLoopbackAddress()
            || address.isLinkLocalAddress() || address.isSiteLocalAddress()
            || address.isMulticastAddress()) return true;
        byte[] bytes = address.getAddress();
        if (bytes.length == 4) {
            return isRestrictedIpv4(bytes[0] & 255, bytes[1] & 255, bytes[2] & 255);
        }
        if (bytes.length == 16) {
            // Allow RFC 6052 NAT64/DNS64 (64:ff9b::/96) on IPv6-only mobile networks if embedded IPv4 is public
            boolean isNat64 = (bytes[0] & 255) == 0x00 && (bytes[1] & 255) == 0x64
                && (bytes[2] & 255) == 0xff && (bytes[3] & 255) == 0x9b
                && bytes[4] == 0 && bytes[5] == 0 && bytes[6] == 0 && bytes[7] == 0
                && bytes[8] == 0 && bytes[9] == 0 && bytes[10] == 0 && bytes[11] == 0;
            if (isNat64) {
                return isRestrictedIpv4(bytes[12] & 255, bytes[13] & 255, bytes[14] & 255);
            }
            // Check embedded IPv4 inside IPv4-mapped IPv6 (::ffff:a.b.c.d)
            boolean isMappedV4 = bytes[0] == 0 && bytes[1] == 0 && bytes[2] == 0 && bytes[3] == 0
                && bytes[4] == 0 && bytes[5] == 0 && bytes[6] == 0 && bytes[7] == 0
                && bytes[8] == 0 && bytes[9] == 0 && (bytes[10] & 255) == 0xff && (bytes[11] & 255) == 0xff;
            if (isMappedV4) {
                return isRestrictedIpv4(bytes[12] & 255, bytes[13] & 255, bytes[14] & 255);
            }
            int first = ((bytes[0] & 255) << 8) | (bytes[1] & 255);
            return (first & 0xfe00) == 0xfc00 || (first & 0xffc0) == 0xfe80
                || (first & 0xff00) == 0xff00 || first < 0x2000 || first > 0x3fff
                || (bytes[0] == 0x20 && bytes[1] == 0x01 && bytes[2] == 0x0d
                    && bytes[3] == (byte) 0xb8);
        }
        return true;
    }

    private Result<JSONObject> getJson(String targetUrl) {
        return getJson(targetUrl, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
    }

    private Result<JSONObject> getJson(String targetUrl, int connectTimeoutMs, int readTimeoutMs) {
        return getJson(targetUrl, connectTimeoutMs, readTimeoutMs, "TubeStream-Stremio/1.0");
    }

    private Result<JSONObject> getJson(String targetUrl, int connectTimeoutMs, int readTimeoutMs, String userAgent) {
        String current = targetUrl;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            if (!current.startsWith("https://") && !current.startsWith("http://")) {
                return Result.fail("Blocked non-HTTP addon redirect.");
            }
            HttpURLConnection conn = null;
            boolean reusable = false;
            try {
                URL parsed = new URL(current);
                // Throws when offline or the name is unknown, which is reported as unreachable below
                java.net.InetAddress.getByName(parsed.getHost());
                if (!isSafeRedirectTarget(parsed)) {
                    return Result.fail("Blocked private or reserved network address.");
                }
                conn = (HttpURLConnection) parsed.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(connectTimeoutMs);
                conn.setReadTimeout(readTimeoutMs);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty("User-Agent", userAgent);

                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    if (loc == null || loc.isEmpty()) return Result.fail("Invalid redirect from addon.");
                    URL redirected = new URL(new URL(current), loc);
                    if ("https".equalsIgnoreCase(new URL(current).getProtocol())
                        && "http".equalsIgnoreCase(redirected.getProtocol())) {
                        return Result.fail("Blocked HTTPS-to-HTTP addon redirect.");
                    }
                    if (!isSafeRedirectTarget(redirected)) {
                        return Result.fail("Blocked redirect to a private or reserved network address.");
                    }
                    current = redirected.toString();
                    continue;
                }
                if (code < 200 || code >= 300) {
                    return Result.fail("Addon returned HTTP " + code);
                }
                StringBuilder body = new StringBuilder(16384);
                try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8), 16384
                )) {
                    char[] buf = new char[8192];
                    int n;
                    int totalChars = 0;
                    int maxChars = 5 * 1024 * 1024;
                    while ((n = reader.read(buf)) != -1) {
                        totalChars += n;
                        if (totalChars > maxChars) return Result.fail("Addon response exceeded 5 MB limit.");
                        body.append(buf, 0, n);
                    }
                }
                reusable = true; // fully read: keep the socket for the next request
                return Result.ok(new JSONObject(body.toString()));
            } catch (SocketTimeoutException e) {
                return Result.fail("Addon timed out (" + (readTimeoutMs / 1000) + "s).");
            } catch (Throwable t) {
                return Result.fail("Addon unreachable. Check connection or manifest link.");
            } finally {
                if (conn != null && !reusable) conn.disconnect();
            }
        }
        return Result.fail("Too many redirects from addon.");
    }

    private static String encodeSegment(String value) throws Exception {
        return URLEncoder.encode(value != null ? value : "", "UTF-8").replace("+", "%20");
    }

    public static String stripManifest(String url) {
        if (url == null) return "";
        int qIdx = url.indexOf('?');
        String pathPart = qIdx >= 0 ? url.substring(0, qIdx) : url;
        return pathPart.replaceFirst("/manifest\\.json$", "").replaceAll("/+$", "");
    }

    public static String buildResourceUrl(String manifestOrBaseUrl, String resourcePath) {
        if (manifestOrBaseUrl == null) return "";
        int qIdx = manifestOrBaseUrl.indexOf('?');
        String queryPart = qIdx >= 0 ? manifestOrBaseUrl.substring(qIdx) : "";
        String base = stripManifest(manifestOrBaseUrl);
        String cleanPath = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
        return base + cleanPath + queryPart;
    }

    // Site names such as "4KHDHub" must not count, so a stated resolution wins over a bare "4K"
    private static final java.util.regex.Pattern WORD_4K =
        java.util.regex.Pattern.compile("(?<![a-z0-9])(?:4k|uhd|2160)(?![a-z0-9])");

    private static String detectQuality(String label) {
        String lower = label.toLowerCase(java.util.Locale.US);
        if (lower.contains("2160p")) return "4K";
        if (lower.contains("1080p")) return "1080p";
        if (lower.contains("720p")) return "720p";
        if (lower.contains("576p")) return "576p";
        if (lower.contains("480p")) return "480p";
        if (lower.contains("360p")) return "360p";
        if (WORD_4K.matcher(lower).find()) return "4K";
        if (lower.contains("fhd")) return "1080p";
        return "Auto";
    }

    private static String detectMediaTags(String label) {
        if (label == null || label.isEmpty()) return "";
        String lower = label.toLowerCase();
        List<String> tags = new ArrayList<>();
        if (lower.contains("dolby vision") || lower.contains("dovi") || lower.matches(".*\\bdv\\b.*")) tags.add("DV");
        if (lower.contains("hdr10+") || lower.contains("hdr10") || lower.matches(".*\\bhdr\\b.*")) tags.add("HDR");
        if (lower.contains("atmos")) tags.add("Atmos");
        else if (lower.contains("eac3") || lower.contains("e-ac-3") || lower.contains("ddp") || lower.contains("dd+")) tags.add("EAC3");
        else if (lower.contains("dts")) tags.add("DTS");
        else if (lower.contains("ac3") || lower.contains("ac-3")) tags.add("AC3");
        if (lower.contains("hevc") || lower.contains("x265") || lower.contains("h265") || lower.contains("h.265")) tags.add("HEVC");
        else if (lower.contains("av1")) tags.add("AV1");
        if (lower.contains("10bit") || lower.contains("10-bit")) tags.add("10-bit");
        if (tags.size() > 4) tags = tags.subList(0, 4);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tags.size(); i++) {
            if (i > 0) sb.append(" · ");
            sb.append(tags.get(i));
        }
        return sb.toString();
    }

    private static final String[][] STREAM_LANG_PATTERNS = {
        {"en", "(?i)(?<![a-z])(?:english|eng)(?![a-z])|[\\[\\(\\{\\|/]\\s*en\\s*[\\]\\)\\}\\|/]"},
        {"bn", "(?i)(?<![a-z])(?:bengali|bangla)(?![a-z])|[\\[\\(\\{\\|/]\\s*(?:bn|ben|ban)\\s*[\\]\\)\\}\\|/]|(?-i)(?<![A-Za-z])(?:BEN|BAN)(?![A-Za-z])"},
        {"hi", "(?i)(?<![a-z])(?:hindi|hin)(?![a-z])|[\\[\\(\\{\\|/]\\s*hi\\s*[\\]\\)\\}\\|/]"},
        {"ta", "(?i)(?<![a-z])(?:tamil|tam)(?![a-z])|[\\[\\(\\{\\|/]\\s*ta\\s*[\\]\\)\\}\\|/]"},
        {"te", "(?i)(?<![a-z])(?:telugu|tel)(?![a-z])|[\\[\\(\\{\\|/]\\s*te\\s*[\\]\\)\\}\\|/]"},
        {"ml", "(?i)(?<![a-z])malayalam(?![a-z])|[\\[\\(\\{\\|/]\\s*(?:ml|mal)\\s*[\\]\\)\\}\\|/]|(?-i)(?<![A-Za-z])MAL(?![A-Za-z])"},
        {"kn", "(?i)(?<![a-z])(?:kannada|kan)(?![a-z])|[\\[\\(\\{\\|/]\\s*kn\\s*[\\]\\)\\}\\|/]"},
        {"pa", "(?i)(?<![a-z])punjabi(?![a-z])|[\\[\\(\\{\\|/]\\s*(?:pa|pun)\\s*[\\]\\)\\}\\|/]|(?-i)(?<![A-Za-z])PUN(?![A-Za-z])"},
        {"ur", "(?i)(?<![a-z])(?:urdu|urd)(?![a-z])|[\\[\\(\\{\\|/]\\s*ur\\s*[\\]\\)\\}\\|/]"},
        {"ar", "(?i)(?<![a-z])arabic(?![a-z])|[\\[\\(\\{\\|/]\\s*(?:ar|ara)\\s*[\\]\\)\\}\\|/]|(?-i)(?<![A-Za-z])ARA(?![A-Za-z])"},
        {"tr", "(?i)(?<![a-z])(?:turkish|tur)(?![a-z])|[\\[\\(\\{\\|/]\\s*tr\\s*[\\]\\)\\}\\|/]"},
        {"ja", "(?i)(?<![a-z])(?:japanese|jpn|jap)(?![a-z])|[\\[\\(\\{\\|/]\\s*ja\\s*[\\]\\)\\}\\|/]"},
        {"ko", "(?i)(?<![a-z])(?:korean|kor)(?![a-z])|[\\[\\(\\{\\|/]\\s*ko\\s*[\\]\\)\\}\\|/]"},
        {"es", "(?i)(?<![a-z])(?:spanish|espanol|español|latino|spa|esp)(?![a-z])|[\\[\\(\\{\\|/]\\s*es\\s*[\\]\\)\\}\\|/]"},
        {"fr", "(?i)(?<![a-z])(?:french|francais|français|fre|fra)(?![a-z])|[\\[\\(\\{\\|/]\\s*fr\\s*[\\]\\)\\}\\|/]"},
        {"de", "(?i)(?<![a-z])(?:german|deutsch|ger|deu)(?![a-z])|[\\[\\(\\{\\|/]\\s*de\\s*[\\]\\)\\}\\|/]"},
        {"it", "(?i)(?<![a-z])(?:italian|italiano|ita)(?![a-z])|[\\[\\(\\{\\|/]\\s*it\\s*[\\]\\)\\}\\|/]"},
        {"pt", "(?i)(?<![a-z])(?:portuguese|portugues|português|brazilian|pt[\\s._-]?br)(?![a-z])|[\\[\\(\\{\\|/]\\s*(?:pt|por)\\s*[\\]\\)\\}\\|/]|(?-i)(?<![A-Za-z])POR(?![A-Za-z])"},
        {"ru", "(?i)(?<![a-z])(?:russian|rus)(?![a-z])|[\\[\\(\\{\\|/]\\s*ru\\s*[\\]\\)\\}\\|/]"},
        {"zh", "(?i)(?<![a-z])(?:chinese|mandarin|cantonese|zho|cmn)(?![a-z])|[\\[\\(\\{\\|/]\\s*(?:zh|chi)\\s*[\\]\\)\\}\\|/]|(?-i)(?<![A-Za-z])CHI(?![A-Za-z])"},
        {"id", "(?i)(?<![a-z])(?:indonesian|bahasa\\s+indonesia)(?![a-z])|[\\[\\(\\{\\|/]\\s*(?:id|indo)\\s*[\\]\\)\\}\\|/]|(?-i)(?<![A-Za-z])INDO(?![A-Za-z])"},
        {"th", "(?i)(?<![a-z])(?:thai|tha)(?![a-z])|[\\[\\(\\{\\|/]\\s*th\\s*[\\]\\)\\}\\|/]"},
        {"vi", "(?i)(?<![a-z])(?:vietnamese|vie)(?![a-z])|[\\[\\(\\{\\|/]\\s*vi\\s*[\\]\\)\\}\\|/]"},
        {"fa", "(?i)(?<![a-z])(?:persian|farsi|fas)(?![a-z])|[\\[\\(\\{\\|/]\\s*fa\\s*[\\]\\)\\}\\|/]"},
        {"multi", "(?i)(?<![a-z])(?:dual[\\s._-]*audio|multi[\\s._-]*audio|multi[\\s._-]*lang|multi(?![\\s._-]*sub))(?![a-z])"},
    };
    private static final java.util.regex.Pattern[] COMPILED_LANG_PATTERNS;
    static {
        COMPILED_LANG_PATTERNS = new java.util.regex.Pattern[STREAM_LANG_PATTERNS.length];
        for (int i = 0; i < STREAM_LANG_PATTERNS.length; i++) {
            COMPILED_LANG_PATTERNS[i] = java.util.regex.Pattern.compile(STREAM_LANG_PATTERNS[i][1]);
        }
    }

    // "English subtitles" says nothing about the audio
    private static final java.util.regex.Pattern SUBTITLE_MENTION = java.util.regex.Pattern.compile(
        "(?i)(?<![a-z])(?:english|eng|hindi|bengali|bangla|arabic|french|spanish|multi)"
            + "[\\s._-]*(?:soft|hard)?[\\s._-]*sub(?:s|bed|titles?)?(?![a-z])");

    public static String detectLanguages(String label) {
        if (label == null || label.isEmpty()) return "";
        label = SUBTITLE_MENTION.matcher(label).replaceAll(" ");
        List<String> found = new ArrayList<>();
        for (int i = 0; i < STREAM_LANG_PATTERNS.length; i++) {
            if (COMPILED_LANG_PATTERNS[i].matcher(label).find()) {
                String code = STREAM_LANG_PATTERNS[i][0];
                if (!found.contains(code)) found.add(code);
            }
        }
        // Emoji flags commonly attached by stream addons
        if ((label.contains("\uD83C\uDDFA\uD83C\uDDF8") || label.contains("\uD83C\uDDEC\uD83C\uDDE7")) && !found.contains("en")) found.add("en");
        if (label.contains("\uD83C\uDDE7\uD83C\uDDE9") && !found.contains("bn")) found.add("bn");
        if (label.contains("\uD83C\uDDF5\uD83C\uDDF0") && !found.contains("ur")) found.add("ur");
        if (label.contains("\uD83C\uDDF8\uD83C\uDDE6") && !found.contains("ar")) found.add("ar");
        if (label.contains("\uD83C\uDDF9\uD83C\uDDF7") && !found.contains("tr")) found.add("tr");
        if (label.contains("\uD83C\uDDEF\uD83C\uDDF5") && !found.contains("ja")) found.add("ja");
        if (label.contains("\uD83C\uDDF0\uD83C\uDDF7") && !found.contains("ko")) found.add("ko");
        if ((label.contains("\uD83C\uDDEA\uD83C\uDDF8") || label.contains("\uD83C\uDDF2\uD83C\uDDFD")) && !found.contains("es")) found.add("es");
        if (label.contains("\uD83C\uDDEB\uD83C\uDDF7") && !found.contains("fr")) found.add("fr");
        if (label.contains("\uD83C\uDDE9\uD83C\uDDEA") && !found.contains("de")) found.add("de");
        if (label.contains("\uD83C\uDDEE\uD83C\uDDF9") && !found.contains("it")) found.add("it");
        if ((label.contains("\uD83C\uDDF5\uD83C\uDDF9") || label.contains("\uD83C\uDDE7\uD83C\uDDF7")) && !found.contains("pt")) found.add("pt");
        if (label.contains("\uD83C\uDDF7\uD83C\uDDFA") && !found.contains("ru")) found.add("ru");
        if ((label.contains("\uD83C\uDDE8\uD83C\uDDF3") || label.contains("\uD83C\uDDF9\uD83C\uDDFC") || label.contains("\uD83C\uDDED\uD83C\uDDF0")) && !found.contains("zh")) found.add("zh");
        if (label.contains("\uD83C\uDDEE\uD83C\uDDE9") && !found.contains("id")) found.add("id");
        if (label.contains("\uD83C\uDDF9\uD83C\uDDED") && !found.contains("th")) found.add("th");
        if (label.contains("\uD83C\uDDFB\uD83C\uDDF3") && !found.contains("vi")) found.add("vi");
        if (label.contains("\uD83C\uDDEE\uD83C\uDDF7") && !found.contains("fa")) found.add("fa");
        // Map India flag to Hindi only if no more specific Indian language was already matched
        if (label.contains("\uD83C\uDDEE\uD83C\uDDF3")
            && !found.contains("hi") && !found.contains("bn") && !found.contains("ta")
            && !found.contains("te") && !found.contains("ml") && !found.contains("kn")
            && !found.contains("pa") && !found.contains("ur")) {
            found.add("hi");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < found.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(found.get(i));
        }
        return sb.toString();
    }

    /** Anything smaller is a bitrate or a subtitle file, not the size of a video. */
    private static final long MIN_VIDEO_BYTES = 20L * 1024L * 1024L;
    // Lower-case "b" after M/G means bits, and a trailing "/s" or letter means a speed
    private static final String SIZE_PATTERN =
        "(\\d{1,3}(?:,\\d{3})+(?:\\.\\d+)?|\\d+(?:[.,]\\d+)?)\\s*(GiB|MiB|GB|MB|gb|mb)(?![A-Za-z/])";
    private static final java.util.regex.Pattern SIZE_MARKED =
        java.util.regex.Pattern.compile("\uD83D\uDCBE\\s*" + SIZE_PATTERN);
    private static final java.util.regex.Pattern SIZE_ANY = java.util.regex.Pattern.compile(SIZE_PATTERN);

    private static long parseSizeBytesFromText(String text) {
        // The disk icon marks this file's size; other numbers may describe a whole season pack
        long marked = firstSize(SIZE_MARKED, text);
        return marked > 0L ? marked : firstSize(SIZE_ANY, text);
    }

    private static long firstSize(java.util.regex.Pattern pattern, String text) {
        try {
            java.util.regex.Matcher m = pattern.matcher(text);
            while (m.find()) {
                String n = m.group(1);
                n = n.matches("\\d{1,3}(,\\d{3})+(\\.\\d+)?") ? n.replace(",", "") : n.replace(',', '.');
                double unit = m.group(2).toUpperCase(java.util.Locale.US).startsWith("G")
                    ? 1024d * 1024d * 1024d : 1024d * 1024d;
                long bytes = (long) (Double.parseDouble(n) * unit);
                if (bytes >= MIN_VIDEO_BYTES) return bytes;
            }
        } catch (Throwable ignored) {
            // unreadable size: show none
        }
        return 0L;
    }
}
