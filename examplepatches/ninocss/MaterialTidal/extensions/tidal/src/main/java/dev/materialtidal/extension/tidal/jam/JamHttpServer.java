package dev.materialtidal.extension.tidal.jam;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import dev.materialtidal.extension.tidal.jam.JamModels.JamParticipant;
import dev.materialtidal.extension.tidal.jam.JamModels.JamSessionState;
import dev.materialtidal.extension.tidal.jam.JamModels.JamTrack;

/**
 * Pure-Java embedded HTTP/1.1 + SSE ({@code text/event-stream}) server powering both
 * Variant A (zero-install browser guests) and LAN Variant B (MaterialTidal app guests).
 */
public final class JamHttpServer {

    public interface JamHostDelegate {
        JamSessionState getStateSnapshot();

        List<JamTrack> searchTracks(String query, int limit) throws IOException;

        /** Returns {@code null} on success or an error message on failure. */
        String addTrack(JamTrack track, boolean playNext, String participantId, String participantName);

        /** Returns {@code null} on success or an error message on failure. */
        default String addTrack(JamTrack track, boolean playNext, String participantId, String participantName, String participantAvatarUrl) {
            return addTrack(track, playNext, participantId, participantName);
        }

        /** Returns {@code null} on success or an error message on failure. */
        default String addTracksBatch(
                List<JamTrack> tracks,
                boolean playNext,
                String participantId,
                String participantName,
                String participantAvatarUrl
        ) {
            if (tracks == null || tracks.isEmpty()) {
                return "Missing tracks";
            }
            for (JamTrack t : tracks) {
                String err = addTrack(t, playNext, participantId, participantName, participantAvatarUrl);
                if (err != null) {
                    return err;
                }
            }
            return null;
        }

        /** Returns {@code null} on success, {@code "FORBIDDEN:..."} for 403, or error message. */
        default String playTrackNow(
                JamTrack track,
                String participantId,
                String participantName,
                String participantAvatarUrl
        ) {
            return "Not supported";
        }

        /** Returns {@code null} on success, {@code "FORBIDDEN:..."} for 403, or error message. */
        String removeTrack(int queueIndex, String queueUid, String participantId);

        /** Returns {@code null} on success, {@code "FORBIDDEN:..."} for 403, or error message. */
        String playQueueIndex(int queueIndex, String participantId);

        /** Returns {@code null} on success, {@code "FORBIDDEN:..."} for 403, or error message. */
        default String playQueueIndex(int queueIndex, String queueUid, String participantId) {
            return playQueueIndex(queueIndex, participantId);
        }

        /** Returns {@code null} on success, {@code "FORBIDDEN:..."} for 403, or error message. */
        default String reorderQueue(List<String> orderedUids, String participantId) {
            return "Not supported";
        }

        /** Returns {@code null} on success, {@code "FORBIDDEN:..."} for 403, or error message. */
        String playbackControl(String action, int positionMs, String participantId);

        JamParticipant registerParticipant(String name, String clientType);

        default JamParticipant registerParticipant(String name, String clientType, String avatarUrl) {
            return registerParticipant(name, clientType);
        }

        default JamParticipant registerParticipant(
                String name,
                String clientType,
                String avatarUrl,
                String existingParticipantId
        ) {
            return registerParticipant(name, clientType, avatarUrl);
        }

        void unregisterParticipant(String participantId);

        void touchParticipant(String participantId);

        boolean validateToken(String token);
    }

    private static final int MAX_BODY_BYTES = 128 * 1024;
    private static final int MUTATION_LIMIT = 10;
    private static final long MUTATION_WINDOW_MS = 10_000L;
    private static final int SEARCH_LIMIT = 30;
    private static final long SEARCH_WINDOW_MS = 60_000L;

    private static final class SseClient {
        final Socket socket;
        final OutputStream out;
        final String participantId;

        SseClient(Socket socket, OutputStream out, String participantId) {
            this.socket = socket;
            this.out = out;
            this.participantId = participantId;
        }

        synchronized boolean sendRaw(byte[] bytes) {
            try {
                out.write(bytes);
                out.flush();
                return true;
            } catch (IOException e) {
                closeQuietly(socket);
                return false;
            }
        }
    }

    private final JamHostDelegate delegate;
    private final Set<SseClient> sseClients = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Map<String, Deque<Long>> mutationHits = new ConcurrentHashMap<>();
    private final Map<String, Deque<Long>> searchHits = new ConcurrentHashMap<>();
    private final ExecutorService workers = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "JamHttpWorker");
        t.setDaemon(true);
        return t;
    });
    private ScheduledExecutorService heartbeatExec;

    private volatile ServerSocket serverSocket;
    private volatile Thread acceptThread;
    private volatile int port = -1;

    public JamHttpServer(JamHostDelegate delegate) {
        if (delegate == null) {
            throw new IllegalArgumentException("delegate must not be null");
        }
        this.delegate = delegate;
    }

    public synchronized int start(int preferredPort) throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            return port;
        }
        ServerSocket ss = new ServerSocket();
        ss.setReuseAddress(true);
        try {
            ss.bind(new InetSocketAddress(Math.max(0, preferredPort)));
        } catch (IOException busy) {
            ss.bind(new InetSocketAddress(0));
        }
        serverSocket = ss;
        port = ss.getLocalPort();

        Thread t = new Thread(() -> {
            while (!ss.isClosed()) {
                try {
                    Socket client = ss.accept();
                    workers.execute(() -> handleClient(client));
                } catch (IOException ignored) {
                    if (ss.isClosed()) {
                        break;
                    }
                }
            }
        }, "JamHttpAccept");
        t.setDaemon(true);
        acceptThread = t;
        t.start();

        heartbeatExec = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread ht = new Thread(r, "JamSseHeartbeat");
            ht.setDaemon(true);
            return ht;
        });
        heartbeatExec.scheduleAtFixedRate(this::sendHeartbeats, 15, 15, TimeUnit.SECONDS);

        return port;
    }

    public int getPort() {
        return port;
    }

    public boolean isRunning() {
        ServerSocket ss = serverSocket;
        return ss != null && !ss.isClosed();
    }

    public int getSseClientCount() {
        return sseClients.size();
    }

    public synchronized void stop() {
        ServerSocket ss = serverSocket;
        serverSocket = null;
        port = -1;
        if (ss != null) {
            try {
                ss.close();
            } catch (IOException ignored) {
            }
        }
        if (heartbeatExec != null) {
            heartbeatExec.shutdownNow();
            heartbeatExec = null;
        }
        for (SseClient client : sseClients) {
            closeQuietly(client.socket);
        }
        sseClients.clear();
        mutationHits.clear();
        searchHits.clear();
        workers.shutdownNow();
        Thread t = acceptThread;
        acceptThread = null;
        if (t != null) {
            t.interrupt();
        }
    }

    /**
     * Pushes a serialized {@link JamSessionState} JSON frame to all connected SSE clients.
     */
    public void pushState(String stateJson) {
        if (sseClients.isEmpty() || stateJson == null) {
            return;
        }
        byte[] frame = ("event: state\ndata: " + stateJson + "\n\n").getBytes(StandardCharsets.UTF_8);
        for (SseClient client : sseClients) {
            sendSseFrameAsync(client, frame);
        }
    }

    /**
     * Broadcasts session termination to all connected SSE clients synchronously (best-effort)
     * so clients leave cleanly before sockets are closed.
     */
    public void pushEnded() {
        if (sseClients.isEmpty()) {
            return;
        }
        byte[] endedFrame = "event: ended\ndata: {\"ended\":true}\n\n".getBytes(StandardCharsets.UTF_8);
        JamSessionState st = delegate.getStateSnapshot();
        byte[] stateFrame = null;
        if (st != null) {
            Map<String, Object> m = st.toMap(false);
            m.put("ended", true);
            stateFrame = ("event: state\ndata: " + JamJson.stringify(m) + "\n\n").getBytes(StandardCharsets.UTF_8);
        }
        for (SseClient client : sseClients) {
            if (stateFrame != null) {
                client.sendRaw(stateFrame);
            }
            client.sendRaw(endedFrame);
        }
    }

    private void sendHeartbeats() {
        if (sseClients.isEmpty()) {
            return;
        }
        byte[] hb = ": keepalive\n\n".getBytes(StandardCharsets.UTF_8);
        for (SseClient client : sseClients) {
            sendSseFrameAsync(client, hb);
        }
    }

    private void sendSseFrameAsync(SseClient client, byte[] bytes) {
        try {
            workers.execute(() -> {
                if (!client.sendRaw(bytes)) {
                    sseClients.remove(client);
                } else if (client.participantId != null && !client.participantId.isEmpty()) {
                    delegate.touchParticipant(client.participantId);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private void handleClient(Socket socket) {
        boolean keepAliveSse = false;
        try {
            socket.setSoTimeout(10_000);
            BufferedInputStream in = new BufferedInputStream(socket.getInputStream(), 4096);
            String reqLine = readAsciiLine(in);
            if (reqLine == null || reqLine.isEmpty()) {
                return;
            }
            String[] parts = reqLine.split("\\s+");
            if (parts.length < 2) {
                writeJson(socket.getOutputStream(), 400, errorJson("Bad request"));
                return;
            }
            String method = parts[0].toUpperCase(Locale.ROOT);
            String target = parts[1];
            int qIdx = target.indexOf('?');
            String path = qIdx >= 0 ? target.substring(0, qIdx) : target;
            Map<String, String> query = qIdx >= 0 ? JamModels.parseQuery(target.substring(qIdx + 1)) : Collections.emptyMap();

            Map<String, String> headers = new LinkedHashMap<>();
            String header;
            while ((header = readAsciiLine(in)) != null && !header.isEmpty()) {
                int colon = header.indexOf(':');
                if (colon > 0) {
                    headers.put(
                            header.substring(0, colon).trim().toLowerCase(Locale.ROOT),
                            header.substring(colon + 1).trim()
                    );
                }
            }

            if ("OPTIONS".equals(method)) {
                writeCorsPreflight(socket.getOutputStream());
                return;
            }

            String token = headers.getOrDefault("x-jam-token", query.getOrDefault("t", ""));
            String body = "";
            if ("POST".equals(method) || "PUT".equals(method)) {
                int contentLength = 0;
                try {
                    contentLength = Integer.parseInt(headers.getOrDefault("content-length", "0"));
                } catch (NumberFormatException ignored) {
                }
                if (contentLength > MAX_BODY_BYTES) {
                    writeJson(socket.getOutputStream(), 413, errorJson("Request body too large"));
                    return;
                }
                if (contentLength > 0) {
                    byte[] raw = readFixed(in, contentLength);
                    body = new String(raw, StandardCharsets.UTF_8);
                }
            }

            OutputStream out = socket.getOutputStream();

            // 1. Public Web UI (Variant A)
            if ("GET".equals(method) && ("/".equals(path) || "/index.html".equals(path) || "/jam".equals(path) || "/jam/".equals(path))) {
                JamSessionState st = delegate.getStateSnapshot();
                String html = JamWebUiAssets.renderHtml(
                        st != null ? st.hostName : "TIDAL Jam",
                        st != null ? st.sessionCode : ""
                );
                writeBytes(out, 200, "OK", "text/html; charset=utf-8", html.getBytes(StandardCharsets.UTF_8));
                return;
            }

            // 2. Public Jam info (no token required)
            if ("GET".equals(method) && "/api/info".equals(path)) {
                JamSessionState st = delegate.getStateSnapshot();
                Map<String, Object> info = new LinkedHashMap<>();
                if (st != null) {
                    info.put("sessionId", st.sessionId);
                    info.put("sessionCode", st.sessionCode);
                    info.put("hostName", st.hostName);
                    info.put("participantCount", st.participants.size());
                    info.put("currentTrack", st.currentTrack != null ? st.currentTrack.toMap() : null);
                }
                writeJson(out, 200, JamJson.stringify(info));
                return;
            }

            // 3. Token check for all remaining /api/* endpoints
            if (path.startsWith("/api/") && !delegate.validateToken(token)) {
                writeJson(out, 401, errorJson("Invalid or missing Jam token"));
                return;
            }

            String remoteKey = socket.getInetAddress() != null ? socket.getInetAddress().getHostAddress() : "anon";

            // 4. SSE live state stream
            if ("GET".equals(method) && "/api/events".equals(path)) {
                String pid = query.getOrDefault("pid", "");
                if (!pid.isEmpty()) {
                    delegate.touchParticipant(pid);
                }
                socket.setSoTimeout(0);
                try {
                    socket.setTcpNoDelay(true);
                    socket.setKeepAlive(true);
                } catch (Throwable ignored) {
                }
                String hdr = "HTTP/1.1 200 OK\r\n"
                        + "Content-Type: text/event-stream; charset=utf-8\r\n"
                        + "Cache-Control: no-cache, no-transform\r\n"
                        + "Connection: keep-alive\r\n"
                        + "X-Accel-Buffering: no\r\n"
                        + "Access-Control-Allow-Origin: *\r\n\r\n";
                out.write(hdr.getBytes(StandardCharsets.US_ASCII));
                out.flush();

                SseClient client = new SseClient(socket, out, pid);
                sseClients.add(client);
                keepAliveSse = true;

                JamSessionState st = delegate.getStateSnapshot();
                if (st != null) {
                    byte[] initFrame = ("event: state\ndata: " + st.toPublicJson() + "\n\n").getBytes(StandardCharsets.UTF_8);
                    if (!client.sendRaw(initFrame)) {
                        sseClients.remove(client);
                        keepAliveSse = false;
                    }
                }
                return;
            }

            // 5. State snapshot
            if ("GET".equals(method) && "/api/state".equals(path)) {
                String pid = query.getOrDefault("pid", "");
                if (!pid.isEmpty()) {
                    delegate.touchParticipant(pid);
                }
                JamSessionState st = delegate.getStateSnapshot();
                writeJson(out, 200, st != null ? st.toPublicJson() : "{}");
                return;
            }

            // 6. Join & Leave
            if ("POST".equals(method) && "/api/join".equals(path)) {
                Map<String, Object> req = safeParseObject(body);
                String name = JamJson.str(req, "name", "Guest").trim();
                if (name.isEmpty()) name = "Guest";
                if (name.length() > 28) name = name.substring(0, 28);
                String clientType = JamJson.str(req, "clientType", "web");
                String avatarUrl = JamJson.str(req, "avatarUrl", "");
                String existingPid = JamJson.str(req, "existingParticipantId", "");
                JamParticipant p = delegate.registerParticipant(name, clientType, avatarUrl, existingPid);
                JamSessionState st = delegate.getStateSnapshot();
                Map<String, Object> resp = new LinkedHashMap<>();
                resp.put("participantId", p != null ? p.id : "");
                resp.put("participant", p != null ? p.toMap() : null);
                resp.put("state", st != null ? st.toMap(false) : null);
                writeJson(out, 200, JamJson.stringify(resp));
                return;
            }

            if ("POST".equals(method) && "/api/leave".equals(path)) {
                Map<String, Object> req = safeParseObject(body);
                String pid = JamJson.str(req, "participantId", "");
                if (!pid.isEmpty()) {
                    delegate.unregisterParticipant(pid);
                }
                writeJson(out, 200, "{\"ok\":true}");
                return;
            }

            // 7. Search
            if ("GET".equals(method) && "/api/search".equals(path)) {
                String pid = query.getOrDefault("pid", "");
                if (!pid.isEmpty()) delegate.touchParticipant(pid);
                if (!allowRateLimit(searchHits, pid.isEmpty() ? remoteKey : pid, SEARCH_LIMIT, SEARCH_WINDOW_MS)) {
                    writeJson(out, 429, errorJson("Too many search requests"));
                    return;
                }
                String q = query.getOrDefault("q", "").trim();
                int limit = 20;
                try {
                    limit = Math.max(1, Math.min(50, Integer.parseInt(query.getOrDefault("limit", "20"))));
                } catch (NumberFormatException ignored) {
                }
                List<JamTrack> tracks = q.isEmpty() ? Collections.emptyList() : delegate.searchTracks(q, limit);
                List<Map<String, Object>> items = new ArrayList<>(tracks.size());
                for (JamTrack t : tracks) {
                    items.add(t.toMap());
                }
                Map<String, Object> resp = new LinkedHashMap<>();
                resp.put("items", items);
                writeJson(out, 200, JamJson.stringify(resp));
                return;
            }

            // 8. Queue add
            if ("POST".equals(method) && "/api/queue/add".equals(path)) {
                Map<String, Object> req = safeParseObject(body);
                String pid = JamJson.str(req, "participantId", "");
                String pname = JamJson.str(req, "participantName", "Guest");
                String pAvatar = JamJson.str(req, "participantAvatarUrl", "");
                if (!pid.isEmpty()) delegate.touchParticipant(pid);
                if (!allowRateLimit(mutationHits, pid.isEmpty() ? remoteKey : pid, MUTATION_LIMIT, MUTATION_WINDOW_MS)) {
                    writeJson(out, 429, errorJson("Rate limit exceeded — please wait a few seconds"));
                    return;
                }
                Map<String, Object> trackMap = JamJson.obj(req, "track");
                JamTrack track = trackMap != null ? JamTrack.fromMap(trackMap) : JamTrack.fromMap(req);
                if (track.trackId == null || track.trackId.trim().isEmpty()) {
                    writeJson(out, 400, errorJson("Missing trackId"));
                    return;
                }
                boolean playNext = JamJson.boolVal(req, "playNext", false);
                String err = delegate.addTrack(track, playNext, pid, pname, pAvatar);
                writeMutationResult(out, err);
                return;
            }

            // 8b. Queue add batch
            if ("POST".equals(method) && "/api/queue/add-batch".equals(path)) {
                Map<String, Object> req = safeParseObject(body);
                String pid = JamJson.str(req, "participantId", "");
                String pname = JamJson.str(req, "participantName", "Guest");
                String pAvatar = JamJson.str(req, "participantAvatarUrl", "");
                if (!pid.isEmpty()) delegate.touchParticipant(pid);
                if (!allowRateLimit(mutationHits, pid.isEmpty() ? remoteKey : pid, MUTATION_LIMIT, MUTATION_WINDOW_MS)) {
                    writeJson(out, 429, errorJson("Rate limit exceeded — please wait a few seconds"));
                    return;
                }
                List<Object> arr = JamJson.arr(req, "tracks");
                List<JamTrack> tracks = new ArrayList<>();
                if (arr != null) {
                    for (Object item : arr) {
                        if (item instanceof Map) {
                            @SuppressWarnings("unchecked")
                            JamTrack t = JamTrack.fromMap((Map<String, Object>) item);
                            if (t.trackId != null && !t.trackId.trim().isEmpty()) {
                                tracks.add(t);
                            }
                        }
                    }
                }
                if (tracks.isEmpty()) {
                    writeJson(out, 400, errorJson("Missing tracks"));
                    return;
                }
                boolean playNext = JamJson.boolVal(req, "playNext", false);
                String err = delegate.addTracksBatch(tracks, playNext, pid, pname, pAvatar);
                writeMutationResult(out, err);
                return;
            }

            // 8c. Queue play now (Option A: insert as next & jump without clearing queue)
            if ("POST".equals(method) && "/api/queue/play-now".equals(path)) {
                Map<String, Object> req = safeParseObject(body);
                String pid = JamJson.str(req, "participantId", "");
                String pname = JamJson.str(req, "participantName", "Guest");
                String pAvatar = JamJson.str(req, "participantAvatarUrl", "");
                if (!pid.isEmpty()) delegate.touchParticipant(pid);
                if (!allowRateLimit(mutationHits, pid.isEmpty() ? remoteKey : pid, MUTATION_LIMIT, MUTATION_WINDOW_MS)) {
                    writeJson(out, 429, errorJson("Rate limit exceeded — please wait a few seconds"));
                    return;
                }
                Map<String, Object> trackMap = JamJson.obj(req, "track");
                JamTrack track = trackMap != null ? JamTrack.fromMap(trackMap) : JamTrack.fromMap(req);
                if (track.trackId == null || track.trackId.trim().isEmpty()) {
                    writeJson(out, 400, errorJson("Missing trackId"));
                    return;
                }
                String err = delegate.playTrackNow(track, pid, pname, pAvatar);
                writeMutationResult(out, err);
                return;
            }

            // 9. Queue remove
            if ("POST".equals(method) && "/api/queue/remove".equals(path)) {
                Map<String, Object> req = safeParseObject(body);
                String pid = JamJson.str(req, "participantId", "");
                if (!pid.isEmpty()) delegate.touchParticipant(pid);
                if (!allowRateLimit(mutationHits, pid.isEmpty() ? remoteKey : pid, MUTATION_LIMIT, MUTATION_WINDOW_MS)) {
                    writeJson(out, 429, errorJson("Rate limit exceeded"));
                    return;
                }
                int queueIndex = JamJson.intVal(req, "queueIndex", -1);
                String queueUid = JamJson.str(req, "queueUid", "");
                String err = delegate.removeTrack(queueIndex, queueUid, pid);
                writeMutationResult(out, err);
                return;
            }

            // 9b. Queue reorder
            if ("POST".equals(method) && "/api/queue/reorder".equals(path)) {
                Map<String, Object> req = safeParseObject(body);
                String pid = JamJson.str(req, "participantId", "");
                if (!pid.isEmpty()) delegate.touchParticipant(pid);
                if (!allowRateLimit(mutationHits, pid.isEmpty() ? remoteKey : pid, MUTATION_LIMIT, MUTATION_WINDOW_MS)) {
                    writeJson(out, 429, errorJson("Rate limit exceeded"));
                    return;
                }
                List<Object> arr = JamJson.arr(req, "uids");
                List<String> uids = new ArrayList<>();
                if (arr != null) {
                    for (Object o : arr) {
                        if (o != null) {
                            String s = String.valueOf(o).trim();
                            if (!s.isEmpty()) {
                                uids.add(s);
                            }
                        }
                    }
                }
                String err = delegate.reorderQueue(uids, pid);
                writeMutationResult(out, err);
                return;
            }

            // 10. Queue play position
            if ("POST".equals(method) && "/api/queue/play".equals(path)) {
                Map<String, Object> req = safeParseObject(body);
                String pid = JamJson.str(req, "participantId", "");
                if (!pid.isEmpty()) delegate.touchParticipant(pid);
                if (!allowRateLimit(mutationHits, pid.isEmpty() ? remoteKey : pid, MUTATION_LIMIT, MUTATION_WINDOW_MS)) {
                    writeJson(out, 429, errorJson("Rate limit exceeded"));
                    return;
                }
                int queueIndex = JamJson.intVal(req, "queueIndex", -1);
                String queueUid = JamJson.str(req, "queueUid", "");
                String err = delegate.playQueueIndex(queueIndex, queueUid, pid);
                writeMutationResult(out, err);
                return;
            }

            // 11. Playback control
            if ("POST".equals(method) && "/api/playback/control".equals(path)) {
                Map<String, Object> req = safeParseObject(body);
                String pid = JamJson.str(req, "participantId", "");
                if (!pid.isEmpty()) delegate.touchParticipant(pid);
                if (!allowRateLimit(mutationHits, pid.isEmpty() ? remoteKey : pid, MUTATION_LIMIT, MUTATION_WINDOW_MS)) {
                    writeJson(out, 429, errorJson("Rate limit exceeded"));
                    return;
                }
                String action = JamJson.str(req, "action", "");
                int positionMs = JamJson.intVal(req, "positionMs", 0);
                String err = delegate.playbackControl(action, positionMs, pid);
                writeMutationResult(out, err);
                return;
            }

            writeJson(out, 404, errorJson("Not found"));
        } catch (Throwable t) {
            try {
                writeJson(socket.getOutputStream(), 500, errorJson(t.getMessage() != null ? t.getMessage() : "Server error"));
            } catch (IOException ignored) {
            }
        } finally {
            if (!keepAliveSse) {
                closeQuietly(socket);
            }
        }
    }

    private void writeMutationResult(OutputStream out, String err) throws IOException {
        if (err == null) {
            writeJson(out, 200, "{\"ok\":true}");
        } else if (err.startsWith("FORBIDDEN:")) {
            writeJson(out, 403, errorJson(err.substring("FORBIDDEN:".length()).trim()));
        } else {
            writeJson(out, 400, errorJson(err));
        }
    }

    private static boolean allowRateLimit(Map<String, Deque<Long>> buckets, String key, int maxHits, long windowMs) {
        long now = System.currentTimeMillis();
        Deque<Long> q = buckets.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() > windowMs) {
                q.pollFirst();
            }
            if (q.size() >= maxHits) {
                return false;
            }
            q.addLast(now);
            return true;
        }
    }

    private static Map<String, Object> safeParseObject(String body) {
        if (body == null || body.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Object> map = JamJson.parseObject(body);
            return map != null ? map : Collections.emptyMap();
        } catch (IllegalArgumentException e) {
            return Collections.emptyMap();
        }
    }

    private static String errorJson(String msg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", false);
        m.put("error", msg != null ? msg : "Error");
        return JamJson.stringify(m);
    }

    private static void writeJson(OutputStream out, int code, String json) throws IOException {
        String reason;
        switch (code) {
            case 200: reason = "OK"; break;
            case 400: reason = "Bad Request"; break;
            case 401: reason = "Unauthorized"; break;
            case 403: reason = "Forbidden"; break;
            case 404: reason = "Not Found"; break;
            case 413: reason = "Payload Too Large"; break;
            case 429: reason = "Too Many Requests"; break;
            default: reason = "Internal Server Error"; break;
        }
        writeBytes(out, code, reason, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void writeBytes(OutputStream out, int code, String reason, String contentType, byte[] data) throws IOException {
        String hdr = "HTTP/1.1 " + code + " " + reason + "\r\n"
                + "Content-Type: " + contentType + "\r\n"
                + "Content-Length: " + data.length + "\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Headers: Content-Type, X-Jam-Token\r\n"
                + "Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n"
                + "Connection: close\r\n\r\n";
        out.write(hdr.getBytes(StandardCharsets.US_ASCII));
        out.write(data);
        out.flush();
    }

    private static void writeCorsPreflight(OutputStream out) throws IOException {
        String hdr = "HTTP/1.1 204 No Content\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Headers: Content-Type, X-Jam-Token\r\n"
                + "Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n"
                + "Content-Length: 0\r\n"
                + "Connection: close\r\n\r\n";
        out.write(hdr.getBytes(StandardCharsets.US_ASCII));
        out.flush();
    }

    private static String readAsciiLine(InputStream in) throws IOException {
        ByteArrayOutputStream sb = new ByteArrayOutputStream(64);
        int b;
        boolean any = false;
        while ((b = in.read()) != -1) {
            any = true;
            if (b == '\n') break;
            if (b != '\r') sb.write(b);
            if (sb.size() > 8192) break;
        }
        return any ? sb.toString(StandardCharsets.US_ASCII.name()) : null;
    }

    private static byte[] readFixed(InputStream in, int length) throws IOException {
        byte[] buf = new byte[length];
        int read = 0;
        while (read < length) {
            int n = in.read(buf, read, length - read);
            if (n < 0) break;
            read += n;
        }
        if (read == buf.length) return buf;
        byte[] trimmed = new byte[read];
        System.arraycopy(buf, 0, trimmed, 0, read);
        return trimmed;
    }

    private static void closeQuietly(Socket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
