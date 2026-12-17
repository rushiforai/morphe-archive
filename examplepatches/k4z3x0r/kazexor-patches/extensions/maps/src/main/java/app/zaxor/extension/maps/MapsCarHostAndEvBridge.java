/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.widget.Toast;

import app.zaxor.aurora.AuroraReflectCache;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 100% clean-room KazeXor Android Auto / Open-Source Car Host unlocker,
 * third-party alert broadcast receiver, and EV/BYD automotive telemetry companion.
 */
public final class MapsCarHostAndEvBridge {

    public static final String ACTION_THIRD_PARTY_ALERT = "app.zaxor.maps.ACTION_THIRD_PARTY_ALERT";
    private static final AtomicBoolean RECEIVER_REGISTERED = new AtomicBoolean(false);
    private static volatile String lastThirdPartyAlert = "";

    private MapsCarHostAndEvBridge() {}

    public static void initialize(Context ctx) {
        if (ctx == null || !ZaxorMapsPrefs.thirdPartyAlertPatched() || ZaxorMapsPrefs.isMasterPaused()) return;
        if (ZaxorMapsPrefs.THIRD_PARTY_ALERT_BRIDGE && RECEIVER_REGISTERED.compareAndSet(false, true)) {
            registerAlertReceiver(ctx.getApplicationContext());
        }
    }

    private static void registerAlertReceiver(Context appCtx) {
        try {
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent == null || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.THIRD_PARTY_ALERT_BRIDGE) {
                        return;
                    }
                    String title = intent.getStringExtra("title");
                    String msg = intent.getStringExtra("message");
                    if (title == null) title = intent.getStringExtra("alert_type");
                    if (msg == null) msg = intent.getStringExtra("camera_text");
                    String combined = formatExternalAlert(title, msg);
                    if (!combined.isEmpty()) {
                        lastThirdPartyAlert = combined;
                        ZaxorMapsPrefs.recordHit("car.third_party_alert");
                        Toast.makeText(context, combined, Toast.LENGTH_SHORT).show();
                    }
                }
            };
            IntentFilter filter = new IntentFilter(ACTION_THIRD_PARTY_ALERT);
            MapsAndroid18CompatGuard.safeRegisterReceiver(appCtx, receiver, filter, true);
        } catch (Throwable ignored) {}
    }

    public static String formatExternalAlert(String title, String message) {
        String t = title != null ? title.trim() : "";
        String m = message != null ? message.trim() : "";
        if (t.isEmpty() && m.isEmpty()) return "";
        if (t.isEmpty()) return m;
        if (m.isEmpty()) return t;
        return t + ": " + m;
    }

    public static String getLastThirdPartyAlert() {
        return lastThirdPartyAlert;
    }

    /**
     * Estimates remaining EV/head-unit battery percentage and projected range (km)
     * cleanly via standard Android {@link BatteryManager}.
     */
    public static String readEvOrDeviceBatterySummary(Context ctx, double fullRangeKm) {
        if (ctx == null) return "";
        try {
            BatteryManager bm = (BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
            if (bm == null) return "";
            int pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            if (pct < 0 || pct > 100) return "";
            double estKm = Math.max(0.0, fullRangeKm * (pct / 100.0));
            if (ZaxorMapsPrefs.HUD_IMPERIAL) {
                return pct + "% (~" + Math.round(estKm * 0.621371) + " mi)";
            }
            return pct + "% (~" + Math.round(estKm) + " km)";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * Returns true when any Android Auto host (including open-source hosts or clone packages)
     * should be treated as authorized.
     */
    public static boolean isAnyCarHostAllowed() {
        return ZaxorMapsPrefs.carHostEvPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && ZaxorMapsPrefs.ANY_ANDROID_AUTO_HOST;
    }

    /**
     * Reads EV battery level cleanly via Android Automotive {@code CarPropertyManager}
     * (BYD DiLink / AAOS compatible via reflection) with graceful fallback to {@link BatteryManager}.
     */
    public static String readCarVehiclePropertyEvSummary(Context ctx, double fullRangeKm) {
        if (ctx == null) return "";
        try {
            Class<?> carCls = AuroraReflectCache.findClass("android.car.Car");
            Object car = AuroraReflectCache.invokeStatic(
                    carCls, "createCar", new Class<?>[]{Context.class}, ctx);
            if (car != null) {
                Object mgr = AuroraReflectCache.invoke(
                        car, "getCarManager", new Class<?>[]{String.class}, "property");
                if (mgr != null) {
                    // VehiclePropertyIds.EV_BATTERY_LEVEL (291504905)
                    Object val = AuroraReflectCache.invoke(
                            mgr, "getFloatProperty", new Class<?>[]{int.class, int.class}, 291504905, 0);
                    float wh = val instanceof Number ? ((Number) val).floatValue() : 0f;
                    if (wh > 0f) {
                        ZaxorMapsPrefs.recordHit("car.ev_property_read");
                        return Math.round(wh) + " Wh (AAOS/BYD)";
                    }
                }
            }
        } catch (Throwable ignored) {}
        return readEvOrDeviceBatterySummary(ctx, fullRangeKm);
    }
}
