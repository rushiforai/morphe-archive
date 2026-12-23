/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.preference.SwitchPreference;
import android.text.Layout;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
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
 * The ? after a switch's name is drawn at every width, with the dot of a new switch after it too. It
 * went missing when only the dot wrapped to a second line (S22, 2026-12-22).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 34}, qualifiers = "w390dp-h844dp-night-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@SuppressWarnings("deprecation")
public class HelpMarkTest {
    private static final String NAME = "Hide Telegram from screenshots";
    private static final int DOT = 0xFFFF00FF, TEXT = Color.WHITE;

    @Rule public final SettingsContextRule settings = new SettingsContextRule();

    @Test public void theMarkIsDrawnAtEveryWidthWithAndWithoutTheDot() {
        for (boolean fresh : new boolean[]{false, true}) {
            int wrapped = 0;
            for (int width = 260; width <= 700; width += 4) {
                TextView title = bound(fresh, width);
                String at = width + " px" + (fresh ? " with the dot" : "");
                Layout layout = title.getLayout();
                int mark = mark(title);
                int line = layout.getLineForOffset(mark);
                assertTrue(at + ": the ? is past what its line draws", mark < layout.getLineVisibleEnd(line));
                if (fresh) assertEquals(at + ": the dot left the ?", line, layout.getLineForOffset(title.length() - 1));
                if (layout.getLineCount() > 1) wrapped++;
                int[] seen = pixels(title);
                assertTrue(at + ": no ? on screen, " + seen[0] + " pixels", seen[0] > 10);
                assertEquals(at + ": the dot", fresh, seen[1] > 20);
            }
            assertTrue("no width wrapped", wrapped > 5);
        }
    }

    @Test public void aTouchOnTheMarkCountsWithTheDotAfterIt() {
        TextView title = bound(true, 700);
        Layout layout = title.getLayout();
        int size = Math.round(title.getTextSize());
        float from = layout.getPrimaryHorizontal(mark(title));
        float y = layout.getHeight() / 2f;
        // A narrow reach, so only the ? itself answers.
        assertTrue(DescriptionInfo.onMark(title, from + size / 2f, y, size, size));
        assertFalse("the dot", DescriptionInfo.onMark(title, layout.getPrimaryHorizontal(title.length() - 1) + size, y, size, size));
        assertFalse("the name", DescriptionInfo.onMark(title, from - size, y, size, size));
    }

    @Test public void aScreenReaderHearsOnlyTheNameAndNew() {
        View row = row(700);
        SwitchPreference preference = preference();
        DescriptionInfo.bind(row, preference, ScreenColors.DEFAULT);
        TextView title = row.findViewById(android.R.id.title);
        assertEquals(NAME, String.valueOf(title.getContentDescription()));
        NewRowDots.dot(row, true, DOT);
        assertEquals(NAME + ", New", String.valueOf(title.getContentDescription()));
        NewRowDots.dot(row, false, DOT);
        assertEquals("the ? stays a picture, not a word", NAME, String.valueOf(title.getContentDescription()));
        assertEquals("the ? stays", mark(title), title.length() - 1);
    }

    private static TextView bound(boolean fresh, int width) {
        View row = row(width);
        DescriptionInfo.bind(row, preference(), ScreenColors.DEFAULT);
        NewRowDots.dot(row, fresh, DOT);
        row.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.UNSPECIFIED);
        row.layout(0, 0, row.getMeasuredWidth(), row.getMeasuredHeight());
        return row.findViewById(android.R.id.title);
    }

    private static View row(int width) {
        LinearLayout row = new LinearLayout(RuntimeEnvironment.getApplication());
        TextView title = new TextView(row.getContext());
        title.setId(android.R.id.title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTextColor(TEXT);
        row.addView(title, new LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.WRAP_CONTENT));
        return row;
    }

    private static SwitchPreference preference() {
        SwitchPreference preference = new SwitchPreference(RuntimeEnvironment.getApplication());
        preference.setTitle(NAME);
        preference.setSummary("What it does.");
        return preference;
    }

    private static int mark(TextView title) {
        Spanned text = (Spanned) title.getText();
        ImageSpan[] marks = text.getSpans(0, text.length(), ImageSpan.class);
        assertEquals(1, marks.length);
        return text.getSpanStart(marks[0]);
    }

    /** How many pixels are the ?'s own color, and how many the dot's. */
    private static int[] pixels(TextView title) {
        Bitmap bitmap = Bitmap.createBitmap(title.getWidth(), title.getHeight(), Bitmap.Config.ARGB_8888);
        title.draw(new Canvas(bitmap));
        int[] all = new int[bitmap.getWidth() * bitmap.getHeight()];
        bitmap.getPixels(all, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        int mark = 0, dot = 0;
        for (int pixel : all) {
            if (pixel == ScreenColors.DEFAULT.heading) mark++;
            else if (pixel == DOT) dot++;
        }
        bitmap.recycle();
        return new int[]{mark, dot};
    }
}
