package app.voidhack.extension.applemusic.glass;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GlassPlayerMorphTest {
    private final GlassPlayerMorph frame = new GlassPlayerMorph();

    private void update(float progress, int inset, boolean nativeBlur) {
        frame.update(progress, true, inset, 0, 1080 - inset, 126, 1080, 2400);
        if (nativeBlur && frame.glassAlpha > 0) frame.useNativeBlur(126, 126);
    }

    @Test public void shortDragKeepsTheNativeBlurAtBothBarWidths() {
        for (int inset : new int[]{53, 234}) {
            update(0.01f, inset, true);
            assertTrue(frame.sheetFill < 5);
            assertTrue(frame.bottom > 126 && frame.bottom < 140);
            int bottom = frame.bottom;
            int fill = frame.sheetFill;
            update(0.4f, inset, true);
            assertEquals(255, frame.sheetFill);
            update(0.01f, inset, true);
            assertEquals(bottom, frame.bottom);
            assertEquals(fill, frame.sheetFill);
            update(0f, inset, true);
            assertEquals(0, frame.sheetFill);
            assertEquals(255, frame.miniAlpha);
        }
    }

    @Test public void nativeFillAndHeightJoinTheRegularSheetWithoutAJump() {
        int bottom = 126;
        int fill = 0;
        for (int step = 1; step <= 300; step++) {
            float progress = step / 1000f;
            update(progress, 234, false);
            int regular = frame.bottom;
            assertEquals(255, frame.sheetFill);
            update(progress, 234, true);
            assertTrue(frame.bottom >= bottom && frame.bottom <= regular);
            assertTrue(frame.bottom - bottom <= 4);
            if (regular >= 252) assertEquals(regular, frame.bottom);
            assertTrue(frame.sheetFill >= fill && frame.sheetFill - fill <= 2);
            assertEquals(255, frame.sheetFill + frame.glassAlpha);
            bottom = frame.bottom;
            fill = frame.sheetFill;
        }
        assertEquals(255, fill);
        update(1f, 234, true);
        assertEquals(0, frame.sheetFill);
    }
}
