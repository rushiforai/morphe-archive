package app.morphed.extension.twitch.unlock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The starve watch: only the waiting while the stream should play counts, added up over 30 s. */
public class StarveWatchTest {
    private final StarveWatch watch = new StarveWatch();
    private long now = 1_000_000;

    /** Looks every 500 ms for ms; returns the first starved report (0: none). */
    private long run(String load, boolean playing, boolean buffering, boolean inBreak, long ms) {
        long reported = 0;
        for (long end = now + ms; now < end; ) {
            now += 500;
            long starved = watch.sample(load, playing, buffering, inBreak, now);
            if (starved > 0 && reported == 0) reported = starved;
        }
        return reported;
    }

    @Test
    public void fiveSecondsOfWaitingWithinThirtyIsStarved() {
        run("a", true, false, false, 2_000);
        assertEquals(0, run("a", false, true, false, 4_500));
        long starved = run("a", false, true, false, 1_000);
        assertTrue(starved >= StarveWatch.STARVED_MS);
        // counted afresh after a report
        assertEquals(0, run("a", false, true, false, 4_000));
    }

    @Test
    public void theStartIsNotCountedNorAPause() {
        // buffering before it ever played: its start
        assertEquals(0, run("a", false, true, false, 10_000));
        run("a", true, false, false, 1_000);
        // paused by the viewer: neither playing nor buffering
        assertEquals(0, run("a", false, false, false, 20_000));
    }

    @Test
    public void shortWaitsMinutesApartAreNotStarved() {
        run("a", true, false, false, 1_000);
        for (int i = 0; i < 10; i++) {
            assertEquals(0, run("a", false, true, false, 1_000));
            assertEquals(0, run("a", true, false, false, 20_000));
        }
    }

    @Test
    public void anAdBreakDropsWhatWasCounted() {
        run("a", true, false, false, 1_000);
        run("a", false, true, false, 4_000);
        assertEquals(0, run("a", false, true, true, 3_000));
        assertEquals(0, run("a", false, true, false, 4_000));
    }

    @Test
    public void aNewLoadStartsAfresh() {
        run("a", true, false, false, 1_000);
        run("a", false, true, false, 4_000);
        // the player loaded the stream anew: its own start isn't counted, the earlier waiting is gone
        assertEquals(0, run("b", false, true, false, 6_000));
    }

    @Test
    public void aLateLookCountsOneSecondAtMost() {
        run("a", true, false, false, 1_000);
        now += 60_000; // (a sleep)
        assertEquals(0, watch.sample("a", false, true, false, now));
        now += 4_000;
        assertEquals(0, watch.sample("a", false, true, false, now));
    }

    @Test
    public void waitingOlderThanTheWindowFallsOut() {
        run("a", true, false, false, 1_000);
        run("a", false, true, false, 4_000);
        run("a", true, false, false, 30_000);
        assertEquals(0, run("a", false, true, false, 4_000));
    }
}
