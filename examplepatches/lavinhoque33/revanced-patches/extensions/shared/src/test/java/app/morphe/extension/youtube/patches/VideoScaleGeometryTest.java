/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.morphe.extension.youtube.patches.VideoScaleGeometry.Region;

public class VideoScaleGeometryTest {
    private static final float EPSILON = 0.01f;
    private static final float WIDESCREEN = 16f / 9f;

    // The inner screen of a foldable, which is nearly square.
    private static final int FOLD_WIDTH = 2184;
    private static final int FOLD_HEIGHT = 1968;

    private static Region window(int width, int height) {
        Region region = new Region();
        region.set(0f, 0f, width, height);
        return region;
    }

    private static Region custom(Region usable, float aspect, int widthPercent, int heightPercent) {
        Region picture = new Region();
        VideoScaleGeometry.custom(usable, aspect, widthPercent, heightPercent, picture);
        return picture;
    }

    private static Region ratio(Region usable, float videoAspect, float landscapeRatio) {
        Region picture = new Region();
        VideoScaleGeometry.ratio(usable, videoAspect, landscapeRatio, picture);
        return picture;
    }

    private static void assertInside(Region outer, Region inner) {
        assertTrue("left " + inner.left, inner.left >= outer.left - EPSILON);
        assertTrue("top " + inner.top, inner.top >= outer.top - EPSILON);
        assertTrue("right " + inner.right, inner.right <= outer.right + EPSILON);
        assertTrue("bottom " + inner.bottom, inner.bottom <= outer.bottom + EPSILON);
    }

    private static void assertCentered(Region outer, Region inner) {
        assertEquals(inner.left - outer.left, outer.right - inner.right, EPSILON);
        assertEquals(inner.top - outer.top, outer.bottom - inner.bottom, EPSILON);
    }

    private static void assertRegionEquals(Region expected, Region actual) {
        assertEquals(expected.left, actual.left, EPSILON);
        assertEquals(expected.top, actual.top, EPSILON);
        assertEquals(expected.right, actual.right, EPSILON);
        assertEquals(expected.bottom, actual.bottom, EPSILON);
    }

    @Test
    public void zeroPercentIsTheCenteredFitOnBothAxes() {
        Region usable = window(FOLD_WIDTH, FOLD_HEIGHT);

        Region picture = custom(usable, WIDESCREEN, 0, 0);

        assertEquals(FOLD_WIDTH, picture.width(), EPSILON);
        assertEquals(FOLD_WIDTH / WIDESCREEN, picture.height(), EPSILON);
        assertEquals(WIDESCREEN, picture.width() / picture.height(), 0.001f);
        assertCentered(usable, picture);
    }

    @Test
    public void fullPercentFillsTheUsableRegionOnBothAxes() {
        for (float aspect : new float[] {0.5f, 1f, WIDESCREEN, 2.39f}) {
            Region usable = window(FOLD_WIDTH, FOLD_HEIGHT);

            assertRegionEquals(usable, custom(usable, aspect, 100, 100));
        }
    }

    @Test
    public void everyWidthAndHeightCombinationGrowsEachAxisOnItsOwn() {
        Region usable = window(FOLD_WIDTH, FOLD_HEIGHT);
        float fitHeight = FOLD_WIDTH / WIDESCREEN;

        for (int widthPercent : new int[] {0, 50, 100}) {
            for (int heightPercent : new int[] {0, 50, 100}) {
                Region picture = custom(usable, WIDESCREEN, widthPercent, heightPercent);

                // A widescreen video already fills the width of this screen, so the width cannot grow.
                assertEquals(FOLD_WIDTH, picture.width(), EPSILON);
                assertEquals(fitHeight + (FOLD_HEIGHT - fitHeight) * heightPercent / 100f,
                        picture.height(), EPSILON);
                assertInside(usable, picture);
                assertCentered(usable, picture);
            }
        }
    }

    @Test
    public void asymmetricPercentagesLeaveTheOtherAxisAlone() {
        Region usable = window(1000, 800);
        float aspect = 2f;

        Region widthOnly = custom(usable, aspect, 50, 0);
        Region heightOnly = custom(usable, aspect, 0, 50);

        // 2:1 in 1000x800 fits as 1000x500, so only the height has room to grow.
        assertEquals(1000f, widthOnly.width(), EPSILON);
        assertEquals(500f, widthOnly.height(), EPSILON);
        assertEquals(1000f, heightOnly.width(), EPSILON);
        assertEquals(650f, heightOnly.height(), EPSILON);

        // A 1:1 video fits as 800x800, so only the width has room to grow.
        Region square = custom(usable, 1f, 50, 50);
        assertEquals(900f, square.width(), EPSILON);
        assertEquals(800f, square.height(), EPSILON);
        assertCentered(usable, square);
    }

    @Test
    public void portraitSourceGrowsItsWidthAndKeepsTheFullHeight() {
        Region usable = window(FOLD_WIDTH, FOLD_HEIGHT);
        float fitWidth = FOLD_HEIGHT * 9f / 16f;

        for (int widthPercent : new int[] {0, 50, 100}) {
            for (int heightPercent : new int[] {0, 50, 100}) {
                Region picture = custom(usable, 9f / 16f, widthPercent, heightPercent);

                assertEquals(FOLD_HEIGHT, picture.height(), EPSILON);
                assertEquals(fitWidth + (FOLD_WIDTH - fitWidth) * widthPercent / 100f,
                        picture.width(), EPSILON);
                assertInside(usable, picture);
                assertCentered(usable, picture);
            }
        }
    }

    @Test
    public void squareSourceOnANearSquareScreenGrowsItsWidthOnly() {
        Region usable = window(FOLD_WIDTH, FOLD_HEIGHT);

        Region fit = custom(usable, 1f, 0, 0);
        Region wide = custom(usable, 1f, 100, 0);
        Region tall = custom(usable, 1f, 0, 100);

        assertEquals(FOLD_HEIGHT, fit.width(), EPSILON);
        assertEquals(FOLD_HEIGHT, fit.height(), EPSILON);
        assertEquals(FOLD_WIDTH, wide.width(), EPSILON);
        assertEquals(FOLD_HEIGHT, wide.height(), EPSILON);
        assertRegionEquals(fit, tall);
    }

    @Test
    public void narrowSourceOnAPortraitScreenGrowsItsHeightOnly() {
        Region usable = window(1080, 2400);
        float aspect = 2.39f;

        Region fit = custom(usable, aspect, 0, 0);
        Region tall = custom(usable, aspect, 100, 100);
        Region half = custom(usable, aspect, 100, 50);

        assertEquals(1080f, fit.width(), EPSILON);
        assertEquals(1080f / aspect, fit.height(), EPSILON);
        assertRegionEquals(usable, tall);
        assertEquals(1080f, half.width(), EPSILON);
        assertEquals((1080f / aspect + 2400f) / 2f, half.height(), EPSILON);
        assertCentered(usable, half);
    }

    @Test
    public void thePictureStaysInsideTheUsableRegionForEveryShapeAndPercentage() {
        int[][] windows = {{2184, 1968}, {1968, 2184}, {2400, 1080}, {1080, 2400}, {1920, 1200}, {900, 900}};
        int[][] cutouts = {{0, 0, 0, 0}, {120, 0, 0, 0}, {0, 90, 0, 0}, {0, 0, 80, 40}, {60, 60, 60, 60}};
        float[] aspects = {0.2f, 9f / 16f, 0.8f, 1f, 4f / 3f, WIDESCREEN, 2.39f, 5f};

        for (int[] size : windows) {
            for (int[] inset : cutouts) {
                Region usable = new Region();
                VideoScaleGeometry.usableRegion(size[0], size[1], inset[0], inset[1], inset[2], inset[3], usable);
                Region window = window(size[0], size[1]);

                for (float aspect : aspects) {
                    for (int widthPercent = 0; widthPercent <= 100; widthPercent += 10) {
                        for (int heightPercent = 0; heightPercent <= 100; heightPercent += 10) {
                            Region picture = custom(usable, aspect, widthPercent, heightPercent);

                            assertInside(usable, picture);
                            assertInside(window, picture);
                            assertCentered(usable, picture);
                        }
                    }

                    // Fit does not change the shape of the video.
                    Region fit = custom(usable, aspect, 0, 0);
                    assertEquals(aspect, fit.width() / fit.height(), aspect * 0.001f);
                }
            }
        }
    }

    @Test
    public void percentagesOutsideTheRangeAreClamped() {
        Region usable = window(FOLD_WIDTH, FOLD_HEIGHT);

        assertRegionEquals(custom(usable, WIDESCREEN, 0, 0), custom(usable, WIDESCREEN, -40, -1));
        assertRegionEquals(usable, custom(usable, WIDESCREEN, 250, 101));
    }

    @Test
    public void usableRegionLeavesRoomForTheCutoutOnly() {
        Region usable = new Region();

        VideoScaleGeometry.usableRegion(2400, 1080, 100, 0, 0, 0, usable);
        assertRegionEquals(regionOf(100, 0, 2400, 1080), usable);

        VideoScaleGeometry.usableRegion(2400, 1080, 100, 20, 60, 30, usable);
        assertRegionEquals(regionOf(100, 20, 2340, 1050), usable);
    }

    @Test
    public void usableRegionIgnoresInsetsThatLeaveNoRoom() {
        Region usable = new Region();

        VideoScaleGeometry.usableRegion(1000, 500, 600, 0, 400, 0, usable);
        assertRegionEquals(window(1000, 500), usable);

        VideoScaleGeometry.usableRegion(1000, 500, -5, 0, 0, 0, usable);
        assertRegionEquals(window(1000, 500), usable);
    }

    @Test
    public void ratioPresetsFillTheLargestCenteredAreaOfThatShape() {
        Region usable = window(FOLD_WIDTH, FOLD_HEIGHT);

        Region tenToSixteen = ratio(usable, WIDESCREEN, VideoScaleGeometry.RATIO_16_10);
        Region threeToTwo = ratio(usable, WIDESCREEN, VideoScaleGeometry.RATIO_3_2);

        assertEquals(FOLD_WIDTH, tenToSixteen.width(), EPSILON);
        assertEquals(FOLD_WIDTH / 1.6f, tenToSixteen.height(), EPSILON);
        assertEquals(FOLD_WIDTH, threeToTwo.width(), EPSILON);
        assertEquals(FOLD_WIDTH / 1.5f, threeToTwo.height(), EPSILON);
        assertCentered(usable, tenToSixteen);
        assertCentered(usable, threeToTwo);

        // On a wide phone screen the height is the limit and the area has bars at the sides.
        Region wide = window(2400, 1080);
        Region wideArea = ratio(wide, WIDESCREEN, VideoScaleGeometry.RATIO_16_10);
        assertEquals(1080f, wideArea.height(), EPSILON);
        assertEquals(1728f, wideArea.width(), EPSILON);
        assertCentered(wide, wideArea);
    }

    @Test
    public void ratioPresetStaysInsideTheCutoutWhateverTheLandscapeVideoShape() {
        Region usable = new Region();
        VideoScaleGeometry.usableRegion(FOLD_WIDTH, FOLD_HEIGHT, 0, 90, 0, 30, usable);
        Region window = window(FOLD_WIDTH, FOLD_HEIGHT);

        Region widescreen = ratio(usable, WIDESCREEN, VideoScaleGeometry.RATIO_3_2);
        Region fourToThree = ratio(usable, 4f / 3f, VideoScaleGeometry.RATIO_3_2);

        assertInside(usable, widescreen);
        assertInside(window, widescreen);
        assertCentered(usable, widescreen);
        assertRegionEquals(widescreen, fourToThree);
        assertEquals(1.5f, widescreen.width() / widescreen.height(), 0.001f);
    }

    @Test
    public void portraitVideoUsesThePresetTurnedUpright() {
        Region usable = window(FOLD_WIDTH, FOLD_HEIGHT);

        Region picture = ratio(usable, 9f / 16f, VideoScaleGeometry.RATIO_16_10);

        assertEquals(FOLD_HEIGHT, picture.height(), EPSILON);
        assertEquals(FOLD_HEIGHT / 1.6f, picture.width(), EPSILON);
        assertCentered(usable, picture);
    }

    @Test
    public void ratioHeightMatchesTheHeightOfTheArea() {
        for (float aspect : new float[] {9f / 16f, 1f, WIDESCREEN}) {
            for (float ratio : new float[] {VideoScaleGeometry.RATIO_16_10, VideoScaleGeometry.RATIO_3_2}) {
                for (int[] size : new int[][] {{FOLD_WIDTH, FOLD_HEIGHT}, {2400, 1080}, {1080, 2400}}) {
                    Region area = ratio(window(size[0], size[1]), aspect, ratio);

                    assertEquals(area.height(),
                            VideoScaleGeometry.ratioHeight(size[0], size[1], aspect, ratio), EPSILON);
                }
            }
        }
    }

    @Test
    public void interpolateKeepsBothEndsExactAndClampsOutside() {
        assertEquals(10f, VideoScaleGeometry.interpolate(10f, 30f, 0), 0f);
        assertEquals(30f, VideoScaleGeometry.interpolate(10f, 30f, 100), 0f);
        assertEquals(20f, VideoScaleGeometry.interpolate(10f, 30f, 50), 0f);
        assertEquals(10f, VideoScaleGeometry.interpolate(10f, 30f, -20), 0f);
        assertEquals(30f, VideoScaleGeometry.interpolate(10f, 30f, 400), 0f);
    }

    private static float shift(Region usable, float windowHeight, Region picture, int direction) {
        return VideoScaleGeometry.verticalShift(usable, windowHeight, picture, direction);
    }

    @Test
    public void centerLeavesThePictureWhereItIs() {
        Region usable = window(800, 600);
        Region picture = ratio(usable, WIDESCREEN, VideoScaleGeometry.RATIO_16_10);

        assertEquals(0f, shift(usable, 600, picture, 0), 0f);
    }

    @Test
    public void fitPictureMovesByTheBarThatTheWindowLeavesOnEachSide() {
        // A 16:9 video fills the 800 pixel width of the window and leaves 15 pixels above and below.
        Region usable = window(800, 480);
        Region picture = custom(usable, WIDESCREEN, 0, 0);

        assertEquals(15f, picture.top, EPSILON);
        assertEquals(-15f, shift(usable, 480, picture, -1), EPSILON);
        assertEquals(15f, shift(usable, 480, picture, 1), EPSILON);
    }

    @Test
    public void presetsMoveByTheSpaceAboveAndBelowTheArea() {
        Region usable = window(800, 600);

        // The 16:10 area is 800 by 500 and the 3:2 area is 800 by 533.3 in a 4:3 window.
        Region tenToSixteen = ratio(usable, WIDESCREEN, VideoScaleGeometry.RATIO_16_10);
        assertEquals(-50f, shift(usable, 600, tenToSixteen, -1), EPSILON);
        assertEquals(50f, shift(usable, 600, tenToSixteen, 1), EPSILON);

        Region threeToTwo = ratio(usable, WIDESCREEN, VideoScaleGeometry.RATIO_3_2);
        assertEquals(-100f / 3f, shift(usable, 600, threeToTwo, -1), EPSILON);
        assertEquals(100f / 3f, shift(usable, 600, threeToTwo, 1), EPSILON);
    }

    @Test
    public void percentPictureMovesByTheSpaceThatItsHeightLeaves() {
        Region usable = window(800, 600);

        // Half of the gap from the fitted 450 to the window's 600 leaves 37.5 pixels on each side.
        Region half = custom(usable, WIDESCREEN, 0, 50);
        assertEquals(-37.5f, shift(usable, 600, half, -1), EPSILON);
        assertEquals(37.5f, shift(usable, 600, half, 1), EPSILON);

        // A picture that fills the window has nowhere to go.
        Region full = custom(usable, WIDESCREEN, 100, 100);
        assertEquals(0f, shift(usable, 600, full, -1), 0f);
        assertEquals(0f, shift(usable, 600, full, 1), 0f);
    }

    @Test
    public void topStopsBelowTheCutoutAndBottomReachesTheEdgeOfTheWindow() {
        // The picture is centered in the window with 105 pixels on each side, but 30 of the top are cutout.
        Region usable = new Region();
        VideoScaleGeometry.usableRegion(800, 480, 0, 30, 0, 0, usable);
        Region picture = regionOf(0, 105, 800, 375);

        assertEquals(-75f, shift(usable, 480, picture, -1), EPSILON);
        assertEquals(105f, shift(usable, 480, picture, 1), EPSILON);
    }

    @Test
    public void customPictureInsideACutoutTouchesBothEdgesOfTheUsableRegion() {
        Region usable = new Region();
        VideoScaleGeometry.usableRegion(800, 600, 0, 40, 0, 0, usable);
        Region picture = ratio(usable, WIDESCREEN, VideoScaleGeometry.RATIO_16_10);

        assertEquals(70f, picture.top, EPSILON);

        picture.offsetVertically(shift(usable, 600, picture, -1));
        assertEquals(usable.top, picture.top, EPSILON);

        picture = ratio(usable, WIDESCREEN, VideoScaleGeometry.RATIO_16_10);
        picture.offsetVertically(shift(usable, 600, picture, 1));
        assertEquals(600f, picture.bottom, EPSILON);
    }

    @Test
    public void aPictureTheAppAlreadyMovedOnlyUsesTheSpaceOnItsSmallerSide() {
        Region usable = window(800, 480);

        // A video at the top of the window, such as the one above an open panel, has no space to give.
        Region atTop = regionOf(0, 0, 800, 270);
        assertEquals(0f, shift(usable, 480, atTop, -1), 0f);
        assertEquals(0f, shift(usable, 480, atTop, 1), 0f);

        // With 20 pixels above and 55 below it moves by 20 either way and never farther into the panel's side.
        Region nearTop = regionOf(0, 20, 800, 425);
        assertEquals(-20f, shift(usable, 480, nearTop, -1), EPSILON);
        assertEquals(20f, shift(usable, 480, nearTop, 1), EPSILON);
    }

    @Test
    public void aPictureLargerThanTheWindowIsNotMoved() {
        Region usable = window(800, 480);
        Region zoomed = regionOf(-60, -20, 860, 500);

        assertEquals(0f, shift(usable, 480, zoomed, -1), 0f);
        assertEquals(0f, shift(usable, 480, zoomed, 1), 0f);
    }

    @Test
    public void alignedPicturesStayInsideTheWindowForEveryShapeAndPercentage() {
        int[][] sizes = {{800, 480}, {800, 600}, {FOLD_WIDTH, FOLD_HEIGHT}, {1080, 2400}};
        float[] aspects = {9f / 16f, 4f / 3f, WIDESCREEN};

        for (int[] size : sizes) {
            Region window = window(size[0], size[1]);
            for (float aspect : aspects) {
                for (int percent : new int[] {0, 40, 100}) {
                    for (int direction : new int[] {-1, 0, 1}) {
                        Region picture = custom(window, aspect, percent, percent);
                        float height = picture.height();

                        picture.offsetVertically(shift(window, size[1], picture, direction));

                        assertInside(window, picture);
                        assertEquals(height, picture.height(), EPSILON);
                    }
                }
            }
        }
    }

    private static Region regionOf(float left, float top, float right, float bottom) {
        Region region = new Region();
        region.set(left, top, right, bottom);
        return region;
    }
}
