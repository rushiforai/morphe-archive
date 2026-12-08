package dev.materialtidal.extension.tidal.cache;

import android.app.ActivityManager;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;

import dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs;

/**
 * Runtime configuration and memory-class-aware budget scaling for MaterialTidal's
 * multi-tier dynamic caching system.
 *
 * <p>Default accessors are overridden at patch time by {@code DynamicCachePatch}
 * and can be overridden live at runtime via {@link PatchSettingsPrefs}.
 */
@SuppressWarnings("unused")
public final class DynamicCacheConfig {

    public static final int PROFILE_CONSERVATIVE = 0;
    public static final int PROFILE_BALANCED = 1;
    public static final int PROFILE_AGGRESSIVE = 2;

    private static volatile boolean callbacksRegistered;
    private static volatile int detectedMemoryClassMb = 256;

    /** Immutable per-device / per-profile cache budget snapshot. */
    public static final class CacheBudgets {
        public final long httpRamBytes;
        public final long httpDiskBytes;
        public final int parsedPageEntries;
        public final int parsedPlaylistEntries;
        public final int paletteRamEntries;
        public final int paletteDiskEntries;
        public final int lyricsDiskFiles;
        public final int coilMaxParallelism;

        public CacheBudgets(
                long httpRamBytes,
                long httpDiskBytes,
                int parsedPageEntries,
                int parsedPlaylistEntries,
                int paletteRamEntries,
                int paletteDiskEntries,
                int lyricsDiskFiles,
                int coilMaxParallelism
        ) {
            this.httpRamBytes = httpRamBytes;
            this.httpDiskBytes = httpDiskBytes;
            this.parsedPageEntries = parsedPageEntries;
            this.parsedPlaylistEntries = parsedPlaylistEntries;
            this.paletteRamEntries = paletteRamEntries;
            this.paletteDiskEntries = paletteDiskEntries;
            this.lyricsDiskFiles = lyricsDiskFiles;
            this.coilMaxParallelism = coilMaxParallelism;
        }
    }

    private DynamicCacheConfig() {
    }

    // ---- Patch-Overridden Build Defaults ----

    public static boolean isDynamicCacheInstalled() {
        return false;
    }

    public static boolean defaultDynamicCacheEnabled() {
        return true;
    }

    public static int defaultCacheProfile() {
        return PROFILE_BALANCED;
    }

    public static boolean defaultPagesAndPlaylistsCacheEnabled() {
        return true;
    }

    public static boolean defaultTabPreservationEnabled() {
        return true;
    }

    public static boolean defaultPaletteCacheEnabled() {
        return true;
    }

    public static boolean defaultImageCacheTuningEnabled() {
        return true;
    }

    public static boolean defaultLyricsDiskCacheEnabled() {
        return true;
    }

    // ---- Effective Live Getters ----

    public static boolean isDynamicCacheEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_CACHE_ENABLED,
                defaultDynamicCacheEnabled()
        );
    }

    public static int getCacheProfile() {
        int v = PatchSettingsPrefs.getInt(
                PatchSettingsPrefs.OPT_CACHE_PROFILE,
                defaultCacheProfile()
        );
        if (v < PROFILE_CONSERVATIVE || v > PROFILE_AGGRESSIVE) {
            return PROFILE_BALANCED;
        }
        return v;
    }

    public static boolean isPagesAndPlaylistsCacheEnabled() {
        return isDynamicCacheEnabled() && PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_CACHE_PAGES_PLAYLISTS,
                defaultPagesAndPlaylistsCacheEnabled()
        );
    }

    public static boolean isTabPreservationEnabled() {
        return isDynamicCacheEnabled() && PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_CACHE_TAB_PRESERVATION,
                defaultTabPreservationEnabled()
        );
    }

    public static boolean isPaletteCacheEnabled() {
        return isDynamicCacheEnabled() && PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_CACHE_PALETTE,
                defaultPaletteCacheEnabled()
        );
    }

    public static boolean isImageCacheTuningEnabled() {
        return isDynamicCacheEnabled() && PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_CACHE_IMAGE_TUNING,
                defaultImageCacheTuningEnabled()
        );
    }

    public static boolean isLyricsDiskCacheEnabled() {
        return isDynamicCacheEnabled() && PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_CACHE_LYRICS_DISK,
                defaultLyricsDiskCacheEnabled()
        );
    }

    // ---- Dynamic Budget Computation (Pure JVM) ----

    public static CacheBudgets computeBudgets(int memoryClassMb, int profile) {
        int clampedMem = Math.max(96, Math.min(1024, memoryClassMb));
        float memScale = Math.max(0.70f, Math.min(1.60f, clampedMem / 256f));
        float profileScale;
        switch (profile) {
            case PROFILE_CONSERVATIVE:
                profileScale = 0.60f;
                break;
            case PROFILE_AGGRESSIVE:
                profileScale = 1.50f;
                break;
            case PROFILE_BALANCED:
            default:
                profileScale = 1.00f;
                break;
        }
        float scale = memScale * profileScale;

        long httpRam = Math.max(4L * 1024L * 1024L,
                Math.min(20L * 1024L * 1024L, Math.round(8L * 1024L * 1024L * scale)));
        long httpDisk = profile == PROFILE_CONSERVATIVE
                ? 14L * 1024L * 1024L
                : (profile == PROFILE_AGGRESSIVE ? 40L * 1024L * 1024L : 25L * 1024L * 1024L);

        int pageEntries = clampInt(Math.round(24 * scale), 10, 48);
        int playlistEntries = clampInt(Math.round(20 * scale), 8, 40);
        int paletteRam = clampInt(Math.round(160 * scale), 64, 320);
        int paletteDisk = profile == PROFILE_CONSERVATIVE ? 250 : (profile == PROFILE_AGGRESSIVE ? 650 : 400);
        int lyricsDisk = profile == PROFILE_CONSERVATIVE ? 220 : (profile == PROFILE_AGGRESSIVE ? 600 : 400);

        int cores = Math.max(2, Runtime.getRuntime().availableProcessors());
        int coilParallelism = profile == PROFILE_CONSERVATIVE
                ? Math.min(4, cores)
                : (profile == PROFILE_AGGRESSIVE ? Math.min(8, Math.max(4, cores)) : Math.min(6, Math.max(4, cores)));

        return new CacheBudgets(
                httpRam,
                httpDisk,
                pageEntries,
                playlistEntries,
                paletteRam,
                paletteDisk,
                lyricsDisk,
                coilParallelism
        );
    }

    public static CacheBudgets getCurrentBudgets() {
        return computeBudgets(detectedMemoryClassMb, getCacheProfile());
    }

    public static double getTtlMultiplier() {
        switch (getCacheProfile()) {
            case PROFILE_CONSERVATIVE:
                return 0.5;
            case PROFILE_AGGRESSIVE:
                return 1.8;
            case PROFILE_BALANCED:
            default:
                return 1.0;
        }
    }

    public static int getDetectedMemoryClassMb() {
        return detectedMemoryClassMb;
    }

    public static void initFromContext(Object contextObj) {
        if (contextObj == null) {
            return;
        }
        AndroidBridge.init(contextObj);
    }

    /** Isolates Android {@link ActivityManager} / {@link ComponentCallbacks2} from JVM unit tests. */
    private static final class AndroidBridge {
        static void init(Object contextObj) {
            if (!(contextObj instanceof Context)) {
                return;
            }
            try {
                Context context = (Context) contextObj;
                Context appCtx = context.getApplicationContext();
                if (appCtx == null) {
                    appCtx = context;
                }
                ActivityManager am = (ActivityManager) appCtx.getSystemService(Context.ACTIVITY_SERVICE);
                if (am != null) {
                    int mc = am.getMemoryClass();
                    if (mc > 0) {
                        detectedMemoryClassMb = mc;
                    }
                }
                registerMemoryCallbacks(appCtx);
            } catch (Throwable ignored) {
            }
        }

        private static void registerMemoryCallbacks(Context appCtx) {
            if (callbacksRegistered || appCtx == null) {
                return;
            }
            synchronized (DynamicCacheConfig.class) {
                if (callbacksRegistered) {
                    return;
                }
                callbacksRegistered = true;
                appCtx.registerComponentCallbacks(new ComponentCallbacks2() {
                    @Override
                    public void onTrimMemory(int level) {
                        DynamicCacheRegistry.onTrimMemory(level);
                    }

                    @Override
                    public void onConfigurationChanged(Configuration newConfig) {
                    }

                    @Override
                    public void onLowMemory() {
                        DynamicCacheRegistry.onLowMemory();
                    }
                });
            }
        }
    }

    private static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
