// extensions/inshot/src/test/java/app/zaxor/extension/inshot/InShotExtensionLogicTest.java
package app.zaxor.extension.inshot;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class InShotExtensionLogicTest {
    private InMemoryPrefs prefs;

    @Before
    public void setUp() {
        InShotSettings.clearForTests();
        prefs = new InMemoryPrefs();
        InShotSettings.initForTests(prefs);
        for (InShotPatchFeature f : InShotPatchFeature.values()) {
            InShotSettings.markApplied(f.featureId);
        }
    }

    @After
    public void tearDown() {
        InShotSettings.clearForTests();
    }

    @Test
    public void exportImportAndMasterPauseRoundTrip() {
        InShotSettings.setDimmerLevel(22);
        InShotSettings.setKeepAwakeEnabled(true);
        String json = InShotSettings.exportJson();
        assertTrue(json.contains("zaxor-inshot-v1"));
        InShotSettings.setDimmerLevel(0);
        InShotSettings.setKeepAwakeEnabled(false);
        assertTrue(InShotSettings.importJson(json));
        assertEquals(22, InShotSettings.getDimmerLevel());
        assertTrue(InShotSettings.isKeepAwakeEnabled());
        assertTrue(InShotHooks.isDisableAdsActive());
        assertTrue(InShotHooks.isDisableTelemetryActive());
        InShotSettings.setMasterPaused(true);
        assertEquals(0, InShotSettings.getActiveFeatureCount());
        assertFalse(InShotHooks.isDisableAdsActive());
    }

    @Test
    public void promoFilterRespectsToggle() {
        assertTrue(InShotHooks.isPromoBannerText("free trial now"));
        assertFalse(InShotHooks.isPromoBannerText("Export 1080p MP4"));
        InShotSettings.setFeatureEnabled(InShotPatchFeature.CLEAN_PROMO_CLUTTER, false);
        assertFalse(InShotHooks.isPromoBannerText("free trial now"));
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
