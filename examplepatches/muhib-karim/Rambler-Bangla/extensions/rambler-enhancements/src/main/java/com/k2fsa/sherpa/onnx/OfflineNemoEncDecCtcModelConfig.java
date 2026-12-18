package com.k2fsa.sherpa.onnx;

public final class OfflineNemoEncDecCtcModelConfig {
    private String model = "";

    public OfflineNemoEncDecCtcModelConfig() {}
    public OfflineNemoEncDecCtcModelConfig(String model) { this.model = model == null ? "" : model; }

    public String getModel() { return model; }
    public void setModel(String v) { this.model = v == null ? "" : v; }
}
