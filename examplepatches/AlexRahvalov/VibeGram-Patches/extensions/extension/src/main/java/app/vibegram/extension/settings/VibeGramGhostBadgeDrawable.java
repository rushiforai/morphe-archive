package app.vibegram.extension.settings;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * Composite Drawable that renders a spaced ghost emoji (👻) inside SimpleTextView's
 * secondary right-drawable slot (rightDrawable2 / Lnha.j) without touching or replacing
 * the user's own Premium emoji status (rightDrawable / Lnha.i).
 *
 * If another secondary drawable already exists (for example, a verified badge), it is
 * preserved on the left and rendered before the gap + ghost emoji.
 */
public final class VibeGramGhostBadgeDrawable extends Drawable implements Drawable.Callback {
    private static final String GHOST_EMOJI = "\uD83D\uDC7B";

    private final Drawable wrapped;
    private final int iconSizePx;
    private final int gapPx;
    private final Paint paint;

    public VibeGramGhostBadgeDrawable(Drawable wrapped, int iconSizePx, int gapPx) {
        this.wrapped = wrapped;
        this.iconSizePx = Math.max(1, iconSizePx);
        this.gapPx = Math.max(0, gapPx);
        this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.paint.setTextAlign(Paint.Align.LEFT);
        this.paint.setTextSize(this.iconSizePx * 0.85f);
        this.paint.setColor(0xFFFFFFFF);
        if (this.wrapped != null) {
            this.wrapped.setCallback(this);
        }
    }

    public Drawable getWrapped() {
        return wrapped;
    }

    @Override
    public int getIntrinsicWidth() {
        int baseWidth = wrapped != null ? Math.max(0, wrapped.getIntrinsicWidth()) : 0;
        int measuredEmoji = (int) Math.ceil(paint.measureText(GHOST_EMOJI));
        int glyphWidth = Math.max(iconSizePx, measuredEmoji);
        return baseWidth + gapPx + glyphWidth;
    }

    @Override
    public int getIntrinsicHeight() {
        int baseHeight = wrapped != null ? Math.max(0, wrapped.getIntrinsicHeight()) : 0;
        return Math.max(baseHeight, iconSizePx);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds == null || bounds.isEmpty()) {
            return;
        }
        int x = bounds.left;
        if (wrapped != null) {
            int ww = Math.max(0, wrapped.getIntrinsicWidth());
            int wh = Math.max(0, wrapped.getIntrinsicHeight());
            if (ww > 0 && wh > 0) {
                int wy = bounds.top + (bounds.height() - wh) / 2;
                wrapped.setBounds(x, wy, x + ww, wy + wh);
                wrapped.draw(canvas);
                x += ww;
            }
        }
        x += gapPx;
        Paint.FontMetrics fm = paint.getFontMetrics();
        float baseline = bounds.top + (bounds.height() - (fm.ascent + fm.descent)) * 0.5f;
        canvas.drawText(GHOST_EMOJI, x, baseline, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        if (wrapped != null) {
            wrapped.setAlpha(alpha);
        }
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        if (wrapped != null) {
            wrapped.setColorFilter(colorFilter);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public void invalidateDrawable(Drawable who) {
        invalidateSelf();
    }

    @Override
    public void scheduleDrawable(Drawable who, Runnable what, long when) {
        scheduleSelf(what, when);
    }

    @Override
    public void unscheduleDrawable(Drawable who, Runnable what) {
        unscheduleSelf(what);
    }
}
