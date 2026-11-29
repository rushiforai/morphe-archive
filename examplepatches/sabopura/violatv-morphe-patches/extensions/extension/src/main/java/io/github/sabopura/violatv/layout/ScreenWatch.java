package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Watches the app's screens for the features that change views rather than Twitch's code (see AppStart):
 * after each layout of a screen, and when it comes back, each such feature looks at it once. One watcher for
 * all of them, so a screen's layout is followed once however many features look.
 */
public final class ScreenWatch {
    /** A feature's look at a screen: [decor] is the screen's top view. It reads its own switch. */
    interface Look {
        void look(Activity activity, View decor);
    }

    private static final List<Look> LOOKS = new CopyOnWriteArrayList<>();
    private static Application watched;

    private ScreenWatch() {
    }

    /** Adds [look] to the screens of [app], starting the watch with the first one. */
    static synchronized void add(Application app, Look look) {
        LOOKS.add(look);
        if (watched != app) {
            watched = app;
            app.registerActivityLifecycleCallbacks(new Screens());
        }
    }

    /** Lets every look see [activity], except ViolaTV's own screens. */
    static void look(Activity activity) {
        if (activity.getClass().getName().startsWith("io.github.sabopura.violatv.")) return;
        View decor = activity.getWindow().getDecorView();
        for (Look look : LOOKS) look.look(activity, decor);
    }

    static final class Screens implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle saved) {
            activity.getWindow().getDecorView().getViewTreeObserver().addOnGlobalLayoutListener(() -> look(activity));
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
        }
    }
}
