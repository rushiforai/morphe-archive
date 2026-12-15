package app.mapsvoice.extension.livecard.nowplaying;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Added to Maps' manifest by the "Live card: Now playing" patch. Android creates it when Maps starts; it then puts the
 * {@link NowPlayingCard} on Maps' main screen and keeps a connection to the music apps' players while Maps is on
 * screen. It holds no data.
 * <p>
 * Logcat tag: {@code MapsNowPlaying}.
 */
public final class NowPlaying extends ContentProvider {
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
    private static final Runnable release = () -> {
        if (started == 0 && player != null) player.stop();
    };

    // Patch options: the patch replaces these bodies.

    /** "Lyrics" option. */
    static boolean lyricsEnabled() {
        return true;
    }


    /** "Music apps" option: package names separated by commas, or "" for YouTube Music and Spotify. */
    static String musicAppsOption() {
        return "";
    }

    /** The "Music apps" option's package names, in its order (none: YouTube Music and Spotify). */
    static String[] musicApps() {
        java.util.List<String> apps = new java.util.ArrayList<>();
        for (String part : musicAppsOption().split("[,;\\s]+")) {
            if (!part.isEmpty() && !apps.contains(part)) apps.add(part);
        }
        return apps.toArray(new String[0]);
    }

    static void background(Runnable r) {
        worker.execute(r);
    }

    @Override
    public boolean onCreate() {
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
        return true;
    }

    private static final class Watcher implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityStarted(Activity activity) {
            started++;
            main.removeCallbacks(release);
            try {
                player.start();
            } catch (Throwable error) {
                Log.w(TAG, "could not connect", error);
            }
        }

        @Override
        public void onActivityStopped(Activity activity) {
            started = Math.max(0, started - 1);
            if (started == 0) main.postDelayed(release, RELEASE_MS);
        }

        @Override
        public void onActivityResumed(Activity activity) {
            try {
                attach(activity);
            } catch (Throwable error) {
                Log.w(TAG, "could not show the card on " + activity, error);
            }
        }

        @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
        @Override public void onActivityDestroyed(Activity activity) {}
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

    // A starter only: no data.

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
