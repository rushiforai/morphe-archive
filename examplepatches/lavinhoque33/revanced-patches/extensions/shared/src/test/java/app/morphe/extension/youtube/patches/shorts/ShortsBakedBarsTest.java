/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */

package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class ShortsBakedBarsTest {
    private static final int WIDTH = 72;
    private static final int HEIGHT = 128;
    private static final int BAR_ROWS = 40;
    private static final int BRIGHT = 120;
    private static final int CAPTURES_TO_LOCK = 4;

    private static int gray(int luma) {
        return 0xFF000000 | (luma << 16) | (luma << 8) | luma;
    }

    /** A frame with {@code top} black rows, {@code bottom} black rows, and a picture of one gray between them. */
    private static int[] letterbox(int top, int bottom, int pictureLuma) {
        int[] pixels = new int[WIDTH * HEIGHT];
        for (int y = 0; y < HEIGHT; y++) {
            boolean bar = y < top || y >= HEIGHT - bottom;
            Arrays.fill(pixels, y * WIDTH, (y + 1) * WIDTH, gray(bar ? 0 : pictureLuma));
        }
        return pixels;
    }

    private static int[] pillarbox(int columns, int pictureLuma) {
        int[] pixels = new int[WIDTH * HEIGHT];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                pixels[y * WIDTH + x] = gray(x < columns || x >= WIDTH - columns ? 0 : pictureLuma);
            }
        }
        return pixels;
    }

    private static ShortsBakedBars lockedOn(int top, int bottom) {
        ShortsBakedBars bars = new ShortsBakedBars();
        for (int capture = 0; capture < CAPTURES_TO_LOCK; capture++) {
            bars.update(letterbox(top, bottom, BRIGHT), WIDTH, HEIGHT);
        }
        assertTrue(bars.isLocked());
        return bars;
    }

    @Test
    public void barsAreLockedOnlyWhenSeenInSeveralCapturesInARow() {
        ShortsBakedBars bars = new ShortsBakedBars();
        int[] frame = letterbox(BAR_ROWS, BAR_ROWS, BRIGHT);

        for (int capture = 1; capture < CAPTURES_TO_LOCK; capture++) {
            assertEquals(ShortsBakedBars.NO_EVENT, bars.update(frame, WIDTH, HEIGHT));
            assertFalse(bars.isLocked());
            assertTrue(bars.isWatching());
        }

        assertEquals(ShortsBakedBars.LOCKED, bars.update(frame, WIDTH, HEIGHT));
        assertEquals(BAR_ROWS, bars.run(ShortsBakedBars.TOP));
        assertEquals(BAR_ROWS, bars.run(ShortsBakedBars.BOTTOM));
        assertEquals(0, bars.run(ShortsBakedBars.LEFT));
        // The picture starts after the row that mixes it with the bar.
        assertEquals(BAR_ROWS + 1, bars.pictureTop());
        assertEquals(HEIGHT - BAR_ROWS - 1, bars.pictureBottom());
        assertEquals(0, bars.pictureLeft());
        assertEquals(WIDTH, bars.pictureRight());
    }

    @Test
    public void barsAtTheSidesAreFoundToo() {
        ShortsBakedBars bars = new ShortsBakedBars();

        for (int capture = 0; capture < CAPTURES_TO_LOCK; capture++) {
            bars.update(pillarbox(10, BRIGHT), WIDTH, HEIGHT);
        }

        assertTrue(bars.isLocked());
        assertEquals(10, bars.run(ShortsBakedBars.LEFT));
        assertEquals(10, bars.run(ShortsBakedBars.RIGHT));
        assertEquals(0, bars.run(ShortsBakedBars.TOP));
    }

    @Test
    public void aPictureThatFillsTheFrameHasNoBars() {
        ShortsBakedBars bars = new ShortsBakedBars();

        for (int capture = 0; capture < 3 * CAPTURES_TO_LOCK; capture++) {
            bars.update(letterbox(0, 0, BRIGHT), WIDTH, HEIGHT);
        }

        assertFalse(bars.isLocked());
        assertFalse(bars.isWatching());
        assertEquals(0, bars.pictureTop());
        assertEquals(HEIGHT, bars.pictureBottom());
    }

    @Test
    public void aDarkSceneWithABlackTopIsNotTakenForBars() {
        ShortsBakedBars bars = new ShortsBakedBars();

        // Black rows next to a picture that is itself nearly black: the picture does not start sharply.
        for (int capture = 0; capture < 3 * CAPTURES_TO_LOCK; capture++) {
            bars.update(letterbox(BAR_ROWS, BAR_ROWS, 16), WIDTH, HEIGHT);
        }

        assertFalse(bars.isLocked());
    }

    @Test
    public void barsOfOneSideOnlyAreNotTakenForBars() {
        ShortsBakedBars bars = new ShortsBakedBars();

        for (int capture = 0; capture < 3 * CAPTURES_TO_LOCK; capture++) {
            bars.update(letterbox(BAR_ROWS, 0, BRIGHT), WIDTH, HEIGHT);
        }

        assertFalse(bars.isLocked());
    }

    @Test
    public void aThinLineOnABlackFrameIsNotAPicture() {
        ShortsBakedBars bars = new ShortsBakedBars();

        // 10 rows of a 128 rows frame, as a line of text on a black card has.
        for (int capture = 0; capture < 3 * CAPTURES_TO_LOCK; capture++) {
            bars.update(letterbox(59, 59, BRIGHT), WIDTH, HEIGHT);
        }

        assertFalse(bars.isLocked());
    }

    @Test
    public void barsThatChangeBetweenCapturesAreNotLocked() {
        ShortsBakedBars bars = new ShortsBakedBars();

        for (int capture = 0; capture < 3 * CAPTURES_TO_LOCK; capture++) {
            int rows = capture % 2 == 0 ? 20 : 40;
            bars.update(letterbox(rows, rows, BRIGHT), WIDTH, HEIGHT);
        }

        assertFalse(bars.isLocked());
    }

    @Test
    public void barsThatMoveByARowStayLockedWithTheThinnestRows() {
        ShortsBakedBars bars = new ShortsBakedBars();

        for (int capture = 0; capture < CAPTURES_TO_LOCK; capture++) {
            int rows = capture % 2 == 0 ? BAR_ROWS : BAR_ROWS + 1;
            bars.update(letterbox(rows, rows, BRIGHT), WIDTH, HEIGHT);
        }

        assertTrue(bars.isLocked());
        assertEquals(BAR_ROWS, bars.run(ShortsBakedBars.TOP));
        assertEquals(BAR_ROWS, bars.run(ShortsBakedBars.BOTTOM));
    }

    @Test
    public void barsStayThroughADarkSceneAndABlackFrame() {
        ShortsBakedBars bars = lockedOn(BAR_ROWS, BAR_ROWS);

        for (int capture = 0; capture < 3 * CAPTURES_TO_LOCK; capture++) {
            assertEquals(ShortsBakedBars.NO_EVENT, bars.update(letterbox(BAR_ROWS, BAR_ROWS, 12), WIDTH, HEIGHT));
        }
        for (int capture = 0; capture < 3 * CAPTURES_TO_LOCK; capture++) {
            assertEquals(ShortsBakedBars.NO_EVENT, bars.update(letterbox(BAR_ROWS, BAR_ROWS, 0), WIDTH, HEIGHT));
        }

        assertTrue(bars.isLocked());
        assertEquals(BAR_ROWS, bars.run(ShortsBakedBars.TOP));
    }

    @Test
    public void barsAreReleasedAtOnceWhenThePictureReachesIntoThem() {
        ShortsBakedBars bars = lockedOn(BAR_ROWS, BAR_ROWS);

        assertEquals(ShortsBakedBars.RELEASED, bars.update(letterbox(0, 0, BRIGHT), WIDTH, HEIGHT));

        assertFalse(bars.isLocked());
        assertEquals(0, bars.pictureTop());
        assertEquals(HEIGHT, bars.pictureBottom());
    }

    @Test
    public void aCaptionInABarReleasesTheBars() {
        ShortsBakedBars bars = lockedOn(BAR_ROWS, BAR_ROWS);
        int[] frame = letterbox(BAR_ROWS, BAR_ROWS, BRIGHT);
        // White text over the middle third of one row of the bottom bar.
        for (int x = WIDTH / 3; x < 2 * WIDTH / 3; x++) {
            frame[(HEIGHT - 10) * WIDTH + x] = gray(255);
        }

        assertEquals(ShortsBakedBars.RELEASED, bars.update(frame, WIDTH, HEIGHT));

        assertFalse(bars.isLocked());
    }

    @Test
    public void thickerBarsOfANewVideoReplaceTheKeptBars() {
        ShortsBakedBars bars = lockedOn(BAR_ROWS, BAR_ROWS);
        int[] frame = letterbox(50, 50, BRIGHT);

        for (int capture = 1; capture < CAPTURES_TO_LOCK; capture++) {
            assertEquals(ShortsBakedBars.NO_EVENT, bars.update(frame, WIDTH, HEIGHT));
            assertEquals(BAR_ROWS, bars.run(ShortsBakedBars.TOP));
        }

        assertEquals(ShortsBakedBars.LOCKED, bars.update(frame, WIDTH, HEIGHT));
        assertEquals(50, bars.run(ShortsBakedBars.TOP));
    }

    @Test
    public void aCaptureOfAnotherSizeForgetsTheBars() {
        ShortsBakedBars bars = lockedOn(BAR_ROWS, BAR_ROWS);

        bars.reset(WIDTH, 64);

        assertFalse(bars.isLocked());
        assertFalse(bars.isWatching());
        assertEquals(64, bars.pictureBottom());
    }
}
