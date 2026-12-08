package e.e.a;

import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class PlaybackPreferences {
    private static final String COMMENT_HIDE = "comment_hide";

    private PlaybackPreferences() {}

    public static boolean commentsHidden(SharedPreferences preferences, boolean fallback) {
        return booleanValue(preferences, COMMENT_HIDE, fallback);
    }

    static boolean booleanValue(SharedPreferences preferences, String key, boolean fallback) {
        try {
            return preferences.getBoolean(key, fallback);
        } catch (ClassCastException invalid) {
            Boolean parsed = booleanValue(preferences.getAll().get(key));
            return parsed != null ? parsed : fallback;
        }
    }

    public static String selectedQuality(SharedPreferences preferences, String key, String fallback) {
        try {
            return preferences.getString(key, fallback);
        } catch (ClassCastException invalid) {
            Object stored = preferences.getAll().get(key);
            return stored instanceof Integer ? stored.toString() : fallback;
        }
    }

    static Boolean booleanValue(Object value) {
        if (value instanceof Boolean) return (Boolean) value;
        if ("true".equals(value)) return Boolean.TRUE;
        if ("false".equals(value)) return Boolean.FALSE;
        return null;
    }

    private static boolean qualityKey(String key) {
        return "quality_mode".equals(key) || "mobile_quality_mode".equals(key) || "cast_fixed_quality".equals(key);
    }

    static Map<String, Object> normalizeExport(Map<String, ?> entries, Map<String, String> types) {
        Map<String, Object> normalized = new HashMap<>();
        for (Map.Entry<String, ?> entry : entries.entrySet()) {
            String key = entry.getKey();
            String expected = types.get(key);
            Object value = entry.getValue();
            if ("boolean".equals(expected)) value = booleanValue(value);
            if ("string".equals(expected) && qualityKey(key) && value instanceof Integer) value = value.toString();
            if (value != null) normalized.put(key, value);
        }
        return normalized;
    }

    static void normalizeLegacyValues(JSONObject backup, Map<String, String> types) throws JSONException {
        JSONObject entries = backup.optJSONObject("settings");
        if (entries == null) return;
        Iterator<String> keys = entries.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            String expected = types.get(key);
            JSONObject entry = entries.optJSONObject(key);
            if (entry == null) continue;
            String declared = entry.optString("type");
            Object stored = entry.opt("value");
            if ("boolean".equals(expected) && "string".equals(declared) && stored instanceof String) {
                Boolean value = booleanValue(stored);
                if (value != null) entry.put("type", "boolean").put("value", value);
            } else if ("string".equals(expected) && qualityKey(key) && "int".equals(declared)
                    && stored instanceof Integer) {
                entry.put("type", "string").put("value", stored.toString());
            }
        }
    }
}
