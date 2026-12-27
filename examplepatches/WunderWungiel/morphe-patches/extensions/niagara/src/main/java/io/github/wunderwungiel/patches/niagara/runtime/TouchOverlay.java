package io.github.wunderwungiel.patches.niagara.runtime;

import android.accessibilityservice.AccessibilityService;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowInsets;
import android.view.WindowManager;

/**
 * Transparent window that catches touches during One UI's closing animation and hands them to Niagara.
 *
 * <p>Accessibility overlays sit above the input consumer that One UI puts over the home app. This one is shown
 * when the swipe home reaches Niagara and removed once Niagara has window focus. It needs Niagara's accessibility
 * service to be on. All methods run on the main thread.
 *
 * <p>A tap may start an app, which One UI would keep hidden until its animation ends. The overlay therefore holds
 * back the end of a tap until {@link ClosingAnimation} has ended the animation and Niagara has focus.
 */
public final class TouchOverlay extends View implements Runnable {
    private static final String TAG = "NiagaraTouchOverlay";
    /** Removes the overlay if focus never arrives; it normally does after about 800 ms. */
    private static final long TIMEOUT_MS = 1500;
    /** Height left free at the top: heads-up notifications sit there, below this window. */
    private static final int TOP_GAP_DP = 200;
    /** Passes a held tap on if focus does not arrive; it normally does after about 50 ms. */
    private static final long TAP_TIMEOUT_MS = 150;
    /** Longer presses are never held back. See {@link #maxTapMs()}. */
    private static final long MAX_TAP_MS = 300;
    /** Time left between passing on a held tap and the system's long press. */
    private static final long LONG_PRESS_MARGIN_MS = 50;

    private static AccessibilityService service;
    private static TouchOverlay current;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Activity home;
    private final WindowManager windows;
    private final Runnable tapTimeout = this::finishTap;
    private MotionEvent heldUp;
    private boolean tapping;
    private float downX;
    private float downY;
    private boolean fingerDown;
    private boolean removeWhenLifted;

    private TouchOverlay(AccessibilityService service, Activity home) {
        super(service);
        this.home = home;
        this.windows = (WindowManager) service.getSystemService(Context.WINDOW_SERVICE);
    }

    /** Called at the start of {@code LockScreenService.onServiceConnected}. */
    public static void onServiceConnected(AccessibilityService connected) {
        try {
            service = connected;
            ClosingAnimation.restore(connected);
            TouchSetup.onServiceConnected(connected);
        } catch (Throwable error) {
            Log.w(TAG, "Cannot use the accessibility service", error);
        }
    }

    /** Called at the start of {@code LockScreenService.onUnbind}. */
    public static void onServiceUnbind(AccessibilityService unbound, Intent intent) {
        try {
            if (service == unbound) {
                if (current != null) {
                    current.remove();
                }
                service = null;
            }
        } catch (Throwable error) {
            Log.w(TAG, "Cannot stop using the accessibility service", error);
        }
    }

    /** Called at the start of {@code HomeActivity.onWindowFocusChanged}. */
    public static void onHomeFocusChanged(Activity home, boolean hasFocus) {
        try {
            TouchSetup.onHomeFocusChanged(home, hasFocus);
            if (!hasFocus) {
                return;
            }
            TouchOverlay overlay = current;
            if (overlay != null && overlay.home == home) {
                // Finishing the tap may already remove the overlay and clear `current`.
                overlay.finishTap();
                overlay.run();
            }
            // Covers a fresh start after a crash, when neither the service nor a Home intent arrives.
            ClosingAnimation.restore(home);
        } catch (Throwable error) {
            Log.w(TAG, "Cannot handle the focus change", error);
        }
    }

    /** Called at the start of {@code HomeActivity.onPause}: another app is coming to the front. */
    public static void onHomePause(Activity home) {
        try {
            if (current != null && current.home == home) {
                current.remove();
            }
        } catch (Throwable error) {
            Log.w(TAG, "Cannot handle the pause", error);
        }
    }

    static boolean isConnected() {
        return service != null;
    }

    /** Returns false when the overlay cannot be used, so that the caller can fall back. */
    static boolean show(Activity home) {
        if (service == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R || isRotated()) {
            return false;
        }
        if (current != null) {
            current.remove();
        }
        try {
            TouchOverlay overlay = new TouchOverlay(service, home);
            overlay.windows.addView(overlay, layout(home));
            current = overlay;
            overlay.handler.postDelayed(overlay, TIMEOUT_MS);
            return true;
        } catch (Throwable error) {
            Log.w(TAG, "Cannot show the overlay", error);
            return false;
        }
    }

    /** One UI hides the overlay until it has rotated the display back, so it is no use after a landscape app. */
    private static boolean isRotated() {
        // The service's view of the display: HomeActivity may already be told the rotation it will get.
        WindowManager windows = (WindowManager) service.getSystemService(Context.WINDOW_SERVICE);
        return windows.getDefaultDisplay().getRotation() != Surface.ROTATION_0;
    }

    private static WindowManager.LayoutParams layout(Activity home) {
        int gap = Math.round(TOP_GAP_DP * home.getResources().getDisplayMetrics().density);
        int height = home.getWindow().getDecorView().getHeight() - gap;
        if (height <= 0) {
            throw new IllegalStateException("Niagara has no usable height");
        }
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, height,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.BOTTOM | Gravity.LEFT;
        params.setTitle("NiagaraTouchOverlay");
        // Leave the status bar and the gesture bar to the system, even while they are hidden.
        // Not systemBars(), which newer Android versions extend with overlays of the system.
        params.setFitInsetsTypes(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars()
                | WindowInsets.Type.captionBar());
        params.setFitInsetsIgnoringVisibility(true);
        return params;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_OUTSIDE) {
            // A touch on the status bar, a heads-up notification or the gesture bar. This window would also
            // cover the notification shade.
            run();
            return true;
        }
        finishTap();
        if (current != this) {
            // Finishing the tap removed this window, so the end of a new gesture would never arrive.
            return true;
        }
        trackTap(event, action);
        // With focus the closing animation is over, and no focus change would release a held tap.
        if (action == MotionEvent.ACTION_UP && tapping && !home.hasWindowFocus() && ClosingAnimation.end(home)) {
            heldUp = MotionEvent.obtain(event);
            handler.postDelayed(tapTimeout, TAP_TIMEOUT_MS);
            return true;
        }
        fingerDown = action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL;
        forward(event);
        if (!fingerDown && removeWhenLifted) {
            remove();
        }
        return true;
    }

    /** Keeps {@link #tapping} true while the gesture is a short press of one finger that stays in place. */
    private void trackTap(MotionEvent event, int action) {
        if (action == MotionEvent.ACTION_DOWN) {
            tapping = true;
            downX = event.getX();
            downY = event.getY();
            return;
        }
        int slop = ViewConfiguration.get(home).getScaledTouchSlop();
        tapping &= event.getPointerCount() == 1
                && Math.abs(event.getX() - downX) <= slop && Math.abs(event.getY() - downY) <= slop
                && event.getEventTime() - event.getDownTime() <= maxTapMs();
    }

    /** Holding back a tap must not make it last as long as the system's long press, which users can shorten. */
    private static long maxTapMs() {
        return Math.min(MAX_TAP_MS,
                ViewConfiguration.getLongPressTimeout() - TAP_TIMEOUT_MS - LONG_PRESS_MARGIN_MS);
    }

    /** Restores the animations and passes on the held end of a tap, if there is one. */
    private void finishTap() {
        if (heldUp == null) {
            return;
        }
        MotionEvent up = heldUp;
        heldUp = null;
        handler.removeCallbacks(tapTimeout);
        ClosingAnimation.restore(home);
        fingerDown = false;
        forward(up);
        up.recycle();
        if (removeWhenLifted) {
            remove();
        }
    }

    private void forward(MotionEvent event) {
        View target = home.getWindow().getDecorView();
        int[] from = new int[2];
        int[] to = new int[2];
        getLocationOnScreen(from);
        target.getLocationOnScreen(to);
        MotionEvent copy = MotionEvent.obtain(event);
        try {
            copy.offsetLocation(from[0] - to[0], from[1] - to[1]);
            target.dispatchTouchEvent(copy);
        } finally {
            copy.recycle();
        }
    }

    /** Removes the overlay, but not under a finger: that would cut the gesture short. */
    @Override
    public void run() {
        if (fingerDown) {
            removeWhenLifted = true;
        } else {
            remove();
        }
    }

    private void remove() {
        if (current != this) {
            return;
        }
        current = null;
        handler.removeCallbacks(this);
        handler.removeCallbacks(tapTimeout);
        if (heldUp != null) {
            // The finger still counts as down, so Niagara gets a cancel below.
            heldUp.recycle();
            heldUp = null;
            ClosingAnimation.restore(home);
        }
        try {
            if (fingerDown) {
                fingerDown = false;
                long now = SystemClock.uptimeMillis();
                MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0, 0, 0);
                home.getWindow().getDecorView().dispatchTouchEvent(cancel);
                cancel.recycle();
            }
        } catch (Throwable error) {
            // Removing the window matters more: left behind, it would swallow touches in every app.
            Log.w(TAG, "Cannot cancel the gesture", error);
        } finally {
            removeWindow();
        }
    }

    private void removeWindow() {
        try {
            windows.removeViewImmediate(this);
        } catch (Throwable error) {
            // Expected when the system already removed the window along with the service.
            Log.w(TAG, "Cannot remove the overlay", error);
        }
    }
}
