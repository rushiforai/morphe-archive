/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/**
 * The loading look of anything waiting for its picture: a faint shape in the text's colour with a slow
 * highlight passing across it. Every shimmer shares one clock, so those on screen move together.
 */
public final class Shimmer extends Drawable {
    private static final long CYCLE_MS = 1600;
    private static final int FILL_ALPHA = 0x14;
    private static final int BAND_ALPHA = 0x12;
    // Draws run on the main thread only.
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BAND = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Matrix POSITION = new Matrix();
    private static final Path SHAPE = new Path();
    private static int bandColor;
    private static int bandWidth;

    private final int color;
    private final float radius;
    private final boolean oval;

    private Shimmer(int color, float radius, boolean oval) {
        this.color = color & 0x00FFFFFF;
        this.radius = radius;
        this.oval = oval;
    }

    /** A round shimmer in [color], for a picture such as an avatar. */
    public static Shimmer oval(int color) {
        return new Shimmer(color, 0, true);
    }

    /** A shimmer with [radius] corners in [color]. */
    public static Shimmer rounded(int color, float radius) {
        return new Shimmer(color, radius, false);
    }

    /**
     * Draws a shimmer of [width] by [height] at [left], [top], round when [oval], else with [radius]
     * corners. The caller redraws it on the next frame for the highlight to move.
     */
    public static void draw(Canvas canvas, int color, int left, int top, int width, int height, float radius, boolean oval) {
        if (width <= 0 || height <= 0) return;
        color &= 0x00FFFFFF;
        canvas.save();
        canvas.translate(left, top);
        SHAPE.rewind();
        if (oval) SHAPE.addOval(0, 0, width, height, Path.Direction.CW);
        else SHAPE.addRoundRect(0, 0, width, height, radius, radius, Path.Direction.CW);
        canvas.clipPath(SHAPE);
        FILL.setColor(FILL_ALPHA << 24 | color);
        canvas.drawRect(0, 0, width, height, FILL);
        moveBand(color, width);
        canvas.drawRect(0, 0, width, height, BAND);
        canvas.restore();
    }

    /** Draws a single shimmer across all of [shapes], which span [width], at an [opacity] from 0 to 1. */
    static void draw(Canvas canvas, int color, Path shapes, int width, float opacity) {
        color &= 0x00FFFFFF;
        FILL.setColor(Math.round(FILL_ALPHA * opacity) << 24 | color);
        canvas.drawPath(shapes, FILL);
        moveBand(color, width);
        BAND.setAlpha(Math.round(0xFF * opacity));
        canvas.drawPath(shapes, BAND);
        BAND.setAlpha(0xFF);
    }

    private static void moveBand(int color, int width) {
        int band = Math.max(1, width / 2);
        if (BAND.getShader() == null || bandColor != color || bandWidth != band) {
            BAND.setShader(new LinearGradient(0, 0, band, 0,
                    new int[]{color, BAND_ALPHA << 24 | color, color}, null, Shader.TileMode.CLAMP));
            bandColor = color;
            bandWidth = band;
        }
        float progress = SystemClock.uptimeMillis() % CYCLE_MS / (float) CYCLE_MS;
        POSITION.setTranslate(-band + progress * (width + band), 0);
        BAND.getShader().setLocalMatrix(POSITION);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        draw(canvas, color, bounds.left, bounds.top, bounds.width(), bounds.height(), radius, oval);
        // Keeps moving while shown. A view that drops it stops asking.
        invalidateSelf();
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @SuppressWarnings("deprecation") // Abstract in Drawable, so it must be implemented.
    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
