package dev.jason.gboardpatches.extension.keyboard;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import org.junit.*;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
public final class GboardEnglishUppercaseToggleSettingsFeatureTest {
    @Test public void buildScreenShowsSingleEnglishUppercaseToggle() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardEnglishUppercaseToggleSettings.ensureDefaults(preferences);
        TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardEnglishUppercaseToggleSettingsFeature(null).buildScreen(host);
        assertEquals("English Up-Flick Uppercase", screen.getToolbarTitle()); assertEquals("English Up-Flick Uppercase", screen.getHeaderTitle());
        assertEquals("", screen.getHeaderSummary());
        GboardPatchesSettingsContract.ToggleRow enabledRow = findToggleRow(screen.getRows(), "Enable English Up-Flick Uppercase");
        assertNotNull(enabledRow);
        assertEquals("Flicking up on lowercase letters outputs uppercase, and flicking up on uppercase letters outputs lowercase.", enabledRow.getSummary());
        assertFalse(enabledRow.isChecked()); assertTrue(enabledRow.isEnabled());
    }
    @Test public void togglingFeaturePersistsEnabledState() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardEnglishUppercaseToggleSettings.ensureDefaults(preferences);
        TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardEnglishUppercaseToggleSettingsFeature(null).buildScreen(host);
        GboardPatchesSettingsContract.ToggleRow enabledRow = findToggleRow(screen.getRows(), "Enable English Up-Flick Uppercase");
        assertNotNull(enabledRow); enabledRow.getToggleAction().accept(true); assertTrue(GboardEnglishUppercaseToggleSettings.readEnabled(preferences));
    }
    @Test public void screenUsesStableTraditionalChineseCopyLikeOtherKeyboardFeatures() {
        Locale originalLocale = Locale.getDefault(); Locale.setDefault(Locale.forLanguageTag("zh-Hant-TW"));
        try {
            InMemoryPrefs preferences = new InMemoryPrefs(); GboardEnglishUppercaseToggleSettings.ensureDefaults(preferences);
            TestHost host = new TestHost(preferences);
            GboardPatchesSettingsContract.Screen screen = new GboardEnglishUppercaseToggleSettingsFeature(host.getContext()).buildScreen(host);
            assertEquals("英文鍵盤上滑大小寫", screen.getToolbarTitle()); assertEquals("英文鍵盤上滑大小寫", screen.getHeaderTitle());
            GboardPatchesSettingsContract.ToggleRow enabledRow = findToggleRow(screen.getRows(), "啟用英文鍵盤上滑大小寫"); assertNotNull(enabledRow);
            assertEquals("小寫字母上滑會輸出大寫，大寫字母上滑會輸出小寫。", enabledRow.getSummary());
        } finally { Locale.setDefault(originalLocale); }
    }
    private static GboardPatchesSettingsContract.ToggleRow findToggleRow(List<GboardPatchesSettingsContract.Row> rows, String title) {
        for (GboardPatchesSettingsContract.Row row : rows) {
            if (row instanceof GboardPatchesSettingsContract.ToggleRow toggleRow && title.contentEquals(toggleRow.getTitle())) { return toggleRow; }
        }
        return null;
    }
}
