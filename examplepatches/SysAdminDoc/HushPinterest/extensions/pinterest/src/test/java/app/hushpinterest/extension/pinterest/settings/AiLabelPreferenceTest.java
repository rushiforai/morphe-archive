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

import app.hushpinterest.extension.pinterest.ads.AiPins;
import app.hushpinterest.extension.shared.SettingsContextRule;

/** #48: the choice of what a pin page's AI label says. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class AiLabelPreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String REST = ". What a pin page shows for a pin Pinterest labels as made or changed with AI. "
            + "The change shows on the next pin you open.";

    @After public void reset() {
        AiPins.LABEL.resetToDefault();
    }

    private interface Check {
        void run(AiLabelPreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new AiLabelPreference(controller.get()));
        }
    }

    @Test public void itStartsOnPinterestsOwnLabel() throws Exception {
        onRow(row -> {
            assertEquals("AI label", row.getTitle());
            assertEquals("Pinterest's label" + REST, row.getSummary());
            assertEquals("", AiPins.LABEL.get());
        });
    }

    @Test public void aChoiceIsSavedAndShown() throws Exception {
        onRow(row -> {
            row.choose(AiPins.SHORT);
            assertEquals(AiPins.SHORT, AiPins.LABEL.get());
            assertEquals("AI" + REST, row.getSummary());
            row.choose(AiPins.NONE);
            assertEquals("No label" + REST, row.getSummary());
        });
    }

    @Test public void aTapListsEveryChoiceInOrder() throws Exception {
        onRow(row -> {
            row.getOnPreferenceClickListener().onPreferenceClick(row);
            ShadowLooper.idleMainLooper();
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            ListAdapter adapter = dialog.getListView().getAdapter();
            List<String> shown = new ArrayList<>();
            for (int index = 0; index < adapter.getCount(); index++) shown.add(String.valueOf(adapter.getItem(index)));
            assertEquals(Arrays.asList("Pinterest's label", "AI", "No label"), shown);
            dialog.dismiss();
        });
    }
}
