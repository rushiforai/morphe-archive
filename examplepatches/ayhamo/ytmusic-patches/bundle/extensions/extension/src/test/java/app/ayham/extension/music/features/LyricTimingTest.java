package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** The lyrics clock during a mix: our deck's time stands in for YT's held player. */
public class LyricTimingTest {

    @Test
    public void theDeckClockCountsOnlyForTheIncomingSongsLyrics() {
        assertEquals(8_000, LyricTiming.deckFor("bi7ad9Kk62o", "bi7ad9Kk62o", 8_000));
        assertEquals(-1, LyricTiming.deckFor("3_g2un5M350", "bi7ad9Kk62o", 8_000)); // still the old song's
        assertEquals(-1, LyricTiming.deckFor("bi7ad9Kk62o", null, 8_000));          // no mix
        assertEquals(-1, LyricTiming.deckFor("bi7ad9Kk62o", "bi7ad9Kk62o", -1));    // handed over
    }

    @Test
    public void anEmptyLyricsIdIsTheDecksOwnSong() {
        // Morphe's lyricsVideoId reads "" on the S21 FE's Morphe: the lines still follow the deck
        assertEquals(8_000, LyricTiming.deckFor("", "bi7ad9Kk62o", 8_000));
        assertEquals(8_000, LyricTiming.deckFor(null, "bi7ad9Kk62o", 8_000));
        assertEquals(-1, LyricTiming.deckFor("", null, 8_000));                      // no mix
        assertEquals(-1, LyricTiming.deckFor("", "bi7ad9Kk62o", -1));                 // handed over
    }
}
