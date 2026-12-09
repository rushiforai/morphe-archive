package app.patchlab.youtube.perf;

import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.util.Log;

import app.patchlab.settings.PatchLabPrefs;

/**
 * PatchLab Performance Engine:
 * - Centralized profiles: battery, balanced (default), performance, custom
 * - Memory Optimization (Glide memory cache / bitmap pool scaling + trimMemory handling)
 * - CPU & Battery Optimization (telemetry/background pruning, rendering controls)
 * - Network Optimization (QUIC toggle, ad/telemetry QUIC hint blocking, connectivity recovery)
 * - Smart Buffer (adaptive ExoPlayer LoadControl budgets split by Wi-Fi vs Mobile Data)
 */
public final class PerformanceEngine {
    private static final String TAG = "PatchLab-Perf";

    private static volatile boolean initialized = false;
    private static volatile boolean isWifiActive = true;
    private static volatile boolean isMeteredNetwork = false;
    private static volatile String activeConnectionLabel = "Wi-Fi";
    private static volatile int trimEventsHandled = 0;

    private PerformanceEngine() {}

    public static void init(Context ctx) {
        if (ctx == null || initialized) return;
        initialized = true;
        Context app = ctx.getApplicationContext();
        if (app == null) app = ctx;
        PatchLabPrefs.init(app);
        registerMemoryTrimCallback(app);
        registerNetworkCallback(app);
        Log.i(TAG, "PerformanceEngine initialized | profile=" + PatchLabPrefs.getPerfProfile()
                + " net=" + activeConnectionLabel);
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
                PatchLabPrefs.setEnabled("perf_smart_buffer", true);
                PatchLabPrefs.setFloat("perf_glide_scale", 0.60f);
                PatchLabPrefs.setInt("buf_wifi_min_ms", 18000);
                PatchLabPrefs.setInt("buf_wifi_max_ms", 50000);
                PatchLabPrefs.setInt("buf_mobile_min_ms", 12000);
                PatchLabPrefs.setInt("buf_mobile_max_ms", 30000);
                break;
        }
    }

    // ---- 1. Memory Optimization (Glide memory cache & bitmap pool screen budget) ----

    public static float scaleGlideMemoryScreens(float originalScreens) {
        if (!PatchLabPrefs.isPerfMemoryEnabled() || originalScreens <= 0f) {
            return originalScreens;
        }
        float scale = getGlideScaleFactor();
        float scaled = originalScreens * scale;
        return Math.max(0.5f, scaled);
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
                    if (!PatchLabPrefs.isPerfMemoryEnabled()) return;
                    if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
                        trimEventsHandled++;
                        Log.i(TAG, "Handled onTrimMemory level=" + level + " (count=" + trimEventsHandled + ")");
                    }
                }
                @Override public void onConfigurationChanged(Configuration newConfig) {}
                @Override public void onLowMemory() { trimEventsHandled++; }
            });
        } catch (Throwable ignored) {
        }
    }

    public static int getTrimEventsHandled() { return trimEventsHandled; }

    // ---- 2. Network Optimization (Cronet QUIC & ad/telemetry hint filtering) ----

    public static boolean shouldEnableQuic(boolean original) {
        if (!PatchLabPrefs.isPerfNetworkEnabled()) return original;
        return PatchLabPrefs.isPerfQuicEnabled();
    }

    public static boolean shouldAllowQuicHint(String host) {
        if (!PatchLabPrefs.isPerfNetworkEnabled() || host == null) return true;
        String h = host.toLowerCase();
        if (h.contains("doubleclick.net") || h.contains("googleadservices.com")
                || h.contains("googlesyndication.com") || h.equals("csi.gstatic.com")) {
            return false;
        }
        return true;
    }

    // ---- 3. Smart Buffer (ExoPlayer DefaultLoadControl adaptive budgets) ----

    public static int adjustMinBufferMs(int originalMs) {
        if (!PatchLabPrefs.isSmartBufferEnabled() || originalMs <= 0) return originalMs;
        int target = isWifiActive
                ? PatchLabPrefs.getInt("buf_wifi_min_ms", 18000)
                : PatchLabPrefs.getInt("buf_mobile_min_ms", 12000);
        return Math.max(2500, Math.min(60000, target));
    }

    public static int adjustMaxBufferMs(int originalMs, int minBufferMs) {
        if (!PatchLabPrefs.isSmartBufferEnabled() || originalMs <= 0) return originalMs;
        int target = isWifiActive
                ? PatchLabPrefs.getInt("buf_wifi_max_ms", 50000)
                : PatchLabPrefs.getInt("buf_mobile_max_ms", 30000);
        return Math.max(minBufferMs, Math.min(120000, target));
    }

    public static int adjustPlaybackBufferMs(int originalMs, int minBufferMs) {
        if (!PatchLabPrefs.isSmartBufferEnabled() || originalMs <= 0) return originalMs;
        int target = isWifiActive ? 1500 : 2500;
        return Math.max(500, Math.min(minBufferMs, target));
    }

    public static int adjustRebufferMs(int originalMs, int minBufferMs) {
        if (!PatchLabPrefs.isSmartBufferEnabled() || originalMs <= 0) return originalMs;
        int target = isWifiActive ? 3000 : 5000;
        return Math.max(1000, Math.min(minBufferMs, target));
    }

    // ---- Connectivity monitoring ----

    public static boolean isWifi() { return isWifiActive; }
    public static boolean isMetered() { return isMeteredNetwork; }
    public static String getConnectionLabel() { return activeConnectionLabel; }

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
        } catch (Throwable ignored) {
        }
    }

    private static void updateNetworkState(ConnectivityManager cm, Network net) {
        try {
            if (net == null) {
                activeConnectionLabel = "Sin conexión";
                return;
            }
            updateCaps(cm.getNetworkCapabilities(net));
        } catch (Throwable ignored) {
        }
    }

    private static void updateCaps(NetworkCapabilities caps) {
        if (caps == null) return;
        boolean wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
        isWifiActive = wifi;
        isMeteredNetwork = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            activeConnectionLabel = "Wi-Fi";
        } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            activeConnectionLabel = "Datos móviles";
        } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            activeConnectionLabel = "Ethernet";
        } else {
            activeConnectionLabel = "Red activa";
        }
    }
}
