package app.morphe.extension.syncforreddit.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * A weak map keyed by a view, a screen, or a window, which forgets everything of a screen's as
 * that screen is destroyed.
 *
 * <p>A {@link WeakHashMap} only lets a key go once nothing else holds it, and its own values hold
 * their entries strongly. So a value that leads back to its key, a listener holding the view, a
 * record of a view's parent, a saved background that holds its view, keeps the key, and the key's
 * whole screen, in memory for good. That is easy to write and impossible to see, and every thread
 * and subreddit window opened stayed in memory until the app ran out of it and crashed. Measured
 * by heap dumps: each chain from a GC root to a closed screen ran through one of these maps.
 *
 * <p>Making every value hold nothing is fragile, since any new map can get it wrong again. Instead
 * each map of this kind is emptied of a screen's entries as Android destroys the screen, which is
 * when nothing of it will be drawn again. Use it for every weak map whose keys are views, screens,
 * or windows.
 *
 * @noinspection unused
 */
public final class ScreenMap<K, V> extends WeakHashMap<K, V> {
    /** Every map of this kind, which are static fields and live as long as the process. */
    private static final List<ScreenMap<?, ?>> all =
            Collections.synchronizedList(new ArrayList<>());
    private static volatile boolean watching;

    public ScreenMap() {
        super();
        all.add(this);
    }

    @Override
    public V put(K key, V value) {
        if (!watching) watch(key);
        return super.put(key, value);
    }

    /** Registers the one watcher of screens being destroyed, through the first key's context. */
    private static synchronized void watch(Object key) {
        if (watching) return;
        Context context = contextOf(key);
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (!(app instanceof Application)) return;
        watching = true;
        ((Application) app).registerActivityLifecycleCallbacks(
                new Application.ActivityLifecycleCallbacks() {
                    @Override
                    public void onActivityDestroyed(Activity activity) {
                        forget(activity);
                    }

                    @Override public void onActivityCreated(Activity activity, Bundle state) {}
                    @Override public void onActivityStarted(Activity activity) {}
                    @Override public void onActivityResumed(Activity activity) {}
                    @Override public void onActivityPaused(Activity activity) {}
                    @Override public void onActivityStopped(Activity activity) {}
                    @Override public void onActivitySaveInstanceState(Activity activity,
                                                                      Bundle state) {}
                });
    }

    /** Takes every entry belonging to a screen out of every map of this kind. */
    private static void forget(Activity screen) {
        int forgotten = 0;
        synchronized (all) {
            for (ScreenMap<?, ?> map : all) {
                Set<?> keys = map.keySet();
                List<Object> gone = new ArrayList<>();
                for (Object key : keys) {
                    if (key != null && activityOf(contextOf(key)) == screen) gone.add(key);
                }
                for (Object key : gone) map.remove(key);
                forgotten += gone.size();
            }
        }
        int count = forgotten;
        Logger.printDebug(() -> "screens: forgot " + count + " entries of "
                + screen.getClass().getSimpleName() + " as it closed");
    }

    private static Context contextOf(Object key) {
        if (key instanceof View) return ((View) key).getContext();
        if (key instanceof Activity) return (Activity) key;
        if (key instanceof Window) return ((Window) key).getContext();
        return null;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
