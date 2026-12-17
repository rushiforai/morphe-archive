/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.graphics.Bitmap;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.MediaMetadata;
import android.media.MediaRouter;
import android.media.VolumeProvider;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;

import app.morphe.extension.music.patches.CrossfadeManager;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.cast.StreamingLocks;

/**
 * The connection to a speaker.
 */
final class SpeakerManager {

    private static final long POLL_INTERVAL_MILLIS = 2000;
    /** Allow time for the receiver to open WAV before treating a missing HTTP client as a failure. */
    private static final int EMPTY_POLLS_BEFORE_RESTART = 3;
    private static final int MAX_VOLUME = 100;
    private static final int UNKNOWN_VOLUME = -1;
    /**
     * The system moves the session volume by one step for each volume key press.
     */
    private static final int VOLUME_STEPS = 20;
    private static final int PERCENT_PER_VOLUME_STEP = MAX_VOLUME / VOLUME_STEPS;
    private static final int COVER_JPEG_QUALITY = 90;
    private static final String LOCK_TAG = "RVX:Casting";
    /**
     * How long the wake lock is held if it is not renewed. Every poll renews it, so it only times out
     * if polling stops without a disconnect.
     */
    private static final long WAKE_LOCK_TIMEOUT_MILLIS = TimeUnit.MINUTES.toMillis(1);
    /**
     * Lags measured in a row, of which the lowest is used. The time a speaker reports played can be
     * rounded down to the second, which makes a single measurement too high.
     */
    private static final int LAG_SAMPLES = 5;
    /**
     * Time a speaker plays after loading the stream before its lag is measured, as it plays less
     * than it gets while it starts.
     */
    private static final double LAG_MEASURE_AFTER_SECONDS = 2;
    /**
     * More lag than any speaker buffers, such as when a speaker reports no time played.
     */
    private static final long MAX_LAG_MILLIS = 10_000;
    /**
     * A position this far from where the playback should be is a seek.
     */
    private static final long SEEK_TOLERANCE_MILLIS = 1500;
    /**
     * Waits for more seeks, such as while dragging the seekbar, and for the position to stay where it
     * moved to. Around a track change, the position can briefly be that of the previous track again.
     */
    private static final long SEEK_RELOAD_DELAY_MILLIS = 500;
    private static final long PCM_TIMEOUT_MILLIS = TimeUnit.SECONDS.toMillis(20);
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final ScheduledExecutorService pollExecutor = Executors.newSingleThreadScheduledExecutor();

    @Nullable
    private static MediaRouter watchedRouter;
    private static final MediaRouter.Callback nativeRouteCallback = new MediaRouter.SimpleCallback() {
        @Override
        public void onRouteSelected(MediaRouter router, int type, MediaRouter.RouteInfo info) {
            if (hasNativeRoute(router)) {
                disconnectForNativeCast();
            }
        }

        @Override
        public void onRouteChanged(MediaRouter router, MediaRouter.RouteInfo info) {
            if (hasNativeRoute(router)) {
                disconnectForNativeCast();
            }
        }
    };

    @Nullable
    private static volatile Route activeRoute;
    @Nullable
    private static ScheduledFuture<?> pollTask;
    // Only used on the polling executor.
    @Nullable
    private static ScheduledFuture<?> reloadTask;

    private static final class Route {
        final Speaker device;
        final StreamingLocks locks;
        final PcmConverter converter = new PcmConverter();
        final Map<AudioTrack, Boolean> retiredTracks = new WeakHashMap<>();
        WeakReference<AudioTrack> streamedTrack;
        int encoding;
        int channels;
        int sampleRate;
        volatile boolean ready;
        @GuardedBy("audioLock")
        int reloadGeneration;
        // Poll thread only, except the measured lag read when scheduling a track change.
        final ArrayDeque<Long> lagSamples = new ArrayDeque<>();
        volatile long speakerLagMillis = -1;
        int emptyPolls;
        boolean streamSeen;
        volatile boolean takeoverPending;
        // Main thread only.
        boolean recoveryAttempted;
        long deliveryWindowStart;
        volatile int speakerVolume = UNKNOWN_VOLUME;
        final VolumeProvider volumeProvider = new VolumeProvider(
                VolumeProvider.VOLUME_CONTROL_ABSOLUTE, VOLUME_STEPS, 0) {
            @Override
            public void onSetVolumeTo(int steps) {
                Utils.runOnMainThreadNowOrLater(() -> {
                    if (thisRouteHasVolume()) {
                        onSessionVolume(Route.this, steps * PERCENT_PER_VOLUME_STEP);
                    }
                });
            }

            @Override
            public void onAdjustVolume(int direction) {
                // Releasing a volume key adjusts by 0.
                if (direction == 0) {
                    return;
                }
                Utils.runOnMainThreadNowOrLater(() -> {
                    if (thisRouteHasVolume()) {
                        final int steps = toVolumeSteps(speakerVolume) + direction;
                        onSessionVolume(Route.this, steps * PERCENT_PER_VOLUME_STEP);
                    }
                });
            }

            private boolean thisRouteHasVolume() {
                return Route.this == activeRoute && speakerVolume != UNKNOWN_VOLUME;
            }
        };
        final Runnable deliveryWatchdog = () -> checkPcmDelivery(this);

        Route(Speaker device, StreamingLocks locks) {
            this.device = device;
            this.locks = locks;
        }
    }

    @Nullable
    private static IntConsumer volumeListener;
    @Nullable
    private static Runnable routeListener;

    @Nullable
    private static volatile MediaSession mediaSession;
    private static final Object sessionLock = new Object();
    @GuardedBy("sessionLock")
    @Nullable
    private static MediaSession remoteSession;
    @GuardedBy("sessionLock")
    @Nullable
    private static Route sessionRoute;
    @GuardedBy("sessionLock")
    @Nullable
    private static AudioAttributes localAudioAttributes;
    /**
     * The last audio focus change while connected, delivered to the app after disconnecting.
     */
    @GuardedBy("audioLock")
    @Nullable
    private static AudioManager.OnAudioFocusChangeListener deferredFocusListener;
    @GuardedBy("audioLock")
    private static int deferredFocusChange;

    @Nullable
    private static volatile MediaMetadata metadata;
    /**
     * Media ID, or title and artist, of the track the phone plays.
     */
    @Nullable
    private static volatile String playingTrackKey;
    @Nullable
    @GuardedBy("audioLock")
    private static String playbackTrackKey;
    @Nullable
    private static volatile PlaybackState playbackState;
    // Serialize actual volume writes with route changes, not just the requested volume bookkeeping.
    private static final Object audioLock = new Object();
    @GuardedBy("audioLock")
    private static final Map<AudioTrack, Float> playerVolumes = new WeakHashMap<>();
    @GuardedBy("audioLock")
    private static boolean phoneMuted;
    private static int coverVersion;

    private SpeakerManager() {
    }

    static boolean isConnected() {
        return activeRoute != null;
    }

    @Nullable
    static Speaker getActiveDevice() {
        final Route route = activeRoute;
        return route == null ? null : route.device;
    }

    /**
     * @return The speaker volume in percent, or -1 if not known yet.
     */
    static int getSpeakerVolume() {
        final Route route = activeRoute;
        return route == null ? UNKNOWN_VOLUME : route.speakerVolume;
    }

    /**
     * @param listener Called on the main thread when the speaker volume changes, or null to remove it.
     */
    static void setVolumeListener(@Nullable IntConsumer listener) {
        volumeListener = listener;
    }

    /** The open sheet uses this to refresh after connection, replacement or asynchronous loss. */
    static void setRouteListener(@Nullable Runnable listener) {
        routeListener = listener;
    }

    private static void notifyRouteListener() {
        final Runnable listener = routeListener;
        if (listener != null) {
            listener.run();
        }
    }

    private static boolean hasNativeRoute(@Nullable MediaRouter router) {
        final MediaRouter.RouteInfo selected = router == null
                ? null : router.getSelectedRoute(MediaRouter.ROUTE_TYPE_USER);
        return selected != null && selected.getPlaybackType() == MediaRouter.RouteInfo.PLAYBACK_TYPE_REMOTE;
    }

    static boolean isNativeCastActive() {
        if (hasNativeRoute(Utils.getContext().getSystemService(MediaRouter.class))) {
            return true;
        }

        // Some native paths publish a remote session before the framework route is visible.
        synchronized (sessionLock) {
            final MediaSession session = mediaSession;
            if (session == null || session == remoteSession) {
                return false;
            }
            final MediaController.PlaybackInfo info = session.getController().getPlaybackInfo();
            return info != null && info.getPlaybackType() == MediaController.PlaybackInfo.PLAYBACK_TYPE_REMOTE;
        }
    }

    static void connect(Speaker device) {
        if (isNativeCastActive()) {
            Utils.showToastShort(str("rvx_music_casting_disconnect_native_first"));
            return;
        }

        final Route previous = activeRoute;
        if (previous != null) {
            // Switch speakers without giving playback back to the phone in between.
            previous.device.stop();
            stopStreaming(previous);
        }

        final StreamingLocks locks = new StreamingLocks(Utils.getContext(), LOCK_TAG);
        try {
            LocalStreamServer.start(device.ip());
            locks.acquire(WAKE_LOCK_TIMEOUT_MILLIS);
        } catch (IOException | SecurityException ex) {
            Logger.printInfo(() -> "Could not start the stream server", ex);
            LocalStreamServer.stop();
            locks.release();
            Utils.showToastLong(str("rvx_music_casting_connection_failed", device.name()));
            restorePhone(true);
            return;
        }

        Logger.printInfo(() -> "Connecting to " + device);
        final Route route = new Route(device, locks);
        synchronized (audioLock) {
            activeRoute = route;
            applyPlayerVolumes(true);
        }
        // Retire the fork's outgoing player before accepting any audio for the new route.
        CrossfadeManager.onSpeakerConnected();
        watchedRouter = Utils.getContext().getSystemService(MediaRouter.class);
        if (watchedRouter != null) {
            watchedRouter.addCallback(MediaRouter.ROUTE_TYPE_USER, nativeRouteCallback);
        }
        if (isNativeCastActive()) {
            disconnectForNativeCast();
            return;
        }
        syncSessionPlayback();
        route.ready = true;
        sendTrack(route, false);
        if (route != activeRoute) {
            return;
        }
        notifyRouteListener();

        // Read the volume now, as the volume keys do nothing until it is known.
        pollExecutor.execute(() -> poll(route));
        pollTask = pollExecutor.scheduleWithFixedDelay(() -> poll(route),
                POLL_INTERVAL_MILLIS, POLL_INTERVAL_MILLIS, TimeUnit.MILLISECONDS);
    }

    static void disconnect() {
        disconnect(true);
    }

    private static void disconnectForNativeCast() {
        // Focus events deferred by direct streaming belong to the phone, not the new native route.
        disconnect(false);
    }

    private static void disconnect(boolean restoreFocus) {
        final Route route = activeRoute;
        if (route != null) {
            route.device.stop();
            stopStreaming(route);
            restorePhone(restoreFocus);
        }
    }

    /** Disconnects without stopping the media of another app that took over the speaker. */
    private static void onSpeakerTakenOver(Route route) {
        if (isNativeCastActive()) {
            disconnectForNativeCast();
            return;
        }
        if (route.device instanceof CastSpeaker cast) {
            cast.disconnect();
        }
        stopStreaming(route);
        final MediaSession session = mediaSession;
        if (session != null) {
            session.getController().getTransportControls().pause();
        }
        restorePhone(true);
    }

    /** The receiver stopped playback or could not load the stream. */
    static void onSpeakerLost(Speaker device, boolean pause) {
        final Route route = activeRoute;
        if (route == null || device != route.device) {
            return;
        }
        Utils.runOnMainThread(() -> {
            if (route != activeRoute) {
                return;
            }
            if (pause) {
                onSpeakerTakenOver(route);
            } else {
                stopStreaming(route);
                restorePhone(true);
            }
        });
    }

    private static void stopStreaming(Route route) {
        Logger.printInfo(() -> "Disconnecting from " + route.device);
        synchronized (audioLock) {
            activeRoute = null;
        }
        mainHandler.removeCallbacks(route.deliveryWatchdog);
        if (watchedRouter != null) {
            watchedRouter.removeCallback(nativeRouteCallback);
            watchedRouter = null;
        }
        if (pollTask != null) {
            pollTask.cancel(false);
            pollTask = null;
        }
        pollExecutor.execute(SpeakerManager::cancelReload);
        LocalStreamServer.stop();
        synchronized (route.locks) {
            route.locks.release();
        }
    }

    /**
     * Gives the playback back to the phone. A deferred audio focus loss pauses the app before
     * the phone is unmuted.
     */
    private static void restorePhone(boolean restoreFocus) {
        try {
            finishDeferredFocusChange(restoreFocus);
            syncSessionPlayback();
        } finally {
            synchronized (audioLock) {
                applyPlayerVolumes(false);
            }
            notifyRouteListener();
        }
    }

    private static void finishDeferredFocusChange(boolean restoreFocus) {
        final AudioManager.OnAudioFocusChangeListener listener;
        final int focusChange;
        synchronized (audioLock) {
            listener = deferredFocusListener;
            focusChange = deferredFocusChange;
            deferredFocusListener = null;
        }
        if (restoreFocus && listener != null) {
            listener.onAudioFocusChange(focusChange);
        }
    }

    /** @return Whether the app must defer this local audio focus change until disconnecting. */
    static boolean deferAudioFocusChange(AudioManager.OnAudioFocusChangeListener listener, int focusChange) {
        synchronized (audioLock) {
            if (activeRoute == null) {
                return false;
            }
            deferredFocusListener = listener;
            deferredFocusChange = focusChange;
            return true;
        }
    }

    static void setSpeakerVolume(int volume) {
        final Route route = activeRoute;
        if (route != null) {
            setSpeakerVolume(route, volume);
        }
    }

    private static void setSpeakerVolume(Route route, int volume) {
        updateSpeakerVolume(route, volume);
        route.device.setVolume(volume);
    }

    private static void updateSpeakerVolume(Route route, int volume) {
        route.speakerVolume = volume;
        route.volumeProvider.setCurrentVolume(toVolumeSteps(volume));
    }

    private static int toVolumeSteps(int volume) {
        return Math.round(volume / (float) PERCENT_PER_VOLUME_STEP);
    }

    private static void onSessionVolume(Route route, int volume) {
        final int clampedVolume = Math.max(0, Math.min(MAX_VOLUME, volume));
        setSpeakerVolume(route, clampedVolume);
        notifyVolumeListener(clampedVolume);
    }

    private static void notifyVolumeListener(int volume) {
        final IntConsumer listener = volumeListener;
        if (listener != null) {
            listener.accept(volume);
        }
    }

    static void setPlaybackToRemote(MediaSession session, VolumeProvider provider) {
        final boolean affectsMusicSession;
        synchronized (sessionLock) {
            session.setPlaybackToRemote(provider);
            affectsMusicSession = session == mediaSession || session == remoteSession;
            if (session == remoteSession) {
                clearSessionBinding();
            }
        }
        if (affectsMusicSession && isConnected()) {
            updateSessionRoute();
        }
    }

    static void setPlaybackToLocal(MediaSession session, AudioAttributes attributes) {
        final boolean affectsMusicSession;
        synchronized (sessionLock) {
            session.setPlaybackToLocal(attributes);
            affectsMusicSession = session == mediaSession || session == remoteSession;
            if (session == remoteSession) {
                clearSessionBinding();
            }
        }
        if (affectsMusicSession && isConnected()) {
            updateSessionRoute();
        }
    }

    private static void updateSessionRoute() {
        Utils.runOnMainThread(() -> {
            if (isNativeCastActive()) {
                disconnectForNativeCast();
            } else {
                syncSessionPlayback();
            }
        });
    }

    @GuardedBy("sessionLock")
    private static void clearSessionBinding() {
        remoteSession = null;
        sessionRoute = null;
        localAudioAttributes = null;
    }

    /**
     * Publishes the direct route's volume provider and restores local audio only while we still own it.
     * Stock setters use sessionLock too and clear our binding when they replace its playback routing.
     */
    private static void syncSessionPlayback() {
        synchronized (sessionLock) {
            final Route route = activeRoute;
            final MediaSession session = route == null ? null : mediaSession;
            if (session == remoteSession) {
                if (session != null && sessionRoute != route) {
                    session.setPlaybackToRemote(route.volumeProvider);
                    sessionRoute = route;
                }
                return;
            }

            if (remoteSession != null && localAudioAttributes != null) {
                remoteSession.setPlaybackToLocal(localAudioAttributes);
            }
            clearSessionBinding();
            if (session == null) {
                return;
            }

            final MediaController.PlaybackInfo info = session.getController().getPlaybackInfo();
            if (info == null || info.getPlaybackType() != MediaController.PlaybackInfo.PLAYBACK_TYPE_LOCAL) {
                return;
            }
            localAudioAttributes = info.getAudioAttributes();
            session.setPlaybackToRemote(route.volumeProvider);
            remoteSession = session;
            sessionRoute = route;
        }
    }

    static int setPlayerVolume(AudioTrack track, float volume) {
        synchronized (audioLock) {
            playerVolumes.put(track, volume);
            return track.setVolume(phoneMuted ? 0 : volume);
        }
    }

    @GuardedBy("audioLock")
    private static void applyPlayerVolumes(boolean mute) {
        phoneMuted = mute;
        for (Map.Entry<AudioTrack, Float> entry : playerVolumes.entrySet()) {
            entry.getKey().setVolume(mute ? 0 : entry.getValue());
        }
    }

    static int writeAudio(AudioTrack track, ByteBuffer buffer, int sizeInBytes, int writeMode) {
        final Route route = activeRoute;
        if (route == null || !route.ready) {
            return track.write(buffer, sizeInBytes, writeMode);
        }

        final int position = buffer.position();
        final int written = track.write(buffer, sizeInBytes, writeMode);
        if (written > 0) {
            try {
                offerAudio(route, track, buffer, position, written);
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Could not stream decoded audio", ex);
                failRoute(route);
            }
        }
        return written;
    }

    private static void offerAudio(Route route, AudioTrack track, ByteBuffer buffer, int position, int written) {
        synchronized (audioLock) {
            if (route != activeRoute || !route.ready) {
                return;
            }
            final AudioTrack current = route.streamedTrack == null ? null : route.streamedTrack.get();
            if (track != current) {
                if (route.retiredTracks.containsKey(track)) {
                    return;
                }
                if (current != null) {
                    route.retiredTracks.put(current, Boolean.TRUE);
                }
                route.streamedTrack = new WeakReference<>(track);
                route.converter.reset();
                route.encoding = track.getAudioFormat();
                route.channels = track.getChannelCount();
                route.sampleRate = track.getSampleRate();
                if ((Build.VERSION.SDK_INT >= 29 && track.isOffloadedPlayback())
                        || !PcmConverter.supports(route.encoding, route.channels, route.sampleRate)) {
                    // Compressed/offloaded audio cannot be sent as WAV. Give playback back to the phone.
                    route.ready = false;
                }
            }

            if (route.ready) {
                final ByteBuffer audio = buffer.duplicate();
                audio.position(position);
                audio.limit(position + written);
                final byte[] converted = route.converter.convert(audio, route.encoding, route.channels,
                        route.sampleRate);
                if (converted != null && converted.length != 0) {
                    LocalStreamServer.offer(converted);
                }
                return;
            }
        }

        failRoute(route);
    }

    private static void failRoute(Route route) {
        Utils.runOnMainThreadNowOrLater(() -> {
            if (route != activeRoute || handleConfirmedTakeover(route)) {
                return;
            }
            if (isNativeCastActive()) {
                disconnectForNativeCast();
                return;
            }
            disconnect();
            Utils.showToastLong(str("rvx_music_casting_connection_failed", route.device.name()));
        });
    }

    static void onMetadata(MediaSession session, @Nullable MediaMetadata newMetadata) {
        if (session != mediaSession) {
            mediaSession = session;
            if (isConnected()) {
                updateSessionRoute();
            }
        }

        // YouTube Music also sets metadata without an artist in the middle of a track.
        if (newMetadata == null || getArtist(newMetadata) == null) {
            return;
        }

        metadata = newMetadata;
        final String mediaId = newMetadata.getString(MediaMetadata.METADATA_KEY_MEDIA_ID);
        final String trackKey = mediaId == null || mediaId.isEmpty()
                ? getTitle(newMetadata) + '\n' + getArtist(newMetadata) : mediaId;
        if (trackKey.equals(playingTrackKey)) {
            return;
        }
        playingTrackKey = trackKey;
        final Route route = activeRoute;
        if (route != null && route.device.loadsEachTrack()) {
            // The speaker plays the end of the previous track from its buffer first.
            final long lag = Math.max(0, route.speakerLagMillis);
            scheduleReload(route, lag, lag, null, null);
        }
    }

    /** Reloads the stream after a seek, so no old buffered audio is played. */
    static void onPlaybackState(@Nullable PlaybackState state) {
        final PlaybackState previous;
        final String previousTrack;
        final String track;
        synchronized (audioLock) {
            previous = playbackState;
            previousTrack = playbackTrackKey;
            track = playingTrackKey;
            playbackState = state;
            playbackTrackKey = track;
        }

        final Route route = activeRoute;
        if (route == null) {
            return;
        }
        if (expectsAudio(previous) != expectsAudio(state)) {
            Utils.runOnMainThread(() -> resetDeliveryWatchdog(route));
        }

        if (state != null && previous != null && hasSeeked(state, previous, track, previousTrack)) {
            Logger.printDebug(() -> "Seek from " + previous.getPosition() + " ms to " + state.getPosition()
                    + " ms, state: " + state.getState() + " queue item: " + state.getActiveQueueItemId());
            scheduleReload(route, SEEK_RELOAD_DELAY_MILLIS, 0, state, track);
        }
    }

    static boolean hasSeeked(PlaybackState state, PlaybackState previous,
                             @Nullable String track, @Nullable String previousTrack) {
        // A track change can reset position even if the app reuses UNKNOWN_ID for every queue item.
        return Objects.equals(previousTrack, track) && state.getPosition() >= 0 && previous.getPosition() >= 0
                && state.getActiveQueueItemId() == previous.getActiveQueueItemId()
                && (isSeekToStart(state, previous) || !isAt(state, previous));
    }

    private static boolean isSeekToStart(PlaybackState state, PlaybackState previous) {
        final int playback = state.getState();
        return state.getPosition() == 0 && previous.getPosition() > 0
                && (playback == PlaybackState.STATE_PLAYING || playback == PlaybackState.STATE_PAUSED);
    }

    /**
     * @return If the playback is where it would be had it continued from the earlier state.
     */
    private static boolean isAt(PlaybackState state, PlaybackState earlier) {
        if (state.getActiveQueueItemId() != earlier.getActiveQueueItemId()) {
            return false;
        }
        final long elapsed = earlier.getState() == PlaybackState.STATE_PLAYING
                ? (long) ((state.getLastPositionUpdateTime() - earlier.getLastPositionUpdateTime())
                * earlier.getPlaybackSpeed())
                : 0;
        return Math.abs(state.getPosition() - (earlier.getPosition() + elapsed)) <= SEEK_TOLERANCE_MILLIS;
    }

    /**
     * Loads the stream again, beginning at the last mark. Replaces a reload that is still waiting.
     *
     * @param maxLagMillis The most audio from the mark the speaker gets at once.
     * @param seek         The playback state after a seek, which is skipped if the playback did not
     *                     stay there, or null for a track change.
     * @param track        The track on which that seek occurred.
     */
    private static void scheduleReload(Route route, long delayMillis, long maxLagMillis,
                                       @Nullable PlaybackState seek, @Nullable String track) {
        synchronized (audioLock) {
            if (route != activeRoute) {
                return;
            }
            LocalStreamServer.markStart();
            final int generation = ++route.reloadGeneration;
            pollExecutor.execute(() -> {
                if (route != activeRoute) {
                    return;
                }
                cancelReload();
                reloadTask = pollExecutor.schedule(() -> {
                    reloadTask = null;
                    if (route == activeRoute && !disconnectIfTakenOver(route)) {
                        Utils.runOnMainThread(() -> reloadFromMark(route, generation, maxLagMillis, seek, track));
                    }
                }, delayMillis, TimeUnit.MILLISECONDS);
            });
        }
    }

    private static void reloadFromMark(Route route, int generation, long maxLagMillis,
                                       @Nullable PlaybackState seek, @Nullable String track) {
        synchronized (audioLock) {
            final PlaybackState current = playbackState;
            if (route != activeRoute || generation != route.reloadGeneration
                    || (seek != null && (!Objects.equals(track, playingTrackKey)
                    || current == null || !isAt(current, seek)))) {
                return;
            }
            LocalStreamServer.playFromMark(maxLagMillis);
        }
        pollExecutor.execute(route.lagSamples::clear);
        sendTrack(route, false);
    }

    private static void cancelReload() {
        if (reloadTask != null) {
            reloadTask.cancel(false);
            reloadTask = null;
        }
    }

    private static String getTitle(MediaMetadata metadata) {
        final String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
        return (title != null) ? title : "";
    }

    @Nullable
    private static String getArtist(MediaMetadata metadata) {
        final String artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
        return (artist != null) ? artist : metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
    }

    /**
     * Starts the stream with the current track, so the speaker apps show it.
     */
    private static void sendTrack(Route route, boolean recovering) {
        if (route != activeRoute || handleConfirmedTakeover(route)) {
            return;
        }

        final MediaMetadata currentMetadata = metadata;
        TrackInfo track = null;
        if (currentMetadata != null) {
            final String title = getTitle(currentMetadata);
            final String metadataArtist = getArtist(currentMetadata);
            final String artist = (metadataArtist != null) ? metadataArtist : "";
            track = new TrackInfo(title, artist, getAlbumArtUrl(currentMetadata));
        }

        final String url = LocalStreamServer.beginLoad();
        if (url == null) {
            failRoute(route);
            return;
        }
        route.recoveryAttempted = recovering;
        route.device.playStream(url, track);
        resetDeliveryWatchdog(route);
    }

    /**
     * @return The URL of the cover, or null if the track has none.
     */
    @Nullable
    private static String getAlbumArtUrl(MediaMetadata metadata) {
        for (String key : new String[]{MediaMetadata.METADATA_KEY_ALBUM_ART_URI, MediaMetadata.METADATA_KEY_ART_URI}) {
            final String uri = metadata.getString(key);
            if (uri != null && (uri.startsWith("https://") || uri.startsWith("http://"))) {
                return uri;
            }
        }

        // The app usually gives the cover as a bitmap, which the stream server then serves.
        Bitmap bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (bitmap == null) {
            bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
        }
        if (bitmap == null || bitmap.isRecycled()) {
            LocalStreamServer.setCoverArt(null);
            return null;
        }

        final ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, COVER_JPEG_QUALITY, jpeg)) {
            LocalStreamServer.setCoverArt(null);
            return null;
        }
        LocalStreamServer.setCoverArt(jpeg.toByteArray());
        return LocalStreamServer.getCoverUrl(++coverVersion);
    }

    /**
     * Reads the volume that was changed in a speaker app or with the speaker buttons.
     */
    private static void pollVolume(Route route) {
        final int previousVolume = route.speakerVolume;
        final Integer volume = route.device.getVolume();
        if (volume != null && volume != previousVolume) {
            Utils.runOnMainThread(() -> {
                if (route == activeRoute && previousVolume == route.speakerVolume) {
                    updateSpeakerVolume(route, volume);
                    notifyVolumeListener(volume);
                }
            });
        }
    }

    /** Neither initial loading nor a polling gap invalidates confirmed Cast ownership loss. */
    private static boolean handleConfirmedTakeover(Route route) {
        if (route.takeoverPending) {
            return true;
        }
        if (route.device instanceof CastSpeaker cast && cast.wasTakenOver()) {
            dispatchTakeover(route);
            return true;
        }
        return false;
    }

    private static void dispatchTakeover(Route route) {
        route.takeoverPending = true;
        Logger.printInfo(() -> "Another app plays on " + route.device);
        Utils.runOnMainThreadNowOrLater(() -> {
            if (route == activeRoute) {
                onSpeakerTakenOver(route);
            }
        });
    }

    /** @return Whether another app took over playback and this route is being disconnected. */
    private static boolean disconnectIfTakenOver(Route route) {
        if (route != activeRoute || handleConfirmedTakeover(route)) {
            return true;
        }
        final String url = LocalStreamServer.getStreamUrl();
        if (url == null) {
            return false;
        }
        final Speaker.Source source = route.device.getSource(url);
        if (source == Speaker.Source.STREAM) {
            route.streamSeen = true;
        } else if (route.streamSeen && source == Speaker.Source.OTHER
                && route == activeRoute && url.equals(LocalStreamServer.getStreamUrl())) {
            dispatchTakeover(route);
            return true;
        }
        return false;
    }

    private static void poll(Route route) {
        try {
            synchronized (route.locks) {
                if (route != activeRoute) {
                    return;
                }
                route.locks.acquire(WAKE_LOCK_TIMEOUT_MILLIS);
            }
            pollVolume(route);
            measureLag(route);
            if (disconnectIfTakenOver(route) || route != activeRoute) {
                return;
            }

            recoverMissingClient(route);
        } catch (Exception ex) {
            Logger.printException(() -> "Speaker poll failure", ex);
        }
    }

    private static boolean expectsAudio(@Nullable PlaybackState state) {
        return state == null || state.getState() == PlaybackState.STATE_PLAYING;
    }

    private static void resetDeliveryWatchdog(Route route) {
        if (route != activeRoute) {
            return;
        }
        mainHandler.removeCallbacks(route.deliveryWatchdog);
        if (expectsAudio(playbackState)) {
            route.deliveryWindowStart = SystemClock.elapsedRealtime();
            mainHandler.postDelayed(route.deliveryWatchdog, PCM_TIMEOUT_MILLIS);
        }
    }

    private static void checkPcmDelivery(Route route) {
        if (route != activeRoute || !expectsAudio(playbackState) || handleConfirmedTakeover(route)) {
            return;
        }

        final long lastDelivery = LocalStreamServer.lastPcmDeliveryMillis();
        final long lastProgress = Math.max(route.deliveryWindowStart, lastDelivery);
        final long nextCheck = PCM_TIMEOUT_MILLIS - (SystemClock.elapsedRealtime() - lastProgress);
        if (nextCheck > 0) {
            // Re-arm the single recovery attempt only after the replacement stream has stayed live.
            if (lastDelivery - route.deliveryWindowStart >= PCM_TIMEOUT_MILLIS) {
                route.recoveryAttempted = false;
            }
            mainHandler.postDelayed(route.deliveryWatchdog, nextCheck);
        } else if (lastDelivery >= 0) {
            recoverStream(route);
        } else {
            // A never-started load (including a recovery load) is already past its whole window.
            failRoute(route);
        }
    }

    private static void recoverMissingClient(Route route) {
        final String url = LocalStreamServer.getStreamUrl();
        if (url == null || !LocalStreamServer.hasDeliveredPcm() || LocalStreamServer.hasClients()
                || !expectsAudio(playbackState)) {
            route.emptyPolls = 0;
            return;
        }
        if (++route.emptyPolls < EMPTY_POLLS_BEFORE_RESTART) {
            return;
        }

        route.emptyPolls = 0;
        Utils.runOnMainThread(() -> {
            if (route == activeRoute && expectsAudio(playbackState) && !LocalStreamServer.hasClients()
                    && url.equals(LocalStreamServer.getStreamUrl())) {
                recoverStream(route);
            }
        });
    }

    private static void recoverStream(Route route) {
        if (handleConfirmedTakeover(route)) {
            return;
        }
        if (route.recoveryAttempted) {
            failRoute(route);
            return;
        }
        Logger.printInfo(() -> "Restarting the stream on " + route.device);
        sendTrack(route, true);
    }

    /**
     * Measures how far the speaker plays behind the stream, from the audio sent and the time it played.
     */
    private static void measureLag(Route route) {
        final Double played = route.device.getPlayedSeconds();
        final Double sent = LocalStreamServer.getSentSeconds();
        if (route != activeRoute || played == null || sent == null || played < LAG_MEASURE_AFTER_SECONDS) {
            return;
        }
        final long lag = Math.round((sent - played) * 1000);
        if (lag < 0 || lag > MAX_LAG_MILLIS) {
            return;
        }

        final ArrayDeque<Long> lagSamples = route.lagSamples;
        lagSamples.addLast(lag);
        if (lagSamples.size() > LAG_SAMPLES) {
            lagSamples.removeFirst();
        }
        final long lowest = Collections.min(lagSamples);
        if (lowest != route.speakerLagMillis) {
            route.speakerLagMillis = lowest;
            Logger.printDebug(() -> "Speaker lag: " + lowest + " ms");
        }
    }
}
