package app.southstar21.extension.youtubemusic.settings;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * In-memory preferences that note every read with its key and default, so the keys and defaults
 * {@link Settings} loads can be checked off the phone. {@link #load()} runs a fresh init on them.
 */
public final class TestPreferences implements SharedPreferences {
    final Map<String, Object> values = new HashMap<>();
    /** Every read, as "type key default", in order. */
    final List<String> reads = new ArrayList<>();
    private final List<OnSharedPreferenceChangeListener> listeners = new ArrayList<>();

    /** Fresh preferences holding {@code stored}, loaded by {@link Settings#init} from scratch. */
    public static TestPreferences load(Map<String, Object> stored) {
        TestPreferences prefs = new TestPreferences();
        prefs.values.putAll(stored);
        setStatic("preferences", null);
        Settings.init(new ContextWrapper(null) {
            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public SharedPreferences getSharedPreferences(String name, int mode) {
                return prefs;
            }
        });
        return prefs;
    }

    /** Back to no preferences. */
    public static void unload() {
        setStatic("preferences", null);
        setStatic("appContext", null);
    }

    private static void setStatic(String name, Object value) {
        try {
            Field field = Settings.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Settings." + name + " is gone", e);
        }
    }

    @Override
    public Map<String, ?> getAll() {
        return new HashMap<>(values);
    }

    @SuppressWarnings("unchecked")
    private <T> T get(String type, String key, T defValue) {
        reads.add(type + " " + key + " " + defValue);
        return values.containsKey(key) ? (T) values.get(key) : defValue;
    }

    @Override
    public String getString(String key, String defValue) {
        return get("string", key, defValue);
    }

    @Override
    public Set<String> getStringSet(String key, Set<String> defValues) {
        return get("set", key, defValues);
    }

    @Override
    public int getInt(String key, int defValue) {
        return get("int", key, defValue);
    }

    @Override
    public long getLong(String key, long defValue) {
        return get("long", key, defValue);
    }

    @Override
    public float getFloat(String key, float defValue) {
        return get("float", key, defValue);
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        return get("boolean", key, defValue);
    }

    @Override
    public boolean contains(String key) {
        return values.containsKey(key);
    }

    @Override
    public Editor edit() {
        return new Editor() {
            private final Map<String, Object> changes = new HashMap<>();
            private final Set<String> removed = new HashSet<>();
            private boolean clear;

            private Editor put(String key, Object value) {
                changes.put(key, value);
                removed.remove(key);
                return this;
            }

            @Override
            public Editor putString(String key, String value) {
                return put(key, value);
            }

            @Override
            public Editor putStringSet(String key, Set<String> values) {
                return put(key, values == null ? null : new HashSet<>(values));
            }

            @Override
            public Editor putInt(String key, int value) {
                return put(key, value);
            }

            @Override
            public Editor putLong(String key, long value) {
                return put(key, value);
            }

            @Override
            public Editor putFloat(String key, float value) {
                return put(key, value);
            }

            @Override
            public Editor putBoolean(String key, boolean value) {
                return put(key, value);
            }

            @Override
            public Editor remove(String key) {
                changes.remove(key);
                removed.add(key);
                return this;
            }

            @Override
            public Editor clear() {
                clear = true;
                return this;
            }

            @Override
            public boolean commit() {
                if (clear) values.clear();
                for (String key : removed) values.remove(key);
                values.putAll(changes);
                Set<String> changed = new HashSet<>(removed);
                changed.addAll(changes.keySet());
                for (String key : changed) {
                    for (OnSharedPreferenceChangeListener listener : new ArrayList<>(listeners)) {
                        listener.onSharedPreferenceChanged(TestPreferences.this, key);
                    }
                }
                return true;
            }

            @Override
            public void apply() {
                commit();
            }
        };
    }

    @Override
    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        listeners.add(listener);
    }

    @Override
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        listeners.remove(listener);
    }
}
