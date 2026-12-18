package com.k2fsa.sherpa.onnx;

public final class OfflineSenseVoiceModelConfig {
    private String model = "";
    private String language = "";
    private boolean useInverseTextNormalization = false;
    private QnnConfig qnnConfig = new QnnConfig();

    public OfflineSenseVoiceModelConfig() {}

    public OfflineSenseVoiceModelConfig(
            String model, String language, boolean useInverseTextNormalization, QnnConfig qnnConfig) {
        this.model = model == null ? "" : model;
        this.language = language == null ? "" : language;
        this.useInverseTextNormalization = useInverseTextNormalization;
        this.qnnConfig = qnnConfig == null ? new QnnConfig() : qnnConfig;
    }

    public String getModel() { return model; }
    public void setModel(String v) { this.model = v == null ? "" : v; }
    public String getLanguage() { return language; }
    public void setLanguage(String v) { this.language = v == null ? "" : v; }
    public boolean getUseInverseTextNormalization() { return useInverseTextNormalization; }
    public void setUseInverseTextNormalization(boolean v) { this.useInverseTextNormalization = v; }
    public QnnConfig getQnnConfig() { return qnnConfig; }
    public void setQnnConfig(QnnConfig v) { this.qnnConfig = v == null ? new QnnConfig() : v; }
}
