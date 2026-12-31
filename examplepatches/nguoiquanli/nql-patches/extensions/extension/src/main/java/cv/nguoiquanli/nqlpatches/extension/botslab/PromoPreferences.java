// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.extension.botslab;

import java.util.HashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class PromoPreferences {
    private PromoPreferences() {}

    private static String bare(String key) {
        if (key == null) return "";
        return key.startsWith("flutter.") ? key.substring(8) : key;
    }

    public static boolean suppressMembership(String key) {
        key = bare(key);
        return key.equals("should_show_member_purchase_tips")
            || key.equals("should_show_member_renewal_in_1_days")
            || key.equals("should_show_member_renewal_in_3_days")
            || key.equals("should_show_member_renewal_in_7_days");
    }

    public static boolean suppressMall(String key) {
        return bare(key).equals("oversea_mall_show");
    }

    public static boolean suppressSupport(String key) {
        return bare(key).equals("consumer_tab");
    }

    public static boolean suppressSecure(String key) {
        return bare(key).equals("vip_isShowBadge") || bare(key).equals("secure_tab");
    }

    private enum Group { Membership, Mall, Support, Secure }

    private static boolean hide(String id, Group group) {
        switch (group) {
            case Mall: return id.equals("oversea_mall_tab") || id.equals("device_mall_tab")
                    || id.equals("cloud_mall_tab") || suppressMall(id);
            case Support: return suppressSupport(id);
            case Secure: return suppressSecure(id);
            default: return suppressMembership(id);
        }
    }

    // Only edit copies of tab lists containing a Home anchor. Leave other JSON,
    // plugin-specific encodings, unexpected schemas and account state untouched.
    private static String tabs(String source, Group group) {
        if (group == Group.Membership || !source.contains("\"home_tab\"")
                || source.length() > 262144) return source;
        try {
            JSONObject config = source.startsWith("{") ? new JSONObject(source) : null;
            JSONArray list = config == null ? new JSONArray(source) : config.optJSONArray("tabPageConfigs");
            if (list == null) return source;
            boolean home = false;
            JSONArray kept = new JSONArray();
            for (int i = 0; i < list.length(); i++) {
                Object item = list.get(i);
                String id = item instanceof String ? (String) item :
                        item instanceof JSONObject ? ((JSONObject) item).optString("key", "") : "";
                if (id.isEmpty()) return source;
                home |= id.equals("home_tab");
                if (!hide(id, group)) kept.put(item);
            }
            if (!home || kept.length() == list.length()) return source;
            return config == null ? kept.toString() : config.put("tabPageConfigs", kept).toString();
        } catch (JSONException ignored) {
            return source;
        }
    }

    private static Map<String, Object> filter(Map<String, Object> values, Group group) {
        if (values == null) return null;
        Map<String, Object> result = values;
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            Object value = entry.getValue();
            Object next = value;
            if (Boolean.TRUE.equals(value) && hide(bare(entry.getKey()), group)) next = false;
            if (value instanceof String) next = tabs((String) value, group);
            if (next != value) {
                if (result == values) result = new HashMap<>(values);
                result.put(entry.getKey(), next);
            }
        }
        return result;
    }
    public static Map<String, Object> filterMembership(Map<String, Object> values) { return filter(values, Group.Membership); }
    public static Map<String, Object> filterMall(Map<String, Object> values) { return filter(values, Group.Mall); }
    public static Map<String, Object> filterSupport(Map<String, Object> values) { return filter(values, Group.Support); }
    public static Map<String, Object> filterSecure(Map<String, Object> values) { return filter(values, Group.Secure); }
}
