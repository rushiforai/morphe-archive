/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */

package app.morphe.extension.youtube.patches.shorts;

import java.util.Arrays;

/**
 * Finds the black bars that are part of the picture of a video, as a wide clip posted as a Short has: the player
 * shows a frame that fills the screen, and the clip sits in the middle of it. It has no Android types, so it can run
 * in plain JVM tests.
 * <p>
 * Bars are taken from a small copy of the frame, as rows at the top and the bottom, or columns at the sides, that are
 * black from edge to edge. A frame only counts as having bars when
 * <ul>
 * <li>the bars are as thick on both sides and the picture between them is not a thin line,
 * <li>the picture starts sharply next to the bars, so a dark scene with a dark top does not count, and
 * <li>the same bars are seen in several captures in a row.
 * </ul>
 * Once found, the bars are kept as long as the rows and columns they cover stay dark. That keeps them through a dark
 * scene or a fade, and drops them as soon as the picture reaches into them, so nothing of the picture is covered.
 */
final class ShortsBakedBars {
    static final int TOP = 0;
    static final int BOTTOM = 1;
    static final int LEFT = 2;
    static final int RIGHT = 3;

    static final int NO_EVENT = 0;
    /** Bars were found, or other bars replaced them. */
    static final int LOCKED = 1;
    /** The picture reached into the bars that were kept. */
    static final int RELEASED = 2;

    /** Rows and columns of a black bar have a brightest pixel and an average, out of 255, no higher than these. */
    private static final int BLACK_MAX_LUMA = 48;
    private static final int BLACK_MEAN_LUMA = 8;
    /** The same, for bars that are kept: a little looser, so noise and dark scenes do not release them. */
    private static final int HELD_MAX_LUMA = 80;
    private static final int HELD_MEAN_LUMA = 24;
    /** One of the two rows or columns next to the bars is at least this bright on average, out of 255. */
    private static final int EDGE_MEAN_LUMA = 24;

    private static final float MIN_BAR_SHARE = 0.03f;
    private static final float MIN_PICTURE_SHARE = 0.2f;
    /** The bars at the two sides may differ by this share of the thicker one. */
    private static final float MAX_UNEVEN_SHARE = 0.25f;
    private static final int MIN_UNEVEN_PIXELS = 2;
    /** Captures in a row that must show the same bars. */
    private static final int LOCK_AFTER_CAPTURES = 4;
    private static final int TOLERANCE_PIXELS = 1;

    /** The first row or column next to the bars mixes the picture with the bars. It is left out of the colors. */
    private static final int EDGE_MARGIN = 1;

    private int width;
    private int height;
    private int[] rowSum = new int[0];
    private int[] rowMax = new int[0];
    private int[] columnSum = new int[0];
    private int[] columnMax = new int[0];

    /** The bars of the current capture: rows at the top and the bottom, columns at the left and the right. */
    private final int[] found = new int[4];
    /** The bars of the first of the captures in a row that agree. */
    private final int[] anchor = new int[4];
    /** The thinnest bars of the captures in a row that agree, which are the safe ones to use. */
    private final int[] thinnest = new int[4];
    private final int[] held = new int[4];
    private int agreeingCaptures;
    private boolean locked;

    /** Forgets all bars, for a capture of another size. */
    void reset(int newWidth, int newHeight) {
        width = newWidth;
        height = newHeight;
        if (rowSum.length != newHeight) {
            rowSum = new int[newHeight];
            rowMax = new int[newHeight];
        }
        if (columnSum.length != newWidth) {
            columnSum = new int[newWidth];
            columnMax = new int[newWidth];
        }
        Arrays.fill(held, 0);
        agreeingCaptures = 0;
        locked = false;
    }

    boolean isLocked() {
        return locked;
    }

    /** True if the last captures showed bars, so that more captures are worth taking soon. */
    boolean isWatching() {
        return locked || agreeingCaptures > 0;
    }

    /** Rows of the bar at the top or the bottom, or columns at the left or the right, of the kept bars. */
    int run(int side) {
        return locked ? held[side] : 0;
    }

    /** The part of the capture that holds the picture, in pixels. The right and the bottom are exclusive. */
    int pictureLeft() {
        return run(LEFT) == 0 ? 0 : run(LEFT) + EDGE_MARGIN;
    }

    int pictureTop() {
        return run(TOP) == 0 ? 0 : run(TOP) + EDGE_MARGIN;
    }

    int pictureRight() {
        return run(RIGHT) == 0 ? width : width - run(RIGHT) - EDGE_MARGIN;
    }

    int pictureBottom() {
        return run(BOTTOM) == 0 ? height : height - run(BOTTOM) - EDGE_MARGIN;
    }

    /**
     * Looks at a capture.
     *
     * @return {@link #LOCKED} or {@link #RELEASED} if the kept bars changed, {@link #NO_EVENT} otherwise.
     */
    int update(int[] pixels, int captureWidth, int captureHeight) {
        if (captureWidth != width || captureHeight != height) reset(captureWidth, captureHeight);

        measure(pixels);

        int event = NO_EVENT;
        if (locked && !heldBarsStayDark()) {
            locked = false;
            agreeingCaptures = 0;
            event = RELEASED;
        }

        if (!detect()) {
            agreeingCaptures = 0;
            return event;
        }

        if (agreeingCaptures > 0 && agree(anchor, found)) {
            agreeingCaptures++;
            for (int side = 0; side < found.length; side++) {
                thinnest[side] = Math.min(thinnest[side], found[side]);
            }
        } else {
            System.arraycopy(found, 0, anchor, 0, found.length);
            System.arraycopy(found, 0, thinnest, 0, found.length);
            agreeingCaptures = 1;
        }

        if (agreeingCaptures >= LOCK_AFTER_CAPTURES && (!locked || !agree(held, thinnest))) {
            System.arraycopy(thinnest, 0, held, 0, held.length);
            locked = true;
            event = LOCKED;
        }
        return event;
    }

    /** Sums and brightest pixels of every row and column of the capture. */
    private void measure(int[] pixels) {
        Arrays.fill(rowSum, 0);
        Arrays.fill(rowMax, 0);
        Arrays.fill(columnSum, 0);
        Arrays.fill(columnMax, 0);

        for (int y = 0; y < height; y++) {
            int base = y * width;
            for (int x = 0; x < width; x++) {
                int pixel = pixels[base + x];
                int luma = (54 * ((pixel >> 16) & 0xFF) + 183 * ((pixel >> 8) & 0xFF) + 19 * (pixel & 0xFF)) >> 8;
                rowSum[y] += luma;
                columnSum[x] += luma;
                if (luma > rowMax[y]) rowMax[y] = luma;
                if (luma > columnMax[x]) columnMax[x] = luma;
            }
        }
    }

    /** Fills {@link #found} and returns true if the capture shows bars. */
    private boolean detect() {
        Arrays.fill(found, 0);
        boolean rows = detectAxis(rowSum, rowMax, height, width, TOP);
        boolean columns = detectAxis(columnSum, columnMax, width, height, LEFT);
        return rows || columns;
    }

    private boolean detectAxis(int[] sum, int[] max, int length, int across, int firstSide) {
        int first = 0;
        while (first < length && isBlack(sum[first], max[first], across, BLACK_MEAN_LUMA, BLACK_MAX_LUMA)) first++;
        if (first >= length) return false;

        int last = 0;
        while (last < length - first
                && isBlack(sum[length - 1 - last], max[length - 1 - last], across, BLACK_MEAN_LUMA, BLACK_MAX_LUMA)) {
            last++;
        }

        int minimumBar = Math.max(2, (int) Math.ceil(length * MIN_BAR_SHARE));
        if (first < minimumBar || last < minimumBar) return false;
        if (length - first - last < length * MIN_PICTURE_SHARE) return false;

        int thicker = Math.max(first, last);
        if (Math.abs(first - last) > Math.max(MIN_UNEVEN_PIXELS, Math.round(thicker * MAX_UNEVEN_SHARE))) return false;

        boolean sharpAtFirst = Math.max(sum[first], sum[first + 1]) >= EDGE_MEAN_LUMA * across;
        int lastPicture = length - last - 1;
        boolean sharpAtLast = Math.max(sum[lastPicture], sum[lastPicture - 1]) >= EDGE_MEAN_LUMA * across;
        if (!sharpAtFirst || !sharpAtLast) return false;

        found[firstSide] = first;
        found[firstSide + 1] = last;
        return true;
    }

    private static boolean isBlack(int sum, int max, int across, int meanLimit, int maxLimit) {
        return max <= maxLimit && sum <= meanLimit * across;
    }

    private boolean heldBarsStayDark() {
        return runStaysDark(rowSum, rowMax, height, width, held[TOP], held[BOTTOM])
                && runStaysDark(columnSum, columnMax, width, height, held[LEFT], held[RIGHT]);
    }

    private static boolean runStaysDark(int[] sum, int[] max, int length, int across, int first, int last) {
        for (int index = 0; index < first; index++) {
            if (!isBlack(sum[index], max[index], across, HELD_MEAN_LUMA, HELD_MAX_LUMA)) return false;
        }
        for (int index = length - last; index < length; index++) {
            if (!isBlack(sum[index], max[index], across, HELD_MEAN_LUMA, HELD_MAX_LUMA)) return false;
        }
        return true;
    }

    private static boolean agree(int[] first, int[] second) {
        for (int side = 0; side < first.length; side++) {
            if (Math.abs(first[side] - second[side]) > TOLERANCE_PIXELS) return false;
        }
        return true;
    }
}
