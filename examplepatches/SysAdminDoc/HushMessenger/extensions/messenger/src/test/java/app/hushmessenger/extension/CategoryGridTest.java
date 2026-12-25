package app.hushmessenger.extension;

import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** HushGram's grid switch: the main page's categories as tiles, two to a line, in place of a row each. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class CategoryGridTest {
    private static final String AS_GRID = "Show categories as a grid", AS_ROWS = "Show categories as rows";

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
    }

    @Test public void aTapSwapsTheRowsForTilesAndTheTilesOpenTheirPage() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            LinearLayout toggle = root.findViewWithTag("view_grid");
            assertSame("In the view card, after the list switch", root.findViewWithTag("view_toggle").getParent(), toggle.getParent());
            assertEquals(AS_GRID, CategoryRows.title(toggle).getText().toString());
            assertTrue(root.findViewWithTag("category_privacy").isShown());
            assertFalse(root.findViewWithTag(CategoryGrid.TILE + "privacy").isShown());

            toggle.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            LinearLayout privacy = root.findViewWithTag(CategoryGrid.TILE + "privacy");
            assertTrue(privacy.isShown());
            assertFalse("The rows give way to the tiles", root.findViewWithTag("category_privacy").isShown());
            assertTrue("The App group's own rows stay", root.findViewWithTag("app_lock").isShown());
            assertTrue(root.findViewWithTag(CategoryGrid.TILE + "pause").isShown());
            assertTrue("Its group's name stays over it", root.findViewWithTag("home_group_privacy").isShown());
            assertSame("Two to a line on a phone", privacy.getParent(), root.findViewWithTag(CategoryGrid.TILE + "tracking").getParent());
            assertEquals(2, ((LinearLayout) privacy.getParent()).getChildCount());
            assertEquals("Privacy", CategoryGrid.title(privacy).getText().toString());
            assertEquals(android.widget.Button.class.getName(), privacy.createAccessibilityNodeInfo().getClassName().toString());
            assertEquals(AS_ROWS, CategoryRows.title(toggle).getText().toString());
            assertEquals(AS_ROWS, toggle.getContentDescription().toString());
            assertTrue("Saved for next time", RuntimeEnvironment.getApplication().getSharedPreferences(SettingsActivity.SECTIONS_STORE, 0)
                .getBoolean(SettingsActivity.GRID_VIEW, false));

            privacy.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue("The tile opens its page", root.findViewWithTag("page_hero").isShown());
            assertFalse(root.findViewWithTag("home_groups").isShown());
        }
    }

    @Test public void theGridComesBackNextTimeAndWaitsWhileTheLongListShows() {
        RuntimeEnvironment.getApplication().getSharedPreferences(SettingsActivity.SECTIONS_STORE, 0).edit()
            .putBoolean(SettingsActivity.GRID_VIEW, true).commit();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertTrue(root.findViewWithTag(CategoryGrid.TILE + "privacy").isShown());
            assertFalse(root.findViewWithTag("category_privacy").isShown());
            root.findViewWithTag("view_toggle").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse("The long list has no categories to lay out", root.findViewWithTag(CategoryGrid.TILE + "privacy").isShown());
            assertEquals(View.GONE, root.findViewWithTag("view_grid").getVisibility());
            root.findViewWithTag("view_toggle").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(root.findViewWithTag(CategoryGrid.TILE + "privacy").isShown());
        }
    }
}
