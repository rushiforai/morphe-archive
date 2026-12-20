package dev.abotmaker.ramblerenhancements;

import java.util.Arrays;

/** Port of Hex's Android keyboard recording waveform: 66-sample scrolling history driving a 7-row dot sine wave. */
public final class HexAndroidWaveSimulation {
    static final int SAMPLE_COUNT = 66;
    private static final float STEP_SECONDS = 1.0f / 30.0f;

    private final float[] levels = new float[SAMPLE_COUNT];
    private int tick;
    private float pendingSeconds, smoothedLevel, opacity;

    public HexAndroidWaveSimulation() {}

    public void reset() { Arrays.fill(levels, 0f); tick = 0; pendingSeconds = smoothedLevel = opacity = 0f; }

    public void advance(float dtSeconds, float normalizedInput01, float voiceResponse, boolean reduceMotion) {
        float dt = RamblerWaveformPrimitives.clamp(dtSeconds, 0f, 0.06f);
        float response = RamblerWaveformPrimitives.clamp(voiceResponse, 0.5f, 2.0f);
        float raw = RamblerWaveformPrimitives.clamp(normalizedInput01, 0f, 1f);
        float target = RamblerWaveformPrimitives.clamp((float) Math.sqrt(raw < 0.05f ? 0f : (raw - 0.05f) / 0.95f) * 1.05f * response, 0f, 1f);
        float rate = 1f / Math.max(target > smoothedLevel ? (0.035f / response) : (0.14f / Math.max(0.7f, response)), 1e-3f);
        smoothedLevel = RamblerWaveformPrimitives.expApproach(smoothedLevel, target, rate, dt);
        opacity = RamblerWaveformPrimitives.expApproach(opacity, 1f, 1f / 0.12f, dt);
        if (reduceMotion) { Arrays.fill(levels, smoothedLevel * 0.65f); return; }
        pendingSeconds += dt;
        while (pendingSeconds >= STEP_SECONDS) { pendingSeconds -= STEP_SECONDS; pushSample(smoothedLevel); }
    }

    void pushSample(float level01) {
        System.arraycopy(levels, 1, levels, 0, SAMPLE_COUNT - 1);
        levels[SAMPLE_COUNT - 1] = RamblerWaveformPrimitives.clamp(level01, 0f, 1f);
        tick++;
    }

    public float[] getLevels() { return levels; }
    public int getTick() { return tick; }
    public float getOpacity() { return RamblerWaveformPrimitives.clamp(opacity, 0f, 1f); }
    public float getCurrentLevel() { return smoothedLevel; }
}
