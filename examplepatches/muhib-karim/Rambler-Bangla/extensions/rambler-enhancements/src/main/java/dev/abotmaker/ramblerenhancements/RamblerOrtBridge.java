/*
 * Minimal JNI bridge into librambler_shobdo_ort.so + libonnxruntime.so for Shobdo & INT8 NMT models.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;

/**
 * Thin Java wrapper around {@code librambler_shobdo_ort.so}'s pure-C11 ONNX Runtime JNI shim.
 * Powers streaming Shobdo Ear ASR, Shobdo Sense INT8 repair, and Milestone 3 ONNX NMT models.
 */
public final class RamblerOrtBridge {
    public static final int TYPE_FLOAT = 1;
    public static final int TYPE_INT32 = 6;
    public static final int TYPE_INT64 = 7;
    public static final int TYPE_BOOL = 9;

    public static final class RunResult {
        public final Object[] outputs;
        public final int[] types;
        public final long[][] shapes;

        public RunResult(Object[] outputs, int[] types, long[][] shapes) {
            this.outputs = outputs;
            this.types = types;
            this.shapes = shapes;
        }

        public float[] floatOutput(int index) {
            return (float[]) outputs[index];
        }

        public long[] longOutput(int index) {
            return (long[]) outputs[index];
        }
    }

    private RamblerOrtBridge() {}

    static void bindOrtLibraryPath(String ortAbsPath) {
        if (ortAbsPath != null && !ortAbsPath.trim().isEmpty()) {
            nativeSetOrtLibraryPath(ortAbsPath.trim());
        }
    }

    public static boolean ensureReady(Context context) {
        return RamblerOfflineNativeLoader.ensureLoaded(context);
    }

    public static String getOrtVersion(Context context) {
        if (!RamblerOfflineNativeLoader.ensureLoaded(context)) {
            return "";
        }
        return nativeGetOrtVersion();
    }

    public static long createSession(Context context, String modelPath, int intraOpThreads) {
        if (!RamblerOfflineNativeLoader.ensureLoaded(context)) {
            throw new IllegalStateException("Offline ONNX Runtime native libraries unavailable.");
        }
        return nativeCreateSession(modelPath, intraOpThreads);
    }

    public static void releaseSession(long sessionPtr) {
        if (sessionPtr != 0L && RamblerOfflineNativeLoader.isLoaded()) {
            nativeReleaseSession(sessionPtr);
        }
    }

    public static RunResult run(
            long sessionPtr,
            String[] inNames,
            int[] inTypes,
            Object[] inBuffers,
            long[][] inShapes,
            String[] outNames) {
        if (sessionPtr == 0L) {
            throw new IllegalStateException("ORT session handle is 0.");
        }
        int outCount = outNames == null ? 0 : outNames.length;
        int[] outTypes = new int[outCount];
        long[][] outShapes = new long[outCount][];
        Object[] outputs = nativeRun(
                sessionPtr, inNames, inTypes, inBuffers, inShapes, outNames, outTypes, outShapes);
        return new RunResult(outputs, outTypes, outShapes);
    }

    private static native void nativeSetOrtLibraryPath(String ortPath);
    private static native String nativeGetOrtVersion();
    private static native long nativeCreateSession(String modelPath, int intraOpThreads);
    private static native void nativeReleaseSession(long ptr);
    private static native Object[] nativeRun(
            long ptr,
            String[] inNames,
            int[] inTypes,
            Object[] inBuffers,
            long[][] inShapes,
            String[] outNames,
            int[] outTypesOut,
            long[][] outShapesOut);
}
