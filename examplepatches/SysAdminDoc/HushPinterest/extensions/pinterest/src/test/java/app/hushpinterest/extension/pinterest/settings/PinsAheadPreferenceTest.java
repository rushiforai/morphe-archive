/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.ListAdapter;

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
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hushpinterest.extension.pinterest.ui.LoadAhead;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/** #67: how many pins on each side Load pins ahead keeps ready. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class PinsAheadPreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String REST = ". More means quicker swipes and more memory and data while a pin is open.";

    @After public void reset() {
        LoadAhead.PINS_AHEAD.resetToDefault();
        PauseForTests.resume();
    }

    private interface Check {
        void run(PinsAheadPreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new PinsAheadPreference(controller.get()));
        }
    }

    @Test public void itStartsOnTwo() throws Exception {
        onRow(row -> {
            assertEquals("Pins loaded ahead", row.getTitle());
            assertEquals("2 pins on each side" + REST, row.getSummary());
            assertEquals("2", LoadAhead.PINS_AHEAD.get());
        });
    }

    @Test public void aChoiceIsSavedAndShown() throws Exception {
        onRow(row -> {
            row.choose("5");
            assertEquals("5", LoadAhead.PINS_AHEAD.get());
            assertEquals(5, LoadAhead.chosen());
            assertEquals("5 pins on each side" + REST, row.getSummary());
            row.choose("3");
            assertEquals("3 pins on each side" + REST, row.getSummary());
        });
    }

    @Test public void aTapListsEveryChoiceInOrderWithTheSavedOneChecked() throws Exception {
        onRow(row -> {
            row.choose("3");
            row.getOnPreferenceClickListener().onPreferenceClick(row);
            ShadowLooper.idleMainLooper();
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            ListAdapter adapter = dialog.getListView().getAdapter();
            List<String> shown = new ArrayList<>();
            for (int index = 0; index < adapter.getCount(); index++) shown.add(String.valueOf(adapter.getItem(index)));
            assertEquals(Arrays.asList("2 pins on each side", "3 pins on each side", "5 pins on each side"), shown);
            assertEquals(1, dialog.getListView().getCheckedItemPosition());
            dialog.dismiss();
        });
    }

    @Test public void pausedStillShowsSavedChoice() throws Exception {
        onRow(row -> {
            row.choose("5");
            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            assertEquals("5 pins on each side" + REST, row.getSummary());
            row.getOnPreferenceClickListener().onPreferenceClick(row);
            ShadowLooper.idleMainLooper();
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            assertEquals(2, dialog.getListView().getCheckedItemPosition());
            dialog.dismiss();
        });
    }
}
