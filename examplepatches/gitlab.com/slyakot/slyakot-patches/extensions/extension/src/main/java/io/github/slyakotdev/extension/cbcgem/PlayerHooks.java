package io.github.slyakotdev.extension.cbcgem;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;

import java.lang.ref.WeakReference;

/**
 * Shared player glue for the CBC Gem playback patches.
 *
 * The hooks are called from injected smali. The methods marked "Body supplied by the patch" are
 * stubs: the patch replaces them with calls into the app's obfuscated player, so this class does
 * not need the obfuscated names.
 */
@SuppressWarnings("unused")
public final class PlayerHooks {
    static final String TAG = "GemPlayer";

    private static WeakReference<Object> player = new WeakReference<>(null);
    private static WeakReference<Activity> activity = new WeakReference<>(null);

    private PlayerHooks() {
    }

    // region Hooks

    /** The ExoPlayer instance was created. */
    public static void onPlayerCreated(Object newPlayer) {
        player = new WeakReference<>(newPlayer);
        PlaybackSpeed.onNewPlayer();
    }

    /** End of the player screen's onCreate. */
    public static void onActivityCreated(Activity newActivity) {
        guard("create", () -> {
            Activity previous = activity.get();
            activity = new WeakReference<>(newActivity);
            if (pipEnabled()) {
                PictureInPicture.onActivityCreated(newActivity, previous);
            }
            if (speedEnabled()) {
                PlaybackSpeed.attach(newActivity);
            }
        });
    }

    /** The player moved to a new state (loading, playing, paused, seeking, ...). */
    public static void onPlayerState() {
        guard("state", () -> {
            if (speedEnabled()) {
                PlaybackSpeed.apply();
            }
            if (pipEnabled()) {
                PictureInPicture.update();
            }
        });
    }

    /**
     * The controls overlay is about to be laid out in the given mode (an app enum). Returns the mode
     * to use, which is the hidden one in the picture-in-picture window.
     */
    public static Object onControlsMode(Object mode) {
        Object result = mode;
        if (mode instanceof Enum && pipEnabled() && PictureInPicture.isActive()) {
            for (Object candidate : ((Enum<?>) mode).getDeclaringClass().getEnumConstants()) {
                if ("Hidden".equals(((Enum<?>) candidate).name())) {
                    result = candidate;
                }
            }
        }
        if (speedEnabled() && result instanceof Enum) {
            String name = ((Enum<?>) result).name();
            // The full controls, on the phone and on Android TV.
            PlaybackSpeed.setVisible("Content".equals(name) || "Visible".equals(name));
        }
        return result;
    }

    // endregion

    static Activity currentActivity() {
        return activity.get();
    }

    static boolean playing() {
        Object current = player.get();
        return current != null && isPlaying(current);
    }

    static boolean live() {
        Object current = player.get();
        return current == null || isLive(current);
    }

    static void togglePlayback() {
        Object current = player.get();
        if (current != null) {
            setPlayWhenReady(current, !isPlaying(current));
        }
    }

    static void pause() {
        Object current = player.get();
        if (current != null) {
            setPlayWhenReady(current, false);
        }
    }

    static void speed(float value) {
        Object current = player.get();
        if (current != null) {
            setSpeed(current, value);
        }
    }

    /** A patch bug must never take the player down with it. */
    static void guard(String what, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            Log.e(TAG, "Hook failed: " + what, e);
        }
    }

    // region Stubs

    /** Body supplied by the patch. */
    private static boolean speedEnabled() {
        return false;
    }

    /** Body supplied by the patch. */
    private static boolean pipEnabled() {
        return false;
    }

    /** Body supplied by the patch. */
    private static boolean isPlaying(Object player) {
        return false;
    }

    /** Body supplied by the patch. */
    private static boolean isLive(Object player) {
        return true;
    }

    /** Body supplied by the patch. */
    private static void setPlayWhenReady(Object player, boolean play) {
    }

    /** Body supplied by the patch. */
    private static void setSpeed(Object player, float value) {
    }

    // endregion

    /** Convenience base so callers implement only the lifecycle events they need. */
    abstract static class LifecycleAdapter implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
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

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
