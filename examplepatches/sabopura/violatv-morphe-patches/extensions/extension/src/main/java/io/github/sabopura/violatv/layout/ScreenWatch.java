package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Watches the app's screens for the features that change views rather than Twitch's code (see AppStart):
 * after each layout of a screen, and when it comes back, each such feature looks at it once, and it hears when
 * the screen is destroyed. One watcher for all of them, so a screen's layout is followed once however many
 * features look.
 */
public final class ScreenWatch {
    /** A feature's look at a screen: [decor] is the screen's top view. It reads its own switch. */
    public interface Look {
        void look(Activity activity, View decor);

        /** [activity] is destroyed (for a turn of the phone too: see isChangingConfigurations). */
        default void gone(Activity activity) {
        }
    }

    private static final List<Look> LOOKS = new CopyOnWriteArrayList<>();
    private static Application watched;

    private ScreenWatch() {
    }

    /** Adds [look] to the screens of [app], starting the watch with the first one. */
    public static synchronized void add(Application app, Look look) {
        LOOKS.add(look);
        if (watched != app) {
            watched = app;
            app.registerActivityLifecycleCallbacks(new Screens());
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

    static final class Screens implements Application.ActivityLifecycleCallbacks {
        /** Each screen's layout listener (which holds the screen), taken off when the screen is destroyed. */
        final Map<Activity, ViewTreeObserver.OnGlobalLayoutListener> layouts = new HashMap<>();

        @Override
        public void onActivityCreated(Activity activity, Bundle saved) {
            ViewTreeObserver.OnGlobalLayoutListener layout = () -> look(activity);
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
            ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
            if (layout != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(layout);
            for (Look look : LOOKS) look.gone(activity);
        }
    }
}
