package app.southstar21.extension.instagram.liquidglass;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import app.southstar21.extension.shared.settings.MaterialControls;

/**
 * The flat, tonal shape behind one of Instagram's own buttons or fields in Material 3 Expressive.
 * While it's held its corners tighten on Material's fast spring; at rest nothing is redrawn.
 */
final class ExpressiveTile extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Rect insets;
    /** The side of a square in the middle of the view, or 0 to fill the view. */
    private final float size;
    /** The corners at rest and held, in px. */
    private final float rest, held;
    private float corner;
    private boolean pressed;
    private ValueAnimator anim;

    ExpressiveTile(int color, float size, float rest, float held, Rect insets) {
        paint.setColor(color);
        this.size = size;
        this.rest = rest;
        this.held = held;
        this.insets = insets;
        corner = rest;
    }

    void setColor(int color) {
        if (paint.getColor() == color) return;
        paint.setColor(color);
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (size > 0f) {
            float half = Math.min(size, Math.min(b.width(), b.height())) / 2f;
            rect.set(b.exactCenterX() - half, b.exactCenterY() - half, b.exactCenterX() + half, b.exactCenterY() + half);
        } else {
            rect.set(b.left + insets.left, b.top + insets.top, b.right - insets.right, b.bottom - insets.bottom);
        }
        if (rect.isEmpty()) return;
        float r = Math.min(corner, Math.min(rect.width(), rect.height()) / 2f);
        canvas.drawRoundRect(rect, r, r, paint);
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(int[] state) {
        boolean now = false;
        for (int s : state) now |= s == android.R.attr.state_pressed;
        if (now == pressed) return false;
        pressed = now;
        if (anim != null) anim.cancel();
        // A fully round one starts from the roundness that shows, not from past it.
        float round = size > 0f ? size / 2f : (getBounds().height() - insets.top - insets.bottom) / 2f;
        anim = ValueAnimator.ofFloat(Math.min(corner, round), now ? held : Math.min(rest, round));
        anim.setDuration(MaterialControls.SPRING_MS);
        anim.setInterpolator(MaterialControls.SPRING);
        anim.addUpdateListener(a -> {
            corner = Math.max(0f, (float) a.getAnimatedValue());
            invalidateSelf();
        });
        anim.start();
        return true;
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

    @Override
    public boolean getPadding(Rect padding) {
        padding.set(0, 0, 0, 0);
        return false;
    }
}
