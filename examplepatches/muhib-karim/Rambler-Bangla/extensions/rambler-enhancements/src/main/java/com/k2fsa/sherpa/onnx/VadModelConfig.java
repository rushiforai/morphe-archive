package com.k2fsa.sherpa.onnx;

public final class VadModelConfig {
    private SileroVadModelConfig sileroVadModelConfig = new SileroVadModelConfig();
    private TenVadModelConfig tenVadModelConfig = new TenVadModelConfig();
    private int sampleRate = 16000;
    private int numThreads = 1;
    private String provider = "cpu";
    private boolean debug = false;

    public VadModelConfig() {}

    public SileroVadModelConfig getSileroVadModelConfig() { return sileroVadModelConfig; }
    public void setSileroVadModelConfig(SileroVadModelConfig v) {
        this.sileroVadModelConfig = v == null ? new SileroVadModelConfig() : v;
    }
    public TenVadModelConfig getTenVadModelConfig() { return tenVadModelConfig; }
    public void setTenVadModelConfig(TenVadModelConfig v) {
        this.tenVadModelConfig = v == null ? new TenVadModelConfig() : v;
    }
    public int getSampleRate() { return sampleRate; }
    public void setSampleRate(int v) { this.sampleRate = v; }
    public int getNumThreads() { return numThreads; }
    public void setNumThreads(int v) { this.numThreads = v; }
    public String getProvider() { return provider; }
    public void setProvider(String v) { this.provider = v == null ? "cpu" : v; }
    public boolean getDebug() { return debug; }
    public void setDebug(boolean v) { this.debug = v; }
}
