// extensions/whatsapp/src/test/java/app/zaxor/extension/whatsapp/WhatsAppExtensionLogicTest.java
// JUnit 4 unit tests for WhatsApp X0R runtime toggles, URL sanitizer, Vault & JSON backup

package app.zaxor.extension.whatsapp;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WhatsAppExtensionLogicTest {

    private MemPrefs prefs;
    private MemPrefs vaultPrefs;

    @Before
    public void setUp() {
        WhatsAppSettings.clearForTests();
        WhatsAppHooks.resetStatsForTests();
        WhatsAppLogger.setSafeModeForTests(false);
        prefs = new MemPrefs();
        vaultPrefs = new MemPrefs();
        WhatsAppSettings.initForTests(prefs);
        WhatsAppVaultStore.initForTests(vaultPrefs);
        for (WhatsAppPatchFeature f : WhatsAppPatchFeature.values()) {
            WhatsAppSettings.markApplied(f.featureId);
        }
    }

    @Test
    public void hooksRespectLiveTogglesAndMasterPause() {
        assertTrue(WhatsAppHooks.isHideReadReceiptsActive());
        assertTrue(WhatsAppHooks.isKeepDeletedMessagesActive());
        assertFalse(WhatsAppHooks.isHideTypingActive());
        assertFalse(WhatsAppHooks.isFreezeLastSeenActive());

        WhatsAppSettings.setFeatureEnabled(WhatsAppPatchFeature.HIDE_TYPING_INDICATOR, true);
        assertTrue(WhatsAppHooks.isHideTypingActive());

        WhatsAppSettings.setMasterPaused(true);
        assertFalse(WhatsAppHooks.isHideReadReceiptsActive());
        assertFalse(WhatsAppHooks.isKeepDeletedMessagesActive());
        assertFalse(WhatsAppHooks.isHideTypingActive());
    }

    @Test
    public void urlSanitizerStripsTrackersCleanly() {
        String dirty = "https://example.com/post?id=42&utm_source=wa&fbclid=abc123&gclid=xyz#top";
        assertEquals("https://example.com/post?id=42#top", WhatsAppHooks.sanitizeUrlIfEnabled(dirty));
    }

    @Test
    public void profilesAndJsonBackupWork() {
        assertTrue(WhatsAppSettings.applyQuickProfile("ghost_mode"));
        assertTrue(WhatsAppHooks.isFreezeLastSeenActive());
        assertTrue(WhatsAppHooks.isHideTypingActive());
        assertTrue(WhatsAppSettings.undoLastQuickProfile());
        assertFalse(WhatsAppHooks.isFreezeLastSeenActive());

        String json = WhatsAppSettings.exportJson();
        assertTrue(json.contains("zaxor-whatsapp-settings-v1"));
        assertTrue(WhatsAppSettings.importJson(json));
        assertFalse(WhatsAppSettings.importJson("{\"schema\":\"bad\"}"));
    }

    @Test
    public void vaultNotesAndRepliesWork() {
        assertTrue(WhatsAppVaultStore.addNote("Alice", "Prefers voice notes"));
        assertEquals(1, WhatsAppVaultStore.getNotes().size());
        assertTrue(WhatsAppVaultStore.deleteNote(WhatsAppVaultStore.getNotes().get(0).id));
        assertTrue(WhatsAppVaultStore.getNotes().isEmpty());

        assertTrue(WhatsAppVaultStore.addCustomReply("Call you back in 5m!"));
        assertEquals(1, WhatsAppVaultStore.getCustomReplies().size());
        assertTrue(WhatsAppVaultStore.removeCustomReply(0));
        assertTrue(WhatsAppVaultStore.getCustomReplies().isEmpty());
    }

    private static final class MemPrefs implements SharedPreferences {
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
