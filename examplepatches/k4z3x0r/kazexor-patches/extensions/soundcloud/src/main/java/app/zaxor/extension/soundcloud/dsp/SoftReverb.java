// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/dsp/SoftReverb.java
// Java / Pure JVM DSP / Lightweight Schroeder stereo reverb (4 damped comb + 2 all-pass per channel)
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.dsp;

import java.util.Arrays;

public final class SoftReverb {
    private static final int[] COMBS = {1116, 1188, 1277, 1356};
    private static final int[] ALLPASSES = {556, 441};
    private static final int SPREAD = 23;
    private static final float DAMPING = 0.25f;
    private static final float ALLPASS_FEEDBACK = 0.5f;

    private float[][][] combLines;
    private int[][] combPositions;
    private float[][] combDamped;
    private float[][][] allpassLines;
    private int[][] allpassPositions;
    private float feedback = 0.8f;

    public void configure(int sampleRate, int channels) {
        combLines = new float[channels][COMBS.length][];
        combPositions = new int[channels][COMBS.length];
        combDamped = new float[channels][COMBS.length];
        allpassLines = new float[channels][ALLPASSES.length][];
        allpassPositions = new int[channels][ALLPASSES.length];
        double scale = sampleRate / 44100.0;
        for (int ch = 0; ch < channels; ch++) {
            for (int i = 0; i < COMBS.length; i++) {
                combLines[ch][i] = new float[Math.max(1, (int) Math.round((COMBS[i] + ch * SPREAD) * scale))];
            }
            for (int i = 0; i < ALLPASSES.length; i++) {
                allpassLines[ch][i] = new float[Math.max(1, (int) Math.round((ALLPASSES[i] + ch * SPREAD) * scale))];
            }
        }
    }

    public void setFeedback(float feedback) {
        this.feedback = Math.max(0f, Math.min(0.97f, feedback));
    }

    public float process(int channel, float input) {
        float sum = 0f;
        for (int i = 0; i < COMBS.length; i++) {
            float[] line = combLines[channel][i];
            int pos = combPositions[channel][i];
            float out = line[pos];
            combDamped[channel][i] = out * (1f - DAMPING) + combDamped[channel][i] * DAMPING;
            line[pos] = input * 0.015f + combDamped[channel][i] * feedback;
            combPositions[channel][i] = pos + 1 == line.length ? 0 : pos + 1;
            sum += out;
        }
        for (int i = 0; i < ALLPASSES.length; i++) {
            float[] line = allpassLines[channel][i];
            int pos = allpassPositions[channel][i];
            float buffered = line[pos];
            float out = -sum + buffered;
            line[pos] = sum + buffered * ALLPASS_FEEDBACK;
            allpassPositions[channel][i] = pos + 1 == line.length ? 0 : pos + 1;
            sum = out;
        }
        return sum;
    }

    public void clear() {
        if (combLines == null) return;
        for (float[][] ch : combLines) for (float[] line : ch) Arrays.fill(line, 0f);
        for (float[][] ch : allpassLines) for (float[] line : ch) Arrays.fill(line, 0f);
        for (float[] damped : combDamped) Arrays.fill(damped, 0f);
    }
}
