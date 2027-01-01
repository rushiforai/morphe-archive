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
            ok = nativeCoreVersion() >= 321;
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

    /**
     * Computes one frame of the 0.5s smooth fade-blur window-switch transition in Rust.
     * Uses fixed-point x1000 ints in {@code out} (length >= 4) to avoid allocations:
     *   out[0] = contentAlpha * 1000
     *   out[1] = blurRadiusPx * 1000
     *   out[2] = veilAlpha    * 1000
     *   out[3] = scale        * 1000
     * Returns true while active, false once complete.
     */
    public static boolean computeWindowFadeBlurFrame(
            int elapsedMs, int durationMs, int targetBlurPx, boolean dark, int[] out) {
        if (out == null || out.length < 4 || durationMs <= 0) return false;
        if (LOADED) {
            try {
                return nativeWindowFadeBlurFrameInt(elapsedMs, durationMs, targetBlurPx, dark, out);
            } catch (Throwable ignored) {
            }
        }
        // Pure-Java fallback matching the Rust curve exactly
        float t = Math.max(0f, Math.min(1f, elapsedMs / (float) durationMs));
        float smooth = t * t * t * (t * (t * 6f - 15f) + 10f);
        float inv = 1f - t;
        float easeOut = 1f - inv * inv * inv;
        float contentAlpha = 0.22f + 0.78f * easeOut;
        float blurPx = 0f;
        if (targetBlurPx > 0) {
            float swell = (float) Math.sin(Math.PI * Math.pow(t, 0.82));
            blurPx = targetBlurPx * (0.58f + 0.42f * smooth + 0.20f * swell);
            blurPx = Math.max(1f, Math.min(Math.max(targetBlurPx * 1.28f, targetBlurPx + 6f), blurPx));
        }
        float veilAlpha = (dark ? 0.36f : 0.26f) * (1f - smooth);
        float scale = 0.985f + 0.015f * smooth;
        out[0] = Math.round(contentAlpha * 1000f);
        out[1] = Math.round(blurPx * 1000f);
        out[2] = Math.round(veilAlpha * 1000f);
        out[3] = Math.round(scale * 1000f);
        return elapsedMs < durationMs;
    }

    /**
     * Computes selected/unselected AI Writer squircle colors in Rust.
     * Guarantees selected option renders a vibrant blue background with pure white icon & text.
     * Writes [fillArgb, textArgb, borderArgb, iconTintArgb] into {@code out} (length >= 4).
     */
    public static void computeAiSquircleColors(
            int accentArgb, int letterFillArgb, boolean dark, boolean active, int[] out) {
        if (out == null || out.length < 4) return;
        if (LOADED) {
            try {
                if (nativeAiSquircleColors(accentArgb, letterFillArgb, dark, active, out)) {
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        if (active) {
            int ar = (accentArgb >> 16) & 0xff;
            int ag = (accentArgb >> 8) & 0xff;
            int ab = accentArgb & 0xff;
            int chroma = Math.max(ar, Math.max(ag, ab)) - Math.min(ar, Math.min(ag, ab));
            int br, bg, bb;
            if (chroma >= 48 && ab >= ar) {
                br = ar; bg = ag; bb = ab;
            } else if (dark) {
                br = 0x2B; bg = 0x7F; bb = 0xFF;
            } else {
                br = 0x1A; bg = 0x73; bb = 0xE8;
            }
            out[0] = (0xF2 << 24) | (br << 16) | (bg << 8) | bb;
            out[1] = 0xFFFFFFFF;
            out[2] = 0x80FFFFFF;
            out[3] = 0xFFFFFFFF;
        } else {
            int fg = dark ? 0xF2FFFFFF : 0xE6000000;
            out[0] = letterFillArgb;
            out[1] = fg;
            out[2] = dark ? 0x2EFFFFFF : 0x22000000;
            out[3] = fg;
        }
    }

    public static int blendArgb(int dst, int src, float t) {
        if (LOADED) {
            try {
                return nativeBlendArgb(dst, src, t);
            } catch (Throwable ignored) {
            }
        }
        float c = Math.max(0f, Math.min(1f, t));
        float inv = 1f - c;
        int a = Math.round(((dst >>> 24) * inv) + ((src >>> 24) * c));
        int r = Math.round((((dst >>> 16) & 0xff) * inv) + (((src >>> 16) & 0xff) * c));
        int g = Math.round((((dst >>> 8) & 0xff) * inv) + (((src >>> 8) & 0xff) * c));
        int b = Math.round(((dst & 0xff) * inv) + ((src & 0xff) * c));
        return (Math.max(0, Math.min(255, a)) << 24)
                | (Math.max(0, Math.min(255, r)) << 16)
                | (Math.max(0, Math.min(255, g)) << 8)
                | Math.max(0, Math.min(255, b));
    }

    private static native boolean nativeStackBlur(int[] pixels, int width, int height, int radius);
    private static native float nativeSpringStep(float value, float velocity, float target,
                                                 float stiffness, float damping, float dt);
    private static native boolean nativeWindowFadeBlurFrameInt(int elapsedMs, int durationMs,
                                                               int targetBlurPx, boolean dark, int[] out);
    private static native boolean nativeAiSquircleColors(int accentArgb, int letterFillArgb,
                                                         boolean dark, boolean active, int[] out);
    private static native int nativeBlendArgb(int dst, int src, float t);
    private static native int nativeCoreVersion();
}
