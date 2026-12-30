package app.template.extension.truecaller.glass;

import java.util.List;

import android.annotation.TargetApi;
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

/**
 * Lets Hide on scroll see the main screen's touches (#260). A window's callback is the only place that sees
 * every touch: a page that takes the finger keeps the rest of the drag from all other views. Each call goes
 * to the app's own callback first and its answer is returned as it is; the bar only looks at the touch
 * afterwards. In place only while the bar is attached and the switch is on.
 */
@TargetApi(26) // the two newest callbacks: Android calls them only where they exist
final class TouchWatch implements Window.Callback {

    private final Window.Callback app;

    /** Null once stopped: then this only passes calls on, should another wrapper still hold it. */
    private FloatingNavigationView bar;

    TouchWatch(Window.Callback app, FloatingNavigationView bar) {
        this.app = app;
        this.bar = bar;
    }

    /** Starts watching the window's touches for the bar; null when the window has no callback. */
    static TouchWatch start(Window window, FloatingNavigationView bar) {
        final Window.Callback app = window.getCallback();
        if (app == null) {
            return null;
        }
        final TouchWatch watch = new TouchWatch(app, bar);
        window.setCallback(watch);
        return watch;
    }

    /** Lets go of the bar and gives the window its own callback back, unless something wrapped it since. */
    void stop(Window window) {
        this.bar = null;
        if (window != null && window.getCallback() == this) {
            window.setCallback(this.app);
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        final boolean handled = this.app.dispatchTouchEvent(event);
        final FloatingNavigationView bar = this.bar;
        if (bar != null) {
            bar.onPageTouched(event); // never throws
        }
        return handled;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        return this.app.dispatchKeyEvent(event);
    }

    @Override
    public boolean dispatchKeyShortcutEvent(KeyEvent event) {
        return this.app.dispatchKeyShortcutEvent(event);
    }

    @Override
    public boolean dispatchTrackballEvent(MotionEvent event) {
        return this.app.dispatchTrackballEvent(event);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) {
        return this.app.dispatchGenericMotionEvent(event);
    }

    @Override
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
        return this.app.dispatchPopulateAccessibilityEvent(event);
    }

    @Override
    public View onCreatePanelView(int featureId) {
        return this.app.onCreatePanelView(featureId);
    }

    @Override
    public boolean onCreatePanelMenu(int featureId, Menu menu) {
        return this.app.onCreatePanelMenu(featureId, menu);
    }

    @Override
    public boolean onPreparePanel(int featureId, View view, Menu menu) {
        return this.app.onPreparePanel(featureId, view, menu);
    }

    @Override
    public boolean onMenuOpened(int featureId, Menu menu) {
        return this.app.onMenuOpened(featureId, menu);
    }

    @Override
    public boolean onMenuItemSelected(int featureId, MenuItem item) {
        return this.app.onMenuItemSelected(featureId, item);
    }

    @Override
    public void onWindowAttributesChanged(WindowManager.LayoutParams attributes) {
        this.app.onWindowAttributesChanged(attributes);
    }

    @Override
    public void onContentChanged() {
        this.app.onContentChanged();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        this.app.onWindowFocusChanged(hasFocus);
    }

    @Override
    public void onAttachedToWindow() {
        this.app.onAttachedToWindow();
    }

    @Override
    public void onDetachedFromWindow() {
        this.app.onDetachedFromWindow();
    }

    @Override
    public void onPanelClosed(int featureId, Menu menu) {
        this.app.onPanelClosed(featureId, menu);
    }

    @Override
    public boolean onSearchRequested() {
        return this.app.onSearchRequested();
    }

    @Override
    public boolean onSearchRequested(SearchEvent event) {
        return this.app.onSearchRequested(event);
    }

    @Override
    public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
        return this.app.onWindowStartingActionMode(callback);
    }

    @Override
    public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
        return this.app.onWindowStartingActionMode(callback, type);
    }

    @Override
    public void onActionModeStarted(ActionMode mode) {
        this.app.onActionModeStarted(mode);
    }

    @Override
    public void onActionModeFinished(ActionMode mode) {
        this.app.onActionModeFinished(mode);
    }

    // The two below have empty defaults in Window.Callback: left out, the app would miss them.

    @Override
    public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {
        this.app.onProvideKeyboardShortcuts(data, menu, deviceId);
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        this.app.onPointerCaptureChanged(hasCapture);
    }
}
