package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.util.Arrays;

/**
 * Reworked ITU-R BS.1770-4 K-weighted loudness normalizer.
 *
 * Key improvements over naive EMA normalizers:
 * 1) Runs BEFORE user EQ / Bass Boost so EQ adjustments don't fight loudness target.
 * 2) Configurable Target LUFS (-24 .. -6 LUFS).
 * 3) Quiet-intro protection: caps upward boost during low-level intros (<-38 LUFS)
 *    so subsequent drops do not slam into the limiter.
 * 4) Asymmetric slew: fast downward protection (18-30 dB/s) vs gentle upward recovery (2.2 dB/s).
 * 5) Proper reset on track change so Track B never inherits Track A's gain.
 */
final class LoudnessNormalizerStage implements DspStage {

    private static final double MIN_GAIN_DB = -15.0;
    private static final double MAX_GAIN_DB = 9.0;
    private static final double INTRO_MAX_BOOST_DB = 2.0;
    private static final double ABS_GATE_LUFS = -55.0;
    private static final double QUIET_INTRO_LUFS = -38.0;
    private static final double REL_GATE_LU = -10.0;

    private static final int SUB_BLOCK_MS = 100;
    private static final int RING_BLOCKS = 30; // 3.0s short-term window

    private static final double UP_SLEW_DB_PER_SEC = 2.2;
    private static final double DOWN_SLEW_DB_PER_SEC = 18.0;
    private static final double FAST_DOWN_SLEW_DB_PER_SEC = 32.0;
    private static final double BYPASS_SLEW_DB_PER_SEC = 36.0;

    private int sampleRate = 44100;
    private int channels = 2;
    private int blockFrames = 4410;

    // Stage 1: K-weighting high-shelf (+4 dB @ 1681.97 Hz)
    private double s1b0 = 1, s1b1, s1b2, s1a1, s1a2;
    // Stage 2: K-weighting RLB high-pass (@ 38.13 Hz)
    private double s2b0 = 1, s2b1, s2b2, s2a1, s2a2;
    private double[] s1z1 = new double[0], s1z2 = new double[0];
    private double[] s2z1 = new double[0], s2z2 = new double[0];

    private final double[] ringBlocks = new double[RING_BLOCKS];
    private int ringIdx;
    private int ringCount;

    private double blockAcc;
    private int blockSamples;
    private double integratedLufs;
    private boolean hasIntegrated;
    private long gatedActiveMs;

    private double currentGainDb;
    private double currentLinear = 1.0;
    private double linearStep;
    private int controlStride = 32;
    private int controlCountdown;

    @Override
    public void configure(int sampleRate, int channels) {
        this.sampleRate = Math.max(8000, sampleRate);
        this.channels = Math.max(1, channels);
        this.blockFrames = Math.max(160, (this.sampleRate * SUB_BLOCK_MS) / 1000);
        this.controlStride = Math.max(16, this.sampleRate / 1378); // ~0.7ms control tick

        if (s1z1.length != this.channels) {
            s1z1 = new double[this.channels];
            s1z2 = new double[this.channels];
            s2z1 = new double[this.channels];
            s2z2 = new double[this.channels];
        }
        designKWeighting(this.sampleRate);
        reset();
    }

    @Override
    public void reset() {
        clearFilters();
        Arrays.fill(ringBlocks, 0.0);
        ringIdx = 0;
        ringCount = 0;
        blockAcc = 0.0;
        blockSamples = 0;
        integratedLufs = -14.0;
        hasIntegrated = false;
        gatedActiveMs = 0L;
        currentGainDb = 0.0;
        currentLinear = 1.0;
        linearStep = 0.0;
        controlCountdown = 0;
    }

    @Override
    public void onNewTrack() {
        reset();
    }

    @Override
    public void process(double[] interleaved, int frames, int channels, AudioSettingsSnapshot params) {
        boolean enabled = params.loudnessNormEnabled;
        if (!enabled && isSettled()) {
            return;
        }
        double targetLufs = params.targetLufs;

        for (int f = 0; f < frames; f++) {
            int base = f * channels;
            double meanSq = 0.0;
            for (int c = 0; c < channels; c++) {
                double x = interleaved[base + c];
                double y1 = s1b0 * x + s1z1[c];
                s1z1[c] = s1b1 * x - s1a1 * y1 + s1z2[c];
                s1z2[c] = s1b2 * x - s1a2 * y1;

                double y2 = s2b0 * y1 + s2z1[c];
                s2z1[c] = s2b1 * y1 - s2a1 * y2 + s2z2[c];
                s2z2[c] = s2b2 * y1 - s2a2 * y2;
                meanSq += y2 * y2;
            }
            // BS.1770 channel-weighted energy: stereo = L^2 + R^2, mono = 2*M^2
            blockAcc += (2.0 / channels) * meanSq;
            blockSamples++;

            if (blockSamples >= blockFrames) {
                double p = blockAcc / blockSamples;
                blockAcc = 0.0;
                blockSamples = 0;
                pushSubBlock(p);
            }

            if (controlCountdown <= 0) {
                updateControl(enabled, targetLufs);
                controlCountdown = controlStride;
            }
            controlCountdown--;

            currentLinear += linearStep;
            double g = currentLinear;
            for (int c = 0; c < channels; c++) {
                interleaved[base + c] *= g;
            }
        }
    }

    private void pushSubBlock(double blockPower) {
        ringBlocks[ringIdx] = blockPower;
        ringIdx = (ringIdx + 1) % RING_BLOCKS;
        if (ringCount < RING_BLOCKS) ringCount++;

        // 400ms momentary loudness (last 4 x 100ms blocks)
        int mWin = Math.min(4, ringCount);
        double mSum = 0.0;
        for (int i = 0; i < mWin; i++) {
            int idx = (ringIdx - 1 - i + RING_BLOCKS) % RING_BLOCKS;
            mSum += ringBlocks[idx];
        }
        double momentaryPower = mSum / mWin;
        if (momentaryPower > 1e-12) {
            double momentaryLufs = -0.691 + 10.0 * Math.log10(momentaryPower);
            if (momentaryLufs >= ABS_GATE_LUFS) {
                if (!hasIntegrated) {
                    integratedLufs = momentaryLufs;
                    hasIntegrated = true;
                } else if (momentaryLufs >= integratedLufs + REL_GATE_LU) {
                    // Faster adapt in first ~2s, smooth steady convergence afterwards
                    double alpha = gatedActiveMs < 2000L ? 0.14 : 0.025;
                    integratedLufs += (momentaryLufs - integratedLufs) * alpha;
                }
                gatedActiveMs += SUB_BLOCK_MS;
            }
        }
    }

    private void updateControl(boolean enabled, double targetLufs) {
        double dt = (double) controlStride / sampleRate;
        if (!enabled) {
            stepGainDb(0.0, BYPASS_SLEW_DB_PER_SEC * dt, BYPASS_SLEW_DB_PER_SEC * dt);
            return;
        }
        if (!hasIntegrated) {
            linearStep = 0.0;
            return;
        }

        // Compute short-term (3.0s) and momentary (0.4s) reference to catch sudden drops quickly
        double stSum = 0.0;
        for (int i = 0; i < ringCount; i++) {
            stSum += ringBlocks[i];
        }
        double shortTermPower = ringCount > 0 ? stSum / ringCount : 0.0;
        double shortTermLufs = shortTermPower > 1e-12 ? (-0.691 + 10.0 * Math.log10(shortTermPower)) : -70.0;

        int mWin = Math.min(4, ringCount);
        double mSum = 0.0;
        for (int i = 0; i < mWin; i++) {
            int idx = (ringIdx - 1 - i + RING_BLOCKS) % RING_BLOCKS;
            mSum += ringBlocks[idx];
        }
        double momPower = mWin > 0 ? mSum / mWin : 0.0;
        double momLufs = momPower > 1e-12 ? (-0.691 + 10.0 * Math.log10(momPower)) : -70.0;

        // Protect against quiet intros blasting into drops:
        // Reference the higher of integrated vs momentary for downward protection
        double effectiveRef = Math.max(integratedLufs, Math.max(shortTermLufs, momLufs - 2.0));
        double desiredDb = targetLufs - effectiveRef;

        double maxUpAllowed = (gatedActiveMs < 1000L || integratedLufs < QUIET_INTRO_LUFS)
                ? INTRO_MAX_BOOST_DB
                : MAX_GAIN_DB;
        desiredDb = Math.max(MIN_GAIN_DB, Math.min(maxUpAllowed, desiredDb));

        double downStep = (momLufs + currentGainDb > targetLufs + 3.0)
                ? FAST_DOWN_SLEW_DB_PER_SEC * dt
                : DOWN_SLEW_DB_PER_SEC * dt;
        double upStep = UP_SLEW_DB_PER_SEC * dt;
        stepGainDb(desiredDb, upStep, downStep);
    }

    private void stepGainDb(double targetDb, double maxUp, double maxDown) {
        double diff = targetDb - currentGainDb;
        if (diff > maxUp) currentGainDb += maxUp;
        else if (diff < -maxDown) currentGainDb -= maxDown;
        else currentGainDb = targetDb;

        double nextLin = Math.pow(10.0, currentGainDb / 20.0);
        linearStep = (nextLin - currentLinear) / controlStride;
    }

    private boolean isSettled() {
        return Math.abs(currentGainDb) < 0.02 && Math.abs(linearStep) < 1e-7;
    }

    private void clearFilters() {
        Arrays.fill(s1z1, 0.0);
        Arrays.fill(s1z2, 0.0);
        Arrays.fill(s2z1, 0.0);
        Arrays.fill(s2z2, 0.0);
    }

    private void designKWeighting(int sr) {
        double f1 = Math.min(1681.97445, sr * 0.45);
        double a = Math.pow(10.0, 4.0 / 40.0);
        double w0 = 2.0 * Math.PI * f1 / sr;
        double cosW = Math.cos(w0);
        double sinW = Math.sin(w0);
        double alpha = sinW / (2.0 * 0.7071067811865476);
        double twoSqrtAAlpha = 2.0 * Math.sqrt(a) * alpha;
        double a0 = (a + 1.0) - (a - 1.0) * cosW + twoSqrtAAlpha;
        s1b0 = (a * ((a + 1.0) + (a - 1.0) * cosW + twoSqrtAAlpha)) / a0;
        s1b1 = (-2.0 * a * ((a - 1.0) + (a + 1.0) * cosW)) / a0;
        s1b2 = (a * ((a + 1.0) + (a - 1.0) * cosW - twoSqrtAAlpha)) / a0;
        s1a1 = (2.0 * ((a - 1.0) - (a + 1.0) * cosW)) / a0;
        s1a2 = ((a + 1.0) - (a - 1.0) * cosW - twoSqrtAAlpha) / a0;

        double f2 = 38.13547;
        double w2 = 2.0 * Math.PI * f2 / sr;
        double cos2 = Math.cos(w2);
        double sin2 = Math.sin(w2);
        double alpha2 = sin2 / (2.0 * 0.500327);
        double hpA0 = 1.0 + alpha2;
        s2b0 = ((1.0 + cos2) * 0.5) / hpA0;
        s2b1 = -(1.0 + cos2) / hpA0;
        s2b2 = ((1.0 + cos2) * 0.5) / hpA0;
        s2a1 = (-2.0 * cos2) / hpA0;
        s2a2 = (1.0 - alpha2) / hpA0;
    }
}
