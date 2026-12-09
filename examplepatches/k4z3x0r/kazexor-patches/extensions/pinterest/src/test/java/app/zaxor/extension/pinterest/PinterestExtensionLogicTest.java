// extensions/pinterest/src/test/java/app/zaxor/extension/pinterest/PinterestExtensionLogicTest.java
package app.zaxor.extension.pinterest;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class PinterestExtensionLogicTest {
    private InMemoryPrefs prefs;

    @Before
    public void setUp() {
        PinterestSettings.clearForTests();
        prefs = new InMemoryPrefs();
        PinterestSettings.initForTests(prefs);
        for (PinterestPatchFeature f : PinterestPatchFeature.values()) {
            PinterestSettings.markApplied(f.featureId);
        }
    }

    @After
    public void tearDown() {
        PinterestSettings.clearForTests();
    }

    @Test
    public void sanitizePinterestTrackingParams() {
        String raw = "Check this out https://www.pinterest.com/pin/123456789/?utm_source=android_share&sfo=1&epik=abc&q=art";
        String cleaned = PinterestHooks.sanitizeTextUrl(raw, false);
        assertEquals("Check this out https://www.pinterest.com/pin/123456789/?q=art", cleaned);
    }

    @Test
    public void leaveNonPinterestUrlsUntouched() {
        String raw = "https://example.com/page?utm_source=test";
        assertEquals(raw, PinterestHooks.sanitizeTextUrl(raw, false));
    }

    @Test
    public void promotedAndShoppingFiltersRespectMasterPause() {
        assertFalse(PinterestHooks.filterPromotedBool(true));
        assertEquals(Boolean.FALSE, PinterestHooks.filterPromotedBoxedBool(Boolean.TRUE));
        assertNull(PinterestHooks.filterAdDataObj("adPayload"));
        assertFalse(PinterestHooks.filterShoppingBool(true));

        PinterestSettings.setMasterPaused(true);
        assertTrue(PinterestHooks.filterPromotedBool(true));
        assertEquals(Boolean.TRUE, PinterestHooks.filterPromotedBoxedBool(Boolean.TRUE));
        assertEquals("adPayload", PinterestHooks.filterAdDataObj("adPayload"));
    }

    @Test
    public void exportImportRoundTrip() {
        PinterestSettings.setDimmerLevel(22);
        PinterestSettings.setKeepAwakeEnabled(true);
        String json = PinterestSettings.exportJson();
        PinterestSettings.setDimmerLevel(0);
        PinterestSettings.setKeepAwakeEnabled(false);
        assertTrue(PinterestSettings.importJson(json));
        assertEquals(22, PinterestSettings.getDimmerLevel());
        assertTrue(PinterestSettings.isKeepAwakeEnabled());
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
