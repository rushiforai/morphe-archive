/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPerformanceBoost.java
// Java / Android API 26+ / Runtime tuning for OkHttp concurrency, Glide disk cache, and AppCheck refresh silencing

package app.zaxor.extension.locket;

/**
 * Runtime performance tuning hooks backing the {@code iOS-smooth History & archive boost} patch.
 *
 * <p>All methods check {@link LocketPatchesSettings} so toggling the feature OFF or activating
 * master Pause cleanly restores Locket's stock Android defaults after restart.
 */
@SuppressWarnings("unused")
public final class LocketPerformanceBoost {

    public static final int STOCK_OKHTTP_MAX_REQUESTS = 64;
    public static final int BOOST_OKHTTP_MAX_REQUESTS = 128;
    public static final int BOOST_OKHTTP_MAX_REQUESTS_BYTE_SAFE = 127;

    public static final int STOCK_OKHTTP_MAX_REQUESTS_PER_HOST = 5;
    public static final int BOOST_OKHTTP_MAX_REQUESTS_PER_HOST = 24;

    public static final long STOCK_GLIDE_DISK_CACHE_BYTES = 262_144_000L; // 250 MiB
    public static final long BOOST_GLIDE_DISK_CACHE_BYTES = 805_306_368L; // 768 MiB
    public static final long MIN_COIL3_FREE_SPACE_BOOST_FLOOR_BYTES = 20_971_520L; // 20 MiB (2% of 1 GiB)

    private LocketPerformanceBoost() {
    }

    public static boolean isBoostActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.IOS_SMOOTH_HISTORY_BOOST);
    }

    /** Called by {@code okhttp3.Dispatcher.<init>()} to raise total concurrent HTTP requests. */
    public static int getOkHttpMaxRequests() {
        return resolveOkHttpMaxRequests(isBoostActive());
    }

    /** Byte-safe variant for R8-narrowed {@code okhttp3.Dispatcher} signed-byte fields on Native 2.5.0+. */
    public static int getOkHttpMaxRequestsByteSafe() {
        return resolveOkHttpMaxRequestsByteSafe(isBoostActive());
    }

    /** Called by {@code okhttp3.Dispatcher.<init>()} to unlock parallel CDN image downloads per host. */
    public static int getOkHttpMaxRequestsPerHost() {
        return resolveOkHttpMaxRequestsPerHost(isBoostActive());
    }

    /** Called by Glide's {@code InternalCacheDiskCacheFactory.<init>(Context)} to expand persistent photo cache. */
    public static long getGlideDiskCacheBytes() {
        return resolveGlideDiskCacheBytes(isBoostActive());
    }

    /**
     * Lifts Coil 3's {@code 2%} free-disk-space clamp ({@code RangesKt.coerceIn(0.02 * free, 10 MiB, max)})
     * up to {@code min(768 MiB, 20% free space)} when boost is active, while returning {@code stockCoercedBytes}
     * untouched when boost is disabled or free storage is critically low.
     */
    public static long resolveCoil3DiskCacheBytes(long stockCoercedBytes) {
        if (!isBoostActive() || stockCoercedBytes <= MIN_COIL3_FREE_SPACE_BOOST_FLOOR_BYTES) {
            return stockCoercedBytes;
        }
        long tenX = stockCoercedBytes > (Long.MAX_VALUE / 10L)
                ? BOOST_GLIDE_DISK_CACHE_BYTES
                : (stockCoercedBytes * 10L);
        return Math.max(stockCoercedBytes, Math.min(BOOST_GLIDE_DISK_CACHE_BYTES, tenX));
    }

    /** Stops futile 10-second Play Integrity / App Check retry loops on re-signed APKs. */
    public static boolean shouldSilenceAppCheckAutoRefresh() {
        return isBoostActive();
    }

    /** Zero-local-register filter for {@code setTokenAutoRefreshEnabled(String, boolean)}. */
    public static boolean filterAppCheckAutoRefresh(boolean requested) {
        return !isBoostActive() && requested;
    }

    public static int resolveOkHttpMaxRequests(boolean boostActive) {
        return boostActive ? BOOST_OKHTTP_MAX_REQUESTS : STOCK_OKHTTP_MAX_REQUESTS;
    }

    public static int resolveOkHttpMaxRequestsByteSafe(boolean boostActive) {
        return boostActive ? BOOST_OKHTTP_MAX_REQUESTS_BYTE_SAFE : STOCK_OKHTTP_MAX_REQUESTS;
    }

    public static int resolveOkHttpMaxRequestsPerHost(boolean boostActive) {
        return boostActive ? BOOST_OKHTTP_MAX_REQUESTS_PER_HOST : STOCK_OKHTTP_MAX_REQUESTS_PER_HOST;
    }

    public static long resolveGlideDiskCacheBytes(boolean boostActive) {
        return boostActive ? BOOST_GLIDE_DISK_CACHE_BYTES : STOCK_GLIDE_DISK_CACHE_BYTES;
    }
}
