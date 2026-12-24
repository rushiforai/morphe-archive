package io.github.wertos97.extension.hudview;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * Opaque black layer + touch/back handler for the native-map HUD.
 *
 * Waze's own map SurfaceView is composited above this window (HudWazeUi), so
 * this black view hides all Waze Compose/native UI while the map remains
 * visible. On arrival it paints the fade text over black after the map
 * SurfaceView alpha fades out. Back closes HUD.
 */
final class HudView extends View {
    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_MUTED = 0xFFA9B7C6;
    private static final int COLOR_ACCENT = 0xFF2BE86B;

    private final Runnable onExit;
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface boldTypeface = Typeface.create("sans-serif", Typeface.BOLD);
    private final Typeface regularTypeface = Typeface.create("sans-serif", Typeface.NORMAL);
    private float arrivalAlpha;
    private ValueAnimator arrivalAnimator;

    HudView(Context context, Runnable onExit) {
        super(context);
        this.onExit = onExit;
        setFocusable(true);
        setFocusableInTouchMode(true);
        setClickable(true);
    }

    void onStateChanged() {
        invalidate();
    }

    void stopTicking() {
        cancelArrivalAnimation();
    }

    void resetArrival() {
        cancelArrivalAnimation();
        arrivalAlpha = 0f;
        HudWazeUi.setMapAlpha(1f);
    }

    void startArrival() {
        cancelArrivalAnimation();
        arrivalAlpha = 0f;
        HudWazeUi.setMapAlpha(1f);
        post(new Runnable() {
            @Override
            public void run() {
                try {
                    ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
                    animator.setDuration(700L);
                    animator.setInterpolator(new DecelerateInterpolator());
                    animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                        @Override
                        public void onAnimationUpdate(ValueAnimator animation) {
                            Object value = animation.getAnimatedValue();
                            arrivalAlpha = value instanceof Float ? (Float) value : 1f;
                            HudWazeUi.setMapAlpha(1f - arrivalAlpha);
                            invalidate();
                        }
                    });
                    arrivalAnimator = animator;
                    animator.start();
                } catch (Throwable t) {
                    arrivalAlpha = 1f;
                    HudWazeUi.setMapAlpha(0f);
                    invalidate();
                }
            }
        });
    }

    private void cancelArrivalAnimation() {
        if (arrivalAnimator != null) {
            try {
                arrivalAnimator.cancel();
            } catch (Throwable ignored) {
            }
            arrivalAnimator = null;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        requestFocus();
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelArrivalAnimation();
        super.onDetachedFromWindow();
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (event.getAction() == KeyEvent.ACTION_UP && event.getRepeatCount() == 0 && onExit != null) {
                onExit.run();
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        // Opaque black layer in the Waze window: all Waze UI is behind it, while
        // the native map SurfaceView is composited above this window.
        canvas.drawColor(0xFF000000);
        if (arrivalAlpha <= 0f) return;
        float d = getResources().getDisplayMetrics().density;
        float sp = getResources().getDisplayMetrics().scaledDensity;

        int alphaInt = Math.max(0, Math.min(255, Math.round(arrivalAlpha * 255f)));

        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(boldTypeface);
        textPaint.setColor(COLOR_ACCENT);
        textPaint.setTextSize(14f * sp);
        textPaint.setAlpha(alphaInt);
        canvas.drawText("HUD", w * 0.5f, h * 0.42f, textPaint);

        textPaint.setColor(COLOR_TEXT);
        textPaint.setTextSize(25f * sp);
        canvas.drawText("Destination reached", w * 0.5f, h * 0.50f, textPaint);

        textPaint.setTypeface(regularTypeface);
        textPaint.setColor(COLOR_MUTED);
        textPaint.setTextSize(14f * sp);
        canvas.drawText("You have arrived", w * 0.5f, h * 0.50f + 34f * d, textPaint);
        textPaint.setAlpha(255);
    }
}
