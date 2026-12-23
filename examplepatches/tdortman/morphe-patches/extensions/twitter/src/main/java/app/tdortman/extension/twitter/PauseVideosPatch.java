package app.tdortman.extension.twitter;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** All methods are called on the main thread. */
@SuppressWarnings("unused")
public final class PauseVideosPatch {
    /** Players this patch paused. They resume if the app returns before it releases them. */
    private static final Set<Object> pausedPlayers = Collections.newSetFromMap(new WeakHashMap<>());

    private static final Application.ActivityLifecycleCallbacks CALLBACKS =
            new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityPaused(Activity activity) {
                    // A video in picture-in-picture keeps playing,
                    // and a configuration change resumes the activity right away.
                    if (activity.isInPictureInPictureMode()
                            || activity.isChangingConfigurations()) {
                        return;
                    }

                    for (Object player : getVideoPlayers()) {
                        if (pauseIfPlaying(player)) pausedPlayers.add(player);
                    }
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    resumePausedPlayers();
                }

                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

                @Override
                public void onActivityStarted(Activity activity) {}

                @Override
                public void onActivityStopped(Activity activity) {}

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

                @Override
                public void onActivityDestroyed(Activity activity) {}
            };

    /** Injection point. */
    public static void registerActivity(Activity activity) {
        activity.registerActivityLifecycleCallbacks(CALLBACKS);
    }

    /** Injection point. */
    public static void onPictureInPictureModeChanged(boolean isInPictureInPictureMode) {
        // An activity that enters picture-in-picture by itself is paused before it enters.
        if (isInPictureInPictureMode) resumePausedPlayers();
    }

    private static void resumePausedPlayers() {
        for (Object player : pausedPlayers.toArray()) {
            resumeIfStillPaused(player);
        }
        pausedPlayers.clear();
    }

    /** The patch replaces the code of this method. Returns every video player of the app. */
    private static Object[] getVideoPlayers() {
        return new Object[0];
    }

    /**
     * The patch replaces the code of this method. Pauses the player if it is set to play, and marks
     * it as the app does for a pause it later resumes from. Returns whether it paused.
     */
    private static boolean pauseIfPlaying(Object player) {
        return false;
    }

    /**
     * The patch replaces the code of this method. Resumes the player, unless the app paused,
     * stopped or reused it since {@link #pauseIfPlaying}, which removes the mark.
     */
    private static void resumeIfStillPaused(Object player) {}
}
