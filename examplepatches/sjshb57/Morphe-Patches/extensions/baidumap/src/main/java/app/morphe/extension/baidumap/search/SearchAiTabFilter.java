package app.morphe.extension.baidumap.search;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class SearchAiTabFilter {
    private static final String TAG = "MorpheSearchAiTab";

    private SearchAiTabFilter() {}

    public static String filter(String json) {
        if (json == null || !json.contains("tabList")) return json;
        try {
            JSONObject root = new JSONObject(json);
            return filterSearchData(root, 0) ? root.toString() : json;
        } catch (JSONException e) {
            Log.w(TAG, "Failed to filter search display data", e);
            return json;
        }
    }

    public static JSONObject filter(JSONObject params) {
        if (params == null) return null;
        String json = params.toString();
        if (!json.contains("tabList")) return params;
        try {
            JSONObject copy = new JSONObject(json);
            return filterSearchData(copy, 0) ? copy : params;
        } catch (JSONException e) {
            Log.w(TAG, "Failed to filter search event data", e);
            return params;
        }
    }

    private static boolean filterSearchData(JSONObject obj, int depth) throws JSONException {
        boolean changed = filterTabs(obj);
        if (depth >= 2) {
            return changed;
        }
        Object data = obj.opt("data");
        if (data instanceof JSONObject) {
            return filterSearchData((JSONObject) data, depth + 1) || changed;
        }
        if (data instanceof String) {
            String original = (String) data;
            if (original.contains("tabList")) {
                JSONObject nested;
                try {
                    nested = new JSONObject(original);
                } catch (JSONException e) {
                    return changed;
                }
                if (filterSearchData(nested, depth + 1)) {
                    obj.put("data", nested.toString());
                    return true;
                }
            }
        }
        return changed;
    }

    private static boolean filterTabs(JSONObject obj) throws JSONException {
        JSONArray tabs = obj.optJSONArray("tabList");
        if (tabs == null) {
            return false;
        }
        JSONArray filtered = new JSONArray();
        String fallback = "";
        boolean changed = false;
        for (int i = 0; i < tabs.length(); i++) {
            JSONObject tab = tabs.optJSONObject(i);
            if (tab != null && ("chat".equals(tab.optString("key"))
                    || "chat".equals(tab.optString("componentType")))) {
                changed = true;
                continue;
            }
            filtered.put(tabs.opt(i));
            if (tab != null) {
                String key = tab.optString("key");
                if (!key.isEmpty() && (fallback.isEmpty() || "list".equals(key))) {
                    fallback = key;
                }
            }
        }
        if (!changed || fallback.isEmpty()) {
            return false;
        }
        obj.put("tabList", filtered);
        for (String key : new String[]{"default_tab", "defaultTab", "ext_select_tab"}) {
            if ("chat".equals(obj.optString(key))) {
                obj.put(key, fallback);
            }
        }
        return true;
    }
}
