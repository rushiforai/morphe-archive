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

import app.hushpinterest.extension.pinterest.ui.SaveSound;
import app.hushpinterest.extension.shared.SettingsContextRule;

/** #48: how loud the sounds picked for Custom save sound play. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class SaveSoundVolumePreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String REST = ". How loud the sounds you pick play, as a share of your phone's media volume.";

    @After public void reset() {
        SaveSound.VOLUME.resetToDefault();
    }

    private interface Check {
        void run(SaveSoundVolumePreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new SaveSoundVolumePreference(controller.get()));
        }
    }

    @Test public void itStartsAtFullTheVolumeSoundsPlayedAtBefore() throws Exception {
        onRow(row -> {
            assertEquals("action_save_sound_volume", row.getKey());
            assertEquals("Save sound volume", row.getTitle());
            assertEquals("Full" + REST, row.getSummary());
            assertEquals(100, SaveSound.volume());
        });
    }

    @Test public void aChoiceIsSavedAndShown() throws Exception {
        onRow(row -> {
            row.choose("50");
            assertEquals(50, SaveSound.volume());
            assertEquals("Half" + REST, row.getSummary());
            row.choose("25");
            assertEquals("A quarter" + REST, row.getSummary());
        });
    }

    @Test public void aTapListsEveryVolumeLoudestFirstWithTheSavedOneChecked() throws Exception {
        onRow(row -> {
            row.choose("75");
            row.getOnPreferenceClickListener().onPreferenceClick(row);
            ShadowLooper.idleMainLooper();
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            ListAdapter adapter = dialog.getListView().getAdapter();
            List<String> shown = new ArrayList<>();
            for (int index = 0; index < adapter.getCount(); index++) shown.add(String.valueOf(adapter.getItem(index)));
            assertEquals(Arrays.asList("Full", "Three quarters", "Half", "A quarter"), shown);
            assertEquals(1, dialog.getListView().getCheckedItemPosition());
            dialog.dismiss();
        });
    }

    @Test public void aSavedValueItDoesNotOfferReadsAsFull() throws Exception {
        SaveSound.VOLUME.save("300");
        onRow(row -> {
            assertEquals(100, SaveSound.volume());
            assertEquals("Full" + REST, row.getSummary());
        });
    }
}
