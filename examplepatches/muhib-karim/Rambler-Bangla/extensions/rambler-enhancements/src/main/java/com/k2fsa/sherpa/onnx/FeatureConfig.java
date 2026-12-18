package com.k2fsa.sherpa.onnx;

public final class FeatureConfig {
    private int sampleRate = 16000;
    private int featureDim = 80;
    private float dither = 0.0f;

    public FeatureConfig() {}

    public FeatureConfig(int sampleRate, int featureDim, float dither) {
        this.sampleRate = sampleRate;
        this.featureDim = featureDim;
        this.dither = dither;
    }

    public int getSampleRate() { return sampleRate; }
    public void setSampleRate(int v) { this.sampleRate = v; }
    public int getFeatureDim() { return featureDim; }
    public void setFeatureDim(int v) { this.featureDim = v; }
    public float getDither() { return dither; }
    public void setDither(float v) { this.dither = v; }
}
