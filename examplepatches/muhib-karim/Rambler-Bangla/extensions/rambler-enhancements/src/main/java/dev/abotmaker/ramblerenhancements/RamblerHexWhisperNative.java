/*
 * JNI binding to libhexspeech.so (whisper.cpp GGML inference) adapted from Anomaly Hex (MIT).
 *
 * Copyright (C) 2025-2026 Anomaly / Hex contributors (MIT License)
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the MIT / GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.res.AssetManager;

/**
 * Low-level JNI bridge matching {@code hexspeech.cpp} native entrypoints in {@code libhexspeech.so}.
 */
public final class RamblerHexWhisperNative {
    static {
        RamblerOfflineNativeLoader.ensureHexSpeechLoadedIfInitialized();
    }

    private RamblerHexWhisperNative() {}

    public static native long load(AssetManager assets, String filePath);

    public static native void free(long ctx);

    public static native void abort(long job);

    public static native long usableCores(long fastMask, int threads);

    public static native long poolCores(long handle);

    public static native boolean threadPool(long handle, int threads, long fastMask);

    public static native long[] timings();

    public static native String library();

    public static native long[] language();

    public static native byte[] decode(
            long handle,
            boolean small,
            short[] samples,
            int count,
            int threads,
            String language,
            boolean translate,
            String prompt,
            long job);
}
