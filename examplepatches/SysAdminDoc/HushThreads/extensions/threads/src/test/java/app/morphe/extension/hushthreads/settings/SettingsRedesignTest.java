/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Checks the settings redesign HushThreads took from HushGram's 2026-12-28 review
 * (https://github.com/SysAdminDoc/HushGram, GPL-3.0, SettingsRedesignTest): the page's name and a
 * search button in the bar, Search folded until that button opens it, rows that start with their
 * names, the plain "?" mark, short values at the end of the title's line, and greyed-out rows that
 * say why once.
 */
package app.morphe.extension.hushthreads.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.TwoStatePreference;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.EnumSet;

import app.morphe.extension.hushthreads.download.SaveSettings;
import app.morphe.extension.hushthreads.misc.SimRegions;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.settings.PauseForTests;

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
    private HushThreadsPreferenceFragment page;

    @Before public void open() {
        open(EnumSet.allOf(PatchFamily.class));
    }

    private void open(EnumSet<PatchFamily> build) {
        PatchFamily.inBuildForTests = build;
        PauseForTests.resume();
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        dialog = SettingsL10nTest.show(controller.get());
        page = SettingsL10nTest.pageOf(dialog);
    }

    @After public void close() {
        controller.close();
        PatchFamily.inBuildForTests = null;
        Settings.BLOCK_RETURN_REFRESH.resetToDefault();
        Settings.RETURN_REFRESH_NO_LIMIT.resetToDefault();
        PauseForTests.resume();
    }

    /** The main page's rows lead with their glyph in the summary's gray, with no colored tile behind it. */
    @Test public void theMainPageLeadsWithGrayGlyphsAndNoTiles() {
        int categories = 0;
        for (int i = 0; i < list().getCount(); i++) {
            Preference row = (Preference) list().getItemAtPosition(i);
            if (row.getKey() == null || !row.getKey().startsWith("section_")) continue;
            categories++;
            ImageView icon = shown(i).findViewById(android.R.id.icon);
            assertEquals(row.getTitle() + " has no glyph", View.VISIBLE, icon.getVisibility());
            assertNull(row.getTitle() + " still wears a tile", icon.getBackground());
            ColorStateList tint = icon.getImageTintList();
            assertNotNull(tint);
            assertEquals(row.getTitle() + "'s glyph isn't gray", ScreenColors.DEFAULT.summary, tint.getDefaultColor());
        }
        assertTrue("no category rows on the main page", categories > 3);
    }

    /** A category's rows start with their names: the SIM region row keeps no icon at its start. */
    @Test public void aCategorysRowsStartWithTheirNames() {
        View view = bound(page.findPreference(SimRegions.REGION.key));
        ImageView icon = view.findViewById(android.R.id.icon);
        View frame = icon == null ? null : (View) icon.getParent();
        assertTrue("SIM region leads with an icon", icon == null || frame.getVisibility() == View.GONE
                || icon.getVisibility() == View.GONE);
    }

    /**
     * Every category page has its name in the bar, as the screen's heading, and the search button at
     * the bar's end. Search stays folded until that button opens it, and folds again on the next page.
     */
    @Test public void everyPageIsNamedInTheBarAndItsSearchOpensFromThere() {
        View button = dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON);
        assertNotNull("no search button in the bar", button);
        for (Preference section : page.sections()) {
            page.navigation.open(section);
            ShadowLooper.idleMainLooper();
            TextView name = dialog.getView().findViewWithTag(SettingsDialog.PAGE_NAME);
            assertEquals(section.getTitle() + " isn't named in the bar", View.VISIBLE, name.getVisibility());
            assertEquals(String.valueOf(section.getTitle()), String.valueOf(name.getText()));
            assertTrue(section.getTitle() + "'s name isn't a heading", name.isAccessibilityHeading());
            assertTrue("no search button on " + section.getTitle(), button.isShown());
            assertFalse("Search isn't folded on " + section.getTitle(), search().isShown());
            button.performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("the button didn't open Search on " + section.getTitle(), search().isShown());
        }
    }

    /** Back ends a search and folds the field, then folds an open empty field, then leaves the page. */
    @Test public void backEndsASearchThenFoldsTheFieldThenLeavesThePage() {
        page.navigation.navigate("Privacy");
        ShadowLooper.idleMainLooper();
        View button = dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON);
        button.performClick();
        search().setText("ads");
        ShadowLooper.idleMainLooper();
        assertTrue(page.navigation.back());
        ShadowLooper.idleMainLooper();
        assertEquals("", search().getText().toString());
        assertFalse("the field stayed open", search().isShown());
        assertTrue("Back left the page with the search", pageName().isShown());

        button.performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(search().isShown());
        assertTrue(page.navigation.back());
        ShadowLooper.idleMainLooper();
        assertFalse("Back didn't fold the empty field", search().isShown());
        assertTrue("Back left the page with the field", pageName().isShown());

        assertTrue(page.navigation.back());
        ShadowLooper.idleMainLooper();
        assertFalse("still on Privacy", pageName().isShown());
        assertTrue("the main page lost its name", dialog.getView().findViewWithTag(SettingsHeader.NAME).isShown());
    }

    /** A greyed-out switch names the switch it waits on, and keeps its description behind its "?". */
    @Test public void aRestingSwitchNamesTheSwitchItWaitsOn() {
        ((TwoStatePreference) page.findPreference(Settings.BLOCK_RETURN_REFRESH.key)).setChecked(false);
        Preference noLimit = page.findPreference(Settings.RETURN_REFRESH_NO_LIMIT.key);
        assertFalse(noLimit.isEnabled());
        View row = bound(noLimit);
        TextView summary = row.findViewById(android.R.id.summary);
        assertEquals(View.VISIBLE, summary.getVisibility());
        assertEquals("Turn on Keep feed position on return first.", ScreenColors.reason(summary.getText()));
        assertTrue("the description left the row's sheet",
                String.valueOf(noLimit.getSummary()).startsWith("With the switch above on"));
        // The line can be as long as the row allows, and it still stops short of the switch beside
        // it, with the gap a name keeps (on the S22 "first." ran into the pill).
        android.view.ViewGroup frame = row.findViewById(android.R.id.widget_frame);
        View toggle = frame.getChildAt(0);
        int reach = ((View) summary.getParent()).getWidth()
                - ((android.view.ViewGroup.MarginLayoutParams) summary.getLayoutParams()).getMarginEnd();
        float density = summary.getResources().getDisplayMetrics().density;
        assertTrue("the line under the name can run into the switch",
                reach + 8 * density <= frame.getLeft() + toggle.getLeft() + 0.5f);
    }

    /**
     * Without Filter comments, Save replies with a video says why it's greyed out, and its two
     * choices under it don't say it again: they show what's picked, at the end of the title's line.
     */
    @Test public void greyedOutRowsSayWhyOnce() {
        controller.close();
        EnumSet<PatchFamily> build = EnumSet.allOf(PatchFamily.class);
        build.remove(PatchFamily.FILTER_COMMENTS);
        open(build);
        String reason = SaveSettingsRows.needsFilterComments();
        TextView first = bound(page.findPreference(Settings.SAVE_POST_REPLIES.key)).findViewById(android.R.id.summary);
        assertEquals(View.VISIBLE, first.getVisibility());
        assertEquals(ScreenColors.reason(reason), ScreenColors.reason(first.getText()));
        for (String key : new String[]{SaveSettings.REPLY_LIMIT.key, SaveSettings.REPLY_DEPTH.key}) {
            ListPreference choice = (ListPreference) page.findPreference(key);
            assertFalse(key, choice.isEnabled());
            TextView summary = bound(choice).findViewById(android.R.id.summary);
            if (summary.getVisibility() != View.VISIBLE) continue;
            assertNotEquals(key + " says why again", ScreenColors.reason(reason), ScreenColors.reason(summary.getText()));
            assertEquals(key, String.valueOf(choice.getEntry()), String.valueOf(summary.getText()));
            assertTrue(key + "'s value isn't at the end", ScreenColors.atEnd(summary));
        }
    }

    /** A short choice sits at the end of its title's line, before the chevron. */
    @Test public void shortValuesSitAtTheEndOfTheTitlesLine() {
        View view = bound(page.findPreference(SimRegions.REGION.key));
        TextView title = view.findViewById(android.R.id.title);
        TextView summary = view.findViewById(android.R.id.summary);
        assertTrue(summary.getText().length() <= ScreenColors.VALUE_AT_END_CHARS);
        assertTrue("the country isn't at the end", ScreenColors.atEnd(summary));
        assertTrue("the country isn't on the title's line", summary.getTop() < title.getBottom());
        assertTrue("the country overlaps the title", summary.getLeft() >= title.getRight());
        assertEquals("the name left the row's start", 0, title.getLeft());
    }

    /**
     * A switch whose description is behind its "?" sits at the end of its name's line, so the row is
     * one line. One with a red line under its name keeps the switch beside that line.
     */
    @Test public void aSwitchSitsAtTheEndOfItsNamesLine() {
        View plain = bound(page.findPreference(Settings.HIDE_ADS.key));
        TextView title = plain.findViewById(android.R.id.title);
        android.view.ViewGroup frame = plain.findViewById(android.R.id.widget_frame);
        assertTrue("the switch is under the name", frame.getTop() < title.getBottom());
        // The name fills the column up to the switch's room, over the frame's empty start padding.
        assertTrue("the name runs under the switch", title.getRight() <= frame.getLeft() + frame.getChildAt(0).getLeft());

        View marked = bound(page.findPreference(Settings.DISABLE_ANALYTICS.key));
        TextView name = marked.findViewById(android.R.id.title);
        View beside = marked.findViewById(android.R.id.widget_frame);
        assertTrue("the switch left the red line", beside.getTop() >= name.getBottom());
    }

    /** The "?" is a plain glyph in the hint gray, with no disc behind it, at 3:1 or better on the row. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theQuestionMarkIsAPlainHintGrayGlyph() {
        TextView title = bound(page.findPreference(Settings.HIDE_ADS.key)).findViewById(android.R.id.title);
        DescriptionInfo.Mark mark = DescriptionInfo.mark(title);
        assertNotNull("no ? on Hide ads", mark);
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
     * The "?" sits in one column by the switch, as HushGram lines it up: a short name, a long one, a
     * row with a red line and a greyed-out row all put it the same distance from the row's end, just
     * before the switch, not right after the name.
     */
    @Test public void theQuestionMarksLineUpByTheSwitch() {
        ((TwoStatePreference) page.findPreference(Settings.BLOCK_RETURN_REFRESH.key)).setChecked(false);
        float density = list().getResources().getDisplayMetrics().density;
        Integer column = null;
        for (String key : new String[]{Settings.HIDE_ADS.key, Settings.DISABLE_ANALYTICS.key,
                Settings.BLOCK_RETURN_REFRESH.key, Settings.RETURN_REFRESH_NO_LIMIT.key}) {
            View row = bound(page.findPreference(key));
            TextView title = row.findViewById(android.R.id.title);
            assertNotNull(key + " has no ?", DescriptionInfo.mark(title));
            int end = leftIn(row, title) + title.getWidth() - title.getPaddingRight();
            if (column == null) column = end;
            assertEquals(key + "'s ? is out of the column", (int) column, end);
            View toggle = ((android.view.ViewGroup) row.findViewById(android.R.id.widget_frame)).getChildAt(0);
            int gap = leftIn(row, toggle) - end;
            assertTrue(key + "'s ? runs into the switch (" + gap + " px)", gap >= 0);
            assertTrue(key + "'s ? is " + gap + " px from the switch", gap <= 16 * density);
            int words = Math.round(title.getPaint().measureText(title.getText().toString()));
            if (Settings.HIDE_ADS.key.equals(key)) {
                assertTrue("the ? follows the name", end - leftIn(row, title) - words > 100 * density);
            }
        }
    }

    /** [view]'s left edge in [row]'s coordinates. */
    private static int leftIn(View row, View view) {
        int left = 0;
        for (View at = view; at != row; at = (View) at.getParent()) left += at.getLeft();
        return left;
    }

    /** Reset to defaults is the page's action: its name alone, in the heading blue, with no icon. */
    @Test public void resetIsThePagesActionInTheHeadingBlue() {
        page.navigation.navigate("Privacy");
        ShadowLooper.idleMainLooper();
        int at = -1;
        for (int i = 0; i < list().getCount(); i++) {
            if (SettingsNavigation.RESET.equals(((Preference) list().getItemAtPosition(i)).getKey())) at = i;
        }
        assertTrue("no Reset to defaults on Privacy", at >= 0);
        Preference reset = (Preference) list().getItemAtPosition(at);
        assertNull("Reset to defaults has an icon", reset.getIcon());
        TextView title = shown(at).findViewById(android.R.id.title);
        assertEquals(ScreenColors.DEFAULT.heading, title.getTextColors().getDefaultColor());
    }

    /**
     * The main page's card says in one line what the red ! means, and its See them opens Search with
     * the red line, which lists the eight switches Meta can see and nothing else.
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
        assertEquals(MetaSees.line(), search().getText().toString());
        assertTrue(search().isShown());
        int marked = 0;
        for (int i = 0; i < list().getCount(); i++) {
            Preference row = (Preference) list().getItemAtPosition(i);
            if (!(row instanceof TwoStatePreference)) continue;
            assertTrue(row.getKey() + " isn't one Meta can see", MetaSees.marked(row));
            marked++;
        }
        assertEquals(MetaSees.KEYS.size(), marked);
    }

    /** About your account under About opens the whole warning, Got it or not. */
    @Test public void aboutYourAccountHoldsTheWholeWarning() {
        Preference about = page.findPreference(HushThreadsPreferenceFragment.ABOUT_ACCOUNT);
        assertNotNull("no About your account under About", about);
        assertEquals("About your account", String.valueOf(about.getTitle()));
        about.getOnPreferenceClickListener().onPreferenceClick(about);
        android.app.AlertDialog shown = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull(shown);
        org.robolectric.shadows.ShadowAlertDialog shadow = org.robolectric.Shadows.shadowOf(shown);
        assertEquals("About your account", String.valueOf(shadow.getTitle()));
        assertEquals(SettingsDialog.riskText(), String.valueOf(shadow.getMessage()));
    }

    private static String texts(View view) {
        StringBuilder all = new StringBuilder();
        if (view instanceof TextView) all.append(((TextView) view).getText()).append('\n');
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) all.append(texts(group.getChildAt(i)));
        }
        return all.toString();
    }

    private ListView list() {
        return dialog.getView().findViewById(android.R.id.list);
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

    private TextView pageName() {
        return dialog.getView().findViewWithTag(SettingsDialog.PAGE_NAME);
    }

    private EditText search() {
        EditText found = find(dialog.getView());
        assertNotNull("no search field", found);
        return found;
    }

    private static EditText find(View view) {
        if (view instanceof EditText) return (EditText) view;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = find(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
