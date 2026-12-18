/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

public final class OnlineParaformerModelConfig {
    private String encoder = "";
    private String decoder = "";

    public OnlineParaformerModelConfig() {}

    public OnlineParaformerModelConfig(String encoder, String decoder) {
        this.encoder = encoder == null ? "" : encoder;
        this.decoder = decoder == null ? "" : decoder;
    }

    public String getEncoder() { return encoder; }
    public void setEncoder(String v) { this.encoder = v == null ? "" : v; }
    public String getDecoder() { return decoder; }
    public void setDecoder(String v) { this.decoder = v == null ? "" : v; }
}
