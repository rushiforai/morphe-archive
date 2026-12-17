/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeWindshieldHudOverlay.java

package app.zaxor.extension.waze;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;

public final class WazeWindshieldHudOverlay {

    public static final double THERMAL_ALERT_THRESHOLD_C = 43.0;
    private static final long THERMAL_WARN_COOLDOWN_MS = 5L * 60L * 1000L;

    private static final int[] NIGHT_PALETTES = new int[]{
            0xFF33CCFF, // Waze Cyan
            0xFF00FF66, // Night Vision Green
            0xFFFFB000, // Highway Amber
            0xFFFF3B30  // Cockpit Red
    };

    private static final int[][] ORBIT_STEPS = new int[][]{
            {0, 0}, {1, 0}, {1, 1}, {0, 1},
            {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}
    };

    private static volatile long lastThermalWarningElapsedMs = 0L;
    private static volatile boolean mirroredDefault = true;
    private static volatile boolean useMph = false;
    private static volatile int paletteIndex = 0;

    private WazeWindshieldHudOverlay() {}

    public static double tenthsToCelsius(int tenthsCelsius) {
        return tenthsCelsius / 10.0;
    }

    public static boolean isThermalOverheat(double tempCelsius) {
        return Double.isFinite(tempCelsius) && tempCelsius >= THERMAL_ALERT_THRESHOLD_C;
    }

    public static int[] computePixelShiftOffsets(long stepIndex, int maxShiftPx) {
        int radius = Math.max(0, maxShiftPx);
        if (radius == 0) return new int[]{0, 0};
        int idx = (int) (Math.abs(stepIndex) % ORBIT_STEPS.length);
        return new int[]{ORBIT_STEPS[idx][0] * radius, ORBIT_STEPS[idx][1] * radius};
    }

    public static String cardinalHeading(float bearingDeg) {
        if (!Float.isFinite(bearingDeg)) return "--";
        float norm = ((bearingDeg % 360f) + 360f) % 360f;
        String[] dirs = new String[]{"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int idx = Math.round(norm / 45f) % 8;
        return dirs[idx];
    }

    public static float mirrorScaleX(boolean mirrored) {
        return mirrored ? -1.0f : 1.0f;
    }

    public static double readBatteryTemperatureCelsius(Context context) {
        if (context == null) return Double.NaN;
        try {
            Intent sticky = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (sticky == null) return Double.NaN;
            int tenths = sticky.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            return tenths > 0 ? tenthsToCelsius(tenths) : Double.NaN;
        } catch (Throwable ignored) {
            return Double.NaN;
        }
    }

    public static int readBatteryPercent(Context context) {
        if (context == null) return -1;
        try {
            Intent sticky = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (sticky == null) return -1;
            int level = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            if (level < 0 || scale <= 0) return -1;
            return Math.round((level * 100f) / scale);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static void evaluateDashboardThermalGuard(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean monitorHeat = WazeSettings.isActive(WazePatchFeature.THERMAL_SAFETY_MONITOR)
                || WazeSettings.isActive(WazePatchFeature.LONG_TRIP_HEAT_ALERT);
        if (!monitorHeat) return;

        double tempC = readBatteryTemperatureCelsius(activity);
        if (!isThermalOverheat(tempC)) return;

        Window w = activity.getWindow();
        if (w != null) {
            try {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp.screenBrightness < 0f || lp.screenBrightness > 0.65f) {
                    lp.screenBrightness = 0.65f;
                    w.setAttributes(lp);
                }
            } catch (Throwable ignored) {}
        }

        long now = SystemClock.elapsedRealtime();
        if (lastThermalWarningElapsedMs == 0L || (now - lastThermalWarningElapsedMs) >= THERMAL_WARN_COOLDOWN_MS) {
            lastThermalWarningElapsedMs = now;
            boolean vi = WazeSettings.isVietnamese();
            String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
            String msg = String.format(Locale.US,
                    AuroraI18n.localize(langMode,
                            "⚠️ Dashboard Heat Guard: Battery at %.1f°C (>= 43.0°C). Stepped down screen brightness to protect battery.",
                            "⚠️ Cảnh báo nhiệt taplo: Pin đạt %.1f°C (>= 43.0°C). Đã hạ nhẹ độ sáng để bảo vệ pin."),
                    tempC);
            Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
        }
    }

    public static void applyBurnInProtectionToView(View target, Context context) {
        if (target == null || context == null) return;
        if (!WazeSettings.isActive(WazePatchFeature.HIGHWAY_OLED_ANTIBURNIN)) {
            target.setAlpha(1.0f);
            target.setTranslationX(0f);
            target.setTranslationY(0f);
            return;
        }
        target.setAlpha(0.45f);
        int maxShift = AuroraMotion.dp(context, 4);
        long minuteStep = SystemClock.elapsedRealtime() / 60_000L;
        int[] offsets = computePixelShiftOffsets(minuteStep, maxShift);
        target.setTranslationX(offsets[0]);
        target.setTranslationY(offsets[1]);
    }

    public static void showHudProjector(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        WazeSettings.init(activity);

        final boolean vi = WazeSettings.isVietnamese();
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
        final Dialog hudDialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);

        final FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(Color.BLACK);

        // Inner projection stage that flips horizontally via setScaleX(-1f) for windshield reflection.
        final LinearLayout stage = new LinearLayout(activity);
        stage.setOrientation(LinearLayout.VERTICAL);
        stage.setGravity(Gravity.CENTER);
        int pad = AuroraMotion.dp(activity, 24);
        stage.setPadding(pad, pad, pad, pad);
        stage.setScaleX(mirrorScaleX(mirroredDefault));

        final TextView headingTv = new TextView(activity);
        headingTv.setText("N · --°");
        headingTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        headingTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);
        headingTv.setGravity(Gravity.CENTER);

        final TextView speedTv = new TextView(activity);
        speedTv.setText("0");
        speedTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        speedTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 108f);
        speedTv.setGravity(Gravity.CENTER);

        final TextView unitAndThermalTv = new TextView(activity);
        unitAndThermalTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        unitAndThermalTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        unitAndThermalTv.setGravity(Gravity.CENTER);

        stage.addView(headingTv);
        stage.addView(speedTv);
        stage.addView(unitAndThermalTv);
        root.addView(stage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Bottom non-mirrored control bar so driver/passenger taps remain intuitive.
        final LinearLayout controlBar = new LinearLayout(activity);
        controlBar.setOrientation(LinearLayout.HORIZONTAL);
        controlBar.setGravity(Gravity.CENTER);
        int barPad = AuroraMotion.dp(activity, 12);
        controlBar.setPadding(barPad, barPad, barPad, barPad);

        final Runnable applyPaletteAndMeta = () -> {
            int accent = NIGHT_PALETTES[paletteIndex % NIGHT_PALETTES.length];
            speedTv.setTextColor(accent);
            headingTv.setTextColor(accent);
            double tC = readBatteryTemperatureCelsius(activity);
            String tempBadge = Double.isFinite(tC)
                    ? String.format(Locale.US, " · %.1f°C%s", tC, isThermalOverheat(tC) ? " ⚠️HOT" : "")
                    : "";
            unitAndThermalTv.setTextColor(isThermalOverheat(tC) ? 0xFFFF3B30 : 0xCCFFFFFF);
            unitAndThermalTv.setText((useMph ? "MPH" : "KM/H")
                    + (mirroredDefault ? " · MIRROR HUD" : " · DIRECT HUD")
                    + tempBadge);
        };

        TextView mirrorBtn = makeHudPillButton(activity,
                AuroraI18n.localize(langMode, "⇄ Mirror", "⇄ Lật Gương"));
        mirrorBtn.setOnClickListener(v -> {
            mirroredDefault = !mirroredDefault;
            stage.setScaleX(mirrorScaleX(mirroredDefault));
            applyPaletteAndMeta.run();
        });

        TextView colorBtn = makeHudPillButton(activity,
                AuroraI18n.localize(langMode, "🎨 Color", "🎨 Màu"));
        colorBtn.setOnClickListener(v -> {
            paletteIndex = (paletteIndex + 1) % NIGHT_PALETTES.length;
            applyPaletteAndMeta.run();
        });

        TextView unitBtn = makeHudPillButton(activity, "km/h · mph");
        unitBtn.setOnClickListener(v -> {
            useMph = !useMph;
            applyPaletteAndMeta.run();
        });

        TextView exitBtn = makeHudPillButton(activity,
                AuroraI18n.localize(langMode, "✕ Exit", "✕ Thoát"));
        exitBtn.setOnClickListener(v -> hudDialog.dismiss());

        controlBar.addView(mirrorBtn);
        controlBar.addView(colorBtn);
        controlBar.addView(unitBtn);
        controlBar.addView(exitBtn);

        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        barLp.bottomMargin = AuroraMotion.dp(activity, 16);
        root.addView(controlBar, barLp);

        applyPaletteAndMeta.run();

        final float[] smoothedSpeedMps = new float[]{0f};
        final LocationManager lm = (LocationManager) activity.getSystemService(Context.LOCATION_SERVICE);
        final LocationListener listener = new LocationListener() {
            @Override
            public void onLocationChanged(Location loc) {
                if (loc == null) return;
                float rawMps = loc.hasSpeed() ? Math.max(0f, loc.getSpeed()) : 0f;
                smoothedSpeedMps[0] = (0.65f * rawMps) + (0.35f * smoothedSpeedMps[0]);
                int displaySpeed = Math.round(smoothedSpeedMps[0] * (useMph ? 2.236936f : 3.6f));
                speedTv.setText(String.valueOf(displaySpeed));
                if (loc.hasBearing()) {
                    float b = loc.getBearing();
                    headingTv.setText(String.format(Locale.US, "%s · %d°", cardinalHeading(b), Math.round(b)));
                }
                applyPaletteAndMeta.run();
            }

            @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
            @Override public void onProviderEnabled(String provider) {}
            @Override public void onProviderDisabled(String provider) {}
        };

        try {
            if (lm != null) {
                Location last = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (last != null) listener.onLocationChanged(last);
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500L, 0f, listener);
            }
        } catch (Throwable ignored) {}

        // Periodic 30s OLED burn-in pixel-shift + thermal check loop while HUD is active.
        final Handler handler = new Handler(Looper.getMainLooper());
        final long[] stepCounter = new long[]{0L};
        final int shiftRadiusPx = AuroraMotion.dp(activity, 7);
        final Runnable burnInAndThermalLoop = new Runnable() {
            @Override
            public void run() {
                if (!hudDialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                stepCounter[0]++;
                int[] shift = computePixelShiftOffsets(stepCounter[0], shiftRadiusPx);
                stage.setTranslationX(shift[0]);
                stage.setTranslationY(shift[1]);
                controlBar.setAlpha(0.42f);
                evaluateDashboardThermalGuard(activity);
                applyPaletteAndMeta.run();
                handler.postDelayed(this, 30_000L);
            }
        };

        hudDialog.setOnDismissListener(d -> {
            handler.removeCallbacks(burnInAndThermalLoop);
            if (lm != null) {
                try {
                    lm.removeUpdates(listener);
                } catch (Throwable ignored) {}
            }
        });

        hudDialog.setContentView(root);
        if (hudDialog.getWindow() != null) {
            hudDialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            WindowManager.LayoutParams lp = hudDialog.getWindow().getAttributes();
            double tC = readBatteryTemperatureCelsius(activity);
            lp.screenBrightness = isThermalOverheat(tC) ? 0.65f : 0.92f;
            hudDialog.getWindow().setAttributes(lp);
        }
        hudDialog.show();
        handler.postDelayed(burnInAndThermalLoop, 30_000L);
    }

    private static TextView makeHudPillButton(Context ctx, String label) {
        TextView btn = new TextView(ctx);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        int padH = AuroraMotion.dp(ctx, 12);
        int padV = AuroraMotion.dp(ctx, 8);
        btn.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x33FFFFFF);
        bg.setCornerRadius(999f);
        bg.setStroke(Math.max(1, AuroraMotion.dp(ctx, 1)), 0x6633CCFF);
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = AuroraMotion.dp(ctx, 5);
        lp.rightMargin = AuroraMotion.dp(ctx, 5);
        btn.setLayoutParams(lp);
        return btn;
    }
}
