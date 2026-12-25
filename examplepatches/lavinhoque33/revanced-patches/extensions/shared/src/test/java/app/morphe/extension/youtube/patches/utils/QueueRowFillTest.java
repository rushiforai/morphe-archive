/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.youtube.patches.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class QueueRowFillTest {
    private static final int SHEET = 0xFF212121;
    private static final int TEXT = 0xFFFFFFFF;

    private static int fillOf(QueueRowFill fill) {
        RippleDrawable background = fill.createBackground(Color.GRAY);
        return ((GradientDrawable) background.getDrawable(0)).getColor().getDefaultColor();
    }

    /** The color a row shows when its fill lies over the sheet. */
    private static int over(int fill, int sheet) {
        float alpha = Color.alpha(fill) / 255f;
        return Color.rgb(
                Math.round(Color.red(fill) * alpha + Color.red(sheet) * (1 - alpha)),
                Math.round(Color.green(fill) * alpha + Color.green(sheet) * (1 - alpha)),
                Math.round(Color.blue(fill) * alpha + Color.blue(sheet) * (1 - alpha)));
    }

    private static void assertColorNear(int expected, int actual) {
        assertTrue(String.format("expected #%06x but was #%06x", expected & 0xFFFFFF, actual & 0xFFFFFF),
                Math.abs(Color.red(expected) - Color.red(actual)) <= 1
                        && Math.abs(Color.green(expected) - Color.green(actual)) <= 1
                        && Math.abs(Color.blue(expected) - Color.blue(actual)) <= 1);
    }

    @Test
    public void draggingToEitherEndReachesTheEdgeSlotEvenWithDifferentRowHeights() {
        float[] heights = {80, 80, 80};
        assertEquals(2, LocalQueueSheet.dropIndex(0, 160, heights));
        assertEquals(2, LocalQueueSheet.dropIndex(1, 80, heights));
        assertEquals(0, LocalQueueSheet.dropIndex(2, -160, heights));
        assertEquals(1, LocalQueueSheet.dropIndex(1, 29, new float[]{80, 96, 60}));
        assertEquals(2, LocalQueueSheet.dropIndex(1, 31, new float[]{80, 96, 60}));
        assertEquals(0, LocalQueueSheet.dropIndex(1, -31, new float[]{60, 96, 80}));
    }

    @Test
    public void rowRestsWithoutFillOnGlassSoTheFrostedSheetShowsThrough() {
        assertEquals(Color.TRANSPARENT, fillOf(QueueRowFill.create(false, SHEET, TEXT, true)));
    }

    @Test
    public void rowKeepsStockFillWithoutGlass() {
        assertEquals(SHEET, fillOf(QueueRowFill.create(false, SHEET, TEXT, false)));
    }

    @Test
    public void rowIsOpaqueWhileLiftedAndSeeThroughAgainAtRest() {
        QueueRowFill fill = QueueRowFill.create(false, SHEET, TEXT, true);

        fill.lift();
        assertEquals(SHEET, fillOf(fill));

        fill.rest();
        assertEquals(Color.TRANSPARENT, fillOf(fill));
    }

    @Test
    public void liftedRowOnStockSheetStaysOpaque() {
        QueueRowFill fill = QueueRowFill.create(false, SHEET, TEXT, false);

        fill.lift();
        fill.rest();

        assertEquals(SHEET, fillOf(fill));
    }

    @Test
    public void nowPlayingRowLooksTheSameOnGlassAsOnTheStockSheet() {
        int stock = fillOf(QueueRowFill.create(true, SHEET, TEXT, false));
        int glass = fillOf(QueueRowFill.create(true, SHEET, TEXT, true));

        assertEquals(0xFF, Color.alpha(stock));
        assertTrue("the glass highlight lets the sheet through", Color.alpha(glass) < 0xFF);
        assertColorNear(stock, over(glass, SHEET));
    }
}
