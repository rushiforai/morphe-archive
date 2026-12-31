package app.mapsvoice.extension.livecard.nowplaying;

import static app.mapsvoice.words.Words.t;

import app.mapsvoice.extension.livecard.Spring;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * The song's progress: a plain line (owner, 2026-12-21: no wave), the played part in the accent with a round handle at
 * its end, the rest as a track. Drag or tap anywhere on its tall strip to seek; the handle grows while dragged.
 */
final class WavyProgress extends View {
    interface OnSeek {
        /** While dragging (fromUser) and when let go (done). */
        void onSeek(long positionMs, boolean done);
    }

    private final Paint active = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wave = new Path();
    private final float stroke, amplitudeMax, wavelength, gap, handle;
    private long max, progress;
    private boolean playing, dragging;
    private float amplitude;
    private float phase;
    private long lastFrame;
    /** Where the handle was drawn last (px), -1 before. */
    private float drawnX = -1;
    /** The wave grows and flattens on a spring (no bounce: it is an effect, not a movement). */
    private final Spring amplitudeSpring = new Spring(Spring.EFFECTS_SLOW, 0.01f, a -> {
        amplitude = Math.max(0f, a);
        invalidate();
    });
    private OnSeek onSeek;

    WavyProgress(Context context) {
        super(context);
        stroke = dp(4);
        amplitudeMax = 0f;   // no wave any more (owner, 2026-12-21); the wave code stays, flat
        handle = dp(8);
        wavelength = dp(24);
        gap = dp(6);
        for (Paint p : new Paint[]{active, track}) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(stroke);
            p.setStrokeCap(Paint.Cap.ROUND);
        }
        active.setStrokeJoin(Paint.Join.ROUND);
        setColors(0xFF9CE3F5, 0x59FFFFFF);
        setFocusable(true);
        setContentDescription(t("Song position"));
    }

    void setColors(int activeColor, int trackColor) {
        // (the handle is drawn with dot, in the accent)
        active.setColor(activeColor);
        dot.setColor(activeColor);
        track.setColor(trackColor);
        invalidate();
    }

    void setOnSeek(OnSeek listener) {
        onSeek = listener;
    }

    void set(long positionMs, long durationMs, boolean isPlaying) {
        boolean sameSong = max == Math.max(0, durationMs);
        max = Math.max(0, durationMs);
        if (!dragging) progress = Math.max(0, Math.min(positionMs, max));
        if (isPlaying != playing) {
            playing = isPlaying;
            animateAmplitude();
            invalidate();
        }
        // Asked 4 times a second: drawn again only once the handle has moved to be seen (owner, 2026-12-29).
        if (!sameSong || drawnX < 0 || Math.abs(handleX() - drawnX) >= 0.5f) invalidate();
    }

    private float handleX() {
        float inset = Math.max(stroke, handle * 1.35f);
        float left = getPaddingLeft() + inset, right = getWidth() - getPaddingRight() - inset;
        return left + (right - left) * (max > 0 ? (float) progress / max : 0f);
    }

    boolean isDragging() {
        return dragging;
    }

    private void animateAmplitude() {
        amplitudeSpring.animateTo(playing && !dragging ? amplitudeMax : 0f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float inset = Math.max(stroke, handle * 1.35f);
        float left = getPaddingLeft() + inset, right = getWidth() - getPaddingRight() - inset;
        float cy = getHeight() / 2f;
        if (right <= left) return;
        float x = handleX();
        drawnX = x;

        // Moves at one wavelength a second while there is a wave.
        long now = System.nanoTime();
        if (amplitude > 0.01f && lastFrame != 0) {
            phase += (now - lastFrame) / 1e9f * (float) (2 * Math.PI);
            phase %= (float) (2 * Math.PI);
        }
        lastFrame = now;

        if (x > left && amplitude <= 0.01f) canvas.drawLine(left, cy, x, cy, active);
        else if (x > left) {
            wave.reset();
            wave.moveTo(left, cy + waveY(left, left));
            for (float px = left + 2; px <= x; px += 2) wave.lineTo(px, cy + waveY(px, left));
            canvas.drawPath(wave, active);
        }
        // The track right after the played part (no gap: the handle covers the join), then the handle on top.
        if (right > x) canvas.drawLine(Math.max(left, x), cy, right, cy, track);
        canvas.drawCircle(x, cy, dragging ? handle * 1.35f : handle, dot);

        if (amplitude > 0.01f) postInvalidateOnAnimation();
    }

    /** The wave, eased in over its first half wavelength so it starts on the line. */
    private float waveY(float px, float left) {
        float ease = Math.min(1f, (px - left) / (wavelength / 2f));
        return (float) (amplitude * ease * Math.sin(2 * Math.PI * (px - left) / wavelength - phase));
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (max <= 0 || !isEnabled()) return false;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = true;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                animateAmplitude();
                scrub(e.getX(), false);
                return true;
            case MotionEvent.ACTION_MOVE:
                scrub(e.getX(), false);
                return true;
            case MotionEvent.ACTION_UP:
                scrub(e.getX(), true);
                dragging = false;
                animateAmplitude();
                performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                animateAmplitude();
                return true;
            default:
                return false;
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void scrub(float px, boolean done) {
        float inset = Math.max(stroke, handle * 1.35f);
        float left = getPaddingLeft() + inset, right = getWidth() - getPaddingRight() - inset;
        float fraction = Math.max(0f, Math.min(1f, (px - left) / Math.max(1f, right - left)));
        progress = (long) (fraction * max);
        invalidate();
        if (onSeek != null) onSeek.onSeek(progress, done);
    }

    // Accessibility: a slider that moves 10 seconds a step.

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.SeekBar");
        info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, 0, max, progress));
        if (max > 0) {
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
        }
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (max > 0 && (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                || action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
            long step = action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? 10_000 : -10_000;
            progress = Math.max(0, Math.min(max, progress + step));
            invalidate();
            if (onSeek != null) onSeek.onSeek(progress, true);
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
