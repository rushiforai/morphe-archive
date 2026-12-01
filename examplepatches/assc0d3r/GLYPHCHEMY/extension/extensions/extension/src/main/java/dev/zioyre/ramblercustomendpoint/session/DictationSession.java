package dev.zioyre.ramblercustomendpoint.session;

import dev.zioyre.ramblercustomendpoint.EndpointUrl;
import dev.zioyre.ramblercustomendpoint.audio.AudioStreamer;
import dev.zioyre.ramblercustomendpoint.audio.GboardSpeechLevelMeter;
import dev.zioyre.ramblercustomendpoint.audio.PcmSource;
import dev.zioyre.ramblercustomendpoint.audio.SilenceDetector;
import dev.zioyre.ramblercustomendpoint.protocol.ServerEvent;
import dev.zioyre.ramblercustomendpoint.protocol.StartMessageBuilder;
import dev.zioyre.ramblercustomendpoint.ws.WebSocketClient;

import org.json.JSONObject;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLException;

/**
 * One Protocol v1 dictation: connect → {@code start} → {@code ready} → binary PCM →
 * {@code stop}/{@code cancel} → {@code processing} → {@code final}/{@code error}.
 *
 * <p>The microphone starts immediately (frames are buffered until {@code ready}) so the first
 * syllable is never lost while the WebSocket handshake is in flight. All callbacks are delivered
 * in order through the supplied {@link Executor} (Gboard's main thread in production). After a
 * terminal state ({@code FINISHED}, {@code CANCELLED}, {@code FAILED}) no further callbacks fire.</p>
 */
public final class DictationSession implements WebSocketClient.Listener, AudioStreamer.Sink {
    public enum State { CONNECTING, LISTENING, PROCESSING, FINISHED, CANCELLED, FAILED }

    public interface Callbacks {
        void onStateChanged(DictationSession session, State state);

        void onLevel(DictationSession session, int level);

        void onPartial(DictationSession session, String stage, String text);

        void onFinal(DictationSession session, String text, String rawTranscript, String mode);

        void onError(DictationSession session, String code, String message, boolean retryable);
    }

    /** Builds the {@code start} frame on the network thread (may read slow context sources). */
    public interface StartMessageSupplier {
        JSONObject build(String sessionId) throws Exception;
    }

    public static final class Config {
        public EndpointUrl endpoint;
        public String token = "";
        public String sessionId;
        public StartMessageSupplier startMessage;
        public int silenceTimeoutMs;
        public int connectTimeoutMs = 8000;
        public int readyTimeoutMs = 10000;
        public int finalTimeoutMs = 30000;
        public int maxSessionMs = 5 * 60 * 1000;
        public int maxBufferedFrames = 10000 / AudioStreamer.FRAME_MS; // 10 s pre-ready buffer
        public int idlePingIntervalMs = 10000;
    }

    private final Config config;
    private final PcmSource pcmSource;
    private final Callbacks callbacks;
    private final Executor callbackExecutor;
    private final Object lock = new Object();
    private final ArrayDeque<byte[]> pending = new ArrayDeque<>();
    private final SilenceDetector silence;
    private final GboardSpeechLevelMeter uiLevelMeter = new GboardSpeechLevelMeter();
    private final ScheduledExecutorService timer;

    private State state = State.CONNECTING;
    private boolean ready;
    private boolean stopSent;
    private long audioMs;
    private WebSocketClient ws;
    private AudioStreamer audio;
    private ScheduledFuture<?> readyTimeout;
    private ScheduledFuture<?> finalTimeout;
    private String lastPartial = "";

    public DictationSession(Config config, PcmSource pcmSource, Callbacks callbacks,
            Executor callbackExecutor) {
        this.config = config;
        this.pcmSource = pcmSource;
        this.callbacks = callbacks;
        this.callbackExecutor = callbackExecutor;
        this.silence = new SilenceDetector(config.silenceTimeoutMs);
        ScheduledThreadPoolExecutor t = new ScheduledThreadPoolExecutor(1, r -> {
            Thread th = new Thread(r, "rce-session");
            th.setDaemon(true);
            return th;
        });
        t.setRemoveOnCancelPolicy(true);
        t.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
        this.timer = t;
    }

    public String sessionId() {
        return config.sessionId;
    }

    public State state() {
        synchronized (lock) {
            return state;
        }
    }

    public boolean isTerminal() {
        State s = state();
        return s == State.FINISHED || s == State.CANCELLED || s == State.FAILED;
    }

    /** Starts the microphone (synchronously) and the gateway connection (asynchronously). */
    public void start() {
        dispatchState(State.CONNECTING);
        AudioStreamer streamer = new AudioStreamer(pcmSource, this);
        synchronized (lock) {
            audio = streamer;
        }
        try {
            streamer.start();
        } catch (Throwable t) {
            fail("mic_unavailable", "Microphone unavailable: " + messageOf(t), false);
            return;
        }
        synchronized (lock) {
            if (state != State.CONNECTING) {
                return;
            }
            state = State.LISTENING;
        }
        dispatchState(State.LISTENING);
        post(this::connectAndStart);
        schedule(() -> {
            if (state() == State.LISTENING) {
                stop();
            }
        }, config.maxSessionMs);
    }

    private void connectAndStart() {
        if (isTerminal()) {
            return;
        }
        WebSocketClient.Options options = new WebSocketClient.Options();
        options.connectTimeoutMs = config.connectTimeoutMs;
        options.idlePingIntervalMs = config.idlePingIntervalMs;
        if (config.token != null && !config.token.isEmpty()) {
            options.headers.put("Authorization", "Bearer " + config.token);
        }
        WebSocketClient client = new WebSocketClient(config.endpoint, options, this);
        try {
            client.connect();
        } catch (WebSocketClient.HandshakeException e) {
            boolean auth = e.httpStatus == 401 || e.httpStatus == 403;
            fail(auth ? "unauthorized" : "handshake_failed",
                    describeHandshakeError(e),
                    !auth);
            return;
        } catch (Throwable t) {
            fail("connect_failed", describeConnectionError(config.endpoint, t), true);
            return;
        }
        String startJson;
        try {
            startJson = config.startMessage.build(config.sessionId).toString();
        } catch (Throwable t) {
            client.abort("start build failed");
            fail("client_error", "Could not build start message: " + messageOf(t), false);
            return;
        }
        synchronized (lock) {
            if (isTerminalLocked()) {
                // Cancelled while connecting: tell the server and leave.
                if (state == State.CANCELLED) {
                    client.sendText(startJson);
                    sendCancelQuietly(client);
                }
                client.close(WebSocketClient.CLOSE_NORMAL, "cancelled");
                return;
            }
            ws = client;
            client.sendText(startJson);
            readyTimeout = schedule(() -> fail("timeout",
                    "Gateway did not send 'ready' in time", true), config.readyTimeoutMs);
        }
    }

    /** User tapped stop (or silence auto-stop fired). Idempotent; safe to call on the main thread. */
    public void stop() {
        AudioStreamer streamer;
        synchronized (lock) {
            if (state != State.LISTENING && state != State.CONNECTING) {
                return;
            }
            state = State.PROCESSING;
            streamer = audio;
            finalTimeout = schedule(() -> fail("timeout",
                    "Gateway did not return a final transcript in time", true),
                    config.finalTimeoutMs);
        }
        dispatchState(State.PROCESSING);
        final AudioStreamer toStop = streamer;
        post(() -> {
            if (toStop != null) {
                toStop.stop();
            }
            synchronized (lock) {
                if (state != State.PROCESSING) {
                    return;
                }
                if (ready) {
                    flushPendingLocked();
                    sendStopLocked();
                }
                // else: stop is sent right after 'ready' arrives.
            }
        });
    }

    /** Abort without committing anything. Idempotent; safe to call on the main thread. */
    public void cancel() {
        AudioStreamer streamer;
        WebSocketClient client;
        synchronized (lock) {
            if (isTerminalLocked()) {
                return;
            }
            state = State.CANCELLED;
            streamer = audio;
            client = ws;
            pending.clear();
            cancelTimersLocked();
        }
        dispatchState(State.CANCELLED);
        final AudioStreamer toStop = streamer;
        final WebSocketClient toClose = client;
        post(() -> {
            if (toStop != null) {
                toStop.stop();
            }
            if (toClose != null) {
                sendCancelQuietly(toClose);
                toClose.close(WebSocketClient.CLOSE_NORMAL, "cancelled");
            }
            shutdownTimerLater();
        });
    }

    // --- AudioStreamer.Sink -------------------------------------------------------------------

    @Override
    public void onFrame(byte[] frame, int level) {
        boolean autoStop = false;
        synchronized (lock) {
            if (state != State.LISTENING) {
                return;
            }
            audioMs += AudioStreamer.FRAME_MS;
            if (ready && ws != null) {
                ws.sendBinary(frame, 0, frame.length);
            } else {
                pending.addLast(frame);
                while (pending.size() > config.maxBufferedFrames) {
                    pending.removeFirst();
                }
            }
            if (silence.update(level, AudioStreamer.FRAME_MS)) {
                autoStop = true;
            }
        }
        final int lvl = uiLevelMeter.updateFrame(frame, 0, frame.length);
        callbackExecutor.execute(() -> {
            if (!isTerminal()) {
                callbacks.onLevel(this, lvl);
            }
        });
        if (autoStop) {
            post(this::stop);
        }
    }

    @Override
    public void onAudioEnded(Throwable error) {
        if (error != null) {
            if (state() == State.LISTENING) {
                fail("mic_error", "Microphone error: " + messageOf(error), true);
            }
            return;
        }
        if (state() == State.LISTENING) {
            post(this::stop);
        }
    }

    // --- WebSocketClient.Listener -------------------------------------------------------------

    @Override
    public void onText(WebSocketClient client, String text) {
        ServerEvent event = ServerEvent.parse(text);
        if (event.sessionId != null && config.sessionId != null
                && !config.sessionId.equals(event.sessionId)) {
            return; // Stale frame from another session.
        }
        switch (event.type) {
            case READY:
                synchronized (lock) {
                    if (isTerminalLocked() || ready) {
                        return;
                    }
                    ready = true;
                    if (readyTimeout != null) {
                        readyTimeout.cancel(false);
                    }
                    flushPendingLocked();
                    if (state == State.PROCESSING) {
                        sendStopLocked();
                    }
                }
                break;
            case PARTIAL: {
                final String stage = event.stage == null ? "stt" : event.stage;
                final String partialText = event.text == null ? "" : event.text;
                synchronized (lock) {
                    if (isTerminalLocked() || partialText.equals(lastPartial)) {
                        return;
                    }
                    lastPartial = partialText;
                }
                callbackExecutor.execute(() -> {
                    if (!isTerminal()) {
                        callbacks.onPartial(this, stage, partialText);
                    }
                });
                break;
            }
            case PROCESSING: {
                AudioStreamer streamer = null;
                boolean changed = false;
                synchronized (lock) {
                    if (state == State.LISTENING) {
                        // Server-side endpointing: stop capturing, wait for final.
                        state = State.PROCESSING;
                        streamer = audio;
                        changed = true;
                        if (ready) {
                            flushPendingLocked();
                            sendStopLocked();
                        }
                        finalTimeout = schedule(() -> fail("timeout",
                                "Gateway did not return a final transcript in time", true),
                                config.finalTimeoutMs);
                    }
                }
                if (streamer != null) {
                    streamer.stop();
                }
                if (changed) {
                    dispatchState(State.PROCESSING);
                }
                break;
            }
            case FINAL: {
                AudioStreamer streamer;
                synchronized (lock) {
                    if (isTerminalLocked()) {
                        return;
                    }
                    state = State.FINISHED;
                    streamer = audio;
                    cancelTimersLocked();
                }
                if (streamer != null) {
                    streamer.stop();
                }
                final String finalText = event.text == null ? "" : event.text;
                final String raw = event.rawTranscript;
                final String mode = event.mode;
                callbackExecutor.execute(() -> callbacks.onFinal(this, finalText, raw, mode));
                dispatchState(State.FINISHED);
                client.close(WebSocketClient.CLOSE_NORMAL, "done");
                shutdownTimerLater();
                break;
            }
            case ERROR:
                fail(event.errorCode == null ? "server_error" : event.errorCode,
                        event.errorMessage == null ? "Gateway error" : event.errorMessage,
                        event.retryable);
                break;
            default:
                // Forward compatible: ignore unknown frame types.
                break;
        }
    }

    @Override
    public void onBinary(WebSocketClient client, byte[] data) {
        // Protocol v1 servers never send binary frames; ignore.
    }

    @Override
    public void onClosed(WebSocketClient client, int code, String reason) {
        if (!isTerminal()) {
            fail("connection_closed", "Gateway closed the connection (" + code
                    + (reason == null || reason.isEmpty() ? "" : ": " + reason) + ")", true);
        }
    }

    @Override
    public void onFailure(WebSocketClient client, Throwable error) {
        if (!isTerminal()) {
            fail("connection_lost", "Connection lost: " + messageOf(error), true);
        }
    }

    // --- internals ----------------------------------------------------------------------------

    private void fail(String code, String message, boolean retryable) {
        AudioStreamer streamer;
        WebSocketClient client;
        synchronized (lock) {
            if (isTerminalLocked()) {
                return;
            }
            state = State.FAILED;
            streamer = audio;
            client = ws;
            pending.clear();
            cancelTimersLocked();
        }
        final AudioStreamer toStop = streamer;
        final WebSocketClient toClose = client;
        if ("mic_unavailable".equals(code)) {
            callbackExecutor.execute(() -> callbacks.onError(this, code, message, retryable));
            dispatchState(State.FAILED);
            shutdownTimerLater();
            return;
        }
        // Release the microphone and socket on the background thread BEFORE delivering onError so
        // an opt-in fallback to stock Google Rambler never collides with our AudioRecord.
        post(() -> {
            if (toStop != null) {
                toStop.stop();
            }
            if (toClose != null) {
                toClose.close(WebSocketClient.CLOSE_NORMAL, "client error");
            }
            callbackExecutor.execute(() -> callbacks.onError(this, code, message, retryable));
            dispatchState(State.FAILED);
            shutdownTimerLater();
        });
    }

    private void flushPendingLocked() {
        if (ws == null) {
            return;
        }
        while (!pending.isEmpty()) {
            byte[] f = pending.removeFirst();
            ws.sendBinary(f, 0, f.length);
        }
    }

    private void sendStopLocked() {
        if (stopSent || ws == null) {
            return;
        }
        stopSent = true;
        try {
            ws.sendText(StartMessageBuilder.buildStop(config.sessionId));
        } catch (Exception ignored) {
            // JSON building cannot fail for plain strings.
        }
    }

    private void sendCancelQuietly(WebSocketClient client) {
        try {
            client.sendText(StartMessageBuilder.buildCancel(config.sessionId));
        } catch (Exception ignored) {
            // Best effort.
        }
    }

    private void cancelTimersLocked() {
        if (readyTimeout != null) {
            readyTimeout.cancel(false);
        }
        if (finalTimeout != null) {
            finalTimeout.cancel(false);
        }
    }

    private boolean isTerminalLocked() {
        return state == State.FINISHED || state == State.CANCELLED || state == State.FAILED;
    }

    private void dispatchState(State s) {
        callbackExecutor.execute(() -> callbacks.onStateChanged(this, s));
    }

    private void shutdownTimerLater() {
        // Let in-flight timer tasks finish; no new tasks are needed after a terminal state.
        try {
            timer.schedule(timer::shutdown, 50, TimeUnit.MILLISECONDS);
        } catch (RuntimeException ignored) {
            timer.shutdown();
        }
    }

    private ScheduledFuture<?> schedule(Runnable task, long delayMs) {
        try {
            return timer.schedule(task, delayMs, TimeUnit.MILLISECONDS);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private void post(Runnable task) {
        try {
            timer.execute(task);
        } catch (RuntimeException ignored) {
            // Session already terminal and timer shut down.
        }
    }

    /** Milliseconds of audio captured so far. */
    public long audioDurationMs() {
        synchronized (lock) {
            return audioMs;
        }
    }

    private static String describeHandshakeError(WebSocketClient.HandshakeException e) {
        if (e.httpStatus == 401 || e.httpStatus == 403) {
            return "Gateway rejected auth token (HTTP " + e.httpStatus + ")";
        }
        if (e.httpStatus == 404) {
            return "Gateway endpoint not found (HTTP 404) — check URL";
        }
        if (e.httpStatus >= 500) {
            return "Gateway server error (HTTP " + e.httpStatus + ")";
        }
        return messageOf(e);
    }

    /** Formats socket/TLS exceptions into short, actionable messages for the keyboard banner. */
    public static String describeConnectionError(EndpointUrl endpoint, Throwable t) {
        String hostPort = endpoint == null ? "gateway" : endpoint.hostHeader();
        String host = endpoint == null ? "gateway" : endpoint.host;
        String msg = messageOf(t);
        String lower = msg.toLowerCase(Locale.ROOT);
        if (hasCause(t, ConnectException.class)
                || lower.contains("econnrefused")
                || lower.contains("connection refused")) {
            return "Gateway offline (connection refused on " + hostPort + ")";
        }
        if (hasCause(t, SocketTimeoutException.class)
                || lower.contains("timed out")
                || lower.contains("timeout")) {
            return "Gateway timed out (" + hostPort + ") — check Tailscale/network";
        }
        if (hasCause(t, UnknownHostException.class)
                || lower.contains("unable to resolve host")
                || lower.contains("eai_nodata")) {
            return "Cannot resolve host " + host + " — check DNS/network";
        }
        if (hasCause(t, NoRouteToHostException.class)
                || lower.contains("enetunreach")
                || lower.contains("ehostunreach")
                || lower.contains("network is unreachable")
                || lower.contains("no route to host")) {
            return "Network unreachable (" + host + ") — check Wi-Fi/Tailscale";
        }
        if (hasCause(t, SSLException.class)) {
            return "TLS/SSL error (" + host + "): " + msg;
        }
        return "Cannot reach gateway (" + hostPort + "): " + msg;
    }

    private static boolean hasCause(Throwable t, Class<? extends Throwable> type) {
        int depth = 0;
        for (Throwable cur = t; cur != null && depth < 8; cur = cur.getCause(), depth++) {
            if (type.isInstance(cur)) {
                return true;
            }
        }
        return false;
    }

    private static String messageOf(Throwable t) {
        return t == null ? "unknown error"
                : (t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage());
    }
}
