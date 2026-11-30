package app.ayham.extension.music.automix;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * spec/automix/playback.md ff53a87b, "The queue during a mix" rules 6 and 7 (BitChord v1.10.1
 * f838cd4a, b826aa5a, 498b8447): a song is never mixed into itself, and a Next or Previous of the
 * listener's at the hand-over is one command, with no player left silent or playing under the deck.
 */
public class HandoffCommandTest {
    /** Rule 6: the same song twice in a row, or the queue naming the playing song as the next one. */
    @Test
    public void aSongIsNeverMixedIntoItself() {
        assertTrue(Automix.selfPair("weaRBsTrSkM", "weaRBsTrSkM"));
        assertFalse(Automix.selfPair("weaRBsTrSkM", "vNQjKyEMJxk"));
    }

    /** Nothing queued after the song, or no song known yet, isn't a pair with itself. */
    @Test
    public void noNextSongIsNotASelfPair() {
        assertFalse(Automix.selfPair("weaRBsTrSkM", null));
        assertFalse(Automix.selfPair(null, null));
        assertFalse(Automix.selfPair(null, "weaRBsTrSkM"));
    }

    /** The mix presses Next once, at its ask point, after the takeover. */
    @Test
    public void theMixPressesNextOnce() {
        assertFalse(Engine.pressesNext(true, false, false, 7.9, 8));
        assertTrue(Engine.pressesNext(true, false, false, 8, 8));
        assertFalse(Engine.pressesNext(true, true, false, 9, 8));
        assertFalse(Engine.pressesNext(false, false, false, 9, 8));
    }

    /** Rule 7: the listener's Next came first (its player was seen): ours would skip the song it went to. */
    @Test
    public void noNextOfOursAfterTheListeners() {
        assertFalse(Engine.pressesNext(true, false, true, 8, 8));
        assertFalse(Engine.pressesNext(true, false, true, 30, 8));
    }

    /** Rule 7: Previous on the new song puts it back at its start; the mix ends and it plays on from there. */
    @Test
    public void previousOnTheNewSongIsSeen() {
        assertTrue(Engine.restarted(18_400, 0));
        assertTrue(Engine.restarted(18_400, 240));
        assertTrue(Engine.restarted(4_600, 1_499));
    }

    /** A stall (the position stands still or falls a little behind) and a song just begun aren't a restart. */
    @Test
    public void aStallOrAFreshStartIsNotARestart() {
        assertFalse(Engine.restarted(18_400, 18_400));
        assertFalse(Engine.restarted(18_400, 17_900));
        assertFalse(Engine.restarted(18_400, 9_000));   // a jump back, not to the start
        assertFalse(Engine.restarted(2_900, 100));      // under 3 s in: no jump to speak of
        assertFalse(Engine.restarted(-1, 100));         // no reading since our own seek
        assertFalse(Engine.restarted(18_400, -1));      // the player gave no position
    }

    /** The player YT plays in is one the mix holds: nothing else to let in. */
    @Test
    public void theMixesOwnPlayersAreNotStray() {
        Object out = new Object(), in = new Object();
        assertNull(Engine.stray(out, out, in));
        assertNull(Engine.stray(in, out, in));
        assertNull(Engine.stray(null, out, in));
    }

    /** A player made after ours (the listener's Next or Previous at the hand-over) gets its volume back. */
    @Test
    public void aPlayerMadeAfterOursIsStray() {
        Object out = new Object(), in = new Object(), skippedTo = new Object();
        assertSame(skippedTo, Engine.stray(skippedTo, out, in));
        assertSame(skippedTo, Engine.stray(skippedTo, out, null));
    }
}
