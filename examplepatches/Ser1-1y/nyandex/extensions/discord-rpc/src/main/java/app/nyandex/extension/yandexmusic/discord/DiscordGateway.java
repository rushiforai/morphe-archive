/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 *
 * Discord status. Written for Nyandex from Discord's gateway protocol; the reconnect rules and the
 * presence rate limit follow what Kizzy (https://github.com/dead8309/Kizzy, GPL-3.0), Metrolist
 * (https://github.com/mostafaalagamy/Metrolist, GPL-3.0) and Morphe (https://github.com/MorpheApp/morphe-patches,
 * GPL-3.0) do. The OAuth identify is adapted from Morphe; see NOTICE.
 */

package app.nyandex.extension.yandexmusic.discord;

import android.os.Handler;
import android.util.Log;

import java.util.Random;

/**
 * One gateway connection: HELLO, IDENTIFY or RESUME, heartbeats with ACK checks, reconnects with
 * backoff and rate-limited presence updates. Everything runs on the controller's handler thread;
 * the socket reads on its own thread and posts here. Events of an old socket are dropped by
 * their generation number.
 */
final class DiscordGateway {
    interface Callback {
        /** The session is ready; {@code status} is the user's own status (online, dnd, …). */
        void onReady(String username, String status);

        void onStatusChanged(String status);

        /** The gateway closed with a code after which connecting again cannot help (4010-4014 and the like). */
        void onStopped(int code);

        /** Discord refused the token (4004): refresh it, or log in again. */
        void onLoggedOut();

        /** Whether a reconnect is wanted now (enabled, playing, network). */
        boolean shouldReconnect();
    }

    private static final String TAG = "NyandexDiscord";
    /** Our own close code for reconnects: not a normal close, so the session can be resumed. */
    private static final int CLOSE_RECONNECT = 4000;

    private final Handler handler;
    private final Callback callback;
    private final Random random = new Random();

    private String token;
    private DiscordWebSocket socket;
    private DiscordCore.ZlibStream zlib;
    private int generation;
    private boolean running;
    private boolean ready;
    private String sessionId;
    private String resumeUrl;
    private long sequence;
    private long heartbeatIntervalMs;
    private boolean heartbeatAcked;
    private int attempt;
    private String status = "online";

    /** The activity JSON to show, or null for none. */
    private String activity;
    private boolean presenceDirty;
    private long lastPresenceAt;

    private final Runnable heartbeat = this::heartbeat;
    private final Runnable reconnect = this::reconnectNow;
    private final Runnable flushPresence = this::flushPresence;
    /** A connection that opened but never said HELLO is dead without a close. */
    private final Runnable helloTimeout = () -> {
        Log.w(TAG, "No HELLO from the gateway; reconnecting");
        closeSocket(CLOSE_RECONNECT);
        scheduleReconnect(CLOSE_RECONNECT);
    };
    private static final long HELLO_TIMEOUT_MS = 30_000;

    DiscordGateway(Handler handler, Callback callback) {
        this.handler = handler;
        this.callback = callback;
    }

    boolean isRunning() {
        return running;
    }

    /** Connect if not connected. */
    void start(String token) {
        if (running && token.equals(this.token)) return;
        if (running) stop();
        this.token = token;
        running = true;
        attempt = 0;
        connect(DiscordCore.GATEWAY_URL);
    }

    /** Close the connection and forget the session; Discord then drops the status. */
    void stop() {
        running = false;
        ready = false;
        sessionId = null;
        resumeUrl = null;
        sequence = 0;
        handler.removeCallbacks(heartbeat);
        handler.removeCallbacks(reconnect);
        handler.removeCallbacks(flushPresence);
        handler.removeCallbacks(helloTimeout);
        closeSocket(1000);
        // The activity stays: after a restart, IDENTIFY is followed by the current one.
    }

    /** The activity to show (null clears it); sent when ready, at most once per interval. */
    void setActivity(String activity) {
        if (DiscordCore.equal(activity, this.activity) && !presenceDirty) return;
        this.activity = activity;
        presenceDirty = true;
        schedulePresence();
    }

    /** Retry right away, for example when the network is back. */
    void retryNow() {
        if (!running || socket != null) return;
        handler.removeCallbacks(reconnect);
        reconnectNow();
    }

    // region Connection

    private void connect(String url) {
        final int current = ++generation;
        ready = false;
        heartbeatAcked = true;
        if (zlib != null) zlib.close();
        zlib = new DiscordCore.ZlibStream();
        final DiscordCore.ZlibStream stream = zlib;
        final DiscordWebSocket created = new DiscordWebSocket(url, new DiscordWebSocket.Listener() {
            @Override
            public void onOpen() {
            }

            @Override
            public void onText(String text) {
                deliver(current, text);
            }

            @Override
            public void onBinary(byte[] data) {
                String text;
                try {
                    text = stream.add(data);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Bad compressed gateway message");
                    post(current, () -> {
                        closeSocket(CLOSE_RECONNECT);
                        scheduleReconnect(CLOSE_RECONNECT);
                    });
                    return;
                }
                if (text != null) deliver(current, text);
            }

            @Override
            public void onClosed(int code, String reason) {
                post(current, () -> onSocketClosed(code, reason));
            }
        });
        socket = created;
        handler.removeCallbacks(helloTimeout);
        handler.postDelayed(helloTimeout, HELLO_TIMEOUT_MS);
        Thread reader = new Thread(created::run, "NyandexDiscordGateway");
        reader.setDaemon(true);
        reader.start();
    }

    /** Parse on the reader thread (READY is large), handle on the handler thread. */
    private void deliver(int current, String text) {
        final DiscordCore.Message message;
        try {
            message = DiscordCore.parseMessage(text);
        } catch (Throwable throwable) {
            Log.w(TAG, "Unreadable gateway message");
            return;
        }
        if (message != null) post(current, () -> onMessage(message));
    }

    private void post(int current, Runnable action) {
        handler.post(() -> {
            if (current == generation) action.run();
        });
    }

    private void closeSocket(int code) {
        DiscordWebSocket current = socket;
        socket = null;
        generation++;
        handler.removeCallbacks(heartbeat);
        handler.removeCallbacks(helloTimeout);
        ready = false;
        if (current != null) {
            final DiscordWebSocket closing = current;
            // Closing writes to the socket: not on the handler thread's critical path.
            Thread thread = new Thread(() -> closing.close(code, null), "NyandexDiscordClose");
            thread.setDaemon(true);
            thread.start();
        }
        if (zlib != null) {
            // The reader thread may still be inflating; it holds its own reference and the
            // inflater is released with it.
            zlib = null;
        }
    }

    private void onSocketClosed(int code, String reason) {
        socket = null;
        ready = false;
        handler.removeCallbacks(heartbeat);
        handler.removeCallbacks(helloTimeout);
        if (!running) return;
        // Codes and reasons come from Discord ("Authentication failed." and the like), never the token.
        Log.i(TAG, "Gateway closed: " + code + (reason == null || reason.isEmpty() ? "" : " " + reason));
        switch (DiscordCore.closeAction(code)) {
            case LOGGED_OUT:
                Log.w(TAG, "Discord refused the login (4004)");
                stop();
                callback.onLoggedOut();
                return;
            case STOP:
                Log.w(TAG, "Gateway closed with " + code + "; not reconnecting");
                stop();
                callback.onStopped(code);
                return;
            case IDENTIFY:
                sessionId = null;
                sequence = 0;
                break;
            case RESUME:
                break;
        }
        scheduleReconnect(code);
    }

    private void scheduleReconnect(int code) {
        handler.removeCallbacks(reconnect);
        long delay = DiscordCore.backoffMs(attempt++, code);
        handler.postDelayed(reconnect, delay);
    }

    private void reconnectNow() {
        if (!running || socket != null) return;
        if (!callback.shouldReconnect()) {
            // Paused, disabled or offline: the controller starts again when that changes.
            stop();
            return;
        }
        connect(sessionId != null ? DiscordCore.resumeUrl(resumeUrl) : DiscordCore.GATEWAY_URL);
    }

    /**
     * Close now and connect again after the delay, or after the backoff if that is longer: a
     * server that keeps sending op 7 or op 9 must not get a new connection every second.
     */
    private void reconnectSoon(long delayMs) {
        closeSocket(CLOSE_RECONNECT);
        handler.removeCallbacks(reconnect);
        long backoff = attempt == 0 ? 0 : DiscordCore.backoffMs(attempt - 1, CLOSE_RECONNECT);
        attempt++;
        handler.postDelayed(reconnect, Math.max(delayMs, backoff));
    }

    // endregion

    // region Messages

    private void onMessage(DiscordCore.Message message) {
        if (message.sequence > 0) sequence = message.sequence;
        switch (message.op) {
            case DiscordCore.OP_HELLO:
                handler.removeCallbacks(helloTimeout);
                heartbeatIntervalMs = Math.max(5_000, message.number("heartbeat_interval"));
                heartbeatAcked = true;
                handler.removeCallbacks(heartbeat);
                // The first beat after a random part of the interval, as Discord asks.
                handler.postDelayed(heartbeat, (long) (heartbeatIntervalMs * random.nextDouble()));
                if (sessionId != null && sequence > 0) {
                    Log.i(TAG, "Gateway HELLO; resuming");
                    send(DiscordCore.resume(token, sessionId, sequence));
                } else {
                    Log.i(TAG, "Gateway HELLO; identifying");
                    // No presence in IDENTIFY: the user's own status is known only after READY,
                    // and the status must not turn a busy or invisible user "online".
                    send(DiscordCore.identify(token));
                    presenceDirty = true;
                }
                break;
            case DiscordCore.OP_HEARTBEAT:
                send(DiscordCore.heartbeat(sequence));
                break;
            case DiscordCore.OP_HEARTBEAT_ACK:
                heartbeatAcked = true;
                // A ready session that answers heartbeats is healthy: the backoff starts over.
                if (ready) attempt = 0;
                break;
            case DiscordCore.OP_RECONNECT:
                reconnectSoon(500);
                break;
            case DiscordCore.OP_INVALID_SESSION:
                Log.i(TAG, "Gateway invalid session; resumable " + message.data);
                if (!Boolean.TRUE.equals(message.data)) {
                    sessionId = null;
                    sequence = 0;
                }
                // Discord asks for a random wait of 1–5 s.
                reconnectSoon(1_000 + random.nextInt(4_000));
                break;
            case DiscordCore.OP_DISPATCH:
                onDispatch(message);
                break;
            default:
                break;
        }
    }

    private void onDispatch(DiscordCore.Message message) {
        if ("READY".equals(message.type) || "RESUMED".equals(message.type)) {
            Log.i(TAG, "Gateway " + message.type);
        }
        if ("READY".equals(message.type)) {
            sessionId = message.string("session_id");
            resumeUrl = message.string("resume_gateway_url");
            String name = message.string("user", "global_name");
            if (name == null) name = message.string("user", "username");
            String own = message.string("user_settings", "status");
            if (own != null) status = DiscordCore.normalizeStatus(own);
            // Whether Discord tells this OAuth session the user's own status; without it the
            // presence updates say "online".
            Log.i(TAG, "Own status from READY: " + (own == null ? "not sent" : status));
            onReady();
            callback.onReady(name, status);
        } else if ("RESUMED".equals(message.type)) {
            onReady();
        } else if ("USER_SETTINGS_UPDATE".equals(message.type)) {
            String own = message.string("status");
            if (own != null && !DiscordCore.normalizeStatus(own).equals(status)) {
                status = DiscordCore.normalizeStatus(own);
                callback.onStatusChanged(status);
                presenceDirty = true;
                schedulePresence();
            }
        }
    }

    private void onReady() {
        ready = true;
        schedulePresence();
    }

    private void heartbeat() {
        if (socket == null) return;
        if (!heartbeatAcked) {
            // No ACK for the last beat: the connection is dead without a close.
            Log.w(TAG, "No heartbeat ACK; reconnecting");
            reconnectSoon(1_000);
            return;
        }
        heartbeatAcked = false;
        send(DiscordCore.heartbeat(sequence));
        handler.postDelayed(heartbeat, heartbeatIntervalMs);
    }

    private void send(String payload) {
        DiscordWebSocket current = socket;
        if (current == null) return;
        if (!current.send(payload)) {
            // The reader thread reports the broken connection.
            Log.w(TAG, "Gateway send failed");
        }
    }

    // endregion

    // region Presence

    private void schedulePresence() {
        if (!ready || !presenceDirty) return;
        handler.removeCallbacks(flushPresence);
        long wait = lastPresenceAt + DiscordCore.PRESENCE_INTERVAL_MS - android.os.SystemClock.elapsedRealtime();
        if (wait <= 0) {
            flushPresence();
        } else {
            handler.postDelayed(flushPresence, wait);
        }
    }

    private void flushPresence() {
        if (!ready || !presenceDirty) return;
        presenceDirty = false;
        lastPresenceAt = android.os.SystemClock.elapsedRealtime();
        send(DiscordCore.presenceUpdate(activity, status));
    }

    // endregion
}
