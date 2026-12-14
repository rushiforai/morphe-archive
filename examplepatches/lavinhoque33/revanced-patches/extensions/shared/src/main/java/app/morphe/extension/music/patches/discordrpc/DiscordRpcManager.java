/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5609
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.discordrpc;

import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.PlaybackState;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.shared.TrackMetadataCleanup;
import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Shows the playing track as the Discord presence.
 * <p>
 * Playback changes arrive on the main thread. The presence is sent from a single
 * executor thread, which also runs the gateway.
 * <p>
 * The presence is sent through the Discord login of the user, or else through the Discord app on this device,
 * see {@link PresenceTransport}. Nothing is connected while the device has no internet, and the presence
 * is sent again when it returns.
 */
final class DiscordRpcManager {

    /**
     * What the presence shows. Written on the main thread, read on the executor.
     */
    private static final class State {
        @Nullable
        final DiscordTrack track;
        final boolean playing;
        /**
         * Playback ended or failed, so there is nothing to show, not even a paused track.
         */
        final boolean stopped;
        final long startTimeMs;

        State(@Nullable DiscordTrack track, boolean playing, boolean stopped, long startTimeMs) {
            this.track = track;
            this.playing = playing;
            this.stopped = stopped;
            this.startTimeMs = startTimeMs;
        }
    }

    /**
     * A playback position that differs more than this from the expected one is a seek.
     */
    private static final long SEEK_TOLERANCE_MS = 2_000;
    private static final int MAX_CACHED_ARTWORK = 64;

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "RVX Discord presence");
        thread.setDaemon(true);
        return thread;
    });
    /**
     * Used if there is no Discord login, or Discord refused it, and the Discord app is installed.
     */
    private final DiscordAppClient appClient = new DiscordAppClient(executor, new DiscordAppClient.Listener() {
        @Override
        public void onReady() {
            onConnectionReady();
        }

        @Override
        public void onRefused() {
            // Shows the presence with the login instead, if there is one.
            requestUpdate();
        }
    });
    /**
     * Used with the Discord login.
     */
    private final DiscordGateway gateway = new DiscordGateway(executor, new DiscordGateway.Listener() {
        @Override
        public void onReady() {
            refreshedAfterRefusal = false;
            accountRefusedForGood = false;
            onConnectionReady();
        }

        @Override
        public void onAuthenticationFailed() {
            onGatewayAuthenticationFailed();
        }

        @Override
        public void onRefused() {
            accountRefusedForGood = true;
            // The Discord app takes over, if there is one.
            requestUpdate();
        }

        @Override
        public void onStatusChanged() {
            requestUpdate();
        }
    });

    // Main thread.
    @Nullable
    private MediaMetadata currentMetadata;
    @Nullable
    private DiscordTrack track;
    private boolean playing;
    private boolean stopped;
    private long startTimeMs;
    /**
     * If the presence is shown or about to be. False after {@link #disconnect()}.
     */
    private boolean active;
    @Nullable
    private ConnectivityManager.NetworkCallback networkCallback;

    private volatile State state = new State(null, false, false, 0);

    // Executor.
    @Nullable
    private ScheduledFuture<?> pendingUpdate;
    /**
     * If the state changed since the last update. Then {@link #pendingUpdate} waits for it to settle.
     */
    private boolean stateChanged;
    private long firstChangeAtMs;
    private long lastChangeAtMs;
    private long lastUpdateAtMs;
    @Nullable
    private String lastPayload;
    private boolean online = Utils.isInternetReachable();
    /**
     * Artwork URLs of the tracks, for the Discord app.
     */
    private final Map<String, String> artworkUrls
            = Utils.createSizeRestrictedMap(MAX_CACHED_ARTWORK, true);
    /**
     * Artwork asset keys of the tracks, for the gateway.
     */
    private final Map<String, String> artworkAssets
            = Utils.createSizeRestrictedMap(MAX_CACHED_ARTWORK, true);
    @Nullable
    private String artworkLookupVideoId;
    @Nullable
    private String failedArtworkVideoId;
    /**
     * If the token was already refreshed after Discord refused it,
     * so a refused new token does not refresh again and again.
     */
    private boolean refreshedAfterRefusal;
    /**
     * If Discord refused the login even with a refreshed token, so the Discord app shows the presence instead.
     */
    private boolean accountRefusedForGood;

    DiscordRpcManager() {
        VideoInformation.addVideoIdListener(videoId -> Utils.runOnMainThread(DiscordRpcPatch::onVideoIdChanged));
    }

    void onSetMetadata(MediaMetadata metadata) {
        Utils.verifyOnMainThread();
        if (!DiscordRpcPatch.isTrackMetadata(metadata)) return;
        currentMetadata = metadata;

        String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
        String artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
        String album = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM);
        if (album == null) album = "";

        if (Settings.DISCORD_RPC_METADATA_CLEANUP.get()) {
            title = TrackMetadataCleanup.normalizeWhitespace(TrackMetadataCleanup.removeTitleClutter(title));
            artist = TrackMetadataCleanup.normalizeWhitespace(TrackMetadataCleanup.removeArtistClutter(artist));
            album = TrackMetadataCleanup.normalizeWhitespace(TrackMetadataCleanup.removeAlbumClutter(album));
        }
        if (title.isBlank() || artist.isBlank()) return;

        // The metadata has no media id. The video id listener reads the metadata again
        // if the video id of the track arrives after it.
        final String videoId = VideoInformation.getVideoId();
        if (videoId.isEmpty()) return;

        long durationMs = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
        if (durationMs <= 0) {
            durationMs = VideoInformation.getVideoLength();
        }

        DiscordTrack newTrack = new DiscordTrack(title, artist, album, videoId, durationMs);
        if (!newTrack.equals(track)) {
            track = newTrack;
            publish();
        }
    }

    /**
     * The video id of the playing track arrived, which may be after its metadata.
     */
    void onVideoIdChanged() {
        Utils.verifyOnMainThread();
        MediaMetadata metadata = currentMetadata;
        if (metadata != null) {
            onSetMetadata(metadata);
        }
    }

    void onSetPlaybackState(PlaybackState playbackState) {
        Utils.verifyOnMainThread();
        final int stateCode = playbackState.getState();
        // Buffering happens both while playing and while paused, so it keeps the last state.
        final boolean nowPlaying = stateCode == PlaybackState.STATE_BUFFERING
                ? playing
                : stateCode == PlaybackState.STATE_PLAYING;
        final boolean nowStopped = stateCode == PlaybackState.STATE_NONE
                || stateCode == PlaybackState.STATE_STOPPED
                || stateCode == PlaybackState.STATE_ERROR;

        long positionMs = playbackState.getPosition();
        final long positionUpdatedAt = playbackState.getLastPositionUpdateTime();
        if (stateCode == PlaybackState.STATE_PLAYING && positionUpdatedAt > 0) {
            positionMs += (long) ((SystemClock.elapsedRealtime() - positionUpdatedAt)
                    * playbackState.getPlaybackSpeed());
        }
        final long newStartTimeMs = System.currentTimeMillis() - Math.max(0, positionMs);

        if (nowPlaying != playing || nowStopped != stopped || (nowPlaying
                && Math.abs(newStartTimeMs - startTimeMs) > SEEK_TOLERANCE_MS)) {
            playing = nowPlaying;
            stopped = nowStopped;
            startTimeMs = newStartTimeMs;
            publish();
        }
    }

    /**
     * Shows the current state again, such as after logging in or changing what the presence shows.
     */
    void refresh() {
        Utils.verifyOnMainThread();
        executor.execute(this::allowRetry);
        publish();
    }

    void onDiscordAvailabilityChanged() {
        if (!active) return;
        executor.execute(() -> {
            if (DiscordRuntimeClient.isAvailable()) appClient.allowRetry();
            if (!DiscordAuth.isLoggedIn() || accountRefusedForGood) requestUpdate();
        });
    }

    /**
     * Removes the presence and closes the connection.
     * Any later playback change connects again.
     */
    void disconnect() {
        Utils.verifyOnMainThread();
        if (!active) return;
        active = false;
        unregisterNetworkCallback();
        executor.execute(() -> {
            cancelPendingUpdate();
            lastPayload = null;
            appClient.disconnect();
            gateway.disconnect();
        });
    }

    private void publish() {
        active = true;
        registerNetworkCallback();
        state = new State(track, playing, stopped, startTimeMs);
        executor.execute(this::onStateChanged);
    }

    // region Network

    /**
     * Watches the network while the presence is active, to connect when the device gets online
     * and to stop connecting when it is not.
     */
    private void registerNetworkCallback() {
        if (networkCallback != null) return;
        Context context = Utils.getContext();
        if (context == null || !(context.getSystemService(Context.CONNECTIVITY_SERVICE)
                instanceof ConnectivityManager manager)) {
            return;
        }

        ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                executor.execute(DiscordRpcManager.this::onNetworkChanged);
            }

            @Override
            public void onLost(Network network) {
                executor.execute(DiscordRpcManager.this::onNetworkChanged);
            }

            @Override
            public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
                executor.execute(DiscordRpcManager.this::onNetworkChanged);
            }
        };
        try {
            manager.registerDefaultNetworkCallback(callback);
            networkCallback = callback;
        } catch (Exception ex) {
            // The network is still checked before every update.
            Logger.printInfo(() -> "Could not watch the network for Discord Rich Presence", ex);
        }
    }

    private void unregisterNetworkCallback() {
        ConnectivityManager.NetworkCallback callback = networkCallback;
        if (callback == null) return;
        networkCallback = null;
        Context context = Utils.getContext();
        if (context != null && context.getSystemService(Context.CONNECTIVITY_SERVICE)
                instanceof ConnectivityManager manager) {
            try {
                manager.unregisterNetworkCallback(callback);
            } catch (Exception ex) {
                Logger.printDebug(() -> "Could not stop watching the network", ex);
            }
        }
    }

    // endregion

    // region Executor

    private void onNetworkChanged() {
        final boolean reachable = Utils.isInternetReachable();
        if (reachable == online) return;
        online = reachable;

        if (reachable) {
            Logger.printDebug(() -> "Discord presence: network is back");
            requestUpdate();
        } else {
            Logger.printDebug(() -> "Discord presence: no network");
            disconnectGateway();
        }
    }

    private void onStateChanged() {
        final long now = System.currentTimeMillis();
        if (!stateChanged) {
            stateChanged = true;
            firstChangeAtMs = now;
        }
        lastChangeAtMs = now;

        cancelPendingUpdate();
        final long delayMs = PresenceSchedule.delayMs(now, firstChangeAtMs, lastChangeAtMs, lastUpdateAtMs);
        pendingUpdate = executor.schedule(this::update, delayMs, TimeUnit.MILLISECONDS);
    }

    private void onConnectionReady() {
        // A new connection starts without a presence and with its own rate limit.
        cancelPendingUpdate();
        lastPayload = null;
        lastUpdateAtMs = 0;
        requestUpdate();
    }

    /**
     * Connects again after the user changed something, even if Discord refused a connection before.
     */
    private void allowRetry() {
        refreshedAfterRefusal = false;
        accountRefusedForGood = false;
        appClient.allowRetry();
        gateway.allowRetry();
    }

    private void onGatewayAuthenticationFailed() {
        if (refreshedAfterRefusal) {
            Logger.printInfo(() -> "Discord refused the refreshed access token");
            accountRefusedForGood = true;
            // The Discord app takes over, if there is one.
            requestUpdate();
            return;
        }
        refreshedAfterRefusal = true;
        DiscordAuth.invalidateAccessToken();
        requestUpdate();
    }

    /**
     * Updates the presence once the rate limit allows it. The update uses the state at that time.
     * A state that is still settling is not sent earlier.
     */
    private void requestUpdate() {
        if (pendingUpdate != null) return;
        final long delayMs = PresenceSchedule.intervalDelayMs(System.currentTimeMillis(), lastUpdateAtMs);
        pendingUpdate = executor.schedule(this::update, delayMs, TimeUnit.MILLISECONDS);
    }

    private void cancelPendingUpdate() {
        if (pendingUpdate != null) {
            pendingUpdate.cancel(false);
            pendingUpdate = null;
        }
    }

    private void disconnectGateway() {
        if (gateway.isConnected()) {
            gateway.disconnect();
            lastPayload = null;
        }
    }

    private void disconnectApp() {
        if (appClient.isConnected()) {
            appClient.disconnect();
            lastPayload = null;
        }
    }

    private void update() {
        pendingUpdate = null;
        stateChanged = false;
        try {
            online = Utils.isInternetReachable();
            final PresenceTransport transport = PresenceTransport.choose(
                    DiscordAuth.isLoggedIn(), accountRefusedForGood, appClient.isUsable());

            final PresenceOptions options = readOptions();
            State current = state;
            DiscordTrack currentTrack = current.track;
            final boolean showActivity = currentTrack != null && options.shows(current.playing, current.stopped);

            @Nullable final String token;
            switch (transport) {
                case ACCOUNT:
                    // Only one of the two shows the presence.
                    disconnectApp();
                    if (!online) {
                        // The gateway can not connect, and a connection that is left would only retry.
                        disconnectGateway();
                        return;
                    }
                    // Refreshing the token blocks the executor, which happens about once a week.
                    token = DiscordAuth.getAccessToken();
                    if (token == null) {
                        // Discord removed the authorization, so the Discord app is used from now on.
                        if (!DiscordAuth.isLoggedIn()) requestUpdate();
                        // Otherwise the refresh failed for now, and the next update or the network coming
                        // back tries again.
                        return;
                    }
                    gateway.connect(DiscordApi.authorization(token));
                    // Once connected, the gateway calls onConnectionReady which updates again.
                    if (!gateway.isReady()) return;
                    break;
                case APP:
                    token = null;
                    disconnectGateway();
                    if (!showActivity) {
                        disconnectApp();
                        return;
                    }
                    appClient.connect();
                    // Once connected, the client calls onConnectionReady which updates again.
                    if (!appClient.isReady()) return;
                    break;
                default:
                    // Logged out, so the presence of the previous login is removed.
                    disconnectGateway();
                    disconnectApp();
                    return;
            }

            final boolean useApp = transport == PresenceTransport.APP;
            JSONObject activity = null;
            if (showActivity) {
                final String videoId = currentTrack.videoId;
                // The Discord app takes the artwork URL, the gateway an asset key of it.
                String image = (useApp ? artworkUrls : artworkAssets).get(videoId);
                if (image == null && useApp && appClient.usesRuntime()) {
                    // The mounted-app fallback is local IPC; use the public thumbnail without fetching metadata.
                    image = "https://i.ytimg.com/vi/" + videoId + "/hqdefault.jpg";
                }
                if (image == null && !videoId.equals(failedArtworkVideoId)) {
                    if (online) {
                        // Updates again when the artwork is found.
                        lookUpArtwork(currentTrack, token);
                        return;
                    }
                    // Shown without an image now, and looked up when the network is back.
                }
                activity = DiscordPresence.listening(currentTrack, current.playing,
                        current.startTimeMs, image, useApp, options);
            }

            final String payload = useApp
                    ? String.valueOf(activity)
                    : DiscordPresence.gatewayPresenceUpdate(activity, gateway.getStatus());
            if (payload.equals(lastPayload)) return;
            if (useApp ? appClient.send(activity) : gateway.send(payload)) {
                lastPayload = payload;
                lastUpdateAtMs = System.currentTimeMillis();
                Logger.printDebug(() -> "Discord presence updated" + (useApp ? " with the Discord app" : ""));
            }
        } catch (JSONException ex) {
            Logger.printException(() -> "Could not create Discord presence", ex);
        }
    }

    private static PresenceOptions readOptions() {
        return new PresenceOptions(
                Settings.DISCORD_RPC_ACTIVITY_NAME.get(),
                textOf(Settings.DISCORD_RPC_DETAILS_TEMPLATE),
                textOf(Settings.DISCORD_RPC_STATE_TEMPLATE),
                Settings.DISCORD_RPC_SHOW_TIMESTAMPS.get(),
                Settings.DISCORD_RPC_SHOW_ALBUM.get(),
                Settings.DISCORD_RPC_SHOW_BUTTONS.get(),
                textOf(Settings.DISCORD_RPC_BUTTON_LABEL),
                Settings.DISCORD_RPC_HIDE_WHEN_PAUSED.get());
    }

    /**
     * @return The text of the setting. A blank text is replaced by the default text.
     */
    private static String textOf(StringSetting setting) {
        String text = setting.get();
        return text.isBlank() ? setting.defaultValue : text;
    }

    /**
     * @param token Access token to also look up the asset key for the gateway,
     *              or null to only look up the URL for the Discord app.
     */
    private void lookUpArtwork(DiscordTrack track, @Nullable String token) {
        // Only one lookup at a time. The update after it looks up the artwork of the newest track.
        if (artworkLookupVideoId != null) return;
        final String videoId = track.videoId;
        artworkLookupVideoId = videoId;

        Utils.runOnBackgroundThread(() -> {
            String url = null;
            String asset = null;
            try {
                // The media session has the artwork only as a bitmap.
                url = TrackArtwork.getThumbnailUrl(videoId);
                if (token != null) {
                    asset = DiscordApi.fetchExternalAsset(token, url);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Could not look up the artwork", ex);
            }

            final String foundUrl = url;
            final String foundAsset = asset;
            executor.execute(() -> {
                artworkLookupVideoId = null;
                if (foundUrl != null) {
                    artworkUrls.put(videoId, foundUrl);
                }
                if (foundAsset != null) {
                    artworkAssets.put(videoId, foundAsset);
                }
                final boolean found = foundUrl != null && (token == null || foundAsset != null);
                // Without a network the lookup is tried again when it is back, instead of showing no image.
                if (!found && Utils.isInternetReachable()) {
                    // Shown without an image, instead of looking it up again with every update.
                    failedArtworkVideoId = videoId;
                }
                requestUpdate();
            });
        });
    }

    // endregion
}
