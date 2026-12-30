package app.template.extension.truecaller.glass;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Hide on scroll on a page that moves no views (#260). Finger up (y falls) scrolls the page down. */
public class FingerScrollTest {

    private static final float SLOP = 16f;

    private static final float THRESHOLD = 48f;

    private static final long NOW = 1000;

    private static FingerScroll touch(float x, float y) {
        final FingerScroll finger = new FingerScroll(SLOP, THRESHOLD);
        finger.start(x, y);
        return finger;
    }

    /** A finger already dragging up a page that can scroll both ways, SLOP + 1 from its start at y 1000. */
    private static FingerScroll dragging() {
        final FingerScroll finger = touch(500, 1000);
        assertTrue(finger.move(500, 1000 - SLOP - 1));
        finger.setPage(true, true);
        return finger;
    }

    @Test
    public void slowDragHidesAfterSlopAndThreshold() {
        final FingerScroll finger = touch(500, 1000);
        int became = 0;
        float y = 1000;
        for (int i = 0; i < SLOP + THRESHOLD - 1; i++) {
            if (finger.move(500, --y)) {
                became++;
                finger.setPage(true, false);
            }
            assertFalse("hides after " + (1000 - y) + " px", finger.wantsHide(NOW));
        }
        assertTrue(finger.move(500, --y) || finger.wantsHide(NOW));
        assertTrue(finger.wantsHide(NOW));
        assertFalse(finger.wantsShow(NOW));
        assertTrue("the page is looked up once per drag", became == 1);
    }

    @Test
    public void aTapOrATinyMoveAsksForNothing() {
        final FingerScroll finger = touch(500, 1000);
        assertFalse(finger.move(505, 1000 - SLOP));
        finger.lift(NOW);
        assertFalse(finger.wantsHide(NOW));
        assertFalse(finger.wantsShow(NOW));
    }

    @Test
    public void aFlickThatEndsAtOnceStaysValidForAMoment() {
        final FingerScroll finger = touch(500, 1000);
        assertTrue(finger.move(500, 800));
        finger.setPage(true, false);
        finger.lift(NOW);
        assertTrue(finger.wantsHide(NOW));
        assertTrue(finger.wantsHide(NOW + FingerScroll.SETTLE_MS));
        assertFalse(finger.wantsHide(NOW + FingerScroll.SETTLE_MS + 1));
    }

    @Test
    public void aSwipeToTheSideAsksForNothingEvenWhenItTurns() {
        final FingerScroll finger = touch(500, 1000);
        assertFalse(finger.move(470, 990));
        assertFalse(finger.move(300, 500));
        assertFalse(finger.wantsHide(NOW));
        // Exactly diagonal counts as sideways too.
        final FingerScroll diagonal = touch(500, 1000);
        assertFalse(diagonal.move(400, 900));
        assertFalse(diagonal.move(400, 500));
        assertFalse(diagonal.wantsHide(NOW));
    }

    @Test
    public void aSlightlySlantedDragCounts() {
        final FingerScroll finger = touch(500, 1000);
        assertTrue(finger.move(480, 900));
        finger.setPage(true, true);
        assertTrue(finger.wantsHide(NOW));
    }

    @Test
    public void aPageThatCannotScrollAsksForNothing() {
        final FingerScroll finger = touch(500, 1000);
        assertTrue(finger.move(500, 900));
        finger.setPage(false, false);
        finger.move(500, 300);
        assertFalse(finger.wantsHide(NOW));
        finger.move(500, 1500);
        assertFalse(finger.wantsShow(NOW));
    }

    @Test
    public void pushingOnAtTheEndOfThePageDoesNotHide() {
        final FingerScroll finger = touch(500, 1000);
        assertTrue(finger.move(500, 900));
        finger.setPage(false, true);
        finger.move(500, 300);
        assertFalse(finger.wantsHide(NOW));
        // Up first, then down again: now there is room.
        finger.move(500, 340);
        assertFalse(finger.wantsShow(NOW));
        finger.move(500, 340 - THRESHOLD);
        assertTrue(finger.wantsHide(NOW));
    }

    @Test
    public void draggingBackShowsAfterTheThresholdFromTheTurn() {
        final FingerScroll finger = dragging();
        finger.move(500, 600);
        assertTrue(finger.wantsHide(NOW));
        finger.forget();
        finger.move(500, 600 + THRESHOLD - 1);
        assertFalse(finger.wantsShow(NOW));
        finger.move(500, 600 + THRESHOLD);
        assertTrue(finger.wantsShow(NOW));
        assertFalse(finger.wantsHide(NOW));
    }

    @Test
    public void aFirstDragUpThePageShows() {
        final FingerScroll finger = touch(500, 1000);
        assertTrue(finger.move(500, 1000 + SLOP + THRESHOLD));
        finger.setPage(true, true);
        assertTrue(finger.wantsShow(NOW));
    }

    @Test
    public void jitterAsksForNothing() {
        final FingerScroll finger = dragging();
        for (int i = 0; i < 50; i++) {
            finger.move(500, (i % 2 == 0) ? 1000 : 970);
            assertFalse(finger.wantsHide(NOW));
            assertFalse(finger.wantsShow(NOW));
        }
    }

    @Test
    public void aSecondFingerOrACancelledGestureEndsTheDrag() {
        final FingerScroll finger = dragging();
        finger.move(500, 600);
        finger.cancel();
        assertFalse(finger.wantsHide(NOW));
        assertFalse(finger.move(500, 200));
        assertFalse(finger.wantsHide(NOW));
        finger.lift(NOW);
        assertFalse(finger.wantsHide(NOW));
        // The next touch starts afresh.
        finger.start(500, 1000);
        assertTrue(finger.move(500, 900));
    }

    @Test
    public void aNewTouchDropsTheOldRequest() {
        final FingerScroll finger = dragging();
        finger.move(500, 600);
        finger.lift(NOW);
        assertTrue(finger.wantsHide(NOW));
        finger.start(500, 1000);
        assertFalse(finger.wantsHide(NOW));
    }

    @Test
    public void aCarriedOutRequestIsNotMadeAgain() {
        final FingerScroll finger = dragging();
        finger.move(500, 600);
        finger.forget();
        assertFalse(finger.wantsHide(NOW));
        finger.move(500, 600 - THRESHOLD);
        assertTrue(finger.wantsHide(NOW));
    }
}
