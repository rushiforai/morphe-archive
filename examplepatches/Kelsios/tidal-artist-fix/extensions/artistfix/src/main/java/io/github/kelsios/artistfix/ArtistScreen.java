package io.github.kelsios.artistfix;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Lifecycle;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;

/**
 * Finds the artist page on the screen and makes it load again in place.
 *
 * <p>TIDAL loads the page whenever it comes back to the front, for example from an album. Pausing
 * and resuming it has the same effect without leaving it. Opening the artist's link again does not
 * work: links to the page that is already open are ignored.
 *
 * <p>TIDAL's build is shrunk, so only fragment methods are used here that the app is known to have.
 */
final class ArtistScreen {

    private static final String TAG = "TidalArtistFix";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long PAUSE_MS = 40L;
    /** A page that loads again starts doing so at once. */
    private static final long LOOK_MS = 50L;
    private static final long WAIT_MS = 300L;
    private static final long WAIT_LAST_MS = 900L;
    private static final long LOOK_AT_CREDITS_MS = 250L;
    private static final int MOST_TEXTS = 200;
    /** Which way worked before for which kind of page. Only used on the main thread. */
    private static final Map<String, Lifecycle.State> WORKS = new HashMap<>();

    enum Outcome {
        /** The page loads again. */
        REFRESHED,
        /** Another screen is in front. The page loads by itself when the user returns to it. */
        NOT_IN_FRONT,
        FAILED
    }

    interface OnOutcome {
        void run(Outcome outcome);
    }

    private static final Pattern LIST = Pattern.compile("view-all");

    private static volatile WeakReference<Activity> current = new WeakReference<>(null);

    private ArtistScreen() {
    }

    static void onAppCreate(Context context) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!(app instanceof Application)) {
            return;
        }
        ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                current = new WeakReference<>(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (current.get() == activity) {
                    current = new WeakReference<>(null);
                }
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
        });
    }

    /** The activity in front, or null. */
    static Activity activity() {
        Activity activity = current.get();
        return activity == null || activity.isFinishing() || activity.isDestroyed() ? null : activity;
    }

    /**
     * If MaterialTidal's cache is installed as well, it has to forget the pages of an artist, or it would answer
     * for the next two minutes.
     */
    static void forget(String artistId) {
        if (!artistId.isEmpty() && pageCache() != null) {
            try {
                pageCache().invoke(null, artistId, false);
            } catch (ReflectiveOperationException | RuntimeException e) {
                Log.w(TAG, "The cache of MaterialTidal keeps the page for a while", e);
            }
        }
    }

    private static Method pageCache;
    private static boolean pageCacheKnown;

    private static synchronized Method pageCache() {
        if (!pageCacheKnown) {
            pageCacheKnown = true;
            try {
                pageCache = Class.forName("dev.materialtidal.extension.tidal.cache.DynamicPageRamCache")
                        .getMethod("invalidateByToken", String.class, boolean.class);
            } catch (ReflectiveOperationException | LinkageError notInstalled) {
                pageCache = null;
            }
        }
        return pageCache;
    }

    /**
     * The texts on the credits screen, from top to bottom. Empty when it is not in front, or when the app is
     * busy. Not for the main thread.
     *
     * @param delayMs gives the app time to show something first
     */
    static List<String> creditsOnScreen(long delayMs) {
        FutureTask<List<String>> look = new FutureTask<>(() -> {
            List<String> out = new ArrayList<>();
            Activity activity = activity();
            if (activity instanceof FragmentActivity) {
                for (Fragment fragment : ((FragmentActivity) activity).getSupportFragmentManager().getFragments()) {
                    if (fragment != null && fragment.isAdded() && !fragment.isHidden() && fragment.getView() != null
                            && fragment.getClass().getName().contains("contributor")) {
                        out.clear();
                        collect(fragment.getView(), out);
                    }
                }
            }
            return out;
        });
        MAIN.postDelayed(look, delayMs);
        try {
            return look.get(delayMs + LOOK_AT_CREDITS_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException e) {
            look.cancel(false);
        }
        return Collections.emptyList();
    }

    private static void collect(View view, List<String> out) {
        if (view.getVisibility() != View.VISIBLE || out.size() == MOST_TEXTS) {
            return;
        }
        if (view instanceof TextView && ((TextView) view).getText().length() > 0) {
            out.add(((TextView) view).getText().toString());
        } else if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                collect(((ViewGroup) view).getChildAt(i), out);
            }
        }
    }

    /** Loads the artist's page again if it is in front. Can be called from any thread. */
    static void refresh(String artistId, OnOutcome onOutcome) {
        MAIN.post(() -> {
            try {
                Activity activity = activity();
                if (!(activity instanceof FragmentActivity)) {
                    onOutcome.run(Outcome.NOT_IN_FRONT);
                    return;
                }
                FragmentManager manager = ((FragmentActivity) activity).getSupportFragmentManager();
                Fragment page = findPage(manager, artistId);
                if (page == null || manager.isStateSaved()) {
                    onOutcome.run(Outcome.NOT_IN_FRONT);
                    return;
                }
                forget(artistId);
                forget(ArtistFixInterceptor.routeOf(artistId));
                boolean list = isList(page);
                String kind = page.getClass().getName() + (list ? " (list)" : "");
                // Stronger than pausing: builds the page's view again.
                Runnable rebuild = () -> bounce(manager, page, kind, artistId, Lifecycle.State.CREATED, WAIT_LAST_MS,
                        worked -> onOutcome.run(worked ? Outcome.REFRESHED : Outcome.FAILED));
                // So far, pausing was enough for lists and never for the page itself.
                if (WORKS.getOrDefault(kind, list ? Lifecycle.State.STARTED : Lifecycle.State.CREATED)
                        == Lifecycle.State.CREATED) {
                    rebuild.run();
                    return;
                }
                bounce(manager, page, kind, artistId, Lifecycle.State.STARTED, WAIT_MS, worked -> {
                    if (worked) {
                        onOutcome.run(Outcome.REFRESHED);
                    } else {
                        rebuild.run();
                    }
                });
            } catch (Throwable t) {
                Log.w(TAG, "Could not refresh the page", t);
                onOutcome.run(Outcome.FAILED);
            }
        });
    }

    private interface OnChecked {
        void run(boolean worked);
    }

    private static void bounce(FragmentManager manager, Fragment page, String kind, String artistId,
                               Lifecycle.State down, long waitMs, OnChecked onChecked) {
        long start = System.currentTimeMillis();
        limit(manager, page, down);
        MAIN.postDelayed(() -> {
            try {
                limit(manager, page, Lifecycle.State.RESUMED);
            } catch (Throwable t) {
                Log.w(TAG, "Could not resume the page", t);
            }
            look(kind, artistId, down, start, waitMs, onChecked);
        }, PAUSE_MS);
    }

    /** Waits until the page has started to load again, but not longer than needed. */
    private static void look(
            String kind, String artistId, Lifecycle.State down, long start, long waitMs, OnChecked onChecked) {
        MAIN.postDelayed(() -> {
            boolean worked = ArtistFixInterceptor.wasLoadedSince(artistId, start);
            long ms = System.currentTimeMillis() - start;
            if (!worked && ms >= 0 && ms < waitMs) {
                look(kind, artistId, down, start, waitMs, onChecked);
                return;
            }
            if (worked) {
                WORKS.put(kind, down);
            }
            Trace.i("Refresh of " + kind + " via " + down + ": " + (worked ? "worked" : "no effect") + " in " + ms + " ms");
            onChecked.run(worked);
        }, LOOK_MS);
    }

    private static void limit(FragmentManager manager, Fragment page, Lifecycle.State state) {
        FragmentTransaction change = manager.beginTransaction();
        change.setMaxLifecycle(page, state);
        change.commitNowAllowingStateLoss();
    }

    /** The view of the artist's page if it is in front, or null. Lists opened from it do not count. */
    static View pageView(String artistId) {
        Activity activity = activity();
        Fragment page = activity instanceof FragmentActivity
                ? findPage(((FragmentActivity) activity).getSupportFragmentManager(), artistId) : null;
        return page == null || isList(page) ? null : page.getView();
    }

    /** "View all" opens the same kind of screen as the page itself. */
    private static boolean isList(Fragment page) {
        return mentions(page.getArguments(), LIST);
    }

    /** The visible page of this artist, or null. */
    private static Fragment findPage(FragmentManager manager, String artistId) {
        // The screen knows the ID of the link, which may be another profile of the artist.
        Pattern id = Pattern.compile("(?<![0-9])(?:" + artistId + "|" + ArtistFixInterceptor.routeOf(artistId) + ")(?![0-9])");
        List<Fragment> all = manager.getFragments();
        Fragment byName = null;
        for (int i = all.size() - 1; i >= 0; i--) {
            Fragment fragment = all.get(i);
            if (fragment == null || !fragment.isAdded() || fragment.isHidden() || fragment.getView() == null) {
                continue;
            }
            if (mentions(fragment.getArguments(), id)) {
                return fragment;
            }
            String name = fragment.getClass().getName().toLowerCase(Locale.ROOT);
            if (byName == null && (name.contains("artist") || name.contains("profile"))
                    && ArtistFixInterceptor.isLastPage(artistId)) {
                byName = fragment;
            }
        }
        return byName;
    }

    private static boolean mentions(Bundle arguments, Pattern text) {
        if (arguments != null) {
            for (String key : arguments.keySet()) {
                @SuppressWarnings("deprecation")
                Object value = arguments.get(key);
                if (!key.contains("hashcode") && value != null && text.matcher(String.valueOf(value)).find()) {
                    return true;
                }
            }
        }
        return false;
    }
}
