/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.graphics.*;
import java.io.InterruptedIOException;
import java.util.Random;

/** Local edits. Sources are never recycled or modified here. */
final class LocketStudioEffects {
    private LocketStudioEffects() {}

    enum Frame { STORY, PRINT, BLUR }
    enum Effect { GRAIN, VIGNETTE, GLOW, LEAK, RING }

    /** Text is laid out in source pixels for both the scaled preview and the exported copy. */
    static final class Caption {
        private final android.text.StaticLayout layout;
        private final RectF bounds;
        private final boolean glass;

        private Caption(android.text.StaticLayout layout, RectF bounds, boolean glass) {
            this.layout = layout;
            this.bounds = bounds;
            this.glass = glass;
        }

        static Caption compose(Bitmap source, String input, boolean glass) {
            String text = input.trim();
            int w = source == null ? 1080 : source.getWidth();
            int h = source == null ? 1920 : source.getHeight();
            int side = Math.min(w, h);
            if (side < 64 || text.isEmpty() || text.length() > 160) return null;
            android.text.TextPaint paint = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setColor(Color.WHITE);
            int maxWidth = (int) (w * .80f);
            for (int step = 6; step >= 3; --step) {
                float size = Math.max(7f, side * step / 100f);
                paint.setTextSize(size);
                int width = Math.min(maxWidth, (int) Math.ceil(android.text.Layout.getDesiredWidth(text, paint)) + 2);
                android.text.StaticLayout lines = android.text.StaticLayout.Builder.obtain(text, 0, text.length(), paint, width)
                        .setAlignment(android.text.Layout.Alignment.ALIGN_CENTER).setIncludePad(true).build();
                if (lines.getLineCount() > 4 || lines.getHeight() + size > h * .45f) continue;
                float bottom = source == null ? (h + lines.getHeight() + size * .65f) / 2f : h - side * .07f;
                float half = width / 2f + size * .65f;
                return new Caption(lines, new RectF(w / 2f - half, bottom - lines.getHeight() - size * .65f,
                        w / 2f + half, bottom), glass);
            }
            return null;
        }

        void draw(Canvas canvas) {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            float radius = Math.min(bounds.height() / 2f, layout.getPaint().getTextSize() * 1.2f);
            paint.setShader(new LinearGradient(bounds.left, bounds.top, glass ? bounds.left : bounds.right,
                    bounds.bottom, glass ? 0xb82b3442 : 0xff56268b, glass ? 0xdd0c1322 : 0xff07596b,
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(bounds, radius, radius, paint);
            if (glass) {
                paint.setShader(null);
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(0x99ffffff);
                paint.setStrokeWidth(Math.max(1f, layout.getPaint().getTextSize() * .04f));
                canvas.drawRoundRect(bounds, radius, radius, paint);
            }
            int save = canvas.save();
            canvas.translate(bounds.centerX() - layout.getWidth() / 2f, bounds.centerY() - layout.getHeight() / 2f);
            layout.draw(canvas);
            canvas.restoreToCount(save);
        }

        static void drawBackground(Canvas canvas, Bitmap source) {
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
            if (source != null) {
                canvas.drawBitmap(source, null, new Rect(0, 0, source.getWidth(), source.getHeight()), paint);
                return;
            }
            paint.setShader(new LinearGradient(0, 0, 1080, 1920, new int[]{0xff181b36, 0xff574066, 0xffc47768},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, 1080, 1920, paint);
        }

        Bitmap apply(Bitmap source) {
            Bitmap copy = source == null ? Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
                    : source.copy(Bitmap.Config.ARGB_8888, true);
            Canvas canvas = new Canvas(copy);
            if (source == null) drawBackground(canvas, null);
            draw(canvas);
            return copy;
        }
    }

    static void fit(Canvas canvas, Bitmap photo, RectF bounds) {
        RectF target = new RectF(0, 0, photo.getWidth(), photo.getHeight());
        Matrix matrix = new Matrix();
        matrix.setRectToRect(target, bounds, Matrix.ScaleToFit.CENTER);
        canvas.drawBitmap(photo, matrix, new Paint(Paint.FILTER_BITMAP_FLAG));
    }

    static Bitmap frame(Bitmap photo, Frame style) {
        int side = Math.max(photo.getWidth(), photo.getHeight());
        int height = style == Frame.STORY ? Math.max(16, side / 16 * 16) : side;
        int width = style == Frame.STORY ? height / 16 * 9 : side;
        Bitmap result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        RectF bounds = new RectF(0, 0, width, height);
        if (style == Frame.PRINT) {
            canvas.drawColor(0xfffffaf0);
            float edge = side * .055f;
            bounds.set(edge, edge, width - edge, height - edge * 3);
        } else {
            // A small low-pass backdrop keeps memory bounded even for panoramic input.
            Bitmap soft = Bitmap.createScaledBitmap(photo, Math.min(14, photo.getWidth()),
                    Math.min(14, photo.getHeight()), true);
            canvas.drawBitmap(soft, null, bounds, new Paint(Paint.FILTER_BITMAP_FLAG));
            canvas.drawColor(0x50000000);
        }
        fit(canvas, photo, bounds);
        return result;
    }

    static Bitmap overlay(Bitmap source, Bitmap layer, boolean inset) {
        Bitmap out = source.copy(Bitmap.Config.ARGB_8888, true);
        float w = out.getWidth(), h = out.getHeight();
        RectF box = inset ? new RectF(.62f*w, .04f*h, .96f*w, .38f*h)
                : new RectF(.25f*w, .25f*h, .75f*w, .75f*h);
        fit(new Canvas(out), layer, box);
        return out;
    }

    static Bitmap effect(Bitmap photo, Effect effect) throws InterruptedIOException {
        Bitmap out = photo.copy(Bitmap.Config.ARGB_8888, true);
        int w = out.getWidth(), h = out.getHeight();
        if (effect == Effect.GRAIN) {
            Random random = new Random();
            int[] row = new int[w];
            for (int y = 0; y < h; y++) {
                if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
                photo.getPixels(row, 0, w, 0, y, w, 1);
                for (int x = 0; x < w; x++) {
                    int c = row[x], delta = random.nextInt(19) - random.nextInt(19);
                    row[x] = Color.argb(Color.alpha(c), clamp(Color.red(c) + delta),
                            clamp(Color.green(c) + delta), clamp(Color.blue(c) + delta));
                }
                out.setPixels(row, 0, w, 0, y, w, 1);
            }
            return out;
        }
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (effect == Effect.RING) {
            float border = Math.max(1, Math.min(w, h) * .025f);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(border);
            paint.setShader(new LinearGradient(0, 0, w, h, 0xffff93c7, 0xff7be9ff, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(border, border, w - border, h - border, border * 3, border * 3, paint);
        } else {
            if (effect == Effect.LEAK) {
                paint.setShader(new RadialGradient(0, h * .75f, w * .68f,
                        0xa0ff7030, 0x00ff3020, Shader.TileMode.CLAMP));
            } else {
                int edge = effect == Effect.GLOW ? 0x80fff4da : 0x99000000;
                paint.setShader(new RadialGradient(w / 2f, h / 2f, (float) Math.hypot(w, h) / 2,
                        new int[]{0, 0, edge}, new float[]{0, .35f, 1}, Shader.TileMode.CLAMP));
            }
            canvas.drawPaint(paint);
        }
        return out;
    }

    /** Smooths small color differences inside a user-selected ellipse, preserving alpha and hard edges. */
    static Bitmap portrait(Bitmap photo, float centerX, float centerY, int strength) throws InterruptedIOException {
        if (strength <= 0 || Float.isNaN(centerX) || Float.isNaN(centerY)) return photo;
        Bitmap out = photo.copy(Bitmap.Config.ARGB_8888, true);
        int width = photo.getWidth(), height = photo.getHeight();
        float x = Math.max(0f, Math.min(1f, centerX)) * (width - 1);
        float y = Math.max(0f, Math.min(1f, centerY)) * (height - 1);
        float rx = Math.max(1f, Math.min(width * .36f, height * .34f));
        float ry = Math.max(1f, Math.min(height * .42f, rx * 1.28f));
        float mix = Math.min(100, strength) / 100f;
        int step = Math.max(1, Math.min(width, height) / 256);
        int left = Math.max(0, (int) (x - rx));
        int right = Math.min(width - 1, (int) Math.ceil(x + rx));
        int[][] rows = new int[3][width];
        int[] result = new int[right - left + 1];
        int top = Math.max(0, (int) (y - ry));
        int bottom = Math.min(height - 1, (int) Math.floor(y + ry));
        for (int row = top; row <= bottom; row++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            photo.getPixels(rows[0], 0, width, 0, Math.max(0, row - step), width, 1);
            photo.getPixels(rows[1], 0, width, 0, row, width, 1);
            photo.getPixels(rows[2], 0, width, 0, Math.min(height - 1, row + step), width, 1);
            float dy = (row - y) / ry;
            for (int col = left; col <= right; col++) {
                float dx = (col - x) / rx;
                float falloff = Math.max(0f, 1f - dx * dx - dy * dy);
                int pixel = rows[1][col];
                result[col - left] = falloff == 0f || Color.alpha(pixel) == 0 ? pixel
                        : softenPixel(rows, col, step, pixel, mix * falloff * falloff);
            }
            out.setPixels(result, 0, result.length, left, row, result.length, 1);
        }
        return out;
    }

    private static int softenPixel(int[][] rows, int x, int step, int center, float amount) {
        int red = Color.red(center), green = Color.green(center), blue = Color.blue(center);
        int sumR = 0, sumG = 0, sumB = 0, weightSum = 0;
        for (int[] row : rows) {
            for (int k = -1; k <= 1; k++) {
                int sample = row[Math.max(0, Math.min(row.length - 1, x + k * step))];
                if (Color.alpha(sample) != Color.alpha(center)) continue;
                int dr = Color.red(sample) - red, dg = Color.green(sample) - green, db = Color.blue(sample) - blue;
                int weight = Math.max(0, 48 - (Math.abs(dr) + Math.abs(dg) + Math.abs(db)));
                weightSum += weight;
                sumR += weight * dr;
                sumG += weight * dg;
                sumB += weight * db;
            }
        }
        // The center always supplies nonzero weight. Lift midtones while keeping black and white fixed.
        return Color.argb(Color.alpha(center), portraitChannel(red, sumR, weightSum, amount),
                portraitChannel(green, sumG, weightSum, amount), portraitChannel(blue, sumB, weightSum, amount));
    }

    private static int portraitChannel(int channel, int deviation, int total, float amount) {
        float glow = 12f * channel * (255 - channel) / (127f * 128f);
        return clamp(Math.round(channel + amount * (glow + .8f * deviation / total)));
    }

    static Bitmap fisheye(Bitmap photo, float centerX, float centerY, int strength) throws InterruptedIOException {
        if (strength <= 0) return photo;
        int width = photo.getWidth(), height = photo.getHeight();
        float cx = centerX * (width - 1), cy = centerY * (height - 1);
        float radius = Math.max(1f, Math.min(width, height) * .44f);
        float inverseRadiusSquared = 1f / (radius * radius);
        float curve = .7f * Math.min(100, strength) / 100f;
        int left = Math.max(0, (int) (cx - radius));
        int right = Math.min(width - 1, (int) Math.ceil(cx + radius));
        int top = Math.max(0, (int) (cy - radius));
        int bottom = Math.min(height - 1, (int) Math.ceil(cy + radius));
        int span = right - left + 1;
        int[] pixels = new int[span * (bottom - top + 1)];
        photo.getPixels(pixels, 0, span, left, top, span, bottom - top + 1);
        Bitmap out = photo.copy(Bitmap.Config.ARGB_8888, true);
        int[] row = new int[span];
        for (int y = top; y <= bottom; y++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            float dy = y - cy;
            for (int x = left; x <= right; x++) {
                float dx = x - cx;
                float t = 1f - (dx * dx + dy * dy) * inverseRadiusSquared;
                if (t <= 0f) {
                    row[x - left] = pixels[(y - top) * span + x - left];
                    continue;
                }
                // Inside the circle this magnifies the center, easing into unchanged edge pixels.
                float scale = 1f - curve * t * t;
                row[x - left] = bilinear(pixels, span, bottom - top + 1,
                        cx - left + dx * scale, cy - top + dy * scale);
            }
            out.setPixels(row, 0, span, left, y, span, 1);
        }
        return out;
    }

    private static int bilinear(int[] pixels, int width, int height, float x, float y) {
        int x0 = Math.max(0, Math.min(width - 1, (int) x));
        int y0 = Math.max(0, Math.min(height - 1, (int) y));
        int x1 = Math.min(width - 1, x0 + 1), y1 = Math.min(height - 1, y0 + 1);
        float u = Math.max(0, Math.min(1, x - x0)), v = Math.max(0, Math.min(1, y - y0));
        int a = pixels[y0 * width + x0], b = pixels[y0 * width + x1];
        int c = pixels[y1 * width + x0], d = pixels[y1 * width + x1];
        float wa = (1 - u) * (1 - v) * Color.alpha(a), wb = u * (1 - v) * Color.alpha(b);
        float wc = (1 - u) * v * Color.alpha(c), wd = u * v * Color.alpha(d);
        float total = wa + wb + wc + wd;
        int alpha = Math.round(total);
        if (alpha == 0) return Color.TRANSPARENT;
        return Color.argb(alpha, Math.round((Color.red(a) * wa + Color.red(b) * wb + Color.red(c) * wc + Color.red(d) * wd) / total),
                Math.round((Color.green(a) * wa + Color.green(b) * wb + Color.green(c) * wc + Color.green(d) * wd) / total),
                Math.round((Color.blue(a) * wa + Color.blue(b) * wb + Color.blue(c) * wc + Color.blue(d) * wd) / total));
    }

    static Bitmap backgroundBlur(Bitmap photo, float centerX, float centerY, int strength) throws InterruptedIOException {
        if (strength <= 0) return photo;
        int width = photo.getWidth(), height = photo.getHeight();
        int steps = Math.round(2f + 4f * Math.min(100, strength) / 100f);
        Bitmap soft = photo;
        // Repeated filtered reduction gives a smoother low-pass result than a single large resize.
        for (int i = 0; i < steps; i++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            soft = Bitmap.createScaledBitmap(soft, Math.max(1, soft.getWidth() / 2), Math.max(1, soft.getHeight() / 2), true);
        }
        Bitmap out = photo.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
        BitmapShader texture = new BitmapShader(soft, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix scale = new Matrix();
        scale.setScale((float) width / soft.getWidth(), (float) height / soft.getHeight());
        texture.setLocalMatrix(scale);
        float radius = Math.max(1f, Math.min(width, height) * .44f);
        int opacity = Math.round(255f * Math.min(100, strength) / 100f);
        RadialGradient mask = new RadialGradient(centerX * (width - 1), centerY * (height - 1), radius,
                new int[]{0, 0, opacity << 24}, new float[]{0f, .42f, 1f}, Shader.TileMode.CLAMP);
        paint.setShader(new ComposeShader(texture, mask, PorterDuff.Mode.DST_IN));
        canvas.drawRect(0, 0, width, height, paint);
        return out;
    }

    private static int clamp(int channel) { return Math.max(0, Math.min(255, channel)); }

    static void mosaic(Bitmap photo, float x, float y) {
        int unit = Math.max(2, Math.min(photo.getWidth(), photo.getHeight()) / 80);
        int left = (int) x / unit * unit, top = (int) y / unit * unit;
        Canvas canvas = new Canvas(photo);
        Paint paint = new Paint();
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC));
        for (int j = top - 3 * unit; j <= top + 3 * unit; j += unit) {
            if (j < 0 || j >= photo.getHeight()) continue;
            for (int i = left - 3 * unit; i <= left + 3 * unit; i += unit) {
                if (i < 0 || i >= photo.getWidth()) continue;
                paint.setColor(photo.getPixel(i, j));
                canvas.drawRect(i, j, i + unit, j + unit, paint);
            }
        }
    }
}
