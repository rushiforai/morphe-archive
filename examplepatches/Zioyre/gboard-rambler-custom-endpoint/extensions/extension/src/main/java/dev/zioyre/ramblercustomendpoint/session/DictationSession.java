package dev.zioyre.ramblercustomendpoint.session;

import android.util.Log;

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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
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
 * <p>The microphone starts immediately and every captured frame is kept in memory for the whole
 * dictation (bounded by {@link Config#maxSessionMs}), so the first syllable is never lost while the
 * WebSocket handshake is in flight, and a failed attempt can be retried without the user repeating
 * themselves.</p>
 *
 * <p><b>Retries.</b> When an attempt fails with a retryable failure (final / ready timeout,
 * connection lost or closed, connect failure, a retryable fatal server error) after audio was
 * captured, a new attempt is started after {@link Config#retryDelaysMs} (1 s, 2 s, 4 s): a new
 * WebSocket with a new {@code session_id} and the same start payload, the buffered audio replayed as
 * fast as the socket allows in 80 ms frames, then {@code stop} (or live streaming continues while
 * the user is still dictating). The visible state does not change during retries.</p>
 *
 * <p><b>Server errors.</b> The gateway also sends non-fatal {@code error} frames and closes the
 * socket after fatal ones. An error frame ends the attempt only when its code is in
 * {@link #FATAL_SERVER_CODES} or the socket closes after it; otherwise it is logged and ignored.</p>
 *
 * <p>All callbacks are delivered in order through the supplied {@link Executor} (Gboard's main
 * thread in production). After a terminal state ({@code FINISHED}, {@code CANCELLED},
 * {@code FAILED}) no further callbacks fire.</p>
 */
public final class DictationSession implements AudioStreamer.Sink {
    public enum State { CONNECTING, LISTENING, PROCESSING, FINISHED, CANCELLED, FAILED }

    static final String TAG = "RamblerCustomEndpoint";

    /** Error codes after which the gateway always ends the session (it also closes the socket). */
    public static final Set<String> FATAL_SERVER_CODES = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList("unauthorized", "unsupported_protocol_version", "unsupported_audio",
                    "audio_too_long", "backend_error", "internal_error", "timeout",
                    "edit_failed")));

    /** Failure codes that are never retried, whatever the server's {@code retryable} says. */
    public static final Set<String> NON_RETRYABLE_CODES = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList("unauthorized", "unsupported_protocol_version", "unsupported_audio",
                    "audio_too_long", "edit_failed", "client_error", "mic_unavailable",
                    "mic_error")));

    public interface Callbacks {
        void onStateChanged(DictationSession session, State state);

        void onLevel(DictationSession session, int level);

        void onPartial(DictationSession session, String stage, String text);

        void onFinal(DictationSession session, String text, String rawTranscript, String mode);

        void onError(DictationSession session, String code, String message, boolean retryable);

        /** A failed attempt is being retried ({@code attempt} is 1-based). The UI state is unchanged. */
        default void onRetry(DictationSession session, int attempt, int maxAttempts, String code,
                String message) {
        }
    }

    /** Builds the {@code start} frame on the network thread (may read slow context sources). */
    public interface StartMessageSupplier {
        JSONObject build(String sessionId) throws Exception;
    }

    public static final class Config {
        public EndpointUrl endpoint;
        public String token = "";
        /** Session id of the first attempt (each retry uses a fresh UUID). */
        public String sessionId;
        public StartMessageSupplier startMessage;
        public int silenceTimeoutMs;
        public int connectTimeoutMs = 8000;
        public int readyTimeoutMs = 10000;
        /** Base final timeout; the effective one is {@link #finalTimeoutFor}. */
        public int finalTimeoutMs = 30000;
        /** Upper bound of the length-scaled final timeout. */
        public int finalTimeoutMaxMs = 180000;
        public int maxSessionMs = 5 * 60 * 1000;
        public int idlePingIntervalMs = 10000;
        /** Back-off before each retry; its length is the number of retries. */
        public long[] retryDelaysMs = {1000, 2000, 4000};
        /**
         * Opt-in Google fallback: a failure before the gateway was ever {@code ready}, while the user
         * has not stopped yet, is reported at once (no retries) so the caller can hand off.
         */
        public boolean failFastBeforeReady;
    }

    /** Final timeout scaled with the dictation length: base + ½ × audio, capped. */
    public static long finalTimeoutFor(long baseMs, long maxMs, long audioMs) {
        long scaled = baseMs + Math.max(0L, audioMs) / 2L;
        return Math.max(baseMs, Math.min(Math.max(baseMs, maxMs), scaled));
    }

    /** One WebSocket connection (initial attempt or a retry). */
    private final class Attempt implements WebSocketClient.Listener {
        final int number;
        final String sessionId;
        WebSocketClient client;
        boolean connected;
        boolean ready;
        boolean caughtUp;
        boolean stopSent;
        int sentFrames;
        ScheduledFuture<?> readyTimeout;
        ServerEvent pendingServerError;

        Attempt(int number, String sessionId) {
            this.number = number;
            this.sessionId = sessionId;
        }

        @Override
        public void onText(WebSocketClient ws, String text) {
            handleText(this, text);
        }

        @Override
        public void onBinary(WebSocketClient ws, byte[] data) {
            // Protocol v1 servers never send binary frames; ignore.
        }

        @Override
        public void onClosed(WebSocketClient ws, int code, String reason) {
            handleClosed(this, "connection_closed", "Gateway closed the connection (" + code
                    + (reason == null || reason.isEmpty() ? "" : ": " + reason) + ")");
        }

        @Override
        public void onFailure(WebSocketClient ws, Throwable error) {
            handleClosed(this, "connection_lost", "Connection lost: " + messageOf(error));
        }
    }

    private final Config config;
    private final PcmSource pcmSource;
    private final Callbacks callbacks;
    private final Executor callbackExecutor;
    private final Object lock = new Object();
    private final List<byte[]> captured = new ArrayList<>();
    private final int maxCapturedFrames;
    private final SilenceDetector silence;
    private final GboardSpeechLevelMeter uiLevelMeter = new GboardSpeechLevelMeter();
    private final ScheduledExecutorService timer;

    private State state = State.CONNECTING;
    private long audioMs;
    private AudioStreamer audio;
    private Attempt current;
    private int retriesUsed;
    private boolean everReady;
    private boolean stopRequested;
    private ScheduledFuture<?> finalTimeout;
    private long armedFinalTimeoutMs;
    private String lastPartial = "";
    private String lastSttPartial = "";
    private String lastLlmPartial = "";

    public DictationSession(Config config, PcmSource pcmSource, Callbacks callbacks,
            Executor callbackExecutor) {
        this.config = config;
        this.pcmSource = pcmSource;
        this.callbacks = callbacks;
        this.callbackExecutor = callbackExecutor;
        this.silence = new SilenceDetector(config.silenceTimeoutMs);
        this.maxCapturedFrames = Math.max(1, config.maxSessionMs / AudioStreamer.FRAME_MS) + 32;
        ScheduledThreadPoolExecutor t = new ScheduledThreadPoolExecutor(1, r -> {
            Thread th = new Thread(r, "rce-session");
            th.setDaemon(true);
            return th;
        });
        t.setRemoveOnCancelPolicy(true);
        t.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
        this.timer = t;
    }

    /** {@code session_id} of the current attempt. */
    public String sessionId() {
        synchronized (lock) {
            return current != null ? current.sessionId : config.sessionId;
        }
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

    /** Number of retries started so far (0 = only the initial attempt). */
    public int retriesUsed() {
        synchronized (lock) {
            return retriesUsed;
        }
    }

    /** Number of 80 ms frames buffered for replay. */
    public int capturedFrameCount() {
        synchronized (lock) {
            return captured.size();
        }
    }

    /** The final timeout most recently armed, in ms (0 if none yet). */
    public long armedFinalTimeoutMs() {
        synchronized (lock) {
            return armedFinalTimeoutMs;
        }
    }

    /**
     * True when the dictation failed before it really started: the gateway was never {@code ready},
     * the user had not stopped yet and no retry ran. Only then may an opt-in fallback to Google
     * Rambler start a fresh Google session.
     */
    public boolean failedBeforeDictation() {
        synchronized (lock) {
            return !everReady && !stopRequested && retriesUsed == 0;
        }
    }

    /** Best text seen so far: the latest LLM / Voxtral partial, else the latest STT partial. */
    public String bestPartialText() {
        synchronized (lock) {
            return !lastLlmPartial.trim().isEmpty() ? lastLlmPartial : lastSttPartial;
        }
    }

    /** Starts the microphone (synchronously) and the gateway connection (asynchronously). */
    public void start() {
        dispatchState(State.CONNECTING);
        AudioStreamer streamer = new AudioStreamer(pcmSource, this);
        final Attempt first;
        synchronized (lock) {
            audio = streamer;
            first = new Attempt(0, config.sessionId != null ? config.sessionId
                    : UUID.randomUUID().toString());
            current = first;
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
        post(() -> connectAndStart(first));
        schedule(() -> {
            if (state() == State.LISTENING) {
                stop();
            }
        }, config.maxSessionMs);
    }

    private void connectAndStart(Attempt a) {
        synchronized (lock) {
            if (isTerminalLocked() || current != a) {
                return;
            }
        }
        WebSocketClient.Options options = new WebSocketClient.Options();
        options.connectTimeoutMs = config.connectTimeoutMs;
        options.idlePingIntervalMs = config.idlePingIntervalMs;
        if (config.token != null && !config.token.isEmpty()) {
            options.headers.put("Authorization", "Bearer " + config.token);
        }
        WebSocketClient client = new WebSocketClient(config.endpoint, options, a);
        synchronized (lock) {
            a.client = client;
        }
        try {
            client.connect();
        } catch (WebSocketClient.HandshakeException e) {
            boolean auth = e.httpStatus == 401 || e.httpStatus == 403;
            boolean notFound = e.httpStatus == 404;
            attemptFailed(a, auth ? "unauthorized" : "handshake_failed",
                    describeHandshakeError(e), !auth && !notFound);
            return;
        } catch (Throwable t) {
            attemptFailed(a, "connect_failed", describeConnectionError(config.endpoint, t), true);
            return;
        }
        String startJson;
        try {
            startJson = config.startMessage.build(a.sessionId).toString();
        } catch (Throwable t) {
            attemptFailed(a, "client_error", "Could not build start message: " + messageOf(t), false);
            client.abort("start build failed");
            return;
        }
        synchronized (lock) {
            if (isTerminalLocked() || current != a) {
                // Cancelled (or superseded) while connecting: tell the server and leave.
                if (state == State.CANCELLED) {
                    client.sendText(startJson);
                    sendCancelQuietly(client, a.sessionId);
                }
                client.close(WebSocketClient.CLOSE_NORMAL, "cancelled");
                return;
            }
            a.connected = true;
            client.sendText(startJson);
            a.readyTimeout = schedule(() -> attemptFailed(a, "timeout",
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
            stopRequested = true;
            streamer = audio;
            armFinalTimeoutLocked();
        }
        dispatchState(State.PROCESSING);
        final AudioStreamer toStop = streamer;
        post(() -> {
            if (toStop != null) {
                toStop.stop();
            }
            synchronized (lock) {
                if (state != State.PROCESSING || current == null) {
                    return;
                }
                maybeSendStopLocked(current);
                // else: stop is sent once 'ready' arrived and the buffered audio is replayed.
            }
        });
    }

    /** Abort without committing anything. Idempotent; safe to call on the main thread. */
    public void cancel() {
        AudioStreamer streamer;
        WebSocketClient client;
        String sid;
        synchronized (lock) {
            if (isTerminalLocked()) {
                return;
            }
            state = State.CANCELLED;
            streamer = audio;
            client = current == null ? null : current.client;
            sid = current == null ? config.sessionId : current.sessionId;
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
                sendCancelQuietly(toClose, sid);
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
            if (captured.size() >= maxCapturedFrames) {
                autoStop = true; // Replay buffer full (max session length): finish here.
            } else {
                audioMs += AudioStreamer.FRAME_MS;
                captured.add(frame);
                Attempt a = current;
                if (a != null && a.ready && a.caughtUp && a.client != null) {
                    a.client.sendBinary(frame, 0, frame.length);
                    a.sentFrames++;
                }
                if (silence.update(level, AudioStreamer.FRAME_MS)) {
                    autoStop = true;
                }
            }
        }
        final int lvl = uiLevelMeter.updateFrame(frame, 0, frame.length);
        callbackExecutor.execute(() -> {
            if (!isTerminal()) {
                callbacks.onLevel(this, lvl);
            }
        });
        if (autoStop) {
            // Silence auto-stop is purely client-side: send `stop` and wait for the final.
            post(this::stop);
        }
    }

    @Override
    public void onAudioEnded(Throwable error) {
        if (error != null) {
            if (state() == State.LISTENING) {
                fail("mic_error", "Microphone error: " + messageOf(error), false);
            }
            return;
        }
        if (state() == State.LISTENING) {
            post(this::stop);
        }
    }

    // --- WebSocket events (per attempt) -------------------------------------------------------

    private void handleText(Attempt a, String text) {
        ServerEvent event = ServerEvent.parse(text);
        synchronized (lock) {
            if (current != a) {
                return; // Frame from a superseded attempt.
            }
        }
        if (event.sessionId != null && !a.sessionId.equals(event.sessionId)) {
            return; // Stale frame from another session.
        }
        switch (event.type) {
            case READY:
                synchronized (lock) {
                    if (isTerminalLocked() || a.ready) {
                        return;
                    }
                    a.ready = true;
                    everReady = true;
                    if (a.readyTimeout != null) {
                        a.readyTimeout.cancel(false);
                    }
                }
                post(() -> pump(a));
                break;
            case PARTIAL: {
                final String stage = event.stage == null ? "stt" : event.stage;
                final String partialText = event.text == null ? "" : event.text;
                synchronized (lock) {
                    if (isTerminalLocked()) {
                        return;
                    }
                    if ("stt".equals(stage)) {
                        lastSttPartial = partialText;
                    } else {
                        lastLlmPartial = partialText;
                    }
                    if (state == State.PROCESSING && finalTimeout != null) {
                        armFinalTimeoutLocked(); // The gateway is alive: extend the deadline.
                    }
                    if (partialText.equals(lastPartial)) {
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
                    if (isTerminalLocked()) {
                        return;
                    }
                    if (state == State.LISTENING) {
                        // Server-side endpointing: stop capturing, wait for final.
                        state = State.PROCESSING;
                        stopRequested = true;
                        streamer = audio;
                        changed = true;
                        maybeSendStopLocked(a);
                    }
                    if (state == State.PROCESSING) {
                        armFinalTimeoutLocked();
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
                WebSocketClient client;
                synchronized (lock) {
                    if (isTerminalLocked()) {
                        return;
                    }
                    state = State.FINISHED;
                    streamer = audio;
                    client = a.client;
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
                if (client != null) {
                    client.close(WebSocketClient.CLOSE_NORMAL, "done");
                }
                shutdownTimerLater();
                break;
            }
            case ERROR: {
                String code = event.errorCode == null ? "server_error" : event.errorCode;
                String message = event.errorMessage == null ? "Gateway error" : event.errorMessage;
                if (FATAL_SERVER_CODES.contains(code)) {
                    attemptFailed(a, code, message, event.retryable);
                } else {
                    // Possibly non-fatal: the gateway closes the socket after fatal errors, so
                    // the error only ends the attempt if the connection closes next.
                    synchronized (lock) {
                        if (current == a && !isTerminalLocked()) {
                            a.pendingServerError = event;
                        }
                    }
                    log("Gateway error (continuing): " + code + ": " + message);
                }
                break;
            }
            default:
                // Forward compatible: ignore unknown frame types.
                break;
        }
    }

    private void handleClosed(Attempt a, String code, String message) {
        ServerEvent pending;
        synchronized (lock) {
            if (current != a || isTerminalLocked()) {
                return;
            }
            pending = a.pendingServerError;
        }
        if (pending != null) {
            attemptFailed(a,
                    pending.errorCode == null ? "server_error" : pending.errorCode,
                    pending.errorMessage == null ? "Gateway error" : pending.errorMessage,
                    pending.retryable);
        } else {
            attemptFailed(a, code, message, true);
        }
    }

    /** Replays buffered audio to attempt {@code a} (outside the lock), then sends stop if due. */
    private void pump(Attempt a) {
        while (true) {
            byte[] f;
            WebSocketClient c;
            synchronized (lock) {
                if (isTerminalLocked() || current != a || !a.ready || a.client == null) {
                    return;
                }
                if (a.sentFrames >= captured.size()) {
                    a.caughtUp = true;
                    if (state == State.PROCESSING) {
                        sendStopLocked(a);
                    }
                    return;
                }
                f = captured.get(a.sentFrames++);
                c = a.client;
            }
            if (!c.sendBinary(f, 0, f.length)) {
                return; // The socket failed; its failure callback drives the retry.
            }
        }
    }

    // --- internals ----------------------------------------------------------------------------

    /** Retries {@code a} if the failure is retryable, otherwise fails the session. */
    private void attemptFailed(Attempt a, String code, String message, boolean retryable) {
        final Attempt next;
        final WebSocketClient old;
        final String oldSid;
        final boolean sendCancel;
        final long delay;
        final int retryNumber;
        final int maxRetries = config.retryDelaysMs == null ? 0 : config.retryDelaysMs.length;
        synchronized (lock) {
            if (isTerminalLocked() || current != a) {
                return;
            }
            boolean preDictation = !everReady && !stopRequested;
            boolean canRetry = retryable
                    && !NON_RETRYABLE_CODES.contains(code)
                    && retriesUsed < maxRetries
                    && !captured.isEmpty()
                    && !(config.failFastBeforeReady && preDictation && retriesUsed == 0);
            if (!canRetry) {
                next = null;
                old = null;
                oldSid = null;
                sendCancel = false;
                delay = 0;
                retryNumber = 0;
            } else {
                retriesUsed++;
                retryNumber = retriesUsed;
                delay = Math.max(0L, config.retryDelaysMs[retriesUsed - 1]);
                if (a.readyTimeout != null) {
                    a.readyTimeout.cancel(false);
                }
                if (finalTimeout != null) {
                    finalTimeout.cancel(false);
                    finalTimeout = null;
                }
                old = a.client;
                oldSid = a.sessionId;
                sendCancel = a.connected;
                next = new Attempt(retriesUsed, UUID.randomUUID().toString());
                current = next;
            }
        }
        if (next == null) {
            fail(code, message, retryable && !NON_RETRYABLE_CODES.contains(code));
            return;
        }
        log("Attempt failed (" + code + ": " + message + "); retry " + retryNumber + "/"
                + maxRetries + " in " + delay + " ms");
        post(() -> {
            if (old != null) {
                if (sendCancel) {
                    sendCancelQuietly(old, oldSid);
                }
                old.close(WebSocketClient.CLOSE_NORMAL, "retry");
            }
        });
        callbackExecutor.execute(() -> {
            if (!isTerminal()) {
                callbacks.onRetry(this, retryNumber, maxRetries, code, message);
            }
        });
        if (schedule(() -> connectAndStart(next), delay) == null) {
            fail(code, message, retryable);
        }
    }

    private void fail(String code, String message, boolean retryable) {
        AudioStreamer streamer;
        WebSocketClient client;
        synchronized (lock) {
            if (isTerminalLocked()) {
                return;
            }
            state = State.FAILED;
            streamer = audio;
            client = current == null ? null : current.client;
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

    private void maybeSendStopLocked(Attempt a) {
        if (a.ready && a.caughtUp) {
            sendStopLocked(a);
        }
    }

    private void sendStopLocked(Attempt a) {
        if (a.stopSent || a.client == null) {
            return;
        }
        a.stopSent = true;
        try {
            a.client.sendText(StartMessageBuilder.buildStop(a.sessionId));
        } catch (Exception ignored) {
            // JSON building cannot fail for plain strings.
        }
        armFinalTimeoutLocked();
    }

    /** (Re)arms the final timeout for the current attempt, scaled with the dictation length. */
    private void armFinalTimeoutLocked() {
        if (finalTimeout != null) {
            finalTimeout.cancel(false);
        }
        final Attempt a = current;
        long ms = finalTimeoutFor(config.finalTimeoutMs, config.finalTimeoutMaxMs, audioMs);
        armedFinalTimeoutMs = ms;
        finalTimeout = schedule(() -> attemptFailed(a, "timeout",
                "Gateway did not return a final transcript in time", true), ms);
    }

    private void sendCancelQuietly(WebSocketClient client, String sessionId) {
        try {
            client.sendText(StartMessageBuilder.buildCancel(sessionId));
        } catch (Exception ignored) {
            // Best effort.
        }
    }

    private void cancelTimersLocked() {
        if (current != null && current.readyTimeout != null) {
            current.readyTimeout.cancel(false);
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

    private static void log(String message) {
        try {
            Log.i(TAG, message);
        } catch (Throwable ignored) {
            // Plain-JVM unit tests: android.util.Log is a stub.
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
