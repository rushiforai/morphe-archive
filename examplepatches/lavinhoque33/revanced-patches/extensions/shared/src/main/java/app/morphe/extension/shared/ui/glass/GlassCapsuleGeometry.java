/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4424
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-11-13.
 */
package app.morphe.extension.shared.ui.glass;

/** Density-independent capsule decisions used by both the bar and the settings preview. */
public final class GlassCapsuleGeometry {
    private GlassCapsuleGeometry() {
    }

    /** Pack shown count and button width without allocating in the pre-draw callback. */
    public static long getButtonsLayout(int barWidth, int buttons, int contentWidth, int appMinWidth,
                                       int widthPercent, int spacing, int margin, int minTouchWidth, int minSpacing) {
        return getButtonsLayout(barWidth, buttons, contentWidth, appMinWidth, widthPercent, spacing, margin,
                minTouchWidth, minSpacing, false);
    }

    /**
     * @param fullWidth If the buttons share the whole width the capsule may have (the width percent of the bar),
     *                  also if they need less, so a bar with few buttons is as wide as one with many.
     */
    public static long getButtonsLayout(int barWidth, int buttons, int contentWidth, int appMinWidth,
                                       int widthPercent, int spacing, int margin, int minTouchWidth, int minSpacing,
                                       boolean fullWidth) {
        int maxWidth = Math.max(0, (barWidth - 2 * margin) * clamp(widthPercent, 50, 100) / 100);
        int minWidth = Math.max(minTouchWidth, appMinWidth);
        int minButtonWidth = Math.max(minWidth, contentWidth + minSpacing);
        int shown = Math.max(1, Math.min(buttons, maxWidth / minButtonWidth));
        int buttonWidth = fullWidth
                ? maxWidth / shown
                : Math.min(Math.max(minWidth, contentWidth + spacing), maxWidth / shown);
        return ((long) shown << 32) | (buttonWidth & 0xFFFFFFFFL);
    }

    public static int shownButtons(long layout) {
        return (int) (layout >>> 32);
    }

    public static int buttonWidth(long layout) {
        return (int) layout;
    }

    public static boolean isButtonShown(int index, int shown, int selected) {
        int lastShown = selected >= shown ? shown - 2 : shown - 1;
        return index <= lastShown || index == selected;
    }

    public static int getCapsuleHeight(int baseHeight, int contentHeight, int heightPercent, int verticalPadding) {
        int minHeight = contentHeight + 2 * verticalPadding;
        return Math.max(minHeight, Math.round(Math.max(baseHeight, minHeight) * clamp(heightPercent, 60, 160) / 100f));
    }

    public static float scaledAlpha(float alpha, int opacity) {
        return Math.max(0, Math.min(1, alpha * clamp(opacity, 0, 100) / 50f));
    }

    public static float cornerRadius(float requested, float height) {
        return Math.min(requested, height / 2);
    }

    public static float artworkRadius(float cardRadius, float padding, float minimum) {
        return Math.max(minimum, cardRadius - padding);
    }

    /**
     * @return The corner radius of the selected button indicator inside a capsule with this corner radius: concentric
     *         with the capsule, and at most half the height of the indicator, which is a pill in a round capsule.
     */
    public static float indicatorRadius(float capsuleRadius, float indicatorHeight, float inset) {
        return Math.max(0, Math.min(indicatorHeight / 2, capsuleRadius - inset));
    }

    /**
     * The left edge of the selected button indicator of a button: the button without the inset on both sides,
     * at most as wide as the maximum and centered on the button, and never before the start of the capsule.
     *
     * @param tabLeft The left of the button, in the coordinates of the capsule.
     */
    public static float indicatorLeft(float tabLeft, float tabWidth, float capsuleLeft, float inset,
                                      float maxWidth) {
        final float left = tabLeft + inset;
        final float width = tabWidth - 2 * inset;
        final float clipped = width > maxWidth ? left + (width - maxWidth) / 2 : left;
        return Math.max(clipped, capsuleLeft + inset);
    }

    /**
     * The right edge of the selected button indicator of a button, see {@link #indicatorLeft}. Never past the end of
     * the capsule.
     */
    public static float indicatorRight(float tabLeft, float tabWidth, float capsuleRight, float inset,
                                       float maxWidth) {
        final float right = tabLeft + tabWidth - inset;
        final float width = tabWidth - 2 * inset;
        final float clipped = width > maxWidth ? right - (width - maxWidth) / 2 : right;
        return Math.min(clipped, capsuleRight - inset);
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
