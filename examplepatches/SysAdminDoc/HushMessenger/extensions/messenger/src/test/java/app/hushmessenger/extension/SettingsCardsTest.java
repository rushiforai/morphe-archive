package app.hushmessenger.extension;

import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Looper;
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

/**
 * HushGram's cards since its 2026-12-28 redesign: the 16 dp line, 12 dp section cards under grey sentence-case labels,
 * switch rows that start with their names, and the main page's rows led by grey line glyphs.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SettingsCardsTest {
    private static final int WIDTH = 411, HEIGHT = 914;
    /** The page's side line, and where a row's name starts: the card's 1 dp outline room and the row's 15 dp past it. */
    private static final int SIDE = 16, NAME = SIDE + 1 + 15;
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

    @Test public void thePageSearchAndTheMainPageCardsSitOnTheSixteenDpLine() {
        OpenSections.only();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = lay(screen.get().getWindow().getDecorView());
            LinearLayout content = content(root, "controls_page");
            assertEquals(SIDE, content.getPaddingLeft());
            assertEquals(SIDE, content.getPaddingRight());
            for (String tag : new String[] {"home_card_privacy", "home_card_app"}) {
                View card = root.findViewWithTag(tag);
                assertEquals(tag, SIDE, left(card));
                assertEquals(tag, WIDTH - SIDE, left(card) + card.getWidth());
            }
            root.findViewWithTag("search_button").performClick();
            lay(root);
            View search = root.findViewWithTag("find_control");
            assertTrue(search.isShown());
            assertEquals("Search sits on the same line", SIDE, left(search));
        }
    }

    @Test public void eachSectionIsOneTwelveDpCardOnTheLineUnderAGreyLabel() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = lay(screen.get().getWindow().getDecorView());
            SettingsUi ui = new SettingsUi(screen.get(), false);
            SettingsText text = new SettingsText(screen.get());
            List<String> ids = new ArrayList<>();
            for (String[] spec : SettingsActivity.CONTROLS) if (!ids.contains(spec[3]) && root.findViewWithTag("section_" + spec[3]) != null) ids.add(spec[3]);
            assertTrue("Controls sections shown: " + ids, ids.size() >= 3);
            for (String id : ids) {
                LinearLayout body = card(root, id);
                assertEquals(id + " keeps 1 dp for its outline and 4 dp more above and below its rows",
                    Arrays.asList(1, 4, 1, 4), Arrays.asList(body.getPaddingLeft(), body.getPaddingTop(), body.getPaddingRight(), body.getPaddingBottom()));
                checkSection(root, ui, text, id);
            }
            lay(root);
            int shown = 0;
            for (String id : APP_SECTIONS) if (root.findViewWithTag("section_" + id) != null) {
                // How to use, words alone with nothing to tap, is a grey note with no card (HushGram's ScreenColors.note).
                if ("usage".equals(id)) assertNull(card(root, id).getBackground());
                else checkSection(root, ui, text, id);
                shown++;
            }
            assertTrue("App sections shown: " + shown, shown >= 5);
        }
    }

    private static void checkSection(View root, SettingsUi ui, SettingsText text, String id) {
        LinearLayout body = card(root, id);
        GradientDrawable shape = (GradientDrawable) body.getBackground();
        assertEquals(id, 12f, shape.getCornerRadius(), 0f);
        assertEquals(id, ui.card, shape.getColor().getDefaultColor());
        assertEquals(id + " starts 16 dp in", SIDE, left(body));
        assertEquals(id + " ends 16 dp in", WIDTH - SIDE, left(body) + body.getWidth());
        LinearLayout header = root.findViewWithTag("section_" + id);
        assertEquals(id, Arrays.asList(4, 14, 4, 4), Arrays.asList(header.getPaddingLeft(), header.getPaddingTop(), header.getPaddingRight(), header.getPaddingBottom()));
        TextView heading = (TextView) header.getChildAt(0);
        assertEquals(id + "'s name sits just in from the card's edge", SIDE + 4, left(heading));
        assertEquals(15f, heading.getTextSize(), 0.01f);
        assertEquals(0f, heading.getLetterSpacing(), 0.0001f);
        assertEquals(id + " reads in sentence case, as written", text.get(SettingsActivity.titleId(id)), heading.getText().toString());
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

    @Test public void everySwitchRowStartsWithItsNameSixteenDpIntoItsCard() {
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

    @Test @Config(sdk = 29) public void anUnusableRowDimsItsTitleAndSummaryButNotItsReason() {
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
            assertEquals("Why it's off limits reads at full strength", 1f, root.findViewWithTag("unavailable_bubbles").getAlpha(), 0f);
            View people = root.findViewWithTag("people");
            TextView usable = (TextView) ((ViewGroup) ((ViewGroup) ((ViewGroup) people.getParent()).getChildAt(0)).getChildAt(0)).getChildAt(0);
            assertEquals(1f, usable.getAlpha(), 0f);
        }
    }

    /** HushGram's home rows: a 22 dp grey glyph 16 dp into its card, the title 16 dp past it, a chevron when it opens something. */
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
                    assertEquals(tag, 12f, shape.getCornerRadius(), 0f);
                    assertEquals(tag, ui.card, shape.getColor().getDefaultColor());
                    assertEquals(tag + "'s card starts 16 dp in", SIDE, left(card));
                    assertEquals(tag + "'s card ends 16 dp in", WIDTH - SIDE, left(card) + card.getWidth());
                    assertTrue(tag + " is at least 52 dp tall", row.getHeight() >= 52);
                    ImageView glyph = (ImageView) row.getChildAt(0);
                    assertEquals(tag, Arrays.asList(22, 22), Arrays.asList(glyph.getWidth(), glyph.getHeight()));
                    assertEquals(tag + "'s glyph is 16 dp into its card", SIDE + 16, left(glyph));
                    assertNull(tag + " has no colored tile behind its glyph", glyph.getBackground());
                    TextView title = CategoryRows.title(row);
                    assertEquals(tag, 17f, title.getTextSize(), 0.01f);
                    assertEquals(tag, ui.text, title.getCurrentTextColor());
                    assertEquals(tag + "'s title is 16 dp past its glyph", SIDE + 16 + 22 + 16, left(title));
                    boolean opens = !IN_PLACE.contains(tag);
                    View last = row.getChildAt(row.getChildCount() - 1);
                    boolean chevron = last instanceof ImageView && ((ImageView) last).getDrawable() instanceof Chevron;
                    assertEquals(tag + (opens ? " opens something, so it ends in a chevron" : " acts in place, so no chevron"), opens, chevron);
                    if (opens) {
                        Chevron drawn = (Chevron) ((ImageView) last).getDrawable();
                        assertTrue(drawn.isAutoMirrored());
                        assertEquals(ui.muted, drawn.color);
                        assertEquals(tag + "'s chevron ends 16 dp inside its card", WIDTH - SIDE - 16, left(last) + last.getWidth());
                    }
                    AccessibilityNodeInfo info = row.createAccessibilityNodeInfo();
                    assertEquals(tag + " reads as one button", Button.class.getName(), info.getClassName().toString());
                }
                TextView label = root.findViewWithTag("home_group_privacy");
                assertEquals("The group's name sits just in from the cards' edge", SIDE + 4, left(label) + label.getPaddingStart());
                assertEquals(15f, label.getTextSize(), 0.01f);
                assertEquals(ui.muted, label.getCurrentTextColor());
                assertTrue(label.isAccessibilityHeading());
            }
        }
    }

    /** HushGram's lines between rows start where the titles do, so the glyphs stand in one clean column. */
    @Test @Config(qualifiers = "w411dp-h914dp-xhdpi") public void cardLinesStartUnderTheTitles() {
        for (boolean light : new boolean[] {false, true}) {
            Settings.preferences.edit().clear().putBoolean("light", light).commit();
            OpenSections.only();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = lay(screen.get().getWindow().getDecorView());
                LinearLayout card = root.findViewWithTag("home_card_group_content");
                Rect inset = new Rect();
                card.getDividerDrawable().getPadding(inset);
                assertEquals("54 dp in, at 2 pixels a dp", Arrays.asList(108, 0), Arrays.asList(inset.left, inset.right));
                View second = card.getChildAt(1);
                Bitmap pixels = draw(card);
                try {
                    // 27 dp in is the glyphs' middle; the row's top padding is plain card there.
                    int line = second.getTop() - 1, inside = second.getTop() + 2, underGlyph = 54, middle = pixels.getWidth() / 2;
                    assertEquals("no line under the glyphs", pixels.getPixel(underGlyph, inside), pixels.getPixel(underGlyph, line));
                    assertNotEquals("a line under the titles", pixels.getPixel(middle, inside), pixels.getPixel(middle, line));
                } finally { pixels.recycle(); }
            }
        }
    }

    @Test public void namesGlyphsChevronsAndCardLinesMirrorInRightToLeftLanguages() {
        RuntimeEnvironment.setQualifiers("ar-rEG-ldrtl-w411dp-h914dp-mdpi");
        RuntimeEnvironment.getApplication().getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        SettingsTranslations.LOCALES.put("ar", java.util.Map.of("support", "Support in Arabic"));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            lay(root);
            LinearLayout row = (LinearLayout) root.findViewWithTag("people").getParent();
            assertEquals(View.LAYOUT_DIRECTION_RTL, row.getLayoutDirection());
            View title = ((ViewGroup) ((ViewGroup) row.getChildAt(0)).getChildAt(0)).getChildAt(0);
            assertEquals("The name starts on the right", WIDTH - NAME, left(title) + title.getWidth());
            lay(root);
            LinearLayout support = root.findViewWithTag("support");
            View glyph = support.getChildAt(0);
            assertEquals("The glyph sits at the start, on the right", WIDTH - SIDE - 16, left(glyph) + glyph.getWidth());
            ImageView end = (ImageView) support.getChildAt(2);
            assertEquals("The chevron sits at the end, on the left", SIDE + 16, left(end));
            Chevron chevron = (Chevron) end.getDrawable();
            assertEquals(View.LAYOUT_DIRECTION_RTL, chevron.getLayoutDirection());
            float[] points = chevron.points();
            assertTrue("It points left, the way the row reads", points[2] < points[0]);
            Rect inset = new Rect();
            ((LinearLayout) support.getParent()).getDividerDrawable().getPadding(inset);
            assertEquals("The lines between rows stop short of the glyphs, on the right", Arrays.asList(0, 54), Arrays.asList(inset.left, inset.right));
        } finally { SettingsTranslations.LOCALES.remove("ar"); }
    }

    /**
     * Checks [row] has no leading icon and starts with its 17 sp name over a 14 sp line, and returns 1. In a section card
     * the name is 32 dp from the screen edge.
     */
    private static int checkRow(String key, LinearLayout row, boolean inCard) {
        assertNotEquals(key + " has no icon layer under its press", LayerDrawable.class, row.getBackground().getClass());
        LinearLayout labels = (LinearLayout) row.getChildAt(0);
        assertEquals(key, 0, ((ViewGroup.MarginLayoutParams) labels.getLayoutParams()).getMarginStart());
        TextView title = (TextView) ((ViewGroup) labels.getChildAt(0)).getChildAt(0);
        assertEquals(key, 17f, title.getTextSize(), 0.01f);
        if (inCard && row.getWidth() > 0) assertEquals(key + "'s name is 32 dp from the screen edge", NAME, left(title));
        if (labels.getChildCount() > 1 && labels.getChildAt(1) instanceof TextView && !"".contentEquals(((TextView) labels.getChildAt(1)).getText())
                && labels.getChildAt(1).getTag() == null)
            assertEquals(key, 14f, ((TextView) labels.getChildAt(1)).getTextSize(), 0.01f);
        if (inCard) assertTrue(key + " is at least 52 dp tall", row.getMinimumHeight() >= 52);
        return 1;
    }

    private static LinearLayout content(View root, String page) {
        ScrollView scroll = (ScrollView) ((ViewGroup) root.findViewWithTag(page)).getChildAt(0);
        return (LinearLayout) scroll.getChildAt(0);
    }

    private static LinearLayout card(View root, String id) {
        return (LinearLayout) ((ViewGroup) root.findViewWithTag(id)).getChildAt(1);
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
