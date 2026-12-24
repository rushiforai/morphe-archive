package app.tweakbox.extension.reddit;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * A thin indeterminate bar along the top edge of the view it is the foreground of (interaction contract I07). It
 * shows only for work that lasts, never moves the layout, and leaves with a short fade.
 */
final class ChatLoadingBar extends Drawable {
    /** A quick answer shows nothing. */
    private static final long DELAY_MS = 200;
    private static final long CYCLE_MS = 1100, FADE_MS = 150;

    private final View host;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int thickness;
    private final ValueAnimator clock = ValueAnimator.ofFloat(0f, 1f);
    private final Runnable show = () -> setShown(true);
    private boolean busy, shown;
    private long fadeStart;
    private float alpha;

    ChatLoadingBar(View host, int color, int thickness) {
        this.host = host;
        this.thickness = thickness;
        paint.setColor(color);
        clock.setDuration(CYCLE_MS);
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(a -> invalidateSelf());
        host.setForeground(this);
    }

    void setBusy(boolean next) {
        if (busy == next) return;
        busy = next;
        host.removeCallbacks(show);
        if (next) host.postDelayed(show, DELAY_MS);
        else setShown(false);
    }

    private void setShown(boolean next) {
        if (shown == next) return;
        shown = next;
        fadeStart = SystemClock.uptimeMillis();
        if (next && !clock.isStarted()) clock.start();
        if (!next && !host.isShown()) {
            // Nothing is drawn while hidden, so the fade could never end the clock.
            clock.cancel();
            alpha = 0f;
        }
        invalidateSelf();
    }

    void dispose() {
        host.removeCallbacks(show);
        clock.cancel();
        busy = shown = false;
        alpha = 0f;
    }

    @Override public void draw(Canvas canvas) {
        float fade = Math.min(1f, (SystemClock.uptimeMillis() - fadeStart) / (float) FADE_MS);
        alpha = shown ? Math.max(alpha, fade) : Math.min(alpha, 1f - fade);
        if (alpha <= 0f) {
            if (!shown) clock.cancel();
            return;
        }
        Rect bounds = getBounds();
        float width = bounds.width();
        float t = (float) clock.getAnimatedValue();
        // One segment that grows from the start and leaves at the end, as Android's own linear indicator does.
        float head = width * ease(Math.min(1f, t * 1.4f)) * 1.2f;
        float tail = width * ease(Math.max(0f, t * 1.4f - 0.4f)) * 1.2f;
        boolean rtl = host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        float left = rtl ? width - head : tail, right = rtl ? width - tail : head;
        paint.setAlpha((int) (255 * alpha));
        canvas.drawRect(bounds.left + Math.max(0f, left), bounds.top,
                bounds.left + Math.min(width, right), bounds.top + thickness, paint);
        if (shown != (alpha >= 1f) || !shown) invalidateSelf();
    }

    private static float ease(float x) { return x * x * (3f - 2f * x); }

    @Override public void setAlpha(int value) {}
    @Override public void setColorFilter(ColorFilter filter) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
