/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Shader;

/** Styles the rendered bitmap sent to the widget without changing the host image or scheduling. */
final class LocketWidgetImageStyle {
    private static final String ROUND = "lk_kx_widget_round_pct";
    private static final String DIM = "lk_kx_widget_dim_pct";

    private LocketWidgetImageStyle() {}

    static int radiusPercent() { return clamp(LocketSettings.getInt(ROUND, 0), 25); }
    static int dimPercent() { return clamp(LocketSettings.getInt(DIM, 0), 75); }
    static void setRadiusPercent(int value) { LocketSettings.setInt(ROUND, clamp(value, 25)); }
    static void setDimPercent(int value) { LocketSettings.setInt(DIM, clamp(value, 75)); }

    private static int clamp(int value, int limit) { return Math.max(0, Math.min(value, limit)); }

    static Bitmap transform(Bitmap source, int hour) {
        return transform(source, hour, null);
    }

    static Bitmap transform(Bitmap source, int hour, Bitmap frame) {
        if (source == null || !LocketSettings.isActive(LocketPatchFeature.WIDGET_IMAGE_STYLE)
                || LocketSettings.isActive(LocketPatchFeature.WIDGET_PRIVACY)) return source;
        int radiusPct = radiusPercent();
        int dimPct = hour >= 22 || hour < 7 ? dimPercent() : 0;
        if (radiusPct == 0 && dimPct == 0 && frame == null) return source;
        try {
            int width = source.getWidth(), height = source.getHeight();
            if (source.isRecycled() || (long) width * height > 2_097_152L
                    || (android.os.Build.VERSION.SDK_INT >= 26 && source.getConfig() == Bitmap.Config.HARDWARE)) return source;
            Bitmap output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            output.setDensity(source.getDensity());
            Canvas canvas = new Canvas(output);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setShader(new BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            if (dimPct != 0) {
                float scale = 1f - dimPct / 100f;
                ColorMatrix color = new ColorMatrix();
                color.setScale(scale, scale, scale, 1f);
                paint.setColorFilter(new ColorMatrixColorFilter(color));
            }
            float radius = Math.min(width, height) * radiusPct / 100f;
            canvas.drawRoundRect(0, 0, width, height, radius, radius, paint);
            if (frame != null) {
                int save = canvas.save();
                android.graphics.Path clip = new android.graphics.Path();
                clip.addRoundRect(0, 0, width, height, radius, radius, android.graphics.Path.Direction.CW);
                canvas.clipPath(clip);
                android.graphics.Matrix transform = new android.graphics.Matrix();
                transform.setRectToRect(new android.graphics.RectF(0, 0, frame.getWidth(), frame.getHeight()),
                        new android.graphics.RectF(0, 0, width, height), android.graphics.Matrix.ScaleToFit.CENTER);
                paint.setShader(null);
                paint.setFilterBitmap(true);
                canvas.drawBitmap(frame, transform, paint);
                canvas.restoreToCount(save);
            }
            android.util.Log.d("LocketWidget", "Widget image styling applied");
            return output;
        } catch (RuntimeException | OutOfMemoryError unavailable) {
            return source;
        }
    }
}
