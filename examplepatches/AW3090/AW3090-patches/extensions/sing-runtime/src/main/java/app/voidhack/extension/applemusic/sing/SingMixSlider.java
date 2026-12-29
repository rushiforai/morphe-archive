package app.voidhack.extension.applemusic.sing;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;
import android.widget.SeekBar;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

final class SingMixSlider extends View {
    private static final int MIN_MIX = -100;
    private static final int MAX_MIX = 100;
    private static final int MIX_STEP = 10;
    private static final int NO_POINTER = -1;

    final int touchSize;
    final int expandedWidth;
    final int expandedHeight;
    private final int restingSize;
    private final int activeHeight;
    private final int touchSlop;
    private final float density;
    private final int trackColor;
    private final int fillColor;
    private final Drawable lightMic;
    private final Drawable darkMic;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF track = new RectF();
    private final ValueAnimator morph = ValueAnimator.ofFloat(0f, 1f);

    private IntConsumer listener;
    private Consumer<Boolean> trackingListener;
    private boolean available;
    private int mix;
    private int pointer = NO_POINTER;
    private boolean dragging;
    private boolean moved;
    private float startX;
    private float startY;
    private int startMix;
    // 0 = off, 1 = active, 2 = dragging.
    private float shape;
    private int targetShape;
    private float fill = 1f;
    private float startShape;
    private float startFill;

    SingMixSlider(Context context, int icon, int trackColor, int fillColor) {
        super(context);
        this.trackColor = trackColor;
        this.fillColor = fillColor;
        density = getResources().getDisplayMetrics().density;
        boolean tablet = getResources().getConfiguration().smallestScreenWidthDp >= 600;
        restingSize = dp(tablet ? 50 : 36);
        touchSize = dp(tablet ? 58 : 48);
        activeHeight = dp(tablet ? 96 : 78);
        expandedWidth = dp(tablet ? 88 : 72);
        expandedHeight = dp(tablet ? 184 : 156);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        lightMic = context.getDrawable(icon).mutate();
        lightMic.setTint(fillColor);
        darkMic = context.getDrawable(icon).mutate();
        darkMic.setTint(0xff29272b);

        morph.setInterpolator(new DecelerateInterpolator());
        morph.addUpdateListener(animator -> {
            float progress = (float) animator.getAnimatedValue();
            shape = lerp(startShape, targetShape, progress);
            if (!dragging) fill = lerp(startFill, targetFill(), progress);
            updateBounds();
        });
        setFocusable(true);
        setClickable(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    void setOnMixChanged(IntConsumer listener) {
        this.listener = listener;
    }

    void setOnTrackingChanged(Consumer<Boolean> listener) {
        trackingListener = listener;
    }

    boolean isTracking() {
        return pointer != NO_POINTER && available;
    }

    void sync(boolean canAdjust, int value) {
        if (available == canAdjust && value == mix) return;
        if (available && !canAdjust) stopTracking();
        available = canAdjust;
        mix = value;
        updateShape();
        if (!morph.isRunning() || dragging) fill = targetFill();
        invalidate();
    }

    private float targetFill() {
        return targetShape == 0 ? 1f : (mix - MIN_MIX) / (float) (MAX_MIX - MIN_MIX);
    }

    private void updateShape() {
        int next = dragging ? 2 : (available && mix != 0 ? 1 : 0);
        if (next == targetShape) return;
        morph.cancel();
        startShape = shape;
        startFill = fill;
        targetShape = next;
        if (!isShown() || !isLaidOut()) {
            shape = next;
            fill = targetFill();
            updateBounds();
            return;
        }
        morph.setDuration(dragging ? 180 : 260);
        morph.start();
    }

    private static float lerp(float from, float to, float fraction) {
        return from + (to - from) * fraction;
    }

    private int dp(int size) {
        return Math.round(size * density);
    }

    private void updateBounds() {
        ViewGroup.LayoutParams params = getLayoutParams();
        if (params == null) return;
        float expansion = Math.max(0f, shape - 1f);
        int width = Math.round(lerp(touchSize, expandedWidth, expansion));
        int height = Math.round(shape <= 1f ? lerp(touchSize, activeHeight, shape)
                : lerp(activeHeight, expandedHeight, expansion));
        if (params.width != width || params.height != height) {
            params.width = width;
            params.height = height;
            setLayoutParams(params);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float expansion = Math.max(0f, shape - 1f);
        float inset = (touchSize - restingSize) / 2f * (1f - expansion);
        track.set(inset, inset, getWidth() - inset, getHeight() - inset);
        float radius = lerp(dp(11), dp(24), expansion);
        paint.setColor(trackColor);
        canvas.drawRoundRect(track, radius, radius, paint);

        float boundary = track.bottom - track.height() * fill;
        int iconSize = Math.round(lerp(restingSize, dp(52), expansion));
        int left = Math.round(track.centerX() - iconSize / 2f);
        int bottom = Math.round(track.bottom - dp(3) * expansion);
        lightMic.setBounds(left, bottom - iconSize, left + iconSize, bottom);
        lightMic.draw(canvas);

        int save = canvas.save();
        clip.rewind();
        clip.addRoundRect(track, radius, radius, Path.Direction.CW);
        canvas.clipPath(clip);
        canvas.clipRect(track.left, boundary, track.right, track.bottom);
        paint.setColor(fillColor);
        float opacity = Math.min(1f, shape);
        paint.setAlpha(Math.round(paint.getAlpha() * opacity));
        canvas.drawRect(track, paint);
        darkMic.setBounds(lightMic.getBounds());
        darkMic.setAlpha(Math.round(255 * opacity));
        darkMic.draw(canvas);
        canvas.restoreToCount(save);
        if (expansion > 0f) {
            paint.setColor(0x9b8b878d);
            paint.setAlpha(Math.round(paint.getAlpha() * expansion));
            canvas.drawRoundRect(track.centerX() - dp(6), track.centerY() - density / 2,
                    track.centerX() + dp(6), track.centerY() + density / 2, density, density, paint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pointer = event.getPointerId(0);
                startX = rawX(event, 0);
                startY = rawY(event, 0);
                startMix = mix;
                moved = false;
                setPressed(true);
                if (available) {
                    ViewParent parent = getParent();
                    if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                    if (trackingListener != null) trackingListener.accept(true);
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                updatePointer(event);
                return pointer != NO_POINTER;
            case MotionEvent.ACTION_POINTER_UP:
                int lifted = event.getActionIndex();
                if (pointer == event.getPointerId(lifted)) {
                    int replacement = lifted == 0 ? 1 : 0;
                    pointer = event.getPointerId(replacement);
                    startY = rawY(event, replacement);
                    startX = rawX(event, replacement);
                    startMix = mix;
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (pointer == NO_POINTER) return false;
                updatePointer(event);
                boolean click = !moved;
                stopTracking();
                if (click) performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                stopTracking();
                return true;
            default:
                return pointer != NO_POINTER;
        }
    }

    private static float rawX(MotionEvent event, int index) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return event.getRawX(index);
        return event.getRawX() + (event.getX(index) - event.getX(0));
    }

    private static float rawY(MotionEvent event, int index) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return event.getRawY(index);
        return event.getRawY() + (event.getY(index) - event.getY(0));
    }

    private void updatePointer(MotionEvent event) {
        int index = event.findPointerIndex(pointer);
        if (index < 0) return;
        float y = rawY(event, index);
        float delta = startY - y;
        if (Math.abs(delta) > touchSlop) {
            moved = true;
            if (available && !dragging) {
                dragging = true;
                updateShape();
                fill = targetFill();
            }
        }
        if (Math.abs(rawX(event, index) - startX) > touchSlop) moved = true;
        if (dragging) {
            float value = startMix + delta * (MAX_MIX - MIN_MIX) / expandedHeight;
            if (value < MIN_MIX || value > MAX_MIX) {
                // Reverse immediately after dragging past an endpoint.
                startY = y;
                startMix = value < MIN_MIX ? MIN_MIX : MAX_MIX;
                changeMix(startMix);
            } else {
                int rounded = Math.round(value);
                changeMix(Math.abs(rounded) < 4 ? 0 : rounded);
            }
        }
    }

    private void stopTracking() {
        if (pointer == NO_POINTER) return;
        pointer = NO_POINTER;
        dragging = false;
        setPressed(false);
        ViewParent parent = getParent();
        if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
        updateShape();
        if (available && trackingListener != null) trackingListener.accept(false);
    }

    @Override
    protected void onDetachedFromWindow() {
        stopTracking();
        morph.cancel();
        shape = targetShape;
        fill = targetFill();
        updateBounds();
        super.onDetachedFromWindow();
    }

    private boolean changeMix(int value) {
        int bounded = Math.min(MAX_MIX, Math.max(MIN_MIX, value));
        if (bounded == mix || listener == null) return false;
        listener.accept(bounded);
        return true;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (available && isEnabled()) {
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP && changeMix(mix + MIX_STEP)) return true;
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && changeMix(mix - MIX_STEP)) return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return available ? SeekBar.class.getName() : android.widget.Button.class.getName();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (!available) return;
        info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, MIN_MIX, MAX_MIX, mix));
        if (!isEnabled()) return;
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);
        if (mix < MAX_MIX) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        if (mix > MIN_MIX) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle args) {
        if (available && isEnabled()) {
            if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) return changeMix(mix + MIX_STEP);
            if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) return changeMix(mix - MIX_STEP);
            if (action == AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.getId()
                    && args != null && args.containsKey(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)) {
                float requested = args.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE);
                return Float.isFinite(requested) && changeMix(Math.round(requested));
            }
        }
        return super.performAccessibilityAction(action, args);
    }

}
