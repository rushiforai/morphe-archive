package com.k2fsa.sherpa.onnx;

public final class SileroVadModelConfig {
    private String model = "";
    private float threshold = 0.5f;
    private float minSilenceDuration = 0.4f;
    private float minSpeechDuration = 0.25f;
    private int windowSize = 512;
    private float maxSpeechDuration = 20.0f;

    public SileroVadModelConfig() {}

    public SileroVadModelConfig(
            String model, float threshold, float minSilenceDuration,
            float minSpeechDuration, int windowSize, float maxSpeechDuration) {
        this.model = model == null ? "" : model;
        this.threshold = threshold;
        this.minSilenceDuration = minSilenceDuration;
        this.minSpeechDuration = minSpeechDuration;
        this.windowSize = windowSize;
        this.maxSpeechDuration = maxSpeechDuration;
    }

    public String getModel() { return model; }
    public void setModel(String v) { this.model = v == null ? "" : v; }
    public float getThreshold() { return threshold; }
    public void setThreshold(float v) { this.threshold = v; }
    public float getMinSilenceDuration() { return minSilenceDuration; }
    public void setMinSilenceDuration(float v) { this.minSilenceDuration = v; }
    public float getMinSpeechDuration() { return minSpeechDuration; }
    public void setMinSpeechDuration(float v) { this.minSpeechDuration = v; }
    public int getWindowSize() { return windowSize; }
    public void setWindowSize(int v) { this.windowSize = v; }
    public float getMaxSpeechDuration() { return maxSpeechDuration; }
    public void setMaxSpeechDuration(float v) { this.maxSpeechDuration = v; }
}
