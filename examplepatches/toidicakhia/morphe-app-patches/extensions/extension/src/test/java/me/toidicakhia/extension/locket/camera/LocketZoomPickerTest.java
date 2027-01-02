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
// Unit tests for LocketZoomPicker zoom stepping across logical and standalone ultrawide profiles.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class LocketZoomPickerTest {

    public static final class FakeZoomState {
        public final float a;
        public final float b;
        public final float c;

        FakeZoomState(float min, float max, float ratio) {
            this.a = min;
            this.b = max;
            this.c = ratio;
        }
    }

    public static final class FakeFunction0 {
        final AtomicInteger calls = new AtomicInteger();

        public Object invoke() {
            calls.incrementAndGet();
            return null;
        }
    }

    public static final class FakeCaptureUi {
        @SuppressWarnings("unused") public final boolean j;

        FakeCaptureUi(boolean sendReady) {
            this.j = sendReady;
        }
    }

    @Test
    void zoomStaysEnabledDuringRecordingOnlyWhenPatchAndSettingAllow() {
        assertTrue(LocketZoomPicker.shouldEnableNativeZoom(true, false, false, false, false));
        assertFalse(LocketZoomPicker.shouldEnableNativeZoom(false, false, true, true, false));
        assertFalse(LocketZoomPicker.shouldEnableNativeZoom(false, true, false, true, false));
        assertFalse(LocketZoomPicker.shouldEnableNativeZoom(false, true, true, false, false));
        assertFalse(LocketZoomPicker.shouldEnableNativeZoom(false, true, true, true, true));
        assertTrue(LocketZoomPicker.shouldEnableNativeZoom(false, true, true, true, false));
    }

    public static final class FakeRecordingCaptureUi {
        @SuppressWarnings("unused") public final boolean a;
        @SuppressWarnings("unused") public final boolean d;
        @SuppressWarnings("unused") public final boolean e;
        @SuppressWarnings("unused") public final boolean m;
        @SuppressWarnings("unused") public final boolean n;
        @SuppressWarnings("unused") public final boolean j;

        FakeRecordingCaptureUi(boolean review, boolean busy, boolean recording, boolean videoReview) {
            this(review, busy, false, recording, videoReview);
        }

        FakeRecordingCaptureUi(boolean review, boolean busy, boolean sendState, boolean recording,
                boolean videoReview) {
            this.a = review;
            this.d = busy;
            this.e = sendState;
            this.m = recording;
            this.n = videoReview;
            this.j = false;
        }
    }

    @Test
    void captureSnapshotTracksRecordingFlagsFromCaptureUi() {
        LocketSettings.markZoomWhileRecordingPatchApplied();
        try {
            LocketZoomPicker.shouldShowNativeZoomButton(true, new FakeRecordingCaptureUi(false, false, true, false));
            assertTrue(LocketZoomPicker.resolveNativeEnabled(false));
            LocketZoomPicker.shouldShowNativeZoomButton(true, new FakeRecordingCaptureUi(false, true, true, false));
            assertFalse(LocketZoomPicker.resolveNativeEnabled(false));
            // Locket 2.6.2 recording is wm2.m; wm2.e is send-state and must not light up the zoom chip.
            LocketZoomPicker.shouldShowNativeZoomButton(true,
                    new FakeRecordingCaptureUi(false, false, true, false, false));
            assertFalse(LocketZoomPicker.resolveNativeEnabled(false));
            LocketZoomPicker.shouldShowNativeZoomButton(true,
                    new FakeRecordingCaptureUi(false, false, false, true, false));
            assertTrue(LocketZoomPicker.resolveNativeEnabled(false));
            assertTrue(LocketZoomPicker.resolveNativeEnabled(true));
        } finally {
            LocketSettings.unmarkApplied("zoomWhileRecording");
        }
    }

    @AfterEach
    void tearDown() {
        LocketZoomPicker.resetStateForTest();
        LocketCameraControls.captureUltrawideState(false, false);
        LocketCameraControls.captureZoomToggleCallback(null);
    }

    @Test
    void logicalUltrawide05xCyclesThroughAllStops() {
        float[] stops = {0.5f, 1.0f, 2.0f, 3.0f};
        assertEquals(1.0f, LocketZoomPicker.nextRatio(0.5f, 0.5f, 8.0f, stops), 0.001f);
        assertEquals(2.0f, LocketZoomPicker.nextRatio(1.0f, 0.5f, 8.0f, stops), 0.001f);
        assertEquals(3.0f, LocketZoomPicker.nextRatio(2.0f, 0.5f, 8.0f, stops), 0.001f);
        assertEquals(0.5f, LocketZoomPicker.nextRatio(3.0f, 0.5f, 8.0f, stops), 0.001f);
    }

    @Test
    void logicalUltrawide06xClamps05StopInsteadOfSkipping() {
        float[] stops = {0.5f, 1.0f, 2.0f, 3.0f};
        // Current 1.0x -> 2.0x -> 3.0x -> wraps to 0.6x (clamped from 0.5x) -> 1.0x
        assertEquals(2.0f, LocketZoomPicker.nextRatio(1.0f, 0.6f, 8.0f, stops), 0.001f);
        assertEquals(3.0f, LocketZoomPicker.nextRatio(2.0f, 0.6f, 8.0f, stops), 0.001f);
        assertEquals(0.6f, LocketZoomPicker.nextRatio(3.0f, 0.6f, 8.0f, stops), 0.001f);
        assertEquals(1.0f, LocketZoomPicker.nextRatio(0.6f, 0.6f, 8.0f, stops), 0.001f);

        // Multiple sub-minZoom stops clamp to 0.6x and deduplicate cleanly.
        float[] dupStops = {0.5f, 0.55f, 0.6f, 1.0f, 2.0f};
        assertEquals(0.6f, LocketZoomPicker.nextRatio(2.0f, 0.6f, 8.0f, dupStops), 0.001f);
        assertEquals(1.0f, LocketZoomPicker.nextRatio(0.6f, 0.6f, 8.0f, dupStops), 0.001f);
    }

    @Test
    void standaloneUltrawideStepsIntoAndOutOf05xLens() {
        float[] stops = {0.5f, 1.0f, 2.0f, 3.0f};
        // On main lens (min=1.0, standaloneUltrawide=true, ultrawideBound=false), wrapping from 3.0x enters 0.5x lens
        LocketZoomPicker.ZoomStep wrapToUw =
                LocketZoomPicker.nextStep(3.0f, 1.0f, 8.0f, true, false, stops);
        assertNotNull(wrapToUw);
        assertTrue(wrapToUw.useUltrawideLens);
        assertEquals(0.5f, wrapToUw.displayRatio, 0.001f);

        // On main lens at 1.0x, next step is 2.0x on main lens
        LocketZoomPicker.ZoomStep to2x =
                LocketZoomPicker.nextStep(1.0f, 1.0f, 8.0f, true, false, stops);
        assertNotNull(to2x);
        assertFalse(to2x.useUltrawideLens);
        assertEquals(2.0f, to2x.targetRatio, 0.001f);

        // While on 0.5x standalone lens (ultrawideBound=true), next tap exits ultrawide to 1.0x
        LocketZoomPicker.ZoomStep exitUw =
                LocketZoomPicker.nextStep(1.0f, 1.0f, 2.0f, true, true, stops);
        assertNotNull(exitUw);
        assertFalse(exitUw.useUltrawideLens);
        assertEquals(1.0f, exitUw.targetRatio, 0.001f);
        assertEquals(1.0f, exitUw.displayRatio, 0.001f);

        // Custom stops without 1.0x exit ultrawide to first >= 1.0x stop
        float[] customStops = {0.5f, 1.5f, 3.0f};
        LocketZoomPicker.ZoomStep exitCustom =
                LocketZoomPicker.nextStep(1.0f, 1.0f, 2.0f, true, true, customStops);
        assertNotNull(exitCustom);
        assertFalse(exitCustom.useUltrawideLens);
        assertEquals(1.5f, exitCustom.targetRatio, 0.001f);

        // Stops without any sub-1.0x entry do not enter standalone ultrawide from main lens
        float[] noUwStops = {1.0f, 2.0f, 3.0f};
        LocketZoomPicker.ZoomStep wrapNoUw =
                LocketZoomPicker.nextStep(3.0f, 1.0f, 8.0f, true, false, noUwStops);
        assertNotNull(wrapNoUw);
        assertFalse(wrapNoUw.useUltrawideLens);
        assertEquals(1.0f, wrapNoUw.targetRatio, 0.001f);
    }

    @Test
    void singleLensWithoutUltrawideSkipsSub1xStopsCleanly() {
        float[] stops = {0.5f, 1.0f, 2.0f, 3.0f};
        assertEquals(1.0f, LocketZoomPicker.nextRatio(3.0f, 1.0f, 5.0f, stops), 0.001f);
        assertEquals(2.0f, LocketZoomPicker.nextRatio(1.0f, 1.0f, 5.0f, stops), 0.001f);
        LocketZoomPicker.ZoomStep step =
                LocketZoomPicker.nextStep(3.0f, 1.0f, 5.0f, false, false, stops);
        assertNotNull(step);
        assertFalse(step.useUltrawideLens);
        assertEquals(1.0f, step.targetRatio, 0.001f);
    }

    @Test
    void cameraControlsCapturesUltrawideStateAndInvokesToggleCallback() {
        LocketCameraControls.captureUltrawideState(Boolean.TRUE, false);
        assertTrue(LocketCameraControls.isStandaloneUltrawide());
        assertFalse(LocketCameraControls.isUltrawideBound());

        // Null standalone Boolean preserves last known probe state while updating ultrawideBound.
        LocketCameraControls.captureUltrawideState((Boolean) null, true);
        assertTrue(LocketCameraControls.isStandaloneUltrawide());
        assertTrue(LocketCameraControls.isUltrawideBound());

        LocketCameraControls.captureUltrawideState(Boolean.FALSE, false);
        assertFalse(LocketCameraControls.isStandaloneUltrawide());
        assertFalse(LocketCameraControls.isUltrawideBound());

        FakeFunction0 callback = new FakeFunction0();
        LocketCameraControls.captureZoomToggleCallback(callback);
        assertTrue(LocketCameraControls.invokeStockZoomToggle());
        assertEquals(1, callback.calls.get());

        LocketCameraControls.captureZoomToggleCallback(null);
        assertFalse(LocketCameraControls.invokeStockZoomToggle());

        LocketCameraControls.captureZoomFallback(new FakeZoomState(0.6f, 8.0f, 1.0f));
        assertEquals(0.6f, LocketCameraControls.zoomMinRatio(), 0.001f);
        assertEquals(8.0f, LocketCameraControls.zoomMaxRatio(), 0.001f);
        assertEquals(1.0f, LocketCameraControls.zoomRatio(), 0.001f);

        // Non-finite values must not overwrite valid zoom fallback state
        LocketCameraControls.captureZoomFallback(
                new FakeZoomState(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY));
        LocketCameraControls.captureZoomFallback(
                new FakeZoomState(Float.NEGATIVE_INFINITY, Float.NaN, Float.NEGATIVE_INFINITY));
        assertEquals(0.6f, LocketCameraControls.zoomMinRatio(), 0.001f);
        assertEquals(8.0f, LocketCameraControls.zoomMaxRatio(), 0.001f);
        assertEquals(1.0f, LocketCameraControls.zoomRatio(), 0.001f);

        assertNull(LocketCameraControls.findPreviewHost(null));
    }

    @Test
    void unsortedCustomStopsSortDefensivelyWithoutMutatingInput() {
        float[] descending = {3.0f, 2.0f, 1.0f};
        assertEquals(2.0f, LocketZoomPicker.nextRatio(1.0f, 1.0f, 8.0f, descending), 0.001f);
        assertEquals(3.0f, LocketZoomPicker.nextRatio(2.0f, 1.0f, 8.0f, descending), 0.001f);
        assertEquals(1.0f, LocketZoomPicker.nextRatio(3.0f, 1.0f, 8.0f, descending), 0.001f);
        assertArrayEquals(new float[]{3.0f, 2.0f, 1.0f}, descending);

        float[] scrambled = {2.0f, 0.5f, 1.0f};
        assertEquals(1.0f, LocketZoomPicker.nextRatio(0.5f, 0.5f, 8.0f, scrambled), 0.001f);
        assertEquals(2.0f, LocketZoomPicker.nextRatio(1.0f, 0.5f, 8.0f, scrambled), 0.001f);
        assertEquals(0.5f, LocketZoomPicker.nextRatio(2.0f, 0.5f, 8.0f, scrambled), 0.001f);
        assertArrayEquals(new float[]{2.0f, 0.5f, 1.0f}, scrambled);

        // Standalone ultrawide with unsorted stops exits ultrawide to smallest >= 1.0x stop (1.0x)
        LocketZoomPicker.ZoomStep exitStep =
                LocketZoomPicker.nextStep(0.5f, 1.0f, 8.0f, true, true, scrambled);
        assertNotNull(exitStep);
        assertFalse(exitStep.useUltrawideLens);
        assertEquals(1.0f, exitStep.targetRatio, 0.001f);

        // Wrapping from 2.0x on main lens enters standalone ultrawide (0.5x)
        LocketZoomPicker.ZoomStep enterUw =
                LocketZoomPicker.nextStep(2.0f, 1.0f, 8.0f, true, false, scrambled);
        assertNotNull(enterUw);
        assertTrue(enterUw.useUltrawideLens);
        assertEquals(0.5f, enterUw.displayRatio, 0.001f);
    }

    @Test
    void formatRatioFormatsWholeAndFractionalZoomCleanly() {
        assertEquals("0.5x", LocketZoomPicker.formatRatio(0.5f));
        assertEquals("0.6x", LocketZoomPicker.formatRatio(0.6f));
        assertEquals("1x", LocketZoomPicker.formatRatio(1.0f));
        assertEquals("2x", LocketZoomPicker.formatRatio(2.0f));
        assertEquals("3x", LocketZoomPicker.formatRatio(3.0f));

        assertEquals("0.5", LocketZoomPicker.formatRatioNumber(0.5f));
        assertEquals("1", LocketZoomPicker.formatRatioNumber(1.0f));
        assertEquals("2", LocketZoomPicker.formatRatioNumber(2.0f));
        assertEquals("3", LocketZoomPicker.formatRatioNumber(3.0f));
    }

    @Test
    void defaultTapStopsAndSettingsDefaultMatchExtendedCycle() {
        float[] expected = {0.5f, 1.0f, 2.0f, 3.0f};
        assertArrayEquals(expected, LocketZoomPicker.OPTIONS, 0.0001f);
        assertArrayEquals(expected, LocketZoomPicker.tapStops(), 0.0001f);
        assertEquals("0.5,1,2,3", LocketSettings.ZOOM_TAP_STOPS.defaultValue());
        assertEquals(Arrays.asList(0.5f, 1.0f, 2.0f, 3.0f), LocketSettings.getZoomTapStopsList());
    }

    @Test
    void nativeZoomButtonVisibilityModeStateAndClickWrapperFollowStockContract() throws Exception {
        // Visibility widens single-lens devices (!sendReady) and hides during sendReady review
        int tickBefore = LocketComposeBridge.observeCameraTick();
        assertTrue(LocketZoomPicker.shouldShowNativeZoomButton(false, new FakeCaptureUi(false)));
        assertFalse(LocketZoomPicker.shouldShowNativeZoomButton(true, new FakeCaptureUi(true)));
        assertTrue(LocketZoomPicker.shouldShowNativeZoomButton(false, null));

        // Icon mode forced off when active so native Lhb2;.a renders numeric "1x"/"2x" text
        assertFalse(LocketZoomPicker.resolveNativeIconMode(true));
        assertFalse(LocketZoomPicker.resolveNativeIconMode(false));

        // State resolver keeps raw object when ratio already matches, or builds updated copy when standalone UW bound
        FakeZoomState stock = new FakeZoomState(1.0f, 8.0f, 1.0f);
        assertSame(stock, LocketZoomPicker.resolveNativeZoomState(stock));
        LocketCameraControls.captureUltrawideState(Boolean.TRUE, true);
        Object uwResolved = LocketZoomPicker.resolveNativeZoomState(stock);
        assertNotSame(stock, uwResolved);
        assertTrue(uwResolved instanceof FakeZoomState);
        assertEquals(0.5f, ((FakeZoomState) uwResolved).c, 0.001f);

        // Click wrapper caches per raw lambda with WeakReference values (no value-holds-key leak)
        LocketZoomPicker.setClickAdapterForTest(new LocketZoomPicker.ClickAdapter() {
            @Override
            public Object wrap(Object rawOnClick) {
                return new FakeFunction0();
            }

            @Override
            public boolean isWrapped(Object candidate) {
                return candidate instanceof FakeFunction0;
            }
        });
        Object rawClick = new Object();
        Object wrapped1 = LocketZoomPicker.wrapNativeZoomClick(rawClick, stock);
        Object wrapped2 = LocketZoomPicker.wrapNativeZoomClick(rawClick, stock);
        assertSame(wrapped1, wrapped2, "Same raw click lambda must reuse cached wrapper");
        assertSame(wrapped1, LocketZoomPicker.wrapNativeZoomClick(wrapped1, stock));

        ReflectField cacheField = Reflect.declaredField(LocketZoomPicker.class, "CLICK_WRAPPERS");
        Map<?, ?> cache = (Map<?, ?>) cacheField.get(null);
        assertTrue(cache.get(rawClick) instanceof WeakReference);

        // refresh() advances Compose camera tick directly with zero polling
        LocketZoomPicker.refresh();
        assertEquals(tickBefore + 1, LocketComposeBridge.observeCameraTick());
    }
}
