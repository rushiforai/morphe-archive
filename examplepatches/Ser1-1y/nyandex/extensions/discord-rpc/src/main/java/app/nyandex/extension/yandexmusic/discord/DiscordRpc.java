/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 *
 * Discord status. The OAuth2 login, the Discord app connection and the presence rules are adapted
 * from Morphe (https://github.com/MorpheApp/morphe-patches, GPL-3.0); see NOTICE.
 */

package app.nyandex.extension.yandexmusic.discord;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Discord status for Yandex Music. The patch redirects the app's {@code MediaSession.setMetadata}
 * and {@code setPlaybackState} calls here; each makes the original call first, then, only when
 * the feature is on and a way to Discord exists (the Discord app on this phone, or the OAuth
 * login), hands a copy to a background thread. A login is used even with the Discord app
 * installed, since the user chose to log in.
 *
 * <p>Energy: the gateway (or the Discord app connection) is open only while something plays, and closed
 * {@link #IDLE_DISCONNECT_MS} after playback stops. No polling and no wake locks: only the
 * heartbeats Discord requires while connected. Without a network nothing is tried until the
 * system reports one.
 */
@SuppressWarnings("unused")
public final class DiscordRpc {
    private static final String TAG = "NyandexDiscord";
    /** The Nyandex settings preferences (NyandexSettings.PREFERENCES). */
    private static final String SETTINGS_PREFERENCES = "nyandex";
    static final String ENABLED_KEY = "discord_enabled";
    static final long IDLE_DISCONNECT_MS = 3 * 60_000;
    private static final long COVER_RETRY_MS = 30 * 60_000;

    private static volatile Context context;
    /** Enabled in the settings and the Discord app or a login present; null until first read. */
    private static volatile Boolean active;

    /** The latest metadata and state of each session, kept even while off, to start at once. */
    private static final Map<MediaSession, Object[]> latest = new WeakHashMap<>();

    private static Handler handler;
    private static Controller controller;

    private DiscordRpc() {
    }

    // region Hooks

    /** Replaces {@code session.setMetadata(metadata)} in the app. */
    public static void setMetadata(MediaSession session, MediaMetadata metadata) {
        session.setMetadata(metadata);
        try {
            remember(session, 0, metadata);
            if (!isActive()) return;
            final DiscordCore.Track track = track(metadata);
            post(() -> controller.onTrack(session, track));
        } catch (Throwable throwable) {
            Log.e(TAG, "Metadata hook failed", throwable);
        }
    }

    /** Replaces {@code session.setPlaybackState(state)} in the app. */
    public static void setPlaybackState(MediaSession session, PlaybackState state) {
        session.setPlaybackState(state);
        try {
            remember(session, 1, state);
            if (!isActive() || state == null) return;
            final Playback playback = new Playback(state);
            post(() -> controller.onPlayback(session, playback));
        } catch (Throwable throwable) {
            Log.e(TAG, "Playback state hook failed", throwable);
        }
    }

    private static void remember(MediaSession session, int slot, Object value) {
        synchronized (latest) {
            Object[] values = latest.get(session);
            if (values == null) {
                values = new Object[2];
                latest.put(session, values);
            }
            values[slot] = value;
        }
    }

    /** The track in the metadata; title and artist fall back to the display fields. */
    static DiscordCore.Track track(MediaMetadata metadata) {
        if (metadata == null) return null;
        String title = first(metadata, MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
        String artist = first(metadata, MediaMetadata.METADATA_KEY_ARTIST,
                MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE, MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
        String album = first(metadata, MediaMetadata.METADATA_KEY_ALBUM);
        long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
        String cover = null;
        for (String key : new String[]{MediaMetadata.METADATA_KEY_ART_URI, MediaMetadata.METADATA_KEY_ALBUM_ART_URI,
                MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI}) {
            String uri = metadata.getString(key);
            if (uri != null && (uri.startsWith("https://") || uri.startsWith("http://"))) {
                cover = uri.replace("%%", "400x400");
                break;
            }
        }
        return new DiscordCore.Track(title, artist, album, duration, cover);
    }

    private static String first(MediaMetadata metadata, String... keys) {
        for (String key : keys) {
            CharSequence value = metadata.getText(key);
            if (value != null && value.toString().trim().length() > 0) return value.toString().trim();
        }
        return null;
    }

    /** A copy of the parts of a PlaybackState the controller needs. */
    static final class Playback {
        final int state;
        final long position;
        final long updateTime;
        final float speed;

        Playback(PlaybackState state) {
            this.state = state.getState();
            this.position = state.getPosition();
            this.updateTime = state.getLastPositionUpdateTime();
            this.speed = state.getPlaybackSpeed();
        }

        /** Playing, or about to play again (buffering, skipping). */
        boolean playing() {
            switch (state) {
                case PlaybackState.STATE_PLAYING:
                case PlaybackState.STATE_FAST_FORWARDING:
                case PlaybackState.STATE_REWINDING:
                case PlaybackState.STATE_BUFFERING:
                case PlaybackState.STATE_CONNECTING:
                case PlaybackState.STATE_SKIPPING_TO_NEXT:
                case PlaybackState.STATE_SKIPPING_TO_PREVIOUS:
                case PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM:
                    return true;
                default:
                    return false;
            }
        }
    }

    // endregion

    // region Settings (called by the Nyandex settings page through reflection)

    public static boolean isEnabled() {
        SharedPreferences preferences = settings();
        return preferences != null && preferences.getBoolean(ENABLED_KEY, false);
    }

    public static void setEnabled(boolean enabled) {
        SharedPreferences preferences = settings();
        if (preferences != null) preferences.edit().putBoolean(ENABLED_KEY, enabled).commit();
        settingsChanged();
    }

    public static boolean isLoggedIn() {
        Context current = context();
        return current != null && DiscordAuth.isLoggedIn(current);
    }

    /**
     * Whether the Discord app on this phone can show the status without a login. Looks again,
     * since the Discord app may have been installed or removed while this app ran.
     */
    public static boolean isDiscordAppAvailable() {
        Context current = context();
        if (current == null) return false;
        boolean was = DiscordAppClient.isDiscordAppInstalled(current);
        boolean now = DiscordAppClient.lookUpAgain(current);
        if (now != was) settingsChanged();
        return now;
    }

    /** "login", "app" or "none": how the status reaches Discord. */
    public static String mode() {
        if (isLoggedIn()) return "login";
        return isDiscordAppAvailable() ? "app" : "none";
    }

    /** The Discord display name of the login, or null. */
    public static String username() {
        Context current = context();
        return current == null ? null : DiscordTokenStore.username(current);
    }

    /** Whether Discord no longer accepts the login, so the user has to log in again. */
    public static boolean loginExpired() {
        Context current = context();
        return current != null && DiscordTokenStore.expired(current);
    }

    /** Open Discord's authorization page; {@code onDone} runs on the main thread when it closes. */
    public static void login(Activity activity, Runnable onDone) {
        DiscordLogin.show(activity, onDone);
    }

    /** Revoke and forget the login, and drop the status. */
    public static void logout() {
        Context current = context();
        if (current != null) DiscordAuth.logOut(current);
        settingsChanged();
    }

    /** Called after a successful login. */
    static void loggedIn() {
        settingsChanged();
    }

    private static void settingsChanged() {
        boolean wasActive = Boolean.TRUE.equals(active);
        active = null;
        boolean now = isActive();
        if (!now && !wasActive && controller == null) return;
        post(() -> controller.reloadSettings());
        if (now && !wasActive) replay();
    }

    /** Hand the latest metadata and state of every session to the controller. */
    private static void replay() {
        synchronized (latest) {
            for (Map.Entry<MediaSession, Object[]> entry : latest.entrySet()) {
                final MediaSession session = entry.getKey();
                final DiscordCore.Track track = track((MediaMetadata) entry.getValue()[0]);
                final PlaybackState state = (PlaybackState) entry.getValue()[1];
                final Playback playback = state == null ? null : new Playback(state);
                post(() -> {
                    controller.onTrack(session, track);
                    if (playback != null) controller.onPlayback(session, playback);
                });
            }
        }
    }

    // endregion

    // region Plumbing

    static boolean isActive() {
        Boolean current = active;
        if (current == null) {
            Context app = context();
            current = app != null && isEnabled()
                    && (DiscordAuth.isLoggedIn(app) || DiscordAppClient.isDiscordAppInstalled(app));
            active = current;
        }
        return current;
    }

    private static synchronized void post(Runnable action) {
        if (handler == null) {
            HandlerThread thread = new HandlerThread("NyandexDiscord");
            thread.start();
            handler = new Handler(thread.getLooper());
            controller = new Controller(handler);
        }
        handler.post(() -> {
            try {
                action.run();
            } catch (Throwable throwable) {
                Log.e(TAG, "Discord status failed", throwable);
            }
        });
    }

    static Context context() {
        Context current = context;
        if (current != null) return current;
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (application instanceof Context) {
                current = ((Context) application).getApplicationContext();
                context = current;
            }
        } catch (Throwable throwable) {
            Log.e(TAG, "No application context", throwable);
        }
        return current;
    }

    private static SharedPreferences settings() {
        Context current = context();
        return current == null ? null : current.getSharedPreferences(SETTINGS_PREFERENCES, Context.MODE_PRIVATE);
    }

    /**
     * A small HTTPS request to Discord's API with an Authorization value ("Bearer ..."); returns
     * the body of a 2xx answer, "" for 401, else null. Logs the path, status and Discord's error
     * code, never the token.
     */
    static String request(String method, String url, String token, String body) {
        DiscordHttp.Response response = DiscordHttp.send(method, url, token, "application/json", body);
        if (response.status == 0) return null;
        if (!response.ok()) {
            // The path, the status and Discord's own error code and message: never the token.
            String error = DiscordCore.apiError(response.body);
            Log.w(TAG, "Discord API " + method + " " + DiscordCore.apiPath(url) + " answered " + response.status
                    + (error.isEmpty() ? "" : ": " + error));
            return response.status == 401 ? "" : null;
        }
        return response.body;
    }

    // endregion

    /** The state machine; runs on the handler thread only. */
    private static final class Controller implements DiscordGateway.Callback, DiscordAppClient.Listener {
        private static final class SessionState {
            DiscordCore.Track track;
            Playback playback;
            long playbackAt;
        }

        private enum Mode { LOGIN, APP, NONE }

        private final Handler handler;
        private final DiscordGateway gateway;
        private final DiscordAppClient appClient;
        private final Map<MediaSession, SessionState> sessions = new WeakHashMap<>();
        /** Cover address → asset key ("" while it is fetched), oldest first. */
        private final Map<String, String> covers = new LinkedHashMap<String, String>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > 64;
            }
        };
        private final Map<String, Long> coverFailures = new LinkedHashMap<>();
        /** The last cover Discord gave an asset for: shown while the next one is fetched. */
        private String lastCover;
        /** The Authorization of the running gateway ("Bearer ..."), for the cover requests. */
        private String authorization;
        /** The token was already refreshed after Discord refused it; not again and again. */
        private boolean refreshedAfterRefusal;
        /**
         * The gateway closed for good (a stop code): no new connection until the settings or the
         * login change, since every playback update would otherwise open one.
         */
        private boolean gatewayHalted;
        private DiscordCore.Track shownTrack;
        private long shownStart;
        private ConnectivityManager.NetworkCallback networkCallback;
        private final Runnable idleStop = this::idleStop;
        private boolean idleScheduled;

        // The Discord app connection has no rate limit of its own: at most one update per
        // DiscordCore.PRESENCE_INTERVAL_MS, the newest wins.
        private String appActivity;
        private boolean appDirty;
        private String appSent;
        private long appSentAt;
        private final Runnable appFlush = this::flushApp;

        Controller(Handler handler) {
            this.handler = handler;
            this.gateway = new DiscordGateway(handler, this);
            this.appClient = new DiscordAppClient(handler, this);
        }

        void onTrack(MediaSession session, DiscordCore.Track track) {
            state(session).track = track;
            evaluate();
        }

        void onPlayback(MediaSession session, Playback playback) {
            SessionState state = state(session);
            state.playback = playback;
            state.playbackAt = SystemClock.elapsedRealtime();
            evaluate();
        }

        private SessionState state(MediaSession session) {
            SessionState state = sessions.get(session);
            if (state == null) {
                state = new SessionState();
                sessions.put(session, state);
            }
            return state;
        }

        private Mode mode() {
            Context app = context();
            if (app != null && DiscordAuth.isLoggedIn(app)) return Mode.LOGIN;
            return appClient.isUsable() ? Mode.APP : Mode.NONE;
        }

        /** The user changed the settings or the login: a refused Discord app may be tried again. */
        void reloadSettings() {
            appClient.allowRetry();
            reload();
        }

        /** Settings or login changed. */
        void reload() {
            refreshedAfterRefusal = false;
            gatewayHalted = false;
            if (!isActive()) {
                stopAll();
                shownTrack = null;
                return;
            }
            Mode mode = mode();
            if (mode != Mode.LOGIN && gateway.isRunning()) {
                // Logged out: the session of the login ends, which removes its status.
                gateway.stop();
                authorization = null;
            }
            if (mode != Mode.APP && appClient.isConnected()) appClient.disconnect();
            // A new way to Discord shows the track again.
            shownTrack = null;
            evaluate();
        }

        private void stopAll() {
            gateway.stop();
            authorization = null;
            appClient.disconnect();
            appSent = null;
            handler.removeCallbacks(appFlush);
            cancelIdle();
            unregisterNetwork();
        }

        /** The session that plays, the most recently changed one if several do. */
        private SessionState playing() {
            SessionState best = null;
            for (SessionState state : sessions.values()) {
                if (state.playback == null || !state.playback.playing() || state.track == null) continue;
                if (best == null || state.playbackAt > best.playbackAt) best = state;
            }
            return best;
        }

        private void evaluate() {
            if (!isActive()) return;
            SessionState playing = playing();
            if (playing != null && playing.track.title != null) {
                long now = System.currentTimeMillis();
                long position = DiscordCore.expectedPosition(playing.playback.position, playing.playback.updateTime,
                        playing.playback.speed, SystemClock.elapsedRealtime());
                boolean changed = shownTrack == null || !shownTrack.sameAs(playing.track)
                        || DiscordCore.isSeek(shownStart, position, now);
                if (changed) {
                    shownTrack = playing.track;
                    shownStart = DiscordCore.startTime(playing.track, position, now);
                    sendActivity();
                }
                cancelIdle();
                connect();
            } else {
                if (shownTrack != null) {
                    shownTrack = null;
                    gateway.setActivity(null);
                    queueApp(null);
                }
                scheduleIdle();
            }
        }

        private void sendActivity() {
            DiscordCore.Track track = shownTrack;
            if (track == null) return;
            long now = System.currentTimeMillis();
            if (mode() == Mode.APP) {
                // The Discord app knows the application from the connection and takes the cover URL.
                queueApp(DiscordCore.activity(track, now - shownStart, now, null, track.coverUrl));
            } else {
                gateway.setActivity(DiscordCore.activity(track, now - shownStart, now,
                        DiscordCore.APPLICATION_ID, cover(track)));
            }
        }

        private void connect() {
            switch (mode()) {
                case APP:
                    if (gateway.isRunning()) {
                        gateway.stop();
                        authorization = null;
                    }
                    appClient.connect();
                    return;
                case LOGIN:
                    if (appClient.isConnected()) appClient.disconnect();
                    if (gateway.isRunning() || gatewayHalted) return;
                    if (!online()) {
                        registerNetwork();
                        return;
                    }
                    Context app = context();
                    // Refreshing blocks this thread, about once a week.
                    String token = app == null ? null : DiscordAuth.accessToken(app);
                    if (token == null) {
                        if (app != null && !DiscordAuth.isLoggedIn(app)) {
                            // Discord removed the authorization: the settings show it.
                            active = null;
                            reload();
                        }
                        return;
                    }
                    authorization = DiscordCore.authorization(token);
                    gateway.start(authorization);
                    // The cover needs the token, which the first sendActivity may not have had.
                    sendActivity();
                    return;
                default:
            }
        }

        private void scheduleIdle() {
            if (idleScheduled || (!gateway.isRunning() && !appClient.isConnected())) return;
            idleScheduled = true;
            handler.postDelayed(idleStop, IDLE_DISCONNECT_MS);
        }

        private void cancelIdle() {
            if (!idleScheduled) return;
            idleScheduled = false;
            handler.removeCallbacks(idleStop);
        }

        private void idleStop() {
            idleScheduled = false;
            gateway.stop();
            authorization = null;
            appClient.disconnect();
            appSent = null;
            unregisterNetwork();
        }

        // region Discord app

        private void queueApp(String activity) {
            appActivity = activity;
            appDirty = true;
            flushApp();
        }

        private void flushApp() {
            handler.removeCallbacks(appFlush);
            if (!appDirty || !appClient.isReady()) return;
            String activity = appActivity;
            if (activity == null ? appSent == null : activity.equals(appSent)) {
                appDirty = false;
                return;
            }
            long wait = appSentAt + DiscordCore.PRESENCE_INTERVAL_MS - SystemClock.elapsedRealtime();
            if (appSentAt != 0 && wait > 0) {
                handler.postDelayed(appFlush, wait);
                return;
            }
            if (appClient.send(activity)) {
                appSent = activity;
                appSentAt = SystemClock.elapsedRealtime();
                appDirty = false;
            }
        }

        @Override
        public void onAppReady() {
            // A new connection starts without a status and with its own rate limit.
            appSent = null;
            appSentAt = 0;
            appDirty = true;
            if (shownTrack != null && mode() == Mode.APP) sendActivity();
            else flushApp();
        }

        @Override
        public void onAppRefused() {
            // The login shows the status instead, if there is one.
            active = null;
            reload();
        }

        // endregion

        // region Covers

        /**
         * The asset key of the track's cover, or the last good one while it is fetched (or after
         * its fetch failed); null without a cover. Fetched in the background the first time.
         */
        private String cover(DiscordCore.Track track) {
            final String url = track.coverUrl;
            if (url == null) return null;
            String key = covers.get(url);
            if (key != null) return key.isEmpty() ? lastCover : key;
            Long failed = coverFailures.get(url);
            if (failed != null && SystemClock.elapsedRealtime() - failed < COVER_RETRY_MS) return lastCover;
            final String current = authorization;
            if (current == null) return lastCover;
            covers.put(url, "");
            Thread thread = new Thread(() -> {
                String answer = request("POST", DiscordCore.API + "/applications/" + DiscordCore.APPLICATION_ID
                        + "/external-assets", current, DiscordCore.externalAssetsBody(url));
                final String asset = answer == null ? null : DiscordCore.externalAssetKey(answer);
                handler.post(() -> {
                    if (asset == null) {
                        covers.remove(url);
                        coverFailures.put(url, SystemClock.elapsedRealtime());
                        if (coverFailures.size() > 64) coverFailures.remove(coverFailures.keySet().iterator().next());
                        return;
                    }
                    covers.put(url, asset);
                    lastCover = asset;
                    if (shownTrack != null && url.equals(shownTrack.coverUrl)) sendActivity();
                });
            }, "NyandexDiscordCover");
            thread.setDaemon(true);
            thread.start();
            return lastCover;
        }

        // endregion

        // region Network

        @SuppressWarnings("deprecation")
        private boolean online() {
            try {
                ConnectivityManager manager = connectivity();
                if (manager == null) return true;
                NetworkInfo info = manager.getActiveNetworkInfo();
                return info != null && info.isConnected();
            } catch (Throwable throwable) {
                return true;
            }
        }

        private ConnectivityManager connectivity() {
            Context app = context();
            return app == null ? null : (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
        }

        /** Wait for the system to report a network instead of retrying. */
        private void registerNetwork() {
            if (networkCallback != null) return;
            try {
                ConnectivityManager manager = connectivity();
                if (manager == null) return;
                // The callback stays until the network is really usable: a default network can
                // exist while it is blocked (VPN lockdown) or suspended, and onAvailable comes at
                // once on registration, so acting on it alone would register again and again.
                final Runnable check = () -> {
                    if (networkCallback == null || !online()) return;
                    unregisterNetwork();
                    evaluate();
                    gateway.retryNow();
                };
                ConnectivityManager.NetworkCallback created = new ConnectivityManager.NetworkCallback() {
                    @Override
                    public void onAvailable(Network network) {
                        handler.post(check);
                    }

                    @Override
                    public void onCapabilitiesChanged(Network network, android.net.NetworkCapabilities capabilities) {
                        handler.post(check);
                    }

                    @Override
                    public void onBlockedStatusChanged(Network network, boolean blocked) {
                        handler.post(check);
                    }
                };
                manager.registerDefaultNetworkCallback(created);
                networkCallback = created;
            } catch (Throwable throwable) {
                Log.w(TAG, "Cannot watch the network: " + throwable.getClass().getSimpleName());
            }
        }

        private void unregisterNetwork() {
            if (networkCallback == null) return;
            try {
                ConnectivityManager manager = connectivity();
                if (manager != null) manager.unregisterNetworkCallback(networkCallback);
            } catch (Throwable ignored) {
            }
            networkCallback = null;
        }

        // endregion

        // region Gateway callbacks

        @Override
        public void onReady(String username, String status) {
            refreshedAfterRefusal = false;
            Context app = context();
            if (app != null && username != null && DiscordTokenStore.username(app) == null) {
                DiscordTokenStore.setUsername(app, username);
            }
        }

        @Override
        public void onStatusChanged(String status) {
        }

        @Override
        public void onLoggedOut() {
            // Discord refused the access token (4004): refresh it once and connect again.
            gateway.stop();
            authorization = null;
            Context app = context();
            if (app == null) return;
            if (refreshedAfterRefusal) {
                // Refused again with a fresh token: the login is gone, the settings ask for a new one.
                Log.w(TAG, "Discord refused the refreshed access token; the login ends");
                DiscordAuth.loginRejected(app);
                active = null;
                reload();
                return;
            }
            refreshedAfterRefusal = true;
            DiscordAuth.invalidateAccessToken(app);
            evaluate();
        }

        @Override
        public void onStopped(int code) {
            gatewayHalted = true;
        }

        @Override
        public boolean shouldReconnect() {
            if (!isActive() || playing() == null || mode() != Mode.LOGIN) return false;
            if (!online()) {
                registerNetwork();
                return false;
            }
            return true;
        }

        // endregion
    }
}
