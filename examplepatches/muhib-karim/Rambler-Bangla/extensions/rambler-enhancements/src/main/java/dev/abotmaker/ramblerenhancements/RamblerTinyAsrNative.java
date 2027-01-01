/*
 * JNI binding class for lazily loaded libtinyasr_jni.so (dkaraush/tinyasr, Apache-2.0).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

/** Native entry points exported by {@code libtinyasr_jni.so}. */
public final class RamblerTinyAsrNative {
    private RamblerTinyAsrNative() {}

    public static native int nativeVersion();

    public static native String nativeGetLastError();

    public static native void nativeAbort();

    public static native long nativeCurrentAbortEpoch();

    public static native long nativeLoadFile(String asrPath, String vadPath, int threads);

    public static native String[] nativeGetLanguages(long handle);

    /**
     * Runs TinyASR's full-context file pass ({@code tinyasr_file_*}) and returns a JSON array of
     * piece arrays (each element is {@code {"text","start","end"(,"join")}}).
     */
    public static native String nativeTranscribeFileJson(
            long handle,
            String lang,
            float[] pcm16k,
            int sampleCount,
            int beam,
            String contextTitle,
            String contextDesc,
            long expectedAbortEpoch);

    public static native void nativeFree(long handle);
}
