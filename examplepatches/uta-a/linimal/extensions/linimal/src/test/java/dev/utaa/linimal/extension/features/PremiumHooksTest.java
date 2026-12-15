package dev.utaa.linimal.extension.features;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class PremiumHooksTest {
    @Test
    public void timeoutReplacesOnlyAnEnabledPromotionWithOneNotice() {
        int[] calls = {0};
        Runnable notice = () -> calls[0]++;
        assertFalse(PremiumHooks.replaceTimeoutPromotion(false, notice));
        assertEquals(0, calls[0]);
        assertTrue(PremiumHooks.replaceTimeoutPromotion(true, notice));
        assertEquals(1, calls[0]);
    }

    @Test
    public void unavailableNoticeLeavesTheOriginalDialog() {
        assertFalse(PremiumHooks.replaceTimeoutPromotion(true, () -> { throw new IllegalStateException(); }));
        assertFalse(PremiumHooks.replaceTimeoutPromotion(0));
    }
}
