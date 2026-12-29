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
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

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

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;

/** The row under Collapse long posts that picks how much of a long post stays. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class LongPostSizeRowTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String ROW = HushTumblrPreferenceFragment.LONG_POST_SIZE_ROW;

    @Before
    public void startClean() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = null;
        TextSettings.LONG_POST_SIZE.resetToDefault();
        ShadowAlertDialog.reset();
    }

    @After
    public void restore() throws Exception {
        settle();
        TextSettings.LONG_POST_SIZE.resetToDefault();
        PatchFamily.inBuildForTests = null;
    }

    /**
     * #28: one tap opens every length with the saved one marked, and a pick saves that length. It
     * used to take a tap for each step round the list.
     */
    @Test
    public void aTapListsEveryLengthAndAPickSavesIt() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            Preference row = page.findPreference(ROW);
            assertEquals("About a screen", String.valueOf(row.getSummary()));
            SettingsL10nTest.openPageOf(page, ROW);
            // The saved length sits at the end of the title's line, before the chevron.
            TextView value = row.getView(null, new FrameLayout(controller.get())).findViewById(android.R.id.summary);
            assertTrue("the length isn't at the end of the title's line", ScreenColors.atEnd(value));

            row.getOnPreferenceClickListener().onPreferenceClick(row);
            settle();
            AlertDialog list = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull("the tap opened no list", list);
            assertTrue(list.isShowing());
            assertEquals("opening the list saves nothing", "40", TextSettings.LONG_POST_SIZE.persistedValue());
            ListView choices = list.getListView();
            String[] lengths = {"About 5 lines", "About 10 lines", "About half a screen", "About a screen", "About two screens"};
            assertEquals(lengths.length, choices.getCount());
            for (int at = 0; at < lengths.length; at++) {
                assertEquals(lengths[at], String.valueOf(choices.getAdapter().getItem(at)));
            }
            assertEquals("the saved length is the marked one", 3, choices.getCheckedItemPosition());

            choices.performItemClick(null, 1, 1);
            settle();
            assertFalse("a pick closes the list", list.isShowing());
            assertEquals("10", TextSettings.LONG_POST_SIZE.persistedValue());
            assertEquals("About 10 lines", String.valueOf(page.findPreference(ROW).getSummary()));
            assertNull(SettingsFeedbackTest.message(row));

            // The next time the list opens, the new length is the marked one.
            row.getOnPreferenceClickListener().onPreferenceClick(row);
            settle();
            AlertDialog again = ShadowAlertDialog.getLatestAlertDialog();
            assertTrue(again != list && again.isShowing());
            assertEquals(1, again.getListView().getCheckedItemPosition());
            again.dismiss();
        }
    }

    /** Cancel closes the list and leaves the saved length alone. */
    @Test
    public void cancelKeepsTheSavedLength() throws Exception {
        TextSettings.LONG_POST_SIZE.save("80");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            Preference row = page.findPreference(ROW);
            row.getOnPreferenceClickListener().onPreferenceClick(row);
            settle();
            AlertDialog list = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull(list);
            assertEquals(4, list.getListView().getCheckedItemPosition());
            list.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            settle();
            assertFalse(list.isShowing());
            assertEquals("80", TextSettings.LONG_POST_SIZE.persistedValue());
            assertEquals("About two screens", String.valueOf(page.findPreference(ROW).getSummary()));
        }
    }

    /** A saved length its row never offers reads as about a screen, as Collapse long posts reads it. */
    @Test
    public void aLengthTheRowNeverOffersReadsAsAScreen() throws Exception {
        TextSettings.LONG_POST_SIZE.save("13");
        assertEquals(3, HushTumblrPreferenceFragment.choiceOf(TextSettings.LONG_POST_SIZES, "13", TextSettings.LONG_POST_SIZE.defaultValue));
        assertEquals(0, HushTumblrPreferenceFragment.choiceOf(TextSettings.LONG_POST_SIZES, "5", TextSettings.LONG_POST_SIZE.defaultValue));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            Preference row = page.findPreference(ROW);
            assertEquals("About a screen", String.valueOf(row.getSummary()));
            row.getOnPreferenceClickListener().onPreferenceClick(row);
            settle();
            AlertDialog list = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull(list);
            assertEquals("about a screen is the marked one", 3, list.getListView().getCheckedItemPosition());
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
