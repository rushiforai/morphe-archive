package com.k2fsa.sherpa.onnx;

import android.content.res.AssetManager;
import dev.abotmaker.ramblerenhancements.RamblerOfflineNativeLoader;

public final class Vad {
    static {
        RamblerOfflineNativeLoader.ensureLoadedIfInitialized();
    }

    private VadModelConfig config;
    private long ptr;

    public Vad(AssetManager assetManager, VadModelConfig config) {
        this.config = config == null ? new VadModelConfig() : config;
        long created = assetManager != null
                ? newFromAsset(assetManager, this.config)
                : newFromFile(this.config);
        this.ptr = requireCreatedPtr(created);
    }

    public Vad(VadModelConfig config) {
        this(null, config);
    }

    private Vad(VadModelConfig config, long rawPtr) {
        this.config = config == null ? new VadModelConfig() : config;
        this.ptr = rawPtr;
    }

    public static Vad createUninitializedForTesting() {
        return new Vad(new VadModelConfig(), 0L);
    }

    public static long requireCreatedPtr(long ptr) {
        if (ptr == 0L) {
            throw new IllegalStateException("Failed to initialize sherpa-onnx Vad");
        }
        return ptr;
    }

    private synchronized long requirePtr() {
        if (ptr == 0L) {
            throw new IllegalStateException("Vad is not initialized or has been released");
        }
        return ptr;
    }

    public VadModelConfig getConfig() { return config; }
    public void setConfig(VadModelConfig config) { this.config = config; }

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

    public synchronized float compute(float[] samples) {
        return compute(requirePtr(), samples == null ? new float[0] : samples);
    }

    public synchronized void acceptWaveform(float[] samples) {
        acceptWaveform(requirePtr(), samples == null ? new float[0] : samples);
    }

    public synchronized boolean empty() { return empty(requirePtr()); }
    public synchronized void pop() { pop(requirePtr()); }
    public synchronized SpeechSegment front() { return front(requirePtr()); }
    public synchronized void clear() { clear(requirePtr()); }
    public synchronized boolean isSpeechDetected() { return isSpeechDetected(requirePtr()); }
    public synchronized void reset() { reset(requirePtr()); }
    public synchronized void flush() { flush(requirePtr()); }

    private native void delete(long ptr);
    private native long newFromAsset(AssetManager assetManager, VadModelConfig config);
    private native long newFromFile(VadModelConfig config);
    private native void acceptWaveform(long ptr, float[] samples);
    private native float compute(long ptr, float[] samples);
    private native boolean empty(long ptr);
    private native void pop(long ptr);
    private native void clear(long ptr);
    private native SpeechSegment front(long ptr);
    private native boolean isSpeechDetected(long ptr);
    private native void reset(long ptr);
    private native void flush(long ptr);
}
