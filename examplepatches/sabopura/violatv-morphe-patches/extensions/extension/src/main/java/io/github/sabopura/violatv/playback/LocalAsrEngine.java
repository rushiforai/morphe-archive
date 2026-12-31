package io.github.sabopura.violatv.playback;

import android.util.Log;

import java.io.File;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import io.github.sabopura.violatv.core.Guard;

/**
 * JNI bridge to the bundled libviolatv_asr.so (transcribe.cpp for Cohere Transcribe 2.0 Nano and Silero VAD v6.2).
 * Always called from the isolated :asr service process so native memory stays off Twitch's main process.
 */
final class LocalAsrEngine {
    interface OpenFn {
        long open(String modelPath, int nThreads);
    }

    interface AbortFn {
        void abort(long ptr);
    }

    interface TranscribeFn {
        String transcribe(long ptr, float[] pcm, String language, boolean cleanStyle);
    }

    interface CloseFn {
        void close(long ptr);
    }

    interface VersionFn {
        String version();
    }

    interface VadOpenFn {
        long open(String modelPath);
    }

    interface VadFeedFn {
        float feed(long ptr, float[] pcm, int offset, int length);
    }

    interface VadResetFn {
        void reset(long ptr);
    }

    interface VadCloseFn {
        void close(long ptr);
    }

    private static final Object LIB_LOCK = new Object();
    private static final Object ASR_LOCK = new Object();
    private static final Object VAD_LOCK = new Object();
    static Consumer<String> libLoader = System::loadLibrary;
    static OpenFn openFn = LocalAsrEngine::nativeOpen;
    static AbortFn abortFn = LocalAsrEngine::nativeRequestAbort;
    static TranscribeFn transcribeFn = LocalAsrEngine::nativeTranscribe;
    static CloseFn closeFn = LocalAsrEngine::nativeClose;
    static VersionFn versionFn = LocalAsrEngine::nativeVersion;
    static VadOpenFn vadOpenFn = LocalAsrEngine::nativeVadOpen;
    static VadFeedFn vadFeedFn = LocalAsrEngine::nativeVadFeed;
    static VadResetFn vadResetFn = LocalAsrEngine::nativeVadReset;
    static VadCloseFn vadCloseFn = LocalAsrEngine::nativeVadClose;

    static volatile boolean libLoaded;
    private static volatile long handle;
    private static volatile String loadedPath;
    private static volatile int loadedThreads;
    private static volatile long vadHandle;
    private static volatile String loadedVadPath;

    private LocalAsrEngine() {
    }

    private static void ensureLibrary() {
        if (!libLoaded) {
            synchronized (LIB_LOCK) {
                if (!libLoaded) {
                    libLoader.accept("violatv_asr");
                    libLoaded = true;
                    Log.i(Guard.TAG, "Loaded libviolatv_asr.so (" + versionFn.version() + ")");
                }
            }
        }
    }

    static boolean isLoaded() {
        return handle != 0L;
    }

    static boolean isVadLoaded() {
        return vadHandle != 0L;
    }

    static boolean isVadLoaded(File vadModelFile) {
        return vadHandle != 0L && vadModelFile != null && vadModelFile.getAbsolutePath().equals(loadedVadPath);
    }

    static boolean ensureOpen(File modelFile, int threads) {
        if (modelFile == null || !modelFile.isFile()) return false;
        try {
            ensureLibrary();
        } catch (Throwable error) {
            Log.e(Guard.TAG, "Failed to load libviolatv_asr.so: " + error);
            return false;
        }
        String path = modelFile.getAbsolutePath();
        synchronized (ASR_LOCK) {
            if (handle != 0L && path.equals(loadedPath) && loadedThreads == threads) {
                return true;
            }
            closeLocked();
            long ptr = openFn.open(path, threads);
            if (ptr == 0L) return false;
            handle = ptr;
            loadedPath = path;
            loadedThreads = threads;
            return true;
        }
    }

    static boolean openVad(File vadModelFile) {
        if (vadModelFile == null || !vadModelFile.isFile()) return false;
        try {
            ensureLibrary();
        } catch (Throwable error) {
            Log.e(Guard.TAG, "Failed to load libviolatv_asr.so for VAD: " + error);
            return false;
        }
        String path = vadModelFile.getAbsolutePath();
        synchronized (VAD_LOCK) {
            if (vadHandle != 0L && path.equals(loadedVadPath)) {
                vadResetFn.reset(vadHandle);
                return true;
            }
            closeVadLocked();
            long ptr = vadOpenFn.open(path);
            if (ptr == 0L) return false;
            vadHandle = ptr;
            loadedVadPath = path;
            return true;
        }
    }

    static float feedVad(float[] pcm, int offset, int length) {
        if (pcm == null || offset < 0 || length <= 0 || offset > pcm.length - length) return -2.0f;
        synchronized (VAD_LOCK) {
            long ptr = vadHandle;
            if (ptr == 0L) return -2.0f;
            return vadFeedFn.feed(ptr, pcm, offset, length);
        }
    }

    static void resetVad() {
        synchronized (VAD_LOCK) {
            long ptr = vadHandle;
            if (ptr != 0L) vadResetFn.reset(ptr);
        }
    }

    static boolean closeVadIfIdle(BooleanSupplier idle) {
        synchronized (VAD_LOCK) {
            if (!idle.getAsBoolean()) return false;
            closeVadLocked();
            return true;
        }
    }

    static void requestAbort() {
        long ptr = handle;
        if (ptr != 0L) abortFn.abort(ptr);
    }

    static String transcribe(float[] pcm, String language, boolean cleanStyle) {
        long ptr = handle;
        if (ptr == 0L) return null;
        String lang = (language == null || language.isEmpty() || "auto".equals(language)) ? null : language;
        return transcribeFn.transcribe(ptr, pcm, lang, cleanStyle);
    }

    static boolean closeIfIdle(BooleanSupplier idle) {
        synchronized (ASR_LOCK) {
            // Check ownership under both locks. Release the detector before the decoder waits for inference,
            // so a new reader can open its detector immediately and cannot lose it to this eviction.
            if (!closeVadIfIdle(idle)) return false;
            closeLocked();
            return true;
        }
    }

    private static void closeLocked() {
        long ptr = handle;
        handle = 0L;
        loadedPath = null;
        loadedThreads = 0;
        if (ptr != 0L) closeFn.close(ptr);
    }

    private static void closeVadLocked() {
        long ptr = vadHandle;
        vadHandle = 0L;
        loadedVadPath = null;
        if (ptr != 0L) vadCloseFn.close(ptr);
    }

    private static native long nativeOpen(String modelPath, int nThreads);
    private static native void nativeRequestAbort(long ptr);
    private static native String nativeTranscribe(long ptr, float[] pcm, String language, boolean cleanStyle);
    private static native void nativeClose(long ptr);
    private static native String nativeVersion();
    private static native long nativeVadOpen(String modelPath);
    private static native float nativeVadFeed(long ptr, float[] pcm, int offset, int length);
    private static native void nativeVadReset(long ptr);
    private static native void nativeVadClose(long ptr);
}
