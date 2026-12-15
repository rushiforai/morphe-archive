package android.content;

public class SharedPreferences {
    public final java.util.Map<String, Object> values = new java.util.concurrent.ConcurrentHashMap<>();

    public boolean getBoolean(String key, boolean missing) {
        return (Boolean) values.getOrDefault(key, missing);
    }

    public long getLong(String key, long missing) {
        return (Long) values.getOrDefault(key, missing);
    }

    public Editor edit() {
        return new Editor();
    }

    public class Editor {
        public Editor putLong(String key, long value) {
            values.put(key, value);
            return this;
        }

        public Editor remove(String key) {
            values.remove(key);
            return this;
        }

        public void apply() {
        }
    }
}
