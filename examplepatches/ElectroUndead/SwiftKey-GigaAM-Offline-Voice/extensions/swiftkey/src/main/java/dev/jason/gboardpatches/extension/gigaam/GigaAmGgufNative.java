package dev.jason.gboardpatches.extension.gigaam;

public final class GigaAmGgufNative {
    public static volatile int loadState;

    private GigaAmGgufNative() {}

    public static boolean ensureLoaded() {
        int state = loadState;
        if (state != 0) return state > 0;
        synchronized (GigaAmGgufNative.class) {
            if (loadState == 0) {
                try {
                    System.loadLibrary("transcribe_jni");
                    loadState = 1;
                } catch (Throwable ignored) {
                    loadState = -1;
                }
            }
            return loadState > 0;
        }
    }

    public static native long nativeOpen(String path, int threads, boolean useMmap);
    public static native int nativeLastError();
    public static native String nativeRunBatch(long handle, float[] pcm, String languageOrNull);
    public static native void nativeRequestAbort(long handle);
    public static native int nativeStreamBegin(long handle, String languageOrNull);
    public static native int nativeStreamFeed(long handle, float[] pcmChunk);
    public static native String nativeStreamText(long handle);
    public static native String nativeStreamFinalize(long handle);
    public static native void nativeClose(long handle);
    public static native float[] nativeTimings(long handle);
}
