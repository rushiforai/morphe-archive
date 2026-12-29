package dev.materialtidal.extension.tidal.jam;

import android.util.Log;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

/**
 * Optional WebSocket relay client for Variant B (App-to-App Shared Queue over the Internet).
 * Completely inactive unless a {@code wss://} or {@code ws://} relay URL is configured.
 */
public final class JamRelayClient {

    public interface HostRpcHandler {
        /** Processes an incoming guest RPC and returns a response payload map (or throws on error). */
        Map<String, Object> handleRpc(String op, Map<String, Object> payload) throws Exception;

        void onConnectionChanged(boolean connected);
    }

    public interface GuestEventHandler {
        void onStateUpdate(String stateJson);

        void onConnectionChanged(boolean connected, String reason);
    }

    private static final String TAG = "MaterialTidalJam";
    private static final long RPC_TIMEOUT_MS = 8000L;

    private static final class PendingRpc {
        final CountDownLatch latch = new CountDownLatch(1);
        volatile boolean ok;
        volatile Map<String, Object> payload;
        volatile String error;
    }

    private final OkHttpClient httpClient;
    private final ScheduledExecutorService reconnectExec = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "JamRelayReconnect");
        t.setDaemon(true);
        return t;
    });
    private final ExecutorService rpcExec = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "JamRelayRpc");
        t.setDaemon(true);
        return t;
    });

    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final AtomicInteger backoffAttempt = new AtomicInteger(0);
    private final Map<String, PendingRpc> pendingRpcs = new ConcurrentHashMap<>();

    private volatile WebSocket webSocket;
    private volatile boolean connected;
    private volatile String connectUrl;
    private volatile boolean isHostRole;
    private volatile HostRpcHandler hostHandler;
    private volatile GuestEventHandler guestHandler;

    public JamRelayClient() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(0, TimeUnit.MILLISECONDS)
                .pingInterval(25, TimeUnit.SECONDS)
                .build();
    }

    public boolean isConnected() {
        return connected;
    }

    public void connectAsHost(String relayBaseUrl, String roomCode, String joinToken, HostRpcHandler handler) {
        this.isHostRole = true;
        this.hostHandler = handler;
        this.guestHandler = null;
        this.connectUrl = buildRelayUrl(relayBaseUrl, roomCode, "host", joinToken);
        this.closed.set(false);
        openSocket();
    }

    public void connectAsGuest(String relayBaseUrl, String roomCode, String joinToken, GuestEventHandler handler) {
        this.isHostRole = false;
        this.guestHandler = handler;
        this.hostHandler = null;
        this.connectUrl = buildRelayUrl(relayBaseUrl, roomCode, "guest", joinToken);
        this.closed.set(false);
        openSocket();
    }

    public void sendStateUpdate(String statePublicJson) {
        WebSocket ws = webSocket;
        if (ws == null || !connected || statePublicJson == null) {
            return;
        }
        String frame = "{\"type\":\"state\",\"payload\":" + statePublicJson + "}";
        ws.send(frame);
    }

    public Map<String, Object> sendRpc(String op, Map<String, Object> payload) throws Exception {
        WebSocket ws = webSocket;
        if (ws == null || !connected) {
            throw new IllegalStateException("Relay not connected");
        }
        String reqId = UUID.randomUUID().toString();
        PendingRpc pending = new PendingRpc();
        pendingRpcs.put(reqId, pending);

        Map<String, Object> env = new LinkedHashMap<>();
        env.put("type", "rpc");
        env.put("reqId", reqId);
        env.put("op", op);
        env.put("payload", payload != null ? payload : new LinkedHashMap<String, Object>());
        ws.send(JamJson.stringify(env));

        try {
            if (!pending.latch.await(RPC_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                throw new IllegalStateException("Relay request timed out");
            }
            if (!pending.ok) {
                throw new IllegalStateException(pending.error != null ? pending.error : "Relay RPC failed");
            }
            return pending.payload != null ? pending.payload : new LinkedHashMap<>();
        } finally {
            pendingRpcs.remove(reqId);
        }
    }

    public void close() {
        closed.set(true);
        connected = false;
        WebSocket ws = webSocket;
        webSocket = null;
        if (ws != null) {
            try {
                ws.close(1000, "Session ended");
            } catch (Throwable ignored) {
            }
        }
        for (PendingRpc p : pendingRpcs.values()) {
            p.ok = false;
            p.error = "Closed";
            p.latch.countDown();
        }
        pendingRpcs.clear();
        reconnectExec.shutdownNow();
        rpcExec.shutdownNow();
        try {
            httpClient.dispatcher().executorService().shutdown();
        } catch (Throwable ignored) {
        }
        try {
            httpClient.connectionPool().evictAll();
        } catch (Throwable ignored) {
        }
    }

    private void openSocket() {
        if (closed.get() || connectUrl == null || connectUrl.isEmpty()) {
            return;
        }
        Request request;
        try {
            request = new Request.Builder().url(connectUrl).build();
        } catch (Throwable t) {
            Log.w(TAG, "Invalid relay URL: " + connectUrl, t);
            notifyConnection(false, t.getMessage());
            return;
        }
        webSocket = httpClient.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket ws, Response response) {
                connected = true;
                backoffAttempt.set(0);
                notifyConnection(true, null);
            }

            @Override
            public void onMessage(WebSocket ws, String text) {
                handleIncoming(ws, text);
            }

            @Override
            public void onClosing(WebSocket ws, int code, String reason) {
                ws.close(code, reason);
            }

            @Override
            public void onClosed(WebSocket ws, int code, String reason) {
                connected = false;
                notifyConnection(false, reason);
                boolean fatal = (code == 1008) || (code >= 4000 && code <= 4999);
                if (!fatal) {
                    scheduleReconnect();
                }
            }

            @Override
            public void onFailure(WebSocket ws, Throwable t, Response response) {
                connected = false;
                notifyConnection(false, t != null ? t.getMessage() : "Connection failed");
                scheduleReconnect();
            }
        });
    }

    private void handleIncoming(WebSocket ws, String text) {
        Map<String, Object> env;
        try {
            env = JamJson.parseObject(text);
        } catch (IllegalArgumentException e) {
            return;
        }
        if (env == null) {
            return;
        }
        String type = JamJson.str(env, "type", "");
        if ("state".equals(type) && !isHostRole) {
            Map<String, Object> payload = JamJson.obj(env, "payload");
            GuestEventHandler gh = guestHandler;
            if (gh != null && payload != null) {
                gh.onStateUpdate(JamJson.stringify(payload));
            }
            return;
        }
        if ("rpc_resp".equals(type) && !isHostRole) {
            String reqId = JamJson.str(env, "reqId", "");
            PendingRpc pending = pendingRpcs.get(reqId);
            if (pending != null) {
                pending.ok = JamJson.boolVal(env, "ok", false);
                pending.payload = JamJson.obj(env, "payload");
                pending.error = JamJson.str(env, "error", null);
                pending.latch.countDown();
            }
            return;
        }
        if ("rpc".equals(type) && isHostRole) {
            HostRpcHandler hh = hostHandler;
            if (hh == null) {
                return;
            }
            String reqId = JamJson.str(env, "reqId", "");
            String op = JamJson.str(env, "op", "");
            String fromId = JamJson.str(env, "_from", "");
            Map<String, Object> payload = JamJson.obj(env, "payload");
            try {
                rpcExec.execute(() -> {
                    Map<String, Object> resp = new LinkedHashMap<>();
                    resp.put("type", "rpc_resp");
                    resp.put("reqId", reqId);
                    if (!fromId.isEmpty()) {
                        resp.put("_to", fromId);
                    }
                    try {
                        Map<String, Object> result = hh.handleRpc(op, payload != null ? payload : new LinkedHashMap<>());
                        resp.put("ok", true);
                        resp.put("payload", result != null ? result : new LinkedHashMap<>());
                    } catch (Throwable t) {
                        resp.put("ok", false);
                        resp.put("error", t.getMessage() != null ? t.getMessage() : "Error");
                    }
                    ws.send(JamJson.stringify(resp));
                });
            } catch (Throwable ignored) {
            }
        }
    }

    private void scheduleReconnect() {
        if (closed.get()) {
            return;
        }
        int attempt = backoffAttempt.getAndIncrement();
        long delaySec = Math.min(8L, 1L << Math.min(3, attempt));
        try {
            reconnectExec.schedule(this::openSocket, delaySec, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
        }
    }

    private void notifyConnection(boolean isConn, String reason) {
        if (isHostRole) {
            HostRpcHandler hh = hostHandler;
            if (hh != null) hh.onConnectionChanged(isConn);
        } else {
            GuestEventHandler gh = guestHandler;
            if (gh != null) gh.onConnectionChanged(isConn, reason);
        }
    }

    static String buildRelayUrl(String baseUrl, String roomCode, String role, String token) {
        String clean = baseUrl != null ? baseUrl.trim() : "";
        if (clean.endsWith("/")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        String sep = clean.contains("?") ? "&" : "?";
        try {
            return clean + sep
                    + "room=" + URLEncoder.encode(roomCode != null ? roomCode : "", StandardCharsets.UTF_8.name())
                    + "&role=" + URLEncoder.encode(role, StandardCharsets.UTF_8.name())
                    + "&token=" + URLEncoder.encode(token != null ? token : "", StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            return clean + sep + "room=" + roomCode + "&role=" + role + "&token=" + token;
        }
    }
}
