package com.k2fsa.sherpa.onnx;

public final class SpeechSegment {
    private final int start;
    private final float[] samples;

    public SpeechSegment(int start, float[] samples) {
        this.start = start;
        this.samples = samples == null ? new float[0] : samples;
    }

    public int getStart() { return start; }
    public float[] getSamples() { return samples; }
}
