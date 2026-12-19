package app.template.extension.extension;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.net.URLDecoder;
import java.util.Iterator;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adds "Most rated" and "Top rated" to the Sort tab of Flipkart's own Filters page.
 *
 * <p>The tab is an ATLAS radio group: {@code dlsData.SelectionGroupData_0.value} is a list of
 * cards, each with {@code RadioButtonData_0.value = {id, label}} and a
 * {@code SelectionViewData_0.action} that rewrites the page URL
 * ({@code operationList: [{key: "sort", value: "price_asc", ...}]}). Our two cards copy the
 * "Popularity" card with their own label and sort value; the page request that follows carries
 * {@code sort=morphe_most_rated}, which {@link #onPageUri(String)} turns into the sort mode.
 */
final class FlipkartSortMenu {

    private FlipkartSortMenu() {}

    static final String MOST_RATED_VALUE = "morphe_most_rated";
    static final String TOP_RATED_VALUE = "morphe_top_rated";

    private static final Pattern SORT_PARAM = Pattern.compile("[?&]sort=([A-Za-z0-9_.%-]+)");

    /** Adds our cards to every sort radio group in the response. */
    static String rewriteResponse(String json) {
        if (json == null || json.indexOf("\"operationList\"") < 0 || json.indexOf("\"RadioButtonData_0\"") < 0) {
            return json;
        }
        try {
            JSONObject root = new JSONObject(json);
            return addCards(root, 0) ? root.toString() : json;
        } catch (Throwable t) {
            SortByRatingsHelper.log("flipkart sort menu failed: " + t);
            return json;
        }
    }

    private static boolean addCards(Object node, int depth) {
        if (depth > 16 || node == null) return false;
        boolean changed = false;
        if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            if (isSortGroup(arr) && addTo(arr)) changed = true;
            for (int i = 0; i < arr.length(); i++) {
                if (addCards(arr.opt(i), depth + 1)) changed = true;
            }
        } else if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                if (addCards(obj.opt(keys.next()), depth + 1)) changed = true;
            }
        }
        return changed;
    }

    /** The first operation of a card's selection action, or null. */
    private static JSONObject operation(JSONObject card) {
        JSONObject value = card.optJSONObject("value");
        JSONObject selection = value != null ? value.optJSONObject("SelectionViewData_0") : null;
        JSONObject action = selection != null ? selection.optJSONObject("action") : null;
        JSONObject params = action != null ? action.optJSONObject("params") : null;
        JSONArray ops = params != null ? params.optJSONArray("operationList") : null;
        return ops != null ? ops.optJSONObject(0) : null;
    }

    private static boolean isSortGroup(JSONArray arr) {
        if (arr.length() < 2) return false;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject card = arr.optJSONObject(i);
            JSONObject op = card != null ? operation(card) : null;
            if (op == null || !"sort".equals(op.optString("key"))
                || card.optJSONObject("value").optJSONObject("RadioButtonData_0") == null) {
                return false;
            }
        }
        return true;
    }

    private static boolean addTo(JSONArray arr) {
        JSONObject base = null;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject card = arr.optJSONObject(i);
            String value = operation(card).optString("value");
            if (MOST_RATED_VALUE.equals(value)) return false; // already added
            if (base == null && "popularity".equals(value)) base = card;
        }
        if (base == null) base = arr.optJSONObject(0);
        SortState.Mode mode = SortState.mode();
        if (mode == SortState.Mode.COUNT || mode == SortState.Mode.RATING) {
            for (int i = 0; i < arr.length(); i++) setSelected(arr.optJSONObject(i), false);
        }
        JSONObject most = copyOf(base, "Most rated", MOST_RATED_VALUE, mode == SortState.Mode.COUNT);
        JSONObject top = copyOf(base, "Top rated", TOP_RATED_VALUE, mode == SortState.Mode.RATING);
        if (most != null) arr.put(most);
        if (top != null) arr.put(top);
        return most != null || top != null;
    }

    private static void setSelected(JSONObject card, boolean selected) {
        JSONObject value = card != null ? card.optJSONObject("value") : null;
        JSONObject selection = value != null ? value.optJSONObject("SelectionViewData_0") : null;
        JSONObject v = selection != null ? selection.optJSONObject("value") : null;
        ListingSorter.put(v, "defaultSelected", selected);
    }

    private static JSONObject copyOf(JSONObject base, String label, String sortValue, boolean selected) {
        try {
            JSONObject card = new JSONObject(base.toString());
            JSONObject value = card.getJSONObject("value");
            String key = "Key-" + label;
            JSONObject radio = value.optJSONObject("RadioButtonData_0");
            JSONObject radioValue = radio != null ? radio.optJSONObject("value") : null;
            ListingSorter.put(radioValue, "id", key);
            ListingSorter.put(radioValue, "label", label);
            JSONObject selection = value.optJSONObject("SelectionViewData_0");
            JSONObject selectionValue = selection != null ? selection.optJSONObject("value") : null;
            ListingSorter.put(selectionValue, "itemKey", key);
            ListingSorter.put(selectionValue, "defaultSelected", selected);
            ListingSorter.put(operation(card), "value", sortValue);
            retitle(value.optJSONObject("trackerData_0"), label);
            retitle(selection != null ? selection.optJSONObject("action") : null, label);
            return card;
        } catch (Exception e) {
            return null;
        }
    }

    /** Keeps tracking payloads consistent with the new label. */
    private static void retitle(JSONObject holder, String label) {
        JSONObject tracking = holder != null ? holder.optJSONObject("tracking") : null;
        ListingSorter.put(tracking, "contentTitle", label);
    }

    private static final long SYNC_DEBOUNCE_MS = 2500L;
    private static volatile String sFiltersOpenKey;
    private static volatile long sFiltersOpenAt;
    private static volatile String sLastSyncKey;
    private static volatile long sLastSyncAtMs;

    static void onContentUri(android.net.Uri uri) {
        if (uri == null) return;
        String screenUrl = uri.getQueryParameter("screen_url");
        if (screenUrl == null || screenUrl.isEmpty() || !isSearchOrBrowse(screenUrl)) return;
        String key = searchKey(screenUrl);
        if (key.isEmpty()) return;
        String raw = extractFilterParams(screenUrl);
        if (raw != null && !raw.isEmpty()) return;
        if (isRecentFilters(key)) return;
        String saved = FilterMemory.get("flipkart", key);
        if (saved == null || saved.isEmpty()) return;
        String baseUrl = toAbsoluteFlipkartUrl(stripFilterParams(screenUrl));
        FilterMemory.setActive("flipkart", key, saved, baseUrl);
        scheduleNativeUiSync(key, setFilterParams(baseUrl, saved));
        SortByRatingsHelper.log("flipkart cache auto-applied filter for " + key + ": " + saved);
    }

    /**
     * Intercepts React-MultiWidget repository {@code fetchPageData(pageUrl, forceFetch, ...)}
     * so both cached and fresh {@code BrowseReactViewModelFragment} searches remember and
     * auto-apply {@code p[]=facets.*} filters.
     */
    static String onReactPageUrl(String pageUrl, boolean forceFetch) {
        if (pageUrl == null || pageUrl.isEmpty()) return pageUrl;
        if (noteFiltersSheet(pageUrl)) return pageUrl;
        String key = searchKey(pageUrl);
        boolean clearAction = forceFetch && !key.isEmpty() && key.equals(FilterMemory.activeSearchKey());
        return processSearchUri(pageUrl, clearAction, false, true);
    }

    /**
     * Intercepts MAPI page requests ({@code com.flipkart.rome.datatypes.request.page.v4.m})
     * to remember applied {@code p[]=facets.*} filters per search query and auto-apply them
     * on fresh searches.
     */
    static void onPageRequest(Object pageRequest) {
        if (pageRequest == null) return;
        try {
            Field aField = pageRequest.getClass().getField("a");
            Object aVal = aField.get(pageRequest);
            if (!(aVal instanceof String)) return;
            String uri = (String) aVal;
            if (noteFiltersSheet(uri)) return;
            String updated = processSearchUri(
                uri,
                isExistingPageRefresh(pageRequest),
                isPagination(pageRequest, uri),
                true);
            if (!uri.equals(updated)) {
                aField.set(pageRequest, updated);
            }
        } catch (Throwable t) {
            SortByRatingsHelper.log("flipkart filter memory failed: " + t);
        }
    }

    private static boolean noteFiltersSheet(String uri) {
        if (!uri.startsWith("/filters") && !uri.contains("/filters?")) return false;
        String k = searchKey(uri);
        if (!k.isEmpty()) {
            sFiltersOpenKey = k;
            sFiltersOpenAt = SystemClock.elapsedRealtime();
        }
        return true;
    }

    private static boolean isRecentFilters(String key) {
        return key.equals(sFiltersOpenKey)
            && SystemClock.elapsedRealtime() - sFiltersOpenAt < 60_000L;
    }

    private static String processSearchUri(String uri, boolean clearAction,
                                           boolean pagination, boolean syncUi) {
        if (!isSearchOrBrowse(uri)) return uri;
        String key = searchKey(uri);
        if (key.isEmpty()) return uri;

        String baseUrl = toAbsoluteFlipkartUrl(stripFilterParams(uri));
        String raw = extractFilterParams(uri);
        if (raw != null && !raw.isEmpty()) {
            FilterMemory.setActive("flipkart", key, raw, baseUrl);
            FilterMemory.put("flipkart", key, raw);
            sFiltersOpenKey = null;
            return uri;
        }

        if (isRecentFilters(key) || clearAction) {
            FilterMemory.remove("flipkart", key);
            sFiltersOpenKey = null;
            return uri;
        }

        String saved = FilterMemory.get("flipkart", key);
        if (saved == null || saved.isEmpty()) {
            FilterMemory.clearActive();
            return uri;
        }

        String injected = setFilterParams(uri, saved);
        FilterMemory.setActive("flipkart", key, saved, baseUrl);
        if (syncUi && !pagination) {
            scheduleNativeUiSync(key, toAbsoluteFlipkartUrl(injected));
        }
        SortByRatingsHelper.log("flipkart auto-applied filter for " + key + ": " + saved);
        return injected;
    }

    private static String toAbsoluteFlipkartUrl(String uri) {
        if (uri.startsWith("https://")) return uri;
        if (uri.startsWith("http://")) return "https://" + uri.substring("http://".length());
        return "https://www.flipkart.com" + uri;
    }

    private static boolean isSearchOrBrowse(String uri) {
        if (uri == null) return false;
        int q = uri.indexOf('?');
        if (q < 0) return false;
        if (uri.contains("/searchsuggestion") || uri.contains("/p/")) return false;
        return uri.contains("/search?") || uri.contains("q=") || uri.contains("sid=");
    }

    static String searchKey(String uri) {
        if (uri == null) return "";
        String q = extractQueryParam(uri, "q");
        if (q != null && !q.isEmpty()) {
            return normalizeKey(q);
        }
        String sid = extractQueryParam(uri, "sid");
        if (sid != null && !sid.isEmpty() && !"search.flipkart.com".equals(sid)) {
            return "sid:" + normalizeKey(sid);
        }
        return "";
    }

    private static String normalizeKey(String raw) {
        try {
            raw = URLDecoder.decode(raw, "UTF-8");
        } catch (Exception ignored) {
        }
        return raw.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static String extractQueryParam(String uri, String name) {
        int q = uri.indexOf('?');
        if (q < 0) return null;
        String query = uri.substring(q + 1);
        for (String param : query.split("&")) {
            int eq = param.indexOf('=');
            if (eq > 0 && name.equals(param.substring(0, eq))) {
                return param.substring(eq + 1);
            }
        }
        return null;
    }

    static String extractFilterParams(String uri) {
        if (uri == null) return null;
        int q = uri.indexOf('?');
        if (q < 0) return null;
        StringBuilder sb = new StringBuilder();
        for (String param : uri.substring(q + 1).split("&")) {
            String normalized = normalizeFacetParam(param);
            if (normalized == null) continue;
            if (sb.length() > 0) sb.append('&');
            sb.append(normalized);
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    private static String normalizeFacetParam(String param) {
        if (param == null || param.isEmpty()) return null;
        if (param.startsWith("p[]=facets.")) return param;
        if (param.startsWith("p%5B%5D=facets.")) {
            return "p[]=" + param.substring("p%5B%5D=".length());
        }
        return null;
    }

    static String stripFilterParams(String uri) {
        if (uri == null) return "";
        int q = uri.indexOf('?');
        if (q < 0) return uri;
        String base = uri.substring(0, q);
        StringBuilder sb = new StringBuilder();
        for (String param : uri.substring(q + 1).split("&")) {
            if (param.isEmpty() || normalizeFacetParam(param) != null) continue;
            if (sb.length() > 0) sb.append('&');
            sb.append(param);
        }
        return sb.length() > 0 ? base + "?" + sb : base;
    }

    static String setFilterParams(String url, String rawFilters) {
        String clean = stripFilterParams(url);
        if (rawFilters == null || rawFilters.isEmpty()) return clean;
        return clean + (clean.indexOf('?') >= 0 ? "&" : "?") + rawFilters;
    }

    private static boolean isExistingPageRefresh(Object pageRequest) {
        try {
            Object l = pageRequest.getClass().getField("b").get(pageRequest);
            if (l == null) return false;
            Object hash = l.getClass().getField("a").get(l);
            return hash instanceof String && !((String) hash).isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isPagination(Object pageRequest, String uri) {
        try {
            Object l = pageRequest.getClass().getField("b").get(pageRequest);
            if (l != null) {
                Object pageNum = l.getClass().getField("h").get(l);
                if (pageNum instanceof Integer && ((Integer) pageNum) > 1) return true;
            }
        } catch (Throwable ignored) {
        }
        String p = extractQueryParam(uri, "page");
        return p != null && !p.isEmpty() && !"1".equals(p);
    }

    private static void scheduleNativeUiSync(final String searchKey, final String targetUrl) {
        long now = SystemClock.elapsedRealtime();
        if (searchKey.equals(sLastSyncKey) && now - sLastSyncAtMs < SYNC_DEBOUNCE_MS) {
            return;
        }
        sLastSyncKey = searchKey;
        sLastSyncAtMs = now;
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() {
                Activity a = SortOverlay.resumedActivity();
                if (a != null) {
                    ListingReturn.launchPackageUrl(a, targetUrl);
                }
            }
        }, 120L);
    }

    /**
     * The page URI of a page fetch the app is sending. After the user taps one of the radio
     * cards the page is fetched again with {@code sort=<value>} in its query.
     */
    static void onPageUri(String uri) {
        if (uri == null) return;
        ProductPage.onFlipkartUri(uri);
        ListingReturn.noteFlipkartPage(uri);
        Matcher m = SORT_PARAM.matcher(uri);
        if (!m.find()) return;
        String value = m.group(1);
        if (Diag.ENABLED) SortByRatingsHelper.log("flipkart page uri sort=" + value);
        SortState.applyMenuSelection(value, MOST_RATED_VALUE, TOP_RATED_VALUE);
    }
}
