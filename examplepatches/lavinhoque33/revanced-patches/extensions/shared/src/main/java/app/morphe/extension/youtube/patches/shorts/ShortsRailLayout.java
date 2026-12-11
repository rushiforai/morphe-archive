/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 * Modified by lavinhoque33, 2026-12-10.
 */

package app.morphe.extension.youtube.patches.shorts;

import android.view.View;

/**
 * Decides when the added buttons of the Shorts action buttons are shown, and how many of them fit.
 */
final class ShortsRailLayout {
    /** The checks of a shrunk size, and the margin that makes the next one smaller than an exact fit. */
    private static final int FIT_ATTEMPTS = 6;
    private static final float FIT_SAFETY = 0.99f;

    private ShortsRailLayout() {
    }

    /**
     * The buttons follow the footer that holds the action buttons.
     * They are hidden while the footer is not shown, as before the page has loaded and while the app hides it,
     * and while the app is in the clear mode, when the action buttons are hidden by the app as Litho components.
     */
    static boolean shouldShow(int footerVisibility, int footerHeight, float footerAlpha, boolean clearMode) {
        return footerVisibility == View.VISIBLE && footerHeight > 0 && footerAlpha > 0 && !clearMode;
    }

    /**
     * The buttons are stacked right above the footer, so the space for them ends at its top edge.
     * The topmost buttons are the first to go when the space is short, as with the comments open or on a
     * small screen, so that the Clear screen button, which is closest to the Like button, stays.
     *
     * @param footerTop   Top edge of the footer in the overlay.
     * @param buttonSize  Height of one button.
     * @param reservedTop Height at the top of the overlay that the buttons must not reach, which has the
     *                    progress bar and the icons above the Shorts player.
     * @param enabled     Number of buttons that are turned on.
     * @return The number of buttons to show, from the bottom of the stack.
     */
    static int visibleCount(int footerTop, int buttonSize, int reservedTop, int enabled) {
        if (buttonSize <= 0 || enabled <= 0) return 0;

        int fitting = (footerTop - reservedTop) / buttonSize;
        return Math.max(0, Math.min(enabled, fitting));
    }

    /**
     * @return Distance from the top of the overlay to the top of the stack, which ends at the footer.
     */
    static int stackTop(int footerTop, int stackHeight) {
        return Math.max(0, footerTop - stackHeight);
    }

    /**
     * The width of a text in one size.
     */
    interface TextWidth {
        float at(float textSize);
    }

    /**
     * A label keeps the size of the labels of the app while it fits between the insets of the button. A longer one,
     * such as a translation, is shrunk to fit, and the caller truncates it if it does not fit in the smallest size.
     * The width of a text is nearly linear in its size, so the first guess is scaled from the base size, and it is
     * checked and scaled again because a smaller size does not give exactly the scaled width.
     *
     * @param baseSize       The size of the labels of the app, in pixels.
     * @param minSize        The smallest size to shrink to, in pixels. It is at most the base size.
     * @param availableWidth Width between the insets of the button, in pixels.
     * @param width          Measures the label in a size, in pixels.
     * @return The size to give the label, in pixels, between the smallest and the base size.
     */
    static float fitTextSize(float baseSize, float minSize, float availableWidth, TextWidth width) {
        float baseWidth = width.at(baseSize);
        if (baseWidth <= availableWidth || availableWidth <= 0) return baseSize;

        float size = Math.max(minSize, baseSize * availableWidth / baseWidth);
        for (int attempt = 0; attempt < FIT_ATTEMPTS && size > minSize; attempt++) {
            float sizeWidth = width.at(size);
            if (sizeWidth <= availableWidth) break;

            size = Math.max(minSize, size * availableWidth / sizeWidth * FIT_SAFETY);
        }

        return size;
    }
}
