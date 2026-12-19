package app.template.extension.extension;

import org.json.JSONObject;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Remembered search filters for Amazon India.
 *
 * <p>Captured on device (v32.20.2.300, {@code ZA222LFHLJ}): a fresh search loads
 * {@code /s?k=<query>} (the {@code rh=i:aps,k:<query>} sentinel is dropped as the
 * page normalizes). Tapping a filter in Amazon's sheet or ribbons does not reload
 * the page: results are fetched and {@code location.href} is pushState'd to
 * {@code /s?k=<query>&rh=<facet>:<value>[,<facet>:<value>...]&dc&...}, multiple
 * values of one facet joined with {@code |} (double-encoded {@code %257C} in the
 * href). Clearing filters removes {@code rh} entirely; infinite scroll leaves the
 * href unchanged. A minimal {@code /s?k=<query>&rh=...} URL loads filtered with
 * Amazon's own badges/chips, so remembered filters are applied by navigating to
 * that URL (the page script asks {@link #savedUrlFor} on a fresh search, and
 * reports every href change through {@link #handlePageState}).
 */
final class AmazonFilters {

    private AmazonFilters() {}

    static final String APP = "amazon";

    static final class Parsed {
        final String key;
        final String query;
        final String raw;
        final String baseUrl;

        Parsed(String key, String query, String raw, String baseUrl) {
            this.key = key;
            this.query = query;
            this.raw = raw;
            this.baseUrl = baseUrl;
        }
    }

    /**
     * The remembered-filters URL for a fresh (unfiltered) search page, or null
     * when this URL is not an unfiltered search or nothing is remembered.
     */
    static String savedUrlFor(String href) {
        Parsed p = parse(href);
        if (p == null || p.raw != null) return null;
        String saved = FilterMemory.get(APP, p.key);
        if (saved == null || saved.isEmpty()) return null;
        return buildUrl(p.baseUrl, saved);
    }

    /**
     * Page-state report from the injected script (href changes in-page, plus one
     * initial report per document). Captures applied filters, drops the memory
     * when the user clears them in Amazon's sheet, clears the display state off
     * search pages, and returns a redirect URL when an initial unfiltered report
     * still has remembered filters (fallback for when the script could not ask
     * {@link #savedUrlFor} at install time).
     */
    static String handlePageState(String href, String labelsJson, boolean initial) {
        noteLabels(labelsJson);
        Parsed p = parse(href);
        if (p == null) {
            if (APP.equals(FilterMemory.activeApp())) FilterMemory.clearActive();
            return null;
        }
        if (p.raw != null) {
            FilterMemory.put(APP, p.key, p.raw);
            FilterMemory.setActive(APP, p.key, p.raw, p.baseUrl);
            return null;
        }
        if (initial) {
            String saved = FilterMemory.get(APP, p.key);
            FilterMemory.setActive(APP, p.key, null, p.baseUrl);
            if (saved != null && !saved.isEmpty()) return buildUrl(p.baseUrl, saved);
            return null;
        }
        FilterMemory.remove(APP, p.key);
        FilterMemory.setActive(APP, p.key, null, p.baseUrl);
        return null;
    }

    static Parsed parse(String url) {
        if (url == null) return null;
        String u = url.trim();
        int schemeEnd = u.indexOf("://");
        if (schemeEnd < 0) return null;
        int pathStart = u.indexOf('/', schemeEnd + 3);
        if (pathStart < 0) return null;
        String origin = u.substring(0, pathStart);
        String host = u.substring(schemeEnd + 3, pathStart);
        if (!host.toLowerCase(Locale.ROOT).contains("amazon.")) return null;
        int q = u.indexOf('?', pathStart);
        String path = q >= 0 ? u.substring(pathStart, q) : u.substring(pathStart);
        if (!"/s".equals(path) && !"/s/".equals(path)) return null;
        if (q < 0) return null;
        String queryStr = u.substring(q + 1);
        int hash = queryStr.indexOf('#');
        if (hash >= 0) queryStr = queryStr.substring(0, hash);
        String k = null;
        String rh = null;
        for (String param : queryStr.split("&")) {
            int eq = param.indexOf('=');
            String name = eq >= 0 ? param.substring(0, eq) : param;
            String value = eq >= 0 ? param.substring(eq + 1) : "";
            if ("k".equals(name)) k = value;
            else if ("rh".equals(name)) rh = value;
        }
        if (k == null) return null;
        String query = decodeRepeated(k).trim();
        if (query.isEmpty()) return null;
        String raw = canonicalRh(rh);
        String baseUrl = origin + "/s?k=" + encode(query);
        return new Parsed(normalizeKey(query), query, raw, baseUrl);
    }

    /** The decoded {@code rh} without the no-filter sentinel tokens, or null. */
    static String canonicalRh(String rh) {
        if (rh == null || rh.isEmpty()) return null;
        String decoded = decodeRepeated(rh);
        Set<String> tokens = new LinkedHashSet<>();
        for (String part : decoded.split(",")) {
            String t = part.trim();
            if (t.isEmpty() || t.indexOf(':') < 0) continue;
            if (t.startsWith("i:") || t.startsWith("k:")) continue;
            tokens.add(t);
        }
        if (tokens.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (String t : tokens) {
            if (sb.length() > 0) sb.append(',');
            sb.append(t);
        }
        return sb.toString();
    }

    static String buildUrl(String baseUrl, String rawRh) {
        if (baseUrl == null || baseUrl.isEmpty()) return baseUrl;
        String clean = stripRh(baseUrl);
        if (rawRh == null || rawRh.isEmpty()) return clean;
        return clean + (clean.indexOf('?') >= 0 ? "&" : "?") + "rh=" + encode(rawRh);
    }

    private static String stripRh(String url) {
        int q = url.indexOf('?');
        if (q < 0) return url;
        String base = url.substring(0, q);
        StringBuilder sb = new StringBuilder(base);
        boolean first = true;
        for (String param : url.substring(q + 1).split("&")) {
            if (param.isEmpty() || param.startsWith("rh=") || param.equals("rh")) continue;
            sb.append(first ? '?' : '&').append(param);
            first = false;
        }
        return sb.toString();
    }

    static String normalizeKey(String query) {
        if (query == null) return "";
        return query.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static String encode(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            return s;
        }
    }

    /** Amazon sometimes double-encodes (the multi-value {@code |} arrives as {@code %257C}). */
    private static String decodeRepeated(String s) {
        String out = s;
        for (int i = 0; i < 3; i++) {
            try {
                String next = URLDecoder.decode(out, "UTF-8");
                if (next.equals(out)) break;
                out = next;
            } catch (Exception e) {
                break;
            }
        }
        return out;
    }

    static void noteLabels(String labelsJson) {
        if (labelsJson == null || labelsJson.isEmpty() || labelsJson.equals("{}")) return;
        try {
            JSONObject obj = new JSONObject(labelsJson);
            Map<String, String> labels = new LinkedHashMap<>();
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String token = keys.next();
                String label = obj.optString(token, "").trim();
                if (token.indexOf(':') <= 0 || label.isEmpty() || label.length() > 40) continue;
                if (label.contains(" : ") || label.contains("\n")) continue;
                labels.put(token, label);
            }
            if (!labels.isEmpty()) FilterMemory.noteAmazonLabels(labels);
        } catch (Throwable ignored) {}
    }
}
