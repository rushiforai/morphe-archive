/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.interaction;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import androidx.annotation.RequiresApi;

import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.HookStatus;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Nothing over the video (#15). Three things PineDrama keeps on screen go when the switch is on.
 *
 * <p>In the full screen viewer, the "Up next in N" countdown over a video's last seconds and the
 * title and uploader that show for three seconds as each episode starts. Both are asked for at
 * one place each, and the hooks there answer from the switch.
 *
 * <p>In clear display, the bottom bar (close, episode picker, pause and speed) and Android's
 * status and navigation bars. PineDrama builds the bar once and adds it to the page each time
 * clear display starts, so the bar joining the window is clear display starting and the bar
 * leaving it is clear display ending. While it is in the window the bar is kept out of sight, a
 * tap on the video brings it back for a few seconds so clear display can still be left, and the
 * system bars are hidden until clear display ends.
 */
public final class CleanFullScreen {
    private static final String FAMILY = "clean full screen";
    /** How long the bar stays once a tap has brought it back. */
    static final long REVEAL_MILLIS = 3000;

    /** Windows whose taps are already watched, so a page built twice doesn't stack a watcher. */
    private static final Map<Window, Boolean> WATCHED = Collections.synchronizedMap(new WeakHashMap<>());
    /** The bar of the clear display that is on right now, or null. Main thread only. */
    private static Bar current;

    private CleanFullScreen() {}

    private static boolean on() {
        return Settings.CLEAN_FULL_SCREEN.get();
    }

    /** True when the full screen viewer should leave its "Up next" countdown out. */
    public static boolean hideCountdown() {
        HookStatus.bound(FAMILY, "landscape countdown");
        return on();
    }

    /**
     * Whether the full screen viewer shows the title over an episode as it starts.
     *
     * @param shown PineDrama's own answer, non-zero for yes
     */
    public static boolean titleOverNewEpisode(int shown) {
        HookStatus.bound(FAMILY, "landscape title");
        return shown != 0 && !on();
    }

    /** PineDrama has just built a clear display bottom bar. */
    public static void clearBar(View bar) {
        try {
            HookStatus.bound(FAMILY, "clear display bar");
            if (bar == null) return;
            Bar keeper = new Bar(bar);
            bar.addOnAttachStateChangeListener(keeper);
            if (bar.isAttachedToWindow()) keeper.onViewAttachedToWindow(bar);
        } catch (Throwable error) {
            Logger.printException(() -> "Clean full screen could not take the clear display bar", error);
        }
    }

    /** A fresh process's state, for tests that share these statics. */
    static void resetForTests() {
        current = null;
        WATCHED.clear();
    }

    private static Activity activityOf(View view) {
        Context context = view.getContext();
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** One clear display bar, followed for as long as PineDrama keeps it. */
    private static final class Bar implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnWindowFocusChangeListener, Runnable {
        private final View bar;
        /** The window's observer while the bar is in it. */
        private ViewTreeObserver observer;
        /** Clear display is on with the switch on, so the bar is being kept out of sight. */
        private boolean keeping;
        /** A tap has the bar out for now. */
        private boolean revealed;
        private SystemBars systemBars;

        Bar(View bar) {
            this.bar = bar;
        }

        @Override public void onViewAttachedToWindow(View view) {
            try {
                observer = view.getViewTreeObserver();
                observer.addOnWindowFocusChangeListener(this);
                if (on()) start();
            } catch (Throwable error) {
                Logger.printException(() -> "Clean full screen could not start with clear display", error);
            }
        }

        @Override public void onViewDetachedFromWindow(View view) {
            try {
                stop();
                ViewTreeObserver seen = observer;
                observer = null;
                if (seen != null && seen.isAlive()) seen.removeOnWindowFocusChangeListener(this);
            } catch (Throwable error) {
                Logger.printException(() -> "Clean full screen could not end with clear display", error);
            }
        }

        /** The switch is read again whenever the page comes back, from HushPine settings say. */
        @Override public void onWindowFocusChanged(boolean hasFocus) {
            try {
                if (!hasFocus) return;
                boolean wanted = on();
                if (wanted && !keeping) {
                    start();
                } else if (!wanted && keeping) {
                    stop();
                } else if (keeping && systemBars != null) {
                    // A dialog or the notification shade brings the system bars back with it.
                    systemBars.hide();
                }
            } catch (Throwable error) {
                Logger.printException(() -> "Clean full screen could not follow the window's focus", error);
            }
        }

        private void start() {
            keeping = true;
            revealed = false;
            if (observer != null && observer.isAlive()) observer.addOnPreDrawListener(this);
            Activity activity = activityOf(bar);
            Window window = activity == null ? null : activity.getWindow();
            if (window != null) {
                watch(window);
                systemBars = new SystemBars(window);
                systemBars.hide();
            }
            current = this;
            hideBar();
        }

        private void stop() {
            if (!keeping) return;
            keeping = false;
            revealed = false;
            bar.removeCallbacks(this);
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            if (current == this) current = null;
            // Hidden is this class's own state; PineDrama's is shown, or gone on a photo post.
            if (bar.getVisibility() == View.INVISIBLE) bar.setVisibility(View.VISIBLE);
            SystemBars bars = systemBars;
            systemBars = null;
            if (bars != null) bars.restore();
        }

        /** PineDrama shows the bar again whenever it refreshes it, so it is checked before each frame. */
        @Override public boolean onPreDraw() {
            if (keeping && !revealed) hideBar();
            return true;
        }

        private void hideBar() {
            if (bar.getVisibility() == View.VISIBLE) bar.setVisibility(View.INVISIBLE);
        }

        /** A tap landed somewhere in the window while clear display is on. */
        void tapped(float x, float y) {
            if (!keeping) return;
            if (revealed && !covers(x, y)) {
                run();
                return;
            }
            revealed = true;
            if (bar.getVisibility() == View.INVISIBLE) bar.setVisibility(View.VISIBLE);
            bar.removeCallbacks(this);
            bar.postDelayed(this, REVEAL_MILLIS);
        }

        /** The bar's time is up, or a tap away from it sent it back. */
        @Override public void run() {
            revealed = false;
            bar.removeCallbacks(this);
            if (keeping) hideBar();
        }

        private boolean covers(float x, float y) {
            int[] at = new int[2];
            bar.getLocationOnScreen(at);
            return x >= at[0] && x < at[0] + bar.getWidth() && y >= at[1] && y < at[1] + bar.getHeight();
        }
    }

    // Watching taps.

    private static void watch(Window window) {
        if (WATCHED.containsKey(window)) return;
        Window.Callback original = window.getCallback();
        if (original == null) return;
        window.setCallback((Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class},
                new TapWatcher(window, original)));
        WATCHED.put(window, Boolean.TRUE);
        HookStatus.bound(FAMILY, "tap");
    }

    /** Passes every call through, and tells the bar of the clear display that is on about a tap. */
    private static final class TapWatcher implements InvocationHandler {
        private final Window window;
        private final Window.Callback original;
        private boolean down;
        private float downX;
        private float downY;
        private long downAt;

        TapWatcher(Window window, Window.Callback original) {
            this.window = window;
            this.original = original;
        }

        @Override public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1
                    && args[0] instanceof MotionEvent) {
                try {
                    before((MotionEvent) args[0]);
                } catch (Throwable error) {
                    down = false;
                    Logger.printException(() -> "Clean full screen could not read a tap", error);
                }
            }
            try {
                return method.invoke(original, args);
            } catch (InvocationTargetException error) {
                throw error.getCause() == null ? error : error.getCause();
            }
        }

        private void before(MotionEvent event) {
            Bar bar = current;
            if (bar == null) {
                down = false;
                return;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    down = true;
                    downX = event.getRawX();
                    downY = event.getRawY();
                    downAt = event.getEventTime();
                    return;
                case MotionEvent.ACTION_MOVE:
                    if (down && moved(event)) down = false;
                    return;
                case MotionEvent.ACTION_UP: {
                    boolean tap = down && !moved(event)
                            && event.getEventTime() - downAt <= ViewConfiguration.getLongPressTimeout();
                    down = false;
                    if (tap) bar.tapped(event.getRawX(), event.getRawY());
                    return;
                }
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_CANCEL:
                    down = false;
                    return;
                default:
            }
        }

        private boolean moved(MotionEvent event) {
            int slop = ViewConfiguration.get(window.getContext()).getScaledTouchSlop();
            return Math.abs(event.getRawX() - downX) > slop || Math.abs(event.getRawY() - downY) > slop;
        }
    }

    // Android's own bars.

    /** The status and navigation bars of one window, hidden for one clear display and put back after. */
    @SuppressWarnings("deprecation") // The visibility flags are the only way there below Android 11.
    private static final class SystemBars {
        private static final int LEGACY_HIDDEN = View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;

        private final Window window;
        /** What the window had before the first hide, to go back to. */
        private boolean remembered;
        private int legacyFlags;
        private int shownTypes;
        private int behavior;

        SystemBars(Window window) {
            this.window = window;
        }

        void hide() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (!remembered) {
                    shownTypes = Insets.shown(window);
                    behavior = Insets.behavior(window);
                    remembered = true;
                }
                Insets.hide(window);
                return;
            }
            View decor = window.getDecorView();
            if (!remembered) {
                legacyFlags = decor.getSystemUiVisibility();
                remembered = true;
            }
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() | LEGACY_HIDDEN);
        }

        void restore() {
            if (!remembered) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets.restore(window, shownTypes, behavior);
            } else {
                window.getDecorView().setSystemUiVisibility(legacyFlags);
            }
        }
    }

    /** Android 11's way to the system bars, in a class of its own so older phones never load it. */
    @RequiresApi(Build.VERSION_CODES.R)
    private static final class Insets {
        private static final int BARS = WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars();

        /** The bars showing right now. With no answer yet, both, so both come back. */
        static int shown(Window window) {
            View decor = window.peekDecorView();
            WindowInsets insets = decor == null ? null : decor.getRootWindowInsets();
            if (insets == null) return BARS;
            int shown = 0;
            if (insets.isVisible(WindowInsets.Type.statusBars())) shown |= WindowInsets.Type.statusBars();
            if (insets.isVisible(WindowInsets.Type.navigationBars())) shown |= WindowInsets.Type.navigationBars();
            return shown;
        }

        static int behavior(Window window) {
            WindowInsetsController controller = window.getInsetsController();
            return controller == null ? 0 : controller.getSystemBarsBehavior();
        }

        static void hide(Window window) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller == null) return;
            // A swipe from the edge still shows them for a moment, over the video.
            controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            controller.hide(BARS);
        }

        static void restore(Window window, int shownTypes, int behavior) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller == null) return;
            controller.setSystemBarsBehavior(behavior);
            if (shownTypes != 0) controller.show(shownTypes);
        }
    }
}
