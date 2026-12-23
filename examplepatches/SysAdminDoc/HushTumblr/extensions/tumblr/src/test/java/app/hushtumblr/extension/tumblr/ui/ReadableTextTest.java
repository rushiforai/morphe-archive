/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.EnumSet;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * #24: the related tags under a trending topic are cut in half at a bigger text size, the text
 * typed when searching a blog can't be read over a bright header, and a long count under a post
 * puts its last digits on a second line.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ReadableTextTest {
    /** Tumblr's fixed tag height, 23.5 dp, on a screen with two pixels to the dp. */
    private static final int FIXED = 47;

    /** The tint Tumblr gives the box: white text at 20%. */
    private static final int TUMBLRS_TINT = 0x33FFFFFF;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private Context context;

    @Before
    public void aBuildWithThePatch() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        HookStatus.clear();
        context = Utils.getContext();
    }

    @After
    public void restore() {
        PauseForTests.resume();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.FIX_HARD_TO_READ_TEXT.resetToDefault();
        ReadableText.forgetCounts();
        HookStatus.clear();
    }

    /** What Compose's `TextAutoSize.StepBased` is handed: a min, a max and a step, each a TextUnit. */
    static final class AutoSize {
        final long min;
        final long max;
        final long step;

        AutoSize(long min, long max, long step) {
            this.min = min;
            this.max = max;
            this.step = step;
        }
    }

    /** Stands in for the auto size's companion, whose one (JJJ) method R8 renames. */
    static final class Sizes {
        public AutoSize a(long min, long max, long step) {
            return new AutoSize(min, max, step);
        }
    }

    /** 14 sp, the size Tumblr's footer style asks for, as Compose packs it. */
    private static final long FOURTEEN_SP = (1L << 32) | Float.floatToRawIntBits(14f);

    /** A count as Tumblr's formatter makes it: a new string each time it's drawn. */
    private static String count() {
        return new String(new char[] {'1', '2', '3', '.', '5', 'K'});
    }

    @Test
    public void aCountHandedInStaysOnOneLineAndStepsDownNoFurtherThanAThirdOfItsSize() {
        String count = count();
        ReadableText.engagementCount(count);
        Object fit = ReadableText.countAutoSize(count, new Sizes(), FOURTEEN_SP);
        assertTrue(String.valueOf(fit), fit instanceof AutoSize);
        AutoSize size = (AutoSize) fit;
        assertEquals("never bigger than the count's own size", FOURTEEN_SP, size.max);
        assertEquals("no smaller than a third of it", ReadableText.sp(14f / 3f), size.min);
        assertEquals("in Compose's own quarter-sp steps", ReadableText.sp(0.25f), size.step);
        assertEquals(1L << 32, size.min & ReadableText.UNIT_TYPE);
        assertEquals(1L << 32, size.step & ReadableText.UNIT_TYPE);
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(ReadableText.COUNT_FITTED + " 1"));
    }

    @Test
    public void textThatIsNoCountKeepsTumblrsWrappingEvenWhenItReadsTheSame() {
        String count = count();
        ReadableText.engagementCount(count);
        assertNull("an equal string drawn somewhere else isn't the count", ReadableText.countAutoSize(count(), new Sizes(), FOURTEEN_SP));
        assertNull(ReadableText.countAutoSize("Following", new Sizes(), FOURTEEN_SP));
        assertNull(ReadableText.countAutoSize(null, new Sizes(), FOURTEEN_SP));
        ReadableText.engagementCount("");
        assertNull("an empty count draws nothing to fit", ReadableText.countAutoSize("", new Sizes(), FOURTEEN_SP));
    }

    @Test
    public void aCountWhoseStyleHasNoSpSizeKeepsTumblrsText() {
        String count = count();
        ReadableText.engagementCount(count);
        long em = (2L << 32) | Float.floatToRawIntBits(1f);
        assertNull("an em size is only a share of another size", ReadableText.countAutoSize(count, new Sizes(), em));
        assertNull("no size at all", ReadableText.countAutoSize(count, new Sizes(), 0L));
        assertNull(ReadableText.countAutoSize(count, new Sizes(), (1L << 32) | Float.floatToRawIntBits(Float.NaN)));
        assertNull(ReadableText.countAutoSize(count, new Sizes(), (1L << 32) | Float.floatToRawIntBits(-14f)));
        assertNull("nothing to make the auto size with", ReadableText.countAutoSize(count, null, FOURTEEN_SP));
        assertNotNull(ReadableText.countAutoSize(count, new Sizes(), FOURTEEN_SP));
    }

    @Test
    public void aMakerOfAnotherShapeKeepsTumblrsTextAndIsReported() {
        String count = count();
        ReadableText.engagementCount(count);
        assertNull(ReadableText.countAutoSize(count, new Object(), FOURTEEN_SP));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(ReadableText.COUNT_STEP));
    }

    @Test
    public void onlyTheLatestCountsAreKept() {
        String oldest = count();
        ReadableText.engagementCount(oldest);
        String[] newer = new String[64];
        for (int n = 0; n < newer.length; n++) {
            newer[n] = count();
            ReadableText.engagementCount(newer[n]);
        }
        assertNull("64 newer counts push the oldest out", ReadableText.countAutoSize(oldest, new Sizes(), FOURTEEN_SP));
        assertNotNull(ReadableText.countAutoSize(newer[0], new Sizes(), FOURTEEN_SP));
        assertNotNull(ReadableText.countAutoSize(newer[63], new Sizes(), FOURTEEN_SP));
    }

    @Test
    public void aCountDrawnWhileTheSwitchIsOffDropsTheOnesFromBefore() throws Exception {
        String before = count();
        ReadableText.engagementCount(before);
        Settings.FIX_HARD_TO_READ_TEXT.save(false);
        ReadableText.engagementCount(count());
        Settings.FIX_HARD_TO_READ_TEXT.save(true);
        assertNull("the switch went off since it was drawn", ReadableText.countAutoSize(before, new Sizes(), FOURTEEN_SP));
        String later = count();
        ReadableText.engagementCount(later);
        assertNotNull("a count drawn with the switch back on", ReadableText.countAutoSize(later, new Sizes(), FOURTEEN_SP));
    }

    @Test
    public void countsDrawnOnAnotherThreadAreSeenByTheThreadThatDrawsTheText() throws Exception {
        String[] drawn = new String[1];
        Thread footer = new Thread(() -> {
            drawn[0] = count();
            ReadableText.engagementCount(drawn[0]);
        });
        footer.start();
        footer.join(10_000);
        assertNotNull(ReadableText.countAutoSize(drawn[0], new Sizes(), FOURTEEN_SP));
    }

    @Test
    public void withTheSwitchOffACountKeepsTumblrsWrapping() {
        String count = count();
        ReadableText.engagementCount(count);
        Settings.FIX_HARD_TO_READ_TEXT.save(false);
        assertNull(ReadableText.countAutoSize(count, new Sizes(), FOURTEEN_SP));
        String drawnWhileOff = count();
        ReadableText.engagementCount(drawnWhileOff);
        Settings.FIX_HARD_TO_READ_TEXT.save(true);
        assertNull("a count drawn while the switch was off isn't remembered",
                ReadableText.countAutoSize(drawnWhileOff, new Sizes(), FOURTEEN_SP));
    }

    /** A row of tabs [height] tall in a header with [around] for its height, with one name [text] pixels tall in it. */
    private static LinearLayout tabs(Context context, int height, int around, int text) {
        LinearLayout header = new LinearLayout(context);
        new FrameLayout(context).addView(header, new FrameLayout.LayoutParams(400, around));
        LinearLayout row = new LinearLayout(context);
        TextView name = new TextView(context);
        name.setText("Following");
        name.setTextSize(TypedValue.COMPLEX_UNIT_PX, text);
        row.addView(name, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        header.addView(row, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, height));
        return row;
    }

    /** Lays [row]'s header out as its screen would, and again after what the row asked for in between. */
    private static void lay(View row) {
        View around = (View) row.getParent().getParent();
        for (int pass = 0; pass < 3; pass++) {
            around.forceLayout();
            ((View) row.getParent()).forceLayout();
            row.forceLayout();
            around.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.EXACTLY));
            around.layout(0, 0, 400, 2000);
            ShadowLooper.idleMainLooper();
        }
    }

    /** Whether a row of tabs too short for its names grows. Also what PausedHooksTest asks. */
    public static boolean tabRowGrows(Context context) {
        LinearLayout row = tabs(context, 20, ViewGroup.LayoutParams.WRAP_CONTENT, 40);
        ReadableText.tabRow(row);
        lay(row);
        return row.getHeight() > 20;
    }

    @Test
    public void aRowOfTabsGrowsUntilItsNamesFit() {
        LinearLayout row = tabs(context, 20, ViewGroup.LayoutParams.WRAP_CONTENT, 40);
        row.setPadding(0, 3, 0, 4);
        ReadableText.tabRow(row);
        lay(row);
        TextView name = (TextView) row.getChildAt(0);
        assertEquals("the whole name shows", name.getLayout().getHeight(), name.getHeight());
        assertEquals("and the row is no taller than that", name.getHeight() + 7, row.getHeight());
        int settled = row.getHeight();
        lay(row);
        assertEquals("it stays that tall", settled, row.getHeight());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(ReadableText.TABS_FITTED + " 1"));
    }

    @Test
    public void aRowOfTabsWithRoomForItsNamesKeepsTumblrsHeight() {
        LinearLayout row = tabs(context, 200, ViewGroup.LayoutParams.WRAP_CONTENT, 20);
        ReadableText.tabRow(row);
        lay(row);
        assertEquals(200, row.getHeight());
    }

    @Test
    public void aRowOfTabsInAHeaderOfAFixedHeightKeepsTumblrsHeight() {
        LinearLayout row = tabs(context, 20, 60, 40);
        ReadableText.tabRow(row);
        lay(row);
        assertEquals("a taller row would cover what's under the header", 20, row.getHeight());
    }

    @Test
    public void aRowOfTabsNeverGrowsPastThreeTimesItsHeight() {
        LinearLayout row = tabs(context, 20, ViewGroup.LayoutParams.WRAP_CONTENT, 40);
        ((TextView) row.getChildAt(0)).setText("Following\nFor you\nYour tags\nWhat's hot");
        ReadableText.tabRow(row);
        lay(row);
        assertEquals(60, row.getHeight());
    }

    @Test
    public void withTheSwitchOffARowOfTabsKeepsTumblrsHeight() throws Exception {
        Settings.FIX_HARD_TO_READ_TEXT.save(false);
        assertFalse(tabRowGrows(context));
        ReadableText.tabRow(null);
        Settings.FIX_HARD_TO_READ_TEXT.save(true);
        assertTrue(tabRowGrows(context));
    }

    @Test
    public void theFixStartsOnAndNeedsNoRestart() {
        assertTrue(Settings.FIX_HARD_TO_READ_TEXT.defaultValue);
        assertFalse("each row and screen reads it as it's built", Settings.FIX_HARD_TO_READ_TEXT.rebootApp);
    }

    @Test
    public void aRelatedTagGrowsToFitItsTextAndNeverGetsShorterThanTumblrs() {
        TextView tag = new TextView(context);
        assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, ReadableText.relatedTagHeight(tag, FIXED));
        assertEquals("Tumblr's height is the least a tag gets", FIXED, tag.getMinHeight());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(ReadableText.TAG_FITTED + " 1"));
    }

    @Test
    public void withTheSwitchOffATagKeepsTumblrsFixedHeight() {
        Settings.FIX_HARD_TO_READ_TEXT.save(false);
        TextView tag = new TextView(context);
        int before = tag.getMinHeight();
        assertEquals(FIXED, ReadableText.relatedTagHeight(tag, FIXED));
        assertEquals(before, tag.getMinHeight());
    }

    @Test
    public void whatIsNoTagOrHasNoHeightIsLeftAlone() {
        assertEquals(FIXED, ReadableText.relatedTagHeight(new View(context), FIXED));
        assertEquals(FIXED, ReadableText.relatedTagHeight(null, FIXED));
        TextView tag = new TextView(context);
        assertEquals("a height that isn't a size is Tumblr's to keep", 0, ReadableText.relatedTagHeight(tag, 0));
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT,
                ReadableText.relatedTagHeight(tag, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    @Test
    public void aBlogsSearchBoxGetsAShadeThatStandsAgainstItsText() {
        GradientDrawable box = new GradientDrawable();
        box.setColor(0x33FFFFFF);
        assertEquals("white text gets a dark box", ReadableText.DARK_BOX,
                ReadableText.blogSearchBox(box, 0xFFFFFFFF, TUMBLRS_TINT));
        assertEquals("the shape is solid, so the tint alone decides the shade", 0xFFFFFFFF,
                box.getColor().getDefaultColor());
        assertEquals("dark text gets a light box", ReadableText.LIGHT_BOX,
                ReadableText.blogSearchBox(new GradientDrawable(), 0xFF000000, 0x33000000));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(ReadableText.BOX_SHADED + " 2"));
    }

    @Test
    public void withTheSwitchOffTheBoxKeepsTumblrsTint() {
        Settings.FIX_HARD_TO_READ_TEXT.save(false);
        GradientDrawable box = new GradientDrawable();
        box.setColor(0x33FFFFFF);
        assertEquals(TUMBLRS_TINT, ReadableText.blogSearchBox(box, 0xFFFFFFFF, TUMBLRS_TINT));
        assertEquals(0x33FFFFFF, box.getColor().getDefaultColor());
    }

    @Test
    public void aBoxThatIsNoShapeKeepsTumblrsTint() {
        assertEquals(TUMBLRS_TINT, ReadableText.blogSearchBox(new ColorDrawable(0x33FFFFFF), 0xFFFFFFFF, TUMBLRS_TINT));
        assertEquals(TUMBLRS_TINT, ReadableText.blogSearchBox(null, 0xFFFFFFFF, TUMBLRS_TINT));
    }

    @Test
    public void lightAndDarkTextAreToldApart() {
        assertTrue(ReadableText.light(0xFFFFFFFF));
        assertTrue("yellow reads as light", ReadableText.light(0xFFFFEB3B));
        assertFalse(ReadableText.light(0xFF000000));
        assertFalse("navy reads as dark", ReadableText.light(0xFF001935));
        assertTrue("how see-through a color is doesn't change which it is", ReadableText.light(0x00FFFFFF));
    }

    @Test
    public void aPausedHushTumblrAndABuildWithoutThePatchChangeNothing() {
        TextView tag = new TextView(context);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertEquals(FIXED, ReadableText.relatedTagHeight(tag, FIXED));
        assertEquals(TUMBLRS_TINT, ReadableText.blogSearchBox(new GradientDrawable(), 0xFFFFFFFF, TUMBLRS_TINT));
        PauseForTests.resume();

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertEquals(FIXED, ReadableText.relatedTagHeight(tag, FIXED));
        assertEquals(TUMBLRS_TINT, ReadableText.blogSearchBox(new GradientDrawable(), 0xFFFFFFFF, TUMBLRS_TINT));
    }

    @Test
    public void aPausedHushTumblrOrABuildWithoutTheCountHooksLeavesCountsWrapping() {
        String count = count();
        ReadableText.engagementCount(count);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertNull(ReadableText.countAutoSize(count, new Sizes(), FOURTEEN_SP));
        PauseForTests.resume();

        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.READABLE_TEXT));
        assertNull("the tag and box fixes alone don't fit counts", ReadableText.countAutoSize(count, new Sizes(), FOURTEEN_SP));
        String drawn = count();
        ReadableText.engagementCount(drawn);
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        assertNull("nothing was remembered without the hooks", ReadableText.countAutoSize(drawn, new Sizes(), FOURTEEN_SP));
    }
}
