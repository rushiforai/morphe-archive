/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6159
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.os.SystemClock;

import androidx.annotation.GuardedBy;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.cast.CastConnection;
import app.morphe.extension.shared.cast.CastDeviceFinder;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/** A Cast speaker playing a live WAV stream in the Default Media Receiver. */
final class CastSpeaker implements Speaker {
    private static final int MAX_VOLUME = 100;
    private static final Map<String, CastSpeaker> found = new ConcurrentHashMap<>();
    private static final ExecutorService workers = Executors.newCachedThreadPool();
    private static final ExecutorService commands = Executors.newSingleThreadExecutor();
    private static final Status NO_STATUS = new Status("", "", Double.NaN, 0, 0);

    private record Load(String url, @Nullable TrackInfo track, long generation) {
        CastConnection.Media media() {
            String title = track == null ? "" : track.title();
            return new CastConnection.Media(title, track == null ? null : track.artist(),
                    track == null ? null : track.albumArtUrl(), 0, true,
                    Collections.emptyList(), CastConnection.NO_TRACK);
        }
    }

    private record Status(String contentId, String state, double seconds, long timeMillis, int mediaSessionId) {
    }

    private final CastDeviceFinder.CastDevice device;
    @GuardedBy("this")
    @Nullable
    private Load pending;
    @GuardedBy("this")
    @Nullable
    private Load desired;
    @GuardedBy("this")
    private boolean stopApp;
    @GuardedBy("this")
    private boolean running;
    @GuardedBy("this")
    private long generation;
    @GuardedBy("this")
    private long connectionGeneration;
    @Nullable
    private volatile CastConnection connection;
    private volatile Status status = NO_STATUS;
    private volatile boolean takenOver;

    private CastSpeaker(CastDeviceFinder.CastDevice device) {
        this.device = device;
    }

    static void onFound(CastDeviceFinder.CastDevice device) {
        found.compute(endpoint(device), (address, existing) ->
                existing != null && existing.device.equals(device) ? existing : new CastSpeaker(device));
    }

    private static String endpoint(CastDeviceFinder.CastDevice device) {
        String address = device.host().getHostAddress();
        return (address.indexOf(':') >= 0 ? "[" + address + "]" : address) + ":" + device.port();
    }

    static void clearFound() {
        found.clear();
    }

    static List<CastSpeaker> getFound() {
        List<CastSpeaker> speakers = new ArrayList<>(found.values());
        speakers.sort((first, second) -> first.name().compareToIgnoreCase(second.name()));
        return speakers;
    }

    @Override
    public String id() {
        return "cast:" + endpoint(device);
    }

    @Override
    public String name() {
        return device.name();
    }

    @Override
    public String ip() {
        return device.host().getHostAddress();
    }

    @Override
    public String description() {
        return str("rvx_music_casting_cast_device") + " · " + endpoint(device);
    }

    @Override
    public boolean loadsEachTrack() {
        return false;
    }

    @Override
    public synchronized void playStream(String streamUrl, @Nullable TrackInfo track) {
        if (takenOver) {
            return;
        }
        pending = desired = new Load(streamUrl, track, generation);
        interruptReader();
        if (!running) {
            running = true;
            workers.execute(this::run);
        }
    }

    @Override
    public synchronized void stop() {
        retire(true);
    }

    /** Disconnects the sender without stopping media started by another controller. */
    synchronized void disconnect() {
        retire(false);
    }

    @GuardedBy("this")
    private void retire(boolean stopReceiver) {
        if (connectionGeneration == generation) {
            stopApp = stopReceiver && !takenOver;
        }
        generation++;
        pending = desired = null;
        takenOver = false;
        status = NO_STATUS;
        interruptReader();
    }

    @GuardedBy("this")
    private void interruptReader() {
        CastConnection current = connection;
        if (current != null) {
            current.stopReading();
        }
    }

    private void run() {
        while (true) {
            final CastConnection retiring;
            final Load load;
            final boolean stopReceiver;
            synchronized (this) {
                retiring = connectionGeneration == generation ? null : connection;
                if (retiring != null) {
                    // Finish stopping the old playback before sending a new load.
                    connection = null;
                    stopReceiver = stopApp;
                    load = null;
                } else {
                    stopReceiver = false;
                    load = pending;
                    pending = null;
                    if (load == null) {
                        running = false;
                        return;
                    }
                    if (connection != null) {
                        connection.resumeReading();
                    }
                }
            }
            if (retiring != null) {
                if (stopReceiver) {
                    stopPlayback(retiring);
                } else {
                    retiring.close();
                }
            } else {
                play(load);
            }
        }
    }

    private void play(Load load) {
        CastConnection current = connection;
        try {
            if (current == null || current.isClosed()) {
                current = new CastConnection(device.host(), device.port());
                synchronized (this) {
                    if (desired != load) {
                        current.close();
                        return;
                    }
                    connection = current;
                    connectionGeneration = load.generation();
                }
                current.launch();
            }

            SessionListener listener = new SessionListener(load, current);
            synchronized (this) {
                if (desired != load) {
                    return;
                }
                status = NO_STATUS;
            }
            boolean playing = current.loadAndWait(load.url(), "audio/wav", load.media(), listener);
            if (playing) {
                current.readUntilClosed(listener);
            }
            endLoad(load, current, playing && !listener.failed);
        } catch (IOException | JSONException ex) {
            Logger.printInfo(() -> "Could not cast to " + this, ex);
            // Keep a connection marked for explicit stop so the worker can stop the old receiver.
            synchronized (this) {
                if (load.generation() == generation && current != null) {
                    current.close();
                }
            }
            endLoad(load, current, false);
        }
    }

    private void endLoad(Load load, @Nullable CastConnection current, boolean pause) {
        final boolean receiverTakenOver;
        synchronized (this) {
            receiverTakenOver = takenOver;
            if (load.generation() != generation || (!receiverTakenOver && desired != load)) {
                return;
            }
            connection = null;
            status = NO_STATUS;
        }
        boolean restoreAndPause = pause || receiverTakenOver;
        if (current != null) {
            if (!restoreAndPause && !current.isClosed()) {
                stopPlayback(current);
            } else {
                current.close();
            }
        }
        Utils.runOnMainThread(() -> {
            synchronized (this) {
                if (load.generation() != generation || (!receiverTakenOver && desired != load)) {
                    return;
                }
                desired = null;
            }
            if (!restoreAndPause) {
                Utils.showToastLong(str("rvx_music_casting_connection_failed", name()));
            }
            SpeakerManager.onSpeakerLost(this, restoreAndPause);
        });
    }

    static boolean isReplacement(int ownSessionId, int reportedId, String observedContent, String loadUrl) {
        if (ownSessionId <= 0) {
            return false;
        }
        boolean differentContent = !observedContent.isEmpty() && !loadUrl.equals(observedContent);
        if (differentContent && LocalStreamServer.ownsStreamUrl(observedContent)) {
            return false; // A late report for a superseded RVX load.
        }
        return differentContent || (reportedId > 0 && reportedId != ownSessionId);
    }

    boolean wasTakenOver() {
        return takenOver;
    }

    private final class SessionListener implements CastConnection.Listener {
        private final Load load;
        private final CastConnection connection;
        private boolean failed;

        SessionListener(Load load, CastConnection connection) {
            this.load = load;
            this.connection = connection;
        }

        @Override
        public void onMediaStatus(JSONObject message) {
            synchronized (CastSpeaker.this) {
                if (load.generation() != generation || takenOver) {
                    return;
                }
                int previousId = status.mediaSessionId();
                int mediaId = message.optInt("mediaSessionId", previousId);
                JSONObject media = message.optJSONObject("media");
                String observedContent = media == null ? "" : media.optString("contentId", "");
                if (isReplacement(previousId, mediaId, observedContent, load.url())) {
                    takenOver = true;
                    pending = null;
                    connection.stopReading();
                    return;
                }
                if (desired != load) {
                    return;
                }
                String contentId = observedContent.isEmpty() ? status.contentId() : observedContent;
                String state = message.optString("playerState", status.state());
                boolean ownSession = connection.ownsMediaSession(mediaId);
                if (contentId.isEmpty() && ownSession) {
                    contentId = load.url();
                }
                double seconds = message.optDouble("currentTime");
                int identifiedId = ownSession ? mediaId : previousId;
                status = Double.isFinite(seconds)
                        ? new Status(contentId, state, seconds, SystemClock.elapsedRealtime(), identifiedId)
                        : new Status(contentId, state, status.seconds(), status.timeMillis(), identifiedId);
            }
        }

        @Override
        public void onLoadFailed() {
            failed = true;
        }

        @Override
        public void onClosed() {
            // The worker handles reader termination and replacement loads.
        }
    }

    private void stopPlayback(CastConnection current) {
        try {
            current.stopOwnedMedia();
        } catch (IOException | JSONException ex) {
            Logger.printInfo(() -> "Could not stop playback on " + this, ex);
        } finally {
            current.close();
        }
    }

    @Override
    public void setVolume(int volume) {
        double level = Math.max(0, Math.min(MAX_VOLUME, volume)) / (double) MAX_VOLUME;
        sendCommand(current -> {
            if (!Double.isNaN(current.getReportedVolumeLevel())) {
                current.setVolume(level);
            }
        });
    }

    @Nullable
    @Override
    public Integer getVolume() {
        CastConnection current = connection;
        double level = current == null || current.isClosed() ? Double.NaN : current.getReportedVolumeLevel();
        return Double.isNaN(level) ? null : (int) Math.round(level * MAX_VOLUME);
    }

    @Override
    public Source getSource(String streamUrl) {
        if (takenOver) {
            return Source.OTHER;
        }
        String contentId = status.contentId();
        if (contentId.isEmpty()) {
            return Source.NONE;
        }
        return streamUrl.equals(contentId) || LocalStreamServer.ownsStreamUrl(contentId) ? Source.STREAM : Source.OTHER;
    }

    @Override
    public boolean isStopped() {
        return "IDLE".equals(status.state());
    }

    @Nullable
    @Override
    public Double getPlayedSeconds() {
        sendCommand(CastConnection::requestStatus);

        Status current = status;
        if (!Double.isFinite(current.seconds()) || current.seconds() < 0) {
            return null;
        }
        return "PLAYING".equals(current.state())
                ? current.seconds() + (SystemClock.elapsedRealtime() - current.timeMillis()) / 1000.0
                : current.seconds();
    }

    private interface Command {
        void run(CastConnection current) throws IOException, JSONException;
    }

    private synchronized void sendCommand(Command command) {
        CastConnection current = connection;
        if (current == null || connectionGeneration != generation) {
            return;
        }
        commands.execute(() -> {
            if (current == connection) {
                try {
                    command.run(current);
                } catch (IOException | JSONException ex) {
                    Logger.printInfo(() -> "Could not send command to " + this, ex);
                }
            }
        });
    }

    @NonNull
    @Override
    public String toString() {
        return name() + " (" + endpoint(device) + ")";
    }
}
