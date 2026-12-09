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

import app.hushpinterest.extension.pinterest.ui.BoardSheet;
import app.hushpinterest.extension.shared.SettingsContextRule;

/** #33: the choice of how far Expand board list opens the Save to sheet. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class BoardSheetSizePreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String REST = ". How far Expand board list opens the sheet when you save a pin. Fit your boards "
            + "stops under your last board, or at the top of the screen when they don't all fit.";

    @After public void reset() {
        BoardSheet.SIZE.resetToDefault();
    }

    private interface Check {
        void run(BoardSheetSizePreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new BoardSheetSizePreference(controller.get()));
        }
    }

    @Test public void itStartsAtFullScreenTheSwitchsOldHeight() throws Exception {
        onRow(row -> {
            assertEquals("Board list height", row.getTitle());
            assertEquals("Full screen" + REST, row.getSummary());
            assertEquals(BoardSheet.FULL, BoardSheet.SIZE.get());
        });
    }

    @Test public void aChoiceIsSavedAndShown() throws Exception {
        onRow(row -> {
            row.choose(BoardSheet.FIT);
            assertEquals(BoardSheet.FIT, BoardSheet.SIZE.get());
            assertEquals("Fit your boards" + REST, row.getSummary());
        });
    }

    @Test public void aTapListsEverySizeShortestFirstWithTheSavedOneChecked() throws Exception {
        onRow(row -> {
            row.choose(BoardSheet.FIT);
            assertEquals(Arrays.asList("Pinterest's own height", "Fit your boards", "Full screen"), shown(row, 1));
            row.choose(BoardSheet.OWN);
            assertEquals(Arrays.asList("Pinterest's own height", "Fit your boards", "Full screen"), shown(row, 0));
        });
    }

    @Test public void pinterestsOwnHeightIsSavedAndShown() throws Exception {
        onRow(row -> {
            row.choose(BoardSheet.OWN);
            assertEquals(BoardSheet.OWN, BoardSheet.size());
            assertEquals("Pinterest's own height" + REST, row.getSummary());
        });
    }

    /** Opens the row's choice, checks which one is ticked, and returns what it lists. */
    private static List<String> shown(BoardSheetSizePreference row, int checked) {
        row.getOnPreferenceClickListener().onPreferenceClick(row);
        ShadowLooper.idleMainLooper();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        ListAdapter adapter = dialog.getListView().getAdapter();
        List<String> shown = new ArrayList<>();
        for (int index = 0; index < adapter.getCount(); index++) shown.add(String.valueOf(adapter.getItem(index)));
        assertEquals(checked, dialog.getListView().getCheckedItemPosition());
        dialog.dismiss();
        return shown;
    }
}
