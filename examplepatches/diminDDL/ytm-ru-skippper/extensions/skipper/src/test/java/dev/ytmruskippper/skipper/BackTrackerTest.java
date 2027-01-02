package dev.ytmruskippper.skipper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BackTrackerTest {
    private static final long DURATION = 180_000;
    private final BackTracker tracker = new BackTracker();
    private long now = 1_000_000;

    private void play(String videoId, int backs) {
        now += 2000;
        tracker.onTrack(videoId, now, DURATION, backs);
    }

    private void skip(String videoId, int backs) {
        play(videoId, backs);
        assertFalse(tracker.isAllowed(videoId));
        tracker.onSkipped();
    }

    @Test
    public void secondTimeBackAllowsTheTrack() {
        skip("x", 2);
        play("y", 2);
        skip("x", 2);
        assertEquals(1, tracker.timesBack("x", now));
        play("y", 2);
        play("x", 2);
        assertTrue(tracker.isAllowed("x"));
        assertFalse(tracker.isAllowed("y"));
    }

    @Test
    public void oneTimeBackIsEnoughWhenConfigured() {
        skip("x", 1);
        play("y", 1);
        play("x", 1);
        assertTrue(tracker.isAllowed("x"));
    }

    @Test
    public void zeroNeverAllows() {
        skip("x", 0);
        for (int i = 0; i < 5; i++) {
            play("y", 0);
            skip("x", 0);
        }
    }

    @Test
    public void reachingTheTrackFromElsewhereDoesNotCount() {
        skip("x", 1);
        play("y", 1);
        play("z", 1);
        skip("x", 1);
        assertEquals(0, tracker.timesBack("x", now));
    }

    @Test
    public void repeatingQueueDoesNotCount() {
        skip("x", 1);
        play("y", 1);
        now += DURATION;
        skip("x", 1);
    }

    @Test
    public void accidentsFarApartDoNotAddUp() {
        skip("x", 2);
        play("y", 2);
        skip("x", 2);
        play("y", 2);
        now += BackTracker.WINDOW_MS + 1;
        // The duration is unknown, so only the time window applies.
        tracker.onTrack("x", now, 0, 2);
        assertFalse(tracker.isAllowed("x"));
        assertEquals(1, tracker.timesBack("x", now));
    }

    @Test
    public void consecutiveSkippedTracksCountSeparately() {
        skip("x", 2);
        skip("y", 2);
        play("z", 2);
        skip("y", 2);
        play("z", 2);
        play("y", 2);
        assertTrue(tracker.isAllowed("y"));
        skip("x", 2);
        play("y", 2);
        play("x", 2);
        assertTrue(tracker.isAllowed("x"));
    }
}
