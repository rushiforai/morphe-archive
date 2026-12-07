package app.saurabh.extension.flipkart;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.saurabh.extension.flipkart.AdSettings.Page;

/**
 * Removes ads from Flipkart's {@code /4/page/fetch} JSON before the app parses it.
 * <p>
 * Called from the hook injected by {@code FilterHookPatch.kt}:
 * <pre>
 *   Reader filter(Reader)   // takes the response reader, returns a (possibly cleaned) reader
 * </pre>
 * Page type (home / product / search) is read from {@code tracking.pageType} ("hp", "pp", "sp"),
 * each page type has its own on/off switch ({@link AdSettings}).
 * <p>
 * What counts as an ad (all found by analysing real responses):
 * <ul>
 *   <li>items whose {@code trackerData_*.tracking.findingMethod} is {@code neo/ads} or
 *       {@code pca/ads} (home carousels, brand banners);</li>
 *   <li>items containing a text label exactly "AD" / "Sponsored" (sponsored product cards on all
 *       pages);</li>
 *   <li>items with a {@code tagData_*} pill themed "Ad" (product page "similar products");</li>
 *   <li>whole widgets tracked as {@code pca/ads} (search carousels), or {@code neo/ads} widgets
 *       that have no item list at all (single ad banners);</li>
 *   <li>any widget whose items were <em>all</em> ads (so no empty headings are left behind).</li>
 * </ul>
 */
public final class AdFilter {

    /** Decides whether blocking is on for a page type. Replaceable so the filter can be unit tested. */
    public interface Gate {
        boolean isEnabled(Page page);
    }

    private static final Gate SETTINGS_GATE = AdSettings::isBlockingEnabled;

    private static final Set<String> AD_SOURCES = new HashSet<>(Arrays.asList("neo/ads", "pca/ads"));
    private static final Set<String> HARD_AD_SOURCES = new HashSet<>(Arrays.asList("pca/ads"));
    /** Widgets that are ads as a whole (e.g. the "Top rated products" PLA carousel in search). */
    private static final Set<String> HARD_WIDGET_TYPES = new HashSet<>(Arrays.asList("plaCarousel"));
    private static final Set<String> AD_LABELS =
            new HashSet<>(Arrays.asList("ad", "ads", "sponsored", "advertisement"));

    private static final Pattern PAGE_TYPE = Pattern.compile("\"pageType\"\\s*:\\s*\"([a-z]+)\"");
    private static final int MAX_DEPTH = 12;

    /** widget.tracking.widgetKey of the "Account Settings" list on the Account tab. */
    private static final String ACCOUNT_WIDGET_KEY = "accountSettingsDLS";

    // ------------------------------------------------------------------ hook entry point

    /**
     * Entry point called by the injected bytecode. Never throws; on any problem the original
     * response text is handed back untouched.
     */
    public static Reader filter(Reader reader) {
        String text;
        try {
            text = readAll(reader);
        } catch (IOException e) {
            // Nothing sensible we can return; let the app's own parser deal with the failure.
            return new StringReader("");
        }
        try {
            return new StringReader(filterJson(text, SETTINGS_GATE));
        } catch (Throwable t) {
            return new StringReader(text);
        }
    }

    // ------------------------------------------------------------------ core

    /** Visible for testing. Returns the input unchanged unless something was removed. */
    public static String filterJson(String text, Gate gate) {
        // Cheap checks first: most API responses are not page payloads.
        if (text == null || text.length() < 100 || !text.contains("\"slots\"")) return text;

        // The Account tab ("/my-account") gets our settings row instead of being ad-filtered.
        if (text.contains(ACCOUNT_WIDGET_KEY)) {
            return AdSettings.isAnyPatchedIn() ? injectSettingsEntry(text) : text;
        }

        Page page = detectPage(text);
        if (page == null || !gate.isEnabled(page)) return text;

        try {
            JSONObject root = new JSONObject(text);
            JSONObject response = root.optJSONObject("RESPONSE");
            JSONArray slots = response == null ? null : response.optJSONArray("slots");
            if (slots == null) return text;

            JSONArray out = new JSONArray();
            boolean changed = false;
            for (int i = 0; i < slots.length(); i++) {
                JSONObject slot = slots.optJSONObject(i);
                if (slot == null) {
                    out.put(slots.get(i));
                    continue;
                }
                JSONObject widget = slot.optJSONObject("widget");
                boolean drop;
                if (isAdWidget(widget, HARD_AD_SOURCES)) {
                    drop = true;                       // whole widget is an ad
                } else {
                    State st = new State();
                    if (filterLists(widget, st, 0)) changed = true;
                    drop = st.emptied
                            || (!st.hasLists && isAdWidget(widget, AD_SOURCES))
                            // ad items are already gone, so an "AD" label that is still here
                            // sits in the widget's own header -> the whole widget is an ad
                            || containsAdText(widget, 0);
                }
                if (drop) changed = true;
                else out.put(slot);
            }
            if (!changed) return text;
            response.put("slots", out);
            return root.toString();
        } catch (JSONException e) {
            return text;
        }
    }


    // ------------------------------------------------------------------ settings entry

    /**
     * Adds a new section "Ad Blocker" with one row "Ad Blocker Settings" right above the
     * "Account Settings" section. The row is a copy of the existing "Notification Settings" row
     * (so it looks and behaves like its neighbours) with a different label and action. The action
     * is of type CUSTOM_BROWSER_NAVIGATION with our marker URL, which the hook installed by
     * SettingsEntryHookPatch.kt turns into "open AdSettingsActivity".
     */
    static String injectSettingsEntry(String text) {
        try {
            if (text.contains(AdSettingsLauncher.SETTINGS_URL)) return text; // already there
            JSONObject root = new JSONObject(text);
            JSONObject response = root.optJSONObject("RESPONSE");
            JSONArray slots = response == null ? null : response.optJSONArray("slots");
            if (slots == null) return text;

            int at = -1;
            int maxId = 0;
            for (int i = 0; i < slots.length(); i++) {
                JSONObject slot = slots.optJSONObject(i);
                if (slot == null) continue;
                maxId = Math.max(maxId, slot.optInt("id"));
                JSONObject widget = slot.optJSONObject("widget");
                JSONObject t = widget == null ? null : widget.optJSONObject("tracking");
                if (at < 0 && t != null && ACCOUNT_WIDGET_KEY.equals(t.optString("widgetKey"))) at = i;
            }
            if (at < 0) return text;

            JSONObject clone = new JSONObject(slots.getJSONObject(at).toString());
            int newId = maxId + 1000;
            clone.put("id", newId);
            clone.put("elementId", newId + "-DLS_WIDGET");
            clone.put("dataId", "saurabh-" + newId);

            JSONObject dls = clone.getJSONObject("widget").getJSONObject("data").getJSONObject("dlsData");
            dls.getJSONObject("label1").getJSONObject("value").put("text", "Ad Blocker");

            JSONObject list1 = dls.getJSONObject("list1");
            JSONArray rows = list1.getJSONArray("value");
            JSONObject row = new JSONObject(rows.getJSONObject(Math.min(1, rows.length() - 1)).toString());
            JSONObject value = row.getJSONObject("value");
            value.getJSONObject("label1").getJSONObject("value").put("text", "Ad Blocker Settings");

            JSONObject box = value.getJSONObject("tappableBox1");
            JSONObject action = box.getJSONObject("action");
            action.put("type", "CUSTOM_BROWSER_NAVIGATION");
            action.put("url", AdSettingsLauncher.SETTINGS_URL);
            action.put("originalUrl", AdSettingsLauncher.SETTINGS_URL);
            action.put("screenType", "openUrlExternal");
            action.put("params", new JSONObject()
                    .put("valid", true)
                    .put("url", AdSettingsLauncher.SETTINGS_URL));
            for (JSONObject t : new JSONObject[]{action.optJSONObject("tracking"), box.optJSONObject("tracking")}) {
                if (t != null) t.put("contentType", "MyAccnt:Ad Blocker Settings");
            }
            list1.put("value", new JSONArray().put(row));

            JSONArray out = new JSONArray();
            for (int i = 0; i < slots.length(); i++) {
                if (i == at) out.put(clone);
                out.put(slots.get(i));
            }
            response.put("slots", out);
            return root.toString();
        } catch (Throwable t) {
            return text;
        }
    }

    private static final class State {
        boolean hasLists;
        boolean emptied;
    }

    /** Page type = majority of the first few tracking.pageType values. */
    static Page detectPage(String text) {
        int hp = 0, pp = 0, sp = 0, seen = 0;
        Matcher m = PAGE_TYPE.matcher(text);
        while (m.find() && seen < 20) {
            seen++;
            switch (m.group(1)) {
                case "hp": hp++; break;
                case "pp": pp++; break;
                case "sp": sp++; break;
                default: break;
            }
        }
        if (hp == 0 && pp == 0 && sp == 0) return null;
        if (hp >= pp && hp >= sp) return Page.HOME;
        return pp >= sp ? Page.PRODUCT : Page.SEARCH;
    }

    private static boolean isAdWidget(JSONObject widget, Set<String> sources) {
        if (widget == null) return false;
        JSONObject t = widget.optJSONObject("tracking");
        if (t == null) return false;
        if (sources.contains(t.optString("findingMethod")) || sources.contains(t.optString("moduleId"))) {
            return true;
        }
        if (sources == HARD_AD_SOURCES) {
            if (HARD_WIDGET_TYPES.contains(t.optString("widgetType"))) return true;
            String key = t.optString("dataKey", t.optString("widgetKey", ""));
            for (String type : HARD_WIDGET_TYPES) if (key.contains("." + type + ".")) return true;
        }
        return false;
    }

    /** Removes ad items from every item list below node. */
    private static boolean filterLists(Object node, State st, int depth) throws JSONException {
        if (depth > 40) return false;
        boolean removed = false;
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            List<String> keys = new ArrayList<>();
            Iterator<String> it = o.keys();
            while (it.hasNext()) keys.add(it.next());
            for (String k : keys) removed |= filterLists(o.opt(k), st, depth + 1);
        } else if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            if (isItemList(a)) {
                st.hasLists = true;
                int before = a.length();
                for (int i = a.length() - 1; i >= 0; i--) {
                    if (isAdItem(a.getJSONObject(i))) a.remove(i);
                }
                if (a.length() != before) {
                    removed = true;
                    if (a.length() == 0) st.emptied = true;
                }
            }
            for (int i = 0; i < a.length(); i++) removed |= filterLists(a.opt(i), st, depth + 1);
        }
        return removed;
    }

    /** Carousel / grid content lists look like [{"value": {...}}, ...]. */
    private static boolean isItemList(JSONArray a) {
        if (a.length() == 0) return false;
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null || !o.has("value")) return false;
        }
        return true;
    }

    private static boolean isAdItem(JSONObject item) {
        JSONObject val = item.optJSONObject("value");
        if (val == null) return false;
        Iterator<String> it = val.keys();
        while (it.hasNext()) {
            String k = it.next();
            if (k.startsWith("trackerData")) {
                JSONObject t = val.optJSONObject(k);
                JSONObject tr = t == null ? null : t.optJSONObject("tracking");
                if (tr != null && AD_SOURCES.contains(tr.optString("findingMethod"))) return true;
            }
        }
        return containsAdText(val, 0) || hasAdTag(val, 0);
    }

    /** Any {"text": "AD"} / {"text": "Sponsored"} below node. */
    private static boolean containsAdText(Object n, int d) {
        if (d > MAX_DEPTH) return false;
        if (n instanceof JSONObject) {
            JSONObject o = (JSONObject) n;
            Object t = o.opt("text");
            if (t instanceof String && AD_LABELS.contains(((String) t).trim().toLowerCase(Locale.ROOT))) {
                return true;
            }
            Iterator<String> it = o.keys();
            while (it.hasNext()) if (containsAdText(o.opt(it.next()), d + 1)) return true;
        } else if (n instanceof JSONArray) {
            JSONArray a = (JSONArray) n;
            for (int i = 0; i < a.length(); i++) if (containsAdText(a.opt(i), d + 1)) return true;
        }
        return false;
    }

    /** tagData_*.properties.overrideTokens.theme == "Ad" (product page pills). */
    private static boolean hasAdTag(Object n, int d) {
        if (d > MAX_DEPTH) return false;
        if (n instanceof JSONObject) {
            JSONObject o = (JSONObject) n;
            Iterator<String> it = o.keys();
            while (it.hasNext()) {
                String k = it.next();
                Object v = o.opt(k);
                if (k.toLowerCase(Locale.ROOT).startsWith("tagdata") && v instanceof JSONObject) {
                    JSONObject p = ((JSONObject) v).optJSONObject("properties");
                    JSONObject tk = p == null ? null : p.optJSONObject("overrideTokens");
                    if (tk != null && "ad".equalsIgnoreCase(tk.optString("theme"))) return true;
                }
                if (hasAdTag(v, d + 1)) return true;
            }
        } else if (n instanceof JSONArray) {
            JSONArray a = (JSONArray) n;
            for (int i = 0; i < a.length(); i++) if (hasAdTag(a.opt(i), d + 1)) return true;
        }
        return false;
    }

    private static String readAll(Reader reader) throws IOException {
        StringBuilder sb = new StringBuilder(64 * 1024);
        char[] buf = new char[8192];
        int n;
        try {
            while ((n = reader.read(buf)) != -1) sb.append(buf, 0, n);
        } finally {
            try {
                reader.close();
            } catch (IOException ignored) {
            }
        }
        return sb.toString();
    }

    private AdFilter() {
    }
}
