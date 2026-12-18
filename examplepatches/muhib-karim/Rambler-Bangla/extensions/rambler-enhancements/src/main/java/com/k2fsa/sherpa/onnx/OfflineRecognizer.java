package com.k2fsa.sherpa.onnx;

import android.content.res.AssetManager;
import dev.abotmaker.ramblerenhancements.RamblerOfflineNativeLoader;

public final class OfflineRecognizer {
    static {
        RamblerOfflineNativeLoader.ensureLoadedIfInitialized();
    }

    private final OfflineRecognizerConfig config;
    private long ptr;

    public OfflineRecognizer(AssetManager assetManager, OfflineRecognizerConfig config) {
        this.config = config == null ? new OfflineRecognizerConfig() : config;
        long created = assetManager != null
                ? newFromAsset(assetManager, this.config)
                : newFromFile(this.config);
        this.ptr = requireCreatedPtr(created);
    }

    public OfflineRecognizer(OfflineRecognizerConfig config) {
        this(null, config);
    }

    private OfflineRecognizer(OfflineRecognizerConfig config, long rawPtr) {
        this.config = config == null ? new OfflineRecognizerConfig() : config;
        this.ptr = rawPtr;
    }

    public static OfflineRecognizer createUninitializedForTesting() {
        return new OfflineRecognizer(new OfflineRecognizerConfig(), 0L);
    }

    public static long requireCreatedPtr(long ptr) {
        if (ptr == 0L) {
            throw new IllegalStateException("Failed to initialize sherpa-onnx OfflineRecognizer");
        }
        return ptr;
    }

    private synchronized long requirePtr() {
        if (ptr == 0L) {
            throw new IllegalStateException("OfflineRecognizer is not initialized or has been released");
        }
        return ptr;
    }

    public OfflineRecognizerConfig getConfig() { return config; }

    public synchronized OfflineStream createStream() {
        long streamPtr = createStream(requirePtr());
        if (streamPtr == 0L) {
            throw new IllegalStateException("Failed to create sherpa-onnx OfflineStream");
        }
        return new OfflineStream(streamPtr);
    }

    public synchronized OfflineStream createStream(String hotwords) {
        long streamPtr = createStreamWithHotwords(requirePtr(), hotwords == null ? "" : hotwords);
        if (streamPtr == 0L) {
            throw new IllegalStateException("Failed to create sherpa-onnx OfflineStream with hotwords");
        }
        return new OfflineStream(streamPtr);
    }

    public synchronized OfflineRecognizerResult getResult(OfflineStream stream) {
        requirePtr();
        if (stream == null || stream.getPtr() == 0L) {
            throw new IllegalStateException("OfflineStream is null or has been released");
        }
        return getResult(stream.getPtr());
    }

    public synchronized void decode(OfflineStream stream) {
        long p = requirePtr();
        if (stream == null || stream.getPtr() == 0L) {
            throw new IllegalStateException("OfflineStream is null or has been released");
        }
        decode(p, stream.getPtr());
    }

    public synchronized void setConfig(OfflineRecognizerConfig config) {
        setConfig(requirePtr(), config == null ? new OfflineRecognizerConfig() : config);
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
    private native long createStream(long ptr);
    private native long createStreamWithHotwords(long ptr, String hotwords);
    private native void setConfig(long ptr, OfflineRecognizerConfig config);
    private native long newFromAsset(AssetManager assetManager, OfflineRecognizerConfig config);
    private native long newFromFile(OfflineRecognizerConfig config);
    private native void decode(long ptr, long streamPtr);
    private native OfflineRecognizerResult getResult(long streamPtr);
    public static native void prependAdspLibraryPath(String path);
}
