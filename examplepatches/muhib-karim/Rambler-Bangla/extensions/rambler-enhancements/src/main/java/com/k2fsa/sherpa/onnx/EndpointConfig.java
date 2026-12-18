/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

public final class EndpointConfig {
    private EndpointRule rule1 = new EndpointRule(false, 2.4f, 0.0f);
    private EndpointRule rule2 = new EndpointRule(true, 1.4f, 0.0f);
    private EndpointRule rule3 = new EndpointRule(false, 0.0f, 20.0f);

    public EndpointConfig() {}

    public EndpointConfig(EndpointRule rule1, EndpointRule rule2, EndpointRule rule3) {
        this.rule1 = rule1 == null ? new EndpointRule(false, 2.4f, 0.0f) : rule1;
        this.rule2 = rule2 == null ? new EndpointRule(true, 1.4f, 0.0f) : rule2;
        this.rule3 = rule3 == null ? new EndpointRule(false, 0.0f, 20.0f) : rule3;
    }

    public EndpointRule getRule1() { return rule1; }
    public void setRule1(EndpointRule v) {
        this.rule1 = v == null ? new EndpointRule(false, 2.4f, 0.0f) : v;
    }
    public EndpointRule getRule2() { return rule2; }
    public void setRule2(EndpointRule v) {
        this.rule2 = v == null ? new EndpointRule(true, 1.4f, 0.0f) : v;
    }
    public EndpointRule getRule3() { return rule3; }
    public void setRule3(EndpointRule v) {
        this.rule3 = v == null ? new EndpointRule(false, 0.0f, 20.0f) : v;
    }
}
