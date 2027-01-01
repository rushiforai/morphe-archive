/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.preference.SwitchPreference;
import android.text.Layout;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.hushtelegram.extension.shared.SettingsContextRule;

/**
 * The ? of a switch sits at its title's far end, just before the switch, at every width, and a new
 * switch's dot stays by its name. The ? went missing when only the dot wrapped to a second line (S22,
 * 2026-12-22), and it trailed each title, so a short name put it mid-row, until it moved to the
 * title's end (device pass, 2026-12-30).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 34}, qualifiers = "w390dp-h844dp-night-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@SuppressWarnings("deprecation")
public class HelpMarkTest {
    private static final String NAME = "Hide Telegram from screenshots";
    private static final int DOT = 0xFFFF00FF, TEXT = Color.WHITE;

    @Rule public final SettingsContextRule settings = new SettingsContextRule();

    @Test public void theMarkIsDrawnAtTheTitlesEndAtEveryWidthWithAndWithoutTheDot() {
        for (boolean fresh : new boolean[]{false, true}) {
            int wrapped = 0;
            for (int width = 260; width <= 780; width += 4) {
                TextView title = title(bound(fresh, width));
                String at = width + " px" + (fresh ? " with the dot" : "");
                if (title.getLayout().getLineCount() > 1) wrapped++;
                int[] seen = pixels(title);
                assertTrue(at + ": no ? on screen, " + seen[0] + " pixels", seen[0] > 10);
                assertEquals(at + ": the dot", fresh, seen[1] > 20);
                int side = title.getCompoundDrawablesRelative()[2].getBounds().width();
                assertTrue(at + ": the ? isn't at the title's end, its ink ends at " + seen[2],
                        seen[2] >= title.getWidth() - side && seen[2] < title.getWidth());
            }
            assertTrue("no width wrapped", wrapped > 5);
        }
    }

    @Test public void onlyATouchOnTheMarkCountsNotTheNameOrTheDot() {
        TextView title = title(bound(true, 1000));
        Layout layout = title.getLayout();
        assertEquals("the name and its dot share a line", 1, layout.getLineCount());
        int side = title.getCompoundDrawablesRelative()[2].getBounds().width();
        assertTrue(DescriptionInfo.onMark(title, title.getWidth() - side / 2f));
        float dot = title.getTotalPaddingLeft() + layout.getPrimaryHorizontal(title.length() - 1) + side / 2f;
        assertFalse("the dot", DescriptionInfo.onMark(title, dot));
        assertFalse("the name", DescriptionInfo.onMark(title, title.getTotalPaddingLeft() + 4));
    }

    /**
     * The row hands the ? a finger's 48 dp each way, right up to the switch and none of it past. The
     * 12 dp between the title's end and the switch stayed the row's, so a tap just beside the ?
     * flipped the switch (device pass, 2026-12-31). Both looks, both directions.
     */
    @Test public void theMarksReachIsAFingerWideAndRunsUpToTheSwitch() {
        try {
            for (boolean plain : new boolean[]{true, false}) {
                SettingsNavigation.PLAIN_ROWS.save(plain);
                for (int direction : new int[]{View.LAYOUT_DIRECTION_LTR, View.LAYOUT_DIRECTION_RTL}) {
                    boolean rtl = direction == View.LAYOUT_DIRECTION_RTL;
                    String at = (plain ? "plain" : "cards") + (rtl ? ", right to left" : "");
                    ViewGroup row = bound(false, 780, direction, true);
                    Rect area = DescriptionInfo.target(row, title(row));
                    int least = Math.round(DescriptionInfo.TARGET_DP * row.getResources().getDisplayMetrics().density);
                    assertTrue(at + ": too narrow: " + area, area.width() >= least);
                    assertTrue(at + ": too short: " + area, area.height() >= least);
                    View toggle = row.findViewById(android.R.id.switch_widget);
                    Rect knob = new Rect(0, 0, toggle.getWidth(), toggle.getHeight());
                    row.offsetDescendantRectToMyCoords(toggle, knob);
                    assertEquals(at + ": the reach " + area + " against the switch " + knob,
                            rtl ? knob.right : knob.left, rtl ? area.left : area.right);
                    assertTrue(row.getTouchDelegate() instanceof DescriptionInfo.Reach);
                }
            }
        } finally {
            SettingsNavigation.PLAIN_ROWS.resetToDefault();
        }
    }

    @Test public void aScreenReaderHearsOnlyTheNameAndNew() {
        ViewGroup row = bound(false, 780);
        TextView title = title(row);
        assertEquals(NAME, String.valueOf(title.getContentDescription()));
        NewRowDots.dot(row, true, DOT);
        assertEquals(NAME + ", New", String.valueOf(title.getContentDescription()));
        NewRowDots.dot(row, false, DOT);
        assertEquals("the ? stays a picture, not a word", NAME, String.valueOf(title.getContentDescription()));
        assertEquals(NAME, title.getText().toString());
        assertTrue("the ? stays", DescriptionInfo.marked(title));
    }

    /** A row view the list hands to a switch with no description loses the ? another one left on it. */
    @Test public void aRecycledRowLosesTheMarkAndItsReach() {
        ViewGroup row = bound(false, 780);
        TextView title = title(row);
        DescriptionInfo.clear(row);
        assertFalse(DescriptionInfo.marked(title));
        assertNull(title.getCompoundDrawablesRelative()[2]);
        assertNull(row.getTouchDelegate());
        assertNull(title.getContentDescription());
    }

    private static ViewGroup bound(boolean fresh, int width) {
        return bound(fresh, width, View.LAYOUT_DIRECTION_LTR, false);
    }

    /** A switch row [width] wide in [direction], painted in the chosen look first when [painted], as the page does. */
    private static ViewGroup bound(boolean fresh, int width, int direction, boolean painted) {
        ViewGroup row = (ViewGroup) ScreenColors.switchRow(RuntimeEnvironment.getApplication());
        TextView title = title(row);
        title.setText(NAME);
        SwitchPreference preference = preference();
        if (painted) ScreenColors.row(row, preference);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTextColor(TEXT);
        DescriptionInfo.bind(row, preference, ScreenColors.DEFAULT);
        NewRowDots.dot(row, fresh, DOT);
        // In the list a row takes the page's direction; alone it has none to take, and a title's end
        // drawable is only placed once its direction is known.
        row.setLayoutDirection(direction);
        row.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.UNSPECIFIED);
        row.layout(0, 0, row.getMeasuredWidth(), row.getMeasuredHeight());
        return row;
    }

    private static TextView title(View row) {
        return row.findViewById(android.R.id.title);
    }

    private static SwitchPreference preference() {
        SwitchPreference preference = new SwitchPreference(RuntimeEnvironment.getApplication());
        preference.setTitle(NAME);
        preference.setSummary("What it does.");
        return preference;
    }

    /** How many pixels are the ?'s own color, how many the dot's, and the rightmost ? pixel's x. */
    private static int[] pixels(TextView title) {
        Bitmap bitmap = Bitmap.createBitmap(title.getWidth(), title.getHeight(), Bitmap.Config.ARGB_8888);
        title.draw(new Canvas(bitmap));
        int mark = 0, dot = 0, right = -1;
        for (int x = 0; x < bitmap.getWidth(); x++) {
            for (int y = 0; y < bitmap.getHeight(); y++) {
                int pixel = bitmap.getPixel(x, y);
                if (pixel == ScreenColors.DEFAULT.hint) {
                    mark++;
                    right = x;
                } else if (pixel == DOT) {
                    dot++;
                }
            }
        }
        bitmap.recycle();
        return new int[]{mark, dot, right};
    }
}
