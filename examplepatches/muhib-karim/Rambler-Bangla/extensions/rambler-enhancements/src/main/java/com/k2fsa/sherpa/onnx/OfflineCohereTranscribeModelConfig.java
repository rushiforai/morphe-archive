package com.k2fsa.sherpa.onnx;

public final class OfflineCohereTranscribeModelConfig {
    private String encoder = "";
    private String decoder = "";
    private String language = "";
    private boolean usePunct = true;
    private boolean useItn = true;

    public OfflineCohereTranscribeModelConfig() {}
    public String getEncoder() { return encoder; }
    public void setEncoder(String v) { this.encoder = v == null ? "" : v; }
    public String getDecoder() { return decoder; }
    public void setDecoder(String v) { this.decoder = v == null ? "" : v; }
    public String getLanguage() { return language; }
    public void setLanguage(String v) { this.language = v == null ? "" : v; }
    public boolean getUsePunct() { return usePunct; }
    public void setUsePunct(boolean v) { this.usePunct = v; }
    public boolean getUseItn() { return useItn; }
    public void setUseItn(boolean v) { this.useItn = v; }
}
