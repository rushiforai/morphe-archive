/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

import dev.abotmaker.ramblerenhancements.RamblerOfflineNativeLoader;

public final class OnlineStream {
    static {
        RamblerOfflineNativeLoader.ensureLoadedIfInitialized();
    }

    private long ptr;

    public OnlineStream() {
        this(0L);
    }

    public OnlineStream(long ptr) {
        this.ptr = ptr;
    }

    public synchronized long getPtr() { return ptr; }
    public synchronized void setPtr(long ptr) { this.ptr = ptr; }

    private synchronized long requirePtr() {
        if (ptr == 0L) {
            throw new IllegalStateException("OnlineStream is not initialized or has been released");
        }
        return ptr;
    }

    public synchronized void acceptWaveform(float[] samples, int sampleRate) {
        acceptWaveform(requirePtr(), samples == null ? new float[0] : samples, sampleRate);
    }

    public synchronized void inputFinished() {
        inputFinished(requirePtr());
    }

    public synchronized void setOption(String key, String value) {
        setOption(requirePtr(), key == null ? "" : key, value == null ? "" : value);
    }

    public synchronized String getOption(String key) {
        return getOption(requirePtr(), key == null ? "" : key);
    }

    public synchronized void release() {
        if (ptr != 0L) {
            long p = ptr;
            ptr = 0L;
            delete(p);
        }
    }

    @Override
    protected void finalize() throws Throwable {
        try { release(); } finally { super.finalize(); }
    }

    private native void acceptWaveform(long ptr, float[] samples, int sampleRate);
    private native void inputFinished(long ptr);
    private native void setOption(long ptr, String key, String value);
    private native String getOption(long ptr, String key);
    private native void delete(long ptr);
}
