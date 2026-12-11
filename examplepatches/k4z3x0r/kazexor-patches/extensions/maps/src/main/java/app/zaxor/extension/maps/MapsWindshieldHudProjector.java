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
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * 100% original KazeXor Windshield HUD Mirror Projection Engine.
 *
 * <p>Projects a pure-#000000 OLED, horizontally mirrored ({@code scaleX = -1f}) cockpit display
 * onto a car windshield at night so reflections read naturally without any external HUD hardware.
 * Integrates live EMA-smoothed GPS speed, speed-limit color shifts, compass bearing, road grade %,
 * upcoming speed-camera radar countdown, GNSS dead-reckoning status, and arrival alarm distance.
 */
public final class MapsWindshieldHudProjector {
    public static final String TAG_WINDSHIELD = "zaxor_maps_windshield_hud";

    public static final int PALETTE_CYAN = 0;
    public static final int PALETTE_AMBER = 1;
    public static final int PALETTE_WHITE = 2;
    public static final int PALETTE_RED = 3;

    private static final float SPEED_EMA_ALPHA = 0.35f;

    private static volatile boolean active = false;
    private static volatile boolean mirrored = true;
    private static volatile boolean hasSmoothedSpeed = false;
    private static volatile float smoothedSpeedKmh = 0f;
    private static volatile float savedBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    private static volatile boolean brightnessBoosted = false;

    private MapsWindshieldHudProjector() {}

    public static boolean isActive() {
        return active && ZaxorMapsPrefs.windshieldHudPatched() && !ZaxorMapsPrefs.isMasterPaused();
    }

    public static boolean isMirrored() {
        return mirrored;
    }

    public static int clampPalette(int mode) {
        if (mode < PALETTE_CYAN || mode > PALETTE_RED) return PALETTE_CYAN;
        return mode;
    }

    public static int resolvePaletteColor(int mode) {
        switch (clampPalette(mode)) {
            case PALETTE_AMBER: return 0xFFFFB300;
            case PALETTE_WHITE: return 0xFFFFFFFF;
            case PALETTE_RED: return 0xFFFF5252;
            case PALETTE_CYAN:
            default: return 0xFF22D3EE;
        }
    }

    public static String paletteLabel(int mode, boolean vi) {
        switch (clampPalette(mode)) {
            case PALETTE_AMBER: return vi ? "Hổ phách (Chống chói đêm)" : "Amber (Night Vision)";
            case PALETTE_WHITE: return vi ? "Trắng sáng thuần" : "Pure White";
            case PALETTE_RED: return vi ? "Đỏ buồng lái" : "Cockpit Red";
            case PALETTE_CYAN:
            default: return vi ? "Xanh ngọc (Emerald Cyan)" : "Emerald Cyan";
        }
    }

    /** Exponential moving average filter smoothing noisy GPS speed jitter. */
    public static float smoothSpeedKmh(float prevKmh, float rawKmh, boolean hasPrev) {
        float clampedRaw = Math.max(0f, Math.min(400f, Float.isNaN(rawKmh) ? 0f : rawKmh));
        if (!hasPrev || clampedRaw < 1.5f) return clampedRaw < 1.0f ? 0f : clampedRaw;
        return prevKmh + SPEED_EMA_ALPHA * (clampedRaw - prevKmh);
    }

    /** Returns luminous readout color shifting to amber/red when approaching or exceeding limit. */
    public static int computeSpeedReadoutColor(float speedKmh, int limitKmh, int baseColor) {
        if (limitKmh <= 0) return baseColor;
        if (speedKmh > limitKmh + 3f) return 0xFFFF3B30;
        if (speedKmh >= limitKmh - 5f) return 0xFFFFB300;
        return baseColor;
    }

    public static void toggle(Activity activity) {
        if (active) {
            deactivate(activity);
        } else {
            activate(activity, ZaxorMapsPrefs.WINDSHIELD_MIRROR_DEFAULT);
        }
    }

    public static void activate(Activity activity, boolean mirrorMode) {
        if (!ZaxorMapsPrefs.windshieldHudPatched() || ZaxorMapsPrefs.isMasterPaused()) return;
        active = true;
        mirrored = mirrorMode;
        hasSmoothedSpeed = false;
        smoothedSpeedKmh = 0f;
        ZaxorMapsPrefs.recordHit("windshield_hud.activated");
        if (activity != null) {
            syncOverlay(activity, MapsLiveHud.getLastLocation());
            MapsLiveHud.ensureTelemetryRunning(activity);
        }
    }

    public static void deactivate(Activity activity) {
        active = false;
        hasSmoothedSpeed = false;
        smoothedSpeedKmh = 0f;
        if (activity != null) {
            removeOverlay(activity);
            restoreBrightness(activity);
        }
    }

    public static void syncOverlay(final Activity activity, final Location loc) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isActive() || MapsAppLock.isLockedOrUnauthenticated(activity)) {
            removeOverlay(activity);
            restoreBrightness(activity);
            return;
        }
        if (loc != null && loc.hasSpeed()) {
            float rawKmh = Math.max(0f, loc.getSpeed() * 3.6f);
            smoothedSpeedKmh = smoothSpeedKmh(smoothedSpeedKmh, rawKmh, hasSmoothedSpeed);
            hasSmoothedSpeed = true;
        }
        activity.runOnUiThread(() -> {
            try {
                Window w = activity.getWindow();
                if (w == null) return;
                View rawDecor = w.getDecorView();
                if (!(rawDecor instanceof ViewGroup)) return;
                ViewGroup decor = (ViewGroup) rawDecor;
                applyHudBrightness(activity);

                View overlay = decor.findViewWithTag(TAG_WINDSHIELD);
                if (overlay == null) {
                    overlay = buildOverlay(activity);
                    decor.addView(overlay, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));
                }
                updateOverlay(overlay, loc);
            } catch (Throwable ignored) {}
        });
    }

    private static View buildOverlay(final Activity activity) {
        final float d = activity.getResources().getDisplayMetrics().density;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));

        FrameLayout root = new FrameLayout(activity);
        root.setTag(TAG_WINDSHIELD);
        root.setBackgroundColor(Color.BLACK);
        root.setClickable(true);
        root.setFocusable(true);
        root.setElevation(42f * d);

        // Mirrored projection canvas container (reflected naturally on car windshield)
        LinearLayout proj = new LinearLayout(activity);
        proj.setTag("proj_box");
        proj.setOrientation(LinearLayout.VERTICAL);
        proj.setGravity(Gravity.CENTER);
        proj.setPadding(Math.round(24 * d), Math.round(36 * d), Math.round(24 * d), Math.round(92 * d));

        TextView modeBadge = new TextView(activity);
        modeBadge.setTag("ws_mode");
        modeBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        modeBadge.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        modeBadge.setGravity(Gravity.CENTER);
        proj.addView(modeBadge);

        TextView speedTv = new TextView(activity);
        speedTv.setTag("ws_speed");
        speedTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 96f);
        speedTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        speedTv.setGravity(Gravity.CENTER);
        proj.addView(speedTv);

        TextView unitTv = new TextView(activity);
        unitTv.setTag("ws_unit");
        unitTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        unitTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        unitTv.setGravity(Gravity.CENTER);
        proj.addView(unitTv);

        TextView alertTv = new TextView(activity);
        alertTv.setTag("ws_alert");
        alertTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        alertTv.setTypeface(Typeface.DEFAULT_BOLD);
        alertTv.setGravity(Gravity.CENTER);
        alertTv.setPadding(0, Math.round(14 * d), 0, Math.round(6 * d));
        proj.addView(alertTv);

        TextView telemetryTv = new TextView(activity);
        telemetryTv.setTag("ws_telemetry");
        telemetryTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        telemetryTv.setTypeface(Typeface.MONOSPACE);
        telemetryTv.setGravity(Gravity.CENTER);
        telemetryTv.setPadding(0, Math.round(8 * d), 0, 0);
        proj.addView(telemetryTv);

        root.addView(proj, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // Bottom non-mirrored touch bar so driver can flip mirror, switch color, or exit cleanly
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(Math.round(12 * d), Math.round(10 * d), Math.round(12 * d), Math.round(18 * d));

        bar.addView(makeChip(activity, d, vi ? "Lật Gương" : "Flip Mirror", v -> {
            mirrored = !mirrored;
            syncOverlay(activity, MapsLiveHud.getLastLocation());
        }));
        bar.addView(makeChip(activity, d, vi ? "Đổi Màu" : "Color", v -> {
            int next = (ZaxorMapsPrefs.WINDSHIELD_HUD_COLOR + 1) % 4;
            ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_WINDSHIELD_HUD_COLOR, next);
            syncOverlay(activity, MapsLiveHud.getLastLocation());
        }));
        bar.addView(makeChip(activity, d, vi ? "Thoát HUD" : "Exit HUD", v -> deactivate(activity)));

        root.addView(bar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM));
        return root;
    }

    private static View makeChip(Activity activity, float d, String label, View.OnClickListener onClick) {
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextColor(0xFF94A3B8);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(Math.round(14 * d), Math.round(8 * d), Math.round(14 * d), Math.round(8 * d));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF0A0F1A);
        bg.setCornerRadius(16 * d);
        bg.setStroke(Math.max(1, Math.round(d)), 0xFF334155);
        tv.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = Math.round(6 * d);
        lp.rightMargin = Math.round(6 * d);
        tv.setLayoutParams(lp);
        tv.setOnClickListener(onClick);
        return tv;
    }

    private static void updateOverlay(View overlay, Location loc) {
        View proj = overlay.findViewWithTag("proj_box");
        TextView modeTv = overlay.findViewWithTag("ws_mode");
        TextView speedTv = overlay.findViewWithTag("ws_speed");
        TextView unitTv = overlay.findViewWithTag("ws_unit");
        TextView alertTv = overlay.findViewWithTag("ws_alert");
        TextView telemetryTv = overlay.findViewWithTag("ws_telemetry");
        if (proj == null || speedTv == null || unitTv == null || alertTv == null || telemetryTv == null) return;

        proj.setScaleX(mirrored ? -1f : 1f);
        int baseColor = resolvePaletteColor(ZaxorMapsPrefs.WINDSHIELD_HUD_COLOR);

        boolean imperial = ZaxorMapsPrefs.HUD_IMPERIAL;
        float kmh = hasSmoothedSpeed ? smoothedSpeedKmh
                : (loc != null && loc.hasSpeed() ? Math.max(0f, loc.getSpeed() * 3.6f) : 0f);
        int shownSpeed = imperial ? Math.round(kmh * 0.621371f) : Math.round(kmh);
        int limitKmh = ZaxorMapsPrefs.SPEED_ALERT_KMH;
        int speedColor = computeSpeedReadoutColor(kmh, limitKmh, baseColor);

        if (modeTv != null) {
            modeTv.setTextColor(0x99FFFFFF & baseColor);
            modeTv.setText(mirrored ? "X0R WINDSHIELD HUD  [MIRROR]" : "X0R COCKPIT HUD  [DIRECT]");
        }
        speedTv.setTextColor(speedColor);
        speedTv.setText(String.valueOf(shownSpeed));
        unitTv.setTextColor(baseColor);
        unitTv.setText(imperial ? "MPH" : "KM/H");

        StringBuilder alert = new StringBuilder();
        String cam = MapsSpeedCameraRadar.hudBadge();
        String vm = MapsVietmapWidget.hudBadge();
        String alarm = MapsGeoFenceAndDestinationWakeAlarmEngine.hudBadge();
        if (!cam.isEmpty()) alert.append("[").append(cam).append("] ");
        if (!vm.isEmpty()) alert.append("[").append(vm).append("] ");
        if (!alarm.isEmpty()) alert.append("[").append(alarm).append("] ");
        if (limitKmh > 0) alert.append("LIM ").append(limitKmh);
        alertTv.setTextColor(alert.length() > 0 ? 0xFFFFB300 : 0xFF334155);
        alertTv.setText(alert.length() > 0 ? alert.toString().trim() : "CLEAR AHEAD");

        String heading = (loc != null && loc.hasBearing()) ? MapsLiveHud.formatBearing(loc.getBearing()) : "--";
        String slope = MapsElevationAndSlopeHud.hudSegment(imperial);
        String gnss = MapsGnssSatelliteAndTunnelDeadReckoningEngine.hudBadge();
        String gBadge = MapsCornerAndGForceTelemetryEngine.hudBadge();
        StringBuilder meta = new StringBuilder(heading);
        if (!slope.isEmpty()) meta.append("  \u00B7  ").append(slope);
        if (!gnss.isEmpty()) meta.append("  \u00B7  ").append(gnss);
        if (!gBadge.isEmpty()) meta.append("  \u00B7  ").append(gBadge);
        telemetryTv.setTextColor(baseColor);
        telemetryTv.setText(meta.toString());
    }

    private static void applyHudBrightness(Activity activity) {
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            if (!brightnessBoosted) {
                WindowManager.LayoutParams lp = w.getAttributes();
                savedBrightness = lp.screenBrightness;
                lp.screenBrightness = 0.92f;
                w.setAttributes(lp);
                brightnessBoosted = true;
            }
        } catch (Throwable ignored) {}
    }

    private static void restoreBrightness(Activity activity) {
        if (!brightnessBoosted) return;
        brightnessBoosted = false;
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.screenBrightness = savedBrightness;
            w.setAttributes(lp);
        } catch (Throwable ignored) {}
    }

    private static void removeOverlay(final Activity activity) {
        activity.runOnUiThread(() -> {
            try {
                Window w = activity.getWindow();
                if (w == null) return;
                View rawDecor = w.getDecorView();
                if (!(rawDecor instanceof ViewGroup)) return;
                ViewGroup decor = (ViewGroup) rawDecor;
                View existing = decor.findViewWithTag(TAG_WINDSHIELD);
                if (existing != null) decor.removeView(existing);
            } catch (Throwable ignored) {}
        });
    }

    public static String statusSummary(boolean vi) {
        if (!isActive()) {
            return vi ? "Tắt (Chạm để chiếu ngược lên kính lái)" : "Off (Tap to project mirrored windshield HUD)";
        }
        return String.format(Locale.US, "%s · %s",
                mirrored ? "MIRROR" : "DIRECT",
                paletteLabel(ZaxorMapsPrefs.WINDSHIELD_HUD_COLOR, vi));
    }
}
