package app.template.extension.extension;

import android.app.Application;
import android.content.SharedPreferences;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Remembers the last filter query/payload the user applied for each search
 * query (per app), so searching the same term again auto-applies those filters.
 */
final class FilterMemory {

    private FilterMemory() {}

    static final class FilterValue {
        final String rawValue;
        final String label;
        final Integer swatchColor;

        FilterValue(String rawValue, String label, Integer swatchColor) {
            this.rawValue = rawValue;
            this.label = label;
            this.swatchColor = swatchColor;
        }
    }

    static final class FilterItem {
        final String rawToken;
        final String category;
        final String label;
        final List<FilterValue> values;

        FilterItem(String rawToken, String category, String label, List<FilterValue> values) {
            this.rawToken = rawToken;
            this.category = category;
            this.label = label;
            this.values = values;
        }
    }

    private static final String PREFS = "morphe_filters";
    private static final Pattern RANGE_PATTERN =
        Pattern.compile("^([0-9]+(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?)\\s+TO\\s+([0-9]+(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?)$",
            Pattern.CASE_INSENSITIVE);
    private static final Map<String, String> sCache = new HashMap<>();
    private static volatile boolean sTestMode;

    // Meesho display names learned from sort-filter responses
    // (label_id -> label, label_value_id -> display_name); persisted so the
    // panel still reads well after a process restart.
    private static final Map<String, String> sMeeshoLabelNames = new LinkedHashMap<>();
    private static final Map<String, String> sMeeshoValueNames = new LinkedHashMap<>();
    private static boolean sMeeshoLabelsLoaded;

    // Amazon display names learned from filter anchors on the results page
    // ("facet:value" -> label); persisted like the Meesho names above.
    private static final Map<String, String> sAmazonLabels = new LinkedHashMap<>();
    private static boolean sAmazonLabelsLoaded;

    private static volatile String sActiveApp;
    private static volatile String sActiveKey;
    private static volatile String sActiveRaw;
    private static volatile String sActiveBaseUrl;
    private static volatile List<FilterItem> sActiveItems = Collections.emptyList();

    static synchronized String get(String app, String searchKey) {
        if (app == null || searchKey == null || searchKey.isEmpty()) return null;
        String k = key(app, searchKey);
        if (sCache.containsKey(k)) return sCache.get(k);
        if (sTestMode) return null;
        SharedPreferences p = prefs();
        if (p == null) return null;
        String val = p.getString(k, null);
        if (val != null && !val.isEmpty()) {
            sCache.put(k, val);
            return val;
        }
        return null;
    }

    static synchronized void put(String app, String searchKey, String filterValue) {
        if (app == null || searchKey == null || searchKey.isEmpty()) return;
        if (filterValue == null || filterValue.isEmpty()) {
            remove(app, searchKey);
            return;
        }
        String k = key(app, searchKey);
        sCache.put(k, filterValue);
        String baseUrl = (app.equals(sActiveApp) && searchKey.equals(sActiveKey)) ? sActiveBaseUrl : null;
        setActive(app, searchKey, filterValue, baseUrl);
        if (sTestMode) return;
        SharedPreferences p = prefs();
        if (p != null) p.edit().putString(k, filterValue).apply();
    }

    static synchronized void remove(String app, String searchKey) {
        if (app == null || searchKey == null || searchKey.isEmpty()) return;
        String k = key(app, searchKey);
        sCache.remove(k);
        if (app.equals(sActiveApp) && searchKey.equals(sActiveKey)) {
            sActiveRaw = null;
            sActiveItems = Collections.emptyList();
        }
        if (sTestMode) return;
        SharedPreferences p = prefs();
        if (p != null && p.contains(k)) p.edit().remove(k).apply();
    }

    static synchronized void setActive(String app, String searchKey, String rawValue) {
        setActive(app, searchKey, rawValue, null);
    }

    static synchronized void setActive(String app, String searchKey, String rawValue, String baseUrl) {
        sActiveApp = app;
        sActiveKey = searchKey;
        sActiveRaw = rawValue;
        if (baseUrl != null && !baseUrl.isEmpty()) {
            sActiveBaseUrl = baseUrl;
        }
        rebuildActiveItems();
    }

    static synchronized void clearActive() {
        sActiveApp = null;
        sActiveKey = null;
        sActiveRaw = null;
        sActiveBaseUrl = null;
        sActiveItems = Collections.emptyList();
    }

    private static void rebuildActiveItems() {
        String raw = sActiveRaw;
        if (raw == null || raw.isEmpty()) {
            sActiveItems = Collections.emptyList();
            return;
        }
        if ("myntra".equals(sActiveApp)) {
            sActiveItems = Collections.unmodifiableList(parseMyntraItems(raw));
            return;
        }
        if ("flipkart".equals(sActiveApp)) {
            sActiveItems = Collections.unmodifiableList(parseFlipkartItems(raw));
            return;
        }
        if ("meesho".equals(sActiveApp)) {
            sActiveItems = Collections.unmodifiableList(parseMeeshoItems(raw));
            return;
        }
        if ("amazon".equals(sActiveApp)) {
            sActiveItems = Collections.unmodifiableList(parseAmazonItems(raw));
            return;
        }
        List<FilterValue> single = Collections.singletonList(new FilterValue(raw, raw, null));
        sActiveItems = Collections.singletonList(new FilterItem(raw, "Filter", raw, single));
    }

    static synchronized String activeSearchTitle() {
        String k = sActiveKey;
        if (k == null || k.isEmpty()) return "";
        if (k.startsWith("search/")) return k.substring("search/".length());
        return k;
    }

    static synchronized String activeSearchKey() {
        return sActiveKey;
    }

    static synchronized String activeApp() {
        return sActiveApp;
    }

    static synchronized String activeRaw() {
        return sActiveRaw;
    }

    static synchronized String activeBaseUrl() {
        return sActiveBaseUrl;
    }

    static synchronized List<FilterItem> activeItems() {
        return sActiveItems;
    }

    static synchronized int activeCount() {
        return sActiveItems.size();
    }

    static synchronized int activeSelectionCount() {
        int count = 0;
        for (FilterItem item : sActiveItems) count += item.values.size();
        return count;
    }

    static synchronized void removeActiveItem(int index) {
        if (sActiveApp == null || sActiveKey == null) return;
        List<FilterItem> items = sActiveItems;
        if (index < 0 || index >= items.size()) return;
        if (items.size() == 1) {
            remove(sActiveApp, sActiveKey);
            return;
        }
        if ("myntra".equals(sActiveApp)) {
            StringBuilder decoded = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                if (i == index) continue;
                if (decoded.length() > 0) decoded.append("::");
                decoded.append(items.get(i).rawToken);
            }
            put(sActiveApp, sActiveKey, encodeMyntraF(decoded.toString()));
        } else if ("flipkart".equals(sActiveApp)) {
            StringBuilder joined = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                if (i == index) continue;
                for (FilterValue fv : items.get(i).values) {
                    if (joined.length() > 0) joined.append('&');
                    joined.append(fv.rawValue);
                }
            }
            if (joined.length() == 0) remove(sActiveApp, sActiveKey);
            else put(sActiveApp, sActiveKey, joined.toString());
        } else if ("meesho".equals(sActiveApp)) {
            StringBuilder joined = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                if (i == index) continue;
                for (FilterValue fv : items.get(i).values) {
                    if (joined.length() > 0) joined.append(',');
                    joined.append(fv.rawValue);
                }
            }
            if (joined.length() == 0) remove(sActiveApp, sActiveKey);
            else put(sActiveApp, sActiveKey, joined.toString());
        } else if ("amazon".equals(sActiveApp)) {
            String rebuilt = rebuildAmazonRaw(items, index, -1);
            if (rebuilt == null || rebuilt.isEmpty()) remove(sActiveApp, sActiveKey);
            else put(sActiveApp, sActiveKey, rebuilt);
        } else {
            remove(sActiveApp, sActiveKey);
        }
    }

    static synchronized void removeActiveValue(int itemIndex, int valueIndex) {
        if (sActiveApp == null || sActiveKey == null) return;
        List<FilterItem> items = sActiveItems;
        if (itemIndex < 0 || itemIndex >= items.size()) return;
        FilterItem target = items.get(itemIndex);
        if (target.values.size() <= 1 || valueIndex < 0 || valueIndex >= target.values.size()) {
            if (target.values.size() <= 1) removeActiveItem(itemIndex);
            return;
        }
        if ("flipkart".equals(sActiveApp)) {
            StringBuilder joined = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                List<FilterValue> vals = items.get(i).values;
                for (int j = 0; j < vals.size(); j++) {
                    if (i == itemIndex && j == valueIndex) continue;
                    if (joined.length() > 0) joined.append('&');
                    joined.append(vals.get(j).rawValue);
                }
            }
            if (joined.length() == 0) remove(sActiveApp, sActiveKey);
            else put(sActiveApp, sActiveKey, joined.toString());
            return;
        }
        if ("meesho".equals(sActiveApp)) {
            StringBuilder joined = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                List<FilterValue> vals = items.get(i).values;
                for (int j = 0; j < vals.size(); j++) {
                    if (i == itemIndex && j == valueIndex) continue;
                    if (joined.length() > 0) joined.append(',');
                    joined.append(vals.get(j).rawValue);
                }
            }
            if (joined.length() == 0) remove(sActiveApp, sActiveKey);
            else put(sActiveApp, sActiveKey, joined.toString());
            return;
        }
        if ("amazon".equals(sActiveApp)) {
            String rebuilt = rebuildAmazonRaw(items, itemIndex, valueIndex);
            if (rebuilt == null || rebuilt.isEmpty()) remove(sActiveApp, sActiveKey);
            else put(sActiveApp, sActiveKey, rebuilt);
            return;
        }
        if (!"myntra".equals(sActiveApp)) {
            removeActiveItem(itemIndex);
            return;
        }
        int colon = target.rawToken.indexOf(':');
        if (colon <= 0) {
            removeActiveItem(itemIndex);
            return;
        }
        String rawCat = target.rawToken.substring(0, colon);
        StringBuilder rebuiltVals = new StringBuilder();
        for (int i = 0; i < target.values.size(); i++) {
            if (i == valueIndex) continue;
            if (rebuiltVals.length() > 0) rebuiltVals.append(',');
            rebuiltVals.append(target.values.get(i).rawValue);
        }
        String rebuiltToken = rawCat + ":" + rebuiltVals;
        StringBuilder decoded = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (decoded.length() > 0) decoded.append("::");
            decoded.append(i == itemIndex ? rebuiltToken : items.get(i).rawToken);
        }
        put(sActiveApp, sActiveKey, encodeMyntraF(decoded.toString()));
    }

    static synchronized void clearCurrent() {
        if (sActiveApp != null && sActiveKey != null) {
            remove(sActiveApp, sActiveKey);
        } else {
            clearActive();
        }
    }

    static List<FilterItem> parseMyntraItems(String rawF) {
        if (rawF == null || rawF.isEmpty()) return Collections.emptyList();
        String decoded;
        try {
            decoded = URLDecoder.decode(rawF, "UTF-8");
        } catch (Exception e) {
            decoded = rawF;
        }
        List<FilterItem> out = new ArrayList<>();
        for (String part : decoded.split("::")) {
            String p = part.trim();
            if (p.isEmpty()) continue;
            out.add(parseMyntraToken(p));
        }
        return out;
    }

    private static FilterItem parseMyntraToken(String token) {
        int colon = token.indexOf(':');
        if (colon <= 0) {
            return new FilterItem(token, "Filter", token,
                Collections.singletonList(new FilterValue(token, token, null)));
        }
        String rawKey = token.substring(0, colon).trim();
        String cat = prettifyKey(rawKey);
        String rawVal = token.substring(colon + 1).trim();
        List<FilterValue> values = new ArrayList<>();
        StringBuilder summary = new StringBuilder();
        boolean colorKey = isColorKey(rawKey);
        for (String piece : rawVal.split(",")) {
            String rawPiece = piece.trim();
            if (rawPiece.isEmpty()) continue;
            FilterValue fv = parseMyntraValue(rawKey, rawPiece, colorKey);
            values.add(fv);
            if (summary.length() > 0) summary.append(", ");
            summary.append(fv.label);
        }
        if (values.isEmpty()) {
            values.add(new FilterValue(rawVal, rawVal, null));
            summary.append(rawVal);
        }
        return new FilterItem(token, cat, cat + ": " + summary, Collections.unmodifiableList(values));
    }

    private static FilterValue parseMyntraValue(String rawKey, String rawPiece, boolean colorKey) {
        String display = rawPiece;
        Integer swatch = null;
        int under = display.lastIndexOf('_');
        if (under > 0) {
            String suffix = display.substring(under + 1);
            boolean hexMatch = (suffix.length() == 6 || (colorKey && suffix.length() >= 3 && suffix.length() <= 8))
                && isHex(suffix);
            if (hexMatch) {
                display = display.substring(0, under);
                swatch = parseHexSwatch(suffix);
            }
        }
        display = prettifyRange(rawKey, display);
        return new FilterValue(rawPiece, display, swatch);
    }

    private static Integer parseHexSwatch(String hex) {
        try {
            if (hex.length() == 6) {
                return 0xFF000000 | Integer.parseInt(hex, 16);
            }
            if (hex.length() == 3) {
                int r = Integer.parseInt(hex.substring(0, 1), 16) * 17;
                int g = Integer.parseInt(hex.substring(1, 2), 16) * 17;
                int b = Integer.parseInt(hex.substring(2, 3), 16) * 17;
                return 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        } catch (NumberFormatException ignored) {
        }
        return null;
    }

    private static String prettifyRange(String rawKey, String value) {
        Matcher m = RANGE_PATTERN.matcher(value.trim());
        if (!m.matches()) return value;
        String lo = cleanNumber(m.group(1));
        String hi = cleanNumber(m.group(2));
        String k = rawKey.toLowerCase(Locale.ROOT);
        if (k.contains("discount")) {
            return "100".equals(hi) ? lo + "%+ off" : lo + "% – " + hi + "% off";
        }
        if (k.contains("price")) {
            double hiVal = parseDoubleSafe(m.group(2));
            return hiVal >= 100000d ? "₹" + lo + "+" : "₹" + lo + " – ₹" + hi;
        }
        if (k.contains("rating")) {
            return "5".equals(hi) ? lo + "★ & above" : lo + "★ – " + hi + "★";
        }
        return lo + " – " + hi;
    }

    private static String cleanNumber(String raw) {
        if (raw == null) return "";
        return raw.endsWith(".0") ? raw.substring(0, raw.length() - 2) : raw;
    }

    private static double parseDoubleSafe(String raw) {
        try {
            return Double.parseDouble(raw);
        } catch (Exception e) {
            return -1d;
        }
    }

    private static boolean isColorKey(String k) {
        String lower = k.toLowerCase(Locale.ROOT);
        return lower.equals("color") || lower.equals("colour");
    }

    private static String encodeMyntraF(String decoded) {
        try {
            return URLEncoder.encode(decoded, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            return decoded;
        }
    }

    private static String prettifyKey(String k) {
        if ("size_facet".equalsIgnoreCase(k)) return "Size";
        if ("discount_range".equalsIgnoreCase(k)) return "Discount";
        if ("price_range".equalsIgnoreCase(k)) return "Price";
        if ("rating_range".equalsIgnoreCase(k) || "rating".equalsIgnoreCase(k)) return "Rating";
        if ("categories".equalsIgnoreCase(k) || "master_category".equalsIgnoreCase(k)) return "Category";
        if ("article_type".equalsIgnoreCase(k)) return "Article Type";
        if ("ideal_for".equalsIgnoreCase(k)) return "Gender";
        if ("promo".equalsIgnoreCase(k)) return "Offers";
        if ("fulfilled_by_flipkart".equalsIgnoreCase(k) || "f_assured".equalsIgnoreCase(k)) return "F-Assured";
        if (k.indexOf('_') < 0) {
            if (k.isEmpty()) return k;
            return Character.toUpperCase(k.charAt(0)) + (k.length() > 1 ? k.substring(1) : "");
        }
        StringBuilder sb = new StringBuilder();
        for (String w : k.split("_")) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(w.charAt(0)));
            if (w.length() > 1) sb.append(w.substring(1).toLowerCase(Locale.ROOT));
        }
        return sb.length() > 0 ? sb.toString() : k;
    }

    static List<FilterItem> parseFlipkartItems(String rawParams) {
        if (rawParams == null || rawParams.isEmpty()) return Collections.emptyList();
        Map<String, List<FilterValue>> grouped = new LinkedHashMap<>();
        Map<String, String> categories = new LinkedHashMap<>();
        for (String param : rawParams.split("&")) {
            String token = param.trim();
            if (token.isEmpty()) continue;
            int eq = token.indexOf('=');
            if (eq <= 0 || eq == token.length() - 1) continue;
            String encodedVal = token.substring(eq + 1);
            String decoded = urlDecodeSafe(urlDecodeSafe(encodedVal));
            int innerEq = decoded.indexOf('=');
            String rawKey = innerEq > 0 ? decoded.substring(0, innerEq).trim() : "filter";
            String rawVal = innerEq > 0 ? decoded.substring(innerEq + 1).trim() : decoded;
            if (rawKey.startsWith("facets.")) rawKey = rawKey.substring("facets.".length());
            if (rawKey.endsWith("[]")) rawKey = rawKey.substring(0, rawKey.length() - 2);
            String cat = prettifyKey(rawKey);
            String displayVal = prettifyFlipkartValue(rawKey, rawVal);
            List<FilterValue> list = grouped.get(rawKey);
            if (list == null) {
                list = new ArrayList<>();
                grouped.put(rawKey, list);
                categories.put(rawKey, cat);
            }
            list.add(new FilterValue(token, displayVal, null));
        }
        List<FilterItem> out = new ArrayList<>(grouped.size());
        for (Map.Entry<String, List<FilterValue>> e : grouped.entrySet()) {
            String rawKey = e.getKey();
            String cat = categories.get(rawKey);
            List<FilterValue> vals = Collections.unmodifiableList(e.getValue());
            StringBuilder summary = new StringBuilder();
            for (FilterValue fv : vals) {
                if (summary.length() > 0) summary.append(", ");
                summary.append(fv.label);
            }
            out.add(new FilterItem(rawKey, cat, cat + ": " + summary, vals));
        }
        return out;
    }

    private static String prettifyFlipkartValue(String rawKey, String rawVal) {
        if (rawVal == null || rawVal.isEmpty()) return "";
        String v = rawVal.trim();
        if ("fulfilled_by_flipkart".equalsIgnoreCase(rawKey) || "f_assured".equalsIgnoreCase(rawKey)) {
            if ("true".equalsIgnoreCase(v)) return "Yes";
        }
        if ("rating".equalsIgnoreCase(rawKey) && v.endsWith("★ & above")) return v;
        if ("rating".equalsIgnoreCase(rawKey) && v.endsWith("★")) return v + " & above";
        if (v.startsWith("vl:") && v.length() > 3) return "Deal (" + v.substring(3, Math.min(v.length(), 9)) + ")";
        return prettifyRange(rawKey, v);
    }

    private static String urlDecodeSafe(String s) {
        try {
            return URLDecoder.decode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    /**
     * Meesho remembered selections are the comma-joined base64 payloads
     * ({@code {"field":"labels.<id>","op":"in","value":"<vid>"}}); display
     * names come from {@link #noteMeeshoLabels} when known.
     */
    static List<FilterItem> parseMeeshoItems(String raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        ensureMeeshoLabelsLoaded();
        Map<String, List<FilterValue>> grouped = new LinkedHashMap<>();
        Map<String, String> categories = new LinkedHashMap<>();
        for (MeeshoFilters.Payload p : MeeshoFilters.decodeRaw(raw)) {
            String cat = sMeeshoLabelNames.get(p.labelId);
            if (cat == null || cat.isEmpty()) {
                cat = p.labelId.isEmpty() ? "Filter" : "Label " + p.labelId;
            }
            String display = sMeeshoValueNames.get(p.valueId);
            if (display == null || display.isEmpty()) {
                display = p.valueId.isEmpty() ? p.raw : "Value " + p.valueId;
            }
            List<FilterValue> list = grouped.get(p.labelId);
            if (list == null) {
                list = new ArrayList<>();
                grouped.put(p.labelId, list);
                categories.put(p.labelId, cat);
            }
            list.add(new FilterValue(p.raw, display, null));
        }
        List<FilterItem> out = new ArrayList<>(grouped.size());
        for (Map.Entry<String, List<FilterValue>> e : grouped.entrySet()) {
            String cat = categories.get(e.getKey());
            List<FilterValue> vals = Collections.unmodifiableList(e.getValue());
            StringBuilder summary = new StringBuilder();
            for (FilterValue fv : vals) {
                if (summary.length() > 0) summary.append(", ");
                summary.append(fv.label);
            }
            out.add(new FilterItem(e.getKey(), cat, cat + ": " + summary, vals));
        }
        return out;
    }

    static synchronized void noteMeeshoLabels(Map<String, String> labelNames,
                                                Map<String, String> valueNames) {
        ensureMeeshoLabelsLoadedLocked();
        boolean changed = false;
        if (labelNames != null) {
            for (Map.Entry<String, String> e : labelNames.entrySet()) {
                if (e.getKey() == null || e.getValue() == null) continue;
                if (!e.getValue().equals(sMeeshoLabelNames.get(e.getKey()))) {
                    sMeeshoLabelNames.put(e.getKey(), e.getValue());
                    changed = true;
                }
            }
        }
        if (valueNames != null) {
            for (Map.Entry<String, String> e : valueNames.entrySet()) {
                if (e.getKey() == null || e.getValue() == null) continue;
                if (!e.getValue().equals(sMeeshoValueNames.get(e.getKey()))) {
                    sMeeshoValueNames.put(e.getKey(), e.getValue());
                    changed = true;
                }
            }
        }
        if (!changed) return;
        if (!sTestMode) {
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit()
                    .putString("meesho:labelNames", encodeNameMap(sMeeshoLabelNames))
                    .putString("meesho:valueNames", encodeNameMap(sMeeshoValueNames))
                    .apply();
            }
        }
        if ("meesho".equals(sActiveApp)) rebuildActiveItems();
    }

    private static void ensureMeeshoLabelsLoaded() {
        synchronized (FilterMemory.class) {
            ensureMeeshoLabelsLoadedLocked();
        }
    }

    private static void ensureMeeshoLabelsLoadedLocked() {
        if (sMeeshoLabelsLoaded) return;
        sMeeshoLabelsLoaded = true;
        if (sTestMode) return;
        SharedPreferences p = prefs();
        if (p == null) return;
        decodeNameMap(p.getString("meesho:labelNames", null), sMeeshoLabelNames);
        decodeNameMap(p.getString("meesho:valueNames", null), sMeeshoValueNames);
    }

    private static String encodeNameMap(Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(e.getKey()).append('\t')
                .append(e.getValue().replace('\t', ' ').replace('\n', ' '));
        }
        return sb.toString();
    }

    private static void decodeNameMap(String raw, Map<String, String> into) {
        if (raw == null || raw.isEmpty()) return;
        for (String line : raw.split("\n")) {
            int tab = line.indexOf('\t');
            if (tab <= 0 || tab == line.length() - 1) continue;
            into.put(line.substring(0, tab), line.substring(tab + 1));
        }
    }

    /**
     * Amazon remembered selections are the decoded {@code rh} value:
     * comma-joined {@code facet:value} tokens, values of one facet joined
     * with {@code |} (e.g. {@code p_72:1318476031,p_n_size_two_browse-vebin:1975317031|1975332031}).
     */
    static List<FilterItem> parseAmazonItems(String raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        ensureAmazonLabelsLoaded();
        Map<String, List<FilterValue>> grouped = new LinkedHashMap<>();
        Map<String, String> categories = new LinkedHashMap<>();
        for (String token : raw.split(",")) {
            String t = token.trim();
            int colon = t.indexOf(':');
            if (colon <= 0) continue;
            String facet = t.substring(0, colon).trim();
            String valuesPart = t.substring(colon + 1).trim();
            if (facet.isEmpty() || valuesPart.isEmpty()) continue;
            List<FilterValue> list = grouped.get(facet);
            if (list == null) {
                list = new ArrayList<>();
                grouped.put(facet, list);
                categories.put(facet, amazonCategory(facet));
            }
            for (String v : valuesPart.split("\\|")) {
                String value = v.trim();
                if (!value.isEmpty()) list.add(new FilterValue(value, amazonValueLabel(facet, value), null));
            }
        }
        List<FilterItem> out = new ArrayList<>(grouped.size());
        for (Map.Entry<String, List<FilterValue>> e : grouped.entrySet()) {
            if (e.getValue().isEmpty()) continue;
            String cat = categories.get(e.getKey());
            List<FilterValue> vals = Collections.unmodifiableList(e.getValue());
            StringBuilder summary = new StringBuilder();
            for (FilterValue fv : vals) {
                if (summary.length() > 0) summary.append(", ");
                summary.append(fv.label);
            }
            out.add(new FilterItem(e.getKey(), cat, cat + ": " + summary, vals));
        }
        return out;
    }

    private static String rebuildAmazonRaw(List<FilterItem> items, int skipItem, int skipValueOfItem) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i == skipItem && skipValueOfItem < 0) continue;
            FilterItem item = items.get(i);
            StringBuilder vals = new StringBuilder();
            for (int j = 0; j < item.values.size(); j++) {
                if (i == skipItem && j == skipValueOfItem) continue;
                if (vals.length() > 0) vals.append('|');
                vals.append(item.values.get(j).rawValue);
            }
            if (vals.length() == 0) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(item.rawToken).append(':').append(vals);
        }
        return sb.toString();
    }

    private static String amazonCategory(String facet) {
        if ("p_72".equals(facet)) return "Customer Reviews";
        if ("p_36".equals(facet)) return "Price";
        if ("p_n_g-101015233022111".equals(facet)) return "Gender";
        if ("p_n_size_two_browse-vebin".equals(facet)) return "Colour";
        if ("p_n_deal_type".equals(facet)) return "Deals";
        return "Filter";
    }

    private static String amazonValueLabel(String facet, String value) {
        if ("p_72".equals(facet) && "1318476031".equals(value)) return "4★ & Up";
        if ("p_36".equals(facet)) {
            String price = prettifyAmazonPrice(value);
            if (price != null) return price;
        }
        String learned = sAmazonLabels.get(facet + ":" + value);
        if (learned != null && !learned.isEmpty() && !"& Up".equals(learned)) return learned;
        return value;
    }

    /** Amazon price facet values are paise ranges: {@code -40000}, {@code 40000-60000}, {@code 100000-}. */
    private static String prettifyAmazonPrice(String value) {
        try {
            if (value.startsWith("-")) {
                return "Under ₹" + formatIndian(Long.parseLong(value.substring(1)) / 100);
            }
            int dash = value.indexOf('-');
            if (dash < 0) return "₹" + formatIndian(Long.parseLong(value) / 100);
            long lo = Long.parseLong(value.substring(0, dash)) / 100;
            if (dash == value.length() - 1) return "Over ₹" + formatIndian(lo);
            long hi = Long.parseLong(value.substring(dash + 1)) / 100;
            return "₹" + formatIndian(lo) + " – ₹" + formatIndian(hi);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String formatIndian(long n) {
        String s = String.valueOf(Math.abs(n));
        if (s.length() <= 3) return s;
        String head = s.substring(0, s.length() - 3);
        String tail = s.substring(s.length() - 3);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < head.length(); i++) {
            if (i > 0 && (head.length() - i) % 2 == 0) sb.append(',');
            sb.append(head.charAt(i));
        }
        return sb.append(',').append(tail).toString();
    }

    static synchronized void noteAmazonLabels(Map<String, String> labels) {
        ensureAmazonLabelsLoadedLocked();
        boolean changed = false;
        if (labels != null) {
            for (Map.Entry<String, String> e : labels.entrySet()) {
                if (e.getKey() == null || e.getValue() == null || e.getValue().isEmpty()) continue;
                if (!e.getValue().equals(sAmazonLabels.get(e.getKey()))) {
                    sAmazonLabels.put(e.getKey(), e.getValue());
                    changed = true;
                }
            }
        }
        if (!changed) return;
        if (!sTestMode) {
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit().putString("amazon:filterLabels", encodeNameMap(sAmazonLabels)).apply();
            }
        }
        if ("amazon".equals(sActiveApp)) rebuildActiveItems();
    }

    private static void ensureAmazonLabelsLoaded() {
        synchronized (FilterMemory.class) {
            ensureAmazonLabelsLoadedLocked();
        }
    }

    private static void ensureAmazonLabelsLoadedLocked() {
        if (sAmazonLabelsLoaded) return;
        sAmazonLabelsLoaded = true;
        if (sTestMode) return;
        SharedPreferences p = prefs();
        if (p == null) return;
        decodeNameMap(p.getString("amazon:filterLabels", null), sAmazonLabels);
    }

    static String buildReloadUrl(String baseUrl, String app, String raw) {
        if (baseUrl == null || baseUrl.isEmpty()) return baseUrl;
        if ("myntra".equals(app)) return MyntraSortMenu.setQueryParam(baseUrl, "f", raw);
        if ("flipkart".equals(app)) return FlipkartSortMenu.setFilterParams(baseUrl, raw);
        if ("amazon".equals(app)) return AmazonFilters.buildUrl(baseUrl, raw);
        return baseUrl;
    }

    private static boolean isHex(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!ok) return false;
        }
        return !s.isEmpty();
    }

    static synchronized void forTest() {
        sTestMode = true;
        sCache.clear();
        sMeeshoLabelNames.clear();
        sMeeshoValueNames.clear();
        sMeeshoLabelsLoaded = true;
        sAmazonLabels.clear();
        sAmazonLabelsLoaded = true;
        clearActive();
    }

    private static String key(String app, String searchKey) {
        return app + ":" + searchKey;
    }

    private static SharedPreferences prefs() {
        Application app = SortOverlay.app();
        if (app == null) return null;
        try {
            return app.getSharedPreferences(PREFS, Application.MODE_PRIVATE);
        } catch (Throwable t) {
            return null;
        }
    }
}
