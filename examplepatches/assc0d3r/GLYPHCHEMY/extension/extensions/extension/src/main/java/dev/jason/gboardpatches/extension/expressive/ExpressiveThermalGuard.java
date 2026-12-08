package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;

import dev.jason.gboardpatches.extension.prefs.Preferences;

/**
 * Shared thermal / battery guardrail for the Expressive Keyboard effects.
 *
 * <p>The guard is an internal safety net, not a user-facing quality switch: on a hot device (or
 * with Power Saver / a nearly empty battery) it lowers the overlay frame rate and stops particle
 * work before Android throttles the whole keyboard. Polls are cheap and rate-limited to once every
 * four seconds, so the render loop can call {@link #poll(Context)} every frame.</p>
 */
public final class ExpressiveThermalGuard {
    public enum Tier {
        FULL,
        BALANCED,
        ECO,
        PAUSED
    }

    private static final long POLL_INTERVAL_MS = 4000L;
    private static final String PREF_ECO_MODE = "expressive_eco_mode";
    private static final String PREF_BATTERY_THRESHOLD = "expressive_battery_threshold";
    private static final String MODE_AUTO = "auto";
    private static final String MODE_ALWAYS = "always";
    private static final String MODE_OFF = "off";
    private static final int DEFAULT_BATTERY_THRESHOLD = 15;

    private static final Object LOCK = new Object();
    private static volatile Tier tier = Tier.FULL;
    private static volatile long lastPollMs;

    private ExpressiveThermalGuard() {
    }

    public static Tier poll(Context context) {
        long now = SystemClock.elapsedRealtime();
        if (now - lastPollMs < POLL_INTERVAL_MS) {
            return tier;
        }
        synchronized (LOCK) {
            if (now - lastPollMs < POLL_INTERVAL_MS) {
                return tier;
            }
            lastPollMs = now;
            tier = compute(context);
            return tier;
        }
    }

    public static boolean particlesAllowed(Context context) {
        return particlesAllowed(poll(context));
    }

    public static boolean particlesAllowed(Tier current) {
        return current == Tier.FULL || current == Tier.BALANCED;
    }

    public static boolean effectsAllowed(Context context) {
        return effectsAllowed(poll(context));
    }

    public static boolean effectsAllowed(Tier current) {
        return current == Tier.FULL || current == Tier.BALANCED;
    }

    public static int targetFps(Context context) {
        return targetFps(poll(context));
    }

    /** The frame cap for an already-polled tier, so a render loop polls once per frame. */
    public static int targetFps(Tier current) {
        switch (current) {
            case BALANCED:
                return 30;
            case ECO:
                return 20;
            case PAUSED:
                return 1;
            case FULL:
            default:
                return 60;
        }
    }

    /** The delay before the next animation frame for an already-polled tier. */
    public static long frameDelayMs(Tier current) {
        return 1000L / Math.max(1, targetFps(current));
    }

    private static Tier compute(Context context) {
        String mode = readMode(context);
        if (MODE_OFF.equals(mode)) {
            return Tier.FULL;
        }
        if (MODE_ALWAYS.equals(mode)) {
            return Tier.ECO;
        }

        Tier result = Tier.FULL;
        PowerManager powerManager = context == null ? null
                : (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        if (powerManager != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            int status = powerManager.getCurrentThermalStatus();
            if (status >= PowerManager.THERMAL_STATUS_CRITICAL) {
                result = Tier.PAUSED;
            } else if (status >= PowerManager.THERMAL_STATUS_SEVERE) {
                result = Tier.ECO;
            } else if (status >= PowerManager.THERMAL_STATUS_MODERATE) {
                result = Tier.BALANCED;
            }
        }
        if (result != Tier.PAUSED) {
            int battery = batteryPercent(context);
            if (powerManager != null && powerManager.isPowerSaveMode()) {
                result = Tier.ECO;
            } else if (battery >= 0 && battery <= readBatteryThreshold(context)) {
                result = Tier.ECO;
            }
        }
        return result;
    }

    private static String readMode(Context context) {
        try {
            String mode = Preferences.of(context).getString(PREF_ECO_MODE, MODE_AUTO);
            if (MODE_ALWAYS.equals(mode) || MODE_OFF.equals(mode)) {
                return mode;
            }
        } catch (Throwable ignored) {
            // Default to the automatic guardrail when preferences are unavailable.
        }
        return MODE_AUTO;
    }

    private static int readBatteryThreshold(Context context) {
        try {
            int threshold = Preferences.of(context).getInt(
                    PREF_BATTERY_THRESHOLD, DEFAULT_BATTERY_THRESHOLD);
            return Math.max(0, Math.min(100, threshold));
        } catch (Throwable ignored) {
            return DEFAULT_BATTERY_THRESHOLD;
        }
    }

    private static int batteryPercent(Context context) {
        try {
            BatteryManager batteryManager = context == null ? null
                    : (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            return batteryManager == null ? -1
                    : batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        } catch (Throwable ignored) {
            return -1;
        }
    }
}
