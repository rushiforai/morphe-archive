/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Checks the switch rows HushThreads took from HushGram's settings screen
 * (https://github.com/SysAdminDoc/HushGram, GPL-3.0): the ? that holds a description, the sheet it
 * opens with its Off and On pictures, the red ! with "Telegram can see this." and the pill switch.
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Dialog;
import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.TwoStatePreference;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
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

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.misc.ListBackground;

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
    private static final String LINE = "Telegram can see this.";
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
        Settings.AMOLED_BLACK.resetToDefault();
        SettingPictures.forgetFailuresForTests();
        PauseForTests.resume();
    }

    /**
     * The switches that change what the app tells Telegram end with a red "! Telegram can see this.",
     * the ! drawn inline, and no icon. No other switch says it.
     */
    @Test public void theSwitchesTelegramCanSeeEndWithTheRedLine() {
        // Each of these holds back, fakes or changes something the servers are sent.
        for (BooleanSetting setting : new BooleanSetting[]{Settings.GHOST_READ_AFTER_SEND, Settings.FAKE_TYPING,
                Settings.RECEIVE_ONLY, Settings.POWER_OFF_ACCOUNTS, Settings.KEEP_TIMED_MEDIA, Settings.LOCAL_DRAFTS,
                Settings.LOCAL_SEARCH, Settings.QUIET_SIGN_UP, Settings.UNIFIED_PUSH}) {
            assertTrue(setting.key + " has no red !", TelegramSees.KEYS.contains(setting.key));
        }
        assertEquals(22, TelegramSees.KEYS.size());
        int marked = 0;
        for (TwoStatePreference row : switches()) {
            View view = bound(row);
            TextView summary = view.findViewById(android.R.id.summary);
            CharSequence text = summary == null ? "" : summary.getText();
            String words = text.toString();
            if (!TelegramSees.KEYS.contains(row.getKey())) {
                assertFalse(row.getKey() + " says Telegram can see it", words.contains(LINE));
                continue;
            }
            marked++;
            assertEquals(row.getKey(), View.VISIBLE, summary.getVisibility());
            assertTrue(row.getKey() + ": " + words, words.endsWith(LINE));
            if (DescriptionInfo.behindInfo(row) && row.isEnabled()) {
                assertEquals(row.getKey() + " shows its description beside the ?", "! " + LINE, words);
            }
            Spanned spans = (Spanned) text;
            ForegroundColorSpan[] red = spans.getSpans(words.length() - 1, words.length(), ForegroundColorSpan.class);
            assertEquals(row.getKey(), 1, red.length);
            assertEquals(row.getKey(), ScreenColors.DEFAULT.danger, red[0].getForegroundColor());
            int start = words.length() - LINE.length() - 2;
            assertEquals("only the line is red on " + row.getKey(), start, spans.getSpanStart(red[0]));
            TelegramSees.BangSpan[] bang = spans.getSpans(start, start + 1, TelegramSees.BangSpan.class);
            assertEquals(row.getKey() + " has no red ! leading its line", 1, bang.length);
            assertEquals(ScreenColors.DEFAULT.danger, bang[0].color);
            View icon = view.findViewById(android.R.id.icon);
            boolean iconShows = icon != null;
            for (View at = icon; iconShows && at != view; at = (View) at.getParent()) iconShows = at.getVisibility() == View.VISIBLE;
            assertFalse(row.getKey() + " still shows an icon", iconShows);
        }
        assertEquals("a switch Telegram can see is missing from the full build", 22, marked);
    }

    /**
     * A switch with a description shows only its name and a ?. The description opens in a sheet,
     * from the ? or from a screen reader's "Show description", with a picture when the switch
     * changes how Telegram looks, and Got it closes it. Nothing changes the switch on the way.
     */
    @Test public void aSwitchKeepsItsDescriptionBehindTheMarkAndItsSheetShowsIt() {
        TwoStatePreference row = (TwoStatePreference) page.findPreference(Settings.AMOLED_BLACK.key);
        assertTrue(DescriptionInfo.behindInfo(row));
        boolean before = Settings.AMOLED_BLACK.savedValue();
        View view = bound(row);
        TextView title = view.findViewById(android.R.id.title);
        assertEquals("the description shows under the name", View.GONE,
                view.findViewById(android.R.id.summary).getVisibility());
        assertEquals("the ? is read out with the name", "AMOLED black", String.valueOf(title.getContentDescription()));
        Spanned shown = (Spanned) title.getText();
        ImageSpan[] marks = shown.getSpans(0, shown.length(), ImageSpan.class);
        assertEquals(1, marks.length);
        assertTrue(marks[0].getDrawable() instanceof DescriptionInfo.Mark);
        assertEquals("the ? isn't at the end of the name", shown.length(), shown.getSpanEnd(marks[0]));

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
        assertEquals("AMOLED black", HelpSheet.title(sheet).getText().toString());
        assertTrue(HelpSheet.title(sheet).isAccessibilityHeading());
        assertEquals(String.valueOf(row.getSummary()), HelpSheet.text(sheet).getText().toString());
        View picture = HelpSheet.picture(sheet);
        assertTrue("no picture for AMOLED black", picture instanceof PicturePair);
        assertEquals("Picture: AMOLED black, Off, then On", String.valueOf(picture.getContentDescription()));
        TextView gotIt = HelpSheet.gotIt(sheet);
        assertEquals("Got it", gotIt.getText().toString());
        assertTrue(gotIt.performClick());
        ShadowLooper.idleMainLooper();
        assertFalse("Got it left the sheet open", sheet.isShowing());
        assertEquals("opening the sheet changed the switch", before, Settings.AMOLED_BLACK.savedValue());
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
        assertEquals(analytics.getSummary() + "\n! " + LINE, words);
    }

    /** The sheet fills a phone's width, and stops where the dialogs do on a tablet or an unfolded phone. */
    @Test public void theSheetFillsAPhonesWidth() {
        assertEquals(android.view.ViewGroup.LayoutParams.MATCH_PARENT, sheetWidth());
    }

    @Test @Config(qualifiers = "w900dp-h700dp-night-xhdpi") public void theSheetStopsAtAReadableWidthOnAWideScreen() {
        assertEquals(Math.round(560 * controller.get().getResources().getDisplayMetrics().density), sheetWidth());
    }

    private int sheetWidth() {
        DescriptionInfo.open(controller.get(), page.findPreference(Settings.HIDE_ADS.key));
        ShadowLooper.idleMainLooper();
        Dialog sheet = ShadowDialog.getLatestDialog();
        int width = sheet.getWindow().getAttributes().width;
        sheet.dismiss();
        return width;
    }

    /** A switch that doesn't change how Telegram looks gets its sheet without a picture. */
    @Test public void aSwitchWithNoPictureGetsItsSheetWithout() {
        Preference row = page.findPreference(Settings.HIDE_ADS.key);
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
            // The picture behind the lists takes Android 13, so this phone has no row for it.
            boolean shown = !Settings.LIST_BACKGROUND.key.equals(key) || ListBackground.supported();
            if (shown) {
                assertTrue(key + " isn't a switch on the screen", row instanceof TwoStatePreference);
                assertTrue(key + " has no ? for its picture", DescriptionInfo.behindInfo(row));
            } else {
                assertNull(key + " shows on a phone that can't use it", row);
            }
            View view = SettingPictures.view(controller.get(), key, shown ? row.getTitle() : key);
            assertTrue(key + " has no picture", view instanceof PicturePair);
            PicturePair pair = (PicturePair) view;
            Bitmap off = pair.render(false, width, height);
            Bitmap on = pair.render(true, width, height);
            int changed = differing(off, 0, on, 0, width, height, false);
            assertTrue(key + " looks the same off and on (" + changed + " pixels apart)", changed >= 20);
            off.recycle();
            on.recycle();
        }
        assertEquals(90, count);
        assertNull(SettingPictures.view(controller.get(), Settings.HIDE_ADS.key, "Hide ads"));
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

    /** The pair for AMOLED black laid out in [direction] and drawn. */
    private Bitmap drawn(int direction) {
        PicturePair pair = (PicturePair) SettingPictures.view(controller.get(), Settings.AMOLED_BLACK.key, "AMOLED black");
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
