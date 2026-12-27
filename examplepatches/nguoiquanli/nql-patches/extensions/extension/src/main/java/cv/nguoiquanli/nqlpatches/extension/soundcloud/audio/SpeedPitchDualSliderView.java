package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import cv.nguoiquanli.nqlpatches.extension.soundcloud.MorpheSettingsMenu;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import java.util.Locale;

import cv.nguoiquanli.nqlpatches.extension.soundcloud.PatchStrings;

/**
 * Full-height dual vertical sliders for Speed and Pitch (0.25x .. 4.00x, log center 1.00x).
 */
final class SpeedPitchDualSliderView extends View {

    interface Listener {
        void onValuesChanged(float speed, float pitch);
    }

    private static final float MIN_MULT = 0.25f;
    private static final float MAX_MULT = 4.00f;
    private static final double LOG_MIN = -2.0;
    private static final double LOG_MAX = 2.0;
    private final int ACCENT;

    private final float density;
    private final String speedLabel;
    private final String pitchLabel;
    private Listener listener;

    private float speed = 1.0f;
    private float pitch = 1.0f;
    private float targetSpeedVis = 1.0f;
    private float targetPitchVis = 1.0f;
    private float displaySpeed = 1.0f;
    private float displayPitch = 1.0f;
    private float pressFrac;

    private boolean linked;
    private float mergeFrac;
    private float animPitchFrom = 1.0f;

    private ValueAnimator linkAnimator;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activeTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lblPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF leftThumbRect = new RectF();
    private final RectF rightThumbRect = new RectF();
    private final RectF mergedRect = new RectF();

    private float xLeft, xRight, yTop, yBot, trackH, thumbR;
    private int dragMode;
    private float lastNotifiedStep;
    private long lastTapAt;
    private long lastHapticAt;
    private float downX, downY;
    private boolean moved;
    private boolean animating;

    private final Runnable animTick = new Runnable() {
        @Override
        public void run() {
            float targetPress = dragMode != 0 ? 1f : 0f;
            float ds = targetSpeedVis - displaySpeed;
            float dp = targetPitchVis - displayPitch;
            float dpr = targetPress - pressFrac;
            boolean more = false;

            float rate = dragMode != 0 ? 0.52f : 0.28f;
            if (Math.abs(ds) > 0.002f) {
                displaySpeed += ds * rate;
                more = true;
            } else {
                displaySpeed = targetSpeedVis;
            }
            if (Math.abs(dp) > 0.002f) {
                displayPitch += dp * rate;
                more = true;
            } else {
                displayPitch = targetPitchVis;
            }
            if (Math.abs(dpr) > 0.01f) {
                pressFrac += dpr * 0.30f;
                more = true;
            } else {
                pressFrac = targetPress;
            }

            invalidate();
            if (more) {
                postOnAnimation(this);
            } else {
                animating = false;
            }
        }
    };

    SpeedPitchDualSliderView(Context context, boolean dark) {
        super(context);
        ACCENT = MorpheSettingsMenu.resolveAccentColor(context);
        this.speedLabel = PatchStrings.get(context, "morphe_audio_speed", "Speed");
        this.pitchLabel = PatchStrings.get(context, "morphe_audio_pitch", "Pitch");
        this.density = context.getResources().getDisplayMetrics().density;

        trackPaint.setStrokeWidth(3.0f * density);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(dark ? 0x33FFFFFF : 0x22000000);

        activeTrackPaint.setStrokeWidth(3.4f * density);
        activeTrackPaint.setStrokeCap(Paint.Cap.ROUND);
        activeTrackPaint.setColor(ACCENT);

        tickPaint.setStrokeWidth(1.0f * density);
        tickPaint.setColor(dark ? 0x44FFFFFF : 0x33000000);

        glowPaint.setStyle(Paint.Style.FILL);

        thumbPaint.setStyle(Paint.Style.FILL);
        thumbPaint.setColor(ACCENT);

        thumbCorePaint.setStyle(Paint.Style.FILL);
        thumbCorePaint.setColor(0xFFFFFFFF);

        valPaint.setTextAlign(Paint.Align.CENTER);
        valPaint.setTypeface(Typeface.DEFAULT_BOLD);
        valPaint.setTextSize(11f * density);
        valPaint.setColor(dark ? 0xFFFFFFFF : 0xFF1A1A1A);

        lblPaint.setTextAlign(Paint.Align.CENTER);
        lblPaint.setTextSize(10.5f * density);
        lblPaint.setColor(dark ? 0xAAFFFFFF : 0x99000000);

        setHapticFeedbackEnabled(true);
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void setState(float speed, float pitch, boolean linked) {
        this.speed = clamp(speed);
        this.pitch = linked ? this.speed : clamp(pitch);
        this.targetSpeedVis = this.speed;
        this.targetPitchVis = this.pitch;
        this.linked = linked;
        if (linkAnimator != null) linkAnimator.cancel();
        this.mergeFrac = linked ? 1f : 0f;
        if (!isAttachedToWindow()) {
            this.displaySpeed = this.speed;
            this.displayPitch = this.pitch;
            invalidate();
        } else {
            startAnim();
        }
    }

    void setLinkedAnimated(boolean link) {
        if (this.linked == link) return;
        this.linked = link;
        if (linkAnimator != null) linkAnimator.cancel();

        final float startMerge = mergeFrac;
        final float targetMerge = link ? 1f : 0f;
        animPitchFrom = displayPitch;

        if (link) {
            pitch = speed;
            targetPitchVis = speed;
            displayPitch = speed;
            if (listener != null) listener.onValuesChanged(speed, pitch);
            PlaybackBridge.commitSpeedAndPitch();
        }

        linkAnimator = ValueAnimator.ofFloat(0f, 1f);
        linkAnimator.setDuration(220L);
        linkAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        linkAnimator.addUpdateListener(a -> {
            float f = (Float) a.getAnimatedValue();
            mergeFrac = startMerge + (targetMerge - startMerge) * f;
            invalidate();
        });
        linkAnimator.start();
    }

    private void startAnim() {
        if (!animating && isAttachedToWindow()) {
            animating = true;
            postOnAnimation(animTick);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        animating = false;
        removeCallbacks(animTick);
        if (linkAnimator != null) {
            linkAnimator.cancel();
            linkAnimator = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int hMode = MeasureSpec.getMode(heightMeasureSpec);
        int hSize = MeasureSpec.getSize(heightMeasureSpec);
        int minH = (int) (200f * density);
        int prefH = (int) (360f * density);
        int h = hMode == MeasureSpec.EXACTLY ? Math.max(minH, hSize) : resolveSize(prefH, heightMeasureSpec);
        setMeasuredDimension(resolveSize((int) (112 * density), widthMeasureSpec), h);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        xLeft = w * 0.30f;
        xRight = w * 0.70f;
        yTop = 26f * density;
        yBot = h - 26f * density;
        trackH = Math.max(1f, yBot - yTop);
        thumbR = 9f * density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (trackH <= 1f) return;

        float yCenter = multToY(1.0f);
        canvas.drawLine(xLeft - 5f * density, multToY(0.5f), xRight + 5f * density, multToY(0.5f), tickPaint);
        canvas.drawLine(xLeft - 11f * density, yCenter, xRight + 11f * density, yCenter, tickPaint);
        canvas.drawLine(xLeft - 5f * density, multToY(2.0f), xRight + 5f * density, multToY(2.0f), tickPaint);

        canvas.drawLine(xLeft, yTop, xLeft, yBot, trackPaint);
        canvas.drawLine(xRight, yTop, xRight, yBot, trackPaint);

        float ySpeed = multToY(displaySpeed);
        float yPitchDisplay = linked ? ySpeed : multToY(displayPitch);
        if (mergeFrac > 0f && mergeFrac < 1f && linked) {
            float yOldPitch = multToY(animPitchFrom);
            yPitchDisplay = yOldPitch + (ySpeed - yOldPitch) * mergeFrac;
        }

        if (Math.abs(ySpeed - yCenter) > 1f) {
            canvas.drawLine(xLeft, yCenter, xLeft, ySpeed, activeTrackPaint);
        }
        if (Math.abs(yPitchDisplay - yCenter) > 1f) {
            canvas.drawLine(xRight, yCenter, xRight, yPitchDisplay, activeTrackPaint);
        }

        canvas.drawText(String.format(Locale.ROOT, "%.2fx", speed), xLeft, 15f * density, valPaint);
        canvas.drawText(String.format(Locale.ROOT, "%.2fx", pitch), xRight, 15f * density, valPaint);

        canvas.drawText(speedLabel, xLeft, yBot + 18f * density, lblPaint);
        canvas.drawText(pitchLabel, xRight, yBot + 18f * density, lblPaint);

        float r = thumbR * (1.0f + 0.14f * pressFrac);
        if (mergeFrac <= 0.01f) {
            drawThumbKnob(canvas, xLeft, ySpeed, r, dragMode == 1);
            drawThumbKnob(canvas, xRight, yPitchDisplay, r, dragMode == 2);
        } else if (mergeFrac >= 0.99f) {
            mergedRect.set(xLeft - r, ySpeed - r, xRight + r, ySpeed + r);
            if (pressFrac > 0.02f) {
                int ga = Math.round(48 * pressFrac);
                glowPaint.setColor((ACCENT & 0x00FFFFFF) | (ga << 24));
                canvas.drawRoundRect(
                        mergedRect.left - 4f * density, mergedRect.top - 4f * density,
                        mergedRect.right + 4f * density, mergedRect.bottom + 4f * density,
                        r + 4f * density, r + 4f * density, glowPaint);
            }
            canvas.drawRoundRect(mergedRect, r, r, thumbPaint);
            float midX = (xLeft + xRight) * 0.5f;
            float pillInW = (xRight - xLeft) * 0.42f;
            mergedRect.set(midX - pillInW, ySpeed - r * 0.34f, midX + pillInW, ySpeed + r * 0.34f);
            canvas.drawRoundRect(mergedRect, r * 0.34f, r * 0.34f, thumbCorePaint);
        } else {
            float leftRightEdge = (xLeft + r) + ((xRight + r) - (xLeft + r)) * mergeFrac;
            float rightLeftEdge = (xRight - r) + ((xLeft - r) - (xRight - r)) * mergeFrac;
            leftThumbRect.set(xLeft - r, ySpeed - r, leftRightEdge, ySpeed + r);
            rightThumbRect.set(rightLeftEdge, yPitchDisplay - r, xRight + r, yPitchDisplay + r);
            canvas.drawRoundRect(leftThumbRect, r, r, thumbPaint);
            canvas.drawRoundRect(rightThumbRect, r, r, thumbPaint);

            float coreR = r * 0.38f;
            float lx = xLeft + ((xLeft + xRight) * 0.5f - xLeft) * mergeFrac;
            float rx = xRight + ((xLeft + xRight) * 0.5f - xRight) * mergeFrac;
            canvas.drawCircle(lx, ySpeed, coreR, thumbCorePaint);
            canvas.drawCircle(rx, yPitchDisplay, coreR, thumbCorePaint);
        }
    }

    private void drawThumbKnob(Canvas canvas, float x, float y, float r, boolean active) {
        if (active && pressFrac > 0.02f) {
            int ga = Math.round(52 * pressFrac);
            glowPaint.setColor((ACCENT & 0x00FFFFFF) | (ga << 24));
            canvas.drawCircle(x, y, r * 1.5f, glowPaint);
        }
        canvas.drawCircle(x, y, r, thumbPaint);
        canvas.drawCircle(x, y, r * 0.40f, thumbCorePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                downX = event.getX();
                downY = event.getY();
                moved = false;
                if (linked) {
                    dragMode = 3;
                } else {
                    dragMode = (downX < (xLeft + xRight) * 0.5f) ? 1 : 2;
                }
                lastNotifiedStep = dragMode == 2 ? pitch : speed;
                applyYContinuous(downY);
                startAnim();
                return true;

            case MotionEvent.ACTION_MOVE:
                if (dragMode == 0) return false;
                if (!moved && Math.hypot(event.getX() - downX, event.getY() - downY) > 4f * density) {
                    moved = true;
                }
                applyYContinuous(event.getY());
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                boolean wasMoved = moved;
                int mode = dragMode;
                dragMode = 0;
                moved = false;
                if (!wasMoved && event.getActionMasked() == MotionEvent.ACTION_UP) {
                    long now = SystemClock.uptimeMillis();
                    if (now - lastTapAt < 280L) {
                        lastTapAt = 0L;
                        if (mode == 3) {
                            speed = 1.0f;
                            pitch = 1.0f;
                        } else if (mode == 1) {
                            speed = 1.0f;
                        } else if (mode == 2) {
                            pitch = 1.0f;
                        }
                        tick();
                        if (listener != null) listener.onValuesChanged(speed, pitch);
                    } else {
                        lastTapAt = now;
                    }
                }
                targetSpeedVis = speed;
                targetPitchVis = pitch;
                PlaybackBridge.commitSpeedAndPitch();
                startAnim();
                return true;

            default:
                return super.onTouchEvent(event);
        }
    }

    private void applyYContinuous(float y) {
        float continuous = yToMult(y);
        float val = snapStep(continuous);
        if (Math.abs(val - 1.0f) <= 0.02f) {
            val = 1.0f;
            continuous = 1.0f;
        } else if (Math.abs(val - 0.5f) <= 0.012f) {
            val = 0.5f;
        } else if (Math.abs(val - 2.0f) <= 0.03f) {
            val = 2.0f;
        }

        boolean changed = false;
        if (dragMode == 3) {
            targetSpeedVis = continuous;
            targetPitchVis = continuous;
            if (Math.abs(val - speed) > 1e-4f || Math.abs(val - pitch) > 1e-4f) {
                speed = val;
                pitch = val;
                changed = true;
            }
        } else if (dragMode == 1) {
            targetSpeedVis = continuous;
            if (Math.abs(val - speed) > 1e-4f) {
                speed = val;
                changed = true;
            }
        } else if (dragMode == 2) {
            targetPitchVis = continuous;
            if (Math.abs(val - pitch) > 1e-4f) {
                pitch = val;
                changed = true;
            }
        }

        if (changed) {
            if (Math.abs(val - lastNotifiedStep) >= 0.02f || val == 1.0f) {
                lastNotifiedStep = val;
                tick();
            }
            if (listener != null) listener.onValuesChanged(speed, pitch);
        }
        startAnim();
    }

    private float multToY(float m) {
        double log = Math.log(clamp(m)) / Math.log(2.0);
        float norm = (float) ((LOG_MAX - log) / (LOG_MAX - LOG_MIN));
        return yTop + norm * trackH;
    }

    private float yToMult(float y) {
        float norm = Math.max(0f, Math.min(1f, (y - yTop) / trackH));
        double log = LOG_MAX - norm * (LOG_MAX - LOG_MIN);
        return clamp((float) Math.pow(2.0, log));
    }

    private static float clamp(float v) {
        return Math.max(MIN_MULT, Math.min(MAX_MULT, v));
    }

    private static float snapStep(float v) {
        return clamp(Math.round(v * 100f) / 100f);
    }

    private void tick() {
        long now = SystemClock.uptimeMillis();
        if (now - lastHapticAt < 28L) return;
        lastHapticAt = now;
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }
}