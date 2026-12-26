package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The next song still loads when the mix is over: the deck plays on instead of handing over to a silent player. */
public class SlowNextSongTest {
    private static final double NEVER = Double.NEGATIVE_INFINITY;

    @Test
    public void aPlayerThatPlaysGetsEightSeconds() {
        assertEquals(38, Engine.forceAt(30, 58, false, NEVER), 0);
        assertEquals(38, Engine.forceAt(30, 58, false, 12), 0);
    }

    @Test
    public void oneThatLoadsGetsTwenty() {
        assertEquals(50, Engine.forceAt(30, 58, true, NEVER), 0);
    }

    @Test
    public void oneThatCameLateGetsItsEightSecondsFromThere() {
        assertEquals(49, Engine.forceAt(30, 58, false, 41), 0);
        // loading again and again doesn't move it past the wait
        assertEquals(58, Engine.forceAt(30, 70, false, 65), 0);
    }

    /** The mix ended before YT had a player for the next song: it goes on from the mix's place, once. */
    @Test
    public void theNextSongGoesOnFromTheMixsPlace() {
        assertEquals("the queue still names the old one", Automix.GoOn.WAIT, place().read("a", 190_000, true, 1000));
        Automix.GoOn g = place();
        assertEquals(Automix.GoOn.WAIT, g.read("b", 190_000, true, 1000));
        assertEquals("the same player, on the next song", Automix.GoOn.SEEK, g.read("b", 300, true, 1250));
        assertEquals("a new player", Automix.GoOn.SEEK, place().read("b", 0, false, 1000));
        assertEquals("not back", Automix.GoOn.DROP, place().read("b", 9000, false, 1000));
        assertEquals("a place of the listener's", Automix.GoOn.DROP, place().read("b", 60_000, false, 1000));
        assertEquals("too old", Automix.GoOn.DROP, place().read("b", 0, false, 300_001));
        g = place();
        assertEquals(Automix.GoOn.WAIT, g.read("a", 190_000, true, 1000));
        assertEquals("another song", Automix.GoOn.DROP, g.read("c", 0, false, 1250));
    }

    private static Automix.GoOn place() {
        return new Automix.GoOn("b", 8000, 0);
    }

    @Test
    public void neverPastTheDecodedSong() {
        assertEquals(34, Engine.forceAt(30, 34, true, NEVER), 0);
        assertEquals(34, Engine.forceAt(30, 34, false, 33), 0);
    }

    @Test
    public void aPlayerPlaysOnceItsPositionMoves() {
        Engine.LoadWatch w = new Engine.LoadWatch();
        assertTrue(w.loading());
        assertFalse(w.read(9000, true, 0, 1));
        assertTrue(w.loading());
        assertFalse(w.read(9100, true, 100, 1.1));
        assertFalse(w.loading());
        // positions that move only every 250 ms still play
        for (long t = 100; t < 5000; t += 50) {
            w.read(9100 + t / 250 * 250, true, t, t / 1000.0);
            assertFalse(w.loading());
        }
        assertEquals(NEVER, w.playsFrom, 0);
    }

    @Test
    public void aLateStartIsToldOnce() {
        Engine.LoadWatch w = new Engine.LoadWatch();
        for (long t = 0; t <= 12000; t += 100) assertFalse(w.read(9000, true, t, t / 1000.0));
        assertTrue(w.loading());
        assertTrue(w.read(9100, true, 12100, 12.1));
        assertEquals(12.1, w.playsFrom, 0);
        assertFalse(w.loading());
        assertFalse(w.read(9200, true, 12200, 12.2));
    }

    /** YT made the song's player only once it was loaded: it still came late, and gets its time to line up. */
    @Test
    public void aPlayerThatComesLateIsLate() {
        Engine.LoadWatch w = new Engine.LoadWatch();
        w.asked(0);
        assertFalse(w.read(0, true, 9000, 22));
        assertTrue(w.read(100, true, 9100, 22.1));
        assertEquals(22.1, w.playsFrom, 0);
    }

    @Test
    public void ourSeekIsNotPlaying() {
        Engine.LoadWatch w = new Engine.LoadWatch();
        w.read(1000, true, 0, 0);
        w.read(1100, true, 100, 0.1);
        w.seeked();
        assertFalse(w.read(40000, true, 200, 0.2));
        w.read(40000, true, 900, 0.9);
        assertTrue(w.loading());
        assertTrue(w.read(40100, true, 1700, 1.7));
        assertEquals(1.7, w.playsFrom, 0);
    }

    /** While it loads, a player can say it plays and its position can move with nothing to hear. */
    @Test
    public void withoutDataItLoadsWhateverItsPositionSays() {
        Engine.LoadWatch w = new Engine.LoadWatch();
        for (long t = 0; t <= 9000; t += 100) {
            assertFalse(w.read(9000 + t, false, t, t / 1000.0));
            assertTrue(w.loading());
        }
        assertFalse(w.read(18100, true, 9100, 9.1) && w.loading());
        assertFalse(w.loading());
        // it runs dry again: nothing to hand over to
        w.read(18200, false, 9200, 9.2);
        assertTrue(w.loading());
    }

    @Test
    public void theListenersSeekIsSeenWhileItLoads() {
        Engine.SeekWatch w = new Engine.SeekWatch(3000, 1000);
        w.read(0, 0);
        w.seeked(9000, 100);
        for (long t = 200; t < 8000; t += 100) assertFalse(w.read(9000, t));
        boolean seen = false;
        for (long t = 8000; t <= 9000; t += 100) {
            seen |= w.read(95_000, t);
            assertTrue("not lined up again meanwhile", w.away());
        }
        assertTrue(seen);
    }

    @Test
    public void aSeekBackIsSeenWhileItPlays() {
        Engine.SeekWatch w = new Engine.SeekWatch(3000, 1000);
        for (long t = 0; t < 8000; t += 100) assertFalse(w.read(20_000 + t, t));
        assertFalse(w.read(2000, 8000));
        assertTrue(w.read(3000, 9000));
    }

    @Test
    public void ourOwnSeeksAreNotTheListeners() {
        Engine.SeekWatch w = new Engine.SeekWatch(3000, 1000);
        for (long t = 0; t < 1000; t += 100) assertFalse(w.read(t, t));
        w.seeked(40_000, 1000);
        // it lands late, or never: still not the listener's
        for (long t = 1000; t < 4000; t += 100) assertFalse(w.read(t, t));
        for (long t = 4000; t < 9000; t += 100) assertFalse(w.read(40_000 + t - 4000, t));
        // a stray reading for a moment isn't one either
        assertFalse(w.read(90_000, 9000));
        assertFalse(w.read(45_100, 9100));
        assertFalse(w.read(90_000, 10_050));
    }

    /** The queue while the next song has no player: right after our Next it can still name the song before. */
    @Test
    public void skipAndPreviousWhileItLoads() {
        assertNull(Engine.leftWhileLoading("a", "a", "b", null));
        assertNull(Engine.leftWhileLoading("b", "a", "b", null));
        assertNull(Engine.leftWhileLoading("b", "a", "b", "b"));
        assertNotNull(Engine.leftWhileLoading("c", "a", "b", null));
        assertNotNull(Engine.leftWhileLoading("a", "a", "b", "b"));
    }

    /** A hand-over forced on a player that still loads sends it to the deck's place: it was left up to 20 s behind. */
    @Test
    public void aPlayerThatStillLoadsIsSentToTheDecksPlace() {
        assertTrue(Engine.offTheDeck(Long.MIN_VALUE, true));
        assertTrue(Engine.offTheDeck(5, true));
        assertFalse(Engine.offTheDeck(Long.MIN_VALUE, false));
        assertFalse(Engine.offTheDeck(-900, false));
        assertTrue(Engine.offTheDeck(-1500, false));
    }

    /** The playing song's own player runs dry under the decks: it falls behind them, and nobody seeked. */
    @Test
    public void aStallIsNotASeek() {
        Engine.SeekWatch w = new Engine.SeekWatch(1500, 0);
        for (long t = 0; t < 5000; t += 100) assertFalse(w.read(150_000 + t, t));
        for (long t = 5000; t < 20_000; t += 100) assertFalse(w.read(154_900, t));
        for (long t = 20_000; t < 22_000; t += 100) assertFalse(w.read(154_900 + t - 20_000, t));
        assertTrue(w.read(150_000, 22_000));
        w = new Engine.SeekWatch(1500, 0);
        assertFalse(w.read(150_000, 0));
        assertTrue(w.read(152_000, 100));
    }
}
