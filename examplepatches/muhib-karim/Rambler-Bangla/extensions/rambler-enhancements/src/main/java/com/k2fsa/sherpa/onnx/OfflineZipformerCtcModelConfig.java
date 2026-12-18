package com.k2fsa.sherpa.onnx;

public final class OfflineZipformerCtcModelConfig {
    private String model = "";
    private QnnConfig qnnConfig = new QnnConfig();

    public OfflineZipformerCtcModelConfig() {}
    public String getModel() { return model; }
    public void setModel(String v) { this.model = v == null ? "" : v; }
    public QnnConfig getQnnConfig() { return qnnConfig; }
    public void setQnnConfig(QnnConfig v) { this.qnnConfig = v == null ? new QnnConfig() : v; }
}
