/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

/**
 * Where the whole video picture goes on screen for the Custom fullscreen video scale and for the
 * vertical alignment of the Fit picture.
 * <p>
 * Every rectangle is the picture itself, from its first to its last pixel. The caller maps the video
 * onto the rectangle, so a rectangle that fits the window can never crop the video. The rectangles
 * are filled into reusable {@link Region}s, because they are worked out for every drawn frame.
 * <p>
 * No Android types are used here, so the geometry is tested on the JVM.
 */
final class VideoScaleGeometry {

    /** Share of the gap between the fitted and the usable size at which an axis is filled completely. */
    static final int MAX_PERCENT = 100;

    /** Landscape shape of the 16:10 preset. A portrait video gets it turned upright. */
    static final float RATIO_16_10 = 16f / 10f;

    /** Landscape shape of the 3:2 preset. A portrait video gets it turned upright. */
    static final float RATIO_3_2 = 3f / 2f;

    /**
     * A rectangle in the pixels of the window's root view.
     */
    static final class Region {
        float left;
        float top;
        float right;
        float bottom;

        void set(float left, float top, float right, float bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        float width() {
            return right - left;
        }

        float height() {
            return bottom - top;
        }

        void offsetVertically(float dy) {
            top += dy;
            bottom += dy;
        }
    }

    private VideoScaleGeometry() {
    }

    /**
     * The window without the room of the display cutout, which the video must not be drawn under.
     * Insets that would leave no room at all are ignored.
     */
    static void usableRegion(int windowWidth, int windowHeight,
                             int insetLeft, int insetTop, int insetRight, int insetBottom,
                             Region out) {
        final boolean validInsets = insetLeft >= 0 && insetTop >= 0 && insetRight >= 0 && insetBottom >= 0
                && insetLeft + insetRight < windowWidth
                && insetTop + insetBottom < windowHeight;
        if (validInsets) {
            out.set(insetLeft, insetTop, windowWidth - insetRight, windowHeight - insetBottom);
        } else {
            out.set(0f, 0f, windowWidth, windowHeight);
        }
    }

    /**
     * The largest rectangle of {@code aspect} that fits inside {@code usable}, centered in it.
     */
    static void fit(Region usable, float aspect, Region out) {
        final float usableWidth = usable.width();
        final float usableHeight = usable.height();

        final float width;
        final float height;
        if (aspect >= usableWidth / usableHeight) {
            width = usableWidth;
            height = usableWidth / aspect;
        } else {
            height = usableHeight;
            width = usableHeight * aspect;
        }

        centerIn(usable, width, height, out);
    }

    /**
     * The picture of Custom: the fitted video grown on each axis on its own toward the usable
     * region. 0 percent keeps the fitted size on that axis and 100 percent fills the usable region on
     * it. The result stays centered, inside the usable region, and an axis the fitted video already
     * fills cannot grow, so the picture is never zoomed past the region.
     *
     * @param widthPercent  Share of the gap between the fitted and the usable width, clamped to 0..100.
     * @param heightPercent Share of the gap between the fitted and the usable height, clamped to 0..100.
     */
    static void custom(Region usable, float videoAspect, int widthPercent, int heightPercent, Region out) {
        fit(usable, videoAspect, out);

        final float width = interpolate(out.width(), usable.width(), widthPercent);
        final float height = interpolate(out.height(), usable.height(), heightPercent);

        centerIn(usable, width, height, out);
    }

    /**
     * The largest centered rectangle of a preset shape. The video is mapped onto all of it, so a
     * video of another shape is stretched to the preset instead of cropped.
     *
     * @param landscapeRatio {@link #RATIO_16_10} or {@link #RATIO_3_2}. A portrait video uses the same
     *                       shape turned upright, such as 10:16 for 16:10.
     */
    static void ratio(Region usable, float videoAspect, float landscapeRatio, Region out) {
        final float aspect = videoAspect < 1f ? 1f / landscapeRatio : landscapeRatio;

        fit(usable, aspect, out);
    }

    /**
     * Height of the picture of {@link #ratio} in a window of {@code windowWidth} by {@code windowHeight},
     * for captions that are sized from the height of the video.
     */
    static float ratioHeight(float windowWidth, float windowHeight, float videoAspect, float landscapeRatio) {
        final float aspect = videoAspect < 1f ? 1f / landscapeRatio : landscapeRatio;

        return Math.min(windowHeight, windowWidth / aspect);
    }

    /**
     * How far the picture moves to touch the top or the bottom of the usable region, in pixels with
     * up negative.
     * <p>
     * The picture only uses the free space that is on both sides of it in the window. A picture the app
     * already moved to one side, such as a video above an open panel, or a picture that is larger than
     * the window, such as a pinch zoomed one, has no free space on that side, so it stays where it is.
     * A cutout takes room from the top or the bottom of the usable region, which the picture keeps clear.
     *
     * @param usable       The window without the room of the display cutout.
     * @param windowHeight Height of the whole window.
     * @param picture      The picture before the alignment.
     * @param direction    -1 for the top, 0 to keep the picture where it is, 1 for the bottom.
     */
    static float verticalShift(Region usable, float windowHeight, Region picture, int direction) {
        if (direction == 0) {
            return 0f;
        }

        final float freeSpace = Math.max(0f, Math.min(picture.top, windowHeight - picture.bottom));
        if (direction < 0) {
            return -Math.min(freeSpace, Math.max(0f, picture.top - usable.top));
        }
        return Math.min(freeSpace, Math.max(0f, usable.bottom - picture.bottom));
    }

    private static void centerIn(Region usable, float width, float height, Region out) {
        final float left = usable.left + (usable.width() - width) / 2f;
        final float top = usable.top + (usable.height() - height) / 2f;

        out.set(left, top, left + width, top + height);
    }

    /**
     * @param percent Share of the way from {@code from} to {@code to}, clamped to 0..100.
     *                Both ends are exact, so 100 percent is the full size without rounding error.
     */
    static float interpolate(float from, float to, int percent) {
        if (percent <= 0) {
            return from;
        }
        if (percent >= MAX_PERCENT) {
            return to;
        }
        return from + (to - from) * percent / MAX_PERCENT;
    }
}
