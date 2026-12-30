package app.southstar21.extension.shared.community;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Links from a theme's page on the web: {@code southstar21-reddit://theme/<id>?code=...}. {@link LinkActivity}
 * takes them and opens the app; once one of its pages is up, the menu opens on that theme's page. A link comes
 * from anywhere, so only the id is read from it, and it only shows what the server has under it.
 */
public final class ThemeLinks {
    private static final Pattern LINK = Pattern.compile("southstar21(?:-[a-z]+)?://theme/([a-z0-9]{15})/?(?:[?#].*)?", // i18n: skip
            Pattern.DOTALL);
    /** One that no page came up for by then is dropped. */
    static final long KEPT_MS = 120_000;
    /** A page that is still there this long after it came up is no splash screen. */
    private static final long STAYS_MS = 500;

    private static String waiting;
    private static long since;
    private static BiConsumer<Activity, String> opens;
    private static Screens screens;

    private ThemeLinks() {
    }

    /** The theme's id in {@code link}, or null if it isn't one of these links. */
    static String id(String link) {
        Matcher match = LINK.matcher(link == null ? "" : link);
        return match.matches() ? match.group(1) : null;
    }

    /** Keeps the theme {@code intent} asks for until the app is up, and opens the app. */
    static void take(Activity from, Intent intent) {
        String id = intent != null ? id(intent.getDataString()) : null;
        if (id != null && CommunityPatch.isIncluded()) {
            keep(id, SystemClock.elapsedRealtime());
        }
        Intent app = from.getPackageManager().getLaunchIntentForPackage(from.getPackageName());
        if (app != null) from.startActivity(app);
    }

    /**
     * Tells when the app is up. Call it with the main activity, as early or as often as it likes.
     *
     * @param open opens the menu on the page of the theme with an id
     */
    public static void follow(Activity main, BiConsumer<Activity, String> open) {
        if (!CommunityPatch.isIncluded()) return;
        try {
            opens = open;
            if (screens == null) {
                Application app = main.getApplication();
                if (app == null) return;
                screens = new Screens();
                app.registerActivityLifecycleCallbacks(screens);
            }
            screens.main = new WeakReference<>(main);
            // It may be up already, with nothing more to hear.
            if (waiting != null && main.hasWindowFocus()) screens.onActivityResumed(main);
        } catch (Throwable t) {
            Log.e(tag(), "Theme links are off", t);
        }
    }

    /** The theme waiting to be shown, once: null again after that, and when it has waited too long. */
    static String next(long now) {
        String id = now - since <= KEPT_MS ? waiting : null;
        waiting = null;
        return id;
    }

    static void keep(String id, long now) {
        waiting = id;
        since = now;
    }

    private static String tag() {
        CommunityApp app = CommunityApp.get();
        return app != null ? app.logTag() : "southstar21";
    }

    /** The app's pages as they come up. Another than the main one counts too, once that has been there. */
    private static final class Screens implements Application.ActivityLifecycleCallbacks {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private WeakReference<Activity> main;
        private WeakReference<Activity> up = new WeakReference<>(null);

        @Override
        public void onActivityResumed(Activity activity) {
            if (activity instanceof LinkActivity) return;
            up = new WeakReference<>(activity);
            if (waiting == null) return;
            handler.postDelayed(() -> show(activity), STAYS_MS);
        }

        private void show(Activity activity) {
            Activity first = main.get();
            if (waiting == null || up.get() != activity || activity.isFinishing() || activity.isDestroyed()
                    || first == null || first.isDestroyed()) return;
            String id = next(SystemClock.elapsedRealtime());
            if (id == null) return;
            try {
                opens.accept(activity, id);
            } catch (Throwable t) {
                Log.e(tag(), "A theme's link didn't open", t);
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (up.get() == activity) up.clear();
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle state) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
