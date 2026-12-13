/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-06.
 * Modified by lavinhoque33, 2026-11-10.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.general;

/** Pure decisions shared by the floating navigation bar and its inset hooks. */
public final class NavigationBarRoom {
    private NavigationBarRoom() {
    }

    public static boolean isEnabled(boolean glass, boolean opaque, boolean hidden) {
        return glass && !opaque && !hidden;
    }

    public static int keyboardRoom(boolean enabled, boolean keyboardVisible, int original, int systemBars) {
        return enabled && keyboardVisible ? Math.min(original, systemBars) : original;
    }

    /**
     * The corner radius of the capsule in parts of its height: round ends, or corners like the glass miniplayer.
     */
    public static final float CORNER_RADIUS_FRACTION_ROUND = 0.5f;
    public static final float CORNER_RADIUS_FRACTION_SQUARE = 0.3f;

    public static float cornerRadiusFraction(boolean round) {
        return round ? CORNER_RADIUS_FRACTION_ROUND : CORNER_RADIUS_FRACTION_SQUARE;
    }

    /**
     * The bottom padding of the navigation bar: the room the app leaves for the system navigation buttons, at least
     * the floating room, and the bottom margin on top of it. The margin is not part of the room the app knows,
     * so it is added once, where the padding is set, never to a padding that already has it.
     *
     * @param room         The room the app leaves below the buttons, without the margin.
     * @param floatingRoom The least room between the capsule and the bottom of the screen.
     * @param margin       The bottom margin, or 0 where it does not apply, such as for a navigation rail.
     */
    public static int paddingRoom(int room, int floatingRoom, int margin) {
        return Math.max(room, floatingRoom) + margin;
    }

    /**
     * @param padding The bottom padding the navigation bar has now.
     * @param margin  The bottom margin the padding has.
     * @return The room the app left below the buttons, the padding without the margin.
     */
    public static int appPadding(int padding, int margin) {
        return Math.max(0, padding - margin);
    }

    /**
     * @param bottomRoom   The bottom padding of the navigation bar.
     * @param floatingRoom The least room between the capsule and the bottom of the screen.
     * @param margin       The bottom margin the padding has.
     * @param maxTuck      The most the capsule reaches into the room for the system navigation buttons.
     * @return How far the bottom of the capsule is moved down into the room below the buttons. The floating room
     *         and the margin are never reached into, or the margin would show smaller than set.
     */
    public static int capsuleTuck(int bottomRoom, int floatingRoom, int margin, int maxTuck) {
        return Math.max(0, Math.min(bottomRoom - floatingRoom - margin, maxTuck));
    }

    /** First Android version (14, API 34) that draws the blurred background of the navigation bar. */
    public static final int MINIMUM_BLUR_SDK = 34;

    /**
     * @param sdk                  The Android version of the device.
     * @param hardwareAccelerated  If the canvas is hardware accelerated, which the blur is drawn for.
     * @param blurLeftOutByStyle   If the navigation bar style leaves the blur out, which is a translucent color.
     * @return If the blurred background of the navigation bar is drawn.
     */
    public static boolean useBlur(int sdk, boolean hardwareAccelerated, boolean blurLeftOutByStyle) {
        return sdk >= MINIMUM_BLUR_SDK && hardwareAccelerated && !blurLeftOutByStyle;
    }
}
