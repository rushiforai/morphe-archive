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

import static app.hushpinterest.extension.pinterest.settings.SaveButtonColorSetting.NAV_BADGE_COLOR;
import static app.hushpinterest.extension.pinterest.settings.SaveButtonColorSetting.SAVE_BUTTON_COLOR;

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
import org.robolectric.shadows.ShadowToast;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/** The Notifications dot color (#48): its own saved color, and the Interface page row that edits it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class NavBadgeColorPreferenceTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After
    public void restore() {
        PauseForTests.resume();
        NAV_BADGE_COLOR.resetToDefault();
        SAVE_BUTTON_COLOR.resetToDefault();
        NavBadgeColorPreference.shown = null;
    }

    @Test
    public void theDotsColorIsItsOwnAndAPauseReadsAsPinterestsRed() {
        NAV_BADGE_COLOR.save("36f");
        assertEquals("#3366FF", NAV_BADGE_COLOR.savedValue());
        assertEquals("the Save button keeps its own color", "", SAVE_BUTTON_COLOR.savedValue());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals("", NAV_BADGE_COLOR.get());
        assertEquals("#3366FF", NAV_BADGE_COLOR.savedValue());
    }

    private interface Check {
        void run(Activity activity, NavBadgeColorPreference row) throws Exception;
    }

    private static void onRow(Check check) throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            check.run(activity, new NavBadgeColorPreference(activity));
        }
    }

    private static AlertDialog tap(NavBadgeColorPreference row) {
        row.getOnPreferenceClickListener().onPreferenceClick(row);
        ShadowLooper.idleMainLooper();
        assertNotNull("no dialog opened", NavBadgeColorPreference.shown);
        return NavBadgeColorPreference.shown;
    }

    @Test
    public void aColorTypedIsSavedAndTheRowSaysIt() throws Exception {
        onRow((activity, row) -> {
            assertEquals("action_nav_badge_color", row.getKey());
            assertEquals("Notifications dot color", row.getTitle());
            assertEquals("Paints the dot on Notifications in a color you pick. It's Pinterest's red for now.",
                    row.getSummary());
            AlertDialog dialog = tap(row);
            assertEquals("the keyboard pushes the box up, not over it", WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE,
                    dialog.getWindow().getAttributes().softInputMode & WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST);
            assertFalse("Clear shows with nothing to clear", dialog.getButton(AlertDialog.BUTTON_NEUTRAL).isShown());
            EditText field = dialog.findViewById(android.R.id.edit);
            field.setText("#36f");
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals("#3366FF", NAV_BADGE_COLOR.savedValue());
            assertEquals("The Notifications dot turns " + L10n.isolate("#3366FF") + ".", ShadowToast.getTextOfLatestToast());
            assertEquals("Painting the Notifications dot " + L10n.isolate("#3366FF") + ". Tap to change it.", row.getSummary());
        });
    }

    @Test
    public void somethingThatIsntAColorChangesNothingAndSaysSo() throws Exception {
        NAV_BADGE_COLOR.save("#3366FF");
        onRow((activity, row) -> {
            AlertDialog dialog = tap(row);
            EditText field = dialog.findViewById(android.R.id.edit);
            assertEquals("#3366FF", field.getText().toString());
            field.setText("blue");
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals("#3366FF", NAV_BADGE_COLOR.savedValue());
            assertEquals("Not a hex color, so nothing changed. Try one like #3366FF.",
                    ShadowToast.getTextOfLatestToast());
        });
    }

    @Test
    public void clearGoesBackToPinterestsRed() throws Exception {
        NAV_BADGE_COLOR.save("#3366FF");
        onRow((activity, row) -> {
            AlertDialog dialog = tap(row);
            assertTrue(dialog.getButton(AlertDialog.BUTTON_NEUTRAL).isShown());
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals("", NAV_BADGE_COLOR.savedValue());
            assertEquals("The Notifications dot goes back to Pinterest's red.", ShadowToast.getTextOfLatestToast());
            assertNull(NavBadgeColorPreference.shown);
        });
    }
}
