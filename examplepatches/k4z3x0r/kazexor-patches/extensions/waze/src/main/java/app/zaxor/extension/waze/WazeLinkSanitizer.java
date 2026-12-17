/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeLinkSanitizer.java

package app.zaxor.extension.waze;

import java.net.URI;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class WazeLinkSanitizer {

    private static final Pattern WAZE_LL_PATTERN = Pattern.compile(
            "(?:[?&](?:ll|latlng)=)(-?\\d{1,2}(?:\\.\\d+)?)(?:,|%2[cC])(-?\\d{1,3}(?:\\.\\d+)?)");
    private static final Pattern WAZE_LAT_PATTERN = Pattern.compile("(?:[?&]lat=)(-?\\d{1,2}(?:\\.\\d+)?)");
    private static final Pattern WAZE_LON_PATTERN = Pattern.compile("(?:[?&](?:lon|lng)=)(-?\\d{1,3}(?:\\.\\d+)?)");
    private static final Pattern URL_IN_TEXT = Pattern.compile("https?://[^\\s<>\"']+");

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "igshid", "si", "ref", "ref_src", "ref_url", "share_id",
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "af_dp", "af_web_dp", "af_channel", "adjust_t", "adjust_campaign", "mibextid",
            "at_medium", "at_campaign", "from_share", "venue_id_tracking"
    ));

    private WazeLinkSanitizer() {}

    public static String sanitizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return rawUrl;
        String current = rawUrl.trim();
        int qIdx = current.indexOf('?');
        if (qIdx < 0) return current;
        String base = current.substring(0, qIdx);
        String tail = current.substring(qIdx + 1);
        String fragment = "";
        int hashIdx = tail.indexOf('#');
        if (hashIdx >= 0) {
            fragment = tail.substring(hashIdx);
            tail = tail.substring(0, hashIdx);
        }
        StringBuilder kept = new StringBuilder();
        for (String pair : tail.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String k = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.US);
            if (TRACKING_PARAMS.contains(k) || k.startsWith("utm_") || k.startsWith("af_") || k.startsWith("at_")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    /**
     * Converts a Waze universal link (e.g. https://waze.com/ul?ll=10.7769,106.7009&navigate=yes or %2C)
     * into a standard RFC 5870 universal geo:lat,lon?q=lat,lon URI, or returns null if no valid coordinates exist.
     */
    public static String toGeoUriOrNull(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return null;
        String trimmed = rawUrl.trim();
        String low = trimmed.toLowerCase(Locale.US);
        if (!low.contains("waze.com")) return null;

        Double lat = null;
        Double lon = null;
        Matcher llMatcher = WAZE_LL_PATTERN.matcher(trimmed);
        if (llMatcher.find()) {
            lat = parseCoord(llMatcher.group(1));
            lon = parseCoord(llMatcher.group(2));
        } else {
            Matcher latM = WAZE_LAT_PATTERN.matcher(trimmed);
            Matcher lonM = WAZE_LON_PATTERN.matcher(trimmed);
            if (latM.find() && lonM.find()) {
                lat = parseCoord(latM.group(1));
                lon = parseCoord(lonM.group(1));
            }
        }
        if (lat == null || lon == null || !isValidLatLon(lat, lon)) return null;

        String label = extractOptionalQueryParam(trimmed, "q");
        String formattedLat = formatCoord(lat);
        String formattedLon = formatCoord(lon);
        if (label != null && !label.isEmpty()) {
            String cleanLabel = label.replace('(', '[').replace(')', ']').trim();
            if (!cleanLabel.isEmpty()) {
                return "geo:" + formattedLat + "," + formattedLon
                        + "?q=" + formattedLat + "," + formattedLon + "(" + cleanLabel + ")";
            }
        }
        return "geo:" + formattedLat + "," + formattedLon + "?q=" + formattedLat + "," + formattedLon;
    }

    public static String convertWazeUrlOrSanitize(String rawUrl, boolean convertToGeo) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        if (convertToGeo) {
            String geo = toGeoUriOrNull(rawUrl);
            if (geo != null) return geo;
        }
        return sanitizeUrl(rawUrl);
    }

    public static String sanitizeOrConvertTextPayload(String text, boolean convertToGeo) {
        if (text == null || text.isEmpty()) return text;
        Matcher m = URL_IN_TEXT.matcher(text);
        StringBuffer sb = new StringBuffer();
        boolean changed = false;
        while (m.find()) {
            String raw = m.group();
            int end = raw.length();
            while (end > 0 && (raw.charAt(end - 1) == '.' || raw.charAt(end - 1) == ',' || raw.charAt(end - 1) == ')')) {
                end--;
            }
            String url = raw.substring(0, end);
            String trail = raw.substring(end);
            String out = convertWazeUrlOrSanitize(url, convertToGeo) + trail;
            if (!raw.equals(out)) changed = true;
            m.appendReplacement(sb, Matcher.quoteReplacement(out));
        }
        if (!changed) return text;
        m.appendTail(sb);
        return sb.toString();
    }

    private static String extractOptionalQueryParam(String url, String key) {
        int q = url.indexOf('?');
        if (q < 0) return null;
        String tail = url.substring(q + 1);
        int hash = tail.indexOf('#');
        if (hash >= 0) tail = tail.substring(0, hash);
        for (String pair : tail.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equalsIgnoreCase(key)) {
                try {
                    return URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                } catch (Throwable ignored) {
                    return pair.substring(eq + 1);
                }
            }
        }
        return null;
    }

    private static Double parseCoord(String s) {
        if (s == null) return null;
        try {
            double v = Double.parseDouble(s);
            return Double.isFinite(v) ? v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isValidLatLon(double lat, double lon) {
        return Double.isFinite(lat) && Double.isFinite(lon)
                && lat >= -90.0 && lat <= 90.0
                && lon >= -180.0 && lon <= 180.0;
    }

    private static String formatCoord(double val) {
        String s = String.format(Locale.US, "%.6f", val);
        while (s.indexOf('.') >= 0 && s.endsWith("0")) {
            s = s.substring(0, s.length() - 1);
        }
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return s;
    }

    public static boolean isSuspiciousPhishingUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        try {
            URI u = URI.create(sanitizeUrl(url));
            String host = u.getHost();
            if (host == null || host.isEmpty()) return false;
            String lower = host.toLowerCase(Locale.US);
            if (lower.contains("xn--")) return true;
            if (lower.matches("^\\d{1,3}(\\.\\d{1,3}){3}$")) return true;
        } catch (Throwable ignored) {}
        return false;
    }
}
