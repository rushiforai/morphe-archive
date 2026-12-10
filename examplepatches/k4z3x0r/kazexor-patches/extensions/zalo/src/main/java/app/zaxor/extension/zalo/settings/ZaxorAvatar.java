/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import app.zaxor.extension.zalo.ui.ZaloUi;

/** Pure vector circular Zaxor badge drawn offline at any DPI with a crisp geometric Z crest. */
final class ZaxorAvatar {
    private ZaxorAvatar() { }

    /** A {@code sizeDp} circular Zaxor emblem with a thin border ring. */
    static Drawable drawable(Context context, int sizeDp, boolean darkMode) {
        return new Emblem(ZaloUi.px(context, sizeDp), ZaloUi.divider(context, darkMode),
            Math.max(1, ZaloUi.px(context, 1)));
    }

    private static final class Emblem extends Drawable {
        private final int size;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path zPath = new Path();

        Emblem(int size, int ringColor, int ringWidth) {
            this.size = size;
            glyph.setStyle(Paint.Style.STROKE);
            glyph.setColor(0xFFFFFFFF);
            glyph.setStrokeCap(Paint.Cap.ROUND);
            glyph.setStrokeJoin(Paint.Join.ROUND);
            ring.setStyle(Paint.Style.STROKE);
            ring.setColor(ringColor);
            ring.setStrokeWidth(ringWidth);
        }

        @Override protected void onBoundsChange(Rect bounds) {
            fill.setShader(new LinearGradient(
                bounds.left, bounds.top, bounds.right, bounds.bottom,
                new int[] { 0xFF0068FF, 0xFF4F46E5, 0xFF7C3AED },
                new float[] { 0f, 0.55f, 1f },
                Shader.TileMode.CLAMP));
            float w = bounds.width();
            float h = bounds.height();
            float side = Math.min(w, h);
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float half = side * 0.21f;
            glyph.setStrokeWidth(Math.max(2f, side * 0.115f));
            zPath.reset();
            zPath.moveTo(cx - half, cy - half);
            zPath.lineTo(cx + half, cy - half);
            zPath.lineTo(cx - half, cy + half);
            zPath.lineTo(cx + half, cy + half);
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float radius = Math.min(bounds.width(), bounds.height()) / 2f;
            canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(), radius, fill);
            canvas.drawPath(zPath, glyph);
            canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(),
                radius - ring.getStrokeWidth() / 2f, ring);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { fill.setAlpha(alpha); glyph.setAlpha(alpha); ring.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { fill.setColorFilter(filter); glyph.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
