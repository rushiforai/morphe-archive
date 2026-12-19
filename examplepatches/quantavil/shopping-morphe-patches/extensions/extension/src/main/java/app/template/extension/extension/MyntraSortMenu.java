package app.template.extension.extension;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLDecoder;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adds "Most rated" and "Top rated" to Myntra's own Sort sheet.
 *
 * <p>The sheet is server-driven: every search page layout carries
 * {@code ...halfcardData.filterOptions = [{id, name, isApplied, onHalfcardClick}, ...]}.
 * Our entries are copies of the server's "Popularity" option (a valid sort) with their
 * own id and name; the app's request for the page is reported by
 * {@link #onPageRequest(Object)} so the chosen entry can switch sorting on.
 */
final class MyntraSortMenu {

    private MyntraSortMenu() {}

    static final String MOST_RATED_ID = "morphe_most_rated";
    static final String TOP_RATED_ID = "morphe_top_rated";

    /** Adds our entries to every filterOptions list that has a "popularity" option. */
    static boolean addOptions(Object node, int depth) {
        if (depth > 14 || node == null) return false;
        boolean changed = false;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            JSONArray options = obj.optJSONArray("filterOptions");
            if (options != null && addTo(options)) changed = true;
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                if (addOptions(obj.opt(keys.next()), depth + 1)) changed = true;
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                if (addOptions(arr.opt(i), depth + 1)) changed = true;
            }
        }
        return changed;
    }

    private static boolean addTo(JSONArray options) {
        JSONObject base = null;
        for (int i = 0; i < options.length(); i++) {
            JSONObject option = options.optJSONObject(i);
            if (option == null) continue;
            if (MOST_RATED_ID.equals(option.optString("id"))) return false; // already added
            if ("popularity".equals(option.optString("id"))) base = option;
        }
        if (base == null || base.optJSONObject("onHalfcardClick") == null) return false;
        SortState.Mode mode = SortState.mode();
        if (mode == SortState.Mode.COUNT || mode == SortState.Mode.RATING) {
            for (int i = 0; i < options.length(); i++) {
                JSONObject option = options.optJSONObject(i);
                if (option != null) ListingSorter.put(option, "isApplied", false);
            }
        }
        JSONObject most = copyOf(base, MOST_RATED_ID, "Most rated", mode == SortState.Mode.COUNT);
        JSONObject top = copyOf(base, TOP_RATED_ID, "Top rated", mode == SortState.Mode.RATING);
        if (most != null) options.put(most);
        if (top != null) options.put(top);
        return most != null || top != null;
    }

    private static JSONObject copyOf(JSONObject base, String id, String name, boolean applied) {
        try {
            JSONObject copy = new JSONObject(base.toString());
            copy.put("id", id);
            copy.put("name", name);
            copy.put("isApplied", applied);
            JSONObject widget = copy.optJSONObject("onHalfcardClick");
            if (widget != null) {
                JSONObject tracking = widget.optJSONObject("tracking");
                JSONObject override = tracking != null ? tracking.optJSONObject("dataOverride") : null;
                JSONObject w = override != null ? override.optJSONObject("widget") : null;
                if (w != null) w.put("name", name);
            }
            return copy;
        } catch (Exception e) {
            return null;
        }
    }

    private static final Pattern SORT_PARAM = Pattern.compile("[?&]sort=([A-Za-z0-9_.%-]+)");

    /**
     * The layout-engine page request the app is sending. The app's JavaScript appends the
     * chosen option's {@code id} as {@code ?sort=<id>} to the page URI, so our entries show up
     * as {@code sort=morphe_most_rated} / {@code sort=morphe_top_rated}. The server falls back
     * to its default order for an id it does not know; the reply is then sorted client-side.
     * Requests without a sort parameter (paging, other pages) change nothing.
     *
     * <p>Also remembers filters ({@code f=...}) applied via {@code CHANGE_URI} per search query
     * and injects them back on subsequent fresh searches for the same query.
     */
    static Object onPageRequest(Object request) {
        if (request == null) return null;
        String text = String.valueOf(request);
        if (Diag.ENABLED) SortByRatingsHelper.log("myntra request: " + text);
        ProductPage.onMyntraRequest(text);
        Matcher m = SORT_PARAM.matcher(text);
        if (m.find()) {
            SortState.applyMenuSelection(m.group(1), MOST_RATED_ID, TOP_RATED_ID);
        }
        if (!text.contains("/v3/layout/search/")) return request;
        return applyFilterMemory(request);
    }

    @SuppressWarnings("unchecked")
    private static Object applyFilterMemory(Object request) {
        try {
            Object rawMap = request.getClass().getMethod("toHashMap").invoke(request);
            if (!(rawMap instanceof Map)) return request;
            Map<String, Object> root = (Map<String, Object>) rawMap;
            Object reqObj = root.get("request");
            if (!(reqObj instanceof Map)) return request;
            Map<String, Object> req = (Map<String, Object>) reqObj;

            Object uriObj = req.get("uri");
            if (!(uriObj instanceof String)) return request;
            String uri = (String) uriObj;
            String searchKey = searchKey(uri);
            if (searchKey.isEmpty()) return request;

            Map<String, Object> body = req.get("body") instanceof Map ? (Map<String, Object>) req.get("body") : null;
            boolean isChangeUri = isChangeUri(body);
            String fVal = extractQueryParam(uri, "f");

            String baseUrl = ListingReturn.link(uri);
            if (isChangeUri) {
                if (fVal != null && !fVal.isEmpty()) {
                    FilterMemory.setActive("myntra", searchKey, fVal, baseUrl);
                    FilterMemory.put("myntra", searchKey, fVal);
                } else {
                    FilterMemory.remove("myntra", searchKey);
                }
                return request;
            }

            if (fVal != null && !fVal.isEmpty()) {
                FilterMemory.setActive("myntra", searchKey, fVal, baseUrl);
                return request;
            }
            String savedF = FilterMemory.get("myntra", searchKey);
            if (savedF == null || savedF.isEmpty()) {
                FilterMemory.clearActive();
                return request;
            }
            FilterMemory.setActive("myntra", searchKey, savedF, baseUrl);
            if (baseUrl != null && !isPagination(uri)) {
                scheduleNativeUiSync(searchKey, baseUrl, savedF);
            }

            req.put("uri", setQueryParam(uri, "f", savedF));
            if (body != null && body.get("pageUri") instanceof String) {
                body.put("pageUri", setQueryParam((String) body.get("pageUri"), "f", savedF));
            }
            Object cacheKey = root.get("cacheKey");
            if (cacheKey instanceof String && !((String) cacheKey).isEmpty()) {
                root.put("cacheKey", cacheKey + "_mf_" + Integer.toHexString(savedF.hashCode()));
            }
            SortByRatingsHelper.log("myntra auto-applied filter for " + searchKey + ": f=" + savedF);
            Class<?> argsCls = Class.forName(
                "com.facebook.react.bridge.Arguments", false, request.getClass().getClassLoader());
            return argsCls.getMethod("makeNativeMap", Map.class).invoke(null, root);
        } catch (Throwable t) {
            SortByRatingsHelper.log("myntra filter memory failed: " + t);
            return request;
        }
    }

    private static final long SYNC_DEBOUNCE_MS = 2500L;
    private static volatile String sLastSyncKey;
    private static volatile long sLastSyncAtMs;

    private static boolean isPagination(String uri) {
        String p = extractQueryParam(uri, "p");
        if (p != null && !p.isEmpty() && !"1".equals(p)) return true;
        String o = extractQueryParam(uri, "o");
        return o != null && !o.isEmpty() && !"0".equals(o);
    }

    /**
     * Dispatches an in-place {@code ACTION_VIEW} deep link with {@code ?f=...} so Myntra's
     * React Native filter indicators ({@code Brand •}, {@code Size •}, Filters badge & checkboxes)
     * sync automatically with the remembered filters.
     */
    private static void scheduleNativeUiSync(final String searchKey, final String baseUrl, final String savedF) {
        long now = System.currentTimeMillis();
        synchronized (MyntraSortMenu.class) {
            if (searchKey.equals(sLastSyncKey) && (now - sLastSyncAtMs) < SYNC_DEBOUNCE_MS) {
                return;
            }
            sLastSyncKey = searchKey;
            sLastSyncAtMs = now;
        }
        final String target = setQueryParam(baseUrl, "f", savedF);
        try {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override public void run() {
                    Activity a = SortOverlay.resumedActivity();
                    if (a != null) ListingReturn.launchPackageUrl(a, target);
                }
            }, 120);
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean isChangeUri(Map<String, Object> body) {
        if (body == null) return false;
        Object pcObj = body.get("pageContext");
        if (!(pcObj instanceof Map)) return false;
        Object rpdObj = ((Map<String, Object>) pcObj).get("RequestPayloadData");
        if (!(rpdObj instanceof Map)) return false;
        return "CHANGE_URI".equals(((Map<String, Object>) rpdObj).get("requestType"));
    }

    static String searchKey(String uri) {
        if (uri == null) return "";
        String u = uri.trim();
        if (!u.startsWith("/v3/layout/search/")) return "";
        int q = u.indexOf('?');
        String slug = (q >= 0 ? u.substring("/v3/layout/search/".length(), q)
            : u.substring("/v3/layout/search/".length()));
        String norm = normalizeSearchSlug(slug);
        return norm.isEmpty() ? "" : "search/" + norm;
    }

    static String extractQueryParam(String uri, String name) {
        if (uri == null) return null;
        int q = uri.indexOf('?');
        if (q < 0) return null;
        String prefix = name + "=";
        for (String part : uri.substring(q + 1).split("&")) {
            if (part.startsWith(prefix)) return part.substring(prefix.length());
        }
        return null;
    }

    /** Inserts or replaces a raw-encoded query parameter without creating duplicates. */
    static String setQueryParam(String uri, String name, String rawValue) {
        if (uri == null) return null;
        int q = uri.indexOf('?');
        String base = q >= 0 ? uri.substring(0, q) : uri;
        StringBuilder query = new StringBuilder();
        String prefix = name + "=";
        if (q >= 0) {
            for (String part : uri.substring(q + 1).split("&")) {
                if (part.isEmpty() || part.startsWith(prefix)) continue;
                if (query.length() > 0) query.append('&');
                query.append(part);
            }
        }
        if (rawValue != null && !rawValue.isEmpty()) {
            if (query.length() > 0) query.append('&');
            query.append(name).append('=').append(rawValue);
        }
        return query.length() > 0 ? base + "?" + query : base;
    }

    /**
     * Rewrites outgoing Myntra navigation routes (e.g. {@code /jeans} or
     * {@code https://www.myntra.com/jeans}) to append remembered {@code f=...}
     * filters so React Native initializes filter badges and checkmarks.
     */
    static String onNavigateUrl(String url) {
        if (url == null || url.isEmpty()) return url;
        if (Diag.ENABLED) SortByRatingsHelper.log("myntra nav: " + url);
        String existingF = extractQueryParam(url, "f");
        if (existingF != null && !existingF.isEmpty()) return url;
        String key = navSearchKey(url);
        if (key.isEmpty()) return url;
        String savedF = FilterMemory.get("myntra", key);
        if (savedF == null || savedF.isEmpty()) return url;
        SortByRatingsHelper.log("myntra nav auto-applied filter for " + key + ": f=" + savedF);
        return setQueryParam(url, "f", savedF);
    }

    static String navSearchKey(String url) {
        if (url == null) return "";
        String u = url.trim();
        int q = u.indexOf('?');
        String path = q >= 0 ? u.substring(0, q) : u;
        if (path.startsWith("https://www.myntra.com/")) {
            path = path.substring("https://www.myntra.com/".length());
        } else if (path.startsWith("http://www.myntra.com/")) {
            path = path.substring("http://www.myntra.com/".length());
        } else if (path.startsWith("myntra://")) {
            path = path.substring("myntra://".length());
        } else if (path.startsWith("/")) {
            path = path.substring(1);
        } else {
            return "";
        }
        if (path.startsWith("search/")) {
            path = path.substring("search/".length());
        }
        if (path.isEmpty() || path.indexOf('/') >= 0) return "";
        String norm = normalizeSearchSlug(path);
        return norm.isEmpty() ? "" : "search/" + norm;
    }

    private static String normalizeSearchSlug(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        try {
            s = URLDecoder.decode(s.replace("+", "%20"), "UTF-8");
        } catch (Exception ignored) {
            s = s.replace("%20", " ").replace("+", " ");
        }
        return s.toLowerCase(Locale.ROOT).replace('-', ' ').replaceAll("\\s+", " ").trim();
    }
}
