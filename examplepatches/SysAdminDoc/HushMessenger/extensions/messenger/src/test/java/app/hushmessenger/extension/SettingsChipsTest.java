package app.hushmessenger.extension;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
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

/** HushGram's chips on a category's page: every category, the open one outlined, a tap switches pages in place. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class SettingsChipsTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
    }

    @Test public void aCategoryPageHasAChipForEveryCategoryWithTheOpenOneSelected() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            View strip = root.findViewWithTag(CategoryStrip.TAG);
            assertFalse("Not on the main page", strip.isShown());
            // The chips follow the main page's rows of categories, in the same order.
            List<String> rows = new ArrayList<>();
            ViewGroup groups = root.findViewWithTag("home_groups");
            collect(groups, "category_", rows);
            root.findViewWithTag("category_privacy").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(strip.isShown());
            List<String> chips = new ArrayList<>();
            collect((ViewGroup) strip, CategoryStrip.CHIP, chips);
            assertEquals(rows, chips);
            View privacy = root.findViewWithTag(CategoryStrip.CHIP + "privacy");
            assertTrue(privacy.isSelected());
            AccessibilityNodeInfo info = privacy.createAccessibilityNodeInfo();
            assertEquals(android.widget.Button.class.getName(), info.getClassName().toString());
            assertTrue(info.isSelected());
            SettingsUi ui = new SettingsUi(screen.get(), false);
            GradientDrawable open = (GradientDrawable) ((RippleDrawable) privacy.getBackground()).getDrawable(0);
            assertEquals(CategoryStrip.blend(ui.card, ui.accent), open.getColor().getDefaultColor());
            View tracking = root.findViewWithTag(CategoryStrip.CHIP + "tracking");
            assertFalse(tracking.isSelected());
            // A tap switches the page in place, and Back still goes to the main page.
            tracking.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals("Tracking", ((TextView) root.findViewWithTag("page_hero_title")).getText().toString().replaceAll("[^A-Za-z ]", ""));
            assertTrue(tracking.isSelected());
            assertFalse(privacy.isSelected());
            screen.get().onBackPressed();
            assertTrue(root.findViewWithTag("home_groups").isShown());
            assertFalse(strip.isShown());
        }
    }

    @Test public void theChipsStayAtTheTopOverAHairlineWhileThePageScrolls() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_privacy").performClick();
            View strip = root.findViewWithTag(CategoryStrip.TAG);
            View page = root.findViewWithTag("controls_page");
            assertFalse("Outside the page that scrolls", within(strip, page));
            SettingsUi ui = new SettingsUi(screen.get(), false);
            LayerDrawable surface = (LayerDrawable) strip.getBackground();
            assertEquals(ui.background, ((ColorDrawable) surface.getDrawable(0)).getColor());
            assertEquals(ui.divider, ((ColorDrawable) surface.getDrawable(1)).getColor());
        }
    }

    @Test public void aSearchHidesTheChips() {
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
