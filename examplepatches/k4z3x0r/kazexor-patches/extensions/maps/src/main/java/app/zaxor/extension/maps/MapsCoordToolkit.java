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
import android.content.Intent;
import android.net.Uri;
import java.util.Locale;

/**
 * Pure-Java Coordinate & External Navigation Handoff Toolkit:
 * - DMS (Degrees Minutes Seconds) formatting
 * - Open Location Code (Google Plus Code) 10-character full encoding (100% offline)
 * - External Navigation URI builders (geo:, OpenStreetMap, Waze) with strict bounds validation
 */
public final class MapsCoordToolkit {
    private static final String OLC_ALPHABET = "23456789CFGHJMPQRVWX";
    private static final int OLC_BASE = 20;
    private static final long MAX_OLC_LAT_VAL = 1_439_999L; // 180 * 8000 - 1
    private static final long MAX_OLC_LNG_VAL = 2_879_999L; // 360 * 8000 - 1

    private MapsCoordToolkit() {}

    public static boolean isValidCoord(double lat, double lng) {
        return Double.isFinite(lat) && Double.isFinite(lng)
                && lat >= -90.0 && lat <= 90.0
                && lng >= -180.0 && lng <= 180.0;
    }

    /** Formats decimal coordinates into human-readable DMS (e.g., 21°01'42.6"N 105°51'15.1"E). */
    public static String formatDms(double lat, double lng) {
        if (!isValidCoord(lat, lng)) return "";
        return toDmsPart(lat, 'N', 'S') + " " + toDmsPart(lng, 'E', 'W');
    }

    private static String toDmsPart(double value, char pos, char neg) {
        char hemi = value >= 0.0 ? pos : neg;
        double abs = Math.abs(value);
        int deg = (int) Math.floor(abs);
        double minFull = (abs - deg) * 60.0;
        int min = (int) Math.floor(minFull);
        double sec = (minFull - min) * 60.0;
        if (sec >= 59.95) {
            sec = 0.0;
            min++;
            if (min >= 60) {
                min = 0;
                deg++;
            }
        }
        return String.format(Locale.US, "%d\u00B0%02d'%04.1f\"%c", deg, min, sec, hemi);
    }

    /**
     * Encodes WGS-84 latitude/longitude into a standard 10-digit Open Location Code (Google Plus Code),
     * e.g. 21.028511, 105.854165 -> "7PH72VH3+CM". Precision ~13.9m x 13.9m, 100% offline.
     */
    public static String encodePlusCode(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)) return "";
        double lat = Math.max(-90.0, Math.min(90.0, latitude));
        if (lat == 90.0) lat -= 0.000125;
        double lng = ((longitude + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;

        long latVal = (long) Math.floor((lat + 90.0) * 8000.0 + 1e-9);
        long lngVal = (long) Math.floor((lng + 180.0) * 8000.0 + 1e-9);
        if (latVal < 0L) latVal = 0L;
        if (latVal > MAX_OLC_LAT_VAL) latVal = MAX_OLC_LAT_VAL;
        if (lngVal < 0L) lngVal = 0L;
        if (lngVal > MAX_OLC_LNG_VAL) lngVal = MAX_OLC_LNG_VAL;

        char[] digits = new char[11];
        digits[8] = '+';
        for (int pair = 4; pair >= 0; pair--) {
            int latDigit = (int) (latVal % OLC_BASE);
            int lngDigit = (int) (lngVal % OLC_BASE);
            latVal /= OLC_BASE;
            lngVal /= OLC_BASE;
            int latPos = pair * 2 + (pair >= 4 ? 1 : 0);
            int lngPos = latPos + 1;
            digits[latPos] = OLC_ALPHABET.charAt(latDigit);
            digits[lngPos] = OLC_ALPHABET.charAt(lngDigit);
        }
        return new String(digits);
    }

    public static String buildGeoUri(double lat, double lng) {
        if (!isValidCoord(lat, lng)) return "";
        return String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f", lat, lng, lat, lng);
    }

    public static String buildOsmUrl(double lat, double lng) {
        if (!isValidCoord(lat, lng)) return "";
        return String.format(Locale.US, "https://www.openstreetmap.org/?mlat=%.6f&mlon=%.6f#map=17/%.6f/%.6f",
                lat, lng, lat, lng);
    }

    public static String buildWazeUrl(double lat, double lng) {
        if (!isValidCoord(lat, lng)) return "";
        return String.format(Locale.US, "https://waze.com/ul?ll=%.6f,%.6f&navigate=yes", lat, lng);
    }

    /** Launches an external navigation app chooser using standard Android geo: URI (zero QUERY_ALL_PACKAGES). */
    public static boolean openExternalNavChooser(Context ctx, double lat, double lng) {
        if (ctx == null || !isValidCoord(lat, lng)) return false;
        String geo = buildGeoUri(lat, lng);
        if (geo.isEmpty()) return false;
        try {
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(geo));
            Intent chooser = Intent.createChooser(view, MapsI18n.t(ctx, "Mở bằng ứng dụng bản đồ khác", "Open in another map app"));
            if (!(ctx instanceof Activity)) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(chooser);
            ZaxorMapsPrefs.recordHit("coord.external_handoff");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
