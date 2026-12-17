/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5484
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.cast;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import com.google.common.util.concurrent.ListenableFuture;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.cast.CastConnection;
import app.morphe.extension.shared.cast.CastDeviceFinder;
import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Lists Cast devices in the app's own Cast menu, and lets the app's casting UI control a cast to the
 * Default Media Receiver.
 * <p>
 * The app connects to a TV through a lounge: a channel to YouTube's servers that relays messages such
 * as setPlaylist, play, pause and seekTo to the TV, and nowPlaying and onStateChange back. The Cast
 * devices are added to the app as paired lounge screens. When one is chosen, the channel of its session
 * does not connect to the servers. It answers as the TV would, and plays the video with
 * {@link CastAdFreeService}.
 */
@SuppressWarnings("unused")
public final class CastMenuLounge {

    /**
     * Added to the class of the MDX screen manager, whose screens the app lists in its Cast menu.
     */
    public interface ScreenManagerInterface {
        /**
         * Adds a paired screen with the name and ids.
         *
         * @return The screen.
         */
        Object patch_addScreen(String name, String screenId, String loungeDeviceId);

        /**
         * Removes a screen that {@link #patch_addScreen} added.
         */
        void patch_removeScreen(Object screen);
    }

    /**
     * Added to the class of a paired screen.
     */
    public interface ScreenInterface {
        /**
         * @return The {@link ScreenInfoInterface} of the screen.
         */
        Object patch_getScreenInfo();
    }

    /**
     * Added to the class of the screen information of a paired screen.
     */
    public interface ScreenInfoInterface {
        String patch_getLoungeDeviceId();
    }

    /**
     * Added to the class of the cloud channel, the connection of a session to the lounge.
     */
    public interface CloudChannelInterface {
        /**
         * Gives a lounge message to the session, as if the lounge sent it.
         */
        void patch_receiveMessage(String method, JSONObject data);

        /**
         * @return The parameters the session connects with, such as the video and position to play.
         */
        @Nullable
        Map<String, String> patch_getConnectParams();
    }

    /**
     * An already completed future, the result of a message sent to the fake lounge.
     */
    private static final class CompletedFuture implements ListenableFuture<Object> {
        @Override
        public void addListener(Runnable listener, Executor listenerExecutor) {
            listenerExecutor.execute(listener);
        }

        @Override
        public boolean cancel(boolean mayInterruptIfRunning) {
            return false;
        }

        @Override
        public boolean isCancelled() {
            return false;
        }

        @Override
        public boolean isDone() {
            return true;
        }

        @Override
        @Nullable
        public Object get() {
            return null;
        }

        @Override
        @Nullable
        public Object get(long timeout, TimeUnit unit) {
            return null;
        }
    }

    private static final String SCREEN_ID_PREFIX = "morphe-cast-screen-";
    private static final String DEVICE_ID_PREFIX = "morphe-cast-device-";
    private static final String SCREEN_NAME_SUFFIX = "rvx_cast_ad_free_device_suffix";
    /**
     * State of a connected cloud channel.
     */
    private static final int CHANNEL_CONNECTED = 2;
    /**
     * Lounge player states, as in the YouTube IFrame API.
     */
    private static final int STATE_ENDED = 0;
    private static final int STATE_PLAYING = 1;
    private static final int STATE_PAUSED = 2;
    private static final int STATE_BUFFERING = 3;
    /**
     * A scan of at least this long finds every device of the network.
     */
    private static final long FULL_SCAN_MILLISECONDS = 10000;
    /**
     * Key of the discovery request of a media route provider.
     */
    private static final String ACTIVE_SCAN_KEY = "activeScan";

    private static final int CPN_LENGTH = 16;
    private static final Random random = new Random();
    private static final ListenableFuture<Object> COMPLETED_FUTURE = new CompletedFuture();
    /**
     * The found Cast devices, by the lounge device id of their screen.
     */
    private static final Map<String, CastDeviceFinder.CastDevice> devicesById = new ConcurrentHashMap<>();
    /**
     * The screens added for the devices, by the lounge device id. Changed on the main thread, and read by
     * the route provider of the app.
     */
    private static final Map<String, Object> screensById = new ConcurrentHashMap<>();
    /**
     * The lounge device ids of the devices found by the current scan. Used on the main thread.
     */
    private static final Set<String> seenIds = new HashSet<>();
    private static long finderStartMillis;
    /**
     * How long after the Cast menu closed a session that connects was started by picking its device.
     */
    private static final long CAST_MENU_PICK_MILLISECONDS = 10_000;
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    private static volatile ScreenManagerInterface screenManager;
    @Nullable
    private static CastDeviceFinder finder;
    /**
     * If the Cast menu of the app is open. Used on the main thread.
     */
    private static volatile boolean scanRequested;
    /**
     * When the Cast menu of the app last closed, such as when a device was picked in it.
     */
    private static volatile long castMenuClosedMillis;
    /**
     * If the local network permission was asked for in this run of the app. Used on the main thread.
     */
    private static boolean permissionRequested;
    /**
     * The channel of the session of one of our screens, and the lounge device id of that screen.
     */
    static final class Session {
        private final CloudChannelInterface channel;
        private final String deviceId;
        private final Object epoch;
        @Nullable
        CastDeviceFinder.CastDevice device;
        @Nullable
        volatile CastAdFreeService.CaptionSelection captions;

        Session(CloudChannelInterface channel, String deviceId, Object epoch) {
            this.channel = channel;
            this.deviceId = deviceId;
            this.epoch = epoch;
        }

        CloudChannelInterface channel() {
            return channel;
        }

        String deviceId() {
            return deviceId;
        }

        Object epoch() {
            return epoch;
        }
    }

    private static final AtomicReference<Session> activeSession = new AtomicReference<>();
    private static String videoId = "";
    private static double durationSeconds;
    private static double playbackSeconds;
    private static int playbackState = STATE_ENDED;
    /**
     * Client playback nonce: the id of a playback, new for each video. The app keeps the time and duration
     * of a playback until the nonce changes.
     */
    private static String cpn = "";

    static {
        AuthUtils.setAccountChangeListener(CastAdFreeService::stopOnAccountChange);
    }

    // region Injection points

    /**
     * Injection point: end of the constructor of the MDX screen manager.
     */
    public static void setScreenManager(ScreenManagerInterface manager) {
        if (!Settings.CAST_AD_FREE_CAST_MENU.get()) {
            return;
        }
        Utils.runOnMainThread(() -> {
            if (screenManager != null && screenManager != manager) {
                stopFinder();
                screensById.clear();
                devicesById.clear();
            }
            screenManager = manager;
            if (scanRequested) {
                startFinder();
            }
        });
    }

    /**
     * Injection point: start of the discovery request change of the media route provider of the screens.
     * The request is active while the Cast menu of the app is open.
     */
    public static void onRouteDiscoveryRequest(@Nullable Bundle request) {
        if (!Settings.CAST_AD_FREE_CAST_MENU.get()) {
            return;
        }
        final boolean activeScan = request != null && request.getBoolean(ACTIVE_SCAN_KEY);
        Utils.runOnMainThread(() -> {
            if (scanRequested && !activeScan) {
                castMenuClosedMillis = SystemClock.elapsedRealtime();
            }
            scanRequested = activeScan;
            if (activeScan) {
                startFinder();
            } else {
                stopFinder();
            }
        });
    }

    /**
     * Injection point: description of the route of a screen in the Cast menu.
     *
     * @return No description for our screens, which the menu would show as "Playing YouTube".
     */
    public static String getRouteDescription(Object screen, String original) {
        if (screenManager == null) {
            return original;
        }
        try {
            // Checked by id, as the app builds the route of a screen while the screen is added.
            if (screen instanceof ScreenInterface screenWithInfo
                    && screenWithInfo.patch_getScreenInfo() instanceof ScreenInfoInterface screenInfo
                    && isOurDeviceId(screenInfo.patch_getLoungeDeviceId())) {
                return "";
            }
        } catch (Exception ex) {
            Logger.printException(() -> "getRouteDescription failure", ex);
        }
        return original;
    }

    /**
     * Injection point: start of removing a paired screen. The app regularly replaces the paired screens
     * with the ones of the account, which would remove ours.
     *
     * @return If the screen is ours, and is kept.
     */
    public static boolean keepScreen(ScreenInfoInterface screenInfo) {
        try {
            return !devicesById.isEmpty() && devicesById.containsKey(screenInfo.patch_getLoungeDeviceId());
        } catch (Exception ex) {
            Logger.printException(() -> "keepScreen failure", ex);
            return false;
        }
    }

    /**
     * Injection point: start of a cloud session connecting its channel to the screen.
     */
    public static void onSessionConnect(CloudChannelInterface cloudChannel, ScreenInfoInterface screenInfo) {
        if (!Settings.CAST_AD_FREE_CAST_MENU.get()) {
            return;
        }
        try {
            String deviceId = screenInfo.patch_getLoungeDeviceId();
            if (!isOurDeviceId(deviceId)) {
                return;
            }
            Logger.printDebug(() -> "Session connecting to our screen: " + deviceId);
            Object epoch = AuthUtils.getAccountEpoch();
            Session current = activeSession.get();
            if (current != null && current.channel() == cloudChannel && current.deviceId().equals(deviceId)
                    && current.epoch() == epoch) {
                return;
            }
            Session previous = activeSession.getAndSet(new Session(cloudChannel, deviceId, epoch));
            if (previous != null) {
                boolean differentDevice = !previous.deviceId().equals(deviceId);
                Utils.runOnMainThread(() -> CastAdFreeService.stop(previous, differentDevice));
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onSessionConnect failure", ex);
        }
    }

    /**
     * Injection point: start of connecting a cloud channel.
     *
     * @return If the channel is ours. The original connect is then skipped, and {@link #connect} called.
     */
    public static boolean isOurChannel(Object cloudChannel) {
        Session session = activeSession.get();
        return session != null && session.channel() == cloudChannel;
    }

    /**
     * Injection point: connects our channel, instead of the original connect.
     */
    public static void connect(Object cloudChannel) {
        try {
            Session session = activeSession.get();
            if (session == null || session.channel() != cloudChannel) {
                return;
            }
            Map<String, String> params = session.channel().patch_getConnectParams();
            executor.execute(() -> {
                if (isActive(session)) {
                    onConnected(session, params);
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "connect failure", ex);
        }
    }

    /**
     * Injection point: start of the state getter of a cloud channel.
     *
     * @return The state, or -1 for the original.
     */
    public static int state(Object cloudChannel) {
        return isOurChannel(cloudChannel) ? CHANNEL_CONNECTED : -1;
    }

    /**
     * Injection point: start of sending a message on a cloud channel.
     *
     * @return A completed future if the channel is ours, or null for the original.
     */
    @Nullable
    public static ListenableFuture<Object> send(Object cloudChannel, Enum<?> method,
                                                @Nullable Map<String, String> params) {
        Session session = activeSession.get();
        if (session == null || session.channel() != cloudChannel) {
            return null;
        }
        try {
            final String name = method.name();
            Logger.printDebug(() -> "App to device: " + name);
            executor.execute(() -> {
                if (isActive(session)) {
                    onCommand(session, name, params);
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "send failure", ex);
        }
        return COMPLETED_FUTURE;
    }

    /**
     * Injection point: start of disconnecting a cloud channel.
     *
     * @return If the channel is ours, and the original disconnect is skipped.
     */
    public static boolean disconnect(Object cloudChannel) {
        Session session = activeSession.get();
        if (session == null || session.channel() != cloudChannel
                || !activeSession.compareAndSet(session, null)) {
            return false;
        }

        Logger.printDebug(() -> "App disconnected from " + session.deviceId());
        Utils.runOnMainThread(() -> CastAdFreeService.stop(session));
        return true;
    }

    // endregion

    /**
     * Called by the service when the cast ends. Never deliver that event to a replacement session.
     */
    static void onCastEnded(Session session) {
        executor.execute(() -> sendToApp(session, "SCREEN_DISCONNECTED", new JSONObject()));
    }

    static void onAccountChanged() {
        Session session = activeSession.get();
        if (session != null && session.epoch() != AuthUtils.getAccountEpoch()) {
            onCastEnded(session);
        }
    }

    /**
     * @return If the app has a session connected to a device of the Cast menu. The session stays connected when a
     *         video ends, so the app can cast the next one.
     */
    public static boolean isConnected() {
        return isActive(activeSession.get());
    }

    static boolean isActive(@Nullable Session session) {
        return session != null && activeSession.get() == session && session.epoch() == AuthUtils.getAccountEpoch();
    }

    static void onMediaStatus(Session session, JSONObject status) {
        executor.execute(() -> {
            if (!isActive(session)) {
                return;
            }
            try {
                String playerState = status.optString("playerState");
                // A video that is replaced by the next one also becomes idle, but it did not end.
                if (playerState.equals("IDLE") && !status.optString("idleReason").equals("FINISHED")) {
                    return;
                }
                playbackSeconds = finiteNonNegative(status.optDouble("currentTime"), playbackSeconds);
                playbackState = switch (playerState) {
                    case "PLAYING" -> STATE_PLAYING;
                    case "PAUSED" -> STATE_PAUSED;
                    case "IDLE" -> STATE_ENDED;
                    default -> STATE_BUFFERING;
                };
                JSONObject media = status.optJSONObject("media");
                double duration = media == null ? durationSeconds
                        : finiteNonNegative(media.optDouble("duration"), durationSeconds);
                if (duration != durationSeconds) {
                    durationSeconds = duration;
                    sendToApp(session, "NOW_PLAYING", nowPlaying(playbackSeconds, playbackState));
                }
                sendToApp(session, "ON_STATE_CHANGED", stateParams(playbackSeconds, playbackState));
            } catch (JSONException ex) {
                Logger.printException(() -> "onMediaStatus failure", ex);
            }
        });
    }

    static void onVolumeChanged(Session session, double level, boolean muted) {
        executor.execute(() -> {
            if (isActive(session)) {
                try {
                    sendToApp(session, "ON_VOLUME_CHANGED", new JSONObject()
                            .put("volume", Long.toString(Math.round(level * 100)))
                            .put("muted", Boolean.toString(muted)));
                } catch (JSONException ex) {
                    Logger.printException(() -> "Could not report Cast volume", ex);
                }
            }
        });
    }

    static void onCaptionsApplied(Session session, CastAdFreeService.CaptionSelection applied, boolean hasTrack) {
        executor.execute(() -> {
            if (isActive(session) && session.captions == applied) {
                Map<String, String> params = hasTrack ? applied.params() : null;
                sendToApp(session, "ON_SUBTITLES_TRACK_CHANGED",
                        params == null ? new JSONObject() : new JSONObject(params));
            }
        });
    }

    private static void startFinder() {
        if (finder != null || screenManager == null) {
            return;
        }
        Context context = Utils.getContext();
        // The app finds its own Cast devices without the permission, and asks for it only once a device is picked.
        // Asked once per run of the app, so a user who declines is not asked every time the menu opens.
        if (!CastDeviceFinder.hasLocalNetworkPermission(context)) {
            if (!permissionRequested && Utils.getActivity() != null) {
                permissionRequested = true;
                CastDeviceFinder.requestLocalNetworkPermission(() -> {
                    if (scanRequested) {
                        startFinder();
                    }
                });
            }
            return;
        }
        Logger.printDebug(() -> "Finding Cast devices");
        seenIds.clear();
        finderStartMillis = SystemClock.elapsedRealtime();
        finder = new CastDeviceFinder(context, false, CastMenuLounge::addScreen);
        finder.start();
    }

    /**
     * Stops finding Cast devices. After a scan long enough to find every device, the screens of the devices
     * that were not found are removed, such as of a device that is switched off.
     */
    private static void stopFinder() {
        if (finder == null) {
            return;
        }
        finder.stop();
        finder = null;
        final ScreenManagerInterface manager = screenManager;
        if (SystemClock.elapsedRealtime() - finderStartMillis < FULL_SCAN_MILLISECONDS || manager == null) {
            return;
        }
        Session session = activeSession.get();
        for (String id : devicesById.keySet()) {
            Object screen = screensById.get(id);
            if (!seenIds.contains(id) && (session == null || !id.equals(session.deviceId())) && screen != null) {
                Logger.printDebug(() -> "Removing screen of a device not found: " + id);
                // The screen is no longer kept once its device is removed.
                devicesById.remove(id);
                screensById.remove(id);
                manager.patch_removeScreen(screen);
            }
        }
    }

    private static void addScreen(CastDeviceFinder.CastDevice castDevice) {
        try {
            String address = castDevice.host().getHostAddress();
            final ScreenManagerInterface manager = screenManager;
            if (address == null || manager == null) {
                return;
            }
            String id = address.replace('.', '-').replace(':', '-');
            String deviceId = DEVICE_ID_PREFIX + id;
            seenIds.add(deviceId);
            devicesById.put(deviceId, castDevice);
            if (!screensById.containsKey(deviceId)) {
                Logger.printDebug(() -> "Adding screen: " + castDevice.name());
                Object screen = manager.patch_addScreen(castDevice.name() + str(SCREEN_NAME_SUFFIX),
                        SCREEN_ID_PREFIX + id, deviceId);
                if (screen != null) {
                    screensById.put(deviceId, screen);
                } else {
                    devicesById.remove(deviceId);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "addScreen failure", ex);
        }
    }

    /**
     * Takes the video and position the app connects with, from its setPlaylist or connect parameters.
     */
    private static void readConnectParams(@Nullable Map<String, String> params) throws JSONException {
        videoId = "";
        durationSeconds = 0;
        cpn = "";
        playbackSeconds = 0;
        playbackState = STATE_ENDED;
        Logger.printDebug(() -> "Connect parameters: " + (params == null ? null : params.keySet()));
        if (params == null) {
            return;
        }
        String id = params.get("videoId");
        String time = params.get("currentTime");
        String states = params.get("setStatesParams");
        if (states != null) {
            JSONObject playlist = new JSONObject(states).optJSONObject("setPlaylistParams");
            if (playlist != null) {
                id = playlist.optString("videoId");
                time = playlist.optString("currentTime");
            }
        }
        if (id != null && !id.isEmpty()) {
            videoId = id;
            playbackSeconds = parseDouble(time);
            playbackState = STATE_BUFFERING;
            cpn = newCpn();
        }
    }

    private static void onConnected(Session session, @Nullable Map<String, String> params) {
        try {
            readConnectParams(params);
            @Nullable CastDeviceFinder.CastDevice found = devicesById.get(session.deviceId());
            if (found == null || (videoId.isEmpty() && !isPickedInCastMenu())) {
                // A session the app restores when it starts, of the last device it was connected to.
                Logger.printDebug(() -> "Nothing to play on " + session.deviceId() + ", disconnecting");
                sendToApp(session, "SCREEN_DISCONNECTED", new JSONObject());
                return;
            }
            session.device = found;
            JSONArray devices = new JSONArray().put(new JSONObject()
                    .put("app", "lb-v4")
                    .put("name", found.name())
                    .put("id", session.deviceId())
                    .put("type", "LOUNGE_SCREEN")
                    .put("clientName", "tvhtml5")
                    .put("capabilities", ""));
            // No queue id: with one, the app edits a queue on YouTube's servers instead of sending setPlaylist.
            sendToApp(session, "LOUNGE_STATUS", new JSONObject().put("devices", devices.toString()));
            sendToApp(session, "ON_VOLUME_CHANGED", new JSONObject().put("volume", "100").put("muted", "false"));
            if (videoId.isEmpty()) {
                // Picked without a video, such as on the home feed. The app sends the video that is played next.
                Logger.printDebug(() -> "Connected to " + found.name() + " without a video");
                sendToApp(session, "NOW_PLAYING", new JSONObject());
                return;
            }
            sendToApp(session, "NOW_PLAYING", nowPlaying(playbackSeconds, playbackState));
            startCast(session, found, videoId, playbackSeconds);
        } catch (Exception ex) {
            Logger.printException(() -> "onConnected failure", ex);
            sendToApp(session, "SCREEN_DISCONNECTED", new JSONObject());
        }
    }

    /**
     * @return If the lounge device id is of a screen this patch added.
     */
    private static boolean isOurDeviceId(@Nullable String loungeDeviceId) {
        return loungeDeviceId != null && loungeDeviceId.startsWith(DEVICE_ID_PREFIX);
    }

    /**
     * @return If the device of the session was just picked in the Cast menu, and the session was not restored.
     */
    private static boolean isPickedInCastMenu() {
        return scanRequested || (castMenuClosedMillis != 0
                && SystemClock.elapsedRealtime() - castMenuClosedMillis < CAST_MENU_PICK_MILLISECONDS);
    }

    private static void onCommand(Session session, String name, @Nullable Map<String, String> params) {
        try {
            switch (name) {
                case "SET_PLAYLIST", "SET_VIDEO" -> {
                    String id = params == null ? null : params.get("videoId");
                    final double time = parseDouble(params == null ? null : params.get("currentTime"));
                    CastDeviceFinder.CastDevice castDevice = session.device;
                    if (id != null && !id.isEmpty() && castDevice != null
                            && (!id.equals(videoId) || playbackState == STATE_ENDED)) {
                        videoId = id;
                        durationSeconds = 0;
                        playbackSeconds = time;
                        playbackState = STATE_BUFFERING;
                        cpn = newCpn();
                        startCast(session, castDevice, id, time);
                    }
                    sendToApp(session, "NOW_PLAYING", nowPlaying(playbackSeconds, playbackState));
                }
                case "PLAY" -> CastAdFreeService.command(session, CastConnection::play);
                case "PAUSE" -> CastAdFreeService.command(session, CastConnection::pause);
                case "SEEK_TO" -> {
                    final double time = parseDouble(params == null ? null : params.get("newTime"));
                    CastAdFreeService.command(session, connection -> connection.seek(time));
                }
                case "SET_VOLUME" -> {
                    if (params != null) {
                        String volume = params.get("volume");
                        if (volume != null) {
                            double level = Math.min(1, parseDouble(volume) / 100);
                            CastAdFreeService.command(session, connection -> connection.setVolume(level));
                        }
                        String muted = params.get("muted");
                        if (muted != null) {
                            boolean mute = Boolean.parseBoolean(muted);
                            CastAdFreeService.command(session, connection -> connection.setMuted(mute));
                        }
                    }
                }
                case "STOP_VIDEO", "STOP" -> Utils.runOnMainThread(() -> CastAdFreeService.stop(session));
                case "SET_SUBTITLES_TRACK" -> CastAdFreeService.setCaptions(session, params);
                case "GET_NOW_PLAYING" -> sendToApp(session, "NOW_PLAYING", nowPlaying(playbackSeconds, playbackState));
                default -> Logger.printDebug(() -> "Not handled: " + name);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onCommand failure: " + name, ex);
        }
    }

    private static void startCast(Session session, CastDeviceFinder.CastDevice castDevice, String id, double start) {
        Context context = Utils.getContext();
        Utils.runOnMainThread(() -> CastAdFreeService.start(context, session, castDevice, id, start));
    }

    private static JSONObject nowPlaying(double time, int state) throws JSONException {
        return stateParams(time, state).put("videoId", videoId).put("listId", "");
    }

    private static JSONObject stateParams(double time, int state) throws JSONException {
        return new JSONObject()
                .put("currentTime", format(time))
                .put("duration", format(durationSeconds))
                .put("loadedTime", format(time))
                .put("seekableStartTime", "0")
                .put("seekableEndTime", format(durationSeconds))
                .put("state", String.valueOf(state))
                .put("cpn", cpn);
    }

    private static void sendToApp(Session session, String method, JSONObject data) {
        if (session != activeSession.get()) {
            return;
        }
        try {
            Logger.printDebug(() -> "Device to app: " + method);
            session.channel().patch_receiveMessage(method, data);
        } catch (Exception ex) {
            Logger.printException(() -> "sendToApp failure: " + method, ex);
        }
    }

    private static String newCpn() {
        final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
        StringBuilder nonce = new StringBuilder(CPN_LENGTH);
        for (int i = 0; i < CPN_LENGTH; i++) {
            nonce.append(chars.charAt(random.nextInt(chars.length())));
        }
        return nonce.toString();
    }

    private static double parseDouble(@Nullable String value) {
        if (value == null || value.isEmpty()) {
            return 0;
        }
        try {
            return finiteNonNegative(Double.parseDouble(value), 0);
        } catch (NumberFormatException ex) {
            Logger.printInfo(() -> "Not a number: " + value, ex);
            return 0;
        }
    }

    private static double finiteNonNegative(double value, double previous) {
        return Double.isFinite(value) && value >= 0 ? value : previous;
    }

    private static String format(double seconds) {
        return String.format(Locale.US, "%.3f", seconds);
    }
}
