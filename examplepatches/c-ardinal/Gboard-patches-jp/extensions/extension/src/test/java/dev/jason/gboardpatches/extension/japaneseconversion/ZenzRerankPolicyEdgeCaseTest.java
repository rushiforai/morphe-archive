package dev.jason.gboardpatches.extension.japaneseconversion;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collection;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

/** The promotion rule at the shipped margin, case by case. */
@RunWith(Parameterized.class)
public final class ZenzRerankPolicyEdgeCaseTest {
    private static final float NAN = Float.NaN;
    private static final float INF = Float.NEGATIVE_INFINITY;

    @Parameterized.Parameters(name = "{0}")
    public static Collection<Object[]> cases() {
        return Arrays.asList(new Object[][] {
                {"lead exactly the margin", new float[] {-3f, -1f}, 1},
                {"lead just below the margin", new float[] {-3f, -1.01f}, -1},
                {"best is Mozc's own choice", new float[] {-1f, -3f, -5f}, -1},
                {"tie with Mozc", new float[] {-2f, -2f}, -1},
                {"best of many wins", new float[] {-9f, -6f, -1f, -4f}, 2},
                {"equal best keeps the earlier", new float[] {-9f, -1f, -1f}, 1},
                {"unscored candidate skipped", new float[] {-9f, NAN, -1f}, 2},
                {"impossible candidate skipped", new float[] {-9f, INF, -5f}, 2},
                {"Mozc's choice unscored", new float[] {NAN, -1f}, -1},
                {"Mozc's choice impossible", new float[] {INF, -1f}, -1},
                {"positive infinity ignored", new float[] {-9f, Float.POSITIVE_INFINITY}, -1},
                {"all others unscored", new float[] {-9f, NAN, NAN}, -1},
                {"empty", new float[0], -1},
        });
    }

    private final float[] scores;
    private final int expected;

    public ZenzRerankPolicyEdgeCaseTest(String name, float[] scores, int expected) {
        this.scores = scores;
        this.expected = expected;
    }

    @Test
    public void promotesAtTheDefaultMargin() {
        assertEquals(2.0f, ZenzRerankPolicy.DEFAULT_MARGIN, 0f);
        assertEquals(expected, new ZenzRerankPolicy(ZenzRerankPolicy.DEFAULT_MARGIN).promote(scores));
    }
}
