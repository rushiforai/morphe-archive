package app.patchlab.youtubetv;

import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Low-memory, privacy-respecting native HTTPS client for SponsorBlock, DeArrow, and
 * Return YouTube Dislike APIs. Uses daemon threads that wind down when idle, bounded
 * LRU caches, and a strict response byte cap for constrained Android TV hardware.
 */
public final class PatchLabTvHttp {
    private static final String TAG = "PatchLabTV";
    private static final int MAX_CACHE = 64;
    private static final long CACHE_TTL_MS = 10 * 60 * 1000L;
    private static final int CONNECT_TIMEOUT_MS = 3500;
    private static final int READ_TIMEOUT_MS = 4500;
    private static final int MAX_RESPONSE_BYTES = 262144; // 256 KB safety cap for low-RAM TVs

    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(
        0,
        2,
        30L,
        TimeUnit.SECONDS,
        new LinkedBlockingQueue<Runnable>(32),
        new ThreadFactory() {
            private final AtomicInteger seq = new AtomicInteger(1);
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "PatchLabTV-HTTP-" + seq.getAndIncrement());
                t.setDaemon(true);
                t.setPriority(Thread.MIN_PRIORITY + 1);
                return t;
            }
        },
        new ThreadPoolExecutor.DiscardOldestPolicy()
    );

    private static final class CacheEntry {
        final String body;
        final long expiresAt;
        CacheEntry(String body, long expiresAt) {
            this.body = body;
            this.expiresAt = expiresAt;
        }
    }

    private static final class HttpResult {
        final int code;
        final String body;
        HttpResult(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }

    private static final Map<String, CacheEntry> SB_CACHE = createLruMap();
    private static final Map<String, CacheEntry> RYD_CACHE = createLruMap();
    private static final Map<String, CacheEntry> DEARROW_CACHE = createLruMap();

    public static final AtomicInteger sbLookups = new AtomicInteger(0);
    public static final AtomicInteger rydLookups = new AtomicInteger(0);
    public static final AtomicInteger deArrowLookups = new AtomicInteger(0);

    private static Map<String, CacheEntry> createLruMap() {
        return new LinkedHashMap<String, CacheEntry>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
                return size() > MAX_CACHE;
            }
        };
    }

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

    public static void clearCaches() {
        synchronized (PatchLabTvHttp.class) {
            SB_CACHE.clear();
            RYD_CACHE.clear();
            DEARROW_CACHE.clear();
        }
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
                    HttpResult res = httpGet(url);
                    if (res.code == 404) {
                        putCached(SB_CACHE, videoId, "[]");
                        PatchLabTvRuntime.deliverJsCallback("__patchlabOnSb", videoId, "[]");
                        return;
                    }
                    if (res.body == null || !res.body.trim().startsWith("[")) {
                        // Do not cache transient network/server errors so flaky TV Wi-Fi retries later.
                        PatchLabTvRuntime.deliverJsCallback("__patchlabOnSb", videoId, "[]");
                        return;
                    }
                    putCached(SB_CACHE, videoId, res.body);
                    PatchLabTvRuntime.deliverJsCallback("__patchlabOnSb", videoId, res.body);
                } catch (Throwable t) {
                    Log.w(TAG, "SponsorBlock lookup failed for " + videoId + ": " + t.getMessage());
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
                    HttpResult res = httpGet(url);
                    if (res.body == null || !res.body.trim().startsWith("{")) {
                        return;
                    }
                    putCached(RYD_CACHE, videoId, res.body);
                    PatchLabTvRuntime.deliverJsCallback("__patchlabOnRyd", videoId, res.body);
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
                    HttpResult res = httpGet(url);
                    if (res.body == null || !res.body.trim().startsWith("{")) {
                        return;
                    }
                    putCached(DEARROW_CACHE, videoId, res.body);
                    PatchLabTvRuntime.deliverJsCallback("__patchlabOnDeArrow", videoId, res.body);
                } catch (Throwable t) {
                    Log.w(TAG, "DeArrow lookup failed for " + videoId + ": " + t.getMessage());
                }
            }
        });
    }

    private static String getCached(Map<String, CacheEntry> map, String key) {
        synchronized (PatchLabTvHttp.class) {
            CacheEntry entry = map.get(key);
            if (entry == null) return null;
            if (System.currentTimeMillis() > entry.expiresAt) {
                map.remove(key);
                return null;
            }
            return entry.body;
        }
    }

    private static void putCached(Map<String, CacheEntry> map, String key, String body) {
        synchronized (PatchLabTvHttp.class) {
            map.put(key, new CacheEntry(body, System.currentTimeMillis() + CACHE_TTL_MS));
        }
    }

    private static HttpResult httpGet(String urlStr) throws Exception {
        HttpURLConnection conn = null;
        InputStream is = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Accept-Encoding", "identity");
            conn.setRequestProperty("User-Agent", "PatchLab-YouTubeTV/3.0");
            int code = conn.getResponseCode();
            if (code == 404 || code < 200 || code >= 300) {
                return new HttpResult(code, null);
            }
            is = conn.getInputStream();
            if (is == null) return new HttpResult(code, null);
            ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = is.read(buf)) != -1) {
                total += n;
                if (total > MAX_RESPONSE_BYTES) {
                    Log.w(TAG, "Response exceeded " + MAX_RESPONSE_BYTES + " bytes, aborting read");
                    return new HttpResult(code, null);
                }
                out.write(buf, 0, n);
            }
            return new HttpResult(code, new String(out.toByteArray(), StandardCharsets.UTF_8));
        } finally {
            if (is != null) {
                try { is.close(); } catch (Throwable ignored) {}
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
