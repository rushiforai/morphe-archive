// extensions/deezer/src/test/java/app/zaxor/extension/deezer/DeezerExtensionLogicTest.java
package app.zaxor.extension.deezer;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DeezerExtensionLogicTest {
    private InMemoryPrefs prefs;

    @Before
    public void setUp() {
        DeezerSettings.clearForTests();
        prefs = new InMemoryPrefs();
        DeezerSettings.initForTests(prefs);
        for (DeezerPatchFeature f : DeezerPatchFeature.values()) {
            DeezerSettings.markApplied(f.featureId);
        }
    }

    @After
    public void tearDown() {
        DeezerSettings.clearForTests();
    }

    @Test
    public void exportImportAndMasterPauseRoundTrip() {
        DeezerSettings.setDimmerLevel(28);
        DeezerSettings.setKeepAwakeEnabled(true);
        String json = DeezerSettings.exportJson();
        assertTrue(json.contains("zaxor-deezer-v1"));
        DeezerSettings.setDimmerLevel(0);
        DeezerSettings.setKeepAwakeEnabled(false);
        assertTrue(DeezerSettings.importJson(json));
        assertEquals(28, DeezerSettings.getDimmerLevel());
        assertTrue(DeezerSettings.isKeepAwakeEnabled());
        DeezerSettings.setMasterPaused(true);
        assertEquals(0, DeezerSettings.getActiveFeatureCount());
    }

    @Test
    public void unisonBridgeRespectsOptInDefaultOff() {
        DeezerHooks.onAuthorizationHeader("Bearer test_token_redacted");
        assertFalse(DeezerHooks.hasActiveBridgeSession());
        DeezerSettings.setFeatureEnabled(DeezerPatchFeature.UNISON_BRIDGE, true);
        DeezerHooks.onAuthorizationHeader("Bearer test_token_redacted");
        assertTrue(DeezerHooks.hasActiveBridgeSession());
        DeezerHooks.clearBridgeSession();
        assertFalse(DeezerHooks.hasActiveBridgeSession());
    }


    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();
        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String k, String d) { Object v = data.get(k); return v instanceof String ? (String) v : d; }
        @Override public Set<String> getStringSet(String k, Set<String> d) { return d; }
        @Override public int getInt(String k, int d) { Object v = data.get(k); return v instanceof Integer ? (Integer) v : d; }
        @Override public long getLong(String k, long d) { Object v = data.get(k); return v instanceof Long ? (Long) v : d; }
        @Override public float getFloat(String k, float d) { Object v = data.get(k); return v instanceof Float ? (Float) v : d; }
        @Override public boolean getBoolean(String k, boolean d) { Object v = data.get(k); return v instanceof Boolean ? (Boolean) v : d; }
        @Override public boolean contains(String k) { return data.containsKey(k); }
        @Override public Editor edit() {
            return new Editor() {
                private final Map<String, Object> staged = new HashMap<>();
                @Override public Editor putString(String k, String v) { staged.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { return this; }
                @Override public Editor putInt(String k, int v) { staged.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { staged.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { staged.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { staged.put(k, v); return this; }
                @Override public Editor remove(String k) { staged.put(k, null); return this; }
                @Override public Editor clear() { data.clear(); return this; }
                @Override public boolean commit() {
                    for (Map.Entry<String, Object> e : staged.entrySet()) {
                        if (e.getValue() == null) data.remove(e.getKey()); else data.put(e.getKey(), e.getValue());
                    }
                    return true;
                }
                @Override public void apply() { commit(); }
            };
        }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
    }
}
