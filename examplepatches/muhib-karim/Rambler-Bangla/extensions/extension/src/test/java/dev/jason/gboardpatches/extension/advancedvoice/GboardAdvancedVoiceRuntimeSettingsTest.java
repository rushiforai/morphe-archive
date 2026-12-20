package dev.jason.gboardpatches.extension.advancedvoice;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
public final class GboardAdvancedVoiceRuntimeSettingsTest {
    private static final String ENABLED_KEY = "pref_advanced_voice_typing_enabled";
    private static final String BACKEND_KEY = "pref_advanced_voice_backend";
    private static final String ZH_TW_PUNCTUATION_KEY = "pref_advanced_voice_zh_tw_punctuation_enabled";
    @Test public void nullAndEmptyPreferencesUseDefaults() {
        GboardAdvancedVoiceRuntimeSettings.Snapshot nullSnapshot = GboardAdvancedVoiceRuntimeSettings.snapshotFromPreferences(null);
        assertTrue(nullSnapshot.enabled); assertEquals(GboardVoiceInputMode.ADVANCED, nullSnapshot.effectiveMode);
        assertFalse(nullSnapshot.zhTwPunctuationEnabled); assertFalse(nullSnapshot.isZhTwPunctuationInterventionEnabled());
        GboardAdvancedVoiceRuntimeSettings.Snapshot emptySnapshot = GboardAdvancedVoiceRuntimeSettings.snapshotFromPreferences(new InMemoryPrefs());
        assertTrue(emptySnapshot.enabled); assertEquals(GboardVoiceInputMode.ADVANCED, emptySnapshot.effectiveMode);
        assertFalse(emptySnapshot.zhTwPunctuationEnabled); assertFalse(emptySnapshot.isZhTwPunctuationInterventionEnabled());
    }
    @Test public void booleanAndLegacyStringTrueEnableTheRuntimeGate() {
        InMemoryPrefs booleanPreferences = new InMemoryPrefs(); booleanPreferences.values.put(ENABLED_KEY, Boolean.TRUE);
        assertTrue(GboardAdvancedVoiceRuntimeSettings.snapshotFromPreferences(booleanPreferences).enabled);
        InMemoryPrefs stringPreferences = new InMemoryPrefs(); stringPreferences.values.put(ENABLED_KEY, "true");
        assertTrue(GboardAdvancedVoiceRuntimeSettings.snapshotFromPreferences(stringPreferences).enabled);
    }
    @Test public void zhTwPunctuationInterventionRequiresBothSettings() {
        assertFalse(snapshot(false, false).isZhTwPunctuationInterventionEnabled());
        assertFalse(snapshot(false, true).isZhTwPunctuationInterventionEnabled());
        assertFalse(snapshot(true, false).isZhTwPunctuationInterventionEnabled()); assertTrue(snapshot(true, true).isZhTwPunctuationInterventionEnabled());
    }
    @Test public void legacyBackendPreferenceNoLongerOverridesTheOfficialSelector() {
        assertEquals(GboardVoiceInputMode.STANDARD, snapshot(false, true, GboardAdvancedVoiceSettings.BACKEND_RAMBLER).effectiveMode);
        assertEquals(GboardVoiceInputMode.ADVANCED, snapshot(true, true, GboardAdvancedVoiceSettings.BACKEND_ADVANCED).effectiveMode);
        GboardAdvancedVoiceRuntimeSettings.Snapshot rambler = snapshot(true, true, GboardAdvancedVoiceSettings.BACKEND_RAMBLER);
        assertEquals(GboardVoiceInputMode.ADVANCED, rambler.effectiveMode); assertTrue(rambler.isZhTwPunctuationInterventionEnabled());
    }
    @Test public void backendStoreSeedsAdvancedAndSanitizesUnknownValues() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAdvancedVoiceSettings.ensureDefaults(preferences);
        assertEquals(GboardAdvancedVoiceSettings.BACKEND_ADVANCED, GboardAdvancedVoiceSettings.readBackend(preferences));
        assertTrue(GboardAdvancedVoiceSettings.writeBackend(preferences, GboardAdvancedVoiceSettings.BACKEND_RAMBLER));
        assertEquals(GboardAdvancedVoiceSettings.BACKEND_RAMBLER, GboardAdvancedVoiceSettings.readBackend(preferences));
        assertTrue(GboardAdvancedVoiceSettings.writeBackend(preferences, "invalid"));
        assertEquals(GboardAdvancedVoiceSettings.BACKEND_ADVANCED, GboardAdvancedVoiceSettings.readBackend(preferences));
    }
    @Test public void zhTwPunctuationInvalidValueFailsClosed() {
        InMemoryPrefs preferences = new InMemoryPrefs(); preferences.values.put(ENABLED_KEY, Boolean.TRUE);
        preferences.values.put(ZH_TW_PUNCTUATION_KEY, "not-a-boolean");
        GboardAdvancedVoiceRuntimeSettings.Snapshot snapshot = GboardAdvancedVoiceRuntimeSettings.snapshotFromPreferences(preferences);
        assertTrue(snapshot.enabled); assertFalse(snapshot.zhTwPunctuationEnabled); assertFalse(snapshot.isZhTwPunctuationInterventionEnabled());
    }
    @Test public void publicAccessorHonorsTestOverride() {
        GboardAdvancedVoiceRuntimeSettings.clearEnabledOverrideForTest();
        try {
            GboardAdvancedVoiceRuntimeSettings.setEnabledOverrideForTest(false); assertFalse(GboardAdvancedVoiceRuntimeSettings.isEnabled());
            GboardAdvancedVoiceRuntimeSettings.setEnabledOverrideForTest(true); assertTrue(GboardAdvancedVoiceRuntimeSettings.isEnabled());
            GboardAdvancedVoiceRuntimeSettings.setBackendOverrideForTest(GboardAdvancedVoiceSettings.BACKEND_RAMBLER);
            assertTrue(GboardAdvancedVoiceRuntimeSettings.isEnabled()); assertFalse(GboardAdvancedVoiceRuntimeSettings.isRamblerEnabled());
            GboardAdvancedVoiceRuntimeSettings.setZhTwPunctuationEnabledOverrideForTest(false);
            assertFalse(GboardAdvancedVoiceRuntimeSettings.isZhTwPunctuationInterventionEnabled());
            GboardAdvancedVoiceRuntimeSettings.setZhTwPunctuationEnabledOverrideForTest(true);
            assertTrue(GboardAdvancedVoiceRuntimeSettings.isZhTwPunctuationInterventionEnabled());
            GboardAdvancedVoiceRuntimeSettings.setBackendOverrideForTest(GboardAdvancedVoiceSettings.BACKEND_ADVANCED);
            assertTrue(GboardAdvancedVoiceRuntimeSettings.isZhTwPunctuationInterventionEnabled());
            GboardAdvancedVoiceRuntimeSettings.setEnabledOverrideForTest(false);
            assertFalse(GboardAdvancedVoiceRuntimeSettings.isZhTwPunctuationInterventionEnabled());
        } finally { GboardAdvancedVoiceRuntimeSettings.clearEnabledOverrideForTest(); }
    }
    @Test public void unavailableApplicationContextDoesNotPoisonTheProcessSnapshot() throws Exception {
        GboardAdvancedVoiceRuntimeSettings.clearEnabledOverrideForTest();
        try {
            GboardAdvancedVoiceRuntimeSettings.Snapshot transientSnapshot = GboardAdvancedVoiceRuntimeSettings.snapshot();
            assertEquals(GboardAdvancedVoiceSettings.DEFAULT_ENABLED, transientSnapshot.enabled);
            Field cachedSnapshot = GboardAdvancedVoiceRuntimeSettings.class.getDeclaredField("cachedSnapshot"); cachedSnapshot.setAccessible(true);
            assertNull(cachedSnapshot.get(null));
        } finally { GboardAdvancedVoiceRuntimeSettings.clearEnabledOverrideForTest(); }
    }
    private static GboardAdvancedVoiceRuntimeSettings.Snapshot snapshot(boolean enabled, boolean zhTwPunctuationEnabled) {
        return snapshot(enabled, zhTwPunctuationEnabled, GboardAdvancedVoiceSettings.BACKEND_ADVANCED);
    }
    private static GboardAdvancedVoiceRuntimeSettings.Snapshot snapshot(boolean enabled, boolean zhTwPunctuationEnabled, String backend) {
        InMemoryPrefs preferences = new InMemoryPrefs(); preferences.values.put(ENABLED_KEY, Boolean.valueOf(enabled));
        preferences.values.put(BACKEND_KEY, backend); preferences.values.put(ZH_TW_PUNCTUATION_KEY, Boolean.valueOf(zhTwPunctuationEnabled));
        return GboardAdvancedVoiceRuntimeSettings.snapshotFromPreferences(preferences);
    }
}
