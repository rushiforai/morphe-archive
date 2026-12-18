/*
 * Pure-Java sherpa-onnx v1.13.8 JNI wrapper adapted from k2-fsa/sherpa-onnx.
 *
 * Copyright (c) 2022-2026 Xiaomi Corporation (k2-fsa/sherpa-onnx)
 * Copyright (c) 2026 Rambler Bangla contributors
 * Licensed under the Apache License, Version 2.0.
 */
package com.k2fsa.sherpa.onnx;

import android.content.res.AssetManager;
import dev.abotmaker.ramblerenhancements.RamblerOfflineNativeLoader;

public final class OnlineRecognizer {
    static {
        RamblerOfflineNativeLoader.ensureLoadedIfInitialized();
    }

    private final OnlineRecognizerConfig config;
    private long ptr;

    public OnlineRecognizer(AssetManager assetManager, OnlineRecognizerConfig config) {
        this.config = config == null ? new OnlineRecognizerConfig() : config;
        long created = assetManager != null
                ? newFromAsset(assetManager, this.config)
                : newFromFile(this.config);
        this.ptr = requireCreatedPtr(created);
    }

    public OnlineRecognizer(OnlineRecognizerConfig config) {
        this(null, config);
    }

    private OnlineRecognizer(OnlineRecognizerConfig config, long rawPtr) {
        this.config = config == null ? new OnlineRecognizerConfig() : config;
        this.ptr = rawPtr;
    }

    public static OnlineRecognizer createUninitializedForTesting() {
        return new OnlineRecognizer(new OnlineRecognizerConfig(), 0L);
    }

    public static long requireCreatedPtr(long ptr) {
        if (ptr == 0L) {
            throw new IllegalStateException("Failed to initialize sherpa-onnx OnlineRecognizer");
        }
        return ptr;
    }

    private synchronized long requirePtr() {
        if (ptr == 0L) {
            throw new IllegalStateException("OnlineRecognizer is not initialized or has been released");
        }
        return ptr;
    }

    private static long requireStreamPtr(OnlineStream stream) {
        if (stream == null || stream.getPtr() == 0L) {
            throw new IllegalStateException("OnlineStream is null or has been released");
        }
        return stream.getPtr();
    }

    public OnlineRecognizerConfig getConfig() { return config; }

    public synchronized OnlineStream createStream() {
        return createStream("");
    }

    public synchronized OnlineStream createStream(String hotwords) {
        long streamPtr = createStream(requirePtr(), hotwords == null ? "" : hotwords);
        if (streamPtr == 0L) {
            throw new IllegalStateException("Failed to create sherpa-onnx OnlineStream");
        }
        return new OnlineStream(streamPtr);
    }

    public synchronized void reset(OnlineStream stream) {
        reset(requirePtr(), requireStreamPtr(stream));
    }

    public synchronized void decode(OnlineStream stream) {
        decode(requirePtr(), requireStreamPtr(stream));
    }

    public synchronized boolean isEndpoint(OnlineStream stream) {
        return isEndpoint(requirePtr(), requireStreamPtr(stream));
    }

    public synchronized boolean isReady(OnlineStream stream) {
        return isReady(requirePtr(), requireStreamPtr(stream));
    }

    public synchronized OnlineRecognizerResult getResult(OnlineStream stream) {
        return getResult(requirePtr(), requireStreamPtr(stream));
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

    private native void delete(long ptr);
    private native long newFromAsset(AssetManager assetManager, OnlineRecognizerConfig config);
    private native long newFromFile(OnlineRecognizerConfig config);
    private native long createStream(long ptr, String hotwords);
    private native void reset(long ptr, long streamPtr);
    private native void decode(long ptr, long streamPtr);
    private native boolean isEndpoint(long ptr, long streamPtr);
    private native boolean isReady(long ptr, long streamPtr);
    private native OnlineRecognizerResult getResult(long ptr, long streamPtr);
    public static native void prependAdspLibraryPath(String path);
}
