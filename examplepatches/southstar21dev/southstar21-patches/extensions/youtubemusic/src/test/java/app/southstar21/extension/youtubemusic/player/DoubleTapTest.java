package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Any second tap YouTube Music would like the song on has to be kept, whatever else is going on. */
public class DoubleTapTest {
    private final DoubleTap taps = new DoubleTap(300, 100);

    private boolean second(long later, float x, boolean firstInside, boolean secondInside) {
        assertFalse(taps.down(1000, 500, 500, firstInside));
        taps.up(1050);
        return taps.down(1050 + later, x, 500, secondInside);
    }

    @Test
    public void aSecondTapOnTheMiddleIsKept() {
        assertTrue(second(120, 500, true, true));
        // Its own up isn't a first tap again.
        assertFalse(taps.down(1300, 500, 500, true));
    }

    @Test
    public void upToTheEdgeOfWhatAndroidCounts() {
        assertTrue(second(300, 600, true, true));
    }

    @Test
    public void eitherTapOnTheMiddleIsEnough() {
        assertTrue(second(120, 560, true, false));
        taps.cancel();
        assertTrue(second(120, 560, false, true));
    }

    @Test
    public void tapsAtTheSidesStayYouTubeMusics() {
        assertFalse(second(120, 500, false, false));
    }

    @Test
    public void tooLateOrTooFarIsAFirstTapAgain() {
        assertFalse(second(301, 500, true, true));
        taps.up(1400);
        assertTrue(taps.down(1500, 500, 500, true));
        taps.cancel();
        assertFalse(second(120, 601, true, true));
    }

    @Test
    public void aTouchTakenOverIsNoTap() {
        assertFalse(taps.down(1000, 500, 500, true));
        taps.cancel();
        assertFalse(taps.down(1100, 500, 500, true));
    }

    @Test
    public void theMiddleIsWhereADoubleTapDoesNotSeek() {
        // YouTube Music's own sum: half the width, a sixth to each side.
        float left = 53, width = 974, half = width / 2f, sixth = width / 3f / 2f;
        for (int x = 0; x <= width; x++) {
            boolean seeks = x < half - sixth || x > half + sixth;
            if (!seeks) assertTrue("at " + x, DoubleTap.middle(left + x, left, width));
        }
        assertFalse(DoubleTap.middle(left + 300, left, width));
        assertFalse(DoubleTap.middle(left + 670, left, width));
    }
}
