/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import java.io.IOException;
import java.io.InterruptedIOException;

/** Offline composition using the picker order and a single decoded source at a time. */
final class LocketFilmStrip {
    static final int WIDTH = 1080;
    private static final int FRAME_HEIGHT = 450;
    private static final int FRAME_STEP = 480;
    private static final int TOP = 40;

    interface Images { Bitmap load(int index) throws IOException; }

    private LocketFilmStrip() { }

    static boolean validCount(int count) { return count >= 2 && count <= 4; }

    static int height(int count) {
        if (!validCount(count)) throw new IllegalArgumentException("Expected 2 to 4 photos");
        return TOP * 2 + (count - 1) * FRAME_STEP + FRAME_HEIGHT;
    }

    static Bitmap render(int count, Images images) throws IOException {
        int height = height(count);
        Bitmap result = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888);
        boolean completed = false;
        try {
            Canvas canvas = new Canvas(result);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            canvas.drawColor(0xff24211d);
            paint.setColor(0xffeee3cb);
            for (int y = TOP; y + 22 <= height - TOP; y += 58) {
                canvas.drawRoundRect(32, y, 66, y + 22, 4, 4, paint);
                canvas.drawRoundRect(WIDTH - 66, y, WIDTH - 32, y + 22, 4, 4, paint);
            }
            paint.setColor(0xff0f0e0c);
            for (int i = 0; i < count; i++) {
                if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
                int y = TOP + i * FRAME_STEP;
                RectF frame = new RectF(96, y, WIDTH - 96, y + FRAME_HEIGHT);
                canvas.drawRect(frame, paint);
                Bitmap photo = images.load(i);
                try {
                    LocketStudioEffects.fit(canvas, photo, frame);
                } finally {
                    photo.recycle();
                }
            }
            completed = true;
            return result;
        } finally {
            if (!completed) result.recycle();
        }
    }
}
