package dev.jason.gboardpatches.extension.swipedismiss;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import android.content.SharedPreferences;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardSwipeDismissSettingsTest {
    @Test public void missingAndMalformedValuesDefaultToDisabled() {
        InMemoryPrefs preferences = new InMemoryPrefs(); assertFalse(GboardSwipeDismissSettings.readEnabled(preferences));
        assertEquals(Boolean.FALSE, GboardSwipeDismissSettings.readEnabledOrNull(preferences));
        preferences.values.put(GboardSwipeDismissSettings.PREF_KEY_ENABLED, Integer.valueOf(1));
        assertFalse(GboardSwipeDismissSettings.readEnabled(preferences)); assertNull(GboardSwipeDismissSettings.readEnabledOrNull(preferences));
        assertFalse(GboardSwipeDismissSettings.readEnabled((SharedPreferences) null)); assertNull(GboardSwipeDismissSettings.readEnabledOrNull(null));
    }
    @Test public void readsBooleanAndRemoteStringRepresentations() {
        InMemoryPrefs preferences = new InMemoryPrefs(); preferences.values.put(GboardSwipeDismissSettings.PREF_KEY_ENABLED, Boolean.TRUE);
        assertTrue(GboardSwipeDismissSettings.readEnabled(preferences)); preferences.values.put(GboardSwipeDismissSettings.PREF_KEY_ENABLED, "true");
        assertTrue(GboardSwipeDismissSettings.readEnabled(preferences)); preferences.values.put(GboardSwipeDismissSettings.PREF_KEY_ENABLED, "false");
        assertFalse(GboardSwipeDismissSettings.readEnabled(preferences));
    }
    @Test public void ensureDefaultWritesDisabledWhenMissingAndPreservesExisting() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardSwipeDismissSettings.ensureDefault(preferences);
        assertEquals(Boolean.FALSE, preferences.values.get(GboardSwipeDismissSettings.PREF_KEY_ENABLED));
        preferences.values.put(GboardSwipeDismissSettings.PREF_KEY_ENABLED, Boolean.TRUE); GboardSwipeDismissSettings.ensureDefault(preferences);
        assertEquals(Boolean.TRUE, preferences.values.get(GboardSwipeDismissSettings.PREF_KEY_ENABLED));
    }
}
