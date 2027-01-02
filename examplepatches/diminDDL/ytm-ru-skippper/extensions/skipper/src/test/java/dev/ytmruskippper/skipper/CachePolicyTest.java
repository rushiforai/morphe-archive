package dev.ytmruskippper.skipper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.concurrent.TimeUnit;

public class CachePolicyTest {
    private static final long DAY = TimeUnit.DAYS.toMillis(1);
    private static final long NOW = 1000 * DAY;
    private final CachePolicy policy = new CachePolicy(30 * DAY, 90 * DAY);

    @Test
    public void expiresAfterTheTimeToLiveSinceTheLastRead() {
        assertFalse(policy.isExpired(NOW, NOW - 30 * DAY));
        assertTrue(policy.isExpired(NOW, NOW - 30 * DAY - 1));
    }

    @Test
    public void oldEntriesNeedConfirmation() {
        assertFalse(policy.needsConfirmation(NOW, NOW - 90 * DAY, true));
        assertTrue(policy.needsConfirmation(NOW, NOW - 90 * DAY - 1, true));
    }

    @Test
    public void unknownCountriesNeedConfirmationSooner() {
        assertFalse(policy.needsConfirmation(NOW, NOW - 7 * DAY, false));
        assertTrue(policy.needsConfirmation(NOW, NOW - 8 * DAY, false));
        assertTrue(new CachePolicy(DAY, DAY).needsConfirmation(NOW, NOW - 2 * DAY, false));
    }

    @Test
    public void aClockSetBackNeedsConfirmation() {
        assertTrue(policy.needsConfirmation(NOW, NOW + DAY, true));
    }
}
