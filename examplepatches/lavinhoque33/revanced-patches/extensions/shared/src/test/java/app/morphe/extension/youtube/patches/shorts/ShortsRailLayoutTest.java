/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 * Modified by lavinhoque33, 2026-12-10.
 */
package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.View;

import org.junit.Test;

public class ShortsRailLayoutTest {
    private static long readVarint(byte[] data, int[] position) {
        long value = 0;
        for (int shift = 0; ; shift += 7) {
            byte next = data[position[0]++];
            value |= (long) (next & 0x7F) << shift;
            if ((next & 0x80) == 0) return value;
        }
    }

    @Test
    public void commandIsTheClearModeExtensionWithTheActiveState() {
        byte[] command = ShortsRailButtons.CLEAR_MODE_COMMAND;
        int[] position = {0};

        long tag = readVarint(command, position);
        assertEquals(2011, tag >>> 3);
        assertEquals(2, tag & 7);

        long length = readVarint(command, position);
        assertEquals(command.length - position[0], length);

        long stateTag = readVarint(command, position);
        assertEquals(1, stateTag >>> 3);
        assertEquals(0, stateTag & 7);
        assertEquals("ACTIVE", 2, readVarint(command, position));
        assertEquals(command.length, position[0]);
    }

    @Test
    public void buttonFollowsTheShownFooter() {
        assertTrue(ShortsRailLayout.shouldShow(View.VISIBLE, 900, 1f, false));
        assertTrue(ShortsRailLayout.shouldShow(View.VISIBLE, 900, 0.3f, false));
    }

    @Test
    public void buttonIsHiddenWhileTheFooterIsNotShown() {
        assertFalse(ShortsRailLayout.shouldShow(View.GONE, 900, 1f, false));
        assertFalse(ShortsRailLayout.shouldShow(View.INVISIBLE, 900, 1f, false));
        // Not laid out yet.
        assertFalse(ShortsRailLayout.shouldShow(View.VISIBLE, 0, 1f, false));
        // Faded out while a Short is played at 2x.
        assertFalse(ShortsRailLayout.shouldShow(View.VISIBLE, 900, 0f, false));
    }

    @Test
    public void buttonIsHiddenInTheClearModeWhileTheFooterStaysShown() {
        assertFalse(ShortsRailLayout.shouldShow(View.VISIBLE, 900, 1f, true));
    }

    @Test
    public void everyEnabledButtonIsShownWhenThereIsRoom() {
        // A phone: the footer starts 600 dp below the top, and a button is 60 dp.
        assertEquals(4, ShortsRailLayout.visibleCount(600, 60, 112, 4));
        assertEquals(1, ShortsRailLayout.visibleCount(600, 60, 112, 1));
    }

    @Test
    public void theTopmostButtonsGoFirstWhenTheFooterIsHigh() {
        // With the comments open the footer is near the top, so only some of the buttons fit.
        assertEquals(2, ShortsRailLayout.visibleCount(250, 60, 112, 4));
        // The space is not enough for a whole button, so the partial one is dropped.
        assertEquals(1, ShortsRailLayout.visibleCount(231, 60, 112, 4));
        assertEquals(0, ShortsRailLayout.visibleCount(171, 60, 112, 4));
    }

    @Test
    public void noButtonIsShownWithoutSpaceOrWithoutEnabledButtons() {
        // The footer is above the reserved top.
        assertEquals(0, ShortsRailLayout.visibleCount(50, 60, 112, 4));
        assertEquals(0, ShortsRailLayout.visibleCount(600, 60, 112, 0));
        assertEquals(0, ShortsRailLayout.visibleCount(600, 0, 112, 4));
    }

    @Test
    public void theStackEndsAtTheFooterAndNeverLeavesTheOverlay() {
        assertEquals(360, ShortsRailLayout.stackTop(600, 240));
        assertEquals(0, ShortsRailLayout.stackTop(100, 240));
    }

    /** A label whose width is the given number of times its size, as the glyph advances are close to linear. */
    private static ShortsRailLayout.TextWidth linearWidth(float widthPerSize) {
        return size -> size * widthPerSize;
    }

    @Test
    public void aLabelThatFitsKeepsTheSizeOfTheAppLabels() {
        // 12 sp at 2.625 px per dp is 31.5 px, a label of 4 glyph widths is 126 px in a 168 px button.
        assertEquals(31.5f, ShortsRailLayout.fitTextSize(31.5f, 26.25f, 147, linearWidth(4f)), 0f);
        // Exactly as wide as the space between the insets.
        assertEquals(31.5f, ShortsRailLayout.fitTextSize(31.5f, 26.25f, 126, linearWidth(4f)), 0f);
    }

    @Test
    public void aLabelThatTouchesTheButtonEdgesIsShrunkToTheInsets() {
        // The measured case: "Description" is 158 px wide at 12 sp (31.5 px) in a 168 px button with 4 dp insets.
        float availableWidth = 168 - 2 * 10.5f;
        float size = ShortsRailLayout.fitTextSize(31.5f, 26.25f, availableWidth, linearWidth(158f / 31.5f));

        assertTrue(size < 31.5f);
        assertTrue(size >= 26.25f);
        assertTrue(size * 158f / 31.5f <= availableWidth);
        // Not shrunk more than needed.
        assertEquals(availableWidth, size * 158f / 31.5f, 2f);
    }

    @Test
    public void aLongLabelStopsAtTheSmallestSize() {
        // A translation twice as long as the space can not fit in 10 sp either, and is truncated by the caller.
        assertEquals(26.25f, ShortsRailLayout.fitTextSize(31.5f, 26.25f, 100, linearWidth(8f)), 0f);
    }

    @Test
    public void withALargeFontTheSmallestSizeMovesWithItAndTheLabelIsTruncated() {
        // Font scale 1.3: 12 sp is 40.95 px and 10 sp is 34.125 px, the button stays 168 px wide.
        float size = ShortsRailLayout.fitTextSize(40.95f, 34.125f, 147, linearWidth(158f / 31.5f));

        assertEquals(34.125f, size, 0f);
    }

    @Test
    public void aSizeThatMeasuresWiderThanTheLinearGuessIsShrunkAgain() {
        // Widths that grow faster than the size, as when the glyph advances are rounded up.
        ShortsRailLayout.TextWidth rounded = size -> (float) Math.ceil(size * 5f) + size * size / 40f;

        float availableWidth = 147;
        float size = ShortsRailLayout.fitTextSize(31.5f, 20f, availableWidth, rounded);

        assertTrue(rounded.at(size) <= availableWidth);
        assertTrue(size < 31.5f);
    }

    @Test
    public void anUnknownSpaceDoesNotChangeTheSize() {
        assertEquals(31.5f, ShortsRailLayout.fitTextSize(31.5f, 26.25f, 0, linearWidth(9f)), 0f);
    }
}
