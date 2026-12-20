package dev.jason.gboardpatches.extension.longpressquickactions;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardLongPressQuickActionsRuntimeSettingsTest {
    @Test public void localSnapshotHonorsDisabledValue() {
        InMemoryPrefs preferences = new InMemoryPrefs();
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED, "false");
        GboardLongPressQuickActionsRuntimeSettings.Snapshot snapshot = GboardLongPressQuickActionsRuntimeSettings.snapshotFromPreferences(preferences, 123L);
        assertEquals(123L, snapshot.loadedAtElapsedMs); assertFalse(snapshot.enabled); assertFalse(snapshot.globeDragEnabled);
        assertEquals("local", snapshot.source);
    }
    @Test public void nullSnapshotFailsDisabled() {
        GboardLongPressQuickActionsRuntimeSettings.Snapshot snapshot = GboardLongPressQuickActionsRuntimeSettings.snapshotFromPreferences(null, 456L);
        assertEquals(456L, snapshot.loadedAtElapsedMs); assertFalse(snapshot.enabled); assertFalse(snapshot.globeDragEnabled);
        assertEquals("unavailable", snapshot.source);
    }
    @Test public void publicAccessorFailsDisabledWhenRuntimeSettingsAreUnavailable() {
        GboardLongPressQuickActionsRuntimeSettings.clearEnabledOverrideForTest();
        try {
            assertFalse(GboardLongPressQuickActionsRuntimeSettings.isEnabled()); assertFalse(GboardLongPressQuickActionsRuntimeSettings.isShortcutFirst());
        } finally { GboardLongPressQuickActionsRuntimeSettings.clearEnabledOverrideForTest(); }
    }
    @Test public void shortcutPlacementSnapshotDefaultsLastAndHonorsFirstAndOverride() {
        InMemoryPrefs preferences = new InMemoryPrefs();
        assertFalse(GboardLongPressQuickActionsRuntimeSettings.snapshotFromPreferences(null, 0L).shortcutFirst);
        assertFalse(GboardLongPressQuickActionsRuntimeSettings.snapshotFromPreferences(preferences, 1L).shortcutFirst);
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_SHORTCUT_PLACEMENT, "first");
        assertTrue(GboardLongPressQuickActionsRuntimeSettings.snapshotFromPreferences(preferences, 2L).shortcutFirst);
        try {
            GboardLongPressQuickActionsRuntimeSettings.setOverrideForTest(true, false, false, false);
            assertFalse(GboardLongPressQuickActionsRuntimeSettings.isShortcutFirst());
            GboardLongPressQuickActionsRuntimeSettings.setOverrideForTest(true, false, false, true);
            assertTrue(GboardLongPressQuickActionsRuntimeSettings.isShortcutFirst());
        } finally { GboardLongPressQuickActionsRuntimeSettings.clearEnabledOverrideForTest(); }
    }
    @Test public void selectAllSnapshotDefaultsOffAndParentGateIsRequired() {
        InMemoryPrefs preferences = new InMemoryPrefs();
        assertFalse(GboardLongPressQuickActionsRuntimeSettings.snapshotFromPreferences(preferences, 1L).selectAllWhenUnselected);
        preferences.values.put(GboardLongPressQuickActionsSettings.PREF_KEY_SELECT_ALL_WHEN_UNSELECTED, true);
        assertTrue(GboardLongPressQuickActionsRuntimeSettings.snapshotFromPreferences(preferences, 2L).selectAllWhenUnselected);
        try {
            GboardLongPressQuickActionsRuntimeSettings.setOverrideForTest(false, true, true);
            assertFalse(GboardLongPressQuickActionsRuntimeSettings.isSelectAllWhenUnselectedEnabled());
            GboardLongPressQuickActionsRuntimeSettings.setOverrideForTest(true, false, true);
            assertTrue(GboardLongPressQuickActionsRuntimeSettings.isSelectAllWhenUnselectedEnabled());
        } finally { GboardLongPressQuickActionsRuntimeSettings.clearEnabledOverrideForTest(); }
    }
    @Test public void publicAccessorHonorsTestOverride() {
        GboardLongPressQuickActionsRuntimeSettings.clearEnabledOverrideForTest();
        try {
            GboardLongPressQuickActionsRuntimeSettings.setEnabledOverrideForTest(false);
            assertFalse(GboardLongPressQuickActionsRuntimeSettings.isEnabled());
            GboardLongPressQuickActionsRuntimeSettings.setEnabledOverrideForTest(true); assertTrue(GboardLongPressQuickActionsRuntimeSettings.isEnabled());
            assertTrue(GboardLongPressQuickActionsRuntimeSettings.isGlobeDragEnabled());
            GboardLongPressQuickActionsRuntimeSettings.setOverrideForTest(true, false); assertTrue(GboardLongPressQuickActionsRuntimeSettings.isEnabled());
            assertFalse(GboardLongPressQuickActionsRuntimeSettings.isGlobeDragEnabled());
        } finally { GboardLongPressQuickActionsRuntimeSettings.clearEnabledOverrideForTest(); }
    }
}
