package app.laftel.extension.shared;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.laftel.extension.clipboard.TitleClipboard;
import app.laftel.extension.player.BookmarkFloat;
import app.laftel.extension.player.SwipeControls;
import app.laftel.extension.settings.StartupNotices;
import app.laftel.extension.text.TextCopy;

/**
 * Remembers the resumed Activity so extension UI can be shown without an Activity reference
 * from the caller. Registered once from {@link Utils#setContext}.
 */
public final class ActivityTracker {

    /** Called once, the first time any Activity of the process resumes. */
    public interface FirstResumeListener {
        void onFirstResume(Activity activity);
    }

    private static volatile WeakReference<Activity> resumed = new WeakReference<>(null);
    private static final List<FirstResumeListener> firstResumeListeners = new ArrayList<>();
    private static boolean registered;
    private static boolean firstResumeSeen;

    private ActivityTracker() {
    }

    static synchronized void register(Application app) {
        if (registered) return;
        registered = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                resumed = new WeakReference<>(activity);
                dispatchFirstResume(activity);
                // Does nothing unless the Copy text patch was applied (and never throws).
                TextCopy.onActivityResumed(activity);
                // Likewise for the Brightness and volume gestures patch.
                SwipeControls.onActivityResumed(activity);
                // Likewise for Playback bookmarks. Last, so that it sees the input before those two.
                BookmarkFloat.onActivityResumed(activity);
                // Likewise for Title clipboard, which watches no input.
                TitleClipboard.onActivityResumed(activity);
                // Likewise for Patch settings: its popups at the app's start.
                StartupNotices.onActivityResumed(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                StartupNotices.onActivityPaused(activity);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                StartupNotices.onActivityDestroyed(activity);
                if (resumed.get() == activity) {
                    resumed = new WeakReference<>(null);
                }
            }
        });
    }

    /** @return the last resumed Activity that is still alive, or null. */
    public static Activity getResumedActivity() {
        Activity activity = resumed.get();
        if (activity == null || activity.isFinishing()) return null;
        return activity;
    }

    /**
     * Runs the listener on the first resume of the process, or right away if that already happened
     * (then the activity argument may be null if no activity is resumed now).
     */
    public static void onFirstResume(FirstResumeListener listener) {
        synchronized (ActivityTracker.class) {
            if (!firstResumeSeen) {
                firstResumeListeners.add(listener);
                return;
            }
        }
        try {
            listener.onFirstResume(getResumedActivity());
        } catch (Throwable ex) {
            Utils.logException("First resume listener failure", ex);
        }
    }

    private static void dispatchFirstResume(Activity activity) {
        List<FirstResumeListener> listeners;
        synchronized (ActivityTracker.class) {
            if (firstResumeSeen) return;
            firstResumeSeen = true;
            listeners = new ArrayList<>(firstResumeListeners);
            firstResumeListeners.clear();
        }
        for (FirstResumeListener listener : listeners) {
            try {
                listener.onFirstResume(activity);
            } catch (Throwable ex) {
                Utils.logException("First resume listener failure", ex);
            }
        }
    }
}
