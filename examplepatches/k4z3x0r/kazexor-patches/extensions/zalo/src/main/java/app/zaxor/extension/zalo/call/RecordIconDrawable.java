/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/**
 * Record glyph: a ring with a centre dot; the dot is red while recording. While a video recording is
 * paused (call screen not full screen) the ring turns yellow with pause bars instead of the dot.
 */
final class RecordIconDrawable extends Drawable {
    static final int PAUSED_COLOR = 0xFFFFC107;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean active;
    private boolean paused;

    void setState(boolean recording, boolean pausedNow) {
        boolean pausedState = recording && pausedNow;
        if (active != recording || paused != pausedState) {
            active = recording;
            paused = pausedState;
            invalidateSelf();
        }
    }

    @Override public void draw(Canvas canvas) {
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        float unit = Math.min(getBounds().width(), getBounds().height()) / 24f;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.8f * unit);
        paint.setColor(paused ? PAUSED_COLOR : active ? 0xFFFF3B30 : 0xFFFFFFFF);
        canvas.drawCircle(cx, cy, 9 * unit, paint);
        paint.setStyle(Paint.Style.FILL);
        if (paused) {
            float barWidth = 2.2f * unit;
            float half = 4.5f * unit;
            float gap = 1.4f * unit;
            canvas.drawRoundRect(cx - gap - barWidth, cy - half, cx - gap, cy + half, unit, unit, paint);
            canvas.drawRoundRect(cx + gap, cy - half, cx + gap + barWidth, cy + half, unit, unit, paint);
        } else {
            canvas.drawCircle(cx, cy, 5 * unit, paint);
        }
    }

    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
