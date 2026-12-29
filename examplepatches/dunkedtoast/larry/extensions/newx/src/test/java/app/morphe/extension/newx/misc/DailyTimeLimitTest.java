package app.morphe.extension.newx.misc;

import static org.junit.Assert.*;

import org.junit.Test;

public final class DailyTimeLimitTest {
    @Test public void parsesChoices() {
        assertNull(DailyTimeLimit.limitMillis("off"));
        assertNull(DailyTimeLimit.limitMillis("junk"));
        assertNull(DailyTimeLimit.limitMillis(null));
        assertEquals(Long.valueOf(900_000), DailyTimeLimit.limitMillis("15"));
    }

    @Test public void extraTimePostponesTheLimit() {
        assertFalse(DailyTimeLimit.isReached(Long.MAX_VALUE, 0, null));
        assertTrue(DailyTimeLimit.isReached(900_000, 0, 900_000L));
        assertFalse(DailyTimeLimit.isReached(900_000, 300_000, 900_000L));
    }
}
