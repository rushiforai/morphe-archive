package app.threadripper.extension.youtube;

import static org.junit.Assert.*;
import org.junit.After;
import org.junit.Test;

public class PlaybackBufferTest {
    private final Object player = new Object();
    private static final long END = 60_000_000L;
    private static final int READY = 3;
    private static final int BUFFERING = 2;

    @After public void releasePlayer() {
        PlaybackBuffer.update(player, 0, 0, 1, false, false, 1, false, 0);
    }

    private void tick(long now, long ahead, float speed) {
        PlaybackBuffer.update(player, END, ahead * 1000, speed, true, true, READY, false, now);
    }

    @Test public void noMoreLoadControlOrSplitRequestCallbacksAreNeeded() {
        tick(1000, 3000, 1);
        tick(2000, 2000, 1);
        assertFalse(PlaybackBuffer.playbackBlocked(2999));
        tick(3000, 1000, 1);
        assertTrue(PlaybackBuffer.playbackBlocked(3000));
        PlaybackBuffer.update(player, END, 0, 1, true, true, BUFFERING, true, 4000);
        assertTrue("renderer starved", PlaybackBuffer.playbackBlocked(4000));
        assertFalse("stale player", PlaybackBuffer.playbackBlocked(6000));
    }

    @Test public void playableTimeScalesWithSpeedButDataProgressCancelsTheEarlyCheck() {
        tick(1000, 15000, 2);
        tick(2000, 13000, 2);
        tick(3000, 11000, 2);
        assertTrue(PlaybackBuffer.playbackBlocked(3000));
        tick(3100, 10900, 1);
        assertFalse(PlaybackBuffer.playbackBlocked(3100));
        tick(4000, 9500, 2);
        tick(5000, 7500, 2);
        tick(6000, 5500, 2);
        assertTrue(PlaybackBuffer.playbackBlocked(6000));
        // The end advanced even though playback consumed more than the download added.
        PlaybackBuffer.update(player, END + 100000L, 4500000L, 2, true, true, READY, false, 6600);
        assertFalse(PlaybackBuffer.playbackBlocked(6600));
    }

    @Test public void previewCannotOverwriteOrCombineWithThePlayingVideo() {
        Object preview = new Object();
        tick(1000, 7000, 1);
        PlaybackBuffer.update(preview, END, 2000000, 1, true, true, READY, false, 1800);
        tick(2000, 6000, 1);
        PlaybackBuffer.update(preview, END, 0, 1, false, false, BUFFERING, false, 2700);
        tick(3000, 5000, 1);
        PlaybackBuffer.update(preview, END, 30000000, 1, true, false, READY, false, 3100);
        assertTrue(PlaybackBuffer.playbackBlocked(3100));
        PlaybackBuffer.update(player, END, 0, 1, false, true, BUFFERING, true, 3200);
        assertFalse("paused", PlaybackBuffer.playbackBlocked(3200));
    }

    @Test public void seekStartupAndAnAlreadyPreloadedPlayerCannotTripTheCheck() {
        tick(1000, 8000, 1);
        tick(2000, 7000, 1);
        tick(3000, 6000, 1);
        assertTrue(PlaybackBuffer.playbackBlocked(3000));
        tick(3100, 500, 1);
        assertFalse("jump within the cached range", PlaybackBuffer.playbackBlocked(3100));
        for (long t = 4000; t <= 7000; t += 1000) {
            PlaybackBuffer.update(player, END, 0, 1, true, true, BUFFERING, false, t);
        }
        assertFalse("seeking or starting", PlaybackBuffer.playbackBlocked(7000));
        for (long t = 8000; t <= 11000; t += 1000) {
            PlaybackBuffer.update(player, END, 12000000 - t * 1000, 1, true, false, READY, false, t);
        }
        assertFalse("nothing to load", PlaybackBuffer.playbackBlocked(11000));
    }

    @Test public void aFlatStoppedOrInvalidSampleCannotClaimAStall() {
        for (long t = 1000; t <= 4000; t += 1000) tick(t, 6000, 1);
        assertFalse(PlaybackBuffer.playbackBlocked(4000));
        tick(5000, 5000, 1);
        assertTrue(PlaybackBuffer.playbackBlocked(5000));
        tick(5100, 4900, Float.NaN);
        assertFalse(PlaybackBuffer.playbackBlocked(5100));
        for (int t = 6000; t <= 9000; t += 1000) tick(t, 0, 0);
        assertFalse(PlaybackBuffer.playbackBlocked(9000));
    }
}
