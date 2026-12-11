/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.Image;
import android.media.ImageReader;
import android.os.Build;
import android.view.Surface;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Hardware-accelerated futuristic visual rendering layer for Aurora X0R:
 * <ul>
 *   <li>Real-time AGSL {@code RuntimeShader} aurora mesh on Android 13+ (API 33+) in ULTRA/CUSTOM
 *       mode with graceful zero-allocation multi-orb {@link RadialGradient} fallback on API 26–32.</li>
 *   <li>GPU {@code RenderEffect.createBlurEffect} on Android 12+ (API 31+) via reflection for
 *       AnimalSniffer API 26 purity.</li>
 *   <li>Layered {@link GlassSurfaceDrawable} featuring ambient outer glow, translucent frosted fill,
 *       directional specular glass bevel, optional holographic border sweep, and native ripple.</li>
 *   <li>Crisp programmatic Canvas vector iconography ({@link Icon}) with 4 medallion styles.</li>
 * </ul>
 */
public final class AuroraGraphics {
    private AuroraGraphics() { }

    /** Quarter-resolution AGSL shader scale (1/16th GPU fragment evaluations with bilinear upscale). */
    public static final float AGSL_SCALE = 0.25f;
    private static final float AGSL_INV_SCALE = 4.0f;
    private static final long BALANCED_SETTLE_DURATION_MS = 6000L;

    // Real AGSL fragment shader (Skia SkSL) rendered via android.graphics.RuntimeShader on API 33+.
    // Uses layout(color) (required by RuntimeShader.setColorUniform) and integer harmonics for seamless 2*PI wrap.
    private static final String AGSL_AURORA_SHADER =
        "uniform float2 iResolution;\n" +
        "uniform float iTime;\n" +
        "layout(color) uniform half4 uBase;\n" +
        "layout(color) uniform half4 uColor1;\n" +
        "layout(color) uniform half4 uColor2;\n" +
        "layout(color) uniform half4 uColor3;\n" +
        "half4 main(float2 fragCoord) {\n" +
        "  float2 uv = fragCoord / max(iResolution, float2(1.0));\n" +
        "  float2 p1 = float2(0.18 + 0.14 * sin(iTime), 0.22 + 0.12 * cos(iTime));\n" +
        "  float2 p2 = float2(0.82 + 0.12 * cos(iTime * 2.0), 0.30 + 0.16 * sin(iTime));\n" +
        "  float2 p3 = float2(0.52 + 0.16 * sin(iTime + 1.8), 0.84 + 0.10 * cos(iTime * 2.0));\n" +
        "  float d1 = exp(-3.4 * dot(uv - p1, uv - p1));\n" +
        "  float d2 = exp(-3.1 * dot(uv - p2, uv - p2));\n" +
        "  float d3 = exp(-3.8 * dot(uv - p3, uv - p3));\n" +
        "  half3 col = uBase.rgb;\n" +
        "  col = mix(col, uColor1.rgb, half(clamp(d1 * 0.62, 0.0, 0.72)));\n" +
        "  col = mix(col, uColor2.rgb, half(clamp(d2 * 0.52, 0.0, 0.64)));\n" +
        "  col = mix(col, uColor3.rgb, half(clamp(d3 * 0.44, 0.0, 0.55)));\n" +
        "  return half4(col, 1.0);\n" +
        "}\n";

    // Cached Android 12–18 GPU RenderEffect probe (0 = untested, 1 = operational, -1 = driver broken).
    // Guards against Android 17 Adreno/GPU drivers where RenderEffect.createBlurEffect draws nothing
    // (inspired by SysAdminDoc/HushGram BlurCheck, GPL-3.0).
    private static final Object GPU_PROBE_LOCK = new Object();
    private static volatile int gpuBlurOperationalState = 0;

    /** Resets cached GPU blur probe status for pure-JVM unit tests. */
    public static void resetGpuBlurProbeForTests() {
        synchronized (GPU_PROBE_LOCK) {
            gpuBlurOperationalState = 0;
        }
    }

    /**
     * Verifies once per process whether hardware {@code RenderEffect.createBlurEffect} actually
     * produces visible pixels on this device's GPU driver (API 31+). Uses public API 19+
     * {@link ImageReader}/{@link Image}/{@link Surface} directly (avoiding ART
     * {@link IllegalAccessException} on private {@code ImageReader$SurfaceImage} subclasses) and
     * keeps API 29+/31+ {@code HardwareRenderer}/{@code RenderNode}/{@code RenderEffect} calls
     * reflective on their public declaring classes for AnimalSniffer API 26 purity.
     */
    public static boolean isGpuBlurOperational() {
        int state = gpuBlurOperationalState;
        if (state != 0) return state > 0;
        if (Build.VERSION.SDK_INT < 31) {
            gpuBlurOperationalState = -1;
            return false;
        }
        synchronized (GPU_PROBE_LOCK) {
            state = gpuBlurOperationalState;
            if (state != 0) return state > 0;
            ImageReader reader = null;
            Surface surface = null;
            Object renderer = null;
            Image image = null;
            Object node = null;
            Class<?> rendererCls = null;
            Class<?> nodeCls = null;
            try {
                rendererCls = Class.forName("android.graphics.HardwareRenderer");
                Class<?> frameReqCls = Class.forName("android.graphics.HardwareRenderer$FrameRenderRequest");
                nodeCls = Class.forName("android.graphics.RenderNode");
                Class<?> reCls = Class.forName("android.graphics.RenderEffect");

                reader = ImageReader.newInstance(8, 8, PixelFormat.RGBA_8888, 2);
                surface = reader.getSurface();

                node = nodeCls.getConstructor(String.class).newInstance("aurora_blur_probe");
                nodeCls.getMethod("setPosition", int.class, int.class, int.class, int.class).invoke(node, 0, 0, 8, 8);
                Object effect = reCls.getMethod("createBlurEffect", float.class, float.class, Shader.TileMode.class)
                    .invoke(null, 2f, 2f, Shader.TileMode.CLAMP);
                nodeCls.getMethod("setRenderEffect", reCls).invoke(node, effect);
                Canvas c = (Canvas) nodeCls.getMethod("beginRecording", int.class, int.class).invoke(node, 8, 8);
                try {
                    if (c != null) {
                        c.drawColor(0xFFFF0000);
                    }
                } finally {
                    nodeCls.getMethod("endRecording").invoke(node);
                }

                renderer = rendererCls.getConstructor().newInstance();
                rendererCls.getMethod("setSurface", Surface.class).invoke(renderer, surface);
                rendererCls.getMethod("setContentRoot", nodeCls).invoke(renderer, node);
                Object req = rendererCls.getMethod("createRenderRequest").invoke(renderer);
                frameReqCls.getMethod("setWaitForPresent", boolean.class).invoke(req, Boolean.TRUE);
                Object syncRet = frameReqCls.getMethod("syncAndDraw").invoke(req);
                int syncStatus = (syncRet instanceof Integer) ? (Integer) syncRet : 0;
                // HardwareRenderer.SYNC_CONTEXT_IS_STOPPED == 4: transient background state; do not cache failure.
                if (syncStatus == 4) {
                    return false;
                }

                image = reader.acquireLatestImage();
                if (image == null) {
                    // Transient frame acquisition miss; allow subsequent foreground retry.
                    return false;
                }
                boolean ok = false;
                Image.Plane[] planes = image.getPlanes();
                if (planes != null && planes.length > 0 && planes[0] != null) {
                    java.nio.ByteBuffer buf = planes[0].getBuffer();
                    int rowStride = planes[0].getRowStride();
                    int pixelStride = planes[0].getPixelStride();
                    int offset = 4 * rowStride + 4 * pixelStride;
                    if (buf != null && offset >= 0 && offset + 3 < buf.limit()) {
                        int r = buf.get(offset) & 0xFF;
                        int a = buf.get(offset + 3) & 0xFF;
                        ok = r > 0 && a > 0;
                    }
                }
                gpuBlurOperationalState = ok ? 1 : -1;
                return ok;
            } catch (Throwable ignored) {
                gpuBlurOperationalState = -1;
                return false;
            } finally {
                if (image != null) {
                    try { image.close(); } catch (Throwable ignored) { }
                }
                if (renderer != null && rendererCls != null) {
                    try { rendererCls.getMethod("setSurface", Surface.class).invoke(renderer, new Object[] { null }); } catch (Throwable ignored) { }
                    try { rendererCls.getMethod("destroy").invoke(renderer); } catch (Throwable ignored) { }
                }
                if (surface != null) {
                    try { surface.release(); } catch (Throwable ignored) { }
                }
                if (node != null && nodeCls != null) {
                    try { nodeCls.getMethod("discardDisplayList").invoke(node); } catch (Throwable ignored) { }
                }
                if (reader != null) {
                    try { reader.close(); } catch (Throwable ignored) { }
                }
            }
        }
    }

    /** Applies GPU {@code RenderEffect.createBlurEffect} on API 31+ safely via reflection. */
    public static void applyGpuBlur(View target, float radiusPx) {
        if (target == null || Build.VERSION.SDK_INT < 31) return;
        try {
            Method setEffect = View.class.getMethod("setRenderEffect", Class.forName("android.graphics.RenderEffect"));
            if (radiusPx <= 0.5f || !isGpuBlurOperational()) {
                setEffect.invoke(target, new Object[] { null });
                return;
            }
            Class<?> reClass = Class.forName("android.graphics.RenderEffect");
            Method createBlur = reClass.getMethod("createBlurEffect", float.class, float.class, Shader.TileMode.class);
            Object effect = createBlur.invoke(null, radiusPx, radiusPx, Shader.TileMode.CLAMP);
            setEffect.invoke(target, effect);
        } catch (Throwable ignored) { }
    }

    /** Vertical canvas gradient for full-screen Aurora Hub backgrounds. */
    public static GradientDrawable makeCanvasBackground(AuroraTokens.AuroraPalette p) {
        GradientDrawable gd = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] { p.bgTop, p.bgMid, p.bgBottom });
        gd.setDither(true);
        return gd;
    }

    /** Builds a sculpted frosted glass card background with optional native Ripple wave. */
    public static Drawable makeGlassCard(Context ctx, AuroraTokens.AuroraPalette p,
            boolean elevated, boolean clickable, int customAccentOverride) {
        return makeRoundedSurface(ctx, p, p.cornerRadiusDp, elevated, clickable, customAccentOverride);
    }

    /** Builds a frosted glass card with an explicit corner radius (dp) for crisp 2-column Bento grids. */
    public static Drawable makeRoundedSurface(Context ctx, AuroraTokens.AuroraPalette p,
            float radiusDp, boolean elevated, boolean clickable, int customAccentOverride) {
        float r = AuroraMotion.dp(ctx, radiusDp);
        GlassSurfaceDrawable base = new GlassSurfaceDrawable(ctx, p, r, elevated, customAccentOverride);
        if (!clickable) return base;
        int rippleColor = AuroraTokens.withAlpha(
            customAccentOverride != 0 ? customAccentOverride : p.accent, p.dark ? 48 : 30);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(r);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), base, mask);
    }

    /**
     * Unified action button surface across Primary (0), Tonal Secondary (1), Danger (2), and Ghost (3).
     * Enforces identical corner radius ({@code p.buttonRadiusDp}) and zero mismatched drop-shadows
     * when buttons sit side-by-side on horizontal action rows.
     */
    public static Drawable makeButtonBackground(Context ctx, AuroraTokens.AuroraPalette p, int style) {
        float r = AuroraMotion.dp(ctx, p.buttonRadiusDp);
        GradientDrawable normal = new GradientDrawable();
        normal.setCornerRadius(r);
        int ripTint;
        if (style == 0) {
            int fill = p.accent;
            int onFill = p.onAccent;
            int candEnd = AuroraTokens.blend(fill, p.accentSecondary, 0.30f);
            if (p.glassPct >= 25 && AuroraTokens.contrastRatio(onFill, candEnd) >= 4.5) {
                normal.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
                normal.setColors(new int[] { fill, candEnd });
            } else {
                normal.setColor(fill);
            }
            normal.setStroke(Math.max(1, AuroraMotion.dp(ctx, 0.85f)),
                AuroraTokens.withAlpha(0xFFFFFFFF, p.dark ? 72 : 48));
            ripTint = AuroraTokens.withAlpha(onFill, 48);
        } else if (style == 2) {
            normal.setColor(p.danger);
            normal.setStroke(Math.max(1, AuroraMotion.dp(ctx, 0.85f)),
                AuroraTokens.withAlpha(0xFFFFFFFF, 56));
            ripTint = AuroraTokens.withAlpha(0xFFFFFFFF, 48);
        } else if (style == 3) {
            normal.setColor(AuroraTokens.withAlpha(p.accent, p.dark ? 22 : 16));
            normal.setStroke(Math.max(1, AuroraMotion.dp(ctx, 0.9f)),
                AuroraTokens.withAlpha(p.accent, p.dark ? 62 : 46));
            ripTint = AuroraTokens.withAlpha(p.accent, 36);
        } else {
            int tonalFill = p.dark
                ? AuroraTokens.blend(p.cardElevated, p.accent, 0.08f)
                : AuroraTokens.blend(0xFFFFFFFF, p.accent, 0.06f);
            normal.setColor(tonalFill);
            normal.setStroke(Math.max(1, AuroraMotion.dp(ctx, 1.0f)),
                p.dark ? AuroraTokens.withAlpha(0xFFFFFFFF, 34) : AuroraTokens.withAlpha(p.accent, 42));
            ripTint = AuroraTokens.withAlpha(p.accent, 34);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(r);
        return new RippleDrawable(ColorStateList.valueOf(ripTint), normal, mask);
    }

    /** Builds a futuristic pill/chip drawable with WCAG-verified active gradient, focus ring & ripple. */
    public static Drawable makePill(Context ctx, AuroraTokens.AuroraPalette p,
            boolean active, boolean clickable, int activeColorOverride) {
        float r = AuroraMotion.dp(ctx, p.chipRadiusDp);
        int fill = active ? (activeColorOverride != 0 ? activeColorOverride : p.chipSelectedBg) : p.chipBg;
        int onFill = AuroraTokens.pickOnAccent(fill);
        boolean useGrad = false;
        int end = fill;
        if (active && p.glassPct >= 30) {
            int candEnd = AuroraTokens.blend(fill, p.accentSecondary, 0.35f);
            if (AuroraTokens.contrastRatio(onFill, candEnd) >= 4.5) {
                useGrad = true;
                end = candEnd;
            }
        }
        GradientDrawable normal = new GradientDrawable();
        if (useGrad) {
            normal.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
            normal.setColors(new int[] { fill, end });
        } else {
            normal.setColor(fill);
        }
        normal.setCornerRadius(r);
        int strokeW = Math.max(1, AuroraMotion.dp(ctx, active ? 1.0f : 0.85f));
        int strokeC = active
            ? AuroraTokens.withAlpha(0xFFFFFFFF, p.dark ? 88 : 64)
            : p.chipBorder;
        normal.setStroke(strokeW, strokeC);
        if (!clickable) return normal;

        GradientDrawable focused = new GradientDrawable();
        if (useGrad) {
            focused.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
            focused.setColors(new int[] { fill, end });
        } else {
            focused.setColor(fill);
        }
        focused.setCornerRadius(r);
        int focusInk = AuroraTokens.ensureReadableInk(p.accent, p.cardBase, 3.5);
        focused.setStroke(Math.max(2, AuroraMotion.dp(ctx, 2.2f)), focusInk);

        android.graphics.drawable.StateListDrawable sld = new android.graphics.drawable.StateListDrawable();
        sld.addState(new int[] { android.R.attr.state_focused }, focused);
        sld.addState(new int[] {}, normal);

        int rip = AuroraTokens.withAlpha(active ? onFill : p.accent, 42);
        return new RippleDrawable(ColorStateList.valueOf(rip), sld, null);
    }

    /**
     * Custom Glassmorphic surface drawable with zero per-frame allocations:
     * ambient outer glow -> translucent frosted fill -> directional specular top bevel -> rim border.
     */
    public static final class GlassSurfaceDrawable extends Drawable {
        private final AuroraTokens.AuroraPalette palette;
        private final float radius;
        private final boolean elevated;
        private final int accentOverride;
        private final float borderWidth;
        private final float glowInset;
        private final float shadowOffsetY;

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint specularPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint focusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cardRect = new RectF();
        private final RectF glowRect = new RectF();
        private final RectF shadowRect = new RectF();
        private int drawableAlpha = 255;
        private boolean focused;

        public GlassSurfaceDrawable(Context ctx, AuroraTokens.AuroraPalette p, float radiusPx,
                boolean elevated, int accentOverride) {
            this.palette = p;
            this.radius = radiusPx;
            this.elevated = elevated;
            this.accentOverride = accentOverride;
            this.borderWidth = Math.max(1f, AuroraMotion.dp(ctx, p.dark ? 1f : 0.9f));
            this.glowInset = p.glowPct > 10 ? AuroraMotion.dp(ctx, p.dark ? 1.5f : 0.8f) : 0f;
            this.shadowOffsetY = p.shadowPct > 5
                ? AuroraMotion.dp(ctx, p.dark ? (1f + p.shadowPct * 0.02f) : (0.75f + p.shadowPct * 0.008f))
                : 0f;

            fillPaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(borderWidth);
            specularPaint.setStyle(Paint.Style.STROKE);
            specularPaint.setStrokeWidth(borderWidth);
            glowPaint.setStyle(Paint.Style.STROKE);
            glowPaint.setStrokeWidth(Math.max(2f, AuroraMotion.dp(ctx, 2.5f)));
            shadowPaint.setStyle(Paint.Style.FILL);
            focusPaint.setStyle(Paint.Style.STROKE);
            focusPaint.setStrokeWidth(Math.max(2f, AuroraMotion.dp(ctx, 2.2f)));
            focusPaint.setColor(AuroraTokens.ensureReadableInk(p.accent, p.cardBase, 3.5));
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean nowFocused = false;
            if (state != null) {
                for (int s : state) {
                    if (s == android.R.attr.state_focused) {
                        nowFocused = true;
                        break;
                    }
                }
            }
            if (nowFocused != focused) {
                focused = nowFocused;
                invalidateSelf();
                return true;
            }
            return super.onStateChange(state);
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            float w = bounds.width();
            float h = bounds.height();
            if (w <= 0 || h <= 0) return;

            float half = borderWidth * 0.5f + glowInset;
            float botReserve = Math.min(shadowOffsetY, Math.max(0f, h * 0.12f));
            cardRect.set(bounds.left + half, bounds.top + half, bounds.right - half, bounds.bottom - half - botReserve);
            glowRect.set(bounds.left + 1f, bounds.top + 1f, bounds.right - 1f, bounds.bottom - 1f - botReserve);
            shadowRect.set(cardRect.left + half * 0.5f, cardRect.top + botReserve,
                cardRect.right - half * 0.5f, bounds.bottom - 0.5f);

            int base = elevated ? palette.cardElevated : palette.cardFill;
            int accent = accentOverride != 0 ? accentOverride : palette.accent;
            float frostBoost = palette.blurDp * 0.0022f;
            if (palette.glassPct >= 25 || palette.blurDp > 0) {
                int topTint = AuroraTokens.blend(base, palette.dark ? 0xFFFFFFFF : accent,
                    Math.min(0.18f, (palette.dark ? (0.04f + palette.glassPct * 0.0005f) : 0.03f) + frostBoost));
                int topWithAlpha = (Color.alpha(base) << 24) | (topTint & 0x00FFFFFF);
                fillPaint.setShader(new LinearGradient(
                    cardRect.left, cardRect.top, cardRect.left, cardRect.bottom,
                    topWithAlpha, base, Shader.TileMode.CLAMP));
            } else {
                fillPaint.setShader(null);
                fillPaint.setColor(base);
            }

            if (palette.shadowPct > 5) {
                int shAlpha = palette.dark
                    ? Math.min(72, Math.round(palette.shadowPct * 0.65f))
                    : Math.min(14, Math.round(palette.shadowPct * 0.16f));
                shadowPaint.setColor(AuroraTokens.withAlpha(0xFF0F172A, shAlpha));
            } else {
                shadowPaint.setColor(Color.TRANSPARENT);
            }

            if (palette.holographicRim && palette.glassPct >= 25) {
                borderPaint.setShader(new SweepGradient(
                    cardRect.centerX(), cardRect.centerY(),
                    new int[] {
                        AuroraTokens.withAlpha(accent, 145),
                        AuroraTokens.withAlpha(palette.accentSecondary, 145),
                        AuroraTokens.withAlpha(palette.accentTertiary, 125),
                        AuroraTokens.withAlpha(accent, 145)
                    }, null));
            } else if (accentOverride != 0 && palette.glowPct > 0) {
                borderPaint.setShader(new LinearGradient(
                    cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                    AuroraTokens.withAlpha(accent, 130),
                    palette.cardBorder,
                    Shader.TileMode.CLAMP));
            } else {
                borderPaint.setShader(null);
                borderPaint.setColor(palette.cardBorder);
            }

            // Directional top-left glass specular highlight fading cleanly to transparent.
            if (palette.glassPct >= 20) {
                specularPaint.setShader(new LinearGradient(
                    cardRect.left, cardRect.top, cardRect.right * 0.7f, cardRect.bottom * 0.55f,
                    palette.cardSpecular, 0x00FFFFFF, Shader.TileMode.CLAMP));
            } else {
                specularPaint.setShader(null);
                specularPaint.setColor(Color.TRANSPARENT);
            }

            if (palette.glowPct > 10) {
                int glowColor = AuroraTokens.withAlpha(accent, Math.round(palette.glowPct * (palette.dark ? 0.42f : 0.24f)));
                glowPaint.setColor(glowColor);
            } else {
                glowPaint.setColor(Color.TRANSPARENT);
            }
        }

        @Override
        public void draw(Canvas canvas) {
            if (cardRect.width() <= 0 || cardRect.height() <= 0 || drawableAlpha <= 0) return;
            int layer = -1;
            if (drawableAlpha < 255) {
                Rect b = getBounds();
                layer = canvas.saveLayerAlpha(b.left, b.top, b.right, b.bottom, drawableAlpha);
            }
            if (palette.shadowPct > 5 && shadowOffsetY > 0f) {
                canvas.drawRoundRect(shadowRect, radius, radius, shadowPaint);
            }
            if (palette.glowPct > 10 && glowInset > 0f) {
                canvas.drawRoundRect(glowRect, radius + glowInset, radius + glowInset, glowPaint);
            }
            canvas.drawRoundRect(cardRect, radius, radius, fillPaint);
            canvas.drawRoundRect(cardRect, radius, radius, borderPaint);
            if (focused) {
                canvas.drawRoundRect(cardRect, radius, radius, focusPaint);
            }
            if (palette.glassPct >= 20) {
                canvas.drawRoundRect(cardRect, radius, radius, specularPaint);
            }
            if (layer >= 0) {
                canvas.restoreToCount(layer);
            }
        }

        @Override public void setAlpha(int alpha) {
            int clamped = Math.max(0, Math.min(255, alpha));
            if (drawableAlpha != clamped) {
                drawableAlpha = clamped;
                invalidateSelf();
            }
        }
        @Override public void setColorFilter(ColorFilter cf) {
            fillPaint.setColorFilter(cf);
            borderPaint.setColorFilter(cf);
            invalidateSelf();
        }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /**
     * Living Aurora Hero container: renders real AGSL {@code RuntimeShader} on API 33+ when eligible,
     * falling back to zero-allocation hardware-accelerated multi-orb {@link RadialGradient} mesh on
     * API 26–32. Automatically stops its animation loop whenever detached or hidden.
     */
    public static final class AuroraHeroContainer extends FrameLayout {
        private AuroraTokens.AuroraPalette palette;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint orb1Paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint orb2Paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint orb3Paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final Path clipPath = new Path();

        private Object agslShader;
        private Method setFloatUniform1;
        private Method setFloatUniform2;
        private Method setColorUniform;
        private boolean agslActive;

        private ValueAnimator phaseAnimator;
        private float phase;
        private float radiusPx;
        private long lastFrameNs;
        private boolean plainSurfaceMode;
        private final View gpuBlurBackdrop;

        public AuroraHeroContainer(Context context, AuroraTokens.AuroraPalette palette) {
            super(context);
            this.palette = palette;
            this.radiusPx = AuroraMotion.dp(context, palette.cornerRadiusDp + 2);
            setWillNotDraw(false);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(1f, AuroraMotion.dp(context, 1.1f)));
            this.gpuBlurBackdrop = new View(context) {
                @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    // Never inflate a WRAP_CONTENT parent FrameLayout under AT_MOST (e.g. pinned hero in LinearLayout).
                    int w = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY
                        ? MeasureSpec.getSize(widthMeasureSpec) : 0;
                    int h = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY
                        ? MeasureSpec.getSize(heightMeasureSpec) : 0;
                    setMeasuredDimension(w, h);
                }
                @Override protected void onDraw(Canvas c) {
                    drawAmbientMesh(c, getWidth(), getHeight());
                }
            };
            addView(gpuBlurBackdrop, new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            initShaderIfEligible();
            applyBackdropBlur();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            int mw = getMeasuredWidth();
            int mh = getMeasuredHeight();
            if (gpuBlurBackdrop.getMeasuredWidth() != mw || gpuBlurBackdrop.getMeasuredHeight() != mh) {
                gpuBlurBackdrop.measure(
                    MeasureSpec.makeMeasureSpec(mw, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(mh, MeasureSpec.EXACTLY));
            }
        }

        public boolean isAgslActive() {
            return !plainSurfaceMode && agslActive;
        }

        public void setBannerSurfaceMode(boolean plainSurface) {
            if (this.plainSurfaceMode == plainSurface) return;
            this.plainSurfaceMode = plainSurface;
            gpuBlurBackdrop.setVisibility(plainSurface ? GONE : VISIBLE);
            if (plainSurface) {
                stopAmbientLoop();
            } else if (isAttachedToWindow() && getWindowVisibility() == VISIBLE) {
                startAmbientLoopIfEnabled();
            }
            invalidate();
        }

        private void applyBackdropBlur() {
            if (Build.VERSION.SDK_INT >= 31) {
                // Analytical AGSL Gaussians are already smooth: skip redundant FBO RenderEffect blur when AGSL is active.
                // Keep default PERF_BALANCED zero-FBO single-pass (~5ms @ 120Hz); engage GPU blur only for non-AGSL ULTRA/CUSTOM.
                boolean enableGpuBlur = !agslActive && palette.blurDp > 0
                    && (palette.perfMode == AuroraConfig.PERF_ULTRA || palette.perfMode == AuroraConfig.PERF_CUSTOM);
                float blurPx = enableGpuBlur ? AuroraMotion.dp(getContext(), Math.min(14, palette.blurDp)) * 0.45f : 0f;
                applyGpuBlur(gpuBlurBackdrop, blurPx);
            }
        }

        public void updatePalette(AuroraTokens.AuroraPalette newPalette) {
            this.palette = newPalette;
            this.radiusPx = AuroraMotion.dp(getContext(), newPalette.cornerRadiusDp + 2);
            stopAmbientLoop();
            initShaderIfEligible();
            applyBackdropBlur();
            rebuildStaticShaders(getWidth(), getHeight());
            if (isAttachedToWindow() && getWindowVisibility() == VISIBLE) {
                startAmbientLoopIfEnabled();
            }
            gpuBlurBackdrop.invalidate();
            invalidate();
        }

        private void initShaderIfEligible() {
            agslActive = false;
            agslShader = null;
            if (Build.VERSION.SDK_INT < 33 || !palette.agslEligible) return;
            try {
                Class<?> rsClass = Class.forName("android.graphics.RuntimeShader");
                Constructor<?> ctor = rsClass.getConstructor(String.class);
                Object shader = ctor.newInstance(AGSL_AURORA_SHADER);
                setFloatUniform1 = rsClass.getMethod("setFloatUniform", String.class, float.class);
                setFloatUniform2 = rsClass.getMethod("setFloatUniform", String.class, float.class, float.class);
                setColorUniform = rsClass.getMethod("setColorUniform", String.class, int.class);
                setColorUniform.invoke(shader, "uBase", palette.cardBase);
                setColorUniform.invoke(shader, "uColor1", palette.accent);
                setColorUniform.invoke(shader, "uColor2", palette.accentSecondary);
                setColorUniform.invoke(shader, "uColor3", palette.accentTertiary);
                agslShader = shader;
                bgPaint.setShader((Shader) shader);
                agslActive = true;
            } catch (Throwable ignored) {
                agslActive = false;
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            rebuildStaticShaders(w, h);
        }

        private void rebuildStaticShaders(int w, int h) {
            if (w <= 0 || h <= 0) return;
            bounds.set(1f, 1f, w - 1f, h - 1f);
            clipPath.reset();
            clipPath.addRoundRect(bounds, radiusPx, radiusPx, Path.Direction.CW);

            if (agslActive && agslShader != null) {
                try {
                    float sw = Math.max(1f, w * AGSL_SCALE);
                    float sh = Math.max(1f, h * AGSL_SCALE);
                    setFloatUniform2.invoke(agslShader, "iResolution", sw, sh);
                } catch (Throwable ignored) {
                    agslActive = false;
                }
            }
            if (!agslActive) {
                bgPaint.setShader(new LinearGradient(
                    0f, 0f, w, h,
                    new int[] { palette.heroStart, palette.heroMid, palette.heroEnd },
                    new float[] { 0f, 0.52f, 1f },
                    Shader.TileMode.CLAMP));
                float r1 = Math.max(w, h) * 0.58f;
                int a1 = palette.dark ? 112 : 44;
                int a2 = palette.dark ? 96 : 36;
                int a3 = palette.dark ? 82 : 28;
                // Keep Light mode orbs cool iridescent pearl/cobalt/violet (avoid muddy yellow wash from brand tertiary).
                int orb3Color = palette.dark
                    ? palette.accentTertiary
                    : AuroraTokens.blend(palette.accent, palette.accentSecondary, 0.55f);
                orb1Paint.setShader(new RadialGradient(0f, 0f, r1,
                    AuroraTokens.withAlpha(palette.accent, a1), 0x00000000, Shader.TileMode.CLAMP));
                orb2Paint.setShader(new RadialGradient(0f, 0f, r1 * 0.88f,
                    AuroraTokens.withAlpha(palette.accentSecondary, a2), 0x00000000, Shader.TileMode.CLAMP));
                orb3Paint.setShader(new RadialGradient(0f, 0f, r1 * 0.78f,
                    AuroraTokens.withAlpha(orb3Color, a3), 0x00000000, Shader.TileMode.CLAMP));
            }
            rimPaint.setShader(new LinearGradient(
                0f, 0f, w, h,
                new int[] {
                    AuroraTokens.withAlpha(palette.accent, palette.dark ? 165 : 120),
                    AuroraTokens.withAlpha(palette.accentSecondary, palette.dark ? 145 : 95),
                    AuroraTokens.withAlpha(0xFFFFFFFF, palette.dark ? 65 : 140)
                }, null, Shader.TileMode.CLAMP));
        }

        @Override
        protected void dispatchDraw(Canvas canvas) {
            int save = canvas.save();
            canvas.clipPath(clipPath);
            super.dispatchDraw(canvas);
            canvas.restoreToCount(save);
            if (!plainSurfaceMode) {
                canvas.drawRoundRect(bounds, radiusPx, radiusPx, rimPaint);
            }
        }

        private void drawAmbientMesh(Canvas canvas, int w, int h) {
            if (w <= 0 || h <= 0) return;
            if (agslActive && agslShader != null) {
                try {
                    setFloatUniform1.invoke(agslShader, "iTime", phase);
                    int save = canvas.save();
                    canvas.scale(AGSL_INV_SCALE, AGSL_INV_SCALE);
                    canvas.drawRect(0f, 0f, Math.max(1f, w * AGSL_SCALE), Math.max(1f, h * AGSL_SCALE), bgPaint);
                    canvas.restoreToCount(save);
                } catch (Throwable ignored) {
                    agslActive = false;
                    rebuildStaticShaders(w, h);
                    canvas.drawRect(0f, 0f, w, h, bgPaint);
                }
            } else {
                canvas.drawRect(0f, 0f, w, h, bgPaint);
                if (palette.glassPct >= 20) {
                    // Integer harmonics guarantee seamless 0 -> 2*PI wrap without orb teleportation.
                    float t = phase;
                    float x1 = w * (0.16f + 0.08f * (float) Math.sin(t));
                    float y1 = h * (0.20f + 0.09f * (float) Math.cos(t));
                    float x2 = w * (0.86f + 0.07f * (float) Math.cos(t * 2f));
                    float y2 = h * (0.26f + 0.11f * (float) Math.sin(t));
                    float x3 = w * (0.50f + 0.10f * (float) Math.sin(t + 1.5f));
                    float y3 = h * (0.90f + 0.08f * (float) Math.cos(t * 2f));

                    canvas.save();
                    canvas.translate(x1, y1);
                    canvas.drawCircle(0f, 0f, Math.max(w, h) * 0.58f, orb1Paint);
                    canvas.restore();

                    canvas.save();
                    canvas.translate(x2, y2);
                    canvas.drawCircle(0f, 0f, Math.max(w, h) * 0.51f, orb2Paint);
                    canvas.restore();

                    canvas.save();
                    canvas.translate(x3, y3);
                    canvas.drawCircle(0f, 0f, Math.max(w, h) * 0.45f, orb3Paint);
                    canvas.restore();
                }
            }
        }

        private void startAmbientLoopIfEnabled() {
            if (plainSurfaceMode || !palette.ambientEffects || AuroraMotion.isReducedMotion(getContext(), palette)) {
                gpuBlurBackdrop.setLayerType(View.LAYER_TYPE_HARDWARE, null);
                return;
            }
            if (phaseAnimator != null && phaseAnimator.isRunning()) return;
            gpuBlurBackdrop.setLayerType(View.LAYER_TYPE_NONE, null);
            final boolean balancedSettle = palette.perfMode == AuroraConfig.PERF_BALANCED;
            final long minIntervalNs = palette.perfMode == AuroraConfig.PERF_ULTRA ? 0L : 33_000_000L;
            if (balancedSettle) {
                // Smooth 6s entrance settle in BALANCED mode, then lock into a hardware layer (0% idle GPU draw).
                final float startPhase = phase;
                final float endPhase = startPhase + (float) (Math.PI * 0.65);
                phaseAnimator = ValueAnimator.ofFloat(startPhase, endPhase);
                phaseAnimator.setDuration(BALANCED_SETTLE_DURATION_MS);
                phaseAnimator.setRepeatCount(0);
                final boolean[] cancelled = { false };
                phaseAnimator.addListener(new AnimatorListenerAdapter() {
                    @Override public void onAnimationCancel(Animator animation) {
                        cancelled[0] = true;
                    }
                    @Override public void onAnimationEnd(Animator animation) {
                        if (!cancelled[0] && isAttachedToWindow()) {
                            gpuBlurBackdrop.setLayerType(View.LAYER_TYPE_HARDWARE, null);
                        }
                    }
                });
            } else {
                phaseAnimator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
                phaseAnimator.setDuration(palette.perfMode == AuroraConfig.PERF_ULTRA ? 9000L : 14000L);
                phaseAnimator.setRepeatCount(ValueAnimator.INFINITE);
                phaseAnimator.setRepeatMode(ValueAnimator.RESTART);
            }
            phaseAnimator.setInterpolator(new LinearInterpolator());
            phaseAnimator.addUpdateListener(a -> {
                long now = System.nanoTime();
                if (minIntervalNs > 0L && now - lastFrameNs < minIntervalNs) return;
                lastFrameNs = now;
                phase = (Float) a.getAnimatedValue();
                gpuBlurBackdrop.postInvalidateOnAnimation();
            });
            phaseAnimator.start();
        }

        private void stopAmbientLoop() {
            if (phaseAnimator != null) {
                phaseAnimator.cancel();
                phaseAnimator = null;
            }
            gpuBlurBackdrop.setLayerType(View.LAYER_TYPE_NONE, null);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            startAmbientLoopIfEnabled();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopAmbientLoop();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == VISIBLE) {
                startAmbientLoopIfEnabled();
            } else {
                stopAmbientLoop();
            }
        }
    }

    // --- Programmatic Vector Iconography (Zero missing host resources) ---

    public enum Icon {
        SPARKLE, PALETTE, SLIDERS, SHIELD, BOLT, STAR, STAR_FILLED, CLOCK,
        SEARCH, INFO, LAYERS, RESET, EXPORT, IMPORT, CHECK, CHEVRON, BACK,
        CLOSE, SUN, MOON, LOCK, BELL, EYE, MUSIC, VIDEO, CHAT, MAP, CHESS, MENU,
        GLOBE, SUPPORT, BUG, MAIL, LINK
    }

    /** Returns true for directional navigation icons that should mirror horizontally in RTL layouts. */
    public static boolean isDirectionalIcon(Icon icon) {
        return icon == Icon.BACK || icon == Icon.CHEVRON;
    }

    /** Crisp vector icon medallion supporting all 4 {@link AuroraConfig} icon styles. */
    public static final class IconMedallionView extends View {
        private final Icon icon;
        private final int tint;
        private final AuroraTokens.AuroraPalette palette;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF box = new RectF();
        private final Path path = new Path();

        public IconMedallionView(Context ctx, Icon icon, int tint, AuroraTokens.AuroraPalette palette) {
            super(ctx);
            this.icon = icon;
            this.tint = tint;
            this.palette = palette;
            rimPaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            float pad = Math.max(1f, w * 0.05f);
            box.set(pad, pad, w - pad, h - pad);
            rimPaint.setStrokeWidth(Math.max(1.2f, w * 0.038f));
            strokePaint.setStrokeWidth(Math.max(1.6f, w * 0.068f));

            int style = palette.iconStyle;
            if (style == AuroraConfig.ICON_HOLOGRAPHIC) {
                bgPaint.setShader(new LinearGradient(0, 0, w, h,
                    AuroraTokens.withAlpha(tint, palette.dark ? 78 : 48),
                    AuroraTokens.withAlpha(palette.accentSecondary, palette.dark ? 78 : 48),
                    Shader.TileMode.CLAMP));
                rimPaint.setShader(new SweepGradient(w * 0.5f, h * 0.5f,
                    new int[] { tint, palette.accentSecondary, palette.accentTertiary, tint }, null));
            } else if (style == AuroraConfig.ICON_CIRCLE_FILL) {
                bgPaint.setShader(new LinearGradient(0, 0, w, h,
                    tint, AuroraTokens.blend(tint, palette.accentSecondary, 0.35f), Shader.TileMode.CLAMP));
                rimPaint.setShader(null);
                rimPaint.setColor(AuroraTokens.withAlpha(0xFFFFFFFF, 60));
            } else if (style == AuroraConfig.ICON_OUTLINE_MINIMAL) {
                bgPaint.setShader(null);
                bgPaint.setColor(Color.TRANSPARENT);
                rimPaint.setShader(null);
                rimPaint.setColor(AuroraTokens.withAlpha(tint, 130));
            } else {
                // SQUIRCLE_GLOW
                bgPaint.setShader(new LinearGradient(0, 0, w, h,
                    AuroraTokens.withAlpha(tint, palette.dark ? 62 : 34),
                    AuroraTokens.withAlpha(tint, palette.dark ? 28 : 16),
                    Shader.TileMode.CLAMP));
                rimPaint.setShader(null);
                rimPaint.setColor(AuroraTokens.withAlpha(tint, palette.dark ? 115 : 85));
            }

            int glyphColor = (style == AuroraConfig.ICON_CIRCLE_FILL)
                ? AuroraTokens.pickOnAccent(tint)
                : tint;
            strokePaint.setColor(glyphColor);
            fillPaint.setColor(glyphColor);
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float r = palette.iconStyle == AuroraConfig.ICON_CIRCLE_FILL ? w * 0.5f : w * 0.30f;
            if (palette.iconStyle != AuroraConfig.ICON_OUTLINE_MINIMAL) {
                c.drawRoundRect(box, r, r, bgPaint);
            }
            c.drawRoundRect(box, r, r, rimPaint);
            boolean mirror = isDirectionalIcon(icon) && getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            if (mirror) {
                int save = c.save();
                c.scale(-1f, 1f, w * 0.5f, h * 0.5f);
                drawGlyph(c, icon, w * 0.5f, h * 0.5f, w * 0.27f, strokePaint, fillPaint, path);
                c.restoreToCount(save);
            } else {
                drawGlyph(c, icon, w * 0.5f, h * 0.5f, w * 0.27f, strokePaint, fillPaint, path);
            }
        }
    }

    private static final ThreadLocal<RectF> SCRATCH_RECT = new ThreadLocal<RectF>() {
        @Override protected RectF initialValue() { return new RectF(); }
    };

    public static void drawGlyph(Canvas c, Icon icon, float cx, float cy, float r,
            Paint stroke, Paint fill, Path p) {
        p.reset();
        RectF tmp = SCRATCH_RECT.get();
        if (tmp == null) tmp = new RectF();
        switch (icon) {
            case SPARKLE:
                p.moveTo(cx, cy - r);
                p.quadTo(cx, cy, cx + r, cy);
                p.quadTo(cx, cy, cx, cy + r);
                p.quadTo(cx, cy, cx - r, cy);
                p.quadTo(cx, cy, cx, cy - r);
                p.close();
                c.drawPath(p, fill);
                c.drawCircle(cx + r * 0.72f, cy - r * 0.72f, r * 0.18f, fill);
                break;
            case PALETTE:
                c.drawCircle(cx, cy, r * 0.92f, stroke);
                c.drawCircle(cx - r * 0.35f, cy - r * 0.25f, r * 0.15f, fill);
                c.drawCircle(cx + r * 0.05f, cy - r * 0.42f, r * 0.15f, fill);
                c.drawCircle(cx + r * 0.40f, cy - r * 0.12f, r * 0.15f, fill);
                c.drawCircle(cx + r * 0.20f, cy + r * 0.35f, r * 0.20f, fill);
                break;
            case SLIDERS:
                c.drawLine(cx - r, cy - r * 0.5f, cx + r, cy - r * 0.5f, stroke);
                c.drawLine(cx - r, cy + r * 0.5f, cx + r, cy + r * 0.5f, stroke);
                c.drawCircle(cx - r * 0.3f, cy - r * 0.5f, r * 0.24f, fill);
                c.drawCircle(cx + r * 0.35f, cy + r * 0.5f, r * 0.24f, fill);
                break;
            case SHIELD:
                p.moveTo(cx, cy - r);
                p.lineTo(cx + r * 0.82f, cy - r * 0.55f);
                p.lineTo(cx + r * 0.72f, cy + r * 0.25f);
                p.quadTo(cx, cy + r * 1.05f, cx, cy + r * 1.05f);
                p.quadTo(cx, cy + r * 1.05f, cx - r * 0.72f, cy + r * 0.25f);
                p.lineTo(cx - r * 0.82f, cy - r * 0.55f);
                p.close();
                c.drawPath(p, stroke);
                break;
            case BOLT:
                p.moveTo(cx + r * 0.12f, cy - r);
                p.lineTo(cx - r * 0.58f, cy + r * 0.10f);
                p.lineTo(cx + r * 0.04f, cy + r * 0.10f);
                p.lineTo(cx - r * 0.12f, cy + r);
                p.lineTo(cx + r * 0.58f, cy - r * 0.10f);
                p.lineTo(cx - r * 0.04f, cy - r * 0.10f);
                p.close();
                c.drawPath(p, fill);
                break;
            case STAR:
            case STAR_FILLED:
                for (int i = 0; i < 10; i++) {
                    double ang = Math.PI / 2.0 + i * Math.PI / 5.0;
                    float rad = (i % 2 == 0) ? r : r * 0.45f;
                    float x = cx + (float) (Math.cos(ang) * rad);
                    float y = cy - (float) (Math.sin(ang) * rad);
                    if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
                }
                p.close();
                c.drawPath(p, icon == Icon.STAR_FILLED ? fill : stroke);
                break;
            case CLOCK:
                c.drawCircle(cx, cy, r * 0.90f, stroke);
                c.drawLine(cx, cy, cx, cy - r * 0.48f, stroke);
                c.drawLine(cx, cy, cx + r * 0.38f, cy + r * 0.22f, stroke);
                break;
            case SEARCH:
                c.drawCircle(cx - r * 0.16f, cy - r * 0.16f, r * 0.62f, stroke);
                c.drawLine(cx + r * 0.28f, cy + r * 0.28f, cx + r * 0.86f, cy + r * 0.86f, stroke);
                break;
            case INFO:
                c.drawCircle(cx, cy, r * 0.90f, stroke);
                c.drawCircle(cx, cy - r * 0.36f, r * 0.11f, fill);
                c.drawLine(cx, cy - r * 0.04f, cx, cy + r * 0.46f, stroke);
                break;
            case LAYERS:
                p.moveTo(cx, cy - r * 0.82f);
                p.lineTo(cx + r * 0.88f, cy - r * 0.28f);
                p.lineTo(cx, cy + r * 0.22f);
                p.lineTo(cx - r * 0.88f, cy - r * 0.28f);
                p.close();
                c.drawPath(p, stroke);
                c.drawLine(cx - r * 0.82f, cy + r * 0.26f, cx, cy + r * 0.72f, stroke);
                c.drawLine(cx, cy + r * 0.72f, cx + r * 0.82f, cy + r * 0.26f, stroke);
                break;
            case RESET:
                tmp.set(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f);
                c.drawArc(tmp, -40f, 280f, false, stroke);
                c.drawLine(cx - r * 0.78f, cy - r * 0.25f, cx - r * 0.45f, cy - r * 0.70f, stroke);
                break;
            case EXPORT:
                c.drawLine(cx, cy + r * 0.45f, cx, cy - r * 0.75f, stroke);
                c.drawLine(cx - r * 0.42f, cy - r * 0.35f, cx, cy - r * 0.75f, stroke);
                c.drawLine(cx + r * 0.42f, cy - r * 0.35f, cx, cy - r * 0.75f, stroke);
                c.drawLine(cx - r * 0.72f, cy + r * 0.78f, cx + r * 0.72f, cy + r * 0.78f, stroke);
                break;
            case IMPORT:
                c.drawLine(cx, cy - r * 0.75f, cx, cy + r * 0.45f, stroke);
                c.drawLine(cx - r * 0.42f, cy + r * 0.05f, cx, cy + r * 0.45f, stroke);
                c.drawLine(cx + r * 0.42f, cy + r * 0.05f, cx, cy + r * 0.45f, stroke);
                c.drawLine(cx - r * 0.72f, cy + r * 0.78f, cx + r * 0.72f, cy + r * 0.78f, stroke);
                break;
            case CHECK:
                c.drawLine(cx - r * 0.65f, cy + r * 0.05f, cx - r * 0.15f, cy + r * 0.55f, stroke);
                c.drawLine(cx - r * 0.15f, cy + r * 0.55f, cx + r * 0.72f, cy - r * 0.50f, stroke);
                break;
            case CHEVRON:
                c.drawLine(cx - r * 0.25f, cy - r * 0.55f, cx + r * 0.35f, cy, stroke);
                c.drawLine(cx + r * 0.35f, cy, cx - r * 0.25f, cy + r * 0.55f, stroke);
                break;
            case BACK:
                c.drawLine(cx + r * 0.65f, cy, cx - r * 0.65f, cy, stroke);
                c.drawLine(cx - r * 0.08f, cy - r * 0.55f, cx - r * 0.65f, cy, stroke);
                c.drawLine(cx - r * 0.08f, cy + r * 0.55f, cx - r * 0.65f, cy, stroke);
                break;
            case CLOSE:
                c.drawLine(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f, stroke);
                c.drawLine(cx + r * 0.55f, cy - r * 0.55f, cx - r * 0.55f, cy + r * 0.55f, stroke);
                break;
            case SUN:
                c.drawCircle(cx, cy, r * 0.44f, stroke);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4.0;
                    c.drawLine(cx + (float) Math.cos(a) * r * 0.68f, cy + (float) Math.sin(a) * r * 0.68f,
                        cx + (float) Math.cos(a) * r * 0.96f, cy + (float) Math.sin(a) * r * 0.96f, stroke);
                }
                break;
            case MOON:
                tmp.set(cx - r * 0.75f, cy - r * 0.75f, cx + r * 0.75f, cy + r * 0.75f);
                c.drawArc(tmp, 45f, 240f, false, stroke);
                tmp.set(cx - r * 0.25f, cy - r * 0.65f, cx + r * 0.95f, cy + r * 0.55f);
                c.drawArc(tmp, 115f, 130f, false, stroke);
                break;
            case LOCK:
                tmp.set(cx - r * 0.68f, cy - r * 0.12f, cx + r * 0.68f, cy + r * 0.85f);
                c.drawRoundRect(tmp, r * 0.22f, r * 0.22f, stroke);
                tmp.set(cx - r * 0.42f, cy - r * 0.88f, cx + r * 0.42f, cy + r * 0.10f);
                c.drawArc(tmp, 180f, 180f, false, stroke);
                break;
            case BELL:
                tmp.set(cx - r * 0.65f, cy - r * 0.82f, cx + r * 0.65f, cy + r * 0.45f);
                c.drawArc(tmp, 180f, 180f, false, stroke);
                c.drawLine(cx - r * 0.80f, cy + r * 0.45f, cx + r * 0.80f, cy + r * 0.45f, stroke);
                c.drawCircle(cx, cy + r * 0.75f, r * 0.14f, fill);
                break;
            case EYE:
                p.moveTo(cx - r * 0.95f, cy);
                p.quadTo(cx, cy - r * 0.85f, cx + r * 0.95f, cy);
                p.quadTo(cx, cy + r * 0.85f, cx - r * 0.95f, cy);
                c.drawPath(p, stroke);
                c.drawCircle(cx, cy, r * 0.26f, fill);
                break;
            case MUSIC:
                c.drawLine(cx - r * 0.25f, cy + r * 0.45f, cx - r * 0.25f, cy - r * 0.68f, stroke);
                c.drawLine(cx - r * 0.25f, cy - r * 0.68f, cx + r * 0.62f, cy - r * 0.85f, stroke);
                c.drawLine(cx + r * 0.62f, cy - r * 0.85f, cx + r * 0.62f, cy + r * 0.25f, stroke);
                c.drawCircle(cx - r * 0.45f, cy + r * 0.50f, r * 0.24f, fill);
                c.drawCircle(cx + r * 0.42f, cy + r * 0.30f, r * 0.24f, fill);
                break;
            case VIDEO:
                p.moveTo(cx - r * 0.45f, cy - r * 0.68f);
                p.lineTo(cx + r * 0.78f, cy);
                p.lineTo(cx - r * 0.45f, cy + r * 0.68f);
                p.close();
                c.drawPath(p, fill);
                break;
            case CHAT:
                tmp.set(cx - r * 0.85f, cy - r * 0.68f, cx + r * 0.85f, cy + r * 0.46f);
                c.drawRoundRect(tmp, r * 0.35f, r * 0.35f, stroke);
                c.drawLine(cx - r * 0.35f, cy + r * 0.46f, cx - r * 0.62f, cy + r * 0.85f, stroke);
                break;
            case MAP:
                c.drawCircle(cx, cy - r * 0.22f, r * 0.52f, stroke);
                c.drawCircle(cx, cy - r * 0.22f, r * 0.16f, fill);
                c.drawLine(cx - r * 0.38f, cy + r * 0.14f, cx, cy + r * 0.90f, stroke);
                c.drawLine(cx + r * 0.38f, cy + r * 0.14f, cx, cy + r * 0.90f, stroke);
                break;
            case CHESS:
                c.drawLine(cx - r * 0.72f, cy + r * 0.78f, cx + r * 0.72f, cy + r * 0.78f, stroke);
                p.moveTo(cx - r * 0.58f, cy + r * 0.52f);
                p.lineTo(cx - r * 0.75f, cy - r * 0.42f);
                p.lineTo(cx - r * 0.20f, cy + r * 0.02f);
                p.lineTo(cx, cy - r * 0.72f);
                p.lineTo(cx + r * 0.20f, cy + r * 0.02f);
                p.lineTo(cx + r * 0.75f, cy - r * 0.42f);
                p.lineTo(cx + r * 0.58f, cy + r * 0.52f);
                p.close();
                c.drawPath(p, stroke);
                break;
            case GLOBE:
                c.drawCircle(cx, cy, r * 0.88f, stroke);
                tmp.set(cx - r * 0.42f, cy - r * 0.88f, cx + r * 0.42f, cy + r * 0.88f);
                c.drawOval(tmp, stroke);
                c.drawLine(cx - r * 0.86f, cy, cx + r * 0.86f, cy, stroke);
                break;
            case SUPPORT:
                c.drawCircle(cx, cy, r * 0.88f, stroke);
                c.drawCircle(cx, cy, r * 0.40f, stroke);
                c.drawLine(cx - r * 0.62f, cy - r * 0.62f, cx - r * 0.28f, cy - r * 0.28f, stroke);
                c.drawLine(cx + r * 0.62f, cy - r * 0.62f, cx + r * 0.28f, cy - r * 0.28f, stroke);
                c.drawLine(cx - r * 0.62f, cy + r * 0.62f, cx - r * 0.28f, cy + r * 0.28f, stroke);
                c.drawLine(cx + r * 0.62f, cy + r * 0.62f, cx + r * 0.28f, cy + r * 0.28f, stroke);
                break;
            case BUG:
                tmp.set(cx - r * 0.48f, cy - r * 0.45f, cx + r * 0.48f, cy + r * 0.72f);
                c.drawRoundRect(tmp, r * 0.42f, r * 0.42f, stroke);
                c.drawLine(cx - r * 0.25f, cy - r * 0.78f, cx - r * 0.10f, cy - r * 0.45f, stroke);
                c.drawLine(cx + r * 0.25f, cy - r * 0.78f, cx + r * 0.10f, cy - r * 0.45f, stroke);
                c.drawLine(cx - r * 0.85f, cy + r * 0.05f, cx - r * 0.48f, cy + r * 0.05f, stroke);
                c.drawLine(cx + r * 0.48f, cy + r * 0.05f, cx + r * 0.85f, cy + r * 0.05f, stroke);
                c.drawLine(cx - r * 0.80f, cy + r * 0.46f, cx - r * 0.46f, cy + r * 0.36f, stroke);
                c.drawLine(cx + r * 0.46f, cy + r * 0.36f, cx + r * 0.80f, cy + r * 0.46f, stroke);
                break;
            case MAIL:
                tmp.set(cx - r * 0.86f, cy - r * 0.58f, cx + r * 0.86f, cy + r * 0.58f);
                c.drawRoundRect(tmp, r * 0.18f, r * 0.18f, stroke);
                c.drawLine(cx - r * 0.78f, cy - r * 0.48f, cx, cy + r * 0.12f, stroke);
                c.drawLine(cx + r * 0.78f, cy - r * 0.48f, cx, cy + r * 0.12f, stroke);
                break;
            case LINK:
                tmp.set(cx - r * 0.86f, cy - r * 0.34f, cx + r * 0.08f, cy + r * 0.34f);
                c.drawRoundRect(tmp, r * 0.34f, r * 0.34f, stroke);
                tmp.set(cx - r * 0.08f, cy - r * 0.34f, cx + r * 0.86f, cy + r * 0.34f);
                c.drawRoundRect(tmp, r * 0.34f, r * 0.34f, stroke);
                break;
            case MENU:
            default:
                c.drawLine(cx - r * 0.75f, cy - r * 0.48f, cx + r * 0.75f, cy - r * 0.48f, stroke);
                c.drawLine(cx - r * 0.75f, cy, cx + r * 0.75f, cy, stroke);
                c.drawLine(cx - r * 0.75f, cy + r * 0.48f, cx + r * 0.75f, cy + r * 0.48f, stroke);
                break;
        }
    }
}
