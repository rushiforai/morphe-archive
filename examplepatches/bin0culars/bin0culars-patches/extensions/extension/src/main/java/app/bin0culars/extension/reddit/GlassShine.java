package app.bin0culars.extension.reddit;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.util.Random;

final class GlassShine {

    private static final int GRAIN_SIZE = 64;
    private static final long GRAIN_SEED = 0x6C617373L;
    private static final float[] RIM_POSITIONS = {0f, 0.5f, 1f};

    private static final Object DRAW_LOCK = new Object();
    private static final Path CLIP_PATH = new Path();
    private static final Matrix SHADER_MATRIX = new Matrix();

    private static Bitmap grainBitmap;
    private static BitmapShader grainShader;
    private static Paint grainPaint;

    private static Paint topGlowPaint;
    private static LinearGradient topGlowShader;
    private static int cachedGlowColor;

    private static Paint bottomShadePaint;
    private static LinearGradient bottomShadeShader;
    private static int cachedShadeColor;

    private static Paint rimPaint;
    private static LinearGradient rimShader;
    private static int cachedRimStart;
    private static int cachedRimEnd;

    private GlassShine() {}

    static int shine() {
        try {
            return clampPercent(BinocularsMods.getInt("glass_navigation_shine"));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int grain() {
        try {
            return clampPercent(BinocularsMods.getInt("glass_navigation_grain"));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int clampPercent(int value) {
        return Math.max(0, Math.min(100, value));
    }

    static void drawFinish(Object scope, float left, float top, float w, float h, float radius) {
        drawFinish(GlassStyle.canvasFromScope(scope), left, top, w, h, radius);
    }

    static void drawFinish(Canvas canvas, float left, float top, float w, float h, float radius) {
        try {
            if (canvas == null || w <= 0f || h <= 0f) {
                return;
            }
            if (GlassBlur.recording != null && GlassBlur.blurActive()) {
                return;
            }
            int shineVal = shine();
            int grainVal = grain();
            if (grainVal > 0 || shineVal > 0) {
                drawClippedEffects(canvas, left, top, w, h, radius, shineVal, grainVal);
            }
            if (shineVal == 0) {
                if (GlassStyle.isClear()) {
                    GlassBlur.drawEdge(canvas, left, top, w, h, radius);
                } else {
                    GlassStyle.drawOutline(canvas, left, top, w, h, radius);
                }
            } else if (!GlassStyle.isClear()) {
                // Draw only the outer hairline outside the clip; the rim replaces the inner stroke.
                GlassStyle.drawHairline(canvas, left, top, w, h, radius);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void drawClippedEffects(
            Canvas canvas, float left, float top, float w, float h, float radius, int shineVal, int grainVal) {
        boolean dark = GlassNavPatch.glassIsDark();
        float density = GlassNavPatch.getDensity();
        synchronized (DRAW_LOCK) {
            CLIP_PATH.reset();
            CLIP_PATH.addRoundRect(left, top, left + w, top + h, radius, radius, Path.Direction.CW);
            canvas.save();
            try {
                canvas.clipPath(CLIP_PATH);
                if (grainVal > 0) {
                    drawGrain(canvas, left, top, w, h, radius, grainVal / 100f);
                }
                if (shineVal > 0) {
                    float s = shineVal / 100f;
                    drawInnerLight(canvas, left, top, w, h, s, dark);
                    drawRim(canvas, left, top, w, h, radius, s, dark, density);
                }
            } finally {
                canvas.restore();
            }
        }
    }

    private static void drawGrain(
            Canvas canvas, float left, float top, float w, float h, float radius, float g) {
        if (grainPaint == null) {
            int[] pixels = new int[GRAIN_SIZE * GRAIN_SIZE];
            Random rng = new Random(GRAIN_SEED);
            for (int i = 0; i < pixels.length; i++) {
                pixels[i] = rng.nextBoolean() ? 0xFFFFFFFF : 0xFF000000;
            }
            grainBitmap = Bitmap.createBitmap(pixels, GRAIN_SIZE, GRAIN_SIZE, Bitmap.Config.ARGB_8888);
            grainShader = new BitmapShader(grainBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
            grainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            grainPaint.setStyle(Paint.Style.FILL);
            grainPaint.setShader(grainShader);
        }
        grainPaint.setAlpha(Math.round(0.06f * g * 255f));
        canvas.drawRoundRect(left, top, left + w, top + h, radius, radius, grainPaint);
    }

    private static void drawInnerLight(
            Canvas canvas, float left, float top, float w, float h, float s, boolean dark) {
        SHADER_MATRIX.reset();
        SHADER_MATRIX.setScale(w, h);
        SHADER_MATRIX.postTranslate(left, top);

        int topAlpha = Math.round((dark ? 0.10f : 0.22f) * s * 255f);
        int topColor = (topAlpha << 24) | 0xFFFFFF;
        if (topGlowPaint == null) {
            topGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            topGlowPaint.setStyle(Paint.Style.FILL);
        }
        if (topGlowShader == null || cachedGlowColor != topColor) {
            topGlowShader = new LinearGradient(0f, 0f, 0f, 0.5f, topColor, 0x00FFFFFF, Shader.TileMode.CLAMP);
            topGlowPaint.setShader(topGlowShader);
            cachedGlowColor = topColor;
        }
        topGlowShader.setLocalMatrix(SHADER_MATRIX);
        canvas.drawRect(left, top, left + w, top + h, topGlowPaint);

        int bottomAlpha = Math.round((dark ? 0.18f : 0.08f) * s * 255f);
        int bottomColor = bottomAlpha << 24;
        if (bottomShadePaint == null) {
            bottomShadePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bottomShadePaint.setStyle(Paint.Style.FILL);
        }
        if (bottomShadeShader == null || cachedShadeColor != bottomColor) {
            bottomShadeShader = new LinearGradient(
                    0f, 0.6f, 0f, 1f, 0x00000000, bottomColor, Shader.TileMode.CLAMP);
            bottomShadePaint.setShader(bottomShadeShader);
            cachedShadeColor = bottomColor;
        }
        bottomShadeShader.setLocalMatrix(SHADER_MATRIX);
        canvas.drawRect(left, top, left + w, top + h, bottomShadePaint);
    }

    private static void drawRim(
            Canvas canvas,
            float left,
            float top,
            float w,
            float h,
            float radius,
            float s,
            boolean dark,
            float density) {
        float strokeWidth = (1f + 0.5f * s) * density;
        if (rimPaint == null) {
            rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            rimPaint.setStyle(Paint.Style.STROKE);
        }
        rimPaint.setStrokeWidth(strokeWidth);

        int cStart = (Math.round((dark ? 0.55f : 0.85f) * s * 255f) << 24) | 0xFFFFFF;
        int cEnd = (Math.round((dark ? 0.25f : 0.40f) * s * 255f) << 24) | 0xFFFFFF;
        if (rimShader == null || cachedRimStart != cStart || cachedRimEnd != cEnd) {
            rimShader = new LinearGradient(
                    0f,
                    0f,
                    1f,
                    1f,
                    new int[] {cStart, 0x00FFFFFF, cEnd},
                    RIM_POSITIONS,
                    Shader.TileMode.CLAMP);
            rimPaint.setShader(rimShader);
            cachedRimStart = cStart;
            cachedRimEnd = cEnd;
        }
        SHADER_MATRIX.reset();
        SHADER_MATRIX.setScale(w, h);
        SHADER_MATRIX.postTranslate(left, top);
        rimShader.setLocalMatrix(SHADER_MATRIX);

        float halfStroke = strokeWidth / 2f;
        float rLeft = left + halfStroke;
        float rTop = top + halfStroke;
        float rRight = left + w - halfStroke;
        float rBottom = top + h - halfStroke;
        if (rRight > rLeft && rBottom > rTop) {
            float rRadius = Math.max(0f, radius - halfStroke);
            canvas.drawRoundRect(rLeft, rTop, rRight, rBottom, rRadius, rRadius, rimPaint);
        }
    }
}
