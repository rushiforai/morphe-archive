package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.util.Arrays;

/**
 * Stereo-linked Soft-Knee Dynamic Range Compressor + True Sliding-Window 2.5ms Look-Ahead Master Peak Limiter.
 */
final class CompressorAndLimiterStage implements DspStage {

    private static final double HARD_SAFETY_CEILING = 0.990;
    private static final double COMP_KNEE_DB = 4.5;

    private int sampleRate = 44100;
    private int channels = 2;
    private int glideFrames = 882;

    private double compAttackCoef, compReleaseCoef;
    private double compEnvDb = -96.0;
    private final SmoothRamp compMix = new SmoothRamp(0.0);
    private final SmoothRamp compMakeupLin = new SmoothRamp(1.0);

    private int lookAheadFrames = 110;
    private double[] delayBuf = new double[0];
    private int delayPos;
    private long[] dqPos = new long[0];
    private double[] dqVal = new double[0];
    private int dqHead;
    private int dqSize;
    private long frameCounter;

    private double limAttackCoef, limReleaseCoef;
    private double limGain = 1.0;
    private int bypassDrainCount;
    private final SmoothRamp limCeilingLin = new SmoothRamp(0.966);
    private final SmoothRamp limEnableMix = new SmoothRamp(1.0);

    private AudioSettingsSnapshot applied;

    @Override
    public void configure(int sampleRate, int channels) {
        this.sampleRate = Math.max(8000, sampleRate);
        this.channels = Math.max(1, channels);
        this.glideFrames = Math.max(1, (int) Math.round(0.020 * this.sampleRate));

        compAttackCoef = 1.0 - Math.exp(-1.0 / (0.008 * this.sampleRate));
        compReleaseCoef = 1.0 - Math.exp(-1.0 / (0.120 * this.sampleRate));

        lookAheadFrames = Math.max(16, (int) Math.round(0.0025 * this.sampleRate));
        delayBuf = new double[lookAheadFrames * this.channels];
        dqPos = new long[lookAheadFrames];
        dqVal = new double[lookAheadFrames];

        limAttackCoef = 1.0 - Math.exp(-1.0 / (0.00045 * this.sampleRate));
        limReleaseCoef = 1.0 - Math.exp(-1.0 / (0.095 * this.sampleRate));

        reset();
    }

    @Override
    public void reset() {
        Arrays.fill(delayBuf, 0.0);
        delayPos = 0;
        dqHead = 0;
        dqSize = 0;
        frameCounter = 0L;
        bypassDrainCount = lookAheadFrames;
        compEnvDb = -96.0;
        limGain = 1.0;
        compMix.snap(0.0);
        compMakeupLin.snap(1.0);
        limCeilingLin.snap(0.966);
        limEnableMix.snap(1.0);
        applied = null;
    }

    @Override
    public void onNewTrack() {
        // Do not wipe delayBuf from Main Thread onPlay(); configure()/flush() handles resets safely on audio thread.
    }

    @Override
    public void process(double[] interleaved, int frames, int channels, AudioSettingsSnapshot params) {
        refresh(params);
        if (isIdle()) {
            return;
        }

        double thresh = params.compThresholdDb;
        double ratio = Math.max(1.0, params.compRatio);
        double slope = (1.0 / ratio) - 1.0;
        double halfKnee = COMP_KNEE_DB * 0.5;
        double kneeLowDb = thresh - halfKnee;
        double kneeLowLin = Math.pow(10.0, kneeLowDb / 20.0);

        for (int f = 0; f < frames; f++) {
            double cMix = compMix.next();
            double cMakeup = compMakeupLin.next();
            double ceil = limCeilingLin.next();
            double lMix = limEnableMix.next();

            int base = f * channels;

            if (cMix > 1e-4) {
                double peak = 0.0;
                for (int c = 0; c < channels; c++) {
                    double a = Math.abs(interleaved[base + c]);
                    if (a > peak) peak = a;
                }
                if (peak <= kneeLowLin && compEnvDb <= kneeLowDb) {
                    compEnvDb += (-96.0 - compEnvDb) * compReleaseCoef;
                    double finalCompGain = 1.0 + cMix * (cMakeup - 1.0);
                    if (Math.abs(finalCompGain - 1.0) > 1e-5) {
                        for (int c = 0; c < channels; c++) {
                            interleaved[base + c] *= finalCompGain;
                        }
                    }
                } else {
                    double inDb = 20.0 * Math.log10(Math.max(1e-5, peak));
                    double coef = inDb > compEnvDb ? compAttackCoef : compReleaseCoef;
                    compEnvDb += (inDb - compEnvDb) * coef;

                    double over = compEnvDb - thresh;
                    double gainRedDb = 0.0;
                    if (over > -halfKnee) {
                        if (over < halfKnee) {
                            double t = over + halfKnee;
                            gainRedDb = (slope * t * t) / (2.0 * COMP_KNEE_DB);
                        } else {
                            gainRedDb = slope * over;
                        }
                    }
                    double targetCompGain = (gainRedDb < -1e-4 ? Math.pow(10.0, gainRedDb / 20.0) : 1.0) * cMakeup;
                    double finalCompGain = 1.0 + cMix * (targetCompGain - 1.0);

                    for (int c = 0; c < channels; c++) {
                        interleaved[base + c] *= finalCompGain;
                    }
                }
            }

            boolean runLim = lMix > 1e-4;
            if (runLim || bypassDrainCount < lookAheadFrames) {
                if (runLim) {
                    bypassDrainCount = 0;
                } else {
                    bypassDrainCount++;
                }

                double inPeak = 0.0;
                for (int c = 0; c < channels; c++) {
                    double a = Math.abs(interleaved[base + c]);
                    if (a > inPeak) inPeak = a;
                }

                long minValidPos = frameCounter - lookAheadFrames + 1L;
                while (dqSize > 0 && dqPos[dqHead] < minValidPos) {
                    dqHead++;
                    if (dqHead >= lookAheadFrames) dqHead = 0;
                    dqSize--;
                }
                while (dqSize > 0) {
                    int backIdx = dqHead + dqSize - 1;
                    if (backIdx >= lookAheadFrames) backIdx -= lookAheadFrames;
                    if (dqVal[backIdx] <= inPeak) {
                        dqSize--;
                    } else {
                        break;
                    }
                }
                int insertIdx = dqHead + dqSize;
                if (insertIdx >= lookAheadFrames) insertIdx -= lookAheadFrames;
                dqPos[insertIdx] = frameCounter;
                dqVal[insertIdx] = inPeak;
                dqSize++;
                frameCounter++;

                double windowPeak = dqVal[dqHead];
                double activeCeil = runLim
                        ? (HARD_SAFETY_CEILING + lMix * (ceil - HARD_SAFETY_CEILING))
                        : HARD_SAFETY_CEILING;

                double desiredGain = windowPeak > activeCeil ? (activeCeil / windowPeak) : 1.0;
                double lCoef = desiredGain < limGain ? limAttackCoef : limReleaseCoef;
                limGain += (desiredGain - limGain) * lCoef;

                int dBase = delayPos * channels;
                double knee = Math.max(0.10, activeCeil * 0.985);
                double span = Math.max(0.004, activeCeil - knee);

                for (int c = 0; c < channels; c++) {
                    double delayed = delayBuf[dBase + c];
                    delayBuf[dBase + c] = interleaved[base + c];
                    double y = delayed * limGain;

                    double abs = Math.abs(y);
                    if (abs > knee) {
                        double soft = knee + span * Math.tanh((abs - knee) / span);
                        y = Math.copySign(soft, y);
                    }
                    interleaved[base + c] = y;
                }
                delayPos++;
                if (delayPos >= lookAheadFrames) delayPos = 0;
            }
        }
    }

    private void refresh(AudioSettingsSnapshot now) {
        if (now == applied) return;
        int frames = applied == null ? 0 : glideFrames;
        applied = now;

        compMix.glideTo(now.compressorEnabled ? 1.0 : 0.0, frames);
        compMakeupLin.glideTo(now.compressorEnabled ? Math.pow(10.0, now.compMakeupDb / 20.0) : 1.0, frames);
        limEnableMix.glideTo(now.limiterEnabled ? 1.0 : 0.0, frames);
        limCeilingLin.glideTo(Math.max(0.15, Math.min(HARD_SAFETY_CEILING, Math.pow(10.0, now.limiterCeilingDb / 20.0))), frames);
    }

    private boolean isIdle() {
        return !compMix.isGliding() && compMix.value() < 1e-4
                && !limEnableMix.isGliding() && limEnableMix.value() < 1e-4
                && bypassDrainCount >= lookAheadFrames;
    }
}