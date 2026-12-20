/*
 * JNI binding class for lazily loaded libhexllm.so (statically linked llama.cpp b13510).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

/** Native entry points exported by {@code libhexllm.so}. */
public final class RamblerHexLlmNative {
    private RamblerHexLlmNative() {}

    public static native long nativeOpen(String modelPath, int nCtx, int nThreads);

    public static native String nativeGenerate(long handle, String prompt, int maxTokens, float temperature, String[] stopSeqs);

    public static native void nativeAbort(long handle);

    public static native void nativeClose(long handle);
}
