package io.github.jibrilfr.truequeue.extension.queue;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RunLimiterTest {

    @Test
    public void onlySomeRunsAreAllowedInAPeriod() {
        RunLimiter limiter = new RunLimiter(2, 100);
        assertTrue(limiter.allows(0));
        assertTrue(limiter.allows(10));
        assertFalse(limiter.allows(20));
        assertFalse(limiter.allows(99));

        // The first run is old enough.
        assertTrue(limiter.allows(100));
        assertFalse(limiter.allows(105));
        assertTrue(limiter.allows(110));
    }
}
