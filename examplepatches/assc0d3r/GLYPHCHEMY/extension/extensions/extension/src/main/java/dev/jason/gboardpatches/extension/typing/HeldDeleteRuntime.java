package dev.jason.gboardpatches.extension.typing;

import android.content.Context;
import android.os.SystemClock;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Progressive accelerated held-delete speed (wmkeyboard b2ee72dff). */
public final class HeldDeleteRuntime {
    public static final String PREF_DELETE_SPEED_UP = "pref_delete_speed_up";
    public static final long DELETE_SPEED_UP_RAMP_MS = 2_000L;
    public static final long DELETE_PACE_FLOOR_MS = 15L;

    private static final Object LOCK = new Object();
    private static volatile int speedUp = 1;
    private static long firstRepeatUptimeMs = -1L;

    private HeldDeleteRuntime() {}

    public static void configure(Context context) {
        int value = 1;
        try {
            value = GboardPatchesSettings.readRuntimeSetting(context, preferences -> {
                Object raw = preferences.getAll().get(PREF_DELETE_SPEED_UP);
                if (raw instanceof Number number) {
                    return number.intValue();
                }
                if (raw instanceof String text) {
                    try {
                        return Integer.parseInt(text.trim());
                    } catch (NumberFormatException ignored) {
                        return 1;
                    }
                }
                return 1;
            }, 1);
        } catch (Throwable ignored) {
            value = 1;
        }
        setSpeedUp(value);
    }

    public static void setSpeedUp(int value) {
        speedUp = Math.max(1, Math.min(5, value));
    }

    public static int speedUp() {
        return speedUp;
    }

    public static void onDeletePressed() {
        synchronized (LOCK) {
            firstRepeatUptimeMs = -1L;
        }
    }

    public static void onDeleteReleased() {
        synchronized (LOCK) {
            firstRepeatUptimeMs = -1L;
        }
    }

    public static long computeRepeatDelayMs(long intervalMs) {
        return computeRepeatDelayMs(intervalMs, SystemClock.uptimeMillis());
    }

    public static long computeRepeatDelayMs(long intervalMs, long now) {
        synchronized (LOCK) {
            int configured = speedUp;
            if (configured <= 1 || intervalMs <= 0L) {
                return intervalMs;
            }
            if (firstRepeatUptimeMs < 0L) {
                firstRepeatUptimeMs = now;
                return intervalMs;
            }
            long heldMs = now - firstRepeatUptimeMs;
            if (heldMs <= 0L) {
                return intervalMs;
            }
            float ramp = Math.min(1f, (float) heldMs / (float) DELETE_SPEED_UP_RAMP_MS);
            float factor = 1f + (configured - 1) * ramp;
            long floor = Math.min(intervalMs, DELETE_PACE_FLOOR_MS);
            return Math.max(floor, (long) (intervalMs / factor));
        }
    }
}
