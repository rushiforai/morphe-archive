package app.southstar21.extension.instagram.look;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentCallbacks;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;

/**
 * Text size: the font scale of each activity's configuration is the system's times the chosen
 * percent, so text scales the way Android's own font size setting does. Set before an activity
 * is created, and again only when Android hands out a new configuration. Instagram's main
 * activity handles rotation and size changes itself, so Android resets its resources to the
 * system's scale without making it again, and then puts the system's configuration into its own
 * resources too. Each activity hears its own changes, and the patch calls reapply after
 * Instagram's update, both before the views get the new configuration.
 */
final class FontScale {
    private static final String TAG = "southstar21/Look";
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Text size");
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Resources, Boolean> tracked = Collections.synchronizedMap(new WeakHashMap<>());
    private static float factor = 1f;
    private static final float MAX_SCALE = 2f;
    private static boolean failed;
    /** A text size other than 100% is in use. */
    static volatile boolean installed;

    private FontScale() {
    }

    static void install(Application app, int percent) {
        factor = percent / 100f;
        installed = true;
        apply(app.getResources());
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPreCreated(Activity a, Bundle b) {
                apply(a.getResources());
                follow(a);
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityResumed(Activity a) {
            }

            @Override
            public void onActivityPaused(Activity a) {
            }

            @Override
            public void onActivityStopped(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {
            }

            @Override
            public void onActivityDestroyed(Activity a) {
            }
        });
        // Android hands every resources the system's configuration again when it changes. An
        // activity's own update may come after this, so it is done once more right after.
        app.registerComponentCallbacks(new ComponentCallbacks() {
            @Override
            public void onConfigurationChanged(Configuration newConfig) {
                applyAll();
                MAIN.post(FontScale::applyAll);
            }

            @Override
            public void onLowMemory() {
            }
        });
    }

    private static void applyAll() {
        List<Resources> all;
        synchronized (tracked) {
            all = new ArrayList<>(tracked.keySet());
        }
        for (Resources r : all) apply(r);
    }

    /**
     * Instagram's activities put the new configuration into their own resources at the end of
     * their onConfigurationChanged, after the callbacks below, so the patch calls this right after.
     */
    static void reapply(Activity a) {
        apply(a.getResources());
    }

    /**
     * An activity's own configuration changes. From Android 13 callbacks registered on an
     * activity hear its changes (from Activity.onConfigurationChanged, after its resources were
     * updated and before its views are told); before that they would go to the application.
     */
    private static void follow(Activity a) {
        if (failed || Build.VERSION.SDK_INT < 33) return;
        try {
            a.registerComponentCallbacks(new ComponentCallbacks() {
                @Override
                public void onConfigurationChanged(Configuration newConfig) {
                    apply(a.getResources());
                }

                @Override
                public void onLowMemory() {
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "Text size: an activity can't be followed: " + t);
        }
    }

    private static void apply(Resources res) {
        if (failed) return;
        try {
            // Look's size on top of the system's, never past Android's own largest (2.0) unless the
            // system is there already: 130% of a 2.0 system size is more than any screen is laid out for.
            float system = Resources.getSystem().getConfiguration().fontScale;
            float target = Math.min(system * factor, Math.max(system, MAX_SCALE));
            tracked.put(res, Boolean.TRUE);
            Configuration current = res.getConfiguration();
            if (Math.abs(current.fontScale - target) < 0.001f) return;
            Configuration next = new Configuration(current);
            next.fontScale = target;
            res.updateConfiguration(next, res.getDisplayMetrics());
        } catch (Throwable t) {
            failed = true;
            Health.report(FEATURE, t);
        }
    }
}
