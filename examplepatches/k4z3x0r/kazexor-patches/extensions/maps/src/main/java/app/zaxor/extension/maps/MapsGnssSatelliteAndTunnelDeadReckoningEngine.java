/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.location.GnssStatus;
import android.location.Location;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 100% original KazeXor Multi-Constellation GNSS Satellite Skyplot Radar, Anti-Spoofing/Jamming
 * Anomaly Heuristic Monitor &amp; Tunnel Dead-Reckoning Distance Estimator.
 *
 * <p>Uses Android's standard {@link GnssStatus.Callback} (API 29+) when Maps already holds
 * {@code ACCESS_FINE_LOCATION}. Projects live GPS/GLONASS/Galileo/BeiDou/QZSS/NavIC satellites
 * onto a polar skyplot, detects Dual-Frequency L5/E5a locks, flags spoofed/jammed signals, and
 * smoothly dead-reckons estimated tunnel progress when GPS drops mid-drive.
 */
public final class MapsGnssSatelliteAndTunnelDeadReckoningEngine {
    public static final double EARTH_RADIUS_M = 6_371_000.0;
    public static final double TELEPORT_SPEED_MS = 100.0; // > 360 km/h ground jump anomaly
    public static final double TUNNEL_DR_MIN_SPEED_MS = 4.17; // >= 15 km/h
    public static final double TUNNEL_DR_ACTIVATION_SEC = 4.0;
    public static final double TUNNEL_DR_MAX_SEC = 180.0;

    public static final String INTEGRITY_OK = "OK";
    public static final String INTEGRITY_TELEPORT = "TELEPORT_ANOMALY";
    public static final String INTEGRITY_UNIFORM_CN0 = "SPOOF_CN0_ANOMALY";
    public static final String INTEGRITY_JAMMED = "SIGNAL_WEAK_OR_JAM";

    public static final class SatPoint {
        public final int constellation;
        public final int svid;
        public final float azimuthDeg;
        public final float elevationDeg;
        public final float cn0DbHz;
        public final boolean usedInFix;
        public final boolean dualFreqL5;

        public SatPoint(int constellation, int svid, float azimuthDeg, float elevationDeg,
                float cn0DbHz, boolean usedInFix, boolean dualFreqL5) {
            this.constellation = constellation;
            this.svid = svid;
            this.azimuthDeg = azimuthDeg;
            this.elevationDeg = Math.max(0f, Math.min(90f, elevationDeg));
            this.cn0DbHz = Math.max(0f, cn0DbHz);
            this.usedInFix = usedInFix;
            this.dualFreqL5 = dualFreqL5;
        }
    }

    public static final class DeadReckoningEstimate {
        public final double lat;
        public final double lng;
        public final double distanceMeters;
        public final double elapsedSec;

        public DeadReckoningEstimate(double lat, double lng, double distanceMeters, double elapsedSec) {
            this.lat = lat;
            this.lng = lng;
            this.distanceMeters = distanceMeters;
            this.elapsedSec = elapsedSec;
        }
    }

    private static final Object LOCK = new Object();
    private static List<SatPoint> latestSats = Collections.emptyList();
    private static volatile int visibleCount = 0;
    private static volatile int usedCount = 0;
    private static volatile int dualFreqCount = 0;
    private static volatile float avgUsedCn0 = 0f;
    private static volatile String integrityStatus = INTEGRITY_OK;

    private static volatile double lastFixLat = Double.NaN;
    private static volatile double lastFixLng = Double.NaN;
    private static volatile float lastFixBearing = 0f;
    private static volatile float lastFixSpeedMs = 0f;
    private static volatile long lastFixElapsedMs = 0L;

    private static LocationManager locationManager;
    private static GnssStatus.Callback gnssCallback;
    private static boolean listening = false;
    private static WeakReference<Activity> hostActivity = new WeakReference<>(null);
    private static WeakReference<View> skyplotRef = new WeakReference<>(null);
    private static WeakReference<TextView> statsRef = new WeakReference<>(null);

    private MapsGnssSatelliteAndTunnelDeadReckoningEngine() {}

    /** Projects satellite (azimuth, elevation) onto 2D polar skyplot coordinates {x, y}. */
    public static float[] projectPolar(float azimuthDeg, float elevationDeg, float cx, float cy, float radius) {
        float clampedElev = Math.max(0f, Math.min(90f, elevationDeg));
        float r = radius * (1f - clampedElev / 90f);
        double rad = Math.toRadians(azimuthDeg);
        float x = cx + (float) (r * Math.sin(rad));
        float y = cy - (float) (r * Math.cos(rad));
        return new float[] { x, y };
    }

    /** Detects Dual-Frequency L5 / E5a / B2a carrier band (~1176.45 MHz). */
    public static boolean isL5BandFrequencyHz(float carrierFreqHz) {
        return carrierFreqHz >= 1.15e9f && carrierFreqHz <= 1.23e9f;
    }

    /** Evaluates GNSS constellation + motion continuity for spoofing or jamming anomalies. */
    public static String evaluateIntegrity(
            List<SatPoint> sats, double prevLat, double prevLng, double curLat, double curLng, long dtMs, boolean virtualLocActive) {
        if (!virtualLocActive && dtMs >= 1000L
                && MapsParkingSpot.isValidLatLng(prevLat, prevLng)
                && MapsParkingSpot.isValidLatLng(curLat, curLng)) {
            double distM = MapsTripComputer.haversineMeters(prevLat, prevLng, curLat, curLng);
            double impliedMs = distM / (dtMs / 1000.0);
            if (impliedMs > TELEPORT_SPEED_MS) {
                return INTEGRITY_TELEPORT;
            }
        }
        if (sats != null && !sats.isEmpty()) {
            List<Float> usedCn0s = new ArrayList<>();
            float maxCn0 = 0f;
            for (SatPoint s : sats) {
                if (s.cn0DbHz > maxCn0) maxCn0 = s.cn0DbHz;
                if (s.usedInFix && s.cn0DbHz > 0f) usedCn0s.add(s.cn0DbHz);
            }
            if (sats.size() >= 4 && usedCn0s.isEmpty() && maxCn0 < 15f) {
                return INTEGRITY_JAMMED;
            }
            if (usedCn0s.size() >= 6) {
                double sum = 0.0;
                for (float v : usedCn0s) sum += v;
                double mean = sum / usedCn0s.size();
                double var = 0.0;
                for (float v : usedCn0s) {
                    double d = v - mean;
                    var += d * d;
                }
                double std = Math.sqrt(var / usedCn0s.size());
                if (mean > 38.0 && std < 0.35) {
                    return INTEGRITY_UNIFORM_CN0;
                }
            }
        }
        return INTEGRITY_OK;
    }

    /**
     * Predicts estimated position &amp; tunnel distance via gently decaying dead-reckoning
     * when GPS signal drops mid-drive (e.g. entering highway tunnels).
     */
    public static DeadReckoningEstimate projectDeadReckoning(
            double lat, double lng, float bearingDeg, float speedMs, double elapsedDropSec) {
        if (!MapsParkingSpot.isValidLatLng(lat, lng) || speedMs < TUNNEL_DR_MIN_SPEED_MS
                || elapsedDropSec < TUNNEL_DR_ACTIVATION_SEC || elapsedDropSec > TUNNEL_DR_MAX_SEC) {
            return null;
        }
        // Closed-form integral of v0 * exp(-k * t) over [0, T], k = 0.004 /s
        double k = 0.004;
        double distM = (speedMs / k) * (1.0 - Math.exp(-k * elapsedDropSec));
        double angularDist = distM / EARTH_RADIUS_M;
        double brg = Math.toRadians(bearingDeg);
        double lat1 = Math.toRadians(lat);
        double lng1 = Math.toRadians(lng);
        double lat2 = Math.asin(Math.sin(lat1) * Math.cos(angularDist)
                + Math.cos(lat1) * Math.sin(angularDist) * Math.cos(brg));
        double lng2 = lng1 + Math.atan2(
                Math.sin(brg) * Math.sin(angularDist) * Math.cos(lat1),
                Math.cos(angularDist) - Math.sin(lat1) * Math.sin(lat2));
        return new DeadReckoningEstimate(Math.toDegrees(lat2), Math.toDegrees(lng2), distM, elapsedDropSec);
    }

    public static DeadReckoningEstimate currentTunnelEstimate() {
        if (!ZaxorMapsPrefs.gnssSkyplotPatched() || !ZaxorMapsPrefs.TUNNEL_DEAD_RECKONING
                || ZaxorMapsPrefs.isMasterPaused() || lastFixElapsedMs <= 0L) {
            return null;
        }
        double dropSec = (SystemClock.elapsedRealtime() - lastFixElapsedMs) / 1000.0;
        return projectDeadReckoning(lastFixLat, lastFixLng, lastFixBearing, lastFixSpeedMs, dropSec);
    }

    public static void onLocationFix(Location loc) {
        if (loc == null || !ZaxorMapsPrefs.gnssSkyplotPatched() || ZaxorMapsPrefs.isMasterPaused()) return;
        long now = SystemClock.elapsedRealtime();
        long dt = lastFixElapsedMs > 0L ? (now - lastFixElapsedMs) : 0L;
        List<SatPoint> snap;
        synchronized (LOCK) { snap = latestSats; }
        integrityStatus = evaluateIntegrity(
                snap, lastFixLat, lastFixLng, loc.getLatitude(), loc.getLongitude(), dt, MapsVirtualLocation.isActive());
        lastFixLat = loc.getLatitude();
        lastFixLng = loc.getLongitude();
        if (loc.hasBearing()) lastFixBearing = loc.getBearing();
        if (loc.hasSpeed()) lastFixSpeedMs = Math.max(0f, loc.getSpeed());
        lastFixElapsedMs = now;
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        hostActivity = new WeakReference<>(activity);
        if (!ZaxorMapsPrefs.gnssSkyplotPatched() || ZaxorMapsPrefs.isMasterPaused()
                || (!ZaxorMapsPrefs.GNSS_MONITOR_ENABLED && !ZaxorMapsPrefs.TUNNEL_DEAD_RECKONING)) {
            stopGnss();
            return;
        }
        startGnss(activity);
    }

    public static void onActivityPause() {
        stopGnss();
    }

    @SuppressWarnings("deprecation")
    private static synchronized void startGnss(Context ctx) {
        if (listening || ctx == null) return;
        if (ctx.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        Context app = ctx.getApplicationContext();
        LocationManager lm = (LocationManager) (app != null ? app : ctx).getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return;
        locationManager = lm;
        gnssCallback = new GnssStatus.Callback() {
            @Override
            public void onSatelliteStatusChanged(GnssStatus status) {
                if (status == null) return;
                int total = status.getSatelliteCount();
                List<SatPoint> list = new ArrayList<>(total);
                int used = 0;
                int l5 = 0;
                float cn0Sum = 0f;
                for (int i = 0; i < total; i++) {
                    boolean u = status.usedInFix(i);
                    float cn0 = status.getCn0DbHz(i);
                    boolean isL5 = status.hasCarrierFrequencyHz(i) && isL5BandFrequencyHz(status.getCarrierFrequencyHz(i));
                    if (u) {
                        used++;
                        cn0Sum += cn0;
                    }
                    if (isL5) l5++;
                    list.add(new SatPoint(
                            status.getConstellationType(i),
                            status.getSvid(i),
                            status.getAzimuthDegrees(i),
                            status.getElevationDegrees(i),
                            cn0, u, isL5));
                }
                synchronized (LOCK) {
                    latestSats = list;
                }
                visibleCount = total;
                usedCount = used;
                dualFreqCount = l5;
                avgUsedCn0 = used > 0 ? (cn0Sum / used) : 0f;
                integrityStatus = evaluateIntegrity(list, Double.NaN, Double.NaN, Double.NaN, Double.NaN, 0L, MapsVirtualLocation.isActive());
                refreshDialog();
            }
        };
        try {
            lm.registerGnssStatusCallback(gnssCallback, new Handler(Looper.getMainLooper()));
            listening = true;
            ZaxorMapsPrefs.recordHit("gnss.skyplot_active");
        } catch (Throwable ignored) {
            stopGnss();
        }
    }

    private static synchronized void stopGnss() {
        if (!listening) return;
        listening = false;
        try {
            if (locationManager != null && gnssCallback != null) {
                locationManager.unregisterGnssStatusCallback(gnssCallback);
            }
        } catch (Throwable ignored) {}
        gnssCallback = null;
        locationManager = null;
    }

    public static String hudBadge() {
        if (!ZaxorMapsPrefs.gnssSkyplotPatched() || ZaxorMapsPrefs.isMasterPaused()) return "";
        DeadReckoningEstimate dr = currentTunnelEstimate();
        if (dr != null) {
            return "DR +" + Math.round(dr.distanceMeters) + "m";
        }
        if (!ZaxorMapsPrefs.GNSS_MONITOR_ENABLED) return "";
        if (!INTEGRITY_OK.equals(integrityStatus)) {
            return "GPS!" + integrityStatus;
        }
        if (visibleCount > 0) {
            return "SAT " + usedCount + "/" + visibleCount + (dualFreqCount > 0 ? " L5" : "");
        }
        return "";
    }

    public static void showDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        startGnss(activity);
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        final float d = activity.getResources().getDisplayMetrics().density;

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Math.round(14 * d);
        box.setPadding(pad, pad, pad, pad);

        SkyplotCanvasView sky = new SkyplotCanvasView(activity);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Math.round(240 * d), Math.round(240 * d));
        lp.bottomMargin = Math.round(10 * d);
        box.addView(sky, lp);

        TextView stats = new TextView(activity);
        stats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        stats.setText(formatSummary(vi));
        box.addView(stats);

        skyplotRef = new WeakReference<>(sky);
        statsRef = new WeakReference<>(stats);

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Radar Vệ tinh GNSS & Dẫn đường Hầm" : "GNSS Satellite Skyplot & Tunnel DR")
                .setView(box)
                .setPositiveButton(vi ? "Đóng" : "Close", null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        dlg.show();
    }

    private static String formatSummary(boolean vi) {
        DeadReckoningEstimate dr = currentTunnelEstimate();
        String drLine = dr != null
                ? String.format(Locale.US, "+%.0fm (%.0fs)", dr.distanceMeters, dr.elapsedSec)
                : (vi ? "Đang bắt sóng trực tiếp" : "Direct satellite lock");
        return String.format(Locale.US,
                vi ? "Vệ tinh khóa / thấy: %d / %d (Dual-Freq L5: %d)\nCường độ tín hiệu TB: %.1f dB-Hz\nKiểm định chống nhiễu/giả mạo: %s\nƯớc lượng hầm (Dead-Reckoning): %s"
                        : "Satellites Used / Visible: %d / %d (Dual-Freq L5: %d)\nMean Used C/N0: %.1f dB-Hz\nSignal Integrity: %s\nTunnel Dead-Reckoning: %s",
                usedCount, visibleCount, dualFreqCount, avgUsedCn0, integrityStatus, drLine);
    }

    private static void refreshDialog() {
        View v = skyplotRef.get();
        TextView tv = statsRef.get();
        if (v == null && tv == null) return;
        Activity act = hostActivity.get();
        if (act == null || act.isFinishing()) return;
        act.runOnUiThread(() -> {
            if (v != null) v.invalidate();
            if (tv != null) {
                boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(act, "vi", "en"));
                tv.setText(formatSummary(vi));
            }
        });
    }

    private static int constellationColor(int c) {
        switch (c) {
            case GnssStatus.CONSTELLATION_GPS: return 0xFF38BDF8;
            case GnssStatus.CONSTELLATION_GLONASS: return 0xFFF87171;
            case GnssStatus.CONSTELLATION_GALILEO: return 0xFF34D399;
            case GnssStatus.CONSTELLATION_BEIDOU: return 0xFFFBBF24;
            default: return 0xFFC084FC;
        }
    }

    private static final class SkyplotCanvasView extends View {
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint txtPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SkyplotCanvasView(Context ctx) {
            super(ctx);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setColor(0xFF334155);
            ringPaint.setStrokeWidth(2f);
            txtPaint.setColor(0xFF94A3B8);
            txtPaint.setTextSize(26f);
            txtPaint.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(0xFF090D16);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float r = Math.min(cx, cy) - 24f;
            if (r <= 10f) return;

            canvas.drawCircle(cx, cy, r, ringPaint);
            canvas.drawCircle(cx, cy, r * 0.666f, ringPaint);
            canvas.drawCircle(cx, cy, r * 0.333f, ringPaint);
            canvas.drawLine(cx - r, cy, cx + r, cy, ringPaint);
            canvas.drawLine(cx, cy - r, cx, cy + r, ringPaint);
            canvas.drawText("N", cx, cy - r - 4f, txtPaint);
            canvas.drawText("S", cx, cy + r + 22f, txtPaint);

            List<SatPoint> sats;
            synchronized (LOCK) { sats = latestSats; }
            for (SatPoint s : sats) {
                float[] pt = projectPolar(s.azimuthDeg, s.elevationDeg, cx, cy, r);
                dotPaint.setColor(constellationColor(s.constellation));
                dotPaint.setStyle(s.usedInFix ? Paint.Style.FILL : Paint.Style.STROKE);
                dotPaint.setStrokeWidth(3f);
                canvas.drawCircle(pt[0], pt[1], s.dualFreqL5 ? 10f : 7.5f, dotPaint);
            }
        }
    }
}
