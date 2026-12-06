package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/**
 * Light-bar host for Android 12 and below.
 *
 * <p>Gboard's own Rambler light bar is an AGSL {@code RuntimeShader} drawable, an Android 13
 * (API 33) API, and Gboard skips creating it entirely below API 33. The Hex renderers only need
 * a plain {@link Canvas}, so on older devices this drawable takes the light bar's place and
 * forwards every frame to {@link RamblerWaveformRuntime#maybeDraw}.</p>
 */
final class RamblerLegacyWaveformDrawable extends Drawable {
    /** Self-stop if the controller goes quiet (e.g. a close path we did not hook). */
    static final long IDLE_STOP_MS = 30_000L;

    private volatile boolean active;
    private volatile boolean processing;
    private volatile boolean sessionStopped;
    private volatile long lastActivityMs;

    void start() {
        sessionStopped = false;
        active = true;
        touch();
        invalidateSelf();
    }

    /** Marks controller activity (speech level / processing) so the idle guard stays off. */
    void touch() {
        lastActivityMs = SystemClock.uptimeMillis();
    }

    /** Updates activity timestamp and triggers a single redraw when reduceMotion pauses the loop. */
    void notifySpeechLevel() {
        touch();
        if (active && !sessionStopped && RamblerWaveformRuntime.isReduceMotionForDrawable(this)) {
            invalidateSelf();
        }
    }

    void stop() {
        active = false;
        processing = false;
        invalidateSelf();
    }

    void markSessionStopped() {
        sessionStopped = true;
        stop();
    }

    void resetSessionStopped() {
        sessionStopped = false;
    }

    boolean isSessionStopped() {
        return sessionStopped;
    }

    boolean isActive() {
        return active;
    }

    void setProcessing(boolean processing) {
        boolean changed = this.processing != processing;
        this.processing = processing;
        touch();
        if (changed) {
            invalidateSelf();
        }
    }

    boolean isProcessing() {
        return processing;
    }

    @Override
    public void draw(Canvas canvas) {
        if (!active || sessionStopped) {
            return;
        }
        if (SystemClock.uptimeMillis() - lastActivityMs > IDLE_STOP_MS) {
            active = false;
            processing = false;
            return;
        }
        RamblerWaveformRuntime.maybeDraw(this, canvas);
        // The Hex simulations advance per frame; stop self-invalidation under reduceMotion
        // so static frames do not spin at 60-120fps.
        if (!RamblerWaveformRuntime.isReduceMotionForDrawable(this)) {
            invalidateSelf();
        }
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
