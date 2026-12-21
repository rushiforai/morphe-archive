package android.content;

import java.util.HashMap;
import java.util.Map;

/** In-memory subset used by the host preference tests. */
public class SharedPreferences {
    private final Map<String, Object> data = new HashMap<>();

    public boolean contains(String key) { return data.containsKey(key); }
    public String getString(String key, String fallback) { return (String) data.getOrDefault(key, fallback); }
    public int getInt(String key, int fallback) { return (int) data.getOrDefault(key, fallback); }
    public float getFloat(String key, float fallback) { return (float) data.getOrDefault(key, fallback); }
    public boolean getBoolean(String key, boolean fallback) { return (boolean) data.getOrDefault(key, fallback); }
    public Editor edit() { return new Editor(); }

    public class Editor {
        private final Map<String, Object> changes = new HashMap<>();

        private Editor put(String key, Object value) {
            changes.put(key, value);
            return this;
        }

        public Editor remove(String key) { return put(key, null); }
        public Editor putString(String key, String value) { return put(key, value); }
        public Editor putInt(String key, int value) { return put(key, value); }
        public Editor putFloat(String key, float value) { return put(key, value); }
        public Editor putBoolean(String key, boolean value) { return put(key, value); }

        public void apply() {
            changes.forEach((key, value) -> {
                if (value == null) data.remove(key);
                else data.put(key, value);
            });
            changes.clear();
        }
    }
}
