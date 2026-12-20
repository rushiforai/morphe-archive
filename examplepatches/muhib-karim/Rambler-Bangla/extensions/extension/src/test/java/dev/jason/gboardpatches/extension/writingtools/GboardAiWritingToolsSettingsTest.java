package dev.jason.gboardpatches.extension.writingtools;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardAiWritingToolsSettingsTest {
    @Test public void ensureDefaultsSeedsDedicatedPreferenceFile() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        assertEquals(Boolean.TRUE, preferences.values.get(GboardAiWritingToolsSettings.PREF_KEY_ENABLED));
        assertEquals(Boolean.TRUE, preferences.values.get(GboardAiWritingToolsSettings.PREF_KEY_ALL_KEYBOARDS));
        assertEquals(GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER, preferences.values.get(GboardAiWritingToolsSettings.PREF_KEY_BACKEND_TYPE));
    }
    @Test public void readsAndWritesIndependentWritingToolsSettings() {
        InMemoryPrefs preferences = new InMemoryPrefs(); assertTrue(GboardAiWritingToolsSettings.writeEnabled(preferences, true));
        assertTrue(GboardAiWritingToolsSettings.writeAllKeyboardsEnabled(preferences, true));
        assertTrue(GboardAiWritingToolsSettings.writeBackendType(preferences, GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_ASTREA));
        assertTrue(GboardAiWritingToolsSettings.readEnabled(preferences)); assertTrue(GboardAiWritingToolsSettings.readAllKeyboardsEnabled(preferences));
        assertEquals(GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_ASTREA, GboardAiWritingToolsSettings.readBackendType(preferences));
    }
    @Test public void backendTypeSanitizesMissingInvalidAndLegacyBooleanValuesToServer() {
        InMemoryPrefs preferences = new InMemoryPrefs(); preferences.edit().putBoolean("pref_ai_writing_tools_use_google_servers", false).apply();
        assertEquals(GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER, GboardAiWritingToolsSettings.readBackendType(preferences));
        preferences.edit().putString(GboardAiWritingToolsSettings.PREF_KEY_BACKEND_TYPE, "INVALID").apply();
        assertEquals(GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER, GboardAiWritingToolsSettings.readBackendType(preferences));
        preferences.edit().putString(GboardAiWritingToolsSettings.PREF_KEY_BACKEND_TYPE, GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_AICORE).apply();
        assertEquals(GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_AICORE, GboardAiWritingToolsSettings.readBackendType(preferences));
    }
    @Test public void snapshotCarriesSanitizedBackendAndMasksAllKeyboardsWhileDisabled() {
        GboardAiWritingToolsSettings.Snapshot snapshot = new GboardAiWritingToolsSettings.Snapshot(false, true, GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_AICORE);
        assertFalse(snapshot.featureEnabled); assertFalse(snapshot.allKeyboardsEnabled);
        assertEquals(GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_AICORE, snapshot.backendType);
    }
}
