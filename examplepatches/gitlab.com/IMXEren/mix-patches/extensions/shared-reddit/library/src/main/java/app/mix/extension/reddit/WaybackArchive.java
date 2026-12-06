/*
 * Copyright 2026 IMXEren, wchill.
 * https://gitlab.com/IMXEren/mix-patches
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.reddit;

import android.os.SystemClock;
import android.util.Log;

import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class WaybackArchive {
    private static final String TAG = "WaybackArchive";
    private static final String TRACE = "MixSyncWayback";
    private static final int MAX_ENTRIES = 100;
    private static final long MISS_TTL_MS = TimeUnit.DAYS.toMillis(1);
    // A capture never changes, so its location and its file are kept until evicted for space.
    private static final long CAPTURE_TTL_MS = TimeUnit.DAYS.toMillis(30);
    private static final String FULL_RANGE = "bytes=0-";
    private static final ExecutorService fileDownloads = Executors.newSingleThreadExecutor();
    private static final Set<String> pendingFiles = new HashSet<>();
    private static final Pattern RANGE = Pattern.compile("bytes=(\\d+)-(\\d*)");
    private static final String THROTTLE_KEY = "wayback:index:retry-after";
    private static final long INDEX_INTERVAL_MS = TimeUnit.SECONDS.toMillis(1);
    private static final Semaphore indexSlots = new Semaphore(1, true);
    private static long nextIndexAt;
    private static volatile long throttledUntil;
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).build();
    private static final Map<String, CacheEntry> cache = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
            return size() > MAX_ENTRIES;
        }
    };

    private WaybackArchive() {
    }

    public static Response fetch(String originalUrl, Request originalRequest) {
        String url = archiveUrl(originalUrl, originalRequest.header("User-Agent"));
        return url == null ? null : replay(url, originalRequest);
    }

    /**
     * The archived file at a Wayback replay address, from the file cache when it was replayed
     * before. Videos stream to the caller and are saved in the background. Other files are read
     * whole, since their callers read them whole too.
     */
    public static Response replay(String url, Request originalRequest) {
        String range = originalRequest.header("Range");
        Response cached = cachedFile(url, range, originalRequest);
        if (cached != null) return cached;
        try {
            String userAgent = originalRequest.header("User-Agent");
            Request.Builder builder = new Request.Builder().url(url).get();
            if (userAgent != null) builder.header("User-Agent", userAgent);
            if (range != null) builder.header("Range", range);
            long started = SystemClock.elapsedRealtime();
            Response response = client.newCall(builder.build()).execute();
            if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "replay network code=" + response.code() + " ms="
                    + (SystemClock.elapsedRealtime() - started) + " range=" + (range != null));
            if (!response.isSuccessful()) {
                Log.w(TAG, "Archive replay returned HTTP " + response.code());
                response.close();
                return null;
            }
            if (response.body() == null) return response;
            MediaType type = response.body().contentType();
            if (type != null && "video".equals(type.type())) {
                saveInBackground(url, userAgent);
                return response;
            }
            boolean whole = response.code() == 200 && (range == null || FULL_RANGE.equals(range));
            if (!whole) return response;
            byte[] bytes;
            try (Response read = response) {
                bytes = read.body().bytes();
            }
            saveFile(url, type, bytes);
            return response.newBuilder().body(ResponseBody.create(bytes, type)).build();
        } catch (Exception error) {
            Log.w(TAG, "Archive replay failed: " + error.getClass().getSimpleName());
        }
        return null;
    }

    public static boolean isReplay(String url) {
        return url != null && url.startsWith("https://web.archive.org/web/");
    }

    /** The archived file at a Wayback replay address when it is already on the device, else null. */
    public static byte[] cachedBody(String url) {
        byte[] stored = ArchiveResponseCache.FILES.get(url);
        if (stored == null) return null;
        int split = 0;
        while (split < stored.length && stored[split] != '\n') split++;
        return split >= stored.length ? null : Arrays.copyOfRange(stored, split + 1, stored.length);
    }

    private static Response cachedFile(String url, String range, Request request) {
        byte[] stored = ArchiveResponseCache.FILES.get(url);
        if (stored == null) return null;
        int split = 0;
        while (split < stored.length && stored[split] != '\n') split++;
        if (split >= stored.length) return null;
        MediaType type = MediaType.parse(new String(stored, 0, split, StandardCharsets.UTF_8));
        int start = split + 1;
        int size = stored.length - start;
        int from = 0;
        int to = size - 1;
        boolean partial = false;
        if (range != null) {
            Matcher bounds = RANGE.matcher(range.trim());
            if (!bounds.matches()) return null;
            from = (int) Math.min(Long.parseLong(bounds.group(1)), Integer.MAX_VALUE);
            if (!bounds.group(2).isEmpty()) {
                to = (int) Math.min(Long.parseLong(bounds.group(2)), size - 1L);
            }
            if (from >= size || from > to) return null;
            partial = true;
        }
        if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "file cache hit range=" + (range != null));
        Response.Builder response = new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(partial ? 206 : 200).message(partial ? "Partial Content" : "OK")
                .header("Accept-Ranges", "bytes")
                .body(ResponseBody.create(Arrays.copyOfRange(stored, start + from, start + to + 1), type));
        if (type != null) response.header("Content-Type", type.toString());
        if (partial) response.header("Content-Range", "bytes " + from + "-" + to + "/" + size);
        return response.build();
    }

    private static void saveFile(String url, MediaType type, byte[] bytes) {
        if (type == null || bytes.length == 0) return;
        byte[] header = (type + "\n").getBytes(StandardCharsets.UTF_8);
        if (header.length + (long) bytes.length > ArchiveResponseCache.FILES.maxEntryBytes()) return;
        byte[] stored = new byte[header.length + bytes.length];
        System.arraycopy(header, 0, stored, 0, header.length);
        System.arraycopy(bytes, 0, stored, header.length, bytes.length);
        ArchiveResponseCache.FILES.put(url, stored, CAPTURE_TTL_MS);
    }

    private static void saveInBackground(String url, String userAgent) {
        synchronized (pendingFiles) {
            if (!pendingFiles.add(url)) return;
        }
        fileDownloads.execute(() -> {
            Request.Builder builder = new Request.Builder().url(url).get();
            if (userAgent != null) builder.header("User-Agent", userAgent);
            try (Response response = client.newCall(builder.build()).execute()) {
                ResponseBody body = response.body();
                long length = body == null ? -1 : body.contentLength();
                if (response.code() == 200 && length > 0
                        && length < ArchiveResponseCache.FILES.maxEntryBytes()) {
                    saveFile(url, body.contentType(), body.bytes());
                }
            } catch (Exception error) {
                Log.w(TAG, "Archive file save failed: " + error.getClass().getSimpleName());
            } finally {
                synchronized (pendingFiles) {
                    pendingFiles.remove(url);
                }
            }
        });
    }

    /** True only when the index positively answered that no capture exists. */
    public static boolean confirmedMiss(String originalUrl) {
        synchronized (cache) {
            CacheEntry entry = cache.get(originalUrl);
            return entry != null && entry.url == null
                    && entry.expiresAt > SystemClock.elapsedRealtime();
        }
    }

    public static String archiveUrl(String originalUrl, String userAgent) {
        synchronized (cache) {
            CacheEntry cached = cache.get(originalUrl);
            if (cached != null) {
                if (cached.expiresAt > SystemClock.elapsedRealtime()) {
                    return cached.url;
                }
                cache.remove(originalUrl);
            }
        }
        String cacheKey = "wayback:" + originalUrl;
        byte[] stored = ArchiveResponseCache.RESPONSES.get(cacheKey);
        if (stored != null && stored.length >= Long.BYTES) {
            long remaining = ByteBuffer.wrap(stored).getLong() - System.currentTimeMillis();
            if (remaining > 0L) {
                // An empty location records that the file has no capture.
                String replay = stored.length == Long.BYTES ? null : new String(stored, Long.BYTES,
                        stored.length - Long.BYTES, StandardCharsets.UTF_8);
                synchronized (cache) {
                    cache.put(originalUrl, new CacheEntry(replay,
                            SystemClock.elapsedRealtime() + remaining));
                }
                if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "index disk hit miss=" + (replay == null));
                return replay;
            }
        }
        if (indexThrottled()) return null;
        HttpURLConnection connection = null;
        boolean acquired = false;
        try {
            indexSlots.acquire();
            acquired = true;
            synchronized (cache) {
                CacheEntry pending = cache.get(originalUrl);
                if (pending != null && pending.expiresAt > SystemClock.elapsedRealtime()) {
                    return pending.url;
                }
            }
            if (indexThrottled()) return null;
            long wait = nextIndexAt - SystemClock.elapsedRealtime();
            if (wait > 0) Thread.sleep(wait);
            if (indexThrottled()) return null;
            nextIndexAt = SystemClock.elapsedRealtime() + INDEX_INTERVAL_MS;
            URL index = new URL("https://web.archive.org/web/timemap/json/" + originalUrl);
            connection = (HttpURLConnection) index.openConnection();
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(20_000);
            if (userAgent != null) connection.setRequestProperty("User-Agent", userAgent);
            long started = SystemClock.elapsedRealtime();
            int status = connection.getResponseCode();
            if (Diagnostics.tracing()) Diagnostics.trace(TRACE, "index network code=" + status + " ms="
                    + (SystemClock.elapsedRealtime() - started) + " waited=" + Math.max(0, wait));
            if (status == 429) {
                throttleIndex(connection.getHeaderField("Retry-After"));
                return null;
            }
            if (status != 200) {
                Log.w(TAG, "Archive index returned HTTP " + status);
                return null;
            }
            StringBuilder text = new StringBuilder();
            try (BufferedReader input = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8))) {
                char[] buffer = new char[8192];
                int size;
                while ((size = input.read(buffer)) != -1) {
                    if (text.length() + size > 2_000_000) return null;
                    text.append(buffer, 0, size);
                }
            }
            String timestamp = latestCapture(new JSONArray(text.toString()));

            String url = timestamp == null || timestamp.isEmpty() ? null
                    : "https://web.archive.org/web/" + timestamp + "if_/" + originalUrl;
            synchronized (cache) {
                cache.put(originalUrl, new CacheEntry(url, SystemClock.elapsedRealtime()
                        + (url == null ? MISS_TTL_MS : CAPTURE_TTL_MS)));
            }
            long ttl = url == null ? MISS_TTL_MS : CAPTURE_TTL_MS;
            byte[] replay = url == null ? new byte[0] : url.getBytes(StandardCharsets.UTF_8);
            byte[] saved = ByteBuffer.allocate(Long.BYTES + replay.length)
                    .putLong(System.currentTimeMillis() + ttl).put(replay).array();
            ArchiveResponseCache.RESPONSES.put(cacheKey, saved, ttl);
            return url;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            Log.w(TAG, "Archive index interrupted");
            return null;
        } catch (Exception error) {
            Log.w(TAG, "Archive index failed: " + error.getClass().getSimpleName());
            return null;
        } finally {
            if (connection != null) connection.disconnect();
            if (acquired) indexSlots.release();
        }
    }

    /**
     * The newest capture the archive stored the file itself for. A capture of a redirect (Imgur's
     * removal notice, for one) replays as a web page, not the file.
     */
    private static String latestCapture(JSONArray captures) {
        JSONArray columns = captures.optJSONArray(0);
        int time = 1;
        int status = 4;
        for (int i = 0; columns != null && i < columns.length(); i++) {
            if ("timestamp".equals(columns.optString(i))) time = i;
            else if ("statuscode".equals(columns.optString(i))) status = i;
        }
        for (int i = captures.length() - 1; i > 0; i--) {
            JSONArray capture = captures.optJSONArray(i);
            if (capture != null && capture.optString(status).startsWith("2")) {
                String timestamp = capture.optString(time);
                if (!timestamp.isEmpty()) return timestamp;
            }
        }
        return null;
    }

    private static boolean indexThrottled() {
        if (SystemClock.elapsedRealtime() < throttledUntil) return true;
        return ArchiveResponseCache.RESPONSES.get(THROTTLE_KEY) != null;
    }

    private static void throttleIndex(String retryAfter) {
        long seconds = 120;
        if (retryAfter != null) {
            try {
                seconds = Long.parseLong(retryAfter);
            } catch (NumberFormatException ignored) {
                Log.w(TAG, "Unrecognized Retry-After: " + retryAfter);
            }
        }
        long delay = TimeUnit.SECONDS.toMillis(Math.max(60, Math.min(seconds, 3600)));
        throttledUntil = SystemClock.elapsedRealtime() + delay;
        ArchiveResponseCache.RESPONSES.put(THROTTLE_KEY, new byte[]{1}, delay);
        Log.w(TAG, "Archive index returned HTTP 429; retry after " + delay / 1000 + "s");
    }

    private static final class CacheEntry {
        final String url;
        final long expiresAt;

        CacheEntry(String url, long expiresAt) {
            this.url = url;
            this.expiresAt = expiresAt;
        }
    }
}
