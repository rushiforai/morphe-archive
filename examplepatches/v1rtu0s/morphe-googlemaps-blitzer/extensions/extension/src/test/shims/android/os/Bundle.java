package android.os;

import java.util.HashMap;
import java.util.Map;

/**
 * Minimal Bundle shim for TextToSpeech/Chime/navigation metadata tests.
 */
public final class Bundle {
    private final Map<String, Object> map = new HashMap<>();

    public Bundle() {}

    public void putFloat(String key, float value) {
        map.put(key, Float.valueOf(value));
    }

    public float getFloat(String key, float defaultValue) {
        Object v = map.get(key);
        return v instanceof Number ? ((Number) v).floatValue() : defaultValue;
    }

    public void putInt(String key, int value) {
        map.put(key, Integer.valueOf(value));
    }

    public int getInt(String key, int defaultValue) {
        Object v = map.get(key);
        return v instanceof Number ? ((Number) v).intValue() : defaultValue;
    }

    public void putString(String key, String value) {
        map.put(key, value);
    }

    public String getString(String key) {
        Object v = map.get(key);
        return v != null ? String.valueOf(v) : null;
    }

    public void putBoolean(String key, boolean value) {
        map.put(key, Boolean.valueOf(value));
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        Object v = map.get(key);
        return v instanceof Boolean ? ((Boolean) v).booleanValue() : defaultValue;
    }

    public boolean containsKey(String key) {
        return map.containsKey(key);
    }

    public void clear() {
        map.clear();
    }
}
