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
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * 100% clean-room KazeXor Floating Virtual GPS Joystick & Route Step Simulator
 * plus 1-Tap Ephemeral Privacy Session Auto-Purge on exit.
 */
public final class MapsJoystickAndEphemeralEngine {

    private static final String TAG_JOYSTICK = "zaxor_maps_gps_joystick";
    private static final double METERS_PER_DEG_LAT = 111_320.0;

    private MapsJoystickAndEphemeralEngine() {}

    /**
     * Pure-JVM coordinate step calculator moving (lat, lon) by stepMeters along headingDeg (0=N, 90=E).
     */
    public static double[] stepCoordinate(double lat, double lon, double stepMeters, double headingDeg) {
        double rad = Math.toRadians(headingDeg);
        double dLat = (stepMeters * Math.cos(rad)) / METERS_PER_DEG_LAT;
        double cosLat = Math.max(0.01, Math.cos(Math.toRadians(lat)));
        double dLon = (stepMeters * Math.sin(rad)) / (METERS_PER_DEG_LAT * cosLat);
        double nextLat = Math.max(-85.0, Math.min(85.0, lat + dLat));
        double nextLon = lon + dLon;
        if (nextLon > 180.0) nextLon -= 360.0;
        if (nextLon < -180.0) nextLon += 360.0;
        return new double[]{nextLat, nextLon};
    }

    public static double[] parseCoordString(String raw) {
        if (raw == null || raw.trim().isEmpty()) return new double[]{21.028511, 105.854165};
        String[] parts = raw.split(",");
        if (parts.length >= 2) {
            try {
                return new double[]{
                        Double.parseDouble(parts[0].trim()),
                        Double.parseDouble(parts[1].trim())
                };
            } catch (Throwable ignored) {}
        }
        return new double[]{21.028511, 105.854165};
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.isMasterPaused()
                || !ZaxorMapsPrefs.joystickAndEphemeralPatched()
                || !ZaxorMapsPrefs.GPS_JOYSTICK_ENABLED) {
            removeJoystick(activity);
            return;
        }
        attachJoystick(activity);
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeJoystick(activity);
    }

    /** Purges temporary local session trails & notes when Ephemeral Privacy Session is enabled. */
    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.joystickAndEphemeralPatched()
                && ZaxorMapsPrefs.EPHEMERAL_PRIVACY_SESSION
                && activity.isFinishing()) {
            try {
                MapsQuickNotes.clearAll(activity);
                ZaxorMapsPrefs.recordHit("privacy.ephemeral_purged");
            } catch (Throwable ignored) {}
        }
    }

    private static void attachJoystick(final Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            removeJoystick(activity);

            GridLayout pad = new GridLayout(activity);
            pad.setTag(TAG_JOYSTICK);
            pad.setRowCount(3);
            pad.setColumnCount(3);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xCC0F172A);
            bg.setCornerRadius(dp(activity, 18));
            bg.setStroke(dp(activity, 1), 0x9938BDF8);
            pad.setBackground(bg);
            pad.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

            pad.addView(makeSpacer(activity));
            pad.addView(makeDirBtn(activity, "▲", 0.0));
            pad.addView(makeSpacer(activity));
            pad.addView(makeDirBtn(activity, "◀", 270.0));
            pad.addView(makeCenterBtn(activity));
            pad.addView(makeDirBtn(activity, "▶", 90.0));
            pad.addView(makeSpacer(activity));
            pad.addView(makeDirBtn(activity, "▼", 180.0));
            pad.addView(makeSpacer(activity));

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.BOTTOM | Gravity.START;
            lp.leftMargin = dp(activity, 12);
            lp.bottomMargin = dp(activity, 260);
            root.addView(pad, lp);
        } catch (Throwable ignored) {}
    }

    private static View makeSpacer(Context ctx) {
        View v = new View(ctx);
        v.setLayoutParams(new ViewGroup.LayoutParams(dp(ctx, 28), dp(ctx, 28)));
        return v;
    }

    private static TextView makeDirBtn(final Activity activity, String arrow, final double headingDeg) {
        TextView tv = new TextView(activity);
        tv.setText(arrow);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(0xFFE0F2FE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setLayoutParams(new ViewGroup.LayoutParams(dp(activity, 32), dp(activity, 32)));
        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                double[] cur = parseCoordString(ZaxorMapsPrefs.VIRTUAL_LOC_COORDS);
                double stepM = Math.max(5.0, ZaxorMapsPrefs.GPS_JOYSTICK_STEP_M);
                double[] next = stepCoordinate(cur[0], cur[1], stepM, headingDeg);
                String formatted = String.format(Locale.US, "%.6f, %.6f", next[0], next[1]);
                ZaxorMapsPrefs.setString(activity, ZaxorMapsPrefs.KEY_VIRTUAL_LOC_COORDS, formatted);
                if (ZaxorMapsPrefs.VIRTUAL_LOC_MODE == MapsVirtualLocation.MODE_OFF) {
                    ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_VIRTUAL_LOC_MODE, MapsVirtualLocation.MODE_TELEPORT);
                }
                ZaxorMapsPrefs.recordHit("joystick.step");
            }
        });
        return tv;
    }

    private static TextView makeCenterBtn(final Activity activity) {
        TextView tv = new TextView(activity);
        tv.setText("●");
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(0xFF14B8A6);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setLayoutParams(new ViewGroup.LayoutParams(dp(activity, 32), dp(activity, 32)));
        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int next = ZaxorMapsPrefs.GPS_JOYSTICK_STEP_M == 15 ? 50
                        : (ZaxorMapsPrefs.GPS_JOYSTICK_STEP_M == 50 ? 150 : 15);
                ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_GPS_JOYSTICK_STEP_M, next);
                Toast.makeText(activity, "Joystick step: " + next + "m", Toast.LENGTH_SHORT).show();
            }
        });
        return tv;
    }

    private static void removeJoystick(Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            View v = root.findViewWithTag(TAG_JOYSTICK);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
