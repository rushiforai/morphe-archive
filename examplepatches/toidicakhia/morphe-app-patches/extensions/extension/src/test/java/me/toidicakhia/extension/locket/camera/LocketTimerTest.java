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
// Tests for Locket camera self-timer shutter interception, countdown timing, and HUD geometry.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class LocketTimerTest {

    interface FakeFunction1 {
        Object invoke(Object arg);
    }

    private static final class FakeWrappedFunction1 implements FakeFunction1 {
        final FakeFunction1 delegate;
        final boolean isVideoShutter;
        volatile WeakReference<Object> captureUiRef;

        FakeWrappedFunction1(FakeFunction1 delegate, boolean isVideoShutter, Object captureUi) {
            this.delegate = delegate;
            this.isVideoShutter = isVideoShutter;
            this.captureUiRef = new WeakReference<>(captureUi);
        }

        @Override
        public Object invoke(Object arg) {
            return LocketTimer.handleShutterInvocation(
                    isVideoShutter,
                    captureUiRef.get(),
                    arg,
                    () -> delegate.invoke(arg));
        }
    }

    private static final LocketTimer.ShutterAdapter TEST_ADAPTER = new LocketTimer.ShutterAdapter() {
        @Override
        public Object wrap(Object rawShutter, boolean isVideoShutter, Object captureUi) {
            if (!(rawShutter instanceof FakeFunction1)) {
                return rawShutter;
            }
            return new FakeWrappedFunction1((FakeFunction1) rawShutter, isVideoShutter, captureUi);
        }

        @Override
        public boolean isWrapped(Object candidate) {
            return candidate instanceof FakeWrappedFunction1;
        }

        @Override
        public void updateCaptureUi(Object wrapped, Object captureUi) {
            if (wrapped instanceof FakeWrappedFunction1) {
                ((FakeWrappedFunction1) wrapped).captureUiRef = new WeakReference<>(captureUi);
            }
        }
    };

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

    private enum FakeTrigger {
        SOFTWARE_TAP,
        SOFTWARE_LONG_PRESS
    }

    @AfterEach
    void tearDown() {
        LocketTimer.setShutterAdapterForTest(null);
    }

    @Test
    void countdownSessionCanStartBeCancelledAndRestarted() {
        LocketTimer.CountdownSession session = new LocketTimer.CountdownSession();
        assertFalse(session.isRunning());
        assertTrue(session.start());
        assertTrue(session.isRunning());
        assertFalse(session.start(), "Duplicate start while running must be ignored");

        assertTrue(session.shouldUpdateDisplayedSeconds(3));
        assertFalse(session.shouldUpdateDisplayedSeconds(3), "Same second should not re-announce");
        assertTrue(session.shouldUpdateDisplayedSeconds(2));

        assertTrue(session.cancel());
        assertFalse(session.isRunning());
        assertTrue(session.isCancelled());
        assertFalse(session.cancel(), "Second cancel when idle returns false");

        assertTrue(session.start(), "Restart after cancel succeeds");
        assertTrue(session.shouldUpdateDisplayedSeconds(3));
        session.complete();
        assertFalse(session.isRunning());
    }

    @Test
    void shutterInterceptionGateHandlesPhotoVideoReviewRecordingAndLongPress() {
        // Photo shutter tap when timer armed -> intercept
        assertTrue(LocketTimer.shouldInterceptShutter(true, 3, false, false, false, false, true));
        // Video shutter tap when timer armed -> intercept
        assertTrue(LocketTimer.shouldInterceptShutter(true, 5, false, true, false, false, true));
        // Video hold-to-record long press -> never intercept
        assertFalse(LocketTimer.shouldInterceptShutter(true, 5, false, true, false, true, true));
        // Timer off / zero seconds / already running / blocked (review/busy/recording) / no activity -> pass through
        assertFalse(LocketTimer.shouldInterceptShutter(false, 3, false, false, false, false, true));
        assertFalse(LocketTimer.shouldInterceptShutter(true, 0, false, false, false, false, true));
        assertFalse(LocketTimer.shouldInterceptShutter(true, 3, true, false, false, false, true));
        assertFalse(LocketTimer.shouldInterceptShutter(true, 3, false, false, true, false, true));
        assertFalse(LocketTimer.shouldInterceptShutter(true, 3, false, true, true, false, true));
        assertFalse(LocketTimer.shouldInterceptShutter(true, 3, false, false, false, false, false));
    }

    @Test
    void captureBlockedDelegatesToViewfinderDrawerAndDetectsLongPressTrigger() {
        LocketCameraControls.setControlsVisible(true);
        assertFalse(LocketTimer.isCaptureBlocked(null));
        assertFalse(LocketTimer.isCaptureBlocked(new FakeCaptureUi(false, false, false, false)));
        assertTrue(LocketTimer.isCaptureBlocked(new FakeCaptureUi(true, false, false, false)));
        assertTrue(LocketTimer.isCaptureBlocked(new FakeCaptureUi(false, true, false, false)));
        assertTrue(LocketTimer.isCaptureBlocked(new FakeCaptureUi(false, false, true, false)));
        assertTrue(LocketTimer.isCaptureBlocked(new FakeCaptureUi(false, false, false, true)));

        assertFalse(LocketTimer.isLongPressTrigger(null));
        assertFalse(LocketTimer.isLongPressTrigger(FakeTrigger.SOFTWARE_TAP));
        assertTrue(LocketTimer.isLongPressTrigger(FakeTrigger.SOFTWARE_LONG_PRESS));
    }

    @Test
    void shutterWrapperPreservesComposeReferenceStabilityWeakCacheAndForwardsWhenIdle() {
        LocketTimer.setShutterAdapterForTest(TEST_ADAPTER);
        assertNull(LocketTimer.wrapPhotoShutter(null, null));
        assertNull(LocketTimer.wrapVideoShutter(null, null));

        AtomicReference<Object> seenArg = new AtomicReference<>();
        FakeFunction1 rawPhoto = arg -> {
            seenArg.set(arg);
            return "OK";
        };
        FakeCaptureUi ui1 = new FakeCaptureUi(false, false, false, false);
        FakeCaptureUi ui2 = new FakeCaptureUi(false, false, true, false);

        Object wrapped1 = LocketTimer.wrapPhotoShutter(ui1, rawPhoto);
        Object wrapped2 = LocketTimer.wrapPhotoShutter(ui2, rawPhoto);
        Object wrappedSelf = LocketTimer.wrapPhotoShutter(ui2, wrapped1);
        assertSame(wrapped1, wrapped2, "Same raw lambda must reuse cached wrapper for Compose skip-equality");
        assertSame(wrapped1, wrappedSelf, "Wrapping an already-wrapped callback must be idempotent");
        assertTrue(wrapped1 instanceof FakeWrappedFunction1);
        assertSame(ui2, ((FakeWrappedFunction1) wrapped1).captureUiRef.get());
        assertNotSame(wrapped1, rawPhoto);

        // When timer is off (default), invoking wrapper forwards directly to delegate.
        Object result = ((FakeFunction1) wrapped1).invoke(FakeTrigger.SOFTWARE_TAP);
        assertEquals("OK", result);
        assertEquals(FakeTrigger.SOFTWARE_TAP, seenArg.get());

        // Cache values must be WeakReferences so wrapper->delegate->key never pins raw lambdas in memory.
        try {
            ReflectField photoCacheField = Reflect.declaredField(LocketTimer.class, "PHOTO_WRAPPERS");
            Map<?, ?> photoCache = (Map<?, ?>) photoCacheField.get(null);
            Object entry = photoCache.get(rawPhoto);
            assertTrue(entry instanceof WeakReference,
                    "PHOTO_WRAPPERS must store WeakReference values to prevent WeakHashMap value-holds-key leak");
            assertSame(wrapped1, ((WeakReference<?>) entry).get());
        } catch (Throwable e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void countdownHudCentersInViewfinderClearsModeSwitcherAndAlignsOnCoverScreens() {
        // Screen 1080x2400 @ 3x density, viewfinder y=[450..1530] (height 1080px = 360dp, center 990)
        int centerY = LocketTimer.computeCountdownCenterY(2400, 0, true, 450, 1530);
        assertEquals(540, LocketTimer.computeCountdownCenterX(1080, 0, true, 0, 1080));
        assertEquals(990, centerY);

        // Null/absent preview falls back to upper-middle (42% of decor height), never bottom edge
        assertEquals(540, LocketTimer.computeCountdownCenterX(1080, 0, false, 0, 0));
        assertEquals(Math.round(2400 * 0.42f), LocketTimer.computeCountdownCenterY(2400, 0, false, 0, 0));

        // 132dp dial = 396px, 48dp cancel touch = 144px, 14dp gap = 42px, 60dp top = 180px, 68dp bottom = 204px
        int dialTop = LocketTimer.computeDialTopY(
                2400, 0, centerY, 396, true, 450, 1530, 180, 204, 144, 42);
        int dialBottom = dialTop + 396;
        int cancelTop = LocketTimer.computeCancelPillTopY(2400, dialBottom, 144, 48, 42);
        int cancelBottom = cancelTop + 144;

        assertTrue(dialTop >= 450 + 180, "Dial must clear top viewfinder chrome");
        assertEquals(dialBottom + 42, cancelTop, "Cancel pill anchors directly below countdown dial");
        assertTrue(cancelBottom <= 1530 - 204,
                "Cancel pill bottom (" + cancelBottom + ") must clear bottom-center Photo/Video switcher ("
                        + (1530 - 204) + ")");

        // Left-aligned Z Flip cover screen: decor=720px, preview x=[0..540] (centerX=270, NOT 360)
        int coverCenterX = LocketTimer.computeCountdownCenterX(720, 0, true, 0, 540);
        assertEquals(270, coverCenterX);
        int coverDialLeft = LocketTimer.computeCenteredLeftX(720, coverCenterX, 264);
        int coverCancelLeft = LocketTimer.computeCenteredLeftX(720, coverCenterX, 180);
        assertEquals(coverCenterX, coverDialLeft + 132, "Dial centers on cover viewfinder X");
        assertEquals(coverCenterX, coverCancelLeft + 90, "Cancel pill centers on cover viewfinder X, clear of right rail");

        // Compact cover screen gracefully clamps cancel pill inside decor bounds
        int compactCancelTop = LocketTimer.computeCancelPillTopY(750, 620, 144, 48, 42);
        assertEquals(750 - 144 - 48, compactCancelTop);
    }

    @Test
    void countdownDigitFontScaleIsCappedInsideFixedRing() {
        float d = 3f;
        assertEquals(64f * d, LocketTimer.computeCountdownTextSizePx(3, d, 1.0f), 0.01f);
        assertEquals(54f * d, LocketTimer.computeCountdownTextSizePx(10, d, 1.0f), 0.01f);
        // Accessibility font_scale=1.5 or 2.0 caps at 1.15x so "10" never overflows the 118dp ring
        assertEquals(54f * d * 1.15f, LocketTimer.computeCountdownTextSizePx(10, d, 1.5f), 0.01f);
        assertEquals(54f * d * 1.15f, LocketTimer.computeCountdownTextSizePx(10, d, 2.0f), 0.01f);
        assertEquals(64f * d * 1.15f, LocketTimer.computeCountdownTextSizePx(5, d, 1.8f), 0.01f);
        // Sub-1.0 font scale never shrinks below 1.0x base legibility
        assertEquals(64f * d, LocketTimer.computeCountdownTextSizePx(5, d, 0.85f), 0.01f);
    }

    @Test
    void nextTickDelayAlignsToExactSecondBoundaries() {
        assertEquals(0L, LocketTimer.computeNextTickDelayMs(0L));
        assertEquals(0L, LocketTimer.computeNextTickDelayMs(-50L));
        assertEquals(1000L, LocketTimer.computeNextTickDelayMs(3000L));
        assertEquals(250L, LocketTimer.computeNextTickDelayMs(2250L));
        assertEquals(999L, LocketTimer.computeNextTickDelayMs(999L));
        assertEquals(1L, LocketTimer.computeNextTickDelayMs(1L));
    }

    @Test
    void activeTimerBadgeContrastPassesWcagAaOverWhiteAndBlack() {
        int scrimOnWhite = LocketUiKit.compositeOver(
                LocketViewfinderDrawer.COLOR_DRAWER_BG_EXPANDED, 0xFFFFFF);
        double ratioOnWhite = LocketUiKit.contrastRatio(
                LocketViewfinderDrawer.COLOR_BTN_ICON_ON, scrimOnWhite);
        assertTrue(ratioOnWhite >= 4.5d,
                "Active timer badge gold text must meet WCAG AA >= 4.5:1 even over white, got " + ratioOnWhite);

        int scrimOnBlack = LocketUiKit.compositeOver(
                LocketViewfinderDrawer.COLOR_DRAWER_BG_EXPANDED, 0x000000);
        double ratioOnBlack = LocketUiKit.contrastRatio(
                LocketViewfinderDrawer.COLOR_BTN_ICON_ON, scrimOnBlack);
        assertTrue(ratioOnBlack >= 4.5d,
                "Active timer badge gold text must meet WCAG AA >= 4.5:1 over dark scene, got " + ratioOnBlack);
    }
}
