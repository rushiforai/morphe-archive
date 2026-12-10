package app.template.extension.zalo.ui;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// [Antigravity 2026-12-07] JVM unit tests for unified ZenMotion and ZenGesture math helpers
public class ZenMotionAndGestureTest {
    @Test
    public void axisLockRequiresClearHorizontalDominanceOverVerticalDrag() {
        int slop = 24;
        assertFalse(ZenGesture.locksHorizontal(20f, 0f, slop));
        assertFalse(ZenGesture.locksHorizontal(30f, 25f, slop));
        assertTrue(ZenGesture.locksHorizontal(40f, 20f, slop));
    }

    @Test
    public void commitRecognizesDistanceDragAndFastFlingConsistently() {
        int slop = 24;
        int width = 1000;
        float minFling = 250f;

        assertFalse(ZenGesture.isCommit(120f, 0f, width, slop, minFling));
        assertTrue(ZenGesture.isCommit(180f, 0f, width, slop, minFling));
        assertFalse("Strong reverse fling should cancel commit even past threshold",
            ZenGesture.isCommit(220f, -350f, width, slop, minFling));
        assertTrue("Forward fling commits after shorter travel",
            ZenGesture.isCommit(75f, 400f, width, slop, minFling));
    }

    @Test
    public void settleDurationAndHermiteSlopeStayWithinSafeBounds() {
        int duration = ZenMotion.settleDurationMs(500f, 0f, 1000, ZenMotion.EXIT_MS);
        assertEquals(115, duration);

        int fastDuration = ZenMotion.settleDurationMs(500f, 8000f, 1000, ZenMotion.EXIT_MS);
        assertEquals(95, fastDuration);

        float slope = ZenMotion.releaseSlope(500f, 4000f, 200);
        assertEquals(1.6f, slope, 0.001f);
        assertEquals(2.6f, ZenMotion.releaseSlope(100f, 9000f, 200), 0.001f);
    }

    @Test
    public void lerpAndClampBehavePredictably() {
        assertEquals(15f, ZenMotion.lerp(10f, 20f, 0.5f), 0.001f);
        assertEquals(15, ZenMotion.lerpInt(10, 20, 0.5f));
        assertEquals(0f, ZenGesture.clampDragOffset(-25f, 800), 0.001f);
        assertEquals(800f, ZenGesture.clampDragOffset(1200f, 800), 0.001f);
    }
}
