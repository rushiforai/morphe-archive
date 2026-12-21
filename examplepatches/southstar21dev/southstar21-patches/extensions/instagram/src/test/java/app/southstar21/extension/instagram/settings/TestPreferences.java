package app.southstar21.extension.instagram.settings;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Field;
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

    private TestPreferences() {
    }

    /** Whether {@link Editor#commit()} fails, as if the phone were out of space or the app died. */
    public boolean failCommits;

    /** Fresh, empty preferences on their own, e.g. for one of the files a migration moves between. */
    public static TestPreferences create() {
        return new TestPreferences();
    }

    /**
     * Fresh, empty preferences for {@link Settings}, with no app context (24-hour times). The
     * bookkeeping and account files are fresh too: {@link #state()} and {@link #account()}.
     */
    public static TestPreferences install() {
        TestPreferences prefs = new TestPreferences();
        setStatic("state", new TestPreferences());
        setStatic("account", new TestPreferences());
        setStatic("preferences", prefs);
        setStatic("appContext", null);
        return prefs;
    }

    /** The bookkeeping file {@link #install()} put in place. */
    public static TestPreferences state() {
        return (TestPreferences) getStatic("state");
    }

    /** The account file {@link #install()} put in place. */
    public static TestPreferences account() {
        return (TestPreferences) getStatic("account");
    }

    /** Back to no preferences: every setting reads its default. */
    public static void uninstall() {
        setStatic("preferences", null);
        setStatic("state", null);
        setStatic("account", null);
        setStatic("appContext", null);
    }

    private static Object getStatic(String name) {
        try {
            Field field = Settings.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Settings." + name + " is gone", e);
        }
    }

    /** The context {@link Settings} formats with; null for none. */
    public static void setContext(Context context) {
        setStatic("appContext", context);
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
                if (failCommits) return false;
                if (clear) values.clear();
                for (String key : removed) values.remove(key);
                values.putAll(changes);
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
    }

    @Override
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
    }
}
