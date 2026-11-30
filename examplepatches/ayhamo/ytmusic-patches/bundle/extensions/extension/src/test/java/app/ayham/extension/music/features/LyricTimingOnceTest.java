package app.ayham.extension.music.features;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** "Morphe's are for another song" is logged once per pair, not every second. */
public class LyricTimingOnceTest {
    @Test
    public void aLineIsSaidOncePerPair() {
        LyricTiming.Once once = new LyricTiming.Once();
        assertTrue(once.first("a>b"));
        for (int i = 0; i < 100; i++) assertFalse(once.first("a>b"));
        assertTrue(once.first("a>c"));
        assertFalse(once.first("a>c"));
        assertTrue(once.first("a>b"));
    }
}
