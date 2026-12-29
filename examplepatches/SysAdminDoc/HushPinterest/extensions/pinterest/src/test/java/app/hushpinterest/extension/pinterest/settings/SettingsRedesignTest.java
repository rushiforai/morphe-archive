/*
 * Copyright 2026 HushPinterest contributors
 *
 * Checks the rows of HushGram's 2026-12-28 settings redesign
 * (https://github.com/SysAdminDoc/HushGram, GPL-3.0, SettingsRedesignTest.java), by way of
 * HushThreads (https://github.com/SysAdminDoc/HushThreads): a category's rows start with their
 * names, the ? is a plain mark in the hint grey, a switch sits on its name's line, the main page's
 * bottom rows are their names alone and a lone line is a note on the page.
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.preference.Preference;
import android.view.View;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.EnumSet;

import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.PauseForTests;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w390dp-h844dp-night-xhdpi")
@SuppressWarnings("deprecation")
public class SettingsRedesignTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private ActivityController<Activity> controller;
    private HushPinterestPreferenceFragment page;
    private SettingsDialog dialog;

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
        PauseForTests.resume();
    }

    /**
     * A switch on a category's card starts with its name: no icon in front, and its ? is a plain
     * question mark in the hint grey with nothing behind it. A switch Pinterest can see has no icon
     * either; its red ! leads the line under the name.
     */
    @Test public void aCategorysRowsStartWithTheirNamesAndThePlainMark() {
        for (String key : new String[] {Settings.HIDE_ADS.key, Settings.DISABLE_ANALYTICS.key}) {
            View view = bound(page.findPreference(key));
            View icon = view.findViewById(android.R.id.icon);
            boolean shown = icon != null && icon.getVisibility() == View.VISIBLE
                    && ((View) icon.getParent()).getVisibility() == View.VISIBLE;
            assertFalse(key + " starts with an icon", shown);
            TextView title = view.findViewById(android.R.id.title);
            assertEquals(key + "'s name doesn't start the row", 0, left(title, view) - view.getPaddingStart());
            Object mark = title.getCompoundDrawablesRelative()[2];
            assertTrue(key + " has no ?", mark instanceof DescriptionInfo.Mark);
            assertEquals(key + "'s ? isn't hint grey", ScreenColors.DEFAULT.hint, ((DescriptionInfo.Mark) mark).color);
        }
    }

    /**
     * With its description behind the ?, a switch sits at the end of its name's line, so the row is
     * one line tall. With a line under the name (the red one here), that line and the name keep the
     * switch's width and 8 dp more clear.
     */
    @Test public void aSwitchSitsOnItsNamesLineAndTheTextKeepsClearOfIt() {
        View alone = bound(page.findPreference(Settings.HIDE_ADS.key));
        TextView name = alone.findViewById(android.R.id.title);
        View toggle = alone.findViewById(android.R.id.switch_widget);
        assertEquals("something shows under the name", View.GONE, alone.findViewById(android.R.id.summary).getVisibility());
        assertEquals("the switch isn't on the name's line", top(name, alone) + name.getHeight() / 2f,
                top(toggle, alone) + toggle.getHeight() / 2f, dp(2));
        assertTrue("the row takes more than one line: " + alone.getHeight(), alone.getHeight() <= dp(56 + 2 * ScreenColors.CARD_GAP_DP));

        View marked = bound(page.findPreference(Settings.DISABLE_ANALYTICS.key));
        TextView line = marked.findViewById(android.R.id.summary);
        View markedToggle = marked.findViewById(android.R.id.switch_widget);
        assertEquals(View.VISIBLE, line.getVisibility());
        View text = (View) line.getParent();
        int clear = left(markedToggle, marked) - (left(text, marked) + text.getWidth());
        assertTrue("the text comes within " + clear + " px of the switch", clear >= dp(8));
    }

    /**
     * Report a problem, Export settings and Import settings at the bottom of the main page are
     * their names alone, with what each does behind its ?. A line put there later shows.
     */
    @Test public void theRowsUnderTheCategoriesKeepWhatTheyreForBehindTheirMark() {
        for (String key : new String[] {SettingsNavigation.REPORT, "action_export_settings", "action_import_settings"}) {
            int at = position(key);
            assertTrue(key + " isn't on the main page", at >= 0);
            View view = shown(at);
            assertEquals(key + ": a line under the name", View.GONE, view.findViewById(android.R.id.summary).getVisibility());
            TextView title = view.findViewById(android.R.id.title);
            assertTrue(key + ": what it's for isn't behind a ?",
                    title.getCompoundDrawablesRelative()[2] instanceof DescriptionInfo.Mark);
        }
        Preference report = (Preference) list().getItemAtPosition(position(SettingsNavigation.REPORT));
        report.setSummary("Opened in your browser");
        View result = shown(position(SettingsNavigation.REPORT));
        assertEquals("a later line doesn't show", View.VISIBLE, result.findViewById(android.R.id.summary).getVisibility());
        assertNull("the later line has a ?", ((TextView) result.findViewById(android.R.id.title)).getCompoundDrawablesRelative()[2]);
    }

    /** A plain line a card would hold alone is a grey note on the page; a row a tap opens keeps its card. */
    @Test public void aLoneLineIsANoteOnThePageNotACard() {
        Activity context = controller.get();
        android.preference.PreferenceScreen screen = page.getPreferenceManager().createPreferenceScreen(context);
        android.preference.PreferenceCategory group = new android.preference.PreferenceCategory(context);
        screen.addPreference(group);
        Preference line = SettingsRows.info(context, "Board folders isn't in this build", "Patch it in to use it.");
        group.addPreference(line);
        assertTrue(ScreenColors.note(line, true, true));
        assertFalse("a line that shares its card", ScreenColors.note(line, true, false));
        View note = line.getView(null, new android.widget.FrameLayout(context));
        ScreenColors.DEFAULT.paintNote(note);
        assertNull("a card round it", note.getBackground());
        assertEquals("its name isn't in the labels' grey", Integer.toHexString(ScreenColors.DEFAULT.summary),
                Integer.toHexString(((TextView) note.findViewById(android.R.id.title)).getCurrentTextColor()));
        line.setSelectable(true);
        assertFalse("a row a tap opens lost its card", ScreenColors.note(line, true, true));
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
        view.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        view.layout(0, 0, 780, view.getMeasuredHeight());
        return view;
    }

    private static int left(View view, View row) {
        int x = 0;
        for (View at = view; at != row; at = (View) at.getParent()) x += at.getLeft();
        return x;
    }

    private static int top(View view, View row) {
        int y = 0;
        for (View at = view; at != row; at = (View) at.getParent()) y += at.getTop();
        return y;
    }

    private View bound(Preference row) {
        assertNotNull("the row isn't in the build", row);
        ListAdapter rows = page.getPreferenceScreen().getRootAdapter();
        ListView parent = dialog.getView().findViewById(android.R.id.list);
        for (int i = 0; i < rows.getCount(); i++) {
            if (rows.getItem(i) != row) continue;
            View view = rows.getView(i, null, parent);
            view.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            view.layout(0, 0, 780, view.getMeasuredHeight());
            return view;
        }
        throw new AssertionError(row.getKey() + " isn't in the list");
    }

    private int dp(int value) {
        return Math.round(value * controller.get().getResources().getDisplayMetrics().density);
    }
}
