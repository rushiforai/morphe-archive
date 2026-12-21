package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.util.Arrays;

/**
 * Stereo Width, Mono downmix, L/R Balance, and zero-allocation Schroeder/Freeverb
 * with smooth continuous Reverb Wet and Room Size modulation.
 */
final class StereoAndReverbStage implements DspStage {

    private static final int[] COMB_BASE = {1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617};
    private static final int[] ALLPASS_BASE = {556, 441, 341, 225};
    private static final int STEREO_SPREAD = 23;
    private static final double MAX_ROOM_SCALE = 1.40;
    private static final float ALLPASS_FB = 0.5f;

    private int sampleRate = 44100;
    private int channels = 2;
    private int glideFrames = 882;

    private final SmoothRamp widthRamp = new SmoothRamp(1.0);
    private final SmoothRamp monoRamp = new SmoothRamp(0.0);
    private final SmoothRamp leftGainRamp = new SmoothRamp(1.0);
    private final SmoothRamp rightGainRamp = new SmoothRamp(1.0);
    private final SmoothRamp reverbWetRamp = new SmoothRamp(0.0);
    private final SmoothRamp roomSizeRamp = new SmoothRamp(0.5);

    // Pre-allocated reverb lines sized for MAX_ROOM_SCALE (never allocated on Room Size changes!)
    private float[][][] combBuf;
    private int[][] combWritePos;
    private float[][] combDamped;
    private float[][][] allpassBuf;
    private int[][] allpassWritePos;

    private AudioSettingsSnapshot applied;

    @Override
    public void configure(int sampleRate, int channels) {
        this.sampleRate = Math.max(8000, sampleRate);
        this.channels = Math.max(1, channels);
        this.glideFrames = Math.max(1, (int) Math.round(0.020 * this.sampleRate));

        double srScale = (this.sampleRate / 44100.0) * MAX_ROOM_SCALE;
        combBuf = new float[this.channels][COMB_BASE.length][];
        combWritePos = new int[this.channels][COMB_BASE.length];
        combDamped = new float[this.channels][COMB_BASE.length];
        allpassBuf = new float[this.channels][ALLPASS_BASE.length][];
        allpassWritePos = new int[this.channels][ALLPASS_BASE.length];

        for (int c = 0; c < this.channels; c++) {
            for (int i = 0; i < COMB_BASE.length; i++) {
                int maxLen = Math.max(16, (int) Math.ceil((COMB_BASE[i] + c * STEREO_SPREAD) * srScale) + 4);
                combBuf[c][i] = new float[maxLen];
            }
            for (int i = 0; i < ALLPASS_BASE.length; i++) {
                int maxLen = Math.max(8, (int) Math.ceil((ALLPASS_BASE[i] + c * STEREO_SPREAD) * srScale) + 4);
                allpassBuf[c][i] = new float[maxLen];
            }
        }
        reset();
    }

    @Override
    public void reset() {
        clearReverb();
        widthRamp.snap(1.0);
        monoRamp.snap(0.0);
        leftGainRamp.snap(1.0);
        rightGainRamp.snap(1.0);
        reverbWetRamp.snap(0.0);
        roomSizeRamp.snap(0.5);
        applied = null;
    }

    @Override
    public void onNewTrack() {
        clearReverb();
    }

    private void clearReverb() {
        if (combBuf == null) return;
        for (float[][] ch : combBuf) for (float[] l : ch) Arrays.fill(l, 0f);
        for (float[][] ch : allpassBuf) for (float[] l : ch) Arrays.fill(l, 0f);
        for (float[] d : combDamped) Arrays.fill(d, 0f);
    }

    @Override
    public void process(double[] interleaved, int frames, int channels, AudioSettingsSnapshot params) {
        refresh(params);
        if (isIdle()) {
            return;
        }

        double srRatio = sampleRate / 44100.0;

        for (int f = 0; f < frames; f++) {
            double width = widthRamp.next();
            double monoMix = monoRamp.next();
            double lg = leftGainRamp.next();
            double rg = rightGainRamp.next();
            double wet = reverbWetRamp.next();
            double room = roomSizeRamp.next();

            int base = f * channels;

            // ---- Stereo Width + Mono + Balance ----
            if (channels >= 2) {
                double l = interleaved[base];
                double r = interleaved[base + 1];

                if (Math.abs(width - 1.0) > 1e-4) {
                    double m = 0.5 * (l + r);
                    double s = 0.5 * (l - r) * width;
                    l = m + s;
                    r = m - s;
                }
                if (monoMix > 1e-4) {
                    double m = 0.5 * (l + r);
                    l = l + monoMix * (m - l);
                    r = r + monoMix * (m - r);
                }
                interleaved[base] = l * lg;
                interleaved[base + 1] = r * rg;
            }

            // ---- Reverb + Continuous Room Size ----
            if (wet > 1e-4 && combBuf != null) {
                double roomScale = (0.42 + 0.92 * room) * srRatio; // 0.42x .. 1.34x
                float fb = (float) (0.64 + 0.25 * room);           // 0.64 .. 0.89
                float damp = (float) (0.50 - 0.32 * room);         // larger room = brighter tail

                float wetMix = (float) (wet * 0.60);
                float dryMix = (float) (1.0 - wet * 0.22);

                // Stereo input sum fed gently into stereo comb network
                float inputSum = 0f;
                for (int c = 0; c < channels; c++) {
                    inputSum += (float) interleaved[base + c];
                }
                inputSum = (inputSum / channels) * 0.016f;

                for (int c = 0; c < channels; c++) {
                    double dry = interleaved[base + c];
                    float sum = 0f;

                    for (int i = 0; i < COMB_BASE.length; i++) {
                        float[] line = combBuf[c][i];
                        int len = line.length;
                        int wPos = combWritePos[c][i];

                        double delay = (COMB_BASE[i] + c * STEREO_SPREAD) * roomScale;
                        if (delay < 1.0) delay = 1.0;
                        if (delay > len - 2.0) delay = len - 2.0;

                        int dInt = (int) delay;
                        float frac = (float) (delay - dInt);
                        int r0 = wPos - dInt;
                        if (r0 < 0) r0 += len;
                        int r1 = r0 - 1;
                        if (r1 < 0) r1 += len;

                        float out = line[r0] * (1f - frac) + line[r1] * frac;
                        combDamped[c][i] = out * (1f - damp) + combDamped[c][i] * damp;
                        line[wPos] = inputSum + combDamped[c][i] * fb;
                        combWritePos[c][i] = (wPos + 1 >= len) ? 0 : (wPos + 1);
                        sum += out;
                    }

                    for (int i = 0; i < ALLPASS_BASE.length; i++) {
                        float[] line = allpassBuf[c][i];
                        int len = line.length;
                        int wPos = allpassWritePos[c][i];

                        double delay = (ALLPASS_BASE[i] + c * STEREO_SPREAD) * roomScale;
                        if (delay < 1.0) delay = 1.0;
                        if (delay > len - 2.0) delay = len - 2.0;

                        int dInt = (int) delay;
                        float frac = (float) (delay - dInt);
                        int r0 = wPos - dInt;
                        if (r0 < 0) r0 += len;
                        int r1 = r0 - 1;
                        if (r1 < 0) r1 += len;

                        float buffered = line[r0] * (1f - frac) + line[r1] * frac;
                        float out = -sum + buffered;
                        line[wPos] = sum + buffered * ALLPASS_FB;
                        allpassWritePos[c][i] = (wPos + 1 >= len) ? 0 : (wPos + 1);
                        sum = out;
                    }

                    interleaved[base + c] = dry * dryMix + sum * wetMix;
                }
            }
        }
    }

    private void refresh(AudioSettingsSnapshot now) {
        if (now == applied) return;
        int frames = applied == null ? 0 : glideFrames;
        applied = now;

        widthRamp.glideTo(now.stereoWidth, frames);
        monoRamp.glideTo(now.mono ? 1.0 : 0.0, frames);
        double targetL = now.balance > 0f ? Math.max(0.0, 1.0 - now.balance) : 1.0;
        double targetR = now.balance < 0f ? Math.max(0.0, 1.0 + now.balance) : 1.0;
        leftGainRamp.glideTo(targetL, frames);
        rightGainRamp.glideTo(targetR, frames);
        reverbWetRamp.glideTo(now.reverbWet, frames);
        roomSizeRamp.glideTo(now.roomSize, frames);
    }

    private boolean isIdle() {
        return !widthRamp.isGliding() && Math.abs(widthRamp.value() - 1.0) < 1e-4
                && !monoRamp.isGliding() && monoRamp.value() < 1e-4
                && !leftGainRamp.isGliding() && Math.abs(leftGainRamp.value() - 1.0) < 1e-4
                && !rightGainRamp.isGliding() && Math.abs(rightGainRamp.value() - 1.0) < 1e-4
                && !reverbWetRamp.isGliding() && reverbWetRamp.value() < 1e-4;
    }
}
