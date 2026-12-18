package com.k2fsa.sherpa.onnx;

public final class OfflineMoonshineModelConfig {
    private String preprocessor = "";
    private String encoder = "";
    private String uncachedDecoder = "";
    private String cachedDecoder = "";
    private String mergedDecoder = "";

    public OfflineMoonshineModelConfig() {}
    public String getPreprocessor() { return preprocessor; }
    public void setPreprocessor(String v) { this.preprocessor = v == null ? "" : v; }
    public String getEncoder() { return encoder; }
    public void setEncoder(String v) { this.encoder = v == null ? "" : v; }
    public String getUncachedDecoder() { return uncachedDecoder; }
    public void setUncachedDecoder(String v) { this.uncachedDecoder = v == null ? "" : v; }
    public String getCachedDecoder() { return cachedDecoder; }
    public void setCachedDecoder(String v) { this.cachedDecoder = v == null ? "" : v; }
    public String getMergedDecoder() { return mergedDecoder; }
    public void setMergedDecoder(String v) { this.mergedDecoder = v == null ? "" : v; }
}
