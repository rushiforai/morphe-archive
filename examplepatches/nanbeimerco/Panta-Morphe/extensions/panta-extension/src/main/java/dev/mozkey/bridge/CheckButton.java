package dev.mozkey.bridge;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.widget.TextView;

/**
 * The button at the strip's end: fixes the sentence (check), or with a segment selected adds a
 * word for it (book with a plus). Another icon springs in.
 */
final class CheckButton extends TextView {
    private int icon = -1, ink;
    private float scale = 1f;
    private ValueAnimator anim;

    CheckButton(Context ctx) {
        super(ctx);
    }

    /** [icon] of LucideIcon, or -1 for the text alone. */
    void icon(int icon, int ink) {
        boolean pop = this.icon >= 0 && icon >= 0 && icon != this.icon;
        this.icon = icon;
        this.ink = ink;
        setContentDescription(icon < 0 ? null : icon == LucideIcon.BOOK_PLUS ? "この読みで単語を登録" : "確定");
        if (pop) {
            if (anim != null) anim.cancel();
            SegmentStrip.Spring s = new SegmentStrip.Spring(0.6f, 800f);
            anim = ValueAnimator.ofFloat(0.5f, 1f);
            anim.setDuration(s.durationMs());
            anim.setInterpolator(s);
            anim.addUpdateListener(x -> {
                scale = (float) x.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (icon < 0) return;
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        int h = Math.round(10 * getResources().getDisplayMetrics().density);  // 20dp
        LucideIcon d = new LucideIcon(icon, ink);
        d.setBounds(Math.round(cx) - h, Math.round(cy) - h, Math.round(cx) + h, Math.round(cy) + h);
        c.save();
        c.scale(scale, scale, cx, cy);
        d.draw(c);
        c.restore();
        if (Tutorial.guided(Tutorial.BUTTON) < 0) return;
        // The tutorial asks to touch it: a ring inside that softly comes and goes.
        float p = Tutorial.pulse(), u = getResources().getDisplayMetrics().density, in = 3.5f * u;
        ring.setStyle(android.graphics.Paint.Style.STROKE);
        ring.setStrokeWidth((1.5f + p) * u);
        ring.setColor((ink & 0x00FFFFFF) | (Math.round(60 + 195 * p) << 24));
        c.drawRoundRect(in, in, getWidth() - in, getHeight() - in, getHeight(), getHeight(), ring);
        if (Tutorial.moving()) postInvalidateOnAnimation();
    }

    private final android.graphics.Paint ring = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
}
