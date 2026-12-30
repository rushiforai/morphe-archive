package app.hushmessenger.extension;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

/** HushGram's green restart button under the list, the search field and Undo, all on the 16 dp line. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SettingsRestartBarTest {
    private static final int WIDTH = 411, HEIGHT = 914;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        // Messenger asked for the Meta AI tab before settings opened, and the switch was off.
        Settings.metaAiTab = false;
    }

    @After public void forgetHeldAnswer() { Settings.metaAiTab = null; }

    @Test public void theBarSitsUnderTheListOnBothPagesOnTheSixteenDpLine() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            View bar = root.findViewWithTag("restart_row");
            assertEquals("Off until a change waits on a restart", View.GONE, bar.getVisibility());
            // No standing "restart to apply" line either: the list is all there is on the page, the main one or a category's.
            ViewGroup controls = root.findViewWithTag("controls_page");
            assertEquals("home: nothing under the list", 1, controls.getChildCount());
            root.findViewWithTag("category_navigation").performClick();
            assertEquals("navigation: nothing under the list", 1, controls.getChildCount());
            root.findViewWithTag("back").performClick();
            ((Switch) root.findViewWithTag("meta_ai")).performClick();
            lay(root);
            // The main page, then a category's page.
            for (String page : new String[] {"home", "navigation"}) {
                if (!"home".equals(page)) root.findViewWithTag("category_" + page).performClick();
                lay(root);
                assertTrue(page, bar.isShown());
                ViewGroup parent = (ViewGroup) bar.getParent();
                View list = root.findViewWithTag("controls_page");
                assertSame(page + ": under the list, not a row in it", list.getParent(), parent);
                assertEquals(page + ": last on the screen", parent.getChildCount() - 1, parent.indexOfChild(bar));
                assertTrue(page + ": below the page", top(bar) >= top(list) + list.getHeight() + 8);
                assertEquals(page, SettingsUi.CARD_SIDE, left(bar));
                assertEquals(page, WIDTH - SettingsUi.CARD_SIDE, left(bar) + bar.getWidth());
                assertTrue(page + ": at least 56 dp", bar.getHeight() >= 56);
                assertTrue(page + ": 8 dp clear of the window's bottom", top(bar) + bar.getHeight() <= HEIGHT - 8);
            }
        }
    }

    @Test public void theWholeBarIsOneGreenButtonThatRestartsOntoThisPage() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            ((Switch) root.findViewWithTag("meta_ai")).performClick();
            View bar = root.findViewWithTag("restart_row");
            assertTrue(bar.isClickable());
            assertTrue(bar.isFocusable());
            assertEquals(56, bar.getMinimumHeight());
            assertEquals(android.widget.Button.class.getName(), bar.createAccessibilityNodeInfo().getClassName().toString());
            assertEquals("Said with how many changes wait", "Tap to apply changes. 1 change waits for a restart",
                bar.getContentDescription().toString());
            TextView label = root.findViewWithTag("restart_now");
            assertEquals("Tap to apply changes", label.getText().toString());
            assertEquals(15f, label.getTextSize(), 0.01f);
            assertEquals(Color.WHITE, label.getCurrentTextColor());
            assertTrue("Bold", label.getTypeface().isBold());
            assertEquals(Gravity.CENTER, label.getGravity() & Gravity.CENTER);
            Drawable tile = label.getCompoundDrawablesRelative()[0], chevron = label.getCompoundDrawablesRelative()[2];
            assertNotNull("The restart glyph's tile leads", tile);
            assertNotNull("and a chevron ends it", chevron);
            assertEquals(30, tile.getBounds().width());
            assertEquals("As wide as the tile, so the words sit in the middle", tile.getBounds().width(), chevron.getBounds().width());
            assertFalse("The bar takes the tap, not its label", label.isClickable());
            assertFalse(label.isFocusable());
            bar.performClick();
            Intent restart = Shadows.shadowOf(screen.get()).getNextStartedActivity();
            assertEquals(RestartActivity.class.getName(), restart.getComponent().getClassName());
            assertEquals("home", restart.getStringExtra(SettingsReopen.EXTRA));
            root.findViewWithTag("category_navigation").performClick();
            bar.performClick();
            assertEquals("navigation", Shadows.shadowOf(screen.get()).getNextStartedActivity().getStringExtra(SettingsReopen.EXTRA));
        }
    }

    /** HushGram's RESTART_GREEN in every look, 14 dp corners and raised 6 dp; white on it reads at 4.5:1 or better. */
    @Test @Config(qualifiers = "w411dp-h914dp-xhdpi")
    public void theBarIsMaterialGreenInEveryLook() {
        for (boolean light : new boolean[] {false, true}) {
            Settings.preferences.edit().clear().putBoolean("light", light).commit();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = screen.get().getWindow().getDecorView();
                SettingsUi ui = new SettingsUi(screen.get(), light);
                ((Switch) root.findViewWithTag("meta_ai")).performClick();
                View bar = lay(root).findViewWithTag("restart_row");
                GradientDrawable surface = (GradientDrawable) ((RippleDrawable) bar.getBackground()).getDrawable(0);
                assertEquals(ui.dp(14), surface.getCornerRadius(), 0f);
                assertEquals(0xff2e7d32, surface.getColor().getDefaultColor());
                assertEquals(ui.dp(6), bar.getElevation(), 0f);
                Bitmap pixels = draw(bar);
                String look = light ? "light" : "dark";
                assertEquals(look, Integer.toHexString(0xff2e7d32), Integer.toHexString(pixels.getPixel(ui.dp(8), pixels.getHeight() / 2)));
                assertTrue(look + ": white on the green", contrast(Color.WHITE, 0xff2e7d32) >= 4.5);
                assertTrue(look + ": the green on the page", contrast(0xff2e7d32, ui.background) >= 3);
            }
        }
    }

    /** The words sit in the middle of the bar: as much room on each side, whatever the language. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theWordsSitInTheMiddleOfTheBar() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            ((Switch) root.findViewWithTag("meta_ai")).performClick();
            lay(root);
            TextView label = root.findViewWithTag("restart_now");
            View bar = root.findViewWithTag("restart_row");
            // The words' line starts after the label's padding and the tile it leads with.
            float width = label.getLayout().getLineWidth(0);
            float start = label.getLeft() + label.getCompoundPaddingLeft() + label.getLayout().getLineLeft(0);
            float middle = start + width / 2f;
            assertEquals(bar.getWidth() / 2f, middle, 2f);
        }
    }

    @Test public void theSearchButtonOpensHushGramsTwelveDpFieldOnTheLine() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = lay(screen.get().getWindow().getDecorView());
            EditText search = root.findViewWithTag("find_control");
            assertFalse("Folded behind the bar's button", search.isShown());
            root.findViewWithTag("search_button").performClick();
            lay(root);
            assertTrue(search.isShown());
            assertEquals(SettingsUi.CARD_SIDE, left(search));
            assertTrue(search.getHeight() >= 48);
            Drawable states = ((RippleDrawable) search.getBackground()).getDrawable(0);
            assertEquals(12f, ((GradientDrawable) states.getCurrent()).getCornerRadius(), 0f);
            View header = root.findViewWithTag(SettingsHeader.NAME);
            assertTrue("The search comes right under the header", top(search) > top(header));
            assertTrue("and before the groups of categories", top(root.findViewWithTag("home_groups")) > top(search));
        }
    }

    @Test public void undoSitsOnTheSameLine() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().offerUndo("x", () -> { });
            View undo = lay(screen.get().getWindow().getDecorView()).findViewWithTag("undo");
            assertTrue(undo.isShown());
            assertEquals(SettingsUi.CARD_SIDE, left(undo));
            assertEquals(WIDTH - SettingsUi.CARD_SIDE, left(undo) + undo.getWidth());
        }
    }

    @Test public void undoComingAndGoingLeavesTheRowsWhereTheyWere() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = lay(screen.get().getWindow().getDecorView());
            View row = root.findViewWithTag("enabled_count");
            View scroll = row;
            while (!(scroll instanceof android.widget.ScrollView)) scroll = (View) scroll.getParent();
            scroll.scrollTo(0, 120);
            lay(root);
            assertEquals(120, scroll.getScrollY());
            int before = top(row);
            screen.get().offerUndo("x", () -> { });
            lay(root);
            View undo = root.findViewWithTag("undo");
            assertTrue(undo.isShown());
            assertEquals("With Undo showing", before, top(row));
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(SettingsActivity.UNDO_MILLIS + 1));
            lay(root);
            assertFalse(undo.isShown());
            assertEquals("With Undo gone again", before, top(row));
        }
    }

    private static int left(View view) {
        int[] spot = new int[2];
        view.getLocationInWindow(spot);
        return Math.round(spot[0] / view.getResources().getDisplayMetrics().density);
    }

    private static int top(View view) {
        int[] spot = new int[2];
        view.getLocationInWindow(spot);
        return spot[1];
    }

    private static View lay(View root) {
        float density = root.getResources().getDisplayMetrics().density;
        int width = Math.round(WIDTH * density), height = Math.round(HEIGHT * density);
        for (int pass = 0; pass < 2; pass++) {
            root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, width, height);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
        return root;
    }

    private static double contrast(int a, int b) {
        double one = luminance(a), two = luminance(b);
        return (Math.max(one, two) + 0.05) / (Math.min(one, two) + 0.05);
    }

    private static double luminance(int color) {
        double[] parts = new double[3];
        for (int i = 0; i < 3; i++) {
            double channel = ((color >> (16 - 8 * i)) & 0xff) / 255.0;
            parts[i] = channel <= 0.04045 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
        }
        return 0.2126 * parts[0] + 0.7152 * parts[1] + 0.0722 * parts[2];
    }

    private static Bitmap draw(View view) {
        Bitmap pixels = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(pixels));
        return pixels;
    }
}
