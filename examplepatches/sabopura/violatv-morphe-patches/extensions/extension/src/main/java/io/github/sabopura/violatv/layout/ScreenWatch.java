package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewTreeObserver;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.LongSupplier;

/**
 * Watches the app's screens for the features that change views rather than Twitch's code (see AppStart):
 * after each layout of a screen, and when it comes back, each such feature looks at it once, and it hears when
 * the screen is destroyed. One watcher for all of them, so a screen's layout is followed once however many
 * features look, with burst global layouts coalesced to at most one leading and one trailing pass per [FRAME_MS].
 */
public final class ScreenWatch {
    static final long FRAME_MS = 16L;
    static LongSupplier clock = SystemClock::uptimeMillis;

    /** A feature's look at a screen: [decor] is the screen's top view. It reads its own switch. */
    public interface Look {
        void look(Activity activity, View decor);

        /** [activity] is destroyed (for a turn of the phone too: see isChangingConfigurations). */
        default void gone(Activity activity) {
        }
    }

    private static final List<Look> LOOKS = new CopyOnWriteArrayList<>();
    private static volatile Application watched;
    private static volatile Screens current;

    private ScreenWatch() {
    }

    /** Adds [look] to the screens of [app], starting the watch with the first one. */
    public static synchronized void add(Application app, Look look) {
        LOOKS.add(look);
        if (watched != app) {
            watched = app;
            Screens screens = new Screens();
            current = screens;
            app.registerActivityLifecycleCallbacks(screens);
        }
    }

    /** Re-runs [target] across all currently alive Twitch activities (e.g., on immediate PiP state transitions). */
    public static void refresh(Look target) {
        Screens screens = watched == null ? null : current;
        if (target == null || screens == null || screens.layouts.isEmpty()) return;
        for (Activity activity : screens.layouts.keySet().toArray(new Activity[0])) {
            if (activity.getClass().getName().startsWith("io.github.sabopura.violatv.")) continue;
            try {
                target.look(activity, activity.getWindow().getDecorView());
            } catch (Throwable ignored) {
                // Target catches its own failures.
            }
        }
    }

    /**
     * Lets every look see [activity], except ViolaTV's own screens. Each look catches its own failures; one that
     * throws all the same is passed over, so neither Twitch's layout nor the looks after it see it.
     */
    static void look(Activity activity) {
        if (activity.getClass().getName().startsWith("io.github.sabopura.violatv.")) return;
        View decor = activity.getWindow().getDecorView();
        for (Look look : LOOKS) {
            try {
                look.look(activity, decor);
            } catch (Throwable ignored) {
                // A feature's own bug: its next look may still work.
            }
        }
    }

    /** Per-Activity leading+trailing layout throttle so first layout is synchronous and bursts coalesce to 16ms. */
    static final class Throttle implements ViewTreeObserver.OnGlobalLayoutListener, Runnable {
        private final Activity activity;
        private long lastRunAt = Long.MIN_VALUE;
        private boolean pending;
        private boolean cancelled;

        Throttle(Activity activity) {
            this.activity = activity;
        }

        @Override
        public void onGlobalLayout() {
            if (cancelled) return;
            long now = clock.getAsLong();
            long elapsed = now - lastRunAt;
            if (lastRunAt == Long.MIN_VALUE || elapsed >= FRAME_MS || elapsed < 0) {
                if (pending) {
                    pending = false;
                    activity.getWindow().getDecorView().removeCallbacks(this);
                }
                lastRunAt = now;
                look(activity);
                return;
            }
            if (pending) return;
            pending = true;
            if (!activity.getWindow().getDecorView().postDelayed(this, FRAME_MS - elapsed)) {
                pending = false;
                lastRunAt = now;
                look(activity);
            }
        }

        @Override
        public void run() {
            pending = false;
            if (cancelled) return;
            lastRunAt = clock.getAsLong();
            look(activity);
        }

        void cancel(View decor) {
            cancelled = true;
            if (pending) {
                pending = false;
                decor.removeCallbacks(this);
            }
        }
    }

    static final class Screens implements Application.ActivityLifecycleCallbacks {
        /** Each screen's layout listener (which holds the screen), taken off when the screen is destroyed. */
        final Map<Activity, ViewTreeObserver.OnGlobalLayoutListener> layouts = new HashMap<>();

        @Override
        public void onActivityCreated(Activity activity, Bundle saved) {
            Throttle layout = new Throttle(activity);
            layouts.put(activity, layout);
            activity.getWindow().getDecorView().getViewTreeObserver().addOnGlobalLayoutListener(layout);
        }

        @Override
        public void onActivityResumed(Activity activity) {
            look(activity);
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle out) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            ViewTreeObserver.OnGlobalLayoutListener layout = layouts.remove(activity);
            View decor = activity.getWindow().getDecorView();
            if (layout instanceof Throttle) ((Throttle) layout).cancel(decor);
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (layout != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(layout);
            for (Look look : LOOKS) look.gone(activity);
        }
    }
}
