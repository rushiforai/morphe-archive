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
package me.toidicakhia.extension.locket.history;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.camera.LocketCameraControls;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import me.toidicakhia.extension.shared.reflect.ReflectProxy;

class LocketQuickActionPillTest {

    @AfterEach
    void tearDownComposeState() throws Exception {
        LocketQuickActionPill.setActionSpyForTest(null);
        resetComposeBridgeForTest();
        LocketHistoryBridge.resetForTest();
        LocketSettings.unmarkApplied("historyBridge");
        LocketSettings.unmarkApplied("historySearchBookmarks");
        LocketSettings.unmarkApplied("vipAutoSave");
        LocketSettings.unmarkApplied("ghostLockets");
        setPrefs(null);
    }

    @Test
    void viewfinderPillShowsBookmarkAndSearchOnly() {
        int mask = LocketQuickActionPill.computeVisibleButtons(
                false, true, true, true, true, true, false);
        assertEquals(LocketQuickActionPill.MASK_BOOKMARK | LocketQuickActionPill.MASK_SEARCH, mask);

        int searchOnly = LocketQuickActionPill.computeVisibleButtons(
                false, true, false, true, true, true, false);
        assertEquals(LocketQuickActionPill.MASK_SEARCH, searchOnly);

        int noneApplied = LocketQuickActionPill.computeVisibleButtons(
                false, false, true, true, true, true, false);
        assertEquals(0, noneApplied);
    }

    @Test
    void historyPillShowsAllThreeForFriendAndHidesVipForOwnMoment() {
        int friendMask = LocketQuickActionPill.computeVisibleButtons(
                true, true, true, true, true, true, false);
        assertEquals(
                LocketQuickActionPill.MASK_BOOKMARK
                        | LocketQuickActionPill.MASK_SEARCH
                        | LocketQuickActionPill.MASK_VIP,
                friendMask);

        int ownMask = LocketQuickActionPill.computeVisibleButtons(
                true, true, true, true, true, true, true);
        assertEquals(LocketQuickActionPill.MASK_BOOKMARK | LocketQuickActionPill.MASK_SEARCH, ownMask);

        int vipToggleOff = LocketQuickActionPill.computeVisibleButtons(
                true, true, true, true, true, false, false);
        assertEquals(LocketQuickActionPill.MASK_BOOKMARK | LocketQuickActionPill.MASK_SEARCH, vipToggleOff);

        int vipOnly = LocketQuickActionPill.computeVisibleButtons(
                true, false, true, true, true, true, false);
        assertEquals(LocketQuickActionPill.MASK_VIP, vipOnly);
    }

    @Test
    void ghostViewMaskIsReservedAndScopedToFriendsHistoryMoments() {
        assertEquals(1 << 3, LocketQuickActionPill.MASK_GHOST_VIEW);

        int viewfinderMask = LocketQuickActionPill.computeVisibleButtons(
                false, true, true, true, true, true, false, true);
        assertEquals(
                LocketQuickActionPill.MASK_BOOKMARK | LocketQuickActionPill.MASK_SEARCH,
                viewfinderMask);

        int historyFriendMask = LocketQuickActionPill.computeVisibleButtons(
                true, true, true, true, true, true, false, true);
        assertEquals(
                LocketQuickActionPill.MASK_BOOKMARK
                        | LocketQuickActionPill.MASK_SEARCH
                        | LocketQuickActionPill.MASK_VIP
                        | LocketQuickActionPill.MASK_GHOST_VIEW,
                historyFriendMask);

        int historyOwnMask = LocketQuickActionPill.computeVisibleButtons(
                true, true, true, true, true, true, true, true);
        assertEquals(
                LocketQuickActionPill.MASK_BOOKMARK | LocketQuickActionPill.MASK_SEARCH,
                historyOwnMask);

        int ghostOnlyFriend = LocketQuickActionPill.computeVisibleButtons(
                true, false, false, false, false, false, false, true);
        assertEquals(LocketQuickActionPill.MASK_GHOST_VIEW, ghostOnlyFriend);

        int ghostOffFriend = LocketQuickActionPill.computeVisibleButtons(
                true, false, false, false, false, false, false, false);
        assertEquals(0, ghostOffFriend);
    }

    @Test
    void historyPillTopCentersVisuallyOnCph2873PortraitScreen() {
        int statusBar = 120;
        int navBar = 48;
        int screenW = 1080;
        int screenH = 2374;
        float density = 3.0f;
        int pillH = 104;

        int top = LocketQuickActionPill.computeHistoryPillTopPx(
                statusBar, navBar, screenW, screenH, pillH, density);

        int friendsVisualBottom = statusBar + Math.round(58f * density);
        int minSafeTop = statusBar + Math.round(62f * density);
        assertTrue(top >= minSafeTop,
                "Expected history pill top (" + top + ") >= statusBar + 62dp (" + minSafeTop + ")");

        int headerContainerBottom = statusBar + Math.round(72f * density);
        int availableH = screenH - headerContainerBottom - (navBar + Math.round(158f * density));
        int contentH = screenW + Math.round(screenW * 0.04f) + Math.round(24f * density);
        int cardTopPx = headerContainerBottom + Math.max(0, availableH - contentH) / 2;
        assertTrue(top + pillH < cardTopPx,
                "Expected history pill bottom (" + (top + pillH) + ") < cardTopPx (" + cardTopPx + ")");

        int topGapPx = top - friendsVisualBottom;
        int bottomGapPx = cardTopPx - (top + pillH);
        assertTrue(Math.abs(topGapPx - bottomGapPx) <= 6,
                "Expected pill centered visually between All Friends (" + friendsVisualBottom
                        + ") and cardTop (" + cardTopPx + "), got topGap=" + topGapPx
                        + "px bottomGap=" + bottomGapPx + "px");
    }

    @Test
    void historyPillTopClearsHeaderAndStaysAboveCardOnPortraitPhone() {
        int statusBar = 108;
        int navBar = 72;
        int screenW = 1080;
        int screenH = 2400;
        float density = 3.0f;
        int pillH = Math.round(35f * density);

        int top = LocketQuickActionPill.computeHistoryPillTopPx(
                statusBar, navBar, screenW, screenH, pillH, density);

        int friendsVisualBottom = statusBar + Math.round(58f * density);
        int minAllowedTop = friendsVisualBottom + Math.round(4f * density);
        assertTrue(top >= minAllowedTop,
                "Expected history pill top (" + top + ") >= statusBar + 58dp + 4dp (" + minAllowedTop + ")");

        int headerContainerBottom = statusBar + Math.round(72f * density);
        int availableH = screenH - headerContainerBottom - (navBar + Math.round(158f * density));
        int contentH = screenW + Math.round(screenW * 0.04f) + Math.round(24f * density);
        int cardTopPx = headerContainerBottom + Math.max(0, availableH - contentH) / 2;
        assertTrue(top + pillH < cardTopPx,
                "Expected history pill bottom (" + (top + pillH) + ") < cardTopPx (" + cardTopPx + ")");

        int topGapPx = top - friendsVisualBottom;
        int bottomGapPx = cardTopPx - (top + pillH);
        assertTrue(Math.abs(topGapPx - bottomGapPx) <= 6,
                "Expected balanced visual gaps on 1080x2400, got topGap=" + topGapPx
                        + "px bottomGap=" + bottomGapPx + "px");
    }

    @Test
    void historyPillTopUsesCompactHeaderOnCoverAndShortAspectScreens() {
        int statusBar = 48;
        int navBar = 32;
        int screenW = 720;
        int screenH = 748;
        float density = 2.0f;
        int pillH = Math.round(35f * density);

        int top = LocketQuickActionPill.computeHistoryPillTopPx(
                statusBar, navBar, screenW, screenH, pillH, density);

        int compactVisualBottom = statusBar + Math.round(41f * density);
        int minCompactTop = compactVisualBottom + Math.round(4f * density);
        int regularVisualBottom = statusBar + Math.round(58f * density);
        assertTrue(top >= minCompactTop,
                "Expected compact history pill top (" + top + ") >= " + minCompactTop);
        assertTrue(top < regularVisualBottom,
                "Expected compact aspect (<1.8) to use 41dp visual header bottom rather than 58dp");
    }

    @Test
    void historyPillTopHandlesTallPortraitAndSixteenByNineAndDegenerateInputs() {
        float d = 3.0f;
        int pillH = Math.round(35f * d);

        int tallStatus = 108;
        int tallNav = 72;
        int tallW = 1080;
        int tallH = 2640;
        int tallTop = LocketQuickActionPill.computeHistoryPillTopPx(tallStatus, tallNav, tallW, tallH, pillH, d);
        int tallVisualBottom = tallStatus + Math.round(58f * d);
        int tallMin = tallVisualBottom + Math.round(4f * d);
        assertTrue(tallTop >= tallMin);
        int tallHeaderBottom = tallStatus + Math.round(72f * d);
        int tallAvailH = tallH - tallHeaderBottom - (tallNav + Math.round(158f * d));
        int tallContentH = tallW + Math.round(tallW * 0.04f) + Math.round(24f * d);
        int tallCardTop = tallHeaderBottom + Math.max(0, tallAvailH - tallContentH) / 2;
        int tallTopGap = tallTop - tallVisualBottom;
        int tallBottomGap = tallCardTop - (tallTop + pillH);
        assertTrue(Math.abs(tallTopGap - tallBottomGap) <= 6,
                "Expected balanced visual gaps on tall portrait, got topGap=" + tallTopGap
                        + "px bottomGap=" + tallBottomGap + "px");

        // 1920 / 1080 = 1.778 < 1.8 -> compact 41dp visual bottom (+ 4dp safety pad)
        int shortTop = LocketQuickActionPill.computeHistoryPillTopPx(72, 144, 1080, 1920, pillH, d);
        int shortMin = 72 + Math.round(41f * d) + Math.round(4f * d);
        assertTrue(shortTop >= shortMin);

        // Degenerate values should not throw and stay above compact safety floor (41 + 4 = 45)
        int safeTop = LocketQuickActionPill.computeHistoryPillTopPx(-10, -5, 0, 0, -1, 0f);
        assertTrue(safeTop >= 45);
    }

    @Test
    void cameraControlsDetectsReviewScreenFlashStateAndFlashCallback() {
        AtomicInteger flashClicks = new AtomicInteger();
        FakeFn0 flashCallback = flashClicks::incrementAndGet;
        try {
            wm2 viewfinderState = new wm2(false, true);
            bl2 flashLambda = new bl2((byte) 0, viewfinderState, flashCallback);
            dc3 flashContent = new dc3(1392318011, flashLambda);

            LocketCameraControls.onCameraControlVisibility(true, flashContent);
            assertFalse(LocketCameraControls.isReviewScreen());
            assertTrue(LocketCameraControls.isFlashEnabled());
            assertTrue(LocketCameraControls.isControlsVisible());
            assertTrue(LocketCameraControls.invokeStockFlashToggle());
            assertEquals(1, flashClicks.get());

            wm2 reviewState = new wm2(true, false);
            bl2 reviewLambda = new bl2((byte) 0, reviewState, flashCallback);
            dc3 reviewContent = new dc3(1392318011, reviewLambda);

            LocketCameraControls.onCameraControlVisibility(true, reviewContent);
            assertTrue(LocketCameraControls.isReviewScreen());
            assertFalse(LocketCameraControls.isFlashEnabled());
            assertFalse(LocketCameraControls.isControlsVisible());
        } finally {
            wm2 resetState = new wm2(false, false);
            bl2 resetLambda = new bl2((byte) 0, resetState, null);
            dc3 resetContent = new dc3(1392318011, resetLambda);
            LocketCameraControls.onCameraControlVisibility(true, resetContent);
            LocketCameraControls.captureFlashToggleCallback(null);
        }
    }

    @Test
    void capsuleWidthMatchesExpectedDpForViewfinderAndHistory() {
        assertEquals(0f, LocketQuickActionPill.computeCapsuleWidthDp(false, 0), 0.001f);
        assertEquals(0f, LocketQuickActionPill.computeCapsuleWidthDp(false, -1), 0.001f);
        assertEquals(0f, LocketQuickActionPill.computeCapsuleWidthDp(true, 0), 0.001f);

        // Viewfinder: 2*10 + n*26 + (n-1)*10
        assertEquals(46f, LocketQuickActionPill.computeCapsuleWidthDp(false, 1), 0.001f);
        assertEquals(82f, LocketQuickActionPill.computeCapsuleWidthDp(false, 2), 0.001f);
        assertEquals(118f, LocketQuickActionPill.computeCapsuleWidthDp(false, 3), 0.001f);
        assertEquals(154f, LocketQuickActionPill.computeCapsuleWidthDp(false, 4), 0.001f);

        // History: 2*18 + n*19 + (n-1)*22
        assertEquals(55f, LocketQuickActionPill.computeCapsuleWidthDp(true, 1), 0.001f);
        assertEquals(96f, LocketQuickActionPill.computeCapsuleWidthDp(true, 2), 0.001f);
        assertEquals(137f, LocketQuickActionPill.computeCapsuleWidthDp(true, 3), 0.001f);
        assertEquals(178f, LocketQuickActionPill.computeCapsuleWidthDp(true, 4), 0.001f);
    }

    @Test
    void buttonOffsetsAndTopCenterPaddingAreSymmetricAndNonOverlappingForOneToFourButtons() {
        assertEquals(0, LocketQuickActionPill.computeButtonCenterOffsetsDp(false, 0).length);
        assertEquals(0, LocketQuickActionPill.computeButtonCenterOffsetsDp(true, 0).length);

        for (boolean isHistory : new boolean[]{false, true}) {
            float touchSize = LocketQuickActionPill.computeButtonTouchSizeDp(isHistory);
            for (int count = 1; count <= 4; count++) {
                float capsuleW = LocketQuickActionPill.computeCapsuleWidthDp(isHistory, count);
                float[] offsets = LocketQuickActionPill.computeButtonCenterOffsetsDp(isHistory, count);
                assertEquals(count, offsets.length);

                float sum = 0f;
                for (int i = 0; i < count; i++) {
                    float dx = offsets[i];
                    sum += dx;

                    // Exact horizontal symmetry around capsule center
                    assertEquals(-offsets[count - 1 - i], dx, 0.0001f,
                            "Offsets must be symmetric for isHistory=" + isHistory + " count=" + count);

                    // Touch target fits cleanly inside capsule width
                    float halfCap = capsuleW * 0.5f;
                    assertTrue(Math.abs(dx) + touchSize * 0.5f <= halfCap + 0.0001f,
                            "Button " + i + " overflows capsule for isHistory=" + isHistory + " count=" + count);

                    // Zero overlap with next button (strict positive clearance between touch targets)
                    if (i + 1 < count) {
                        float gap = (offsets[i + 1] - offsets[i]) - touchSize;
                        assertTrue(gap > 0f,
                                "Adjacent buttons overlap for isHistory=" + isHistory
                                        + " count=" + count + " gap=" + gap);
                    }

                    // Exact Compose Box(TopCenter) shift math: (start - end) / 2 == dx
                    float startPad = LocketQuickActionPill.computeTopCenterStartPaddingDp(dx);
                    float endPad = LocketQuickActionPill.computeTopCenterEndPaddingDp(dx);
                    assertTrue(startPad >= 0f && endPad >= 0f);
                    assertTrue(startPad == 0f || endPad == 0f,
                            "At least one horizontal padding must be zero for dx=" + dx);
                    assertEquals(dx, (startPad - endPad) * 0.5f, 0.0001f,
                            "Compose TopCenter shift mismatch for dx=" + dx);
                }
                assertEquals(0f, sum, 0.0001f);
            }
        }
    }

    @Test
    void expandedHistoryPillSupportsAllSevenActions() {
        float[] offsets = LocketQuickActionPill.computeButtonCenterOffsetsDp(true, 7);

        assertEquals(7, offsets.length);
        assertEquals(301f, LocketQuickActionPill.computeCapsuleWidthDp(true, 7), 0.001f);
        for (int i = 0; i < offsets.length; i++) {
            assertEquals(-offsets[offsets.length - 1 - i], offsets[i], 0.0001f);
        }
    }

    @Test
    void refreshIsSafeNoOpWithoutAndroidLooperAndAdvancesComposeTick() {
        int beforeCamera = LocketComposeBridge.observeCameraTick();
        int beforeHistory = LocketComposeBridge.observeHistoryTick();
        assertDoesNotThrow(LocketQuickActionPill::refresh);
        assertEquals(beforeCamera + 1, LocketComposeBridge.observeCameraTick());
        assertEquals(beforeHistory + 1, LocketComposeBridge.observeHistoryTick());
    }

    @Test
    void captureUiDetectsReviewVideoReviewBusyAndRecordingFields() {
        assertFalse(LocketQuickActionPill.isCaptureUiReviewScreen(null));
        assertFalse(LocketQuickActionPill.isCaptureUiRecordingOrBusy(null));
        assertFalse(LocketQuickActionPill.isCaptureUiReviewScreen(new Object()));
        assertFalse(LocketQuickActionPill.isCaptureUiRecordingOrBusy(new Object()));

        FakeCaptureUi idle = new FakeCaptureUi(false, false, false, false);
        assertFalse(LocketQuickActionPill.isCaptureUiReviewScreen(idle));
        assertFalse(LocketQuickActionPill.isCaptureUiRecordingOrBusy(idle));

        // a = review
        FakeCaptureUi photoReview = new FakeCaptureUi(true, false, false, false);
        assertTrue(LocketQuickActionPill.isCaptureUiReviewScreen(photoReview));
        assertFalse(LocketQuickActionPill.isCaptureUiRecordingOrBusy(photoReview));

        // n = videoReview
        FakeCaptureUi videoReview = new FakeCaptureUi(false, false, false, true);
        assertTrue(LocketQuickActionPill.isCaptureUiReviewScreen(videoReview));
        assertFalse(LocketQuickActionPill.isCaptureUiRecordingOrBusy(videoReview));

        // d = busy
        FakeCaptureUi busy = new FakeCaptureUi(false, true, false, false);
        assertFalse(LocketQuickActionPill.isCaptureUiReviewScreen(busy));
        assertTrue(LocketQuickActionPill.isCaptureUiRecordingOrBusy(busy));

        // m = recording
        FakeCaptureUi recording = new FakeCaptureUi(false, false, true, false);
        assertFalse(LocketQuickActionPill.isCaptureUiReviewScreen(recording));
        assertTrue(LocketQuickActionPill.isCaptureUiRecordingOrBusy(recording));
    }

    @Test
    void activePodIsIsolatedToActiveFilterButtonsOnly() {
        // Neither filter active -> no pods anywhere
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_BOOKMARK, false, false));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_SEARCH, false, false));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_VIP, false, false));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_GHOST_VIEW, false, false));

        // Bookmarks mode active -> ONLY Bookmark gets pod; Search stays unhighlighted
        assertTrue(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_BOOKMARK, true, false));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_SEARCH, true, false));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_VIP, true, false));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_GHOST_VIEW, true, false));

        // Search mode active -> ONLY Search gets pod; Bookmark stays unhighlighted
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_BOOKMARK, false, true));
        assertTrue(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_SEARCH, false, true));

        // Both active -> both Bookmark and Search get independent pods; VIP & Ghost never do
        assertTrue(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_BOOKMARK, true, true));
        assertTrue(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_SEARCH, true, true));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_VIP, true, true));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_GHOST_VIEW, true, true));
    }

    @Test
    void bookmarkThreeStateSemanticsAndSearchStrokeBoldeningMatchSpec() {
        // State 1: Filter OFF + unbookmarked moment -> outline, no pod
        assertFalse(LocketQuickActionPill.shouldFillBookmarkIcon(false, false));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_BOOKMARK, false, false));

        // State 2: Filter OFF + bookmarked moment -> solid filled gold ribbon, NO pod
        assertTrue(LocketQuickActionPill.shouldFillBookmarkIcon(false, true));
        assertFalse(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_BOOKMARK, false, false));

        // State 3: Filter ON -> solid filled gold ribbon + warm-amber pod (even if moment unbookmarked)
        assertTrue(LocketQuickActionPill.shouldFillBookmarkIcon(true, false));
        assertTrue(LocketQuickActionPill.shouldFillBookmarkIcon(true, true));
        assertTrue(LocketQuickActionPill.shouldShowActivePod(
                LocketQuickActionPill.ICON_BOOKMARK, true, false));

        // Pod geometry & scale curve
        assertEquals(26f, LocketQuickActionPill.computePodDiameterDp(false), 0.001f);
        assertEquals(28f, LocketQuickActionPill.computePodDiameterDp(true), 0.001f);
        assertEquals(0.78f, LocketQuickActionPill.computePodScale(0f), 0.001f);
        assertEquals(0.89f, LocketQuickActionPill.computePodScale(0.5f), 0.001f);
        assertEquals(1.0f, LocketQuickActionPill.computePodScale(1f), 0.001f);
        assertEquals(0.78f, LocketQuickActionPill.computePodScale(-1f), 0.001f);
        assertEquals(1.0f, LocketQuickActionPill.computePodScale(2f), 0.001f);
        assertEquals(0.78f, LocketQuickActionPill.computePodScale(Float.NaN), 0.001f);

        // Search stroke boldens from idle to active on both Viewfinder & History
        assertEquals(1.65f, LocketQuickActionPill.computeSearchStrokeWidthDp(false, 0f), 0.001f);
        assertEquals(1.85f, LocketQuickActionPill.computeSearchStrokeWidthDp(false, 1f), 0.001f);
        assertEquals(1.80f, LocketQuickActionPill.computeSearchStrokeWidthDp(true, 0f), 0.001f);
        assertEquals(2.00f, LocketQuickActionPill.computeSearchStrokeWidthDp(true, 1f), 0.001f);
    }

    @Test
    void interpolateColorAlphaScalesAlphaAndPreservesRgbChannels() {
        int podFill = 0x38FFB800; // alpha = 0x38 (56)
        assertEquals(0x00FFB800, LocketQuickActionPill.interpolateColorAlpha(podFill, 0f));
        assertEquals(0x1CFFB800, LocketQuickActionPill.interpolateColorAlpha(podFill, 0.5f));
        assertEquals(0x38FFB800, LocketQuickActionPill.interpolateColorAlpha(podFill, 1f));

        // Clamping & NaN safety
        assertEquals(0x00FFB800, LocketQuickActionPill.interpolateColorAlpha(podFill, -0.5f));
        assertEquals(0x38FFB800, LocketQuickActionPill.interpolateColorAlpha(podFill, 3.0f));
        assertEquals(0x00FFB800, LocketQuickActionPill.interpolateColorAlpha(podFill, Float.NaN));

        // Pod stroke (0x73FFB800, alpha = 115)
        int podStroke = 0x73FFB800;
        assertEquals(0x73FFB800, LocketQuickActionPill.interpolateColorAlpha(podStroke, 1f));
        int halfStroke = LocketQuickActionPill.interpolateColorAlpha(podStroke, 0.5f);
        assertEquals(0x00FFB800, halfStroke & 0x00FFFFFF);
        assertEquals(58, (halfStroke >>> 24) & 0xFF);
    }

    @Test
    void emptyStateCopyHandlesBookmarksOnlySearchQueryMediaDateAndVaultCta() {
        // 1. Bookmarks-only with empty vault -> no secondary CTA
        LocketHistoryEmptyState.EmptyStateCopy bmEmptyVault =
                LocketHistoryEmptyState.resolveEmptyStateCopy(true, false, "", 0);
        assertTrue(bmEmptyVault.showBookmarkEmblem);
        assertEquals("No bookmarked moments", bmEmptyVault.headline);
        assertEquals("Tap the bookmark icon on any moment to save it here.", bmEmptyVault.subtitle);
        assertEquals("Show all moments", bmEmptyVault.primaryCtaLabel);
        assertFalse(bmEmptyVault.hasSecondaryCta());
        assertNull(bmEmptyVault.secondaryCtaLabel);

        // 2. Bookmarks-only with offline bookmarks in Vault -> shows Open Bookmarks Vault CTA
        LocketHistoryEmptyState.EmptyStateCopy bmWithVault =
                LocketHistoryEmptyState.resolveEmptyStateCopy(true, false, "", 5);
        assertTrue(bmWithVault.showBookmarkEmblem);
        assertEquals("No bookmarked moments", bmWithVault.headline);
        assertTrue(bmWithVault.hasSecondaryCta());
        assertEquals("Open Bookmarks Vault", bmWithVault.secondaryCtaLabel);

        // 3. Search with short text query -> Search emblem, quoted query, no Vault CTA
        LocketHistoryEmptyState.EmptyStateCopy searchQuery =
                LocketHistoryEmptyState.resolveEmptyStateCopy(false, true, "  matcha latte  ", 12);
        assertFalse(searchQuery.showBookmarkEmblem);
        assertEquals("No matching moments", searchQuery.headline);
        assertEquals("No moments matched \"matcha latte\".", searchQuery.subtitle);
        assertEquals("Show all moments", searchQuery.primaryCtaLabel);
        assertFalse(searchQuery.hasSecondaryCta());

        // 4. Search with long query (> 26 chars) -> ellipsized cleanly to <= 26 chars
        String longQuery = "a very long caption search query from last summer";
        LocketHistoryEmptyState.EmptyStateCopy searchLong =
                LocketHistoryEmptyState.resolveEmptyStateCopy(false, true, longQuery, 0);
        assertFalse(searchLong.showBookmarkEmblem);
        assertEquals("No matching moments", searchLong.headline);
        String ellipsized = LocketHistoryEmptyState.ellipsizeQuery(longQuery, 26);
        assertTrue(ellipsized.length() <= 26, "Expected ellipsized length <= 26, got " + ellipsized.length());
        assertTrue(ellipsized.endsWith("\u2026"));
        assertEquals("No moments matched \"" + ellipsized + "\".", searchLong.subtitle);

        // Exactly 26 chars is NOT truncated
        String exact26 = "12345678901234567890123456";
        assertEquals(exact26, LocketHistoryEmptyState.ellipsizeQuery(exact26, 26));

        // 5. Search with media/date filter only (no text query)
        LocketHistoryEmptyState.EmptyStateCopy filterOnly =
                LocketHistoryEmptyState.resolveEmptyStateCopy(false, true, "", 0);
        assertFalse(filterOnly.showBookmarkEmblem);
        assertEquals("No matching moments", filterOnly.headline);
        assertEquals("No moments matched your active filters.", filterOnly.subtitle);
        assertFalse(filterOnly.hasSecondaryCta());

        // 6. Combined Bookmarks + Search with Vault items -> Search copy + conditional Vault CTA
        LocketHistoryEmptyState.EmptyStateCopy combinedWithVault =
                LocketHistoryEmptyState.resolveEmptyStateCopy(true, true, "coffee", 3);
        assertFalse(combinedWithVault.showBookmarkEmblem);
        assertEquals("No matching moments", combinedWithVault.headline);
        assertEquals("No moments matched \"coffee\".", combinedWithVault.subtitle);
        assertTrue(combinedWithVault.hasSecondaryCta());
        assertEquals("Open Bookmarks Vault", combinedWithVault.secondaryCtaLabel);
    }

    @Test
    void centerVerticalShiftPaddingWidthClampAndTextWrappingStayBounded() {
        for (float dy : new float[]{-120f, -16f, 0f, 24.5f, 98f}) {
            float topPad = LocketHistoryEmptyState.computeCenterTopPaddingDp(dy);
            float bottomPad = LocketHistoryEmptyState.computeCenterBottomPaddingDp(dy);
            assertTrue(topPad >= 0f && bottomPad >= 0f);
            assertTrue(topPad == 0f || bottomPad == 0f);
            assertEquals(dy, (topPad - bottomPad) * 0.5f, 0.0001f);
        }

        // Narrow-width clamping prevents overflow on <220dp containers while keeping 300dp cap on phones
        assertEquals(300f, LocketHistoryEmptyState.computeContentWidthDp(360f), 0.001f);
        assertEquals(300f, LocketHistoryEmptyState.computeContentWidthDp(0f), 0.001f);
        assertEquals(232f, LocketHistoryEmptyState.computeContentWidthDp(280f), 0.001f);
        assertEquals(184f, LocketHistoryEmptyState.computeContentWidthDp(200f), 0.001f);
        assertEquals(144f, LocketHistoryEmptyState.computeContentWidthDp(160f), 0.001f);
        assertEquals(120f, LocketHistoryEmptyState.computeContentWidthDp(110f), 0.001f);

        // Accessible secondary CTA touch target (>= 44dp)
        assertTrue(LocketHistoryEmptyState.EMPTY_SECONDARY_CTA_HEIGHT_DP >= 44f,
                "Secondary CTA touch height must be >= 44dp");

        // Single-line (maxLines <= 1) ellipsizes overflowing headlines cleanly
        LocketHistoryEmptyState.TextWidthMeasurer fixedCharWidth = s -> s.length() * 10f;
        String[] singleFit = LocketHistoryEmptyState.wrapTextLines(
                "No bookmarked moments", 300f, fixedCharWidth, 1);
        assertEquals(1, singleFit.length);
        assertEquals("No bookmarked moments", singleFit[0]);

        String[] singleOverflow = LocketHistoryEmptyState.wrapTextLines(
                "No bookmarked moments", 140f, fixedCharWidth, 1);
        assertEquals(1, singleOverflow.length);
        assertTrue(singleOverflow[0].endsWith("\u2026"));
        assertTrue(fixedCharWidth.measure(singleOverflow[0]) <= 140f);

        // Subtitle wrapping caps cleanly at 2 lines with ellipsis on overflow
        String[] shortLines = LocketHistoryEmptyState.wrapTextLines(
                "No moments matched.", 300f, fixedCharWidth, 2);
        assertEquals(1, shortLines.length);
        assertEquals("No moments matched.", shortLines[0]);

        String[] twoLines = LocketHistoryEmptyState.wrapTextLines(
                "Tap the bookmark icon on any moment to save it here.", 280f, fixedCharWidth, 2);
        assertEquals(2, twoLines.length);
        assertTrue(fixedCharWidth.measure(twoLines[0]) <= 280f);
        assertTrue(fixedCharWidth.measure(twoLines[1]) <= 280f);

        String[] overflowLines = LocketHistoryEmptyState.wrapTextLines(
                "wordone wordtwo wordthree wordfour wordfive wordsix wordseven", 140f, fixedCharWidth, 2);
        assertEquals(2, overflowLines.length);
        assertTrue(overflowLines[1].endsWith("\u2026"));
        assertTrue(fixedCharWidth.measure(overflowLines[1]) <= 140f);
    }

    @Test
    void composeHistoryEmptyStatePublicContractExistsAndIsNullSafe() throws NoSuchMethodException {
        ReflectMethod m = Reflect.method(LocketQuickActionPill.class, "composeHistoryEmptyState", Object.class, Object.class);
        assertNotNull(m);
        assertTrue(m.isPublic());
        assertTrue(m.isStatic());
        assertEquals(void.class, m.getReturnType());

        assertDoesNotThrow(() -> LocketQuickActionPill.composeHistoryEmptyState(null, null));
        assertDoesNotThrow(() -> LocketHistoryEmptyState.composeHistoryEmptyState(null, null));
    }

    @Test
    void composeHistoryPillAttachesZoomFadeWithoutReadingDuringComposition() throws Exception {
        enableAllHistoryPillButtons();
        PillComposeHarness harness = installComposeHarness(true);
        List<String> actions = new ArrayList<>();
        LocketQuickActionPill.setActionSpyForTest(actions::add);

        FakeWl7 friendMoment = new FakeWl7(
                "m1", "friend_1", "https://example.com/t.jpg", "hi", 1_700_000_000L, "Alex", false, false, null
        );
        CountingFloatState zoomFadeState = new CountingFloatState(0.42f);
        FakeBooleanState isZoomingState = new FakeBooleanState(false);
        FakeAo7 ao7 = new FakeAo7(friendMoment, zoomFadeState, isZoomingState);

        assertSame(zoomFadeState, LocketQuickActionPill.resolveZoomFadeState(ao7));
        assertFalse(LocketQuickActionPill.resolveIsZooming(ao7));
        assertEquals(0, zoomFadeState.readCount.get(),
                "resolveZoomFadeState must not read State.getValue() eagerly");

        FakeComposer composer = new FakeComposer();
        FakeBoxWithConstraintsScope boxScope = new FakeBoxWithConstraintsScope(360f, 800f);
        LocketQuickActionPill.composeHistoryPill(composer, boxScope, ao7);

        // 1 capsule + 6 buttons (Bookmark, Search, VIP, Ghost Eye, Metadata, Shuffle)
        assertEquals(7, harness.emittedBoxes.size());
        assertEquals(7, harness.graphicsLayerStates.size());
        assertEquals(7, harness.graphicsLayerLambdas.size());
        for (Object statePassed : harness.graphicsLayerStates) {
            assertSame(zoomFadeState, statePassed,
                    "Every pill node must attach the exact Lao7.G0 State<Float> instance");
        }

        // Critical 120fps invariant: ZERO reads of G0.getValue() during composition!
        assertEquals(0, zoomFadeState.readCount.get(),
                "G0.getValue() must NOT be read during composeHistoryPill (draw-phase only)");

        // Modifier order: graphicsLayerAlpha right after size(...) and before clip/drawBehind
        for (String boxMod : harness.emittedBoxes) {
            assertTrue(boxMod.contains("graphicsLayer(size"),
                    "Expected graphicsLayer right after size(...) in modifier chain: " + boxMod);
        }

        // Executing draw-phase graphicsLayer lambdas reads G0 and applies alpha 0.42f
        FakeGraphicsLayerScope glScope = new FakeGraphicsLayerScope();
        for (Function<Object, Object> fn : harness.graphicsLayerLambdas) {
            assertEquals("UNIT", fn.apply(glScope));
            assertEquals(0.42f, glScope.lastAlpha, 0.0001f);
        }
        assertEquals(7, zoomFadeState.readCount.get());

        assertEquals(6, harness.buttonEnabledFlags.size());
        for (Boolean enabled : harness.buttonEnabledFlags) {
            assertTrue(enabled, "All buttons must be enabled when isZooming == false");
        }
        assertEquals(6, harness.clickLambdas.size());
        assertEquals(2, harness.longClickLambdas.size());
        for (Callable<Object> click : harness.clickLambdas) {
            click.call();
        }
        for (Callable<Object> longClick : harness.longClickLambdas) {
            longClick.call();
        }
        assertEquals(8, actions.size(),
                "Expected six tracked clicks and two tracked long-clicks when not zooming");
        assertTrue(actions.contains("metadata_tap"));
        assertTrue(actions.contains("shuffle_tap"));
    }

    @Test
    void composeHistoryPillDisablesClicksWhenZoomingAndHardHidesWithoutFadeState() throws Exception {
        enableAllHistoryPillButtons();
        List<String> actions = new ArrayList<>();
        LocketQuickActionPill.setActionSpyForTest(actions::add);

        FakeWl7 friendMoment = new FakeWl7(
                "m2", "friend_2", "https://example.com/t2.jpg", "vid", 1_700_000_001L, "Sam", false, true,
                "https://example.com/v2.mp4"
        );
        FakeComposer composer = new FakeComposer();
        FakeBoxWithConstraintsScope boxScope = new FakeBoxWithConstraintsScope(360f, 800f);

        // Case A: h1 = true, G0 != null, supportsGraphicsLayerAlpha() == true
        PillComposeHarness harnessWithGl = installComposeHarness(true);
        assertTrue(LocketComposeBridge.supportsGraphicsLayerAlpha());
        CountingFloatState zoomFadeState = new CountingFloatState(0.25f);
        FakeBooleanState zoomingTrue = new FakeBooleanState(true);
        FakeAo7 ao7Zooming = new FakeAo7(friendMoment, zoomFadeState, zoomingTrue);

        LocketQuickActionPill.composeHistoryPill(composer, boxScope, ao7Zooming);

        // The capsule and all seven buttons stay composed during the stock fade.
        assertEquals(8, harnessWithGl.emittedBoxes.size());
        assertEquals(8, harnessWithGl.graphicsLayerStates.size());
        for (Object statePassed : harnessWithGl.graphicsLayerStates) {
            assertSame(zoomFadeState, statePassed);
        }
        assertEquals(0, zoomFadeState.readCount.get(),
                "G0.getValue() must stay draw-phase only while zooming");

        assertEquals(7, harnessWithGl.buttonEnabledFlags.size());
        for (Boolean enabled : harnessWithGl.buttonEnabledFlags) {
            assertFalse(enabled, "Every button must be disabled while isZooming == true");
        }
        for (Callable<Object> click : harnessWithGl.clickLambdas) {
            click.call();
        }
        for (Callable<Object> longClick : harnessWithGl.longClickLambdas) {
            longClick.call();
        }
        assertTrue(actions.isEmpty(),
                "Zero actions may fire from captured click/long-click lambdas while isZooming == true");

        // Case B1: h1 = true, G0 == null -> hard-hide fallback (0 emitBox calls)
        harnessWithGl.resetCalls();
        FakeAo7 ao7MissingFade = new FakeAo7(friendMoment, null, zoomingTrue);
        LocketQuickActionPill.composeHistoryPill(composer, boxScope, ao7MissingFade);
        assertEquals(0, harnessWithGl.emittedBoxes.size(),
                "Must hard-hide when isZooming == true and G0 == null");

        // Case B2: h1 = true, G0 != null, supportsGraphicsLayerAlpha() == false -> hard-hide fallback
        PillComposeHarness harnessNoGl = installComposeHarness(false);
        assertFalse(LocketComposeBridge.supportsGraphicsLayerAlpha());
        LocketQuickActionPill.composeHistoryPill(composer, boxScope, ao7Zooming);
        assertEquals(0, harnessNoGl.emittedBoxes.size(),
                "Must hard-hide when isZooming == true and graphicsLayerAlpha is unavailable");
    }

    @Test
    void composeHistoryPillSuppressesCapturedClicksWhenZoomStartsBeforeRecomposition() throws Exception {
        enableAllHistoryPillButtons();
        PillComposeHarness harness = installComposeHarness(true);
        List<String> actions = new ArrayList<>();
        LocketQuickActionPill.setActionSpyForTest(actions::add);

        FakeWl7 friendMoment = new FakeWl7(
                "m3", "friend_3", "https://example.com/t3.jpg", "race", 1_700_000_002L, "Kai", false, false, null
        );
        CountingFloatState zoomFadeState = new CountingFloatState(1.0f);
        FakeBooleanState isZoomingState = new FakeBooleanState(false);
        FakeAo7 ao7 = new FakeAo7(friendMoment, zoomFadeState, isZoomingState);

        FakeComposer composer = new FakeComposer();
        FakeBoxWithConstraintsScope boxScope = new FakeBoxWithConstraintsScope(360f, 800f);
        LocketQuickActionPill.composeHistoryPill(composer, boxScope, ao7);

        assertEquals(6, harness.clickLambdas.size());
        assertEquals(2, harness.longClickLambdas.size());

        // Simulate same-frame zoom start (h1 flips true) before recomposition replaces captured lambdas
        isZoomingState.value = true;

        for (Callable<Object> click : harness.clickLambdas) {
            click.call();
        }
        for (Callable<Object> longClick : harness.longClickLambdas) {
            longClick.call();
        }
        assertTrue(actions.isEmpty(),
                "Captured click/long-click lambdas must re-check live h1 and no-op once zoom starts, got: " + actions);
    }

    @Test
    void composeViewfinderPillOmitsZoomFadeGraphicsLayer() throws Exception {
        enableAllHistoryPillButtons();
        PillComposeHarness harness = installComposeHarness(true);
        FakeComposer composer = new FakeComposer();
        FakeCaptureUi idleCaptureUi = new FakeCaptureUi(false, false, false, false);

        LocketQuickActionPill.composeViewfinderPill(composer, idleCaptureUi);

        // 1 capsule + 2 buttons (Bookmark, Search), none with zoomFadeState attached
        assertEquals(3, harness.emittedBoxes.size());
        assertTrue(harness.graphicsLayerStates.isEmpty(),
                "Viewfinder pill must pass zoomFadeState == null");
        assertTrue(harness.graphicsLayerLambdas.isEmpty(),
                "Viewfinder pill must not attach graphicsLayer alpha");
        for (String boxMod : harness.emittedBoxes) {
            assertFalse(boxMod.contains("graphicsLayer("),
                    "Unexpected graphicsLayer modifier on viewfinder pill: " + boxMod);
        }
    }

    @Test
    void composeHistoryPillShowsMetadataForAnyMomentAndExportForReceivedVideoOnly() throws Exception {
        LocketSettings.markApplied("historyBridge");
        setPrefs(new InMemorySharedPreferences());
        PillComposeHarness harness = installComposeHarness(true);
        FakeComposer composer = new FakeComposer();
        FakeBoxWithConstraintsScope boxScope = new FakeBoxWithConstraintsScope(360f, 800f);
        List<String> actions = new ArrayList<>();
        LocketQuickActionPill.setActionSpyForTest(actions::add);
        LocketQuickActionPill.composeHistoryPill(composer, boxScope, new FakeAo7(null, null, null));
        assertTrue(harness.emittedBoxes.isEmpty());
        String videoUrl = "https://storage.googleapis.com/locket/video.mp4";
        FakeWl7 photo = new FakeWl7("photo", "friend", "", "", 0L, "Alex", false, false, null);
        FakeWl7 missingVideo = new FakeWl7("missing", "friend", "", "", 0L, "Alex", false, true, null);
        FakeWl7 ownVideo = new FakeWl7("sent", "me", "", "", 0L, "Me", true, true, videoUrl);
        for (FakeWl7 moment : new FakeWl7[] {photo, missingVideo, ownVideo}) {
            LocketQuickActionPill.composeHistoryPill(composer, boxScope, new FakeAo7(moment, null, null));
            assertEquals(2, harness.emittedBoxes.size());
            assertEquals(1, harness.clickLambdas.size());
            harness.clickLambdas.get(0).call();
            harness.resetCalls();
        }
        assertEquals(List.of("metadata_tap", "metadata_tap", "metadata_tap"), actions);

        FakeWl7 received = new FakeWl7("received", "friend", "", "", 0L, "Alex", false, true, videoUrl);
        LocketQuickActionPill.composeHistoryPill(composer, boxScope, new FakeAo7(received, null, null));
        assertEquals(3, harness.emittedBoxes.size());
        assertEquals(2, harness.clickLambdas.size());
    }

    @Test
    void eachHistoryPillSwitchHidesExactlyItsOwnButton() throws Exception {
        enableAllHistoryPillButtons();
        PillComposeHarness harness = installComposeHarness(true);
        FakeComposer composer = new FakeComposer();
        FakeBoxWithConstraintsScope boxScope = new FakeBoxWithConstraintsScope(360f, 800f);
        FakeAo7 viewer = new FakeAo7(new FakeWl7("received", "friend", "", "", 0L, "Alex", false, true,
                "https://storage.googleapis.com/locket/video.mp4"), null, null);
        FeatureBoolSetting[] switches = {
                LocketSettings.PILL_SHOW_BOOKMARK, LocketSettings.PILL_SHOW_SEARCH, LocketSettings.PILL_SHOW_VIP,
                LocketSettings.PILL_SHOW_GHOST_VIEW, LocketSettings.PILL_SHOW_EXPORT,
                LocketSettings.PILL_SHOW_METADATA, LocketSettings.PILL_SHOW_SHUFFLE
        };
        harness.emittedBoxes.clear();
        LocketQuickActionPill.composeHistoryPill(composer, boxScope, viewer);
        assertEquals(1 + switches.length, harness.emittedBoxes.size());

        SharedPreferences prefs = LocketPreferences.get();
        for (FeatureBoolSetting hidden : switches) {
            prefs.edit().putBoolean(hidden.key(), false).apply();
            harness.emittedBoxes.clear();
            LocketQuickActionPill.composeHistoryPill(composer, boxScope, viewer);
            assertEquals(switches.length, harness.emittedBoxes.size(), hidden.key());
            prefs.edit().putBoolean(hidden.key(), true).apply();
        }

        for (FeatureBoolSetting hidden : switches) {
            prefs.edit().putBoolean(hidden.key(), false).apply();
        }
        harness.emittedBoxes.clear();
        LocketQuickActionPill.composeHistoryPill(composer, boxScope, viewer);
        assertTrue(harness.emittedBoxes.isEmpty());
    }

    private static void enableAllHistoryPillButtons() throws Exception {
        LocketSettings.markApplied("historyBridge");
        LocketSettings.markApplied("historySearchBookmarks");
        LocketSettings.markApplied("vipAutoSave");
        LocketSettings.markApplied("ghostLockets");
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        prefs.edit()
                .putBoolean(LocketSettings.QUICK_ACTION_PILL.key(), true)
                .putBoolean(LocketSettings.HISTORY_SEARCH_BOOKMARKS.key(), true)
                .putBoolean(LocketSettings.PILL_SHOW_BOOKMARK.key(), true)
                .putBoolean(LocketSettings.PILL_SHOW_SEARCH.key(), true)
                .putBoolean(LocketSettings.PILL_SHOW_VIP.key(), true)
                .putBoolean(LocketSettings.GHOST_LOCKETS.key(), true)
                .putBoolean(LocketSettings.GHOST_SHOW_MARK_ICON.key(), true)
                .apply();
        setPrefs(prefs);
    }

    private static void setPrefs(SharedPreferences prefs) throws Exception {
        ReflectField f = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        f.set(null, prefs);
    }

    private static void resetComposeBridgeForTest() throws Exception {
        ReflectMethod reset = Reflect.declaredMethod(LocketComposeBridge.class, "resetForTest");
        reset.invoke(null);
    }

    private static PillComposeHarness installComposeHarness(boolean includeGraphicsLayer) throws Exception {
        resetComposeBridgeForTest();
        PillComposeHarness harness = new PillComposeHarness();
        PillComposeStaticOps.activeHarness = harness;

        Class<?> handlesClass = Reflect.loadClass(LocketComposeBridge.class.getName() + "$Handles");
        Class<?> callbackAdapterClass = Reflect.loadClass(LocketComposeBridge.class.getName() + "$CallbackAdapter");

        ReflectMethod start = Reflect.declaredMethod(FakeComposer.class, "h0", int.class);
        ReflectMethod end = Reflect.declaredMethod(FakeComposer.class, "r", boolean.class);
        ReflectMethod lp1Align = Reflect.declaredMethod(FakeBoxScope.class, "a", Object.class, Object.class);
        ReflectMethod mp1Align = Reflect.declaredMethod(FakeBoxScopeInstance.class, "a", Object.class, Object.class);
        ReflectMethod mp1MatchParent = Reflect.declaredMethod(FakeBoxScopeInstance.class, "b", Object.class);
        ReflectMethod np1Align = Reflect.declaredMethod(FakeBoxWithConstraintsScope.class, "a", Object.class, Object.class);
        ReflectMethod np1MaxH = Reflect.declaredMethod(FakeBoxWithConstraintsScope.class, "c");
        ReflectMethod np1MaxW = Reflect.declaredMethod(FakeBoxWithConstraintsScope.class, "d");
        ReflectMethod padding = Reflect.declaredMethod(PillComposeStaticOps.class, "L", Object.class, float.class, float.class, float.class, float.class);
        ReflectMethod sizeWh = Reflect.declaredMethod(PillComposeStaticOps.class, "n", Object.class, float.class, float.class);
        ReflectMethod sizeSquare = Reflect.declaredMethod(PillComposeStaticOps.class, "m", Object.class, float.class);
        ReflectMethod rounded = Reflect.declaredMethod(PillComposeStaticOps.class, "rounded", float.class);
        ReflectMethod clip = Reflect.declaredMethod(PillComposeStaticOps.class, "clip", Object.class, Object.class);
        ReflectMethod drawBehind = Reflect.declaredMethod(PillComposeStaticOps.class, "drawBehind", Object.class, Object.class);
        ReflectMethod clickable = Reflect.declaredMethod(PillComposeStaticOps.class, "clickable", Object.class, boolean.class, String.class, Object.class, Object.class, int.class);
        ReflectMethod clickableNoInd = Reflect.declaredMethod(PillComposeStaticOps.class, "clickableNoInd", Object.class, Object.class, Object.class, boolean.class,
                String.class, Object.class, Object.class);
        ReflectMethod combinedClickable = Reflect.declaredMethod(PillComposeStaticOps.class, "combinedClickable", Object.class, Object.class, boolean.class, String.class,
                Object.class, Object.class, Object.class, int.class);
        ReflectMethod emitBox = Reflect.declaredMethod(PillComposeStaticOps.class, "emitBox", Object.class, Object.class, int.class);
        ReflectMethod tween = Reflect.declaredMethod(PillComposeStaticOps.class, "tween", int.class, int.class, Object.class, int.class);
        ReflectMethod animFloat = Reflect.declaredMethod(PillComposeStaticOps.class, "animateFloatAsState", float.class, Object.class, float.class, String.class,
                Object.class, Object.class, int.class, int.class);
        ReflectMethod getValue = Reflect.declaredMethod(FakeState.class, "getValue");
        ReflectMethod graphicsLayer = includeGraphicsLayer
                ? Reflect.declaredMethod(PillComposeStaticOps.class, "graphicsLayer", Object.class, Object.class)
                : null;
        ReflectMethod graphicsLayerSetAlpha = includeGraphicsLayer
                ? Reflect.declaredMethod(FakeGraphicsLayerScope.class, "c", float.class)
                : null;

        ReflectConstructor targetCtor = null;
        for (ReflectConstructor ctor : Reflect.declaredConstructors(handlesClass)) {
            if (ctor.getParameterCount() == 42) {
                targetCtor = ctor;
                break;
            }
        }
        assertNotNull(targetCtor, "Expected 42-arg Handles constructor with graphicsLayer handles");

        Object handles = targetCtor.newInstance(
                "UNIT",
                start,
                end,
                null,
                null,
                null,
                "Modifier",
                new FakeBoxScopeInstance(),
                FakeBoxScope.class,
                FakeBoxWithConstraintsScope.class,
                lp1Align,
                mp1Align,
                mp1MatchParent,
                np1Align,
                np1MaxH,
                np1MaxW,
                "TopCenter",
                "Center",
                "BottomStart",
                "BottomEnd",
                padding,
                sizeWh,
                sizeSquare,
                "CircleShape",
                rounded,
                clip,
                drawBehind,
                clickable,
                clickableNoInd,
                combinedClickable,
                emitBox,
                null,
                null,
                null,
                null,
                null,
                animFloat,
                tween,
                "CubicEaseOut",
                getValue,
                graphicsLayer,
                graphicsLayerSetAlpha
        );

        ReflectMethod setHandles = Reflect.declaredMethod(LocketComposeBridge.class, "setHandlesForTest", handlesClass);
        setHandles.invoke(null, handles);

        ReflectMethod dispatchRunnable = Reflect.declaredMethod(LocketComposeBridge.class, "dispatchRunnable", Runnable.class, Object.class);
        ReflectMethod dispatchDrawScope = Reflect.declaredMethod(LocketComposeBridge.class, "dispatchDrawScope", Object.class, LocketComposeBridge.DrawCallback.class, handlesClass);
        ReflectMethod dispatchGlAlpha = Reflect.declaredMethod(LocketComposeBridge.class, "dispatchGraphicsLayerAlpha", Object.class, Object.class, handlesClass);

        Object adapter = ReflectProxy.newProxy(
                LocketComposeBridge.class.getClassLoader(),
                callbackAdapterClass,
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("wrapRunnable".equals(name)) {
                        Runnable action = (Runnable) args[0];
                        Object unit = args[1];
                        return (Callable<Object>) () -> dispatchRunnable.invoke(null, action, unit);
                    }
                    if ("wrapDraw".equals(name)) {
                        LocketComposeBridge.DrawCallback cb = (LocketComposeBridge.DrawCallback) args[0];
                        Object h = args[1];
                        return (Function<Object, Object>) scope -> {
                            try {
                                return dispatchDrawScope.invoke(null, scope, cb, h);
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        };
                    }
                    if ("wrapGraphicsLayerAlpha".equals(name)) {
                        Object floatState = args[0];
                        Object h = args[1];
                        harness.graphicsLayerStates.add(floatState);
                        return (Function<Object, Object>) scope -> {
                            try {
                                return dispatchGlAlpha.invoke(null, scope, floatState, h);
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        };
                    }
                    return null;
                }
        );
        ReflectMethod setAdapter = Reflect.declaredMethod(LocketComposeBridge.class, "setCallbackAdapterForTest", callbackAdapterClass);
        setAdapter.invoke(null, adapter);

        return harness;
    }

    private static final class PillComposeHarness {
        final List<String> emittedBoxes = new ArrayList<>();
        final List<Object> graphicsLayerStates = new ArrayList<>();
        final List<Function<Object, Object>> graphicsLayerLambdas = new ArrayList<>();
        final List<Boolean> buttonEnabledFlags = new ArrayList<>();
        final List<Callable<Object>> clickLambdas = new ArrayList<>();
        final List<Callable<Object>> longClickLambdas = new ArrayList<>();

        void resetCalls() {
            emittedBoxes.clear();
            graphicsLayerStates.clear();
            graphicsLayerLambdas.clear();
            buttonEnabledFlags.clear();
            clickLambdas.clear();
            longClickLambdas.clear();
        }
    }

    public interface FakeState {
        Object getValue();
    }

    public static final class CountingFloatState implements FakeState {
        final AtomicInteger readCount = new AtomicInteger();
        final float value;

        CountingFloatState(float value) {
            this.value = value;
        }

        @Override
        public Object getValue() {
            readCount.incrementAndGet();
            return value;
        }
    }

    public static final class FakeBooleanState implements FakeState {
        boolean value;

        FakeBooleanState(boolean value) {
            this.value = value;
        }

        @Override
        public Object getValue() {
            return value;
        }
    }

    public static final class FakeGraphicsLayerScope {
        float lastAlpha = -1f;

        public void c(float alpha) {
            this.lastAlpha = alpha;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeWl7 {
        public final String a;
        public final String b;
        public final String c;
        public final String d;
        public final long e;
        public final String g;
        public final String h;
        public final boolean i;
        public final boolean j;
        public final String n;

        FakeWl7(String uid, String authorUid, String thumbUrl, String caption, long dateSeconds,
                String senderName, boolean isOwn, boolean isVideo, String videoUrl) {
            this.a = uid;
            this.b = authorUid;
            this.c = thumbUrl;
            this.d = caption;
            this.e = dateSeconds;
            this.g = uid;
            this.h = senderName;
            this.i = isOwn;
            this.j = isVideo;
            this.n = videoUrl;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeAo7 {
        public final Object B0;
        public final Object G0;
        public final Object h1;

        FakeAo7(Object activeMoment, Object zoomFadeState, Object isZoomingState) {
            this.B0 = activeMoment;
            this.G0 = zoomFadeState;
            this.h1 = isZoomingState;
        }
    }

    public static final class FakeComposer {
        public void h0(int key) {
        }

        public void r(boolean endNode) {
        }
    }

    public interface FakeBoxScope {
        Object a(Object mod, Object alignment);
    }

    public static final class FakeBoxScopeInstance implements FakeBoxScope {
        @Override
        public Object a(Object mod, Object alignment) {
            return "mp1.align(" + mod + "," + alignment + ")";
        }

        public Object b(Object mod) {
            return "mp1.matchParentSize(" + mod + ")";
        }
    }

    public static final class FakeBoxWithConstraintsScope implements FakeBoxScope {
        private final float maxWidth;
        private final float maxHeight;

        FakeBoxWithConstraintsScope(float maxWidth, float maxHeight) {
            this.maxWidth = maxWidth;
            this.maxHeight = maxHeight;
        }

        @Override
        public Object a(Object mod, Object alignment) {
            return "np1.align(" + mod + "," + alignment + ")";
        }

        public float c() {
            return maxHeight;
        }

        public float d() {
            return maxWidth;
        }
    }

    @SuppressWarnings("unused")
    public static final class PillComposeStaticOps {
        static PillComposeHarness activeHarness;

        public static Object L(Object mod, float s, float t, float e, float b) {
            return "padding(" + mod + ")";
        }

        public static Object n(Object mod, float w, float h) {
            return "sizeWh(" + mod + ")";
        }

        public static Object m(Object mod, float s) {
            return "sizeSquare(" + mod + ")";
        }

        public static Object rounded(float radius) {
            return "Rounded(" + radius + ")";
        }

        public static Object clip(Object mod, Object shape) {
            return "clip(" + mod + ")";
        }

        public static Object drawBehind(Object mod, Object fn1) {
            return "drawBehind(" + mod + ")";
        }

        @SuppressWarnings("unchecked")
        public static Object graphicsLayer(Object mod, Object fn1) {
            if (activeHarness != null) {
                activeHarness.graphicsLayerLambdas.add((Function<Object, Object>) fn1);
            }
            return "graphicsLayer(" + mod + ")";
        }

        @SuppressWarnings("unchecked")
        public static Object clickable(
                Object mod, boolean enabled, String label, Object role, Object fn0, int mask
        ) {
            if (activeHarness != null) {
                activeHarness.buttonEnabledFlags.add(enabled);
                if (fn0 != null) {
                    activeHarness.clickLambdas.add((Callable<Object>) fn0);
                }
            }
            return "clickable(" + mod + "," + enabled + ")";
        }

        public static Object clickableNoInd(
                Object mod, Object interactionSource, Object indication, boolean enabled,
                String label, Object role, Object fn0
        ) {
            return "clickableNoInd(" + mod + ")";
        }

        @SuppressWarnings("unchecked")
        public static Object combinedClickable(
                Object mod, Object interactionSource, boolean enabled, String label,
                Object onLongClick, Object onDoubleClick, Object onClick, int mask
        ) {
            if (activeHarness != null) {
                activeHarness.buttonEnabledFlags.add(enabled);
                if (onClick != null) {
                    activeHarness.clickLambdas.add((Callable<Object>) onClick);
                }
                if (onLongClick != null) {
                    activeHarness.longClickLambdas.add((Callable<Object>) onLongClick);
                }
            }
            return "combinedClickable(" + mod + "," + enabled + ")";
        }

        public static void emitBox(Object mod, Object composer, int changed) {
            if (activeHarness != null) {
                activeHarness.emittedBoxes.add(String.valueOf(mod));
            }
        }

        public static Object tween(int durationMs, int delayMs, Object easing, int mask) {
            return "tween";
        }

        public static Object animateFloatAsState(
                float target, Object spec, float threshold, String label,
                Object listener, Object composer, int changed, int mask
        ) {
            return new CountingFloatState(target);
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeCaptureUi {
        public final boolean a; // review
        public final boolean d; // busy
        public final boolean m; // recording
        public final boolean n; // videoReview

        FakeCaptureUi(boolean review, boolean busy, boolean recording, boolean videoReview) {
            this.a = review;
            this.d = busy;
            this.m = recording;
            this.n = videoReview;
        }
    }

    @SuppressWarnings("unused")
    private interface FakeFn0 {
        void invoke();
    }

    @SuppressWarnings("unused")
    private static final class wm2 {
        public final boolean a;
        public final boolean f;

        wm2(boolean reviewScreen, boolean flashEnabled) {
            this.a = reviewScreen;
            this.f = flashEnabled;
        }
    }

    @SuppressWarnings("unused")
    private static final class bl2 {
        public final byte a;
        public final wm2 b;
        public final Object e;

        bl2(byte tag, wm2 uiState, Object callback) {
            this.a = tag;
            this.b = uiState;
            this.e = callback;
        }
    }

    @SuppressWarnings("unused")
    private static final class dc3 {
        public final int a;
        public final Object c;

        dc3(int key, Object lambda) {
            this.a = key;
            this.c = lambda;
        }
    }
}
