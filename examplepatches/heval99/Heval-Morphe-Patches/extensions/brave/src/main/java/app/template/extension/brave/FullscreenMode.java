package app.template.extension.brave;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;

/**
 * "Fullscreen mode": a page-menu switch (off by default) that hides the toolbars and the system bars. While
 * it is on, a two-finger swipe down shows the toolbars for a few seconds. Never throws into Brave's code.
 */
public final class FullscreenMode {
    private static final String PREFS = "heval_brave_fullscreen";
    private static final String KEY_ENABLED = "enabled";
    private static final String HOLDER_CLASS = "org.chromium.chrome.browser.compositor.CompositorViewHolder";
    private static final String TABBED_ACTIVITY = "org.chromium.chrome.browser.ChromeTabbedActivity";
    private static final String TITLE_ON = "heval_fullscreen_mode";
    private static final String TITLE_OFF = "heval_fullscreen_mode_exit";
    private static final long PEEK_MS = 3000;
    private static final float SWIPE_DP = 48f;
    private static final int IMMERSIVE_FLAGS = View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;

    private static volatile boolean enabled;
    private static SharedPreferences prefs;
    private static Handler main;
    private static WeakReference<Object> peekHolder = new WeakReference<>(null);
    private static final TwoFingerSwipe SWIPE = new TwoFingerSwipe();
    private static final Runnable END_PEEK = FullscreenMode::endPeek;

    private FullscreenMode() { }

    /** Called from the patched Application.onCreate. */
    public static void install(Application app) {
        try {
            main = new Handler(Looper.getMainLooper());
            prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            enabled = prefs.getBoolean(KEY_ENABLED, false);
            BrowserControls.setFullscreen(enabled);
            BrowserControls.setHidden(enabled);
            app.registerActivityLifecycleCallbacks(new SystemBars());
        } catch (Throwable ignored) {
            // stock behaviour
        }
    }

    /** Title of the menu row: what choosing it will do. */
    public static int titleId(Context context) {
        try {
            int id = context.getResources().getIdentifier(enabled ? TITLE_OFF : TITLE_ON, "string",
                    context.getPackageName());
            if (id != 0) return id;
        } catch (Throwable ignored) {
            // fall through
        }
        return android.R.string.untitled;
    }

    /** Called when the menu row is chosen. */
    public static void toggle(Activity activity) {
        try {
            boolean on = !enabled;
            enabled = on;
            if (main != null) main.removeCallbacks(END_PEEK);
            BrowserControls.setFullscreen(on);
            BrowserControls.setHidden(on);
            if (prefs != null) prefs.edit().putBoolean(KEY_ENABLED, on).apply();
            refresh(findHolder(activity), on ? BrowserControls.HIDDEN : BrowserControls.SHOWN);
            SystemBars.apply(activity);
            Toast.makeText(activity, on
                    ? "Fullscreen mode on. Swipe down with two fingers to show the toolbars."
                    : "Fullscreen mode off", Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // never break the menu
        }
    }

    /** Called first in CompositorViewHolder.dispatchTouchEvent; only watches, never consumes. */
    public static void onTouch(Object holder, MotionEvent event) {
        try {
            if (!enabled || event == null || !(holder instanceof View)) {
                SWIPE.reset();
                return;
            }
            int pointers = event.getPointerCount();
            boolean two = pointers >= 2;
            float min = SWIPE_DP * ((View) holder).getResources().getDisplayMetrics().density;
            if (SWIPE.onEvent(event.getActionMasked(), pointers, event.getX(0), event.getY(0),
                    two ? event.getX(1) : 0f, two ? event.getY(1) : 0f, min)) {
                peek(holder);
            }
        } catch (Throwable ignored) {
            // never break touch handling
        }
    }

    /**
     * Android 15 and later: Brave hands the touches on a page to its graphics process, and the view above only gets the first
     * one and a cancel. While fullscreen mode is on the touches stay here, as they do while a text box has the focus.
     */
    public static boolean keepsTouches() {
        return enabled;
    }

    /** Shows the toolbars for a few seconds, then hides them again. */
    private static void peek(Object holder) {
        if (main == null) return;
        peekHolder = new WeakReference<>(holder);
        BrowserControls.setHidden(false);
        refresh(holder, BrowserControls.SHOWN);
        main.removeCallbacks(END_PEEK);
        main.postDelayed(END_PEEK, PEEK_MS);
    }

    private static void endPeek() {
        if (!enabled) return;
        BrowserControls.setHidden(true);
        refresh(peekHolder.get(), BrowserControls.HIDDEN);
    }

    private static void refresh(Object holder, int current) {
        if (holder == null) return;
        try {
            updateControls(holder, current, true);
        } catch (Throwable ignored) {
            // the toolbars follow on the next update
        }
    }

    /**
     * Filled in by the patch: TabBrowserControlsConstraintsHelper.update(tab, current, animate) for the tab of
     * the holder's BrowserControlsManager, so the new constraints take effect right away.
     */
    public static void updateControls(Object holder, int current, boolean animate) { }

    private static Object findHolder(Activity activity) {
        if (activity == null || activity.getWindow() == null) return null;
        ArrayDeque<View> queue = new ArrayDeque<>();
        queue.add(activity.getWindow().getDecorView());
        while (!queue.isEmpty()) {
            View view = queue.poll();
            if (HOLDER_CLASS.equals(view.getClass().getName())) return view;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) queue.add(group.getChildAt(i));
            }
        }
        return null;
    }

    /** Immersive system bars on the browser activity while the mode is on; added to, never replacing, Brave's listeners. */
    private static final class SystemBars implements Application.ActivityLifecycleCallbacks {
        private static final int TAG_KEY = 0x0b3a1f01;

        static boolean isBrowser(Activity activity) {
            for (Class<?> c = activity.getClass(); c != null; c = c.getSuperclass()) {
                if (TABBED_ACTIVITY.equals(c.getName())) return true;
            }
            return false;
        }

        static void apply(Activity activity) {
            if (activity == null || !isBrowser(activity)) return;
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            watch(activity, decor);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = decor.getWindowInsetsController();
                if (controller == null) return;
                if (enabled) {
                    controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    controller.hide(WindowInsets.Type.systemBars());
                } else {
                    controller.show(WindowInsets.Type.systemBars());
                }
            } else {
                int flags = decor.getSystemUiVisibility();
                decor.setSystemUiVisibility(enabled ? flags | IMMERSIVE_FLAGS : flags & ~IMMERSIVE_FLAGS);
            }
        }

        /** Hides the bars again when Brave or the system brings them back (focus regained, video fullscreen left). */
        private static void watch(Activity activity, View decor) {
            if (decor.getTag(TAG_KEY) != null) return;
            decor.setTag(TAG_KEY, Boolean.TRUE);
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            ViewTreeObserver observer = decor.getViewTreeObserver();
            observer.addOnWindowFocusChangeListener(hasFocus -> {
                if (hasFocus && enabled) post(ref);
            });
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // Bars shown by the user's swipe are transient and do not count as visible here.
                observer.addOnGlobalLayoutListener(() -> {
                    if (!enabled) return;
                    WindowInsets insets = decor.getRootWindowInsets();
                    // One type at a time: isVisible(systemBars()) wants all of them, also the caption bar no phone has.
                    // Android shows the navigation bar with the on-screen keyboard and hides it again itself.
                    if (insets != null && !insets.isVisible(WindowInsets.Type.ime())
                            && (insets.isVisible(WindowInsets.Type.statusBars())
                            || insets.isVisible(WindowInsets.Type.navigationBars()))) post(ref);
                });
            }
        }

        private static void post(WeakReference<Activity> ref) {
            if (main == null) return;
            main.post(() -> {
                try {
                    Activity activity = ref.get();
                    if (activity != null && enabled) apply(activity);
                } catch (Throwable ignored) {
                    // keep the bars as they are
                }
            });
        }

        @Override public void onActivityResumed(Activity activity) {
            try {
                if (enabled) apply(activity);
            } catch (Throwable ignored) {
                // keep the bars as they are
            }
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityPaused(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
        @Override public void onActivityDestroyed(Activity activity) { }
    }
}
