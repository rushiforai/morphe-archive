package dev.materialtidal.extension.tidal.cache;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * In-memory LRU cache for parsed TIDAL Dynamic Page objects returned by {@code DynamicPageRepository}.
 * Eliminates repeated SQLite reads and JSON deserialization when navigating back or revisiting
 * recently opened Albums, Artists, Mixes, and Explore pages.
 */
public final class DynamicPageRamCache {

    private static final class Entry {
        final String key;
        final String category;
        final Object page;
        final long storedAtMs;
        final long ttlMs;

        Entry(String key, String category, Object page, long storedAtMs, long ttlMs) {
            this.key = key;
            this.category = category;
            this.page = page;
            this.storedAtMs = storedAtMs;
            this.ttlMs = ttlMs;
        }
    }

    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, Entry> CACHE = new LinkedHashMap<>(32, 0.75f, true);
    private static volatile int maxEntries = 24;

    private static volatile boolean rx2Resolved = false;
    private static volatile Method rx2JustMethod;
    private static volatile Method rx2DoOnNextMethod;

    private DynamicPageRamCache() {
    }

    public static void updateLimit(int limit) {
        synchronized (LOCK) {
            maxEntries = Math.max(8, limit);
            evictToLimitLocked(maxEntries);
        }
    }

    public static Object wrapObservable(
            String pageKind,
            String idOrPath,
            String refreshToken,
            Object originalObservable
    ) {
        if (originalObservable == null
                || !DynamicCacheConfig.isPagesAndPlaylistsCacheEnabled()
                || idOrPath == null
                || idOrPath.isEmpty()) {
            return originalObservable;
        }
        if ("mix".equals(pageKind)) {
            return originalObservable;
        }
        if ("page".equals(pageKind)) {
            String lower = idOrPath.toLowerCase(Locale.ROOT);
            if (lower.contains("mix")
                    || lower.contains("history")
                    || lower.contains("listening")
                    || lower.contains("most-listened")
                    || lower.contains("most_listened")
                    || lower.contains("recent")) {
                return originalObservable;
            }
        }
        try {
            ensureRx2Methods();
            if (rx2JustMethod == null || rx2DoOnNextMethod == null) {
                return originalObservable;
            }
            String category = classifyKind(pageKind, idOrPath);
            if ("NONE".equals(category)) {
                return originalObservable;
            }
            String key = pageKind + "|" + idOrPath + "|" + (refreshToken != null ? refreshToken : "");
            boolean forceRefresh = DynamicCacheRegistry.isPullToRefreshActive(category);
            long now = System.currentTimeMillis();

            if (!forceRefresh) {
                Object cached = getIfFresh(key, now);
                if (cached != null) {
                    DynamicCacheRegistry.recordRamObjectHit();
                    return rx2JustMethod.invoke(null, cached);
                }
            } else {
                removeKey(key);
            }
            DynamicCacheRegistry.recordRamObjectMiss();
            long ttlMs = computeTtlMs(category);
            Rx2CacheConsumerAdapter consumer = new Rx2CacheConsumerAdapter(key, category, ttlMs);
            return rx2DoOnNextMethod.invoke(originalObservable, consumer);
        } catch (Throwable ignored) {
            return originalObservable;
        }
    }

    public static void onPageEmitted(String key, String category, long ttlMs, Object page) {
        if (key == null || page == null || ttlMs <= 0L) {
            return;
        }
        synchronized (LOCK) {
            CACHE.put(key, new Entry(key, category, page, System.currentTimeMillis(), ttlMs));
            evictToLimitLocked(maxEntries);
        }
    }

    public static void invalidateByToken(String entityToken, boolean invalidateHome) {
        synchronized (LOCK) {
            Iterator<Map.Entry<String, Entry>> it = CACHE.entrySet().iterator();
            while (it.hasNext()) {
                Entry e = it.next().getValue();
                if (invalidateHome && "HOME".equals(e.category)) {
                    it.remove();
                } else if (entityToken != null && !entityToken.isEmpty()
                        && e.key.toLowerCase(Locale.ROOT).contains(entityToken.toLowerCase(Locale.ROOT))) {
                    it.remove();
                }
            }
        }
    }

    public static void invalidateCategory(String category) {
        if (category == null) {
            return;
        }
        synchronized (LOCK) {
            Iterator<Map.Entry<String, Entry>> it = CACHE.entrySet().iterator();
            while (it.hasNext()) {
                if (category.equals(it.next().getValue().category)) {
                    it.remove();
                }
            }
        }
    }

    public static void trimRam(float keepFraction) {
        synchronized (LOCK) {
            if (keepFraction <= 0f) {
                CACHE.clear();
                return;
            }
            int target = Math.max(4, Math.round(CACHE.size() * Math.min(1f, keepFraction)));
            evictToLimitLocked(target);
        }
    }

    public static void clearAll() {
        synchronized (LOCK) {
            CACHE.clear();
        }
    }

    public static int getSize() {
        synchronized (LOCK) {
            return CACHE.size();
        }
    }

    private static Object getIfFresh(String key, long now) {
        synchronized (LOCK) {
            Entry e = CACHE.get(key);
            if (e == null) {
                return null;
            }
            if (Math.max(0L, now - e.storedAtMs) > e.ttlMs) {
                CACHE.remove(key);
                return null;
            }
            return e.page;
        }
    }

    private static void removeKey(String key) {
        synchronized (LOCK) {
            CACHE.remove(key);
        }
    }

    private static void evictToLimitLocked(int limit) {
        Iterator<Map.Entry<String, Entry>> it = CACHE.entrySet().iterator();
        while (it.hasNext() && CACHE.size() > limit) {
            it.next();
            it.remove();
        }
    }

    private static String classifyKind(String pageKind, String idOrPath) {
        if ("album".equals(pageKind) || "artist".equals(pageKind)) {
            return "ALBUM_ARTIST";
        }
        if ("mix".equals(pageKind)) {
            return "EXPLORE_MIX";
        }
        String lower = idOrPath.toLowerCase(Locale.ROOT);
        if (lower.equals("home") || lower.startsWith("home/") || lower.contains("pages/home")) {
            return "HOME";
        }
        if (lower.contains("mycollection") || lower.contains("collection")) {
            return "COLLECTION";
        }
        return "EXPLORE_MIX";
    }

    private static long computeTtlMs(String category) {
        double mult = DynamicCacheConfig.getTtlMultiplier();
        long base;
        if ("ALBUM_ARTIST".equals(category)) {
            base = 5L * 60_000L;
        } else if ("HOME".equals(category)) {
            base = 45_000L;
        } else if ("COLLECTION".equals(category)) {
            base = 30_000L;
        } else {
            base = 2L * 60_000L;
        }
        return Math.round(base * mult);
    }

    private static void ensureRx2Methods() {
        if (rx2Resolved) {
            return;
        }
        synchronized (DynamicPageRamCache.class) {
            if (rx2Resolved) {
                return;
            }
            rx2Resolved = true;
            try {
                Class<?> obsClass = Class.forName("io.reactivex.Observable");
                rx2JustMethod = obsClass.getMethod("just", Object.class);
                for (Method m : obsClass.getMethods()) {
                    if ("doOnNext".equals(m.getName())
                            && m.getParameterCount() == 1
                            && m.getReturnType() == obsClass) {
                        rx2DoOnNextMethod = m;
                        break;
                    }
                }
            } catch (Throwable ignored) {
                rx2JustMethod = null;
                rx2DoOnNextMethod = null;
            }
        }
    }
}
