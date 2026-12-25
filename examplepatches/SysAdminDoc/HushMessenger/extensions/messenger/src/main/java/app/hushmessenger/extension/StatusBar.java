package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * #418 Hide the status bar. Android's status bar, with the clock and battery, stays off Messenger's screens while the
 * switch is on, and a swipe down from the top of the screen shows it for a moment. The navigation bar is left alone.
 *
 * Every Messenger screen is an activity its Application starts, so the activity callbacks HostScreens.applicationCreated
 * registers reach them all with no hook of their own: the chat list, chats, calls, full-screen video and HushMessenger's
 * own settings. A sheet or a photo viewer that's a DialogFragment has a window of its own, which comes through Blur
 * behind menus' hook in DialogFragment.onStart. Messenger and Android can show the bar again (a dialog closing, the
 * notification shade, a video leaving full screen), so each window hides it again whenever it gets the focus back.
 *
 * Off, Pause and safe mode give the bar back, on the windows this hid it on only, with the bar behavior they had.
 */
public final class StatusBar {
    static final String KEY = "hide_status_bar";

    /** What each window was like before this hid its bar, so turning the switch off gives back only that. Main thread only. */
    private static final Map<Window, Before> hidden = new WeakHashMap<>();
    /** The focus watcher each window's view got, so it sits on the window's live tree observer once. */
    private static final Map<View, ViewTreeObserver.OnWindowFocusChangeListener> watchers = new WeakHashMap<>();
    private static Application watching;
    private static Application.ActivityLifecycleCallbacks screens;

    private StatusBar() {}

    /** A window's bar behavior before this changed it, and whether its bar showed then (Android 11 and newer). */
    private static final class Before {
        final int behavior;
        final boolean showed;

        Before(int behavior, boolean showed) {
            this.behavior = behavior;
            this.showed = showed;
        }
    }

    static void resetForTests() {
        if (watching != null) watching.unregisterActivityLifecycleCallbacks(screens);
        watching = null;
        screens = null;
        hidden.clear();
        watchers.clear();
    }

    /** Messenger's Application, on its way in: every screen it shows from here on follows the switch. */
    static void register(Application app) {
        if (app == null || watching != null) return;
        screens = new Screens();
        watching = app;
        app.registerActivityLifecycleCallbacks(screens);
    }

    private static final class Screens implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityResumed(Activity activity) { screenShown(activity); }
        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityPaused(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
        @Override public void onActivityDestroyed(Activity activity) { }
    }

    /**
     * A screen coming to the front, Messenger's or HushMessenger's, before Android shows its window. One that hasn't set
     * up its view yet gets it right after, once Android has. Called whether the switch is on or off. Never throws.
     */
    static void screenShown(Activity activity) {
        try {
            Window window = activity == null ? null : activity.getWindow();
            if (window == null) return;
            if (window.peekDecorView() != null) {
                follow(window);
                return;
            }
            WeakReference<Window> later = new WeakReference<>(window);
            new Handler(Looper.getMainLooper()).post(() -> follow(later.get()));
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't hide the status bar", error);
        }
    }

    /** A DialogFragment's dialog, right after Messenger showed it, from MenuBlur.shown. Never throws. */
    static void shown(Dialog dialog) {
        if (dialog != null) follow(dialog.getWindow());
    }

    /** Hides the bar on [window] while the switch is in effect, and gives it back otherwise. Never throws. */
    static void follow(Window window) {
        try {
            View decor = window == null ? null : window.peekDecorView();
            if (decor == null) return;
            boolean on = Settings.enabled(KEY);
            // Without the control nothing was ever hidden here, and its windows aren't watched.
            if (!on && !Settings.installed.contains(KEY)) return;
            watch(decor, window);
            if (on) hide(window, decor);
            else give(window, decor);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't hide the status bar", error);
        }
    }

    @SuppressWarnings("deprecation")
    private static void hide(Window window, View decor) {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController bars = decor.getWindowInsetsController();
            if (bars == null) return;
            if (!hidden.containsKey(window)) {
                // A bar Messenger hid itself, like full-screen video's, stays hidden once the switch goes off. A window
                // that isn't on screen yet, or has no status bar at all, counts as showing it.
                WindowInsets insets = decor.getRootWindowInsets();
                int bar = WindowInsets.Type.statusBars();
                boolean messengerHid = insets != null && !insets.isVisible(bar) && insets.getInsetsIgnoringVisibility(bar).top > 0;
                hidden.put(window, new Before(bars.getSystemBarsBehavior(), !messengerHid));
            }
            bars.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            bars.hide(WindowInsets.Type.statusBars());
            return;
        }
        // Android 9 and 10: a full-screen window has no status bar, and a swipe down from the top shows it for a moment.
        if ((window.getAttributes().flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) != 0) return;
        hidden.put(window, new Before(0, true));
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }

    @SuppressWarnings("deprecation")
    private static void give(Window window, View decor) {
        Before before = hidden.remove(window);
        if (before == null) return;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController bars = decor.getWindowInsetsController();
            if (bars == null) return;
            bars.setSystemBarsBehavior(before.behavior);
            if (before.showed) bars.show(WindowInsets.Type.statusBars());
            return;
        }
        window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }

    /** The window hides its bar again each time it gets the focus back, or gives it back once the switch is off. */
    private static void watch(View decor, Window window) {
        ViewTreeObserver.OnWindowFocusChangeListener watcher = watchers.get(decor);
        if (watcher == null) {
            WeakReference<Window> held = new WeakReference<>(window);
            watcher = focused -> {
                if (focused) follow(held.get());
            };
            watchers.put(decor, watcher);
        }
        ViewTreeObserver observer = decor.getViewTreeObserver();
        if (!observer.isAlive()) return;
        // Off first: a view that wasn't in a window yet hands its watcher on to the window's own observer once it is.
        observer.removeOnWindowFocusChangeListener(watcher);
        observer.addOnWindowFocusChangeListener(watcher);
    }
}
