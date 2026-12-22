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

import app.hushpinterest.extension.pinterest.ui.PostedDate;
import app.hushpinterest.extension.shared.SettingsContextRule;

/** #55: whether Show image size gives the width and height, the file size or both. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class ImageSizeShowsPreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String REST = ". The file size is for the copy Pinterest sends the app, which can be smaller "
            + "than the original upload. HushPinterest asks Pinterest's image server for it once per pin.";

    @After public void reset() {
        PostedDate.SIZE_SHOWS.resetToDefault();
    }

    private interface Check {
        void run(ImageSizeShowsPreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new ImageSizeShowsPreference(controller.get()));
        }
    }

    @Test public void itStartsOnWidthAndHeight() throws Exception {
        onRow(row -> {
            assertEquals("Image size shows", row.getTitle());
            assertEquals("Width and height" + REST, row.getSummary());
            assertEquals("", PostedDate.SIZE_SHOWS.get());
        });
    }

    @Test public void aChoiceIsSavedAndShown() throws Exception {
        onRow(row -> {
            row.choose(PostedDate.FILE_SIZE);
            assertEquals(PostedDate.FILE_SIZE, PostedDate.SIZE_SHOWS.get());
            assertEquals("File size" + REST, row.getSummary());
            row.choose(PostedDate.BOTH);
            assertEquals("Width, height and file size" + REST, row.getSummary());
            row.choose(PostedDate.ORIGINAL);
            assertEquals(PostedDate.ORIGINAL, PostedDate.SIZE_SHOWS.get());
            assertEquals("The original a download saves. HushPinterest reads the start of the file a download would "
                    + "save, the original when Pinterest's image server has it, once per pin.", row.getSummary());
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
            assertEquals(Arrays.asList("Width and height", "File size", "Width, height and file size",
                    "The original a download saves"), shown);
            dialog.dismiss();
        });
    }
}
