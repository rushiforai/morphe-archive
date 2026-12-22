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
    static volatile boolean topSwipeGuard;
    static volatile boolean classicHome;
    static volatile boolean removeLiveTab;
    static volatile boolean hideSidebar;
    static volatile boolean largeCards;
    static volatile boolean liveColumns;
    static volatile boolean compactHome;
    static volatile boolean sortViewers;
    static volatile boolean declineAds;
    static volatile boolean exoBackend;
    static volatile boolean anonymousStream;
    static volatile boolean purpleHome;
    static volatile boolean playerSwipes;
    static volatile boolean qualityPerNetwork;

    /** The Twitch activity on screen, for code that is called without one. */
    static volatile java.lang.ref.WeakReference<Activity> current = new java.lang.ref.WeakReference<>(null);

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

    /** Injection point. */
    public static void enableTopSwipeGuard() {
        topSwipeGuard = true;
    }

    /** Injection point. */
    public static void enableClassicHome() {
        classicHome = true;
    }

    /** Injection point. */
    public static void enableRemoveLiveTab() {
        removeLiveTab = true;
    }

    /** Injection point. */
    public static void enableHideSidebar() {
        hideSidebar = true;
    }

    /** Injection point. */
    public static void enableLargeCards() {
        largeCards = true;
    }

    /** Injection point. */
    public static void enableLiveColumns() {
        liveColumns = true;
    }

    /** Injection point. */
    public static void enableSortViewers() {
        sortViewers = true;
    }

    /** Injection point. */
    public static void enableQualityPerNetwork() {
        qualityPerNetwork = true;
    }

    /** Injection point. */
    public static void enablePlayerSwipes() {
        playerSwipes = true;
    }

    /** Injection point. */
    public static void enablePurpleHome() {
        purpleHome = true;
    }

    /** Injection point. */
    public static void enableAnonymousStream() {
        anonymousStream = true;
    }

    /** Injection point. */
    public static void enableExoBackend() {
        exoBackend = true;
    }

    /** Injection point. */
    public static void enableDeclineAds() {
        declineAds = true;
    }

    /** Injection point. */
    public static void enableCompactHome() {
        compactHome = true;
    }

    private static volatile Application app;

    static Context appContext() {
        return app;
    }

    /** Injection point: start of TwitchApplication.onCreate. */
    public static void install(Application application) {
        try {
            if (installed || application == null) return;
            installed = true;
            app = application;
            Settings.load(application);
            Diagnostics.recordCrashes(application);
            application.registerActivityLifecycleCallbacks(new Callbacks());
        } catch (Throwable t) {
            Log.w(TAG, "install failed", t);
        }
    }

    /**
     * The stream player: the largest player_pane on screen. Lists can hold small players of their
     * own (PurpleTV's clips row), and findViewById would return whichever comes first.
     */
    static View player(Context context, View root) {
        int id = id(context, "player_pane");
        if (id == 0 || root == null) return null;
        View[] best = {null};
        largest(root, id, best);
        return best[0];
    }

    private static void largest(View view, int id, View[] best) {
        if (view.getId() == id && view.isShown()) {
            View now = best[0];
            if (now == null || (long) view.getWidth() * view.getHeight() > (long) now.getWidth() * now.getHeight()) best[0] = view;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) largest(group.getChildAt(i), id, best);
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
            current = new java.lang.ref.WeakReference<>(activity);
            if (homeLandscape) HomeOrientation.release(activity);
            TopSwipeGuard.install(activity);
            if (drawUnderCutout) Cutout.apply(activity);
            if (!blackSideBars && !hideChatModePopup && !hideContentWarnings && !compactHome && !classicHome
                    && !drawUnderCutout && !purpleHome && !playerSwipes) return;
            if (WATCHERS.containsKey(activity) || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            Watcher watcher = new Watcher(activity, decor);
            WATCHERS.put(activity, watcher);
            decor.getViewTreeObserver().addOnGlobalLayoutListener(watcher);
            decor.getViewTreeObserver().addOnPreDrawListener(watcher);
            decor.addOnAttachStateChangeListener(watcher);
        } catch (Throwable t) {
            Log.w(TAG, "watch failed", t);
        }
    }

    private static final class Watcher implements ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final Activity activity;
        private final View decor;
        private final SideBars sideBars;
        private final ViewPass views;
        private final HomeChrome chrome;
        // Each feature fails on its own: an error in one must not switch the others off.
        private boolean viewsFailed, sideBarsFailed, chromeFailed;
        private int redone;

        Watcher(Activity activity, View decor) {
            this.activity = activity;
            this.decor = decor;
            sideBars = blackSideBars ? new SideBars(activity, decor) : null;
            views = hideChatModePopup || hideContentWarnings ? new ViewPass(activity, decor) : null;
            chrome = (compactHome || classicHome) && activity.getClass().getName().endsWith("LandingActivity")
                    ? new HomeChrome(activity, decor) : null;
        }

        private boolean immersiveFailed, purpleFailed, keyboardFailed;

        private static final long PASS_GAP_MS = 150;
        private long lastPass;
        private boolean passQueued;
        private final Runnable queuedPass = new Runnable() {
            @Override
            public void run() {
                passQueued = false;
                if (Watcher.this.decor.isAttachedToWindow()) runPass();
            }
        };

        /**
         * After each layout. While a list scrolls, the window is laid out on nearly every frame,
         * and the checks below each search the whole window: they run at most every 150 ms, the
         * first one at once and a last one after the layouts stop, so scrolling stays smooth.
         */
        @Override
        public void onGlobalLayout() {
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastPass >= PASS_GAP_MS) {
                runPass();
            } else if (!passQueued) {
                passQueued = true;
                decor.postDelayed(queuedPass, PASS_GAP_MS - (now - lastPass));
            }
        }

        private void runPass() {
            lastPass = android.os.SystemClock.uptimeMillis();
            if (drawUnderCutout && !immersiveFailed) {
                try {
                    Cutout.immersive(activity, decor);
                } catch (Throwable t) {
                    immersiveFailed = true;
                    Diagnostics.error("immersive player", t);
                }
            }
            if (playerSwipes) {
                try {
                    PlayerSwipes swipes = TopSwipeGuard.swipesOf(activity);
                    if (swipes != null) swipes.tick();
                } catch (Throwable t) {
                    Diagnostics.error("swipes", t);
                }
            }
            if (purpleHome && !keyboardFailed) {
                try {
                    ChatKeyboard.pass(activity, decor);
                } catch (Throwable t) {
                    keyboardFailed = true;
                    Diagnostics.error("chat above keyboard", t);
                }
            }
            if (purpleHome && !purpleFailed) {
                try {
                    PurpleHome.pass(activity, decor);
                } catch (Throwable t) {
                    purpleFailed = true;
                    Diagnostics.error("PurpleTV home", t);
                }
            }
            if (views != null && !viewsFailed) {
                try {
                    views.pass();
                } catch (Throwable t) {
                    viewsFailed = true;
                    Diagnostics.error("hiding views", t);
                }
            }
            if (sideBars != null && !sideBarsFailed) {
                try {
                    sideBars.update();
                } catch (Throwable t) {
                    sideBarsFailed = true;
                    Diagnostics.error("side bars", t);
                }
            }
        }

        /**
         * Before each frame: the compact home takes away what Twitch has shown again. If it had to,
         * this frame is not drawn and the window is laid out once more, so the change is never seen.
         * A frame is always drawn after a few in a row, in case something else keeps undoing it.
         */
        @Override
        public boolean onPreDraw() {
            if (chromeFailed || chrome == null) return true;
            try {
                if (chrome.pass() && ++redone <= 4) return false;
            } catch (Throwable t) {
                chromeFailed = true;
                Diagnostics.error("compact home", t);
            }
            redone = 0;
            return true;
        }

        /** A view's observer is merged into the window's when it attaches; listen again to be sure. */
        @Override
        public void onViewAttachedToWindow(View v) {
            ViewTreeObserver observer = decor.getViewTreeObserver();
            observer.removeOnGlobalLayoutListener(this);
            observer.addOnGlobalLayoutListener(this);
            observer.removeOnPreDrawListener(this);
            observer.addOnPreDrawListener(this);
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
