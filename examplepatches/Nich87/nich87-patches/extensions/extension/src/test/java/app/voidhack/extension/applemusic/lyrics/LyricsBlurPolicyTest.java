package app.voidhack.extension.applemusic.lyrics;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class LyricsBlurPolicyTest {
    @Test
    public void blursBothPastAndUpcomingLinesAroundSingleActiveLine() {
        assertEquals(3, LyricsBlurPolicy.blurLevel(1, 5, 5, 3));
        assertEquals(3, LyricsBlurPolicy.blurLevel(2, 5, 5, 3));
        assertEquals(2, LyricsBlurPolicy.blurLevel(3, 5, 5, 3));
        assertEquals(1, LyricsBlurPolicy.blurLevel(4, 5, 5, 3));
        assertEquals(0, LyricsBlurPolicy.blurLevel(5, 5, 5, 3));
        assertEquals(1, LyricsBlurPolicy.blurLevel(6, 5, 5, 3));
        assertEquals(2, LyricsBlurPolicy.blurLevel(7, 5, 5, 3));
        assertEquals(3, LyricsBlurPolicy.blurLevel(8, 5, 5, 3));
        assertEquals(3, LyricsBlurPolicy.blurLevel(9, 5, 5, 3));
    }

    @Test
    public void keepsOverlappingActiveLinesSharp() {
        assertEquals(2, LyricsBlurPolicy.blurLevel(3, 5, 6, 3));
        assertEquals(1, LyricsBlurPolicy.blurLevel(4, 5, 6, 3));
        assertEquals(0, LyricsBlurPolicy.blurLevel(5, 5, 6, 3));
        assertEquals(0, LyricsBlurPolicy.blurLevel(6, 5, 6, 3));
        assertEquals(1, LyricsBlurPolicy.blurLevel(7, 5, 6, 3));
        assertEquals(2, LyricsBlurPolicy.blurLevel(8, 5, 6, 3));
    }

    @Test
    public void blursSymmetricallyAroundMidSongInterlude() {
        // Interlude at adapter slot 4 sits between lyric line 3 and lyric line 4.
        assertEquals(3, LyricsBlurPolicy.blurLevel(1, 4, 3, 3));
        assertEquals(2, LyricsBlurPolicy.blurLevel(2, 4, 3, 3));
        assertEquals(1, LyricsBlurPolicy.blurLevel(3, 4, 3, 3));
        assertEquals(1, LyricsBlurPolicy.blurLevel(4, 4, 3, 3));
        assertEquals(2, LyricsBlurPolicy.blurLevel(5, 4, 3, 3));
        assertEquals(3, LyricsBlurPolicy.blurLevel(6, 4, 3, 3));
    }

    @Test
    public void blursUpcomingLinesDuringIntroInterlude() {
        // Intro interlude at adapter slot 0: firstAnchor = 0, lastAnchor = -1.
        assertEquals(1, LyricsBlurPolicy.blurLevel(0, 0, -1, 3));
        assertEquals(2, LyricsBlurPolicy.blurLevel(1, 0, -1, 3));
        assertEquals(3, LyricsBlurPolicy.blurLevel(2, 0, -1, 3));
        assertEquals(3, LyricsBlurPolicy.blurLevel(3, 0, -1, 3));
    }

    @Test
    public void returnsZeroForNonLyricRowsOrMissingAnchors() {
        assertEquals(0, LyricsBlurPolicy.blurLevel(-1, 5, 5, 3));
        assertEquals(0, LyricsBlurPolicy.blurLevel(5, LyricsBlurPolicy.NO_ANCHOR, 5, 3));
        assertEquals(0, LyricsBlurPolicy.blurLevel(5, 5, LyricsBlurPolicy.NO_ANCHOR, 3));
        assertEquals(0, LyricsBlurPolicy.blurLevel(5, 5, 5, 0));
    }
}
