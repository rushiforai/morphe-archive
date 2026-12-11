/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 */

package app.morphe.extension.youtube.settings.preference;

/**
 * The arithmetic of dragging a row in the button order list, without any view code.
 * <p>
 * All rows have the same height, so the slot under the finger follows from the position of the finger in the
 * content of the list (its position in the view plus how far the list is scrolled). That makes the slot the
 * same wherever the list is scrolled to, and dragging down by N rows lands exactly N rows lower, like up.
 */
final class OverlayButtonDragMath {

    private OverlayButtonDragMath() {
    }

    /**
     * @param firstVisiblePosition The position of the first row that is showing.
     * @param firstChildTop        The top of that row in the view, which is negative while it is cut off.
     * @return How many pixels of the content are above the top of the view.
     */
    static int scrollOffset(int firstVisiblePosition, int firstChildTop, int rowHeight) {
        return firstVisiblePosition * rowHeight - firstChildTop;
    }

    /**
     * @param viewY        The vertical position of the finger in the list view.
     * @param scrollOffset See {@link #scrollOffset}.
     * @return The slot under the finger, kept inside the list so a finger above the first row or below the
     * last row is on the first or the last slot.
     */
    static int slotAt(float viewY, int scrollOffset, int rowHeight, int rowCount) {
        if (rowCount <= 0 || rowHeight <= 0) return -1;

        int slot = (int) Math.floor((viewY + scrollOffset) / rowHeight);
        return Math.max(0, Math.min(rowCount - 1, slot));
    }

    /**
     * The scroll of one frame while a row is dragged. The list only scrolls with the finger inside a band at
     * its top or its bottom edge, faster the deeper the finger is in the band, and never faster than the
     * maximum.
     *
     * @return The pixels to scroll the content by, negative to scroll up, or 0 outside both bands.
     */
    static int edgeScrollStep(float viewY, int viewHeight, int bandSize, int maxStep) {
        if (viewHeight <= 0 || bandSize <= 0 || maxStep <= 0) return 0;

        if (viewY < bandSize) {
            return -stepForDepth((bandSize - viewY) / bandSize, maxStep);
        }
        if (viewY > viewHeight - bandSize) {
            return stepForDepth((viewY - (viewHeight - bandSize)) / bandSize, maxStep);
        }
        return 0;
    }

    private static int stepForDepth(float depth, int maxStep) {
        return Math.max(1, Math.round(maxStep * Math.min(1f, depth)));
    }
}
