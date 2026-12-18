package com.k2fsa.sherpa.onnx;

public final class OfflineQwen3AsrModelConfig {
    private String convFrontend = "";
    private String encoder = "";
    private String decoder = "";
    private String tokenizer = "";
    private int maxTotalLen = 512;
    private int maxNewTokens = 128;
    private float temperature = 0.0f;
    private float topP = 0.8f;
    private int seed = 42;
    private String hotwords = "";

    public OfflineQwen3AsrModelConfig() {}
    public String getConvFrontend() { return convFrontend; }
    public void setConvFrontend(String v) { this.convFrontend = v == null ? "" : v; }
    public String getEncoder() { return encoder; }
    public void setEncoder(String v) { this.encoder = v == null ? "" : v; }
    public String getDecoder() { return decoder; }
    public void setDecoder(String v) { this.decoder = v == null ? "" : v; }
    public String getTokenizer() { return tokenizer; }
    public void setTokenizer(String v) { this.tokenizer = v == null ? "" : v; }
    public int getMaxTotalLen() { return maxTotalLen; }
    public void setMaxTotalLen(int v) { this.maxTotalLen = v; }
    public int getMaxNewTokens() { return maxNewTokens; }
    public void setMaxNewTokens(int v) { this.maxNewTokens = v; }
    public float getTemperature() { return temperature; }
    public void setTemperature(float v) { this.temperature = v; }
    public float getTopP() { return topP; }
    public void setTopP(float v) { this.topP = v; }
    public int getSeed() { return seed; }
    public void setSeed(int v) { this.seed = v; }
    public String getHotwords() { return hotwords; }
    public void setHotwords(String v) { this.hotwords = v == null ? "" : v; }
}
