package app.mapsvoice.extension.livecard.nowplaying;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.mapsvoice.extension.StartsWithApp;

/**
 * Added to Maps' manifest by the "Live card: Now playing" patch. Android creates it when Maps starts; it then puts the
 * {@link NowPlayingCard} on Maps' main screen and keeps a connection to the music apps' players while Maps is on
 * screen. It holds no data.
 * <p>
 * Logcat tag: {@code MapsNowPlaying}.
 */
public final class NowPlaying extends StartsWithApp {
    static final String TAG = "MapsNowPlaying";
    /** Maps went to the background: let the player go after this long (not on a quick screen change). */
    private static final long RELEASE_MS = 10_000;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MapsNowPlaying");
        t.setDaemon(true);
        return t;
    });
    private static Player player;
    private static int started;
    /** The class of Maps' main screen (null = not known: every screen of Maps). */
    private static String mainScreen;
    /**
     * The first time Maps opens, the card and the music apps wait until its screen has been drawn and this much longer: Maps
     * loads the map then, and building the card, unpacking the card module and waking the music apps took the processor from
     * it (Faster Maps; owner, 2026-12-30). At the latest after {@link #LATEST_MS}.
     */
    private static final long AFTER_DRAWN_MS = 1_500, LATEST_MS = 6_000;
    private static boolean ready, waiting;
    /** Maps' main screen, waiting for its card. */
    private static java.lang.ref.WeakReference<Activity> waits;
    private static final Runnable begin = NowPlaying::begin;
    private static final Runnable release = () -> {
        if (started == 0 && player != null) player.stop();
    };

    // Patch options: the patch replaces these bodies.

    /** "Lyrics" option. */
    static boolean lyricsEnabled() {
        return true;
    }


    /** "Music apps" option: package names separated by commas, or "" for any app. */
    static String musicAppsOption() {
        return "";
    }

    /** The "Music apps" option's package names, in its order (none: any app). */
    static String[] musicApps() {
        java.util.List<String> apps = new java.util.ArrayList<>();
        for (String part : musicAppsOption().split("[,;\\s]+")) {
            if (!part.isEmpty() && !apps.contains(part)) apps.add(part);
        }
        return apps.toArray(new String[0]);
    }

    /** Notification access may have been given or taken away (main thread). */
    static void musicAccessChanged() {
        if (player != null) player.accessChanged();
    }

    /** {@link Player#isBlocked}. */
    static boolean musicAccessBlocked() {
        return player != null && player.isBlocked();
    }

    /** {@link Player#patched}: whether YouTube Music or Spotify is patched for the card, null: not known. */
    static Boolean musicAppPatched(String app) {
        return player == null ? null : player.patched(app);
    }

    static void background(Runnable r) {
        worker.execute(r);
    }

    @Override
    protected void started() {
        try {
            Context context = getContext();
            Context app = context == null ? null : context.getApplicationContext();
            if (app instanceof Application) {
                player = new Player(app);
                mainScreen = findMainScreen(app);
                Log.i(TAG, "card on " + (mainScreen == null ? "every screen" : mainScreen)
                        + ", lyrics " + (lyricsEnabled() ? "on" : "off"));
                ((Application) app).registerActivityLifecycleCallbacks(new Watcher());
            }
        } catch (Throwable error) {
            Log.w(TAG, "start failed", error);
        }
    }

    private static final class Watcher implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityStarted(Activity activity) {
            started++;
            main.removeCallbacks(release);
            if (ready) connect();
        }

        @Override
        public void onActivityStopped(Activity activity) {
            started = Math.max(0, started - 1);
            if (started == 0) main.postDelayed(release, RELEASE_MS);
        }

        @Override
        public void onActivityResumed(Activity activity) {
            if (!ready && waitForMap(activity)) return;
            musicAccessChanged();   // given in Android's settings meanwhile, say
            show(activity);
        }

        @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
        @Override public void onActivityDestroyed(Activity activity) {}
    }

    private static void connect() {
        try {
            player.start();
        } catch (Throwable error) {
            Log.w(TAG, "could not connect", error);
        }
    }

    private static void show(Activity activity) {
        try {
            attach(activity);
        } catch (Throwable error) {
            Log.w(TAG, "could not show the card on " + activity, error);
        }
    }

    /** Maps opens: begins once its screen has been drawn. False: begun already ([activity] is one of the patches' screens). */
    private static boolean waitForMap(Activity activity) {
        if (activity.getClass().getName().startsWith("app.mapsvoice.")) {   // Settings show what the player knows
            begin();
            return false;
        }
        waits = new java.lang.ref.WeakReference<>(activity);
        if (waiting) return true;
        waiting = true;
        main.postDelayed(begin, LATEST_MS);
        final View screen = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (screen == null) return true;
        screen.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                screen.getViewTreeObserver().removeOnPreDrawListener(this);
                if (!ready) {
                    main.removeCallbacks(begin);
                    main.postDelayed(begin, AFTER_DRAWN_MS);
                }
                return true;
            }
        });
        return true;
    }

    private static void begin() {
        if (ready) return;
        ready = true;
        main.removeCallbacks(begin);
        if (started > 0) connect();
        Activity activity = waits == null ? null : waits.get();
        waits = null;
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) show(activity);
    }

    /** Puts the card on [activity] if it is Maps' main screen and doesn't have it yet. */
    private static void attach(Activity activity) {
        String name = activity.getClass().getName();
        if (name.startsWith("app.mapsvoice.")) return;   // the patches' own screens
        if (mainScreen != null && !mainScreen.equals(name)) return;
        if (activity.getWindow() == null || activity.getWindow().isFloating()) return;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return;
        final FrameLayout parent = (FrameLayout) content;
        View existing = parent.findViewWithTag(NowPlayingCard.TAG_VIEW);
        if (existing != null) {
            existing.bringToFront();   // Maps may have added its own views since
            return;
        }
        final NowPlayingCard card = new NowPlayingCard(activity, player);
        parent.addView(card, NowPlayingCard.layoutParams(card));
        parent.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (card.getParent() != parent) {
                    v.removeOnLayoutChangeListener(this);
                    return;
                }
                if (r - l != or - ol || b - t != ob - ot) card.place();
            }
        });
        Log.i(TAG, "card added to " + name);
    }

    /** Maps' main screen: the activity its app icon opens (an alias resolved to its activity). */
    private static String findMainScreen(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            Intent launch = pm.getLaunchIntentForPackage(context.getPackageName());
            if (launch == null) {
                launch = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MAPS)
                        .setPackage(context.getPackageName());
                if (launch.resolveActivity(pm) == null) return null;
                launch.setComponent(launch.resolveActivity(pm));
            }
            ComponentName component = launch.getComponent();
            if (component == null) return null;
            ActivityInfo info = pm.getActivityInfo(component, 0);
            return TextUtils.isEmpty(info.targetActivity) ? info.name : info.targetActivity;
        } catch (Throwable error) {
            Log.w(TAG, "could not find Maps' main screen", error);
            return null;
        }
    }
}
