/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Unit tests for LocketCompactPreviewScale cover-display detection and layout gating.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketCompactPreviewScaleTest {

    @BeforeEach
    void setUp() {
        LocketCompactPreviewScale.resetForTest();
    }

    @AfterEach
    void tearDown() {
        LocketCompactPreviewScale.resetForTest();
    }

    @Test
    void regularPhonePortraitIsNotCompactCover() {
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(1080, 2374, 480));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(1080, 2374, 480));
    }

    @Test
    void regularPhoneLandscapeIsBlockedFromCompactCover() {
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(2374, 1080, 480));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(2374, 1080, 480));
        // Smaller 1080p phone in landscape (longEdgeDp = 731.4dp > 560dp)
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(1920, 1080, 420));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(1920, 1080, 420));
    }

    @Test
    void zFlipCoverDisplayEnablesCoverLayoutAndCompactDensity() {
        assertTrue(LocketCompactPreviewScale.isCompactCoverViewport(720, 748, 306));
        assertTrue(LocketCompactPreviewScale.shouldApplyCompactDensity(720, 748, 306));
    }

    @Test
    void razrPlusCoverDisplayEnablesCoverLayoutAndCompactDensity() {
        assertTrue(LocketCompactPreviewScale.isCompactCoverViewport(1272, 1080, 413));
        assertTrue(LocketCompactPreviewScale.shouldApplyCompactDensity(1272, 1080, 413));
    }

    @Test
    void tallCompactCoverEnablesCoverLayoutWithoutDensityScaling() {
        assertTrue(LocketCompactPreviewScale.isCompactCoverViewport(720, 1200, 360));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(720, 1200, 360));
    }

    @Test
    void invalidOrZeroDimensionsReturnFalse() {
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(0, 748, 306));
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(720, 0, 306));
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(720, 748, 0));
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(-720, 748, 306));
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(720, -748, 306));
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(720, 748, -306));

        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(0, 748, 306));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(720, 0, 306));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(720, 748, 0));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(-720, 748, 306));
    }

    @Test
    void boundaryValuesAroundMaxCompactCoverLongEdgeAndAspect() {
        assertEquals(560.0f, LocketCompactPreviewScale.MAX_COMPACT_COVER_LONG_EDGE_DP);
        // Exactly 560.0dp long edge (1120px @ 320dpi), aspect = 1.0
        assertTrue(LocketCompactPreviewScale.isCompactCoverViewport(1120, 1120, 320));
        assertTrue(LocketCompactPreviewScale.shouldApplyCompactDensity(1120, 1120, 320));
        // Just over 560.0dp long edge (1121px @ 320dpi = 560.5dp), aspect = 1.0
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(1121, 1121, 320));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(1121, 1121, 320));
        // Aspect exactly 1.5 with compact long edge (500px x 750px @ 320dpi = 375dp)
        assertTrue(LocketCompactPreviewScale.isCompactCoverViewport(500, 750, 320));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(500, 750, 320));
        // Aspect exactly 1.8 with compact long edge (500px x 900px @ 320dpi = 450dp)
        assertFalse(LocketCompactPreviewScale.isCompactCoverViewport(500, 900, 320));
        assertFalse(LocketCompactPreviewScale.shouldApplyCompactDensity(500, 900, 320));
    }

    @Test
    void setCoverLayoutIsGatedByCompactCoverDisplayEligibility() {
        // Default / before apply(): not eligible, so setCoverLayout(true) stays false.
        assertFalse(LocketCompactPreviewScale.isCoverLayout());
        LocketCompactPreviewScale.setCoverLayout(true);
        assertFalse(LocketCompactPreviewScale.isCoverLayout());

        // When eligible on a compact cover screen, setCoverLayout toggles normally.
        LocketCompactPreviewScale.setCompactCoverDisplayEligibleForTest(true);
        LocketCompactPreviewScale.setCoverLayout(true);
        assertTrue(LocketCompactPreviewScale.isCoverLayout());
        LocketCompactPreviewScale.setCoverLayout(false);
        assertFalse(LocketCompactPreviewScale.isCoverLayout());

        // When eligibility is cleared (e.g., unfolded or regular phone), setCoverLayout(true) is blocked.
        LocketCompactPreviewScale.setCompactCoverDisplayEligibleForTest(false);
        LocketCompactPreviewScale.setCoverLayout(true);
        assertFalse(LocketCompactPreviewScale.isCoverLayout());
    }
}
