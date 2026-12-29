/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Checks the switch rows HushThreads took from HushGram's settings screen
 * (https://github.com/SysAdminDoc/HushGram, GPL-3.0): the ? that holds a description, the sheet it
 * opens with its Off and On pictures, the red ! with "Meta can see this." and the pill switch.
 */
package app.morphe.extension.hushthreads.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Dialog;
import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.TwoStatePreference;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.settings.PauseForTests;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w390dp-h844dp-night-xhdpi")
@SuppressWarnings("deprecation")
public class SwitchHelpTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    /** The red line, led by the red ! drawn over its "!". */
    private static final String LINE = "! Meta can see this.";
    private ActivityController<Activity> controller;
    private SettingsDialog dialog;
    private HushThreadsPreferenceFragment page;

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
        Settings.HIDE_ADS.resetToDefault();
        SettingPictures.forgetFailuresForTests();
        PauseForTests.resume();
    }

    /**
     * The eight switches that change what Threads tells Meta end with one red line, "Meta can see
     * this." led by a red ! drawn inline, and no icon at their start. No other switch says it.
     */
    @Test public void theSwitchesMetaCanSeeEndWithTheRedLine() {
        assertEquals(8, MetaSees.KEYS.size());
        int marked = 0;
        for (TwoStatePreference row : switches()) {
            View view = bound(row);
            TextView summary = view.findViewById(android.R.id.summary);
            CharSequence text = summary == null ? "" : summary.getText();
            String words = text.toString();
            if (!MetaSees.KEYS.contains(row.getKey())) {
                assertFalse(row.getKey() + " says Meta can see it", words.contains(LINE));
                continue;
            }
            marked++;
            assertEquals(row.getKey(), View.VISIBLE, summary.getVisibility());
            assertTrue(row.getKey() + ": " + words, words.endsWith(LINE));
            if (DescriptionInfo.behindInfo(row) && row.isEnabled()) {
                assertEquals(row.getKey() + " shows its description beside the ?", LINE, words);
            }
            Spanned spans = (Spanned) text;
            ForegroundColorSpan[] red = spans.getSpans(words.length() - 1, words.length(), ForegroundColorSpan.class);
            assertEquals(row.getKey(), 1, red.length);
            assertEquals(row.getKey(), ScreenColors.DEFAULT.danger, red[0].getForegroundColor());
            assertEquals("only the line is red on " + row.getKey(), words.length() - LINE.length(), spans.getSpanStart(red[0]));
            int bangAt = words.length() - LINE.length();
            MetaSees.BangSpan[] bang = spans.getSpans(bangAt, bangAt + 1, MetaSees.BangSpan.class);
            assertEquals(row.getKey() + " has no red ! in its line", 1, bang.length);
            assertEquals(ScreenColors.DEFAULT.danger, bang[0].color);
            assertEquals(bangAt, spans.getSpanStart(bang[0]));
            ImageView icon = view.findViewById(android.R.id.icon);
            assertFalse(row.getKey() + " still wears a ! for its icon",
                    icon != null && icon.getDrawable() instanceof MetaSees.Bang);
            View iconFrame = icon == null ? null : (View) icon.getParent();
            assertTrue(row.getKey() + " leads with an icon", iconFrame == null || iconFrame.getVisibility() == View.GONE);
        }
        assertEquals("a switch Meta can see is missing from the full build", 8, marked);
    }

    /**
     * A switch with a description shows only its name and a ?. The description opens in a sheet,
     * from the ? or from a screen reader's "Show description", with a picture when the switch
     * changes how Threads looks, and Got it closes it. Nothing changes the switch on the way.
     */
    @Test public void aSwitchKeepsItsDescriptionBehindTheMarkAndItsSheetShowsIt() {
        TwoStatePreference row = (TwoStatePreference) page.findPreference(Settings.HIDE_ADS.key);
        assertTrue(DescriptionInfo.behindInfo(row));
        boolean before = Settings.HIDE_ADS.savedValue();
        View view = bound(row);
        TextView title = view.findViewById(android.R.id.title);
        assertEquals("the description shows under the name", View.GONE,
                view.findViewById(android.R.id.summary).getVisibility());
        assertEquals("the ? is read out with the name", "Hide ads", String.valueOf(title.getContentDescription()));
        assertEquals("the name carries more than its words", "Hide ads", title.getText().toString());
        assertNotNull("the ? isn't at the end of the name", DescriptionInfo.mark(title));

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
        assertEquals(analytics.getSummary() + "\n" + LINE, words);
    }

    /** A switch that doesn't change how Threads looks gets its sheet without a picture. */
    @Test public void aSwitchWithNoPictureGetsItsSheetWithout() {
        Preference row = page.findPreference(Settings.SANITIZE_SHARING_LINKS.key);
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

    /**
     * Every picture belongs to a switch on the settings screen, and each one's On screen looks
     * different from its Off screen.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void everyPictureIsOfASwitchAndShowsWhatChanges() {
        int width = dp(PicturePair.SCREEN_WIDTH_DP);
        int height = dp(PicturePair.SCREEN_HEIGHT_DP);
        int count = 0;
        for (String key : Sketches.keys()) {
            count++;
            Preference row = page.findPreference(key);
            assertTrue(key + " isn't a switch on the screen", row instanceof TwoStatePreference);
            assertTrue(key + " has no ? for its picture", DescriptionInfo.behindInfo(row));
            View view = SettingPictures.view(controller.get(), key, row.getTitle());
            assertTrue(key + " has no picture", view instanceof PicturePair);
            PicturePair pair = (PicturePair) view;
            Bitmap off = pair.render(false, width, height);
            Bitmap on = pair.render(true, width, height);
            int changed = differing(off, 0, on, 0, width, height, false);
            assertTrue(key + " looks the same off and on (" + changed + " pixels apart)", changed >= 20);
            off.recycle();
            on.recycle();
        }
        assertEquals(35, count);
        assertNull(SettingPictures.view(controller.get(), Settings.SANITIZE_SHARING_LINKS.key, "Clean shared links"));
        assertNull(SettingPictures.view(controller.get(), null, "Nothing"));
    }

    /**
     * In a right-to-left language the pair reads from the right: Off on the right, On on the
     * left, and each screen drawn mirrored, as the app itself would be.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void rightToLeftPutsOnFirstAndMirrorsEachScreen() {
        ApplicationInfo app = controller.get().getApplicationInfo();
        int flags = app.flags;
        app.flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        try {
            Bitmap ltr = drawn(View.LAYOUT_DIRECTION_LTR);
            Bitmap rtl = drawn(View.LAYOUT_DIRECTION_RTL);
            int width = dp(PicturePair.SCREEN_WIDTH_DP);
            int second = width + dp(PicturePair.GAP_DP);
            int height = dp(PicturePair.SCREEN_HEIGHT_DP);
            // Left-to-right shows Off then On.
            int firstAsOn = differing(rtl, 0, ltr, second, width, height, true);
            int firstAsOff = differing(rtl, 0, ltr, 0, width, height, true);
            assertTrue("the left screen isn't On mirrored: " + firstAsOn + " against " + firstAsOff, firstAsOn < firstAsOff);
            int secondAsOff = differing(rtl, second, ltr, 0, width, height, true);
            int secondAsOn = differing(rtl, second, ltr, second, width, height, true);
            assertTrue("the right screen isn't Off mirrored: " + secondAsOff + " against " + secondAsOn, secondAsOff < secondAsOn);
            ltr.recycle();
            rtl.recycle();
        } finally {
            app.flags = flags;
        }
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

    /** The pair for Hide ads laid out in [direction] and drawn. */
    private Bitmap drawn(int direction) {
        PicturePair pair = (PicturePair) SettingPictures.view(controller.get(), Settings.HIDE_ADS.key, "Hide ads");
        assertNotNull(pair);
        pair.setLayoutDirection(direction);
        int any = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        pair.measure(any, any);
        pair.layout(0, 0, pair.getMeasuredWidth(), pair.getMeasuredHeight());
        assertEquals(direction, pair.getLayoutDirection());
        Bitmap image = Bitmap.createBitmap(pair.getMeasuredWidth(), pair.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        pair.draw(new Canvas(image));
        return image;
    }

    /**
     * How many pixels of the [width] by [height] screen at [left] in [one] differ from the one at
     * [right] in [two], that one read back to front when [mirrored].
     */
    private static int differing(Bitmap one, int left, Bitmap two, int right, int width, int height, boolean mirrored) {
        int count = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int a = one.getPixel(left + x, y);
                int b = two.getPixel(right + (mirrored ? width - 1 - x : x), y);
                if (Math.abs(Color.red(a) - Color.red(b)) > 24 || Math.abs(Color.green(a) - Color.green(b)) > 24
                        || Math.abs(Color.blue(a) - Color.blue(b)) > 24) count++;
            }
        }
        return count;
    }

    /** [row] as the settings list binds it. */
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
