/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5907
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
/*
 * Modified for Heval's Morphe Patches on 2026-12-18 from MorpheApp/morphe-patches,
 * extensions/reddit/src/main/java/app/morphe/extension/reddit/patches/GlassNavigationBarShine.java:
 * package renamed; one instance per bar with its strengths set from the Navigation bar page (Shine
 * and Grain sliders) instead of static Reddit settings; drawn in the bar's own coordinates.
 */
package app.template.extension.truecaller.glass;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

import java.util.Random;

/**
 * Shine and grain of the glass bar: a glow inside the top, a shade inside the bottom, a rim of
 * light that is brightest at two opposite corners, and fine noise. Both are off by default.
 */
final class GlassSheen {

    /** Size of the repeated noise tile, in pixels. */
    private static final int GRAIN_SIZE = 64;

    /** Fixed seed, so the noise is the same every time. */
    private static final long GRAIN_SEED = 0x6C617373L;

    private static final float GRAIN_MAX_ALPHA = 0.06f;

    private static final float TOP_GLOW_ALPHA_DARK = 0.10f;

    private static final float TOP_GLOW_ALPHA_LIGHT = 0.22f;

    private static final float BOTTOM_SHADE_ALPHA_DARK = 0.18f;

    private static final float BOTTOM_SHADE_ALPHA_LIGHT = 0.08f;

    private static final float RIM_BASE_WIDTH_DP = 1f;

    private static final float RIM_EXTRA_WIDTH_DP = 0.5f;

    private static final float RIM_START_ALPHA_DARK = 0.55f;

    private static final float RIM_START_ALPHA_LIGHT = 0.85f;

    private static final float RIM_END_ALPHA_DARK = 0.25f;

    private static final float RIM_END_ALPHA_LIGHT = 0.40f;

    private static final float[] RIM_POSITIONS = { 0f, 0.5f, 1f };

    private static final int WHITE_RGB = 0xFFFFFF;

    private final float density;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint grainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path clipPath = new Path();

    private final Matrix shaderMatrix = new Matrix();

    private int shinePercent = -1;

    private int grainPercent = -1;

    private boolean dark;

    private Shader topGlow;

    private Shader bottomShade;

    private Shader rim;

    GlassSheen(float density) {
        this.density = density;
        this.rimPaint.setStyle(Paint.Style.STROKE);
    }

    /** Sets the strengths (0-100) and whether the glass is dark; 0 turns a part off. */
    void set(int shinePercent, int grainPercent, boolean dark) {
        final int shine = Math.max(0, Math.min(100, shinePercent));
        final int grain = Math.max(0, Math.min(100, grainPercent));
        if (shine != this.shinePercent || dark != this.dark) {
            this.shinePercent = shine;
            this.dark = dark;
            this.rimPaint.setStrokeWidth((RIM_BASE_WIDTH_DP + RIM_EXTRA_WIDTH_DP * shine / 100) * this.density);
            this.topGlow = verticalGradient(0, 0.5f, whiteWithAlpha(dark ? TOP_GLOW_ALPHA_DARK : TOP_GLOW_ALPHA_LIGHT),
                    0x00FFFFFF);
            this.bottomShade = verticalGradient(0.6f, 1, 0,
                    blackWithAlpha(dark ? BOTTOM_SHADE_ALPHA_DARK : BOTTOM_SHADE_ALPHA_LIGHT));
            this.rim = rimGradient(dark ? RIM_START_ALPHA_DARK : RIM_START_ALPHA_LIGHT,
                    dark ? RIM_END_ALPHA_DARK : RIM_END_ALPHA_LIGHT);
        }
        if (grain != this.grainPercent) {
            this.grainPercent = grain;
            if (grain > 0 && this.grainPaint.getShader() == null) {
                final int[] pixels = new int[GRAIN_SIZE * GRAIN_SIZE];
                final Random random = new Random(GRAIN_SEED);
                for (int i = 0; i < pixels.length; i++) {
                    pixels[i] = random.nextBoolean() ? 0xFFFFFFFF : 0xFF000000;
                }
                final Bitmap bitmap = Bitmap.createBitmap(pixels, GRAIN_SIZE, GRAIN_SIZE, Bitmap.Config.ARGB_8888);
                this.grainPaint.setShader(new BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
            }
            this.grainPaint.setAlpha(Math.round(GRAIN_MAX_ALPHA * grain / 100 * 255));
        }
    }

    boolean isOff() {
        return this.shinePercent <= 0 && this.grainPercent <= 0;
    }

    /** Draws the grain and the glow and shade inside the bar shape. */
    void drawSurface(Canvas canvas, float width, float height, float radius) {
        if (isOff() || width <= 0 || height <= 0) {
            return;
        }
        this.clipPath.rewind();
        this.clipPath.addRoundRect(0, 0, width, height, radius, radius, Path.Direction.CW);
        final int saveCount = canvas.save();
        canvas.clipPath(this.clipPath);
        if (this.grainPercent > 0) {
            canvas.drawRect(0, 0, width, height, this.grainPaint);
        }
        if (this.shinePercent > 0) {
            fillGradient(canvas, this.topGlow, width, height);
            fillGradient(canvas, this.bottomShade, width, height);
        }
        canvas.restoreToCount(saveCount);
    }

    /** Draws the rim of light inside the edge of the bar shape. */
    void drawRim(Canvas canvas, float width, float height, float radius) {
        final float inset = this.rimPaint.getStrokeWidth() / 2;
        if (this.shinePercent <= 0 || width <= 2 * inset || height <= 2 * inset) {
            return;
        }
        setGradient(this.rimPaint, this.rim, width, height);
        final float rimRadius = Math.max(0, radius - inset);
        canvas.drawRoundRect(inset, inset, width - inset, height - inset, rimRadius, rimRadius, this.rimPaint);
    }

    /** @param alpha Alpha at a shine of 100%. */
    private int whiteWithAlpha(float alpha) {
        return (Math.round(alpha * this.shinePercent / 100 * 255) << 24) | WHITE_RGB;
    }

    /** @param alpha Alpha at a shine of 100%. */
    private int blackWithAlpha(float alpha) {
        return Math.round(alpha * this.shinePercent / 100 * 255) << 24;
    }

    private static Shader verticalGradient(float startY, float endY, int startColor, int endColor) {
        return new LinearGradient(0, startY, 0, endY, startColor, endColor, Shader.TileMode.CLAMP);
    }

    /** Diagonal from the top left to the bottom right, with no light in the middle. */
    private Shader rimGradient(float startAlpha, float endAlpha) {
        return new LinearGradient(0, 0, 1, 1, new int[] { whiteWithAlpha(startAlpha), 0x00FFFFFF,
                whiteWithAlpha(endAlpha) }, RIM_POSITIONS, Shader.TileMode.CLAMP);
    }

    private void fillGradient(Canvas canvas, Shader shader, float width, float height) {
        setGradient(this.fillPaint, shader, width, height);
        canvas.drawRect(0, 0, width, height, this.fillPaint);
    }

    /** Sets a unit square gradient to a paint, scaled to the bar. */
    private void setGradient(Paint paint, Shader shader, float width, float height) {
        this.shaderMatrix.setScale(width, height);
        shader.setLocalMatrix(this.shaderMatrix);
        paint.setShader(shader);
    }

}
