/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Checks the switch rows taken from HushGram's settings screen
 * (https://github.com/SysAdminDoc/HushGram, GPL-3.0): the ? that holds a description, the sheet it
 * opens with its Off and On pictures, the red ! with "Pinterest can see this." and the pill switch.
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.TwoStatePreference;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.PauseForTests;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w390dp-h844dp-night-xhdpi")
@SuppressWarnings("deprecation")
public class SwitchHelpTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private static final String LINE = "Pinterest can see this.";
    private ActivityController<Activity> controller;
    private SettingsDialog dialog;
    private HushPinterestPreferenceFragment page;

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
        PatchFamily.capabilitiesForTests = null;
        Settings.HIDE_ADS.resetToDefault();
        SettingPictures.forgetFailuresForTests();
        PauseForTests.resume();
    }

    /**
     * The four switches that change what the app tells Pinterest end with a red "Pinterest can see
     * this." led by a red ! drawn in the line, and start with their names like every other row. No
     * other switch says it.
     */
    @Test public void theSwitchesPinterestCanSeeEndWithTheRedLine() {
        assertEquals(4, PinterestSees.KEYS.size());
        int marked = 0;
        for (TwoStatePreference row : switches()) {
            View view = bound(row);
            TextView summary = view.findViewById(android.R.id.summary);
            CharSequence text = summary == null ? "" : summary.getText();
            String words = text.toString();
            if (!PinterestSees.KEYS.contains(row.getKey())) {
                assertFalse(row.getKey() + " says Pinterest can see it", words.contains(LINE));
                continue;
            }
            marked++;
            assertEquals(row.getKey(), View.VISIBLE, summary.getVisibility());
            assertTrue(row.getKey() + ": " + words, words.endsWith(LINE));
            String shown = PinterestSees.BANG + " " + LINE;
            if (DescriptionInfo.behindInfo(row) && row.isEnabled()) {
                assertEquals(row.getKey() + " shows its description beside the ?", shown, words);
            }
            Spanned spans = (Spanned) text;
            ForegroundColorSpan[] red = spans.getSpans(words.length() - 1, words.length(), ForegroundColorSpan.class);
            assertEquals(row.getKey(), 1, red.length);
            assertEquals(row.getKey(), ScreenColors.DEFAULT.danger, red[0].getForegroundColor());
            int start = words.length() - shown.length();
            assertEquals("only the line is red on " + row.getKey(), start, spans.getSpanStart(red[0]));
            // The ! is drawn in the line, in front of its words, where the row's icon was before.
            PinterestSees.BangSpan[] bang = spans.getSpans(start, start + 1, PinterestSees.BangSpan.class);
            assertEquals(row.getKey() + " has no red !", 1, bang.length);
            assertEquals(ScreenColors.DEFAULT.danger, bang[0].color);
            assertEquals(start, spans.getSpanStart(bang[0]));
            View icon = view.findViewById(android.R.id.icon);
            assertFalse(row.getKey() + " still starts with an icon", icon != null && icon.getVisibility() == View.VISIBLE
                    && ((View) icon.getParent()).getVisibility() == View.VISIBLE);
        }
        assertEquals("a switch Pinterest can see is missing from the full build", 4, marked);
    }

    /**
     * A switch with a description shows only its name and a ?. The description opens in a sheet,
     * from the ? or from a screen reader's "Show description", with a picture when the switch
     * changes how Pinterest looks, and Got it closes it. Nothing changes the switch on the way.
     */
    @Test public void aSwitchKeepsItsDescriptionBehindTheMarkAndItsSheetShowsIt() {
        TwoStatePreference row = (TwoStatePreference) page.findPreference(Settings.HIDE_ADS.key);
        assertTrue(DescriptionInfo.behindInfo(row));
        boolean before = Settings.HIDE_ADS.savedValue();
        View view = bound(row);
        TextView title = view.findViewById(android.R.id.title);
        assertEquals("the description shows under the name", View.GONE,
                view.findViewById(android.R.id.summary).getVisibility());
        assertEquals("the name isn't alone in its text", "Hide ads", title.getText().toString());
        assertNull("a screen reader reads something else than the name", title.getContentDescription());
        assertTrue("no ? at the end of the name's line",
                title.getCompoundDrawablesRelative()[2] instanceof DescriptionInfo.Mark);
        View toggle = view.findViewById(android.R.id.switch_widget);
        int gap = left(toggle, view) - left(title, view) - title.getWidth();
        assertTrue("the ? sits " + gap + " px from the switch", gap >= 0 && gap <= 2 * dp(16));

        AccessibilityNodeInfo info = view.createAccessibilityNodeInfo();
        assertEquals(Switch.class.getName(), String.valueOf(info.getClassName()));
        AccessibilityNodeInfo.AccessibilityAction show = null;
        for (AccessibilityNodeInfo.AccessibilityAction action : info.getActionList()) {
            if (action.getId() == DescriptionInfo.SHOW_ACTION) show = action;
        }
        assertNotNull("a screen reader has no way to the description", show);
        assertEquals("Show description", String.valueOf(show.getLabel()));
        assertTrue(view.performAccessibilityAction(DescriptionInfo.SHOW_ACTION, null));
        ShadowLooper.idleMainLooper();

        Dialog sheet = ShadowDialog.getLatestDialog();
        assertNotNull("no sheet", sheet);
        assertTrue(sheet.isShowing());
        assertEquals("Hide ads", HelpSheet.title(sheet).getText().toString());
        assertTrue(HelpSheet.title(sheet).isAccessibilityHeading());
        assertEquals(String.valueOf(row.getSummary()), HelpSheet.text(sheet).getText().toString());
        View picture = HelpSheet.picture(sheet);
        assertTrue("no picture for Hide ads", picture instanceof PicturePair);
        assertEquals("Picture: Hide ads, Off, then On", String.valueOf(picture.getContentDescription()));
        TextView gotIt = HelpSheet.gotIt(sheet);
        assertEquals("Got it", gotIt.getText().toString());
        assertTrue(gotIt.performClick());
        ShadowLooper.idleMainLooper();
        assertFalse("Got it left the sheet open", sheet.isShowing());
        assertEquals("opening the sheet changed the switch", before, Settings.HIDE_ADS.savedValue());
        assertEquals(before, row.isChecked());
    }

    /** With a screen reader exploring by touch, the description stays under the name, and the red line under it. */
    @Test public void aScreenReaderExploringByTouchKeepsTheDescriptionUnderTheName() {
        AccessibilityManager a11y = controller.get().getSystemService(AccessibilityManager.class);
        Shadows.shadowOf(a11y).setEnabled(true);
        Shadows.shadowOf(a11y).setTouchExplorationEnabled(true);
        Preference hideAds = page.findPreference(Settings.HIDE_ADS.key);
        TextView summary = bound(hideAds).findViewById(android.R.id.summary);
        assertEquals(View.VISIBLE, summary.getVisibility());
        assertEquals(String.valueOf(hideAds.getSummary()), summary.getText().toString());

        Preference analytics = page.findPreference(Settings.DISABLE_ANALYTICS.key);
        String words = ((TextView) bound(analytics).findViewById(android.R.id.summary)).getText().toString();
        assertEquals(analytics.getSummary() + "\n" + PinterestSees.BANG + " " + LINE, words);
    }

    /** A switch that doesn't change how Pinterest looks gets its sheet without a picture. */
    @Test public void aSwitchWithNoPictureGetsItsSheetWithout() {
        Preference row = page.findPreference(Settings.STRIP_LINK_TRACKING.key);
        assertNotNull(row);
        assertFalse(SettingPictures.has(row.getKey()));
        assertTrue(DescriptionInfo.behindInfo(row));
        DescriptionInfo.open(controller.get(), row);
        ShadowLooper.idleMainLooper();
        Dialog sheet = ShadowDialog.getLatestDialog();
        assertEquals(String.valueOf(row.getTitle()), HelpSheet.title(sheet).getText().toString());
        assertEquals(String.valueOf(row.getSummary()), HelpSheet.text(sheet).getText().toString());
        assertNull("a picture of nothing", HelpSheet.picture(sheet));
        sheet.dismiss();
    }

    /** A switch is a 52 by 32 dp pill with a round 24 dp knob, green under the knob while on. */
    @Test public void aSwitchIsAPillWithARoundKnob() {
        View view = bound(page.findPreference(Settings.HIDE_ADS.key));
        Switch toggle = view.findViewById(android.R.id.switch_widget);
        assertNotNull("no switch on the row", toggle);
        assertEquals(dp(52), toggle.getSwitchMinWidth());
        GradientDrawable pill = (GradientDrawable) ((LayerDrawable) toggle.getTrackDrawable()).getDrawable(0);
        assertEquals(dp(52), pill.getIntrinsicWidth());
        assertEquals(dp(32), pill.getIntrinsicHeight());
        assertEquals(dp(16), pill.getCornerRadius(), 0.5f);
        LayerDrawable thumb = (LayerDrawable) toggle.getThumbDrawable();
        assertEquals(dp(24), thumb.getLayerWidth(0));
        assertEquals(dp(24), thumb.getLayerHeight(0));
        assertEquals(GradientDrawable.OVAL, ((GradientDrawable) thumb.getDrawable(0)).getShape());
        int[] on = {android.R.attr.state_enabled, android.R.attr.state_checked};
        assertEquals(ScreenColors.DEFAULT.switchOn, toggle.getTrackTintList().getColorForState(on, Color.TRANSPARENT));
    }

    /** [row] as the settings list binds it. */
    /**
     * A switch greyed out by another one still opens its sheet from its ?, which says what to turn
     * on first. A touch on its name does nothing, and the switch stays as it was.
     */
    @Test public void aGreyedOutSwitchStillOpensItsSheet() {
        TwoStatePreference row = (TwoStatePreference) page.findPreference(Settings.HIDE_ADS.key);
        boolean before = Settings.HIDE_ADS.savedValue();
        row.setEnabled(false);
        TextView title = bound(row).findViewById(android.R.id.title);
        assertEquals(ScreenColors.titleWhenDisabled(ScreenColors.DEFAULT.title)
                .getColorForState(new int[0], 0), title.getCurrentTextColor());
        Dialog settings = ShadowDialog.getLatestDialog();
        assertFalse("a touch on the name was taken", press(title, dp(8)));
        assertSame("the name opened the sheet", settings, ShadowDialog.getLatestDialog());

        assertTrue(press(title, title.getWidth() - dp(8)));
        Dialog sheet = ShadowDialog.getLatestDialog();
        assertNotSame("the ? of a greyed-out switch opens nothing", settings, sheet);
        assertEquals("Hide ads", HelpSheet.title(sheet).getText().toString());
        assertEquals(String.valueOf(row.getSummary()), HelpSheet.text(sheet).getText().toString());
        assertEquals(before, Settings.HIDE_ADS.savedValue());
    }

    /** Whether [view] took a tap at [x] across it. */
    private static boolean press(View view, float x) {
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, view.getHeight() / 2f, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 50, MotionEvent.ACTION_UP, x, view.getHeight() / 2f, 0);
        boolean taken = view.dispatchTouchEvent(down);
        view.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
        ShadowLooper.idleMainLooper();
        return taken;
    }

    private static int left(View view, View row) {
        int x = 0;
        for (View at = view; at != row; at = (View) at.getParent()) x += at.getLeft();
        return x;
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

    /** Every switch on the screen. */
    private List<TwoStatePreference> switches() {
        List<TwoStatePreference> found = new ArrayList<>();
        collect(page.getPreferenceScreen(), found);
        assertFalse("no switches", found.isEmpty());
        return found;
    }

    private static void collect(PreferenceGroup group, List<TwoStatePreference> found) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup) collect((PreferenceGroup) row, found);
            else if (row instanceof TwoStatePreference && row.hasKey()) found.add((TwoStatePreference) row);
        }
    }

    private int dp(int value) {
        return Math.round(value * controller.get().getResources().getDisplayMetrics().density);
    }
}
