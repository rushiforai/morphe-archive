package dev.materialtidal.extension.tidal.cache;

import android.app.Activity;
import android.content.Context;

import java.io.File;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import dev.materialtidal.extension.tidal.cache.DynamicCacheConfig.CacheBudgets;
import dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy.Category;
import dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy.MutationScope;
import dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsDiskCache;

/**
 * Central coordinator for all MaterialTidal dynamic caches:
 * HTTP SWR store, parsed DynamicPage/Playlist RAM LRUs, root Tab Fragment retention,
 * unified Cover Palette cache, and persistent Lyrics disk cache.
 */
public final class DynamicCacheRegistry {

    private static final long PULL_TO_REFRESH_WINDOW_MS = 5_000L;

    private static final AtomicLong HTTP_HITS = new AtomicLong();
    private static final AtomicLong HTTP_STALE_HITS = new AtomicLong();
    private static final AtomicLong HTTP_MISSES = new AtomicLong();
    private static final AtomicLong HTTP_INVALIDATIONS = new AtomicLong();
    private static final AtomicLong RAM_OBJECT_HITS = new AtomicLong();
    private static final AtomicLong RAM_OBJECT_MISSES = new AtomicLong();
    private static final AtomicLong TAB_REUSE_HITS = new AtomicLong();
    private static final AtomicLong PALETTE_HITS = new AtomicLong();
    private static final AtomicLong PALETTE_MISSES = new AtomicLong();
    private static final AtomicLong LYRICS_DISK_HITS = new AtomicLong();

    private static final AtomicInteger THEME_GENERATION = new AtomicInteger(1);
    private static final ConcurrentHashMap<String, Long> PTR_BYPASS_UNTIL_MS = new ConcurrentHashMap<>();

    private static volatile TidalHttpSwrStore httpSwrStore;
    private static volatile File cacheRootDir;

    private DynamicCacheRegistry() {
    }

    public static void init(Object contextObj) {
        if (contextObj == null) {
            return;
        }
        AndroidBridge.init(contextObj);
    }

    public static void setCacheRootDir(File dir) {
        if (dir == null) {
            return;
        }
        cacheRootDir = dir;
        getHttpSwrStore().setCacheRootDir(dir);
        CoverPaletteCache.setCacheRootDir(dir);
        SyllableLyricsDiskCache.setCacheRootDir(dir);
    }

    public static TidalHttpSwrStore getHttpSwrStore() {
        TidalHttpSwrStore s = httpSwrStore;
        if (s == null) {
            synchronized (DynamicCacheRegistry.class) {
                s = httpSwrStore;
                if (s == null) {
                    CacheBudgets b = DynamicCacheConfig.getCurrentBudgets();
                    s = new TidalHttpSwrStore(b.httpRamBytes, b.httpDiskBytes, cacheRootDir);
                    httpSwrStore = s;
                }
            }
        }
        return s;
    }

    public static void applyBudgets() {
        CacheBudgets b = DynamicCacheConfig.getCurrentBudgets();
        getHttpSwrStore().updateLimits(b.httpRamBytes, b.httpDiskBytes);
        DynamicPageRamCache.updateLimit(b.parsedPageEntries);
        PlaylistRamCache.updateLimit(b.parsedPlaylistEntries);
        CoverPaletteCache.updateLimits(b.paletteRamEntries, b.paletteDiskEntries);
        SyllableLyricsDiskCache.setMaxFiles(b.lyricsDiskFiles);
    }

    // ---- Metrics ----

    public static void recordHttpHit() { HTTP_HITS.incrementAndGet(); }
    public static void recordHttpStaleHit() { HTTP_STALE_HITS.incrementAndGet(); }
    public static void recordHttpMiss() { HTTP_MISSES.incrementAndGet(); }
    public static void recordRamObjectHit() { RAM_OBJECT_HITS.incrementAndGet(); }
    public static void recordRamObjectMiss() { RAM_OBJECT_MISSES.incrementAndGet(); }
    public static void recordTabReuseHit() { TAB_REUSE_HITS.incrementAndGet(); }
    public static void recordPaletteHit() { PALETTE_HITS.incrementAndGet(); }
    public static void recordPaletteMiss() { PALETTE_MISSES.incrementAndGet(); }
    public static void recordLyricsDiskHit() { LYRICS_DISK_HITS.incrementAndGet(); }

    // ---- Theme Generation & Pull-to-Refresh Bypass ----

    public static int getThemeGeneration() {
        return THEME_GENERATION.get();
    }

    public static void bumpThemeGeneration() {
        int next = THEME_GENERATION.incrementAndGet();
        CoverPaletteCache.invalidateTheme(next);
    }

    public static void markPullToRefresh(String scope) {
        if (scope == null || scope.isEmpty()) {
            return;
        }
        String norm = scope.toUpperCase(Locale.ROOT);
        long until = System.currentTimeMillis() + PULL_TO_REFRESH_WINDOW_MS;
        PTR_BYPASS_UNTIL_MS.put(norm, until);
        if ("HOME".equals(norm)) {
            DynamicPageRamCache.invalidateCategory("HOME");
            getHttpSwrStore().invalidateCategory(Category.HOME);
        } else if ("PLAYLIST".equals(norm)) {
            PlaylistRamCache.clearAll();
            getHttpSwrStore().invalidateCategory(Category.PLAYLIST);
        }
    }

    public static boolean isPullToRefreshActive(String scope) {
        if (scope == null) {
            return false;
        }
        Long until = PTR_BYPASS_UNTIL_MS.get(scope.toUpperCase(Locale.ROOT));
        return until != null && System.currentTimeMillis() <= until;
    }

    public static boolean consumePullToRefresh(Category category) {
        if (category == null || category == Category.NONE) {
            return false;
        }
        String key = category.name();
        Long until = PTR_BYPASS_UNTIL_MS.get(key);
        if (until == null) {
            return false;
        }
        if (System.currentTimeMillis() <= until) {
            return true;
        }
        PTR_BYPASS_UNTIL_MS.remove(key, until);
        return false;
    }

    // ---- Targeted Mutation Invalidation ----

    public static void invalidateForMutation(String method, String url) {
        MutationScope scope = TidalHttpCachePolicy.analyzeMutation(method, url);
        if (!scope.invalidateCollection && !scope.invalidateHome && scope.entityToken == null) {
            return;
        }
        int removed = getHttpSwrStore().invalidateByScope(scope);
        if (removed > 0) {
            HTTP_INVALIDATIONS.addAndGet(removed);
        } else {
            HTTP_INVALIDATIONS.incrementAndGet();
        }
        DynamicPageRamCache.invalidateByToken(scope.entityToken, scope.invalidateHome);
        if (scope.entityToken != null) {
            PlaylistRamCache.invalidateByUuid(scope.entityToken);
        } else if (scope.invalidateCollection) {
            PlaylistRamCache.clearAll();
        }
    }

    // ---- Memory Pressure & Clearing ----

    public static void onTrimMemory(int level) {
        if (level >= 80 || level >= 15) { // TRIM_MEMORY_COMPLETE (80) / TRIM_MEMORY_RUNNING_CRITICAL (15)
            getHttpSwrStore().trimRam(0f);
            DynamicPageRamCache.trimRam(0f);
            PlaylistRamCache.trimRam(0f);
            CoverPaletteCache.trimRam(0f);
            AndroidBridge.evictTabs();
        } else if (level >= 40 || level >= 10) { // TRIM_MEMORY_BACKGROUND (40) / TRIM_MEMORY_RUNNING_LOW (10)
            getHttpSwrStore().trimRam(0.35f);
            DynamicPageRamCache.trimRam(0.35f);
            PlaylistRamCache.trimRam(0.35f);
            CoverPaletteCache.trimRam(0.40f);
            AndroidBridge.evictTabs();
        } else if (level >= 5 || level == 20) { // TRIM_MEMORY_RUNNING_MODERATE (5) / TRIM_MEMORY_UI_HIDDEN (20)
            getHttpSwrStore().trimRam(0.60f);
            DynamicPageRamCache.trimRam(0.60f);
            PlaylistRamCache.trimRam(0.60f);
            CoverPaletteCache.trimRam(0.60f);
        }
    }

    public static void onLowMemory() {
        getHttpSwrStore().trimRam(0f);
        DynamicPageRamCache.trimRam(0f);
        PlaylistRamCache.trimRam(0f);
        CoverPaletteCache.trimRam(0f);
        AndroidBridge.evictTabs();
    }

    public static void clearAll() {
        clearAll(null, null);
    }

    public static void clearAll(Object contextObj, Object activityObj) {
        if (contextObj != null && cacheRootDir == null) {
            init(contextObj);
        }
        getHttpSwrStore().clearAll();
        DynamicPageRamCache.clearAll();
        PlaylistRamCache.clearAll();
        CoverPaletteCache.clearAll();
        SyllableLyricsDiskCache.clearAll();
        PTR_BYPASS_UNTIL_MS.clear();
        if (activityObj != null) {
            AndroidBridge.evictTabs(activityObj);
        } else {
            AndroidBridge.evictTabs();
        }
        HTTP_HITS.set(0);
        HTTP_STALE_HITS.set(0);
        HTTP_MISSES.set(0);
        HTTP_INVALIDATIONS.set(0);
        RAM_OBJECT_HITS.set(0);
        RAM_OBJECT_MISSES.set(0);
        TAB_REUSE_HITS.set(0);
        PALETTE_HITS.set(0);
        PALETTE_MISSES.set(0);
        LYRICS_DISK_HITS.set(0);
    }

    /** Isolates Android Context/Activity/FragmentManager references from pure-JVM tests. */
    private static final class AndroidBridge {
        static void init(Object contextObj) {
            if (!(contextObj instanceof Context)) {
                return;
            }
            try {
                File dir = ((Context) contextObj).getCacheDir();
                setCacheRootDir(dir);
                applyBudgets();
            } catch (Throwable ignored) {
            }
        }

        static void evictTabs() {
            try {
                TabFragmentCacheController.evictInactiveTabsIfPossible();
            } catch (Throwable ignored) {
            }
        }

        static void evictTabs(Object activityObj) {
            if (activityObj instanceof Activity) {
                try {
                    TabFragmentCacheController.evictInactiveTabs((Activity) activityObj);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static String formatStatsSummary(boolean german) {
        long hHits = HTTP_HITS.get() + HTTP_STALE_HITS.get() + RAM_OBJECT_HITS.get();
        long hTotal = hHits + HTTP_MISSES.get() + RAM_OBJECT_MISSES.get();
        int hitPct = hTotal > 0 ? Math.round((hHits * 100f) / hTotal) : 0;

        long pHits = PALETTE_HITS.get();
        long pTotal = pHits + PALETTE_MISSES.get();
        int palPct = pTotal > 0 ? Math.round((pHits * 100f) / pTotal) : 0;

        long diskBytes = getHttpSwrStore().getDiskUsedBytes();
        String diskMb = String.format(Locale.US, "%.1f MB", diskBytes / (1024f * 1024f));
        long ramBytes = getHttpSwrStore().getRamUsedBytes();
        String ramMb = String.format(Locale.US, "%.1f MB", ramBytes / (1024f * 1024f));

        if (german) {
            return String.format(
                    Locale.US,
                    "Trefferquote Daten: %d%% (%d/%d) · Tab-Reuses: %d\n"
                            + "Paletten: %d%% (%d/%d) · Lyrics-Disk: %d\n"
                            + "RAM: %s (%d Seiten, %d Playlists) · Disk: %s",
                    hitPct, hHits, hTotal, TAB_REUSE_HITS.get(),
                    palPct, pHits, pTotal, LYRICS_DISK_HITS.get(),
                    ramMb, DynamicPageRamCache.getSize(), PlaylistRamCache.getSize(), diskMb
            );
        }
        return String.format(
                Locale.US,
                "Data hit rate: %d%% (%d/%d) · Tab reuses: %d\n"
                        + "Palettes: %d%% (%d/%d) · Lyrics disk: %d\n"
                        + "RAM: %s (%d pages, %d playlists) · Disk: %s",
                hitPct, hHits, hTotal, TAB_REUSE_HITS.get(),
                palPct, pHits, pTotal, LYRICS_DISK_HITS.get(),
                ramMb, DynamicPageRamCache.getSize(), PlaylistRamCache.getSize(), diskMb
        );
    }
}
