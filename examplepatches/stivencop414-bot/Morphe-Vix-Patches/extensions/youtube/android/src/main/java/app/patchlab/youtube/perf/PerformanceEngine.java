package app.patchlab.youtube.perf;

import android.app.ActivityManager;
import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Debug;
import android.util.Log;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.patchlab.settings.PatchLabPrefs;
import app.patchlab.youtube.downloads.DownloadsEngine;
import app.patchlab.youtube.feed.SmartFeedEngine;
import app.patchlab.youtube.ryd.RydEngine;

/**
 * PatchLab Performance Engine v2:
 * - Centralized profiles: battery, balanced (default), performance, custom
 * - Adaptive Memory Optimization:
 *     * Scales Glide memory cache & bitmap pool dynamically using profile + device RAM class
 *     * Trims PatchLab & registered Application ComponentCallbacks2 caches (including Glide/Litho)
 *       on trimMemory events and via manual "Optimize memory now" action
 *     * Cleans orphaned download temporary files (>6h old) at startup in the background
 * - CPU & Battery Optimization:
 *     * Tunes Cronet network thread priority per profile
 *     * Optionally skips YouTube's per-request Cronet RequestFinishedInfo telemetry listener
 * - Network Optimization:
 *     * Configurable QUIC/HTTP3 toggle
 *     * Filters ad & telemetry QUIC preconnect hints (including s.youtube.com, doubleclick, csi, etc.)
 *       using cached reflection (zero repeated lookups)
 *     * Upgrades Cronet's HTTP_CACHE_DISK_NO_HTTP (2, 0L) to HTTP_CACHE_DISK (3, 8-32 MB) so
 *       thumbnails, icons & metadata benefit from disk caching with fewer redundant transfers
 * - Smart Buffer:
 *     * Adaptive ExoPlayer LoadControl min/max/playback/rebuffer budgets split by Wi-Fi vs Mobile
 *       and tuned per performance profile (faster startup in Performance mode)
 */
public final class PerformanceEngine {
    private static final String TAG = "PatchLab-Perf";
    private static final long STALE_TMP_AGE_MS = 6L * 60L * 60L * 1000L; // 6 hours

    private static volatile boolean initialized = false;
    private static volatile Context appContext;
    private static volatile boolean isWifiActive = true;
    private static volatile boolean isMeteredNetwork = false;
    private static volatile String activeConnectionType = "wifi";
    private static volatile int memoryClassMb = 256;
    private static volatile boolean lowRamDevice = false;

    private static final AtomicInteger TRIM_EVENTS_HANDLED = new AtomicInteger(0);
    private static final AtomicInteger BLOCKED_QUIC_HINTS = new AtomicInteger(0);
    private static final AtomicInteger TELEMETRY_LISTENERS_SKIPPED = new AtomicInteger(0);
    private static volatile int activeHttpDiskCacheMb = 0;

    private static final AtomicBoolean MANUAL_TRIM_IN_PROGRESS = new AtomicBoolean(false);

    // Cached Cronet reflection methods (zero repeated lookups in hot init loops)
    private static volatile Class<?> cachedQuicBuilderClass;
    private static volatile Method cachedAddQuicHintMethod;
    private static volatile Class<?> cachedCacheBuilderClass;
    private static volatile Method cachedEnableHttpCacheMethod;
    private static volatile Class<?> cachedListenerEngineClass;
    private static volatile Method cachedAddRequestFinishedListenerMethod;

    private PerformanceEngine() {}

    public static void init(Context ctx) {
        if (ctx == null || initialized) return;
        initialized = true;
        Context app = ctx.getApplicationContext();
        if (app == null) app = ctx;
        appContext = app;
        PatchLabPrefs.init(app);
        detectMemoryClass(app);
        registerMemoryTrimCallback(app);
        registerNetworkCallback(app);
        cleanupStaleTempFilesAsync(app);
        Log.i(TAG, "PerformanceEngine v2 initialized | profile=" + PatchLabPrefs.getPerfProfile()
                + " net=" + activeConnectionType
                + " ramClass=" + memoryClassMb + "MB lowRam=" + lowRamDevice);
    }

    private static void detectMemoryClass(Context app) {
        try {
            ActivityManager am = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                memoryClassMb = Math.max(64, am.getMemoryClass());
                lowRamDevice = am.isLowRamDevice();
            }
        } catch (Throwable ignored) {}
    }

    // ---- Profile resolution ----

    public static void applyProfile(String profile) {
        if (profile == null) profile = "balanced";
        PatchLabPrefs.setString("perf_profile", profile);
        switch (profile) {
            case "battery":
                PatchLabPrefs.setEnabled("perf_memory_opt", true);
                PatchLabPrefs.setEnabled("perf_cpu_battery_opt", true);
                PatchLabPrefs.setEnabled("perf_network_opt", true);
                PatchLabPrefs.setEnabled("perf_quic_enabled", true);
                PatchLabPrefs.setEnabled("perf_http_cache", true);
                PatchLabPrefs.setEnabled("perf_smart_buffer", true);
                PatchLabPrefs.setFloat("perf_glide_scale", 0.45f);
                PatchLabPrefs.setInt("buf_wifi_min_ms", 12000);
                PatchLabPrefs.setInt("buf_wifi_max_ms", 35000);
                PatchLabPrefs.setInt("buf_mobile_min_ms", 8000);
                PatchLabPrefs.setInt("buf_mobile_max_ms", 20000);
                break;
            case "performance":
                PatchLabPrefs.setEnabled("perf_memory_opt", true);
                PatchLabPrefs.setEnabled("perf_cpu_battery_opt", true);
                PatchLabPrefs.setEnabled("perf_network_opt", true);
                PatchLabPrefs.setEnabled("perf_quic_enabled", true);
                PatchLabPrefs.setEnabled("perf_http_cache", true);
                PatchLabPrefs.setEnabled("perf_smart_buffer", true);
                PatchLabPrefs.setFloat("perf_glide_scale", 0.85f);
                PatchLabPrefs.setInt("buf_wifi_min_ms", 25000);
                PatchLabPrefs.setInt("buf_wifi_max_ms", 65000);
                PatchLabPrefs.setInt("buf_mobile_min_ms", 15000);
                PatchLabPrefs.setInt("buf_mobile_max_ms", 40000);
                break;
            case "balanced":
            default:
                PatchLabPrefs.setEnabled("perf_memory_opt", true);
                PatchLabPrefs.setEnabled("perf_cpu_battery_opt", true);
                PatchLabPrefs.setEnabled("perf_network_opt", true);
                PatchLabPrefs.setEnabled("perf_quic_enabled", true);
                PatchLabPrefs.setEnabled("perf_http_cache", true);
                PatchLabPrefs.setEnabled("perf_smart_buffer", true);
                PatchLabPrefs.setFloat("perf_glide_scale", 0.60f);
                PatchLabPrefs.setInt("buf_wifi_min_ms", 18000);
                PatchLabPrefs.setInt("buf_wifi_max_ms", 50000);
                PatchLabPrefs.setInt("buf_mobile_min_ms", 12000);
                PatchLabPrefs.setInt("buf_mobile_max_ms", 30000);
                break;
        }
    }

    // ---- 1. Adaptive Memory Optimization ----

    public static float scaleGlideMemoryScreens(float originalScreens) {
        if (!PatchLabPrefs.isPerfMemoryEnabled() || originalScreens <= 0f) {
            return originalScreens;
        }
        float scale = getGlideScaleFactor();
        if (lowRamDevice || memoryClassMb <= 192) {
            scale *= 0.80f;
        }
        float scaled = originalScreens * scale;
        return Math.max(0.35f, scaled);
    }

    private static float getGlideScaleFactor() {
        String p = PatchLabPrefs.getPerfProfile();
        if ("battery".equals(p)) return 0.45f;
        if ("performance".equals(p)) return 0.85f;
        if ("custom".equals(p)) {
            float c = PatchLabPrefs.getFloat("perf_glide_scale", 0.60f);
            return Math.max(0.25f, Math.min(1.0f, c));
        }
        return 0.60f;
    }

    private static void registerMemoryTrimCallback(Context app) {
        try {
            app.registerComponentCallbacks(new ComponentCallbacks2() {
                @Override
                public void onTrimMemory(int level) {
                    if (MANUAL_TRIM_IN_PROGRESS.get()) return;
                    if (!PatchLabPrefs.isPerfMemoryEnabled()) return;
                    if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW
                            || level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
                        int count = TRIM_EVENTS_HANDLED.incrementAndGet();
                        trimPatchLabCaches();
                        Log.i(TAG, "Trimmed PatchLab caches on trimMemory level=" + level
                                + " (count=" + count + ")");
                    }
                }
                @Override public void onConfigurationChanged(Configuration newConfig) {}
                @Override public void onLowMemory() {
                    if (MANUAL_TRIM_IN_PROGRESS.get()) return;
                    TRIM_EVENTS_HANDLED.incrementAndGet();
                    trimPatchLabCaches();
                }
            });
        } catch (Throwable ignored) {}
    }

    private static void trimPatchLabCaches() {
        try { DownloadsEngine.clearCache(); } catch (Throwable ignored) {}
        try { SmartFeedEngine.clearSeenCards(); } catch (Throwable ignored) {}
        try { RydEngine.trimMemoryCache(); } catch (Throwable ignored) {}
    }

    /**
     * Triggered from PatchLab Menu ("Optimizar memoria ahora"):
     * Clears PatchLab runtime caches, prunes idle temporary download files, dispatches a gentle
     * foreground TRIM_MEMORY_RUNNING_LOW signal to YouTube's registered Application ComponentCallbacks2
     * (Glide bitmap pools, Litho caches, etc.), and returns a concise user-facing summary.
     */
    public static String optimizeMemoryNow(Context ctx) {
        Context app = ctx != null ? ctx.getApplicationContext() : appContext;
        if (app == null) app = ctx;

        Runtime rt = Runtime.getRuntime();
        long beforeUsedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        long beforeNativeMb = Debug.getNativeHeapAllocatedSize() / (1024L * 1024L);

        trimPatchLabCaches();
        long freedTmpBytes = 0L;
        if (app != null && DownloadsEngine.getActiveCount() == 0 && DownloadsEngine.getPausedCount() == 0) {
            freedTmpBytes = purgeTempDir(app, 0L);
        }

        // Safely notify Application-registered caches (Glide, Litho, etc.) without re-entering ours
        if (app instanceof Application && MANUAL_TRIM_IN_PROGRESS.compareAndSet(false, true)) {
            try {
                ((Application) app).onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW);
            } catch (Throwable ignored) {
            } finally {
                MANUAL_TRIM_IN_PROGRESS.set(false);
            }
        }
        TRIM_EVENTS_HANDLED.incrementAndGet();

        long afterUsedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        long afterNativeMb = Debug.getNativeHeapAllocatedSize() / (1024L * 1024L);
        long deltaMb = Math.max(0L, (beforeUsedMb - afterUsedMb) + (beforeNativeMb - afterNativeMb));

        StringBuilder sb = new StringBuilder();
        sb.append(PatchLabPrefs.tr("Memoria optimizada · JVM ", "Memory optimized · JVM "))
                .append(afterUsedMb).append(" MB");
        if (deltaMb > 0L) sb.append(" (-").append(deltaMb).append(" MB)");
        if (freedTmpBytes >= 1024L) {
            sb.append(" · tmp -").append(DownloadsEngine.formatSize(freedTmpBytes));
        }
        Log.i(TAG, "Manual memory optimization: " + sb.toString());
        return sb.toString();
    }

    private static void cleanupStaleTempFilesAsync(final Context app) {
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    long freed = purgeTempDir(app, STALE_TMP_AGE_MS);
                    if (freed > 0L) {
                        Log.i(TAG, "Cleaned stale download temps: " + DownloadsEngine.formatSize(freed));
                    }
                } catch (Throwable ignored) {}
            }
        }, "PatchLab-TmpClean");
        t.setDaemon(true);
        t.start();
    }

    private static long purgeTempDir(Context app, long minAgeMs) {
        long freed = 0L;
        try {
            File tmpDir = new File(app.getCacheDir(), "patchlab_dl_tmp");
            if (!tmpDir.isDirectory()) return 0L;
            File[] files = tmpDir.listFiles();
            if (files == null) return 0L;
            long cutoff = minAgeMs > 0L ? (System.currentTimeMillis() - minAgeMs) : Long.MAX_VALUE;
            for (File f : files) {
                if (f != null && f.isFile() && f.lastModified() <= cutoff) {
                    long len = f.length();
                    if (f.delete()) freed += len;
                }
            }
        } catch (Throwable ignored) {}
        return freed;
    }

    // ---- 2. CPU & Battery Optimization ----

    public static int adjustCronetThreadPriority(int originalPriority) {
        if (!PatchLabPrefs.isPerfCpuBatteryEnabled()) return originalPriority;
        String profile = PatchLabPrefs.getPerfProfile();
        if ("battery".equals(profile)) {
            // Keep network I/O responsive; never demote Cronet into background priority (+6/+10)
            // which can starve ExoPlayer chunk reads during heavy video decoding.
            return Math.min(2, Math.max(originalPriority, 0));
        }
        if ("performance".equals(profile)) {
            return Math.max(-4, Math.min(originalPriority, -2));
        }
        return originalPriority;
    }

    public static boolean shouldSkipPrimesSidecar() {
        return PatchLabPrefs.isPerfCpuBatteryEnabled();
    }

    /**
     * Safe replacement for CronetEngine.addRequestFinishedListener(RequestFinishedInfo$Listener).
     * When CPU & Battery optimization is enabled, skips registering YouTube's per-request
     * network telemetry listener to reduce GC churn and background executor wakeups.
     */
    public static void maybeAddRequestFinishedListener(Object engine, Object listener) {
        if (engine == null || listener == null) return;
        if (PatchLabPrefs.isPerfCpuBatteryEnabled()) {
            TELEMETRY_LISTENERS_SKIPPED.incrementAndGet();
            Log.i(TAG, "Skipped Cronet per-request telemetry listener (CPU/battery opt)");
            return;
        }
        try {
            Class<?> cls = engine.getClass();
            Method m = (cls == cachedListenerEngineClass) ? cachedAddRequestFinishedListenerMethod : null;
            if (m == null) {
                for (Method candidate : cls.getMethods()) {
                    if ("addRequestFinishedListener".equals(candidate.getName()) && candidate.getParameterTypes().length == 1) {
                        m = candidate;
                        cachedListenerEngineClass = cls;
                        cachedAddRequestFinishedListenerMethod = m;
                        break;
                    }
                }
            }
            if (m != null) {
                m.invoke(engine, listener);
            }
        } catch (Throwable t) {
            Log.w(TAG, "maybeAddRequestFinishedListener fallback failed: " + t.getMessage());
        }
    }

    // ---- 3. Network Optimization (Cronet QUIC, Disk HTTP Cache, Ad/Telemetry Hint Filtering) ----

    public static boolean shouldEnableQuic(boolean original) {
        if (!PatchLabPrefs.isPerfNetworkEnabled()) return original;
        return PatchLabPrefs.isPerfQuicEnabled();
    }

    public static boolean shouldAllowQuicHint(String host) {
        if (!PatchLabPrefs.isPerfNetworkEnabled()) return true;
        if (host == null || host.isEmpty()) return false;
        String h = host.toLowerCase(Locale.US);
        boolean blocked = h.contains("doubleclick.net")
                || h.contains("googleadservices.com")
                || h.contains("googlesyndication.com")
                || h.contains("adservice.google.")
                || h.contains("google-analytics.com")
                || h.contains("fundingchoicesmessages.google.com")
                || h.contains("app-measurement.com")
                || h.contains("firebaselogging")
                || h.contains("crashlytics")
                || h.equals("csi.gstatic.com")
                || h.equals("s.youtube.com")
                || h.equals("ads.youtube.com")
                || h.equals("ad.youtube.com")
                || h.equals("myphonenumbers-pa.googleapis.com");
        if (blocked) {
            BLOCKED_QUIC_HINTS.incrementAndGet();
            return false;
        }
        return true;
    }

    /**
     * Safe cached-reflection replacement for ExperimentalCronetEngine$Builder.addQuicHint(String, int, int).
     */
    public static void maybeAddQuicHint(Object builder, String host, int port, int alternatePort) {
        if (builder == null || !shouldAllowQuicHint(host)) return;
        try {
            Class<?> cls = builder.getClass();
            Method m = (cls == cachedQuicBuilderClass) ? cachedAddQuicHintMethod : null;
            if (m == null) {
                m = cls.getMethod("addQuicHint", String.class, int.class, int.class);
                cachedQuicBuilderClass = cls;
                cachedAddQuicHintMethod = m;
            }
            m.invoke(builder, host, Integer.valueOf(port), Integer.valueOf(alternatePort));
        } catch (Throwable t) {
            Log.w(TAG, "maybeAddQuicHint skipped: " + t.getMessage());
        }
    }

    public static Object maybeAddQuicHintReturn(Object builder, String host, int port, int alternatePort) {
        maybeAddQuicHint(builder, host, port, alternatePort);
        return builder;
    }

    /**
     * Safe pass-through for ExperimentalCronetEngine$Builder.enableHttpCache(int cacheMode, long maxSize).
     * Keeps YouTube's native HTTP_CACHE_DISK_NO_HTTP (2, 0L) intact so QUIC/0-RTT server properties
     * persist on disk WITHOUT forcing HTTP_CACHE_DISK (3) onto shared /videoplayback GET streams,
     * which can cause Chromium HttpCache::Transaction entry-lock stalls on range requests & seeks.
     */
    public static void maybeEnableHttpCache(Object builder, int mode, long maxSize) {
        if (builder == null) return;
        try {
            Class<?> cls = builder.getClass();
            Method m = (cls == cachedCacheBuilderClass) ? cachedEnableHttpCacheMethod : null;
            if (m == null) {
                m = cls.getMethod("enableHttpCache", int.class, long.class);
                cachedCacheBuilderClass = cls;
                cachedEnableHttpCacheMethod = m;
            }
            if (mode == 2 && PatchLabPrefs.isPerfNetworkEnabled() && PatchLabPrefs.isPerfHttpCacheEnabled()) {
                activeHttpDiskCacheMb = 0;
                Log.i(TAG, "Preserved Cronet HTTP_CACHE_DISK_NO_HTTP (QUIC/0-RTT safe for videoplayback)");
            }
            m.invoke(builder, Integer.valueOf(mode), Long.valueOf(maxSize));
        } catch (Throwable t) {
            Log.w(TAG, "maybeEnableHttpCache skipped: " + t.getMessage());
        }
    }

    public static Object maybeEnableHttpCacheReturn(Object builder, int mode, long maxSize) {
        maybeEnableHttpCache(builder, mode, maxSize);
        return builder;
    }

    // ---- 4. Smart Buffer (ExoPlayer DefaultLoadControl adaptive budgets) ----

    public static int adjustMinBufferMs(int originalMs) {
        if (!PatchLabPrefs.isSmartBufferEnabled() || originalMs <= 0) return originalMs;
        // Never inflate tiny/specialized LoadControls (e.g. Shorts/prefetch <= 2500ms)
        if (originalMs <= 2500) return originalMs;
        int target = isWifiActive
                ? PatchLabPrefs.getInt("buf_wifi_min_ms", 18000)
                : PatchLabPrefs.getInt("buf_mobile_min_ms", 12000);
        return Math.max(2500, Math.min(30000, target));
    }

    public static int adjustMaxBufferMs(int originalMs, int minBufferMs) {
        if (!PatchLabPrefs.isSmartBufferEnabled() || originalMs <= 0) return originalMs;
        if (originalMs <= 5000) return Math.max(minBufferMs, originalMs);
        int target = isWifiActive
                ? PatchLabPrefs.getInt("buf_wifi_max_ms", 50000)
                : PatchLabPrefs.getInt("buf_mobile_max_ms", 30000);
        return Math.max(minBufferMs, Math.min(75000, target));
    }

    public static int adjustPlaybackBufferMs(int originalMs, int minBufferMs) {
        if (!PatchLabPrefs.isSmartBufferEnabled() || originalMs <= 0) return originalMs;
        String p = PatchLabPrefs.getPerfProfile();
        int target;
        if ("performance".equals(p)) {
            target = isWifiActive ? 1000 : 1500;
        } else if ("battery".equals(p)) {
            target = isWifiActive ? 1800 : 2500;
        } else {
            target = isWifiActive ? 1500 : 2000;
        }
        return Math.max(500, Math.min(minBufferMs, Math.min(originalMs, target)));
    }

    public static int adjustRebufferMs(int originalMs, int minBufferMs) {
        if (!PatchLabPrefs.isSmartBufferEnabled() || originalMs <= 0) return originalMs;
        String p = PatchLabPrefs.getPerfProfile();
        int target;
        if ("performance".equals(p)) {
            target = isWifiActive ? 1800 : 2800;
        } else if ("battery".equals(p)) {
            target = isWifiActive ? 2500 : 3500;
        } else {
            target = isWifiActive ? 2200 : 3200;
        }
        // Never require more rebuffer than YouTube's original LoadControl threshold
        return Math.max(1000, Math.min(minBufferMs, Math.min(originalMs, target)));
    }

    // ---- Telemetry & Connectivity Monitoring ----

    public static int getTrimEventsHandled() { return TRIM_EVENTS_HANDLED.get(); }
    public static int getBlockedQuicHints() { return BLOCKED_QUIC_HINTS.get(); }
    public static int getTelemetryListenersSkipped() { return TELEMETRY_LISTENERS_SKIPPED.get(); }
    public static int getActiveHttpDiskCacheMb() { return activeHttpDiskCacheMb; }
    public static int getMemoryClassMb() { return memoryClassMb; }
    public static boolean isLowRamDevice() { return lowRamDevice; }
    public static boolean isWifi() { return isWifiActive; }
    public static boolean isMetered() { return isMeteredNetwork; }
    public static String getConnectionLabel() {
        String t = activeConnectionType;
        if ("offline".equals(t)) return PatchLabPrefs.tr("Sin conexión", "Offline");
        if ("wifi".equals(t)) return "Wi-Fi";
        if ("cellular".equals(t)) return PatchLabPrefs.tr("Datos móviles", "Mobile data");
        if ("ethernet".equals(t)) return "Ethernet";
        return PatchLabPrefs.tr("Red activa", "Active network");
    }

    public static String getLiveStatusSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(getConnectionLabel());
        sb.append(" · RAM ").append(memoryClassMb).append("MB");
        if (activeHttpDiskCacheMb > 0) {
            sb.append(" · ").append(PatchLabPrefs.tr("Caché ", "Cache ")).append(activeHttpDiskCacheMb).append("MB");
        }
        int q = BLOCKED_QUIC_HINTS.get();
        if (q > 0) sb.append(" · -").append(q).append(" QUIC ads");
        return sb.toString();
    }

    private static void registerNetworkCallback(Context app) {
        try {
            final ConnectivityManager cm =
                    (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            updateNetworkState(cm, cm.getActiveNetwork());
            cm.registerNetworkCallback(new NetworkRequest.Builder().build(),
                    new ConnectivityManager.NetworkCallback() {
                        @Override
                        public void onAvailable(Network network) {
                            updateNetworkState(cm, network);
                        }
                        @Override
                        public void onCapabilitiesChanged(Network network, NetworkCapabilities caps) {
                            updateCaps(caps);
                        }
                        @Override
                        public void onLost(Network network) {
                            updateNetworkState(cm, cm.getActiveNetwork());
                        }
                    });
        } catch (Throwable ignored) {}
    }

    private static void updateNetworkState(ConnectivityManager cm, Network net) {
        try {
            if (net == null) {
                activeConnectionType = "offline";
                return;
            }
            updateCaps(cm.getNetworkCapabilities(net));
        } catch (Throwable ignored) {}
    }

    private static void updateCaps(NetworkCapabilities caps) {
        if (caps == null) return;
        boolean wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
        isWifiActive = wifi;
        isMeteredNetwork = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            activeConnectionType = "wifi";
        } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            activeConnectionType = "cellular";
        } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            activeConnectionType = "ethernet";
        } else {
            activeConnectionType = "active";
        }
    }
}
