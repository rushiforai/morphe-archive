/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-18
 */

package app.morphe.extension.shared.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GmsCoreSupportCastRetryTest {
    @Test
    public void retryMultiplierKeepsStockGrowthThenStaysCapped() {
        long multiplier = 2;
        long[] expected = {4, 16, 256, 256, 256};
        for (long next : expected) {
            multiplier = GmsCoreSupport.backOffCastContextRetry(multiplier);
            assertEquals(next, multiplier);
        }
    }

    @Test
    public void retryMultiplierNeverWrapsToNoDelay() {
        // The stock squaring reaches 0 on the seventh failure, which retries the fetch without a delay.
        long multiplier = 2;
        for (int failure = 0; failure < 64; failure++) {
            multiplier = GmsCoreSupport.backOffCastContextRetry(multiplier);
            assertTrue(multiplier >= 4);
        }
        assertEquals(256, GmsCoreSupport.backOffCastContextRetry(0));
    }
}
