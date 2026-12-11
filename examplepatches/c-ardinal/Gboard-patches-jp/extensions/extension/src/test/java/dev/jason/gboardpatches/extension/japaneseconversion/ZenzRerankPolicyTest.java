package dev.jason.gboardpatches.extension.japaneseconversion;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class ZenzRerankPolicyTest {
    private final ZenzRerankPolicy policy = new ZenzRerankPolicy(1.0f);

    @Test
    public void promotesTheBestCandidateOnlyWhenItClearlyBeatsMozcsChoice() {
        assertEquals(2, policy.promote(new float[] {-9f, -8.5f, -6f}));
        assertEquals(-1, policy.promote(new float[] {-6.5f, -6f}));
        assertEquals(-1, policy.promote(new float[] {-3f, -6f, -9f}));
    }

    @Test
    public void keepsMozcsOrderWhenScoresAreMissing() {
        assertEquals(-1, policy.promote(null));
        assertEquals(-1, policy.promote(new float[] {-1f}));
        assertEquals(-1, policy.promote(new float[] {Float.NEGATIVE_INFINITY, -1f}));
        assertEquals(-1, policy.promote(new float[] {-5f, Float.NaN}));
    }
}
