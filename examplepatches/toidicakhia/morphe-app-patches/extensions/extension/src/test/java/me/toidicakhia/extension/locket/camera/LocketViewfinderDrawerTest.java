/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Unit tests for LocketViewfinderDrawer tool ordering, responsive layout scale, badges, and grid/timer cycling.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.Test;

class LocketViewfinderDrawerTest {

    // ------------------------------------------------------------------
    // 1. Ordered visible tool list respecting per-icon & patch toggles
    // ------------------------------------------------------------------

    @Test
    void visibleToolsMaintainBottomToTopOrderWhenAllEnabled() {
        int[] icons = LocketViewfinderDrawer.resolveVisibleIcons(
                true,  // drawerApplied
                false, // paused
                true,  // iconsVisible
                true,  // gridApplied
                true,  // showGrid
                true,  // timerApplied
                true,  // showTimer
                true,  // micApplied
                true,  // showMic
                true,  // draftsActive
                true,  // showDrafts
                true   // levelLineApplied
        );
        assertArrayEquals(new int[]{
                LocketViewfinderDrawer.BTN_GRID,
                LocketViewfinderDrawer.BTN_LEVEL_LINE,
                LocketViewfinderDrawer.BTN_TIMER,
                LocketViewfinderDrawer.BTN_MIC,
                LocketViewfinderDrawer.BTN_DRAFTS
        }, icons);
    }

    @Test
    void visibleToolsRespectPerIconTogglesAndPatchAppliedGates() {
        // Disable Mic toggle; Timer patch not applied -> only Grid & Drafts remain.
        int[] icons = LocketViewfinderDrawer.resolveVisibleIcons(
                true,  // drawerApplied
                false, // paused
                true,  // iconsVisible
                true,  // gridApplied
                true,  // showGrid
                false, // timerApplied
                true,  // showTimer
                true,  // micApplied
                false, // showMic
                true,  // draftsActive
                true,  // showDrafts
                false  // levelLineApplied
        );
        assertArrayEquals(new int[]{
                LocketViewfinderDrawer.BTN_GRID,
                LocketViewfinderDrawer.BTN_DRAFTS
        }, icons);

        // Drafts inactive hides Drafts even when toggle is true.
        int[] withoutDrafts = LocketViewfinderDrawer.resolveVisibleIcons(
                true, false, true,
                true, true, true, true, true, true, false, true, false
        );
        assertArrayEquals(new int[]{
                LocketViewfinderDrawer.BTN_GRID,
                LocketViewfinderDrawer.BTN_TIMER,
                LocketViewfinderDrawer.BTN_MIC
        }, withoutDrafts);
    }

    @Test
    void visibleToolsEmptyWhenPausedOrMasterHiddenOrUnapplied() {
        assertEquals(0, LocketViewfinderDrawer.resolveVisibleIcons(
                false, false, true, true, true, true, true, true, true, true, true, true).length);
        assertEquals(0, LocketViewfinderDrawer.resolveVisibleIcons(
                true, true, true, true, true, true, true, true, true, true, true, true).length);
        assertEquals(0, LocketViewfinderDrawer.resolveVisibleIcons(
                true, false, false, true, true, true, true, true, true, true, true, true).length);
        assertEquals(0, LocketViewfinderDrawer.resolveVisibleIcons(
                true, false, true, true, false, true, false, true, false, true, false, false).length);
    }

    @Test
    void dualCameraSwitchHidesOnlyTheDrawerTool() {
        ReflectField cached = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        Object previous = cached.get(null);
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        cached.set(null, prefs);
        LocketSettings.markApplied("viewfinderDrawer");
        LocketSettings.markApplied("dualCamera");
        try {
            assertArrayEquals(new int[]{LocketViewfinderDrawer.BTN_DUAL},
                    LocketViewfinderDrawer.resolveVisibleIcons());
            prefs.edit().putBoolean(LocketSettings.DRAWER_SHOW_DUAL.key(), false).apply();
            assertEquals(0, LocketViewfinderDrawer.resolveVisibleIcons().length);
            assertTrue(LocketSettings.DUAL_CAMERA.isActive());
        } finally {
            LocketSettings.unmarkApplied("viewfinderDrawer");
            LocketSettings.unmarkApplied("dualCamera");
            cached.set(null, previous);
        }
    }

    @Test
    void levelToolStaysAvailableWhenItsOverlayIsOff() {
        ReflectField cached = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        Object previous = cached.get(null);
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        cached.set(null, prefs);
        LocketSettings.markApplied("viewfinderDrawer");
        try {
            assertEquals(0, LocketViewfinderDrawer.resolveVisibleIcons().length);
            LocketSettings.markLevelLinePatchApplied();
            int[] levelTool = {LocketViewfinderDrawer.BTN_LEVEL_LINE};
            assertArrayEquals(levelTool, LocketViewfinderDrawer.resolveVisibleIcons());
            prefs.edit().putBoolean(LocketSettings.LEVEL_LINE.key(), false).apply();
            assertFalse(LocketSettings.LEVEL_LINE.isActive());
            assertArrayEquals(levelTool, LocketViewfinderDrawer.resolveVisibleIcons());
            prefs.edit().putBoolean(LocketSettings.VIEWFINDER_ICONS_VISIBLE.key(), false).apply();
            assertEquals(0, LocketViewfinderDrawer.resolveVisibleIcons().length);
        } finally {
            LocketSettings.unmarkApplied("levelLine");
            LocketSettings.unmarkApplied("viewfinderDrawer");
            cached.set(null, previous);
        }
    }

    @Test
    void draftsIconVisibilityMatchesSuppressionGate() {
        assertTrue(LocketViewfinderDrawer.isDraftsIconVisible(true, false, true, true, true));
        assertFalse(LocketViewfinderDrawer.isDraftsIconVisible(false, false, true, true, true));
        assertFalse(LocketViewfinderDrawer.isDraftsIconVisible(true, true, true, true, true));
        assertFalse(LocketViewfinderDrawer.isDraftsIconVisible(true, false, false, true, true));
        assertFalse(LocketViewfinderDrawer.isDraftsIconVisible(true, false, true, false, true));
        assertFalse(LocketViewfinderDrawer.isDraftsIconVisible(true, false, true, true, false));
    }

    // ------------------------------------------------------------------
    // 2. Responsive layout scale & geometry (tall vs compact/tight cover)
    // ------------------------------------------------------------------

    @Test
    void layoutScaleIsUnscaledOnTallViewfinderAndShrinksOnCoverScreens() {
        float density = 3f;

        // Standard 390dp tall viewfinder with 4 tools: unscaled full height = 195dp,
        // available = 390 - (17 + 68) = 305dp -> scale = 1.0f.
        assertEquals(1.0f, LocketViewfinderDrawer.computeDrawerLayoutScale(390f * density, density, 4), 0.0001f);

        // Medium short viewfinder (265dp, > 260dp): available = 265 - 85 = 180dp < 195dp -> shrinks in [0.55..1.0).
        float mediumScale = LocketViewfinderDrawer.computeDrawerLayoutScale(265f * density, density, 4);
        assertTrue(mediumScale < 1.0f && mediumScale >= 0.55f,
                "Expected medium scale in [0.55, 1.0), got " + mediumScale);
        assertEquals(180f / 195f, mediumScale, 0.001f);

        // Compact cover viewfinder (250dp, <= 260dp): bottom = 12dp, available = 250 - 80 = 170dp -> 170/195.
        float compactScale = LocketViewfinderDrawer.computeDrawerLayoutScale(250f * density, density, 4);
        assertEquals(170f / 195f, compactScale, 0.001f);
        assertTrue(compactScale < mediumScale, "Compact cover screen should shrink further than medium screen");

        // Tight cover viewfinder (150dp, <= 225dp): available = 150 - 80 = 70dp -> 70/195 = 0.359 -> clamps to 0.40f.
        float tightScale = LocketViewfinderDrawer.computeDrawerLayoutScale(150f * density, density, 4);
        assertEquals(0.40f, tightScale, 0.0001f);

        // Zero tools defaults to 1.0f.
        assertEquals(1.0f, LocketViewfinderDrawer.computeDrawerLayoutScale(200f * density, density, 0), 0.0001f);
    }

    @Test
    void collapsedAnchorAdaptsMarginsAndSizeOnCompactAndTightViewfinders() {
        float d = 2f;
        // Normal (380dp): size 34dp, right 24dp, bottom 17dp
        float[] normal = LocketViewfinderDrawer.computeDrawerAnchorRect(380f * d, 380f * d, d);
        assertEquals(4, normal.length);
        assertEquals(34f * d, normal[2] - normal[0], 0.01f);
        assertEquals((380f - 24f) * d, normal[2], 0.01f);
        assertEquals((380f - 17f) * d, normal[3], 0.01f);

        // Compact (250dp <= 260dp): size 34dp, right 14dp, bottom 12dp
        float[] compact = LocketViewfinderDrawer.computeDrawerAnchorRect(250f * d, 250f * d, d);
        assertEquals(4, compact.length);
        assertEquals(34f * d, compact[2] - compact[0], 0.01f);
        assertEquals((250f - 14f) * d, compact[2], 0.01f);
        assertEquals((250f - 12f) * d, compact[3], 0.01f);

        // Tight (210dp <= 225dp): size 28dp, right 8dp, bottom 12dp
        float[] tight = LocketViewfinderDrawer.computeDrawerAnchorRect(210f * d, 210f * d, d);
        assertEquals(4, tight.length);
        assertEquals(28f * d, tight[2] - tight[0], 0.01f);
        assertEquals((210f - 8f) * d, tight[2], 0.01f);
        assertEquals((210f - 12f) * d, tight[3], 0.01f);
    }

    @Test
    void expandedCapsuleGrowsUpwardAndStacksToolSlotsBottomToTop() {
        float d = 3f;
        float w = 390f * d;
        float h = 390f * d;
        float[] collapsed = LocketViewfinderDrawer.computeDrawerCapsuleRect(w, h, d, 4, 0f);
        float[] expanded = LocketViewfinderDrawer.computeDrawerCapsuleRect(w, h, d, 4, 1f);

        // Bottom stays pinned to collapsed anchor bottom; top expands upward and clears 68dp Zoom zone.
        assertEquals(collapsed[3], expanded[3], 0.01f);
        assertTrue(expanded[1] < collapsed[1], "Capsule must expand upward");
        assertTrue(expanded[1] >= 68f * d, "Expanded capsule must clear top 68dp Zoom pill");
        assertEquals(40f * d, expanded[2] - expanded[0], 0.01f);

        // Index 0 (Grid) sits lower (higher Y) than index 3 (Drafts) at the top.
        float[] slot0 = LocketViewfinderDrawer.computeDrawerIconRect(w, h, d, 0, 4, 1f);
        float[] slot3 = LocketViewfinderDrawer.computeDrawerIconRect(w, h, d, 3, 4, 1f);
        float[] handle = LocketViewfinderDrawer.computeDrawerHandleRect(w, h, d, 4, 1f);
        assertTrue(slot3[1] < slot0[1], "Higher icon index must sit higher in the capsule");
        assertTrue(slot0[3] < handle[1], "Lowest tool icon must sit above the bottom handle");
    }

    // ------------------------------------------------------------------
    // 3. Active-tool badge detection
    // ------------------------------------------------------------------

    @Test
    void activeToolDetectionTracksOnlyVisibleTools() {
        int[] all = {
                LocketViewfinderDrawer.BTN_GRID,
                LocketViewfinderDrawer.BTN_TIMER,
                LocketViewfinderDrawer.BTN_MIC,
                LocketViewfinderDrawer.BTN_DRAFTS
        };
        // Completely idle -> false
        assertFalse(LocketViewfinderDrawer.hasAnyActiveTool(all, false, 0, false, 0));

        // Each active tool individually triggers gold badge
        assertTrue(LocketViewfinderDrawer.hasAnyActiveTool(all, true, 0, false, 0));
        assertTrue(LocketViewfinderDrawer.hasAnyActiveTool(all, false, 3, false, 0));
        assertTrue(LocketViewfinderDrawer.hasAnyActiveTool(all, false, 0, true, 0));
        assertTrue(LocketViewfinderDrawer.hasAnyActiveTool(all, false, 0, false, 2));

        // Active state on hidden tool must NOT trigger collapsed badge
        int[] onlyGrid = {LocketViewfinderDrawer.BTN_GRID};
        assertFalse(LocketViewfinderDrawer.hasAnyActiveTool(onlyGrid, false, 10, true, 4));
        assertTrue(LocketViewfinderDrawer.hasAnyActiveTool(onlyGrid, true, 0, false, 0));
    }

    // ------------------------------------------------------------------
    // 4. Grid style cycling, Timer cycling, Auto-hide & Animation easing
    // ------------------------------------------------------------------

    @Test
    void gridStyleAndTimerCycleAndHoldBehaveCorrectly() {
        assertEquals(LocketViewfinderDrawer.STYLE_GRID4,
                LocketViewfinderDrawer.cycleNextGridStyle(LocketViewfinderDrawer.STYLE_THIRDS));
        assertEquals(LocketViewfinderDrawer.STYLE_GOLDEN,
                LocketViewfinderDrawer.cycleNextGridStyle(LocketViewfinderDrawer.STYLE_GRID4));
        assertEquals(LocketViewfinderDrawer.STYLE_CROSSHAIR,
                LocketViewfinderDrawer.cycleNextGridStyle(LocketViewfinderDrawer.STYLE_GOLDEN));
        assertEquals(LocketViewfinderDrawer.STYLE_THIRDS,
                LocketViewfinderDrawer.cycleNextGridStyle(LocketViewfinderDrawer.STYLE_CROSSHAIR));

        assertEquals(16, LocketViewfinderDrawer.computeGuideSegments("thirds", 300f, 300f).length);
        assertEquals(24, LocketViewfinderDrawer.computeGuideSegments("grid4", 400f, 400f).length);
        assertEquals(16, LocketViewfinderDrawer.computeGuideSegments("golden", 300f, 300f).length);
        assertEquals(16, LocketViewfinderDrawer.computeGuideSegments("crosshair", 300f, 300f).length);

        assertEquals(3, LocketViewfinderDrawer.cycleNextTimerSec(0));
        assertEquals(5, LocketViewfinderDrawer.cycleNextTimerSec(3));
        assertEquals(10, LocketViewfinderDrawer.cycleNextTimerSec(5));
        assertEquals(0, LocketViewfinderDrawer.cycleNextTimerSec(10));

        assertEquals(0, LocketViewfinderDrawer.toggleTimerHoldSec(5, 5));
        assertEquals(10, LocketViewfinderDrawer.toggleTimerHoldSec(0, 10));
        assertEquals(3, LocketViewfinderDrawer.toggleTimerHoldSec(0, 0));
    }

    @Test
    void autoHideGateAndCubicEaseOutAnimationRespectAllConditions() {
        assertTrue(LocketViewfinderDrawer.shouldShowDrawer(true, false, true, false, false, true, 3));
        assertFalse(LocketViewfinderDrawer.shouldShowDrawer(false, false, true, false, false, true, 3));
        assertFalse(LocketViewfinderDrawer.shouldShowDrawer(true, true, true, false, false, true, 3));
        assertFalse(LocketViewfinderDrawer.shouldShowDrawer(true, false, false, false, false, true, 3));
        assertFalse(LocketViewfinderDrawer.shouldShowDrawer(true, false, true, true, false, true, 3));
        assertFalse(LocketViewfinderDrawer.shouldShowDrawer(true, false, true, false, true, true, 3));
        assertFalse(LocketViewfinderDrawer.shouldShowDrawer(true, false, true, false, false, false, 3));
        assertFalse(LocketViewfinderDrawer.shouldShowDrawer(true, false, true, false, false, true, 0));

        // Cubic ease-out: at t=0.5 (100ms of 200ms), 1 - 0.5^3 = 0.875
        assertEquals(0.875f,
                LocketViewfinderDrawer.computeAnimatedProgress(0f, 1f, 1000L, 1100L, true), 0.001f);
        assertEquals(1.0f,
                LocketViewfinderDrawer.computeAnimatedProgress(0f, 1f, 1000L, 1200L, true), 0.001f);
        // Reduce Motion: animators disabled snaps immediately to target
        assertEquals(1.0f,
                LocketViewfinderDrawer.computeAnimatedProgress(0f, 1f, 1000L, 1010L, false), 0.001f);
    }

    // ------------------------------------------------------------------
    // 5. Native Compose animation duration, hit-box alignment & zero-polling refresh
    // ------------------------------------------------------------------

    @Test
    void resolveAnimationDurationRespectsSystemAnimators() {
        assertEquals(200, LocketViewfinderDrawer.resolveAnimationDurationMs(true));
        assertEquals(0, LocketViewfinderDrawer.resolveAnimationDurationMs(false));
    }

    @Test
    void collapsedHitBoxMarginsCenterOnAnchorAcrossBreakpoints() {
        // Normal (390dp): right=24, bottom=17, btn=34 -> 48dp target offset by -7dp -> (17dp, 10dp)
        assertEquals(17f, LocketViewfinderDrawer.computeCollapsedHitRightMarginDp(390f), 0.001f);
        assertEquals(10f, LocketViewfinderDrawer.computeCollapsedHitBottomMarginDp(390f), 0.001f);

        // Compact (250dp): right=14, bottom=12, btn=34 -> offset by -7dp -> (7dp, 5dp)
        assertEquals(7f, LocketViewfinderDrawer.computeCollapsedHitRightMarginDp(250f), 0.001f);
        assertEquals(5f, LocketViewfinderDrawer.computeCollapsedHitBottomMarginDp(250f), 0.001f);

        // Tight (210dp): right=8, bottom=12, btn=28 -> offset by -10dp -> clamped (0dp, 2dp)
        assertEquals(0f, LocketViewfinderDrawer.computeCollapsedHitRightMarginDp(210f), 0.001f);
        assertEquals(2f, LocketViewfinderDrawer.computeCollapsedHitBottomMarginDp(210f), 0.001f);

        // Verify center of 48dp collapsed hit box matches computeDrawerAnchorRect center on normal & compact screens
        for (float hDp : new float[]{390f, 250f}) {
            float[] anchor = LocketViewfinderDrawer.computeDrawerAnchorRect(hDp, hDp, 1f);
            float anchorCenterFromRight = hDp - (anchor[0] + anchor[2]) * 0.5f;
            float anchorCenterFromBottom = hDp - (anchor[1] + anchor[3]) * 0.5f;
            float hitCenterFromRight = LocketViewfinderDrawer.computeCollapsedHitRightMarginDp(hDp) + 24f;
            float hitCenterFromBottom = LocketViewfinderDrawer.computeCollapsedHitBottomMarginDp(hDp) + 24f;
            assertEquals(anchorCenterFromRight, hitCenterFromRight, 0.01f);
            assertEquals(anchorCenterFromBottom, hitCenterFromBottom, 0.01f);
        }
    }

    @Test
    void expandedHitBoxesAlignExactlyWithDrawnCapsuleAndToolSlots() {
        // Normal 390dp viewfinder, 4 tools: scale=1.0, capsuleW=40, right=21 (24-3), handle=40x40 at bottom=14 (17-3)
        assertEquals(40f, LocketViewfinderDrawer.computeExpandedCapsuleWidthDp(390f, 4), 0.001f);
        assertEquals(21f, LocketViewfinderDrawer.computeExpandedCapsuleRightMarginDp(390f, 4), 0.001f);
        assertEquals(40f, LocketViewfinderDrawer.computeExpandedHandleHeightDp(390f, 4), 0.001f);
        assertEquals(14f, LocketViewfinderDrawer.computeExpandedHandleBottomMarginDp(390f, 4), 0.001f);
        assertEquals(36f, LocketViewfinderDrawer.computeExpandedSlotHeightDp(390f, 4), 0.001f);

        for (int iconCount : new int[]{4, 6}) {
            for (float hDp : new float[]{390f, 265f, 250f, 210f}) {
                assertExpandedHitBoxesAlign(hDp, iconCount);
            }
        }
    }

    private static void assertExpandedHitBoxesAlign(float hDp, int iconCount) {
        float d = 3f;
        float wPx = hDp * d;
        float hPx = hDp * d;
        float[] capsule = LocketViewfinderDrawer.computeDrawerCapsuleRect(wPx, hPx, d, iconCount, 1f);
        assertTrue(capsule[1] / d >= LocketViewfinderDrawer.DRAWER_TOP_CLEARANCE_DP - 0.02f);
        assertEquals((wPx - capsule[2]) / d,
                LocketViewfinderDrawer.computeExpandedCapsuleRightMarginDp(hDp, iconCount), 0.02f);
        assertEquals((capsule[2] - capsule[0]) / d,
                LocketViewfinderDrawer.computeExpandedCapsuleWidthDp(hDp, iconCount), 0.02f);

        float prevTop = LocketViewfinderDrawer.computeExpandedHandleBottomMarginDp(hDp, iconCount)
                + LocketViewfinderDrawer.computeExpandedHandleHeightDp(hDp, iconCount);
        float slotH = LocketViewfinderDrawer.computeExpandedSlotHeightDp(hDp, iconCount);
        for (int i = 0; i < iconCount; i++) {
            float[] drawnSlot = LocketViewfinderDrawer.computeDrawerIconRect(wPx, hPx, d, i, iconCount, 1f);
            float drawnCenterFromBottomDp = (hPx - (drawnSlot[1] + drawnSlot[3]) * 0.5f) / d;
            float hitBottomDp = LocketViewfinderDrawer.computeExpandedSlotBottomMarginDp(hDp, i, iconCount);
            assertEquals(drawnCenterFromBottomDp, hitBottomDp + slotH * 0.5f, 0.02f,
                    "Slot " + i + " hit center must match drawn icon center at hDp=" + hDp);
            assertTrue(hitBottomDp > prevTop,
                    "Slot " + i + " hit box must sit strictly above previous target without overlap");
            prevTop = hitBottomDp + slotH;
        }
    }

    @Test
    void captureUiReviewAndRecordingFlagsAreReadSafely() {
        assertFalse(LocketViewfinderDrawer.isReviewOrRecording(null));
        assertFalse(LocketViewfinderDrawer.isReviewOrRecording(new FakeCaptureUi(false, false, false, false)));
        assertTrue(LocketViewfinderDrawer.isReviewOrRecording(new FakeCaptureUi(true, false, false, false)));
        assertTrue(LocketViewfinderDrawer.isReviewOrRecording(new FakeCaptureUi(false, true, false, false)));
        assertTrue(LocketViewfinderDrawer.isReviewOrRecording(new FakeCaptureUi(false, false, true, false)));
        assertTrue(LocketViewfinderDrawer.isReviewOrRecording(new FakeCaptureUi(false, false, false, true)));
    }

    @Test
    void refreshTriggersZeroPollingComposeStateTickWithoutLooper() {
        int before = LocketComposeBridge.observeCameraTick();
        LocketViewfinderDrawer.refresh();
        int after = LocketComposeBridge.observeCameraTick();
        assertEquals(before + 1, after,
                "refresh() must increment LocketComposeBridge state tick immediately without Handler/Looper");
    }

    // ------------------------------------------------------------------
    // 6. Bottom-start active self-timer badge (zero overlap with drawer)
    // ------------------------------------------------------------------

    @Test
    void activeTimerBadgeVisibilityGateRespectsTimerPauseReviewAndCountdown() {
        assertTrue(LocketViewfinderDrawer.shouldShowTimerBadge(true, false, false, true, true, 3, false));
        assertFalse(LocketViewfinderDrawer.shouldShowTimerBadge(false, false, false, true, true, 3, false));
        assertFalse(LocketViewfinderDrawer.shouldShowTimerBadge(true, true, false, true, true, 3, false));
        assertFalse(LocketViewfinderDrawer.shouldShowTimerBadge(true, false, true, true, true, 3, false));
        assertFalse(LocketViewfinderDrawer.shouldShowTimerBadge(true, false, false, false, true, 3, false));
        assertFalse(LocketViewfinderDrawer.shouldShowTimerBadge(true, false, false, true, false, 3, false));
        assertFalse(LocketViewfinderDrawer.shouldShowTimerBadge(true, false, false, true, true, 0, false));
        assertFalse(LocketViewfinderDrawer.shouldShowTimerBadge(true, false, false, true, true, 3, true));
    }

    @Test
    void activeTimerBadgeMirrorsDrawerCornerClearsFilmButtonAndNeverOverlapsDrawer() {
        float d = 3f;
        // Normal 390dp viewfinder, LTR, no film button: left=24dp, bottom=17dp, height=34dp, width=58dp (3s) / 64dp (10s)
        float[] badge3s = LocketViewfinderDrawer.computeTimerBadgeRect(390f * d, 390f * d, d, 3, false, false);
        assertEquals(4, badge3s.length);
        assertEquals(24f * d, badge3s[0], 0.01f);
        assertEquals(58f * d, badge3s[2] - badge3s[0], 0.01f);
        assertEquals(34f * d, badge3s[3] - badge3s[1], 0.01f);
        assertEquals((390f - 17f) * d, badge3s[3], 0.01f);

        float[] badge10s = LocketViewfinderDrawer.computeTimerBadgeRect(390f * d, 390f * d, d, 10, false, false);
        assertEquals(64f * d, badge10s[2] - badge10s[0], 0.01f);

        // Film button active -> shifts start clear to 68dp
        float[] withFilm = LocketViewfinderDrawer.computeTimerBadgeRect(390f * d, 390f * d, d, 3, true, false);
        assertEquals(68f * d, withFilm[0], 0.01f);

        // RTL mirrors timer badge to bottom-right AND drawer anchor/capsule to bottom-left (zero overlap!)
        float[] rtlBadge = LocketViewfinderDrawer.computeTimerBadgeRect(390f * d, 390f * d, d, 3, false, true);
        float[] rtlAnchor = LocketViewfinderDrawer.computeDrawerAnchorRect(390f * d, 390f * d, d, true);
        float[] rtlCapsule = LocketViewfinderDrawer.computeDrawerCapsuleRect(390f * d, 390f * d, d, 4, 1f, true);
        assertEquals((390f - 24f) * d, rtlBadge[2], 0.01f);
        assertEquals(58f * d, rtlBadge[2] - rtlBadge[0], 0.01f);
        assertEquals(24f * d, rtlAnchor[0], 0.01f);
        assertEquals(34f * d, rtlAnchor[2] - rtlAnchor[0], 0.01f);
        assertTrue(rtlAnchor[2] < rtlBadge[0],
                "In RTL, bottom-left drawer anchor (" + rtlAnchor[2]
                        + ") must stay strictly left of bottom-right timer badge (" + rtlBadge[0] + ")");
        assertTrue(rtlCapsule[0] >= 6f * d && rtlCapsule[2] < rtlBadge[0],
                "In RTL, expanded drawer capsule must clamp inside left edge and stay clear of timer badge");

        // Across normal, compact, and tight viewfinders: badge NEVER overlaps bottom-end drawer anchor
        for (float hDp : new float[]{390f, 250f, 210f}) {
            float[] badge = LocketViewfinderDrawer.computeTimerBadgeRect(hDp * d, hDp * d, d, 10, false, false);
            float[] anchor = LocketViewfinderDrawer.computeDrawerAnchorRect(hDp * d, hDp * d, d);
            assertTrue(badge[2] < anchor[0],
                    "Timer badge right edge (" + badge[2] + ") must stay strictly left of drawer anchor ("
                            + anchor[0] + ") at hDp=" + hDp);

            // 48dp minimum touch target centered over drawn badge
            float hitW = LocketViewfinderDrawer.computeTimerBadgeHitWidthDp(hDp, 3);
            assertTrue(hitW >= 48f, "Timer badge touch target width must be >= 48dp");
            float badgeCenterFromBottom = hDp - (badge[1] + badge[3]) * 0.5f / d;
            float hitCenterFromBottom = LocketViewfinderDrawer.computeTimerBadgeHitBottomDp(hDp) + 24f;
            assertEquals(badgeCenterFromBottom, hitCenterFromBottom, 0.05f);
        }
    }

    // ------------------------------------------------------------------
    // 7. Unified Compose composition grid gate
    // ------------------------------------------------------------------

    @Test
    void shouldDrawComposeGridCoversAllStylesAndIgnoresIconsHidden() {
        assertTrue(LocketViewfinderDrawer.shouldDrawComposeGrid(true, false, false, true, true));
        assertFalse(LocketViewfinderDrawer.shouldDrawComposeGrid(true, true, false, true, true));
        assertFalse(LocketViewfinderDrawer.shouldDrawComposeGrid(true, false, true, true, true));
        assertFalse(LocketViewfinderDrawer.shouldDrawComposeGrid(true, false, false, true, false));
        assertFalse(LocketViewfinderDrawer.shouldDrawComposeGrid(false, false, false, true, true));
    }

    @Test
    void computeGuideSegmentsProducesRuleOfThirdsFourLines() {
        float[] segs = LocketViewfinderDrawer.computeGuideSegments(
                LocketViewfinderDrawer.STYLE_THIRDS, 300f, 300f);
        assertEquals(16, segs.length); // 2 vertical + 2 horizontal segments * 4 floats
    }

    private static final class FakeCaptureUi {
        @SuppressWarnings("unused") final boolean a;
        @SuppressWarnings("unused") final boolean d;
        @SuppressWarnings("unused") final boolean m;
        @SuppressWarnings("unused") final boolean n;

        FakeCaptureUi(boolean a, boolean d, boolean m, boolean n) {
            this.a = a;
            this.d = d;
            this.m = m;
            this.n = n;
        }
    }
}
