package dev.mozkey.bridge;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/** Unit tests for docked vs. floating keyboard classification (GitHub Issue #3). */
@RunWith(RobolectricTestRunner.class)
public class FloatingStateTest {
    @Test public void dockedInsetsClassification() {
        // Vivo real-device measurements: wrapper 0..2624, docked one-handed keyboardTop 1448.
        assertTrue(SegmentStrip.isDockedInsets(1448, 0, 2624));
        // Issue #3 Galaxy fold measurements: wrapper 0..1972, docked keyboardTop 1198.
        assertTrue(SegmentStrip.isDockedInsets(1198, 0, 1972));
        // Keyboard hidden or floating: contentTopInsets at wrapper bottom.
        assertFalse(SegmentStrip.isDockedInsets(2624, 0, 2624));
        assertFalse(SegmentStrip.isDockedInsets(2622, 0, 2624));
        assertFalse(SegmentStrip.isDockedInsets(1972, 0, 1972));
        // Unlaid-out wrapper.
        assertFalse(SegmentStrip.isDockedInsets(0, 0, 0));
    }

    @Test public void oneHandedDockedInOwnWindowIsNotFloating() {
        // Issue #3 (Galaxy fold): KeyboardHolder width 936 < wrapper 1248, own root, docked -> NOT floating.
        assertFalse(SegmentStrip.isFloatingRootCandidate(true, true, 936, 1248));
        // Issue #3 (Vivo repro): width 879 < wrapper 1172, own root, docked -> NOT floating.
        assertFalse(SegmentStrip.isFloatingRootCandidate(true, true, 879, 1172));
        // Full-width docked keyboard -> NOT floating even if docked flag is false.
        assertFalse(SegmentStrip.isFloatingRootCandidate(true, false, 1172, 1172));
        assertFalse(SegmentStrip.isFloatingRootCandidate(true, false, 1170, 1172));
        // Empty / null rect -> NOT floating.
        assertFalse(SegmentStrip.isFloatingRootCandidate(true, false, 0, 1172));
    }

    @Test public void realFloatingKeyboardRemainsDetected() {
        // Floating inside the IME window (contentTopInsets at bottom -> docked=false, narrower width).
        assertTrue(SegmentStrip.isFloatingRootCandidate(true, false, 879, 1172));
        // Floating in a separate process window (isOwnRoot=false).
        assertTrue(SegmentStrip.isFloatingRootCandidate(false, false, 879, 1172));
        assertTrue(SegmentStrip.isFloatingRootCandidate(false, true, 879, 1172));
    }
}
