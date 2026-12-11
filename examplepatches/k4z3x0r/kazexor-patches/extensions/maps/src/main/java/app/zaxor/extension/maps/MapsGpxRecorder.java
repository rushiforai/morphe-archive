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
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Built-in 100% Offline Non-Root GPX 1.1 Trip Recorder.
 * Captures GPS trackpoints while active, respects MapsVirtualLocation masking,
 * computes live Haversine distance & max speed, and exports standards-compliant GPX 1.1 XML
 * on a background thread via Android Storage Access Framework (SAF) — ZERO storage permissions.
 */
public final class MapsGpxRecorder {
    public static final int REQUEST_CODE_EXPORT_GPX = 0x5A47; // "ZG"
    public static final int MAX_POINTS = 50_000;
    public static final int MAX_SHARE_TEXT_BYTES = 256 * 1024;
    private static final double MIN_STEP_METERS = 3.0;
    private static final long MIN_STEP_MS = 5_000L;

    public static final class TrackPoint {
        public final double lat;
        public final double lng;
        public final double altMeters;
        public final boolean hasAlt;
        public final float speedMs;
        public final long timeUtcMs;

        public TrackPoint(double lat, double lng, double altMeters, boolean hasAlt, float speedMs, long timeUtcMs) {
            this.lat = lat;
            this.lng = lng;
            this.altMeters = altMeters;
            this.hasAlt = hasAlt;
            this.speedMs = speedMs;
            this.timeUtcMs = timeUtcMs;
        }
    }

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final List<TrackPoint> POINTS = new ArrayList<>();
    private static boolean recording = false;
    private static long startedUtcMs = 0L;
    private static double totalDistanceMeters = 0.0;
    private static float maxSpeedMs = 0f;
    private static LocationManager standaloneLm;
    private static LocationListener standaloneListener;
    private static WeakReference<Activity> listenerHost = new WeakReference<>(null);

    private MapsGpxRecorder() {}

    /** Registers a lightweight GPS/Network listener on MapsActivity when recording without Live GPS HUD. */
    public static void onActivityResume(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (MapsAppLock.isLockedOrUnauthenticated(activity) || !isRecording() || ZaxorMapsPrefs.LIVE_HUD) {
                stopStandaloneListener();
                return;
            }
            boolean hasFine = activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            boolean hasCoarse = activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            if (!hasFine && !hasCoarse) return;

            stopStandaloneListener();
            Context appCtx = activity.getApplicationContext();
            LocationManager lm = (LocationManager) (appCtx != null ? appCtx : activity).getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return;

            LocationListener locListener = new LocationListener() {
                @Override public void onLocationChanged(Location loc) { onLocationFix(loc); }
                @Override public void onStatusChanged(String p, int s, Bundle e) {}
                @Override public void onProviderEnabled(String p) {}
                @Override public void onProviderDisabled(String p) {}
            };
            boolean registered = false;
            if (hasFine && lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 2f, locListener, Looper.getMainLooper());
                registered = true;
            } else if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 4000L, 5f, locListener, Looper.getMainLooper());
                registered = true;
            }
            if (registered) {
                synchronized (LOCK) {
                    standaloneLm = lm;
                    standaloneListener = locListener;
                    listenerHost = new WeakReference<>(activity);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void onActivityPause(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        synchronized (LOCK) {
            Activity host = listenerHost.get();
            if (host != null && host != activity) return;
        }
        stopStandaloneListener();
    }

    private static void stopStandaloneListener() {
        LocationManager lm;
        LocationListener l;
        synchronized (LOCK) {
            lm = standaloneLm;
            l = standaloneListener;
            standaloneLm = null;
            standaloneListener = null;
            listenerHost = new WeakReference<>(null);
        }
        try {
            if (lm != null && l != null) {
                lm.removeUpdates(l);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isRecording() {
        synchronized (LOCK) {
            return recording && ZaxorMapsPrefs.gpxRecorderPatched() && !ZaxorMapsPrefs.isMasterPaused();
        }
    }

    public static void startNewTrip() {
        synchronized (LOCK) {
            POINTS.clear();
            totalDistanceMeters = 0.0;
            maxSpeedMs = 0f;
            startedUtcMs = System.currentTimeMillis();
            recording = true;
        }
        ZaxorMapsPrefs.recordHit("gpx.started");
    }

    public static void stopTrip() {
        synchronized (LOCK) {
            recording = false;
        }
        stopStandaloneListener();
        ZaxorMapsPrefs.recordHit("gpx.stopped");
    }

    public static void clearTrip() {
        synchronized (LOCK) {
            recording = false;
            POINTS.clear();
            totalDistanceMeters = 0.0;
            maxSpeedMs = 0f;
            startedUtcMs = 0L;
        }
        stopStandaloneListener();
    }

    public static int pointCount() {
        synchronized (LOCK) {
            return POINTS.size();
        }
    }

    public static double totalDistanceMeters() {
        synchronized (LOCK) {
            return totalDistanceMeters;
        }
    }

    public static float maxSpeedMs() {
        synchronized (LOCK) {
            return maxSpeedMs;
        }
    }

    public static void onLocationFix(Location rawLoc) {
        if (rawLoc == null || !isRecording()) return;
        // Respect Virtual GPS / Privacy Mask so recorded tracks never leak unmasked coordinates.
        Location loc = MapsVirtualLocation.isActive() ? MapsVirtualLocation.transform(rawLoc) : rawLoc;
        if (loc == null) return;
        double lat = loc.getLatitude();
        double lng = loc.getLongitude();
        if (!Double.isFinite(lat) || !Double.isFinite(lng)) return;
        long time = loc.getTime() > 0L ? loc.getTime() : System.currentTimeMillis();
        float speed = (loc.hasSpeed() && Float.isFinite(loc.getSpeed())) ? Math.max(0f, loc.getSpeed()) : 0f;
        recordPoint(lat, lng, loc.getAltitude(), loc.hasAltitude(), speed, time);
    }

    /** Pure-Java point ingestion for both runtime fixes and deterministic JUnit tests. */
    public static boolean recordPoint(double lat, double lng, double altMeters, boolean hasAlt, float speedMs, long timeUtcMs) {
        if (!Double.isFinite(lat) || !Double.isFinite(lng)) return false;
        if (lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) return false;
        float safeSpeed = Float.isFinite(speedMs) ? Math.max(0f, speedMs) : 0f;
        synchronized (LOCK) {
            if (!recording || POINTS.size() >= MAX_POINTS) return false;
            if (!POINTS.isEmpty()) {
                TrackPoint prev = POINTS.get(POINTS.size() - 1);
                double step = haversineMeters(prev.lat, prev.lng, lat, lng);
                long dt = timeUtcMs - prev.timeUtcMs;
                if (step < MIN_STEP_METERS && dt >= 0L && dt < MIN_STEP_MS) {
                    return false;
                }
                if (step >= 1.0 && step < 50_000.0) {
                    totalDistanceMeters += step;
                }
            }
            if (safeSpeed > maxSpeedMs) {
                maxSpeedMs = safeSpeed;
            }
            POINTS.add(new TrackPoint(lat, lng, altMeters, hasAlt, safeSpeed, timeUtcMs));
            return true;
        }
    }

    public static String summaryLine(boolean imperial) {
        int count;
        double distM;
        boolean rec = isRecording();
        synchronized (LOCK) {
            count = POINTS.size();
            distM = totalDistanceMeters;
        }
        String dist = imperial
                ? String.format(Locale.US, "%.2f mi", distM / 1609.344)
                : String.format(Locale.US, "%.2f km", distM / 1000.0);
        return (rec ? "REC \u00B7 " : "") + count + " pts \u00B7 " + dist;
    }

    /** Formats all captured trackpoints into standards-compliant GPX 1.1 XML. */
    public static String buildGpxXml(String tripName) {
        List<TrackPoint> snapshot;
        long startTs;
        synchronized (LOCK) {
            snapshot = new ArrayList<>(POINTS);
            startTs = startedUtcMs > 0L ? startedUtcMs : System.currentTimeMillis();
        }
        return formatGpxXml(tripName, snapshot, startTs);
    }

    public static String formatGpxXml(String tripName, List<TrackPoint> points) {
        return formatGpxXml(tripName, points, System.currentTimeMillis());
    }

    public static String formatGpxXml(String tripName, List<TrackPoint> points, long metadataTimeUtcMs) {
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));
        String safeName = escapeXml(tripName == null || tripName.trim().isEmpty() ? "Zaxor Maps Trip" : tripName.trim());

        StringBuilder sb = new StringBuilder(256 + (points != null ? points.size() * 120 : 0));
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<gpx version=\"1.1\" creator=\"Zaxor Google Maps\" xmlns=\"http://www.topografix.com/GPX/1/1\">\n");
        sb.append("  <metadata>\n");
        sb.append("    <name>").append(safeName).append("</name>\n");
        sb.append("    <time>").append(iso.format(new Date(metadataTimeUtcMs))).append("</time>\n");
        sb.append("  </metadata>\n");
        sb.append("  <trk>\n");
        sb.append("    <name>").append(safeName).append("</name>\n");
        sb.append("    <trkseg>\n");
        if (points != null) {
            for (TrackPoint p : points) {
                sb.append("      <trkpt lat=\"").append(String.format(Locale.US, "%.6f", p.lat))
                        .append("\" lon=\"").append(String.format(Locale.US, "%.6f", p.lng)).append("\">");
                if (p.hasAlt && Double.isFinite(p.altMeters)) {
                    sb.append("<ele>").append(String.format(Locale.US, "%.1f", p.altMeters)).append("</ele>");
                }
                sb.append("<time>").append(iso.format(new Date(p.timeUtcMs))).append("</time>");
                sb.append("</trkpt>\n");
            }
        }
        sb.append("    </trkseg>\n");
        sb.append("  </trk>\n");
        sb.append("</gpx>\n");
        return sb.toString();
    }

    public static double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        double r = 6_371_000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
        return r * c;
    }

    /** Escapes XML entities and strips XML 1.0 illegal control characters. */
    static String escapeXml(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '&') out.append("&amp;");
            else if (c == '<') out.append("&lt;");
            else if (c == '>') out.append("&gt;");
            else if (c == '"') out.append("&quot;");
            else if (c == '\'') out.append("&apos;");
            else if (c == '\t' || c == '\n' || c == '\r' || c >= 0x20) out.append(c);
        }
        return out.toString();
    }

    public static void launchSafExport(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (pointCount() == 0) {
            Toast.makeText(activity,
                    MapsI18n.t(activity, "Chưa có điểm GPS nào để xuất GPX", "No GPS points recorded yet"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            SimpleDateFormat fn = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/gpx+xml");
            intent.putExtra(Intent.EXTRA_TITLE, "zaxor_trip_" + fn.format(new Date()) + ".gpx");
            activity.startActivityForResult(intent, REQUEST_CODE_EXPORT_GPX);
        } catch (Throwable ignored) {
            shareGpxText(activity);
        }
    }

    public static void handleSafExportResult(final Activity activity, int resultCode, Intent data) {
        if (activity == null || resultCode != Activity.RESULT_OK || data == null) return;
        final Uri uri = data.getData();
        if (uri == null) return;
        final Context appCtx = activity.getApplicationContext();
        final int count = pointCount();
        new Thread(() -> {
            boolean ok = false;
            try {
                byte[] bytes = buildGpxXml("Zaxor Maps Trip").getBytes(StandardCharsets.UTF_8);
                OutputStream os = openTruncatingStream(appCtx, uri);
                if (os != null) {
                    try (OutputStream closable = os) {
                        closable.write(bytes);
                        closable.flush();
                        ok = true;
                    }
                }
            } catch (Throwable ignored) {}
            final boolean saved = ok;
            MAIN.post(() -> {
                if (saved) {
                    ZaxorMapsPrefs.recordHit("gpx.exported");
                    Toast.makeText(appCtx,
                            MapsI18n.t(appCtx, "Đã lưu file GPX (" + count + " điểm)", "Saved GPX file (" + count + " pts)"),
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(appCtx,
                            MapsI18n.t(appCtx, "Lưu file GPX thất bại", "Failed to save GPX file"),
                            Toast.LENGTH_SHORT).show();
                }
            });
        }, "ZaxorGpxExport").start();
    }

    static OutputStream openTruncatingStream(Context ctx, Uri uri) throws Exception {
        try {
            return ctx.getContentResolver().openOutputStream(uri, "wt");
        } catch (Throwable ignored) {
            return ctx.getContentResolver().openOutputStream(uri);
        }
    }

    public static void shareGpxText(Activity activity) {
        if (activity == null || pointCount() == 0) return;
        String xml = buildGpxXml("Zaxor Maps Trip");
        if (xml.getBytes(StandardCharsets.UTF_8).length > MAX_SHARE_TEXT_BYTES) {
            Toast.makeText(activity,
                    MapsI18n.t(activity,
                            "Hành trình quá lớn để chia sẻ dạng chữ — hãy dùng Xuất file .gpx trong Cài đặt Điều hướng",
                            "Trip too large for text share — use Export .gpx file in Customization > Navigation"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "Zaxor Maps GPX Trip");
            send.putExtra(Intent.EXTRA_TEXT, xml);
            activity.startActivity(Intent.createChooser(send, MapsI18n.t(activity, "Chia sẻ file GPX", "Share GPX trip")));
            ZaxorMapsPrefs.recordHit("gpx.shared");
        } catch (Throwable ignored) {}
    }

    static void startForTest() {
        synchronized (LOCK) {
            POINTS.clear();
            totalDistanceMeters = 0.0;
            maxSpeedMs = 0f;
            startedUtcMs = 1700000000000L;
            recording = true;
        }
    }
}
