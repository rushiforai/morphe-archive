package com.k2fsa.sherpa.onnx;

public final class OfflineCanaryModelConfig {
    private String encoder = "";
    private String decoder = "";
    private String srcLang = "";
    private String tgtLang = "";
    private boolean usePnc = true;

    public OfflineCanaryModelConfig() {}
    public String getEncoder() { return encoder; }
    public void setEncoder(String v) { this.encoder = v == null ? "" : v; }
    public String getDecoder() { return decoder; }
    public void setDecoder(String v) { this.decoder = v == null ? "" : v; }
    public String getSrcLang() { return srcLang; }
    public void setSrcLang(String v) { this.srcLang = v == null ? "" : v; }
    public String getTgtLang() { return tgtLang; }
    public void setTgtLang(String v) { this.tgtLang = v == null ? "" : v; }
    public boolean getUsePnc() { return usePnc; }
    public void setUsePnc(boolean v) { this.usePnc = v; }
}
