/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-01.
 */

package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class ShortsAmbientLightTest {
    private static final int RED = 0xFFC82828;
    private static final int BLUE = 0xFF2828C8;
    private static final int PAGE_WIDTH = 1080;
    private static final int PAGE_HEIGHT = 2160;
    /** A 16:9 video that is as wide as the page and in the middle of it. */
    private static final int WIDE_TOP = (PAGE_HEIGHT - PAGE_WIDTH * 9 / 16) / 2;
    private static final int WIDE_BOTTOM = WIDE_TOP + PAGE_WIDTH * 9 / 16;

    private static int[] halves(int topColor, int bottomColor) {
        int size = 64;
        int[] pixels = new int[size * size];
        for (int index = 0; index < pixels.length; index++) {
            pixels[index] = index / size < size / 2 ? topColor : bottomColor;
        }
        return pixels;
    }

    private static float[] gridOf(int topColor, int bottomColor) {
        float[] grid = new float[ShortsAmbientLight.GRID_VALUES];
        ShortsAmbientLight.averageBlocks(halves(topColor, bottomColor), 64, 0, 0, 64, 64, grid);
        return grid;
    }

    private static float[] filled(float value) {
        float[] grid = new float[ShortsAmbientLight.GRID_VALUES];
        Arrays.fill(grid, value);
        return grid;
    }

    private static int red(int color) {
        return (color >> 16) & 0xFF;
    }

    private static int blue(int color) {
        return color & 0xFF;
    }

    @Test
    public void blocksAverageTheirPixels() {
        int size = 64;
        int[] pixels = new int[size * size];
        // The first block, 4 by 4 pixels, is half white and half black, the rest is blue.
        Arrays.fill(pixels, BLUE);
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                pixels[y * size + x] = x < 2 ? 0xFFFFFFFF : 0xFF000000;
            }
        }
        float[] grid = new float[ShortsAmbientLight.GRID_VALUES];

        ShortsAmbientLight.averageBlocks(pixels, size, 0, 0, size, size, grid);

        assertEquals(127.5f, grid[0], 0.01f);
        assertEquals(127.5f, grid[1], 0.01f);
        assertEquals(127.5f, grid[2], 0.01f);
        assertEquals(0x28, grid[ShortsAmbientLight.CHANNELS], 0.01f);
        assertEquals(0xC8, grid[ShortsAmbientLight.CHANNELS + 2], 0.01f);
    }

    @Test
    public void blocksOnlyAverageThePartThatHoldsTheVideo() {
        int width = 72;
        int height = 128;
        int[] pixels = new int[width * height];
        // Black bars of 40 rows above and below a red picture.
        for (int y = 0; y < height; y++) {
            Arrays.fill(pixels, y * width, (y + 1) * width, y < 40 || y >= 88 ? 0xFF000000 : RED);
        }
        float[] grid = new float[ShortsAmbientLight.GRID_VALUES];

        ShortsAmbientLight.averageBlocks(pixels, width, 0, 41, width, 87, grid);

        for (int block = 0; block < ShortsAmbientLight.BLOCKS * ShortsAmbientLight.BLOCKS; block++) {
            assertEquals(0xC8, grid[block * ShortsAmbientLight.CHANNELS], 0.001f);
            assertEquals(0x28, grid[block * ShortsAmbientLight.CHANNELS + 1], 0.001f);
        }
    }

    @Test
    public void theCopyKeepsTheAspectRatioOfTheVideo() {
        assertEquals(128, ShortsAmbientLight.captureEdge(2083, 2083));
        assertEquals(72, ShortsAmbientLight.captureEdge(1171, 2083));
        assertEquals(ShortsAmbientLight.BLOCKS, ShortsAmbientLight.captureEdge(10, 2083));
    }

    @Test
    public void onlyAnAlmostBlackPictureIsABlackFrame() {
        assertTrue(ShortsAmbientLight.isBlackFrame(filled(1f)));
        assertFalse(ShortsAmbientLight.isBlackFrame(filled(30f)));
    }

    @Test
    public void glideFollowsAShareOfASmallChangeAndSnapsWhenClose() {
        float[] current = filled(100f);
        float[] target = filled(110f);

        float move = ShortsAmbientLight.glide(current, target);

        assertEquals(4f, move, 0.001f);
        assertEquals(104f, current[0], 0.001f);

        float[] nearly = filled(109.5f);
        assertEquals(0.5f, ShortsAmbientLight.glide(nearly, target), 0.001f);
        assertEquals(110f, nearly[0], 0.001f);
    }

    @Test
    public void glideFollowsASceneCutFaster() {
        float[] current = filled(20f);
        float[] target = filled(220f);

        ShortsAmbientLight.glide(current, target);

        assertEquals(160f, current[0], 0.001f);
    }

    @Test
    public void aVideoThatLeavesNoVisibleEmptyAreaHasNoBars() {
        // A Short that fills the screen is larger than the page.
        assertFalse(ShortsAmbientLight.hasBars(PAGE_WIDTH, PAGE_HEIGHT, -300, 0, 1380, PAGE_HEIGHT));
        // The video is only 1 percent short of the page.
        assertFalse(ShortsAmbientLight.hasBars(PAGE_WIDTH, PAGE_HEIGHT, 0, 11, PAGE_WIDTH, PAGE_HEIGHT - 10));
        assertFalse(ShortsAmbientLight.hasBars(PAGE_WIDTH, PAGE_HEIGHT, 0, 0, 0, 0));
    }

    @Test
    public void aVideoThatLeavesEmptyAreasHasBars() {
        assertTrue(ShortsAmbientLight.hasBars(PAGE_WIDTH, PAGE_HEIGHT, 0, WIDE_TOP, PAGE_WIDTH, WIDE_BOTTOM));
        assertTrue(ShortsAmbientLight.hasBars(PAGE_WIDTH, PAGE_HEIGHT, 100, 0, 980, PAGE_HEIGHT));
        // Only the area under the video is empty.
        assertTrue(ShortsAmbientLight.hasBars(PAGE_WIDTH, PAGE_HEIGHT, 0, 0, PAGE_WIDTH, 1700));
    }

    @Test
    public void theGlowContinuesTheColorsNextToItAndFadesWithTheDistance() {
        int width = ShortsAmbientLight.glowEdge(PAGE_WIDTH, PAGE_HEIGHT);
        int height = ShortsAmbientLight.glowEdge(PAGE_HEIGHT, PAGE_HEIGHT);
        int[] glow = new int[width * height];

        ShortsAmbientLight.renderGlow(gridOf(RED, BLUE), PAGE_WIDTH, PAGE_HEIGHT, 0, WIDE_TOP, PAGE_WIDTH,
                WIDE_BOTTOM, 0, PAGE_HEIGHT, glow, width, height);

        int[] aboveFar = {width / 2, 0};
        int[] aboveNear = {width / 2, WIDE_TOP * height / PAGE_HEIGHT - 1};
        int[] belowNear = {width / 2, WIDE_BOTTOM * height / PAGE_HEIGHT + 1};
        int topFar = glow[aboveFar[1] * width + aboveFar[0]];
        int topNear = glow[aboveNear[1] * width + aboveNear[0]];
        int bottomNear = glow[belowNear[1] * width + belowNear[0]];

        // The empty area above the video has the colors of the top of the video, and below of the bottom.
        assertTrue(red(topNear) > blue(topNear));
        assertTrue(blue(bottomNear) > red(bottomNear));
        // It gets darker towards the edge of the page.
        assertTrue(red(topFar) < red(topNear));
        assertTrue(red(topFar) > 0);
        // The glow is opaque.
        assertEquals(0xFF, topNear >>> 24);
    }

    @Test
    public void theGlowContinuesToTheSidesOfANarrowVideo() {
        int width = ShortsAmbientLight.glowEdge(PAGE_WIDTH, PAGE_HEIGHT);
        int height = ShortsAmbientLight.glowEdge(PAGE_HEIGHT, PAGE_HEIGHT);
        int[] glow = new int[width * height];

        // A video that fills the height, has red on its left and blue on its right.
        float[] grid = new float[ShortsAmbientLight.GRID_VALUES];
        for (int row = 0; row < ShortsAmbientLight.BLOCKS; row++) {
            for (int column = 0; column < ShortsAmbientLight.BLOCKS; column++) {
                int index = (row * ShortsAmbientLight.BLOCKS + column) * ShortsAmbientLight.CHANNELS;
                boolean left = column < ShortsAmbientLight.BLOCKS / 2;
                grid[index] = left ? 200 : 40;
                grid[index + 2] = left ? 40 : 200;
            }
        }

        ShortsAmbientLight.renderGlow(grid, PAGE_WIDTH, PAGE_HEIGHT, 300, 0, 780, PAGE_HEIGHT, 0, PAGE_HEIGHT, glow,
                width, height);

        int leftSide = glow[(height / 2) * width + 1];
        int rightSide = glow[(height / 2) * width + width - 2];
        assertTrue(red(leftSide) > blue(leftSide));
        assertTrue(blue(rightSide) > red(rightSide));
    }

    @Test
    public void glowStrengthNeverRisesWithTheDistance() {
        float previous = ShortsAmbientLight.strengthAt(0f);
        for (float distance = 0.05f; distance <= 1.5f; distance += 0.05f) {
            float strength = ShortsAmbientLight.strengthAt(distance);
            assertTrue(strength <= previous + 1e-6f);
            assertTrue(strength > 0f);
            previous = strength;
        }
    }

    @Test
    public void aBarColorIsRicherAndDarkerWithTheSameHueAndBlackStaysBlack() {
        float[] red = {200f, 40f, 40f};
        ShortsAmbientLight.toBarTone(red);
        // No brighter than half, and the weakest channels are pulled down to a rich color of the same hue.
        assertEquals(127.5f, red[0], 0.1f);
        assertEquals(19.1f, red[1], 0.1f);
        assertEquals(red[1], red[2], 0.001f);

        float[] gray = {100f, 100f, 100f};
        ShortsAmbientLight.toBarTone(gray);
        assertEquals(gray[0], gray[1], 0.001f);
        assertEquals(gray[1], gray[2], 0.001f);
        assertTrue(gray[0] < 100f && gray[0] > 0f);

        float[] black = {0f, 0f, 0f};
        ShortsAmbientLight.toBarTone(black);
        assertEquals(0f, black[0] + black[1] + black[2], 0f);
    }

    @Test
    public void theRowsOfTheBarsAreDarkAndRichAndFadeIntoThePageWithoutASeam() {
        int windowHeight = 2400;
        int topBarEnd = 128;
        int bottomBarStart = 2337;
        int width = ShortsAmbientLight.glowEdge(PAGE_WIDTH, windowHeight);
        int height = ShortsAmbientLight.glowEdge(windowHeight, windowHeight);
        int[] glow = new int[width * height];
        float[] grid = new float[ShortsAmbientLight.GRID_VALUES];
        for (int index = 0; index < grid.length; index += ShortsAmbientLight.CHANNELS) {
            grid[index] = 200f;
            grid[index + 1] = 40f;
            grid[index + 2] = 40f;
        }

        // A Short that fills the page, which lies between the two bars.
        ShortsAmbientLight.renderGlow(grid, PAGE_WIDTH, windowHeight, 0, topBarEnd, PAGE_WIDTH, bottomBarStart,
                topBarEnd, bottomBarStart, glow, width, height);

        int statusBar = glow[width / 2];
        int page = glow[(height / 2) * width + width / 2];
        int navigationBar = glow[(height - 1) * width + width / 2];
        // The bars show the color of the video, and are lit, not black.
        assertTrue(red(statusBar) > 60 && red(navigationBar) > 60);
        // They are darker and richer than the video itself.
        assertTrue(red(statusBar) < red(page));
        assertTrue(red(navigationBar) < red(page));
        assertTrue((statusBar >> 8 & 0xFF) < (page >> 8 & 0xFF));

        // From the status bar into the page the colors move towards the page, never back.
        int previous = 0;
        for (int row = 3; row < 8; row++) {
            int current = red(glow[row * width + width / 2]);
            assertTrue(current >= previous);
            previous = current;
        }
    }

    @Test
    public void theBarsAreTheRowsThatTheSystemReservesAndOnlyThose() {
        // The page starts under the status bar.
        assertEquals(128, ShortsAmbientLight.topBarEnd(128, 128));
        // The page reaches under the status bar, as with a window that is edge to edge.
        assertEquals(100, ShortsAmbientLight.topBarEnd(0, 100));
        // The app keeps more room than the status bar above the page.
        assertEquals(300, ShortsAmbientLight.topBarEnd(300, 128));
        // A hidden status bar leaves nothing to fill, whatever the page does.
        assertEquals(0, ShortsAmbientLight.topBarEnd(128, 0));

        assertEquals(2211, ShortsAmbientLight.bottomBarStart(2211, 2400, 63));
        assertEquals(2337, ShortsAmbientLight.bottomBarStart(2400, 2400, 63));
        assertEquals(2400, ShortsAmbientLight.bottomBarStart(2400, 2400, 0));
        assertEquals(2400, ShortsAmbientLight.bottomBarStart(2400, 2400, -5));

        // The window owns the rows of the system navigation buttons whatever the page and the bars of the app do.
        assertEquals(2337, ShortsAmbientLight.systemNavStart(2400, 63));
        assertEquals(2274, ShortsAmbientLight.systemNavStart(2400, 126));
        assertEquals(2400, ShortsAmbientLight.systemNavStart(2400, 0));
        assertEquals(2400, ShortsAmbientLight.systemNavStart(2400, -5));
        assertEquals(0, ShortsAmbientLight.systemNavStart(100, 300));

        assertFalse(ShortsAmbientLight.hasBarRows(2400, 0, 2400));
        assertFalse(ShortsAmbientLight.hasBarRows(0, 128, 0));
        assertTrue(ShortsAmbientLight.hasBarRows(2400, 128, 2400));
        assertTrue(ShortsAmbientLight.hasBarRows(2400, 0, 2337));
    }
}
