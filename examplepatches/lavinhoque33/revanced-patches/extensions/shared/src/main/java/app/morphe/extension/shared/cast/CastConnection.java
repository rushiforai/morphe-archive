/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5484
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.shared.cast;

import android.annotation.SuppressLint;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import com.google.protobuf.ByteString;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.Closeable;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.security.GeneralSecurityException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.cast.CastChannel.CastMessage;

/**
 * Sender side of the Cast v2 protocol, used to play media on the Default Media Receiver.
 * <p>
 * The Default Media Receiver is hosted by Google, needs no registration and plays a DASH manifest
 * or a file from a url. Unlike the YouTube receiver, it does not show ads.
 */
public final class CastConnection implements Closeable {

    /**
     * The media to load: the title and image the receiver shows, and the position to start at.
     *
     * @param artist        Artist of a song, which the receiver shows below the title, or null for a video.
     * @param live          If the media is a live stream without an end, which the receiver cannot seek.
     * @param textTracks    Captions the receiver can show.
     * @param activeTrackId ID of the captions to show, or {@link #NO_TRACK}.
     */
    public record Media(String title, @Nullable String artist, @Nullable String imageUrl, double startSeconds,
                        boolean live, List<TextTrack> textTracks, int activeTrackId) {
    }

    /**
     * WebVTT captions.
     */
    public record TextTrack(int id, String url, String language) {
    }

    public static final int NO_TRACK = -1;

    public interface Listener {
        /**
         * Called on the reader thread with each media status.
         */
        void onMediaStatus(JSONObject status);

        /**
         * Called on the reader thread if the receiver could not play the media.
         */
        void onLoadFailed();

        default void onVolumeChanged(double level, boolean muted) {
        }

        /**
         * Called on the reader thread once the receiver app or the connection has closed.
         */
        void onClosed();
    }

    /**
     * Receiver app that plays a media url, available on every Cast device.
     */
    private static final String DEFAULT_MEDIA_RECEIVER_APP_ID = "CC1AD845";

    private static final String NAMESPACE_CONNECTION = "urn:x-cast:com.google.cast.tp.connection";
    private static final String NAMESPACE_HEARTBEAT = "urn:x-cast:com.google.cast.tp.heartbeat";
    private static final String NAMESPACE_RECEIVER = "urn:x-cast:com.google.cast.receiver";
    private static final String NAMESPACE_MEDIA = "urn:x-cast:com.google.cast.media";

    private static final String SENDER_ID = "sender-0";
    private static final String RECEIVER_ID = "receiver-0";
    private static final int PROTOCOL_VERSION_CASTV2_1_0 = 0;
    private static final int PAYLOAD_TYPE_STRING = 0;
    private static final int METADATA_TYPE_GENERIC = 0;
    private static final int METADATA_TYPE_MUSIC_TRACK = 3;

    private static final int CONNECT_TIMEOUT_MILLISECONDS = 10_000;
    /**
     * The receiver closes the connection if it receives no ping for a while.
     */
    private static final int HEARTBEAT_INTERVAL_MILLISECONDS = 5_000;
    /**
     * Time without any message, pongs included, after which the device is taken to be gone.
     */
    private static final int SILENCE_TIMEOUT_MILLISECONDS = 3 * HEARTBEAT_INTERVAL_MILLISECONDS;
    /**
     * How long a read waits for a message, so the reader can stop to load another video.
     */
    private static final int READ_TIMEOUT_MILLISECONDS = 500;
    private static final int LAUNCH_TIMEOUT_MILLISECONDS = 20_000;
    /**
     * Time for the receiver to start playing after a load, including its first buffering.
     */
    private static final int LOAD_TIMEOUT_MILLISECONDS = 45_000;
    private static final int MAX_MESSAGE_BYTES = 64 * 1024;

    private final SSLSocket socket;
    private final InputStream input;
    private final FrameReader frames = new FrameReader();
    private final DataOutputStream output;
    private final boolean audioOnly;
    private final AtomicInteger requestId = new AtomicInteger(1);

    private final ReceiverState receiver = new ReceiverState();
    private final AtomicInteger mediaSessionId = new AtomicInteger();
    private int lastMediaSessionId;
    @Nullable
    private volatile OwnedMedia ownedMedia;
    private volatile boolean closed;
    /**
     * If {@link #readUntilClosed} or {@link #loadAndWait} returns, to load another video.
     */
    private volatile boolean stopReading;
    private long lastPingTime = -HEARTBEAT_INTERVAL_MILLISECONDS;
    private long lastMessageTime = SystemClock.elapsedRealtime();
    /**
     * Request id of the last load. Failures of other requests do not end the cast.
     */
    private int activeLoadRequestId = -1;

    public CastConnection(InetAddress host, int port) throws IOException {
        try {
            // The TLS leaf is provisional until the Cast challenge authenticates it.
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null, new TrustManager[]{new CastHandshakeTrustManager()}, null);
            socket = (SSLSocket) context.getSocketFactory().createSocket();
        } catch (GeneralSecurityException ex) {
            throw new IOException(ex);
        }
        try {
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MILLISECONDS);
            socket.setSoTimeout(CONNECT_TIMEOUT_MILLISECONDS);
            socket.startHandshake();
            socket.setSoTimeout(READ_TIMEOUT_MILLISECONDS);
            input = socket.getInputStream();
            output = new DataOutputStream(socket.getOutputStream());
            audioOnly = authenticateReceiver();
        } catch (GeneralSecurityException ex) {
            close();
            throw new IOException("Cast receiver authentication failed", ex);
        } catch (IOException | RuntimeException ex) {
            close();
            throw ex;
        }
    }

    private boolean authenticateReceiver() throws IOException, GeneralSecurityException {
        Certificate[] chain = socket.getSession().getPeerCertificates();
        if (chain.length == 0 || !(chain[0] instanceof X509Certificate tlsCertificate)) {
            throw new CertificateException("Missing Cast TLS certificate");
        }

        ByteString nonce = CastDeviceAuth.newNonce();
        sendFrame(CastDeviceAuth.challenge(nonce, SENDER_ID, RECEIVER_ID));

        long deadline = SystemClock.elapsedRealtime() + CONNECT_TIMEOUT_MILLISECONDS;
        while (true) {
            CastMessage reply;
            try {
                reply = frames.read(input, deadline);
            } catch (SocketTimeoutException ignored) {
                continue;
            }

            CastDeviceAuth.verifyTlsValidity(tlsCertificate, new Date());
            return CastDeviceAuth.verifyReply(reply, nonce, tlsCertificate.getEncoded(), SENDER_ID, RECEIVER_ID);
        }
    }

    /**
     * Volume from 0 to 1, using full volume as a display fallback before the first report.
     */
    public double getVolumeLevel() {
        double level = getReportedVolumeLevel();
        return Double.isNaN(level) ? 1 : level;
    }

    /** Volume from 0 to 1, or NaN until the receiver actually reports a level. */
    public double getReportedVolumeLevel() {
        return receiver.volumeLevel;
    }

    public boolean isMuted() {
        return receiver.muted;
    }

    @Nullable
    private String transportId() {
        ReceiverApp app = receiver.app;
        return app == null ? null : app.transportId();
    }

    /**
     * Starts the Default Media Receiver and connects to it. Blocks until it runs.
     */
    public void launch() throws IOException, JSONException {
        send(RECEIVER_ID, NAMESPACE_CONNECTION, new JSONObject().put("type", "CONNECT"));
        send(RECEIVER_ID, NAMESPACE_RECEIVER, new JSONObject()
                .put("type", "LAUNCH")
                .put("appId", DEFAULT_MEDIA_RECEIVER_APP_ID)
                .put("requestId", requestId.getAndIncrement()));

        final long deadline = SystemClock.elapsedRealtime() + LAUNCH_TIMEOUT_MILLISECONDS;
        while (transportId() == null) {
            if (SystemClock.elapsedRealtime() > deadline) {
                throw new IOException("Default Media Receiver did not start");
            }
            pingIfDue();
            @Nullable CastMessage message = read();
            if (message == null) {
                continue;
            }
            JSONObject payload = new JSONObject(message.getPayloadUtf8());
            if ("LAUNCH_ERROR".equals(payload.optString("type"))) {
                throw new IOException("Launch failed: " + payload.optString("reason"));
            }
            readApp(payload);
        }
        send(transportId(), NAMESPACE_CONNECTION, new JSONObject().put("type", "CONNECT"));
    }

    /**
     * Loads the media and waits until it plays. Blocks the calling thread.
     *
     * @return If the receiver plays the media, or false if it cannot play it.
     */
    public boolean loadAndWait(String url, String contentType, Media media, Listener listener)
            throws IOException, JSONException {
        if (audioOnly && !contentType.startsWith("audio/")) {
            throw new IOException("Cast receiver is authorized for audio only");
        }

        final int loadRequestId = requestId.getAndIncrement();
        // Media loaded into a running receiver app replaces the media of the previous load.
        final int previousSessionId = lastMediaSessionId;
        mediaSessionId.set(0);
        send(transportId(), NAMESPACE_MEDIA, new JSONObject()
                .put("type", "LOAD")
                .put("requestId", loadRequestId)
                .put("media", new JSONObject()
                        .put("contentId", url)
                        .put("contentType", contentType)
                        .put("streamType", media.live() ? "LIVE" : "BUFFERED")
                        .put("metadata", metadata(media))
                        .put("tracks", textTracks(media.textTracks())))
                .put("activeTrackIds", activeTrackIds(media.activeTrackId()))
                .put("autoplay", true)
                .put("currentTime", media.startSeconds()));

        activeLoadRequestId = loadRequestId;
        final long deadline = SystemClock.elapsedRealtime() + LOAD_TIMEOUT_MILLISECONDS;
        while (SystemClock.elapsedRealtime() < deadline) {
            if (stopReading) {
                // Another video is loaded instead.
                stopReading = false;
                return false;
            }
            pingIfDue();
            @Nullable CastMessage message = read();
            if (message == null) {
                continue;
            }
            JSONObject payload = new JSONObject(message.getPayloadUtf8());
            switch (payload.optString("type")) {
                case "MEDIA_STATUS" -> {
                    JSONArray statuses = payload.optJSONArray("status");
                    if (statuses == null || statuses.length() == 0) {
                        continue;
                    }
                    JSONObject status = statuses.getJSONObject(0);
                    if (!isLoadMediaStatus(payload, status, loadRequestId, previousSessionId)) {
                        continue;
                    }
                    updateMediaSessionId(status);
                    if (message.getSourceId().equals(transportId())) {
                        if (belongsToLoad(payload, status, loadRequestId, url)) {
                            ownedMedia = new OwnedMedia(status.optInt("mediaSessionId"), url);
                        } else {
                            observeOwnership(status);
                        }
                    }
                    listener.onMediaStatus(status);
                    String state = status.optString("playerState");
                    if (state.equals("PLAYING") || state.equals("PAUSED")) {
                        return true;
                    }
                    if (state.equals("IDLE") && "ERROR".equals(status.optString("idleReason"))) {
                        return false;
                    }
                }
                case "LOAD_FAILED", "LOAD_CANCELLED", "INVALID_REQUEST" -> {
                    if (payload.optInt("requestId") == loadRequestId) {
                        Logger.printInfo(() -> "Receiver did not load the media: " + payload.optString("type"));
                        return false;
                    }
                }
                case "RECEIVER_STATUS" -> {
                    if (!readApp(payload)) {
                        close();
                        throw new IOException("Receiver app closed");
                    }
                    listener.onVolumeChanged(getVolumeLevel(), isMuted());
                }
                case "CLOSE" -> {
                    if (message.getSourceId().equals(transportId())) {
                        close();
                        throw new IOException("Receiver app closed");
                    }
                }
            }
        }
        Logger.printInfo(() -> "Receiver did not start playing in time");
        return false;
    }

    static boolean isLoadMediaStatus(JSONObject response, JSONObject status, int requestId, int previousSessionId) {
        int responseId = response.optInt("requestId");
        int sessionId = status.optInt("mediaSessionId");
        return (responseId == 0 || responseId == requestId) && sessionId > 0 && sessionId != previousSessionId;
    }

    static boolean belongsToLoad(JSONObject response, JSONObject status, int requestId, String url) {
        String contentId = contentId(status);
        return contentId.isEmpty() ? response.optInt("requestId") == requestId : url.equals(contentId);
    }

    private static String contentId(JSONObject status) {
        JSONObject media = status.optJSONObject("media");
        return media == null ? "" : media.optString("contentId", "");
    }

    private record OwnedMedia(int sessionId, String url) {
    }

    private void observeOwnership(JSONObject status) {
        OwnedMedia owned = ownedMedia;
        if (owned != null) {
            int reportedId = status.optInt("mediaSessionId");
            String contentId = contentId(status);
            if ((reportedId > 0 && reportedId != owned.sessionId())
                    || (!contentId.isEmpty() && !owned.url().equals(contentId))) {
                ownedMedia = null;
            }
        }
    }

    /**
     * Shows the captions, or no captions for {@link #NO_TRACK}.
     */
    public void setActiveTextTrack(int trackId) throws IOException, JSONException {
        setActiveTextTrack(mediaSessionId.get(), trackId);
    }

    public boolean setActiveTextTrack(int expectedMediaSessionId, int trackId) throws IOException, JSONException {
        if (transportId() == null || expectedMediaSessionId == 0 || mediaSessionId.get() != expectedMediaSessionId) {
            return false;
        }
        send(transportId(), NAMESPACE_MEDIA, new JSONObject()
                .put("type", "EDIT_TRACKS_INFO")
                .put("mediaSessionId", expectedMediaSessionId)
                .put("requestId", requestId.getAndIncrement())
                .put("activeTrackIds", activeTrackIds(trackId)));
        return true;
    }

    public int getMediaSessionId() {
        return mediaSessionId.get();
    }

    /**
     * Pumps Cast control messages on the same reader used by {@link #loadAndWait} while a separate worker
     * prepares media. Returns false when the prepared media has been superseded.
     */
    public boolean serviceWhilePreparing(Future<?> preparation) throws IOException, JSONException {
        try {
            while (!stopReading && !preparation.isDone()) {
                pingIfDue();
                CastMessage message = read();
                if (message == null) {
                    continue;
                }
                JSONObject payload = new JSONObject(message.getPayloadUtf8());
                String type = payload.optString("type");
                if ((type.equals("RECEIVER_STATUS") && !readApp(payload))
                        || (type.equals("CLOSE") && message.getSourceId().equals(transportId()))) {
                    throw new IOException("Receiver app closed during Cast media preparation");
                }
            }
            return !stopReading;
        } catch (IOException | JSONException ex) {
            if (!Thread.currentThread().isInterrupted()) {
                close();
            }
            throw ex;
        }
    }

    private static JSONObject metadata(Media media) throws JSONException {
        JSONObject metadata = new JSONObject().put("title", media.title());
        if (media.artist() == null) {
            metadata.put("metadataType", METADATA_TYPE_GENERIC);
        } else {
            metadata.put("metadataType", METADATA_TYPE_MUSIC_TRACK).put("artist", media.artist());
        }
        if (media.imageUrl() != null) {
            metadata.put("images", new JSONArray().put(new JSONObject().put("url", media.imageUrl())));
        }
        return metadata;
    }

    private static JSONArray textTracks(List<TextTrack> tracks) throws JSONException {
        JSONArray array = new JSONArray();
        for (TextTrack track : tracks) {
            array.put(new JSONObject()
                    .put("trackId", track.id())
                    .put("type", "TEXT")
                    .put("subtype", "SUBTITLES")
                    .put("trackContentId", track.url())
                    .put("trackContentType", "text/vtt")
                    .put("language", track.language()));
        }
        return array;
    }

    private static JSONArray activeTrackIds(int trackId) {
        JSONArray array = new JSONArray();
        if (trackId != NO_TRACK) {
            array.put(trackId);
        }
        return array;
    }

    /**
     * Makes {@link #readUntilClosed} or {@link #loadAndWait} return, such as to load another video into the
     * receiver app.
     */
    public void stopReading() {
        stopReading = true;
    }

    /**
     * Clears a stop request after the reader has moved on to the replacement media.
     */
    public void resumeReading() {
        stopReading = false;
    }

    public boolean isClosed() {
        return closed;
    }

    public void play() throws IOException, JSONException {
        sendMediaCommand("PLAY", null);
    }

    public void pause() throws IOException, JSONException {
        sendMediaCommand("PAUSE", null);
    }

    public void seek(double seconds) throws IOException, JSONException {
        sendMediaCommand("SEEK", seconds);
    }

    /**
     * Asks for the media status, which {@link #readUntilClosed} passes to its listener.
     */
    public void requestStatus() throws IOException, JSONException {
        String transport = transportId();
        if (transport == null) {
            return;
        }
        // Without a media session id, which changes with each load.
        send(transport, NAMESPACE_MEDIA, new JSONObject()
                .put("type", "GET_STATUS")
                .put("requestId", requestId.getAndIncrement()));
    }

    /**
     * Sets the volume of the device, from 0 to 1.
     */
    public void setVolume(double level) throws IOException, JSONException {
        setReceiverVolume(new JSONObject().put("level", level));
    }

    public void setMuted(boolean muted) throws IOException, JSONException {
        setReceiverVolume(new JSONObject().put("muted", muted));
    }

    private void setReceiverVolume(JSONObject volume) throws IOException, JSONException {
        send(RECEIVER_ID, NAMESPACE_RECEIVER, new JSONObject()
                .put("type", "SET_VOLUME")
                .put("volume", volume)
                .put("requestId", requestId.getAndIncrement()));
    }

    /**
     * Closes the receiver app, which returns the device to its idle screen.
     */
    public void stopReceiverApp() throws IOException, JSONException {
        ReceiverApp app = receiver.app;
        if (app != null && !closed) {
            send(RECEIVER_ID, NAMESPACE_RECEIVER, new JSONObject()
                    .put("type", "STOP")
                    .put("sessionId", app.sessionId())
                    .put("requestId", requestId.getAndIncrement()));
        }
    }

    /** Whether the given media session was identified as the result of this sender's load. */
    public boolean ownsMediaSession(int sessionId) {
        OwnedMedia owned = ownedMedia;
        return owned != null && owned.sessionId() == sessionId;
    }

    /** Stops only media loaded by this sender, even if another sender is using the same receiver app. */
    public void stopOwnedMedia() throws IOException, JSONException {
        String transport = transportId();
        OwnedMedia owned = ownedMedia;
        if (transport != null && owned != null && !closed) {
            send(transport, NAMESPACE_MEDIA, new JSONObject()
                    .put("type", "STOP")
                    .put("mediaSessionId", owned.sessionId())
                    .put("requestId", requestId.getAndIncrement()));
        }
    }

    /**
     * Reads messages until the receiver app or the connection closes, or until {@link #stopReading}.
     * Blocks the calling thread.
     */
    public void readUntilClosed(Listener listener) {
        try {
            while (!closed) {
                if (stopReading) {
                    stopReading = false;
                    return;
                }
                pingIfDue();
                @Nullable CastMessage message = read();
                if (message == null) {
                    continue;
                }
                JSONObject payload = new JSONObject(message.getPayloadUtf8());
                String type = payload.optString("type");
                switch (type) {
                    case "MEDIA_STATUS" -> {
                        JSONArray statuses = payload.optJSONArray("status");
                        if (statuses != null && statuses.length() > 0) {
                            JSONObject status = statuses.getJSONObject(0);
                            updateMediaSessionId(status);
                            if (message.getSourceId().equals(transportId())) {
                                observeOwnership(status);
                            }
                            listener.onMediaStatus(status);
                        }
                    }
                    case "RECEIVER_STATUS" -> {
                        // Another sender or the remote of the device can close the receiver app.
                        if (!readApp(payload)) {
                            close();
                            return;
                        }
                        listener.onVolumeChanged(getVolumeLevel(), isMuted());
                    }
                    case "LOAD_FAILED", "LOAD_CANCELLED", "INVALID_REQUEST" -> {
                        // A failed command, such as a seek, or a late answer to an earlier load, does not end the cast.
                        if (payload.optInt("requestId", -1) != activeLoadRequestId) {
                            Logger.printInfo(() -> "Receiver did not do a command: " + type);
                            continue;
                        }
                        Logger.printInfo(() -> "Receiver did not play the media: " + type);
                        listener.onLoadFailed();
                        return;
                    }
                    case "CLOSE" -> {
                        if (message.getSourceId().equals(transportId())) {
                            close();
                            return;
                        }
                    }
                }
            }
        } catch (IOException | JSONException ex) {
            if (!closed && !Thread.currentThread().isInterrupted()) {
                Logger.printInfo(() -> "Cast connection ended", ex);
                close();
            }
        } finally {
            listener.onClosed();
        }
    }

    /**
     * @return If the Default Media Receiver is running.
     */
    private boolean readApp(JSONObject receiverStatus) throws JSONException {
        if (!"RECEIVER_STATUS".equals(receiverStatus.optString("type"))) {
            return true;
        }
        return receiver.update(receiverStatus.getJSONObject("status"));
    }

    private record ReceiverApp(String transportId, String sessionId) {
    }

    static final class ReceiverState {
        @Nullable
        private volatile ReceiverApp app;
        volatile double volumeLevel = Double.NaN;
        volatile boolean muted;

        boolean update(JSONObject status) {
            JSONObject volume = status.optJSONObject("volume");
            if (volume != null) {
                double level = volume.optDouble("level", Double.NaN);
                if (level >= 0 && level <= 1) {
                    volumeLevel = level;
                }
                muted = volume.optBoolean("muted", muted);
            }

            JSONArray apps = status.optJSONArray("applications");
            if (apps == null) {
                // A partial receiver status can report volume without describing the running app.
                return true;
            }
            for (int index = 0; index < apps.length(); index++) {
                JSONObject candidate = apps.optJSONObject(index);
                if (candidate != null && DEFAULT_MEDIA_RECEIVER_APP_ID.equals(candidate.optString("appId"))) {
                    String transport = candidate.optString("transportId", "");
                    String session = candidate.optString("sessionId", "");
                    if (transport.isEmpty() || session.isEmpty()) {
                        continue;
                    }
                    if (app == null) {
                        app = new ReceiverApp(transport, session);
                        return true;
                    }
                    if (app.transportId().equals(transport) && app.sessionId().equals(session)) {
                        return true;
                    }
                }
            }
            // Never replace our endpoint with another sender's Default Media Receiver.
            return app == null;
        }
    }

    private void sendMediaCommand(String type, @Nullable Double currentTime) throws IOException, JSONException {
        final int sessionId = mediaSessionId.get();
        String transport = transportId();
        if (transport == null || sessionId == 0) {
            return;
        }
        JSONObject command = new JSONObject()
                .put("type", type)
                .put("mediaSessionId", sessionId)
                .put("requestId", requestId.getAndIncrement());
        if (currentTime != null) {
            command.put("currentTime", currentTime);
        }
        send(transport, NAMESPACE_MEDIA, command);
    }

    private void updateMediaSessionId(JSONObject status) {
        int reported = status.optInt("mediaSessionId");
        if (reported > 0) {
            lastMediaSessionId = reported;
            mediaSessionId.set(reported);
        }
    }

    private void pingIfDue() throws IOException, JSONException {
        if (closed || Thread.currentThread().isInterrupted()) {
            throw new InterruptedIOException("Cast stopped");
        }
        final long now = SystemClock.elapsedRealtime();
        if (now - lastPingTime >= HEARTBEAT_INTERVAL_MILLISECONDS) {
            if (now - lastPingTime > SILENCE_TIMEOUT_MILLISECONDS) {
                // Nothing was read for a while, such as during the download of a video, so the silence
                // is counted from this ping.
                lastMessageTime = now;
            }
            lastPingTime = now;
            send(RECEIVER_ID, NAMESPACE_HEARTBEAT, new JSONObject().put("type", "PING"));
        }
    }

    private void send(@Nullable String destinationId, String namespace, JSONObject payload) throws IOException {
        if (destinationId == null) {
            throw new IOException("Not connected to the receiver app");
        }
        sendFrame(CastMessage.newBuilder()
                .setProtocolVersion(PROTOCOL_VERSION_CASTV2_1_0)
                .setSourceId(SENDER_ID)
                .setDestinationId(destinationId)
                .setNamespace(namespace)
                .setPayloadType(PAYLOAD_TYPE_STRING)
                .setPayloadUtf8(payload.toString())
                .build());
    }

    private void sendFrame(CastMessage message) throws IOException {
        byte[] bytes = message.toByteArray();
        synchronized (output) {
            output.writeInt(bytes.length);
            output.write(bytes);
            output.flush();
        }
    }

    /**
     * @return The next control message, or null on a read timeout, heartbeat or unsupported payload type.
     */
    @Nullable
    private CastMessage read() throws IOException, JSONException {
        final CastMessage message;
        try {
            message = frames.read(input);
        } catch (SocketTimeoutException ex) {
            if (SystemClock.elapsedRealtime() - lastMessageTime > SILENCE_TIMEOUT_MILLISECONDS) {
                close();
                throw new IOException("Cast device stopped answering", ex);
            }
            return null;
        }
        lastMessageTime = SystemClock.elapsedRealtime();
        if (!message.hasPayloadType() || message.getPayloadType() != PAYLOAD_TYPE_STRING
                || !message.hasPayloadUtf8()) {
            return null;
        }
        if (!NAMESPACE_HEARTBEAT.equals(message.getNamespace())) {
            return message;
        }
        if ("PING".equals(new JSONObject(message.getPayloadUtf8()).optString("type"))) {
            send(message.getSourceId(), NAMESPACE_HEARTBEAT, new JSONObject().put("type", "PONG"));
        }
        return null;
    }

    /**
     * The socket times out periodically so a pending video can replace the current one. Preserve partially read
     * headers and bodies across those timeouts instead of misreading the remainder as the next frame.
     */
    static final class FrameReader {
        private int length;
        private int headerBytes;
        private int bodyBytes;
        @Nullable
        private byte[] body;

        CastMessage read(InputStream input) throws IOException {
            return read(input, Long.MAX_VALUE);
        }

        CastMessage read(InputStream input, long deadline) throws IOException {
            while (headerBytes < Integer.BYTES) {
                checkDeadline(deadline);
                int next = input.read();
                if (next < 0) {
                    throw new EOFException("Cast frame header ended");
                }
                length = (length << Byte.SIZE) | next;
                headerBytes++;
            }
            if (body == null) {
                if (length <= 0 || length > MAX_MESSAGE_BYTES) {
                    throw new IOException("Invalid Cast message length: " + length);
                }
                body = new byte[length];
            }
            while (bodyBytes < length) {
                checkDeadline(deadline);
                int count = input.read(body, bodyBytes, length - bodyBytes);
                if (count < 0) {
                    throw new EOFException("Cast frame body ended");
                }
                bodyBytes += count;
            }

            checkDeadline(deadline);
            CastMessage frame = CastMessage.parseFrom(body);
            length = headerBytes = bodyBytes = 0;
            body = null;
            return frame;
        }

        private static void checkDeadline(long deadline) throws IOException {
            if (deadline != Long.MAX_VALUE && SystemClock.elapsedRealtime() >= deadline) {
                throw new IOException("Cast receiver did not answer the authentication challenge in time");
            }
        }
    }

    @Override
    public void close() {
        closed = true;
        try {
            socket.close();
        } catch (IOException ex) {
            Logger.printInfo(() -> "Could not close Cast connection", ex);
        }
    }

    @SuppressLint("CustomX509TrustManager")
    private static final class CastHandshakeTrustManager implements X509TrustManager {
        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            throw new CertificateException("Client authentication is not supported");
        }

        @SuppressLint("TrustAllX509TrustManager")
        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            // Only allow the TLS handshake to proceed; authenticateReceiver() must verify this leaf.
            if (chain == null || chain.length == 0) {
                throw new CertificateException("Server certificate chain is empty");
            }
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
}
