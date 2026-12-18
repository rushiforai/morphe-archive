/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

public final class OnlineLMConfig {
    private String model = "";
    private float scale = 0.5f;

    public OnlineLMConfig() {}

    public OnlineLMConfig(String model, float scale) {
        this.model = model == null ? "" : model;
        this.scale = scale;
    }

    public String getModel() { return model; }
    public void setModel(String v) { this.model = v == null ? "" : v; }
    public float getScale() { return scale; }
    public void setScale(float v) { this.scale = v; }
}
