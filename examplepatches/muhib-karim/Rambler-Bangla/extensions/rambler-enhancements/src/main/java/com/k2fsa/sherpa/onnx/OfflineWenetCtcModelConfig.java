package com.k2fsa.sherpa.onnx;

public final class OfflineWenetCtcModelConfig {
    private String model = "";
    public OfflineWenetCtcModelConfig() {}
    public String getModel() { return model; }
    public void setModel(String v) { this.model = v == null ? "" : v; }
}
