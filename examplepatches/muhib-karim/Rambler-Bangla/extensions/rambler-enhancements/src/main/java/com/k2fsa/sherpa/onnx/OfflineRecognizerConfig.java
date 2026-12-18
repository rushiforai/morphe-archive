package com.k2fsa.sherpa.onnx;

public final class OfflineRecognizerConfig {
    private FeatureConfig featConfig = new FeatureConfig();
    private OfflineModelConfig modelConfig = new OfflineModelConfig();
    private HomophoneReplacerConfig hr = new HomophoneReplacerConfig();
    private String decodingMethod = "greedy_search";
    private int maxActivePaths = 4;
    private String hotwordsFile = "";
    private float hotwordsScore = 1.5f;
    private String ruleFsts = "";
    private String ruleFars = "";
    private float blankPenalty = 0.0f;

    public OfflineRecognizerConfig() {}

    public FeatureConfig getFeatConfig() { return featConfig; }
    public void setFeatConfig(FeatureConfig v) { this.featConfig = v == null ? new FeatureConfig() : v; }
    public OfflineModelConfig getModelConfig() { return modelConfig; }
    public void setModelConfig(OfflineModelConfig v) { this.modelConfig = v == null ? new OfflineModelConfig() : v; }
    public HomophoneReplacerConfig getHr() { return hr; }
    public void setHr(HomophoneReplacerConfig v) { this.hr = v == null ? new HomophoneReplacerConfig() : v; }
    public String getDecodingMethod() { return decodingMethod; }
    public void setDecodingMethod(String v) { this.decodingMethod = v == null ? "greedy_search" : v; }
    public int getMaxActivePaths() { return maxActivePaths; }
    public void setMaxActivePaths(int v) { this.maxActivePaths = v; }
    public String getHotwordsFile() { return hotwordsFile; }
    public void setHotwordsFile(String v) { this.hotwordsFile = v == null ? "" : v; }
    public float getHotwordsScore() { return hotwordsScore; }
    public void setHotwordsScore(float v) { this.hotwordsScore = v; }
    public String getRuleFsts() { return ruleFsts; }
    public void setRuleFsts(String v) { this.ruleFsts = v == null ? "" : v; }
    public String getRuleFars() { return ruleFars; }
    public void setRuleFars(String v) { this.ruleFars = v == null ? "" : v; }
    public float getBlankPenalty() { return blankPenalty; }
    public void setBlankPenalty(float v) { this.blankPenalty = v; }
}
