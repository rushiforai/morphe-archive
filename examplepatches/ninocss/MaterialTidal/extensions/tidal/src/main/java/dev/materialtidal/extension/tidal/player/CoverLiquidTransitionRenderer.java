package dev.materialtidal.extension.tidal.player;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.os.SystemClock;

/**
 * Renders a liquid chromatic glass wave sweep transition between an outgoing
 * and incoming album cover bitmap. Uses an AGSL {@link RuntimeShader} on
 * Android 13+ (API 33+) hardware-accelerated canvases, with a Canvas clip +
 * gradient ribbon fallback on API 32 or software canvases.
 */
public final class CoverLiquidTransitionRenderer {

    /** Next track: wave sweeps from right to left across the cover. */
    public static final int DIR_NEXT = -1;
    /** Previous track: wave sweeps from left to right across the cover. */
    public static final int DIR_PREVIOUS = 1;

    private static volatile int lastSkipDir = DIR_NEXT;
    private static volatile long lastSkipDirUptimeMs = 0L;

    /** Records the user's most recent skip direction so cover updates pick it up. */
    public static void recordSkipDirection(int dir) {
        lastSkipDir = dir >= 0 ? DIR_PREVIOUS : DIR_NEXT;
        lastSkipDirUptimeMs = SystemClock.uptimeMillis();
    }

    /** Returns the recent skip direction (within 2 s) or the provided fallback. */
    public static int peekRecentSkipDirection(int fallbackDir) {
        if (SystemClock.uptimeMillis() - lastSkipDirUptimeMs <= 2000L) {
            return lastSkipDir;
        }
        return fallbackDir >= 0 ? DIR_PREVIOUS : DIR_NEXT;
    }

    private static final String AGSL_LIQUID_WAVE =
            "uniform shader oldTex;\n"
            + "uniform shader newTex;\n"
            + "uniform float4 uRect;\n"
            + "uniform float uProgress;\n"
            + "uniform float uDirection;\n"
            + "uniform float uSeed;\n"
            + "uniform float uIntensity;\n"
            + "uniform float uChromaticScale;\n"
            + "\n"
            + "float2 hash22(float2 p) {\n"
            + "    float3 p3 = fract(float3(p.xyx) * float3(0.1031, 0.1030, 0.0973));\n"
            + "    p3 += dot(p3, p3.yzx + 33.33);\n"
            + "    return fract((p3.xx + p3.yz) * p3.zy) * 2.0 - 1.0;\n"
            + "}\n"
            + "\n"
            + "// Smooth C2 quintic gradient noise (no blocky artifacts)\n"
            + "float gradNoise(float2 p) {\n"
            + "    float2 i = floor(p);\n"
            + "    float2 f = fract(p);\n"
            + "    float2 u = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);\n"
            + "    float a = dot(hash22(i + float2(0.0, 0.0)), f - float2(0.0, 0.0));\n"
            + "    float b = dot(hash22(i + float2(1.0, 0.0)), f - float2(1.0, 0.0));\n"
            + "    float c = dot(hash22(i + float2(0.0, 1.0)), f - float2(0.0, 1.0));\n"
            + "    float d = dot(hash22(i + float2(1.0, 1.0)), f - float2(1.0, 1.0));\n"
            + "    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);\n"
            + "}\n"
            + "\n"
            + "float smoothFbm(float2 p) {\n"
            + "    float v = 0.0;\n"
            + "    v += 0.65 * gradNoise(p);\n"
            + "    v += 0.35 * gradNoise(p * 2.03 + float2(7.3, 13.1));\n"
            + "    return v;\n"
            + "}\n"
            + "\n"
            + "float2 clampUv(float2 p) {\n"
            + "    return clamp(p, uRect.xy + 0.5, uRect.xy + uRect.zw - 0.5);\n"
            + "}\n"
            + "\n"
            + "// Clean 5-band optical spectral prism sampling (sum of RGB weights == 1.0)\n"
            + "half3 sampleSpectral(shader tex, float2 baseCoord, float2 dispVec) {\n"
            + "    half3 c0 = tex.eval(clampUv(baseCoord + dispVec)).rgb;\n"
            + "    half3 c1 = tex.eval(clampUv(baseCoord + dispVec * 0.5)).rgb;\n"
            + "    half3 c2 = tex.eval(clampUv(baseCoord)).rgb;\n"
            + "    half3 c3 = tex.eval(clampUv(baseCoord - dispVec * 0.5)).rgb;\n"
            + "    half3 c4 = tex.eval(clampUv(baseCoord - dispVec)).rgb;\n"
            + "    half r = c0.r * 0.50 + c1.r * 0.50;\n"
            + "    half g = c1.g * 0.35 + c2.g * 0.30 + c3.g * 0.35;\n"
            + "    half b = c3.b * 0.50 + c4.b * 0.50;\n"
            + "    return half3(r, g, b);\n"
            + "}\n"
            + "\n"
            + "half4 main(float2 fragCoord) {\n"
            + "    float2 size = max(uRect.zw, float2(1.0));\n"
            + "    float2 uv = (fragCoord - uRect.xy) / size;\n"
            + "    float sx = uDirection > 0.0 ? uv.x : (1.0 - uv.x);\n"
            + "\n"
            + "    // Silky organic 2D noise field (smooth liquid lobes, zero static grain)\n"
            + "    float2 flowUv = float2(uv.x * 2.6 - uDirection * uProgress * 1.15, uv.y * 3.1 + uSeed);\n"
            + "    float nField = smoothFbm(flowUv);\n"
            + "    float nCross = smoothFbm(flowUv * 1.45 + float2(11.4, -5.7 + uProgress * 0.85));\n"
            + "\n"
            + "    // Sleek diagonal sweep: upper edge leads, lower edge trails diagonally like the reference\n"
            + "    float slant = (uv.y - 0.5) * 0.30;\n"
            + "    float waveCurve = nField * 0.18 + 0.032 * sin(uv.y * 7.2 + uSeed + uProgress * 3.0);\n"
            + "    float front = mix(-0.34, 1.38, uProgress) - slant + waveCurve;\n"
            + "    float dist = sx - front;\n"
            + "\n"
            + "    // Smooth zero-envelope at start & finish so edges never pop\n"
            + "    float edgeEnv = smoothstep(0.0, 0.09, uProgress) * smoothstep(1.0, 0.90, uProgress);\n"
            + "\n"
            + "    // Liquid lens bell centered on the wave frontier\n"
            + "    float lensBand = exp(-(dist * dist) / (2.0 * 0.145 * 0.145)) * edgeEnv;\n"
            + "    // Trailing diagonal taffy/liquid pull slightly behind the leading edge\n"
            + "    float trailBand = exp(-((dist + 0.085) * (dist + 0.085)) / (2.0 * 0.155 * 0.155)) * edgeEnv;\n"
            + "    float warpWeight = max(lensBand, trailBand * 0.65);\n"
            + "\n"
            + "    // Clean optical refraction displacement (warps diagonally + organic liquid swirl)\n"
            + "    float2 swirl = float2(nField * 0.068, nCross * 0.082) * warpWeight * uIntensity;\n"
            + "    float2 sweepPull = float2(uDirection * 0.072, 0.038) * lensBand * uIntensity;\n"
            + "    float2 displaceOld = (sweepPull + swirl) * size;\n"
            + "    float2 displaceNew = (-sweepPull * 0.88 - swirl * 0.82) * size;\n"
            + "\n"
            + "    // Clean spectral dispersion vector aligned with the optical wave & local liquid slope\n"
            + "    float dispMag = (lensBand * 0.044 + trailBand * 0.016) * uChromaticScale;\n"
            + "    float2 dispVec = float2(uDirection * dispMag + nField * 0.016 * lensBand, dispMag * 0.36 + nCross * 0.016 * lensBand) * size;\n"
            + "\n"
            + "    half3 oldRgb = sampleSpectral(oldTex, fragCoord + displaceOld, dispVec);\n"
            + "    half3 newRgb = sampleSpectral(newTex, fragCoord + displaceNew, dispVec);\n"
            + "\n"
            + "    // Silky per-channel reveal frontier for clean prismatic edge transition\n"
            + "    float caEdge = 0.024 * edgeEnv * uChromaticScale;\n"
            + "    half r = mix(oldRgb.r, newRgb.r, half(smoothstep(0.062, -0.062, dist - caEdge)));\n"
            + "    half g = mix(oldRgb.g, newRgb.g, half(smoothstep(0.062, -0.062, dist)));\n"
            + "    half b = mix(oldRgb.b, newRgb.b, half(smoothstep(0.062, -0.062, dist + caEdge)));\n"
            + "    half3 rgb = half3(r, g, b);\n"
            + "\n"
            + "    // Ultra-subtle optical glass fresnel sheen only on steep liquid slopes (no white washout)\n"
            + "    float sheen = exp(-(dist * dist) / (2.0 * 0.042 * 0.042)) * edgeEnv * clamp(0.45 + nField, 0.0, 1.0);\n"
            + "    rgb = clamp(rgb + half3(sheen * 0.075 * uIntensity), half3(0.0), half3(1.0));\n"
            + "    return half4(rgb, 1.0);\n"
            + "}\n";

    private final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint fallbackBitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint fallbackWavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix oldMatrix = new Matrix();
    private final Matrix newMatrix = new Matrix();
    private final RectF oldSrcRect = new RectF();
    private final RectF newSrcRect = new RectF();
    private final Path fallbackClipPath = new Path();

    private RuntimeShader runtimeShader;
    private boolean runtimeShaderAttempted;
    private Bitmap cachedOldBitmap;
    private Bitmap cachedNewBitmap;
    private BitmapShader cachedOldShader;
    private BitmapShader cachedNewShader;

    private static final int[] FALLBACK_WAVE_COLORS = {
            Color.TRANSPARENT,
            0x443B82F6,
            0xAAFFFFFF,
            0x55FF3D71,
            Color.TRANSPARENT
    };
    private static final float[] FALLBACK_WAVE_STOPS = {0f, 0.25f, 0.50f, 0.75f, 1f};

    /**
     * Draws the liquid wave transition between {@code oldBitmap} and {@code newBitmap}
     * inside {@code dstRect}.
     */
    public void draw(
            Canvas canvas,
            RectF dstRect,
            Bitmap oldBitmap,
            Bitmap newBitmap,
            float progress,
            int direction,
            float seed,
            float intensity,
            float chromaticScale
    ) {
        if (canvas == null || dstRect == null || dstRect.width() <= 1f || dstRect.height() <= 1f) {
            return;
        }
        if (oldBitmap == null || oldBitmap.isRecycled() || newBitmap == null || newBitmap.isRecycled()) {
            return;
        }

        float clamped = Math.max(0f, Math.min(1f, progress));
        float eased = 0.5f - 0.5f * (float) Math.cos(Math.PI * clamped);
        float dirSign = direction >= 0 ? 1f : -1f;

        if (Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated()) {
            if (drawAgsl(canvas, dstRect, oldBitmap, newBitmap, eased, dirSign, seed, intensity, chromaticScale)) {
                return;
            }
        }
        drawCanvasFallback(canvas, dstRect, oldBitmap, newBitmap, eased, dirSign, seed, intensity);
    }

    private boolean drawAgsl(
            Canvas canvas,
            RectF dstRect,
            Bitmap oldBitmap,
            Bitmap newBitmap,
            float easedProgress,
            float dirSign,
            float seed,
            float intensity,
            float chromaticScale
    ) {
        if (Build.VERSION.SDK_INT < 33) {
            return false;
        }
        try {
            if (!runtimeShaderAttempted) {
                runtimeShaderAttempted = true;
                runtimeShader = new RuntimeShader(AGSL_LIQUID_WAVE);
            }
            if (runtimeShader == null) {
                return false;
            }

            if (cachedOldBitmap != oldBitmap || cachedOldShader == null) {
                cachedOldBitmap = oldBitmap;
                cachedOldShader = new BitmapShader(oldBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            }
            if (cachedNewBitmap != newBitmap || cachedNewShader == null) {
                cachedNewBitmap = newBitmap;
                cachedNewShader = new BitmapShader(newBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            }

            oldSrcRect.set(0f, 0f, oldBitmap.getWidth(), oldBitmap.getHeight());
            oldMatrix.setRectToRect(oldSrcRect, dstRect, Matrix.ScaleToFit.FILL);
            cachedOldShader.setLocalMatrix(oldMatrix);

            newSrcRect.set(0f, 0f, newBitmap.getWidth(), newBitmap.getHeight());
            newMatrix.setRectToRect(newSrcRect, dstRect, Matrix.ScaleToFit.FILL);
            cachedNewShader.setLocalMatrix(newMatrix);

            runtimeShader.setInputShader("oldTex", cachedOldShader);
            runtimeShader.setInputShader("newTex", cachedNewShader);
            runtimeShader.setFloatUniform(
                    "uRect",
                    dstRect.left,
                    dstRect.top,
                    dstRect.width(),
                    dstRect.height());
            runtimeShader.setFloatUniform("uProgress", easedProgress);
            runtimeShader.setFloatUniform("uDirection", dirSign);
            runtimeShader.setFloatUniform("uSeed", seed);
            runtimeShader.setFloatUniform("uIntensity", intensity);
            runtimeShader.setFloatUniform("uChromaticScale", chromaticScale);

            shaderPaint.setShader(runtimeShader);
            canvas.drawRect(dstRect, shaderPaint);
            return true;
        } catch (Throwable ignored) {
            runtimeShader = null;
            shaderPaint.setShader(null);
            return false;
        }
    }

    private void drawCanvasFallback(
            Canvas canvas,
            RectF dstRect,
            Bitmap oldBitmap,
            Bitmap newBitmap,
            float easedProgress,
            float dirSign,
            float seed,
            float intensity
    ) {
        fallbackBitmapPaint.setAlpha(255);
        canvas.drawBitmap(oldBitmap, null, dstRect, fallbackBitmapPaint);

        float w = dstRect.width();
        float h = dstRect.height();
        float baseSweep = -0.20f + 1.40f * easedProgress;

        fallbackClipPath.reset();
        final int steps = 16;
        if (dirSign > 0f) {
            fallbackClipPath.moveTo(dstRect.left, dstRect.top);
            for (int i = 0; i <= steps; i++) {
                float ny = i / (float) steps;
                float slant = (ny - 0.5f) * 0.14f;
                float wave = 0.042f * (float) Math.sin(ny * 8.482f + seed + easedProgress * 4.5f)
                        + 0.022f * (float) Math.sin(ny * 17.278f - seed * 1.7f + easedProgress * 7.0f);
                float fx = dstRect.left + (baseSweep - slant + wave) * w;
                fallbackClipPath.lineTo(fx, dstRect.top + ny * h);
            }
            fallbackClipPath.lineTo(dstRect.left, dstRect.bottom);
        } else {
            fallbackClipPath.moveTo(dstRect.right, dstRect.top);
            for (int i = 0; i <= steps; i++) {
                float ny = i / (float) steps;
                float slant = (ny - 0.5f) * 0.14f;
                float wave = 0.042f * (float) Math.sin(ny * 8.482f + seed + easedProgress * 4.5f)
                        + 0.022f * (float) Math.sin(ny * 17.278f - seed * 1.7f + easedProgress * 7.0f);
                float fx = dstRect.right - (baseSweep - slant + wave) * w;
                fallbackClipPath.lineTo(fx, dstRect.top + ny * h);
            }
            fallbackClipPath.lineTo(dstRect.right, dstRect.bottom);
        }
        fallbackClipPath.close();

        canvas.save();
        canvas.clipPath(fallbackClipPath);
        canvas.drawBitmap(newBitmap, null, dstRect, fallbackBitmapPaint);
        canvas.restore();

        float env = (float) Math.sin(Math.PI * easedProgress);
        if (env > 0.01f) {
            float centerX = dirSign > 0f
                    ? dstRect.left + baseSweep * w
                    : dstRect.right - baseSweep * w;
            float bandHalfW = Math.max(8f, w * 0.15f);
            float x0 = centerX - dirSign * bandHalfW;
            float x1 = centerX + dirSign * bandHalfW;
            fallbackWavePaint.setShader(new LinearGradient(
                    x0, dstRect.centerY(),
                    x1, dstRect.centerY(),
                    FALLBACK_WAVE_COLORS,
                    FALLBACK_WAVE_STOPS,
                    Shader.TileMode.CLAMP));
            fallbackWavePaint.setAlpha(Math.round(210f * env * Math.min(1.2f, intensity)));
            canvas.drawRect(dstRect, fallbackWavePaint);
        }
    }
}
