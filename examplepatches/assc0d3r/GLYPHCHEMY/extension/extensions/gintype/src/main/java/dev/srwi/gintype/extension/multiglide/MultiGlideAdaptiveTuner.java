package dev.srwi.gintype.extension.multiglide;

import android.content.SharedPreferences;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.ScoringFeatures;
import java.util.ArrayDeque;
import java.util.Locale;

/**
 * Online ringbuffer-based adaptive tuner for {@link KineticaConstants#GEO_EXPONENT} and
 * {@link KineticaConstants#FREQ_WEIGHT_FLOOR}.
 *
 * <p>Records compact {@link ScoringFeatures} pairs for accepted commits {@code (winner, runnerUp)}
 * and top-bar corrections {@code (chosen, wrongWinner)}. On corrections, evaluates small coordinate
 * steps on the combined ringbuffer and accepts a step only when total pairwise accuracy strictly
 * improves without exceeding safe bounds.
 */
public final class MultiGlideAdaptiveTuner {

    public static final int MAX_ACCEPTED_SAMPLES = 100;
    public static final int MAX_CORRECTION_SAMPLES = 100;
    public static final int MIN_CORRECTIONS_TO_TUNE = 3;

    public static final float ADAPTIVE_MIN_GEO_EXPONENT = 2.0f;
    public static final float ADAPTIVE_MAX_GEO_EXPONENT = 6.0f;
    public static final float ADAPTIVE_MIN_FREQ_WEIGHT_FLOOR = 0.10f;
    public static final float ADAPTIVE_MAX_FREQ_WEIGHT_FLOOR = 0.60f;

    private static final String FORMAT_VERSION = "v1";
    private static final float[] GEO_DELTAS = new float[] {-0.10f, -0.05f, 0.0f, 0.05f, 0.10f};
    private static final float[] FLOOR_DELTAS = new float[] {-0.02f, -0.01f, 0.0f, 0.01f, 0.02f};
    private static final double HINGE_MARGIN = 0.05;
    private static final double MIN_LOSS_IMPROVEMENT = 1e-4;
    private static final float EPS = 1e-6f;

    public static final class FeaturePair {
        public final ScoringFeatures desired;
        public final ScoringFeatures undesired;

        public FeaturePair(ScoringFeatures desired, ScoringFeatures undesired) {
            this.desired = desired;
            this.undesired = undesired;
        }
    }

    public static final class Stats {
        public final int acceptedCount;
        public final int correctionCount;
        public final int adjustmentCount;

        public Stats(int acceptedCount, int correctionCount, int adjustmentCount) {
            this.acceptedCount = acceptedCount;
            this.correctionCount = correctionCount;
            this.adjustmentCount = adjustmentCount;
        }
    }

    public static final class TuneOutcome {
        public final boolean updated;
        public final float geoExponent;
        public final float freqWeightFloor;

        public TuneOutcome(boolean updated, float geoExponent, float freqWeightFloor) {
            this.updated = updated;
            this.geoExponent = geoExponent;
            this.freqWeightFloor = freqWeightFloor;
        }
    }

    private static final MultiGlideAdaptiveTuner INSTANCE = new MultiGlideAdaptiveTuner();

    public static MultiGlideAdaptiveTuner getInstance() {
        return INSTANCE;
    }

    private final ArrayDeque<FeaturePair> accepted = new ArrayDeque<>(MAX_ACCEPTED_SAMPLES);
    private final ArrayDeque<FeaturePair> corrections = new ArrayDeque<>(MAX_CORRECTION_SAMPLES);
    private int adjustmentCount = 0;
    private boolean loadedFromPrefs = false;

    MultiGlideAdaptiveTuner() {}

    public synchronized void ensureLoaded(SharedPreferences preferences) {
        if (loadedFromPrefs || preferences == null) return;
        loadedFromPrefs = true;
        String raw = GboardMultiGlideSettings.readAdaptiveTuningBuffer(preferences);
        if (raw != null && !raw.isEmpty()) {
            deserializeInto(raw);
        }
    }

    public synchronized Stats getStats(SharedPreferences preferences) {
        ensureLoaded(preferences);
        return new Stats(accepted.size(), corrections.size(), adjustmentCount);
    }

    public synchronized void recordAccepted(
            SharedPreferences preferences,
            ScoringFeatures winner,
            ScoringFeatures runnerUp
    ) {
        if (winner == null || runnerUp == null) return;
        ensureLoaded(preferences);
        addBounded(accepted, new FeaturePair(winner, runnerUp), MAX_ACCEPTED_SAMPLES);
        if (preferences != null) {
            GboardMultiGlideSettings.writeAdaptiveTuningBuffer(preferences, serialize());
        }
    }

    /**
     * Records a user correction where {@code chosen} should have outscored {@code wrongWinner},
     * then attempts a bounded coordinate step on the combined ringbuffer.
     */
    public synchronized TuneOutcome recordCorrectionAndTune(
            SharedPreferences preferences,
            ScoringFeatures chosen,
            ScoringFeatures wrongWinner
    ) {
        if (chosen == null || wrongWinner == null) {
            float geo = preferences != null
                    ? GboardMultiGlideSettings.readAdaptiveGeoExponent(preferences)
                    : KineticaConstants.GEO_EXPONENT;
            float floor = preferences != null
                    ? GboardMultiGlideSettings.readAdaptiveFreqWeightFloor(preferences)
                    : KineticaConstants.FREQ_WEIGHT_FLOOR;
            return new TuneOutcome(false, geo, floor);
        }
        ensureLoaded(preferences);
        addBounded(corrections, new FeaturePair(chosen, wrongWinner), MAX_CORRECTION_SAMPLES);

        float currentGeo = preferences != null
                ? GboardMultiGlideSettings.readAdaptiveGeoExponent(preferences)
                : KineticaConstants.GEO_EXPONENT;
        float currentFloor = preferences != null
                ? GboardMultiGlideSettings.readAdaptiveFreqWeightFloor(preferences)
                : KineticaConstants.FREQ_WEIGHT_FLOOR;

        TuneOutcome outcome = optimizeStep(currentGeo, currentFloor);
        if (outcome.updated) {
            adjustmentCount++;
            if (preferences != null) {
                GboardMultiGlideSettings.writeAdaptiveParameters(
                        preferences, outcome.geoExponent, outcome.freqWeightFloor);
            }
        }
        if (preferences != null) {
            GboardMultiGlideSettings.writeAdaptiveTuningBuffer(preferences, serialize());
        }
        return outcome;
    }

    /** Clears ringbuffer history and resets the adjustment counter without altering sliders. */
    public synchronized void clearHistory(SharedPreferences preferences) {
        accepted.clear();
        corrections.clear();
        adjustmentCount = 0;
        loadedFromPrefs = true;
        if (preferences != null) {
            GboardMultiGlideSettings.writeAdaptiveTuningBuffer(preferences, "");
        }
    }

    /**
     * Clears ringbuffer history and resets the learned adaptive values back to the user's current
     * manual baseline values.
     */
    public synchronized boolean resetLearnedParametersAndHistory(SharedPreferences preferences) {
        clearHistory(preferences);
        if (preferences == null) return false;
        return GboardMultiGlideSettings.writeAdaptiveParameters(
                preferences,
                GboardMultiGlideSettings.readGeoExponent(preferences),
                GboardMultiGlideSettings.readFreqWeightFloor(preferences));
    }

    /**
     * Evaluates small steps around {@code (currentGeo, currentFloor)} against the combined
     * ringbuffer and returns an updated pair only when total wins strictly increase.
     */
    synchronized TuneOutcome optimizeStep(float currentGeo, float currentFloor) {
        if (corrections.size() < MIN_CORRECTIONS_TO_TUNE) {
            return new TuneOutcome(false, currentGeo, currentFloor);
        }

        float minGeo = Math.max(
                GboardMultiGlideSettings.MIN_GEO_EXPONENT,
                Math.min(currentGeo, ADAPTIVE_MIN_GEO_EXPONENT));
        float maxGeo = Math.min(
                GboardMultiGlideSettings.MAX_GEO_EXPONENT,
                Math.max(currentGeo, ADAPTIVE_MAX_GEO_EXPONENT));
        float minFloor = Math.max(
                GboardMultiGlideSettings.MIN_FREQ_WEIGHT_FLOOR,
                Math.min(currentFloor, ADAPTIVE_MIN_FREQ_WEIGHT_FLOOR));
        float maxFloor = Math.min(
                GboardMultiGlideSettings.MAX_FREQ_WEIGHT_FLOOR,
                Math.max(currentFloor, ADAPTIVE_MAX_FREQ_WEIGHT_FLOOR));

        int baseWins = countWins(currentGeo, currentFloor);
        double baseCorrLoss = hingeLossOf(corrections, currentGeo, currentFloor);
        double baseLoss = hingeLossOf(accepted, currentGeo, currentFloor) + baseCorrLoss;
        int bestWins = baseWins;
        double bestLoss = baseLoss;
        float bestGeo = currentGeo;
        float bestFloor = currentFloor;
        boolean foundBetter = false;

        for (float dg : GEO_DELTAS) {
            for (float df : FLOOR_DELTAS) {
                if (dg == 0f && df == 0f) continue;
                float candGeo = round2(clamp(currentGeo + dg, minGeo, maxGeo));
                float candFloor = round2(clamp(currentFloor + df, minFloor, maxFloor));
                if (Math.abs(candGeo - currentGeo) < EPS && Math.abs(candFloor - currentFloor) < EPS) {
                    continue;
                }
                int wins = countWins(candGeo, candFloor);
                if (wins < baseWins) continue; // Hard non-regression guard
                double corrLoss = hingeLossOf(corrections, candGeo, candFloor);
                double loss = hingeLossOf(accepted, candGeo, candFloor) + corrLoss;
                boolean strictlyBetter = (wins > bestWins)
                        || (wins == bestWins
                                && loss < bestLoss - MIN_LOSS_IMPROVEMENT
                                && (wins > baseWins || corrLoss < baseCorrLoss - MIN_LOSS_IMPROVEMENT));
                if (strictlyBetter) {
                    bestWins = wins;
                    bestLoss = loss;
                    bestGeo = candGeo;
                    bestFloor = candFloor;
                    foundBetter = true;
                }
            }
        }

        return new TuneOutcome(foundBetter, bestGeo, bestFloor);
    }

    private int countWins(float geoExponent, float freqWeightFloor) {
        int wins = 0;
        for (FeaturePair pair : accepted) {
            if (pair.desired.rescore(geoExponent, freqWeightFloor)
                    > pair.undesired.rescore(geoExponent, freqWeightFloor)) {
                wins++;
            }
        }
        for (FeaturePair pair : corrections) {
            if (pair.desired.rescore(geoExponent, freqWeightFloor)
                    > pair.undesired.rescore(geoExponent, freqWeightFloor)) {
                wins++;
            }
        }
        return wins;
    }

    private static double hingeLossOf(
            ArrayDeque<FeaturePair> pairs, float geoExponent, float freqWeightFloor) {
        double sum = 0.0;
        for (FeaturePair pair : pairs) {
            sum += hingeLoss(pair, geoExponent, freqWeightFloor);
        }
        return sum;
    }

    private static double hingeLoss(FeaturePair pair, float geoExponent, float freqWeightFloor) {
        float sGood = Math.max(1e-9f, pair.desired.rescore(geoExponent, freqWeightFloor));
        float sBad = Math.max(1e-9f, pair.undesired.rescore(geoExponent, freqWeightFloor));
        double margin = Math.log(sGood / (double) sBad);
        double deficit = HINGE_MARGIN - margin;
        if (deficit <= 0.0) return 0.0;
        return Math.min(deficit, 1.0);
    }

    private static void addBounded(ArrayDeque<FeaturePair> deque, FeaturePair pair, int maxSize) {
        while (deque.size() >= maxSize) {
            deque.pollFirst();
        }
        deque.addLast(pair);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float round2(float value) {
        return Math.round(value * 100f) / 100f;
    }

    synchronized String serialize() {
        StringBuilder sb = new StringBuilder(256);
        sb.append(FORMAT_VERSION).append('|').append(adjustmentCount).append('|');
        appendPairs(sb, accepted);
        sb.append('|');
        appendPairs(sb, corrections);
        return sb.toString();
    }

    private static void appendPairs(StringBuilder sb, ArrayDeque<FeaturePair> deque) {
        boolean first = true;
        for (FeaturePair pair : deque) {
            if (!first) sb.append(';');
            first = false;
            appendFeatures(sb, pair.desired);
            sb.append(',');
            appendFeatures(sb, pair.undesired);
        }
    }

    private static void appendFeatures(StringBuilder sb, ScoringFeatures f) {
        sb.append(fmt(f.dTotal)).append(',')
                .append(fmt(f.geoFit)).append(',')
                .append(fmt(f.freqNorm)).append(',')
                .append(fmt(f.rawBigram)).append(',')
                .append(fmt(f.keep)).append(',')
                .append(Float.isInfinite(f.saturationCap) ? "I" : fmt(f.saturationCap));
    }

    private static String fmt(float v) {
        return String.format(Locale.US, "%.4f", v);
    }

    synchronized void deserializeInto(String raw) {
        accepted.clear();
        corrections.clear();
        adjustmentCount = 0;
        if (raw == null || raw.isEmpty()) return;
        String[] parts = raw.split("\\|", -1);
        if (parts.length != 4 || !FORMAT_VERSION.equals(parts[0])) return;
        try {
            adjustmentCount = Math.max(0, Integer.parseInt(parts[1]));
        } catch (NumberFormatException ignored) {
            adjustmentCount = 0;
        }
        parsePairs(parts[2], accepted, MAX_ACCEPTED_SAMPLES);
        parsePairs(parts[3], corrections, MAX_CORRECTION_SAMPLES);
    }

    private static void parsePairs(String encoded, ArrayDeque<FeaturePair> out, int maxSize) {
        if (encoded == null || encoded.isEmpty()) return;
        String[] items = encoded.split(";");
        for (String item : items) {
            if (item.isEmpty()) continue;
            String[] nums = item.split(",");
            if (nums.length != 12) continue;
            try {
                ScoringFeatures a = parseFeatures(nums, 0);
                ScoringFeatures b = parseFeatures(nums, 6);
                addBounded(out, new FeaturePair(a, b), maxSize);
            } catch (NumberFormatException ignored) {
                // Skip malformed entry
            }
        }
    }

    private static ScoringFeatures parseFeatures(String[] nums, int offset) {
        float dTotal = Float.parseFloat(nums[offset]);
        float geoFit = Float.parseFloat(nums[offset + 1]);
        float freqNorm = Float.parseFloat(nums[offset + 2]);
        float rawBigram = Float.parseFloat(nums[offset + 3]);
        float keep = Float.parseFloat(nums[offset + 4]);
        String satStr = nums[offset + 5];
        float sat = "I".equals(satStr) ? Float.POSITIVE_INFINITY : Float.parseFloat(satStr);
        return new ScoringFeatures(dTotal, geoFit, freqNorm, rawBigram, keep, sat);
    }
}
