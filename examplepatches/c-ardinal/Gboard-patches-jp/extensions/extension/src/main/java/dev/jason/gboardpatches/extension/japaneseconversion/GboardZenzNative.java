package dev.jason.gboardpatches.extension.japaneseconversion;

/** JNI entry points of libgboardpatches_zenz.so (extensions/extension/native/zenz). */
final class GboardZenzNative {
    private GboardZenzNative() {
    }

    /** Loads the GGUF model; returns 0 when it cannot be loaded. */
    static native long nativeCreate(String modelPath, int threads);

    static native void nativeDestroy(long handle);

    /** Log-probability of each UTF-8 candidate (plus the end token) after the UTF-8 prompt. */
    static native float[] nativeScore(long handle, byte[] prompt, byte[][] candidates);

    /** Greedy generation after the prompt, up to the end token; UTF-8. */
    static native byte[] nativeGenerate(long handle, byte[] prompt, int maxTokens);
}
