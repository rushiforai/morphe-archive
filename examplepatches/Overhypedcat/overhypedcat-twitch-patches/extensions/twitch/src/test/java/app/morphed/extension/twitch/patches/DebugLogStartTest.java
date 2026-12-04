package app.morphed.extension.twitch.patches;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Debug mode ends with the app: a switch left on by the last run is off at the next start. */
public class DebugLogStartTest {
    @Test
    public void aSwitchLeftOnIsTurnedOffAtTheStart() {
        MemoryPreferences preferences = new MemoryPreferences();
        preferences.values.put("detailed_log", true);
        assertTrue(DebugLog.endLeftOver(preferences));
        assertFalse(preferences.getBoolean("detailed_log", true));
    }

    @Test
    public void aSwitchLeftOffStaysOff() {
        MemoryPreferences preferences = new MemoryPreferences();
        assertFalse(DebugLog.endLeftOver(preferences));
        assertFalse(preferences.getBoolean("detailed_log", false));
        assertFalse("nothing written", preferences.values.containsKey("detailed_log"));
    }

    /** SharedPreferences in memory (only what the start reads and writes). */
    private static final class MemoryPreferences implements SharedPreferences {
        final Map<String, Object> values = new HashMap<>();

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object value = values.get(key);
            return value instanceof Boolean ? (Boolean) value : defValue;
        }

        @Override
        public Editor edit() {
            Map<String, Object> pending = new HashMap<>();
            return new Editor() {
                @Override
                public Editor putBoolean(String key, boolean value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public void apply() {
                    values.putAll(pending);
                }

                @Override
                public boolean commit() {
                    apply();
                    return true;
                }

                @Override
                public Editor putString(String key, String value) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public Editor putStringSet(String key, Set<String> value) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public Editor putInt(String key, int value) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public Editor putLong(String key, long value) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public Editor putFloat(String key, float value) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public Editor remove(String key) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public Editor clear() {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        public Map<String, ?> getAll() {
            return values;
        }

        @Override
        public String getString(String key, String defValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<String> getStringSet(String key, Set<String> defValues) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int getInt(String key, int defValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long getLong(String key, long defValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public float getFloat(String key, float defValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
            throw new UnsupportedOperationException();
        }
    }
}
