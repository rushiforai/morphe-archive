package app.southstar21.extension.youtubemusic.logo;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/**
 * YouTube Music's logo with parts of its own: the round play mark in any color, and a name in YouTube
 * Music's font next to it. Either can be left out; without both it keeps its room, and shows nothing.
 */
public final class LogoDrawable extends Drawable {
    /** The mark's parts against its diameter, as in YouTube Music's own. */
    private static final float RING_RADIUS = 0.294f, RING_WIDTH = 0.037f, GAP = 0.09f, TEXT_SIZE = 0.86f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path play = new Path();
    private final int color;
    private final String name;
    private final boolean mark;
    private final float size;
    private final float textWidth;

    /**
     * @param color     the mark's color
     * @param nameColor the name's color
     * @param name      the name, or null for none
     * @param mark      whether the round mark shows
     * @param size      the mark's diameter, in pixels
     */
    public LogoDrawable(int color, int nameColor, String name, boolean mark, float size, Typeface font) {
        this.color = color;
        this.name = name;
        this.mark = mark;
        this.size = size;
        text.setTypeface(font);
        text.setTextSize(size * TEXT_SIZE);
        text.setLetterSpacing(-0.03f);
        text.setColor(nameColor);
        textWidth = name == null ? 0f : text.measureText(name);
        float unit = size / 104f;
        play.moveTo(41f * unit, 35f * unit);
        play.lineTo(71f * unit, 52f * unit);
        play.lineTo(41f * unit, 69f * unit);
        play.close();
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        canvas.save();
        // Squeezed only if the bar has less room than it asks for.
        float fit = Math.min(1f, Math.min(bounds.width() / (float) getIntrinsicWidth(), bounds.height() / (float) getIntrinsicHeight()));
        canvas.translate(bounds.left, bounds.exactCenterY() - size * fit / 2f);
        canvas.scale(fit, fit);
        float x = 0f;
        if (mark) {
            float middle = size / 2f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawCircle(middle, middle, middle, paint);
            // White on every color but a very light one.
            paint.setColor(isLight(color) ? 0xFF0F0F0F : 0xFFFFFFFF);
            canvas.drawPath(play, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(size * RING_WIDTH);
            canvas.drawCircle(middle, middle, size * RING_RADIUS, paint);
            x = size * (1f + GAP);
        }
        if (name != null) {
            Paint.FontMetrics metrics = text.getFontMetrics();
            canvas.drawText(name, x, size / 2f - (metrics.ascent + metrics.descent) / 2f, text);
        }
        canvas.restore();
    }

    /** Whether white wouldn't show on it. */
    static boolean isLight(int color) {
        int red = color >> 16 & 0xFF, green = color >> 8 & 0xFF, blue = color & 0xFF;
        return 0.299f * red + 0.587f * green + 0.114f * blue > 200f;
    }

    @Override
    public int getIntrinsicWidth() {
        float width = (mark ? size : 0f) + (mark && name != null ? size * GAP : 0f) + textWidth;
        // Room to long press where there's nothing to see.
        return Math.round(width > 0f ? width : size * 3f);
    }

    @Override
    public int getIntrinsicHeight() {
        return Math.round(size);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
