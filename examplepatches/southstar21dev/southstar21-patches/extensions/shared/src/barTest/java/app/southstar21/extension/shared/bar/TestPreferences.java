package app.southstar21.extension.shared.bar;

import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * In-memory preferences put in place of the app's, so settings can be read and written off the
 * phone. {@link #install()} before a test, {@link #uninstall()} after it.
 */
public final class TestPreferences implements SharedPreferences {
    private final Map<String, Object> values = new HashMap<>();
    private final Set<OnSharedPreferenceChangeListener> listeners = new HashSet<>();

    private TestPreferences() {
    }

    /** Reddit's code letter, and nothing else of any app's. */
    static class TestApp extends BarApp {
        final char letter;
        final String name;
        boolean yields;

        TestApp(char letter, String name) {
            this.letter = letter;
            this.name = name;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public char codeLetter() {
            return letter;
        }

        @Override
        public java.util.List<BarTab> previewTabs(android.app.Activity activity) {
            return new java.util.ArrayList<>();
        }

        @Override
        public boolean glassYields() {
            return yields;
        }
    }

    /** Fresh, empty preferences for the kit, in a Reddit of its own. */
    public static TestPreferences install() {
        return install(new TestApp('R', "Reddit"));
    }

    static TestPreferences install(BarApp app) {
        TestPreferences prefs = new TestPreferences();
        BarKit.use(app, prefs, new TestPreferences());
        BarStyle.stale();
        return prefs;
    }

    /** Back to no preferences: every setting reads its default. */
    public static void uninstall() {
        BarKit.use(new TestApp('R', "Reddit"), null, null);
        BarStyle.stale();
    }

    /** Stores a raw value, as an older or broken version might have left it. */
    public void putRaw(String key, Object value) {
        values.put(key, value);
    }

    @Override
    public Map<String, ?> getAll() {
        return new HashMap<>(values);
    }

    @SuppressWarnings("unchecked")
    private <T> T get(String key, T defValue) {
        return values.containsKey(key) ? (T) values.get(key) : defValue;
    }

    @Override
    public String getString(String key, String defValue) {
        return get(key, defValue);
    }

    @Override
    public Set<String> getStringSet(String key, Set<String> defValues) {
        return get(key, defValues);
    }

    @Override
    public int getInt(String key, int defValue) {
        return get(key, defValue);
    }

    @Override
    public long getLong(String key, long defValue) {
        return get(key, defValue);
    }

    @Override
    public float getFloat(String key, float defValue) {
        return get(key, defValue);
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        return get(key, defValue);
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
                Set<String> all = new HashSet<>(removed);
                all.addAll(changes.keySet());
                for (OnSharedPreferenceChangeListener l : new HashSet<>(listeners)) {
                    for (String key : all) l.onSharedPreferenceChanged(TestPreferences.this, key);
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
