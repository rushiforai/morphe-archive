package app.hushmessenger.extension;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

/** HushGram's Reset to defaults at the end of a category's page: its switches off at once, with Undo. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class PageResetTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
    }

    @Test public void resetTurnsOffThisPagesSwitchesOnlyAndUndoBringsThemBack() {
        Settings.preferences.edit().putBoolean("hide_read_receipts", true).putBoolean(Settings.HIDE_DELIVERED, true)
            .putBoolean("appear_offline", true).putBoolean("typing", true).putBoolean("meta_ai", true).commit();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            Button reset = root.findViewWithTag("page_reset_privacy");
            assertFalse("Not on the main page", reset.isShown());
            root.findViewWithTag("category_privacy").performClick();
            assertTrue(reset.isShown());
            assertEquals("Reset to defaults", reset.getText().toString());
            assertNull("App pages have none", root.findViewWithTag("page_reset_appearance"));
            reset.performClick();
            for (String key : new String[] {"hide_read_receipts", Settings.HIDE_DELIVERED, "appear_offline"}) {
                assertFalse(key, Settings.preferences.getBoolean(key, true));
                assertFalse(key, ((Switch) root.findViewWithTag(key)).isChecked());
            }
            assertTrue("Another page's switch stays", Settings.preferences.getBoolean("typing", false));
            assertTrue(Settings.preferences.getBoolean("meta_ai", false));
            Button undo = root.findViewWithTag("undo");
            assertTrue(undo.isShown());
            assertEquals("Undo reset", undo.getText().toString());
            undo.performClick();
            for (String key : new String[] {"hide_read_receipts", Settings.HIDE_DELIVERED, "appear_offline"}) {
                assertTrue(key, Settings.preferences.getBoolean(key, false));
                assertTrue(key, ((Switch) root.findViewWithTag(key)).isChecked());
            }
            // Switches that were off stay off after Undo.
            assertFalse(Settings.preferences.getBoolean("anonymous_stories", false));
        }
    }

    @Test public void aPageAlreadyAtItsDefaultsSaysSoAndOffersNoUndo() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_privacy").performClick();
            root.findViewWithTag("page_reset_privacy").performClick();
            assertEquals("This page is already at its defaults.", ShadowToast.getTextOfLatestToast());
            assertFalse(root.findViewWithTag("undo").isShown());
        }
    }

    @Test public void resetHidesInTheLongListAndInSearch() {
        OpenSections.all();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertTrue(root.findViewWithTag("hide_read_receipts").isShown());
            assertFalse(root.findViewWithTag("page_reset_privacy").isShown());
            ((EditText) root.findViewWithTag("find_control")).setText("read receipts");
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertFalse(root.findViewWithTag("page_reset_privacy").isShown());
        }
    }
}
