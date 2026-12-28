package app.mapsvoice.extension.maps.byd;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.style.ReplacementSpan;

/**
 * An upright battery in the text's own colour and size, filled up to [level], beside its percentage as {@link FuelIcon} is
 * beside the fuel's (owner, 2026-12-27: the battery first, and its icon next to its number). Covers [FALLBACK], which shows
 * instead where the text loses its spans.
 */
final class BatteryGlyph extends ReplacementSpan {
    static final String FALLBACK = "\uD83D\uDD0B\uFE0E";
    private final float level;
    private final RectF box = new RectF();

    BatteryGlyph(int percent) {
        level = Math.max(0, Math.min(100, percent)) / 100f;
    }

    /** The battery's height: about that of the digits, a little more; it is a bit more than half as wide. */
    private static float height(Paint paint) {
        return paint.getTextSize() * 0.86f;
    }

    @Override
    public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        return Math.round(height(paint) * 0.56f);
    }

    @Override
    public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
        float h = height(paint), w = h * 0.56f, cap = h * 0.1f, round = w * 0.16f;
        float t = y - paint.getTextSize() * 0.36f - h / 2f;   // centred on the digits
        int alpha = paint.getAlpha();
        Paint.Style style = paint.getStyle();
        paint.setStyle(Paint.Style.FILL);
        // Empty part pale, full part solid; the cap belongs to the pale part until the battery is full.
        paint.setAlpha(Math.round(alpha * 0.35f));
        box.set(x + w * 0.28f, t, x + w * 0.72f, t + cap);
        canvas.drawRect(box, paint);
        box.set(x, t + cap, x + w, t + h);
        canvas.drawRoundRect(box, round, round, paint);
        paint.setAlpha(alpha);
        if (level > 0) {
            canvas.save();
            canvas.clipRect(x, t + h - Math.max(h * 0.08f, (h - cap) * level), x + w, t + h);
            canvas.drawRoundRect(box, round, round, paint);
            canvas.restore();
        }
        paint.setStyle(style);
    }
}
