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
import android.app.Application;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;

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

    public interface NotificationPlayback extends BackgroundPlayback {
        void patch_dismissNotification();
    }

    private static final String BACKGROUND_PLAYER_SERVICE_CLASS =
            "com.google.android.libraries.youtube.player.background.service.BackgroundPlayerService";

    public interface MediaSession {
        boolean patch_isActive();
        void patch_start();
    }

    private static final ForegroundHandoff handoff = new ForegroundHandoff(Build.VERSION.SDK_INT);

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
        handoff.register(playback);
    }

    /** Injection point in the shared session constructor. */
    public static void setMediaSession(MediaSession session) {
        handoff.registerSession(session);
    }

    /** Injection point before native notification preparation. */
    public static boolean isBackgroundPlaybackPrepareAllowed() {
        return handoff.isPrepareAllowed();
    }

    @Nullable
    private static AppVisibility visibility;

    // All supported builds can defer foreground-service start until the service connects. Android 17
    // can deny that late start even when YouTube still considers itself visible. Keep the early handoff.
    public static boolean supportsBackgroundOnly() {
        return handoff.supportsBackgroundOnly();
    }

    public static void onMainActivityResumed(Activity activity) {
        if (!supportsBackgroundOnly()) return;

        try {
            boolean enabled = Settings.MEDIA_NOTIFICATION_ONLY_IN_BACKGROUND.get();
            if (enabled && visibility == null) {
                visibility = new AppVisibility(handoff);
                activity.getApplication().registerActivityLifecycleCallbacks(visibility);
                visibility.started.add(activity);
            } else if (!enabled && visibility != null) {
                activity.getApplication().unregisterActivityLifecycleCallbacks(visibility);
                visibility = null;
            }
            handoff.onResume(enabled);
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Background playback cleanup on resume failed", ex);
        }
    }

    public static void onMainActivityStopping(Activity activity) {
        if (visibility != null) visibility.onActivityStopped(activity);
    }

    public static void onPictureInPictureChanged(boolean inPip) {
        if (inPip && visibility != null) visibility.leave();
    }

    public static void onScreenOff() {
        if (visibility != null) visibility.leave();
    }

    // MainActivity pauses for dialogs and stops for other YouTube activities. Only the last visible
    // activity leaving the screen is a background transition. PiP is handled separately.
    static final class AppVisibility implements Application.ActivityLifecycleCallbacks {
        private final Set<Activity> started = new HashSet<>();
        private final ForegroundHandoff handoff;

        AppVisibility(ForegroundHandoff handoff) {
            this.handoff = handoff;
        }

        @Override
        public void onActivityStarted(Activity activity) {
            if (!started.add(activity) || started.size() != 1) return;
            try {
                handoff.onResume(true);
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Foreground notification cleanup failed", ex);
            }
        }

        @Override
        public void onActivityPreStopped(Activity activity) {
            // Publish before the last activity's own stop handler changes playback state.
            onActivityStopped(activity);
        }

        @Override
        public void onActivityStopped(Activity activity) {
            if (!started.remove(activity) || !started.isEmpty()
                    || activity.isChangingConfigurations() || activity.isFinishing()) return;
            leave();
        }

        void leave() {
            try {
                handoff.onLeave(PlayerType.getCurrent());
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Background notification failed", ex);
            }
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) {}
        @Override
        public void onActivityResumed(Activity activity) {
            // Returning to an internal activity after screen-off need not start MainActivity again.
            if (Build.VERSION.SDK_INT >= 24 && activity.isInPictureInPictureMode()) return;
            try {
                handoff.onResume(true);
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Resumed notification cleanup failed", ex);
            }
        }
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        @Override public void onActivityDestroyed(Activity activity) { started.remove(activity); }
    }

    /** Injection point in the native background service promotion branch. */
    public static boolean isAppInBackground(boolean original) {
        return handoff.isPromotingOnCurrentThread() || handoff.isAppInBackground(original);
    }

    /** Service callbacks must retain native visibility on the original Android 17 handoff. */
    public static boolean isPublicationRequested(boolean original) {
        return handoff.isAppInBackground(original);
    }

    /** Only the alternate connection's promotion check sees a pending handoff, not the native state machine. */
    public static int promotionTransition(int original) {
        return handoff.promotionTransition(original);
    }

    public static void onTransitionChanged() {
        handoff.onTransitionChanged();
    }

    /** Injection point before YouTube's pause handling, while the activity is still visible. */
    public static void onMainActivityPaused(Activity activity) {
        try {
            if (!handoff.requiresEarlyPromotion && !handoff.backgroundOnly) return;
            boolean inPip = Build.VERSION.SDK_INT >= 24 && activity.isInPictureInPictureMode();
            handoff.onPause(activity.isFinishing(), inPip, PlayerType.getCurrent(),
                    () -> isBackgroundPlayerServiceInForeground(activity));
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Background playback preparation on pause failed", ex);
        }
    }

    /** Injection point after YouTube decides whether playback will continue in the background. */
    public static void onMainActivityStopped() {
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

        private final boolean requiresEarlyPromotion;
        private volatile WeakReference<MediaSession> sessionRef = new WeakReference<>(null);
        private volatile boolean suppressPreparation;
        private boolean backgroundOnly;

        ForegroundHandoff(int sdkInt) {
            requiresEarlyPromotion = sdkInt >= ANDROID_17_API;
        }

        boolean supportsBackgroundOnly() {
            return !requiresEarlyPromotion;
        }

        boolean isPrepareAllowed() {
            return !suppressPreparation;
        }

        private volatile boolean cleanupPending;
        private volatile boolean publicationRequested;

        boolean isAppInBackground(boolean original) {
            if (suppressPreparation) return false;
            return original || publicationRequested;
        }

        int promotionTransition(int original) {
            // The hooked comparison uses 1 for idle and 2 for pending. Do not change a running transition.
            return original == 1 && publicationRequested ? 2 : original;
        }

        void onResume(boolean enabled) {
            if (!supportsBackgroundOnly()) return;
            cleanupPending = enabled && (!suppressPreparation || cleanupPending);
            publicationRequested = false;
            backgroundOnly = enabled;
            suppressPreparation = enabled;
            dismissWhenIdle();
        }

        void onTransitionChanged() {
            // A state write can occur under a native lock. Let the player finish its transition first.
            if (cleanupPending) Utils.runOnMainThread(this::dismissWhenIdle);
        }

        private void dismissWhenIdle() {
            if (!cleanupPending || !suppressPreparation) return;
            preparedWhilePaused.clear();
            List<BackgroundPlayback> playbacks = livePlaybacks();
            // The service is shared. Even an idle player's unbind can disrupt another player's transition.
            for (BackgroundPlayback playback : playbacks) {
                if (!playback.patch_isIdle()) return;
            }
            for (BackgroundPlayback playback : playbacks) {
                ((NotificationPlayback) playback).patch_dismissNotification();
            }
            cleanupPending = false;
        }

        void registerSession(MediaSession session) {
            sessionRef = new WeakReference<>(session);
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

        void onPause(boolean finishing, boolean inPictureInPicture, PlayerType type,
                     BooleanSupplier serviceInForeground) {
            if (finishing) return;
            if (!backgroundOnly) {
                if (requiresEarlyPromotion && !inPictureInPicture) prepare(type, serviceInForeground);
                return;
            }

            if (inPictureInPicture) onLeave(type);
        }

        void onLeave(PlayerType type) {
            if (!suppressPreparation) return;
            cleanupPending = false;
            suppressPreparation = false;
            if (type == PlayerType.INLINE_MINIMAL) return;

            prepare(type, () -> false);
        }

        private void prepare(PlayerType type, BooleanSupplier serviceInForeground) {
            MediaSession session = backgroundOnly && !type.isNoneHiddenOrSlidingMinimized() ? sessionRef.get() : null;
            for (BackgroundPlayback playback : livePlaybacks()) {
                if (!playback.patch_isPlaying()) continue;

                // A watch player can inherit an inline video's disabled session. Restore headset controls
                // without disturbing an active session or assigning ownership to an unrelated player.
                if (session != null) {
                    if (!session.patch_isActive()) {
                        ownerRef = new WeakReference<>(null);
                        session.patch_start();
                    }
                    session = null;
                }

                if (!playback.patch_isIdle()
                        || preparedWhilePaused.contains(playback) || !playback.patch_canPlayInBackground()) {
                    continue;
                }

                if (!backgroundOnly) {
                    if (preparedWhilePaused.isEmpty()) {
                        serviceWasInForeground = serviceInForeground.getAsBoolean();
                    }
                    // Keep the cleanup record even if promotion fails after native preparation binds the service.
                    preparedWhilePaused.add(playback);
                }
                // The connection may finish after the synchronous promotion call has returned. Keep
                // publication enabled through the callback, until the next foreground transition.
                publicationRequested = backgroundOnly;
                playback.patch_prepare();

                // With the preference off the original override is scoped to this invocation.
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
