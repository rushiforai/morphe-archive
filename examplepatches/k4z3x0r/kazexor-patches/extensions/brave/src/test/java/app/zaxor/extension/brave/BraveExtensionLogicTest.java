// extensions/brave/src/test/java/app/zaxor/extension/brave/BraveExtensionLogicTest.java
// JUnit 4 unit tests for Brave X0R settings, URL sanitizer, AMOLED color remap, NTP pref filter & Quick Profiles

package app.zaxor.extension.brave;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BraveExtensionLogicTest {

    private static final class InMemoryPrefs implements SharedPreferences {
        final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String k, String def) { Object v = data.get(k); return v instanceof String ? (String) v : def; }
        @Override public Set<String> getStringSet(String k, Set<String> def) { return def; }
        @Override public int getInt(String k, int def) { Object v = data.get(k); return v instanceof Integer ? (Integer) v : def; }
        @Override public long getLong(String k, long def) { Object v = data.get(k); return v instanceof Long ? (Long) v : def; }
        @Override public float getFloat(String k, float def) { Object v = data.get(k); return v instanceof Float ? (Float) v : def; }
        @Override public boolean getBoolean(String k, boolean def) { Object v = data.get(k); return v instanceof Boolean ? (Boolean) v : def; }
        @Override public boolean contains(String k) { return data.containsKey(k); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

        @Override
        public Editor edit() {
            return new Editor() {
                final Map<String, Object> pending = new HashMap<>();
                final Set<String> removed = new HashSet<>();
                boolean clear;

                @Override public Editor putString(String k, String v) { pending.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { pending.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { pending.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { pending.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { pending.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { pending.put(k, v); return this; }
                @Override public Editor remove(String k) { removed.add(k); return this; }
                @Override public Editor clear() { clear = true; return this; }
                @Override public boolean commit() {
                    if (clear) data.clear();
                    for (String k : removed) data.remove(k);
                    data.putAll(pending);
                    return true;
                }
                @Override public void apply() { commit(); }
            };
        }
    }

    private InMemoryPrefs prefs;

    @Before
    public void setUp() {
        BraveSettings.clearForTests();
        BraveHooks.resetStatsForTests();
        BraveLogger.setSafeModeForTests(false);
        prefs = new InMemoryPrefs();
        BraveSettings.initForTests(prefs);
        for (BravePatchFeature f : BravePatchFeature.values()) {
            BraveSettings.markApplied(f.featureId);
        }
    }

    @After
    public void tearDown() {
        BraveSettings.clearForTests();
        BraveHooks.resetStatsForTests();
        BraveLogger.setSafeModeForTests(false);
    }

    @Test
    public void testUrlTrackingSanitizerPreservesAuthLinks() {
        assertEquals("https://example.com/post?id=42",
                BraveHooks.stripTrackingParams("https://example.com/post?id=42&utm_source=x&fbclid=abc&gclid=123"));
        assertEquals("https://example.com/article#top",
                BraveHooks.stripTrackingParams("https://example.com/article?utm_medium=share&si=xyz#top"));
        String oauth = "https://accounts.example.com/oauth/authorize?client_id=abc&code=123&utm_source=login";
        assertEquals(oauth, BraveHooks.stripTrackingParams(oauth));
    }

    @Test
    public void testAmoledColorRemapPreservesLightAndAccents() {
        assertEquals(0xFF000000, BraveHooks.amoledRemapDark(0xFF1F1F27));
        assertEquals(0xFF0C0C0E, BraveHooks.amoledRemapDark(0xFF303134));
        assertEquals(0xFFFF4500, BraveHooks.amoledRemapDark(0xFFFF4500));
        assertEquals(0x801F1F27, BraveHooks.amoledRemapDark(0x801F1F27));
    }

    @Test
    public void testNtpPrefFilterRespectsToggleAndMasterPause() {
        assertFalse(BraveHooks.filterNtpPref("brave.new_tab_page.show_sponsored_images", true));
        assertTrue(BraveHooks.filterNtpPref("unrelated.pref", true));

        BraveSettings.setFeatureEnabled(BravePatchFeature.CLEAN_NEW_TAB, false);
        assertTrue(BraveHooks.filterNtpPref("brave.new_tab_page.show_sponsored_images", true));

        BraveSettings.setFeatureEnabled(BravePatchFeature.CLEAN_NEW_TAB, true);
        BraveSettings.setMasterPaused(true);
        assertTrue(BraveHooks.filterNtpPref("brave.new_tab_page.show_sponsored_images", true));
    }

    @Test
    public void testQuickProfilesUndoAndJsonRoundTrip() {
        BraveSettings.setFeatureEnabled(BravePatchFeature.DISPLAY_COMFORT, false);
        BraveSettings.setDimmerLevel(0);
        assertTrue(BraveSettings.applyQuickProfile("night_oled"));
        assertTrue(BraveSettings.isFeatureToggledOn(BravePatchFeature.DISPLAY_COMFORT));
        assertEquals(26, BraveSettings.getDimmerLevel());

        String exported = BraveSettings.exportJson();
        assertTrue(exported.contains("zaxor-brave-settings-v1"));

        assertTrue(BraveSettings.undoLastQuickProfile());
        assertFalse(BraveSettings.isFeatureToggledOn(BravePatchFeature.DISPLAY_COMFORT));
        assertEquals(0, BraveSettings.getDimmerLevel());

        assertTrue(BraveSettings.importJson(exported));
        assertTrue(BraveSettings.isFeatureToggledOn(BravePatchFeature.DISPLAY_COMFORT));
        assertEquals(26, BraveSettings.getDimmerLevel());

        assertFalse(BraveSettings.importJson("{\"schema\":\"wrong\"}"));
    }

    @Test
    public void testPromoDialogDropRespectsToggle() {
        assertTrue(BraveHooks.shouldDropPromoDialog("OpenYtInBraveDialogFragment"));
        assertTrue(BraveHooks.shouldDropPromoDialog("BraveAdFreeCalloutDialogFragment"));
        assertFalse(BraveHooks.shouldDropPromoDialog("NormalConfirmDialog"));
        BraveSettings.setFeatureEnabled(BravePatchFeature.BLOCK_POPUPS_RATINGS, false);
        assertFalse(BraveHooks.shouldDropPromoDialog("OpenYtInBraveDialogFragment"));
    }
}
