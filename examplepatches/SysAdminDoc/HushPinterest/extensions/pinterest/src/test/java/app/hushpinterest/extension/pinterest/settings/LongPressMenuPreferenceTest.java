/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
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

import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.Setting;

/** #69: the choice of long-press menu, which used to be a switch for the list. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class LongPressMenuPreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After public void reset() {
        LongPressMenuSetting.PICKED.resetToDefault();
    }

    @Test public void itStartsAtPinterestsChoiceAndListsAllThree() {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            LongPressMenuPreference row = new LongPressMenuPreference(controller.get());
            assertEquals("Long-press menu", String.valueOf(row.getTitle()));
            assertEquals("Pinterest's choice", summaryStart(row));
            List<String> names = Arrays.asList("Pinterest's choice", "Round menu", "List of buttons");
            assertEquals(names, shown(row, 0));
            row.choose(LongPressMenuSetting.ROUND);
            assertEquals(LongPressMenuSetting.ROUND, LongPressMenuSetting.PICKED.get());
            assertEquals("Round menu", summaryStart(row));
            assertEquals(names, shown(row, 1));
            row.choose(LongPressMenuSetting.LIST);
            assertEquals("List of buttons", summaryStart(row));
            assertEquals(names, shown(row, 2));
        }
    }

    /** What the switch saved reads as the choice it meant, and is a choice in the store from then on. */
    @Test public void whatTheOldSwitchSavedStillCounts() {
        LongPressMenuSetting menu = LongPressMenuSetting.PICKED;
        assertEquals("the switch's own key", "hushpinterest_long_press_list", menu.key);
        SharedPreferences store = Setting.preferences.preferences;
        store.edit().putBoolean(menu.key, true).commit();
        menu.load();
        assertEquals(LongPressMenuSetting.LIST, menu.savedValue());
        assertEquals(LongPressMenuSetting.LIST, menu.persistedValue());
        assertEquals(LongPressMenuSetting.LIST, store.getString(menu.key, null));
        store.edit().putBoolean(menu.key, false).commit();
        menu.load();
        assertEquals(LongPressMenuSetting.OWN, menu.savedValue());
        assertEquals(LongPressMenuSetting.OWN, menu.persistedValue());
        assertFalse(store.contains(menu.key));
        store.edit().putString(menu.key, LongPressMenuSetting.ROUND).commit();
        menu.load();
        assertEquals(LongPressMenuSetting.ROUND, menu.savedValue());
    }

    private static String summaryStart(LongPressMenuPreference row) {
        String summary = String.valueOf(row.getSummary());
        return summary.substring(0, summary.indexOf(". "));
    }

    /** Opens the row's choice, checks which one is ticked, and returns what it lists. */
    private static List<String> shown(LongPressMenuPreference row, int checked) {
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
