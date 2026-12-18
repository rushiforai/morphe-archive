/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

public final class OnlineRecognizerConfig {
    private FeatureConfig featConfig = new FeatureConfig();
    private OnlineModelConfig modelConfig = new OnlineModelConfig();
    private OnlineLMConfig lmConfig = new OnlineLMConfig();
    private OnlineCtcFstDecoderConfig ctcFstDecoderConfig = new OnlineCtcFstDecoderConfig();
    private HomophoneReplacerConfig hr = new HomophoneReplacerConfig();
    private EndpointConfig endpointConfig = new EndpointConfig();
    private boolean enableEndpoint = false;
    private String decodingMethod = "greedy_search";
    private int maxActivePaths = 4;
    private String hotwordsFile = "";
    private float hotwordsScore = 1.5f;
    private String ruleFsts = "";
    private String ruleFars = "";
    private float blankPenalty = 0.0f;

    public OnlineRecognizerConfig() {}

    public OnlineRecognizerConfig(
            FeatureConfig featConfig,
            OnlineModelConfig modelConfig,
            OnlineLMConfig lmConfig,
            OnlineCtcFstDecoderConfig ctcFstDecoderConfig,
            HomophoneReplacerConfig hr,
            EndpointConfig endpointConfig,
            boolean enableEndpoint,
            String decodingMethod,
            int maxActivePaths,
            String hotwordsFile,
            float hotwordsScore,
            String ruleFsts,
            String ruleFars,
            float blankPenalty) {
        this.featConfig = featConfig == null ? new FeatureConfig() : featConfig;
        this.modelConfig = modelConfig == null ? new OnlineModelConfig() : modelConfig;
        this.lmConfig = lmConfig == null ? new OnlineLMConfig() : lmConfig;
        this.ctcFstDecoderConfig = ctcFstDecoderConfig == null
                ? new OnlineCtcFstDecoderConfig() : ctcFstDecoderConfig;
        this.hr = hr == null ? new HomophoneReplacerConfig() : hr;
        this.endpointConfig = endpointConfig == null ? new EndpointConfig() : endpointConfig;
        this.enableEndpoint = enableEndpoint;
        this.decodingMethod = decodingMethod == null ? "greedy_search" : decodingMethod;
        this.maxActivePaths = maxActivePaths;
        this.hotwordsFile = hotwordsFile == null ? "" : hotwordsFile;
        this.hotwordsScore = hotwordsScore;
        this.ruleFsts = ruleFsts == null ? "" : ruleFsts;
        this.ruleFars = ruleFars == null ? "" : ruleFars;
        this.blankPenalty = blankPenalty;
    }

    public FeatureConfig getFeatConfig() { return featConfig; }
    public void setFeatConfig(FeatureConfig v) { this.featConfig = v == null ? new FeatureConfig() : v; }
    public OnlineModelConfig getModelConfig() { return modelConfig; }
    public void setModelConfig(OnlineModelConfig v) { this.modelConfig = v == null ? new OnlineModelConfig() : v; }
    public OnlineLMConfig getLmConfig() { return lmConfig; }
    public void setLmConfig(OnlineLMConfig v) { this.lmConfig = v == null ? new OnlineLMConfig() : v; }
    public OnlineCtcFstDecoderConfig getCtcFstDecoderConfig() { return ctcFstDecoderConfig; }
    public void setCtcFstDecoderConfig(OnlineCtcFstDecoderConfig v) {
        this.ctcFstDecoderConfig = v == null ? new OnlineCtcFstDecoderConfig() : v;
    }
    public HomophoneReplacerConfig getHr() { return hr; }
    public void setHr(HomophoneReplacerConfig v) { this.hr = v == null ? new HomophoneReplacerConfig() : v; }
    public EndpointConfig getEndpointConfig() { return endpointConfig; }
    public void setEndpointConfig(EndpointConfig v) {
        this.endpointConfig = v == null ? new EndpointConfig() : v;
    }
    public boolean getEnableEndpoint() { return enableEndpoint; }
    public void setEnableEndpoint(boolean v) { this.enableEndpoint = v; }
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
