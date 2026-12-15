package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/**
 * Light-bar host for Android 12 and below (where Gboard skips its API 33 AGSL RuntimeShader).
 * Forwards frames to {@link RamblerWaveformRuntime#maybeDraw} with zero per-frame allocations.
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

    void touch() { lastActivityMs = SystemClock.uptimeMillis(); }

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

    void resetSessionStopped() { sessionStopped = false; }
    boolean isSessionStopped() { return sessionStopped; }
    boolean isActive() { return active; }
    boolean isProcessing() { return processing; }

    void setProcessing(boolean processing) {
        boolean changed = this.processing != processing;
        this.processing = processing;
        touch();
        if (changed) invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        if (!active || sessionStopped) return;
        if (SystemClock.uptimeMillis() - lastActivityMs > IDLE_STOP_MS) {
            active = false;
            processing = false;
            return;
        }
        RamblerWaveformRuntime.maybeDraw(this, canvas);
        if (!RamblerWaveformRuntime.isReduceMotionForDrawable(this)) {
            invalidateSelf();
        }
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter colorFilter) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
