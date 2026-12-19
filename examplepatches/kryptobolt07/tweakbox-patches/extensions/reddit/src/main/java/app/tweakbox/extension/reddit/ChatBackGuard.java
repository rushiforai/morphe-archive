package app.tweakbox.extension.reddit;

import android.app.Activity;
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
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.util.List;

/**
 * Intercepts both predictive Back (API 33+ OnBackInvokedDispatcher at PRIORITY_OVERLAY) and
 * KeyEvent.KEYCODE_BACK (3-button/virtual/hardware Back across API 26-36 via Window.Callback)
 * so pressing Back inside a search overlay never leaks through to Reddit's NavStackHostImpl.
 */
final class ChatBackGuard {
    private final Activity activity;
    private final Runnable onBack;
    private Object dispatcher;
    private Object callback;
    private BackWindowCallback windowWrapper;

    ChatBackGuard(Activity activity, Runnable onBack) {
        this.activity = activity;
        this.onBack = onBack;
    }

    void register(View root) {
        if (Build.VERSION.SDK_INT >= 33 && callback == null) {
            OnBackInvokedDispatcher target = root != null ? root.findOnBackInvokedDispatcher() : null;
            if (target == null) target = activity.getOnBackInvokedDispatcher();
            OnBackInvokedCallback invoked = onBack::run;
            target.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, invoked);
            dispatcher = target;
            callback = invoked;
        }
        if (windowWrapper == null) {
            Window window = activity.getWindow();
            Window.Callback existing = window == null ? null : window.getCallback();
            if (existing != null) {
                windowWrapper = new BackWindowCallback(existing, onBack);
                window.setCallback(windowWrapper);
            }
        }
    }

    void unregister() {
        if (Build.VERSION.SDK_INT >= 33 && callback != null) {
            OnBackInvokedDispatcher target = (OnBackInvokedDispatcher) dispatcher;
            if (target != null) {
                target.unregisterOnBackInvokedCallback((OnBackInvokedCallback) callback);
            }
            dispatcher = null;
            callback = null;
        }
        if (windowWrapper != null) {
            windowWrapper.active = false;
            Window window = activity.getWindow();
            if (window != null && window.getCallback() == windowWrapper) {
                window.setCallback(windowWrapper.delegate);
            }
            windowWrapper = null;
        }
    }

    private static final class BackWindowCallback implements Window.Callback {
        final Window.Callback delegate;
        private final Runnable onBack;
        boolean active = true;
        private boolean backDown;

        BackWindowCallback(Window.Callback delegate, Runnable onBack) {
            this.delegate = delegate;
            this.onBack = onBack;
        }

        @Override public boolean dispatchKeyEvent(KeyEvent event) {
            if (active && event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                int action = event.getAction();
                if (action == KeyEvent.ACTION_DOWN) {
                    if (event.getRepeatCount() == 0) backDown = true;
                    return true;
                }
                if (action == KeyEvent.ACTION_UP) {
                    boolean fire = backDown && !event.isCanceled();
                    backDown = false;
                    if (fire) onBack.run();
                    return true;
                }
                return true;
            }
            return delegate.dispatchKeyEvent(event);
        }

        @Override public boolean dispatchKeyShortcutEvent(KeyEvent e) { return delegate.dispatchKeyShortcutEvent(e); }
        @Override public boolean dispatchTouchEvent(MotionEvent e) { return delegate.dispatchTouchEvent(e); }
        @Override public boolean dispatchTrackballEvent(MotionEvent e) { return delegate.dispatchTrackballEvent(e); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent e) { return delegate.dispatchGenericMotionEvent(e); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent e) { return delegate.dispatchPopulateAccessibilityEvent(e); }
        @Override public View onCreatePanelView(int f) { return delegate.onCreatePanelView(f); }
        @Override public boolean onCreatePanelMenu(int f, Menu m) { return delegate.onCreatePanelMenu(f, m); }
        @Override public boolean onPreparePanel(int f, View v, Menu m) { return delegate.onPreparePanel(f, v, m); }
        @Override public boolean onMenuOpened(int f, Menu m) { return delegate.onMenuOpened(f, m); }
        @Override public boolean onMenuItemSelected(int f, MenuItem i) { return delegate.onMenuItemSelected(f, i); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams a) { delegate.onWindowAttributesChanged(a); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int f, Menu m) { delegate.onPanelClosed(f, m); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent e) { return delegate.onSearchRequested(e); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback c) { return delegate.onWindowStartingActionMode(c); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback c, int t) { return delegate.onWindowStartingActionMode(c, t); }
        @Override public void onActionModeStarted(ActionMode m) { delegate.onActionModeStarted(m); }
        @Override public void onActionModeFinished(ActionMode m) { delegate.onActionModeFinished(m); }
        @Override public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {
            delegate.onProvideKeyboardShortcuts(data, menu, deviceId);
        }
        @Override public void onPointerCaptureChanged(boolean hasCapture) { delegate.onPointerCaptureChanged(hasCapture); }
    }
}
