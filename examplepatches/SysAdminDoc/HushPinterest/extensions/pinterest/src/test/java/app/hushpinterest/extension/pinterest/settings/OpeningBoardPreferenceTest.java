/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.WindowManager;
import android.widget.EditText;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import app.hushpinterest.extension.pinterest.ui.OpeningBoard;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.SettingsContextRule;

/** #67: the board tab Home opens on, typed by name. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class OpeningBoardPreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String NONE = "All, as Pinterest opens Home. Type a board's name to open Home on its tab "
            + "when you start Pinterest from its icon.";

    @After public void reset() {
        OpeningBoard.BOARD.resetToDefault();
        if (OpeningBoardPreference.typing != null) OpeningBoardPreference.typing.dismiss();
        OpeningBoardPreference.typing = null;
    }

    private interface Check {
        void run(OpeningBoardPreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            check.run(new OpeningBoardPreference(controller.get()));
        }
    }

    private static String named(String board) {
        return L10n.isolate(board) + ". Home opens on this board's tab when you start Pinterest from its icon and "
                + "the opening tab is Home. Clear the name for All.";
    }

    private static AlertDialog tap(OpeningBoardPreference row) {
        row.getOnPreferenceClickListener().onPreferenceClick(row);
        ShadowLooper.idleMainLooper();
        assertNotNull("no name box opened", OpeningBoardPreference.typing);
        return OpeningBoardPreference.typing;
    }

    @Test public void itStartsOnAll() throws Exception {
        onRow(row -> {
            assertEquals("action_opening_board", row.getKey());
            assertEquals("Opening board", row.getTitle());
            assertEquals(NONE, row.getSummary());
            assertEquals("", OpeningBoard.BOARD.get());
        });
    }

    @Test public void aNameTypedIsSavedTrimmedAndShown() throws Exception {
        onRow(row -> {
            AlertDialog dialog = tap(row);
            assertEquals("the keyboard pushes the box up, not over it", WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE,
                    dialog.getWindow().getAttributes().softInputMode & WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST);
            EditText field = dialog.findViewById(android.R.id.edit);
            assertEquals("", field.getText().toString());
            field.setText("  Recipes ");
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals("Recipes", OpeningBoard.BOARD.savedValue());
            assertEquals(named("Recipes"), row.getSummary());
        });
    }

    @Test public void theBoxShowsTheSavedNameAndAnEmptyOneGoesBackToAll() throws Exception {
        OpeningBoard.BOARD.save("Travel");
        onRow(row -> {
            assertEquals(named("Travel"), row.getSummary());
            AlertDialog dialog = tap(row);
            EditText field = dialog.findViewById(android.R.id.edit);
            assertEquals("Travel", field.getText().toString());
            field.setText("   ");
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals("", OpeningBoard.BOARD.savedValue());
            assertEquals(NONE, row.getSummary());
        });
    }

    @Test public void cancelKeepsTheSavedName() throws Exception {
        OpeningBoard.BOARD.save("Travel");
        onRow(row -> {
            AlertDialog dialog = tap(row);
            ((EditText) dialog.findViewById(android.R.id.edit)).setText("Recipes");
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals("Travel", OpeningBoard.BOARD.savedValue());
        });
    }
}
