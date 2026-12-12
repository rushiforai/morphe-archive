/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MusicGlassNavigationBarGeometryTest {
    private static final int MARGIN = 48;

    @Test
    public void capsuleCornersAreLikeTheMiniplayerUnlessRoundEndsAreChosen() {
        assertEquals(0.3f, MusicGlassNavigationBarGeometry.getCornerRadiusFraction(false), 0f);
        assertEquals(0.5f, MusicGlassNavigationBarGeometry.getCornerRadiusFraction(true), 0f);
    }

    @Test
    public void cardWidthIsTheMiniplayerWithoutTheRoomOnItsSides() {
        assertEquals(1000, MusicGlassNavigationBarGeometry.getMiniplayerCardWidth(1096, MARGIN));
        assertEquals(1000, MusicGlassNavigationBarGeometry.getMiniplayerCardWidth(1000, 0));
    }

    @Test
    public void capsuleIsLaidOutInTheWidthOfTheFloatingMiniplayerInLandscape() {
        assertEquals(1096, MusicGlassNavigationBarGeometry.getLayoutWidth(2400, 1000, MARGIN));
    }

    @Test
    public void capsuleIsNeverLaidOutWiderThanTheBar() {
        // In portrait the card is as wide as the bar without its margins.
        assertEquals(1080, MusicGlassNavigationBarGeometry.getLayoutWidth(1080, 984, MARGIN));
        assertEquals(1080, MusicGlassNavigationBarGeometry.getLayoutWidth(1080, 2000, MARGIN));
    }

    @Test
    public void unknownMiniplayerWidthLeavesTheBarWidth() {
        assertEquals(2400, MusicGlassNavigationBarGeometry.getLayoutWidth(2400, 0, MARGIN));
    }

    @Test
    public void rememberedCardWidthIsDroppedAfterARotation() {
        assertEquals(1000, MusicGlassNavigationBarGeometry.getKnownCardWidth(1000, 2400, 2400));
        assertEquals(0, MusicGlassNavigationBarGeometry.getKnownCardWidth(1000, 2400, 1080));
        assertEquals(0, MusicGlassNavigationBarGeometry.getKnownCardWidth(0, 2400, 2400));
    }

    @Test
    public void capsuleIsCenteredInTheBarWhateverTheLayoutWidth() {
        // Landscape: 3 buttons share the 1000 wide card.
        final int layoutWidth = MusicGlassNavigationBarGeometry.getLayoutWidth(2400, 1000, MARGIN);
        final int padding = MusicGlassNavigationBarGeometry.getHorizontalPadding(
                false, 2400, layoutWidth, 3, 333, MARGIN);
        assertEquals(700, padding);
    }

    @Test
    public void mergedCardAndFullWidthCapsuleHaveTheSameEnds() {
        final int layoutWidth = MusicGlassNavigationBarGeometry.getLayoutWidth(2400, 1000, MARGIN);
        final int merged = MusicGlassNavigationBarGeometry.getHorizontalPadding(
                true, 2400, layoutWidth, 4, 250, MARGIN);
        final int separate = MusicGlassNavigationBarGeometry.getHorizontalPadding(
                false, 2400, layoutWidth, 4, 250, MARGIN);
        assertEquals(separate, merged);
    }

    @Test
    public void capsuleOfManyButtonsNeverTouchesTheEdgesOfTheScreen() {
        assertEquals(MARGIN, MusicGlassNavigationBarGeometry.getHorizontalPadding(
                false, 1080, 1080, 7, 200, MARGIN));
        assertEquals(MARGIN, MusicGlassNavigationBarGeometry.getHorizontalPadding(
                true, 1080, 1080, 7, 200, MARGIN));
    }
}
