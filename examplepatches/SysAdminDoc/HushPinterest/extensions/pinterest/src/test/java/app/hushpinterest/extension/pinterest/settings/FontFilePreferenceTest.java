/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.widget.ListAdapter;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hushpinterest.extension.pinterest.ui.CustomFont;
import app.hushpinterest.extension.pinterest.ui.CustomFontForTests;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment;

/** Font file for Custom font: the system font (#55) or a file from Android's picker (#51). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class FontFilePreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String NOTHING_PICKED = "No font picked yet. Use the system font or pick a .ttf or .otf file.";
    private static final String SYSTEM_PICKED = "The system font is picked. Tap to pick a font file instead.";

    @After public void reset() {
        CustomFontForTests.reset();
        Settings.CUSTOM_FONT.resetToDefault();
        AbstractPreferenceFragment.restartPending.remove(Settings.CUSTOM_FONT.key);
        AbstractPreferenceFragment.restartPending.remove(FontFilePreference.FONT_FILE_CHANGE);
    }

    private interface Check {
        void run(Activity activity, FontFilePreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            check.run(activity, new FontFilePreference(page, activity));
        }
    }

    /** Taps the row and returns its choices, the dialog left open. */
    private static List<String> tap(FontFilePreference row) {
        row.getOnPreferenceClickListener().onPreferenceClick(row);
        ShadowLooper.idleMainLooper();
        AlertDialog shown = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("no choices", shown);
        ListAdapter adapter = shown.getListView().getAdapter();
        List<String> names = new ArrayList<>();
        for (int index = 0; index < adapter.getCount(); index++) names.add(String.valueOf(adapter.getItem(index)));
        return names;
    }

    private static int checked() {
        return ShadowAlertDialog.getLatestAlertDialog().getListView().getCheckedItemPosition();
    }

    private static void choose(int which) {
        shadowOf(ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(which);
        ShadowLooper.idleMainLooper();
    }

    /** With nothing picked, a tap offers both, neither checked, and a file opens Android's picker. */
    @Test public void aTapOffersTheSystemFontOrAFile() throws Exception {
        onRow((activity, row) -> {
            assertEquals("action_font_file", row.getKey());
            assertEquals("Font file", row.getTitle());
            assertEquals(NOTHING_PICKED, row.getSummary());
            assertEquals(Arrays.asList("System font", "Pick a font file"), tap(row));
            assertEquals(ListView.INVALID_POSITION, checked());
            choose(1);
            ShadowActivity.IntentForResult started = shadowOf(activity).getNextStartedActivityForResult();
            assertNotNull("no picker opened", started);
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, started.intent.getAction());
            assertEquals(FontFilePreference.PICK, started.requestCode);
            assertFalse(CustomFont.systemPicked(activity));
        });
    }

    /** The system font needs no file, turns the switch on like a picked file, and is checked next time. */
    @Test public void theSystemFontNeedsNoFileAndTurnsTheSwitchOn() throws Exception {
        onRow((activity, row) -> {
            assertFalse(Settings.CUSTOM_FONT.savedValue());
            tap(row);
            choose(0);
            assertTrue(CustomFont.systemPicked(activity));
            assertNull("no file is needed", CustomFont.keptName(activity));
            assertNull("the system font opened a picker", shadowOf(activity).getNextStartedActivityForResult());
            assertTrue("the font just picked is the one people expect to see", Settings.CUSTOM_FONT.savedValue());
            assertEquals("System font picked. Restart Pinterest to see it.", ShadowToast.getTextOfLatestToast());
            assertEquals(SYSTEM_PICKED, row.getSummary());
            tap(row);
            assertEquals(0, checked());
        });
    }

    /** A kept file is checked, and the system font takes its place and owes a restart. */
    @Test public void theSystemFontReplacesAKeptFile() throws Exception {
        onRow((activity, row) -> {
            CustomFontForTests.keep(activity, CustomFontForTests.FONT + " kept");
            Settings.CUSTOM_FONT.save(true);
            assertEquals("A font file is picked. Tap to pick another.", row.getSummary());
            tap(row);
            assertEquals(1, checked());
            choose(0);
            assertTrue(CustomFont.systemPicked(activity));
            assertNull("the old file is still kept", CustomFont.keptName(activity));
            assertTrue(AbstractPreferenceFragment.restartPending.contains(FontFilePreference.FONT_FILE_CHANGE));
            assertEquals(SYSTEM_PICKED, row.getSummary());
        });
    }
}
