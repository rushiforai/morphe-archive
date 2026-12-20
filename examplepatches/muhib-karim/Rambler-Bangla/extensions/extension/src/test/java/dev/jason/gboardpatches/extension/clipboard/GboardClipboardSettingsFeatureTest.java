package dev.jason.gboardpatches.extension.clipboard;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import org.junit.*;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.webclipboard.WebClipboardPreferences;
import static org.junit.Assert.*;
public final class GboardClipboardSettingsFeatureTest {
    @Test public void clipboardRootScreenUsesMorpheSectionLayout() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardClipboardSettings.ensureDefaults(preferences);
        WebClipboardPreferences.ensureDefaults(preferences); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardClipboardSettingsFeature().buildScreen(host);
        List<GboardPatchesSettingsContract.Section> sections = screen.getSections();
        assertEquals(Arrays.asList("General", "Metadata", "Layout", "Retention", "Extensions"), sectionTitles(sections));
        assertEquals("ToggleRow", sections.get(0).getItems().get(0).getClass().getSimpleName()); assertEquals(6, sections.get(0).getItems().size());
        GboardPatchesSettingsContract.ToggleRow selectAll = (GboardPatchesSettingsContract.ToggleRow) sections.get(0).getItems().get(3);
        assertEquals("Add a Select All button in edit mode", selectAll.getTitle()); assertFalse(selectAll.isChecked());
        assertEquals("settings-previews/clipboard/select_all_in_edit_mode.png", ((GboardPatchesSettingsContract.PreviewImage) selectAll.getPreviewSpec().getMediaItems().get(0)).getAssetPath());
        GboardPatchesSettingsContract.ToggleRow dragReorder = (GboardPatchesSettingsContract.ToggleRow) sections.get(0).getItems().get(4);
        assertEquals("Drag-to-reorder clips", dragReorder.getTitle()); assertTrue(dragReorder.isChecked());
        GboardPatchesSettingsContract.ToggleRow quickPaste = (GboardPatchesSettingsContract.ToggleRow) sections.get(0).getItems().get(5);
        assertEquals("Quick-paste direct clipboard chip", quickPaste.getTitle()); assertTrue(quickPaste.isChecked());
        selectAll.getToggleAction().accept(true); GboardPatchesSettingsContract.Screen enabled = new GboardClipboardSettingsFeature().buildScreen(host);
        GboardPatchesSettingsContract.ToggleRow excludePinned = (GboardPatchesSettingsContract.ToggleRow) enabled.getSections().get(0).getItems().get(4);
        assertEquals("Exclude pinned clips", excludePinned.getTitle()); assertFalse(excludePinned.isChecked());
        excludePinned.getToggleAction().accept(true); assertTrue(GboardClipboardSettings.readExcludePinned(preferences));
        selectAll.getToggleAction().accept(false);
        assertEquals(6, new GboardClipboardSettingsFeature().buildScreen(host).getSections().get(0).getItems().size());
        GboardPatchesSettingsContract.ToggleRow sensitiveRow = (GboardPatchesSettingsContract.ToggleRow) findRow(screen, "Show sensitive clipboard contents");
        assertFalse(sensitiveRow.isChecked()); assertNotNull(sensitiveRow.getPreviewSpec());
        assertEquals(GboardPatchesSettingsContract.PreviewLayout.STACKED, sensitiveRow.getPreviewSpec().getLayout());
        assertEquals(2, sensitiveRow.getPreviewSpec().getMediaItems().size());
        assertEquals("settings-previews/clipboard/show_sensitive_content_enabled.png", ((GboardPatchesSettingsContract.PreviewImage) sensitiveRow.getPreviewSpec().getMediaItems().get(0)).getAssetPath());
        assertEquals("settings-previews/clipboard/show_sensitive_content_disabled.png", ((GboardPatchesSettingsContract.PreviewImage) sensitiveRow.getPreviewSpec().getMediaItems().get(1)).getAssetPath());
        assertEquals("Enabled: original text", sensitiveRow.getPreviewSpec().getMediaItems().get(0).getCaption());
        assertEquals("Disabled: dots", sensitiveRow.getPreviewSpec().getMediaItems().get(1).getCaption());
        assertTrue(preferences.contains(GboardClipboardSettings.PREF_KEY_CLIPBOARD_SHOW_SENSITIVE_CONTENT)); sensitiveRow.getToggleAction().accept(true);
        assertTrue(GboardClipboardSettings.readClipboardShowSensitiveContent(preferences));
        assertEquals("ToggleRow", findRow(screen, "Show only the first 1,000 characters").getClass().getSimpleName());
        assertEquals("SelectorRow", findRow(screen, "Clipboard columns").getClass().getSimpleName());
        assertEquals("SelectorRow", findRow(screen, "Clipboard Custom Character Limit").getClass().getSimpleName());
        assertEquals("NavigationRow", sections.get(4).getItems().get(0).getClass().getSimpleName());
    }
    @Test public void webClipboardSubpageUsesMorpheSectionsAndConnectedClientsNavigation() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.ensureDefaults(preferences); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardClipboardSettingsFeature().getWebClipboardFeature().buildScreen(host);
        List<GboardPatchesSettingsContract.Section> sections = screen.getSections();
        assertEquals(Arrays.asList("General", "Security", "Network", "Connected clients"), sectionTitles(sections));
        assertEquals("ToggleRow", sections.get(0).getItems().get(0).getClass().getSimpleName());
        assertEquals("SelectorRow", findRow(screen, "Pairing code").getClass().getSimpleName());
        assertEquals("NavigationRow", sections.get(3).getItems().get(0).getClass().getSimpleName());
    }
    @Test public void connectedClientsEmptyStateUsesStatusBlockInsteadOfInlineInfoRow() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.ensureDefaults(preferences); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen webClipboardScreen = new GboardClipboardSettingsFeature().getWebClipboardFeature().buildScreen(host);
        invokeAction(findRow(webClipboardScreen, "Connected clients")); assertNotNull(host.openedFeature);
        GboardPatchesSettingsContract.Screen clientsScreen = host.openedFeature.buildScreen(host); assertEquals(1, clientsScreen.getStatusBlocks().size());
        assertEquals("Connected clients: 0", clientsScreen.getStatusBlocks().get(0).getTitle()); assertEquals(0, clientsScreen.getSections().size());
    }
    @Test public void entryBadgeReadsClipboardPreferenceFileAndShowsOffWhenDisabled() {
        InMemoryPrefs patchesPrefs = new InMemoryPrefs(); patchesPrefs.edit().putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_ENABLED, true).apply();
        InMemoryPrefs clipboardPrefs = new InMemoryPrefs();
        clipboardPrefs.edit().putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_ENABLED, false).apply();
        Context namedPrefsContext = new ContextWrapper(null) {
            @Override public Context getApplicationContext() { return this; }
            @Override public boolean isDeviceProtectedStorage() { return false; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) {
                if (GboardClipboardSettings.PREF_FILE.equals(name)) { return clipboardPrefs; }
                if (GboardPatchesSettings.PREF_FILE.equals(name)) { return patchesPrefs; }
                return new InMemoryPrefs();
            }
        };
        GboardClipboardSettingsFeature feature = new GboardClipboardSettingsFeature(); assertEquals("Off", feature.getEntryBadge(namedPrefsContext));
        clipboardPrefs.edit().putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_ENABLED, true).apply();
        assertEquals("On", feature.getEntryBadge(namedPrefsContext));
        Context deviceProtectedOnlyContext = new ContextWrapper(null) {
            @Override public Context getApplicationContext() { return this; }
            @Override public boolean isDeviceProtectedStorage() { return true; }
        };
        assertNull(feature.getEntryBadge(deviceProtectedOnlyContext)); assertNull(feature.getEntryBadge(null));
    }
    private static List<String> sectionTitles(List<GboardPatchesSettingsContract.Section> sections) {
        List<String> titles = new ArrayList<>();
        for (GboardPatchesSettingsContract.Section section : sections) { titles.add(section.getTitle()); }
        return titles;
    }
    private static GboardPatchesSettingsContract.Row findRow(GboardPatchesSettingsContract.Screen screen, String titlePrefix) {
        for (GboardPatchesSettingsContract.Row row : screen.getRows()) {
            if (row.getTitle().toString().startsWith(titlePrefix)) { return row; }
        }
        throw new AssertionError("Missing row with title prefix: " + titlePrefix);
    }
    private static void invokeAction(GboardPatchesSettingsContract.Row row) {
        if (row instanceof GboardPatchesSettingsContract.NavigationRow navigationRow) { navigationRow.getAction().run(); return; }
        if (row instanceof GboardPatchesSettingsContract.ActionRow actionRow) { actionRow.getAction().run(); return; }
        throw new AssertionError("Row is not actionable: " + row.getClass().getSimpleName());
    }
}
