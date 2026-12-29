package com.zboard.extension.nativecore;

import android.graphics.Bitmap;

/**
 * JNI bridge to the native Rust core (`libzboard_core.so`, arm64-v8a).
 * Gracefully falls back to pure-Java implementations if the native library
 * is unavailable on the current ABI or device.
 */
public final class ZBoardNativeCore {
    private static final boolean LOADED;

    static {
        boolean ok = false;
        try {
            System.loadLibrary("zboard_core");
            ok = nativeCoreVersion() >= 300;
        } catch (Throwable ignored) {
            ok = false;
        }
        LOADED = ok;
    }

    private ZBoardNativeCore() {
    }

    public static boolean isLoaded() {
        return LOADED;
    }

    public static int coreVersion() {
        if (!LOADED) return 0;
        try {
            return nativeCoreVersion();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Runs the native Rust StackBlur in-place on a mutable ARGB_8888 bitmap.
     * Returns true if Rust handled the blur, false if the caller should fall back to Java.
     */
    public static boolean blurBitmapInPlace(Bitmap bitmap, int radius) {
        if (!LOADED || bitmap == null || radius < 1) return false;
        try {
            int w = bitmap.getWidth();
            int h = bitmap.getHeight();
            if (w <= 0 || h <= 0) return false;
            int[] pixels = new int[w * h];
            bitmap.getPixels(pixels, 0, w, 0, 0, w, h);
            boolean ok = nativeStackBlur(pixels, w, h, radius);
            if (ok) {
                bitmap.setPixels(pixels, 0, w, 0, 0, w, h);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static float springStep(float value, float velocity, float target,
                                   float stiffness, float damping, float dt) {
        if (LOADED) {
            try {
                return nativeSpringStep(value, velocity, target, stiffness, damping, dt);
            } catch (Throwable ignored) {
            }
        }
        float clampedDt = Math.max(0f, Math.min(0.05f, dt));
        float force = -stiffness * (value - target) - damping * velocity;
        float nextVel = velocity + force * clampedDt;
        return value + nextVel * clampedDt;
    }

    private static native boolean nativeStackBlur(int[] pixels, int width, int height, int radius);
    private static native float nativeSpringStep(float value, float velocity, float target,
                                                 float stiffness, float damping, float dt);
    private static native int nativeCoreVersion();
}
