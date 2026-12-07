/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.swipecontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Rect;
import android.view.View;

import app.morphe.extension.youtube.swipecontrols.misc.SwipeSide;
import app.morphe.extension.youtube.swipecontrols.views.SwipeControlsOverlayLayout;

/** Lays an overlay out and reads where its feedback really ended up, for the side placement tests. */
public final class SwipeOverlayTestSupport {
    public static final int WIDTH = 840;
    public static final int HEIGHT = 360;
    private static final float BAR_MARGIN_DP = 40f;

    private SwipeOverlayTestSupport() {
    }

    /** Lays the overlay out like the player does and returns the one feedback view that is visible. */
    public static View shownFeedback(SwipeControlsOverlayLayout overlay) {
        overlay.measure(View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(HEIGHT, View.MeasureSpec.EXACTLY));
        overlay.layout(0, 0, WIDTH, HEIGHT);

        View shown = null;
        for (int i = 0; i < overlay.getChildCount(); i++) {
            View child = overlay.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;

            assertNull("Only one feedback may be visible at a time", shown);
            shown = child;
        }
        assertNotNull("No feedback is visible", shown);
        return shown;
    }

    public static Rect boundsOf(View view) {
        return new Rect(view.getLeft(), view.getTop(), view.getRight(), view.getBottom());
    }

    /** A vertical bar hugs its side of the overlay with the same margin on either side. */
    public static void assertOnSide(String message, SwipeSide side, View bar) {
        int margin = (int) (BAR_MARGIN_DP * bar.getResources().getDisplayMetrics().density);
        if (side == SwipeSide.LEFT) {
            assertEquals(message + ": left edge", margin, bar.getLeft());
        } else {
            assertEquals(message + ": right edge", WIDTH - margin, bar.getRight());
        }
    }

    /** Circular, horizontal and legacy feedback, and the speed and seek bars, stay centered on any side. */
    public static void assertCentered(String message, View feedback) {
        int offCenter = Math.abs(feedback.getLeft() + feedback.getRight() - WIDTH);
        assertTrue(message + ": centered but was " + boundsOf(feedback), offCenter <= 1);
    }
}
