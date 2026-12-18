package com.k2fsa.sherpa.onnx;

public final class OfflineFunAsrNanoModelConfig {
    private String encoderAdaptor = "";
    private String llm = "";
    private String embedding = "";
    private String tokenizer = "";
    private String systemPrompt = "";
    private String userPrompt = "";
    private int maxNewTokens = 512;
    private float temperature = 0.0f;
    private float topP = 0.8f;
    private int seed = 42;
    private String language = "";
    private boolean itn = true;
    private String hotwords = "";

    public OfflineFunAsrNanoModelConfig() {}
    public String getEncoderAdaptor() { return encoderAdaptor; }
    public void setEncoderAdaptor(String v) { this.encoderAdaptor = v == null ? "" : v; }
    public String getLlm() { return llm; }
    public void setLlm(String v) { this.llm = v == null ? "" : v; }
    public String getEmbedding() { return embedding; }
    public void setEmbedding(String v) { this.embedding = v == null ? "" : v; }
    public String getTokenizer() { return tokenizer; }
    public void setTokenizer(String v) { this.tokenizer = v == null ? "" : v; }
    public String getSystemPrompt() { return systemPrompt; }
    public void setSystemPrompt(String v) { this.systemPrompt = v == null ? "" : v; }
    public String getUserPrompt() { return userPrompt; }
    public void setUserPrompt(String v) { this.userPrompt = v == null ? "" : v; }
    public int getMaxNewTokens() { return maxNewTokens; }
    public void setMaxNewTokens(int v) { this.maxNewTokens = v; }
    public float getTemperature() { return temperature; }
    public void setTemperature(float v) { this.temperature = v; }
    public float getTopP() { return topP; }
    public void setTopP(float v) { this.topP = v; }
    public int getSeed() { return seed; }
    public void setSeed(int v) { this.seed = v; }
    public String getLanguage() { return language; }
    public void setLanguage(String v) { this.language = v == null ? "" : v; }
    public boolean getItn() { return itn; }
    public void setItn(boolean v) { this.itn = v; }
    public String getHotwords() { return hotwords; }
    public void setHotwords(String v) { this.hotwords = v == null ? "" : v; }
}
