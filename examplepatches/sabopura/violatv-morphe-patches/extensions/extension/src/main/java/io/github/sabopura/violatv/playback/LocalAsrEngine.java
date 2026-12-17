package io.github.sabopura.violatv.playback;

import android.util.Log;

import java.io.File;
import java.util.function.Consumer;

import io.github.sabopura.violatv.core.Guard;

/**
 * JNI bridge to the bundled libviolatv_asr.so (transcribe.cpp for Cohere Transcribe 2.0 Nano).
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

    private static final Object LOCK = new Object();
    static Consumer<String> libLoader = System::loadLibrary;
    static OpenFn openFn = LocalAsrEngine::nativeOpen;
    static AbortFn abortFn = LocalAsrEngine::nativeRequestAbort;
    static TranscribeFn transcribeFn = LocalAsrEngine::nativeTranscribe;
    static CloseFn closeFn = LocalAsrEngine::nativeClose;
    static VersionFn versionFn = LocalAsrEngine::nativeVersion;

    static volatile boolean libLoaded;
    private static volatile long handle;
    private static volatile String loadedPath;
    private static volatile int loadedThreads;

    private LocalAsrEngine() {
    }

    private static void ensureLibrary() {
        if (!libLoaded) {
            synchronized (LOCK) {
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

    static boolean ensureOpen(File modelFile, int threads) {
        if (modelFile == null || !modelFile.isFile()) return false;
        try {
            ensureLibrary();
        } catch (Throwable error) {
            Log.e(Guard.TAG, "Failed to load libviolatv_asr.so: " + error);
            return false;
        }
        String path = modelFile.getAbsolutePath();
        synchronized (LOCK) {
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

    static void close() {
        synchronized (LOCK) {
            closeLocked();
        }
    }

    private static void closeLocked() {
        long ptr = handle;
        handle = 0L;
        loadedPath = null;
        loadedThreads = 0;
        if (ptr != 0L) closeFn.close(ptr);
    }

    private static native long nativeOpen(String modelPath, int nThreads);
    private static native void nativeRequestAbort(long ptr);
    private static native String nativeTranscribe(long ptr, float[] pcm, String language, boolean cleanStyle);
    private static native void nativeClose(long ptr);
    private static native String nativeVersion();
}
