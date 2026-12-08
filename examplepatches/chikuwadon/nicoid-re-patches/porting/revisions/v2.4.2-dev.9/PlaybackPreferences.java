package e.e.a;

import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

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
        Object value;
        try {
            value = preferences.getString(key, fallback);
        } catch (ClassCastException invalid) {
            value = preferences.getAll().get(key);
        }
        Object canonical = canonicalValue(key, "string", value);
        return canonical == null ? fallback : (String) canonical;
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

    static Object canonicalValue(String key, String type, Object value) {
        if (type == null || value == null) return null;
        switch (type) {
            case "boolean": return booleanValue(value);
            case "int": return value instanceof Integer ? value : null;
            case "long": return value instanceof Long ? value : null;
            case "float": return value instanceof Float && Float.isFinite((Float) value) ? value : null;
            case "set":
                if (!(value instanceof Set<?>)) return null;
                for (Object item : (Set<?>) value) if (!(item instanceof String)) return null;
                return value;
            case "string":
                if (qualityKey(key) && value instanceof Integer) value = value.toString();
                if (!(value instanceof String)) return null;
                String text = (String) value;
                if ("quality_mode".equals(key)) return text.matches("[0-6]") ? text : null;
                if ("mobile_quality_mode".equals(key)) return text.matches("-1|[0-4]") ? text : null;
                if ("cast_fixed_quality".equals(key))
                    return text.matches("|highest|720|480|360") ? text : null;
                return text;
            default: return null;
        }
    }

    static Map<String, Object> normalizeExport(Map<String, ?> entries, Map<String, String> types) {
        Map<String, Object> normalized = new HashMap<>();
        for (Map.Entry<String, ?> entry : entries.entrySet()) {
            String key = entry.getKey();
            Object value = canonicalValue(key, types.get(key), entry.getValue());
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
                Object value = canonicalValue(key, expected, stored);
                if (value != null) entry.put("type", "boolean").put("value", value);
            } else if ("string".equals(expected) && qualityKey(key) && "int".equals(declared)
                    && stored instanceof Integer) {
                Object value = canonicalValue(key, expected, stored);
                if (value != null) entry.put("type", "string").put("value", value);
            }
        }
    }
}
