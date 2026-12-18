/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

public final class OnlineModelConfig {
    private OnlineTransducerModelConfig transducer = new OnlineTransducerModelConfig();
    private OnlineParaformerModelConfig paraformer = new OnlineParaformerModelConfig();
    private OnlineZipformer2CtcModelConfig zipformer2Ctc = new OnlineZipformer2CtcModelConfig();
    private OnlineNeMoCtcModelConfig neMoCtc = new OnlineNeMoCtcModelConfig();
    private OnlineToneCtcModelConfig toneCtc = new OnlineToneCtcModelConfig();
    private String tokens = "";
    private int numThreads = 1;
    private boolean debug = false;
    private String provider = "cpu";
    private String modelType = "";
    private String modelingUnit = "cjkchar";
    private String bpeVocab = "";

    public OnlineModelConfig() {}

    public OnlineModelConfig(
            OnlineTransducerModelConfig transducer,
            OnlineParaformerModelConfig paraformer,
            OnlineZipformer2CtcModelConfig zipformer2Ctc,
            OnlineNeMoCtcModelConfig neMoCtc,
            OnlineToneCtcModelConfig toneCtc,
            String tokens,
            int numThreads,
            boolean debug,
            String provider,
            String modelType,
            String modelingUnit,
            String bpeVocab) {
        this.transducer = transducer == null ? new OnlineTransducerModelConfig() : transducer;
        this.paraformer = paraformer == null ? new OnlineParaformerModelConfig() : paraformer;
        this.zipformer2Ctc = zipformer2Ctc == null ? new OnlineZipformer2CtcModelConfig() : zipformer2Ctc;
        this.neMoCtc = neMoCtc == null ? new OnlineNeMoCtcModelConfig() : neMoCtc;
        this.toneCtc = toneCtc == null ? new OnlineToneCtcModelConfig() : toneCtc;
        this.tokens = tokens == null ? "" : tokens;
        this.numThreads = numThreads;
        this.debug = debug;
        this.provider = provider == null ? "cpu" : provider;
        this.modelType = modelType == null ? "" : modelType;
        this.modelingUnit = modelingUnit == null ? "cjkchar" : modelingUnit;
        this.bpeVocab = bpeVocab == null ? "" : bpeVocab;
    }

    public OnlineTransducerModelConfig getTransducer() { return transducer; }
    public void setTransducer(OnlineTransducerModelConfig v) {
        this.transducer = v == null ? new OnlineTransducerModelConfig() : v;
    }
    public OnlineParaformerModelConfig getParaformer() { return paraformer; }
    public void setParaformer(OnlineParaformerModelConfig v) {
        this.paraformer = v == null ? new OnlineParaformerModelConfig() : v;
    }
    public OnlineZipformer2CtcModelConfig getZipformer2Ctc() { return zipformer2Ctc; }
    public void setZipformer2Ctc(OnlineZipformer2CtcModelConfig v) {
        this.zipformer2Ctc = v == null ? new OnlineZipformer2CtcModelConfig() : v;
    }
    public OnlineNeMoCtcModelConfig getNeMoCtc() { return neMoCtc; }
    public void setNeMoCtc(OnlineNeMoCtcModelConfig v) {
        this.neMoCtc = v == null ? new OnlineNeMoCtcModelConfig() : v;
    }
    public OnlineToneCtcModelConfig getToneCtc() { return toneCtc; }
    public void setToneCtc(OnlineToneCtcModelConfig v) {
        this.toneCtc = v == null ? new OnlineToneCtcModelConfig() : v;
    }
    public String getTokens() { return tokens; }
    public void setTokens(String v) { this.tokens = v == null ? "" : v; }
    public int getNumThreads() { return numThreads; }
    public void setNumThreads(int v) { this.numThreads = v; }
    public boolean getDebug() { return debug; }
    public void setDebug(boolean v) { this.debug = v; }
    public String getProvider() { return provider; }
    public void setProvider(String v) { this.provider = v == null ? "cpu" : v; }
    public String getModelType() { return modelType; }
    public void setModelType(String v) { this.modelType = v == null ? "" : v; }
    public String getModelingUnit() { return modelingUnit; }
    public void setModelingUnit(String v) { this.modelingUnit = v == null ? "cjkchar" : v; }
    public String getBpeVocab() { return bpeVocab; }
    public void setBpeVocab(String v) { this.bpeVocab = v == null ? "" : v; }
}
