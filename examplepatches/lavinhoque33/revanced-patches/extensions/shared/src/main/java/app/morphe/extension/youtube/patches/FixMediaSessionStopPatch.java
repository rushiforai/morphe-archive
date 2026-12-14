/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.app.Activity;
import android.app.ActivityManager;
import android.os.Build;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.Logger;

/**
 * All players share one media session and one background playback. The player that starts the session
 * is its owner, and a session stop or a background playback stop from another player is ignored
 * (YouTube 21.42+ does it for the session stop with an A/B flag).
 */
@SuppressWarnings("unused")
public final class FixMediaSessionStopPatch {

    /** Native background transition for one player. */
    public interface BackgroundPlayback {
        boolean patch_isPlaying();
        boolean patch_isIdle();
        boolean patch_canPlayInBackground();
        void patch_prepare();
        void patch_moveToForeground();
        void patch_stop();
    }

    private static final String BACKGROUND_PLAYER_SERVICE_CLASS =
            "com.google.android.libraries.youtube.player.background.service.BackgroundPlayerService";

    @Nullable
    private static final ForegroundHandoff handoff = ForegroundHandoff.forSdk(Build.VERSION.SDK_INT);

    private static WeakReference<Object> ownerRef = new WeakReference<>(null);

    /**
     * Player that is calling the session stop, or null if the stop is not made by a player.
     */
    @Nullable
    private static Object stoppingPlayer;

    /**
     * Player that is calling the background playback stop, or null if the stop is not made by a player.
     */
    @Nullable
    private static Object backgroundStoppingPlayer;

    /**
     * Injection point.
     */
    public static void setMediaSessionOwner(Object player) {
        if (ownerRef.get() != player) {
            Logger.printDebug(() -> "Media session owner changed to: " + player);
            ownerRef = new WeakReference<>(player);
        }
    }

    /**
     * Injection point.
     */
    public static void setMediaSessionStoppingPlayer(Object player) {
        stoppingPlayer = player;
    }

    /**
     * Injection point.
     */
    public static void setBackgroundPlaybackStoppingPlayer(Object player) {
        backgroundStoppingPlayer = player;
    }

    /**
     * @return False if the stop is made by a player that is not the owner of the session.
     */
    private static boolean isOwnerOrUnknown(@Nullable Object player, String stop) {
        if (player == null) {
            return true;
        }

        Object owner = ownerRef.get();
        if (owner != null && owner != player) {
            Logger.printDebug(() -> "Ignoring " + stop + " of player: " + player
                    + " that is not the owner: " + owner);
            return false;
        }
        return true;
    }

    /**
     * Injection point.
     *
     * @return If the media session can be stopped.
     */
    public static boolean isMediaSessionStopAllowed(boolean playbackDestroyed) {
        Object player = stoppingPlayer;
        stoppingPlayer = null;
        if (!isOwnerOrUnknown(player, "media session stop")) {
            return false;
        }

        if (player != null && playbackDestroyed) {
            ownerRef = new WeakReference<>(null);
        }
        return true;
    }

    /**
     * Injection point.
     *
     * @return If the background playback can be stopped (media notification and background player service).
     */
    public static boolean isBackgroundPlaybackStopAllowed() {
        Object player = backgroundStoppingPlayer;
        backgroundStoppingPlayer = null;
        return isOwnerOrUnknown(player, "background playback stop");
    }

    /** Injection point. */
    public static void setBackgroundPlayback(BackgroundPlayback playback) {
        if (handoff != null) {
            handoff.register(playback);
        }
    }

    /** Injection point in the native background service promotion branch. */
    public static boolean isAppInBackground(boolean original) {
        return original || (handoff != null && handoff.isPromotingOnCurrentThread());
    }

    /** Injection point before YouTube's pause handling, while the activity is still visible. */
    public static void onMainActivityPaused(Activity activity) {
        if (handoff == null) return;

        try {
            handoff.onPause(activity.isFinishing(), activity.isInPictureInPictureMode(),
                    () -> isBackgroundPlayerServiceInForeground(activity));
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Background playback preparation on pause failed", ex);
        }
    }

    /** Injection point after YouTube decides whether playback will continue in the background. */
    public static void onMainActivityStopped() {
        if (handoff == null) return;

        try {
            handoff.onStop(FixMediaSessionStopPatch::isAppStillVisible);
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Background playback cleanup on stop failed", ex);
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean isBackgroundPlayerServiceInForeground(Activity activity) {
        ActivityManager manager = activity.getSystemService(ActivityManager.class);
        if (manager == null) return false;

        // Android only lists services of this app.
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (service.foreground && BACKGROUND_PLAYER_SERVICE_CLASS.equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAppStillVisible() {
        ActivityManager.RunningAppProcessInfo process = new ActivityManager.RunningAppProcessInfo();
        ActivityManager.getMyMemoryState(process);
        return process.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
    }

    /** Android 17 requires media services to enter the foreground before the activity leaves it. */
    static final class ForegroundHandoff {
        private static final int ANDROID_17_API = 37;

        private final List<WeakReference<BackgroundPlayback>> registered = new ArrayList<>();

        // Used only on the main thread between pause and stop.
        private final List<BackgroundPlayback> preparedWhilePaused = new ArrayList<>();
        private boolean serviceWasInForeground;

        @Nullable
        private Thread promotionThread;

        @Nullable
        static ForegroundHandoff forSdk(int sdkInt) {
            return sdkInt >= ANDROID_17_API ? new ForegroundHandoff() : null;
        }

        void register(BackgroundPlayback playback) {
            synchronized (registered) {
                registered.removeIf(ref -> ref.get() == null);
                registered.add(new WeakReference<>(playback));
            }
        }

        boolean isPromotingOnCurrentThread() {
            return promotionThread != null && promotionThread == Thread.currentThread();
        }

        void onPause(boolean finishing, boolean inPictureInPicture, BooleanSupplier serviceInForeground) {
            if (finishing || inPictureInPicture) return;

            for (BackgroundPlayback playback : livePlaybacks()) {
                if (!playback.patch_isPlaying() || !playback.patch_isIdle()
                        || preparedWhilePaused.contains(playback) || !playback.patch_canPlayInBackground()) {
                    continue;
                }

                if (preparedWhilePaused.isEmpty()) {
                    serviceWasInForeground = serviceInForeground.getAsBoolean();
                }

                // Keep the cleanup record even if promotion fails after native preparation binds the service.
                preparedWhilePaused.add(playback);
                playback.patch_prepare();

                // Only this synchronous invocation sees the app as backgrounded.
                promotionThread = Thread.currentThread();
                try {
                    playback.patch_moveToForeground();
                } finally {
                    promotionThread = null;
                }
            }
        }

        private List<BackgroundPlayback> livePlaybacks() {
            synchronized (registered) {
                if (registered.isEmpty()) return List.of();

                List<BackgroundPlayback> playbacks = new ArrayList<>();
                for (WeakReference<BackgroundPlayback> ref : registered) {
                    BackgroundPlayback playback = ref.get();
                    if (playback != null) {
                        playbacks.add(playback);
                    }
                }
                return playbacks;
            }
        }

        void onStop(BooleanSupplier appStillVisible) {
            if (preparedWhilePaused.isEmpty() || appStillVisible.getAsBoolean()) return;

            try {
                if (serviceWasInForeground) return;

                // Other players can share the service. If native handling retained it, do not stop any of them.
                for (BackgroundPlayback playback : preparedWhilePaused) {
                    if (!playback.patch_isIdle()) return;
                }

                for (BackgroundPlayback playback : preparedWhilePaused) {
                    playback.patch_stop();
                }
            } finally {
                preparedWhilePaused.clear();
            }
        }
    }
}
