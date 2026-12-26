/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.opengl.GLES20;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.navigation.ChatScreenGlass;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * OpenGL ES 2.0 Studio Video Call Beauty & Skin-Smoothing Engine for Zalo WebRTC.
 *
 * <p>Intercepts {@code org.webrtc.GlShader} compilation and program activation for local camera
 * {@code samplerExternalOES} fragment shaders ({@code GlRectDrawer}, {@code ZRGBConverter}, and
 * {@code YuvConverter}) while leaving remote incoming {@code YUV}/{@code RGB}/{@code BLACK}
 * shaders untouched.
 *
 * <p>Replaces Zalo's blotchy hard-threshold green-channel box blur with a smooth elliptical YCbCr
 * skin-probability mask, 12-tap dual-ring edge-preserving bilateral skin smoothing, filmic
 * soft-knee radiance lift, subtle rosé glow, studio warmth grading, and selective non-skin eye &
 * feature clarity sharpening — live-adjustable via two {@code vec4} uniforms with zero GPU cost
 * when disabled.
 */
public final class VideoCallBeautyFilter {
    private VideoCallBeautyFilter() { }

    private static final String TAG = "VideoCallBeauty";
    private static final String UNIFORM_A = "uKxBeautyA";
    private static final String UNIFORM_B = "uKxBeautyB";
    private static final String KX_MARKER = "/* KX_STUDIO_BEAUTY_V1 */";

    public static final int PRESET_NATURAL_SILK = 0;
    public static final int PRESET_ROSE_GLOW = 1;
    public static final int PRESET_KBEAUTY_PORCELAIN = 2;
    public static final int PRESET_GOLDEN_STUDIO = 3;
    public static final int PRESET_SOFT_AIRBRUSH = 4;
    public static final int PRESET_SUBTLE_CLEAN = 5;
    public static final int PRESET_TIKTOK_STUDIO = 6;
    public static final int PRESET_WARM_TONE = 7;
    public static final int PRESET_COOL_TONE = 8;

    /** { smooth, bright, rosy, warmth, clarity } in 0..100 (warmth 50 = neutral). */
    static final int[][] PRESETS = {
        { 56, 24, 18, 54, 38 }, // Natural Silk
        { 68, 32, 40, 56, 40 }, // Rosé Glow
        { 80, 48, 24, 46, 46 }, // K-Beauty Porcelain
        { 62, 30, 26, 68, 42 }, // Golden Studio
        { 90, 40, 24, 52, 34 }, // Soft Airbrush
        { 32, 18, 10, 52, 50 }, // Subtle Clean
        { 96, 48, 30, 52, 56 }, // TikTok Studio
        { 40, 26, 14, 82, 40 }, // Warm tone
        { 40, 26, 14, 18, 40 }, // Cool tone
    };

    public static final int DEFAULT_PRESET = PRESET_NATURAL_SILK;
    public static final int DEFAULT_SMOOTH = PRESETS[DEFAULT_PRESET][0];
    public static final int DEFAULT_BRIGHT = PRESETS[DEFAULT_PRESET][1];
    public static final int DEFAULT_ROSY = PRESETS[DEFAULT_PRESET][2];
    public static final int DEFAULT_WARMTH = PRESETS[DEFAULT_PRESET][3];
    public static final int DEFAULT_CLARITY = PRESETS[DEFAULT_PRESET][4];

    private static final long CACHE_TTL_MS = 250L;

    private static final class UniformSlots {
        final int locA;
        final int locB;

        UniformSlots(int locA, int locB) {
            this.locA = locA;
            this.locB = locB;
        }
    }

    /** Immutable snapshot of normalized GPU uniform parameters (0..1, warmth -1..+1). */
    public static final class Config {
        public final boolean enabled;
        public final boolean upgradeNative;
        public final int smoothPct;
        public final int brightPct;
        public final int rosyPct;
        public final int warmthPct;
        public final int clarityPct;
        public final boolean mirrorOutgoing;

        public Config(boolean enabled, boolean upgradeNative,
                int smoothPct, int brightPct, int rosyPct, int warmthPct, int clarityPct) {
            this(enabled, upgradeNative, smoothPct, brightPct, rosyPct, warmthPct, clarityPct, false);
        }

        public Config(boolean enabled, boolean upgradeNative,
                int smoothPct, int brightPct, int rosyPct, int warmthPct, int clarityPct,
                boolean mirrorOutgoing) {
            this.enabled = enabled;
            this.upgradeNative = upgradeNative;
            this.smoothPct = clampPct(smoothPct);
            this.brightPct = clampPct(brightPct);
            this.rosyPct = clampPct(rosyPct);
            this.warmthPct = clampPct(warmthPct);
            this.clarityPct = clampPct(clarityPct);
            this.mirrorOutgoing = mirrorOutgoing;
        }

        public float smoothNorm() {
            return smoothPct / 100f;
        }

        public float brightNorm() {
            return brightPct / 100f;
        }

        public float rosyNorm() {
            return rosyPct / 100f;
        }

        /** Signed studio temperature in {@code [-1.0, +1.0]} ({@code 50 -> 0.0}). */
        public float warmthSigned() {
            return (warmthPct - 50) / 50f;
        }

        public float clarityNorm() {
            return clarityPct / 100f;
        }

        public int matchingPreset() {
            for (int i = 0; i < PRESETS.length; i++) {
                int[] p = PRESETS[i];
                if (smoothPct == p[0] && brightPct == p[1] && rosyPct == p[2]
                        && warmthPct == p[3] && clarityPct == p[4]) {
                    return i;
                }
            }
            return -1;
        }

        public static Config defaults() {
            return new Config(false, true,
                DEFAULT_SMOOTH, DEFAULT_BRIGHT, DEFAULT_ROSY, DEFAULT_WARMTH, DEFAULT_CLARITY, false);
        }

        public static Config forPreset(boolean enabled, boolean upgradeNative, int presetIndex) {
            int idx = presetIndex >= 0 && presetIndex < PRESETS.length ? presetIndex : DEFAULT_PRESET;
            int[] p = PRESETS[idx];
            return new Config(enabled, upgradeNative, p[0], p[1], p[2], p[3], p[4], false);
        }

        public static Config fromPrefs(Context context) {
            if (context == null) return defaults();
            boolean enabled = ZaxorPrefs.bool(context, ZaxorPrefs.VIDEO_BEAUTY_ENABLED, false);
            boolean upgradeNative = ZaxorPrefs.bool(context, ZaxorPrefs.VIDEO_BEAUTY_UPGRADE_NATIVE, true);
            int smooth = ZaxorPrefs.integer(context, ZaxorPrefs.VIDEO_BEAUTY_SMOOTH, DEFAULT_SMOOTH);
            int bright = ZaxorPrefs.integer(context, ZaxorPrefs.VIDEO_BEAUTY_BRIGHT, DEFAULT_BRIGHT);
            int rosy = ZaxorPrefs.integer(context, ZaxorPrefs.VIDEO_BEAUTY_ROSY, DEFAULT_ROSY);
            int warmth = ZaxorPrefs.integer(context, ZaxorPrefs.VIDEO_BEAUTY_WARMTH, DEFAULT_WARMTH);
            int clarity = ZaxorPrefs.integer(context, ZaxorPrefs.VIDEO_BEAUTY_CLARITY, DEFAULT_CLARITY);
            boolean mirrorOut = ZaxorPrefs.bool(context, ZaxorPrefs.VIDEO_BEAUTY_MIRROR_OUTGOING, false);
            return new Config(enabled, upgradeNative, smooth, bright, rosy, warmth, clarity, mirrorOut);
        }

        public void save(Context context) {
            if (context == null) return;
            ZaxorPrefs.of(context).edit()
                .putBoolean(ZaxorPrefs.VIDEO_BEAUTY_ENABLED, enabled)
                .putBoolean(ZaxorPrefs.VIDEO_BEAUTY_UPGRADE_NATIVE, upgradeNative)
                .putInt(ZaxorPrefs.VIDEO_BEAUTY_PRESET, matchingPreset())
                .putInt(ZaxorPrefs.VIDEO_BEAUTY_SMOOTH, smoothPct)
                .putInt(ZaxorPrefs.VIDEO_BEAUTY_BRIGHT, brightPct)
                .putInt(ZaxorPrefs.VIDEO_BEAUTY_ROSY, rosyPct)
                .putInt(ZaxorPrefs.VIDEO_BEAUTY_WARMTH, warmthPct)
                .putInt(ZaxorPrefs.VIDEO_BEAUTY_CLARITY, clarityPct)
                .putBoolean(ZaxorPrefs.VIDEO_BEAUTY_MIRROR_OUTGOING, mirrorOutgoing)
                .apply();
            invalidateCache();
        }
    }

    private static final UniformSlots UNRESOLVED_SLOTS = new UniformSlots(Integer.MIN_VALUE, Integer.MIN_VALUE);

    interface ShaderCompiler {
        boolean compiles(String fragmentSource);
    }

    interface UniformUploader {
        int getUniformLocation(int program, String name);
        void uniform4f(int loc, float x, float y, float z, float w);
        int getError();
    }

    private static final UniformUploader GLES_UNIFORM_UPLOADER = new UniformUploader() {
        @Override public int getUniformLocation(int program, String name) {
            return GLES20.glGetUniformLocation(program, name);
        }

        @Override public void uniform4f(int loc, float x, float y, float z, float w) {
            GLES20.glUniform4f(loc, x, y, z, w);
        }

        @Override public int getError() {
            return GLES20.glGetError();
        }
    };

    private static final ShaderCompiler GLES_SHADER_COMPILER = fragmentSource -> {
        int shader = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER);
        if (shader == 0) {
            drainGlErrors(GLES_UNIFORM_UPLOADER);
            return false;
        }
        try {
            GLES20.glShaderSource(shader, fragmentSource);
            GLES20.glCompileShader(shader);
            int[] status = new int[] { 0 };
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
            return status[0] == GLES20.GL_TRUE;
        } finally {
            GLES20.glDeleteShader(shader);
            drainGlErrors(GLES_UNIFORM_UPLOADER);
        }
    };

    /**
     * Per-{@code GlShader} instance uniform cache (NEVER keyed by raw {@code int program}!).
     * WebRTC spawns separate {@code EGLContext} threads for camera capture, local preview, and
     * remote video, each assigning program IDs starting at {@code 1}. Keying strictly by the
     * rewritten {@code GlShader} object guarantees unpatched remote YUV/RGB/BLACK shaders make
     * zero GL calls and never suffer cross-context {@code GL_INVALID_OPERATION} (#104 / #105).
     */
    private static final Object SHADER_LOCK = new Object();
    private static final WeakHashMap<Object, UniformSlots> REWRITTEN_SHADERS = new WeakHashMap<>();
    private static final ThreadLocal<Object> PENDING_USE_SHADER = new ThreadLocal<>();
    private static volatile ShaderCompiler shaderCompiler = GLES_SHADER_COMPILER;
    private static volatile UniformUploader uniformUploader = GLES_UNIFORM_UPLOADER;
    private static volatile Config cachedConfig;
    private static volatile long cachedAtMs;
    private static final Object CAMERA_LOCK = new Object();
    private static final Object TEST_CAMERA_SESSION = new Object();
    private static volatile WeakReference<Object> frontCameraSession = new WeakReference<>(null);

    static void setShaderCompilerForTest(ShaderCompiler compiler) {
        shaderCompiler = compiler != null ? compiler : GLES_SHADER_COMPILER;
    }

    static void setUniformUploaderForTest(UniformUploader uploader) {
        uniformUploader = uploader != null ? uploader : GLES_UNIFORM_UPLOADER;
    }

    static void setConfigForTest(Config config) {
        cachedConfig = config;
        cachedAtMs = config != null ? Long.MAX_VALUE / 2 : 0L;
    }

    static void resetRuntimeStateForTest() {
        synchronized (SHADER_LOCK) {
            REWRITTEN_SHADERS.clear();
        }
        PENDING_USE_SHADER.remove();
        shaderCompiler = GLES_SHADER_COMPILER;
        uniformUploader = GLES_UNIFORM_UPLOADER;
        frontCameraSession = new WeakReference<>(null);
        invalidateCache();
    }

    static void setFrontCameraActiveForTest(boolean front) {
        recordCameraFacing(TEST_CAMERA_SESSION, front);
    }

    /**
     * Called after a bound Camera1 preview starts. Unknown facing must not enable mirroring.
     */
    @SuppressWarnings("deprecation")
    public static void onCameraStarted(Object session) {
        boolean front = false;
        if (session != null) {
            try {
                Field field = app.zaxor.extension.zalo.shared.ZaloReflectCache.findField(
                    session.getClass(), bakedCameraInfoField());
                Object info = field == null ? null : field.get(session);
                front = info instanceof android.hardware.Camera.CameraInfo &&
                    ((android.hardware.Camera.CameraInfo) info).facing ==
                        android.hardware.Camera.CameraInfo.CAMERA_FACING_FRONT;
            } catch (IllegalAccessException | RuntimeException | LinkageError ignored) { }
        }
        recordCameraFacing(session, front);
    }

    private static String bakedCameraInfoField() { return ""; }

    static void recordCameraFacing(Object session, boolean front) {
        synchronized (CAMERA_LOCK) {
            frontCameraSession = new WeakReference<>(front ? session : null);
        }
    }

    public static void onCameraStopped(Object session) {
        synchronized (CAMERA_LOCK) {
            if (session != null && frontCameraSession.get() == session) {
                frontCameraSession = new WeakReference<>(null);
            }
        }
    }

    /**
     * Hooked at entry of {@code org.webrtc.MediaCodecVideoEncoder.encodeTexture} (Hardware surface
     * encoder — primary path on modern Android devices) and {@code org.webrtc.YuvConverter.convert}
     * (Software I420 fallback). Right-multiplies the 4x4 column-major texture transform matrix by
     * {@code RendererCommon.horizontalFlipMatrix()} when Mirror Outgoing Selfie is enabled on the
     * front camera, flipping the outgoing encoded frame horizontally in every orientation without
     * affecting the local preview ({@code EglRenderer}) or rear camera.
     */
    public static float[] transformOutgoingMatrix(float[] matrix) {
        if (matrix == null || matrix.length != 16) {
            return matrix;
        }
        Object session = frontCameraSession.get();
        if (session == null) {
            return matrix;
        }
        try {
            Config cfg = readCachedConfig();
            if (!cfg.mirrorOutgoing || frontCameraSession.get() != session) {
                return matrix;
            }
            return multiplyHorizontalFlip(matrix);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.ENHANCE_VIDEO_CALLS, TAG, "outgoing mirror matrix skipped", failure);
            return matrix;
        }
    }

    /**
     * Computes {@code m * horizontalFlipMatrix()} in OpenGL column-major 4x4 layout where
     * {@code horizontalFlipMatrix()} maps {@code (x, y, z, 1) -> (1 - x, y, z, 1)}.
     */
    static float[] multiplyHorizontalFlip(float[] m) {
        float[] out = new float[16];
        for (int r = 0; r < 4; r++) {
            out[r] = -m[r];
            out[4 + r] = m[4 + r];
            out[8 + r] = m[8 + r];
            out[12 + r] = m[r] + m[12 + r];
        }
        return out;
    }

    private static void drainGlErrors(UniformUploader uploader) {
        for (int i = 0; i < 16; i++) {
            if (uploader.getError() == GLES20.GL_NO_ERROR) return;
        }
    }

    public static int clampPct(int value) {
        return Math.max(0, Math.min(100, value));
    }

    public static void invalidateCache() {
        cachedConfig = null;
        cachedAtMs = 0L;
    }

    public static String presetName(int presetIndex, boolean vi) {
        switch (presetIndex) {
            case PRESET_NATURAL_SILK: return vi ? "M\u1ecbn t\u1ef1 nhi\u00ean" : "Natural Silk";
            case PRESET_ROSE_GLOW: return vi ? "H\u1ed3ng h\u00e0o" : "Ros\u00e9 Glow";
            case PRESET_KBEAUTY_PORCELAIN: return vi ? "S\u1ee9 H\u00e0n Qu\u1ed1c" : "Porcelain";
            case PRESET_GOLDEN_STUDIO: return vi ? "Studio \u1ea5m" : "Golden Studio";
            case PRESET_SOFT_AIRBRUSH: return vi ? "M\u1ecbn t\u1ed1i \u0111a" : "Soft Airbrush";
            case PRESET_SUBTLE_CLEAN: return vi ? "S\u00e1ng nh\u1eb9 HD" : "Subtle Clean";
            case PRESET_TIKTOK_STUDIO: return "TikTok Studio";
            case PRESET_WARM_TONE: return vi ? "T\u00f4ng \u1ea5m" : "Warm";
            case PRESET_COOL_TONE: return vi ? "T\u00f4ng l\u1ea1nh" : "Cool";
            default: return vi ? "T\u00f9y ch\u1ec9nh" : "Custom";
        }
    }

    public static String formatSummary(Context context, boolean vi) {
        Config cfg = Config.fromPrefs(context);
        if (!cfg.enabled) {
            if (cfg.mirrorOutgoing) {
                return vi ? "L\u1eadt g\u01b0\u01a1ng g\u1eedi \u0111i \u00b7 L\u00e0m \u0111\u1eb9p t\u1ef1 \u0111\u1ed9ng t\u1eaft"
                          : "Mirror outgoing ON \u00b7 Auto beauty off";
            }
            if (cfg.upgradeNative) {
                return vi
                    ? "T\u1eaft t\u1ef1 \u0111\u1ed9ng \u00b7 \u0110ang n\u00e2ng c\u1ea5p b\u1ed9 l\u1ecdc g\u1ed1c c\u1ee7a Zalo"
                    : "Auto off \u00b7 Upgrading Zalo's native beauty shader";
            }
            return vi ? "\u0110ang t\u1eaft" : "Off";
        }
        String name = presetName(cfg.matchingPreset(), vi);
        String summary = name + " \u00b7 " + (vi ? "M\u1ecbn " : "Smooth ") + cfg.smoothPct + "%"
            + " \u00b7 " + (vi ? "S\u00e1ng " : "Glow ") + cfg.brightPct + "%";
        if (cfg.mirrorOutgoing) {
            summary += vi ? " \u00b7 L\u1eadt g\u01b0\u01a1ng" : " \u00b7 Mirror";
        }
        return summary;
    }

    // ==================== WebRTC GlShader bytecode hooks ====================

    /**
     * Pure string-rewrite entry point preserved for JVM tests. Runtime hooks invoke
     * {@link #rewriteFragmentShader(Object, String)} to bind per-shader state and pre-verify
     * live GPU compilation before returning the rewritten source.
     */
    public static String rewriteFragmentShader(String source) {
        return rewriteFragmentShaderInternal(source);
    }

    /**
     * Hooked in {@code org.webrtc.GlShader.<init>(String, String)} right after {@code Object.<init>()}.
     * Rewrites local camera {@code samplerExternalOES} fragment shaders cleanly while preserving
     * every required uniform, varying, corner mask, and circle mask. Pre-compiles the rewritten
     * fragment shader in the active EGL context and falls back verbatim to {@code source} if any
     * GPU/ANGLE driver rejects compilation, guaranteeing zero video/camera crashes (#104 / #105).
     */
    public static String rewriteFragmentShader(Object shader, String source) {
        String candidate = rewriteFragmentShaderInternal(source);
        if (candidate == null || candidate.equals(source)) {
            return source;
        }
        if (shader == null) {
            return candidate;
        }
        try {
            if (!shaderCompiler.compiles(candidate)) {
                ZaxorLog.swallowedOnce(Patch.ENHANCE_VIDEO_CALLS, TAG,
                    "GPU shader pre-check failed; keeping stock fragment shader", null);
                return source;
            }
            synchronized (SHADER_LOCK) {
                REWRITTEN_SHADERS.put(shader, UNRESOLVED_SLOTS);
            }
            return candidate;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.ENHANCE_VIDEO_CALLS, TAG,
                "GPU shader pre-check threw; keeping stock fragment shader", failure);
            return source;
        }
    }

    private static String rewriteFragmentShaderInternal(String source) {
        if (source == null || source.isEmpty() || source.contains(KX_MARKER)) {
            return source;
        }
        if (!source.contains("samplerExternalOES")) {
            return source;
        }
        try {
            // 1. GlRectDrawer OES shaders (regular + native BLUR_OES variants)
            if (source.contains("uniform samplerExternalOES oes_tex;")) {
                // Skip pure BLACK_* shaders that never actually sample oes_tex.
                if (!source.contains("texture2D(oes_tex")) {
                    return source;
                }
                boolean isNativeBlur = source.contains("uniform float exposureValue;");
                boolean isCornerRect = source.contains("isOutsideCorners()");
                boolean isCircle = !isCornerRect && source.contains("r2 > 0.25");
                boolean needsRealCoord = isCircle || isCornerRect || isNativeBlur || source.contains("real_coord");
                return buildGlRectDrawerOesShader(isNativeBlur, isCircle, isCornerRect, needsRealCoord);
            }
            // 2. ZRGBConverter OES shader (Zalo FilterV2 camera pipeline)
            if (source.contains("uniform samplerExternalOES oesTex;")) {
                return buildZrgbConverterShader();
            }
            // 3. YuvConverter OES_FRAGMENT_SHADER (I420 outgoing software-encoder path)
            if (source.contains("uniform samplerExternalOES tex;")
                    && source.contains("uniform vec2 xUnit;")
                    && source.contains("uniform vec4 coeffs;")) {
                return buildYuvConverterOesShader();
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.ENHANCE_VIDEO_CALLS, TAG, "shader rewrite skipped", failure);
        }
        return source;
    }

    /**
     * Hooked at entry of {@code org.webrtc.GlShader.useProgram()} before {@code p0} is reused for
     * {@code this.program}. Binds the active {@code GlShader} object on this GL thread so
     * {@link #onUseProgram(int)} only touches uniforms on verified rewritten shaders.
     */
    public static void beginUseProgram(Object shader) {
        if (shader == null) {
            PENDING_USE_SHADER.remove();
        } else {
            PENDING_USE_SHADER.set(shader);
        }
    }

    /**
     * Hooked in {@code org.webrtc.GlShader.useProgram()} right after {@code GLES20.glUseProgram(program)}.
     * Returns immediately with zero GL calls on all unpatched remote YUV/RGB/BLACK shaders, and
     * uploads live beauty uniforms strictly for rewritten local camera {@code GlShader} instances.
     */
    public static void onUseProgram(int program) {
        Object shader = PENDING_USE_SHADER.get();
        PENDING_USE_SHADER.remove();
        if (program <= 0 || shader == null) return;
        UniformSlots slots;
        synchronized (SHADER_LOCK) {
            slots = REWRITTEN_SHADERS.get(shader);
        }
        if (slots == null) return;
        UniformUploader gl = uniformUploader;
        try {
            if (slots == UNRESOLVED_SLOTS) {
                int locA = gl.getUniformLocation(program, UNIFORM_A);
                int locB = gl.getUniformLocation(program, UNIFORM_B);
                drainGlErrors(gl);
                slots = new UniformSlots(locA, locB);
                synchronized (SHADER_LOCK) {
                    if (REWRITTEN_SHADERS.containsKey(shader)) {
                        REWRITTEN_SHADERS.put(shader, slots);
                    }
                }
            }
            if (slots.locA < 0 && slots.locB < 0) return;

            Config cfg = readCachedConfig();
            if (slots.locA >= 0) {
                gl.uniform4f(
                    slots.locA,
                    cfg.smoothNorm(),
                    cfg.brightNorm(),
                    cfg.rosyNorm(),
                    cfg.warmthSigned());
            }
            if (slots.locB >= 0) {
                gl.uniform4f(
                    slots.locB,
                    cfg.clarityNorm(),
                    cfg.upgradeNative ? 1.0f : 0.0f,
                    cfg.enabled ? 1.0f : 0.0f,
                    0.0f);
            }
            drainGlErrors(gl);
        } catch (RuntimeException | LinkageError failure) {
            try { drainGlErrors(gl); } catch (Throwable ignored) { }
            ZaxorLog.swallowedOnce(Patch.ENHANCE_VIDEO_CALLS, TAG, "uniform upload skipped", failure);
        }
    }

    /**
     * Hooked at entry of {@code org.webrtc.GlShader.release()}.
     * Evicts the released {@code GlShader} instance immediately from the per-shader cache.
     */
    public static void onReleaseShader(Object shader) {
        if (shader == null) return;
        synchronized (SHADER_LOCK) {
            REWRITTEN_SHADERS.remove(shader);
        }
    }

    /** Legacy overload retained for source compatibility; release eviction is handled per shader. */
    public static void onDeleteProgram(int program) {
        // Per-GlShader identity tracking supersedes global program-ID eviction.
    }

    private static Config readCachedConfig() {
        Config cur = cachedConfig;
        if (cur != null && cachedAtMs == Long.MAX_VALUE / 2) {
            return cur;
        }
        long now = SystemClock.uptimeMillis();
        if (cur != null && now - cachedAtMs < CACHE_TTL_MS) {
            return cur;
        }
        Context ctx = ZaloEnv.appContext(Patch.ENHANCE_VIDEO_CALLS);
        Config fresh = Config.fromPrefs(ctx);
        cachedConfig = fresh;
        cachedAtMs = now;
        return fresh;
    }

    // ==================== GLSL ES 1.00 Shaders ====================

    /**
     * Generates spec-compliant GLSL ES 1.00 studio beauty functions referencing the global
     * {@code samplerExternalOES} uniform directly by name (never passed as a function parameter,
     * which strict GLSL ES 1.00 / Android 16–17 ANGLE Vulkan compilers reject).
     */
    private static String buildStudioBeautyFunctions(String samplerName) {
        return "uniform vec4 " + UNIFORM_A + ";\n"
            + "uniform vec4 " + UNIFORM_B + ";\n"
            + "float kxSkinMask(vec3 c) {\n"
            + "  float y = dot(c, vec3(0.299, 0.587, 0.114));\n"
            + "  float cb = 0.5 - 0.1687 * c.r - 0.3313 * c.g + 0.5 * c.b;\n"
            + "  float cr = 0.5 + 0.5 * c.r - 0.4187 * c.g - 0.0813 * c.b;\n"
            + "  float dCb = (cb - 0.42) / 0.120;\n"
            + "  float dCr = (cr - 0.585) / 0.100;\n"
            + "  float ellipse = dCb * dCb + dCr * dCr;\n"
            + "  float chroma = 1.0 - smoothstep(0.60, 1.60, ellipse);\n"
            + "  float lum = smoothstep(0.09, 0.23, y) * (1.0 - smoothstep(0.87, 0.985, y));\n"
            + "  float warmBias = smoothstep(-0.025, 0.050, c.r - c.b);\n"
            + "  return clamp(chroma * lum * warmBias, 0.0, 1.0);\n"
            + "}\n"
            + "float kxHardLight(float x) {\n"
            + "  return x < 0.5 ? (2.0 * x * x) : (1.0 - 2.0 * (1.0 - x) * (1.0 - x));\n"
            + "}\n"
            + "vec3 kxApplyStudioBeauty(vec2 uv, vec3 central, float nativeMode) {\n"
            + "  float studioOn = " + UNIFORM_B + ".z;\n"
            + "  float nativeUp = " + UNIFORM_B + ".y;\n"
            + "  float active = max(studioOn, nativeMode * nativeUp);\n"
            + "  if (active < 0.005) {\n"
            + "    return central;\n"
            + "  }\n"
            + "  float smoothAmt = studioOn > 0.5 ? " + UNIFORM_A + ".x : max(" + UNIFORM_A + ".x, 0.58);\n"
            + "  float brightAmt = studioOn > 0.5 ? " + UNIFORM_A + ".y : max(" + UNIFORM_A + ".y, 0.22);\n"
            + "  float rosyAmt = studioOn > 0.5 ? " + UNIFORM_A + ".z : max(" + UNIFORM_A + ".z, 0.16);\n"
            + "  float warmthAmt = studioOn > 0.5 ? " + UNIFORM_A + ".w : " + UNIFORM_A + ".w * 0.5;\n"
            + "  float clarityAmt = studioOn > 0.5 ? " + UNIFORM_B + ".x : max(" + UNIFORM_B + ".x, 0.36);\n"
            + "  float skin = kxSkinMask(central);\n"
            + "  vec2 s1 = vec2(0.00220, 0.00310) * (0.75 + 1.10 * smoothAmt);\n"
            + "  vec2 s2 = s1 * 2.20;\n"
            + "  vec2 s3 = s1 * 3.70;\n"
            + "  float invRange = 1.0 / (0.015 + 0.030 * smoothAmt + 0.068 * smoothAmt * smoothAmt);\n"
            + "  float invWide = invRange * 1.35;\n"
            + "  float centerW = mix(1.35, 0.38, smoothAmt);\n"
            + "  vec3 sum = central * centerW;\n"
            + "  float wSum = centerW;\n"
            + "  vec3 t; vec3 d; float w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s1 * vec2( 1.000,  0.000)).rgb; d = t - central; w = 1.00 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s1 * vec2(-1.000,  0.000)).rgb; d = t - central; w = 1.00 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s1 * vec2( 0.500,  0.866)).rgb; d = t - central; w = 1.00 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s1 * vec2(-0.500,  0.866)).rgb; d = t - central; w = 1.00 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s1 * vec2( 0.500, -0.866)).rgb; d = t - central; w = 1.00 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s1 * vec2(-0.500, -0.866)).rgb; d = t - central; w = 1.00 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s2 * vec2( 0.866,  0.500)).rgb; d = t - central; w = 0.80 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s2 * vec2(-0.866,  0.500)).rgb; d = t - central; w = 0.80 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s2 * vec2( 0.866, -0.500)).rgb; d = t - central; w = 0.80 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s2 * vec2(-0.866, -0.500)).rgb; d = t - central; w = 0.80 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s2 * vec2( 0.000,  1.000)).rgb; d = t - central; w = 0.80 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s2 * vec2( 0.000, -1.000)).rgb; d = t - central; w = 0.80 * exp(-dot(d, d) * invRange); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s3 * vec2( 1.000,  0.000)).rgb; d = t - central; w = 0.55 * exp(-dot(d, d) * invWide); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s3 * vec2(-1.000,  0.000)).rgb; d = t - central; w = 0.55 * exp(-dot(d, d) * invWide); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s3 * vec2( 0.500,  0.866)).rgb; d = t - central; w = 0.55 * exp(-dot(d, d) * invWide); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s3 * vec2(-0.500,  0.866)).rgb; d = t - central; w = 0.55 * exp(-dot(d, d) * invWide); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s3 * vec2( 0.500, -0.866)).rgb; d = t - central; w = 0.55 * exp(-dot(d, d) * invWide); sum += t * w; wSum += w;\n"
            + "  t = texture2D(" + samplerName + ", uv + s3 * vec2(-0.500, -0.866)).rgb; d = t - central; w = 0.55 * exp(-dot(d, d) * invWide); sum += t * w; wSum += w;\n"
            + "  vec3 smoothCol = sum / wSum;\n"
            + "  float hp = clamp(central.g - smoothCol.g + 0.5, 0.0, 1.0);\n"
            + "  hp = kxHardLight(kxHardLight(kxHardLight(hp)));\n"
            + "  float edgeKeep = smoothstep(0.16, 0.52, abs(hp - 0.5) * 2.0);\n"
            + "  float skinBlend = clamp(smoothAmt * (0.22 + 0.78 * skin) * (1.0 - edgeKeep * 0.55), 0.0, 0.97);\n"
            + "  vec3 outCol = mix(central, smoothCol, skinBlend);\n"
            + "  float luma = dot(outCol, vec3(0.299, 0.587, 0.114));\n"
            + "  float midtone = clamp(4.0 * luma * (1.0 - luma), 0.0, 1.0);\n"
            + "  float shadowLift = (1.0 - luma) * (1.0 - luma) * skin * smoothAmt * 0.16;\n"
            + "  vec3 lift = (outCol * (1.0 - outCol) * 2.45 + 0.080 * (1.0 - outCol));\n"
            + "  outCol += lift * brightAmt * (0.14 + 0.18 * skin) + vec3(shadowLift);\n"
            + "  outCol += vec3(0.082, -0.010, 0.012) * rosyAmt * skin * midtone;\n"
            + "  outCol += vec3(0.058, 0.012, -0.058) * warmthAmt * (0.45 + 0.55 * midtone);\n"
            + "  vec3 detail = central - smoothCol;\n"
            + "  float sharpMask = (1.0 - skin * 0.80) * clarityAmt * 0.92;\n"
            + "  outCol += detail * sharpMask;\n"
            + "  return clamp(outCol, 0.0, 1.0);\n"
            + "}\n";
    }

    private static final String STUDIO_BEAUTY_OES_TEX = buildStudioBeautyFunctions("oes_tex");
    private static final String STUDIO_BEAUTY_ZRGB_TEX = buildStudioBeautyFunctions("oesTex");

    private static final String CORNER_CLIP_HELPERS =
        "uniform float viewWidth;\n"
        + "uniform float viewHeight;\n"
        + "uniform float cornerRadius;\n"
        + "bool isOutsideCorners() {\n"
        + "  bool bl = gl_FragCoord.x < cornerRadius && gl_FragCoord.y < cornerRadius && distance(gl_FragCoord.xy, vec2(cornerRadius, cornerRadius)) > cornerRadius;\n"
        + "  bool br = gl_FragCoord.x > viewWidth - cornerRadius && gl_FragCoord.y < cornerRadius && distance(gl_FragCoord.xy, vec2(viewWidth - cornerRadius, cornerRadius)) > cornerRadius;\n"
        + "  bool tl = gl_FragCoord.x < cornerRadius && gl_FragCoord.y > viewHeight - cornerRadius && distance(gl_FragCoord.xy, vec2(cornerRadius, viewHeight - cornerRadius)) > cornerRadius;\n"
        + "  bool tr = gl_FragCoord.x > viewWidth - cornerRadius && gl_FragCoord.y > viewHeight - cornerRadius && distance(gl_FragCoord.xy, vec2(viewWidth - cornerRadius, viewHeight - cornerRadius)) > cornerRadius;\n"
        + "  return bl || br || tl || tr;\n"
        + "}\n";

    static String buildGlRectDrawerOesShader(
            boolean isNativeBlur, boolean isCircle, boolean isCornerRect, boolean needsRealCoord) {
        StringBuilder sb = new StringBuilder(2600);
        sb.append("#extension GL_OES_EGL_image_external : require\n");
        sb.append(KX_MARKER).append('\n');
        sb.append("precision mediump float;\n");
        sb.append("varying vec2 interp_tc;\n");
        if (needsRealCoord) {
            sb.append("varying vec2 real_coord;\n");
        }
        sb.append("uniform samplerExternalOES oes_tex;\n");
        if (isNativeBlur) {
            sb.append("uniform float exposureValue;\n");
        }
        if (isCornerRect) {
            sb.append(CORNER_CLIP_HELPERS);
        }
        sb.append(STUDIO_BEAUTY_OES_TEX);
        sb.append("void main() {\n");
        if (isCornerRect) {
            sb.append("  if (isOutsideCorners()) { gl_FragColor = vec4(0.0, 0.0, 0.0, 0.0); return; }\n");
        } else if (isCircle) {
            sb.append("  vec2 d = real_coord - vec2(0.5, 0.5);\n");
            sb.append("  if (dot(d, d) > 0.25) { gl_FragColor = vec4(0.0, 0.0, 0.0, 0.0); return; }\n");
        }
        sb.append("  vec4 src = texture2D(oes_tex, interp_tc);\n");
        sb.append("  vec3 col = kxApplyStudioBeauty(interp_tc, src.rgb, ")
            .append(isNativeBlur ? "1.0" : "0.0").append(");\n");
        if (isNativeBlur) {
            // Keep exposureValue actively referenced so GlShader.getUniformLocation never fails,
            // applying soft-knee highlight-safe gain instead of Zalo's harsh linear clip.
            sb.append("  float yExp = dot(col, vec3(0.299, 0.587, 0.114));\n");
            sb.append("  float gain = clamp(exposureValue, 0.75, 1.35);\n");
            sb.append("  float knee = 1.0 - smoothstep(0.68, 0.96, yExp);\n");
            sb.append("  col = clamp(mix(col, col * gain, 0.55 * knee), 0.0, 1.0);\n");
        }
        sb.append("  gl_FragColor = vec4(col, src.a);\n");
        sb.append("}\n");
        return sb.toString();
    }

    static String buildZrgbConverterShader() {
        return "#extension GL_OES_EGL_image_external : require\n"
            + KX_MARKER + "\n"
            + "precision mediump float;\n"
            + "varying vec2 interp_tc;\n"
            + "uniform samplerExternalOES oesTex;\n"
            + STUDIO_BEAUTY_ZRGB_TEX
            + "void main() {\n"
            + "  vec4 src = texture2D(oesTex, interp_tc);\n"
            + "  vec3 col = kxApplyStudioBeauty(interp_tc, src.rgb, 0.0);\n"
            + "  gl_FragColor = vec4(col, src.a);\n"
            + "}\n";
    }

    /**
     * Lightweight 5-tap edge-preserving skin smoother + radiance/rosé/warmth pass for WebRTC's
     * {@code YuvConverter} I420 software encoder path so remote callers see matching studio skin
     * even when hardware surface encoding is unavailable. Zero extra work when beauty is OFF.
     */
    static String buildYuvConverterOesShader() {
        return "#extension GL_OES_EGL_image_external : require\n"
            + KX_MARKER + "\n"
            + "precision mediump float;\n"
            + "varying vec2 interp_tc;\n"
            + "uniform samplerExternalOES tex;\n"
            + "uniform vec2 xUnit;\n"
            + "uniform vec4 coeffs;\n"
            + "uniform vec4 " + UNIFORM_A + ";\n"
            + "uniform vec4 " + UNIFORM_B + ";\n"
            + "float kxYuvSkin(vec3 c) {\n"
            + "  float y = dot(c, vec3(0.299, 0.587, 0.114));\n"
            + "  float cb = 0.5 - 0.1687 * c.r - 0.3313 * c.g + 0.5 * c.b;\n"
            + "  float cr = 0.5 + 0.5 * c.r - 0.4187 * c.g - 0.0813 * c.b;\n"
            + "  float e = ((cb - 0.42) / 0.115) * ((cb - 0.42) / 0.115) + ((cr - 0.585) / 0.095) * ((cr - 0.585) / 0.095);\n"
            + "  return clamp((1.0 - smoothstep(0.62, 1.55, e)) * smoothstep(0.10, 0.24, y) * (1.0 - smoothstep(0.86, 0.98, y)) * smoothstep(-0.02, 0.055, c.r - c.b), 0.0, 1.0);\n"
            + "}\n"
            + "float kxYuvHardLight(float x) {\n"
            + "  return x < 0.5 ? (2.0 * x * x) : (1.0 - 2.0 * (1.0 - x) * (1.0 - x));\n"
            + "}\n"
            + "vec3 kxSampleBeauty(vec2 uv) {\n"
            + "  if (" + UNIFORM_B + ".z < 0.5) return texture2D(tex, uv).rgb;\n"
            + "  vec3 c = texture2D(tex, uv).rgb;\n"
            + "  float sm = " + UNIFORM_A + ".x;\n"
            + "  float skin = kxYuvSkin(c);\n"
            + "  vec2 sx = xUnit * (2.6 + 3.4 * sm);\n"
            + "  vec2 sy = vec2(-sx.y, sx.x);\n"
            + "  vec2 d1 = (sx + sy) * 1.50;\n"
            + "  vec2 d2 = (sx - sy) * 1.50;\n"
            + "  float invR = 1.0 / (0.015 + 0.030 * sm + 0.068 * sm * sm);\n"
            + "  float cW = mix(1.35, 0.40, sm);\n"
            + "  vec3 sum = c * cW; float wS = cW; vec3 t; vec3 d; float w;\n"
            + "  t = texture2D(tex, uv + sx).rgb; d = t - c; w = 1.00 * exp(-dot(d, d) * invR); sum += t * w; wS += w;\n"
            + "  t = texture2D(tex, uv - sx).rgb; d = t - c; w = 1.00 * exp(-dot(d, d) * invR); sum += t * w; wS += w;\n"
            + "  t = texture2D(tex, uv + sy).rgb; d = t - c; w = 1.00 * exp(-dot(d, d) * invR); sum += t * w; wS += w;\n"
            + "  t = texture2D(tex, uv - sy).rgb; d = t - c; w = 1.00 * exp(-dot(d, d) * invR); sum += t * w; wS += w;\n"
            + "  t = texture2D(tex, uv + d1).rgb; d = t - c; w = 0.78 * exp(-dot(d, d) * invR); sum += t * w; wS += w;\n"
            + "  t = texture2D(tex, uv - d1).rgb; d = t - c; w = 0.78 * exp(-dot(d, d) * invR); sum += t * w; wS += w;\n"
            + "  t = texture2D(tex, uv + d2).rgb; d = t - c; w = 0.78 * exp(-dot(d, d) * invR); sum += t * w; wS += w;\n"
            + "  t = texture2D(tex, uv - d2).rgb; d = t - c; w = 0.78 * exp(-dot(d, d) * invR); sum += t * w; wS += w;\n"
            + "  vec3 smCol = sum / wS;\n"
            + "  float hp = clamp(c.g - smCol.g + 0.5, 0.0, 1.0);\n"
            + "  hp = kxYuvHardLight(kxYuvHardLight(kxYuvHardLight(hp)));\n"
            + "  float edgeKeep = smoothstep(0.16, 0.52, abs(hp - 0.5) * 2.0);\n"
            + "  vec3 outC = mix(c, smCol, clamp(sm * (0.22 + 0.78 * skin) * (1.0 - edgeKeep * 0.55), 0.0, 0.97));\n"
            + "  float y = dot(outC, vec3(0.299, 0.587, 0.114));\n"
            + "  float mid = clamp(4.0 * y * (1.0 - y), 0.0, 1.0);\n"
            + "  float shLift = (1.0 - y) * (1.0 - y) * skin * sm * 0.16;\n"
            + "  outC += (outC * (1.0 - outC) * 2.45 + 0.080 * (1.0 - outC)) * " + UNIFORM_A + ".y * (0.14 + 0.18 * skin) + vec3(shLift);\n"
            + "  outC += vec3(0.082, -0.010, 0.012) * " + UNIFORM_A + ".z * skin * mid;\n"
            + "  outC += vec3(0.058, 0.012, -0.058) * " + UNIFORM_A + ".w * (0.45 + 0.55 * mid);\n"
            + "  outC += (c - smCol) * (1.0 - skin * 0.80) * " + UNIFORM_B + ".x * 0.85;\n"
            + "  return clamp(outC, 0.0, 1.0);\n"
            + "}\n"
            + "void main() {\n"
            + "  gl_FragColor.r = coeffs.a + dot(coeffs.rgb, kxSampleBeauty(interp_tc - 1.5 * xUnit));\n"
            + "  gl_FragColor.g = coeffs.a + dot(coeffs.rgb, kxSampleBeauty(interp_tc - 0.5 * xUnit));\n"
            + "  gl_FragColor.b = coeffs.a + dot(coeffs.rgb, kxSampleBeauty(interp_tc + 0.5 * xUnit));\n"
            + "  gl_FragColor.a = coeffs.a + dot(coeffs.rgb, kxSampleBeauty(interp_tc + 1.5 * xUnit));\n"
            + "}\n";
    }

    // ==================== Interactive Liquid Glass Studio Dialog ====================

    public static void showStudioDialog(Context context, boolean dark, boolean vi, Runnable onChanged) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        final int accent = ZaloUi.accentColor(dark);
        final int textColor = ZaloUi.primaryText(activity, dark);
        final int subColor = ZaloUi.secondaryText(dark);
        final int dividerColor = ZaloUi.divider(activity, dark);

        Config initial = Config.fromPrefs(activity);
        final boolean[] draftEnabled = { initial.enabled };
        final boolean[] draftUpgradeNative = { initial.upgradeNative };
        final boolean[] draftMirrorOutgoing = { initial.mirrorOutgoing };
        final int[] draftVals = {
            initial.smoothPct, initial.brightPct, initial.rosyPct, initial.warmthPct, initial.clarityPct
        };
        final boolean[] binding = { false };

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 18), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 18), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, dark));
        bg.setCornerRadius(ZaloUi.px(activity, 18));
        box.setBackground(bg);

        TextView title = ZaloUi.text(activity,
            vi ? "Studio L\u00e0m \u0111\u1eb9p Video Call (GPU)" : "Video Call Beauty Studio (GPU)", dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        box.addView(title);

        TextView subtitle = ZaloUi.text(activity,
            vi ? "L\u00e0m m\u1ecbn da gi\u1eef n\u00e9t m\u1eaft/m\u00f4i (Bilateral GPU), s\u00e1ng h\u1ed3ng t\u1ef1 nhi\u00ean — \u00e1p d\u1ee5ng cho c\u1ea3 camera xem tr\u01b0\u1edbc l\u1eabn h\u00ecnh g\u1eedi \u0111\u1ed1i ph\u01b0\u01a1ng."
               : "Edge-preserving GPU bilateral skin smoothing, radiance & eye clarity — applies to both local preview and outgoing video frames.", dark);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTextColor(subColor);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = ZaloUi.px(activity, 4);
        subLp.bottomMargin = ZaloUi.px(activity, 10);
        box.addView(subtitle, subLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView[] presetChips = new TextView[PRESETS.length];
        final SeekBar[] seekBars = new SeekBar[5];
        final TextView[] valueLabels = new TextView[5];
        final CompoundButton[] masterSwitchRef = { null };

        Runnable persistLive = () -> {
            Config next = new Config(draftEnabled[0], draftUpgradeNative[0],
                draftVals[0], draftVals[1], draftVals[2], draftVals[3], draftVals[4],
                draftMirrorOutgoing[0]);
            next.save(activity);
            if (onChanged != null) onChanged.run();
        };

        Runnable syncUi = () -> {
            binding[0] = true;
            try {
                if (masterSwitchRef[0] != null && masterSwitchRef[0].isChecked() != draftEnabled[0]) {
                    masterSwitchRef[0].setChecked(draftEnabled[0]);
                }
                Config cur = new Config(draftEnabled[0], draftUpgradeNative[0],
                    draftVals[0], draftVals[1], draftVals[2], draftVals[3], draftVals[4],
                    draftMirrorOutgoing[0]);
                int matched = cur.matchingPreset();
                for (int i = 0; i < presetChips.length; i++) {
                    boolean active = i == matched;
                    GradientDrawable chipBg = new GradientDrawable();
                    chipBg.setCornerRadius(ZaloUi.px(activity, 14));
                    chipBg.setStroke(Math.max(1, ZaloUi.px(activity, 1)), active ? accent : dividerColor);
                    chipBg.setColor(active ? ((accent & 0x00FFFFFF) | 0x26000000) : Color.TRANSPARENT);
                    presetChips[i].setBackground(chipBg);
                    presetChips[i].setTextColor(active ? accent : textColor);
                    presetChips[i].setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
                }
                for (int i = 0; i < 5; i++) {
                    seekBars[i].setProgress(draftVals[i]);
                    if (i == 3) {
                        int delta = draftVals[i] - 50;
                        valueLabels[i].setText(delta == 0 ? (vi ? "C\u00e2n b\u1eb1ng" : "Neutral")
                            : (delta > 0 ? "+" + delta : String.valueOf(delta)));
                    } else {
                        valueLabels[i].setText(draftVals[i] + "%");
                    }
                }
            } finally {
                binding[0] = false;
            }
        };

        // Master Studio switch
        masterSwitchRef[0] = addDialogSwitch(body, activity,
            vi ? "T\u1ef1 \u0111\u1ed9ng b\u1eadt l\u00e0m \u0111\u1eb9p m\u1ecdi cu\u1ed9c g\u1ecdi video" : "Auto-enable beauty on all video calls",
            vi ? "L\u00e0m \u0111\u1eb9p GPU ngay khi m\u1edf camera (kh\u00f4ng c\u1ea7n b\u1ea5m n\u00fat l\u1ecdc c\u1ee7a Zalo)"
               : "Applies GPU studio beauty automatically on every video call",
            draftEnabled[0], dark, subColor, checked -> {
                if (binding[0]) return;
                draftEnabled[0] = checked;
                persistLive.run();
            });

        // Native filter replacement switch
        addDialogSwitch(body, activity,
            vi ? "Thay b\u1ed9 l\u1ecdc m\u1ecbn da g\u1ed1c x\u1ea5u c\u1ee7a Zalo" : "Replace Zalo's built-in beauty filter",
            vi ? "N\u00e2ng c\u1ea5p n\u00fat l\u00e0m \u0111\u1eb9p s\u1eb5n trong cu\u1ed9c g\u1ecdi sang thu\u1eadt to\u00e1n m\u1ecbn da Bilateral m\u1edbi"
               : "Upgrades Zalo's native in-call beauty button to the clean bilateral GPU shader",
            draftUpgradeNative[0], dark, subColor, checked -> {
                if (binding[0]) return;
                draftUpgradeNative[0] = checked;
                persistLive.run();
            });

        if (!bakedCameraInfoField().isEmpty()) {
            addDialogSwitch(body, activity,
                vi ? "Lật gương camera gửi đi" : "Mirror outgoing selfie video",
                vi ? "Chỉ lật ngang hình gửi đi khi nhận diện được camera trước."
                   : "Flips outgoing video only when the front camera is identified.",
                draftMirrorOutgoing[0], dark, subColor, checked -> {
                    if (binding[0]) return;
                    draftMirrorOutgoing[0] = checked;
                    persistLive.run();
                });
        }

        // Preset strip
        TextView presetHeader = ZaloUi.text(activity,
            vi ? "B\u1ed9 l\u1ecdc c\u00e0i s\u1eb5n (ch\u1ea1m \u0111\u1ec3 \u00e1p d\u1ee5ng ngay)" : "Studio presets (tap to apply live)", dark);
        presetHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        presetHeader.setTextColor(ZaloUi.groupColor(dark));
        presetHeader.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phLp.topMargin = ZaloUi.px(activity, 10);
        phLp.bottomMargin = ZaloUi.px(activity, 6);
        body.addView(presetHeader, phLp);

        HorizontalScrollView presetScroll = new HorizontalScrollView(activity);
        presetScroll.setHorizontalScrollBarEnabled(false);
        presetScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout presetRow = new LinearLayout(activity);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < PRESETS.length; i++) {
            final int idx = i;
            TextView chip = ZaloUi.text(activity, presetName(i, vi), dark);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setSingleLine(true);
            chip.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 6),
                ZaloUi.px(activity, 12), ZaloUi.px(activity, 6));
            chip.setOnClickListener(v -> {
                try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                System.arraycopy(PRESETS[idx], 0, draftVals, 0, 5);
                if (!draftEnabled[0]) draftEnabled[0] = true;
                syncUi.run();
                persistLive.run();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) clp.setMarginStart(ZaloUi.px(activity, 6));
            presetRow.addView(chip, clp);
            presetChips[i] = chip;
        }
        presetScroll.addView(presetRow);
        body.addView(presetScroll);

        // 5 fine-tuning sliders
        String[] sliderLabels = vi
            ? new String[] {
                "M\u1ecbn da t\u00e1ch t\u1ea7n s\u1ed1 (TikTok v3)",
                "S\u00e1ng da t\u1ef1 nhi\u00ean",
                "H\u1ed3ng h\u00e0o r\u1ea1ng r\u1ee1",
                "T\u00f4ng m\u00e0u (L\u1ea1nh \u2194 \u1ea4m)",
                "\u0110\u1ed9 n\u00e9t m\u1eaft & chi ti\u1ebft"
            }
            : new String[] {
                "Skin smoothing (TikTok Freq-Sep v3)",
                "Adaptive radiance",
                "Ros\u00e9 undertone",
                "Studio tone (Cool \u2194 Warm)",
                "Eye & detail clarity"
            };

        for (int i = 0; i < 5; i++) {
            final int slot = i;
            LinearLayout hdr = new LinearLayout(activity);
            hdr.setOrientation(LinearLayout.HORIZONTAL);
            hdr.setGravity(Gravity.CENTER_VERTICAL);
            TextView lbl = ZaloUi.text(activity, sliderLabels[i], dark);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            hdr.addView(lbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView val = ZaloUi.text(activity, "", dark);
            val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            val.setTextColor(subColor);
            hdr.addView(val);
            LinearLayout.LayoutParams hdrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hdrLp.topMargin = ZaloUi.px(activity, 10);
            body.addView(hdr, hdrLp);

            SeekBar sb = new SeekBar(activity);
            sb.setMax(100);
            sb.setProgressTintList(ColorStateList.valueOf(accent));
            sb.setThumbTintList(ColorStateList.valueOf(accent));
            sb.setProgressBackgroundTintList(ColorStateList.valueOf(dark ? 0xFF4A4D52 : 0xFFC4C9CF));
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                    if (binding[0] || !fromUser) return;
                    draftVals[slot] = progress;
                    syncUi.run();
                    persistLive.run();
                }
                @Override public void onStartTrackingTouch(SeekBar bar) { }
                @Override public void onStopTrackingTouch(SeekBar bar) { }
            });
            body.addView(sb, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            seekBars[i] = sb;
            valueLabels[i] = val;
        }

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        box.addView(scroll, scrollLp);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = ZaloUi.px(activity, 12);

        TextView resetBtn = ZaloUi.text(activity, vi ? "M\u1eb7c \u0111\u1ecbnh" : "Reset", dark);
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        resetBtn.setTextColor(accent);
        resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
        resetBtn.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 8));
        resetBtn.setOnClickListener(v -> {
            System.arraycopy(PRESETS[DEFAULT_PRESET], 0, draftVals, 0, 5);
            syncUi.run();
            persistLive.run();
            Toast.makeText(activity,
                vi ? "\u0110\u00e3 \u0111\u1eb7t l\u1ea1i th\u00f4ng s\u1ed1 M\u1ecbn t\u1ef1 nhi\u00ean" : "Reset to Natural Silk defaults",
                Toast.LENGTH_SHORT).show();
        });
        actions.addView(resetBtn);
        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView doneBtn = ZaloUi.button(activity, vi ? "Xong" : "Done", true, dark);
        doneBtn.setOnClickListener(v -> dialog.dismiss());
        actions.addView(doneBtn);
        box.addView(actions, actLp);

        syncUi.run();

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        ChatScreenGlass.applyDialogGlass(dialog, box, activity, dark);
        dialog.show();
        if (window != null) {
            int maxW = Math.min(
                activity.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(activity, 32),
                ZaloUi.px(activity, 380));
            int maxH = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.84f);
            window.setLayout(maxW, Math.min(maxH, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private interface CheckedCallback {
        void onChecked(boolean checked);
    }

    private static CompoundButton addDialogSwitch(LinearLayout parent, Activity activity, String title, String note,
            boolean initial, boolean dark, int subColor, CheckedCallback onChange) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, ZaloUi.px(activity, 6), 0, ZaloUi.px(activity, 6));

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView t = ZaloUi.text(activity, title, dark);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(t);
        TextView n = ZaloUi.text(activity, note, dark);
        n.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        n.setTextColor(subColor);
        col.addView(n);
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        CompoundButton sw = ZaloUi.switchButton(activity, dark);
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener((b, checked) -> {
            try { b.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
            onChange.onChecked(checked);
        });
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMarginStart(ZaloUi.px(activity, 10));
        row.addView(sw, swLp);
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        parent.addView(row);
        return sw;
    }
}
