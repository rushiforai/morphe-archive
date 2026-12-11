package dev.jason.gboardpatches.extension.japaneseconversion;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Settings of the Japanese conversion features (all off by default). The keyboard
 * reads them at most once a second, so a change applies without restarting Gboard.
 */
public final class GboardJapaneseConversionSettings {
    public static final String LIVE_CONVERSION_ENABLED = "pref_japanese_live_conversion_enabled";
    public static final String LIVE_CONVERSION_DELAY_MS = "pref_japanese_live_conversion_delay_ms";
    public static final String ZENZ_ENABLED = "pref_japanese_zenz_enabled";

    public static final int DEFAULT_DELAY_MS = 300;
    public static final int MIN_DELAY_MS = 100;
    public static final int MAX_DELAY_MS = 1500;
    public static final int DELAY_STEP_MS = 50;

    private static final long REFRESH_MS = 1_000L;
    private static final Values OFF = new Values(false, DEFAULT_DELAY_MS, false);

    private static Values cached = OFF;
    private static long readAtMs = Long.MIN_VALUE;

    private GboardJapaneseConversionSettings() {
    }

    /** Immutable snapshot of the settings. */
    public static final class Values {
        public final boolean liveConversion;
        public final int delayMs;
        public final boolean zenz;

        public Values(boolean liveConversion, int delayMs, boolean zenz) {
            this.liveConversion = liveConversion;
            this.delayMs = clampDelay(delayMs);
            this.zenz = zenz;
        }
    }

    /** Current settings for the keyboard process; "all off" while storage is unavailable. */
    public static synchronized Values current(Context context) {
        long now = SystemClock.elapsedRealtime();
        if (context != null && (readAtMs == Long.MIN_VALUE || now - readAtMs >= REFRESH_MS)) {
            readAtMs = now;
            cached = GboardPatchesSettings.readRuntimeSetting(context,
                    GboardJapaneseConversionSettings::read, OFF);
        }
        return cached;
    }

    /** Drops the cached snapshot, so the next {@link #current} reads storage again. */
    static synchronized void invalidate() {
        cached = OFF;
        readAtMs = Long.MIN_VALUE;
    }

    public static Values read(SharedPreferences preferences) {
        if (preferences == null) {
            return OFF;
        }
        return new Values(bool(preferences, LIVE_CONVERSION_ENABLED),
                integer(preferences, LIVE_CONVERSION_DELAY_MS, DEFAULT_DELAY_MS),
                bool(preferences, ZENZ_ENABLED));
    }

    public static int clampDelay(int delayMs) {
        int clamped = Math.max(MIN_DELAY_MS, Math.min(MAX_DELAY_MS, delayMs));
        return clamped - (clamped - MIN_DELAY_MS) % DELAY_STEP_MS;
    }

    private static boolean bool(SharedPreferences preferences, String key) {
        Object value = preferences.getAll().get(key);
        return Boolean.TRUE.equals(value) || "true".equals(value);
    }

    private static int integer(SharedPreferences preferences, String key, int fallback) {
        Object value = preferences.getAll().get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }
}
