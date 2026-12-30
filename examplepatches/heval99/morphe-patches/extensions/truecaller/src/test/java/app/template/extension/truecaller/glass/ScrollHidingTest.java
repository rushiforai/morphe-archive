package app.template.extension.truecaller.glass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ScrollHidingTest {

    private static final int THRESHOLD = 48;

    private static final int LIMIT = 1000;

    @Test
    public void scrollingDownPastTheThresholdHides() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertFalse(hiding.onScroll(20, false, false, LIMIT));
        assertFalse(hiding.onScroll(20, false, false, LIMIT));
        assertTrue(hiding.onScroll(8, false, false, LIMIT));
        assertTrue(hiding.isHidden());
    }

    @Test
    public void scrollingUpPastTheThresholdShows() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertTrue(hiding.onScroll(100, false, false, LIMIT));
        assertTrue(hiding.onScroll(-30, false, false, LIMIT));
        assertFalse(hiding.onScroll(-18, false, false, LIMIT));
    }

    @Test
    public void smallBackAndForthJitterChangesNothing() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        for (int i = 0; i < 50; i++) {
            assertFalse(hiding.onScroll((i % 2 == 0) ? 30 : -30, false, false, LIMIT));
        }
        assertTrue(hiding.onScroll(100, false, false, LIMIT));
        for (int i = 0; i < 50; i++) {
            assertTrue(hiding.onScroll((i % 2 == 0) ? -30 : 30, false, false, LIMIT));
        }
    }

    @Test
    public void reachingTheTopShows() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertTrue(hiding.onScroll(100, false, false, LIMIT));
        assertFalse(hiding.onScroll(-5, true, false, LIMIT));
        // The distance scrolled before the top is forgotten.
        assertFalse(hiding.onScroll(40, false, false, LIMIT));
    }

    @Test
    public void scrollingDownFromTheTopNeverHidesWhileAtTop() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertFalse(hiding.onScroll(500, true, false, LIMIT));
    }

    @Test
    public void touchingTheBarNeverHides() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertFalse(hiding.onScroll(500, false, true, LIMIT));
        assertFalse(hiding.onScroll(40, false, false, LIMIT));
    }

    @Test
    public void aJumpLargerThanTheLimitIsAContentChange() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertFalse(hiding.onScroll(40, false, false, 100));
        assertFalse(hiding.onScroll(900, false, false, 100));
        // The jump also dropped the distance scrolled before it.
        assertFalse(hiding.onScroll(40, false, false, 100));
        assertTrue(hiding.onScroll(10, false, false, 100));
        assertTrue(hiding.onScroll(-900, false, false, 100));
        // No limit: every step counts.
        assertTrue(new ScrollHiding(THRESHOLD).onScroll(900, false, false, 0));
    }

    @Test
    public void resetShowsAndForgets() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertTrue(hiding.onScroll(100, false, false, LIMIT));
        assertFalse(hiding.reset());
        assertFalse(hiding.isHidden());
        assertFalse(hiding.onScroll(40, false, false, LIMIT));
    }

    @Test
    public void hiddenByTheFingerAListShowsItAgainAfterTheThresholdUp() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertFalse(hiding.onScroll(-40, false, false, LIMIT));
        hiding.hide();
        assertTrue(hiding.isHidden());
        assertTrue(hiding.onScroll(-40, false, false, LIMIT));
        assertFalse(hiding.onScroll(-8, false, false, LIMIT));
    }

    @Test
    public void zeroStepKeepsTheState() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertTrue(hiding.onScroll(100, false, false, LIMIT));
        assertTrue(hiding.onScroll(0, false, false, LIMIT));
    }

    @Test
    public void thresholdIsAtLeastOnePixel() {
        assertTrue(new ScrollHiding(0).onScroll(1, false, false, LIMIT));
    }

    @Test
    public void hugeTravelDoesNotOverflow() {
        final ScrollHiding hiding = new ScrollHiding(THRESHOLD);
        assertTrue(hiding.onScroll(Integer.MAX_VALUE, false, false, 0));
        assertTrue(hiding.onScroll(Integer.MAX_VALUE, false, false, 0));
        assertTrue(hiding.isHidden());
    }

    @Test
    public void contentOffsetFollowsScrollPositionAndChildTop() {
        // ScrollView: the scroll position moves, its child stays at 0.
        assertEquals(120, ScrollHiding.contentOffset(120, 0) - ScrollHiding.contentOffset(0, 0));
        // RecyclerView: the scroll position stays 0, the children move up.
        assertEquals(120, ScrollHiding.contentOffset(0, -20) - ScrollHiding.contentOffset(0, 100));
    }

    @Test
    public void hiddenOffsetClearsTheScreenEdge() {
        assertEquals(200 + 60 + 16, ScrollHiding.hiddenOffset(200, 60, 16));
        assertEquals(16, ScrollHiding.hiddenOffset(-1, -5, 16));
    }
}
