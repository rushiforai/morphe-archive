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

import app.hushpinterest.extension.pinterest.ui.BoardTabCovers;
import app.hushpinterest.extension.shared.SettingsContextRule;

/** #67: how dark Pinterest's shade over a board tab's picture is. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class BoardCoverDimmingPreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String REST = ". How dark the shade over the picture at the top of a board tab on Home is. "
            + "The change shows the next time the tab opens.";

    @After public void reset() {
        BoardTabCovers.DIMMING.resetToDefault();
    }

    private interface Check {
        void run(BoardCoverDimmingPreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new BoardCoverDimmingPreference(controller.get()));
        }
    }

    @Test public void itStartsOnPinterestsShade() throws Exception {
        onRow(row -> {
            assertEquals("Board cover dimming", row.getTitle());
            assertEquals("Pinterest's shade" + REST, row.getSummary());
            assertEquals("", BoardTabCovers.DIMMING.get());
        });
    }

    @Test public void aChoiceIsSavedAndShown() throws Exception {
        onRow(row -> {
            row.choose(BoardTabCovers.LIGHT);
            assertEquals(BoardTabCovers.LIGHT, BoardTabCovers.DIMMING.get());
            assertEquals("Light shade" + REST, row.getSummary());
            row.choose(BoardTabCovers.NONE);
            assertEquals("No shade" + REST, row.getSummary());
            row.choose("");
            assertEquals("Pinterest's shade" + REST, row.getSummary());
        });
    }

    @Test public void aTapListsEveryChoiceInOrderAndSavesThePick() throws Exception {
        onRow(row -> {
            row.choose(BoardTabCovers.NONE);
            row.getOnPreferenceClickListener().onPreferenceClick(row);
            ShadowLooper.idleMainLooper();
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            ListAdapter adapter = dialog.getListView().getAdapter();
            List<String> shown = new ArrayList<>();
            for (int index = 0; index < adapter.getCount(); index++) shown.add(String.valueOf(adapter.getItem(index)));
            assertEquals(Arrays.asList("Pinterest's shade", "Light shade", "No shade"), shown);
            assertEquals("the saved choice is checked", 2, dialog.getListView().getCheckedItemPosition());
            dialog.getListView().performItemClick(dialog.getListView().getChildAt(1), 1, 1);
            ShadowLooper.idleMainLooper();
            assertEquals(BoardTabCovers.LIGHT, BoardTabCovers.DIMMING.get());
        });
    }
}
