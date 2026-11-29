package io.github.sabopura.violatv.core;

import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** For tests: SharedPreferences kept in a map (android.jar's stubs keep nothing). */
public class MemoryPreferences implements SharedPreferences {
    final Map<String, Object> values = new HashMap<>();

    @Override
    public Map<String, ?> getAll() {
        return new HashMap<>(values);
    }

    @Override
    public String getString(String key, String fallback) {
        Object value = values.get(key);
        return value instanceof String ? (String) value : fallback;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Set<String> getStringSet(String key, Set<String> fallback) {
        Object value = values.get(key);
        return value instanceof Set ? (Set<String>) value : fallback;
    }

    @Override
    public int getInt(String key, int fallback) {
        Object value = values.get(key);
        return value instanceof Integer ? (Integer) value : fallback;
    }

    @Override
    public long getLong(String key, long fallback) {
        Object value = values.get(key);
        return value instanceof Long ? (Long) value : fallback;
    }

    @Override
    public float getFloat(String key, float fallback) {
        Object value = values.get(key);
        return value instanceof Float ? (Float) value : fallback;
    }

    @Override
    public boolean getBoolean(String key, boolean fallback) {
        Object value = values.get(key);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }

    @Override
    public boolean contains(String key) {
        return values.containsKey(key);
    }

    @Override
    public Editor edit() {
        return new MemoryEditor();
    }

    @Override
    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
    }

    @Override
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
    }

    private final class MemoryEditor implements Editor {
        private final Map<String, Object> puts = new HashMap<>();
        private boolean clear;

        @Override
        public Editor putString(String key, String value) {
            puts.put(key, value);
            return this;
        }

        @Override
        public Editor putStringSet(String key, Set<String> value) {
            puts.put(key, value);
            return this;
        }

        @Override
        public Editor putInt(String key, int value) {
            puts.put(key, value);
            return this;
        }

        @Override
        public Editor putLong(String key, long value) {
            puts.put(key, value);
            return this;
        }

        @Override
        public Editor putFloat(String key, float value) {
            puts.put(key, value);
            return this;
        }

        @Override
        public Editor putBoolean(String key, boolean value) {
            puts.put(key, value);
            return this;
        }

        @Override
        public Editor remove(String key) {
            puts.put(key, null);
            return this;
        }

        @Override
        public Editor clear() {
            clear = true;
            return this;
        }

        @Override
        public boolean commit() {
            apply();
            return true;
        }

        @Override
        public void apply() {
            if (clear) values.clear();
            for (Map.Entry<String, Object> put : puts.entrySet()) {
                if (put.getValue() == null) values.remove(put.getKey());
                else values.put(put.getKey(), put.getValue());
            }
        }
    }
}
