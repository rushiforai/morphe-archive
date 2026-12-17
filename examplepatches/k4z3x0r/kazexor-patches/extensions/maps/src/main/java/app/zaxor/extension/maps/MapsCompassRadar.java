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
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

/**
 * 100% offline Stationary Digital Compass & Parked-Car Straight-Line Radar using
 * Android's Sensor.TYPE_ROTATION_VECTOR (zero GPS motion required, zero network calls).
 */
public final class MapsCompassRadar {
    private static final String[] CARDINALS_EN = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private static final String[] CARDINALS_VI = {"B", "ĐB", "Đ", "ĐN", "N", "TN", "T", "TB"};
    private static final double EARTH_RADIUS_M = 6_371_000.0;
    private static volatile java.lang.ref.WeakReference<AlertDialog> activeDialog;

    private MapsCompassRadar() {}

    public static void dismissDialog() {
        java.lang.ref.WeakReference<AlertDialog> ref = activeDialog;
        activeDialog = null;
        AlertDialog d = ref != null ? ref.get() : null;
        if (d != null) {
            try { if (d.isShowing()) d.dismiss(); } catch (Throwable ignored) {}
        }
    }

    /** Normalizes any degree angle into [0, 360). */
    public static float normalizeDegrees(float deg) {
        if (!Float.isFinite(deg)) return 0f;
        float v = deg % 360f;
        return v < 0f ? v + 360f : v;
    }

    /** Returns 8-way cardinal direction label for azimuth in [0, 360). */
    public static String cardinalLabel(float azimuthDeg, boolean vi) {
        int idx = Math.round(normalizeDegrees(azimuthDeg) / 45f) % 8;
        return vi ? CARDINALS_VI[idx] : CARDINALS_EN[idx];
    }

    /** Computes great-circle initial bearing in degrees [0, 360) from (lat1,lng1) to (lat2,lng2). */
    public static double bearingDegrees(double lat1, double lng1, double lat2, double lng2) {
        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double dLon = Math.toRadians(lng2 - lng1);
        double y = Math.sin(dLon) * Math.cos(phi2);
        double x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(dLon);
        double deg = Math.toDegrees(Math.atan2(y, x));
        return (deg + 360.0) % 360.0;
    }

    /** Computes Haversine straight-line distance in meters between two WGS-84 coordinates. */
    public static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        return 2.0 * EARTH_RADIUS_M * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
    }

    public static String formatDistance(double meters) {
        return formatDistance(meters, ZaxorMapsPrefs.HUD_IMPERIAL);
    }

    public static String formatDistance(double meters, boolean imperial) {
        if (!Double.isFinite(meters) || meters < 0.0) return imperial ? "0 ft" : "0 m";
        if (imperial) {
            if (meters < 160.9344) return Math.round(meters * 3.28084) + " ft";
            return String.format(Locale.US, "%.2f mi", meters / 1609.344);
        }
        if (meters < 1000.0) return Math.round(meters) + " m";
        return String.format(Locale.US, "%.2f km", meters / 1000.0);
    }

    /** Opens a live Stationary Compass & Parked-Car Radar modal cleanly wired to Sensor.TYPE_ROTATION_VECTOR. */
    public static void showDialog(final Activity activity, final double curLat, final double curLng, final boolean hasCurLoc) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        dismissDialog();
        final boolean vi = MapsI18n.isVietnamese(activity);
        final float d = activity.getResources().getDisplayMetrics().density;

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(Math.round(24 * d), Math.round(18 * d), Math.round(24 * d), Math.round(12 * d));

        final TextView arrow = new TextView(activity);
        arrow.setText("▲");
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 52f);
        arrow.setTextColor(0xFF4285F4);
        arrow.setGravity(Gravity.CENTER);
        box.addView(arrow);

        final TextView headingTv = new TextView(activity);
        headingTv.setText("---°");
        headingTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        headingTv.setTypeface(Typeface.DEFAULT_BOLD);
        headingTv.setGravity(Gravity.CENTER);
        box.addView(headingTv);

        final TextView carTv = new TextView(activity);
        carTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        carTv.setGravity(Gravity.CENTER);
        carTv.setPadding(0, Math.round(10 * d), 0, 0);
        box.addView(carTv);

        final double[] parked = MapsParkingSpot.getSpotCoords(activity);
        final boolean hasRadar = parked != null && hasCurLoc;
        if (hasRadar) {
            double dist = distanceMeters(curLat, curLng, parked[0], parked[1]);
            double brg = bearingDegrees(curLat, curLng, parked[0], parked[1]);
            carTv.setText(MapsI18n.t(activity,
                    "Xe đang đỗ cách " + formatDistance(dist) + " (hướng " + Math.round(brg) + "°)",
                    "Parked car: " + formatDistance(dist) + " away (bearing " + Math.round(brg) + "°)"));
        } else {
            carTv.setText(MapsI18n.t(activity,
                    "Lưu vị trí đỗ xe để kích hoạt Radar chỉ hướng xe theo đường chim bay",
                    "Save a Parking Spot to enable straight-line Parked-Car Radar"));
        }

        final SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
        final Sensor rot = sm != null ? sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) : null;
        final float[] rotMat = new float[9];
        final float[] remappedMat = new float[9];
        final float[] orient = new float[3];
        final SensorEventListener listener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                if (event == null || event.values == null) return;
                try {
                    SensorManager.getRotationMatrixFromVector(rotMat, event.values);
                    int dispRot = android.view.Surface.ROTATION_0;
                    try {
                        android.view.WindowManager wm = (android.view.WindowManager) activity.getSystemService(Context.WINDOW_SERVICE);
                        if (wm != null && wm.getDefaultDisplay() != null) {
                            dispRot = wm.getDefaultDisplay().getRotation();
                        }
                    } catch (Throwable ignored) {}
                    float[] activeMat = rotMat;
                    if (dispRot == android.view.Surface.ROTATION_90) {
                        SensorManager.remapCoordinateSystem(rotMat, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remappedMat);
                        activeMat = remappedMat;
                    } else if (dispRot == android.view.Surface.ROTATION_180) {
                        SensorManager.remapCoordinateSystem(rotMat, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remappedMat);
                        activeMat = remappedMat;
                    } else if (dispRot == android.view.Surface.ROTATION_270) {
                        SensorManager.remapCoordinateSystem(rotMat, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remappedMat);
                        activeMat = remappedMat;
                    }
                    SensorManager.getOrientation(activeMat, orient);
                    float azimuth = normalizeDegrees((float) Math.toDegrees(orient[0]));
                    int degDisplay = Math.round(azimuth) % 360;
                    headingTv.setText(String.format(Locale.US, "%03d° %s",
                            degDisplay, cardinalLabel(azimuth, vi)));
                    if (hasRadar) {
                        double targetBrg = bearingDegrees(curLat, curLng, parked[0], parked[1]);
                        float rel = normalizeDegrees((float) targetBrg - azimuth);
                        arrow.setRotation(rel);
                        arrow.setTextColor(0xFF10B981);
                    } else {
                        arrow.setRotation(-azimuth);
                        arrow.setTextColor(0xFF4285F4);
                    }
                } catch (Throwable ignored) {}
            }
            @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
        };
        box.addOnAttachStateChangeListener(new android.view.View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(android.view.View v) {}
            @Override public void onViewDetachedFromWindow(android.view.View v) {
                if (sm != null) {
                    try { sm.unregisterListener(listener); } catch (Throwable ignored) {}
                }
            }
        });
        if (sm == null || rot == null) {
            headingTv.setText(MapsI18n.t(activity, "Không có cảm biến La bàn", "No Compass sensor"));
        }

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "La bàn số & Radar tìm xe đỗ", "Digital Compass & Parked-Car Radar"))
                .setView(box)
                .setPositiveButton(MapsI18n.t(activity, "Đóng", "Close"), null)
                .create();
        dialog.setOnShowListener(d1 -> {
            if (sm != null && rot != null) {
                try { sm.registerListener(listener, rot, SensorManager.SENSOR_DELAY_UI); } catch (Throwable ignored) {}
            }
        });
        dialog.setOnDismissListener(d2 -> {
            java.lang.ref.WeakReference<AlertDialog> cur = activeDialog;
            if (cur != null && cur.get() == dialog) {
                activeDialog = null;
            }
            if (sm != null) {
                try { sm.unregisterListener(listener); } catch (Throwable ignored) {}
            }
        });
        MapsWindowSecurity.secureDialog(activity, dialog);
        activeDialog = new java.lang.ref.WeakReference<>(dialog);
        try {
            dialog.show();
        } catch (Throwable t) {
            java.lang.ref.WeakReference<AlertDialog> cur = activeDialog;
            if (cur != null && cur.get() == dialog) {
                activeDialog = null;
            }
            if (sm != null) {
                try { sm.unregisterListener(listener); } catch (Throwable ignored) {}
            }
        }
    }
}
