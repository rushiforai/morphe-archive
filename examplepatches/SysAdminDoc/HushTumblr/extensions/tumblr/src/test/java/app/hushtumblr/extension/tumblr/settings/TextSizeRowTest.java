/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.preference.Preference;
import android.widget.ListView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import java.util.EnumSet;
import java.util.Locale;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.settings.preference.AbstractPreferenceFragment;

/** #23: the Size row under Text size, which picks how big Tumblr's text gets. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class TextSizeRowTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String ROW = HushTumblrPreferenceFragment.TEXT_SIZE_ROW;
    private Locale before;

    @Before
    public void startClean() {
        before = Locale.getDefault();
        Locale.setDefault(Locale.US);
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = null;
        Settings.TEXT_SIZE.resetToDefault();
        TextSettings.TEXT_SIZE_PERCENT.resetToDefault();
        AbstractPreferenceFragment.restartPending.clear();
        ShadowAlertDialog.reset();
    }

    @After
    public void restore() throws Exception {
        settle();
        Settings.TEXT_SIZE.resetToDefault();
        TextSettings.TEXT_SIZE_PERCENT.resetToDefault();
        AbstractPreferenceFragment.restartPending.clear();
        PatchFamily.inBuildForTests = null;
        Locale.setDefault(before);
    }

    /** Opens the row's list and answers it, showing. */
    private static AlertDialog open(Preference row) throws Exception {
        row.getOnPreferenceClickListener().onPreferenceClick(row);
        settle();
        AlertDialog list = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("the tap opened no list", list);
        assertTrue(list.isShowing());
        return list;
    }

    /**
     * #28: one tap opens every size with the saved one marked, and a pick saves that size. It used
     * to take a tap for each step round the list.
     */
    @Test
    public void aTapListsEverySizeAndAPickSavesIt() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            Preference row = page.findPreference(ROW);
            assertEquals("115% of your phone's text size. Tap to change.", String.valueOf(row.getSummary()));
            SettingsL10nTest.openPageOf(page, ROW);

            AlertDialog list = open(row);
            assertEquals("opening the list saves nothing", "115", TextSettings.TEXT_SIZE_PERCENT.persistedValue());
            ListView choices = list.getListView();
            String[] sizes = {"85%", "90%", "110%", "115%", "120%", "130%"};
            assertEquals(sizes.length, choices.getCount());
            for (int at = 0; at < sizes.length; at++) {
                assertEquals(sizes[at], String.valueOf(choices.getAdapter().getItem(at)));
            }
            assertEquals("the saved size is the marked one", 3, choices.getCheckedItemPosition());

            choices.performItemClick(null, 5, 5);
            settle();
            assertFalse("a pick closes the list", list.isShowing());
            assertEquals("130", TextSettings.TEXT_SIZE_PERCENT.persistedValue());
            assertEquals("130% of your phone's text size. Tap to change.", String.valueOf(page.findPreference(ROW).getSummary()));
            assertNull("with the switch off nothing waits for a restart", SettingsFeedbackTest.message(row));
            assertFalse(AbstractPreferenceFragment.restartPending.contains(TextSettings.TEXT_SIZE_PERCENT.key));

            AlertDialog again = open(row);
            assertEquals(5, again.getListView().getCheckedItemPosition());
            again.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            settle();
            assertEquals("Cancel keeps the saved size", "130", TextSettings.TEXT_SIZE_PERCENT.persistedValue());
        }
    }

    /** With the switch on, a new size waits for a restart, and the row says so. */
    @Test
    public void withTheSwitchOnANewSizeWaitsForARestart() throws Exception {
        Settings.TEXT_SIZE.save(true);
        AbstractPreferenceFragment.restartPending.clear();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            SettingsL10nTest.openPageOf(page, ROW);
            Preference row = page.findPreference(ROW);
            open(row).getListView().performItemClick(null, 4, 4);
            settle();
            assertEquals("120", TextSettings.TEXT_SIZE_PERCENT.persistedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.contains(TextSettings.TEXT_SIZE_PERCENT.key));
            assertEquals("Saved. Restart Tumblr to apply this change.", SettingsFeedbackTest.message(page.findPreference(ROW)));

            // Back to the size Tumblr started with owes nothing.
            open(row).getListView().performItemClick(null, 3, 3);
            settle();
            assertEquals("115", TextSettings.TEXT_SIZE_PERCENT.persistedValue());
            assertFalse(AbstractPreferenceFragment.restartPending.contains(TextSettings.TEXT_SIZE_PERCENT.key));
        }
    }

    /** A saved size its row never offers reads as the default, as Text size reads it. */
    @Test
    public void aSizeTheRowNeverOffersReadsAsTheDefault() throws Exception {
        TextSettings.TEXT_SIZE_PERCENT.save("95");
        assertEquals("115%", HushTumblrPreferenceFragment.textSizeShown("95"));
        assertEquals(3, HushTumblrPreferenceFragment.choiceOf(TextSettings.TEXT_SIZES, "95", TextSettings.TEXT_SIZE_PERCENT.defaultValue));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            Preference row = page.findPreference(ROW);
            assertEquals("115% of your phone's text size. Tap to change.", String.valueOf(row.getSummary()));
            AlertDialog list = open(row);
            assertEquals("the default is the marked one", 3, list.getListView().getCheckedItemPosition());
            list.dismiss();
        }
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            ShadowLooper.idleMainLooper();
        }
    }
}
