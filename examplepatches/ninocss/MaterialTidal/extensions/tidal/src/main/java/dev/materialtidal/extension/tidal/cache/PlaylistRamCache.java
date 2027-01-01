package dev.materialtidal.extension.tidal.cache;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * In-memory LRU cache for the first page ({@code offset == 0}) of playlist track lists
 * returned by {@code GetPlaylistItems.get(int, int)} and {@code TopPlaylistItemsPager.get(int, int)}.
 *
 * <p>Preserves {@code TopPlaylistItemsPager}'s cursor metadata alongside the cached {@code JsonList}
 * so pagination of page 2+ works identically to a fresh network fetch.
 */
public final class PlaylistRamCache {

    private static final long BASE_TTL_MS = 45_000L;

    private static final class Entry {
        final String key;
        final String playlistUuid;
        final Object jsonList;
        final String nextCursor;
        final boolean hasLoadedFirstPage;
        final long storedAtMs;
        final long ttlMs;

        Entry(
                String key,
                String playlistUuid,
                Object jsonList,
                String nextCursor,
                boolean hasLoadedFirstPage,
                long storedAtMs,
                long ttlMs
        ) {
            this.key = key;
            this.playlistUuid = playlistUuid;
            this.jsonList = jsonList;
            this.nextCursor = nextCursor;
            this.hasLoadedFirstPage = hasLoadedFirstPage;
            this.storedAtMs = storedAtMs;
            this.ttlMs = ttlMs;
        }
    }

    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, Entry> CACHE = new LinkedHashMap<>(32, 0.75f, true);
    private static volatile int maxEntries = 20;

    private static volatile boolean rx1Resolved = false;
    private static volatile Method rx1JustMethod;
    private static volatile Method rx1DoOnNextMethod;

    private static volatile boolean reflectionResolved = false;
    private static volatile Method playlistGetUuidMethod;
    private static volatile Field getItemsPlaylistField;
    private static volatile Field getItemsSortField;
    private static volatile Field pagerPlaylistField;
    private static volatile Field pagerOrderField;
    private static volatile Field pagerOrderDirField;
    private static volatile Field pagerNextCursorField;
    private static volatile Field pagerHasLoadedField;

    private PlaylistRamCache() {
    }

    public static void updateLimit(int limit) {
        synchronized (LOCK) {
            maxEntries = Math.max(6, limit);
            evictToLimitLocked(maxEntries);
        }
    }

    public static Object wrapObservable(
            Object owner,
            int offset,
            int limit,
            Object originalObservable
    ) {
        if (owner == null
                || originalObservable == null
                || offset != 0
                || limit <= 0
                || !DynamicCacheConfig.isPagesAndPlaylistsCacheEnabled()) {
            return originalObservable;
        }
        try {
            ensureRx1Methods();
            ensureOwnerReflection(owner);
            if (rx1JustMethod == null || rx1DoOnNextMethod == null) {
                return originalObservable;
            }
            String key = buildKey(owner, offset, limit);
            if (key == null) {
                return originalObservable;
            }

            long now = System.currentTimeMillis();
            boolean forceRefresh = DynamicCacheRegistry.isPullToRefreshActive("PLAYLIST");
            if (!forceRefresh) {
                Entry hit = getIfFresh(key, now);
                if (hit != null && hit.jsonList != null && hasElements(hit.jsonList)) {
                    restorePagerCursorState(owner, hit);
                    DynamicCacheRegistry.recordRamObjectHit();
                    return rx1JustMethod.invoke(null, hit.jsonList);
                }
                if (hit != null && !hasElements(hit.jsonList)) {
                    removeKey(key);
                }
            } else {
                removeKey(key);
            }

            DynamicCacheRegistry.recordRamObjectMiss();
            long ttlMs = Math.round(BASE_TTL_MS * DynamicCacheConfig.getTtlMultiplier());
            Rx1CacheConsumerAdapter adapter = new Rx1CacheConsumerAdapter(key, ttlMs, owner);
            return rx1DoOnNextMethod.invoke(originalObservable, adapter);
        } catch (Throwable ignored) {
            return originalObservable;
        }
    }

    public static void onItemEmitted(String key, long ttlMs, Object owner, Object jsonList) {
        if (key == null || jsonList == null || ttlMs <= 0L || !hasElements(jsonList)) {
            return;
        }
        try {
            String uuid = extractPlaylistUuidFromKey(key);
            String nextCursor = null;
            boolean hasLoaded = false;
            if (owner != null && owner.getClass().getName().endsWith("TopPlaylistItemsPager")) {
                if (pagerNextCursorField != null) {
                    Object c = pagerNextCursorField.get(owner);
                    if (c instanceof String) {
                        nextCursor = (String) c;
                    }
                }
                if (pagerHasLoadedField != null) {
                    hasLoaded = pagerHasLoadedField.getBoolean(owner);
                }
            }
            synchronized (LOCK) {
                CACHE.put(key, new Entry(
                        key,
                        uuid,
                        jsonList,
                        nextCursor,
                        hasLoaded,
                        System.currentTimeMillis(),
                        ttlMs
                ));
                evictToLimitLocked(maxEntries);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void invalidateByUuid(String uuidToken) {
        if (uuidToken == null || uuidToken.isEmpty()) {
            return;
        }
        String lower = uuidToken.toLowerCase(Locale.ROOT);
        synchronized (LOCK) {
            Iterator<Map.Entry<String, Entry>> it = CACHE.entrySet().iterator();
            while (it.hasNext()) {
                Entry e = it.next().getValue();
                if (e.playlistUuid != null && e.playlistUuid.toLowerCase(Locale.ROOT).contains(lower)) {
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

    private static Entry getIfFresh(String key, long now) {
        synchronized (LOCK) {
            Entry e = CACHE.get(key);
            if (e == null) {
                return null;
            }
            if (Math.max(0L, now - e.storedAtMs) > e.ttlMs) {
                CACHE.remove(key);
                return null;
            }
            return e;
        }
    }

    private static void removeKey(String key) {
        synchronized (LOCK) {
            CACHE.remove(key);
        }
    }

    private static boolean hasElements(Object jsonList) {
        if (jsonList == null) {
            return false;
        }
        if (jsonList instanceof java.util.Collection) {
            return !((java.util.Collection<?>) jsonList).isEmpty();
        }
        if (jsonList.getClass().isArray()) {
            return java.lang.reflect.Array.getLength(jsonList) > 0;
        }
        try {
            java.lang.reflect.Method sizeMethod = jsonList.getClass().getMethod("size");
            Object size = sizeMethod.invoke(jsonList);
            if (size instanceof Integer) {
                return ((Integer) size) > 0;
            }
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Field sizeField = jsonList.getClass().getDeclaredField("size");
            sizeField.setAccessible(true);
            Object size = sizeField.get(jsonList);
            if (size instanceof Integer) {
                return ((Integer) size) > 0;
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    private static void evictToLimitLocked(int limit) {
        Iterator<Map.Entry<String, Entry>> it = CACHE.entrySet().iterator();
        while (it.hasNext() && CACHE.size() > limit) {
            it.next();
            it.remove();
        }
    }

    private static void restorePagerCursorState(Object owner, Entry hit) {
        if (owner == null || !owner.getClass().getName().endsWith("TopPlaylistItemsPager")) {
            return;
        }
        try {
            if (pagerNextCursorField != null) {
                pagerNextCursorField.set(owner, hit.nextCursor);
            }
            if (pagerHasLoadedField != null) {
                pagerHasLoadedField.setBoolean(owner, hit.hasLoadedFirstPage);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String buildKey(Object owner, int offset, int limit) throws Exception {
        String clsName = owner.getClass().getName();
        Object playlistObj = null;
        String variant = "";
        if (clsName.endsWith("GetPlaylistItems")) {
            if (getItemsPlaylistField != null) {
                playlistObj = getItemsPlaylistField.get(owner);
            }
            if (getItemsSortField != null) {
                variant = "sort=" + getItemsSortField.getInt(owner);
            }
        } else if (clsName.endsWith("TopPlaylistItemsPager")) {
            if (pagerPlaylistField != null) {
                playlistObj = pagerPlaylistField.get(owner);
            }
            String ord = pagerOrderField != null ? String.valueOf(pagerOrderField.get(owner)) : "";
            String dir = pagerOrderDirField != null ? String.valueOf(pagerOrderDirField.get(owner)) : "";
            variant = "top:" + ord + ":" + dir;
        } else {
            return null;
        }
        if (playlistObj == null || playlistGetUuidMethod == null) {
            return null;
        }
        Object uuidObj = playlistGetUuidMethod.invoke(playlistObj);
        if (uuidObj == null) {
            return null;
        }
        return clsName + "|" + uuidObj + "|" + variant + "|" + offset + "|" + limit;
    }

    private static String extractPlaylistUuidFromKey(String key) {
        int p1 = key.indexOf('|');
        if (p1 < 0) return "";
        int p2 = key.indexOf('|', p1 + 1);
        return p2 > p1 ? key.substring(p1 + 1, p2) : "";
    }

    private static void ensureRx1Methods() {
        if (rx1Resolved) {
            return;
        }
        synchronized (PlaylistRamCache.class) {
            if (rx1Resolved) {
                return;
            }
            rx1Resolved = true;
            try {
                Class<?> obsClass = Class.forName("rx.Observable");
                rx1JustMethod = obsClass.getMethod("just", Object.class);
                for (Method m : obsClass.getMethods()) {
                    if ("doOnNext".equals(m.getName())
                            && m.getParameterCount() == 1
                            && m.getReturnType() == obsClass) {
                        rx1DoOnNextMethod = m;
                        break;
                    }
                }
            } catch (Throwable ignored) {
                rx1JustMethod = null;
                rx1DoOnNextMethod = null;
            }
        }
    }

    private static void ensureOwnerReflection(Object owner) {
        if (reflectionResolved) {
            return;
        }
        synchronized (PlaylistRamCache.class) {
            if (reflectionResolved) {
                return;
            }
            try {
                Class<?> playlistCls = Class.forName("com.aspiro.wamp.model.Playlist");
                playlistGetUuidMethod = playlistCls.getMethod("getUuid");
            } catch (Throwable ignored) {
            }
            try {
                Class<?> getItemsCls = Class.forName("com.aspiro.wamp.playlist.usecase.GetPlaylistItems");
                getItemsPlaylistField = getItemsCls.getDeclaredField("playlist");
                getItemsPlaylistField.setAccessible(true);
                getItemsSortField = getItemsCls.getDeclaredField("sortCriteria");
                getItemsSortField.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                Class<?> pagerCls = Class.forName("com.aspiro.wamp.playlist.usecase.TopPlaylistItemsPager");
                pagerPlaylistField = pagerCls.getDeclaredField("playlist");
                pagerPlaylistField.setAccessible(true);
                pagerOrderField = pagerCls.getDeclaredField("order");
                pagerOrderField.setAccessible(true);
                pagerOrderDirField = pagerCls.getDeclaredField("orderDirection");
                pagerOrderDirField.setAccessible(true);
                pagerNextCursorField = pagerCls.getDeclaredField("nextCursor");
                pagerNextCursorField.setAccessible(true);
                pagerHasLoadedField = pagerCls.getDeclaredField("hasLoadedFirstPage");
                pagerHasLoadedField.setAccessible(true);
            } catch (Throwable ignored) {
            }
            reflectionResolved = true;
        }
    }
}
