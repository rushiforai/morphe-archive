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
import android.content.Intent;
import android.net.Uri;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure offline URI converter for external navigation links (Apple Maps, OpenStreetMap, Waze,
 * Bing Maps, and Plus Codes) into Google Maps-compatible geo: URIs.
 * 100% Non-Root, zero network calls, strict java.net.URI authority/port/userinfo validation,
 * anchored coordinate parsing, BiDi/control-char stripping, and App Lock fail-closed guard.
 */
public final class MapsExternalLinks {
    private static final int MAX_URL_LEN = 2048;
    private static final int MAX_LABEL_LEN = 160;
    private static final Pattern LAT_LNG_PAIR = Pattern.compile(
            "^(-?\\d{1,2}(?:\\.\\d+)?)\\s*[,~_]\\s*(-?\\d{1,3}(?:\\.\\d+)?)$");
    private static final Pattern BING_POS_PREFIX = Pattern.compile(
            "^(-?\\d{1,2}(?:\\.\\d+)?)_(-?\\d{1,3}(?:\\.\\d+)?)(?:$|_|~)");
    private static final Pattern OSM_HASH_MAP = Pattern.compile(
            "(?:^|&)map=(\\d+(?:\\.\\d+)?)/(-?\\d{1,2}(?:\\.\\d+)?)/(-?\\d{1,3}(?:\\.\\d+)?)(?:$|[&/])");
    private static final Pattern PLUS_CODE_FULL = Pattern.compile(
            "^(?:[23456789CFGHJMPQRVWX]{8}\\+[23456789CFGHJMPQRVWX]{0,4}|[23456789CFGHJMPQRVWX]{4,7}\\+[23456789CFGHJMPQRVWX]{2,4})$");

    private MapsExternalLinks() {}

    /** Rewrites an Activity's launch Intent in-place if it holds a supported external map URL. */
    public static void rewriteActivityIntent(Activity activity) {
        if (activity == null) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
            Intent intent = activity.getIntent();
            if (rewriteIntent(intent) != null) {
                activity.setIntent(intent);
            }
        } catch (Throwable ignored) {}
    }

    /** Rewrites an onNewIntent Intent with fresh prefs and App Lock fail-closed guard. */
    public static Intent rewriteNewIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) return null;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (MapsAppLock.isLockedOrUnauthenticated(activity)) return null;
            return rewriteIntent(intent);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Rewrites an incoming ACTION_VIEW Intent in-place and returns it if modified, else null. */
    public static Intent rewriteIntent(Intent intent) {
        if (intent == null) return null;
        try {
            if (!Intent.ACTION_VIEW.equals(intent.getAction())) return null;
            if (!ZaxorMapsPrefs.externalLinksPatched() || ZaxorMapsPrefs.isMasterPaused()
                    || !ZaxorMapsPrefs.EXTERNAL_LINKS) {
                return null;
            }
            Uri data = intent.getData();
            if (data == null) return null;
            String geo = parseExternalUrlToGeoUri(data.toString());
            if (geo == null) return null;
            intent.setData(Uri.parse(geo));
            ZaxorMapsPrefs.recordHit("external_links.rewritten");
            return intent;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Converts a supported external map URL (Apple Maps, OpenStreetMap, Waze, Bing Maps, Plus Codes)
     * into a validated `geo:` URI. Returns null if the URL is not a supported external map link
     * or fails strict host/scheme/port/userinfo/coordinate validation.
     */
    public static String parseExternalUrlToGeoUri(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty() || rawUrl.length() > MAX_URL_LEN) return null;
        if (containsUnsafeChars(rawUrl)) return null;
        String url = rawUrl.trim();
        if (url.isEmpty() || url.indexOf('\\') >= 0) return null;

        int schemeSep = url.indexOf("://");
        if (schemeSep <= 0) return null;
        String rawScheme = url.substring(0, schemeSep).toLowerCase(Locale.ROOT);
        if (!"https".equals(rawScheme) && !"http".equals(rawScheme)) return null;

        int authStart = schemeSep + 3;
        int pathStart = indexOfAny(url, authStart, '/', '?', '#');
        String rawAuthority = pathStart >= 0 ? url.substring(authStart, pathStart) : url.substring(authStart);
        String rawAuthLow = rawAuthority.toLowerCase(Locale.ROOT);
        if (rawAuthority.isEmpty() || rawAuthority.indexOf('@') >= 0 || rawAuthLow.contains("%40")) return null;

        // Parse via java.net.URI for strict host & port validation; also preserve raw path/query/fragment
        // so valid URLs with unencoded spaces/UTF-8 in query parameters are still safely validated via authority.
        URI authUri;
        try {
            authUri = URI.create(rawScheme + "://" + rawAuthority + "/");
        } catch (IllegalArgumentException ignored) {
            return null;
        }
        if (authUri.getRawUserInfo() != null) return null;
        int port = authUri.getPort();
        if (port != -1 && !(("https".equals(rawScheme) && port == 443) || ("http".equals(rawScheme) && port == 80))) {
            return null;
        }
        String host = authUri.getHost();
        if (host == null || host.isEmpty()) return null;
        host = host.toLowerCase(Locale.ROOT);

        String path = "";
        String query = "";
        String fragment = "";
        if (pathStart >= 0) {
            int qIdx = url.indexOf('?', pathStart);
            int hIdx = url.indexOf('#', pathStart);
            if (qIdx >= 0 && (hIdx < 0 || qIdx < hIdx)) {
                path = url.substring(pathStart, qIdx);
                if (hIdx >= 0) {
                    query = url.substring(qIdx + 1, hIdx);
                    fragment = url.substring(hIdx + 1);
                } else {
                    query = url.substring(qIdx + 1);
                }
            } else if (hIdx >= 0) {
                path = url.substring(pathStart, hIdx);
                fragment = url.substring(hIdx + 1);
            } else {
                path = url.substring(pathStart);
            }
        }

        if ("maps.apple.com".equals(host) || "beta.maps.apple.com".equals(host)) {
            return parseAppleMaps(query);
        }
        if ("openstreetmap.org".equals(host) || "www.openstreetmap.org".equals(host) || "m.openstreetmap.org".equals(host)) {
            return parseOpenStreetMap(query, fragment);
        }
        if ("waze.com".equals(host) || "www.waze.com".equals(host) || "ul.waze.com".equals(host)) {
            return parseWaze(path, query);
        }
        if ("bing.com".equals(host) || "www.bing.com".equals(host)) {
            String lowPath = path.toLowerCase(Locale.ROOT);
            if ("/maps".equals(lowPath) || lowPath.startsWith("/maps/")) {
                return parseBingMaps(query);
            }
            return null;
        }
        if ("plus.codes".equals(host) || "www.plus.codes".equals(host)) {
            return parsePlusCodes(path);
        }
        return null;
    }

    private static String parseAppleMaps(String query) {
        String ll = queryParam(query, "ll");
        if (ll == null) ll = queryParam(query, "coordinate");
        if (ll == null) ll = queryParam(query, "sll");
        if (ll == null) ll = queryParam(query, "daddr");
        String label = queryParam(query, "name");
        if (label == null) label = queryParam(query, "q");
        if (label == null) label = queryParam(query, "address");

        double[] coords = parseLatLngPair(ll);
        if (coords == null && label != null) {
            coords = parseLatLngPair(label);
            if (coords != null) label = null;
        }
        if (coords != null) return formatGeoWithCoords(coords[0], coords[1], label);
        if (label != null && !label.trim().isEmpty()) return formatGeoQuery(label);
        return null;
    }

    private static String parseOpenStreetMap(String query, String fragment) {
        String mlat = queryParam(query, "mlat");
        String mlon = queryParam(query, "mlon");
        if (mlat != null && mlon != null) {
            double[] coords = parseLatLngStrings(mlat, mlon);
            if (coords != null) return formatGeoWithCoords(coords[0], coords[1], null);
        }
        String lat = queryParam(query, "lat");
        String lon = queryParam(query, "lon");
        if (lat != null && lon != null) {
            double[] coords = parseLatLngStrings(lat, lon);
            if (coords != null) return formatGeoWithCoords(coords[0], coords[1], null);
        }
        if (!fragment.isEmpty()) {
            Matcher m = OSM_HASH_MAP.matcher(fragment);
            if (m.find()) {
                double[] coords = parseLatLngStrings(m.group(2), m.group(3));
                if (coords != null) return formatGeoWithCoords(coords[0], coords[1], null);
            }
        }
        String q = queryParam(query, "query");
        if (q != null && !q.trim().isEmpty()) return formatGeoQuery(q);
        return null;
    }

    private static String parseWaze(String path, String query) {
        String lowPath = path.toLowerCase(Locale.ROOT);
        boolean validPath = "/ul".equals(lowPath) || lowPath.startsWith("/ul/")
                || "/live-map".equals(lowPath) || lowPath.startsWith("/live-map/");
        if (!validPath) return null;
        String ll = queryParam(query, "ll");
        if (ll == null) {
            String to = queryParam(query, "to");
            if (to != null && to.startsWith("ll.")) ll = to.substring(3);
        }
        String q = queryParam(query, "q");
        double[] coords = parseLatLngPair(ll);
        if (coords != null) return formatGeoWithCoords(coords[0], coords[1], q);
        if (q != null && !q.trim().isEmpty()) return formatGeoQuery(q);
        return null;
    }

    private static String parseBingMaps(String query) {
        String cp = queryParam(query, "cp");
        String label = queryParam(query, "q");
        if (label == null) label = queryParam(query, "where1");
        double[] coords = parseLatLngPair(cp);
        if (coords != null) return formatGeoWithCoords(coords[0], coords[1], label);
        String rtp = queryParam(query, "rtp");
        if (rtp != null) {
            // Use the last pos. segment (destination) rather than origin in multi-leg rtp=pos.A~pos.B.
            int posIdx = rtp.lastIndexOf("pos.");
            if (posIdx >= 0) {
                Matcher bm = BING_POS_PREFIX.matcher(rtp.substring(posIdx + 4));
                if (bm.find()) {
                    coords = parseLatLngStrings(bm.group(1), bm.group(2));
                    if (coords != null) return formatGeoWithCoords(coords[0], coords[1], label);
                }
            }
        }
        if (label != null && !label.trim().isEmpty()) return formatGeoQuery(label);
        return null;
    }

    private static String parsePlusCodes(String path) {
        if (path == null || path.length() < 7) return null;
        String seg = path.startsWith("/") ? path.substring(1) : path;
        int slash = seg.indexOf('/');
        if (slash >= 0) seg = seg.substring(0, slash);
        // Preserve literal '+' in URL path segments (URLDecoder treats '+' as space).
        String decoded = urlDecode(seg.replace("+", "%2B")).trim().toUpperCase(Locale.ROOT);
        if (!PLUS_CODE_FULL.matcher(decoded).matches()) return null;
        return formatGeoQuery(decoded);
    }

    private static double[] parseLatLngPair(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        Matcher m = LAT_LNG_PAIR.matcher(raw.trim());
        if (!m.matches()) return null;
        return parseLatLngStrings(m.group(1), m.group(2));
    }

    private static double[] parseLatLngStrings(String latStr, String lngStr) {
        try {
            double lat = Double.parseDouble(latStr);
            double lng = Double.parseDouble(lngStr);
            if (!Double.isFinite(lat) || !Double.isFinite(lng)) return null;
            if (lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) return null;
            return new double[] { lat, lng };
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static String formatGeoWithCoords(double lat, double lng, String rawLabel) {
        String pair = String.format(Locale.US, "%.6f,%.6f", lat, lng);
        String cleanLabel = sanitizeLabel(rawLabel);
        if (cleanLabel.isEmpty()) {
            return "geo:" + pair + "?q=" + pair;
        }
        return "geo:" + pair + "?q=" + pair + "(" + urlEncode(cleanLabel) + ")";
    }

    private static String formatGeoQuery(String rawQuery) {
        String clean = sanitizeLabel(rawQuery);
        if (clean.isEmpty()) return null;
        return "geo:0,0?q=" + urlEncode(clean);
    }

    private static String sanitizeLabel(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < MAX_LABEL_LEN; i++) {
            char c = raw.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT || c == '(' || c == ')') continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    private static String queryParam(String query, String key) {
        if (query == null || query.isEmpty()) return null;
        int start = 0;
        while (start <= query.length()) {
            int amp = query.indexOf('&', start);
            String pair = amp >= 0 ? query.substring(start, amp) : query.substring(start);
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equalsIgnoreCase(key)) {
                return urlDecode(pair.substring(eq + 1));
            }
            if (amp < 0) break;
            start = amp + 1;
        }
        return null;
    }

    private static String urlDecode(String s) {
        try {
            return URLDecoder.decode(s, "UTF-8");
        } catch (UnsupportedEncodingException | IllegalArgumentException e) {
            return s;
        }
    }

    private static String urlEncode(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return s;
        }
    }

    private static boolean containsUnsafeChars(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) return true;
        }
        return false;
    }

    private static int indexOfAny(String s, int from, char a, char b, char c) {
        int best = -1;
        for (int i = from; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == a || ch == b || ch == c) {
                best = i;
                break;
            }
        }
        return best;
    }
}
