package app.hushmessenger.extension;

import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Search finds the main page's own rows by name and by the words people use for them: "coffee" finds Support. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class SettingsHomeSearchTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
    }

    @Test public void aSearchShowsTheMainPageRowsItFindsAndOnlyThose() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            EditText search = root.findViewWithTag("find_control");
            search.setText("coffee");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(root.findViewWithTag("support").isShown());
            assertFalse(root.findViewWithTag("report_problem").isShown());
            assertFalse("The view switches wait for the search to end", root.findViewWithTag("view_toggle").isShown());
            assertFalse(root.findViewWithTag("home_groups").isShown());
            assertNotEquals(new SettingsText(screen.get()).get("no_matches"), ((TextView) root.findViewWithTag("search_status")).getText().toString());

            search.setText("sign out");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(root.findViewWithTag("log_out").isShown());
            assertTrue("Under its group's name", root.findViewWithTag("home_group_app").isShown());
            assertFalse(root.findViewWithTag("app_lock").isShown());
            assertFalse("Categories show as their matching switches, not rows", root.findViewWithTag("category_pause").isShown());
            assertFalse(root.findViewWithTag("home_bottom").isShown());

            search.setText("");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            for (String tag : new String[] {"support", "report_problem", "view_toggle", "app_lock", "log_out", "category_privacy"})
                assertTrue(tag, root.findViewWithTag(tag).isShown());
        }
    }

    @Test public void aSearchOnACategoryPageFindsThemToo() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_privacy").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse(root.findViewWithTag("home_bottom").isShown());
            ((EditText) root.findViewWithTag("find_control")).setText("ko-fi");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(root.findViewWithTag("support").isShown());
        }
    }
}
