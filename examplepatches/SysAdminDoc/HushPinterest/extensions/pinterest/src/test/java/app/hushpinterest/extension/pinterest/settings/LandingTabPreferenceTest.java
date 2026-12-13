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
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hushpinterest.extension.pinterest.ui.LandingTab;
import app.hushpinterest.extension.shared.SettingsContextRule;

/** Opening tab: the choice of the tab Pinterest opens on from its icon. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class LandingTabPreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String REST = ". The tab Pinterest opens on when you start it from its icon. Links, "
            + "notifications and screens you come back to still open where they lead.";

    @After public void reset() {
        LandingTab.TAB.resetToDefault();
    }

    private interface Check {
        void run(LandingTabPreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new LandingTabPreference(controller.get()));
        }
    }

    @Test public void itStartsOnPinterestsChoice() throws Exception {
        onRow(row -> {
            assertEquals("Opening tab", row.getTitle());
            assertEquals("Pinterest's choice" + REST, row.getSummary());
            assertEquals("", LandingTab.TAB.get());
        });
    }

    @Test public void aChoiceIsSavedAndShownByTheTabsOwnName() throws Exception {
        onRow(row -> {
            row.choose(LandingTab.SAVED);
            assertEquals("PROFILE", LandingTab.TAB.get());
            assertEquals("Saved" + REST, row.getSummary());
            row.choose(LandingTab.NOTIFICATIONS);
            assertEquals("Notifications" + REST, row.getSummary());
            row.choose("");
            assertEquals("Pinterest's choice" + REST, row.getSummary());
        });
    }

    @Test public void aTapListsEveryTabWithTheSavedOneChecked() throws Exception {
        onRow(row -> {
            row.choose(LandingTab.SEARCH);
            row.getOnPreferenceClickListener().onPreferenceClick(row);
            ShadowLooper.idleMainLooper();
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            ListView list = dialog.getListView();
            ListAdapter adapter = list.getAdapter();
            List<String> shown = new ArrayList<>();
            for (int index = 0; index < adapter.getCount(); index++) shown.add(String.valueOf(adapter.getItem(index)));
            assertEquals(Arrays.asList("Pinterest's choice", "Saved", "Search", "Notifications"), shown);
            assertEquals(2, list.getCheckedItemPosition());
            dialog.dismiss();
        });
    }
}
