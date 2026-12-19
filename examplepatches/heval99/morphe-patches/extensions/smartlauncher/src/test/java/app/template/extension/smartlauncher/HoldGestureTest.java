package app.template.extension.smartlauncher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HoldGestureTest {
    private static final float SLOP = 8f;

    @Test
    public void holdsForOneSecond() {
        assertEquals(1000, HoldGesture.HOLD_MS);
    }

    @Test
    public void firesOnceWhileStillInPlace() {
        HoldGesture gesture = new HoldGesture();
        gesture.start(100, 100);
        assertTrue(gesture.move(103, 104, SLOP));
        assertTrue(gesture.fire());
        assertFalse(gesture.fire());
    }

    @Test
    public void movingBeyondTheSlopCancels() {
        HoldGesture gesture = new HoldGesture();
        gesture.start(100, 100);
        assertFalse(gesture.move(100, 120, SLOP));
        assertFalse(gesture.isArmed());
        assertFalse(gesture.fire());
        // Coming back does not re-arm it.
        assertFalse(gesture.move(100, 100, SLOP));
    }

    @Test
    public void releaseCancels() {
        HoldGesture gesture = new HoldGesture();
        gesture.start(0, 0);
        gesture.cancel();
        assertFalse(gesture.fire());
    }

    @Test
    public void neverStartedNeverFires() {
        HoldGesture gesture = new HoldGesture();
        assertFalse(gesture.move(0, 0, SLOP));
        assertFalse(gesture.fire());
    }

    @Test
    public void aNewTouchRearms() {
        HoldGesture gesture = new HoldGesture();
        gesture.start(0, 0);
        gesture.cancel();
        gesture.start(50, 50);
        assertTrue(gesture.fire());
    }
}
