package dev.srwi.gintype.extension.multiglide;

import java.util.Collections;
import java.util.List;

/**
 * Touch sample, gesture token, and decoded candidate representations for MultiGlide.
 */
public final class MultiGlideInputToken {

    public static final class TouchPoint {
        public final float x;
        public final float y;
        public final long timeMs;
        public final int pointerId;

        public TouchPoint(float x, float y, long timeMs, int pointerId) {
            this.x = x;
            this.y = y;
            this.timeMs = timeMs;
            this.pointerId = pointerId;
        }
    }

    public static final class KeyContact {
        public final int code;
        public final long tEnter;
        public final long tExit;

        public KeyContact(int code, long tEnter, long tExit) {
            this.code = code;
            this.tEnter = tEnter;
            this.tExit = tExit;
        }
    }

    public static final class Dwell {
        public final int enterIdx;
        public final int exitIdx;
        public final long tEnter;
        public final long tExit;

        public Dwell(int enterIdx, int exitIdx, long tEnter, long tExit) {
            this.enterIdx = enterIdx;
            this.exitIdx = exitIdx;
            this.tEnter = tEnter;
            this.tExit = tExit;
        }
    }

    public enum Kind {
        TAP,
        SWIPE
    }

    public final Kind kind;
    public final int pointerId;
    public final int streamId; // 0 = LEFT, 1 = RIGHT, -1 = unspecified
    public final long startTimeMs;
    public final long endTimeMs;
    // For TAP:
    public final char character;
    public final float tapX;
    public final float tapY;
    // For SWIPE:
    public final List<TouchPoint> points;
    public final float pathLengthPx;
    public final List<KeyContact> keyContacts;
    public final List<Dwell> dwells;
    public final boolean softStart;
    public final boolean softEnd;

    private MultiGlideInputToken(
            Kind kind,
            int pointerId,
            int streamId,
            long startTimeMs,
            long endTimeMs,
            char character,
            float tapX,
            float tapY,
            List<TouchPoint> points,
            float pathLengthPx,
            List<KeyContact> keyContacts,
            List<Dwell> dwells,
            boolean softStart,
            boolean softEnd
    ) {
        this.kind = kind;
        this.pointerId = pointerId;
        this.streamId = streamId;
        this.startTimeMs = startTimeMs;
        this.endTimeMs = endTimeMs;
        this.character = character;
        this.tapX = tapX;
        this.tapY = tapY;
        this.points = points;
        this.pathLengthPx = pathLengthPx;
        this.keyContacts = (keyContacts != null) ? keyContacts : Collections.emptyList();
        this.dwells = (dwells != null) ? dwells : Collections.emptyList();
        this.softStart = softStart;
        this.softEnd = softEnd;
    }

    public static MultiGlideInputToken tap(
            int pointerId,
            int streamId,
            char character,
            float x,
            float y,
            long startTimeMs,
            long endTimeMs
    ) {
        return new MultiGlideInputToken(
                Kind.TAP, pointerId, streamId, startTimeMs, endTimeMs, character, x, y,
                null, 0f, Collections.emptyList(), Collections.emptyList(), false, false);
    }

    public static MultiGlideInputToken tap(
            int pointerId,
            char character,
            float x,
            float y,
            long startTimeMs,
            long endTimeMs
    ) {
        return tap(pointerId, -1, character, x, y, startTimeMs, endTimeMs);
    }

    public static MultiGlideInputToken swipe(
            int pointerId,
            int streamId,
            List<TouchPoint> points,
            float pathLengthPx,
            long startTimeMs,
            long endTimeMs,
            List<KeyContact> keyContacts,
            List<Dwell> dwells,
            boolean softStart,
            boolean softEnd
    ) {
        return new MultiGlideInputToken(
                Kind.SWIPE, pointerId, streamId, startTimeMs, endTimeMs, '\0', 0f, 0f,
                points, pathLengthPx, keyContacts, dwells, softStart, softEnd);
    }

    public static MultiGlideInputToken swipe(
            int pointerId,
            int streamId,
            List<TouchPoint> points,
            float pathLengthPx,
            long startTimeMs,
            long endTimeMs
    ) {
        return swipe(
                pointerId, streamId, points, pathLengthPx, startTimeMs, endTimeMs,
                Collections.emptyList(), Collections.emptyList(), false, false);
    }

    public static MultiGlideInputToken swipe(
            int pointerId,
            List<TouchPoint> points,
            float pathLengthPx,
            long startTimeMs,
            long endTimeMs
    ) {
        return swipe(pointerId, -1, points, pathLengthPx, startTimeMs, endTimeMs);
    }

    /**
     * Compact raw scoring factors captured during decoding so a candidate can be re-scored
     * under alternative {@code (geoExponent, freqWeightFloor)} values without re-running DTW.
     */
    public static final class ScoringFeatures {
        public final float dTotal;
        public final float geoFit;
        public final float freqNorm;
        public final float rawBigram;
        public final float keep;
        public final float saturationCap;

        public ScoringFeatures(
                float dTotal,
                float geoFit,
                float freqNorm,
                float rawBigram,
                float keep,
                float saturationCap
        ) {
            this.dTotal = dTotal;
            this.geoFit = geoFit;
            this.freqNorm = freqNorm;
            this.rawBigram = rawBigram;
            this.keep = keep;
            this.saturationCap = saturationCap;
        }

        public ScoringFeatures withKeepMultiplier(float multiplier) {
            return new ScoringFeatures(
                    dTotal, geoFit, freqNorm, rawBigram, keep * multiplier, saturationCap);
        }

        /** Recomputes the exact Kinetica candidate score under arbitrary {@code (geoExponent, freqWeightFloor)}. */
        public float rescore(float geoExponent, float freqWeightFloor) {
            float fw = freqWeightFloor + (1.0f - freqWeightFloor) * freqNorm;
            float d = (dTotal < saturationCap) ? dTotal : saturationCap;
            float geo = (float) (1.0 / Math.pow(1.0 + d, geoExponent));
            float bmApplied = rawBigram;
            if (rawBigram != 1.0f) {
                float excess = geoFit - KineticaConstants.GEO_SATURATION_KW;
                if (excess > 0f) {
                    float sat = (float) (1.0 / Math.pow(1.0 + KineticaConstants.GEO_SATURATION_KW, geoExponent));
                    float cur = (float) (1.0 / Math.pow(
                            1.0 + Math.min(excess, KineticaConstants.GEO_SATURATION_KW), geoExponent));
                    float weight = (cur - sat) / (1.0f - sat);
                    bmApplied = 1.0f + (rawBigram - 1.0f) * weight;
                }
            }
            return fw * geo * bmApplied * keep;
        }
    }

    public static final class WordCandidate implements Comparable<WordCandidate> {
        public final String word;
        public final float totalScore;
        public final float spatialScore;
        public final float frequencyScore;
        public final float bigramScore;
        public final ScoringFeatures scoringFeatures;

        public WordCandidate(
                String word,
                float totalScore,
                float spatialScore,
                float frequencyScore,
                float bigramScore
        ) {
            this(word, totalScore, spatialScore, frequencyScore, bigramScore, null);
        }

        public WordCandidate(
                String word,
                float totalScore,
                float spatialScore,
                float frequencyScore,
                float bigramScore,
                ScoringFeatures scoringFeatures
        ) {
            this.word = word;
            this.totalScore = totalScore;
            this.spatialScore = spatialScore;
            this.frequencyScore = frequencyScore;
            this.bigramScore = bigramScore;
            this.scoringFeatures = scoringFeatures;
        }

        @Override
        public int compareTo(WordCandidate other) {
            return Float.compare(other.totalScore, this.totalScore);
        }
    }
}
