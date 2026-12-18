/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

public final class OnlineTransducerModelConfig {
    private String encoder = "";
    private String decoder = "";
    private String joiner = "";
    private QnnConfig qnnConfig = new QnnConfig();

    public OnlineTransducerModelConfig() {}

    public OnlineTransducerModelConfig(String encoder, String decoder, String joiner) {
        this(encoder, decoder, joiner, new QnnConfig());
    }

    public OnlineTransducerModelConfig(String encoder, String decoder, String joiner, QnnConfig qnnConfig) {
        this.encoder = encoder == null ? "" : encoder;
        this.decoder = decoder == null ? "" : decoder;
        this.joiner = joiner == null ? "" : joiner;
        this.qnnConfig = qnnConfig == null ? new QnnConfig() : qnnConfig;
    }

    public String getEncoder() { return encoder; }
    public void setEncoder(String v) { this.encoder = v == null ? "" : v; }
    public String getDecoder() { return decoder; }
    public void setDecoder(String v) { this.decoder = v == null ? "" : v; }
    public String getJoiner() { return joiner; }
    public void setJoiner(String v) { this.joiner = v == null ? "" : v; }
    public QnnConfig getQnnConfig() { return qnnConfig; }
    public void setQnnConfig(QnnConfig v) { this.qnnConfig = v == null ? new QnnConfig() : v; }
}
