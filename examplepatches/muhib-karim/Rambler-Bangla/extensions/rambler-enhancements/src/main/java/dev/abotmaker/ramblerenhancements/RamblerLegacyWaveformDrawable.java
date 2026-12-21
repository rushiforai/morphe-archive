package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/** Light-bar host for Android 12 and below forwarding frames to {@link RamblerWaveformRuntime#maybeDraw}. */
final class RamblerLegacyWaveformDrawable extends Drawable {
    static final long IDLE_STOP_MS = 30_000L, PROCESSING_IDLE_STOP_MS = 300_000L;
    private volatile boolean active, processing, sessionStopped;
    private volatile long lastActivityMs;

    void start() { sessionStopped = false; active = true; touch(); invalidateSelf(); }
    void touch() { lastActivityMs = SystemClock.uptimeMillis(); }
    void notifySpeechLevel() { touch(); if (active && !sessionStopped && RamblerWaveformRuntime.isReduceMotionForDrawable(this)) invalidateSelf(); }
    void stop() { active = false; processing = false; invalidateSelf(); }
    void markSessionStopped() { sessionStopped = true; stop(); }
    void resetSessionStopped() { sessionStopped = false; }
    boolean isSessionStopped() { return sessionStopped; }
    boolean isActive() { return active; }
    boolean isProcessing() { return processing; }
    void setProcessing(boolean p) { boolean ch = processing != p; processing = p; touch(); if (ch) invalidateSelf(); }

    @Override
    public void draw(Canvas canvas) {
        if (!active || sessionStopped) return;
        long limit = processing ? PROCESSING_IDLE_STOP_MS : IDLE_STOP_MS;
        if (SystemClock.uptimeMillis() - lastActivityMs > limit) { active = false; processing = false; return; }
        RamblerWaveformRuntime.maybeDraw(this, canvas);
        if (!RamblerWaveformRuntime.isReduceMotionForDrawable(this)) invalidateSelf();
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter colorFilter) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
