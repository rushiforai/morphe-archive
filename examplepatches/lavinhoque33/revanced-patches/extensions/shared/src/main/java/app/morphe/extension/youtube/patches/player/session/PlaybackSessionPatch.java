/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 *
 * Ported from Morphe's "Continue watching on startup":
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5436
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.player.session;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.AtomicFile;
import android.view.View;

import androidx.annotation.Nullable;

import org.json.JSONException;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.CommandRouterPatch;
import app.morphe.extension.youtube.patches.CommandRouterPatch.CommandRouter;
import app.morphe.extension.youtube.patches.general.offline.OfflineStreamSource;
import app.morphe.extension.youtube.patches.ghostplay.GhostPlayPatch;
import app.morphe.extension.youtube.patches.player.MinimalMiniplayerPatch;
import app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType;
import app.morphe.extension.youtube.patches.player.OpenVideosFullscreenHookPatch;
import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.RestoredWatch;
import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.SaveVerdict;
import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.StartupDecision;
import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.StartupInput;
import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.StartupPlayer;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.shared.VideoInformation;

/**
 * Saves the regular video that is open and opens it again, paused, in the miniplayer when the app is started.
 * <p>
 * Everything runs on the main thread. The session is independent of the watch history and is never written
 * for a Short, a live stream, a downloaded file, a Ghost Play session or an incognito account.
 */
@SuppressWarnings("unused")
public final class PlaybackSessionPatch {
    private static final String RESTORE_CONTEXT = "app.morphe.continue_watching";
    private static final String FILE_NAME = "revanced_playback_session.json";
    private static final long STARTUP_TIMEOUT_MS = 10_000;
    private static final long STARTUP_POLL_MS = 250;

    /**
     * Implemented by the playback start descriptor of the app. The methods are added during patching.
     */
    public interface Descriptor {
        String patch_sessionVideoId();

        void patch_startSessionPaused();

        void patch_setSessionPosition(long positionMilliseconds);
    }

    /** One restore, so the descriptor of the command that was made for it is told from any other. */
    private static final class RestoreRequest {
        final PlaybackSessionSnapshot snapshot;

        RestoreRequest(PlaybackSessionSnapshot snapshot) {
            this.snapshot = snapshot;
        }
    }

    private static final Application.ActivityLifecycleCallbacks LIFECYCLE =
            new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle state) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    if (activity != owner.get()) return;

                    resumed = true;
                    if (checkingStartup && startupDeadline == 0) {
                        startupDeadline = SystemClock.elapsedRealtime() + STARTUP_TIMEOUT_MS;
                        Utils.runOnMainThread(() -> restoreIfReady(activity));
                    }
                }

                @Override
                public void onActivityPrePaused(Activity activity) {
                    // Saved while the activity still owns its player and the playback clock.
                    if (activity == owner.get()) save(true);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (activity != owner.get()) return;

                    resumed = false;
                    // The pre-pause callback does not exist before Android 10.
                    save(true);
                }

                @Override
                public void onActivityStopped(Activity activity) {
                    if (activity == owner.get()) save(true);
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle state) {
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    if (activity == owner.get()) {
                        cancelStartup();
                        owner.clear();
                    }
                }
            };

    private static WeakReference<Activity> owner = new WeakReference<>(null);
    private static volatile WeakReference<View> watchPlayerView = new WeakReference<>(null);
    private static volatile WeakReference<MediaSession> mediaSession = new WeakReference<>(null);
    @Nullable
    private static AtomicFile storage;
    @Nullable
    private static PlaybackSessionSnapshot saved;
    @Nullable
    private static RestoreRequest restoring;
    /** The video the user closed, which is not saved again unless it is opened again. */
    @Nullable
    private static String dismissedVideo;
    @Nullable
    private static volatile RestoredWatch restoredWatch;
    private static PlayerType previousPlayerType = PlayerType.NONE;
    private static boolean initialized;
    private static boolean checkingStartup;
    private static boolean resumed;
    private static long startupDeadline;
    private static long lastSaveTime = -1;
    /** The video that was looked at when the session was last saved, so a new video is looked at at once. */
    @Nullable
    private static String lastSaveVideo;

    /**
     * Changed during patching, only if every hook of the feature was found.
     */
    public static boolean isPatchIncluded() {
        return false;
    }

    private static boolean enabled() {
        return isPatchIncluded() && Settings.MINIPLAYER_RESTORE_SESSION.get();
    }

    /**
     * Injection point, at the start of the activity creation.
     */
    public static void initialize(Activity activity, @Nullable Bundle state) {
        try {
            if (!isPatchIncluded()) return;

            if (!Settings.MINIPLAYER_RESTORE_SESSION.get()) {
                // Nothing is kept while the feature is off.
                if (!initialized) new File(activity.getNoBackupFilesDir(), FILE_NAME).delete();
                return;
            }

            initializeActivity(activity, state);
        } catch (Exception ex) {
            Logger.printException(() -> "Playback session initialization failed", ex);
        }
    }

    private static void initializeActivity(Activity activity, @Nullable Bundle state) {
        if (activity == owner.get()) return;

        final boolean firstActivity = !initialized;
        if (firstActivity) {
            storage = new AtomicFile(new File(activity.getNoBackupFilesDir(), FILE_NAME));
            saved = read();
            activity.getApplication().registerActivityLifecycleCallbacks(LIFECYCLE);
            PlayerType.getOnChange().addObserver(type -> {
                playerTypeChanged(type);
                return kotlin.Unit.INSTANCE;
            });
            initialized = true;
        }

        // Swiping the task away can destroy the activity while the process stays alive.
        cancelStartup();
        owner = new WeakReference<>(activity);
        startupDeadline = 0;
        Intent intent = activity.getIntent();
        checkingStartup = saved != null && intent != null
                && PlaybackSessionPolicy.isPlainLaunch(firstActivity, state != null, intent.getAction(),
                intent.getData() != null);
        Logger.printDebug(() -> checkingStartup
                ? "Saved playback session found on launch"
                : "Playback session is not restored on this start");
    }

    /**
     * Injection point.
     */
    public static void observeWatchPlayer(View view) {
        if (enabled() && watchPlayerView.get() != view) watchPlayerView = new WeakReference<>(view);
    }

    /**
     * Injection point.
     */
    public static void attachMediaSession(MediaSession session) {
        if (enabled() && mediaSession.get() != session) mediaSession = new WeakReference<>(session);
    }

    // region storage

    @Nullable
    private static PlaybackSessionSnapshot read() {
        try {
            PlaybackSessionSnapshot snapshot = PlaybackSessionSnapshot.fromJson(
                    new String(storage.readFully(), StandardCharsets.UTF_8));
            if (PlaybackSessionPolicy.isExpired(snapshot.savedAtMs(), System.currentTimeMillis())) {
                Logger.printDebug(() -> "Saved playback session expired");
                storage.delete();
                return null;
            }

            return snapshot;
        } catch (FileNotFoundException ex) {
            return null;
        } catch (IOException | JSONException ex) {
            Logger.printInfo(() -> "Saved playback session discarded", ex);
            storage.delete();
            return null;
        }
    }

    private static void update(@Nullable PlaybackSessionSnapshot snapshot) {
        if (storage == null) return;

        if (snapshot == null) {
            if (saved == null) return;

            Logger.printDebug(() -> "Playback session cleared");
            saved = null;
            storage.delete();
            return;
        }
        if (snapshot.sameSession(saved)) return;

        FileOutputStream stream = null;
        try {
            byte[] bytes = snapshot.toJson().getBytes(StandardCharsets.UTF_8);
            stream = storage.startWrite();
            stream.write(bytes);
            storage.finishWrite(stream);
            saved = snapshot;
            Logger.printDebug(() -> "Saved playback session at " + snapshot.positionMs() + " ms");
        } catch (IOException | JSONException ex) {
            if (stream != null) storage.failWrite(stream);
            Logger.printException(() -> "Could not save the playback session", ex);
        }
    }

    // endregion

    // region save

    /**
     * Injection point, from the playback clock, every 100 ms.
     */
    public static void videoTimeChanged(long ignoredTime) {
        if (!enabled()) return;

        RestoredWatch watch = restoredWatch;
        if (watch != null) clearRestoredWatchOnOtherVideo(watch);
        save(false);
    }

    private static void save(boolean flush) {
        try {
            if (!enabled() || owner.get() == null || checkingStartup || restoring != null) return;

            final String videoId = VideoInformation.getVideoId();
            final long now = SystemClock.elapsedRealtime();
            if (!PlaybackSessionPolicy.shouldSave(flush, videoId.equals(lastSaveVideo), now, lastSaveTime)) return;
            if (!PlaybackSessionSnapshot.isVideoId(videoId) || videoId.equals(dismissedVideo)) return;

            // A restored video that was not played keeps the session it was restored from. Its clock has not
            // started, so what it reads now is not where the session was.
            RestoredWatch watch = restoredWatch;
            if (watch != null && !watch.startedPlaying && watch.videoId.equals(videoId)) return;

            final PlayerType type = PlayerType.getCurrent();
            final boolean shortsOpen = ShortsPlayerState.getCurrent().isOpen();
            final boolean watchPlayerShown = !shortsOpen && !type.isNoneOrHidden()
                    && type != PlayerType.INLINE_MINIMAL
                    && type != PlayerType.WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED
                    && type != PlayerType.WATCH_WHILE_SLIDING_FULLSCREEN_DISMISSED;
            final String account = AuthUtils.getStableAccountId();
            final long position = PlaybackSessionPolicy.normalizePosition(
                    VideoInformation.getVideoTime(), VideoInformation.getVideoLength());

            SaveVerdict verdict = PlaybackSessionPolicy.saveVerdict(
                    !account.isEmpty(),
                    watchPlayerShown || shortsOpen,
                    position >= 0,
                    shortsOpen || VideoInformation.lastVideoIdIsShort()
                            || VideoInformation.getLoadedMetadata().isShort(videoId),
                    VideoInformation.getLiveStreamState(),
                    OfflineStreamSource.isServing(videoId),
                    GhostPlayPatch.isSessionGhostActive() || GhostPlayPatch.isCurrentVideoGhost());
            if (verdict == SaveVerdict.IGNORE) {
                if (flush) Logger.printDebug(() -> "Playback session not saved: nothing to save yet");
                return;
            }

            lastSaveTime = now;
            lastSaveVideo = videoId;
            if (verdict == SaveVerdict.CLEAR) {
                update(null);
                return;
            }

            update(new PlaybackSessionSnapshot(account, videoId, position,
                    PlaybackSessionPolicy.playlistToSave(VideoInformation.getPlaylistId()),
                    System.currentTimeMillis()));
        } catch (Exception ex) {
            Logger.printException(() -> "Could not capture playback session", ex);
        }
    }

    // endregion

    // region dismissal

    private static void playerTypeChanged(PlayerType type) {
        final PlayerType from = previousPlayerType;
        previousPlayerType = type;
        if (!enabled()) return;

        try {
            RestoredMiniplayerControls.refresh();
            RestoredMiniplayerLabel.refresh();
            if (restoredWatch != null) Utils.runOnMainThreadNowOrLater(MinimalMiniplayerPatch::refreshRestoredState);

            final Activity activity = owner.get();
            if (PlaybackSessionPolicy.isMiniplayerDismissal(from, type,
                    activity != null && resumed && activity.hasWindowFocus())) {
                onMiniplayerDismissed();
            }

            final RestoredWatch watch = restoredWatch;
            if (watch != null) {
                final long deadline = watch.onPlayerTypeChanged(type, SystemClock.elapsedRealtime());
                if (deadline != 0) Utils.runOnMainThreadNowOrLater(() -> playExpandedVideo(watch, deadline));
            }
        } catch (Exception ex) {
            Logger.printException(() -> "playerTypeChanged failure", ex);
        }
    }

    private static void onMiniplayerDismissed() {
        dismissedVideo = VideoInformation.getVideoId();
        cancelStartup();
        update(null);
        Logger.printDebug(() -> "Miniplayer closed, playback session cleared");
    }

    // endregion

    // region restore

    /**
     * Injection point of the Premium "Continue watching" of the app.
     *
     * @return If the app has to leave its own resume, as the saved session is about to be restored.
     */
    public static boolean suppressNativeResume() {
        try {
            return PlaybackSessionPolicy.suppressNativeResume(enabled(), checkingStartup || restoring != null,
                    saved, accountOrNull(), Settings.MINIPLAYER_TYPE.get() != MiniplayerType.DISABLED,
                    isGhostActive(), System.currentTimeMillis());
        } catch (Exception ex) {
            Logger.printException(() -> "Could not check native playback resume", ex);
            return false;
        }
    }

    @Nullable
    private static String accountOrNull() {
        String account = AuthUtils.getStableAccountId();
        return account.isEmpty() ? null : account;
    }

    private static boolean isGhostActive() {
        return GhostPlayPatch.isSessionGhostActive();
    }

    private static void restoreIfReady(Activity activity) {
        try {
            if (!checkingStartup || activity != owner.get()) return;

            final View watch = watchPlayerView.get();
            final View decor = activity.getWindow().peekDecorView();
            // The player type is shared by the whole process. The old player may keep its last type after its task
            // was removed, so only a player of this window counts.
            final IBinder watchWindow = watch == null || watch.getWindowVisibility() != View.VISIBLE
                    ? null : watch.getWindowToken();
            final StartupPlayer player = PlaybackSessionPolicy.startupPlayer(PlayerType.getCurrent(),
                    ShortsPlayerState.getCurrent().isOpen(), watchWindow,
                    decor == null ? null : decor.getWindowToken());
            final CommandRouter router = CommandRouterPatch.getCommandRouter(activity);

            StartupDecision decision = PlaybackSessionPolicy.startupDecision(new StartupInput(saved,
                    System.currentTimeMillis(), SystemClock.elapsedRealtime(), startupDeadline, accountOrNull(),
                    isGhostActive(),
                    Utils.isInternetReachable(), Settings.MINIPLAYER_TYPE.get() != MiniplayerType.DISABLED,
                    router != null, activity.hasWindowFocus(), activity.isFinishing() || activity.isDestroyed(),
                    player));
            switch (decision) {
                case WAIT -> Utils.runOnMainThreadDelayed(() -> restoreIfReady(activity), STARTUP_POLL_MS);
                case RESTORE -> {
                    final RestoreRequest request = new RestoreRequest(saved);
                    checkingStartup = false;
                    restoring = request;
                    start(activity, router, request);
                }
                case CANCEL_EXPIRED -> {
                    update(null);
                    cancelStartup();
                }
                default -> {
                    Logger.printDebug(() -> "Playback session not restored: " + decision);
                    cancelStartup();
                }
            }
        } catch (Exception ex) {
            cancelStartup();
            Logger.printException(() -> "Could not restore playback session", ex);
        }
    }

    private static void start(Activity activity, CommandRouter router, RestoreRequest request) {
        try {
            if (activity != owner.get() || restoring != request) return;

            // A command that does not reach the player must not leave the restore pending.
            Utils.runOnMainThreadDelayed(() -> {
                if (activity == owner.get() && restoring == request) {
                    Logger.printDebug(() -> "Playback session command did not reach the player");
                    cancelStartup();
                }
            }, STARTUP_TIMEOUT_MS);

            final PlaybackSessionSnapshot snapshot = request.snapshot;
            Logger.printDebug(() -> "Opening saved playback session at " + snapshot.positionMs() + " ms");
            Map<String, Object> context = new HashMap<>();
            context.put(RESTORE_CONTEXT, request);
            context.put("start_watch_minimized", true);
            // The same video can still be selected by the background playback after the task was removed.
            context.put("ALLOW_RELOAD", true);
            router.patch_executeCommand(
                    PlaybackSessionPolicy.watchCommand(snapshot.videoId(), snapshot.playlistId()), context);
        } catch (Exception ex) {
            cancelStartup();
            Logger.printException(() -> "Could not open the saved video", ex);
        }
    }

    /**
     * Injection point, before the descriptor of a watch command is used.
     *
     * @return The descriptor to use, or null to drop the command.
     */
    @Nullable
    public static Object prepareWatchDescriptor(Object original, @Nullable Map<?, ?> context) {
        try {
            if (!enabled()) return original;

            if (context == null || !(context.get(RESTORE_CONTEXT) instanceof RestoreRequest request)) {
                onRegularWatchCommand(original);
                return original;
            }

            final PlaybackSessionSnapshot snapshot = request.snapshot;
            if (request != restoring || !(original instanceof Descriptor descriptor)
                    || !snapshot.account().equals(AuthUtils.getStableAccountId())
                    || !snapshot.videoId().equals(descriptor.patch_sessionVideoId())
                    || ShortsPlayerState.getCurrent().isOpen()) {
                Logger.printDebug(() -> "Playback session watch command no longer matches the restore");
                cancelStartup();
                return null;
            }

            descriptor.patch_startSessionPaused();
            descriptor.patch_setSessionPosition(snapshot.positionMs());
            restoredWatch = new RestoredWatch(snapshot.videoId());
            restoring = null;
            OpenVideosFullscreenHookPatch.keepVideoMinimized(snapshot.videoId());
            RestoredMiniplayerControls.refresh();
            RestoredMiniplayerLabel.refresh();
            Utils.runOnMainThreadNowOrLater(MinimalMiniplayerPatch::refreshRestoredState);
            Logger.printDebug(() -> "Prepared paused playback session in the miniplayer");

            return original;
        } catch (Exception ex) {
            cancelStartup();
            Logger.printException(() -> "Could not prepare paused watch session", ex);
            return null;
        }
    }

    /** Whatever the user, a link or the app itself opens takes the place of the restore. */
    private static void onRegularWatchCommand(Object original) {
        final RestoredWatch watch = restoredWatch;
        if (watch != null && original instanceof Descriptor descriptor
                && watch.videoId.equals(descriptor.patch_sessionVideoId())) {
            return;
        }

        if (checkingStartup || restoring != null) {
            Logger.printDebug(() -> "Playback session restore canceled by another watch command");
        }
        cancelStartup();
        dismissedVideo = null;
    }

    private static void clearRestoredWatchOnOtherVideo(RestoredWatch watch) {
        final String playing = VideoInformation.getVideoId();
        if (watch.videoId.equals(playing)) {
            watch.seen = true;
            return;
        }

        // The player has the video of an earlier player, or none, until the restored video is loaded.
        final PlayerType type = PlayerType.getCurrent();
        if (watch.seen && !playing.isEmpty() && !type.isNoneOrHidden()
                && type != PlayerType.INLINE_MINIMAL && !ShortsPlayerState.getCurrent().isOpen()) {
            clearRestoredWatch();
        }
    }

    private static void clearRestoredWatch() {
        if (restoredWatch == null) return;

        restoredWatch = null;
        OpenVideosFullscreenHookPatch.keepVideoMinimized(null);
        RestoredMiniplayerControls.refresh();
        RestoredMiniplayerLabel.refresh();
        MinimalMiniplayerPatch.refreshRestoredState();
    }

    private static void cancelStartup() {
        checkingStartup = false;
        restoring = null;
        clearRestoredWatch();
    }

    /**
     * Injection point.
     */
    public static void onPlayerStatus(@Nullable Enum<?> status) {
        if (status == null || !"VIDEO_PLAYING".equals(status.name())) return;

        final RestoredWatch watch = restoredWatch;
        if (watch == null) return;

        final PlayerType type = PlayerType.getCurrent();
        if (!watch.startedPlaying && watch.videoId.equals(VideoInformation.getVideoId())
                && !type.isNoneOrHidden() && type != PlayerType.INLINE_MINIMAL
                && !ShortsPlayerState.getCurrent().isOpen()) {
            restoredWatchStartedPlaying(watch);
        }
    }

    private static void restoredWatchStartedPlaying(RestoredWatch watch) {
        watch.startedPlaying = true;
        RestoredMiniplayerControls.refresh();
        RestoredMiniplayerLabel.refresh();
        Utils.runOnMainThreadNowOrLater(() -> {
            if (restoredWatch == watch) MinimalMiniplayerPatch.refreshRestoredState();
        });
    }

    /** Expanding the restored miniplayer plays it, as the user opened it to watch it. */
    private static void playExpandedVideo(RestoredWatch watch, long deadline) {
        try {
            if (!enabled() || restoredWatch != watch || !watch.canPlayOnExpand(
                    PlayerType.getCurrent(), deadline, SystemClock.elapsedRealtime())) {
                return;
            }

            final MediaSession session = mediaSession.get();
            if (session != null && session.isActive() && watch.videoId.equals(VideoInformation.getVideoId())) {
                PlaybackState state = session.getController().getPlaybackState();
                if (state != null && state.getState() == PlaybackState.STATE_PAUSED) {
                    session.getController().getTransportControls().play();
                    watch.onPlayRequested();
                    return;
                }
                if (state != null && state.getState() == PlaybackState.STATE_PLAYING) {
                    restoredWatchStartedPlaying(watch);
                    return;
                }
            }

            Utils.runOnMainThreadDelayed(() -> playExpandedVideo(watch, deadline), STARTUP_POLL_MS);
        } catch (Exception ex) {
            Logger.printException(() -> "Could not play the expanded session", ex);
        }
    }

    // endregion

    // region restored miniplayer

    /**
     * Injection point of the miniplayer, with the action button of the modern overlay.
     */
    public static void bindMiniplayerActionButton(View button) {
        if (enabled()) RestoredMiniplayerControls.bind(button);
    }

    /**
     * @return If the miniplayer is the restored one and it has not played yet, so it shows what the restore
     * adds to it.
     */
    public static boolean isRestoredAwaitingPlayback() {
        final RestoredWatch watch = restoredWatch;
        return watch != null && watch.awaitingPlayback(PlayerType.getCurrent());
    }

    @Nullable
    static View restoredMiniplayerDecor() {
        final Activity activity = owner.get();
        return activity == null || !isRestoredAwaitingPlayback() ? null : activity.getWindow().peekDecorView();
    }

    @Nullable
    static View observedWatchPlayer() {
        return watchPlayerView.get();
    }

    /** Whether the view is in the window of the activity of the app, and not in one of a dialog or a popup. */
    static boolean ownsMiniplayerControls(View view) {
        final Activity activity = owner.get();
        final View decor = activity == null ? null : activity.getWindow().peekDecorView();
        final IBinder window = view.getWindowToken();

        return decor != null && window != null && window.equals(decor.getWindowToken());
    }

    // endregion

    private PlaybackSessionPatch() {
    }
}
