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
// Unit tests for LocketAlwaysOnFlash 3-state machine, rear torch, front brightness boost,
// lifecycle cleanup, hold-delay clamping, drawable lookup fallback, and reflection invocation.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.locket.LocketSettings;

class LocketAlwaysOnFlashTest {

    private LocketAlwaysOnFlash.StateMachine sm;
    private RecordingSink sink;

    private static final class RecordingSink implements LocketAlwaysOnFlash.HardwareSink {
        final List<Boolean> rearTorchCalls = new ArrayList<>();
        final List<Boolean> frontBoostCalls = new ArrayList<>();
        final AtomicInteger stockFlashToggleCalls = new AtomicInteger();
        boolean rearTorchAvailable = true;

        @Override
        public boolean setRearTorch(boolean enabled) {
            rearTorchCalls.add(enabled);
            return !enabled || rearTorchAvailable;
        }

        @Override
        public void setFrontBrightnessBoost(boolean enabled) {
            frontBoostCalls.add(enabled);
        }

        @Override
        public boolean invokeStockFlashToggle() {
            stockFlashToggleCalls.incrementAndGet();
            return true;
        }
    }

    public static final class FakeCameraXController {
        final AtomicBoolean lastTorch = new AtomicBoolean(false);
        final AtomicInteger calls = new AtomicInteger();

        public Object i(boolean enabled) {
            lastTorch.set(enabled);
            calls.incrementAndGet();
            return null;
        }
    }

    @BeforeEach
    void setUp() {
        sm = new LocketAlwaysOnFlash.StateMachine();
        sink = new RecordingSink();
    }

    @Test
    void holdDelayClampsTo200Through1000MsAndMatchesDefault350() {
        assertEquals(350, LocketAlwaysOnFlash.DEFAULT_HOLD_DELAY_MS);
        assertEquals(350, LocketSettings.TORCH_HOLD_DELAY_MS.defaultValue());
        assertEquals(200, LocketAlwaysOnFlash.clampHoldDelayMs(-100));
        assertEquals(200, LocketAlwaysOnFlash.clampHoldDelayMs(0));
        assertEquals(200, LocketAlwaysOnFlash.clampHoldDelayMs(199));
        assertEquals(200, LocketAlwaysOnFlash.clampHoldDelayMs(200));
        assertEquals(350, LocketAlwaysOnFlash.clampHoldDelayMs(350));
        assertEquals(750, LocketAlwaysOnFlash.clampHoldDelayMs(750));
        assertEquals(1000, LocketAlwaysOnFlash.clampHoldDelayMs(1000));
        assertEquals(1000, LocketAlwaysOnFlash.clampHoldDelayMs(1001));
        assertEquals(1000, LocketAlwaysOnFlash.clampHoldDelayMs(5000));
    }

    @Test
    void geometryConstantsAlignPixelForPixelOverStockFlashButton() {
        assertEquals(24f, LocketAlwaysOnFlash.PREVIEW_INSET_DP, 0.0001f);
        assertEquals(48f, LocketAlwaysOnFlash.TOUCH_TARGET_DP, 0.0001f);
        assertEquals(34f, LocketAlwaysOnFlash.BUTTON_DIAMETER_DP, 0.0001f);
        assertEquals(17f, LocketAlwaysOnFlash.TARGET_INSET_DP, 0.0001f);
        assertEquals(0xFFFFB800, LocketAlwaysOnFlash.COLOR_TORCH_CIRCLE);
        assertEquals(0xFF000000, LocketAlwaysOnFlash.COLOR_TORCH_BOLT);
    }

    @Test
    void shortTapWhenIdleTogglesStockFlashAndReflectsOffOnStates() {
        assertEquals(LocketAlwaysOnFlash.FlashState.OFF, sm.currentState(false));
        assertEquals(LocketAlwaysOnFlash.FlashState.ON, sm.currentState(true));
        assertFalse(sm.isTorchLatched());

        LocketAlwaysOnFlash.TapOutcome outcome = sm.onShortTap(true, sink);
        assertEquals(LocketAlwaysOnFlash.TapOutcome.STOCK_FLASH_TOGGLED, outcome);
        assertEquals(1, sink.stockFlashToggleCalls.get());
        assertTrue(sink.rearTorchCalls.isEmpty());
        assertTrue(sink.frontBoostCalls.isEmpty());
    }

    @Test
    void rearLongPressLatchesTorchAndSingleTapTurnsItOffWithoutTogglingStockFlash() {
        assertTrue(sm.onLongPress(true, false, true, false, true, sink));
        assertEquals(LocketAlwaysOnFlash.FlashState.TORCH, sm.currentState(false));
        assertEquals(LocketAlwaysOnFlash.FlashState.TORCH, sm.currentState(true));
        assertTrue(sm.isTorchLatched());
        assertTrue(sm.isRearTorchActive());
        assertFalse(sm.isFrontBoostActive());
        assertTrue(sm.shouldKeepTorchOnRebind(true, false, false));
        assertEquals(List.of(true), sink.rearTorchCalls);
        assertTrue(sink.frontBoostCalls.isEmpty());

        // Single tap dismisses TORCH without calling stock flash toggle.
        LocketAlwaysOnFlash.TapOutcome outcome = sm.onShortTap(true, sink);
        assertEquals(LocketAlwaysOnFlash.TapOutcome.TORCH_DISMISSED, outcome);
        assertFalse(sm.isTorchLatched());
        assertFalse(sm.shouldKeepTorchOnRebind(true, false, false));
        assertEquals(LocketAlwaysOnFlash.FlashState.OFF, sm.currentState(false));
        assertEquals(0, sink.stockFlashToggleCalls.get());
        assertEquals(List.of(true, false), sink.rearTorchCalls);
    }

    @Test
    void rearLongPressAgainUnlatchesTorch() {
        assertTrue(sm.onLongPress(true, false, true, false, true, sink));
        assertTrue(sm.isRearTorchActive());

        assertTrue(sm.onLongPress(true, false, true, false, true, sink));
        assertFalse(sm.isTorchLatched());
        assertEquals(List.of(true, false), sink.rearTorchCalls);
    }

    @Test
    void rearLongPressDoesNotFalselyLatchWhenControllerUnavailable() {
        sink.rearTorchAvailable = false;
        assertFalse(sm.onLongPress(true, false, true, false, true, sink));
        assertFalse(sm.isTorchLatched());
        assertEquals(LocketAlwaysOnFlash.FlashState.OFF, sm.currentState(false));
    }

    @Test
    void frontLongPressLatchesBrightnessBoostWhenEnabledAndIgnoresWhenDisabled() {
        // Front boost disabled -> long press does not latch.
        assertFalse(sm.onLongPress(true, true, false, false, true, sink));
        assertFalse(sm.isTorchLatched());
        assertTrue(sink.frontBoostCalls.isEmpty());
        assertTrue(sink.rearTorchCalls.isEmpty());

        // Front boost enabled -> latches 100% brightness, never touches rear LED, never keeps rear rebind.
        assertTrue(sm.onLongPress(true, true, true, false, true, sink));
        assertTrue(sm.isTorchLatched());
        assertTrue(sm.isFrontBoostActive());
        assertFalse(sm.isRearTorchActive());
        assertFalse(sm.shouldKeepTorchOnRebind(true, true, false));
        assertEquals(LocketAlwaysOnFlash.FlashState.TORCH, sm.currentState(false));
        assertEquals(List.of(true), sink.frontBoostCalls);
        assertTrue(sink.rearTorchCalls.isEmpty());

        // Single tap restores brightness without toggling stock flash.
        assertEquals(LocketAlwaysOnFlash.TapOutcome.TORCH_DISMISSED, sm.onShortTap(true, sink));
        assertFalse(sm.isTorchLatched());
        assertEquals(List.of(true, false), sink.frontBoostCalls);
        assertEquals(0, sink.stockFlashToggleCalls.get());
    }

    @Test
    void cameraFlipAlwaysClearsRearTorchAndFrontBrightnessBoost() {
        // Rear -> Front flip clears rear LED.
        assertTrue(sm.onLongPress(true, false, true, false, true, sink));
        sm.onEnvironmentUpdate(true, true, false, true, false, true, sink);
        assertFalse(sm.isTorchLatched());
        assertFalse(sm.isRearTorchActive());
        assertEquals(List.of(true, false), sink.rearTorchCalls);

        // Front -> Rear flip restores front brightness.
        assertTrue(sm.onLongPress(true, true, true, false, true, sink));
        sm.onEnvironmentUpdate(true, false, false, true, false, true, sink);
        assertFalse(sm.isTorchLatched());
        assertFalse(sm.isFrontBoostActive());
        assertEquals(List.of(true, false), sink.frontBoostCalls);
    }

    @Test
    void reviewScreenAlwaysTurnsOffTorchAndAutoOffControlsRearmOnReturn() {
        // autoOffAfterCapture = false: turns off on review, re-arms cleanly on return to live viewfinder.
        assertTrue(sm.onLongPress(true, false, true, false, true, sink));
        sm.onEnvironmentUpdate(true, false, true, true, false, true, sink);
        assertFalse(sm.isTorchLatched());
        assertTrue(sm.isSuspendedForReview());
        assertFalse(sm.shouldKeepTorchOnRebind(true, false, true));
        assertEquals(List.of(true, false), sink.rearTorchCalls);

        // Returning to live viewfinder re-arms rear LED.
        sm.onEnvironmentUpdate(true, false, false, true, false, true, sink);
        assertTrue(sm.isTorchLatched());
        assertTrue(sm.isRearTorchActive());
        assertFalse(sm.isSuspendedForReview());
        assertEquals(List.of(true, false, true), sink.rearTorchCalls);

        // autoOffAfterCapture = true: turns off permanently on review, stays off on return.
        sm.onEnvironmentUpdate(true, false, true, true, true, true, sink);
        assertFalse(sm.isTorchLatched());
        assertFalse(sm.isSuspendedForReview());
        assertEquals(List.of(true, false, true, false), sink.rearTorchCalls);

        sm.onEnvironmentUpdate(true, false, false, true, true, true, sink);
        assertFalse(sm.isTorchLatched());
        assertEquals(List.of(true, false, true, false), sink.rearTorchCalls);
    }

    @Test
    void frontBrightnessBoostTurnsOffOnReviewAndRestoresCleanly() {
        assertTrue(sm.onLongPress(true, true, true, false, true, sink));
        sm.onEnvironmentUpdate(true, true, true, true, false, true, sink);
        assertFalse(sm.isTorchLatched());
        assertFalse(sm.isFrontBoostActive());
        assertEquals(List.of(true, false), sink.frontBoostCalls);

        // Returning to front viewfinder re-arms brightness boost when autoOffAfterCapture is false.
        sm.onEnvironmentUpdate(true, true, false, true, false, true, sink);
        assertTrue(sm.isFrontBoostActive());
        assertEquals(List.of(true, false, true), sink.frontBoostCalls);

        // Disabling frontBoostSetting live immediately restores brightness.
        sm.onEnvironmentUpdate(true, true, false, true, false, false, sink);
        assertFalse(sm.isTorchLatched());
        assertEquals(List.of(true, false, true, false), sink.frontBoostCalls);
    }

    @Test
    void leavingViewfinderToHistoryOrPausingActivityOrMasterPauseAlwaysCleansUp() {
        // Leaving to History (!viewfinderVisible) clears rear LED completely.
        assertTrue(sm.onLongPress(true, false, true, false, true, sink));
        sm.onEnvironmentUpdate(true, false, false, false, false, true, sink);
        assertFalse(sm.isTorchLatched());
        assertFalse(sm.isSuspendedForReview());
        assertEquals(List.of(true, false), sink.rearTorchCalls);

        // Returning from History does NOT unexpectedly re-enable torch.
        sm.onEnvironmentUpdate(true, false, false, true, false, true, sink);
        assertFalse(sm.isTorchLatched());
        assertEquals(List.of(true, false), sink.rearTorchCalls);

        // onActivityPaused clears front brightness boost completely.
        assertTrue(sm.onLongPress(true, true, true, false, true, sink));
        sm.onActivityPaused(sink);
        assertFalse(sm.isTorchLatched());
        assertEquals(List.of(true, false), sink.frontBoostCalls);

        // Master Pause / feature disabled clears rear torch completely.
        assertTrue(sm.onLongPress(true, false, true, false, true, sink));
        sm.onEnvironmentUpdate(false, false, false, true, false, true, sink);
        assertFalse(sm.isTorchLatched());
        assertEquals(List.of(true, false, true, false), sink.rearTorchCalls);
    }

    @Test
    void sanitizeSavedBrightnessPreservesValidAndRejectsBoostedOrInvalid() {
        assertEquals(0.45f, LocketAlwaysOnFlash.sanitizeSavedBrightness(0.45f), 0.0001f);
        assertEquals(0.0f, LocketAlwaysOnFlash.sanitizeSavedBrightness(0.0f), 0.0001f);
        assertEquals(-1.0f, LocketAlwaysOnFlash.sanitizeSavedBrightness(-1.0f), 0.0001f);
        assertEquals(-1.0f, LocketAlwaysOnFlash.sanitizeSavedBrightness(1.0f), 0.0001f);
        assertEquals(-1.0f, LocketAlwaysOnFlash.sanitizeSavedBrightness(0.995f), 0.0001f);
        assertEquals(-1.0f, LocketAlwaysOnFlash.sanitizeSavedBrightness(Float.NaN), 0.0001f);
    }

    @Test
    void drawableLookupUsesHostPackageFirstThenStockFallback() {
        LocketAlwaysOnFlash.ResourceIdentifierLookup cloneLookup = (name, type, pkg) -> {
            assertEquals("ic_flash_small", name);
            assertEquals("drawable", type);
            if ("com.locket.Locket.morphe".equals(pkg)) {
                return 0x7f07016f;
            }
            return 0;
        };
        assertEquals(0x7f07016f,
                LocketAlwaysOnFlash.resolveFlashDrawableResId(cloneLookup, "com.locket.Locket.morphe"));

        LocketAlwaysOnFlash.ResourceIdentifierLookup fallbackLookup = (name, type, pkg) ->
                "com.locket.Locket".equals(pkg) ? 0x7f07016f : 0;
        assertEquals(0x7f07016f,
                LocketAlwaysOnFlash.resolveFlashDrawableResId(fallbackLookup, "com.locket.Locket.clone"));

        assertEquals(0, LocketAlwaysOnFlash.resolveFlashDrawableResId((n, t, p) -> 0, "com.example"));
    }

    @Test
    void cameraXControllerReflectionInvokesObfuscatedEnableTorchMethod() {
        FakeCameraXController controller = new FakeCameraXController();
        assertTrue(LocketAlwaysOnFlash.invokeEnableTorch(controller, true));
        assertTrue(controller.lastTorch.get());
        assertTrue(LocketAlwaysOnFlash.invokeEnableTorch(controller, false));
        assertFalse(controller.lastTorch.get());
        assertEquals(2, controller.calls.get());
        assertFalse(LocketAlwaysOnFlash.invokeEnableTorch(null, true));
    }
}
