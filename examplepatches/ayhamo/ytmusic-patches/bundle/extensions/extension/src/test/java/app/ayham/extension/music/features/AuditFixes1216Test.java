package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

/** Regression tests for the 2026-12-16 audit's fixes in features/ (B5-3, B5-7). */
public class AuditFixes1216Test {
    /** canvas.md §3 rules 9 and 11: device + album, device, us + album, us; us once when the device is us. */
    @Test
    public void appleSearchesTheDevicesStoreThenUsWithTheAlbumFirst() {
        List<String[]> s = AppleCanvas.searches("de", "Album");
        assertEquals(4, s.size());
        assertEquals("de|Album", s.get(0)[0] + "|" + s.get(0)[1]);
        assertEquals("de|null", s.get(1)[0] + "|" + s.get(1)[1]);
        assertEquals("us|Album", s.get(2)[0] + "|" + s.get(2)[1]);
        assertEquals("us|null", s.get(3)[0] + "|" + s.get(3)[1]);
        assertEquals(1, AppleCanvas.searches("us", null).size());
        assertEquals(2, AppleCanvas.searches("us", "Album").size());
    }

    /** Rule 10: more than 5000 ms off is rejected; an unknown length never is. */
    @Test
    public void appleHitOfAnotherLengthIsRejected() {
        assertTrue(AppleCanvas.lengthMatches(200_000, 205_000));
        assertFalse(AppleCanvas.lengthMatches(200_000, 205_001));
        assertTrue(AppleCanvas.lengthMatches(-1, 205_001));
        assertTrue(AppleCanvas.lengthMatches(200_000, 0));
    }

    /** B5-7: a huge Retry-After waits the most, never a negative time. */
    @Test
    public void aHugeRetryAfterWaitsTheMost() {
        AppleCanvas.Wait w = new AppleCanvas.Wait();
        assertEquals(AppleCanvas.Wait.MAX_MS, w.tooMany(0, Long.MAX_VALUE / 10));
        assertEquals(30_000, new AppleCanvas.Wait().tooMany(0, 30));
    }

    /** PC audit 2026-12-16: 429s of requests in flight together double the wait once, not each. */
    @Test
    public void concurrent429sDoubleTheWaitOnce() {
        AppleCanvas.Wait w = new AppleCanvas.Wait();
        for (int i = 0; i < 4; i++) assertEquals(AppleCanvas.Wait.FIRST_MS, w.tooMany(0, 0));
        assertEquals(2 * AppleCanvas.Wait.FIRST_MS, w.tooMany(AppleCanvas.Wait.FIRST_MS + 1, 0));
    }
}
