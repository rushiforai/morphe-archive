/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches;

/**
 * The size rules of the capsule of the glass navigation bar of YouTube Music that depend on the floating miniplayer
 * and on the style settings. Everything is in pixels and free of views, so each rule can be tested alone.
 */
final class MusicGlassNavigationBarGeometry {
    /**
     * The corner radius of the capsule in parts of its height: corners like the glass miniplayer, or round ends.
     */
    static final float CORNER_RADIUS_FRACTION_DEFAULT = 0.3f;
    static final float CORNER_RADIUS_FRACTION_ROUND = 0.5f;

    private MusicGlassNavigationBarGeometry() {
    }

    /** Track each edge independently: the app can replace just the bottom inset on rotation. */
    static final class Padding {
        private int written;
        private int extra;

        int applied(int current) {
            return current == written ? extra : 0;
        }

        int update(int current, int spacing) {
            int base = current - applied(current);
            extra = spacing;
            written = base + spacing;
            return written;
        }
    }

    static boolean isHorizontal(int width, int height, int addedPadding) {
        // The extra room must not turn a short horizontal bar into a rail on the next measure.
        return height > addedPadding && width > 2 * (height - addedPadding);
    }

    static int glassTopPadding(int base, int gap, boolean mergeConfigured) {
        // Never change the measured bar height mid-drag when the merged card temporarily separates.
        return mergeConfigured ? base : base + gap;
    }

    static int glassBottomPadding(int neededRoom, int belowButtons, int belowBar, int spacing) {
        return Math.max(0, neededRoom - belowButtons - belowBar) + spacing;
    }

    static float getCornerRadiusFraction(boolean round) {
        return round ? CORNER_RADIUS_FRACTION_ROUND : CORNER_RADIUS_FRACTION_DEFAULT;
    }

    /**
     * @param miniplayerWidth The width of the miniplayer view.
     * @param horizontalInset The room between the ends of the card and the ends of the miniplayer view.
     * @return The width of the card of the miniplayer, which is the width the capsule may have at most.
     */
    static int getMiniplayerCardWidth(int miniplayerWidth, int horizontalInset) {
        return miniplayerWidth - 2 * horizontalInset;
    }

    /**
     * @param cardWidth          The width of the card of the miniplayer in the last frame it was laid out, or 0.
     * @param cardWindowWidth    The width of the window in that frame.
     * @param windowWidth        The width of the window now.
     * @return The width of the card of the miniplayer if it is known for this width of the window, or 0. The app
     *         makes the floating miniplayer narrower in landscape, so a width from the other orientation is wrong.
     */
    static int getKnownCardWidth(int cardWidth, int cardWindowWidth, int windowWidth) {
        return cardWindowWidth == windowWidth && cardWidth > 0 ? cardWidth : 0;
    }

    /**
     * @param cardWidth The width of the card of the miniplayer, or 0 if not known.
     * @return The width the capsule and the room on its sides are laid out in: at most as wide as the miniplayer.
     *         The capsule is never laid out wider than the bar.
     */
    static int getLayoutWidth(int barWidth, int cardWidth, int margin) {
        return cardWidth > 0 ? Math.min(barWidth, cardWidth + 2 * margin) : barWidth;
    }

    /**
     * @param merged      If the capsule is the card the miniplayer and the bar share, as wide as the miniplayer.
     * @param layoutWidth See {@link #getLayoutWidth}.
     * @return The room on both sides of the buttons, so the capsule is centered in the bar. A capsule that is not
     *         merged is as wide as its buttons.
     */
    static int getHorizontalPadding(boolean merged, int barWidth, int layoutWidth, int shown, int buttonWidth,
                                    int margin) {
        return merged
                ? (barWidth - layoutWidth) / 2 + margin
                : Math.max(margin, (barWidth - shown * buttonWidth) / 2);
    }
}
