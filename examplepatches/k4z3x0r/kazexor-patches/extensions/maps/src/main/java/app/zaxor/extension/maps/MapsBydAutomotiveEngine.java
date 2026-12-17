/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.media.AudioManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraReflectCache;

import java.util.Locale;

/**
 * 100% clean-room KazeXor BYD DiLink / AAOS EV Automotive Suite:
 * - EV Battery SoC (%) & Range (km) pill embedded cleanly near the navigation card
 * - BYD / AAOS Label & Property Probe diagnostics
 * - BYD GPS anti-flicker filter & configurable update interval stabilizer
 * - BYD navigation voice volume & audio stream routing helper
 */
public final class MapsBydAutomotiveEngine {

    private static final String TAG_BYD_EV_CARD = "zaxor_maps_byd_ev_card";
    public static final int DEFAULT_EV_FULL_RANGE_KM = 420;
    public static final int DEFAULT_BYD_GPS_INTERVAL_MS = 1000;

    private static volatile double lastValidLat = Double.NaN;
    private static volatile double lastValidLon = Double.NaN;
    private static volatile long lastValidTimeMs = 0L;

    private MapsBydAutomotiveEngine() {}

    public static int clampGpsIntervalMs(int ms) {
        if (ms < 250) return 250;
        return Math.min(5000, ms);
    }

    public static int clampNavVolumePct(int pct) {
        if (pct < 0) return 0;
        return Math.min(100, pct);
    }

    /**
     * Pure-JVM BYD GPS anti-flicker gate: rejects impossible speed jumps (> 85 m/s)
     * and poor-accuracy jitter spikes (> 120m) when a recent good fix exists.
     */
    public static boolean shouldAcceptBydLocationFix(
            double prevLat, double prevLon, long prevTimeMs,
            double newLat, double newLon, long newTimeMs,
            float accuracyM, int minIntervalMs) {
        if (Double.isNaN(newLat) || Double.isNaN(newLon)) return false;
        if (Double.isNaN(prevLat) || Double.isNaN(prevLon) || prevTimeMs <= 0L) return true;
        long dtMs = newTimeMs - prevTimeMs;
        if (dtMs < clampGpsIntervalMs(minIntervalMs)) return false;
        if (accuracyM > 120f) return false;
        double distM = MapsCompassRadar.distanceMeters(prevLat, prevLon, newLat, newLon);
        double speedMps = distM / Math.max(0.25, dtMs / 1000.0);
        return speedMps <= 85.0; // <= 306 km/h physical ceiling filters GPS teleport flicker
    }

    public static boolean filterLiveFix(double lat, double lon, float accuracyM, long nowMs) {
        if (!ZaxorMapsPrefs.bydAutomotivePatched() || !ZaxorMapsPrefs.BYD_GPS_ANTI_FLICKER) {
            lastValidLat = lat;
            lastValidLon = lon;
            lastValidTimeMs = nowMs;
            return true;
        }
        boolean ok = shouldAcceptBydLocationFix(
                lastValidLat, lastValidLon, lastValidTimeMs,
                lat, lon, nowMs, accuracyM, ZaxorMapsPrefs.BYD_GPS_INTERVAL_MS);
        if (ok) {
            lastValidLat = lat;
            lastValidLon = lon;
            lastValidTimeMs = nowMs;
        } else {
            ZaxorMapsPrefs.recordHit("byd.gps_flicker_blocked");
        }
        return ok;
    }

    /** Wraps a LocationListener with BYD GPS anti-flicker & interval stabilization when enabled. */
    public static LocationListener wrapLocationListener(final LocationListener delegate) {
        if (delegate == null || !ZaxorMapsPrefs.bydAutomotivePatched()
                || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.BYD_GPS_ANTI_FLICKER) {
            return delegate;
        }
        return new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                if (location == null) return;
                if (filterLiveFix(location.getLatitude(), location.getLongitude(),
                        location.hasAccuracy() ? location.getAccuracy() : 10f,
                        SystemClock.elapsedRealtime())) {
                    delegate.onLocationChanged(location);
                }
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
                delegate.onStatusChanged(provider, status, extras);
            }

            @Override
            public void onProviderEnabled(String provider) {
                delegate.onProviderEnabled(provider);
            }

            @Override
            public void onProviderDisabled(String provider) {
                delegate.onProviderDisabled(provider);
            }
        };
    }

    public static String formatNavCardEvBadge(int socPct, int rangeKm, boolean isBydNative) {
        int pct = Math.max(0, Math.min(100, socPct));
        int km = Math.max(0, rangeKm);
        String prefix = isBydNative ? "⚡EV " : "🔋EV ";
        if (ZaxorMapsPrefs.HUD_IMPERIAL) {
            int mi = (int) Math.round(km * 0.621371);
            return String.format(Locale.US, "%s%d%% • ~%d mi", prefix, pct, mi);
        }
        return String.format(Locale.US, "%s%d%% • ~%d km", prefix, pct, km);
    }

    /** Probes BYD DiLink SDK / Android Automotive CarPropertyManager / BatteryManager cleanly via reflection. */
    public static String probeEvTelemetry(Context ctx) {
        if (ctx == null) return "N/A";
        // 1. Try BYD DiLink native energy device via reflection (zero compile-time vendor dependency)
        try {
            Class<?> bydCls = AuroraReflectCache.findClass("android.hardware.bydauto.energy.BYDAutoEnergyDevice");
            if (bydCls != null) {
                Object dev = AuroraReflectCache.invokeStatic(
                        bydCls, "getInstance", new Class<?>[]{Context.class}, ctx);
                if (dev != null) {
                    Object socObj = AuroraReflectCache.invoke(dev, "getElecPercentageValue", new Class<?>[0]);
                    Object rngObj = AuroraReflectCache.invoke(dev, "getElecDrivingRangeValue", new Class<?>[0]);
                    if (socObj instanceof Number) {
                        int soc = ((Number) socObj).intValue();
                        int rng = rngObj instanceof Number
                                ? ((Number) rngObj).intValue()
                                : Math.round(DEFAULT_EV_FULL_RANGE_KM * (soc / 100f));
                        return formatNavCardEvBadge(soc, rng, true);
                    }
                }
            }
        } catch (Throwable ignored) {}

        // 2. Fallback to Android Automotive CarPropertyManager / BatteryManager
        String carSummary = MapsCarHostAndEvBridge.readCarVehiclePropertyEvSummary(ctx, DEFAULT_EV_FULL_RANGE_KM);
        if (carSummary != null && !carSummary.isEmpty()) {
            return "⚡EV " + carSummary;
        }
        try {
            BatteryManager bm = (BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null) {
                int pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (pct >= 0 && pct <= 100) {
                    return formatNavCardEvBadge(pct, Math.round(DEFAULT_EV_FULL_RANGE_KM * (pct / 100f)), false);
                }
            }
        } catch (Throwable ignored) {}
        return "⚡EV --%";
    }

    public static void applyBydNavVoiceVolume(Context ctx) {
        if (ctx == null || !ZaxorMapsPrefs.bydAutomotivePatched() || ZaxorMapsPrefs.BYD_NAV_VOICE_VOL_PCT <= 0) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int stream = AudioManager.STREAM_MUSIC;
            int maxVol = am.getStreamMaxVolume(stream);
            if (maxVol > 0) {
                int target = Math.max(1, Math.round(maxVol * (clampNavVolumePct(ZaxorMapsPrefs.BYD_NAV_VOICE_VOL_PCT) / 100f)));
                am.setStreamVolume(stream, target, 0);
                ZaxorMapsPrefs.recordHit("byd.nav_volume_applied");
            }
        } catch (Throwable ignored) {}
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.isMasterPaused()
                || !ZaxorMapsPrefs.bydAutomotivePatched()
                || !ZaxorMapsPrefs.BYD_EV_NAV_CARD) {
            removeEvCard(activity);
            return;
        }
        attachEvCard(activity);
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeEvCard(activity);
    }

    private static void attachEvCard(final Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            removeEvCard(activity);
            TextView pill = new TextView(activity);
            pill.setTag(TAG_BYD_EV_CARD);
            pill.setText(probeEvTelemetry(activity));
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            pill.setTextColor(0xFFECFDF5);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(activity, 10), dp(activity, 5), dp(activity, 10), dp(activity, 5));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xE0064E3B);
            bg.setCornerRadius(dp(activity, 14));
            bg.setStroke(dp(activity, 1), 0xFF10B981);
            pill.setBackground(bg);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showBydStudioDialog(activity);
                }
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.START;
            lp.topMargin = dp(activity, 152);
            lp.leftMargin = dp(activity, 12);
            root.addView(pill, lp);
            ZaxorMapsPrefs.recordHit("byd.ev_card_shown");
        } catch (Throwable ignored) {}
    }

    private static void removeEvCard(Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            View v = root.findViewWithTag(TAG_BYD_EV_CARD);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    public static void showBydStudioDialog(final Activity activity) {
        if (activity == null) return;
        final boolean vi = MapsI18n.isVietnamese(activity);
        String probe = probeEvTelemetry(activity);
        String[] items = new String[]{
                (vi ? "Chống giật/nhảy GPS BYD: " : "BYD GPS Anti-Flicker: ")
                        + (ZaxorMapsPrefs.BYD_GPS_ANTI_FLICKER ? "ON" : "OFF"),
                (vi ? "Chu kỳ GPS BYD: " : "BYD GPS Interval: ")
                        + ZaxorMapsPrefs.BYD_GPS_INTERVAL_MS + " ms (tap to cycle)",
                (vi ? "Âm lượng chỉ đường BYD: " : "BYD Nav Voice Volume: ")
                        + (ZaxorMapsPrefs.BYD_NAV_VOICE_VOL_PCT == 0 ? "AUTO" : ZaxorMapsPrefs.BYD_NAV_VOICE_VOL_PCT + "%"),
                (vi ? "Kiểm tra Probe EV hiện tại: " : "Current EV Probe: ") + probe
        };
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "BYD DiLink EV & Độ ổn định GPS" : "BYD DiLink EV & GPS Stability Studio")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            ZaxorMapsPrefs.setBool(activity, ZaxorMapsPrefs.KEY_BYD_GPS_ANTI_FLICKER,
                                    !ZaxorMapsPrefs.BYD_GPS_ANTI_FLICKER);
                        } else if (which == 1) {
                            int next = ZaxorMapsPrefs.BYD_GPS_INTERVAL_MS == 500 ? 1000
                                    : (ZaxorMapsPrefs.BYD_GPS_INTERVAL_MS == 1000 ? 2000 : 500);
                            ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_BYD_GPS_INTERVAL_MS, next);
                        } else if (which == 2) {
                            int next = ZaxorMapsPrefs.BYD_NAV_VOICE_VOL_PCT == 0 ? 75
                                    : (ZaxorMapsPrefs.BYD_NAV_VOICE_VOL_PCT == 75 ? 100 : 0);
                            ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_BYD_NAV_VOICE_VOL_PCT, next);
                            applyBydNavVoiceVolume(activity);
                        } else {
                            Toast.makeText(activity, probe, Toast.LENGTH_LONG).show();
                        }
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
