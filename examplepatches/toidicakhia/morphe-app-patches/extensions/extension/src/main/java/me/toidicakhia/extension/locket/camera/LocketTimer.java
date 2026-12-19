// Camera self-timer: small button in the preview's bottom-right corner.
// Tap starts a countdown (selected duration); long-press cycles
// 3s -> 5s -> 10s. When the countdown finishes a tap is dispatched at
// the shutter button's location.
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.view.InputDevice;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayDeque;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketTimer {

    private static final String TAG = "LocketTimer";
    private static final Object BUTTON_TAG = new Object();
    private static final Object COUNTDOWN_TAG = new Object();

    private static final class MainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static volatile boolean countdownRunning;

    private LocketTimer() {
    }

    public static void apply(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null
                || !LocketSettings.CAMERA_TIMER_ENABLED.isApplied()) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof FrameLayout)) {
            return;
        }
        FrameLayout decor = (FrameLayout) decorView;
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (decor.findViewWithTag(BUTTON_TAG) == null) {
                TextView button = createTimerButton(activity);
                float density = activity.getResources().getDisplayMetrics().density;
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        (int) (44 * density), (int) (44 * density),
                        Gravity.RIGHT | Gravity.TOP);
                params.setMargins(0, 0, (int) (12 * density), (int) (200 * density));
                ViewTreeObserver.OnGlobalLayoutListener layoutListener = () -> syncVisibility(decor);
                button.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    private ViewTreeObserver observedTree;

                    @Override
                    public void onViewAttachedToWindow(View v) {
                        ViewTreeObserver vto = decor.getViewTreeObserver();
                        if (vto != null && vto.isAlive()) {
                            vto.addOnGlobalLayoutListener(layoutListener);
                            observedTree = vto;
                        }
                    }

                    @Override
                    public void onViewDetachedFromWindow(View v) {
                        ViewTreeObserver vto = observedTree != null && observedTree.isAlive()
                                ? observedTree : decor.getViewTreeObserver();
                        if (vto != null && vto.isAlive()) {
                            vto.removeOnGlobalLayoutListener(layoutListener);
                        }
                        observedTree = null;
                    }
                });
                decor.addView(button, params);
            }
            syncVisibility(decor);
        });
    }

    /**
     * Re-syncs button visibility/position; called from the Extra dialog.
     */
    public static void refresh(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (decor instanceof ViewGroup) {
                syncVisibility((ViewGroup) decor);
            }
        });
    }

    private static void syncVisibility(ViewGroup decor) {
        View button = decor.findViewWithTag(BUTTON_TAG);
        if (button == null) {
            return;
        }
        Rect preview = LocketCameraControls.findPreviewRect(decor, button);
        boolean show = LocketSettings.CAMERA_TIMER_ENABLED.isActive() && preview != null;
        button.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show && button.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            float density = button.getResources().getDisplayMetrics().density;
            int margin = (int) (12 * density);
            int size = (int) (44 * density);
            FrameLayout.LayoutParams params =
                    (FrameLayout.LayoutParams) button.getLayoutParams();
            int[] location = new int[2];
            decor.getLocationInWindow(location);
            int right = computeRightMargin(decor.getWidth(), location[0], preview.right, margin);
            int top = preview.top - location[1] + preview.height() - margin - size;
            if (params.rightMargin != right || params.topMargin != top) {
                params.gravity = Gravity.RIGHT | Gravity.TOP;
                params.setMargins(0, top, right, 0);
                button.setLayoutParams(params);
            }
        }
        if (button instanceof TextView) {
            ((TextView) button).setText(LocketSettings.TIMER_SECONDS.get() + "s");
        }
    }

    static int computeRightMargin(int decorWidth, int decorLocX, int previewRight, int margin) {
        return Math.max(0, decorWidth - (previewRight - decorLocX) + margin);
    }

    private static TextView createTimerButton(Activity activity) {
        TextView button = new TextView(activity);
        button.setTag(BUTTON_TAG);
        button.setText(LocketSettings.TIMER_SECONDS.get() + "s");
        button.setTextSize(13);
        button.setTextColor(0xFFFFFFFF);
        button.setGravity(Gravity.CENTER);
        float density = activity.getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable background =
                new android.graphics.drawable.GradientDrawable();
        background.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        background.setColor(0xB3000000);
        background.setStroke(Math.max(1, (int) (2 * density)), 0xFFFFFFFF);
        button.setBackground(background);
        button.setClickable(true);
        button.setOnClickListener(view -> startCountdown(activity));
        button.setOnLongClickListener(view -> {
            int current = LocketSettings.TIMER_SECONDS.get();
            int next = current == 3 ? 5 : current == 5 ? 10 : 3;
            LocketSettings.TIMER_SECONDS.set(activity, next);
            ((TextView) view).setText(next + "s");
            LocketLogger.d(TAG, "Timer duration set to " + next + "s");
            return true;
        });
        return button;
    }

    private static void startCountdown(Activity activity) {
        if (countdownRunning || activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof FrameLayout)) {
            return;
        }
        countdownRunning = true;
        final int seconds = LocketSettings.TIMER_SECONDS.get();
        FrameLayout decor = (FrameLayout) decorView;
        TextView display = new TextView(activity);
        display.setTag(COUNTDOWN_TAG);
        display.setTextSize(72);
        display.setTextColor(0xFFFFFFFF);
        display.setGravity(Gravity.CENTER);
        display.setClickable(false);
        decor.addView(display, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        long deadline = SystemClock.uptimeMillis() + seconds * 1000L;
        Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    countdownRunning = false;
                    return;
                }
                long remaining = deadline - SystemClock.uptimeMillis();
                if (remaining <= 0) {
                    decor.removeView(display);
                    countdownRunning = false;
                    dispatchShutterTap(activity);
                    return;
                }
                display.setText(String.valueOf((remaining + 999) / 1000));
                MainHandlerHolder.INSTANCE.postDelayed(this, 120);
            }
        };
        tick.run();
    }

    private static void dispatchShutterTap(Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) {
                return;
            }
            View decor = activity.getWindow().getDecorView();
            if (decor == null) {
                return;
            }
            View shutter = findShutterCandidate(decor);
            float x;
            float y;
            if (shutter != null) {
                int[] location = new int[2];
                shutter.getLocationInWindow(location);
                x = location[0] + shutter.getWidth() / 2f;
                y = location[1] + shutter.getHeight() / 2f;
            } else {
                // Fallback: centre of the shutter row below the preview.
                Rect preview = LocketCameraControls.findPreviewRect(decor, null);
                x = decor.getWidth() / 2f;
                if (preview != null && preview.bottom < decor.getHeight() * 0.9f) {
                    y = preview.bottom + (decor.getHeight() - preview.bottom) * 0.30f;
                } else {
                    y = decor.getHeight() * 0.722f;
                }
            }
            long now = SystemClock.uptimeMillis();
            MotionEvent down = null;
            MotionEvent up = null;
            try {
                down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
                up = MotionEvent.obtain(now, now + 60, MotionEvent.ACTION_UP, x, y, 0);
                down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
                up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
                decor.dispatchTouchEvent(down);
                decor.dispatchTouchEvent(up);
            } finally {
                if (down != null) {
                    down.recycle();
                }
                if (up != null) {
                    up.recycle();
                }
            }
            LocketLogger.d(TAG, "Timer tap dispatched at " + (int) x + "," + (int) y);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Timer shutter tap failed", error);
        }
    }

    private static View findShutterCandidate(View root) {
        View best = null;
        long bestArea = 0;
        ArrayDeque<View> stack = new ArrayDeque<>();
        stack.push(root);
        Rect visible = new Rect();
        while (!stack.isEmpty()) {
            View view = stack.pop();
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    stack.push(group.getChildAt(i));
                }
            }
            if (!view.isClickable() || !view.isShown()
                    || !view.getGlobalVisibleRect(visible) || visible.isEmpty()) {
                continue;
            }
            int size = Math.min(visible.width(), visible.height());
            long area = (long) visible.width() * visible.height();
            // Shutter is a squarish button in the lower centre of the screen.
            float centerX = visible.centerX() / (float) Math.max(1, root.getWidth());
            if (size >= 80 && size <= 400 && area > bestArea
                    && centerX > 0.35f && centerX < 0.65f
                    && visible.centerY() > root.getHeight() * 0.55f) {
                bestArea = area;
                best = view;
            }
        }
        return best;
    }
}
