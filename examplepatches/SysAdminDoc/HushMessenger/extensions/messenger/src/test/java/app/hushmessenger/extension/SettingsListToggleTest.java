package app.hushmessenger.extension;

import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** HushGram's list switch: every category's settings on the main page under their names, or a row for each category. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class SettingsListToggleTest {
    private static final String AS_LIST = "Show all settings as a list", BY_CATEGORY = "Show settings by category";
    private static final List<String> APP_SECTIONS = List.of("pause", "quick_access", "appearance", "about", "choices", "usage");

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        // The main page's rows of categories.
        OpenSections.only();
    }

    @Test public void theSwitchIsACategoryRowInItsOwnCardAfterReportAProblem() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            LinearLayout toggle = root.findViewWithTag("view_toggle");
            ViewGroup card = (ViewGroup) toggle.getParent();
            ViewGroup bottom = root.findViewWithTag("home_bottom");
            assertSame(bottom, card.getParent());
            assertEquals(1, bottom.indexOfChild(card));
            assertSame("Report a problem's card comes first", bottom.getChildAt(0), root.findViewWithTag("report_problem").getParent());
            assertEquals("Its tile and title, no chevron: the tap acts here and opens nothing", 2, toggle.getChildCount());
            assertEquals(CategoryRows.ROW_DP, toggle.getMinimumHeight());
            assertEquals(AS_LIST, label(toggle));
            assertEquals(AS_LIST, toggle.getContentDescription().toString());
            assertEquals(android.widget.Button.class.getName(), toggle.createAccessibilityNodeInfo().getClassName().toString());
        }
    }

    @Test public void aTapListsEveryCategorysSettingsAndASecondGoesBackToTheCategories() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            LinearLayout toggle = root.findViewWithTag("view_toggle");
            Set<String> ids = sections();
            for (String id : ids) assertFalse(id, shown(root, id));
            assertTrue(root.findViewWithTag("category_privacy").isShown());
            toggle.performClick();
            for (String id : ids) {
                assertTrue(id, shown(root, id));
                assertEquals(id + " carries its name in the list", View.VISIBLE, root.findViewWithTag("section_" + id).getVisibility());
            }
            assertFalse("The list has no rows for the categories", root.findViewWithTag("category_privacy").isShown());
            assertTrue("The App group's own rows stay", root.findViewWithTag("app_lock").isShown());
            assertFalse("A group left with no rows goes, name and all", root.findViewWithTag("home_group_privacy").isShown());
            assertEquals(BY_CATEGORY, label(toggle));
            assertEquals(BY_CATEGORY, toggle.getContentDescription().toString());
            assertTrue("Saved, so the list comes back next time", saved());
            // The way back to the categories sits right under Search, not past the whole list.
            View searchRow = (View) root.findViewWithTag("find_control").getParent();
            ViewGroup content = (ViewGroup) searchRow.getParent();
            ViewGroup card = (ViewGroup) toggle.getParent();
            assertSame(content, card.getParent());
            assertEquals(content.indexOfChild(root.findViewWithTag("find_drawer_icon")) + 1, content.indexOfChild(card));
            toggle.performClick();
            for (String id : ids) assertFalse(id, shown(root, id));
            assertTrue(root.findViewWithTag("category_privacy").isShown());
            assertEquals(AS_LIST, label(toggle));
            assertFalse(saved());
            assertSame("Back after Report a problem", root.findViewWithTag("home_bottom"), card.getParent());
        }
    }

    @Test public void theListComesBackNextTime() {
        OpenSections.all();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            for (String id : sections()) assertTrue(id, shown(root, id));
            assertEquals(BY_CATEGORY, label(root.findViewWithTag("view_toggle")));
            assertFalse(root.findViewWithTag("category_privacy").isShown());
        }
    }

    @Test public void aSearchShowsItsMatchesFromEitherViewAndClearingItGoesBackToTheSavedOne() {
        for (boolean list : new boolean[] {false, true}) {
            OpenSections.list(list);
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = screen.get().getWindow().getDecorView();
                LinearLayout toggle = root.findViewWithTag("view_toggle");
                EditText search = root.findViewWithTag("find_control");
                search.setText("Stickers");
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                assertFalse("The switch waits for the search to end", toggle.isShown());
                assertTrue(shown(root, "stickers"));
                assertTrue(root.findViewWithTag("section_stickers").isShown());
                assertEquals("A search's matches never change the saved view", list, saved());
                search.setText("");
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                assertTrue(toggle.isShown());
                for (String id : sections()) assertEquals("Back to the saved view: " + id, list, shown(root, id));
                assertEquals(list ? BY_CATEGORY : AS_LIST, label(toggle));
            }
        }
    }

    private static Set<String> sections() {
        Set<String> ids = new LinkedHashSet<>();
        for (String[] spec : SettingsActivity.CONTROLS) if (Settings.installed.contains(spec[0])) ids.add(spec[3]);
        assertFalse(ids.isEmpty());
        ids.addAll(APP_SECTIONS);
        return ids;
    }

    /** Whether [id]'s settings are on show; its group holds its name and its card. */
    private static boolean shown(View root, String id) {
        return ((View) root.findViewWithTag("section_" + id).getParent()).getVisibility() == View.VISIBLE;
    }

    private static String label(LinearLayout toggle) { return CategoryRows.title(toggle).getText().toString(); }

    private static boolean saved() {
        return RuntimeEnvironment.getApplication().getSharedPreferences(SettingsActivity.SECTIONS_STORE, 0).getBoolean(SettingsActivity.LIST_VIEW, false);
    }
}
