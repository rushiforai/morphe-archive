/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 * Miniplayer edge snap, fling and scroll: commit 8d750b05c956e9698ef24c81ef94cfcb8deecfdf by Anurag Rai.
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.player;

import android.graphics.Rect;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * Motion of the floating miniplayer, which is the one YouTube lets the user drag to the screen corners.
 * It snaps to the nearest side at the height it was dropped, instead of to the nearest corner,
 * and it can stay where it is while the navigation bar hides or shows.
 * <p>
 * Everything here runs inside the stock controller of the miniplayer, which is not replaced.
 * The docked minimal bar has no corners to snap to and is left alone.
 *
 * @see MiniplayerPatch
 */
@SuppressWarnings("unused")
public final class FloatingMiniplayerPatch {

    /**
     * Floating miniplayer controller. Methods are added during patching.
     */
    public interface MiniplayerCornerController {
        /**
         * @return The rect the miniplayer has now.
         */
        Rect patch_getMiniplayerRect();

        /**
         * @param corner Index of the corner: top left, top right, bottom left or bottom right.
         * @return A new rect of the miniplayer at the corner.
         */
        Rect patch_getCornerRect(int corner);
    }

    /**
     * Corners in the order of the enum YouTube uses.
     */
    static final int CORNER_TOP_LEFT = 0;
    static final int CORNER_TOP_RIGHT = 1;
    static final int CORNER_BOTTOM_LEFT = 2;
    static final int CORNER_BOTTOM_RIGHT = 3;

    /**
     * How far ahead in seconds the horizontal velocity of a fling is projected, to choose the side to snap to.
     * The vertical velocity is not used, as the miniplayer keeps the height it was released at.
     */
    static final float FLING_PROJECTION_SECONDS = 0.2f;

    /**
     * If a fling of the miniplayer is being handled, and its horizontal velocity.
     */
    private static boolean flinging;
    private static float flingVelocityX;

    /**
     * If the stock code is moving the miniplayer to the nearest corner because it was dropped.
     */
    private static boolean dropping;

    /**
     * The corners of a floating miniplayer and the rect it has now.
     */
    static final class MiniplayerCorners {
        final Rect current;
        final Rect topLeft;
        final Rect topRight;
        final Rect bottomLeft;
        final Rect bottomRight;

        MiniplayerCorners(MiniplayerCornerController controller) {
            current = controller.patch_getMiniplayerRect();
            topLeft = controller.patch_getCornerRect(CORNER_TOP_LEFT);
            topRight = controller.patch_getCornerRect(CORNER_TOP_RIGHT);
            bottomLeft = controller.patch_getCornerRect(CORNER_BOTTOM_LEFT);
            bottomRight = controller.patch_getCornerRect(CORNER_BOTTOM_RIGHT);
        }

        /**
         * @return If the miniplayer is shown and is not docked. A docked miniplayer
         *         has the same rect at every corner.
         */
        boolean isFloatingOnScreen(int screenWidth) {
            if (current.isEmpty() || topLeft.equals(topRight) || bottomLeft.equals(bottomRight)) {
                return false;
            }

            return current.right > 0 && current.left < screenWidth;
        }

        /**
         * The middle between the two sides, which is not the middle of the
         * screen if the insets are not the same on both sides.
         */
        boolean isLeftSide(int centerX) {
            return centerX < (topLeft.right + topRight.left) / 2;
        }

        /**
         * @return The top limited to between the top and bottom corners of the side.
         */
        int clampTop(boolean leftSide, int top) {
            final int topCornerTop = (leftSide ? topLeft : topRight).top;
            final int bottomCornerTop = (leftSide ? bottomLeft : bottomRight).top;

            return clamp(top, Math.min(topCornerTop, bottomCornerTop), Math.max(topCornerTop, bottomCornerTop));
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    private static int getScreenWidth() {
        return Utils.getContext().getResources().getDisplayMetrics().widthPixels;
    }

    /**
     * Injection point.
     * Called when a fling of the miniplayer starts.
     */
    public static void setFlingVelocity(float velocityX) {
        if (MiniplayerPatch.isSnapToSidesEnabled()) {
            beginFling(velocityX);
        }
    }

    static void beginFling(float velocityX) {
        flinging = true;
        flingVelocityX = velocityX;
    }

    /**
     * Injection point.
     * Called when a fling of the miniplayer ends, which may not snap the miniplayer.
     */
    public static void clearFlingVelocity() {
        flinging = false;
        flingVelocityX = 0;
    }

    /**
     * Injection point.
     * Called when the stock code moves the miniplayer to the nearest corner after it was dropped.
     * The snap that follows is a drop and not an action such as the TalkBack one, which names the corner.
     */
    public static void startDrop() {
        if (MiniplayerPatch.isSnapToSidesEnabled()) {
            beginDrop();
        }
    }

    static void beginDrop() {
        dropping = true;
    }

    /**
     * Ends the drop or fling that moves the miniplayer to a corner.
     *
     * @return If the corner was chosen by a drop or fling, and not by an action that names the corner.
     */
    static boolean consumeSnapGesture() {
        final boolean gesture = dropping || flinging;

        dropping = false;
        clearFlingVelocity();

        return gesture;
    }

    /**
     * Injection point.
     * Moves the miniplayer to the nearest side at the height it was dropped,
     * instead of to the nearest corner.
     *
     * @param target The rect of the corner the miniplayer is about to move to.
     */
    public static void snapToSide(MiniplayerCornerController controller, Rect target) {
        if (!MiniplayerPatch.isSnapToSidesEnabled()) return;

        try {
            final float velocityX = flingVelocityX;
            if (!consumeSnapGesture()) return;

            moveToSide(new MiniplayerCorners(controller), target, getScreenWidth(), velocityX);
        } catch (Exception ex) {
            Logger.printException(() -> "snapToSide failure", ex);
        }
    }

    /**
     * Injection point.
     * Keeps the miniplayer at its height when the layout changes, such as when scrolling.
     *
     * @param bounds The new rect of the miniplayer.
     */
    public static void keepPositionOnLayout(MiniplayerCornerController controller, Rect bounds) {
        if (!MiniplayerPatch.isStopAutoMoveOnScrollEnabled()) return;

        try {
            keepPosition(controller, bounds, false);
        } catch (Exception ex) {
            Logger.printException(() -> "keepPositionOnLayout failure", ex);
        }
    }

    /**
     * Injection point.
     * Keeps the miniplayer at its position when the bottom bar changes, such as when scrolling.
     *
     * @param target The rect the miniplayer is about to move to.
     */
    public static void keepPositionOnBottomBarChange(MiniplayerCornerController controller, Rect target) {
        if (!MiniplayerPatch.isStopAutoMoveOnScrollEnabled()) return;

        try {
            keepPosition(controller, target, true);
        } catch (Exception ex) {
            Logger.printException(() -> "keepPositionOnBottomBarChange failure", ex);
        }
    }

    private static void keepPosition(MiniplayerCornerController controller, Rect bounds,
                                     boolean keepHorizontalPosition) {
        // Fullscreen, picture in picture and the transitions also change the layout.
        if (PlayerType.getCurrent() != PlayerType.WATCH_WHILE_MINIMIZED) return;

        holdPosition(new MiniplayerCorners(controller), bounds, getScreenWidth(), keepHorizontalPosition);
    }

    /**
     * Changes the corner rect to the side the miniplayer is closest to, at the height it was released at.
     * A fling projects only its horizontal velocity, to choose the side, and the height is limited to
     * the top and bottom corners of that side.
     */
    static void moveToSide(MiniplayerCorners corners, Rect target, int screenWidth, float velocityX) {
        if (!corners.isFloatingOnScreen(screenWidth)) return;

        Rect current = corners.current;
        // A rect of another size is the player in a transition, such as minimizing, and not a drop.
        if (target.width() != current.width()) return;

        final boolean leftSide = corners.isLeftSide(
                current.centerX() + Math.round(velocityX * FLING_PROJECTION_SECONDS));
        final int top = corners.clampTop(leftSide, current.top);

        target.set(leftSide ? corners.topLeft : corners.topRight);
        target.offsetTo(target.left, top);
    }

    /**
     * Moves the rect the layout calculated back to the height the miniplayer has now.
     *
     * @param keepHorizontalPosition If the rect is the corner the miniplayer is moving to, and the
     *                               position along the screen is kept as well.
     */
    static void holdPosition(MiniplayerCorners corners, Rect bounds, int screenWidth,
                             boolean keepHorizontalPosition) {
        if (!corners.isFloatingOnScreen(screenWidth)) return;

        Rect current = corners.current;
        // A different width is a rotation, a split screen or a size change, and not a scroll.
        if (bounds.width() != current.width()) return;

        final int left = keepHorizontalPosition
                ? clamp(current.left,
                        Math.min(corners.topLeft.left, corners.topRight.left),
                        Math.max(corners.topLeft.left, corners.topRight.left))
                : bounds.left;
        final boolean leftSide = corners.isLeftSide(
                keepHorizontalPosition ? current.centerX() : bounds.centerX());
        final int top = corners.clampTop(leftSide, current.top);

        bounds.offsetTo(left, top);
    }
}
