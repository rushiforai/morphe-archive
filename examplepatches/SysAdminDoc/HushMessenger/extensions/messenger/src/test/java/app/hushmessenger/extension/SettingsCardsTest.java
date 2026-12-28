package app.hushmessenger.extension;

import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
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

/** HushGram's cards: the 18 dp line, section cards and their small-caps names, row icons, and the main page's category rows. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SettingsCardsTest {
    private static final int WIDTH = 411, HEIGHT = 914;
    private static final String[] APP_SECTIONS = {"pause", "quick_access", "appearance", "about", "choices", "usage"};
    private static final String[] APP_ROWS = {"app_lock", SettingsLockRow.ROW, "log_out", "source_licenses", "open_messenger", "restart_messenger"};
    private static final String[] BOTTOM_ROWS = {"report_problem", "view_toggle", "view_grid", "descriptions_toggle", "home_export", "home_import",
        "home_save_file", "home_read_file", RiskNotice.SUSPENDED, "support"};
    /** The rows that act on the spot, so they end with no chevron. */
    private static final List<String> IN_PLACE = List.of("log_out", "restart_messenger", "view_toggle", "view_grid", "descriptions_toggle",
        "home_export", "home_import", "home_save_file", "home_read_file");

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.all();
    }

    @Test public void thePageSearchAndTheMainPageCardsSitOnTheEighteenDpLine() {
        OpenSections.only();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = lay(screen.get().getWindow().getDecorView());
            LinearLayout content = content(root, "controls_page");
            assertEquals(18, content.getPaddingLeft());
            assertEquals(18, content.getPaddingRight());
            View search = root.findViewWithTag("find_control");
            assertEquals("Search sits on the same line", 18, left(search));
            for (String tag : new String[] {"home_card_privacy", "home_card_app"}) {
                View card = root.findViewWithTag(tag);
                assertEquals(tag, 18, left(card));
                assertEquals(tag, WIDTH - 18, left(card) + card.getWidth());
            }
        }
    }

    @Test public void eachSectionIsOneTenDpCardOnTheLineUnderAHushGramHeading() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = lay(screen.get().getWindow().getDecorView());
            SettingsUi ui = new SettingsUi(screen.get(), false);
            List<String> ids = new ArrayList<>();
            for (String[] spec : SettingsActivity.CONTROLS) if (!ids.contains(spec[3]) && root.findViewWithTag("section_" + spec[3]) != null) ids.add(spec[3]);
            assertTrue("Controls sections shown: " + ids, ids.size() >= 3);
            for (String id : ids) {
                LinearLayout body = card(root, id);
                assertEquals(id + " keeps 1 dp for its outline and 4 dp more above and below its rows",
                    Arrays.asList(1, 4, 1, 4), Arrays.asList(body.getPaddingLeft(), body.getPaddingTop(), body.getPaddingRight(), body.getPaddingBottom()));
                checkSection(root, ui, id);
            }
            lay(root);
            int shown = 0;
            for (String id : APP_SECTIONS) if (root.findViewWithTag("section_" + id) != null) {
                checkSection(root, ui, id);
                shown++;
            }
            assertTrue("App sections shown: " + shown, shown >= 5);
        }
    }

    private static void checkSection(View root, SettingsUi ui, String id) {
        LinearLayout body = card(root, id);
        GradientDrawable shape = (GradientDrawable) body.getBackground();
        assertEquals(id, 14f, shape.getCornerRadius(), 0f);
        assertEquals(id, ui.card, shape.getColor().getDefaultColor());
        assertEquals(id + " starts 18 dp in", 18, left(body));
        assertEquals(id + " ends 18 dp in", WIDTH - 18, left(body) + body.getWidth());
        LinearLayout header = root.findViewWithTag("section_" + id);
        assertEquals(id, Arrays.asList(14, 22, 14, 8), Arrays.asList(header.getPaddingLeft(), header.getPaddingTop(), header.getPaddingRight(), header.getPaddingBottom()));
        TextView heading = (TextView) header.getChildAt(0);
        assertEquals(id + "'s name lines up over the row icons", 32, left(heading));
        assertEquals(13f, heading.getTextSize(), 0.01f);
        assertEquals(0.06f, heading.getLetterSpacing(), 0.0001f);
        assertEquals(heading.getText().toString().toUpperCase(Locale.ROOT), heading.getText().toString());
        assertTrue(heading.isAccessibilityHeading());
        assertEquals(ui.muted, heading.getCurrentTextColor());
        assertFalse(id + ": an open section wears no outline", header.isActivated());
    }

    /** HushGram's grouped cards: the raised fill reaches the card's edge, with no outline drawn round it. */
    @Test @Config(qualifiers = "w411dp-h914dp-xhdpi") public void cardEdgesAreTheRaisedFillWithNoOutline() {
        for (boolean light : new boolean[] {false, true}) {
            Settings.preferences.edit().clear().putBoolean("light", light).commit();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = lay(screen.get().getWindow().getDecorView());
                SettingsUi ui = new SettingsUi(screen.get(), light);
                LinearLayout body = card(root, "navigation");
                View first = body.getChildAt(0);
                Bitmap pixels = draw(body);
                try {
                    int y = first.getTop() + first.getHeight() / 2, end = pixels.getWidth() - 1;
                    assertNotEquals("no outline at the start", ui.line, pixels.getPixel(0, y));
                    assertNotEquals("no outline at the end", ui.line, pixels.getPixel(end, y));
                } finally { pixels.recycle(); }
            }
        }
    }

    @Test public void everyRowCarriesItsIconOnTheThirtyDpLine() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = lay(screen.get().getWindow().getDecorView());
            int checked = 0;
            for (String[] spec : SettingsActivity.CONTROLS) {
                View control = root.findViewWithTag(spec[0]);
                if (!(control instanceof Switch)) continue;
                checked += checkRow(spec[0], (LinearLayout) control.getParent(), true);
            }
            assertTrue("rows checked: " + checked, checked >= 10);
            assertEquals(1, checkRow("paused", (LinearLayout) root.findViewWithTag("paused").getParent(), false));
            lay(root);
            for (String key : new String[] {"light", "check_updates", Settings.HIDE_ICON_SHORTCUTS})
                assertEquals(key, 1, checkRow(key, (LinearLayout) root.findViewWithTag(key).getParent(), false));
        }
    }

    @Test @Config(sdk = 29) public void anUnusableRowDimsItsTitleSummaryAndIcon() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = lay(screen.get().getWindow().getDecorView());
            Switch bubbles = root.findViewWithTag("bubbles");
            assertFalse(bubbles.isEnabled());
            LinearLayout row = (LinearLayout) bubbles.getParent();
            assertFalse(row.isEnabled());
            LinearLayout labels = (LinearLayout) row.getChildAt(0);
            TextView title = (TextView) ((ViewGroup) labels.getChildAt(0)).getChildAt(0);
            TextView summary = (TextView) labels.getChildAt(1);
            assertEquals(0.38f, title.getAlpha(), 0.001f);
            assertEquals(0.75f, summary.getAlpha(), 0.001f);
            Drawable icon = ((LayerDrawable) row.getBackground()).getDrawable(1);
            assertTrue("The icon follows the row's enabled state", icon.isStateful());
            for (int state : icon.getState()) assertNotEquals("and so is drawn dimmed", android.R.attr.state_enabled, state);
            View people = root.findViewWithTag("people");
            TextView usable = (TextView) ((ViewGroup) ((ViewGroup) ((ViewGroup) people.getParent()).getChildAt(0)).getChildAt(0)).getChildAt(0);
            assertEquals(1f, usable.getAlpha(), 0f);
        }
    }

    /** HushGram's CategoryGroups rows: a 30 dp tile 12 dp into its card, the title 16 dp past it, a chevron when it opens something. */
    @Test public void mainPageRowsAreHushGramsCategoryRowsInCardsOnTheLine() {
        for (boolean light : new boolean[] {false, true}) {
            Settings.preferences.edit().clear().putBoolean("light", light).commit();
            OpenSections.only();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = lay(screen.get().getWindow().getDecorView());
                SettingsUi ui = new SettingsUi(screen.get(), light);
                List<String> tags = new ArrayList<>(List.of("category_privacy", "category_conversations", "category_pause"));
                tags.addAll(Arrays.asList(APP_ROWS));
                tags.addAll(Arrays.asList(BOTTOM_ROWS));
                for (String tag : tags) {
                    LinearLayout row = root.findViewWithTag(tag);
                    assertTrue(tag, row.isShown());
                    LinearLayout card = (LinearLayout) row.getParent();
                    GradientDrawable shape = (GradientDrawable) card.getBackground();
                    assertEquals(tag, 14f, shape.getCornerRadius(), 0f);
                    assertEquals(tag, ui.card, shape.getColor().getDefaultColor());
                    assertEquals(tag + "'s card starts 18 dp in", 18, left(card));
                    assertEquals(tag + "'s card ends 18 dp in", WIDTH - 18, left(card) + card.getWidth());
                    assertTrue(tag + " is at least 56 dp tall", row.getHeight() >= 56);
                    View tile = row.getChildAt(0);
                    assertEquals(tag, Arrays.asList(30, 30), Arrays.asList(tile.getWidth(), tile.getHeight()));
                    assertEquals(tag + "'s tile is 12 dp into its card", 30, left(tile));
                    TextView title = CategoryRows.title(row);
                    assertEquals(tag, 16f, title.getTextSize(), 0.01f);
                    assertEquals(tag, ui.text, title.getCurrentTextColor());
                    assertEquals(tag + "'s title is 16 dp past its tile", 76, left(title));
                    boolean opens = !IN_PLACE.contains(tag);
                    assertEquals(tag + (opens ? " opens something, so it ends in a chevron" : " acts in place, so no chevron"), opens ? 3 : 2, row.getChildCount());
                    if (opens) {
                        ImageView end = (ImageView) row.getChildAt(2);
                        Chevron chevron = (Chevron) end.getDrawable();
                        assertTrue(chevron.isAutoMirrored());
                        assertEquals(ui.muted, chevron.color);
                        assertEquals(tag + "'s chevron ends 16 dp inside its card", WIDTH - 18 - 16, left(end) + end.getWidth());
                    }
                    AccessibilityNodeInfo info = row.createAccessibilityNodeInfo();
                    assertEquals(tag + " reads as one button", Button.class.getName(), info.getClassName().toString());
                }
                TextView label = root.findViewWithTag("home_group_privacy");
                assertEquals("The group's name lines up over the tiles", 32, left(label) + label.getPaddingStart());
                assertEquals(13f, label.getTextSize(), 0.01f);
                assertEquals(ui.muted, label.getCurrentTextColor());
                assertTrue(label.isAccessibilityHeading());
            }
        }
    }

    /** HushGram's lines between rows start where the titles do, so the tiles stand in one clean column. */
    @Test @Config(qualifiers = "w411dp-h914dp-xhdpi") public void cardLinesStartUnderTheTitles() {
        for (boolean light : new boolean[] {false, true}) {
            Settings.preferences.edit().clear().putBoolean("light", light).commit();
            OpenSections.only();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = lay(screen.get().getWindow().getDecorView());
                LinearLayout card = root.findViewWithTag("home_card_group_content");
                Rect inset = new Rect();
                card.getDividerDrawable().getPadding(inset);
                assertEquals("58 dp in, at 2 pixels a dp", Arrays.asList(116, 0), Arrays.asList(inset.left, inset.right));
                View second = card.getChildAt(1);
                Bitmap pixels = draw(card);
                try {
                    // 27 dp in is the tiles' middle; the row's top padding is plain card there.
                    int line = second.getTop() - 1, inside = second.getTop() + 2, underTile = 54, middle = pixels.getWidth() / 2;
                    assertEquals("no line under the tiles", pixels.getPixel(underTile, inside), pixels.getPixel(underTile, line));
                    assertNotEquals("a line under the titles", pixels.getPixel(middle, inside), pixels.getPixel(middle, line));
                } finally { pixels.recycle(); }
            }
        }
    }

    @Test public void iconsChevronsAndCardLinesMirrorInRightToLeftLanguages() {
        RuntimeEnvironment.setQualifiers("ar-rEG-ldrtl-w411dp-h914dp-mdpi");
        RuntimeEnvironment.getApplication().getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        SettingsTranslations.LOCALES.put("ar", java.util.Map.of("support", "Support in Arabic"));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            lay(root);
            LinearLayout row = (LinearLayout) root.findViewWithTag("people").getParent();
            assertEquals(View.LAYOUT_DIRECTION_RTL, row.getLayoutDirection());
            assertEquals("The icon sits at the start, on the right", row.getWidth() - 11, bounded(row).getDrawable(1).getBounds().right);
            lay(root);
            LinearLayout support = root.findViewWithTag("support");
            View tile = support.getChildAt(0);
            assertEquals("The tile sits at the start, on the right", WIDTH - 30, left(tile) + tile.getWidth());
            ImageView end = (ImageView) support.getChildAt(2);
            assertEquals("The chevron sits at the end, on the left", 34, left(end));
            Chevron chevron = (Chevron) end.getDrawable();
            assertEquals(View.LAYOUT_DIRECTION_RTL, chevron.getLayoutDirection());
            float[] points = chevron.points();
            assertTrue("It points left, the way the row reads", points[2] < points[0]);
            Rect inset = new Rect();
            ((LinearLayout) support.getParent()).getDividerDrawable().getPadding(inset);
            assertEquals("The lines between rows stop short of the tiles, on the right", Arrays.asList(0, 58), Arrays.asList(inset.left, inset.right));
        } finally { SettingsTranslations.LOCALES.remove("ar"); }
    }

    /** Checks [row]'s icon and text, and returns 1. In a section card the icon is 30 dp from the screen edge. */
    private static int checkRow(String key, LinearLayout row, boolean inCard) {
        LayerDrawable parts = bounded(row);
        Drawable icon = parts.getDrawable(1);
        // A switch Meta can see wears the red ! in the icon's place (#345).
        assertTrue(key + " has an icon", MetaSees.marked(key) ? icon instanceof RiskNotice.Bang : icon instanceof BitmapDrawable);
        assertEquals(key, Gravity.START | Gravity.CENTER_VERTICAL, parts.getLayerGravity(1));
        assertEquals(key, 24, parts.getLayerWidth(1));
        assertEquals(key, 24, parts.getLayerHeight(1));
        if (row.getWidth() > 0) {
            assertEquals(key + "'s icon is 30 dp from the screen edge", 30, left(row) + icon.getBounds().left);
            assertEquals(24, icon.getBounds().width());
        }
        LinearLayout labels = (LinearLayout) row.getChildAt(0);
        assertEquals(key, 38, ((ViewGroup.MarginLayoutParams) labels.getLayoutParams()).getMarginStart());
        TextView title = (TextView) ((ViewGroup) labels.getChildAt(0)).getChildAt(0);
        assertEquals(key, 16f, title.getTextSize(), 0.01f);
        if (labels.getChildCount() > 1 && labels.getChildAt(1) instanceof TextView && !"".contentEquals(((TextView) labels.getChildAt(1)).getText())
                && labels.getChildAt(1).getTag() == null)
            assertEquals(key, 13f, ((TextView) labels.getChildAt(1)).getTextSize(), 0.01f);
        if (inCard) assertTrue(key + " is at least 64 dp tall", row.getMinimumHeight() >= 64);
        return 1;
    }

    private static LinearLayout content(View root, String page) {
        ScrollView scroll = (ScrollView) ((ViewGroup) root.findViewWithTag(page)).getChildAt(0);
        return (LinearLayout) scroll.getChildAt(0);
    }

    private static LinearLayout card(View root, String id) {
        return (LinearLayout) ((ViewGroup) root.findViewWithTag(id)).getChildAt(1);
    }

    /** [row]'s background laid out at the row's size, as drawing it would. */
    private static LayerDrawable bounded(View row) {
        LayerDrawable parts = (LayerDrawable) row.getBackground();
        parts.setBounds(0, 0, row.getWidth(), row.getHeight());
        return parts;
    }

    private static int left(View view) {
        int[] spot = new int[2];
        view.getLocationInWindow(spot);
        return spot[0];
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

    private static Bitmap draw(View view) {
        Bitmap pixels = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(pixels));
        return pixels;
    }
}
