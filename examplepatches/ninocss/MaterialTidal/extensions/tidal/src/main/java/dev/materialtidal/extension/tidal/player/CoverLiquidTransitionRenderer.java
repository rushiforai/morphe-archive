package dev.materialtidal.extension.tidal.player;

import android.animation.ValueAnimator;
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
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

/**
 * Renders a refined Material 3 Expressive diagonal liquid-glass &amp; optical prism wave
 * transition between an outgoing and incoming album cover bitmap.
 *
 * <p>Preserves the signature diagonal liquid-glass sweep with subtle spectral prism refraction
 * while elevating it with responsive spatial/effects curves, cleaner macro-scale fluid geometry,
 * gentle depth parallax, and crisp fresnel sheen. Uses an AGSL {@link RuntimeShader} on
 * Android 13+ (API 33+) hardware-accelerated canvases, a matching diagonal S-curve Canvas
 * fallback on API 32 / software canvases, and a calm motion-free crossfade when system
 * animations are disabled.
 */
public final class CoverLiquidTransitionRenderer {

    /** Next track: liquid-glass wave sweeps from right to left across the cover. */
    public static final int DIR_NEXT = -1;
    /** Previous track: liquid-glass wave sweeps from left to right across the cover. */
    public static final int DIR_PREVIOUS = 1;

    /** Immediate responsive launch, lush silky mid-sweep, velvet decelerated settle. */
    private static final Interpolator SPATIAL_CURVE =
            new PathInterpolator(0.12f, 0.45f, 0.18f, 1.0f);
    /** Smooth depth and luminance recede envelope. */
    private static final Interpolator EFFECTS_CURVE =
            new PathInterpolator(0.20f, 0.0f, 0.0f, 1.0f);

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

    private static final String AGSL_EXPRESSIVE_LIQUID_GLASS =
            "uniform shader oldTex;\n"
            + "uniform shader newTex;\n"
            + "uniform float4 uRect;\n"
            + "uniform float uSpatial;\n"
            + "uniform float uEffects;\n"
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
            + "// Smooth C2 quintic macro gradient noise (zero grain)\n"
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
            + "    half r = c0.r * half(0.50) + c1.r * half(0.50);\n"
            + "    half g = c1.g * half(0.35) + c2.g * half(0.30) + c3.g * half(0.35);\n"
            + "    half b = c3.b * half(0.50) + c4.b * half(0.50);\n"
            + "    return half3(r, g, b);\n"
            + "}\n"
            + "\n"
            + "half4 main(float2 fragCoord) {\n"
            + "    float2 size = max(uRect.zw, float2(1.0));\n"
            + "    float2 uv = (fragCoord - uRect.xy) / size;\n"
            + "    float sx = uDirection > 0.0 ? uv.x : (1.0 - uv.x);\n"
            + "\n"
            + "    // Macro-scale aerodynamic liquid flow (silky curve, no lumpy blobs)\n"
            + "    float2 flowUv = float2(uv.x * 1.35 - uDirection * uSpatial * 0.75, uv.y * 1.65 + uSeed);\n"
            + "    float nFlow = gradNoise(flowUv);\n"
            + "    float nSlope = gradNoise(flowUv * 1.25 + float2(7.3, -4.1 + uSpatial * 0.65));\n"
            + "\n"
            + "    // Iconic diagonal sweep: top leads, bottom trails gracefully\n"
            + "    float slant = (uv.y - 0.5) * 0.26;\n"
            + "    float waveCurve = 0.048 * sin(uv.y * 3.8 + uSeed + uSpatial * 2.2)\n"
            + "            + 0.018 * cos(uv.y * 6.4 - uSeed * 0.7 + uSpatial * 3.1)\n"
            + "            + 0.048 * nFlow;\n"
            + "    float front = mix(-0.26, 1.28, uSpatial) - slant + waveCurve;\n"
            + "    float dist = sx - front;\n"
            + "\n"
            + "    float edgeEnv = smoothstep(0.0, 0.09, uSpatial) * smoothstep(1.0, 0.88, uSpatial);\n"
            + "\n"
            + "    // Refined convex liquid-glass lens band & delicate trailing wake\n"
            + "    float lensBand = exp(-(dist * dist) / (2.0 * 0.105 * 0.105)) * edgeEnv;\n"
            + "    float trailBand = exp(-((dist + 0.068) * (dist + 0.068)) / (2.0 * 0.122 * 0.122)) * edgeEnv;\n"
            + "    float warpWeight = max(lensBand, trailBand * 0.52);\n"
            + "\n"
            + "    float2 refractShift = float2(\n"
            + "            uDirection * 0.040 * lensBand + nFlow * 0.022 * warpWeight,\n"
            + "            0.018 * lensBand + nSlope * 0.024 * warpWeight) * uIntensity;\n"
            + "\n"
            + "    // Subtle M3 Expressive parallax & scale continuity\n"
            + "    float oldZoom = 1.0 + 0.022 * uSpatial * uIntensity;\n"
            + "    float oldParallax = 0.065 * uSpatial * uIntensity;\n"
            + "    float2 oldUv = (uv - 0.5) / oldZoom + 0.5 - float2(uDirection * oldParallax, 0.0);\n"
            + "    float2 oldCoord = uRect.xy + oldUv * size + refractShift * size;\n"
            + "\n"
            + "    float newZoom = 1.0 + 0.032 * (1.0 - uSpatial) * uIntensity;\n"
            + "    float newParallax = 0.095 * (1.0 - uSpatial) * uIntensity;\n"
            + "    float2 newUv = (uv - 0.5) / newZoom + 0.5 + float2(uDirection * newParallax, 0.0);\n"
            + "    float2 newCoord = uRect.xy + newUv * size - refractShift * 0.85 * size;\n"
            + "\n"
            + "    // Clean optical prism spectral sampling aligned to the wave crest\n"
            + "    float dispMag = (lensBand * 0.025 + trailBand * 0.008) * uChromaticScale;\n"
            + "    float2 dispVec = float2(\n"
            + "            uDirection * dispMag + nFlow * 0.007 * lensBand,\n"
            + "            dispMag * 0.34 + nSlope * 0.007 * lensBand) * size;\n"
            + "\n"
            + "    half3 oldRgb = sampleSpectral(oldTex, oldCoord, dispVec);\n"
            + "    half3 newRgb = sampleSpectral(newTex, newCoord, dispVec);\n"
            + "\n"
            + "    // Gentle depth recede & delicate optical shadow ahead of the glass crest\n"
            + "    oldRgb *= half(mix(1.0, 0.88, uEffects * uIntensity));\n"
            + "    float shadowDist = max(0.0, dist - 0.01);\n"
            + "    float glassShadow = exp(-(shadowDist * shadowDist) / (2.0 * 0.048 * 0.048))\n"
            + "            * edgeEnv * 0.13 * uIntensity;\n"
            + "    oldRgb *= half(1.0 - glassShadow);\n"
            + "\n"
            + "    // Silky per-channel prismatic frontier reveal\n"
            + "    float caEdge = 0.014 * edgeEnv * uChromaticScale;\n"
            + "    half r = mix(oldRgb.r, newRgb.r, half(smoothstep(0.052, -0.052, dist - caEdge)));\n"
            + "    half g = mix(oldRgb.g, newRgb.g, half(smoothstep(0.052, -0.052, dist)));\n"
            + "    half b = mix(oldRgb.b, newRgb.b, half(smoothstep(0.052, -0.052, dist + caEdge)));\n"
            + "    half3 rgb = half3(r, g, b);\n"
            + "\n"
            + "    // Crisp luminous liquid-glass fresnel glint along the crest (no washout)\n"
            + "    float sheen = exp(-(dist * dist) / (2.0 * 0.028 * 0.028))\n"
            + "            * edgeEnv * clamp(0.55 + nFlow * 0.65, 0.25, 1.0);\n"
            + "    rgb = clamp(rgb + half3(sheen * 0.105 * uIntensity), half3(0.0), half3(1.0));\n"
            + "    return half4(rgb, 1.0);\n"
            + "}\n";

    private final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint fallbackBitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint fallbackVeilPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackRibbonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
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

    private static final int[] FALLBACK_GLASS_COLORS = {
            0x00000000,
            0x20000000,
            0x28BFD9FF,
            0x52FFFFFF,
            0x24E2D6FF,
            0x00000000
    };
    private static final float[] FALLBACK_GLASS_STOPS = {0f, 0.26f, 0.43f, 0.52f, 0.66f, 1f};

    /**
     * Draws the liquid-glass expressive cover transition between {@code oldBitmap} and
     * {@code newBitmap} inside {@code dstRect}.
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
        if (!ValueAnimator.areAnimatorsEnabled()) {
            fallbackBitmapPaint.setAlpha(255);
            canvas.drawBitmap(oldBitmap, null, dstRect, fallbackBitmapPaint);
            fallbackBitmapPaint.setAlpha(Math.round(255f * Math.min(1f, clamped * 2.4f)));
            canvas.drawBitmap(newBitmap, null, dstRect, fallbackBitmapPaint);
            fallbackBitmapPaint.setAlpha(255);
            return;
        }

        float spatialT = SPATIAL_CURVE.getInterpolation(clamped);
        float effectsT = EFFECTS_CURVE.getInterpolation(clamped);
        float dirSign = direction >= 0 ? 1f : -1f;
        float clampedIntensity = Math.max(0.4f, Math.min(1.15f, intensity));
        float clampedChromatic = Math.max(0f, Math.min(1.25f, chromaticScale));

        if (Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated()) {
            if (drawAgsl(
                    canvas, dstRect, oldBitmap, newBitmap,
                    spatialT, effectsT, dirSign, seed, clampedIntensity, clampedChromatic)) {
                return;
            }
        }
        drawCanvasFallback(
                canvas, dstRect, oldBitmap, newBitmap,
                spatialT, effectsT, dirSign, seed, clampedIntensity);
    }

    private boolean drawAgsl(
            Canvas canvas,
            RectF dstRect,
            Bitmap oldBitmap,
            Bitmap newBitmap,
            float spatialT,
            float effectsT,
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
                runtimeShader = new RuntimeShader(AGSL_EXPRESSIVE_LIQUID_GLASS);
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
            runtimeShader.setFloatUniform("uSpatial", spatialT);
            runtimeShader.setFloatUniform("uEffects", effectsT);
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
            float spatialT,
            float effectsT,
            float dirSign,
            float seed,
            float intensity
    ) {
        float w = dstRect.width();
        float h = dstRect.height();
        float cx = dstRect.centerX();
        float cy = dstRect.centerY();

        // 1. Outgoing cover clipped to dstRect with gentle recede shift, scale & dim veil
        canvas.save();
        canvas.clipRect(dstRect);
        float oldShiftX = dirSign * 0.065f * w * spatialT * intensity;
        float oldScale = 1f + 0.022f * spatialT * intensity;
        canvas.save();
        canvas.translate(oldShiftX, 0f);
        canvas.scale(oldScale, oldScale, cx, cy);
        fallbackBitmapPaint.setAlpha(255);
        canvas.drawBitmap(oldBitmap, null, dstRect, fallbackBitmapPaint);
        canvas.restore();

        int veilAlpha = Math.max(0, Math.min(255, Math.round(32f * effectsT * intensity)));
        if (veilAlpha > 0) {
            fallbackVeilPaint.setColor(Color.argb(veilAlpha, 0, 0, 0));
            canvas.drawRect(dstRect, fallbackVeilPaint);
        }

        // 2. Smooth 24-step diagonal S-curve reveal matching the AGSL liquid-glass frontier
        float baseSweep = -0.22f + 1.44f * spatialT;
        fallbackClipPath.reset();
        final int steps = 24;
        if (dirSign > 0f) {
            fallbackClipPath.moveTo(dstRect.left, dstRect.top);
            for (int i = 0; i <= steps; i++) {
                float ny = i / (float) steps;
                float slant = (ny - 0.5f) * 0.22f;
                float curve = 0.032f * (float) Math.sin(ny * 4.2f + seed + spatialT * 2.4f);
                float fx = dstRect.left + (baseSweep - slant + curve) * w;
                fallbackClipPath.lineTo(fx, dstRect.top + ny * h);
            }
            fallbackClipPath.lineTo(dstRect.left, dstRect.bottom);
        } else {
            fallbackClipPath.moveTo(dstRect.right, dstRect.top);
            for (int i = 0; i <= steps; i++) {
                float ny = i / (float) steps;
                float slant = (ny - 0.5f) * 0.22f;
                float curve = 0.032f * (float) Math.sin(ny * 4.2f + seed + spatialT * 2.4f);
                float fx = dstRect.right - (baseSweep - slant + curve) * w;
                fallbackClipPath.lineTo(fx, dstRect.top + ny * h);
            }
            fallbackClipPath.lineTo(dstRect.right, dstRect.bottom);
        }
        fallbackClipPath.close();

        // 3. Incoming cover gliding smoothly inside the curved diagonal reveal
        canvas.save();
        canvas.clipPath(fallbackClipPath);
        float newShiftX = -dirSign * 0.095f * w * (1f - spatialT) * intensity;
        float newScale = 1f + 0.032f * (1f - spatialT) * intensity;
        canvas.translate(newShiftX, 0f);
        canvas.scale(newScale, newScale, cx, cy);
        fallbackBitmapPaint.setAlpha(255);
        canvas.drawBitmap(newBitmap, null, dstRect, fallbackBitmapPaint);
        canvas.restore();

        // 4. Translucent optical glass sheen & soft prism ribbon along the diagonal crest
        float env = (float) Math.sin(Math.PI * spatialT);
        if (env > 0.02f) {
            float centerX = dirSign > 0f
                    ? dstRect.left + baseSweep * w
                    : dstRect.right - baseSweep * w;
            float bandHalfW = Math.max(8f, w * 0.14f);
            float slantPx = h * 0.11f;
            float x0 = centerX + dirSign * bandHalfW - slantPx;
            float x1 = centerX - dirSign * bandHalfW + slantPx;
            fallbackRibbonPaint.setShader(new LinearGradient(
                    x0, dstRect.top,
                    x1, dstRect.bottom,
                    FALLBACK_GLASS_COLORS,
                    FALLBACK_GLASS_STOPS,
                    Shader.TileMode.CLAMP));
            fallbackRibbonPaint.setAlpha(Math.round(215f * env * Math.min(1.1f, intensity)));
            canvas.drawRect(dstRect, fallbackRibbonPaint);
        }

        canvas.restore();
    }
}
