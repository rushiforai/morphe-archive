package dev.jason.gboardpatches.extension.longpressquickactions;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import java.util.Collections;
import static org.junit.Assert.*;
public final class GboardSelectAllSettingsTest {
    @Test public void selectAllDefaultsOffAndAcceptsBooleanOrPortableString() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); assertFalse(GboardLongPressQuickActionsSettings.readSelectAllWhenUnselected(null));
        assertFalse(GboardLongPressQuickActionsSettings.readSelectAllWhenUnselected(preferences));
        for (Object value : new Object[] {
            Boolean.TRUE, "true", Boolean.FALSE, "false", 1
        }) {
            preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_SELECT_ALL_WHEN_UNSELECTED, value);
            assertEquals(Boolean.TRUE.equals(value) || "true".equals(value), GboardLongPressQuickActionsSettings.readSelectAllWhenUnselected(preferences));
        }
    }
    @Test public void selectAllDefaultIsPersistedWithoutOverwritingUserChoice() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); GboardLongPressQuickActionsSettings.ensureDefault(preferences);
        assertEquals(Boolean.FALSE, preferences.values.get(GboardLongPressQuickActionsSettings.PREF_KEY_SELECT_ALL_WHEN_UNSELECTED));
        assertTrue(GboardLongPressQuickActionsSettings.writeSelectAllWhenUnselected(preferences, true));
        GboardLongPressQuickActionsSettings.ensureDefault(preferences);
        assertTrue(GboardLongPressQuickActionsSettings.readSelectAllWhenUnselected(preferences));
    }
    @Test public void selectAllWriteDoesNotChangeOtherFeaturePreferences() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict();
        assertTrue(GboardLongPressQuickActionsSettings.writeSelectAllWhenUnselected(preferences, true));
        assertEquals(Collections.singleton(GboardLongPressQuickActionsSettings.PREF_KEY_SELECT_ALL_WHEN_UNSELECTED), preferences.values.keySet());
    }
    @Test public void parentDefaultsEnabledWhileGlobeDragDefaultsDisabled() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); assertTrue(GboardLongPressQuickActionsSettings.readEnabled(preferences));
        assertFalse(GboardLongPressQuickActionsSettings.readGlobeDragEnabled(preferences));
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED, Integer.valueOf(0));
        assertTrue(GboardLongPressQuickActionsSettings.readEnabled(preferences));
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_GLOBE_DRAG_ENABLED, Integer.valueOf(0));
        assertFalse(GboardLongPressQuickActionsSettings.readGlobeDragEnabled(preferences));
    }
    @Test public void acceptsLocalBooleanAndRemoteStringRepresentations() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict();
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED, Boolean.FALSE);
        assertFalse(GboardLongPressQuickActionsSettings.readEnabled(preferences));
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_GLOBE_DRAG_ENABLED, "false");
        assertFalse(GboardLongPressQuickActionsSettings.readGlobeDragEnabled(preferences));
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED, "true");
        assertTrue(GboardLongPressQuickActionsSettings.readEnabled(preferences));
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED, "false");
        assertFalse(GboardLongPressQuickActionsSettings.readEnabled(preferences));
    }
    @Test public void writeUsesOnlyOwnedPreferenceKey() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); assertTrue(GboardLongPressQuickActionsSettings.writeEnabled(preferences, false));
        assertEquals(Collections.singleton(GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED), preferences.values.keySet());
        assertEquals(Boolean.FALSE, preferences.values.get(GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED));
    }
    @Test public void globeDragWriteUsesIndependentOwnedPreferenceKey() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict();
        assertTrue(GboardLongPressQuickActionsSettings.writeGlobeDragEnabled(preferences, false));
        assertEquals(Collections.singleton(GboardLongPressQuickActionsSettings.PREF_KEY_GLOBE_DRAG_ENABLED), preferences.values.keySet());
        assertEquals(Boolean.FALSE, preferences.values.get(GboardLongPressQuickActionsSettings.PREF_KEY_GLOBE_DRAG_ENABLED));
    }
}
