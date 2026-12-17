package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

/** apple-analysis.md rule 7: after a 429, no Apple catalog request for 5 min, doubling to 1 h, normal again after an answer. */
public class AppleWaitTest {
    private static final long MIN = 60_000L;

    private static boolean waits(AppleCanvas.Wait w, long now) {
        try {
            w.check(now);
            return false;
        } catch (IllegalStateException e) {
            return true;
        }
    }

    @Test
    public void fiveMinutesThenDoublingThenNormalAfterAnAnswer() {
        AppleCanvas.Wait w = new AppleCanvas.Wait();
        long now = 1_763_400_000_000L;
        assertEquals(false, waits(w, now));
        assertEquals(5 * MIN, w.tooMany(now, 0));          // the 429
        now += 4 * MIN;
        assertEquals(true, waits(w, now));                 // 4 min on: not asked
        now += 2 * MIN;
        assertEquals(false, waits(w, now));                // 6 min: asked
        assertEquals(10 * MIN, w.tooMany(now, 0));         // a 429 again: 10 min
        now += 9 * MIN;
        assertEquals(true, waits(w, now));
        now += 2 * MIN;
        assertEquals(false, waits(w, now));                // 11 min: asked, an answer
        w.answered();
        assertEquals(false, waits(w, now));
        assertEquals(5 * MIN, w.tooMany(now, 0));          // the wait starts from 5 min again
        assertEquals(true, waits(w, now + 5 * MIN - 1));
        assertEquals(false, waits(w, now + 5 * MIN));
    }

    @Test
    public void neverMoreThanAnHour() {
        AppleCanvas.Wait w = new AppleCanvas.Wait();
        long now = 0, last = 0;
        // each 429 after the last wait ended (ones in flight together count once: PC audit 2026-12-16)
        for (int i = 0; i < 10; i++) {
            last = w.tooMany(now, 0);
            now += last;
        }
        assertEquals(60 * MIN, last);
    }

    @Test
    public void applesRetryAfterWinsCappedAtAnHour() {
        AppleCanvas.Wait w = new AppleCanvas.Wait();
        assertEquals(120_000L, w.tooMany(0, 120));
        assertEquals(true, waits(w, 119_999));
        assertEquals(false, waits(w, 120_000));
        assertEquals(60 * MIN, w.tooMany(0, 99_999));
    }

    @Test
    public void aLookupDuringTheWaitFailsAsAFailureNotAMiss() {
        AppleCanvas.Wait w = new AppleCanvas.Wait();
        w.tooMany(0, 0);
        try {
            w.check(1);
            fail("asked Apple during the wait");
        } catch (IllegalStateException e) {
            assertEquals("Apple Music asks us to wait (too many requests)", e.getMessage());
        }
    }
}
