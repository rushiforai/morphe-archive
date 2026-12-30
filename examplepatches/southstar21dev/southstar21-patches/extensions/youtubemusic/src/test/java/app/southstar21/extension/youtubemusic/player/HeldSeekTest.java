package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Skips while a button is held: they add up, and stop at the song's start and just before its end. */
public class HeldSeekTest {
    @Test
    public void skipsAddUp() {
        HeldSeek seek = new HeldSeek(20_000, 10_000, 200_000);
        assertEquals(30_000, seek.next());
        assertEquals(40_000, seek.next());
        assertEquals("+20 s", seek.label());
    }

    @Test
    public void neverIntoTheNextSong() {
        HeldSeek seek = new HeldSeek(185_000, 10_000, 200_000);
        assertEquals(195_000, seek.next());
        assertEquals(199_000, seek.next());
        assertEquals(-1, seek.next());
        assertEquals("+14 s", seek.label());
    }

    @Test
    public void pastTheEndItStaysPut() {
        assertEquals(-1, new HeldSeek(199_800, 10_000, 200_000).next());
    }

    @Test
    public void backStopsAtTheStart() {
        HeldSeek seek = new HeldSeek(12_000, -10_000, 200_000);
        assertEquals(2_000, seek.next());
        assertEquals(0, seek.next());
        assertEquals(-1, seek.next());
        assertEquals("−12 s", seek.label());
    }

    @Test
    public void withoutALengthItGoesOn() {
        assertEquals(1_010_000, new HeldSeek(1_000_000, 10_000, -1).next());
    }
}
