/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.preference.Preference;
import android.preference.SwitchPreference;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.Arrays;
import java.util.EnumSet;

import app.hushgram.extension.instagram.download.KeptInstants;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.Utils;

/** Save Instants and Gallery photos in Instants: their rows under Messages, each with its own patch. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class InstantsExtrasSettingsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After public void restore() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        PatchFamily.inBuildForTests = null;
        Settings.SAVE_INSTANTS.resetToDefault();
        Settings.GALLERY_INSTANTS.resetToDefault();
        KeptInstants.clear(RuntimeEnvironment.getApplication());
    }

    @Test public void theSwitchesStartOffAndAreBackedUp() {
        assertFalse(Settings.SAVE_INSTANTS.get());
        assertFalse(Settings.GALLERY_INSTANTS.get());
        assertTrue(PatchFamily.SAVE_INSTANTS.switches.contains(Settings.SAVE_INSTANTS));
        assertTrue(PatchFamily.GALLERY_INSTANTS.switches.contains(Settings.GALLERY_INSTANTS));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SAVE_INSTANTS, PatchFamily.GALLERY_INSTANTS);
        assertTrue(ConfigurationBackup.eligible().containsKey(Settings.SAVE_INSTANTS.key));
        assertTrue(ConfigurationBackup.eligible().containsKey(Settings.GALLERY_INSTANTS.key));
    }

    @Test public void saveInstantsHasItsSwitchItsListAndAWayToClearIt() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SAVE_INSTANTS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushgramPreferenceFragment page = DownloadSettingsTest.pageIn(controller);
            Preference toggle = page.findPreference(Settings.SAVE_INSTANTS.key);
            assertTrue(toggle instanceof SwitchPreference);
            assertEquals("Save Instants", String.valueOf(toggle.getTitle()));
            assertFalse(((SwitchPreference) toggle).isChecked());
            Preference list = page.findPreference(HushgramPreferenceFragment.KEPT_INSTANTS_ROW);
            assertNotNull(list);
            assertTrue(list.isSelectable());
            Preference clear = page.findPreference(HushgramPreferenceFragment.CLEAR_KEPT_INSTANTS);
            assertNotNull(clear);
            assertTrue(((HushgramPreferenceFragment.Row) clear).actsOnTap());
            for (Preference row : Arrays.asList(toggle, list, clear)) {
                assertEquals(String.valueOf(row.getTitle()), "Messages",
                        String.valueOf(StoryTimeSettingsTest.sectionOf(page.getPreferenceScreen(), row).getTitle()));
            }
            assertNull(page.findPreference(Settings.GALLERY_INSTANTS.key));
        }
    }

    @Test public void galleryPhotosHaveTheirOwnSwitch() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.GALLERY_INSTANTS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushgramPreferenceFragment page = DownloadSettingsTest.pageIn(controller);
            Preference toggle = page.findPreference(Settings.GALLERY_INSTANTS.key);
            assertTrue(toggle instanceof SwitchPreference);
            assertEquals("Gallery photos in Instants", String.valueOf(toggle.getTitle()));
            assertFalse(((SwitchPreference) toggle).isChecked());
            assertEquals("Messages", String.valueOf(StoryTimeSettingsTest.sectionOf(page.getPreferenceScreen(), toggle).getTitle()));
            assertNull(page.findPreference(Settings.SAVE_INSTANTS.key));
            assertNull(page.findPreference(HushgramPreferenceFragment.KEPT_INSTANTS_ROW));
        }
    }

    @Test public void theListsPageOpensAndSaysWhenItIsEmpty() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SAVE_INSTANTS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushgramPreferenceFragment page = DownloadSettingsTest.pageIn(controller);
            Preference list = page.findPreference(HushgramPreferenceFragment.KEPT_INSTANTS_ROW);
            KeptInstantsPage opened = KeptInstantsPage.open(controller.get(), list);
            Utils.awaitBackgroundTasksForTests();
            ShadowLooper.idleMainLooper();
            assertTrue(opened.dialog.isShowing());
            assertEquals(0, opened.list.getCount());
            assertEquals(HushgramPreferenceFragment.keptInstantsSummary(0), String.valueOf(opened.empty.getText()));
            opened.dialog.dismiss();
        }
        assertEquals("Tap to see and save them. On the list: 3.", HushgramPreferenceFragment.keptInstantsSummary(3));
    }
}
