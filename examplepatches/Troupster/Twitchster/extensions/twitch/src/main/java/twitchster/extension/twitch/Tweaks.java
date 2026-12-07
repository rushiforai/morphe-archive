package twitchster.extension.twitch;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Entry point of the extension. Watches Twitch's activities through Android's own lifecycle
 * callbacks and runs the enabled features after each layout pass. Nothing here refers to
 * Twitch's classes; views are found by their resource names. Main thread only.
 */
@SuppressWarnings("unused")
public final class Tweaks {
    static final String TAG = "Twitchster";

    static volatile boolean blackSideBars;
    static volatile boolean hideChatModePopup;
    static volatile boolean homeLandscape;
    static volatile boolean drawUnderCutout;
    static volatile boolean hideContentWarnings;

    private static boolean installed;
    private static final WeakHashMap<Activity, Watcher> WATCHERS = new WeakHashMap<>();
    private static final Map<String, Integer> IDS = new HashMap<>();

    private Tweaks() {
    }

    /** Injection point. */
    public static void enableBlackSideBars() {
        blackSideBars = true;
    }

    /** Injection point. */
    public static void enableHideChatModePopup() {
        hideChatModePopup = true;
    }

    /** Injection point. */
    public static void enableHomeLandscape() {
        homeLandscape = true;
    }

    /** Injection point. */
    public static void enableDrawUnderCutout() {
        drawUnderCutout = true;
    }

    /** Injection point. */
    public static void enableHideContentWarnings() {
        hideContentWarnings = true;
    }

    /** Injection point: start of TwitchApplication.onCreate. */
    public static void install(Application application) {
        try {
            if (installed || application == null) return;
            installed = true;
            application.registerActivityLifecycleCallbacks(new Callbacks());
        } catch (Throwable t) {
            Log.w(TAG, "install failed", t);
        }
    }

    /** View id by resource name, or 0. Cached, as getIdentifier is slow. */
    static int id(Context context, String name) {
        Integer cached = IDS.get(name);
        if (cached != null) return cached;
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
        // The package may be renamed by another patch while the resources keep the original one.
        if (id == 0) id = context.getResources().getIdentifier(name, "id", "tv.twitch.android.app");
        IDS.put(name, id);
        return id;
    }

    private static void watch(Activity activity) {
        try {
            if (!activity.getClass().getName().startsWith("tv.twitch")) return;
            if (homeLandscape) HomeOrientation.release(activity);
            if (drawUnderCutout) Cutout.apply(activity);
            if (!blackSideBars && !hideChatModePopup && !hideContentWarnings) return;
            if (WATCHERS.containsKey(activity) || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            Watcher watcher = new Watcher(activity, decor);
            WATCHERS.put(activity, watcher);
            decor.getViewTreeObserver().addOnGlobalLayoutListener(watcher);
            decor.addOnAttachStateChangeListener(watcher);
        } catch (Throwable t) {
            Log.w(TAG, "watch failed", t);
        }
    }

    private static final class Watcher implements ViewTreeObserver.OnGlobalLayoutListener, View.OnAttachStateChangeListener {
        private final Activity activity;
        private final View decor;
        private final SideBars sideBars;
        private final ViewPass views;
        private boolean failed;

        Watcher(Activity activity, View decor) {
            this.activity = activity;
            this.decor = decor;
            sideBars = blackSideBars ? new SideBars(activity, decor) : null;
            views = hideChatModePopup || hideContentWarnings ? new ViewPass(activity, decor) : null;
        }

        @Override
        public void onGlobalLayout() {
            if (failed) return;
            try {
                if (views != null) views.pass();
                if (sideBars != null) sideBars.update();
            } catch (Throwable t) {
                failed = true;
                Log.w(TAG, "layout pass failed, features off for this screen", t);
            }
        }

        /** A view's observer is merged into the window's when it attaches; listen again to be sure. */
        @Override
        public void onViewAttachedToWindow(View v) {
            ViewTreeObserver observer = decor.getViewTreeObserver();
            observer.removeOnGlobalLayoutListener(this);
            observer.addOnGlobalLayoutListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
        }
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
            watch(activity);
        }

        @Override
        public void onActivityResumed(Activity activity) {
            watch(activity);
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            WATCHERS.remove(activity);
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
        public void onActivitySaveInstanceState(Activity activity, Bundle state) {
        }
    }
}
