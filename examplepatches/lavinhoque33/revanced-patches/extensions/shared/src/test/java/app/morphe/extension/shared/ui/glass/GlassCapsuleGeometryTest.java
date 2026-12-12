/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.ui.glass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GlassCapsuleGeometryTest {
    private static final int MARGIN = 12;
    private static final float INSET = 4f;
    private static final float MAX_INDICATOR_WIDTH = 96f;

    private static long layout(int barWidth, int buttons, int content, int percent, int spacing, boolean fullWidth) {
        return GlassCapsuleGeometry.getButtonsLayout(
                barWidth, buttons, content, 0, percent, spacing, MARGIN, 48, 8, fullWidth);
    }

    private static int capsuleWidth(long layout) {
        return GlassCapsuleGeometry.shownButtons(layout) * GlassCapsuleGeometry.buttonWidth(layout);
    }

    @Test
    public void fullWidthKeepsTheCapsuleAsWideAsWithManyButtons() {
        // 336 is the room between the margins of a 360 wide bar.
        for (int buttons = 1; buttons <= 7; buttons++) {
            final int expected = 336 / buttons * buttons;
            assertEquals(buttons + " buttons", expected, capsuleWidth(layout(360, buttons, 24, 100, 48, true)));
        }
        assertEquals(336, capsuleWidth(layout(360, 3, 24, 100, 48, true)));
        assertEquals(336, capsuleWidth(layout(360, 4, 24, 100, 48, true)));
        assertEquals(336, capsuleWidth(layout(360, 8, 24, 100, 48, true)));
    }

    @Test
    public void withoutFullWidthFewButtonsKeepTheirSpacing() {
        final long few = layout(360, 3, 24, 100, 48, false);
        assertEquals(72, GlassCapsuleGeometry.buttonWidth(few));
        assertEquals(216, capsuleWidth(few));
        assertEquals(few, GlassCapsuleGeometry.getButtonsLayout(360, 3, 24, 0, 100, 48, MARGIN, 48, 8));
    }

    @Test
    public void fullWidthFollowsTheWidthSlider() {
        assertEquals(168, capsuleWidth(layout(360, 3, 24, 50, 48, true)));
        assertEquals(252, capsuleWidth(layout(360, 3, 24, 75, 48, true)));
    }

    @Test
    public void fullWidthStillHidesButtonsThatDoNotFit() {
        final long seven = layout(360, 8, 24, 100, 48, true);
        assertEquals(7, GlassCapsuleGeometry.shownButtons(seven));
        assertEquals(48, GlassCapsuleGeometry.buttonWidth(seven));

        final long narrow = layout(360, 8, 24, 50, 48, true);
        assertEquals(3, GlassCapsuleGeometry.shownButtons(narrow));
        assertEquals(56, GlassCapsuleGeometry.buttonWidth(narrow));
    }

    @Test
    public void fullWidthNeverGivesNegativeWidthOnATinyBar() {
        final long tiny = layout(10, 8, 24, 100, 48, true);
        assertEquals(1, GlassCapsuleGeometry.shownButtons(tiny));
        assertEquals(0, GlassCapsuleGeometry.buttonWidth(tiny));
    }

    @Test
    public void indicatorIsAPillInARoundCapsule() {
        // A 56 high round capsule has an indicator 48 high.
        assertEquals(24f, GlassCapsuleGeometry.indicatorRadius(28f, 48f, INSET), 0f);
    }

    @Test
    public void indicatorFollowsTheCornersOfACapsuleWithSmallerCorners() {
        assertEquals(12.8f, GlassCapsuleGeometry.indicatorRadius(0.3f * 56f, 48f, INSET), 0.001f);
        assertEquals(0f, GlassCapsuleGeometry.indicatorRadius(2f, 48f, INSET), 0f);
        assertEquals(0f, GlassCapsuleGeometry.indicatorRadius(0f, 48f, INSET), 0f);
    }

    @Test
    public void indicatorNeverRoundsMoreThanHalfItsHeight() {
        // The corners of a tall merged card are larger than half the height of its bar part.
        assertEquals(20f, GlassCapsuleGeometry.indicatorRadius(80f, 40f, INSET), 0f);
    }

    @Test
    public void indicatorSpansTheButtonWithoutItsInset() {
        assertEquals(104f, GlassCapsuleGeometry.indicatorLeft(100f, 80f, 84f, INSET, MAX_INDICATOR_WIDTH), 0f);
        assertEquals(176f, GlassCapsuleGeometry.indicatorRight(100f, 80f, 300f, INSET, MAX_INDICATOR_WIDTH), 0f);
    }

    @Test
    public void wideButtonsGetACenteredIndicatorOfTheMaximumWidth() {
        final float left = GlassCapsuleGeometry.indicatorLeft(0f, 200f, 0f, INSET, MAX_INDICATOR_WIDTH);
        final float right = GlassCapsuleGeometry.indicatorRight(0f, 200f, 200f, INSET, MAX_INDICATOR_WIDTH);
        assertEquals(MAX_INDICATOR_WIDTH, right - left, 0f);
        assertEquals(100f, (left + right) / 2, 0f);
    }

    @Test
    public void indicatorStaysInsideTheCapsule() {
        assertEquals(14f, GlassCapsuleGeometry.indicatorLeft(0f, 48f, 10f, INSET, MAX_INDICATOR_WIDTH), 0f);
        assertEquals(36f, GlassCapsuleGeometry.indicatorRight(0f, 48f, 40f, INSET, MAX_INDICATOR_WIDTH), 0f);
        assertTrue(GlassCapsuleGeometry.indicatorRight(0f, 48f, 40f, INSET, MAX_INDICATOR_WIDTH)
                > GlassCapsuleGeometry.indicatorLeft(0f, 48f, 10f, INSET, MAX_INDICATOR_WIDTH));
    }
}
