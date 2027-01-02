package dev.jason.gboardpatches.extension.settings;

import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.extractMethod;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.readModuleFile;
import static org.junit.Assert.*;

import android.app.Application;
import android.content.SharedPreferences;
import android.os.Bundle;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardAppearanceSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardLayoutSettingsGroupFeature;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardPatchesMenuModeTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(app);
        if (prefs != null) prefs.edit().clear().commit();
    }

    @Test public void detailedMenuDefaultsToEasyAndPersistsToggle() {
        assertFalse("Easy mode must be the default", GboardPatchesSettings.readDetailedMenuEnabled(app));
        assertTrue(GboardPatchesSettings.writeDetailedMenuEnabled(app, true));
        assertTrue(GboardPatchesSettings.readDetailedMenuEnabled(app));
        assertTrue(GboardPatchesSettings.writeDetailedMenuEnabled(app, false));
        assertFalse(GboardPatchesSettings.readDetailedMenuEnabled(app));
    }

    @Test public void easyModeShowsOnlyEssentialEntriesAndDetailedShowsAll() {
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        List<GboardPatchesSettingsContract.Feature> all = GboardPatchesSettingsFeatureRegistry.allFeatures(app);
        assertEquals(7, GboardPatchesSettingsActivity.countEasyRootFeatures(all));

        GboardPatchesSettingsContract.Screen easy = GboardPatchesSettingsActivity.createRootScreen(
                host, all, "muhib-karim", "47.4.0", () -> { }, () -> { }, false);
        List<String> easyTitles = rowTitles(easy);
        assertEquals(Arrays.asList(
                "Rambler Bangla & Voice",
                "Floating Voice Toolbar & Orb",
                "Appearance & Theme",
                "Layout & Toolbar",
                "Clipboard",
                "App Updates",
                "Help & feedback"), easyTitles);
        assertFalse(easyTitles.contains("Patch UI Language"));
        assertFalse(easyTitles.contains("Developer options"));
        assertFalse(easyTitles.contains("FTP Server"));
        assertFalse(easyTitles.contains("Waveform & Orb Animations"));

        GboardPatchesSettingsContract.Screen detailed = GboardPatchesSettingsActivity.createRootScreen(
                host, all, "muhib-karim", "47.4.0", () -> { }, () -> { }, true);
        List<String> detailedTitles = rowTitles(detailed);
        assertEquals(all.size() + 1, detailedTitles.size());
        assertTrue(detailedTitles.contains("Patch UI Language"));
        assertTrue(detailedTitles.contains("Developer options"));
        assertTrue(detailedTitles.contains("FTP Server"));
        assertTrue(detailedTitles.contains("Waveform & Orb Animations"));
        assertTrue(detailedTitles.contains("Custom Instructions"));
    }

    @Test public void rootScreenWiresToggleCardAndReadsPreference() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesSettingsActivity.java");
        assertContainsAll(extractMethod(source, "private void applyScreen("), "if (rootScreen) panelContainer.addView(buildMenuModeToggleCard());");
        assertContainsAll(extractMethod(source, "private View buildMenuModeToggleCard("),
                "GboardPatchesSettings.readDetailedMenuEnabled(",
                "GboardPatchesSettings.writeDetailedMenuEnabled(",
                "createToggleRow(",
                "R.string.gboard_patches_detailed_menu_title");
        assertContainsAll(extractMethod(source, "private GboardPatchesSettingsContract.Screen buildRootScreen("),
                "GboardPatchesSettings.readDetailedMenuEnabled(",
                "detailedMenu");
    }

    @Test public void easyModeStreamlinesLayoutAndAppearanceSubGroupsWithoutRemovingFeatures() throws Exception {
        Bundle prevMeta = app.getApplicationInfo().metaData;
        Bundle allMarkers = new Bundle();
        for (Field f : GboardPatchesFeatureAvailability.class.getFields()) {
            if (f.getType() == String.class && f.getName().startsWith("FEATURE_")) {
                allMarkers.putBoolean((String) f.get(null), true);
            }
        }
        app.getApplicationInfo().metaData = allMarkers;
        try {
            GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
            GboardKeyboardLayoutSettingsGroupFeature layoutGroup = new GboardKeyboardLayoutSettingsGroupFeature(app);
            GboardKeyboardAppearanceSettingsGroupFeature appearanceGroup = new GboardKeyboardAppearanceSettingsGroupFeature(app);
            assertEquals(14, layoutGroup.getNavigationChildren().size());
            assertEquals(9, appearanceGroup.getNavigationChildren().size());

            GboardPatchesSettings.writeDetailedMenuEnabled(app, false);
            List<String> easyLayoutTitles = rowTitles(layoutGroup.buildScreen(host));
            assertEquals(Arrays.asList(
                    "Customize toolbar items",
                    "Second Toolbar Row",
                    "Split keyboard",
                    "Bangla ZWNJ/ZWJ Key",
                    "Bangla Typing Suite (Avro & Ridmik)",
                    "Detailed menu"), easyLayoutTitles);
            assertFalse(easyLayoutTitles.contains("Zhuyin Bottom Row Key Sizes"));
            assertFalse(easyLayoutTitles.contains("Access Points menu style"));
            assertFalse(easyLayoutTitles.contains("Dismiss Suggestions Button"));

            List<String> easyAppearanceTitles = rowTitles(appearanceGroup.buildScreen(host));
            assertEquals(Arrays.asList(
                    "AMOLED Dark Keyboard (#000000)",
                    "Frosted Glass",
                    "Custom themes",
                    "Rounded Keyboard Panel",
                    "Live Themes & Effects",
                    "Change emoji size",
                    "Detailed menu"), easyAppearanceTitles);
            assertFalse(easyAppearanceTitles.contains("Spacebar Logo"));
            assertFalse(easyAppearanceTitles.contains("Google Sans Flex"));

            // Navigation children remain complete in Easy mode so search always indexes everything.
            assertEquals(14, layoutGroup.getNavigationChildren().size());
            assertEquals(9, appearanceGroup.getNavigationChildren().size());

            GboardPatchesSettings.writeDetailedMenuEnabled(app, true);
            List<String> detailedLayoutTitles = rowTitles(layoutGroup.buildScreen(host));
            assertEquals(14, detailedLayoutTitles.size());
            assertFalse(detailedLayoutTitles.contains("Detailed menu"));
            assertTrue(detailedLayoutTitles.contains("Zhuyin Bottom Row Key Sizes"));
            assertTrue(detailedLayoutTitles.contains("Access Points menu style"));

            List<String> detailedAppearanceTitles = rowTitles(appearanceGroup.buildScreen(host));
            assertEquals(9, detailedAppearanceTitles.size());
            assertFalse(detailedAppearanceTitles.contains("Detailed menu"));
            assertTrue(detailedAppearanceTitles.contains("Spacebar Logo"));
            assertTrue(detailedAppearanceTitles.contains("Google Sans Flex"));
        } finally {
            app.getApplicationInfo().metaData = prevMeta != null ? prevMeta : new Bundle();
        }
    }

    private static List<String> rowTitles(GboardPatchesSettingsContract.Screen screen) {
        List<String> out = new ArrayList<>();
        for (GboardPatchesSettingsContract.Section section : screen.getSections()) {
            for (GboardPatchesSettingsContract.Row row : section.getItems()) {
                out.add(row.getTitle() == null ? "" : row.getTitle().toString());
            }
        }
        return out;
    }
}
