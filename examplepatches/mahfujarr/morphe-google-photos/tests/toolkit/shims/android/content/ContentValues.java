package android.content;

import java.util.LinkedHashMap;
import java.util.Map;

public class ContentValues {
    private final Map<String, Object> map = new LinkedHashMap<>();

    public void put(String key, String value) { map.put(key, value); }
    public void put(String key, Integer value) { map.put(key, value); }
    public void put(String key, Long value) { map.put(key, value); }
    public void clear() { map.clear(); }

    public String getAsString(String key) {
        Object v = map.get(key);
        return v != null ? v.toString() : null;
    }

    public Integer getAsInteger(String key) {
        Object v = map.get(key);
        return v instanceof Integer ? (Integer) v : null;
    }

    public Long getAsLong(String key) {
        Object v = map.get(key);
        return v instanceof Long ? (Long) v : null;
    }
}
