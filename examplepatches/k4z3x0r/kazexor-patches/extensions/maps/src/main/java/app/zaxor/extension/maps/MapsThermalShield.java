/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * 100% non-root Battery Thermal & Overheat Shield for windshield / motorbike phone mounts.
 * Listens to standard foreground-only Intent.ACTION_BATTERY_CHANGED broadcasts on the
 * ApplicationContext (zero permissions, zero Activity receiver leaks), exposes live
 * temperature & % to Live GPS HUD / SOS Card, and coordinates with MapsScreenComfort's
 * unified brightness reconciler to cap window brightness to 65% on overheat.
 */
public final class MapsThermalShield {
    public static final int DEFAULT_THRESHOLD_C = 42;
    public static final float THERMAL_CAP_BRIGHTNESS = 0.65f;
    public static final int TEMP_UNKNOWN = Integer.MIN_VALUE;
    private static final int MIN_PLAUSIBLE_TENTHS_C = -400; // -40.0 °C
    private static final int MAX_PLAUSIBLE_TENTHS_C = 1200; // 120.0 °C
    private static final int HYSTERESIS_TENTHS_C = 20; // 2.0 °C cool-down hysteresis

    private static final Object LOCK = new Object();
    private static Context registeredContext;
    private static BroadcastReceiver activeReceiver;
    private static WeakReference<Activity> hostRef = new WeakReference<>(null);

    private static volatile int lastTempTenthsC = TEMP_UNKNOWN;
    private static volatile int lastBatteryPct = -1;
    private static volatile boolean lastCharging = false;
    private static volatile boolean overheatCapActive = false;

    private MapsThermalShield() {}

    /** Clamps battery thermal alert threshold to 38..50 °C. */
    public static int clampThresholdC(int tempC) {
        if (tempC < 38) return 38;
        if (tempC > 50) return 50;
        return tempC;
    }

    public static boolean isPlausibleTempTenths(int tempTenthsC) {
        return tempTenthsC > MIN_PLAUSIBLE_TENTHS_C && tempTenthsC <= MAX_PLAUSIBLE_TENTHS_C;
    }

    public static boolean isEnabled() {
        return ZaxorMapsPrefs.thermalShieldPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && ZaxorMapsPrefs.THERMAL_SHIELD_ENABLED;
    }

    public static int lastBatteryPercent() {
        return lastBatteryPct;
    }

    public static int lastTempTenthsC() {
        return lastTempTenthsC;
    }

    public static boolean isOverheating() {
        return isEnabled() && overheatCapActive;
    }

    public static boolean isThermalBrightnessCapActive(Context ctx) {
        return isEnabled()
                && ZaxorMapsPrefs.THERMAL_AUTO_DIM
                && overheatCapActive
                && !MapsAppLock.isLockedOrUnauthenticated(ctx);
    }

    public static synchronized void resetState() {
        lastTempTenthsC = TEMP_UNKNOWN;
        lastBatteryPct = -1;
        lastCharging = false;
        overheatCapActive = false;
    }

    /**
     * Reads live battery percentage synchronously via the system sticky ACTION_BATTERY_CHANGED
     * broadcast (zero permissions, zero registered receiver leak), falling back to cached %.
     */
    public static int readLiveBatteryPercent(Context ctx) {
        if (ctx != null) {
            try {
                Context appCtx = ctx.getApplicationContext();
                Context target = appCtx != null ? appCtx : ctx;
                Intent sticky = target.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (sticky != null) {
                    int level = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                    if (level >= 0 && scale > 0) {
                        int pct = Math.max(0, Math.min(100, Math.round((level * 100f) / scale)));
                        lastBatteryPct = pct;
                        return pct;
                    }
                }
            } catch (Throwable ignored) {}
        }
        return lastBatteryPct;
    }

    /** Pure deterministic hysteresis check for unit tests and live broadcasts. */
    public static boolean evaluateOverheat(int tempTenthsC, int thresholdC, boolean previouslyOverheating) {
        if (!isPlausibleTempTenths(tempTenthsC)) return false;
        int limitTenths = clampThresholdC(thresholdC) * 10;
        if (tempTenthsC >= limitTenths) return true;
        if (previouslyOverheating && tempTenthsC > (limitTenths - HYSTERESIS_TENTHS_C)) return true;
        return false;
    }

    /** Formats compact HUD thermal/battery segment (backwards-compatible 4-arg overload). */
    public static String formatHudBadge(int tempTenthsC, int batteryPct, int thresholdC, boolean charging) {
        return formatHudBadge(tempTenthsC, batteryPct, thresholdC, charging,
                evaluateOverheat(tempTenthsC, thresholdC, false));
    }

    /** Formats compact HUD thermal/battery segment honoring active overheat hysteresis state. */
    public static String formatHudBadge(
            int tempTenthsC, int batteryPct, int thresholdC, boolean charging, boolean overheating) {
        boolean hasTemp = isPlausibleTempTenths(tempTenthsC);
        boolean hasPct = batteryPct >= 0 && batteryPct <= 100;
        if (!hasTemp && !hasPct) return "";
        StringBuilder sb = new StringBuilder();
        int limitTenths = clampThresholdC(thresholdC) * 10;
        boolean hot = overheating || (hasTemp && tempTenthsC >= limitTenths);
        if (hot) sb.append("HOT ");
        if (hasTemp) {
            sb.append(String.format(Locale.US, "%.1f\u00B0C", tempTenthsC / 10.0));
        }
        if (hasPct) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(batteryPct).append('%');
            if (charging) sb.append('\u26A1');
        }
        return sb.toString();
    }

    public static String hudBadge() {
        if (!isEnabled()) return "";
        return formatHudBadge(
                lastTempTenthsC,
                lastBatteryPct,
                ZaxorMapsPrefs.THERMAL_THRESHOLD_C,
                lastCharging,
                overheatCapActive);
    }

    public static void onActivityResume(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (!isEnabled() || MapsAppLock.isLockedOrUnauthenticated(activity)) {
                unregisterAny();
                overheatCapActive = false;
                MapsScreenComfort.reconcileBrightness(activity);
                return;
            }
            unregisterAny();
            Context appCtx = activity.getApplicationContext();
            Context regCtx = appCtx != null ? appCtx : activity;
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            BroadcastReceiver rx = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent == null || !Intent.ACTION_BATTERY_CHANGED.equals(intent.getAction())) return;
                    handleBatteryIntent(ref.get(), intent);
                }
            };
            IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent sticky = registerBatteryReceiver(regCtx, rx, filter);
            synchronized (LOCK) {
                registeredContext = regCtx;
                activeReceiver = rx;
                hostRef = ref;
            }
            if (sticky != null) {
                handleBatteryIntent(activity, sticky);
            } else {
                MapsScreenComfort.reconcileBrightness(activity);
            }
            ZaxorMapsPrefs.recordHit("thermal_shield.active");
        } catch (Throwable ignored) {}
    }

    public static void onActivityPause(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        unregisterIfHost(activity);
    }

    public static void hideWhileLocked(Activity activity) {
        unregisterAny();
        overheatCapActive = false;
        if (activity != null) {
            MapsScreenComfort.reconcileBrightness(activity);
        }
    }

    private static Intent registerBatteryReceiver(Context ctx, BroadcastReceiver rx, IntentFilter filter) {
        if (Build.VERSION.SDK_INT >= 33) {
            return Api33Receiver.registerNotExported(ctx, rx, filter);
        }
        return ctx.registerReceiver(rx, filter);
    }

    @TargetApi(33)
    private static final class Api33Receiver {
        private Api33Receiver() {}

        static Intent registerNotExported(Context ctx, BroadcastReceiver rx, IntentFilter filter) {
            return ctx.registerReceiver(rx, filter, Context.RECEIVER_NOT_EXPORTED);
        }
    }

    private static void unregisterAny() {
        Context regCtx;
        BroadcastReceiver rx;
        synchronized (LOCK) {
            regCtx = registeredContext;
            rx = activeReceiver;
            registeredContext = null;
            activeReceiver = null;
            hostRef = new WeakReference<>(null);
        }
        if (rx != null && regCtx != null) {
            try {
                regCtx.unregisterReceiver(rx);
            } catch (Throwable ignored) {}
        }
    }

    private static void unregisterIfHost(Activity activity) {
        Context regCtx = null;
        BroadcastReceiver rx = null;
        synchronized (LOCK) {
            Activity host = hostRef.get();
            if (host != null && activity != null && host != activity) return;
            regCtx = registeredContext;
            rx = activeReceiver;
            registeredContext = null;
            activeReceiver = null;
            hostRef = new WeakReference<>(null);
        }
        if (rx != null && regCtx != null) {
            try {
                regCtx.unregisterReceiver(rx);
            } catch (Throwable ignored) {}
        }
    }

    private static void handleBatteryIntent(Activity activity, Intent intent) {
        int temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, TEMP_UNKNOWN);
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
        if (isPlausibleTempTenths(temp)) {
            lastTempTenthsC = temp;
        }
        if (level >= 0 && scale > 0) {
            lastBatteryPct = Math.max(0, Math.min(100, Math.round((level * 100f) / scale)));
        }
        lastCharging = plugged != 0;

        boolean hot = evaluateOverheat(lastTempTenthsC, ZaxorMapsPrefs.THERMAL_THRESHOLD_C, overheatCapActive);
        overheatCapActive = hot;
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || MapsAppLock.isLockedOrUnauthenticated(activity)) {
            return;
        }
        MapsScreenComfort.reconcileBrightness(activity);
        if (hot && ZaxorMapsPrefs.THERMAL_AUTO_DIM && isEnabled()) {
            ZaxorMapsPrefs.recordHit("thermal_shield.cooled");
        }
        MapsLiveHud.refreshIfAttached();
    }
}
