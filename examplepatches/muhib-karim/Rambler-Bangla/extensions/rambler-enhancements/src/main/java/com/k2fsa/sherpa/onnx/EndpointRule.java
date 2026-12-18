/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

public final class EndpointRule {
    private boolean mustContainNonSilence = false;
    private float minTrailingSilence = 2.4f;
    private float minUtteranceLength = 0.0f;

    public EndpointRule() {}

    public EndpointRule(boolean mustContainNonSilence, float minTrailingSilence, float minUtteranceLength) {
        this.mustContainNonSilence = mustContainNonSilence;
        this.minTrailingSilence = minTrailingSilence;
        this.minUtteranceLength = minUtteranceLength;
    }

    public boolean getMustContainNonSilence() { return mustContainNonSilence; }
    public void setMustContainNonSilence(boolean v) { this.mustContainNonSilence = v; }
    public float getMinTrailingSilence() { return minTrailingSilence; }
    public void setMinTrailingSilence(float v) { this.minTrailingSilence = v; }
    public float getMinUtteranceLength() { return minUtteranceLength; }
    public void setMinUtteranceLength(float v) { this.minUtteranceLength = v; }
}
