/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

public final class OnlineCtcFstDecoderConfig {
    private String graph = "";
    private int maxActive = 3000;

    public OnlineCtcFstDecoderConfig() {}

    public OnlineCtcFstDecoderConfig(String graph, int maxActive) {
        this.graph = graph == null ? "" : graph;
        this.maxActive = maxActive;
    }

    public String getGraph() { return graph; }
    public void setGraph(String v) { this.graph = v == null ? "" : v; }
    public int getMaxActive() { return maxActive; }
    public void setMaxActive(int v) { this.maxActive = v; }
}
