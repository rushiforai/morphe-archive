package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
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
import android.widget.Toast;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.util.List;

public final class SwipeBottomBarPatch {

    private static final String BOTTOM_NAV_SCREEN = "com.reddit.launch.bottomnav.BottomNavScreen";
    private static final String KEY_SWIPE_BAR = "swipe_bottom_bar";
    private static final String KEY_PIN_BAR = "disable_bottom_bar_auto_hide";
    private static final float TRIGGER_DP = 24f;

    private static float barHeightDp;
    private static boolean showBottomNav = true;
    private static float lastFraction = 1f;

    private SwipeBottomBarPatch() {}

    public static float onBarHeight(float dp) {
        try {
            barHeightDp = dp;
        } catch (Throwable ignored) {
        }
        return dp;
    }

    public static void onShowBottomNav(boolean show) {
        try {
            showBottomNav = show;
        } catch (Throwable ignored) {
        }
    }

    public static void onBarFraction(float fraction) {
        try {
            lastFraction = fraction;
        } catch (Throwable ignored) {
        }
    }

    public static void onScreenAttached(Object screen, View view) {
        try {
            if (screen == null || view == null || !BOTTOM_NAV_SCREEN.equals(screen.getClass().getName())) {
                return;
            }
            Activity activity = findActivity(view.getContext());
            if (activity == null) {
                return;
            }
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            Window.Callback current = window.getCallback();
            if (current instanceof BarSwipeCallback) {
                ((BarSwipeCallback) current).setTargets(screen, view);
                return;
            }
            window.setCallback(new BarSwipeCallback(current, screen, view));
        } catch (Throwable ignored) {
        }
    }

    private static void setBarFraction(Object screen, float fraction) {
        // Modified during patching.
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == null || base == current) {
                break;
            }
            current = base;
        }
        return null;
    }

    private static final class BarSwipeCallback implements Window.Callback {

        private final Window.Callback original;
        private final int[] loc = new int[2];
        private WeakReference<Object> screenRef;
        private WeakReference<View> viewRef;
        private boolean tracking;
        private boolean triggered;
        private float downX;
        private float downY;

        BarSwipeCallback(Window.Callback original, Object screen, View view) {
            this.original = original;
            setTargets(screen, view);
        }

        void setTargets(Object screen, View view) {
            this.screenRef = new WeakReference<>(screen);
            this.viewRef = new WeakReference<>(view);
        }

        private boolean active(boolean pinned) {
            if (!BinocularsMods.isEnabled(KEY_SWIPE_BAR) || !showBottomNav || barHeightDp <= 0f) {
                return false;
            }
            View view = viewRef != null ? viewRef.get() : null;
            return view != null && view.isShown() && (pinned || lastFraction >= 0.99f);
        }

        private boolean inBar(MotionEvent ev) {
            View view = viewRef != null ? viewRef.get() : null;
            if (view == null || !view.isShown()) {
                return false;
            }
            int width = view.getWidth();
            int height = view.getHeight();
            if (width <= 0 || height <= 0) {
                return false;
            }
            view.getLocationOnScreen(loc);
            float density = view.getResources().getDisplayMetrics().density;
            float bottom = loc[1] + height;
            float top = bottom - barHeightDp * density;
            float rawX = ev.getRawX();
            float rawY = ev.getRawY();
            return rawX >= loc[0] && rawX <= loc[0] + width && rawY >= top && rawY <= bottom;
        }

        private void setPinned(View view, boolean pin) {
            // Clear/set the pin flag before setBarFraction so DisableBottomBarAutoHidePatch uses the new state.
            BinocularsMods.setEnabled(KEY_PIN_BAR, pin);
            Object screen = screenRef != null ? screenRef.get() : null;
            if (screen != null) {
                setBarFraction(screen, pin ? 1f : 0f);
            }
            String msg = pin ? "Bar now stays visible" : "Bar now hides while scrolling";
            Toast.makeText(view.getContext(), msg, Toast.LENGTH_SHORT).show();
        }

        private void triggerSwipe(MotionEvent ev, View view, boolean pin) {
            triggered = true;
            tracking = false;
            MotionEvent cancel = MotionEvent.obtain(ev);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            try {
                delegateTouch(cancel);
            } finally {
                cancel.recycle();
            }
            try {
                setPinned(view, pin);
            } catch (Throwable ignored) {
            }
        }

        private boolean delegateTouch(MotionEvent ev) {
            return original != null && original.dispatchTouchEvent(ev);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (ev == null) {
                return delegateTouch(null);
            }
            try {
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    triggered = false;
                    boolean pinned = BinocularsMods.isEnabled(KEY_PIN_BAR);
                    tracking = active(pinned) && inBar(ev);
                    downX = ev.getRawX();
                    downY = ev.getRawY();
                    return delegateTouch(ev);
                }
                if (triggered) {
                    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        tracking = false;
                        triggered = false;
                    }
                    return true;
                }
                if (action == MotionEvent.ACTION_POINTER_DOWN) {
                    tracking = false;
                    return delegateTouch(ev);
                }
                if (action == MotionEvent.ACTION_MOVE && tracking) {
                    View view = viewRef != null ? viewRef.get() : null;
                    if (view == null) {
                        tracking = false;
                        return delegateTouch(ev);
                    }
                    float t = TRIGGER_DP * view.getResources().getDisplayMetrics().density;
                    float dy = ev.getRawY() - downY;
                    float dx = Math.abs(ev.getRawX() - downX);
                    boolean pinned = BinocularsMods.isEnabled(KEY_PIN_BAR);
                    if (pinned && dy >= t && dx < dy / 2f) {
                        triggerSwipe(ev, view, false);
                        return true;
                    }
                    if (!pinned && -dy >= t && dx < -dy / 2f) {
                        triggerSwipe(ev, view, true);
                        return true;
                    }
                    if (dx > t || (pinned && -dy >= t) || (!pinned && dy >= t)) {
                        tracking = false;
                    }
                    return delegateTouch(ev);
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    tracking = false;
                }
            } catch (Throwable ignored) {
                tracking = false;
                triggered = false;
            }
            return delegateTouch(ev);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            return original != null && original.dispatchKeyEvent(event);
        }

        @Override
        public boolean dispatchKeyShortcutEvent(KeyEvent event) {
            return original != null && original.dispatchKeyShortcutEvent(event);
        }

        @Override
        public boolean dispatchTrackballEvent(MotionEvent event) {
            return original != null && original.dispatchTrackballEvent(event);
        }

        @Override
        public boolean dispatchGenericMotionEvent(MotionEvent event) {
            return original != null && original.dispatchGenericMotionEvent(event);
        }

        @Override
        public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
            return original != null && original.dispatchPopulateAccessibilityEvent(event);
        }

        @Override
        public View onCreatePanelView(int featureId) {
            return original != null ? original.onCreatePanelView(featureId) : null;
        }

        @Override
        public boolean onCreatePanelMenu(int featureId, Menu menu) {
            return original != null && original.onCreatePanelMenu(featureId, menu);
        }

        @Override
        public boolean onPreparePanel(int featureId, View view, Menu menu) {
            return original != null && original.onPreparePanel(featureId, view, menu);
        }

        @Override
        public boolean onMenuOpened(int featureId, Menu menu) {
            return original != null && original.onMenuOpened(featureId, menu);
        }

        @Override
        public boolean onMenuItemSelected(int featureId, MenuItem item) {
            return original != null && original.onMenuItemSelected(featureId, item);
        }

        @Override
        public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) {
            if (original != null) {
                original.onWindowAttributesChanged(attrs);
            }
        }

        @Override
        public void onContentChanged() {
            if (original != null) {
                original.onContentChanged();
            }
        }

        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            if (original != null) {
                original.onWindowFocusChanged(hasFocus);
            }
        }

        @Override
        public void onAttachedToWindow() {
            if (original != null) {
                original.onAttachedToWindow();
            }
        }

        @Override
        public void onDetachedFromWindow() {
            if (original != null) {
                original.onDetachedFromWindow();
            }
        }

        @Override
        public void onPanelClosed(int featureId, Menu menu) {
            if (original != null) {
                original.onPanelClosed(featureId, menu);
            }
        }

        @Override
        public boolean onSearchRequested() {
            return original != null && original.onSearchRequested();
        }

        @Override
        public boolean onSearchRequested(SearchEvent searchEvent) {
            return original != null && Build.VERSION.SDK_INT >= 23 && original.onSearchRequested(searchEvent);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
            return original != null ? original.onWindowStartingActionMode(callback) : null;
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
            return original != null && Build.VERSION.SDK_INT >= 23
                    ? original.onWindowStartingActionMode(callback, type)
                    : null;
        }

        @Override
        public void onActionModeStarted(ActionMode mode) {
            if (original != null) {
                original.onActionModeStarted(mode);
            }
        }

        @Override
        public void onActionModeFinished(ActionMode mode) {
            if (original != null) {
                original.onActionModeFinished(mode);
            }
        }

        @Override
        public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {
            if (original != null && Build.VERSION.SDK_INT >= 24) {
                original.onProvideKeyboardShortcuts(data, menu, deviceId);
            }
        }

        @Override
        public void onPointerCaptureChanged(boolean hasCapture) {
            if (original != null && Build.VERSION.SDK_INT >= 26) {
                original.onPointerCaptureChanged(hasCapture);
            }
        }
    }
}
