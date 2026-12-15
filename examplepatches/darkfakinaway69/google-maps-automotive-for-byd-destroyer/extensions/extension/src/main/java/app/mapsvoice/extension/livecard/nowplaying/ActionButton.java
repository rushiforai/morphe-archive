package app.mapsvoice.extension.livecard.nowplaying;

import app.mapsvoice.extension.livecard.Spring;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.ImageView;

/**
 * Like, shuffle and repeat: a line icon, as on YouTube Music's own player. On, shuffle and repeat get a small dot under
 * the icon (springing in, a little past its size, then back) and like's thumb fills in, morphing from its outline to
 * its filled form as Material's symbols do (their fill axis); off, the dot shrinks away and the thumb empties.
 * Pressed, the button squeezes a little (fast spring); tapped, the icon pops (a quick grow and settle). A button the
 * music app doesn't offer is dimmed and does nothing.
 */
final class ActionButton extends ImageView {
    private final Icon icon;
    /** Shows a dot under the icon when on (shuffle, repeat); like shows its filled icon instead. */
    private final boolean dot;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int color;
    private boolean on, available = true;
    /** 0 = off, 1 = on: the dot's size. */
    private float onV;
    private final Spring onSpring = new Spring(Spring.SPATIAL_FAST, 0.002f, this::onLevel);
    private final Spring press = new Spring(Spring.SPATIAL_FAST, 0.001f, s -> {
        setScaleX(s);
        setScaleY(s);
    });
    /** The icon's pop when tapped (1 = at rest). */
    private final Spring pop = new Spring(Spring.SPATIAL_FAST, 0.001f, s -> invalidate());

    ActionButton(Context context, Icon icon, int color, boolean dot, String description) {
        super(context);
        this.icon = icon;
        this.dot = dot;
        setImageDrawable(icon);
        setScaleType(ScaleType.FIT_CENTER);
        setContentDescription(description);
        setClickable(true);
        setFocusable(true);
        press.snapTo(1f);
        pop.snapTo(1f);
        onSpring.snapTo(0f);
        setColor(color);
    }

    /** The icon's and the dot's colour (the card's text colour). */
    void setColor(int color) {
        this.color = color;
        icon.setColor(color);
        invalidate();
    }

    private void onLevel(float v) {
        onV = v;
        if (!dot && icon != null) icon.setFill(v);   // like: the thumb fills in (Material's fill axis)
        invalidate();
    }

    /** On or off, springing there (or at once). */
    void setOn(boolean on, boolean animate) {
        if (this.on == on && (animate || onSpring.value() == (on ? 1f : 0f))) return;
        this.on = on;
        // The dot springs in (a little past its size); the thumb fills in without overshoot.
        if (animate && isAttachedToWindow()) onSpring.animateTo(on ? 1f : 0f, dot ? Spring.SPATIAL_FAST : Spring.EFFECTS_DEFAULT);
        else onSpring.snapTo(on ? 1f : 0f);
    }

    void setKind(int kind) {
        icon.setKind(kind);
    }

    /** Whether the music app offers this action now (dimmed and not tappable when it doesn't). */
    void setAvailable(boolean available) {
        this.available = available;
        setEnabled(available);
        setAlpha(available ? 1f : 0.38f);
    }

    boolean isAvailable() {
        return available;
    }

    /** The tap's pop: the icon grows a little and springs back. */
    void popIcon() {
        pop.snapTo(1.2f);
        pop.animateTo(1f);
    }

    @Override
    public void setPressed(boolean pressed) {
        boolean changed = pressed != isPressed();
        super.setPressed(pressed);
        if (changed && press != null) press.animateTo(pressed ? 0.86f : 1f, Spring.SPATIAL_FAST);   // null in super()
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float p = pop.value();
        if (p != 1f) {
            int saved = canvas.save();
            canvas.scale(p, p, cx, cy);
            super.onDraw(canvas);
            canvas.restoreToCount(saved);
        } else {
            super.onDraw(canvas);
        }
        if (dot && onV > 0.001f) {   // under the icon, as YouTube Music marks shuffle and repeat on
            float box = Math.min(getWidth() - getPaddingLeft() - getPaddingRight(),
                    getHeight() - getPaddingTop() - getPaddingBottom());
            float d = getResources().getDisplayMetrics().density;
            fill.setColor(color);
            canvas.drawCircle(cx, cy + box / 2f + 3.5f * d, 2.2f * d * Math.max(0f, onV), fill);
        }
    }
}
