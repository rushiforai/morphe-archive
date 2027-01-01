/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.settings.preference;

/** Drag coordinates are relative to the scrolled row's logical start, including in RTL. */
final class OverlayButtonDragMath {
    private OverlayButtonDragMath() {
    }

    static int insertionIndex(float position, int slotWidth, int count) {
        return Math.max(0, Math.min(count, Math.round(position / slotWidth)));
    }

    static int edgeScrollStep(float x, int width, int bandSize, int maxStep) {
        // Even when the preview is unusually narrow, don't let the two scroll zones overlap.
        int band = Math.min(width / 2, bandSize);
        if (band <= 0 || maxStep <= 0) return 0;
        if (x < band) return -stepForDepth((band - x) / band, maxStep);
        if (x > width - band) return stepForDepth((x - width + band) / band, maxStep);
        return 0;
    }

    private static int stepForDepth(float depth, int maxStep) {
        return Math.max(1, Math.round(maxStep * Math.min(1f, depth)));
    }
}
