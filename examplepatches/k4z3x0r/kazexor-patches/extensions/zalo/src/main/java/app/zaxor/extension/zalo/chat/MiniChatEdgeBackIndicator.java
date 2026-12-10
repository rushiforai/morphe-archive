/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * The back indicator for an edge swipe on the open Mini Chat, drawn in the chat window's overlay
 * where the system draws none (the HyperOS home screen). A round badge with an arrow comes out of
 * the edge with the finger and follows it up and down; it grows and its arrow firms up once the
 * swipe will go back, which is also when the phone ticks.
 */
final class MiniChatEdgeBackIndicator extends Drawable {
    /** Fade when a swipe ends without going back, or the keyboard closes instead. */
    static final long FADE_MS = 150;

    private static final float RADIUS_DP = 20.0f;
    private static final float ARMED_SCALE = 1.12f;
    /** Gap between the edge and the badge once it is all the way out. */
    private static final float GAP_DP = 12.0f;
    private static final float ARROW_DP = 6.5f;
    private static final float STROKE_DP = 2.5f;
    private static final int FILL = 0xE6303134;

    private final View host;
    private final boolean leftEdge;
    private final float density;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    private float y;
    private float progress;
    private boolean armed;
    private int alpha = 255;
    private boolean attached;
    private ValueAnimator fade;

    MiniChatEdgeBackIndicator(View host, boolean leftEdge) {
        this.host = host;
        this.leftEdge = leftEdge;
        this.density = host.getResources().getDisplayMetrics().density;
        fill.setStyle(Paint.Style.FILL);
        arrow.setStyle(Paint.Style.STROKE);
        arrow.setStrokeCap(Paint.Cap.ROUND);
        arrow.setStrokeJoin(Paint.Join.ROUND);
        arrow.setStrokeWidth(STROKE_DP * density);
        setBounds(0, 0, host.getWidth(), host.getHeight());
        host.getOverlay().add(this);
        attached = true;
    }

    /**
     * Moves the badge: {@code y} is the finger's height in the window, {@code progress} how far the
     * swipe is towards going back (0 hides the badge, 1 and more is all the way out).
     */
    void update(float y, float progress, boolean armed) {
        if (!attached || fade != null) return;
        this.y = y;
        this.progress = Math.max(0.0f, Math.min(1.0f, progress));
        this.armed = armed;
        setBounds(0, 0, host.getWidth(), host.getHeight());
        invalidateSelf();
    }

    /** Fades out, then leaves the window. Goes at once if the chat closes meanwhile. */
    void fadeOut() {
        if (!attached || fade != null) return;
        if (progress <= 0.0f) {
            remove();
            return;
        }
        fade = ValueAnimator.ofInt(alpha, 0);
        fade.setDuration(FADE_MS);
        fade.addUpdateListener(animation -> {
            if (!MiniChatEdgeBack.isOpenChat(host)) {
                remove();
                return;
            }
            alpha = (Integer) animation.getAnimatedValue();
            invalidateSelf();
        });
        fade.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                remove();
            }
        });
        fade.start();
    }

    /** Leaves the window at once. */
    void remove() {
        if (!attached) return;
        attached = false;
        ValueAnimator running = fade;
        fade = null;
        if (running != null) {
            running.removeAllUpdateListeners();
            running.removeAllListeners();
            running.cancel();
        }
        host.getOverlay().remove(this);
        host.invalidate();
    }

    @Override
    public void draw(Canvas canvas) {
        if (progress <= 0.0f || alpha <= 0) return;
        float radius = RADIUS_DP * density * (armed ? ARMED_SCALE : 1.0f);
        // Ease out, so the badge leaves the edge quickly and settles.
        float out = 1.0f - (1.0f - progress) * (1.0f - progress);
        float travel = (2.0f * radius + GAP_DP * density) * out;
        int width = getBounds().width();
        float cx = leftEdge ? -radius + travel : width + radius - travel;
        float cy = Math.max(radius, Math.min(getBounds().height() - radius, y));

        float strength = armed ? 1.0f : 0.6f + 0.3f * progress;
        fill.setColor(FILL);
        fill.setAlpha(Math.round(Color.alpha(FILL) * strength * alpha / 255.0f));
        canvas.drawCircle(cx, cy, radius, fill);

        // An arrow pointing at the edge the swipe came from.
        float size = ARROW_DP * density * (armed ? 1.0f : 0.85f);
        float tip = leftEdge ? -1.0f : 1.0f;
        path.reset();
        path.moveTo(cx - tip * size * 0.5f, cy - size);
        path.lineTo(cx + tip * size * 0.5f, cy);
        path.lineTo(cx - tip * size * 0.5f, cy + size);
        arrow.setColor(Color.WHITE);
        arrow.setAlpha(Math.round(255 * strength * alpha / 255.0f));
        canvas.drawPath(path, arrow);
    }

    @Override
    public void setAlpha(int alpha) {
        // The badge sets its own alpha.
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        // Not used.
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    // ---- tests -------------------------------------------------------------------------------

    boolean isShownForTest() {
        return attached && progress > 0.0f && alpha > 0;
    }

    boolean isAttachedForTest() {
        return attached;
    }

    boolean isArmedForTest() {
        return armed;
    }

    float progressForTest() {
        return progress;
    }
}
