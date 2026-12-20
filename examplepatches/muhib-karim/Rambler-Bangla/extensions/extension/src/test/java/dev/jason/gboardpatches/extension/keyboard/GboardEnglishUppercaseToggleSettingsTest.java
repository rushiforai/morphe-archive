package dev.jason.gboardpatches.extension.keyboard;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardEnglishUppercaseToggleSettingsTest {
    @Test public void ensureDefaultsSeedsDisabledToggle() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardEnglishUppercaseToggleSettings.ensureDefaults(preferences);
        assertEquals(Boolean.FALSE, preferences.values.get(GboardEnglishUppercaseToggleSettings.PREF_KEY_ENABLED));
    }
    @Test public void readsAndWritesEnglishUppercaseToggle() {
        InMemoryPrefs preferences = new InMemoryPrefs(); assertTrue(GboardEnglishUppercaseToggleSettings.writeEnabled(preferences, false));
        assertFalse(GboardEnglishUppercaseToggleSettings.readEnabled(preferences));
        assertTrue(GboardEnglishUppercaseToggleSettings.writeEnabled(preferences, true));
        assertTrue(GboardEnglishUppercaseToggleSettings.readEnabled(preferences));
    }
}
