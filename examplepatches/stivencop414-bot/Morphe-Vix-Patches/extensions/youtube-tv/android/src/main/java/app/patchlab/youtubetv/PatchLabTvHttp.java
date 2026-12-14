package app.patchlab.youtubetv;

import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight, privacy-respecting native HTTPS client for SponsorBlock, DeArrow, and
 * Return YouTube Dislike APIs. Runs outside Chromium CORS/CSP restrictions with bounded LRU
 * caching and zero Google account identifiers.
 */
public final class PatchLabTvHttp {
    private static final String TAG = "PatchLabTV";
    private static final int MAX_CACHE = 96;
    private static final long CACHE_TTL_MS = 10 * 60 * 1000L;
    private static final int CONNECT_TIMEOUT_MS = 3500;
    private static final int READ_TIMEOUT_MS = 4500;

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);

    private static final class CacheEntry {
        final String body;
        final long expiresAt;
        CacheEntry(String body, long expiresAt) {
            this.body = body;
            this.expiresAt = expiresAt;
        }
    }

    private static final Map<String, CacheEntry> SB_CACHE = new LinkedHashMap<String, CacheEntry>(MAX_CACHE, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
            return size() > MAX_CACHE;
        }
    };

    private static final Map<String, CacheEntry> RYD_CACHE = new LinkedHashMap<String, CacheEntry>(MAX_CACHE, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
            return size() > MAX_CACHE;
        }
    };

    private static final Map<String, CacheEntry> DEARROW_CACHE = new LinkedHashMap<String, CacheEntry>(MAX_CACHE, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
            return size() > MAX_CACHE;
        }
    };

    public static final AtomicInteger sbLookups = new AtomicInteger(0);
    public static final AtomicInteger rydLookups = new AtomicInteger(0);
    public static final AtomicInteger deArrowLookups = new AtomicInteger(0);

    private PatchLabTvHttp() {
    }

    public static boolean isValidVideoId(String videoId) {
        if (videoId == null || videoId.length() < 8 || videoId.length() > 16) return false;
        for (int i = 0; i < videoId.length(); i++) {
            char c = videoId.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                || (c >= '0' && c <= '9') || c == '-' || c == '_';
            if (!ok) return false;
        }
        return true;
    }

    public static void fetchSponsorBlockAsync(final String videoId) {
        if (!isValidVideoId(videoId)) return;
        final String cached = getCached(SB_CACHE, videoId);
        if (cached != null) {
            PatchLabTvRuntime.deliverJsCallback("__patchlabOnSb", videoId, cached);
            return;
        }
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    sbLookups.incrementAndGet();
                    String categories = URLEncoder.encode(
                        "[\"sponsor\",\"selfpromo\",\"intro\",\"outro\",\"interaction\",\"preview\",\"music_offtopic\"]",
                        "UTF-8"
                    );
                    String url = "https://sponsor.ajay.app/api/skipSegments?videoID="
                        + URLEncoder.encode(videoId, "UTF-8")
                        + "&categories=" + categories;
                    String resp = httpGet(url);
                    if (resp == null || !resp.trim().startsWith("[")) {
                        resp = "[]";
                    }
                    putCached(SB_CACHE, videoId, resp);
                    PatchLabTvRuntime.deliverJsCallback("__patchlabOnSb", videoId, resp);
                } catch (Throwable t) {
                    Log.w(TAG, "SponsorBlock lookup failed for " + videoId + ": " + t.getMessage());
                    putCached(SB_CACHE, videoId, "[]");
                    PatchLabTvRuntime.deliverJsCallback("__patchlabOnSb", videoId, "[]");
                }
            }
        });
    }

    public static void fetchRydAsync(final String videoId) {
        if (!isValidVideoId(videoId)) return;
        final String cached = getCached(RYD_CACHE, videoId);
        if (cached != null) {
            PatchLabTvRuntime.deliverJsCallback("__patchlabOnRyd", videoId, cached);
            return;
        }
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    rydLookups.incrementAndGet();
                    String url = "https://returnyoutubedislikeapi.com/votes?videoId="
                        + URLEncoder.encode(videoId, "UTF-8");
                    String resp = httpGet(url);
                    if (resp == null || !resp.trim().startsWith("{")) {
                        return;
                    }
                    putCached(RYD_CACHE, videoId, resp);
                    PatchLabTvRuntime.deliverJsCallback("__patchlabOnRyd", videoId, resp);
                } catch (Throwable t) {
                    Log.w(TAG, "RYD lookup failed for " + videoId + ": " + t.getMessage());
                }
            }
        });
    }

    public static void fetchDeArrowAsync(final String videoId) {
        if (!isValidVideoId(videoId)) return;
        final String cached = getCached(DEARROW_CACHE, videoId);
        if (cached != null) {
            PatchLabTvRuntime.deliverJsCallback("__patchlabOnDeArrow", videoId, cached);
            return;
        }
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    deArrowLookups.incrementAndGet();
                    String url = "https://sponsor.ajay.app/api/branding?videoID="
                        + URLEncoder.encode(videoId, "UTF-8");
                    String resp = httpGet(url);
                    if (resp == null || !resp.trim().startsWith("{")) {
                        return;
                    }
                    putCached(DEARROW_CACHE, videoId, resp);
                    PatchLabTvRuntime.deliverJsCallback("__patchlabOnDeArrow", videoId, resp);
                } catch (Throwable t) {
                    Log.w(TAG, "DeArrow lookup failed for " + videoId + ": " + t.getMessage());
                }
            }
        });
    }

    private static synchronized String getCached(Map<String, CacheEntry> map, String key) {
        CacheEntry entry = map.get(key);
        if (entry == null) return null;
        if (System.currentTimeMillis() > entry.expiresAt) {
            map.remove(key);
            return null;
        }
        return entry.body;
    }

    private static synchronized void putCached(Map<String, CacheEntry> map, String key, String body) {
        map.put(key, new CacheEntry(body, System.currentTimeMillis() + CACHE_TTL_MS));
    }

    private static String httpGet(String urlStr) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setUseCaches(false);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "PatchLab-YouTubeTV/2.0");
            int code = conn.getResponseCode();
            if (code == 404 || code < 200 || code >= 300) {
                return null;
            }
            InputStream is = conn.getInputStream();
            if (is == null) return null;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
            return sb.toString();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
