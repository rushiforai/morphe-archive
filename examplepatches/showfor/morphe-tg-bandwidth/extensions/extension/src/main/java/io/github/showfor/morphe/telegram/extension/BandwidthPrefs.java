package io.github.showfor.morphe.telegram.extension;

import android.content.Context;
import android.content.SharedPreferences;

public final class BandwidthPrefs {
    public static final int MODE_SAVER = 0;
    public static final int MODE_DEFAULT = 1;
    public static final int MODE_BOOST = 2;

    public static final int HUD_OFF = 0;
    public static final int HUD_AUTO_FADE = 1;
    public static final int HUD_ALWAYS_ON = 2;

    private static final String PREF_NAME = "morphe_tg_bandwidth_v1";

    private static final String KEY_MASTER_ENABLED = "master_enabled";
    private static final String KEY_APPLY_ALL_FILES = "apply_all_files";
    private static final String KEY_STOP_ON_PAUSE = "stop_on_pause";
    private static final String KEY_STOP_ON_EXIT = "stop_on_exit";
    private static final String KEY_STARTUP_BURST_SEC = "startup_burst_sec";
    private static final String KEY_HUD_MODE = "hud_mode";
    private static final String KEY_HUD_POS_X = "hud_pos_x";
    private static final String KEY_HUD_POS_Y = "hud_pos_y";
    private static final String KEY_MAX_PRELOAD_MB = "max_preload_mb";

    private static final String KEY_CELL_MODE = "cell_mode";
    private static final String KEY_CELL_SPEED_KBPS = "cell_speed_kbps";
    private static final String KEY_CELL_BUFFER_SEC = "cell_buffer_sec";

    private static final String KEY_WIFI_MODE = "wifi_mode";
    private static final String KEY_WIFI_SPEED_KBPS = "wifi_speed_kbps";
    private static final String KEY_WIFI_BUFFER_SEC = "wifi_buffer_sec";

    private static volatile SharedPreferences prefs;

    // Volatile mirrors for lock-free hot-path reads
    private static volatile boolean masterEnabled = true;
    private static volatile boolean applyToAllFiles = false;
    private static volatile boolean stopOnPause = true;
    private static volatile boolean stopOnExit = true;
    private static volatile int startupBurstSec = 10; // Pure time-based full-speed burst (default 10s, NO MB cap)
    private static volatile int hudMode = HUD_AUTO_FADE;
    private static volatile float hudPosX = -1f; // -1 = default top-center
    private static volatile float hudPosY = -1f;
    private static volatile int maxPreloadAheadMb = 8;

    private static volatile int cellMode = MODE_SAVER;
    private static volatile int cellSpeedKbps = 0; // 0 = unlimited full-speed (1MB x 12) governed strictly by buffer gate!
    private static volatile int cellBufferSec = 15;

    private static volatile int wifiMode = MODE_BOOST;
    private static volatile int wifiSpeedKbps = 0; // 0 = unlimited full-speed
    private static volatile int wifiBufferSec = 25;

    // Temporary in-memory overrides for the active video session
    private static volatile int sessionOverrideMode = -1;
    private static volatile boolean preloadFrozen = false;

    private BandwidthPrefs() {}

    public static void init(Context context) {
        if (context == null) return;
        try {
            if (android.os.Process.isIsolated()) return;
        } catch (Throwable ignored) {}
        if (prefs == null) {
            synchronized (BandwidthPrefs.class) {
                if (prefs == null) {
                    try {
                        Context app = context.getApplicationContext();
                        if (app == null) app = context;
                        prefs = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                        reload();
                    } catch (Throwable ignored) {
                        // Isolated or direct-boot sandboxed process cannot access SharedPreferences
                    }
                }
            }
        }
    }

    public static void reload() {
        SharedPreferences p = prefs;
        if (p == null) return;
        masterEnabled = p.getBoolean(KEY_MASTER_ENABLED, true);
        applyToAllFiles = p.getBoolean(KEY_APPLY_ALL_FILES, false);
        stopOnPause = p.getBoolean(KEY_STOP_ON_PAUSE, true);
        stopOnExit = p.getBoolean(KEY_STOP_ON_EXIT, true);
        startupBurstSec = clamp(p.getInt(KEY_STARTUP_BURST_SEC, 10), 0, 30);
        hudMode = clamp(p.getInt(KEY_HUD_MODE, HUD_AUTO_FADE), HUD_OFF, HUD_ALWAYS_ON);
        hudPosX = p.getFloat(KEY_HUD_POS_X, -1f);
        hudPosY = p.getFloat(KEY_HUD_POS_Y, -1f);
        maxPreloadAheadMb = clamp(p.getInt(KEY_MAX_PRELOAD_MB, 8), 1, 128);

        cellMode = clamp(p.getInt(KEY_CELL_MODE, MODE_SAVER), MODE_SAVER, MODE_BOOST);
        cellSpeedKbps = clamp(p.getInt(KEY_CELL_SPEED_KBPS, 0), 0, 102400);
        cellBufferSec = clamp(p.getInt(KEY_CELL_BUFFER_SEC, 15), 0, 120);

        wifiMode = clamp(p.getInt(KEY_WIFI_MODE, MODE_BOOST), MODE_SAVER, MODE_BOOST);
        wifiSpeedKbps = clamp(p.getInt(KEY_WIFI_SPEED_KBPS, 0), 0, 102400);
        wifiBufferSec = clamp(p.getInt(KEY_WIFI_BUFFER_SEC, 25), 0, 120);
    }

    public static void saveAll(
            boolean master,
            boolean allFiles,
            boolean pauseStop,
            boolean exitStop,
            int startupBurstSeconds,
            int hudDisplayMode,
            int preloadMb,
            int cMode,
            int cSpeedKbps,
            int cBufSec,
            int wMode,
            int wSpeedKbps,
            int wBufSec
    ) {
        masterEnabled = master;
        applyToAllFiles = allFiles;
        stopOnPause = pauseStop;
        stopOnExit = exitStop;
        startupBurstSec = clamp(startupBurstSeconds, 0, 30);
        hudMode = clamp(hudDisplayMode, HUD_OFF, HUD_ALWAYS_ON);
        maxPreloadAheadMb = clamp(preloadMb, 1, 128);

        cellMode = clamp(cMode, MODE_SAVER, MODE_BOOST);
        cellSpeedKbps = clamp(cSpeedKbps, 0, 102400);
        cellBufferSec = clamp(cBufSec, 0, 120);

        wifiMode = clamp(wMode, MODE_SAVER, MODE_BOOST);
        wifiSpeedKbps = clamp(wSpeedKbps, 0, 102400);
        wifiBufferSec = clamp(wBufSec, 0, 120);

        SharedPreferences p = prefs;
        if (p != null) {
            p.edit()
                    .putBoolean(KEY_MASTER_ENABLED, masterEnabled)
                    .putBoolean(KEY_APPLY_ALL_FILES, applyToAllFiles)
                    .putBoolean(KEY_STOP_ON_PAUSE, stopOnPause)
                    .putBoolean(KEY_STOP_ON_EXIT, stopOnExit)
                    .putInt(KEY_STARTUP_BURST_SEC, startupBurstSec)
                    .putInt(KEY_HUD_MODE, hudMode)
                    .putInt(KEY_MAX_PRELOAD_MB, maxPreloadAheadMb)
                    .putInt(KEY_CELL_MODE, cellMode)
                    .putInt(KEY_CELL_SPEED_KBPS, cellSpeedKbps)
                    .putInt(KEY_CELL_BUFFER_SEC, cellBufferSec)
                    .putInt(KEY_WIFI_MODE, wifiMode)
                    .putInt(KEY_WIFI_SPEED_KBPS, wifiSpeedKbps)
                    .putInt(KEY_WIFI_BUFFER_SEC, wifiBufferSec)
                    .apply();
        }
    }

    public static void saveHudPosition(float x, float y) {
        hudPosX = x;
        hudPosY = y;
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putFloat(KEY_HUD_POS_X, x).putFloat(KEY_HUD_POS_Y, y).apply();
        }
    }

    public static void resetHudPosition() {
        saveHudPosition(-1f, -1f);
    }

    public static boolean isMasterEnabled() { return masterEnabled; }
    public static boolean isApplyToAllFiles() { return applyToAllFiles; }
    public static boolean isStopOnPause() { return stopOnPause; }
    public static boolean isStopOnExit() { return stopOnExit; }
    public static int getStartupBurstSec() { return startupBurstSec; }
    public static boolean isStartupBurstEnabled() { return startupBurstSec > 0; }
    public static int getHudMode() { return hudMode; }
    public static boolean isShowHud() { return hudMode != HUD_OFF; }
    public static float getHudPosX() { return hudPosX; }
    public static float getHudPosY() { return hudPosY; }
    public static int getMaxPreloadAheadMb() { return maxPreloadAheadMb; }

    public static int getCellMode() { return cellMode; }
    public static int getCellSpeedKbps() { return cellSpeedKbps; }
    public static int getCellBufferSec() { return cellBufferSec; }

    public static int getWifiMode() { return wifiMode; }
    public static int getWifiSpeedKbps() { return wifiSpeedKbps; }
    public static int getWifiBufferSec() { return wifiBufferSec; }

    public static int getSessionOverrideMode() { return sessionOverrideMode; }
    public static void setSessionOverrideMode(int mode) { sessionOverrideMode = mode; }

    public static boolean isPreloadFrozen() { return preloadFrozen; }
    public static void setPreloadFrozen(boolean frozen) { preloadFrozen = frozen; }

    public static void clearSessionOverrides() {
        sessionOverrideMode = -1;
        preloadFrozen = false;
    }

    public static String modeLabel(int mode) {
        switch (mode) {
            case MODE_SAVER: return "精准控缓";
            case MODE_BOOST: return "全速不限";
            default: return "官方默认";
        }
    }

    public static String speedHint(int kbps) {
        if (kbps <= 0) {
            return "不限速（1 MB 块 × 12 并发满血拉流，仅靠缓冲闸门省流）";
        }
        double mbps = (kbps * 8.0) / 1024.0;
        String quality;
        if (kbps <= 384) {
            quality = "480p 极限省流";
        } else if (kbps <= 768) {
            quality = "720p 流畅";
        } else if (kbps <= 1536) {
            quality = "1080p 流畅";
        } else if (kbps <= 3072) {
            quality = "高码率 1080p 丝滑";
        } else if (kbps <= 8192) {
            quality = "超清 / 4K 秒开";
        } else {
            quality = "极速宽带";
        }
        if (kbps >= 1024) {
            double mbs = kbps / 1024.0;
            String speedStr = (kbps % 1024 == 0)
                    ? String.format(java.util.Locale.US, "%d MB/s", kbps / 1024)
                    : String.format(java.util.Locale.US, "%.1f MB/s", mbs);
            return String.format(java.util.Locale.US, "%s（≈ %.0f Mbps · %s）", speedStr, mbps, quality);
        }
        return String.format(java.util.Locale.US, "%d KB/s（≈ %.1f Mbps · %s）", kbps, mbps, quality);
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
