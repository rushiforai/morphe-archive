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
import android.location.Location;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * 100% offline GPS Altitude, Road Grade (%) &amp; Mountain Steep-Slope Telemetry Engine.
 * Smooths raw GPS elevation with an EMA filter, computes road slope over &gt;= 15m horizontal
 * steps to reject stationary jitter, tracks total ascent/descent/peak elevation, and raises
 * a steep-grade warning when |grade| &gt;= 8.0%.
 */
public final class MapsElevationAndSlopeHud {
    private static final double EMA_ALPHA = 0.25;
    private static final double MIN_STEP_DISTANCE_M = 15.0;
    private static final double MAX_PLAUSIBLE_GRADE_PCT = 45.0;
    public static final double STEEP_GRADE_THRESHOLD_PCT = 8.0;
    private static final double METERS_TO_FEET = 3.28084;

    private static boolean hasFix = false;
    private static double smoothedAltitudeM = 0.0;
    private static double prevRefLat = 0.0;
    private static double prevRefLng = 0.0;
    private static double prevRefAltM = 0.0;
    private static double currentGradePct = 0.0;
    private static double totalAscentM = 0.0;
    private static double totalDescentM = 0.0;
    private static double peakAltitudeM = Double.NEGATIVE_INFINITY;
    private static double minAltitudeM = Double.POSITIVE_INFINITY;

    private MapsElevationAndSlopeHud() {}

    public static synchronized void reset() {
        hasFix = false;
        smoothedAltitudeM = 0.0;
        prevRefLat = 0.0;
        prevRefLng = 0.0;
        prevRefAltM = 0.0;
        currentGradePct = 0.0;
        totalAscentM = 0.0;
        totalDescentM = 0.0;
        peakAltitudeM = Double.NEGATIVE_INFINITY;
        minAltitudeM = Double.POSITIVE_INFINITY;
    }

    /** Feeds a live Android Location fix into the altitude &amp; slope filter. */
    public static void onLocationFix(Location loc) {
        if (loc == null || !loc.hasAltitude()) return;
        onSample(loc.getLatitude(), loc.getLongitude(), loc.getAltitude());
    }

    /** Pure deterministic sample entry point for live GPS and unit tests. */
    public static synchronized void onSample(double lat, double lng, double rawAltitudeM) {
        if (!MapsParkingSpot.isValidLatLng(lat, lng)) return;
        if (Double.isNaN(rawAltitudeM) || Double.isInfinite(rawAltitudeM)) return;
        if (rawAltitudeM < -500.0 || rawAltitudeM > 9000.0) return;

        if (!hasFix) {
            hasFix = true;
            smoothedAltitudeM = rawAltitudeM;
            prevRefLat = lat;
            prevRefLng = lng;
            prevRefAltM = rawAltitudeM;
            peakAltitudeM = rawAltitudeM;
            minAltitudeM = rawAltitudeM;
            currentGradePct = 0.0;
            return;
        }

        smoothedAltitudeM = EMA_ALPHA * rawAltitudeM + (1.0 - EMA_ALPHA) * smoothedAltitudeM;
        if (smoothedAltitudeM > peakAltitudeM) peakAltitudeM = smoothedAltitudeM;
        if (smoothedAltitudeM < minAltitudeM) minAltitudeM = smoothedAltitudeM;

        double distM = MapsTripComputer.haversineMeters(prevRefLat, prevRefLng, lat, lng);
        if (distM >= MIN_STEP_DISTANCE_M) {
            double deltaH = smoothedAltitudeM - prevRefAltM;
            double grade = (deltaH / distM) * 100.0;
            if (Math.abs(grade) <= MAX_PLAUSIBLE_GRADE_PCT) {
                currentGradePct = grade;
                if (deltaH > 0.5) {
                    totalAscentM += deltaH;
                } else if (deltaH < -0.5) {
                    totalDescentM += (-deltaH);
                }
            }
            prevRefLat = lat;
            prevRefLng = lng;
            prevRefAltM = smoothedAltitudeM;
        }
    }

    public static synchronized boolean hasData() {
        return hasFix;
    }

    public static synchronized double getAltitudeMeters() {
        return hasFix ? smoothedAltitudeM : 0.0;
    }

    public static synchronized double getGradePercent() {
        return hasFix ? currentGradePct : 0.0;
    }

    public static synchronized double getTotalAscentMeters() {
        return totalAscentM;
    }

    public static synchronized double getTotalDescentMeters() {
        return totalDescentM;
    }

    public static synchronized double getPeakAltitudeMeters() {
        return hasFix ? peakAltitudeM : 0.0;
    }

    public static synchronized boolean isSteepGrade() {
        return hasFix && Math.abs(currentGradePct) >= STEEP_GRADE_THRESHOLD_PCT;
    }

    /** Compact HUD badge segment for Live GPS HUD pill. */
    public static synchronized String hudSegment(boolean imperial) {
        if (!hasFix || ZaxorMapsPrefs.isMasterPaused()) return "";
        long altDisp = imperial ? Math.round(smoothedAltitudeM * METERS_TO_FEET) : Math.round(smoothedAltitudeM);
        String unit = imperial ? "ft" : "m";
        String gradeStr = Math.abs(currentGradePct) >= 1.0
                ? String.format(Locale.US, " %+.0f%%", currentGradePct)
                : "";
        String prefix = isSteepGrade() ? "\u26A0 " : "\u25B2 ";
        return prefix + altDisp + unit + gradeStr;
    }

    public static synchronized String formatSummary(boolean vi, boolean imperial) {
        if (!hasFix) {
            return vi
                    ? "Chưa có tín hiệu độ cao GPS. Hãy bật Live GPS HUD hoặc Đồng hồ chuyến đi ngoài trời để bắt đầu đo."
                    : "No GPS altitude fix yet. Enable Live GPS HUD or Trip Computer outdoors to record elevation & slope.";
        }
        double mult = imperial ? METERS_TO_FEET : 1.0;
        String unit = imperial ? "ft" : "m";
        String steep = isSteepGrade()
                ? (vi ? " (CẢNH BÁO DỐC GẮT!)" : " (STEEP GRADE WARNING!)")
                : "";
        if (vi) {
            return String.format(
                    Locale.US,
                    "• Độ cao hiện tại: %.0f %s\n"
                            + "• Độ dốc mặt đường: %+.1f%%%s\n"
                            + "• Đỉnh cao nhất: %.0f %s | Thấp nhất: %.0f %s\n"
                            + "• Tổng leo dốc: +%.0f %s | Tổng đổ đèo: -%.0f %s",
                    smoothedAltitudeM * mult, unit,
                    currentGradePct, steep,
                    peakAltitudeM * mult, unit, minAltitudeM * mult, unit,
                    totalAscentM * mult, unit, totalDescentM * mult, unit);
        }
        return String.format(
                Locale.US,
                "• Current Altitude: %.0f %s\n"
                        + "• Road Grade: %+.1f%%%s\n"
                        + "• Peak: %.0f %s | Min: %.0f %s\n"
                        + "• Total Ascent: +%.0f %s | Total Descent: -%.0f %s",
                smoothedAltitudeM * mult, unit,
                currentGradePct, steep,
                peakAltitudeM * mult, unit, minAltitudeM * mult, unit,
                totalAscentM * mult, unit, totalDescentM * mult, unit);
    }

    public static void showDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(18 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        TextView tv = new TextView(activity);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tv.setText(formatSummary(vi, ZaxorMapsPrefs.HUD_IMPERIAL));
        box.addView(tv);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Độ cao & Độ dốc đèo núi (GPS)" : "Altitude, Road Grade & Slope Telemetry")
                .setView(box)
                .setNeutralButton(vi ? "Đặt lại" : "Reset", (d, w) -> {
                    reset();
                    Toast.makeText(activity, vi ? "Đã đặt lại dữ liệu độ cao!" : "Altitude telemetry reset!", Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(vi ? "Đóng" : "Close", null)
                .show();
    }
}
