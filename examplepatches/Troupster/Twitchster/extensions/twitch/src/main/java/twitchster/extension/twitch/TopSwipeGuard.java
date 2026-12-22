package twitchster.extension.twitch;

import android.app.Activity;
import android.content.res.Configuration;
import android.os.Build;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.KeyboardShortcutGroup;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import java.util.List;

/**
 * In landscape, a drag that starts at the top edge of the screen is the system's (it brings
 * down the status bar and the notifications). Twitch gets the same touches, so a swipe
 * gesture added to the player by a patch (volume, brightness) reacts to them as well.
 *
 * A tap with three fingers, anywhere in the app, opens Twitchster's settings.
 *
 * The window's callback is wrapped: a touch that goes down in the top strip is passed on as
 * usual, so taps still work, but once it moves down a little the app is sent a cancel and the
 * rest of that gesture is kept from it.
 */
final class TopSwipeGuard implements Window.Callback {
    private final Activity activity;
    private final Window.Callback inner;
    private boolean fromTop;
    private boolean taken;
    private float downY;
    final PlayerSwipes swipes;

    private TopSwipeGuard(Activity activity, Window.Callback inner) {
        this.activity = activity;
        this.inner = inner;
        this.swipes = new PlayerSwipes(activity);
    }

    /** The swipes of [activity]'s window, or null. */
    static PlayerSwipes swipesOf(Activity activity) {
        Window window = activity.getWindow();
        Window.Callback callback = window != null ? window.getCallback() : null;
        return callback instanceof TopSwipeGuard ? ((TopSwipeGuard) callback).swipes : null;
    }

    static void install(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) return;
        Window.Callback callback = window.getCallback();
        if (callback == null || callback instanceof TopSwipeGuard) return;
        window.setCallback(new TopSwipeGuard(activity, callback));
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        try {
            int action = event.getActionMasked();
            if (Tweaks.purpleHome) DragWatch.touch(event);
            if (action == MotionEvent.ACTION_POINTER_DOWN && event.getPointerCount() == 3) {
                SettingsDialog.show(activity);
            }
            boolean guard = Tweaks.topSwipeGuard && Settings.on(Settings.TOP_SWIPE);
            // A drag from the top edge stays the system's, so the swipes never start there.
            boolean edge = action == MotionEvent.ACTION_DOWN && isLandscape() && event.getY() <= stripHeight();
            if (!edge && !taken && swipes.handle(event, () -> sendCancel(event))) return true;
            if (!guard) return inner.dispatchTouchEvent(event);
            if (action == MotionEvent.ACTION_DOWN) {
                taken = false;
                downY = event.getY();
                fromTop = isLandscape() && downY <= stripHeight();
            } else if (taken) {
                return true;
            } else if (fromTop && action == MotionEvent.ACTION_MOVE
                    && event.getY() - downY > 4 * activity.getResources().getDisplayMetrics().density) {
                taken = true;
                MotionEvent cancel = MotionEvent.obtain(event);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                try {
                    inner.dispatchTouchEvent(cancel);
                } finally {
                    cancel.recycle();
                }
                return true;
            }
        } catch (Throwable ignored) {
        }
        return inner.dispatchTouchEvent(event);
    }

    private void sendCancel(MotionEvent event) {
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        try {
            inner.dispatchTouchEvent(cancel);
        } finally {
            cancel.recycle();
        }
    }

    private boolean isLandscape() {
        return activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    /** The status bar's height, shown or hidden, and at least 24dp. */
    private float stripHeight() {
        float height = 24 * activity.getResources().getDisplayMetrics().density;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsets insets = activity.getWindow().getDecorView().getRootWindowInsets();
            if (insets != null) {
                height = Math.max(height, insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top);
            }
        }
        return height;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        return inner.dispatchKeyEvent(event);
    }

    @Override
    public boolean dispatchKeyShortcutEvent(KeyEvent event) {
        return inner.dispatchKeyShortcutEvent(event);
    }

    @Override
    public boolean dispatchTrackballEvent(MotionEvent event) {
        return inner.dispatchTrackballEvent(event);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) {
        return inner.dispatchGenericMotionEvent(event);
    }

    @Override
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
        return inner.dispatchPopulateAccessibilityEvent(event);
    }

    @Override
    public View onCreatePanelView(int featureId) {
        return inner.onCreatePanelView(featureId);
    }

    @Override
    public boolean onCreatePanelMenu(int featureId, Menu menu) {
        return inner.onCreatePanelMenu(featureId, menu);
    }

    @Override
    public boolean onPreparePanel(int featureId, View view, Menu menu) {
        return inner.onPreparePanel(featureId, view, menu);
    }

    @Override
    public boolean onMenuOpened(int featureId, Menu menu) {
        return inner.onMenuOpened(featureId, menu);
    }

    @Override
    public boolean onMenuItemSelected(int featureId, MenuItem item) {
        return inner.onMenuItemSelected(featureId, item);
    }

    @Override
    public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) {
        inner.onWindowAttributesChanged(attrs);
    }

    @Override
    public void onContentChanged() {
        inner.onContentChanged();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        inner.onWindowFocusChanged(hasFocus);
    }

    @Override
    public void onAttachedToWindow() {
        inner.onAttachedToWindow();
    }

    @Override
    public void onDetachedFromWindow() {
        inner.onDetachedFromWindow();
    }

    @Override
    public void onPanelClosed(int featureId, Menu menu) {
        inner.onPanelClosed(featureId, menu);
    }

    @Override
    public boolean onSearchRequested() {
        return inner.onSearchRequested();
    }

    @Override
    public boolean onSearchRequested(SearchEvent searchEvent) {
        return inner.onSearchRequested(searchEvent);
    }

    @Override
    public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
        return inner.onWindowStartingActionMode(callback);
    }

    @Override
    public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
        return inner.onWindowStartingActionMode(callback, type);
    }

    @Override
    public void onActionModeStarted(ActionMode mode) {
        inner.onActionModeStarted(mode);
    }

    @Override
    public void onActionModeFinished(ActionMode mode) {
        inner.onActionModeFinished(mode);
    }

    @Override
    public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {
        inner.onProvideKeyboardShortcuts(data, menu, deviceId);
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        inner.onPointerCaptureChanged(hasCapture);
    }
}
