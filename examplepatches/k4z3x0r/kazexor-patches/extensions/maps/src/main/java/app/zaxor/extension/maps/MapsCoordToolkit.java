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
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import java.net.URLDecoder;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    private static final Pattern PIN_3D4D_PATTERN = Pattern.compile(
            "!3d(-?\\d{1,2}(?:\\.\\d+)?)!4d(-?\\d{1,3}(?:\\.\\d+)?)");
    private static final Pattern AT_COORD_PATTERN = Pattern.compile(
            "@(-?\\d{1,2}(?:\\.\\d+)?),(-?\\d{1,3}(?:\\.\\d+)?)");
    private static final Pattern QUERY_COORD_PATTERN = Pattern.compile(
            "(?:[?&](?:q|ll|query|center|daddr)=|geo:)(-?\\d{1,2}(?:\\.\\d+)?)(?:,|%2[cC])(-?\\d{1,3}(?:\\.\\d+)?)");
    private static final Pattern PLACE_PATH_PATTERN = Pattern.compile(
            "/maps/place/([^/?#]+)");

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

    public static String buildLabeledGeoUri(double lat, double lng, String optionalLabel) {
        if (!isValidCoord(lat, lng)) return "";
        String base = buildGeoUri(lat, lng);
        if (optionalLabel == null) return base;
        String clean = optionalLabel.replace('(', '[').replace(')', ']').trim();
        if (clean.isEmpty()) return base;
        return base + "(" + clean + ")";
    }

    /**
     * Extracts exact WGS-84 coordinates from a Google Maps URL or text payload, preferring
     * exact pin coordinates (`!3dlat!4dlng`) over viewport center (`@lat,lng`).
     */
    public static double[] extractCoordinatesFromMapsUrl(String textOrUrl) {
        if (textOrUrl == null || textOrUrl.trim().isEmpty()) return null;
        Pattern[] patterns = new Pattern[]{PIN_3D4D_PATTERN, QUERY_COORD_PATTERN, AT_COORD_PATTERN};
        for (Pattern p : patterns) {
            Matcher m = p.matcher(textOrUrl);
            if (m.find()) {
                try {
                    double lat = Double.parseDouble(m.group(1));
                    double lng = Double.parseDouble(m.group(2));
                    if (isValidCoord(lat, lng)) {
                        return new double[]{lat, lng};
                    }
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    /**
     * Converts a Google Maps share URL or text into a standard RFC 5870 `geo:lat,lng?q=lat,lng(Place)` URI.
     */
    public static String convertMapsTextToGeoUri(String textOrUrl) {
        double[] coords = extractCoordinatesFromMapsUrl(textOrUrl);
        if (coords == null) return "";
        String placeLabel = null;
        Matcher pm = PLACE_PATH_PATTERN.matcher(textOrUrl);
        if (pm.find()) {
            String rawSeg = pm.group(1);
            if (rawSeg != null && !rawSeg.isEmpty()) {
                try {
                    placeLabel = URLDecoder.decode(rawSeg.replace('+', ' '), "UTF-8");
                } catch (Throwable ignored) {
                    placeLabel = rawSeg.replace('+', ' ');
                }
            }
        }
        return buildLabeledGeoUri(coords[0], coords[1], placeLabel);
    }

    /**
     * Reads any Google Maps link or coordinate string from the Android clipboard and converts it
     * in-place into a universal `geo:` URI compatible with OsmAnd, Organic Maps, and Waze.
     */
    public static boolean copyClipboardAsGeoUri(Context ctx) {
        if (ctx == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) {
                Toast.makeText(ctx,
                        MapsI18n.t(ctx, "Bộ nhớ tạm đang trống", "Clipboard is empty"),
                        Toast.LENGTH_SHORT).show();
                return false;
            }
            ClipData clip = cm.getPrimaryClip();
            CharSequence rawCs = (clip != null && clip.getItemCount() > 0) ? clip.getItemAt(0).getText() : null;
            String raw = rawCs != null ? rawCs.toString() : "";
            String geo = convertMapsTextToGeoUri(raw);
            if (geo.isEmpty()) {
                Toast.makeText(ctx,
                        MapsI18n.t(ctx, "Không tìm thấy tọa độ Maps trong bộ nhớ tạm", "No Maps coordinates found in clipboard"),
                        Toast.LENGTH_SHORT).show();
                return false;
            }
            double[] c = extractCoordinatesFromMapsUrl(raw);
            String plus = c != null ? encodePlusCode(c[0], c[1]) : "";
            cm.setPrimaryClip(ClipData.newPlainText("Geo URI", geo));
            ZaxorMapsPrefs.recordHit("coord.clipboard_geo");
            Toast.makeText(ctx,
                    MapsI18n.t(ctx, "Đã chuyển sang chuẩn mở: ", "Converted clipboard to ")
                            + geo + (plus.isEmpty() ? "" : (" · " + plus)),
                    Toast.LENGTH_LONG).show();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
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
