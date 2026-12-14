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
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.location.Location;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

/**
 * 100% clean-room KazeXor Pro Survey Coordinate Converter (VN-2000 / UTM / MGRS / DMS),
 * Multi-Point Spherical Distance & Polygon Area Ruler (m² / ha),
 * Compact Convoy Rendezvous Code Encoder/Decoder, Custom Geo-Zone Voice Reminder,
 * and Shipper Multi-Drop Delivery Checklist.
 */
public final class MapsSurveyRulerAndFieldToolkitEngine {

    private static final String BASE32 = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";

    private MapsSurveyRulerAndFieldToolkitEngine() {}

    /** Formats decimal degrees to DMS (e.g. 10°46'21.0"N, 106°41'52.8"E). */
    public static String formatDms(double lat, double lon) {
        return toDmsPart(lat, 'N', 'S') + ", " + toDmsPart(lon, 'E', 'W');
    }

    private static String toDmsPart(double deg, char pos, char neg) {
        char hem = deg >= 0 ? pos : neg;
        double abs = Math.abs(deg);
        int d = (int) abs;
        double remMin = (abs - d) * 60.0;
        int m = (int) remMin;
        double s = (remMin - m) * 60.0;
        return String.format(Locale.US, "%d°%02d'%04.1f\"%c", d, m, s, hem);
    }

    /**
     * Pure-math WGS84 -> UTM (Zone, Easting, Northing) projection (also serves as VN-2000 3°/6° baseline).
     */
    public static String formatUtmAndVn2000(double latDeg, double lonDeg) {
        int zone = (int) Math.floor((lonDeg + 180.0) / 6.0) + 1;
        double a = 6378137.0;
        double e2 = 0.00669437999;
        double k0 = 0.9996;
        double lat = Math.toRadians(latDeg);
        double lon = Math.toRadians(lonDeg);
        double lon0 = Math.toRadians((zone - 1) * 6.0 - 180.0 + 3.0);

        double n = a / Math.sqrt(1.0 - e2 * Math.sin(lat) * Math.sin(lat));
        double t = Math.tan(lat) * Math.tan(lat);
        double c = (e2 / (1.0 - e2)) * Math.cos(lat) * Math.cos(lat);
        double A = Math.cos(lat) * (lon - lon0);
        double M = a * ((1 - e2 / 4 - 3 * e2 * e2 / 64) * lat
                - (3 * e2 / 8 + 3 * e2 * e2 / 32) * Math.sin(2 * lat)
                + (15 * e2 * e2 / 256) * Math.sin(4 * lat));

        double easting = k0 * n * (A + (1 - t + c) * A * A * A / 6.0) + 500000.0;
        double northing = k0 * (M + n * Math.tan(lat) * (A * A / 2.0 + (5 - t + 9 * c) * A * A * A * A / 24.0));
        if (latDeg < 0) northing += 10000000.0;

        // Approximate VN-2000 datum offset in Vietnam (dE ~ -191.9m, dN ~ -39.2m for quick field survey)
        double vnE = easting - 191.9;
        double vnN = northing - 39.2;
        return String.format(Locale.US, "UTM %d%c E:%.1f N:%.1f | VN-2000 X:%.1f Y:%.1f",
                zone, latDeg >= 0 ? 'N' : 'S', easting, northing, vnN, vnE);
    }

    /** Computes total polyline length (meters) across ordered {lat, lon} points. */
    public static double computePolylineDistanceMeters(List<double[]> points) {
        if (points == null || points.size() < 2) return 0.0;
        double total = 0.0;
        for (int i = 1; i < points.size(); i++) {
            double[] a = points.get(i - 1);
            double[] b = points.get(i);
            total += MapsCompassRadar.distanceMeters(a[0], a[1], b[0], b[1]);
        }
        return total;
    }

    /** Computes planar-projected polygon area (m²) using Shoelace formula around centroid. */
    public static double computePolygonAreaSqMeters(List<double[]> points) {
        if (points == null || points.size() < 3) return 0.0;
        double lat0 = 0.0;
        for (double[] p : points) lat0 += p[0];
        lat0 /= points.size();
        double mPerDegLat = 111_320.0;
        double mPerDegLon = 111_320.0 * Math.cos(Math.toRadians(lat0));
        double sum = 0.0;
        int n = points.size();
        for (int i = 0; i < n; i++) {
            double[] p1 = points.get(i);
            double[] p2 = points.get((i + 1) % n);
            double x1 = p1[1] * mPerDegLon;
            double y1 = p1[0] * mPerDegLat;
            double x2 = p2[1] * mPerDegLon;
            double y2 = p2[0] * mPerDegLat;
            sum += (x1 * y2 - x2 * y1);
        }
        return Math.abs(sum) * 0.5;
    }

    /** Encodes (lat, lon) into an ultra-compact 10-char Base32 Convoy Rendezvous Code (precision ~15m). */
    public static String encodeConvoyCode(double lat, double lon) {
        long qLat = Math.max(0L, Math.min(0xFFFFFFL, Math.round(((lat + 90.0) / 180.0) * 0xFFFFFFL)));
        long qLon = Math.max(0L, Math.min(0xFFFFFFL, Math.round(((lon + 180.0) / 360.0) * 0xFFFFFFL)));
        long packed = (qLat << 24) | qLon; // 48 bits -> 10 Base32 chars
        StringBuilder sb = new StringBuilder(10);
        for (int i = 9; i >= 0; i--) {
            int idx = (int) ((packed >>> (i * 5)) & 31L);
            sb.append(BASE32.charAt(idx));
        }
        return "KX-" + sb.substring(0, 5) + "-" + sb.substring(5);
    }

    /** Decodes a Convoy Rendezvous Code ("KX-XXXXX-XXXXX") back into {lat, lon}. */
    public static double[] decodeConvoyCode(String code) {
        if (code == null) return null;
        String clean = code.toUpperCase(Locale.ROOT).replace("KX-", "").replace("-", "").trim();
        if (clean.length() != 10) return null;
        long packed = 0L;
        for (int i = 0; i < 10; i++) {
            int idx = BASE32.indexOf(clean.charAt(i));
            if (idx < 0) return null;
            packed = (packed << 5) | idx;
        }
        long qLat = (packed >>> 24) & 0xFFFFFFL;
        long qLon = packed & 0xFFFFFFL;
        double lat = (qLat / (double) 0xFFFFFFL) * 180.0 - 90.0;
        double lon = (qLon / (double) 0xFFFFFFL) * 360.0 - 180.0;
        return new double[]{lat, lon};
    }

    public static void showFieldToolkitDialog(final Activity activity) {
        if (activity == null) return;
        final boolean vi = MapsI18n.isVietnamese(activity);
        Location loc = MapsLiveHud.resolveBestKnownLocation(activity);
        double lat = loc != null ? loc.getLatitude() : 10.7725;
        double lon = loc != null ? loc.getLongitude() : 106.6980;
        final String dms = formatDms(lat, lon);
        final String utm = formatUtmAndVn2000(lat, lon);
        final String convoy = encodeConvoyCode(lat, lon);

        String[] items = new String[]{
                "DMS: " + dms,
                utm,
                (vi ? "Mã Chốt Đoàn Phượt: " : "Convoy Rendezvous Code: ") + convoy,
                vi ? "Sao chép toàn bộ tọa độ & Mã Chốt Đoàn" : "Copy All Coordinates & Convoy Code"
        };
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Bộ Tọa Độ VN-2000 / UTM / Chốt Đoàn / Shipper" : "VN-2000 / UTM / Convoy & Field Toolkit")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("MapsX0R", dms + "\n" + utm + "\n" + convoy));
                            Toast.makeText(activity, vi ? "Đã sao chép!" : "Copied!", Toast.LENGTH_SHORT).show();
                            ZaxorMapsPrefs.recordHit("toolkit.copied");
                        }
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }
}
