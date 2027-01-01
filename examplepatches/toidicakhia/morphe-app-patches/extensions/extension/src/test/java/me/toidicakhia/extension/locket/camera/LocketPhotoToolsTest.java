/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketPhotoToolsTest {

    /** Where a photo pixel lands, in window widths from the window centre. */
    private static float[] project(LocketCropMath math, float x, float y) {
        double angle = Math.toRadians(math.angle());
        float dx = (x - math.centerX()) * math.scale();
        float dy = (y - math.centerY()) * math.scale();
        return new float[] {
            (float) (dx * Math.cos(angle) - dy * Math.sin(angle)), (float) (dx * Math.sin(angle) + dy * Math.cos(angle))
        };
    }

    /** Every window corner must fall on the photo. */
    private static void assertCovered(LocketCropMath math, float width, float height) {
        double angle = Math.toRadians(-math.angle());
        for (float x : new float[] {-0.5f, 0.5f}) {
            for (float y : new float[] {-0.5f, 0.5f}) {
                double px = math.centerX() + (x * Math.cos(angle) - y * Math.sin(angle)) / math.scale();
                double py = math.centerY() + (x * Math.sin(angle) + y * Math.cos(angle)) / math.scale();
                assertTrue(px >= -0.01 && px <= width + 0.01 && py >= -0.01 && py <= height + 0.01, px + "," + py);
            }
        }
    }

    @Test
    void editButtonFollowsTheHeaderWhenShortScreensShrinkThePhoto() {
        assertEquals(56, LocketReviewButtons.headerAbovePhotoDp(1080, 1080));
        assertEquals(32, LocketReviewButtons.headerAbovePhotoDp(960, 1080));
    }

    @Test
    void restoredReviewUsesTheHeaderEvenWithoutALivePreview() {
        assertEquals(36, LocketReviewButtons.headerBelowStatusBarDp(1080, 2374));
        assertEquals(23, LocketReviewButtons.headerBelowStatusBarDp(1080, 1201));
    }

    @Test
    void photoFollowsTheFingerAtAnyAngle() {
        LocketCropMath math = new LocketCropMath(1000, 1500);
        math.zoomBy(3f);
        math.setStraighten(20f);
        for (int turn = 0; turn < 4; turn++) {
            float x = math.centerX();
            float y = math.centerY();
            math.drag(0.05f, -0.03f);
            float[] moved = project(math, x, y);
            assertEquals(0.05f, moved[0], 1e-3);
            assertEquals(-0.03f, moved[1], 1e-3);
            math.rotateQuarter();
        }
    }

    @Test
    void zoomAroundKeepsOffCenterFocusPointAnchored() {
        float focusDx = 0.25f;
        float focusDy = -0.2f;
        for (int turn = 0; turn < 2; turn++) {
            LocketCropMath math = new LocketCropMath(1200, 1600);
            if (turn == 1) {
                math.rotateQuarter();
            }
            math.zoomAround(2f, 0f, 0f);
            double rad = Math.toRadians(-math.angle());
            float photoX = math.centerX()
                    + (float) (focusDx * Math.cos(rad) - focusDy * Math.sin(rad)) / math.scale();
            float photoY = math.centerY()
                    + (float) (focusDx * Math.sin(rad) + focusDy * Math.cos(rad)) / math.scale();

            math.zoomAround(1.5f, focusDx, focusDy);
            float[] projected = project(math, photoX, photoY);
            assertEquals(focusDx, projected[0], 1e-3);
            assertEquals(focusDy, projected[1], 1e-3);
            assertCovered(math, 1200, 1600);
        }
    }

    @Test
    void windowNeverLeavesThePhoto() {
        LocketCropMath math = new LocketCropMath(900, 1600);
        for (float degrees : new float[] {0f, 45f, -45f, 12.5f}) {
            math.setStraighten(degrees);
            for (int turn = 0; turn < 4; turn++) {
                math.drag(40f, 40f);
                assertCovered(math, 900, 1600);
                math.drag(-40f, -40f);
                assertCovered(math, 900, 1600);
                math.rotateQuarter();
            }
        }
        math.zoomBy(100f);
        math.zoomBy(0.0001f);
        assertCovered(math, 900, 1600);
    }

    @Test
    void startsFromTheReviewZoom() {
        LocketCropMath math = new LocketCropMath(1000, 1000);
        math.start(0.25f, 0.75f, 2f);
        assertEquals(250f, math.centerX(), 0.01f);
        assertEquals(750f, math.centerY(), 0.01f);
        assertEquals(2f / 1000f, math.scale(), 1e-6);
    }

    @Test
    void levelInEveryOrientation() {
        float g = 9.81f;
        assertTrue(LocketLevelLine.isLevel(LocketLevelLine.horizonDegrees(0, g)));
        assertTrue(LocketLevelLine.isLevel(LocketLevelLine.horizonDegrees(g, 0)));
        assertTrue(LocketLevelLine.isLevel(LocketLevelLine.horizonDegrees(-g, 0)));
        assertTrue(LocketLevelLine.isLevel(LocketLevelLine.horizonDegrees(0, -g)));
        assertFalse(LocketLevelLine.isLevel(LocketLevelLine.horizonDegrees(1f, g)));
        assertTrue(LocketLevelLine.isFlat(9.8f));
        assertFalse(LocketLevelLine.isFlat(3f));
    }

    @Test
    void smallPictureStaysInside() {
        assertEquals(LocketDualCamera.INSET_MARGIN, LocketDualCamera.clampInset(-1f));
        assertEquals(1f - LocketDualCamera.INSET_SIZE - LocketDualCamera.INSET_MARGIN, LocketDualCamera.clampInset(2f));
        assertEquals(0.4f, LocketDualCamera.clampInset(0.4f));
    }

    @Test
    void reviewPicturesKeepTheirShapeWhenShrunkForGrading() {
        org.junit.jupiter.api.Assertions.assertArrayEquals(new int[] {1080, 1080},
                LocketReviewFilter.fit(3000, 3000, 1080));
        org.junit.jupiter.api.Assertions.assertArrayEquals(new int[] {810, 1080},
                LocketReviewFilter.fit(3000, 4000, 1080));
        org.junit.jupiter.api.Assertions.assertArrayEquals(new int[] {640, 480},
                LocketReviewFilter.fit(640, 480, 1080));
        org.junit.jupiter.api.Assertions.assertArrayEquals(new int[] {1080, 1},
                LocketReviewFilter.fit(9000, 2, 1080));
    }

    @Test
    void overlaysOnlyShowOnAStillPreview() {
        assertTrue(LocketPreviewTracker.isSettled(true, true, true));
        assertFalse(LocketPreviewTracker.isSettled(true, true, false));
        assertFalse(LocketPreviewTracker.isSettled(false, true, true));
        assertFalse(LocketPreviewTracker.isSettled(true, false, true));
    }

    @Test
    void grayPreviewKeepsMidGrayAndHasNoColor() {
        float[] matrix = LocketFilmStyle.grayMatrix(LocketFilmStyle.presetFor("mono"));
        for (int i = 0; i < 5; i++) {
            assertEquals(matrix[i], matrix[5 + i]);
            assertEquals(matrix[i], matrix[10 + i]);
        }
        assertEquals(127.5f, (matrix[0] + matrix[1] + matrix[2]) * 127.5f + matrix[4], 0.1f);
        assertEquals(1f, matrix[18]);
    }
}
