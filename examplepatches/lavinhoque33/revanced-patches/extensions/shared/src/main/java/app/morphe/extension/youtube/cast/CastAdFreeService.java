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

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.cast.CastConnection;
import app.morphe.extension.shared.cast.CastDeviceFinder;
import app.morphe.extension.shared.cast.StreamingLocks;
import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Keeps a cast running while the app is in the background: serves the streams of the video to the
 * Cast device and shows a notification to pause or stop.
 * <p>
 * The Cast device downloads the streams through this device while it plays,
 * so the service runs until the receiver app closes or the user stops the cast.
 */
public final class CastAdFreeService extends Service {

    private record Video(String id, double startSeconds) {
    }

    private static final String ACTION_START = "app.morphe.youtube.cast.START";
    private static final String ACTION_PLAY = "app.morphe.youtube.cast.PLAY";
    private static final String ACTION_PAUSE = "app.morphe.youtube.cast.PAUSE";
    private static final String ACTION_STOP = "app.morphe.youtube.cast.STOP";

    private static final String EXTRA_VIDEO_ID = "video_id";
    private static final String EXTRA_DEVICE_NAME = "device_name";
    private static final String EXTRA_DEVICE_ADDRESS = "device_address";
    private static final String EXTRA_DEVICE_PORT = "device_port";
    private static final String EXTRA_DEVICE_SCOPE = "device_scope";
    private static final String EXTRA_START_SECONDS = "start_seconds";
    private static final String EXTRA_START_REQUEST = "start_request";
    private static final String DASH_CONTENT_TYPE = "application/dash+xml";
    private static final String MP4_CONTENT_TYPE = "video/mp4";
    private static final int REGULAR_MP4_COMPATIBILITY_QUALITY = 720;

    private static final String NOTIFICATION_CHANNEL = "rvx_cast_ad_free";
    /**
     * Notification icon of the Cast library of the app.
     */
    private static final String NOTIFICATION_ICON = "cast_ic_notification_small_icon";
    private static final int NOTIFICATION_ID = NOTIFICATION_CHANNEL.hashCode();
    private static final int PROGRESS_MAX = 100;
    private static final String CAST_FOLDER = "rvx_cast";
    private static final String LOCK_TAG = "Morphe:CastAdFree";
    /**
     * The stream urls expire after about 6 hours, so no cast lasts longer.
     */
    private static final long MAX_CAST_MILLISECONDS = 6 * 60 * 60 * 1000L;

    private static volatile boolean running;
    @Nullable
    private static volatile CastAdFreeService instance;
    // These fields are accessed on the main thread, including onStartCommand.
    private static int pendingStartRequest;
    @Nullable
    private static CastMenuLounge.Session pendingOwner;

    record CaptionSelection(String vssId, @Nullable Map<String, String> params) {
    }

    private static final class CaptionTarget {
        final CastStreams streams;
        final int mediaSessionId;
        int trackId;
        @Nullable CaptionSelection applied;

        CaptionTarget(CastStreams streams, int mediaSessionId, int trackId) {
            this.streams = streams;
            this.mediaSessionId = mediaSessionId;
            this.trackId = trackId;
        }
    }

    static void setCaptions(CastMenuLounge.Session owner, @Nullable Map<String, String> params) {
        if (!CastMenuLounge.isActive(owner)) {
            return;
        }
        String vssId = params == null ? "" : params.get("vss_id");
        owner.captions = new CaptionSelection(vssId == null ? "" : vssId,
                params == null ? null : new HashMap<>(params));
        CastAdFreeService service = instance;
        if (service != null && service.owner == owner) {
            CaptionTarget target = service.captionTarget;
            if (target != null) {
                service.sendCommand(owner, service.connection,
                        connection -> service.applyCaptions(connection, owner, target));
            }
        }
    }

    private static int captionsTrackId(int captionsIndex) {
        return captionsIndex < 0 ? CastConnection.NO_TRACK : captionsIndex + 1;
    }

    static void command(CastMenuLounge.Session owner, Command command) {
        CastAdFreeService service = instance;
        if (service != null) {
            service.sendCommand(owner, service.connection, command);
        }
    }

    @Nullable
    private volatile Thread worker;
    @Nullable
    private volatile CastConnection connection;
    @Nullable
    private volatile CaptionTarget captionTarget;
    private final Object lifecycle = new Object();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable expireCast = () -> stopCast(true);
    private boolean acceptingVideos;
    @Nullable
    private volatile CastMenuLounge.Session owner;
    /**
     * A video to cast after the current one, on the same receiver app.
     */
    @Nullable
    private volatile Video nextVideo;
    @Nullable
    private InetAddress castHost;
    private int castPort;
    @Nullable
    private CastStreamServer server;
    @Nullable
    private volatile CastMediaSession mediaSession;
    @Nullable
    private StreamingLocks locks;
    private volatile String deviceName = "";
    private volatile boolean paused;
    private int lastProgress = -1;

    static void start(Context context, CastMenuLounge.Session owner, CastDeviceFinder.CastDevice device,
                      String videoId, double startSeconds) {
        if (!CastMenuLounge.isActive(owner)) {
            return;
        }
        int request = pendingStartRequest + 1;
        Intent intent = new Intent(context, CastAdFreeService.class)
                .setAction(ACTION_START)
                .putExtra(EXTRA_VIDEO_ID, videoId)
                .putExtra(EXTRA_DEVICE_NAME, device.name())
                .putExtra(EXTRA_DEVICE_ADDRESS, device.host().getAddress())
                .putExtra(EXTRA_DEVICE_PORT, device.port())
                .putExtra(EXTRA_DEVICE_SCOPE, device.host() instanceof Inet6Address ipv6 ? ipv6.getScopeId() : 0)
                .putExtra(EXTRA_START_SECONDS, startSeconds)
                .putExtra(EXTRA_START_REQUEST, request);
        try {
            context.startForegroundService(intent);
            pendingOwner = owner;
            pendingStartRequest = request;
        } catch (IllegalStateException | SecurityException ex) {
            Logger.printInfo(() -> "Cannot start the Cast foreground service", ex);
            Utils.showToastLong(str("rvx_cast_ad_free_failed", device.name()));
            CastMenuLounge.onCastEnded(owner);
        }
    }

    static void stop(CastMenuLounge.Session owner) {
        stop(owner, true);
    }

    static void stop(CastMenuLounge.Session owner, boolean stopReceiver) {
        if (pendingOwner == owner) {
            pendingOwner = null;
        }
        CastAdFreeService service = instance;
        if (service != null && service.owner == owner) {
            service.stopCast(stopReceiver);
        } else {
            CastMenuLounge.onCastEnded(owner);
        }
    }

    static void stopOnAccountChange() {
        Utils.runOnMainThread(() -> {
            CastAdFreeService service = instance;
            CastMenuLounge.Session current = service == null ? null : service.owner;
            if (current != null && current.epoch() != AuthUtils.getAccountEpoch()) {
                service.stopCast(true);
            } else {
                CastMenuLounge.onAccountChanged();
            }
        });
    }

    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        instance = this;
        try {
            String action = intent == null ? null : intent.getAction();
            if (ACTION_START.equals(action)) {
                startCast(intent);
            } else if (ACTION_PLAY.equals(action) || ACTION_PAUSE.equals(action)) {
                setPaused(ACTION_PAUSE.equals(action));
            } else {
                stopCast(true);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onStartCommand failure", ex);
            stopCast(false);
        }
        return START_NOT_STICKY;
    }

    private void startCast(Intent intent) throws UnknownHostException {
        if (intent.getIntExtra(EXTRA_START_REQUEST, 0) != pendingStartRequest) {
            // A newer start request will enter the foreground.
            return;
        }
        CastMenuLounge.Session requested = pendingOwner;
        pendingOwner = null;
        if (!CastMenuLounge.isActive(requested)) {
            if (!running) {
                enterForeground();
                stopCast(false);
            }
            return;
        }

        String videoId = intent.getStringExtra(EXTRA_VIDEO_ID);
        byte[] address = intent.getByteArrayExtra(EXTRA_DEVICE_ADDRESS);
        int scope = intent.getIntExtra(EXTRA_DEVICE_SCOPE, 0);
        InetAddress host = scope == 0
                ? InetAddress.getByAddress(address)
                : Inet6Address.getByAddress(null, address, scope);
        final int port = intent.getIntExtra(EXTRA_DEVICE_PORT, 0);
        final double startSeconds = intent.getDoubleExtra(EXTRA_START_SECONDS, 0);
        boolean sameDevice = host.equals(castHost) && port == castPort;

        // Another video on the same device is loaded into the running receiver app, which then does not
        // close and show its splash screen again.
        synchronized (lifecycle) {
            CastConnection current = connection;
            Thread currentWorker = worker;
            if (sameDevice && owner == requested && acceptingVideos && currentWorker != null
                    && currentWorker.isAlive() && (current == null || !current.isClosed())) {
                Logger.printDebug(() -> "Casting " + videoId + " on the running receiver");
                nextVideo = new Video(videoId, startSeconds);
                if (current != null) {
                    current.stopReading();
                }
                return;
            }
        }

        // A new cast replaces the previous one.
        closeCast(!sameDevice);
        running = true;
        deviceName = intent.getStringExtra(EXTRA_DEVICE_NAME);
        castHost = host;
        castPort = port;
        owner = requested;
        enterForeground();

        locks = new StreamingLocks(this, LOCK_TAG);
        locks.acquire(MAX_CAST_MILLISECONDS);
        mainHandler.postDelayed(expireCast, MAX_CAST_MILLISECONDS);

        Thread thread = new Thread(() -> runCast(requested, new Video(videoId, startSeconds), host, port), "RVX cast");
        synchronized (lifecycle) {
            acceptingVideos = true;
            worker = thread;
        }
        thread.start();
    }

    private void enterForeground() {
        Notification notification = buildProgressNotification(0);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private boolean isCurrentWorker() {
        return worker == Thread.currentThread() && CastMenuLounge.isActive(owner);
    }

    private void runCast(CastMenuLounge.Session owner, Video first, InetAddress host, int port) {
        Thread currentWorker = Thread.currentThread();
        File folder = new File(getCacheDir(), CAST_FOLDER + "/" + UUID.randomUUID());
        ExecutorService preparation = Executors.newSingleThreadExecutor();
        try {
            // Verify the receiver is on the local network before opening a Cast connection.
            CastStreamServer streamServer = new CastStreamServer(host);
            synchronized (lifecycle) {
                if (!isCurrentWorker()) {
                    streamServer.close();
                    return;
                }
                server = streamServer;
            }
            CastConnection castConnection = null;
            Video video = first;
            for (int load = 0; video != null; load++) {
                Video selected = video;
                int maxHeight = Settings.CAST_AD_FREE_QUALITY.get().maxHeight;
                CastCodecs codecs = Settings.CAST_AD_FREE_CODECS.get();
                CastStreams streams;
                try {
                    if (castConnection == null) {
                        // Don't launch the receiver while the first lookup is still in flight.
                        streams = CastStreams.fetch(selected.id(), maxHeight, codecs);
                    } else {
                        streams = prepare(castConnection, preparation,
                                () -> CastStreams.fetch(selected.id(), maxHeight, codecs));
                    }
                } catch (IOException | CastStreams.NoStreamsException ex) {
                    if (nextVideo == null || (castConnection != null && castConnection.isClosed())) {
                        throw ex;
                    }
                    video = takeNextVideo(castConnection);
                    continue;
                }
                if (!isCurrentWorker()) {
                    return;
                }
                if (streams == null || nextVideo != null) {
                    video = takeNextVideo(castConnection);
                    continue;
                }

                if (castConnection == null) {
                    castConnection = new CastConnection(host, port);
                    synchronized (lifecycle) {
                        if (!isCurrentWorker()) {
                            castConnection.close();
                            return;
                        }
                        connection = castConnection;
                    }
                    castConnection.launch();
                    CastMenuLounge.onVolumeChanged(owner, castConnection.getVolumeLevel(), castConnection.isMuted());
                }
                @Nullable CastConnection.Listener listener = loadVideo(owner, castConnection, streamServer, streams,
                        video, "video" + load + "/", folder, preparation, maxHeight, codecs);
                if (listener != null) {
                    castConnection.readUntilClosed(listener);
                }
                video = takeNextVideo(castConnection);
                if (video == null && listener == null && isCurrentWorker()) {
                    Utils.showToastLong(str("rvx_cast_ad_free_failed", deviceName));
                }
            }
        } catch (CastStreams.NoStreamsException ex) {
            if (isCurrentWorker()) {
                Logger.printInfo(() -> "Video cannot be cast: " + ex.getMessage());
                Utils.showToastLong(str("rvx_cast_ad_free_no_streams"));
            }
        } catch (IOException | JSONException ex) {
            if (isCurrentWorker()) {
                Logger.printException(() -> "Cast failed", ex);
                Utils.showToastLong(str("rvx_cast_ad_free_failed", deviceName));
            }
        } catch (InterruptedException ex) {
            currentWorker.interrupt();
        } catch (Exception ex) {
            Logger.printException(() -> "runCast failure", ex);
        } finally {
            synchronized (lifecycle) {
                if (worker == currentWorker) {
                    acceptingVideos = false;
                }
            }
            preparation.execute(() -> {
                CastMediaFile.deleteFiles(folder);
                if (folder.isDirectory() && !folder.delete()) {
                    Logger.printInfo(() -> "Could not remove cast cache directory");
                }
            });
            preparation.shutdown();
            Utils.runOnMainThread(() -> {
                if (worker == currentWorker) {
                    stopCast(true);
                }
            });
        }
    }

    @Nullable
    private static <T> T prepare(CastConnection connection, ExecutorService preparation, Callable<T> operation)
            throws Exception {
        Future<T> pending = preparation.submit(operation);
        try {
            return connection.serviceWhilePreparing(pending) ? pending.get() : null;
        } catch (ExecutionException ex) {
            if (ex.getCause() instanceof Exception failure) {
                throw failure;
            }
            throw ex;
        } finally {
            pending.cancel(true);
        }
    }

    @Nullable
    private Video takeNextVideo(@Nullable CastConnection current) {
        synchronized (lifecycle) {
            if (!isCurrentWorker() || (current != null && current.isClosed())) {
                return null;
            }
            Video replacement = nextVideo;
            nextVideo = null;
            if (current != null) {
                current.resumeReading();
            }
            if (replacement == null) {
                acceptingVideos = false;
            }
            return replacement;
        }
    }

    /**
     * Loads the video and waits until it plays.
     *
     * @param pathPrefix Prefix of the urls of the video.
     * @return The listener of the playing video, or null if the receiver does not play it,
     *         or if another video was asked for in the meantime.
     */
    @Nullable
    private CastConnection.Listener loadVideo(CastMenuLounge.Session owner, CastConnection castConnection,
                                              CastStreamServer streamServer, CastStreams streams, Video video,
                                              String pathPrefix, File folder, ExecutorService preparation,
                                              int maxHeight, CastCodecs codecs) throws Exception {
        if (!isCurrentWorker() || nextVideo != null) {
            return null;
        }
        captionTarget = null;
        streamServer.clear();
        List<CastConnection.TextTrack> textTracks = new ArrayList<>();
        for (int i = 0; i < streams.captions.size(); i++) {
            CastStreams.Captions captions = streams.captions.get(i);
            String path = pathPrefix + CastStreamServer.captionsPath(i);
            streamServer.put(path, CastStreamServer.captions(captions.url(), streams.userAgent));
            textTracks.add(new CastConnection.TextTrack(captionsTrackId(i), streamServer.getUrl(path),
                    captions.languageCode()));
        }

        CastMediaSession session;
        synchronized (lifecycle) {
            if (!isCurrentWorker()) {
                return null;
            }
            if (mediaSession != null) {
                mediaSession.release();
            }
            session = new CastMediaSession(this, streams.title, createControls(owner, castConnection));
            mediaSession = session;
            session.setVolume(castConnection.isMuted() ? 0 : castConnection.getVolumeLevel());
            paused = false;
            lastProgress = -1;
        }
        CastConnection.Listener listener = createListener(owner, castConnection, session, streams.title);
        if (streams.supportsDash(maxHeight, codecs)) {
            for (CastStreams.Stream stream : streams.streams) {
                streamServer.put(pathPrefix + CastStreamServer.streamPath(stream.itag),
                        CastStreamServer.stream(stream, streams.userAgent));
            }
            // DASH representation URLs are relative to the manifest.
            String manifestPath = pathPrefix + CastStreamServer.MANIFEST_PATH;
            byte[] manifest = streams.dashManifest(maxHeight, codecs).getBytes(StandardCharsets.UTF_8);
            streamServer.put(manifestPath, CastStreamServer.bytes(manifest, DASH_CONTENT_TYPE));
            if (loadSource(owner, castConnection, streams, video, textTracks,
                    streamServer.getUrl(manifestPath), DASH_CONTENT_TYPE, listener)) {
                return listener;
            }
        }

        List<CastStreams.Progressive> candidates = streams.progressiveCandidates(maxHeight);
        for (int index = 0; index < candidates.size() && isCurrentWorker() && nextVideo == null; index++) {
            CastStreams.Progressive candidate = candidates.get(index);
            VirtualMp4 fragmented;
            try {
                fragmented = prepare(castConnection, preparation, () -> new VirtualMp4(
                        candidate.video(), candidate.audio(), streams.userAgent, streams.durationSeconds));
            } catch (IOException ex) {
                if (castConnection.isClosed()) {
                    throw ex;
                }
                Logger.printInfo(() -> "Cannot construct fragmented Cast media", ex);
                continue;
            }
            if (fragmented == null || !isCurrentWorker() || nextVideo != null) {
                return null;
            }
            String path = pathPrefix + index + "/" + CastStreamServer.MP4_PATH;
            streamServer.put(path, fragmented);
            if (loadSource(owner, castConnection, streams, video, textTracks,
                    streamServer.getUrl(path), MP4_CONTENT_TYPE, listener)) {
                return listener;
            }
        }

        if (candidates.isEmpty() || !isCurrentWorker() || nextVideo != null) {
            return null;
        }
        CastStreams.Progressive candidate = regularMp4Candidate(candidates);
        Thread controller = Thread.currentThread();
        File file;
        try {
            file = prepare(castConnection, preparation, () ->
                    CastMediaFile.create(streams, candidate.video(), candidate.audio(), folder,
                            fraction -> showProgress(controller, fraction),
                            () -> Thread.currentThread().isInterrupted() || worker != controller || nextVideo != null));
        } catch (CastMediaFile.CancelledException ex) {
            return null;
        }
        if (file == null || !isCurrentWorker() || nextVideo != null) {
            return null;
        }
        String path = pathPrefix + CastStreamServer.FILE_PATH;
        streamServer.put(path, CastStreamServer.file(file, MP4_CONTENT_TYPE));
        return loadSource(owner, castConnection, streams, video, textTracks,
                streamServer.getUrl(path), MP4_CONTENT_TYPE, listener) ? listener : null;
    }

    /**
     * Regular MP4 stays at or under 720p when available, avoiding a second attempt at a high rendition on
     * older displays. If none reaches that cap, keep the lowest available rendition.
     */
    private static CastStreams.Progressive regularMp4Candidate(List<CastStreams.Progressive> candidates) {
        for (CastStreams.Progressive candidate : candidates) {
            if (candidate.video().quality <= REGULAR_MP4_COMPATIBILITY_QUALITY) {
                return candidate;
            }
        }
        return candidates.get(candidates.size() - 1);
    }

    private boolean loadSource(CastMenuLounge.Session owner, CastConnection connection, CastStreams streams,
                               Video video, List<CastConnection.TextTrack> textTracks, String url, String contentType,
                               CastConnection.Listener listener) throws IOException, JSONException {
        if (!isCurrentWorker() || nextVideo != null || connection.isClosed()) {
            return false;
        }
        CaptionSelection selection = owner.captions;
        int trackId = selection == null ? CastConnection.NO_TRACK
                : captionsTrackId(streams.captionsIndex(selection.vssId()));
        CastConnection.Media media = new CastConnection.Media(streams.title, null, thumbnailUrl(video.id()),
                video.startSeconds(), false, textTracks, trackId);
        if (!connection.loadAndWait(url, contentType, media, listener) || !isCurrentWorker()) {
            return false;
        }

        CaptionTarget target = new CaptionTarget(streams, connection.getMediaSessionId(), trackId);
        captionTarget = target;
        applyCaptions(connection, owner, target);
        showPlaybackNotification(streams.title);
        return true;
    }

    private void applyCaptions(CastConnection connection, CastMenuLounge.Session owner, CaptionTarget target)
            throws IOException, JSONException {
        synchronized (target) {
            CaptionSelection selection = owner.captions;
            if (selection == null || selection == target.applied || captionTarget != target
                    || !CastMenuLounge.isActive(owner) || connection != this.connection) {
                return;
            }
            int trackId = captionsTrackId(target.streams.captionsIndex(selection.vssId()));
            if (trackId != target.trackId && !connection.setActiveTextTrack(target.mediaSessionId, trackId)) {
                return;
            }
            target.trackId = trackId;
            target.applied = selection;
            CastMenuLounge.onCaptionsApplied(owner, selection, trackId != CastConnection.NO_TRACK);
        }
    }

    private CastConnection.Listener createListener(CastMenuLounge.Session owner, CastConnection castConnection,
                                                   CastMediaSession session, String title) {
        return new CastConnection.Listener() {
            private boolean started;

            @Override
            public void onMediaStatus(JSONObject status) {
                if (!isCurrentWorker()) {
                    return;
                }
                session.update(status);
                CastMenuLounge.onMediaStatus(owner, status);
                String state = status.optString("playerState");
                if (state.equals("PLAYING") || state.equals("PAUSED")) {
                    started = true;
                }
                if (started && state.equals("IDLE") && status.has("idleReason")) {
                    final String idleReason = status.optString("idleReason");
                    // A session of the Cast menu stays connected, so the app can cast the next video.
                    if (idleReason.equals("FINISHED") && CastMenuLounge.isActive(owner)) {
                        Logger.printDebug(() -> "Video finished, waiting for the next video");
                        started = false;
                        return;
                    }
                    // Finished, stopped from the device, or failed to play.
                    Logger.printDebug(() -> "Cast ended: " + idleReason);
                    castConnection.close();
                    return;
                }
                final boolean nowPaused = state.equals("PAUSED");
                if (started && nowPaused != paused) {
                    paused = nowPaused;
                    showPlaybackNotification(title);
                }
            }

            @Override
            public void onVolumeChanged(double level, boolean muted) {
                if (isCurrentWorker()) {
                    session.setVolume(muted ? 0 : level);
                    CastMenuLounge.onVolumeChanged(owner, level, muted);
                }
            }

            @Override
            public void onLoadFailed() {
                if (isCurrentWorker()) {
                    Utils.showToastLong(str("rvx_cast_ad_free_failed", deviceName));
                }
            }

            @Override
            public void onClosed() {
            }
        };
    }

    private CastMediaSession.Controls createControls(CastMenuLounge.Session session, CastConnection receiver) {
        return new CastMediaSession.Controls() {
            @Override
            public void play() {
                sendCommand(session, receiver, CastConnection::play);
            }

            @Override
            public void pause() {
                sendCommand(session, receiver, CastConnection::pause);
            }

            @Override
            public void seek(double seconds) {
                sendCommand(session, receiver, castConnection -> castConnection.seek(seconds));
            }

            @Override
            public void stop() {
                if (connection == receiver && owner == session) {
                    stopCast(true);
                }
            }

            @Override
            public void setVolume(double level) {
                sendCommand(session, receiver, castConnection -> castConnection.setVolume(level));
            }
        };
    }

    interface Command {
        void send(CastConnection castConnection) throws IOException, JSONException;
    }

    private void sendCommand(@Nullable CastMenuLounge.Session session, @Nullable CastConnection receiver,
                             Command command) {
        if (receiver == null || session != owner || !CastMenuLounge.isActive(session)) {
            return;
        }
        Utils.runOnBackgroundThread(() -> {
            try {
                if (connection == receiver && owner == session && CastMenuLounge.isActive(session)
                        && !receiver.isClosed()) {
                    command.send(receiver);
                }
            } catch (IOException | JSONException ex) {
                Logger.printException(() -> "Could not send cast command", ex);
            }
        });
    }

    private void setPaused(boolean pause) {
        sendCommand(owner, connection, pause ? CastConnection::pause : CastConnection::play);
    }

    /**
     * @param stopReceiverApp If the receiver app is closed, which returns the device to its idle screen.
     */
    private void stopCast(boolean stopReceiverApp) {
        CastMenuLounge.Session stopped = owner;
        closeCast(stopReceiverApp);
        if (stopped != null) {
            CastMenuLounge.onCastEnded(stopped);
        }
        running = false;
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    private void closeCast(boolean stopReceiverApp) {
        mainHandler.removeCallbacks(expireCast);
        CastConnection castConnection;
        CastMediaSession session;
        CastStreamServer mediaServer;
        synchronized (lifecycle) {
            acceptingVideos = false;
            nextVideo = null;
            Thread thread = worker;
            worker = null;
            if (thread != null) {
                thread.interrupt();
            }
            castConnection = connection;
            connection = null;
            session = mediaSession;
            mediaSession = null;
            mediaServer = server;
            server = null;
            captionTarget = null;
            owner = null;
        }
        if (castConnection != null) {
            Utils.runOnBackgroundThread(() -> {
                if (stopReceiverApp && !castConnection.isClosed()) {
                    try {
                        castConnection.stopReceiverApp();
                    } catch (IOException | JSONException ex) {
                        Logger.printInfo(() -> "Could not stop the receiver app", ex);
                    }
                }
                castConnection.close();
            });
        }

        if (session != null) {
            session.release();
        }

        if (mediaServer != null) {
            try {
                mediaServer.close();
            } catch (IOException ex) {
                Logger.printInfo(() -> "Could not close the cast server", ex);
            }
        }

        if (locks != null) {
            locks.release();
            locks = null;
        }
        paused = false;
        lastProgress = -1;
    }

    @Override
    public void onDestroy() {
        instance = null;
        if (running) {
            CastMenuLounge.Session stopped = owner;
            closeCast(true);
            running = false;
            if (stopped != null) {
                CastMenuLounge.onCastEnded(stopped);
            }
        }
        super.onDestroy();
    }

    private static String thumbnailUrl(String videoId) {
        return "https://i.ytimg.com/vi/" + videoId + "/hqdefault.jpg";
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // The app declares the notification permission. Without it the notification is not shown,
    // and the cast still works.
    private void showProgress(Thread controller, float fraction) {
        final int progress = (int) (fraction * PROGRESS_MAX);
        if (controller != worker || progress == lastProgress) {
            return;
        }
        lastProgress = progress;
        notifyFromWorker(controller, () -> buildProgressNotification(progress));
    }

    private Notification buildProgressNotification(int progress) {
        return createBuilder()
                .setContentTitle(str("rvx_cast_ad_free_preparing", deviceName))
                .setProgress(PROGRESS_MAX, progress, progress <= 0)
                .addAction(createAction(ACTION_STOP, str("rvx_cast_ad_free_stop")))
                .build();
    }

    private void showPlaybackNotification(String title) {
        notifyFromWorker(Thread.currentThread(), () -> buildPlaybackNotification(title));
    }

    private Notification buildPlaybackNotification(String title) {
        Notification.Builder builder = createBuilder()
                .setContentTitle(title)
                .setContentText(str("rvx_cast_ad_free_casting", deviceName))
                .addAction(paused
                        ? createAction(ACTION_PLAY, str("rvx_cast_ad_free_play"))
                        : createAction(ACTION_PAUSE, str("rvx_cast_ad_free_pause")))
                .addAction(createAction(ACTION_STOP, str("rvx_cast_ad_free_stop")));
        CastMediaSession session = mediaSession;
        if (session != null) {
            // The system shows the media controls of the session, with a seek bar.
            builder.setStyle(new Notification.MediaStyle()
                    .setMediaSession(session.getToken())
                    .setShowActionsInCompactView(0, 1));
        }
        return builder.build();
    }

    @SuppressLint("NotificationPermission")
    private void notifyFromWorker(Thread source, Supplier<Notification> build) {
        Utils.runOnMainThread(() -> {
            if (worker == source && CastMenuLounge.isActive(owner)) {
                getManager().notify(NOTIFICATION_ID, build.get());
            }
        });
    }

    private Notification.Builder createBuilder() {
        createChannel();
        int icon = getResources().getIdentifier(NOTIFICATION_ICON, "drawable", getPackageName());
        return new Notification.Builder(this, NOTIFICATION_CHANNEL)
                .setSmallIcon(icon != 0 ? icon : android.R.drawable.ic_media_play)
                .setOngoing(true)
                .setOnlyAlertOnce(true);
    }

    private Notification.Action createAction(String action, String title) {
        PendingIntent intent = PendingIntent.getService(this, action.hashCode(),
                new Intent(this, CastAdFreeService.class).setAction(action),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Action.Builder(null, title, intent).build();
    }

    private NotificationManager getManager() {
        return getSystemService(NotificationManager.class);
    }

    private void createChannel() {
        NotificationManager manager = getManager();
        if (manager.getNotificationChannel(NOTIFICATION_CHANNEL) == null) {
            manager.createNotificationChannel(new NotificationChannel(NOTIFICATION_CHANNEL,
                    str("rvx_cast_ad_free_notification_channel"),
                    NotificationManager.IMPORTANCE_LOW));
        }
    }
}
