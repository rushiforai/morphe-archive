package dev.jason.gboardpatches.extension.japaneseconversion;

/**
 * Decides which Mozc candidate zenz moves to the front. Only the best-scoring candidate moves, and
 * only when it beats Mozc's own first choice clearly, so predictions and the rest of Mozc's order
 * stay as they are.
 */
final class ZenzRerankPolicy {
    /**
     * Log-probability lead (nats) the zenz choice needs over Mozc's first candidate. Chosen from
     * tools/zenz-eval (1.0: +0.9% net, 5.8% harmed; 2.0: +2.1% net, 3.6% harmed); keep
     * tools/zenz-native/host-test.sh on the same value.
     */
    static final float DEFAULT_MARGIN = 2.0f;

    private final float margin;

    ZenzRerankPolicy(float margin) {
        this.margin = margin;
    }

    /** Index of the candidate to move to the front, or -1 to keep Mozc's order. */
    int promote(float[] scores) {
        // When Mozc's first candidate could not be scored (too long, say), its order stays.
        if (scores == null || scores.length < 2 || !isFinite(scores[0])) {
            return -1;
        }
        int best = 0;
        for (int i = 1; i < scores.length; i++) {
            if (isFinite(scores[i]) && scores[i] > scores[best]) {
                best = i;
            }
        }
        return best != 0 && scores[best] - scores[0] >= margin ? best : -1;
    }

    private static boolean isFinite(float value) {
        return !Float.isNaN(value) && !Float.isInfinite(value);
    }
}
