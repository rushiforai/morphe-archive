package dev.jason.gboardpatches.extension.keyboard;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardLatinGlobeKeyIgnoreIntervalSettingsTest {
    @Test public void ensureDefaultsSeedsDedicatedPreferenceFile() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardLatinGlobeKeyIgnoreIntervalSettings.ensureDefaults(preferences);
        assertEquals(Boolean.FALSE, preferences.values.get(GboardLatinGlobeKeyIgnoreIntervalSettings.PREF_KEY_ENABLED));
        assertEquals(Integer.valueOf(GboardLatinGlobeKeyIgnoreIntervalSettings.DEFAULT_INTERVAL_MS), preferences.values.get(GboardLatinGlobeKeyIgnoreIntervalSettings.PREF_KEY_INTERVAL_MS));
    }
    @Test public void readsAndWritesIndependentLatinGlobeSettings() {
        InMemoryPrefs preferences = new InMemoryPrefs(); assertTrue(GboardLatinGlobeKeyIgnoreIntervalSettings.writeEnabled(preferences, true));
        assertTrue(GboardLatinGlobeKeyIgnoreIntervalSettings.writeIntervalMs(preferences, 321));
        assertTrue(GboardLatinGlobeKeyIgnoreIntervalSettings.readEnabled(preferences));
        assertEquals(321, GboardLatinGlobeKeyIgnoreIntervalSettings.readIntervalMs(preferences));
    }
    @Test public void writeIntervalClampsToSupportedRange() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardLatinGlobeKeyIgnoreIntervalSettings.writeIntervalMs(preferences, -5);
        assertEquals(Integer.valueOf(GboardLatinGlobeKeyIgnoreIntervalSettings.MIN_INTERVAL_MS), preferences.values.get(GboardLatinGlobeKeyIgnoreIntervalSettings.PREF_KEY_INTERVAL_MS));
        GboardLatinGlobeKeyIgnoreIntervalSettings.writeIntervalMs(preferences, 1505);
        assertEquals(Integer.valueOf(GboardLatinGlobeKeyIgnoreIntervalSettings.MAX_INTERVAL_MS), preferences.values.get(GboardLatinGlobeKeyIgnoreIntervalSettings.PREF_KEY_INTERVAL_MS));
    }
}
