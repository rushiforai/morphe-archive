package com.k2fsa.sherpa.onnx;

public final class OfflineFireRedAsrModelConfig {
    private String encoder = "";
    private String decoder = "";

    public OfflineFireRedAsrModelConfig() {}
    public String getEncoder() { return encoder; }
    public void setEncoder(String v) { this.encoder = v == null ? "" : v; }
    public String getDecoder() { return decoder; }
    public void setDecoder(String v) { this.decoder = v == null ? "" : v; }
}
