/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-01.
 *
 * The dark and rich colors of the system bars are adapted from the Shorts ambient mode of Morphe:
 * Copyright 2026 Morphe, https://github.com/MorpheApp/morphe-patches/pull/5946
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.shorts;

/**
 * The picture math of the Shorts ambient mode. It has no Android types, so it can run in plain JVM tests.
 * <p>
 * A video frame is reduced to a grid of {@link #BLOCKS} by {@link #BLOCKS} average colors. The grid follows the
 * video smoothly. The glow is the grid stretched over the rectangle of the video, with its outermost colors continued
 * outwards over the empty area, and getting darker with the distance to the video. It is made for the whole window,
 * so the page and the system bars above and below it get one continuous glow. The rows of the system bars are darker
 * and richer, so that the icons the system draws over them stay readable.
 */
final class ShortsAmbientLight {
    private ShortsAmbientLight() {
    }

    /** Blocks in a row and in a column of the grid of colors. */
    static final int BLOCKS = 16;
    static final int CHANNELS = 3;
    static final int GRID_VALUES = BLOCKS * BLOCKS * CHANNELS;

    /** The longest edge of the glow picture. It is blurred further when it is stretched over the screen. */
    static final int GLOW_LONG_EDGE = 64;
    private static final int GLOW_SHORT_EDGE_MIN = 8;

    /**
     * The longest edge of the copy that is taken of the video. Bars that are part of the picture are placed to
     * within a row of it, which is about a sixtieth of the height of the video.
     */
    private static final int CAPTURE_LONG_EDGE = 128;

    /** The empty area must be at least this share of the page, or the video counts as filling the page. */
    private static final float MIN_BAR_SHARE = 0.03f;

    /** Share of the way a color goes towards the new color of the video in one capture. */
    private static final float GLIDE_SHARE = 0.4f;
    /** The same, when the picture changed so much that it is a different scene or a different Short. */
    private static final float SCENE_CUT_SHARE = 0.7f;
    /** Mean difference of a channel, out of 255, from which a change of the picture is a scene cut. */
    private static final float SCENE_CUT_DIFFERENCE = 40f;
    /** Colors this close to the new color, out of 255, are set to it. */
    private static final float SNAP_DIFFERENCE = 1f;
    /** Smaller moves of a channel than this, out of 255, cannot be seen in the dimmed glow. */
    static final float VISIBLE_CHANGE = 0.5f;
    /** A picture whose colors are on average no brighter than this, out of 255, is a black frame: not a scene. */
    private static final float BLACK_FRAME_MEAN = 3f;

    /** How far from the video the glow has faded to its far strength, in shares of the longest page edge. */
    private static final float REACH_SHARE = 0.45f;
    private static final float NEAR_STRENGTH = 0.9f;
    private static final float FAR_STRENGTH = 0.35f;

    /**
     * The glow over the system bars is made as rich as this, and no brighter than this, out of 1. The values are
     * those of the glow of Morphe's Shorts ambient mode, without its lower limit, so black stays black.
     */
    private static final float BAR_SATURATION_SCALE = 1.25f;
    private static final float BAR_MAX_SATURATION = 0.85f;
    private static final float BAR_VALUE_SCALE = 0.75f;
    private static final float BAR_MAX_VALUE = 0.5f;
    /** Over this share of the longest window edge, from a system bar into the page, the dark colors fade out. */
    private static final float BAR_FEATHER_SHARE = 0.04f;

    /** Edge of the copy of a video with this edge, given the longest edge of the video. It keeps the aspect ratio. */
    static int captureEdge(int videoEdge, int longestVideoEdge) {
        return Math.max(BLOCKS, Math.round((float) videoEdge * CAPTURE_LONG_EDGE / longestVideoEdge));
    }

    /** Number of values in the glow picture for a page of this edge, given the longest page edge. */
    static int glowEdge(int pageEdge, int longestPageEdge) {
        return Math.max(GLOW_SHORT_EDGE_MIN, Math.round((float) pageEdge * GLOW_LONG_EDGE / longestPageEdge));
    }

    /**
     * True if the video leaves a visible empty area on any side of the page. A video that is larger than the page,
     * as a Short that fills the screen is, has none.
     */
    static boolean hasBars(int pageWidth, int pageHeight, int left, int top, int right, int bottom) {
        if (pageWidth <= 0 || pageHeight <= 0 || right <= left || bottom <= top) return false;

        int minWidth = Math.max(1, Math.round(pageWidth * MIN_BAR_SHARE));
        int minHeight = Math.max(1, Math.round(pageHeight * MIN_BAR_SHARE));
        return left >= minWidth || pageWidth - right >= minWidth
                || top >= minHeight || pageHeight - bottom >= minHeight;
    }

    /**
     * @return The end of the top system bar in the window. It is where the status bar ends or where the page starts,
     *         whichever is lower, so the room that the app keeps above the page is included. It is 0 while the
     *         status bar is hidden.
     */
    static int topBarEnd(int pageTop, int statusBarHeight) {
        return statusBarHeight <= 0 ? 0 : Math.max(pageTop, statusBarHeight);
    }

    /**
     * @return The start of the bottom system bar in the window: the navigation bar of the app and the area behind the
     *         navigation buttons of the system, or only that area when the page reaches under it.
     */
    static int bottomBarStart(int pageBottom, int windowHeight, int navigationBarHeight) {
        return Math.max(0, Math.min(pageBottom, windowHeight - Math.max(0, navigationBarHeight)));
    }

    /**
     * @return The start of the area behind the navigation buttons of the system, which is the window's own and is
     *         where the navigation bars inset begins. It is the height of the window when there is no such inset.
     */
    static int systemNavStart(int windowHeight, int navigationBarHeight) {
        return Math.max(0, windowHeight - Math.max(0, navigationBarHeight));
    }

    /** True if the window has rows of bars to fill, so it is more than the page. */
    static boolean hasBarRows(int windowHeight, int topBarEnd, int bottomBarStart) {
        return windowHeight > 0 && (topBarEnd > 0 || bottomBarStart < windowHeight);
    }

    /**
     * Averages the part of an ARGB picture that holds the video into the grid of colors: red, green and blue of every
     * block, out of 255. The part is {@code left, top, right, bottom} in pixels, with the right and the bottom
     * exclusive, and it must be at least {@link #BLOCKS} pixels wide and high.
     */
    static void averageBlocks(int[] pixels, int width, int left, int top, int right, int bottom, float[] grid) {
        int partWidth = right - left;
        int partHeight = bottom - top;

        for (int blockY = 0; blockY < BLOCKS; blockY++) {
            int blockTop = top + blockY * partHeight / BLOCKS;
            int blockBottom = Math.max(blockTop + 1, top + (blockY + 1) * partHeight / BLOCKS);

            for (int blockX = 0; blockX < BLOCKS; blockX++) {
                int blockLeft = left + blockX * partWidth / BLOCKS;
                int blockRight = Math.max(blockLeft + 1, left + (blockX + 1) * partWidth / BLOCKS);
                int red = 0;
                int green = 0;
                int blue = 0;

                for (int y = blockTop; y < blockBottom; y++) {
                    for (int x = blockLeft; x < blockRight; x++) {
                        int pixel = pixels[y * width + x];
                        red += (pixel >> 16) & 0xFF;
                        green += (pixel >> 8) & 0xFF;
                        blue += pixel & 0xFF;
                    }
                }

                float count = (blockRight - blockLeft) * (blockBottom - blockTop);
                int index = (blockY * BLOCKS + blockX) * CHANNELS;
                grid[index] = red / count;
                grid[index + 1] = green / count;
                grid[index + 2] = blue / count;
            }
        }
    }

    /** True for the grid of a black frame, as a video shows before its first picture or after it fades out. */
    static boolean isBlackFrame(float[] grid) {
        float total = 0f;
        for (int index = 0; index < GRID_VALUES; index++) {
            total += grid[index];
        }
        return total / GRID_VALUES <= BLACK_FRAME_MEAN;
    }

    /**
     * Moves the colors of {@code current} towards {@code target}: a share of the way, or all the way for a scene cut
     * or for colors that are almost there.
     *
     * @return the largest move of a channel, out of 255.
     */
    static float glide(float[] current, float[] target) {
        float totalDifference = 0f;
        for (int index = 0; index < GRID_VALUES; index++) {
            totalDifference += Math.abs(target[index] - current[index]);
        }
        float share = totalDifference / GRID_VALUES >= SCENE_CUT_DIFFERENCE ? SCENE_CUT_SHARE : GLIDE_SHARE;

        float largestMove = 0f;
        for (int index = 0; index < GRID_VALUES; index++) {
            float difference = target[index] - current[index];
            float move = Math.abs(difference) <= SNAP_DIFFERENCE ? difference : difference * share;
            current[index] += move;
            largestMove = Math.max(largestMove, Math.abs(move));
        }
        return largestMove;
    }

    /**
     * Draws the glow of a window into {@code glow}, a picture of {@code glowWidth} by {@code glowHeight} pixels that
     * is stretched over the whole window. The video lies at {@code left, top, right, bottom} in the window and shows
     * over the glow, so what it covers matters only to the colors next to it. The rows above {@code topBarEnd} and
     * from {@code bottomBarStart} are the system bars. They get the colors of {@link #toBarTone(float[])}, which
     * fade to the colors of the page over {@link #BAR_FEATHER_SHARE} of the window.
     */
    static void renderGlow(float[] grid, int pageWidth, int pageHeight, int left, int top, int right, int bottom,
                           int topBarEnd, int bottomBarStart, int[] glow, int glowWidth, int glowHeight) {
        float videoWidth = right - left;
        float videoHeight = bottom - top;
        float reach = REACH_SHARE * Math.max(pageWidth, pageHeight);
        float feather = Math.max(1f, BAR_FEATHER_SHARE * Math.max(pageWidth, pageHeight));
        float[] color = new float[CHANNELS];

        for (int row = 0; row < glowHeight; row++) {
            float pageY = (row + 0.5f) * pageHeight / glowHeight;
            float nearestY = Math.min(Math.max(pageY, top), bottom);
            float v = (nearestY - top) / videoHeight;
            float barShare = barShareAt(pageY, topBarEnd, bottomBarStart, pageHeight, feather);

            for (int column = 0; column < glowWidth; column++) {
                float pageX = (column + 0.5f) * pageWidth / glowWidth;
                float nearestX = Math.min(Math.max(pageX, left), right);
                float u = (nearestX - left) / videoWidth;

                float dx = pageX - nearestX;
                float dy = pageY - nearestY;
                float distance = dx == 0f && dy == 0f ? 0f : (float) Math.sqrt(dx * dx + dy * dy);
                glow[row * glowWidth + column] = shade(grid, u, v, strengthAt(distance / reach), barShare, color);
            }
        }
    }

    /**
     * @return How much of the dark colors of the system bars a row of the window gets, from 0 in the page to 1 in a
     *         system bar, with a ramp of {@code feather} rows into the page.
     */
    static float barShareAt(float y, int topBarEnd, int bottomBarStart, int windowHeight, float feather) {
        float share = 0f;
        if (topBarEnd > 0) {
            share = Math.max(share, clamp01((topBarEnd + feather - y) / feather));
        }
        if (bottomBarStart < windowHeight) {
            share = Math.max(share, clamp01((y - (bottomBarStart - feather)) / feather));
        }
        return share;
    }

    private static float clamp01(float value) {
        return Math.min(1f, Math.max(0f, value));
    }

    /**
     * Makes a color, red, green and blue out of 255, richer and darker in place, keeping its hue. A gray video leaves
     * a gray, a black one leaves black, and nothing gets brighter than half.
     */
    static void toBarTone(float[] rgb) {
        float max = Math.max(rgb[0], Math.max(rgb[1], rgb[2]));
        float min = Math.min(rgb[0], Math.min(rgb[1], rgb[2]));
        if (max <= 0f) return;

        float value = Math.min(BAR_MAX_VALUE, max / 255f * BAR_VALUE_SCALE);
        float saturation = Math.min(BAR_MAX_SATURATION, (max - min) / max * BAR_SATURATION_SCALE);
        float range = max - min;
        for (int channel = 0; channel < CHANNELS; channel++) {
            // 1 for the strongest channel, 0 for the weakest: where the channel lies on the hue.
            float position = range > 0f ? (rgb[channel] - min) / range : 1f;
            rgb[channel] = 255f * value * (1f - saturation * (1f - position));
        }
    }

    /** How bright the glow is at a distance from the video, where 1 is the reach of the glow. */
    static float strengthAt(float distance) {
        float t = Math.min(1f, distance);
        float smooth = t * t * (3f - 2f * t);
        return NEAR_STRENGTH + (FAR_STRENGTH - NEAR_STRENGTH) * smooth;
    }

    /**
     * The color of the grid at {@code u, v}, both from 0 to 1, as opaque ARGB scaled by {@code strength}, with the
     * dark colors of the system bars for {@code barShare} of it.
     *
     * @param color scratch for the three channels.
     */
    private static int shade(float[] grid, float u, float v, float strength, float barShare, float[] color) {
        float x = Math.min(Math.max(u * BLOCKS - 0.5f, 0f), BLOCKS - 1);
        float y = Math.min(Math.max(v * BLOCKS - 0.5f, 0f), BLOCKS - 1);
        int x0 = (int) x;
        int y0 = (int) y;
        int x1 = Math.min(x0 + 1, BLOCKS - 1);
        int y1 = Math.min(y0 + 1, BLOCKS - 1);
        float shareX = x - x0;
        float shareY = y - y0;
        int topLeft = (y0 * BLOCKS + x0) * CHANNELS;
        int topRight = (y0 * BLOCKS + x1) * CHANNELS;
        int bottomLeft = (y1 * BLOCKS + x0) * CHANNELS;
        int bottomRight = (y1 * BLOCKS + x1) * CHANNELS;

        for (int channel = 0; channel < CHANNELS; channel++) {
            float upper = grid[topLeft + channel] + (grid[topRight + channel] - grid[topLeft + channel]) * shareX;
            float lower = grid[bottomLeft + channel]
                    + (grid[bottomRight + channel] - grid[bottomLeft + channel]) * shareX;
            color[channel] = upper + (lower - upper) * shareY;
        }

        if (barShare > 0f) {
            float red = color[0];
            float green = color[1];
            float blue = color[2];
            toBarTone(color);
            color[0] = red + (color[0] - red) * barShare;
            color[1] = green + (color[1] - green) * barShare;
            color[2] = blue + (color[2] - blue) * barShare;
        }

        int result = 0xFF000000;
        for (int channel = 0; channel < CHANNELS; channel++) {
            int value = Math.min(255, Math.max(0, Math.round(color[channel] * strength)));
            result |= value << (16 - 8 * channel);
        }
        return result;
    }
}
