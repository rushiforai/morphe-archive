package app.hushmessenger.extension;

import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** HushGram's tabs on a category's page: every category by name, the open one over an accent bar, a tap switches pages. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class SettingsChipsTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
    }

    @Test public void aCategoryPageHasATabForEveryCategoryWithTheOpenOneSelected() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            View strip = root.findViewWithTag(CategoryStrip.TAG);
            assertFalse("Not on the main page", strip.isShown());
            // The tabs follow the main page's rows of categories, in the same order.
            List<String> rows = new ArrayList<>();
            ViewGroup groups = root.findViewWithTag("home_groups");
            collect(groups, "category_", rows);
            root.findViewWithTag("category_privacy").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(strip.isShown());
            List<String> chips = new ArrayList<>();
            collect((ViewGroup) strip, CategoryStrip.CHIP, chips);
            assertEquals(rows, chips);
            LinearLayout privacy = root.findViewWithTag(CategoryStrip.CHIP + "privacy");
            assertTrue(privacy.isSelected());
            AccessibilityNodeInfo info = privacy.createAccessibilityNodeInfo();
            assertEquals(android.widget.Button.class.getName(), info.getClassName().toString());
            assertTrue(info.isSelected());
            SettingsUi ui = new SettingsUi(screen.get(), false);
            // The open tab: its name medium in the title color over a 2 dp accent bar; the rest regular gray, with no bar.
            TextView openName = (TextView) privacy.getChildAt(0);
            assertEquals(ui.text, openName.getCurrentTextColor());
            assertEquals(15f, openName.getTextSize(), 0.01f);
            assertEquals(48, privacy.getMinimumHeight());
            assertEquals("48 dp wide at least, however short the name", 48, privacy.getMinimumWidth());
            LayerDrawable bar = (LayerDrawable) ((RippleDrawable) privacy.getBackground()).getDrawable(0);
            assertEquals(ui.accent, ((ColorDrawable) bar.getDrawable(0)).getColor());
            assertEquals(CategoryStrip.UNDERLINE_DP, bar.getLayerHeight(0));
            LinearLayout tracking = root.findViewWithTag(CategoryStrip.CHIP + "tracking");
            assertFalse(tracking.isSelected());
            assertEquals(ui.muted, ((TextView) tracking.getChildAt(0)).getCurrentTextColor());
            assertEquals("No bar under a closed tab", 1, ((RippleDrawable) tracking.getBackground()).getNumberOfLayers());
            assertNotEquals(Typeface.BOLD, ((TextView) tracking.getChildAt(0)).getTypeface().getStyle());
            // A tap switches the page in place, and Back still goes to the main page.
            tracking.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals("Tracking", ((TextView) root.findViewWithTag("page_name")).getText().toString().replaceAll("[^A-Za-z ]", ""));
            assertTrue(tracking.isSelected());
            assertFalse(privacy.isSelected());
            screen.get().onBackPressed();
            assertTrue(root.findViewWithTag("home_groups").isShown());
            assertFalse(strip.isShown());
        }
    }

    @Test public void theTabsStayAtTheTopOverAHairlineAndFadeAtTheEdges() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_privacy").performClick();
            HorizontalScrollView strip = root.findViewWithTag(CategoryStrip.TAG);
            View page = root.findViewWithTag("controls_page");
            assertFalse("Outside the page that scrolls", within(strip, page));
            assertTrue(strip.isHorizontalFadingEdgeEnabled());
            assertEquals(CategoryStrip.FADE_DP, strip.getHorizontalFadingEdgeLength());
            // The hairline runs under the tabs and the page tools that end them.
            View row = root.findViewWithTag("tabs_row");
            assertTrue(within(strip, row));
            assertTrue(within(root.findViewWithTag("page_tools"), row));
            SettingsUi ui = new SettingsUi(screen.get(), false);
            LayerDrawable surface = (LayerDrawable) row.getBackground();
            assertEquals(ui.background, ((ColorDrawable) surface.getDrawable(0)).getColor());
            assertEquals(ui.divider, ((ColorDrawable) surface.getDrawable(1)).getColor());
            // The tools are as tall as the row, so a filled one would cover the hairline under it (the emulator, 12-29).
            for (String tag : new String[] {"page_up", "page_down", "restart_icon"}) {
                android.graphics.drawable.Drawable resting = ((RippleDrawable) root.findViewWithTag(tag).getBackground()).getDrawable(0).getCurrent();
                assertEquals(tag + " is clear at rest", 0, ((android.graphics.drawable.GradientDrawable) resting).getColor().getDefaultColor());
            }
        }
    }

    @Test public void aSearchHidesTheTabs() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_privacy").performClick();
            ((EditText) root.findViewWithTag("find_control")).setText("read receipts");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse(root.findViewWithTag(CategoryStrip.TAG).isShown());
        }
    }

    private static void collect(ViewGroup parent, String prefix, List<String> out) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child.getTag() instanceof String && ((String) child.getTag()).startsWith(prefix)) {
                out.add(((String) child.getTag()).substring(prefix.length()));
            } else if (child instanceof ViewGroup) {
                collect((ViewGroup) child, prefix, out);
            }
        }
    }

    private static boolean within(View view, View parent) {
        for (android.view.ViewParent up = view.getParent(); up != null; up = up.getParent()) if (up == parent) return true;
        return false;
    }
}
