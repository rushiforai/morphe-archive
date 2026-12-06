/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.style.ReplacementSpan;

/**
 * A count drawn inside a filled circle, which widens into a capsule for longer counts so the
 * digits never spill out of it.
 */
final class CountBadge extends ReplacementSpan {
    private static final float TEXT_SCALE = 0.75f;
    private static final float PADDING_EM = 0.35f;

    private final int fill;
    private final int text;

    CountBadge(int fill, int text) {
        this.fill = fill;
        this.text = text;
    }

    @Override
    public int getSize(Paint paint, CharSequence label, int start, int end, Paint.FontMetricsInt metrics) {
        return Math.round(width(paint, label, start, end));
    }

    @Override
    public void draw(Canvas canvas, CharSequence label, int start, int end, float x, int top, int y,
                     int bottom, Paint paint) {
        float diameter = diameter(paint);
        float width = width(paint, label, start, end);
        // Level with the label's text rather than the line box, which includes font padding.
        Paint.FontMetrics line = paint.getFontMetrics();
        float centre = y + (line.ascent + line.descent) / 2f;
        RectF shape = new RectF(x, centre - diameter / 2, x + width, centre + diameter / 2);
        int color = paint.getColor();
        float size = paint.getTextSize();
        paint.setColor(fill);
        canvas.drawRoundRect(shape, diameter / 2, diameter / 2, paint);
        paint.setColor(text);
        paint.setTextSize(size * TEXT_SCALE);
        // Across, the digits' advance is centred, as Material badges do: a "1" outline is mostly its
        // flag, so centring the outline pushes the stem right. Down, the drawn outline is centred,
        // as font metrics leave room for descenders digits lack.
        android.graphics.Rect glyphs = new android.graphics.Rect();
        paint.getTextBounds(label.toString(), start, end, glyphs);
        float advance = paint.measureText(label, start, end);
        canvas.drawText(label, start, end, x + (width - advance) / 2f,
                centre - (glyphs.top + glyphs.bottom) / 2f, paint);
        paint.setTextSize(size);
        paint.setColor(color);
    }

    private static float diameter(Paint paint) {
        return paint.getTextSize() * 1.25f;
    }

    private static float width(Paint paint, CharSequence label, int start, int end) {
        float size = paint.getTextSize();
        paint.setTextSize(size * TEXT_SCALE);
        float digits = paint.measureText(label, start, end);
        paint.setTextSize(size);
        return Math.max(diameter(paint), digits + 2 * PADDING_EM * size);
    }
}
