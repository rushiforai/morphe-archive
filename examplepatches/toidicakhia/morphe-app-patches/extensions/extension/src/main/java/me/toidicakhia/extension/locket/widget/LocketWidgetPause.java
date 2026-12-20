package me.toidicakhia.extension.locket.widget;

import android.content.Context;
import android.os.BatteryManager;
import android.os.PowerManager;

import java.util.Calendar;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Evaluates sleep hours (default 23:00 - 06:00) and low-battery / power-saver
 * state to pause or defer widget refreshes.
 */
@SuppressWarnings("unused")
public final class LocketWidgetPause {
    private static final long PAUSED_INTERVAL_MS = 60L * 60L * 1000L; // 1 hour

    private LocketWidgetPause() {
    }

    public static boolean shouldPauseNow(Context context) {
        if (LocketSettings.isPaused()) {
            return false;
        }
        if (LocketSettings.isWidgetPauseNightEnabled() && isInNightWindow()) {
            return true;
        }
        if (LocketSettings.isWidgetPauseLowBatteryEnabled() && isBatteryLow(context)) {
            return true;
        }
        return false;
    }

    public static long effectiveRefreshIntervalMs(Context context, long configuredMs) {
        if (shouldPauseNow(context)) {
            return Math.max(configuredMs, PAUSED_INTERVAL_MS);
        }
        return configuredMs;
    }

    public static boolean isInNightWindow() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int start = LocketSettings.getWidgetNightStartHour();
        int end = LocketSettings.getWidgetNightEndHour();
        return isInNightWindow(hour, start, end);
    }

    public static boolean isInNightWindow(int hour, int start, int end) {
        if (start == end) {
            return false;
        }
        if (start < end) {
            return hour >= start && hour < end;
        }
        // Overnight window (e.g. 23:00 -> 06:00)
        return hour >= start || hour < end;
    }

    public static boolean isBatteryLow(Context context) {
        if (context == null) return false;
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            if (pm != null && pm.isPowerSaveMode()) {
                return true;
            }
            BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null) {
                int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                boolean charging = bm.isCharging();
                if (!charging && level > 0 && level <= LocketSettings.getWidgetLowBatteryPct()) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
