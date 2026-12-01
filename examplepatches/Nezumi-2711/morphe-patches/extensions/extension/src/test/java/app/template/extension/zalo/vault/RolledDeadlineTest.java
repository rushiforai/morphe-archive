package app.template.extension.zalo.vault;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Random;

import org.junit.Test;

public class RolledDeadlineTest {
    private static final long DAY = 86_400_000L;

    /** Zalo 26.11.01 {@code m34.h(now, days, msgTs)}, transcribed from the decompiled source. */
    private static boolean zaloRolled(long now, int days, long msgTs) {
        long j3 = msgTs + 25200000;
        long j4 = j3 / 86400000;
        long j5 = (now + 25200000) / 86400000;
        long j6 = j3 % 86400000;
        if (j6 + ((((j6 ^ 86400000) & ((-j6) | j6)) >> 63) & 86400000) > 0) {
            days++;
        }
        return j5 - j4 >= days;
    }

    @Test
    public void deadlineIsTheFirstMillisZaloCallsRolled() {
        Random random = new Random(7);
        long base = 1_790_000_000_000L; // 2026
        for (int i = 0; i < 2000; i++) {
            long msgTs = base + (long) (random.nextDouble() * 60 * DAY);
            if (i % 50 == 0) msgTs = msgTs - Math.floorMod(msgTs + 25_200_000L, DAY); // exactly midnight UTC+7
            int days = 1 + random.nextInt(20);
            long deadline = VaultNotifier.rolledDeadline(msgTs, days);
            assertTrue(zaloRolled(deadline, days, msgTs));
            assertFalse(zaloRolled(deadline - 1, days, msgTs));
        }
    }

    @Test
    public void afternoonMessageRollsAtMidnightAfterThresholdPlusOne() {
        // 2026-11-30 15:00 UTC+7 = 08:00 UTC; 14 days -> 2026-12-15 00:00 UTC+7 = 2026-12-14 17:00 UTC.
        long msgTs = 1_796_025_600_000L;
        assertEquals(1_797_267_600_000L, VaultNotifier.rolledDeadline(msgTs, 14));
    }
}
