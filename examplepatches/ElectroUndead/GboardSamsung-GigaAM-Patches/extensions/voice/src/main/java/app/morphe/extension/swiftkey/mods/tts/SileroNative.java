package app.morphe.extension.swiftkey.mods.tts;

import android.util.Log;

/**
 * JNI bridge to {@code libsilero_ort_jni.so}, kept in its native-bound package name so the
 * prebuilt ARM64 shared library links directly without recompilation.
 */
public final class SileroNative {
    private static final String TAG = "GboardSileroTts";
    private static volatile boolean loadAttempted = false;
    private static volatile boolean loaded = false;

    private SileroNative() {}

    public static synchronized boolean ensureLoaded() {
        if (loadAttempted) return loaded;
        loadAttempted = true;
        try {
            try {
                System.loadLibrary("onnxruntime");
            } catch (Throwable ignored) {}
            System.loadLibrary("silero_ort_jni");
            loaded = true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to load libsilero_ort_jni.so", t);
            loaded = false;
        }
        return loaded;
    }

    public static boolean isAvailable() {
        return ensureLoaded();
    }

    public static native long nativeCreate(
            String acousticPath,
            String vocoderPath,
            String ngramPath,
            int numThreads);

    public static native void nativeDestroy(long handle);

    public static native int[] nativePredictNgram(long handle, long[] ind, long[] offsets);

    public static native short[] nativeSynthesize(
            long handle,
            long[] sequence,
            long speakerId,
            float speed);
}
