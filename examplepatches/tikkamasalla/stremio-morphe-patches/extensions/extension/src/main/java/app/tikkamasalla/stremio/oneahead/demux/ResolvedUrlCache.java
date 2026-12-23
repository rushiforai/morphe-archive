package app.tikkamasalla.stremio.oneahead.demux;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SP-41p: process-wide in-memory cache of resolved debrid CDN URLs, keyed by original addon URL.
 * Prevents repeated redirect resolutions across probes, fast-pass, head/tail fetches, alignment
 * windows, credits text scans, and NextPrep warming. Entries expire after {@link #DEFAULT_TTL_MS}
 * and are invalidated immediately on HTTP 401/403/404/410/451 for a single re-resolve.
 * Never persists to disk and never logs any URL.
 */
public final class ResolvedUrlCache {
    public static final long DEFAULT_TTL_MS = 12L * 60L * 1000L;
    public static final int MAX_ENTRIES = 256;

    public static final class Entry {
        public final String resolvedUrl;
        public final long contentLength;
        public final String etag;
        public final long expiresAtMs;

        Entry(String resolvedUrl, long contentLength, String etag, long expiresAtMs) {
            this.resolvedUrl = resolvedUrl;
            this.contentLength = contentLength;
            this.etag = etag;
            this.expiresAtMs = expiresAtMs;
        }
    }

    private static final ResolvedUrlCache SHARED = new ResolvedUrlCache(System::currentTimeMillis, DEFAULT_TTL_MS);

    public static ResolvedUrlCache shared() {
        return SHARED;
    }

    private final DebridLinkGate.Clock clock;
    private final long ttlMs;
    private final LinkedHashMap<String, Entry> map = new LinkedHashMap<String, Entry>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, ResolvedUrlCache.Entry> eldest) {
            return size() > MAX_ENTRIES;
        }
    };

    public ResolvedUrlCache(DebridLinkGate.Clock clock, long ttlMs) {
        this.clock = clock == null ? System::currentTimeMillis : clock;
        this.ttlMs = Math.max(1L, ttlMs);
    }

    public synchronized Entry get(String originalUrl) {
        if (originalUrl == null || originalUrl.isEmpty()) return null;
        Entry e = map.get(originalUrl);
        if (e == null) return null;
        if (clock.now() >= e.expiresAtMs) {
            map.remove(originalUrl);
            return null;
        }
        return e;
    }

    public synchronized void put(String originalUrl, String resolvedUrl, long contentLength, String etag) {
        if (originalUrl == null || originalUrl.isEmpty()
                || resolvedUrl == null || resolvedUrl.isEmpty()) return;
        map.put(originalUrl, new Entry(resolvedUrl, contentLength, etag, clock.now() + ttlMs));
    }

    public synchronized void invalidate(String originalUrl) {
        if (originalUrl != null && !originalUrl.isEmpty()) map.remove(originalUrl);
    }

    public synchronized void clear() {
        map.clear();
    }

    public synchronized int size() {
        return map.size();
    }
}
