package app.morphed.extension.twitch.unlock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The streamer's side stalling: the playlist read with nothing new past the segments' step. */
public class SourceStallTest {
    private final SourceStall stall = new SourceStall();
    private long now = 1_000_000;
    private int segment;

    /** Reads every 2 s for ms, a new segment each time when fresh. */
    private void read(boolean fresh, boolean ad, long ms) {
        for (long end = now + ms; now < end; ) {
            now += 2_000;
            if (fresh) segment++;
            stall.read("p", "s" + segment + ".ts", ad, now);
        }
    }

    @Test
    public void aPlaylistThatMovesOnIsNoStall() {
        read(true, false, 30_000);
        assertEquals(0, stall.stalledMs(30_000, now));
    }

    @Test
    public void nothingNewForSecondsIsTheStreamersStall() {
        read(true, false, 10_000);
        read(false, false, 6_000); // the same newest segment 6 s
        assertEquals(6_000 - SourceStall.STEP_MS, stall.stalledMs(30_000, now)); // (still going on)
        read(true, false, 2_000);
        assertTrue(stall.stalledMs(30_000, now) >= 2_000); // (ended, remembered)
        read(true, false, 40_000);
        assertEquals(0, stall.stalledMs(30_000, now)); // (out of the window)
    }

    @Test
    public void notCountedWhileAnAdIsPutIn() {
        read(true, false, 10_000);
        read(false, true, 6_000);
        read(true, true, 2_000);
        assertEquals(0, stall.stalledMs(30_000, now));
    }

    @Test
    public void aPlaylistNoLongerReadIsLeftOut() {
        read(true, false, 4_000);
        read(false, false, 8_000);
        now += SourceStall.READ_MS;
        assertEquals(0, stall.stalledMs(30_000, now));
    }
}
