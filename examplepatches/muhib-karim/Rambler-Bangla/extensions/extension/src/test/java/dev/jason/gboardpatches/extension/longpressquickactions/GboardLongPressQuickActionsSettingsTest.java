package dev.jason.gboardpatches.extension.longpressquickactions;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import java.util.Collections;
import static org.junit.Assert.*;
public final class GboardLongPressQuickActionsSettingsTest {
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
    @Test public void globeDragWriteUsesOnlyChildPreferenceKey() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict();
        assertTrue(GboardLongPressQuickActionsSettings.writeGlobeDragEnabled(preferences, false));
        assertEquals(Collections.singleton(GboardLongPressQuickActionsSettings.PREF_KEY_GLOBE_DRAG_ENABLED), preferences.values.keySet());
        assertFalse(GboardLongPressQuickActionsSettings.readGlobeDragEnabled(preferences));
    }
    @Test public void shortcutPlacementDefaultsLastAndKeepsUserChoice() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); assertEquals("last", GboardLongPressQuickActionsSettings.readShortcutPlacement(null));
        assertEquals("last", GboardLongPressQuickActionsSettings.readShortcutPlacement(preferences));
        GboardLongPressQuickActionsSettings.ensureDefault(preferences);
        assertEquals("last", preferences.values.get(GboardLongPressQuickActionsSettings.PREF_KEY_SHORTCUT_PLACEMENT));
        assertTrue(GboardLongPressQuickActionsSettings.writeShortcutPlacement(preferences, "first"));
        GboardLongPressQuickActionsSettings.ensureDefault(preferences);
        assertEquals("first", GboardLongPressQuickActionsSettings.readShortcutPlacement(preferences));
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_SHORTCUT_PLACEMENT, Boolean.TRUE);
        assertEquals("last", GboardLongPressQuickActionsSettings.readShortcutPlacement(preferences));
    }
}
