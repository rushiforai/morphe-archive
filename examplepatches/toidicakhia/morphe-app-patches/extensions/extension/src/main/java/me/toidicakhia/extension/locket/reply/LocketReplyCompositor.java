/*
 * Copyright (C) 2026 toidicakhia
 * This file is part of morphe-app-patches; GPL-3.0-only.
 */
package me.toidicakhia.extension.locket.reply;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** Draws an adjustable original reference without changing immutable reference or new-photo bitmaps. */
final class LocketReplyCompositor {
    private LocketReplyCompositor() {}

    static void draw(Canvas canvas, int width, int height, Bitmap reference, Bitmap newPhoto,
            LocketReplyReference state, boolean flattenReference) {
        if (canvas == null || width <= 0 || height <= 0) {
            return;
        }
        canvas.drawColor(Color.BLACK);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        if (usable(newPhoto)) {
            drawFitted(canvas, newPhoto, width, height, paint);
        }
        if (usable(reference)) {
            LocketReplyReference value = LocketReplyReference.sanitize(state);
            // Before capture show the original at full opacity. After capture the reference is an
            // adjustable overlay, not a replacement for the newly chosen/captured photo.
            float alpha = newPhoto == null ? 1f : value.opacity;
            // Preview and explicit composite export both retain visibility/opacity choices.
            // NEW_PHOTO export bypasses this draw path entirely.
            if (value.visible) {
                paint.setAlpha(Math.round(alpha * 255f));
                drawTransformed(canvas, reference, width, height, value, paint);
            }
        }
    }

    private static void drawFitted(Canvas canvas, Bitmap source, int width, int height, Paint paint) {
        float fit = LocketReplyReference.fitScale(source.getWidth(), source.getHeight(), width, height);
        if (fit <= 0f) {
            return;
        }
        float left = (width - source.getWidth() * fit) * 0.5f;
        float top = (height - source.getHeight() * fit) * 0.5f;
        RectF destination = new RectF(left, top, left + source.getWidth() * fit, top + source.getHeight() * fit);
        canvas.drawBitmap(source, null, destination, paint);
    }

    private static void drawTransformed(Canvas canvas, Bitmap source, int width, int height,
            LocketReplyReference reference, Paint paint) {
        LocketReplyReference.Mapping mapping = LocketReplyReference.mapping(source.getWidth(), source.getHeight(),
                width, height, reference);
        Matrix matrix = new Matrix();
        matrix.setValues(androidMatrixValues(mapping.matrix));
        canvas.drawBitmap(source, matrix, paint);
    }

    /** Converts the six affine coefficients into Android's required nine-element matrix. */
    static float[] androidMatrixValues(LocketReplyReference.Matrix2D mapping) {
        float[] coefficients = mapping.values();
        float[] result = new float[9];
        System.arraycopy(coefficients, 0, result, 0, Math.min(coefficients.length, 8));
        result[8] = 1f;
        return result;
    }

    static byte[] exportJpeg(Bitmap reference, Bitmap newPhoto, LocketReplyReference state,
            LocketReplyReference.ExportMode mode) throws IOException {
        if (!usable(newPhoto)) {
            throw new IOException("Choose a new photo before sharing");
        }
        if (mode == LocketReplyReference.ExportMode.NEW_PHOTO_WITH_REFERENCE && !usable(reference)) {
            throw new IOException("Composite requires the selected original");
        }
        if (state == null) {
            state = new LocketReplyReference();
        }
        Bitmap output = null;
        try {
            int width = Math.min(newPhoto.getWidth(), LocketReplyReference.MAX_DECODED_EDGE);
            int height = Math.max(1, Math.round(newPhoto.getHeight() * ((float) width / newPhoto.getWidth())));
            if ((long) width * (long) height > LocketReplyImageStore.MAX_OUTPUT_PIXELS) {
                throw new IOException("Photo dimensions are too large");
            }
            output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(output);
            if (mode == LocketReplyReference.ExportMode.NEW_PHOTO_WITH_REFERENCE) {
                draw(canvas, width, height, reference, newPhoto, state, true);
            } else {
                Paint fit = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
                canvas.drawBitmap(newPhoto, null, new RectF(0f, 0f, width, height), fit);
            }
            try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                if (!output.compress(Bitmap.CompressFormat.JPEG, 92, bytes)) {
                    throw new IOException("Cannot encode new photo");
                }
                return bytes.toByteArray();
            }
        } catch (OutOfMemoryError exhausted) {
            throw new IOException("Not enough memory to export photo", exhausted);
        } finally {
            LocketReplyImageStore.recycleOwned(output);
        }
    }

    private static boolean usable(Bitmap bitmap) {
        return bitmap != null && !bitmap.isRecycled();
    }
}
