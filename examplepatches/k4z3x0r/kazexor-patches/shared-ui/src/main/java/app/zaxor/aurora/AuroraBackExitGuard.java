/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraBackExitGuard.java
// Java / Android API 26–38 / Universal Zero-Obfuscation Live Double-Back Exit Guard (KeyEvent + API 33+ Predictive Back)

package app.zaxor.aurora;

import android.app.Activity;
import android.os.Build;
import android.os.SystemClock;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Universal, zero-reflection, live-toggleable Double-Back Exit Confirmation engine for root
 * application activities across Android 8.0–18 (API 26–38).
 *
 * <p>Handles both classic {@link KeyEvent#KEYCODE_BACK} via a transparent {@link Window.Callback}
 * wrapper and Android 13+ ({@code targetSdk >= 33}) Predictive Back Gesture navigation via an
 * API-outlined {@link OnBackInvokedDispatcher} listener, dynamically registering/unregistering on
 * resume/policy sync so enabling or disabling the switch in Aurora Hub takes effect immediately
 * without restarting the host application.</p>
 */
public final class AuroraBackExitGuard {

    public interface EnabledCheck {
        boolean isDoubleBackEnabled();
    }

    private static final long CONFIRM_WINDOW_MS = 2000L;
    private static final Map<Activity, GuardState> ATTACHED =
            Collections.synchronizedMap(new WeakHashMap<Activity, GuardState>());

    private static final class GuardState {
        final EnabledCheck check;
        final String appName;
        volatile long lastBackElapsedMs;
        boolean windowWrapped;
        Object api33Callback;

        GuardState(EnabledCheck check, String appName) {
            this.check = check;
            this.appName = appName != null ? appName : "App";
        }
    }

    private AuroraBackExitGuard() {
    }

    /**
     * Attaches or synchronizes the live Double-Back Exit guard on a root host {@link Activity}.
     * Safe to call repeatedly inside {@code applyPolicies(Activity)} / {@code onActivityResumed}.
     */
    public static void sync(final Activity activity, final EnabledCheck check, final String appName) {
        if (activity == null || check == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        // Only guard root task screens so inner detail/sub-activities navigate back normally.
        if (!activity.isTaskRoot()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        GuardState state;
        synchronized (ATTACHED) {
            state = ATTACHED.get(activity);
            if (state == null) {
                state = new GuardState(check, appName);
                ATTACHED.put(activity, state);
            }
        }
        if (!state.windowWrapped) {
            Window.Callback orig = window.getCallback();
            if (orig != null && !(orig instanceof BackWindowCallback)) {
                window.setCallback(new BackWindowCallback(orig, activity, state));
                state.windowWrapped = true;
            }
        }
        if (Build.VERSION.SDK_INT >= 33) {
            boolean shouldInterceptNow = isArmedNow(state);
            Api33PredictiveBackBridge.syncCallback(activity, state, shouldInterceptNow);
        }
    }

    private static boolean isArmedNow(GuardState state) {
        if (state == null || state.check == null || !state.check.isDoubleBackEnabled()) {
            return false;
        }
        return SystemClock.elapsedRealtime() - state.lastBackElapsedMs >= CONFIRM_WINDOW_MS;
    }

    static boolean handleBackAttempt(Activity activity, GuardState state) {
        if (activity == null || state == null || !state.check.isDoubleBackEnabled() || !activity.isTaskRoot()) {
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - state.lastBackElapsedMs < CONFIRM_WINDOW_MS) {
            return false;
        }
        state.lastBackElapsedMs = now;
        String lang = AuroraI18n.resolveForAurora(activity, false);
        String msg;
        if (AuroraI18n.LANG_VI.equals(lang)) {
            msg = "Bấm Quay lại lần nữa để thoát " + state.appName;
        } else {
            msg = AuroraI18n.localize(
                    lang,
                    "Press Back again to exit",
                    "Bấm Quay lại lần nữa để thoát") + " " + state.appName;
        }
        Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
        if (Build.VERSION.SDK_INT >= 33) {
            // Disarm predictive back callback for the 2-second confirmation window so the 2nd swipe exits cleanly.
            Api33PredictiveBackBridge.syncCallback(activity, state, false);
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor != null) {
                final GuardState refState = state;
                decor.postDelayed(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        Api33PredictiveBackBridge.syncCallback(activity, refState, isArmedNow(refState));
                    }
                }, CONFIRM_WINDOW_MS + 60L);
            }
        }
        return true;
    }

    private static final class Api33PredictiveBackBridge {
        private Api33PredictiveBackBridge() {
        }

        static void syncCallback(final Activity activity, final GuardState state, boolean register) {
            try {
                OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
                if (dispatcher == null) return;
                if (register) {
                    if (state.api33Callback == null) {
                        OnBackInvokedCallback cb = () -> handleBackAttempt(activity, state);
                        dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                        state.api33Callback = cb;
                    }
                } else {
                    if (state.api33Callback instanceof OnBackInvokedCallback) {
                        dispatcher.unregisterOnBackInvokedCallback((OnBackInvokedCallback) state.api33Callback);
                        state.api33Callback = null;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static final class BackWindowCallback implements Window.Callback {
        private final Window.Callback delegate;
        private final Activity activity;
        private final GuardState state;

        BackWindowCallback(Window.Callback delegate, Activity activity, GuardState state) {
            this.delegate = delegate;
            this.activity = activity;
            this.state = state;
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            if (event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_BACK
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getRepeatCount() == 0) {
                if (handleBackAttempt(activity, state)) {
                    return true;
                }
            }
            return delegate.dispatchKeyEvent(event);
        }

        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return delegate.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTouchEvent(MotionEvent event) { return delegate.dispatchTouchEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return delegate.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return delegate.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return delegate.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return delegate.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return delegate.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return delegate.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return delegate.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return delegate.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { delegate.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return delegate.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return delegate.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return delegate.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { delegate.onActionModeFinished(mode); }
        @Override
        public void onProvideKeyboardShortcuts(List<android.view.KeyboardShortcutGroup> data, Menu menu, int deviceId) {
            delegate.onProvideKeyboardShortcuts(data, menu, deviceId);
        }
        @Override
        public void onPointerCaptureChanged(boolean hasCapture) {
            if (Build.VERSION.SDK_INT >= 26) {
                delegate.onPointerCaptureChanged(hasCapture);
            }
        }
    }
}
