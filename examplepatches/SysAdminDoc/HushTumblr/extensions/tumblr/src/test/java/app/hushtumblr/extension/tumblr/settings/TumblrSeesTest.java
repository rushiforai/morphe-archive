package app.hushtumblr.extension.tumblr.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.preference.Preference;
import android.preference.SwitchPreference;
import android.text.Spanned;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.SettingsContextRule;

/**
 * The red "!" and the red "Tumblr can see this." on a switch whose change reaches Tumblr's
 * servers, and on no other: on its page, in the long list and in search, with its description
 * behind the "?" or in place.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class TumblrSeesTest {
    private static final String LINE = "Tumblr can see this.";
    /** The line as a marked row shows it, after the red ! it's drawn over. */
    private static final String MARKED = TumblrSees.BANG + " " + LINE;

    @Rule public final SettingsContextRule context = new SettingsContextRule();
    private ActivityController<Activity> controller;
    private SettingsDialog dialog;
    private HushTumblrPreferenceFragment page;

    @After public void close() {
        if (controller != null) controller.close();
        DescriptionInfo.searching = false;
        SettingsNavigation.CATEGORY_PAGES.resetToDefault();
        PatchFamily.inBuildForTests = null;
    }

    private void open() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        controller = Robolectric.buildActivity(Activity.class).setup();
        dialog = new SettingsDialog();
        dialog.show(controller.get().getFragmentManager(), "hushtumblr_settings");
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        page = (HushTumblrPreferenceFragment) dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertNotNull(page);
    }

    private ListView list() {
        return dialog.getView().findViewById(android.R.id.list);
    }

    /** The row at [position] as the list draws it, through the screen's own adapter. */
    private View drawn(int position) {
        View row = list().getAdapter().getView(position, null, list());
        row.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        row.layout(0, 0, row.getMeasuredWidth(), row.getMeasuredHeight());
        return row;
    }

    /** Checks every switch in the list as drawn, and answers the marked keys it met. */
    private Set<String> checkSwitchesInView(boolean descriptionsInPlace) {
        Set<String> met = new HashSet<>();
        for (int i = 0; i < list().getCount(); i++) {
            Object item = list().getItemAtPosition(i);
            if (!(item instanceof SwitchPreference)) continue;
            SwitchPreference row = (SwitchPreference) item;
            View view = drawn(i);
            if (TumblrSees.KEYS.contains(row.getKey())) {
                met.add(row.getKey());
                assertMarked(row, view, descriptionsInPlace);
            } else {
                assertUnmarked(row, view);
            }
        }
        return met;
    }

    private static void assertMarked(Preference row, View view, boolean descriptionInPlace) {
        int red = row.isEnabled() ? TumblrSees.red() : ScreenColors.half(TumblrSees.red());
        // A category's rows start with their names: the red ! leads the line, not the row.
        ImageView icon = view.findViewById(android.R.id.icon);
        assertFalse(row.getKey() + ": an icon at the row's start", icon != null && icon.isShown());
        TextView summary = view.findViewById(android.R.id.summary);
        assertEquals(row.getKey(), View.VISIBLE, summary.getVisibility());
        // A row that can't be used yet keeps its description in sight, as a search does.
        boolean inPlace = (descriptionInPlace || !row.isEnabled()) && !TextUtils.isEmpty(row.getSummary());
        String expected = inPlace ? row.getSummary() + "\n" + MARKED : MARKED;
        assertEquals(row.getKey(), expected, summary.getText().toString());
        Spanned text = (Spanned) summary.getText();
        TumblrSees.Line[] lines = text.getSpans(0, text.length(), TumblrSees.Line.class);
        assertEquals(1, lines.length);
        int start = text.length() - MARKED.length();
        assertEquals("only the last line is red", start, text.getSpanStart(lines[0]));
        assertEquals(text.length(), text.getSpanEnd(lines[0]));
        assertEquals(red, lines[0].getForegroundColor());
        TumblrSees.BangSpan[] bangs = text.getSpans(0, text.length(), TumblrSees.BangSpan.class);
        assertEquals(row.getKey() + ": one red !", 1, bangs.length);
        assertEquals("the ! starts the line", start, text.getSpanStart(bangs[0]));
        assertEquals(red, bangs[0].color);
        // The row's own summary stays its own, so a search finds what it always found.
        assertFalse(String.valueOf(row.getSummary()).contains(LINE));
    }

    private static void assertUnmarked(Preference row, View view) {
        TextView summary = view.findViewById(android.R.id.summary);
        assertFalse(row.getKey() + " says Tumblr can see it", summary.getText().toString().contains(LINE));
        CharSequence text = summary.getText();
        assertFalse(row.getKey() + " has the red !", text instanceof Spanned
                && ((Spanned) text).getSpans(0, text.length(), TumblrSees.BangSpan.class).length > 0);
    }

    /** The seven switches whose change goes to Tumblr, and nothing that only changes this phone's screen. */
    @Test public void theMarkedSwitchesAreTheOnesTumblrCanSee() {
        Set<String> expected = new HashSet<>();
        expected.add(Settings.DISABLE_ANALYTICS.key);
        expected.add(Settings.HIDE_ADVERTISING_ID.key);
        expected.add(Settings.SHARPER_IMAGES.key);
        expected.add(Settings.SHOW_MUTUAL_MARKERS.key);
        expected.add(Settings.REVEAL_ALLOWED_MATURE_CONTENT.key);
        expected.add(Settings.MORE_IMAGES_PER_POST.key);
        expected.add(Settings.FULL_SCREEN_STAYS_ON_BLOG.key);
        assertEquals(expected, TumblrSees.KEYS);
        assertFalse(TumblrSees.KEYS.contains(Settings.HIDE_ADS.key));
        assertEquals(LINE, TumblrSees.line());
        assertEquals(LINE, L10n.t("Tumblr can see this."));
    }

    /** On each page, behind the "?", a marked switch keeps only its red line in sight. */
    @Test public void everyMarkedSwitchCarriesTheMarkOnItsPage() {
        open();
        Set<String> met = new HashSet<>();
        for (Preference section : page.sections()) {
            assertTrue(page.navigation.open(section));
            met.addAll(checkSwitchesInView(false));
            assertTrue(page.navigation.back());
        }
        assertEquals("every marked switch is on a page", TumblrSees.KEYS, met);
    }

    /** The long list draws the same rows, so it shows the same marks. */
    @Test public void theLongListShowsTheSameMarks() {
        SettingsNavigation.CATEGORY_PAGES.save(false);
        open();
        assertEquals(TumblrSees.KEYS, checkSwitchesInView(false));
    }

    /** A search shows descriptions in place, with the red line after them. */
    @Test public void searchShowsTheDescriptionThenTheLine() {
        open();
        EditText search = findSearch(dialog.getView());
        assertNotNull(search);
        search.setText("advertising");
        ShadowLooper.idleMainLooper();
        assertTrue(checkSwitchesInView(true).contains(Settings.HIDE_ADVERTISING_ID.key));
    }

    /** A row bound again into its own view, as a list does, still has the line once. */
    @Test public void bindingAgainDoesntDoubleTheLine() {
        open();
        Preference row = page.findPreference(Settings.HIDE_ADVERTISING_ID.key);
        FrameLayout parent = new FrameLayout(controller.get());
        View view = row.getView(null, parent);
        view = row.getView(view, parent);
        view = row.getView(view, parent);
        assertEquals(MARKED, ((TextView) view.findViewById(android.R.id.summary)).getText().toString());
    }

    /** A view handed from a marked row to an unmarked one shows only the unmarked row. */
    @Test public void aRecycledViewGoesBackForARowTumblrCantSee() {
        open();
        Preference marked = page.findPreference(Settings.HIDE_ADVERTISING_ID.key);
        Preference plain = page.findPreference(Settings.HIDE_ADS.key);
        FrameLayout parent = new FrameLayout(controller.get());
        View view = marked.getView(null, parent);
        view = plain.getView(view, parent);
        assertUnmarked(plain, view);
    }

    private static EditText findSearch(View view) {
        if (view instanceof EditText) return (EditText) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = findSearch(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
