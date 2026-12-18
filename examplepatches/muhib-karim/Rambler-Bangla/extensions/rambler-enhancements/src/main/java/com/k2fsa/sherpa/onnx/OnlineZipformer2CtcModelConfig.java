/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

public final class OnlineZipformer2CtcModelConfig {
    private String model = "";

    public OnlineZipformer2CtcModelConfig() {}

    public OnlineZipformer2CtcModelConfig(String model) {
        this.model = model == null ? "" : model;
    }

    public String getModel() { return model; }
    public void setModel(String v) { this.model = v == null ? "" : v; }
}
