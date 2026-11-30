package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LyricWordsTest {
    // "A never ending" : "A " (2), "never " (6), "ending" (6)
    private static final long[] START = {1000, 1500, 2500};
    private static final long[] END = {1400, 2300, 3500};
    private static final int[] CHARS = {2, 6, 6};

    @Test
    public void nothingSungBeforeTheFirstWord() {
        assertEquals(0f, LyricWords.sung(START, END, CHARS, 900), 1e-4f);
    }

    @Test
    public void aWordFillsAsItIsSung() {
        assertEquals(1f, LyricWords.sung(START, END, CHARS, 1200), 1e-4f);
        // halfway through "never "
        assertEquals(2f + 3f, LyricWords.sung(START, END, CHARS, 1900), 1e-4f);
    }

    @Test
    public void aGapBetweenWordsHoldsTheWordsSoFar() {
        assertEquals(8f, LyricWords.sung(START, END, CHARS, 2400), 1e-4f);
    }

    @Test
    public void theWholeLineOnceItsLastWordEnds() {
        assertEquals(14f, LyricWords.sung(START, END, CHARS, 9000), 1e-4f);
    }

    @Test
    public void aWordWithoutLengthCountsAsSungAtOnce() {
        assertEquals(3f, LyricWords.sung(new long[]{100, 200}, new long[]{100, 150}, new int[]{3, 4}, 120), 1e-4f);
    }

    @Test
    public void theSungPartIsScaledOntoTheTextShown() {
        assertEquals(5f, LyricWords.shown(7f, 14, 10), 1e-4f);
        assertEquals(10f, LyricWords.shown(20f, 14, 10), 1e-4f);
        assertEquals(0f, LyricWords.shown(3f, 0, 10), 1e-4f);
    }

    /**
     * lyrics.md §2.3 (the extension's b8a7bb8): the strip moves to the next line 340 ms early, while
     * "ending" is still sung; the outgoing line keeps filling on the clock, not jumped to whole.
     */
    @Test
    public void theOutgoingLineFinishesOnTheClock() {
        // the next line came up at 3160 ms (its start 3500 less the 340 ms lead): "ending" is 66% sung
        float f = LyricWords.finishing(START, END, CHARS, 14, 14, 1000, 3160);
        assertEquals(8f + 6f * 660 / 1000, f, 1e-3f);
        assertEquals(true, f < 14);
        // it keeps sweeping as the clock runs
        assertEquals(8f + 6f * 900 / 1000, LyricWords.finishing(START, END, CHARS, 14, 14, 1000, 3400), 1e-3f);
        // the text on screen shorter than the words: scaled as the current line is
        assertEquals((8f + 3f) * 7 / 14, LyricWords.finishing(START, END, CHARS, 14, 7, 1000, 3000), 1e-3f);
    }

    @Test
    public void theOutgoingLineSettlesOnceItsLastWordEnds() {
        assertEquals(-1f, LyricWords.finishing(START, END, CHARS, 14, 14, 1000, 3500), 0);
        assertEquals(-1f, LyricWords.finishing(START, END, CHARS, 14, 14, 1000, 9000), 0);
    }

    @Test
    public void aSeekBackBeforeTheOutgoingLineSettlesItAtOnce() {
        assertEquals(-1f, LyricWords.finishing(START, END, CHARS, 14, 14, 1000, 999), 0);
        assertEquals(-1f, LyricWords.finishing(START, END, CHARS, 14, 14, 1000, 0), 0);
    }

    @Test
    public void aLineWithoutWordTimingsIsSettled() {
        assertEquals(-1f, LyricWords.finishing(null, null, null, 0, 14, 1000, 2000), 0);
        assertEquals(-1f, LyricWords.finishing(new long[0], new long[0], new int[0], 0, 14, 1000, 2000), 0);
    }
}
