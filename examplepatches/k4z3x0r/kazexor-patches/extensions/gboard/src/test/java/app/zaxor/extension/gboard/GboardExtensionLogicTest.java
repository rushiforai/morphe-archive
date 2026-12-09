// extensions/gboard/src/test/java/app/zaxor/extension/gboard/GboardExtensionLogicTest.java
// JUnit 4 unit tests for Gboard X0R Flag Engine, Settings, Clipboard, Snippet Vault & I18n

package app.zaxor.extension.gboard;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class GboardExtensionLogicTest {

    private InMemoryPrefs prefs;
    private InMemoryPrefs vaultPrefs;

    @Before
    public void setUp() {
        GboardSettings.clearForTests();
        GboardFlagEngine.resetStatsForTests();
        GboardHooks.resetStatsForTests();
        GboardLogger.setSafeModeForTests(false);
        prefs = new InMemoryPrefs();
        vaultPrefs = new InMemoryPrefs();
        GboardSettings.initForTests(prefs);
        GboardSnippetVault.initForTests(vaultPrefs);
        for (GboardPatchFeature f : GboardPatchFeature.values()) {
            GboardSettings.markApplied(f.featureId);
        }
    }

    @Test
    public void flagEngineOverridesBooleansAndLongsAndPreservesTypes() {
        assertEquals(Boolean.TRUE, GboardFlagEngine.interceptFlag("enable_grammar_checker", Boolean.FALSE));
        assertEquals(Boolean.TRUE, GboardFlagEngine.interceptFlag("free_cursor", Boolean.FALSE));
        assertEquals(Boolean.TRUE, GboardFlagEngine.interceptFlag("enable_close_proactive_suggestions_access_point", Boolean.FALSE));
        assertEquals(6L, GboardFlagEngine.interceptFlag("config_max_access_points", 4L));
        assertEquals(20_000L, GboardFlagEngine.interceptFlag("text_clip_item_char_limit", 1000L));
        assertEquals(26L, GboardFlagEngine.interceptFlag("vibration_effect_min_sdk", 1024L));

        // Risky AI / OCR / Rambler / SuperInsert flags default OFF
        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("writing_tools", Boolean.FALSE));
        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("enable_on_device_proofread", Boolean.FALSE));
        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("enable_ocr", Boolean.FALSE));
        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("super_insert", Boolean.FALSE));

        // Strict type safety: never return wrong runtime type if schema changes
        assertEquals("stock_str", GboardFlagEngine.interceptFlag("enable_grammar_checker", "stock_str"));
        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("config_max_access_points", Boolean.FALSE));
    }

    @Test
    public void masterPauseAndSafeModeRestoreStockBehavior() {
        assertEquals(Boolean.TRUE, GboardFlagEngine.interceptFlag("enable_grammar_checker", Boolean.FALSE));
        GboardSettings.setMasterPaused(true);
        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("enable_grammar_checker", Boolean.FALSE));
        assertEquals(-1, GboardHooks.getBottomPadding());
        assertEquals(3_600_000L, GboardHooks.getClipboardRetentionMillis());

        GboardSettings.setMasterPaused(false);
        GboardLogger.setSafeModeForTests(true);
        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("free_cursor", Boolean.FALSE));
    }

    @Test
    public void clipboardAndToolbarKnobsClampAndRespondLive() {
        GboardSettings.setToolbarItemCount(99);
        assertEquals(10, GboardSettings.getToolbarItemCount());
        assertEquals(10L, GboardFlagEngine.interceptFlag("config_max_access_points", 4L));

        GboardSettings.setClipboardRetentionHours(48);
        assertEquals(48L * 3_600_000L, GboardHooks.getClipboardRetentionMillis());

        GboardSettings.setClipboardUnpinnedLimit(80);
        assertEquals(80, GboardHooks.getClipboardUnpinnedLimit());
        assertEquals(55, GboardHooks.getClipboardRemainingBudget(25));

        GboardSettings.setClipboardGridColumns(3);
        assertEquals(3, GboardHooks.getClipboardGridColumns());
    }

    @Test
    public void jsonExportImportAndQuickProfileUndoWorkCleanly() {
        GboardSettings.setToolbarItemCount(5);
        GboardSettings.setClipboardRetentionHours(12);
        assertTrue(GboardSettings.applyQuickProfile("power_typist"));
        assertEquals(7, GboardSettings.getToolbarItemCount());
        assertEquals(72, GboardSettings.getClipboardRetentionHours());
        assertTrue(GboardSettings.hasProfileUndoSnapshot());

        assertTrue(GboardSettings.undoLastQuickProfile());
        assertEquals(5, GboardSettings.getToolbarItemCount());
        assertEquals(12, GboardSettings.getClipboardRetentionHours());

        String exported = GboardSettings.exportJson();
        assertNotNull(exported);
        assertTrue(exported.contains("zaxor-gboard-settings-v1"));
        assertFalse(GboardSettings.importJson("{\"schema\":\"wrong\"}"));
        assertTrue(GboardSettings.importJson(exported));
    }

    @Test
    public void snippetVaultStoresAndDeletesLocally() {
        assertTrue(GboardSnippetVault.addSnippet("Greeting", "Xin chào Đại Ca!"));
        assertEquals(1, GboardSnippetVault.getSnippets().size());
        String id = GboardSnippetVault.getSnippets().get(0).id;
        assertTrue(GboardSnippetVault.deleteSnippet(id));
        assertTrue(GboardSnippetVault.getSnippets().isEmpty());
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> map = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(map); }
        @Override public String getString(String k, String d) { return map.containsKey(k) ? (String) map.get(k) : d; }
        @Override @SuppressWarnings("unchecked") public Set<String> getStringSet(String k, Set<String> d) { return map.containsKey(k) ? (Set<String>) map.get(k) : d; }
        @Override public int getInt(String k, int d) { return map.containsKey(k) ? (Integer) map.get(k) : d; }
        @Override public long getLong(String k, long d) { return map.containsKey(k) ? (Long) map.get(k) : d; }
        @Override public float getFloat(String k, float d) { return map.containsKey(k) ? (Float) map.get(k) : d; }
        @Override public boolean getBoolean(String k, boolean d) { return map.containsKey(k) ? (Boolean) map.get(k) : d; }
        @Override public boolean contains(String k) { return map.containsKey(k); }
        @Override public Editor edit() { return new MemEditor(); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

        private final class MemEditor implements Editor {
            private final Map<String, Object> pending = new HashMap<>();
            private boolean clear;

            @Override public Editor putString(String k, String v) { pending.put(k, v); return this; }
            @Override public Editor putStringSet(String k, Set<String> v) { pending.put(k, v); return this; }
            @Override public Editor putInt(String k, int v) { pending.put(k, v); return this; }
            @Override public Editor putLong(String k, long v) { pending.put(k, v); return this; }
            @Override public Editor putFloat(String k, float v) { pending.put(k, v); return this; }
            @Override public Editor putBoolean(String k, boolean v) { pending.put(k, v); return this; }
            @Override public Editor remove(String k) { pending.put(k, Collections.emptyMap()); return this; }
            @Override public Editor clear() { clear = true; return this; }
            @Override public boolean commit() {
                if (clear) map.clear();
                for (Map.Entry<String, Object> e : pending.entrySet()) {
                    if (e.getValue() == Collections.emptyMap()) map.remove(e.getKey());
                    else map.put(e.getKey(), e.getValue());
                }
                return true;
            }
            @Override public void apply() { commit(); }
        }
    }
}
