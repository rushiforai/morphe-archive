package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.util.Arrays;

/**
 * Fixed-order Audio Enhancement DSP chain with sliding look-ahead peak hold & transient warmup.
 */
final class EnhancementChainStage implements DspStage {

    private static final double EXCITER_HPF_HZ = 3800.0;
    private static final double EXCITER_DC_BLOCK_HZ = 2000.0;
    private static final double EXCITER_LPF_HZ = 16500.0;
    private static final double MS_CROSSOVER_HZ = 130.0;

    private int sampleRate = 44100;
    private int channels = 2;
    private int glideFrames = 882;

    private final BiquadFilter exciterHpf = new BiquadFilter();
    private final BiquadFilter exciterPostHpf = new BiquadFilter();
    private final BiquadFilter exciterLpf = new BiquadFilter();
    private double[] exciterPrev = new double[0];
    private final SmoothRamp exciterMix = new SmoothRamp(0.0);

    private double fastAttackCoef, fastReleaseCoef;
    private double slowAttackCoef, slowReleaseCoef;
    private double gainSmoothCoef;
    private double fastEnv, slowEnv, transGain = 1.0;
    private int transWarmupFrames = 1764;
    private int transWarmupPos = 0;
    private final SmoothRamp transientAmount = new SmoothRamp(0.0);

    private final BiquadFilter msLp1 = new BiquadFilter();
    private final BiquadFilter msLp2 = new BiquadFilter();
    private final BiquadFilter msHp1 = new BiquadFilter();
    private final BiquadFilter msHp2 = new BiquadFilter();
    private final SmoothRamp msSideBoost = new SmoothRamp(1.0);
    private final SmoothRamp msActiveMix = new SmoothRamp(0.0);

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
    private final SmoothRamp limEnableMix = new SmoothRamp(0.0);
    private final SmoothRamp headroomRamp = new SmoothRamp(1.0);

    private AudioSettingsSnapshot applied;

    @Override
    public void configure(int sampleRate, int channels) {
        this.sampleRate = Math.max(8000, sampleRate);
        this.channels = Math.max(1, channels);
        this.glideFrames = Math.max(1, (int) Math.round(0.020 * this.sampleRate));

        exciterPrev = new double[this.channels];
        exciterHpf.setChannels(this.channels);
        exciterPostHpf.setChannels(this.channels);
        exciterLpf.setChannels(this.channels);
        exciterHpf.highPass(EXCITER_HPF_HZ, 0.7071, this.sampleRate);
        exciterPostHpf.highPass(EXCITER_DC_BLOCK_HZ, 0.7071, this.sampleRate);
        exciterLpf.lowPass(Math.min(EXCITER_LPF_HZ, this.sampleRate * 0.42), 0.7071, this.sampleRate);

        msLp1.setChannels(this.channels);
        msLp2.setChannels(this.channels);
        msHp1.setChannels(this.channels);
        msHp2.setChannels(this.channels);
        msLp1.lowPass(MS_CROSSOVER_HZ, 0.7071, this.sampleRate);
        msLp2.lowPass(MS_CROSSOVER_HZ, 0.7071, this.sampleRate);
        msHp1.highPass(MS_CROSSOVER_HZ, 0.7071, this.sampleRate);
        msHp2.highPass(MS_CROSSOVER_HZ, 0.7071, this.sampleRate);

        fastAttackCoef = 1.0 - Math.exp(-1.0 / (0.0022 * this.sampleRate));
        fastReleaseCoef = 1.0 - Math.exp(-1.0 / (0.026 * this.sampleRate));
        slowAttackCoef = 1.0 - Math.exp(-1.0 / (0.045 * this.sampleRate));
        slowReleaseCoef = 1.0 - Math.exp(-1.0 / (0.160 * this.sampleRate));
        gainSmoothCoef = 1.0 - Math.exp(-1.0 / (0.0020 * this.sampleRate));
        transWarmupFrames = Math.max(64, (int) Math.round(0.050 * this.sampleRate));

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
        Arrays.fill(exciterPrev, 0.0);
        Arrays.fill(delayBuf, 0.0);
        delayPos = 0;
        dqHead = 0;
        dqSize = 0;
        frameCounter = 0L;
        bypassDrainCount = lookAheadFrames;
        exciterHpf.clear();
        exciterPostHpf.clear();
        exciterLpf.clear();
        msLp1.clear();
        msLp2.clear();
        msHp1.clear();
        msHp2.clear();
        fastEnv = 0.0;
        slowEnv = 0.0;
        transGain = 1.0;
        transWarmupPos = 0;
        limGain = 1.0;
        exciterMix.snap(0.0);
        transientAmount.snap(0.0);
        msSideBoost.snap(1.0);
        msActiveMix.snap(0.0);
        limEnableMix.snap(0.0);
        headroomRamp.snap(1.0);
        applied = null;
    }

    @Override
    public void onNewTrack() {
        // Do not wipe delayBuf/filters from Main Thread onPlay(); configure()/flush() handles resets on audio thread.
    }

    @Override
    public void process(double[] interleaved, int frames, int channels, AudioSettingsSnapshot params) {
        refresh(params);
        if (isIdle()) {
            return;
        }

        final double knee = 0.74;
        final double ceiling = 0.965;
        final double span = ceiling - knee;
        final double safetyKnee = 0.945;
        final double safetySpan = ceiling - safetyKnee;

        for (int f = 0; f < frames; f++) {
            double hr = headroomRamp.next();
            double exMix = exciterMix.next();
            double trAmt = transientAmount.next();
            double sideMul = msSideBoost.next();
            double msMix = msActiveMix.next();
            double skMix = limEnableMix.next();

            int base = f * channels;

            if (hr < 0.9999) {
                for (int c = 0; c < channels; c++) {
                    interleaved[base + c] *= hr;
                }
            }

            if (exMix > 1e-4) {
                for (int c = 0; c < channels; c++) {
                    double x = interleaved[base + c];
                    double hi = exciterHpf.process(c, x);
                    double midHi = 0.5 * (exciterPrev[c] + hi);
                    exciterPrev[c] = hi;

                    double drv = 1.4 + exMix * 1.8;
                    double s0 = saturateTube(midHi * drv);
                    double s1 = saturateTube(hi * drv);
                    double harm = 0.5 * ((s0 - midHi * 0.6) + (s1 - hi * 0.6));
                    harm = exciterLpf.process(c, exciterPostHpf.process(c, harm));
                    interleaved[base + c] = x + exMix * 0.34 * harm;
                }
            }

            if (trAmt > 1e-4) {
                double det = 0.0;
                for (int c = 0; c < channels; c++) {
                    det += Math.abs(interleaved[base + c]);
                }
                det /= channels;
                fastEnv += (det - fastEnv) * (det > fastEnv ? fastAttackCoef : fastReleaseCoef);
                slowEnv += (det - slowEnv) * (det > slowEnv ? slowAttackCoef : slowReleaseCoef);

                double warmup = 1.0;
                if (transWarmupPos < transWarmupFrames) {
                    transWarmupPos++;
                    warmup = (double) transWarmupPos / transWarmupFrames;
                }
                double diff = Math.max(0.0, fastEnv - slowEnv);
                double normDiff = diff / (slowEnv + 0.032);
                double targetGain = 1.0 + Math.min(0.62, normDiff * trAmt * warmup * 0.85);
                transGain += (targetGain - transGain) * gainSmoothCoef;
                for (int c = 0; c < channels; c++) {
                    interleaved[base + c] *= transGain;
                }
            } else {
                transGain += (1.0 - transGain) * gainSmoothCoef;
            }

            if (msMix > 1e-4 && channels >= 2) {
                double inL = interleaved[base];
                double inR = interleaved[base + 1];

                double lowL = msLp2.process(0, msLp1.process(0, inL));
                double lowR = msLp2.process(1, msLp1.process(1, inR));
                double lowMono = 0.5 * (lowL + lowR);

                double hiL = msHp2.process(0, msHp1.process(0, inL));
                double hiR = msHp2.process(1, msHp1.process(1, inR));
                double mid = 0.5 * (hiL + hiR);
                double side = 0.5 * (hiL - hiR) * sideMul;

                double outL = lowMono + (mid + side);
                double outR = lowMono + (mid - side);

                interleaved[base] = inL + msMix * (outL - inL);
                interleaved[base + 1] = inR + msMix * (outR - inR);
            }

            boolean runLim = skMix > 1e-4;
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
                double desiredGain = 1.0;
                if (runLim && windowPeak > knee) {
                    double over = windowPeak - knee;
                    double targetPeak = knee + span * Math.tanh(over / span);
                    desiredGain = targetPeak / windowPeak;
                }
                double coef = desiredGain < limGain ? limAttackCoef : limReleaseCoef;
                limGain += (desiredGain - limGain) * coef;

                int dBase = delayPos * channels;
                double appliedGain = 1.0 + skMix * (limGain - 1.0);
                for (int c = 0; c < channels; c++) {
                    double delayed = delayBuf[dBase + c];
                    delayBuf[dBase + c] = interleaved[base + c];
                    double y = delayed * appliedGain;

                    if (runLim) {
                        double abs = Math.abs(y);
                        if (abs > safetyKnee) {
                            double soft = safetyKnee + safetySpan * Math.tanh((abs - safetyKnee) / safetySpan);
                            y = Math.copySign(soft, y);
                        }
                    }
                    interleaved[base + c] = y;
                }
                delayPos++;
                if (delayPos >= lookAheadFrames) delayPos = 0;
            }
        }
    }

    private static double saturateTube(double x) {
        double d = Math.tanh(x);
        return d + 0.08 * (x * Math.abs(x)) / (1.0 + x * x);
    }

    private void refresh(AudioSettingsSnapshot now) {
        if (now == applied) return;
        int frames = applied == null ? 0 : glideFrames;
        applied = now;

        boolean master = now.enhancementEnabled;
        double intensity = master ? now.enhancementIntensity : 0.0;

        boolean anyBoost = master && (now.exciterEnabled || now.transientShaperEnabled || now.midSideEnabled);
        double targetHeadroom = anyBoost ? Math.pow(10.0, (-2.5 * intensity) / 20.0) : 1.0;
        headroomRamp.glideTo(targetHeadroom, frames);

        exciterMix.glideTo((master && now.exciterEnabled) ? intensity : 0.0, frames);
        transientAmount.glideTo((master && now.transientShaperEnabled) ? intensity : 0.0, frames);

        boolean msOn = master && now.midSideEnabled;
        msActiveMix.glideTo(msOn ? 1.0 : 0.0, frames);
        msSideBoost.glideTo(msOn ? (1.0 + 0.48 * intensity) : 1.0, frames);

        limEnableMix.glideTo((master && now.softKneeLimiterEnabled) ? 1.0 : 0.0, frames);
    }

    private boolean isIdle() {
        return !headroomRamp.isGliding() && Math.abs(headroomRamp.value() - 1.0) < 1e-4
                && !exciterMix.isGliding() && exciterMix.value() < 1e-4
                && !transientAmount.isGliding() && transientAmount.value() < 1e-4
                && !msActiveMix.isGliding() && msActiveMix.value() < 1e-4
                && !limEnableMix.isGliding() && limEnableMix.value() < 1e-4
                && bypassDrainCount >= lookAheadFrames;
    }
}