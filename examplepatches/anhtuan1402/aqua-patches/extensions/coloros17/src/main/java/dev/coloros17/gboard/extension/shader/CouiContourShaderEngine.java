package dev.coloros17.gboard.extension.shader;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.util.Log;
import android.util.LruCache;

import androidx.annotation.RequiresApi;

/**
 * ColorOS 17 luminous contour and frosted glass shader engine.
 *
 * <p>Uses a hardware-accelerated AGSL {@link RuntimeShader} on API 33+ canvases (with an LRU-cached
 * software fallback pre-API 33) to render squircle/circular glass fills, feathered top/bottom
 * optical bevels, crisp edge hairlines, and dithered inward mist.
 */
public final class CouiContourShaderEngine {
    public static final int STYLE_KEY = 0;
    public static final int STYLE_CIRCLE = 1;
    public static final int STYLE_PANEL_TOP = 2;
    public static final int STYLE_ACTION = 3;
    public static final int STYLE_POPUP = 4;

    private static final LruCache<String, Bitmap> BITMAP_CACHE = new LruCache<>(64);
    private static final Object SHADER_LOCK = new Object();
    private static final Paint AGSL_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);

    private static volatile boolean shaderInitAttempted;
    private static volatile Object compiledContourShader; // RuntimeShader on API 33+

    private static final String TAG = "COUI17_AGSL";

    private static final String CONTOUR_AGSL = ""
            + "uniform float2 uSize;\n"
            + "uniform float uTopRadius;\n"
            + "uniform float uBottomRadius;\n"
            + "uniform float uCornerWeight;\n"
            + "uniform float4 uSurfaceColor;\n"
            + "uniform float uTopRimAlpha;\n"
            + "uniform float uBottomRimAlpha;\n"
            + "uniform float uTopRimWidth;\n"
            + "uniform float uBottomRimWidth;\n"
            + "uniform float uInnerGlowAlpha;\n"
            + "uniform float uInnerGlowDepth;\n"
            + "uniform float uSideMinFactor;\n"
            + "uniform float uTopOnly;\n"
            + "uniform float uActionSheen;\n"
            + "uniform float uIsCircle;\n"
            + "const float EPS = 1e-6;\n"
            + "float rand2(vec2 p) {\n"
            + "    return fract(sin(dot(p.yx, vec2(79.1214, 78.233))) * 43760.5453);\n"
            + "}\n"
            + "float softLight(float A, float B) {\n"
            + "    float l = B - (1.0 - 2.0 * A) * B * (1.0 - B);\n"
            + "    float h = B + (2.0 * A - 1.0) * (sqrt(max(B, 0.0)) - B);\n"
            + "    return mix(l, h, step(0.5, A));\n"
            + "}\n"
            + "float powFast(float x, float n) {\n"
            + "    x = max(x, 1e-8);\n"
            + "    return exp2(log2(x) * n);\n"
            + "}\n"
            + "float lpNorm(vec2 v, float n) {\n"
            + "    v = abs(v);\n"
            + "    float m = max(v.x, v.y);\n"
            + "    if (m < 1e-8) return 0.0;\n"
            + "    vec2 u = v / m;\n"
            + "    float s = powFast(u.x, n) + powFast(u.y, n);\n"
            + "    return m * exp2(log2(max(s, EPS)) / n);\n"
            + "}\n"
            + "float sdSquircle(vec2 p, vec2 halfSize, float r, float n) {\n"
            + "    float clampedR = clamp(r, 0.0, min(halfSize.x, halfSize.y));\n"
            + "    vec2 q = abs(p) - halfSize + vec2(clampedR);\n"
            + "    if (q.x > 0.0 && q.y > 0.0) {\n"
            + "        return lpNorm(q, max(n, 2.0)) - clampedR;\n"
            + "    }\n"
            + "    return max(q.x, q.y) - clampedR;\n"
            + "}\n"
            + "half4 main(float2 fragCoord) {\n"
            + "    float2 halfSize = max(uSize * 0.5, float2(1.0));\n"
            + "    // p.y < 0 is TOP, p.y > 0 is BOTTOM\n"
            + "    float2 p = fragCoord - halfSize;\n"
            + "    float radius = (p.y < 0.0) ? uTopRadius : uBottomRadius;\n"
            + "    float d = sdSquircle(p, halfSize, radius, uCornerWeight);\n"
            + "    // Smooth anti-aliased edge coverage\n"
            + "    float coverage = 1.0 - smoothstep(-1.10, 0.65, d);\n"
            + "    if (coverage <= 0.001) return half4(0.0);\n"
            + "    float3 baseRgb = uSurfaceColor.rgb;\n"
            + "    float baseAlpha = uSurfaceColor.a;\n"
            + "    // Pure accent color on colored Enter/Search (no vertical sheen wash)\n"
            + "    float ny = clamp(p.y / max(halfSize.y, 1.0), -1.0, 1.0);\n"
            + "    float nx = clamp(abs(p.x) / max(halfSize.x, 1.0), 0.0, 1.0);\n"
            + "    float yNorm = clamp(fragCoord.y / max(uSize.y, 1.0), 0.0, 1.0);\n"
            + "    float dirTop;\n"
            + "    float dirBot;\n"
            + "    if (uTopOnly > 0.5) {\n"
            + "        // Curved top panel contour rim that tapers into translucency toward the outer corners.\n"
            + "        float cornerSpan = max(uTopRadius * 1.18, 22.0);\n"
            + "        float verticalCurveFade = 1.0 - smoothstep(0.0, cornerSpan, fragCoord.y);\n"
            + "        float stripTailFade = 1.0 - smoothstep(0.42, 0.86, yNorm);\n"
            + "        float edgeTranslucency = mix(1.0, 0.34, smoothstep(0.64, 1.0, nx));\n"
            + "        dirTop = verticalCurveFade * stripTailFade * edgeTranslucency;\n"
            + "        dirBot = 0.0;\n"
            + "    } else if (uIsCircle > 0.5) {\n"
            + "        // Circular glass pills with top/bottom arcs and minimal horizontal side stroke.\n"
            + "        float2 nDir = normalize(p + float2(1e-5, 0.0));\n"
            + "        float topArc = smoothstep(-0.05, 0.96, dot(nDir, normalize(float2(-0.08, -0.997))));\n"
            + "        float botArc = smoothstep(-0.08, 0.96, dot(nDir, normalize(float2(0.08, 0.997))));\n"
            + "        dirTop = mix(uSideMinFactor, 1.0, topArc);\n"
            + "        dirBot = mix(uSideMinFactor, 1.0, botArc);\n"
            + "    } else {\n"
            + "        // Squircle keys and capsules with top/bottom bevels tapering along vertical sides.\n"
            + "        float topY = 1.0 - smoothstep(-0.84, 0.14, ny);\n"
            + "        float botY = smoothstep(-0.14, 0.84, ny);\n"
            + "        float midVertical = (1.0 - smoothstep(0.32, 0.94, abs(ny))) * smoothstep(0.62, 0.98, nx);\n"
            + "        float sideAtten = mix(1.0, uSideMinFactor, midVertical);\n"
            + "        dirTop = topY * sideAtten;\n"
            + "        dirBot = botY * sideAtten;\n"
            + "    }\n"
            + "    // Feathered optical bevel. SkSL requires smoothstep(low, high, x) with strictly low < high.\n"
            + "    float outerSoft = 1.0 - smoothstep(-2.45, 0.65, d);\n"
            + "    float topInward = smoothstep(-uTopRimWidth, -1.10, d);\n"
            + "    float topBevel = (powFast(clamp(topInward, 0.0, 1.0), 1.80) * 0.68 + topInward * 0.32) * outerSoft;\n"
            + "    float botInward = smoothstep(-uBottomRimWidth, -1.10, d);\n"
            + "    float botBevel = (powFast(clamp(botInward, 0.0, 1.0), 1.65) * 0.62 + botInward * 0.38) * outerSoft;\n"
            + "    // Subtle 1-2px optical edge hairline layered over the soft bevel.\n"
            + "    float crispEdge = (1.0 - smoothstep(-1.55, 0.35, d)) * smoothstep(-2.45, -0.50, d);\n"
            + "    float crispTopMul = (uActionSheen > 0.5) ? 2.55 : ((uTopOnly > 0.5) ? 0.88 : 0.72);\n"
            + "    float crispBotMul = (uActionSheen > 0.5) ? 1.05 : 0.62;\n"
            + "    float crispAlpha = crispEdge * (dirTop * uTopRimAlpha * crispTopMul + dirBot * uBottomRimAlpha * crispBotMul);\n"
            + "    float rimAlpha = clamp(topBevel * dirTop * uTopRimAlpha + botBevel * dirBot * uBottomRimAlpha + crispAlpha, 0.0, 0.88);\n"
            + "    // Deep, pillowy ColorOS 17 inward glass mist\n"
            + "    float glowBand = smoothstep(-uInnerGlowDepth, 0.0, d);\n"
            + "    float glowCurve = powFast(clamp(glowBand, 0.0, 1.0), 1.95) * 0.72 + glowBand * 0.28;\n"
            + "    float glowDir;\n"
            + "    if (uTopOnly > 0.5) {\n"
            + "        float edgeTranslucency = mix(1.0, 0.30, smoothstep(0.62, 1.0, nx));\n"
            + "        glowDir = (1.0 - smoothstep(0.02, 0.42, yNorm)) * edgeTranslucency;\n"
            + "    } else if (uIsCircle > 0.5) {\n"
            + "        glowDir = smoothstep(-0.30, 0.96, ny) * 0.96 + (1.0 - smoothstep(-0.96, 0.30, ny)) * 0.28;\n"
            + "    } else {\n"
            + "        glowDir = smoothstep(-0.22, 0.96, ny) * 0.92 + (1.0 - smoothstep(-0.96, 0.22, ny)) * 0.36;\n"
            + "    }\n"
            + "    float innerGlow = clamp(glowCurve * glowDir * uInnerGlowAlpha, 0.0, 0.40);\n"
            + "    // Subtle soft-light dither prevents 8-bit OLED gradient banding\n"
            + "    float n = clamp((rand2(fragCoord * 0.015) - 0.5) * 0.014 + 0.5, 0.0, 1.0);\n"
            + "    innerGlow = clamp(softLight(n, innerGlow), 0.0, 0.40);\n"
            + "    float lightAlpha = clamp(rimAlpha + innerGlow * (1.0 - rimAlpha), 0.0, 1.0);\n"
            + "    float3 premulBase = baseRgb * baseAlpha;\n"
            + "    float3 premulOut = premulBase * (1.0 - lightAlpha) + float3(1.0) * lightAlpha;\n"
            + "    float outAlpha = baseAlpha + lightAlpha * (1.0 - baseAlpha);\n"
            + "    return half4(premulOut * coverage, outAlpha * coverage);\n"
            + "}\n";

    private CouiContourShaderEngine() {
    }

    public static void clearCache() {
        BITMAP_CACHE.evictAll();
    }

    public static Bitmap getOrRenderCachedSurface(
            int width,
            int height,
            float topRadiusPx,
            float bottomRadiusPx,
            float density,
            int style,
            int fillArgb,
            float lineAlpha,
            float innerGlowAlpha,
            boolean dark,
            int shadowColor) {
        if (width <= 0 || height <= 0 || width > 2048 || height > 1200) {
            return null;
        }
        int qTopR = Math.round(topRadiusPx * 2f);
        int qBotR = Math.round(bottomRadiusPx * 2f);
        int qLine = Math.round(lineAlpha * 100f);
        int qGlow = Math.round(innerGlowAlpha * 100f);
        String key = width + "x" + height + ":" + qTopR + ":" + qBotR + ":" + style
                + ":" + fillArgb + ":" + qLine + ":" + qGlow + ":" + (dark ? 1 : 0) + ":" + shadowColor;

        Bitmap cached = BITMAP_CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }

        Bitmap bmp;
        try {
            bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        } catch (OutOfMemoryError oom) {
            BITMAP_CACHE.evictAll();
            return null;
        }

        Canvas canvas = new Canvas(bmp);
        drawSurfaceToCanvas(canvas, width, height, topRadiusPx, bottomRadiusPx, density,
                style, fillArgb, lineAlpha, innerGlowAlpha, dark, shadowColor);

        BITMAP_CACHE.put(key, bmp);
        return bmp;
    }

    /**
     * Draws directly via hardware-accelerated AGSL on API 33+ canvases (avoiding per-key bitmap
     * allocations), falling back to the LRU-cached software bitmap on older APIs or software canvases.
     */
    public static void drawHardwareOrCached(
            Canvas canvas,
            Paint bitmapPaint,
            int width,
            int height,
            float topRadiusPx,
            float bottomRadiusPx,
            float density,
            int style,
            int fillArgb,
            float lineAlpha,
            float innerGlowAlpha,
            boolean dark,
            int shadowColor) {
        if (width <= 0 || height <= 0) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && canvas.isHardwareAccelerated()) {
            drawSurfaceToCanvas(canvas, width, height, topRadiusPx, bottomRadiusPx, density,
                    style, fillArgb, lineAlpha, innerGlowAlpha, dark, shadowColor);
            return;
        }
        Bitmap cached = getOrRenderCachedSurface(
                width, height, topRadiusPx, bottomRadiusPx, density,
                style, fillArgb, lineAlpha, innerGlowAlpha, dark, shadowColor);
        if (cached != null) {
            canvas.drawBitmap(cached, 0f, 0f, bitmapPaint);
        } else {
            drawFallbackCanvas(canvas, width, height, topRadiusPx, bottomRadiusPx, density,
                    style, fillArgb, lineAlpha, innerGlowAlpha);
        }
    }

    public static void drawSurfaceToCanvas(
            Canvas canvas,
            int width,
            int height,
            float topRadiusPx,
            float bottomRadiusPx,
            float density,
            int style,
            int fillArgb,
            float lineAlpha,
            float innerGlowAlpha,
            boolean dark,
            int shadowColor) {
        float shadowPadBottom = 0f;
        if (!dark && shadowColor != 0 && Color.alpha(shadowColor) > 0
                && (style == STYLE_KEY || style == STYLE_CIRCLE || style == STYLE_POPUP)) {
            shadowPadBottom = Math.max(1f, density * 0.9f);
            Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            shadowPaint.setColor(shadowColor);
            float r = Math.min(topRadiusPx, Math.min(width, height) * 0.5f);
            RectF shadowRect = new RectF(1.2f * density, shadowPadBottom,
                    width - 1.2f * density, height);
            canvas.drawRoundRect(shadowRect, r, r, shadowPaint);
        }

        int drawH = Math.max(1, Math.round(height - shadowPadBottom));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && canvas.isHardwareAccelerated()
                && drawWithAgsl(canvas, width, drawH, topRadiusPx, bottomRadiusPx, density,
                style, fillArgb, lineAlpha, innerGlowAlpha)) {
            return;
        }
        drawFallbackCanvas(canvas, width, drawH, topRadiusPx, bottomRadiusPx, density,
                style, fillArgb, lineAlpha, innerGlowAlpha);
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static boolean drawWithAgsl(
            Canvas canvas,
            int width,
            int height,
            float topRadiusPx,
            float bottomRadiusPx,
            float density,
            int style,
            int fillArgb,
            float lineAlpha,
            float innerGlowAlpha) {
        RuntimeShader shader = obtainContourShader();
        if (shader == null) {
            return false;
        }
        try {
            synchronized (SHADER_LOCK) {
                float w = Math.max(1f, (float) width);
                float h = Math.max(1f, (float) height);
                float minHalf = Math.min(w, h) * 0.5f;
                float clampedTopR = Math.max(0f, Math.min(topRadiusPx, minHalf));
                float clampedBotR = Math.max(0f, Math.min(bottomRadiusPx, minHalf));
                boolean isCircle = style == STYLE_CIRCLE;
                boolean isPanel = style == STYLE_PANEL_TOP;
                boolean isPopup = style == STYLE_POPUP;

                // Always >= 4.0px so -uTopRimWidth / -uBottomRimWidth stays strictly < -1.10 in SkSL.
                float topRimW = isPanel
                        ? Math.max(4.0f, 2.0f * density)
                        : (isCircle ? Math.max(5.2f, 2.7f * density) : Math.max(5.0f, 2.6f * density));
                float botRimW = isPanel
                        ? 5.0f
                        : (isCircle ? Math.max(7.2f, 3.8f * density) : Math.max(6.8f, 3.5f * density));

                float topRimAlpha = clamp01(lineAlpha);
                float botRimAlpha = isPanel ? 0f : clamp01(lineAlpha * (style == STYLE_ACTION ? 0.65f : 1.12f));

                float innerDepth = isPanel
                        ? Math.min(h * 0.42f, 11f * density)
                        : (isPopup ? Math.min(minHalf * 0.85f, 14f * density)
                        : (isCircle ? Math.min(minHalf * 0.92f, 15f * density)
                        : Math.min(minHalf * 0.75f, 12f * density)));

                float sideMin = isCircle ? 0.07f : (isPopup ? 0.14f : 0.10f);
                boolean isFullPill = !isPanel && clampedTopR >= minHalf - 0.75f && clampedBotR >= minHalf - 0.75f;

                shader.setFloatUniform("uSize", w, h);
                shader.setFloatUniform("uTopRadius", clampedTopR);
                shader.setFloatUniform("uBottomRadius", clampedBotR);
                shader.setFloatUniform("uCornerWeight", (isCircle || isFullPill) ? 2.0f : 2.85f);
                shader.setFloatUniform("uSurfaceColor",
                        Color.red(fillArgb) / 255f,
                        Color.green(fillArgb) / 255f,
                        Color.blue(fillArgb) / 255f,
                        Color.alpha(fillArgb) / 255f);
                shader.setFloatUniform("uTopRimAlpha", topRimAlpha);
                shader.setFloatUniform("uBottomRimAlpha", botRimAlpha);
                shader.setFloatUniform("uTopRimWidth", topRimW);
                shader.setFloatUniform("uBottomRimWidth", botRimW);
                shader.setFloatUniform("uInnerGlowAlpha", clamp01(innerGlowAlpha));
                shader.setFloatUniform("uInnerGlowDepth", Math.max(4f, innerDepth));
                shader.setFloatUniform("uSideMinFactor", sideMin);
                shader.setFloatUniform("uTopOnly", isPanel ? 1f : 0f);
                shader.setFloatUniform("uActionSheen", style == STYLE_ACTION ? 1f : 0f);
                shader.setFloatUniform("uIsCircle", isCircle ? 1f : 0f);

                AGSL_PAINT.setShader(shader);
                canvas.drawRect(0f, 0f, width, height, AGSL_PAINT);
                return true;
            }
        } catch (Throwable err) {
            Log.e(TAG, "drawWithAgsl failed", err);
            return false;
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static RuntimeShader obtainContourShader() {
        if (shaderInitAttempted) {
            return (RuntimeShader) compiledContourShader;
        }
        synchronized (SHADER_LOCK) {
            if (!shaderInitAttempted) {
                try {
                    compiledContourShader = new RuntimeShader(CONTOUR_AGSL);
                } catch (Throwable err) {
                    Log.e(TAG, "CONTOUR_AGSL compile failed!", err);
                    compiledContourShader = null;
                } finally {
                    shaderInitAttempted = true;
                }
            }
            return (RuntimeShader) compiledContourShader;
        }
    }

    private static void drawFallbackCanvas(
            Canvas canvas,
            int width,
            int height,
            float topRadiusPx,
            float bottomRadiusPx,
            float density,
            int style,
            int fillArgb,
            float lineAlpha,
            float innerGlowAlpha) {
        Path path = buildRoundedPath(width, height, topRadiusPx, bottomRadiusPx);
        if (Color.alpha(fillArgb) > 0) {
            Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            fillPaint.setColor(fillArgb);
            canvas.drawPath(path, fillPaint);
        }
        if (lineAlpha > 0.01f) {
            float strokeW = Math.max(2.5f, density * 2.1f);
            Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(strokeW);
            int topColor = Color.argb(Math.round(clamp01(lineAlpha) * 255f), 255, 255, 255);
            int midColor = style == STYLE_PANEL_TOP
                    ? Color.TRANSPARENT
                    : Color.argb(Math.round(clamp01(lineAlpha * 0.12f) * 255f), 255, 255, 255);
            int botColor = style == STYLE_PANEL_TOP
                    ? Color.TRANSPARENT
                    : Color.argb(Math.round(clamp01(lineAlpha * 1.10f) * 255f), 255, 255, 255);
            strokePaint.setShader(new LinearGradient(
                    0f, 0f, 0f, height,
                    new int[]{topColor, midColor, botColor},
                    new float[]{0f, style == STYLE_PANEL_TOP ? 0.55f : 0.5f, 1f},
                    Shader.TileMode.CLAMP));
            int saved = canvas.save();
            canvas.clipPath(path);
            canvas.drawPath(path, strokePaint);
            canvas.restoreToCount(saved);
        }
        if (innerGlowAlpha > 0.01f) {
            Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            int glowCol = Color.argb(Math.round(clamp01(innerGlowAlpha) * 255f), 255, 255, 255);
            if (style == STYLE_PANEL_TOP) {
                glowPaint.setShader(new LinearGradient(
                        0f, 0f, 0f, Math.min(height * 0.55f, density * 14f),
                        glowCol, Color.TRANSPARENT, Shader.TileMode.CLAMP));
            } else {
                glowPaint.setShader(new LinearGradient(
                        0f, height, 0f, Math.max(0f, height - density * 14f),
                        glowCol, Color.TRANSPARENT, Shader.TileMode.CLAMP));
            }
            canvas.drawPath(path, glowPaint);
        }
    }

    public static Path buildRoundedPath(float width, float height, float topR, float botR) {
        Path path = new Path();
        float maxR = Math.min(width, height) * 0.5f;
        float tr = Math.max(0f, Math.min(topR, maxR));
        float br = Math.max(0f, Math.min(botR, maxR));
        float[] radii = new float[]{tr, tr, tr, tr, br, br, br, br};
        path.addRoundRect(new RectF(0f, 0f, width, height), radii, Path.Direction.CW);
        return path;
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
