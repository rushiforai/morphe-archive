/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 *
 * Checks the settings redesign HushTelegram took from HushGram's 2026-12-28 review
 * (https://github.com/SysAdminDoc/HushGram, GPL-3.0, SettingsRedesignTest), by way of HushThreads:
 * gray glyphs on the main page, rows that start with their names, the plain "?" mark, short values
 * at the end of the title's line, Back folding the search, the one-line notice with See them, the
 * main page's bottom rows as their names alone, and a lone line drawn as a note.
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.preference.TwoStatePreference;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.EnumSet;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.BaseSettings;
import app.hushtelegram.extension.shared.settings.PauseForTests;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w390dp-h844dp-night-xhdpi")
@SuppressWarnings("deprecation")
public class SettingsRedesignTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private ActivityController<Activity> controller;
    private SettingsDialog dialog;
    private HushTelegramPreferenceFragment page;

    @Before public void open() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PauseForTests.resume();
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        dialog = SettingsL10nTest.show(controller.get());
        page = SettingsL10nTest.pageOf(dialog);
    }

    @After public void close() {
        controller.close();
        PatchFamily.inBuildForTests = null;
        SettingsNavigation.RISK_NOTICE_DISMISSED.resetToDefault();
        PauseForTests.resume();
    }

    /** The main page's category rows lead with their glyph in the summary's gray, with no colored tile. */
    @Test public void theMainPageLeadsWithGrayGlyphsAndNoTiles() {
        int categories = 0;
        for (int i = 0; i < list().getCount(); i++) {
            Preference row = (Preference) list().getItemAtPosition(i);
            if (row.getKey() == null || !row.getKey().startsWith("section_")) continue;
            categories++;
            ImageView icon = shown(i).findViewById(android.R.id.icon);
            assertEquals(row.getTitle() + " has no glyph", View.VISIBLE, icon.getVisibility());
            assertNull(row.getTitle() + " still wears a tile", icon.getBackground());
            assertEquals(row.getTitle() + "'s glyph isn't gray",
                    new PorterDuffColorFilter(ScreenColors.DEFAULT.summary, PorterDuff.Mode.SRC_ATOP), icon.getColorFilter());
        }
        assertTrue("no category rows on the main page", categories > 3);
    }

    /** A category's rows start with their names: Pause HushTelegram keeps no icon at its start. */
    @Test public void aCategorysRowsStartWithTheirNames() {
        Preference pause = page.findPreference(BaseSettings.PAUSED.key);
        assertNotNull("Pause HushTelegram has an icon to hide", pause.getIcon());
        View view = bound(pause);
        ImageView icon = view.findViewById(android.R.id.icon);
        View frame = icon == null ? null : (View) icon.getParent();
        assertTrue("Pause HushTelegram leads with an icon", icon == null || frame.getVisibility() == View.GONE
                || icon.getVisibility() == View.GONE);
    }

    /** Back ends a search and folds the field, then folds an open empty field, then leaves the page. */
    @Test public void backEndsASearchThenFoldsTheFieldThenLeavesThePage() {
        page.navigation.navigate("Privacy");
        ShadowLooper.idleMainLooper();
        View button = dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON);
        assertTrue("no search button on Privacy", button.isShown());
        assertFalse("Search isn't folded", search().isShown());
        button.performClick();
        search().setText("ads");
        ShadowLooper.idleMainLooper();
        assertTrue(page.navigation.back());
        ShadowLooper.idleMainLooper();
        assertEquals("", search().getText().toString());
        assertFalse("the field stayed open", search().isShown());
        assertEquals("Back left the page with the search", "Privacy", page.navigation.route());

        button.performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(search().isShown());
        assertTrue(page.navigation.back());
        ShadowLooper.idleMainLooper();
        assertFalse("Back didn't fold the empty field", search().isShown());
        assertEquals("Back left the page with the field", "Privacy", page.navigation.route());

        assertTrue(page.navigation.back());
        ShadowLooper.idleMainLooper();
        assertEquals("", page.navigation.route());
    }

    /** A short choice sits at the end of its title's line, before the chevron. */
    @Test public void shortValuesSitAtTheEndOfTheTitlesLine() {
        View view = bound(page.findPreference(HushTelegramPreferenceFragment.EDIT_KINDS_ROW));
        TextView title = view.findViewById(android.R.id.title);
        TextView summary = view.findViewById(android.R.id.summary);
        assertTrue(summary.getText().length() <= ScreenColors.VALUE_AT_END_CHARS);
        assertTrue("the choice isn't at the end", ScreenColors.atEnd(summary));
        assertTrue("the choice isn't on the title's line", summary.getTop() < title.getBottom());
        assertTrue("the choice overlaps the title", summary.getLeft() >= title.getRight());
    }

    /** The "?" is a plain glyph in the hint gray, with no disc behind it, at 3:1 or better on the row. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theQuestionMarkIsAPlainHintGrayGlyph() {
        TextView title = bound(page.findPreference(Settings.HIDE_ADS.key)).findViewById(android.R.id.title);
        assertTrue(DescriptionInfo.marked(title));
        DescriptionInfo.Mark mark = (DescriptionInfo.Mark) title.getCompoundDrawablesRelative()[2];
        ScreenColors colors = ScreenColors.DEFAULT;
        assertEquals(colors.hint, mark.color);
        assertTrue(ScreenColorsTest.contrast(colors.hint, colors.card) >= 3);
        int size = mark.getBounds().width();
        Bitmap drawn = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        drawn.eraseColor(colors.card);
        mark.draw(new Canvas(drawn));
        // Where the old disc sat, left of the "?", the row's own card shows.
        assertEquals("a disc behind the ?", colors.card, drawn.getPixel(Math.round(size * 0.12f), size / 2));
        boolean inked = false;
        for (int x = 0; x < size && !inked; x++) {
            for (int y = 0; y < size && !inked; y++) inked = drawn.getPixel(x, y) == colors.hint;
        }
        assertTrue("no ? drawn in the hint gray", inked);
    }

    /**
     * Every switch's "?" stands in one column just before its switch, whatever its title's length,
     * as on the settings template's category page. It used to trail each title, so a short name
     * put it in the middle of the row (device pass, 2026-12-30).
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theQuestionMarksStandInOneColumnJustBeforeTheSwitches() {
        int column = -1;
        int near = Math.round(24 * controller.get().getResources().getDisplayMetrics().density);
        for (String key : new String[]{Settings.HIDE_ADS.key, Settings.AMOLED_BLACK.key, Settings.ALLOW_SCREENSHOTS.key}) {
            Preference row = page.findPreference(key);
            assertTrue(key + " keeps no description behind a ?", DescriptionInfo.behindInfo(row));
            View view = bound(row);
            // In the list a row takes the page's direction; alone it has none to take, and a title's
            // end drawable is only placed once its direction is known.
            view.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            measure(view);
            int[] mark = ink(view, view.findViewById(android.R.id.title), ScreenColors.DEFAULT.hint);
            assertTrue(key + ": no ? drawn", mark[1] >= mark[0]);
            View widget = view.findViewById(android.R.id.widget_frame);
            Rect frame = new Rect(0, 0, widget.getWidth(), widget.getHeight());
            ((ViewGroup) view).offsetDescendantRectToMyCoords(widget, frame);
            assertTrue(key + ": the ? runs into the switch", mark[1] < frame.left);
            assertTrue(key + ": the ? trails its title, " + (frame.left - mark[1]) + " px short of the switch",
                    frame.left - mark[1] <= near);
            if (column < 0) column = mark[0];
            else assertEquals(key + ": the ? left the column", column, mark[0], 2);
        }
    }

    /**
     * In a right-to-left language a switch's name, the line under it and the notice's line start at
     * the right, like the rest of the page, English or not. An untranslated name followed its own
     * letters and sat at the left (device pass, 2026-12-31, Arabic).
     */
    @Test @Config(qualifiers = "ar-ldrtl-w390dp-h844dp-night-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void rowsAndTheNoticeStartAtTheRightInARightToLeftLanguage() {
        View view = bound(page.findPreference(Settings.HIDE_ADS.key));
        // In the list a row takes the page's direction; alone it has none to take.
        view.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView summary = view.findViewById(android.R.id.summary);
        // A screen reader keeps the line under the name in sight.
        summary.setVisibility(View.VISIBLE);
        measure(view);
        startsAtTheRight("the switch's name", view.findViewById(android.R.id.title));
        startsAtTheRight("the switch's line", summary);
        View notice = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE);
        notice.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        measure(notice);
        startsAtTheRight("the notice's line", showing(notice, SettingsDialog.shortRiskText()));
    }

    /**
     * In a right-to-left language a page's section titles (Theme on Look and feel) and the main
     * page's group names start at the right too, English or not. Theme followed its English letters
     * over to the left while the rows under it sat at the right (device pass 4, 2026-12-31, Arabic).
     */
    @Test @Config(qualifiers = "ar-ldrtl-w390dp-h844dp-night-xhdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void sectionTitlesStartAtTheRightInARightToLeftLanguage() {
        int label = -1;
        for (int i = 0; i < list().getCount() && label < 0; i++) {
            if (list().getItemAtPosition(i) instanceof SettingsNavigation.GroupLabel) label = i;
        }
        assertTrue("no group name on the main page", label >= 0);
        startsAtTheRight("the main page's group name", rightToLeft(shown(label)).findViewById(android.R.id.title));
        page.navigation.navigate("Look and feel");
        ShadowLooper.idleMainLooper();
        int theme = -1;
        for (int i = 0; i < list().getCount(); i++) {
            Object row = list().getItemAtPosition(i);
            if (row instanceof HushTelegramPreferenceFragment.Heading && "Theme".contentEquals(((Preference) row).getTitle())) theme = i;
        }
        assertTrue("no Theme section on Look and feel", theme >= 0);
        startsAtTheRight("Look and feel's Theme title", rightToLeft(shown(theme)).findViewById(android.R.id.title));
    }

    /** [view] laid out right to left, as the list lays out a row in a right-to-left language. */
    private static View rightToLeft(View view) {
        view.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        measure(view);
        return view;
    }

    /** Throws unless every line of [text] ends at its right edge, where a right-to-left line starts. */
    private static void startsAtTheRight(String what, TextView text) {
        assertNotNull(what + " isn't there", text);
        android.text.Layout layout = text.getLayout();
        assertNotNull(what + " isn't laid out", layout);
        for (int line = 0; line < layout.getLineCount(); line++) {
            assertEquals(what + ", line " + line + " of \"" + text.getText() + "\"", layout.getWidth(), layout.getLineRight(line), 1f);
        }
    }

    /** The text view under [view] that shows [text], or null. */
    private static TextView showing(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = showing(group.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** The leftmost and rightmost x in [row] where [title]'s area draws exactly [color]. */
    private static int[] ink(View row, TextView title, int color) {
        Bitmap drawn = Bitmap.createBitmap(row.getWidth(), row.getHeight(), Bitmap.Config.ARGB_8888);
        row.draw(new Canvas(drawn));
        Rect area = new Rect(0, 0, title.getWidth(), title.getHeight());
        ((ViewGroup) row).offsetDescendantRectToMyCoords(title, area);
        int left = Integer.MAX_VALUE, right = -1;
        for (int x = Math.max(0, area.left); x < Math.min(drawn.getWidth(), area.right); x++) {
            for (int y = Math.max(0, area.top); y < Math.min(drawn.getHeight(), area.bottom); y++) {
                if (drawn.getPixel(x, y) != color) continue;
                left = Math.min(left, x);
                right = Math.max(right, x);
            }
        }
        drawn.recycle();
        return new int[]{left, right};
    }

    /** Reset to defaults is the page's action: its name alone, in the heading blue, with no icon. */
    @Test public void resetIsThePagesActionInTheHeadingBlue() {
        page.navigation.navigate("Privacy");
        ShadowLooper.idleMainLooper();
        int at = position(SettingsNavigation.RESET);
        assertTrue("no Reset to defaults on Privacy", at >= 0);
        assertNull("Reset to defaults has an icon", ((Preference) list().getItemAtPosition(at)).getIcon());
        TextView title = shown(at).findViewById(android.R.id.title);
        assertEquals(ScreenColors.DEFAULT.heading, title.getTextColors().getDefaultColor());
    }

    /**
     * The main page's notice says in one line what the red ! means, and its See them opens Search
     * with the red line, which lists the switches Telegram can see and no other switch.
     */
    @Test public void theNoticeSaysOneLineAndSeeThemListsTheRedSwitches() {
        View notice = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE);
        assertTrue(notice.isShown());
        assertTrue("the card lost its line", texts(notice).contains(SettingsDialog.shortRiskText()));
        assertFalse("the whole warning is still on the card", texts(notice).contains(SettingsDialog.riskText()));
        View see = dialog.getView().findViewWithTag(SettingsDialog.RISK_SEE_THEM);
        assertTrue("no See them", see.isShown());
        assertTrue(see.performClick());
        ShadowLooper.idleMainLooper();
        assertEquals(TelegramSees.line(), search().getText().toString());
        assertTrue(search().isShown());
        int marked = 0;
        for (int i = 0; i < list().getCount(); i++) {
            Preference row = (Preference) list().getItemAtPosition(i);
            if (!(row instanceof TwoStatePreference)) continue;
            assertTrue(row.getKey() + " isn't one Telegram can see", TelegramSees.marked(row));
            marked++;
        }
        assertEquals(TelegramSees.KEYS.size(), marked);
    }

    /**
     * Report a problem, Export and Import at the bottom of the main page are their names alone,
     * with what each does behind its ?. A line put there later, like an export's result, shows.
     */
    @Test public void theRowsUnderTheCategoriesKeepWhatTheyreForBehindTheirMark() {
        for (String key : new String[]{SettingsNavigation.REPORT, "action_export_settings", "action_import_settings"}) {
            int at = position(key);
            assertTrue(key + " isn't on the main page", at >= 0);
            View view = shown(at);
            assertEquals(key + ": a line under the title", View.GONE, view.findViewById(android.R.id.summary).getVisibility());
            TextView title = view.findViewById(android.R.id.title);
            assertTrue(key + ": what it's for isn't behind a ?", DescriptionInfo.marked(title));
        }
        Preference report = (Preference) list().getItemAtPosition(position(SettingsNavigation.REPORT));
        report.setSummary("Opened in your browser");
        View result = shown(position(SettingsNavigation.REPORT));
        assertEquals("a later line doesn't show", View.VISIBLE, result.findViewById(android.R.id.summary).getVisibility());
    }

    /** A plain line a card would hold alone is a gray note on the page; a row a tap opens keeps its card. */
    @Test public void aLoneLineIsANoteOnThePageNotACard() {
        Context context = controller.get();
        PreferenceScreen screen = page.getPreferenceManager().createPreferenceScreen(context);
        PreferenceCategory group = new PreferenceCategory(context);
        screen.addPreference(group);
        HushTelegramPreferenceFragment.Row line = new HushTelegramPreferenceFragment.Row(context);
        line.setTitle("Proxy order isn't in this build");
        line.setSummary("Pick Free proxies the next time you patch.");
        line.setSelectable(false);
        line.setPersistent(false);
        group.addPreference(line);
        View note = line.getView(null, new FrameLayout(context));
        assertNull("a card round it", note.getBackground());
        assertEquals("its name isn't in the labels' gray", Integer.toHexString(ScreenColors.DEFAULT.summary),
                Integer.toHexString(((TextView) note.findViewById(android.R.id.title)).getCurrentTextColor()));
        line.setSelectable(true);
        assertNotNull("a row a tap opens lost its card", line.getView(null, new FrameLayout(context)).getBackground());
    }

    private ListView list() {
        return dialog.getView().findViewById(android.R.id.list);
    }

    /** Where the row with [key] is in the dialog's list, or -1. */
    private int position(String key) {
        for (int i = 0; i < list().getCount(); i++) {
            if (key.equals(((Preference) list().getItemAtPosition(i)).getKey())) return i;
        }
        return -1;
    }

    /** The dialog's list row at [position], as it draws it. */
    private View shown(int position) {
        View view = list().getAdapter().getView(position, null, list());
        measure(view);
        return view;
    }

    /** [row] as the page's own adapter binds it. */
    private View bound(Preference row) {
        assertNotNull("the row isn't in the build", row);
        ListAdapter rows = page.getPreferenceScreen().getRootAdapter();
        for (int i = 0; i < rows.getCount(); i++) {
            if (rows.getItem(i) != row) continue;
            View view = rows.getView(i, null, list());
            measure(view);
            return view;
        }
        throw new AssertionError(row.getKey() + " isn't in the list");
    }

    private static void measure(View view) {
        view.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        view.layout(0, 0, 780, view.getMeasuredHeight());
    }

    /** Every text under [view], joined. */
    private static String texts(View view) {
        StringBuilder all = new StringBuilder();
        if (view instanceof TextView) all.append(((TextView) view).getText()).append('\n');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) all.append(texts(group.getChildAt(i)));
        }
        return all.toString();
    }

    private EditText search() {
        EditText found = find(dialog.getView());
        assertNotNull("no search field", found);
        return found;
    }

    private static EditText find(View view) {
        if (view instanceof EditText) return (EditText) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = find(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
