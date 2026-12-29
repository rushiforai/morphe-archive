package dev.materialtidal.extension.tidal.smartdj;

/**
 * Pure-Java acoustic window analyzer for Smart DJ AutoMix.
 *
 * <p>Stage 1 metrics (always fast, zero overhead): silence/fade intro cue & outro trim points,
 * RMS loudness, sub-200 Hz bass ratio, and 300–3800 Hz Mid/Side vocal presence.
 *
 * <p>Stage 2 metrics (optional): onset-autocorrelation BPM + downbeat phase tracking and
 * 36-bin Goertzel Chroma + Krumhansl-Schmuckler Camelot Wheel key detection (1A–12B).
 */
public final class SmartDjAudioAnalyzer {

    private static final float INTRO_THRESHOLD_RMS = 0.010f;   // ~ -40 dBFS
    private static final float INTRO_STRONG_RMS = 0.020f;      // ~ -34 dBFS
    private static final float OUTRO_THRESHOLD_RMS = 0.01585f; // ~ -36 dBFS
    private static final long INTRO_BACKOFF_MS = 60L;
    private static final long MAX_INTRO_CUE_MS = 8000L;
    private static final long MAX_OUTRO_TRIM_MS = 10000L;

    // Krumhansl-Schmuckler tonal profiles (C..B)
    private static final double[] KS_MAJOR = {
            6.35, 2.23, 3.48, 2.33, 4.38, 4.09, 2.52, 5.19, 2.39, 3.66, 2.29, 2.88
    };
    private static final double[] KS_MINOR = {
            6.33, 2.68, 3.52, 5.38, 2.60, 3.53, 2.54, 4.75, 3.98, 2.69, 3.34, 3.17
    };

    // Pitch class (0=C..11=B) -> Camelot Wheel number (1..12)
    private static final int[] CAMELOT_MAJOR_BY_PC = {8, 3, 10, 5, 12, 7, 2, 9, 4, 11, 6, 1};
    private static final int[] CAMELOT_MINOR_BY_PC = {5, 12, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10};

    public static final class WindowResult {
        public final float bpm;
        public final float bpmConfidence;
        public final long beatPhaseMs;
        public final int camelotNumber;
        public final boolean camelotMajor;
        public final float keyConfidence;
        public final long cueOrTrimMs;
        public final float bassEnergy;
        public final float vocalPresence;
        public final float loudnessRms;

        WindowResult(
                float bpm,
                float bpmConfidence,
                long beatPhaseMs,
                int camelotNumber,
                boolean camelotMajor,
                float keyConfidence,
                long cueOrTrimMs,
                float bassEnergy,
                float vocalPresence,
                float loudnessRms
        ) {
            this.bpm = bpm;
            this.bpmConfidence = bpmConfidence;
            this.beatPhaseMs = beatPhaseMs;
            this.camelotNumber = camelotNumber;
            this.camelotMajor = camelotMajor;
            this.keyConfidence = keyConfidence;
            this.cueOrTrimMs = cueOrTrimMs;
            this.bassEnergy = bassEnergy;
            this.vocalPresence = vocalPresence;
            this.loudnessRms = loudnessRms;
        }
    }

    private SmartDjAudioAnalyzer() {
    }

    public static WindowResult analyzeIntroWindow(
            float[] left,
            float[] right,
            int sampleRate,
            boolean enableBeatKey
    ) {
        int n = safeLength(left, right);
        if (n <= 0 || sampleRate <= 0) {
            return emptyResult();
        }
        float[] r = (right != null && right.length >= n) ? right : left;

        int frameLen = Math.max(1, sampleRate / 20); // 50 ms frames
        int frameCount = n / frameLen;
        long introCueMs = 0L;
        int consecutiveAbove = 0;
        for (int f = 0; f < frameCount; f++) {
            float rms = computeFrameRms(left, r, f * frameLen, frameLen);
            if (rms >= INTRO_STRONG_RMS) {
                long rawMs = (long) (f * 50L);
                introCueMs = Math.max(0L, rawMs - INTRO_BACKOFF_MS);
                break;
            } else if (rms >= INTRO_THRESHOLD_RMS) {
                consecutiveAbove++;
                if (consecutiveAbove >= 2) {
                    long rawMs = (long) ((f - 1) * 50L);
                    introCueMs = Math.max(0L, rawMs - INTRO_BACKOFF_MS);
                    break;
                }
            } else {
                consecutiveAbove = 0;
            }
        }
        if (introCueMs > MAX_INTRO_CUE_MS) {
            introCueMs = MAX_INTRO_CUE_MS;
        }

        // Compute spectral energy summaries over the active (post-cue) part of the window.
        int activeStart = (int) Math.min(n - 1, (introCueMs * sampleRate) / 1000L);
        EnergyMetrics energy = computeEnergyMetrics(left, r, activeStart, n, sampleRate);

        float bpm = 0f;
        float bpmConf = 0f;
        long firstDownbeatMs = introCueMs;
        int camNum = 0;
        boolean camMaj = true;
        float keyConf = 0f;

        if (enableBeatKey && (n - activeStart) >= sampleRate * 2) {
            TempoResult tempo = estimateTempo(left, r, activeStart, n, sampleRate);
            bpm = tempo.bpm;
            bpmConf = tempo.confidence;
            firstDownbeatMs = Math.max(0L, tempo.phaseMs);

            KeyResult key = estimateKey(left, r, activeStart, n, sampleRate);
            camNum = key.camelotNumber;
            camMaj = key.camelotMajor;
            keyConf = key.confidence;
        }

        return new WindowResult(
                bpm, bpmConf, firstDownbeatMs,
                camNum, camMaj, keyConf,
                introCueMs,
                energy.bassRatio,
                energy.vocalPresence,
                energy.rms
        );
    }

    public static WindowResult analyzeOutroWindow(
            float[] left,
            float[] right,
            int sampleRate,
            long windowStartMs,
            boolean enableBeatKey
    ) {
        int n = safeLength(left, right);
        if (n <= 0 || sampleRate <= 0) {
            return emptyResult();
        }
        float[] r = (right != null && right.length >= n) ? right : left;

        int frameLen = Math.max(1, sampleRate / 20); // 50 ms frames
        int frameCount = n / frameLen;
        int lastActiveFrame = frameCount - 1;
        while (lastActiveFrame >= 0) {
            float rms = computeFrameRms(left, r, lastActiveFrame * frameLen, frameLen);
            if (rms >= OUTRO_THRESHOLD_RMS) {
                break;
            }
            lastActiveFrame--;
        }
        long outroTrimMs;
        if (lastActiveFrame < 0) {
            outroTrimMs = Math.min(MAX_OUTRO_TRIM_MS, (n * 1000L) / sampleRate);
        } else {
            int trailingSilentFrames = Math.max(0, (frameCount - 1) - lastActiveFrame);
            outroTrimMs = Math.min(MAX_OUTRO_TRIM_MS, trailingSilentFrames * 50L);
        }

        int activeEnd = Math.max(1, (lastActiveFrame + 1) * frameLen);
        if (activeEnd > n) activeEnd = n;
        EnergyMetrics energy = computeEnergyMetrics(left, r, 0, activeEnd, sampleRate);

        float bpm = 0f;
        float bpmConf = 0f;
        long lastDownbeatMs = windowStartMs + (activeEnd * 1000L) / sampleRate;
        int camNum = 0;
        boolean camMaj = true;
        float keyConf = 0f;

        if (enableBeatKey && activeEnd >= sampleRate * 2) {
            TempoResult tempo = estimateTempo(left, r, 0, activeEnd, sampleRate);
            bpm = tempo.bpm;
            bpmConf = tempo.confidence;
            if (tempo.bpm >= 50f) {
                long beatPeriodMs = Math.round(60000.0 / tempo.bpm);
                long endMs = (activeEnd * 1000L) / sampleRate;
                long relPhase = tempo.phaseMs % Math.max(1L, beatPeriodMs);
                long k = Math.max(0L, (endMs - relPhase) / Math.max(1L, beatPeriodMs));
                lastDownbeatMs = Math.max(0L, windowStartMs) + relPhase + k * beatPeriodMs;
            }

            KeyResult key = estimateKey(left, r, 0, activeEnd, sampleRate);
            camNum = key.camelotNumber;
            camMaj = key.camelotMajor;
            keyConf = key.confidence;
        }

        return new WindowResult(
                bpm, bpmConf, lastDownbeatMs,
                camNum, camMaj, keyConf,
                outroTrimMs,
                energy.bassRatio,
                energy.vocalPresence,
                energy.rms
        );
    }

    public static SmartDjTrackProfile combineTrackProfile(
            String trackId,
            long totalDurationMs,
            WindowResult intro,
            WindowResult outro
    ) {
        WindowResult in = intro != null ? intro : emptyResult();
        WindowResult out = outro != null ? outro : emptyResult();

        float bpm;
        float bpmConf;
        if (in.bpmConfidence >= out.bpmConfidence) {
            bpm = in.bpm;
            bpmConf = in.bpmConfidence;
        } else {
            bpm = out.bpm;
            bpmConf = out.bpmConfidence;
        }
        // Boost confidence slightly when intro and outro agree within 3%
        if (in.bpm >= 50f && out.bpm >= 50f) {
            float rel = Math.abs(in.bpm - out.bpm) / Math.max(in.bpm, out.bpm);
            if (rel <= 0.03f) {
                bpm = 0.5f * (in.bpm + out.bpm);
                bpmConf = Math.min(1f, Math.max(in.bpmConfidence, out.bpmConfidence) + 0.12f);
            }
        }

        int camNum;
        boolean camMaj;
        float keyConf;
        if (in.keyConfidence >= out.keyConfidence) {
            camNum = in.camelotNumber;
            camMaj = in.camelotMajor;
            keyConf = in.keyConfidence;
        } else {
            camNum = out.camelotNumber;
            camMaj = out.camelotMajor;
            keyConf = out.keyConfidence;
        }

        float rms = Math.max(in.loudnessRms, out.loudnessRms);

        return new SmartDjTrackProfile(
                trackId,
                bpm,
                bpmConf,
                in.beatPhaseMs,
                out.beatPhaseMs,
                camNum,
                camMaj,
                keyConf,
                in.cueOrTrimMs,
                out.cueOrTrimMs,
                out.bassEnergy,
                in.bassEnergy,
                out.vocalPresence,
                in.vocalPresence,
                rms,
                totalDurationMs,
                false
        );
    }

    private static int safeLength(float[] left, float[] right) {
        if (left == null || left.length == 0) {
            return 0;
        }
        if (right != null && right.length > 0 && right.length < left.length) {
            return right.length;
        }
        return left.length;
    }

    private static float computeFrameRms(float[] l, float[] r, int offset, int len) {
        double sum = 0.0;
        int end = offset + len;
        for (int i = offset; i < end; i++) {
            float m = 0.5f * (l[i] + r[i]);
            sum += m * m;
        }
        return (float) Math.sqrt(sum / Math.max(1, len));
    }

    private static final class EnergyMetrics {
        final float rms;
        final float bassRatio;
        final float vocalPresence;

        EnergyMetrics(float rms, float bassRatio, float vocalPresence) {
            this.rms = rms;
            this.bassRatio = bassRatio;
            this.vocalPresence = vocalPresence;
        }
    }

    private static EnergyMetrics computeEnergyMetrics(
            float[] l,
            float[] r,
            int start,
            int end,
            int sampleRate
    ) {
        int len = end - start;
        if (len <= 0) {
            return new EnergyMetrics(0f, 0f, 0f);
        }

        // 1-pole low-pass at 200 Hz for bass energy ratio
        float alpha = (float) (1.0 - Math.exp(-2.0 * Math.PI * 200.0 / sampleRate));
        float lp = 0f;

        // 2nd-order bandpass at 1350 Hz, Q = 0.72 for vocal formant mid-band
        double w0 = 2.0 * Math.PI * 1350.0 / sampleRate;
        double sinW = Math.sin(w0);
        double cosW = Math.cos(w0);
        double bwAlpha = sinW / (2.0 * 0.72);
        double a0 = 1.0 + bwAlpha;
        double b0 = bwAlpha / a0;
        double b2 = -bwAlpha / a0;
        double a1 = (-2.0 * cosW) / a0;
        double a2 = (1.0 - bwAlpha) / a0;
        double x1 = 0.0, x2 = 0.0, y1 = 0.0, y2 = 0.0;

        double totalSum = 0.0;
        double bassSum = 0.0;
        double vocalMidSum = 0.0;
        double sideSum = 0.0;

        for (int i = start; i < end; i++) {
            float mid = 0.5f * (l[i] + r[i]);
            float side = 0.5f * (l[i] - r[i]);
            lp += alpha * (mid - lp);

            double y = b0 * mid + b2 * x2 - a1 * y1 - a2 * y2;
            x2 = x1;
            x1 = mid;
            y2 = y1;
            y1 = y;

            totalSum += mid * mid + side * side;
            bassSum += lp * lp;
            vocalMidSum += y * y;
            sideSum += side * side;
        }

        float rms = (float) Math.sqrt(totalSum / len);
        float bassRatio = totalSum > 1e-10 ? clamp01((float) Math.sqrt(bassSum / totalSum)) : 0f;
        float denom = (float) Math.sqrt(vocalMidSum + sideSum + 1e-10);
        float vocalRatio = clamp01((float) (Math.sqrt(vocalMidSum) / denom));
        // Scale down slightly if window is nearly silent
        if (rms < 0.01f) {
            vocalRatio = 0f;
            bassRatio = 0f;
        }
        return new EnergyMetrics(clamp01(rms), bassRatio, vocalRatio);
    }

    private static final class TempoResult {
        final float bpm;
        final float confidence;
        final long phaseMs;

        TempoResult(float bpm, float confidence, long phaseMs) {
            this.bpm = bpm;
            this.confidence = confidence;
            this.phaseMs = phaseMs;
        }
    }

    private static TempoResult estimateTempo(float[] l, float[] r, int start, int end, int sampleRate) {
        final int hop = 512;
        int len = end - start;
        int numFrames = len / hop;
        if (numFrames < 64) {
            return new TempoResult(0f, 0f, start * 1000L / sampleRate);
        }

        float alpha = (float) (1.0 - Math.exp(-2.0 * Math.PI * 180.0 / sampleRate));
        float lp = 0f;

        float[] flux = new float[numFrames];
        float prevBass = 0f;
        float prevFull = 0f;
        float maxFlux = 0f;

        for (int f = 0; f < numFrames; f++) {
            int off = start + f * hop;
            double bassAcc = 0.0;
            double fullAcc = 0.0;
            for (int i = 0; i < hop; i++) {
                float mid = 0.5f * (l[off + i] + r[off + i]);
                lp += alpha * (mid - lp);
                bassAcc += lp * lp;
                fullAcc += mid * mid;
            }
            float bassEnv = (float) Math.sqrt(bassAcc / hop);
            float fullEnv = (float) Math.sqrt(fullAcc / hop);
            float onset = Math.max(0f, bassEnv - prevBass) * 1.4f + Math.max(0f, fullEnv - prevFull) * 0.6f;
            flux[f] = onset;
            if (onset > maxFlux) maxFlux = onset;
            prevBass = bassEnv;
            prevFull = fullEnv;
        }

        if (maxFlux < 1e-4f) {
            return new TempoResult(0f, 0f, start * 1000L / sampleRate);
        }
        double mean = 0.0;
        for (int f = 0; f < numFrames; f++) {
            flux[f] /= maxFlux;
            mean += flux[f];
        }
        mean /= numFrames;
        double var = 0.0;
        for (int f = 0; f < numFrames; f++) {
            flux[f] = (float) Math.max(0.0, flux[f] - mean * 0.5);
            var += flux[f] * flux[f];
        }
        if (var < 1e-5) {
            return new TempoResult(0f, 0f, start * 1000L / sampleRate);
        }

        double fps = (double) sampleRate / hop;
        int minLag = Math.max(4, (int) Math.floor((60.0 / 175.0) * fps));
        int maxLag = Math.min(numFrames / 2, (int) Math.ceil((60.0 / 70.0) * fps));
        if (maxLag <= minLag + 2) {
            return new TempoResult(0f, 0f, start * 1000L / sampleRate);
        }

        double[] rawScores = new double[maxLag + 1];
        double[] weightedScores = new double[maxLag + 1];
        int bestLag = minLag;
        double bestWeighted = -1.0;

        for (int lag = minLag; lag <= maxLag; lag++) {
            double sum = 0.0;
            int count = numFrames - lag;
            for (int f = 0; f < count; f++) {
                sum += flux[f] * flux[f + lag];
            }
            double ac = sum / Math.max(1, count);
            rawScores[lag] = ac;
            double candBpm = (60.0 * fps) / lag;
            double z = (candBpm - 120.0) / 48.0;
            double prior = Math.exp(-0.5 * z * z);
            double score = ac * (0.65 + 0.35 * prior);
            weightedScores[lag] = score;
            if (score > bestWeighted) {
                bestWeighted = score;
                bestLag = lag;
            }
        }

        // Parabolic peak refinement
        double refinedLag = bestLag;
        if (bestLag > minLag && bestLag < maxLag) {
            double y0 = weightedScores[bestLag - 1];
            double y1 = weightedScores[bestLag];
            double y2 = weightedScores[bestLag + 1];
            double denom = (y0 - 2.0 * y1 + y2);
            if (Math.abs(denom) > 1e-9) {
                double delta = 0.5 * (y0 - y2) / denom;
                if (delta > -0.5 && delta < 0.5) {
                    refinedLag = bestLag + delta;
                }
            }
        }

        float bpm = (float) ((60.0 * fps) / Math.max(1.0, refinedLag));
        double zeroLag = var / numFrames;
        float confidence = clamp01((float) (rawScores[bestLag] / Math.max(1e-6, zeroLag * 0.45)));

        // Phase correlation via impulse comb at best beat period
        int lagInt = Math.max(1, (int) Math.round(refinedLag));
        int bestPhase = 0;
        double bestPhaseScore = -1.0;
        for (int p = 0; p < lagInt; p++) {
            double acc = 0.0;
            for (int f = p; f < numFrames; f += lagInt) {
                acc += flux[f];
            }
            if (acc > bestPhaseScore) {
                bestPhaseScore = acc;
                bestPhase = p;
            }
        }
        long phaseMs = ((long) (start + bestPhase * hop) * 1000L) / sampleRate;
        return new TempoResult(bpm, confidence, phaseMs);
    }

    private static final class KeyResult {
        final int camelotNumber;
        final boolean camelotMajor;
        final float confidence;

        KeyResult(int camelotNumber, boolean camelotMajor, float confidence) {
            this.camelotNumber = camelotNumber;
            this.camelotMajor = camelotMajor;
            this.confidence = confidence;
        }
    }

    /**
     * 36-bin Goertzel bank (C3..B5, MIDI 48..83) folded into a 12-bin Chroma vector,
     * correlated against Krumhansl-Schmuckler major & minor templates.
     */
    private static KeyResult estimateKey(float[] l, float[] r, int start, int end, int sampleRate) {
        int available = end - start;
        int blockLen = Math.min(available, Math.max(4096, Math.min(16384, sampleRate / 2)));
        // Sample up to 6 evenly spaced analysis frames for stability and speed
        int numSlices = Math.min(6, Math.max(1, available / blockLen));
        double[] chroma = new double[12];

        for (int s = 0; s < numSlices; s++) {
            int offset = start + (numSlices == 1 ? 0 : (int) (((long) s * (available - blockLen)) / (numSlices - 1)));
            // Compute windowed magnitudes for MIDI 48 (C3) .. 83 (B5)
            for (int midi = 48; midi <= 83; midi++) {
                double freq = 440.0 * Math.pow(2.0, (midi - 69) / 12.0);
                if (freq >= sampleRate * 0.45) {
                    continue;
                }
                double omega = 2.0 * Math.PI * freq / sampleRate;
                double coeff = 2.0 * Math.cos(omega);
                double q1 = 0.0;
                double q2 = 0.0;
                for (int i = 0; i < blockLen; i++) {
                    double hann = 0.5 - 0.5 * Math.cos((2.0 * Math.PI * i) / (blockLen - 1));
                    double x = 0.5 * (l[offset + i] + r[offset + i]) * hann;
                    double q0 = coeff * q1 - q2 + x;
                    q2 = q1;
                    q1 = q0;
                }
                double power = q1 * q1 + q2 * q2 - coeff * q1 * q2;
                if (power > 0.0) {
                    chroma[midi % 12] += Math.sqrt(power);
                }
            }
        }

        double maxChroma = 0.0;
        for (int i = 0; i < 12; i++) {
            if (chroma[i] > maxChroma) maxChroma = chroma[i];
        }
        if (maxChroma < 1e-4) {
            return new KeyResult(0, true, 0f);
        }
        for (int i = 0; i < 12; i++) {
            chroma[i] /= maxChroma;
        }

        double bestCorr = -2.0;
        double secondCorr = -2.0;
        int bestPc = 0;
        boolean bestMajor = true;

        for (int pc = 0; pc < 12; pc++) {
            double cMaj = pearsonRotated(chroma, KS_MAJOR, pc);
            if (cMaj > bestCorr) {
                secondCorr = bestCorr;
                bestCorr = cMaj;
                bestPc = pc;
                bestMajor = true;
            } else if (cMaj > secondCorr) {
                secondCorr = cMaj;
            }

            double cMin = pearsonRotated(chroma, KS_MINOR, pc);
            if (cMin > bestCorr) {
                secondCorr = bestCorr;
                bestCorr = cMin;
                bestPc = pc;
                bestMajor = false;
            } else if (cMin > secondCorr) {
                secondCorr = cMin;
            }
        }

        int camelot = bestMajor ? CAMELOT_MAJOR_BY_PC[bestPc] : CAMELOT_MINOR_BY_PC[bestPc];
        float strength = clamp01((float) bestCorr);
        float margin = clamp01((float) ((bestCorr - secondCorr) * 2.5));
        float confidence = clamp01(strength * 0.70f + margin * 0.30f);
        return new KeyResult(camelot, bestMajor, confidence);
    }

    private static double pearsonRotated(double[] chroma, double[] template, int shift) {
        double meanA = 0.0, meanB = 0.0;
        for (int i = 0; i < 12; i++) {
            meanA += chroma[(i + shift) % 12];
            meanB += template[i];
        }
        meanA /= 12.0;
        meanB /= 12.0;
        double num = 0.0, denA = 0.0, denB = 0.0;
        for (int i = 0; i < 12; i++) {
            double da = chroma[(i + shift) % 12] - meanA;
            double db = template[i] - meanB;
            num += da * db;
            denA += da * da;
            denB += db * db;
        }
        double denom = Math.sqrt(denA * denB);
        return denom > 1e-12 ? num / denom : 0.0;
    }

    private static WindowResult emptyResult() {
        return new WindowResult(0f, 0f, 0L, 0, true, 0f, 0L, 0f, 0f, 0f);
    }

    private static float clamp01(float v) {
        if (Float.isNaN(v) || v <= 0f) return 0f;
        if (v >= 1f) return 1f;
        return v;
    }
}
