/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;

/**
 * Interactive chat-bubble audio waveform scrubber for Zalo call recordings.
 *
 * <p>Renders 28 vertically centered rounded speech bars with a crisp white-ringed Zalo-blue
 * scrubber dot, tactile drag halo, and haptic tick feedback, supporting tap-to-seek and smooth
 * horizontal drag without fighting parent {@code ScrollView} gestures. Zero main-thread file I/O:
 * generates a natural, deterministic speech-cadence envelope seeded per recording.</p>
 */
public final class CallWaveformView extends View {

    public interface OnScrubListener {
        void onScrubChanged(float progress, boolean fromUser);
        void onScrubFinished(float progress);
    }

    public static final int DEFAULT_BAR_COUNT = 28;

    private final Paint playedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unplayedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();

    private final float density;
    private float[] amplitudes;
    private float progress;
    private boolean dragging;
    private OnScrubListener scrubListener;

    public CallWaveformView(Context context) {
        super(context);
        this.density = context.getResources().getDisplayMetrics().density;
        this.amplitudes = computeEnvelope("", DEFAULT_BAR_COUNT);
        applyColors(0xFF0068FF, 0xFFC7D0DC, 0xFFFFFFFF);
        setClickable(true);
    }

    /** Configures played/thumb color and unplayed bar color (using crisp white thumb ring). */
    public void applyColors(int activeColor, int inactiveColor) {
        applyColors(activeColor, inactiveColor, 0xFFFFFFFF);
    }

    /** Configures played/thumb color, unplayed bar color, and bubble surface ring color around thumb. */
    public void applyColors(int activeColor, int inactiveColor, int bubbleSurfaceColor) {
        playedPaint.setColor(activeColor);
        playedPaint.setStyle(Paint.Style.FILL);
        unplayedPaint.setColor(inactiveColor);
        unplayedPaint.setStyle(Paint.Style.FILL);
        thumbPaint.setColor(activeColor);
        thumbPaint.setStyle(Paint.Style.FILL);
        thumbRingPaint.setColor(bubbleSurfaceColor);
        thumbRingPaint.setStyle(Paint.Style.FILL);
        thumbHaloPaint.setColor((activeColor & 0x00FFFFFF) | 0x2E000000);
        thumbHaloPaint.setStyle(Paint.Style.FILL);
        invalidate();
    }

    /** Seeds a deterministic, natural voice-envelope waveform for a recording key. */
    public void setWaveformSeed(String seedKey) {
        this.amplitudes = computeEnvelope(seedKey, DEFAULT_BAR_COUNT);
        invalidate();
    }

    /** Sets custom normalized bar amplitudes in {@code [0.15f, 1.0f]}. */
    public void setAmplitudes(float[] customAmplitudes) {
        if (customAmplitudes == null || customAmplitudes.length == 0) return;
        float[] copy = new float[customAmplitudes.length];
        for (int i = 0; i < customAmplitudes.length; i++) {
            copy[i] = clamp(customAmplitudes[i], 0.15f, 1.0f);
        }
        this.amplitudes = copy;
        invalidate();
    }

    public int getBarCount() {
        return amplitudes == null ? 0 : amplitudes.length;
    }

    public float getProgress() {
        return progress;
    }

    public boolean isDragging() {
        return dragging;
    }

    public void setProgress(float value) {
        float clamped = clamp(value, 0f, 1f);
        if (Math.abs(clamped - progress) < 0.0005f) return;
        progress = clamped;
        invalidate();
    }

    public void setOnScrubListener(OnScrubListener listener) {
        this.scrubListener = listener;
    }

    /**
     * Generates a deterministic, natural speech-cadence envelope (clusters of voiced peaks and
     * gentle syllable pauses, softly tapered at edges) for {@code barCount} bars.
     */
    public static float[] computeEnvelope(String seedKey, int barCount) {
        int count = Math.max(8, Math.min(64, barCount));
        float[] bars = new float[count];
        long state = 0x9E3779B97F4A7C15L;
        if (seedKey != null) {
            for (int i = 0; i < seedKey.length(); i++) {
                state ^= (seedKey.charAt(i) * 0xBF58476D1CE4E5B9L);
                state = Long.rotateLeft(state, 13) * 0x94D049BB133111EBL;
            }
        }
        if (state == 0L) state = 0x5A58435212345678L;

        float[] raw = new float[count];
        for (int i = 0; i < count; i++) {
            state ^= (state >>> 12);
            state ^= (state << 25);
            state ^= (state >>> 27);
            long mixed = state * 0x2545F4914F6CDD1DL;
            int bucket = (int) ((mixed >>> 48) & 0xFFFF);
            float rnd = bucket / 65535.0f;

            double phase = (i * 0.68) + ((state & 0xFF) / 255.0);
            float cadence = 0.52f + 0.48f * (float) Math.sin(phase);
            float amp = 0.19f + (0.64f * rnd + 0.17f * cadence);

            float normPos = count <= 1 ? 0.5f : (float) i / (float) (count - 1);
            float edge = 1.0f;
            if (normPos < 0.12f) {
                edge = 0.54f + (normPos / 0.12f) * 0.46f;
            } else if (normPos > 0.88f) {
                edge = 0.54f + ((1.0f - normPos) / 0.12f) * 0.46f;
            }
            raw[i] = clamp(amp * edge, 0.17f, 1.0f);
        }

        for (int i = 0; i < count; i++) {
            float prev = i > 0 ? raw[i - 1] : raw[i];
            float curr = raw[i];
            float next = i + 1 < count ? raw[i + 1] : raw[i];
            bars[i] = clamp(0.16f * prev + 0.68f * curr + 0.16f * next, 0.17f, 1.0f);
        }
        return bars;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredWidth = dp(176f);
        int desiredHeight = dp(28f);
        int w = resolveSize(desiredWidth, widthMeasureSpec);
        int h = resolveSize(desiredHeight, heightMeasureSpec);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (amplitudes == null || amplitudes.length == 0) return;

        int padL = getPaddingLeft();
        int padR = getPaddingRight();
        int padT = getPaddingTop();
        int padB = getPaddingBottom();

        float thumbR = dpF(dragging ? 5.8f : 4.8f);
        float ringPad = dpF(1.6f);
        float trackLeft = padL + thumbR + ringPad;
        float trackRight = Math.max(trackLeft + dpF(14f), getWidth() - padR - thumbR - ringPad);
        float trackWidth = trackRight - trackLeft;

        float centerY = padT + (getHeight() - padT - padB) * 0.5f;
        float maxBarH = Math.max(dpF(8f), getHeight() - padT - padB - dpF(5f));
        float minBarH = dpF(3.6f);

        // Bars start cleanly right next to the resting dot for crisp Zalo spacing
        float barsStartX = trackLeft + thumbR + dpF(3.6f);
        float barsWidth = Math.max(dpF(10f), trackRight - barsStartX);
        int n = amplitudes.length;
        float slot = barsWidth / Math.max(1, n);
        float barW = clamp(slot * 0.44f, dpF(1.9f), dpF(2.8f));
        float cornerR = barW * 0.5f;

        float thumbX = trackLeft + progress * trackWidth;

        for (int i = 0; i < n; i++) {
            float bx = barsStartX + (i + 0.5f) * slot;
            float bh = minBarH + amplitudes[i] * (maxBarH - minBarH);
            float halfH = bh * 0.5f;
            barRect.set(bx - barW * 0.5f, centerY - halfH, bx + barW * 0.5f, centerY + halfH);
            boolean played = progress > 0.001f && bx <= thumbX;
            canvas.drawRoundRect(barRect, cornerR, cornerR, played ? playedPaint : unplayedPaint);
        }

        if (dragging) {
            canvas.drawCircle(thumbX, centerY, thumbR + dpF(4.2f), thumbHaloPaint);
        }
        // Subtle surface-colored separation ring keeps the blue dot crisp while scrubbing across bars
        if (progress > 0.01f || dragging) {
            canvas.drawCircle(thumbX, centerY, thumbR + ringPad, thumbRingPaint);
        }
        canvas.drawCircle(thumbX, centerY, thumbR, thumbPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled() || event == null) return super.onTouchEvent(event);
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                dragging = true;
                requestParentIntercept(true);
                performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                updateFromTouchX(event.getX(), true);
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (dragging) {
                    updateFromTouchX(event.getX(), true);
                    return true;
                }
                return false;
            case MotionEvent.ACTION_UP:
                if (dragging) {
                    dragging = false;
                    requestParentIntercept(false);
                    updateFromTouchX(event.getX(), true);
                    if (scrubListener != null) {
                        scrubListener.onScrubFinished(progress);
                    }
                    performClick();
                    invalidate();
                    return true;
                }
                return false;
            case MotionEvent.ACTION_CANCEL:
                if (dragging) {
                    dragging = false;
                    requestParentIntercept(false);
                    if (scrubListener != null) {
                        scrubListener.onScrubFinished(progress);
                    }
                    invalidate();
                }
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void updateFromTouchX(float x, boolean fromUser) {
        float thumbR = dpF(5.5f);
        float trackLeft = getPaddingLeft() + thumbR + dpF(1.5f);
        float trackRight = Math.max(trackLeft + dpF(14f), getWidth() - getPaddingRight() - thumbR - dpF(1.5f));
        float newProg = clamp((x - trackLeft) / (trackRight - trackLeft), 0f, 1f);
        progress = newProg;
        invalidate();
        if (scrubListener != null) {
            scrubListener.onScrubChanged(progress, fromUser);
        }
    }

    private void requestParentIntercept(boolean disallow) {
        ViewParent parent = getParent();
        if (parent != null) {
            parent.requestDisallowInterceptTouchEvent(disallow);
        }
    }

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private float dpF(float value) {
        return value * density;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
