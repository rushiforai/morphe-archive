package dev.jason.gboardpatches.extension.webclipboard;

import android.content.*;
import android.content.res.AssetManager;
import android.util.Log;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public final class ClipboardSyncWebPortal {
    public static final int DEFAULT_PORT = 8080;
    private static final String TAG = "GboardWebClipboard", LOG_PREFIX = "[gboard-clipboard-sync]", JSON_UTF8 = "application/json; charset=utf-8";
    private static final long DUP_WINDOW_MS = 5_000L, ECHO_WINDOW_MS = 120_000L, HEARTBEAT_MS = 1_000L;
    private static final int MAX_BODY_BYTES = 1024 * 1024, MAX_IMAGE_BYTES = WebClipboardMediaStore.MAX_IMAGE_BYTES, IMAGE_TIMEOUT_MS = 30_000, MAX_LINE_LEN = 8192;
    static final int MAX_CONCURRENT_CONNECTIONS = 24, MAX_EVENT_CLIENTS = 32, MAX_REVOKED_CLIENT_IDS = 512, MAX_REQUEST_HEADERS = 64, MAX_REQUEST_HEADER_BYTES = 16 * 1024, MAX_UNAUTHENTICATED_BODY_BYTES = 4096;
    private static final AtomicLong INSTANCE_SEQ = new AtomicLong(1L);

    private final int requestedPort, requestedHttpsPort;
    private final ClipboardBridge bridge;
    private final WebAssets webAssets;
    private final SecurityConfig securityConfig;
    private final String portalInstanceId = "portal-" + System.currentTimeMillis() + "-" + INSTANCE_SEQ.getAndIncrement();
    private final WebClipboardMediaStore mediaStore;
    private final WebClipboardPairingGuard pairingGuard;
    private final Object clientsLock = new Object();
    private final List<EventClient> eventClients = new ArrayList<>();
    private final Map<String, Boolean> revokedClientIds = new LinkedHashMap<>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> e) { return size() > MAX_REVOKED_CLIENT_IDS; }
    };
    private final AtomicInteger clientThreadSeq = new AtomicInteger(1);
    private final WebClipboardEchoSuppressor webEchoSuppressor = new WebClipboardEchoSuppressor(ECHO_WINDOW_MS);
    private final WebClipboardEchoSuppressor webImageEchoSuppressor = new WebClipboardEchoSuppressor(ECHO_WINDOW_MS);

    private ServerSocket serverSocket, httpsServerSocket;
    private Thread acceptThread, httpsAcceptThread, clientHeartbeatThread;
    private volatile ExecutorService clientExecutor;
    private volatile boolean stopped = true;
    private volatile String latestPhoneKind = "", latestPhoneClipboardText = "", latestPhoneImageSha256 = "", latestWebClipboardText = "";
    private volatile long latestPhoneClipboardAtMs, latestPhoneImageAtMs, latestWebClipboardAtMs;
    private volatile WebClipboardMediaStore.MediaEntry latestPhoneImage;
    private long nextEventClientId = 1L;

    ClipboardSyncWebPortal(int port, ClipboardBridge bridge) { this(port, bridge, WebAssets.empty()); }
    ClipboardSyncWebPortal(int port, ClipboardBridge bridge, WebAssets webAssets) { this(port, ClipboardSyncHttpsSocketFactory.defaultHttpsPortFor(port), bridge, webAssets); }
    ClipboardSyncWebPortal(int port, ClipboardBridge bridge, WebAssets webAssets, SecurityConfig sec) { this(port, ClipboardSyncHttpsSocketFactory.defaultHttpsPortFor(port), bridge, webAssets, sec); }
    ClipboardSyncWebPortal(int port, ClipboardBridge bridge, WebAssets webAssets, File mediaDir, SecurityConfig sec) { this(port, ClipboardSyncHttpsSocketFactory.defaultHttpsPortFor(port), bridge, webAssets, sec, mediaDir); }
    ClipboardSyncWebPortal(int port, int httpsPort, ClipboardBridge bridge, WebAssets webAssets) { this(port, httpsPort, bridge, webAssets, SecurityConfig.disabled()); }
    ClipboardSyncWebPortal(int port, int httpsPort, ClipboardBridge bridge, WebAssets webAssets, SecurityConfig sec) { this(port, httpsPort, bridge, webAssets, sec, null); }
    ClipboardSyncWebPortal(int port, int httpsPort, ClipboardBridge bridge, WebAssets webAssets, SecurityConfig sec, File mediaDir) { this(port, httpsPort, bridge, webAssets, sec, mediaDir, null); }
    ClipboardSyncWebPortal(int port, int httpsPort, ClipboardBridge bridge, WebAssets webAssets, SecurityConfig sec, File mediaDir, WebClipboardPairingGuard guard) {
        this.requestedPort = port; this.requestedHttpsPort = httpsPort; this.bridge = bridge;
        this.webAssets = webAssets == null ? WebAssets.empty() : webAssets;
        this.securityConfig = sec == null ? SecurityConfig.disabled() : sec;
        this.mediaStore = new WebClipboardMediaStore(mediaDir == null ? null : new File(mediaDir, portalInstanceId));
        this.pairingGuard = guard == null ? new WebClipboardPairingGuard() : guard;
    }

    interface ClipboardBridge {
        void applyDesktopClipboard(String text);
        default void applyDesktopClipboardImage(byte[] imageBytes, String mimeType, String fileName) { throw new UnsupportedOperationException("Image clipboard apply is not supported"); }
    }

    interface WebAssets {
        byte[] read(String path) throws IOException;
        static WebAssets from(Context ctx) {
            Context app = ctx == null || ctx.getApplicationContext() == null ? ctx : ctx.getApplicationContext();
            if (app == null) return empty();
            AssetManager am = app.getAssets();
            return p -> {
                if (isBlank(p)) return null;
                try (InputStream in = am.open("web-clipboard/" + p)) { return readAllBytes(in); }
            };
        }
        static WebAssets empty() { return p -> null; }
    }

    public static final class SecurityConfig {
        private final boolean pairingRequired;
        private final String pairingCode, loopbackIngressToken;
        public SecurityConfig(boolean pairingRequired, String pairingCode) { this(pairingRequired, pairingCode, WebClipboardPreferences.DEFAULT_LOOPBACK_INGRESS_TOKEN); }
        public SecurityConfig(boolean pairingRequired, String pairingCode, String loopbackIngressToken) {
            this.pairingRequired = pairingRequired;
            this.pairingCode = WebClipboardPreferences.isValidPairingCode(pairingCode) ? pairingCode.trim() : "";
            this.loopbackIngressToken = loopbackIngressToken == null ? WebClipboardPreferences.DEFAULT_LOOPBACK_INGRESS_TOKEN : loopbackIngressToken;
        }
        static SecurityConfig disabled() { return new SecurityConfig(false, WebClipboardPreferences.DEFAULT_PAIRING_CODE, WebClipboardPreferences.DEFAULT_LOOPBACK_INGRESS_TOKEN); }
    }

    public static final class ConnectedClientSnapshot {
        public final String id, address, label, browser, agent;
        public final long connectedAtMs;
        ConnectedClientSnapshot(String id, String address, String label, String browser, String agent, long connectedAtMs) {
            this.id = id; this.address = address; this.label = label; this.browser = browser; this.agent = agent; this.connectedAtMs = connectedAtMs;
        }
    }

    void start() throws Exception {
        if (serverSocket != null && !serverSocket.isClosed()) return;
        synchronized (clientsLock) { revokedClientIds.clear(); }
        clientExecutor = new ThreadPoolExecutor(0, MAX_CONCURRENT_CONNECTIONS, 30L, TimeUnit.SECONDS, new SynchronousQueue<>(),
                r -> daemonThread(r, "ClipboardSyncWebPortalClient-" + clientThreadSeq.getAndIncrement()), new ThreadPoolExecutor.AbortPolicy());
        serverSocket = new ServerSocket();
        serverSocket.bind(new InetSocketAddress(requestedPort));
        stopped = false;
        acceptThread = daemonThread(() -> runAcceptLoop(serverSocket), "ClipboardSyncWebPortalHttp");
        try {
            httpsServerSocket = ClipboardSyncHttpsSocketFactory.createServerSocket(requestedHttpsPort);
            httpsAcceptThread = daemonThread(() -> runAcceptLoop(httpsServerSocket), "ClipboardSyncWebPortalHttps");
        } catch (Throwable t) {
            logInfo(LOG_PREFIX + " portal HTTPS unavailable: " + t.getClass().getSimpleName());
            closeQuietly(httpsServerSocket); httpsServerSocket = null; httpsAcceptThread = null;
        }
    }

    void stop() {
        stopped = true;
        ExecutorService exec = clientExecutor; clientExecutor = null;
        if (exec != null) exec.shutdownNow();
        closeQuietly(serverSocket); closeQuietly(httpsServerSocket);
        if (acceptThread != null) acceptThread.interrupt();
        Thread hb = clientHeartbeatThread; clientHeartbeatThread = null; if (hb != null) hb.interrupt();
        if (httpsAcceptThread != null) httpsAcceptThread.interrupt();
        List<EventClient> toClose;
        synchronized (clientsLock) { toClose = new ArrayList<>(eventClients); eventClients.clear(); }
        for (EventClient c : toClose) c.close();
        mediaStore.close();
    }

    int getPort() { return serverSocket == null ? 0 : serverSocket.getLocalPort(); }
    int getHttpsPort() { return httpsServerSocket == null ? 0 : httpsServerSocket.getLocalPort(); }
    String getPortalInstanceId() { return portalInstanceId; }
    public void setPairingBlockListener(WebClipboardPairingGuard.BlockListener l) { pairingGuard.setBlockListener(l); }
    public List<WebClipboardPairingGuard.ActiveBlock> getActivePairingBlocks() { return pairingGuard.activeBlocks(); }
    public List<ConnectedClientSnapshot> getConnectedClients() { synchronized (clientsLock) { return Collections.unmodifiableList(buildClientSnapshotsLocked()); } }

    public boolean kickClient(String id) {
        String cid = sanitizeClientId(id);
        if (isBlank(cid)) return false;
        List<EventClient> kicked = new ArrayList<>();
        synchronized (clientsLock) {
            for (Iterator<EventClient> it = eventClients.iterator(); it.hasNext(); ) {
                EventClient c = it.next();
                if (cid.equals(c.id)) { it.remove(); kicked.add(c); }
            }
            if (!kicked.isEmpty()) revokedClientIds.put(cid, Boolean.TRUE);
        }
        if (!kicked.isEmpty()) {
            stopClientHeartbeatThreadIfIdle();
            String frame = sse("kicked", "{\"ok\":true,\"reason\":\"manual\"}");
            for (EventClient c : kicked) { c.write(frame); c.close(); }
            broadcastClientsEvent();
        }
        return !kicked.isEmpty();
    }

    void clearPhoneClipboardState() { clearPhoneText(); clearPhoneImage(); mediaStore.clear(); }
    private void clearPhoneText() { latestPhoneClipboardText = ""; latestPhoneClipboardAtMs = 0L; }
    private void clearPhoneImage() { latestPhoneImage = null; latestPhoneImageAtMs = 0L; latestPhoneImageSha256 = ""; }

    void publishPhoneClipboard(String text) {
        if (!hasText(text)) return;
        long now = System.currentTimeMillis();
        if (webEchoSuppressor.shouldSuppressClipboardEvent(text, now)) return;
        if ("text".equals(latestPhoneKind) && text.equals(latestPhoneClipboardText) && now - latestPhoneClipboardAtMs <= DUP_WINDOW_MS) return;
        latestPhoneKind = "text"; latestPhoneClipboardText = text; latestPhoneClipboardAtMs = now; clearPhoneImage();
        broadcastClipboard(text, null, now, "phone", "Phone", null);
    }

    boolean publishPhoneClipboardImage(byte[] imageBytes, String mimeType, String fileName) {
        if (imageBytes == null || imageBytes.length == 0 || imageBytes.length > MAX_IMAGE_BYTES) return false;
        String mime = WebClipboardMediaStore.detectMimeType(imageBytes, mimeType);
        if (mime == null) return false;
        long now = System.currentTimeMillis(); String sha = WebClipboardMediaStore.sha256Hex(imageBytes);
        if (webImageEchoSuppressor.shouldSuppressClipboardEvent(sha, now)) return true;
        if ("image".equals(latestPhoneKind) && sha.equals(latestPhoneImageSha256) && now - latestPhoneImageAtMs <= DUP_WINDOW_MS) return true;
        WebClipboardMediaStore.MediaEntry entry;
        try { entry = mediaStore.put(imageBytes, mime, fileName); } catch (Throwable t) { return false; }
        latestPhoneKind = "image"; latestPhoneImage = entry; latestPhoneImageAtMs = now; latestPhoneImageSha256 = sha; clearPhoneText();
        broadcastClipboard("", entry, now, "phone", "Phone", null);
        return true;
    }

    private long publishWebClipboard(String text, String senderLabel, String clientId) {
        if (!hasText(text)) return 0L;
        latestWebClipboardText = text; latestWebClipboardAtMs = System.currentTimeMillis();
        webEchoSuppressor.markWebApplied(text, latestWebClipboardAtMs);
        broadcastClipboard(text, null, latestWebClipboardAtMs, "web", senderLabel, clientId);
        return latestWebClipboardAtMs;
    }

    private void broadcastClipboard(String text, WebClipboardMediaStore.MediaEntry img, long atMs, String source, String sender, String cid) {
        try {
            JSONObject p = new JSONObject().put("kind", img == null ? "text" : "image").put("text", img == null ? text : "").put("updatedAtMs", atMs).put("source", source);
            if (img != null) putImageMetadata(p, img);
            putIfNotBlank(p, "senderLabel", sender);
            putIfNotBlank(p, "clientId", cid);
            broadcastSse("clipboard", p.toString());
        } catch (Throwable ignored) {}
    }

    private static void putImageMetadata(JSONObject p, WebClipboardMediaStore.MediaEntry e) throws Exception {
        p.put("imageId", e.id).put("imageUrl", "/media/" + e.id).put("mimeType", e.mimeType).put("sizeBytes", e.sizeBytes);
        if (e.width > 0 && e.height > 0) p.put("width", e.width).put("height", e.height);
        putIfNotBlank(p, "fileName", e.fileName);
    }

    private static void putIfNotBlank(JSONObject p, String k, String v) throws Exception { if (!isBlank(v)) p.put(k, v); }
    private void broadcastSse(String event, String json) { removeFailedEventClients(writeFrameToClients(snapshotEventClients(), sse(event, json))); }
    private void broadcastClientsEvent() {
        String frame; List<EventClient> clients;
        synchronized (clientsLock) { frame = sse("clients", buildClientsPayloadLocked().toString()); clients = new ArrayList<>(eventClients); }
        removeFailedEventClients(writeFrameToClients(clients, frame));
    }
    private JSONObject buildClientsPayloadLocked() {
        try {
            JSONArray arr = new JSONArray();
            for (ConnectedClientSnapshot c : buildClientSnapshotsLocked()) {
                JSONObject item = new JSONObject().put("id", c.id).put("address", c.address).put("label", c.label).put("connectedAtMs", c.connectedAtMs);
                putIfNotBlank(item, "browser", c.browser); putIfNotBlank(item, "agent", c.agent);
                arr.put(item);
            }
            return new JSONObject().put("clients", arr);
        } catch (Throwable t) { try { return new JSONObject().put("clients", new JSONArray()); } catch (Throwable ignored) { return new JSONObject(); } }
    }

    private List<ConnectedClientSnapshot> buildClientSnapshotsLocked() {
        Map<String, Integer> totals = new HashMap<>(), seen = new HashMap<>();
        for (EventClient c : eventClients) totals.put(c.address, totals.getOrDefault(c.address, 0) + 1);
        List<ConnectedClientSnapshot> out = new ArrayList<>(eventClients.size());
        for (EventClient c : eventClients) {
            int idx = seen.getOrDefault(c.address, 0) + 1;
            seen.put(c.address, idx);
            out.add(new ConnectedClientSnapshot(c.id, c.address, totals.getOrDefault(c.address, 0) > 1 ? c.address + " #" + idx : c.address, c.browser, c.agent, c.connectedAtMs));
        }
        return out;
    }

    private List<EventClient> snapshotEventClients() { synchronized (clientsLock) { return new ArrayList<>(eventClients); } }
    private List<EventClient> writeFrameToClients(List<EventClient> clients, String frame) {
        if (clients == null || clients.isEmpty()) return Collections.emptyList();
        List<EventClient> failed = new ArrayList<>();
        for (EventClient c : clients) if (!c.write(frame)) failed.add(c);
        return failed;
    }
    private void removeFailedEventClients(List<EventClient> failed) {
        if (failed == null || failed.isEmpty()) return;
        List<EventClient> removed = new ArrayList<>();
        synchronized (clientsLock) { for (EventClient c : failed) if (eventClients.remove(c)) removed.add(c); }
        stopClientHeartbeatThreadIfIdle(); for (EventClient c : removed) c.close();
    }
    private static String sse(String event, String data) { return "event: " + event + "\r\ndata: " + data + "\r\n\r\n"; }
    private void runClientHeartbeatLoop() {
        Thread self = Thread.currentThread();
        try {
            while (!stopped) {
                sleepQuietly(HEARTBEAT_MS); if (stopped) return;
                List<EventClient> clients = snapshotEventClients();
                if (clients.isEmpty()) { stopClientHeartbeatThreadIfIdle(); return; }
                List<EventClient> failed = writeFrameToClients(clients, ": heartbeat\r\n\r\n");
                removeFailedEventClients(failed);
                synchronized (clientsLock) { if (eventClients.isEmpty()) return; }
                if (!failed.isEmpty()) broadcastClientsEvent();
            }
        } finally { synchronized (clientsLock) { if (clientHeartbeatThread == self) clientHeartbeatThread = null; } }
    }
    private void runAcceptLoop(ServerSocket ss) {
        while (!stopped) {
            try {
                Socket s = ss.accept(); ExecutorService exec = clientExecutor;
                if (exec == null || exec.isShutdown()) { closeQuietly(s); continue; }
                try { exec.execute(() -> handleClient(s)); } catch (RejectedExecutionException rejected) { closeQuietly(s); }
            } catch (Throwable ignored) { if (!stopped) sleepQuietly(100L); }
        }
    }

    private void handleClient(Socket socket) {
        try {
            socket.setSoTimeout(10_000);
            String requestLine = readHttpLine(socket.getInputStream());
            if (isBlank(requestLine)) { closeQuietly(socket); return; }
            Request req = readRequest(requestLine, socket.getInputStream(), socket);
            if (req.headersTooLarge) { writeError(socket, 431, "Request Header Fields Too Large", "headers_too_large"); return; }
            if (req.bodyTooLarge) { writeError(socket, 413, "Payload Too Large", "payload_too_large"); return; }
            if (requiresActiveClientSession(req) && isRevokedClientId(requestClientId(req))) { writeError(socket, 401, "Unauthorized", "client_revoked"); return; }
            if ("GET".equals(req.method) && handlePublicGet(socket, req)) return;
            if (requiresPairing(req, socket)) {
                WebClipboardPairingGuard.Decision d = pairingDecision(req, socket);
                if (d.isBlocked()) {
                    int retry = Math.max(1, d.retryAfterSeconds());
                    writeResponse(socket, 429, "Too Many Requests", JSON_UTF8, ("{\"ok\":false,\"error\":\"pairing_blocked\",\"retryAfterSeconds\":" + retry + "}").getBytes(StandardCharsets.UTF_8), "Retry-After: " + retry + "\r\n");
                    return;
                }
                if (!d.isAuthorized()) { writeError(socket, 401, "Unauthorized", "pairing_required"); return; }
            }
            if (!routeAuthenticated(socket, req)) writeError(socket, 404, "Not Found", "not_found");
        } catch (Throwable ignored) { closeQuietly(socket); }
    }

    private boolean handlePublicGet(Socket s, Request req) throws Exception {
        if ("/".equals(req.path)) { writeAssetResponse(s, "index.html", "text/html; charset=utf-8", INDEX_HTML.getBytes(StandardCharsets.UTF_8)); return true; }
        if (req.path.startsWith("/assets/") || "/favicon.svg".equals(req.path) || "/icons.svg".equals(req.path)) {
            writeAssetResponse(s, req.path.substring(1), contentTypeForPath(req.path), null); return true;
        }
        if ("/status".equals(req.path)) { writeJson(s, 200, "OK", buildStatusJson(req, s)); return true; }
        return false;
    }

    private boolean routeAuthenticated(Socket s, Request req) throws Exception {
        if ("GET".equals(req.method)) {
            if ("/events".equals(req.path)) { attachEventClient(s, req.header("user-agent"), req.query("clientId")); return true; }
            if ("/state".equals(req.path)) { writeJson(s, 200, "OK", buildLatestStateJson()); return true; }
            if (req.path.startsWith("/media/")) { handleMediaGet(s, req.path.substring("/media/".length())); return true; }
            if ("/clients".equals(req.path)) { synchronized (clientsLock) { writeJson(s, 200, "OK", buildClientsPayloadLocked().toString()); } return true; }
        } else if ("POST".equals(req.method)) {
            if ("/clipboard".equals(req.path)) { handleClipboardPost(s, req.body); return true; }
            if ("/clipboard-image".equals(req.path)) { handleClipboardImagePost(s, req); return true; }
            if ("/clear".equals(req.path)) { clearPhoneClipboardState(); writeJson(s, 200, "OK", "{\"ok\":true}"); return true; }
            if ("/clients/kick".equals(req.path)) { handleKickClientPost(s, req.body); return true; }
            if ("/phone-clipboard".equals(req.path)) { handlePhoneClipboardIngressPost(s, req); return true; }
            if ("/phone-clipboard-image".equals(req.path)) { handlePhoneClipboardImageIngressPost(s, req); return true; }
        }
        return false;
    }

    private Request readRequest(String requestLine, InputStream input, Socket socket) throws Exception {
        String[] parts = requestLine.split(" ");
        Request req = new Request();
        req.method = parts.length > 0 ? parts[0].toUpperCase(Locale.US) : "";
        req.path = parts.length > 1 ? parts[1] : "/";
        if (requestLine.length() > MAX_LINE_LEN || requestLine.length() + 2 > MAX_REQUEST_HEADER_BYTES) { req.headersTooLarge = true; return req; }
        int qIdx = req.path.indexOf('?');
        if (qIdx >= 0) { req.query = parseQuery(req.path.substring(qIdx + 1)); req.path = req.path.substring(0, qIdx); }
        long contentLength = 0L;
        int headerCount = 0, totalBytes = requestLine.length() + 2;
        String line;
        while ((line = readHttpLine(input)) != null && !line.isEmpty()) {
            if (line.length() > MAX_LINE_LEN || ++headerCount > MAX_REQUEST_HEADERS
                    || (totalBytes += line.length() + 2) > MAX_REQUEST_HEADER_BYTES) { req.headersTooLarge = true; return req; }
            int sep = line.indexOf(':');
            if (sep <= 0) continue;
            String name = line.substring(0, sep).trim(), val = line.substring(sep + 1).trim();
            if (!isBlank(name)) req.headers.put(name.toLowerCase(Locale.US), val);
            if ("content-length".equalsIgnoreCase(name)) contentLength = parseContentLengthLong(val);
        }
        boolean bin = "POST".equals(req.method) && ("/clipboard-image".equals(req.path) || "/phone-clipboard-image".equals(req.path));
        if (contentLength > 0L) {
            if (!canAcceptRequestBody(req, socket, contentLength)) return req;
            if (contentLength > (bin ? MAX_IMAGE_BYTES : MAX_BODY_BYTES)) { req.bodyTooLarge = true; return req; }
            if (bin && socket != null) socket.setSoTimeout(IMAGE_TIMEOUT_MS);
            byte[] bytes = new byte[(int) contentLength];
            int read = 0, c;
            while (read < bytes.length && (c = input.read(bytes, read, bytes.length - read)) >= 0) read += c;
            if (read != bytes.length) {
                req.bodyIncomplete = true;
                byte[] trunc = new byte[read];
                System.arraycopy(bytes, 0, trunc, 0, read);
                bytes = trunc;
            }
            req.rawBody = bytes;
            req.body = bin ? "" : new String(bytes, StandardCharsets.UTF_8);
        }
        return req;
    }

    private boolean canAcceptRequestBody(Request req, Socket socket, long len) {
        if (!"POST".equals(req.method)) return false;
        if ("/phone-clipboard".equals(req.path) || "/phone-clipboard-image".equals(req.path)) return isLoopback(socket) && isLoopbackIngressAuthorized(req);
        boolean jsonOrForm = "/clipboard".equals(req.path) || "/clients/kick".equals(req.path), bin = "/clipboard-image".equals(req.path);
        if ((!jsonOrForm && !bin) || isRevokedClientId(requestHeaderOrQueryClientId(req))) return false;
        if (!requiresPairing(req, socket)) return true;
        if (!isBlank(suppliedHeaderOrQueryPairingCode(req))) return pairingDecision(req, socket).isAuthorized();
        WebClipboardPairingGuard.Decision probe = pairingGuard.authorize(socket == null ? null : socket.getInetAddress(), securityConfig.pairingCode, "");
        if (probe.isBlocked()) { req.pairingDecision = probe; return false; }
        return !bin && len <= MAX_UNAUTHENTICATED_BODY_BYTES;
    }

    private Map<String, String> parseQuery(String q) {
        Map<String, String> res = new HashMap<>();
        if (isBlank(q)) return res;
        for (String pair : q.split("&")) {
            int sep = pair.indexOf('=');
            if (sep > 0) {
                String k = decodeUtf8(pair.substring(0, sep));
                if (!isBlank(k)) res.put(k, decodeUtf8(pair.substring(sep + 1)));
            }
        }
        return res;
    }

    private boolean requiresPairing(Request req, Socket socket) {
        if (!securityConfig.pairingRequired) return false;
        if ("POST".equals(req.method) && ("/phone-clipboard".equals(req.path) || "/phone-clipboard-image".equals(req.path)) && isLoopback(socket)) return false;
        return requiresActiveClientSession(req) || "/phone-clipboard".equals(req.path) || "/phone-clipboard-image".equals(req.path);
    }

    private WebClipboardPairingGuard.Decision pairingDecision(Request req, Socket socket) {
        if (req.pairingDecision == null) {
            req.pairingDecision = pairingGuard.authorize(socket == null ? null : socket.getInetAddress(), securityConfig.pairingCode, suppliedPairingCode(req));
        }
        return req.pairingDecision;
    }

    private String suppliedHeaderOrQueryPairingCode(Request req) { return firstNonBlank(req.query("code"), req.query("pairingCode"), req.header("x-pairing-code")); }
    private String suppliedPairingCode(Request req) { return firstNonBlank(suppliedHeaderOrQueryPairingCode(req), extractField(req.body, "code"), extractField(req.body, "pairingCode")); }

    private boolean isLoopbackIngressAuthorized(Request request) {
        String expectedToken = securityConfig.loopbackIngressToken;
        String suppliedToken = request == null ? "" : request.header("x-loopback-ingress-token");
        return ClipboardSyncLoopbackAuth.tokenMatches(expectedToken, suppliedToken);
    }

    private String readHttpLine(InputStream input) throws Exception {
        StringBuilder b = new StringBuilder();
        int cur; boolean saw = false;
        while ((cur = input.read()) >= 0) {
            saw = true;
            if (cur == '\n') break;
            if (cur != '\r') b.append((char) cur);
            if (b.length() > MAX_LINE_LEN) break;
        }
        return !saw && b.length() == 0 ? null : b.toString();
    }

    private void handleClipboardPost(Socket socket, String body) throws Exception {
        String text = extractField(body, "text");
        if (!hasText(text)) { writeError(socket, 400, "Bad Request", "empty_text"); return; }
        String cid = sanitizeClientId(extractField(body, "clientId")), mid = sanitizeClientId(extractField(body, "messageId"));
        try { bridge.applyDesktopClipboard(text); }
        catch (Throwable t) { writeJson(socket, 500, "Internal Server Error", buildAckJson(false, mid, cid, "failed", 0L, "apply_failed")); return; }
        String ack = buildAckJson(true, mid, cid, "applied", publishWebClipboard(text, senderLabelFor(socket), cid), "");
        broadcastSse("ack", ack); writeJson(socket, 200, "OK", ack);
    }
    private void handleKickClientPost(Socket s, String body) throws Exception {
        String cid = extractField(body, "id");
        writeJson(s, 200, "OK", new JSONObject().put("ok", true).put("kicked", kickClient(cid)).put("id", sanitizeClientId(cid)).toString());
    }

    private void handleClipboardImagePost(Socket socket, Request req) throws Exception {
        byte[] raw = validateIncomingImageBody(socket, req);
        if (raw == null) return;
        String mime = WebClipboardMediaStore.detectMimeType(raw, req.header("content-type"));
        if (mime == null) { writeError(socket, 415, "Unsupported Media Type", "unsupported_image_type"); return; }
        String cid = requestClientId(req), mid = sanitizeClientId(firstNonBlank(req.query("messageId"), req.header("x-message-id"), ""));
        String fn = firstNonBlank(req.query("fileName"), req.header("x-file-name"), "");
        WebClipboardMediaStore.MediaEntry entry;
        try { entry = mediaStore.put(raw, mime, fn); }
        catch (Throwable t) { writeJson(socket, 500, "Internal Server Error", buildAckJson(false, mid, cid, "failed", 0L, "store_failed")); return; }
        long at = System.currentTimeMillis();
        webImageEchoSuppressor.markWebApplied(entry.sha256, at);
        try { bridge.applyDesktopClipboardImage(raw, entry.mimeType, entry.fileName); }
        catch (Throwable t) { writeJson(socket, 500, "Internal Server Error", buildAckJson(false, mid, cid, "failed", 0L, "apply_failed")); return; }
        broadcastClipboard("", entry, at, "web", senderLabelFor(socket), cid);
        String ack = buildImageAckJson(true, mid, cid, "applied", at, "", entry);
        broadcastSse("ack", ack); writeJson(socket, 200, "OK", ack);
    }

    private byte[] validateIncomingImageBody(Socket socket, Request req) throws Exception {
        if (req != null && req.bodyIncomplete) { writeError(socket, 400, "Bad Request", "incomplete_image"); return null; }
        byte[] raw = req == null ? null : req.rawBody;
        if (raw == null || raw.length == 0) { writeError(socket, 400, "Bad Request", "empty_image"); return null; }
        return raw;
    }

    private void handleMediaGet(Socket socket, String id) throws Exception {
        WebClipboardMediaStore.MediaEntry e = mediaStore.get(id); byte[] b = e == null ? null : mediaStore.readBytes(id);
        if (e == null || b == null) writeError(socket, 404, "Not Found", "media_not_found");
        else writeResponse(socket, 200, "OK", e.mimeType, b, "");
    }

    private void handlePhoneClipboardImageIngressPost(Socket socket, Request req) throws Exception {
        if (!checkLoopbackAuthorized(socket, req)) return;
        byte[] raw = validateIncomingImageBody(socket, req);
        if (raw == null) return;
        String mime = req.header("content-type");
        if (WebClipboardMediaStore.detectMimeType(raw, mime) == null) { writeError(socket, 415, "Unsupported Media Type", "unsupported_image_type"); return; }
        String fn = firstNonBlank(req.header("x-file-name"), req.query("fileName"), "");
        if (!publishPhoneClipboardImage(raw, mime, fn)) writeError(socket, 500, "Internal Server Error", "image_publish_failed");
        else writeJson(socket, 200, "OK", "{\"ok\":true}");
    }

    private void handlePhoneClipboardIngressPost(Socket socket, Request req) throws Exception {
        if (!checkLoopbackAuthorized(socket, req)) return;
        String text = extractField(req.body, "text");
        if (!hasText(text)) writeError(socket, 400, "Bad Request", "empty_text");
        else { publishPhoneClipboard(text); writeJson(socket, 200, "OK", "{\"ok\":true}"); }
    }
    private boolean checkLoopbackAuthorized(Socket socket, Request req) throws Exception {
        if (!isLoopback(socket)) { writeError(socket, 403, "Forbidden", "loopback_required"); return false; }
        if (!isLoopbackIngressAuthorized(req)) { writeError(socket, 403, "Forbidden", "invalid_loopback_token"); return false; }
        return true;
    }
    private String buildLatestStateJson() {
        try {
            JSONObject p = new JSONObject();
            if ("image".equals(latestPhoneKind) && latestPhoneImage != null) {
                p.put("kind", "image").put("text", "").put("updatedAtMs", Math.max(0L, latestPhoneImageAtMs)); putImageMetadata(p, latestPhoneImage);
            } else {
                String t = latestPhoneClipboardText == null ? "" : latestPhoneClipboardText;
                if (!t.isEmpty()) p.put("kind", "text");
                p.put("text", t).put("updatedAtMs", Math.max(0L, latestPhoneClipboardAtMs));
            }
            return p.toString();
        } catch (Throwable ignored) { return "{\"text\":\"\",\"updatedAtMs\":0}"; }
    }
    private boolean requiresActiveClientSession(Request req) {
        if (req == null) return false;
        String p = req.path;
        return "/status".equals(p) || "/events".equals(p) || "/state".equals(p) || "/clipboard".equals(p)
                || "/clipboard-image".equals(p) || "/clear".equals(p) || "/clients".equals(p) || "/clients/kick".equals(p) || p.startsWith("/media/");
    }

    private String buildStatusJson(Request request, Socket socket) {
        WebClipboardPairingGuard.Decision decision = securityConfig.pairingRequired ? pairingDecision(request, socket) : null;
        boolean authorized = decision == null || decision.isAuthorized();
        synchronized (clientsLock) {
            try {
                JSONObject p = new JSONObject().put("ok", true).put("pairingRequired", securityConfig.pairingRequired)
                        .put("pairingVerified", authorized)
                        .put("codeLength", WebClipboardPairingCodePolicy.advertisedLength(securityConfig.pairingCode));
                if (decision != null && decision.isBlocked()) {
                    p.put("pairingBlocked", true).put("retryAfterSeconds", Math.max(1, decision.retryAfterSeconds()));
                }
                p.put("httpPort", getPort()).put("httpsPort", getHttpsPort()).put("clients",
                        authorized || !securityConfig.pairingRequired ? buildClientsPayloadLocked().optJSONArray("clients") : new JSONArray());
                String proof = loopbackProofForStatusRequest(request, socket);
                if (!proof.isEmpty()) p.put(ClipboardSyncLoopbackAuth.PROOF_FIELD, proof);
                return p.toString();
            } catch (Throwable ignored) { return "{\"ok\":false,\"pairingRequired\":true,\"pairingVerified\":false,\"codeLength\":4,\"clients\":[]}"; }
        }
    }

    private String loopbackProofForStatusRequest(Request req, Socket socket) {
        return req == null || !isLoopback(socket) ? "" : ClipboardSyncLoopbackAuth.proof(securityConfig.loopbackIngressToken, req.query(ClipboardSyncLoopbackAuth.CHALLENGE_QUERY));
    }

    private String buildAckJson(boolean ok, String mid, String cid, String status, long atMs, String err) {
        return buildImageAckJson(ok, mid, cid, status, atMs, err, null);
    }

    private String buildImageAckJson(boolean ok, String mid, String cid, String status, long atMs, String err, WebClipboardMediaStore.MediaEntry img) {
        try {
            JSONObject p = new JSONObject().put("ok", ok).put("status", status);
            putIfNotBlank(p, "messageId", mid); putIfNotBlank(p, "clientId", cid);
            if (atMs > 0L) p.put("appliedAtMs", atMs);
            putIfNotBlank(p, "error", err);
            if (img != null) { p.put("kind", "image"); putImageMetadata(p, img); }
            return p.toString();
        } catch (Throwable ignored) { return ok ? "{\"ok\":true,\"status\":\"applied\"}" : "{\"ok\":false,\"status\":\"failed\"}"; }
    }

    private String requestHeaderOrQueryClientId(Request req) { return req == null ? "" : firstNonBlank(sanitizeClientId(req.query("clientId")), sanitizeClientId(req.header("x-client-id")), ""); }
    private String requestClientId(Request req) { String hq = requestHeaderOrQueryClientId(req); return !isBlank(hq) || req == null ? hq : sanitizeClientId(extractField(req.body, "clientId")); }
    private static String firstNonBlank(String a, String b, String c) { return !isBlank(a) ? a : (!isBlank(b) ? b : c); }

    private String extractField(String body, String name) {
        if (isBlank(body)) return "";
        try { return new JSONObject(body).optString(name, ""); }
        catch (Throwable ignored) {
            for (String pair : body.split("&")) { int sep = pair.indexOf('='); if (sep > 0 && name.equals(pair.substring(0, sep))) return decodeUtf8(pair.substring(sep + 1)); }
            return "";
        }
    }
    private static String decodeUtf8(String v) { try { return URLDecoder.decode(v, "UTF-8"); } catch (UnsupportedEncodingException e) { throw new IllegalStateException(e); } }
    private String sanitizeClientId(String value) {
        if (value == null) return "";
        String n = value.trim(); if (n.isEmpty()) return "";
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n.length() && b.length() < 96; i++) {
            char c = n.charAt(i); if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.' || c == ':') b.append(c);
        }
        return b.toString();
    }
    private boolean isRevokedClientId(String cid) { if (isBlank(cid)) return false; synchronized (clientsLock) { return revokedClientIds.get(cid) != null; } }
    private String senderLabelFor(Socket s) { String addr = s == null || s.getInetAddress() == null ? null : s.getInetAddress().getHostAddress(); return isBlank(addr) ? "unknown" : addr; }
    private String browserLabelFor(String ua) {
        if (isBlank(ua)) return "Browser";
        String n = ua.toLowerCase(Locale.US);
        if (n.contains("edg/") || n.contains("edge/")) return "Edge"; if (n.contains("firefox/")) return "Firefox";
        if (n.contains("opr/") || n.contains("opera/")) return "Opera"; if (n.contains("samsungbrowser/")) return "Samsung Internet";
        if (n.contains("chrome/") || n.contains("crios/")) return "Chrome";
        return (n.contains("android") && n.contains("version/") && n.contains("safari/")) ? "Android Browser" : (n.contains("safari/") ? "Safari" : "Browser");
    }
    private void writeAssetResponse(Socket socket, String assetPath, String contentType, byte[] fallback) throws Exception {
        byte[] bytes = null; try { bytes = webAssets.read(assetPath); } catch (Throwable ignored) {}
        if (bytes == null) { if (fallback == null) { writeError(socket, 404, "Not Found", "asset_not_found"); return; } bytes = fallback; }
        writeResponse(socket, 200, "OK", contentType, bytes, "");
    }
    private void attachEventClient(Socket socket, String userAgent, String requestedId) throws Exception {
        String reqId = sanitizeClientId(requestedId);
        synchronized (clientsLock) {
            boolean replaces = !isBlank(reqId) && eventClients.stream().anyMatch(c -> reqId.equals(c.id));
            if (!replaces && eventClients.size() >= MAX_EVENT_CLIENTS) { writeError(socket, 503, "Service Unavailable", "too_many_clients"); return; }
        }
        socket.setSoTimeout(0); socket.setKeepAlive(true); socket.setTcpNoDelay(true);
        BufferedWriter w = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        w.write("HTTP/1.1 200 OK\r\nContent-Type: text/event-stream; charset=utf-8\r\nCache-Control: no-cache, no-transform\r\nX-Accel-Buffering: no\r\nConnection: keep-alive\r\n\r\n"); w.flush();
        String clientId; synchronized (clientsLock) { clientId = !isBlank(reqId) ? reqId : "web-" + nextEventClientId++; }
        EventClient client = new EventClient(clientId, senderLabelFor(socket), browserLabelFor(userAgent), userAgent == null ? "" : userAgent, System.currentTimeMillis(), socket, w);
        if (!client.write(": connected\r\nretry: 1500\r\n\r\n") || !client.write(sse("meta", buildPortalMetaJson(client).toString()))) { client.close(); return; }
        List<EventClient> replaced = new ArrayList<>(); boolean overflow = false;
        synchronized (clientsLock) {
            for (Iterator<EventClient> it = eventClients.iterator(); it.hasNext(); ) { EventClient e = it.next(); if (client.id.equals(e.id)) { it.remove(); replaced.add(e); } }
            if (eventClients.size() >= MAX_EVENT_CLIENTS) overflow = true;
            else {
                eventClients.add(client);
                if (clientHeartbeatThread == null || !clientHeartbeatThread.isAlive()) clientHeartbeatThread = daemonThread(this::runClientHeartbeatLoop, "ClipboardSyncWebPortalHeartbeat");
            }
        }
        for (EventClient r : replaced) r.close();
        if (overflow) { client.close(); return; }
        broadcastClientsEvent();
    }
    private void stopClientHeartbeatThreadIfIdle() {
        Thread toInterrupt = null;
        synchronized (clientsLock) {
            if (!eventClients.isEmpty() || clientHeartbeatThread == null) return;
            Thread cur = clientHeartbeatThread; clientHeartbeatThread = null; if (cur != Thread.currentThread()) toInterrupt = cur;
        }
        if (toInterrupt != null) toInterrupt.interrupt();
    }
    private JSONObject buildPortalMetaJson(EventClient client) {
        JSONObject p = new JSONObject();
        try {
            p.put("portalInstanceId", portalInstanceId).put("clientId", client.id).put("connectedAtMs", client.connectedAtMs);
            if (getPort() > 0) p.put("httpPort", getPort()); if (getHttpsPort() > 0) p.put("httpsPort", getHttpsPort());
        } catch (Throwable ignored) {}
        return p;
    }
    private void writeError(Socket s, int status, String reason, String error) throws Exception { writeJson(s, status, reason, "{\"ok\":false,\"error\":\"" + error + "\"}"); }
    private void writeJson(Socket s, int status, String reason, String body) throws Exception { writeResponse(s, status, reason, JSON_UTF8, body.getBytes(StandardCharsets.UTF_8), ""); }
    private void writeResponse(Socket s, int status, String reason, String contentType, byte[] bytes, String extraHeaders) throws Exception {
        BufferedWriter w = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
        w.write("HTTP/1.1 " + status + " " + reason + "\r\nContent-Type: " + contentType + "\r\nContent-Length: " + bytes.length
                + "\r\nX-Content-Type-Options: nosniff\r\nCache-Control: no-store\r\nPragma: no-cache\r\nExpires: 0\r\n" + extraHeaders + "Connection: close\r\n\r\n");
        w.flush(); s.getOutputStream().write(bytes); s.getOutputStream().flush(); closeQuietly(s);
    }
    private static byte[] readAllBytes(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(); byte[] buf = new byte[8192]; int r;
        while ((r = in.read(buf)) >= 0) out.write(buf, 0, r);
        return out.toByteArray();
    }

    private static String contentTypeForPath(String p) {
        String n = p == null ? "" : p.toLowerCase(Locale.US);
        if (n.endsWith(".html")) return "text/html; charset=utf-8"; if (n.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (n.endsWith(".css")) return "text/css; charset=utf-8"; if (n.endsWith(".svg")) return "image/svg+xml; charset=utf-8";
        return n.endsWith(".woff2") ? "font/woff2" : (n.endsWith(".png") ? "image/png" : (n.endsWith(".jpg") || n.endsWith(".jpeg") ? "image/jpeg" : "application/octet-stream"));
    }

    private static long parseContentLengthLong(String val) {
        String t = val == null ? "" : val.trim();
        if (t.isEmpty()) return 0L;
        for (int i = 0; i < t.length(); i++) if (t.charAt(i) < '0' || t.charAt(i) > '9') return 0L;
        try { return Long.parseLong(t); } catch (NumberFormatException e) { return Long.MAX_VALUE; }
    }

    private static boolean isLoopback(Socket s) { return s != null && s.getInetAddress() != null && s.getInetAddress().isLoopbackAddress(); }
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private static boolean hasText(String s) { return s != null && !s.isEmpty(); }
    private static Thread daemonThread(Runnable r, String name) { Thread t = new Thread(r, name); t.setDaemon(true); t.start(); return t; }
    private static void sleepQuietly(long ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }
    private static void closeQuietly(AutoCloseable c) { if (c != null) try { c.close(); } catch (Throwable ignored) {} }
    private static void logInfo(String msg) { try { Log.i(TAG, msg); } catch (Throwable ignored) {} }

    private static final class Request {
        String method = "", path = "/", body = "";
        byte[] rawBody = new byte[0];
        Map<String, String> headers = new HashMap<>(), query = new HashMap<>();
        boolean headersTooLarge, bodyTooLarge, bodyIncomplete;
        WebClipboardPairingGuard.Decision pairingDecision;
        String header(String k) { String v = k == null ? null : headers.get(k.toLowerCase(Locale.US)); return v == null ? "" : v; }
        String query(String k) { String v = k == null ? null : query.get(k); return v == null ? "" : v; }
    }

    private static final class EventClient {
        private final String id, address, browser, agent;
        private final long connectedAtMs;
        private final Socket socket;
        private final BufferedWriter writer;
        private final Object writeLock = new Object();

        EventClient(String id, String address, String browser, String agent, long connectedAtMs, Socket socket, BufferedWriter writer) {
            this.id = id; this.address = address; this.browser = browser; this.agent = agent;
            this.connectedAtMs = connectedAtMs; this.socket = socket; this.writer = writer;
        }
        boolean write(String frame) { synchronized (writeLock) { try { writer.write(frame); writer.flush(); return true; } catch (Throwable t) { return false; } } }
        void close() { synchronized (writeLock) { closeQuietly(writer); closeQuietly(socket); } }
    }

    private static final String INDEX_HTML = "<!doctype html><html lang=\"zh-Hant\"><head><meta charset=\"utf-8\">"
            + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"><title>Clipboard</title><style>"
            + ":root{color-scheme:light;--ink:rgba(19,31,45,.92);--muted:rgba(31,49,68,.68);--line:rgba(255,255,255,.46);--glass:rgba(238,250,255,.48);--glass-strong:rgba(255,255,255,.66);--blue:#147eea;--blue-soft:rgba(20,126,234,.15);--red:#e23d60;--green:#29a676;font-family:ui-rounded,\"SF Pro Rounded\",\"SF Pro Display\",\"Avenir Next\",\"Noto Sans TC\",\"Microsoft JhengHei\",sans-serif;}"
            + "*{box-sizing:border-box}body{min-height:100dvh;margin:0;display:grid;place-items:center;color:var(--ink);background:radial-gradient(circle at 24% 20%,rgba(181,243,255,.92),transparent 34%),radial-gradient(circle at 70% 76%,rgba(105,139,255,.58),transparent 34%),linear-gradient(135deg,#edf8ff 0%,#84cff8 46%,#789dea 100%);overflow-x:hidden}body::before{content:\"\";position:fixed;inset:-20%;background:radial-gradient(circle at 10% 80%,rgba(162,250,214,.44),transparent 26%),radial-gradient(circle at 92% 22%,rgba(255,255,255,.56),transparent 20%);filter:blur(18px);animation:drift 12s ease-in-out infinite alternate}"
            + "main{position:relative;width:min(920px,calc(100vw - 28px));min-height:min(760px,calc(100dvh - 28px));padding:28px;border:1px solid rgba(255,255,255,.48);border-radius:42px;background:linear-gradient(145deg,rgba(177,227,250,.72),rgba(126,169,231,.64));box-shadow:0 30px 80px rgba(29,60,107,.34),inset 0 1px 0 rgba(255,255,255,.58);backdrop-filter:blur(30px) saturate(1.28);-webkit-backdrop-filter:blur(30px) saturate(1.28);overflow:hidden}.topbar,.grid,.dock{position:relative;z-index:1}.topbar{display:flex;justify-content:space-between;gap:18px;align-items:center;margin-bottom:24px}"
            + ".eyebrow{margin:0 0 6px;color:var(--muted);font-size:13px;font-weight:800;letter-spacing:.18em;text-transform:uppercase}h1{margin:0;font-size:clamp(30px,5vw,52px);line-height:.95;letter-spacing:-.06em}.status{display:flex;align-items:center;gap:10px;min-height:44px;padding:10px 14px;border-radius:999px;background:rgba(255,255,255,.42);border:1px solid var(--line);font-weight:800;box-shadow:inset 0 1px 0 rgba(255,255,255,.42)}.dot{width:10px;height:10px;border-radius:999px;background:var(--red);box-shadow:0 0 0 6px rgba(226,61,96,.13)}.dot.online{background:var(--green);box-shadow:0 0 0 6px rgba(41,166,118,.14)}"
            + ".grid{display:grid;grid-template-columns:1.05fr .95fr;gap:22px}.card{min-height:210px;padding:24px;border-radius:30px;background:linear-gradient(180deg,var(--glass-strong),var(--glass));border:1px solid var(--line);box-shadow:0 18px 44px rgba(72,121,170,.16),inset 0 1px 0 rgba(255,255,255,.66);backdrop-filter:blur(22px) saturate(1.2);-webkit-backdrop-filter:blur(22px) saturate(1.2);animation:rise .52s ease-out both}.card:nth-child(2){animation-delay:.06s}.card:nth-child(3){animation-delay:.12s}.card:nth-child(4){animation-delay:.18s}.card.large{grid-row:span 2}.card-header{display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:16px}.title{font-size:22px;font-weight:900;letter-spacing:-.03em}.metric{color:var(--blue);font-size:22px;font-weight:900}"
            + "textarea,.clip-view{width:100%;min-height:214px;padding:16px;resize:vertical;border:1px solid rgba(255,255,255,.58);border-radius:22px;outline:none;color:var(--ink);background:rgba(255,255,255,.38);box-shadow:inset 0 1px 18px rgba(86,145,191,.14);font:600 16px/1.55 ui-rounded,\"SF Pro Rounded\",\"Noto Sans TC\",sans-serif}textarea:focus{border-color:rgba(20,126,234,.55);box-shadow:0 0 0 5px var(--blue-soft),inset 0 1px 18px rgba(86,145,191,.14)}.clip-view{white-space:pre-wrap;overflow-wrap:anywhere}.hint{margin:12px 0 0;color:var(--muted);font-size:14px;line-height:1.45}.actions{display:flex;flex-wrap:wrap;gap:10px;margin-top:14px}"
            + "button{min-height:44px;padding:0 16px;border:0;border-radius:16px;color:white;background:linear-gradient(180deg,#299bff,#0976dc);box-shadow:0 10px 20px rgba(12,109,210,.24),inset 0 1px 0 rgba(255,255,255,.38);font-weight:900;cursor:pointer;transition:transform .18s ease,filter .18s ease}button.secondary{color:var(--ink);background:rgba(255,255,255,.55)}button:active{transform:scale(.97)}.dock{display:flex;align-items:center;justify-content:space-between;gap:14px;margin:28px -28px -28px;padding:20px 32px;color:rgba(255,255,255,.95);background:rgba(53,82,122,.36);border-top:1px solid rgba(255,255,255,.28);font-size:18px;font-weight:900;text-shadow:0 1px 10px rgba(20,45,75,.32)}.dock small{font-size:13px;opacity:.78}"
            + "@keyframes rise{from{opacity:0;transform:translateY(14px) scale(.985)}to{opacity:1;transform:none}}@keyframes drift{from{transform:translate3d(-2%,-1%,0) rotate(-2deg)}to{transform:translate3d(2%,1%,0) rotate(2deg)}}@media(max-width:760px){main{padding:18px;border-radius:30px}.topbar{align-items:flex-start;flex-direction:column}.grid{grid-template-columns:1fr}.card.large{grid-row:auto}.dock{margin:18px -18px -18px;padding:18px;flex-direction:column;align-items:flex-start}}@media(prefers-reduced-motion:reduce){*,body::before{animation:none !important;transition:none !important}}"
            + "</style></head><body><main><section class=\"topbar\"><div><p class=\"eyebrow\">Zero install clipboard</p><h1>Gboard Clipboard Glass</h1></div><div class=\"status\" aria-live=\"polite\"><span id=\"dot\" class=\"dot\"></span><span id=\"status\">Connecting</span></div></section>"
            + "<section class=\"grid\"><article class=\"card large\"><div class=\"card-header\"><div class=\"title\">Desktop → Phone</div><div class=\"metric\" id=\"desktopCount\">0</div></div><textarea id=\"desktopText\" placeholder=\"在這裡 Ctrl+V 貼上 Windows / macOS / Linux 剪貼簿，會直接送到手機。\"></textarea><div class=\"actions\"><button id=\"sendButton\">Send to phone</button><button class=\"secondary\" id=\"pasteButton\">Paste from browser</button></div><p class=\"hint\">HTTP 模式下瀏覽器可能不允許自動讀剪貼簿；手動 Ctrl+V 永遠可用。</p></article>"
            + "<article class=\"card\"><div class=\"card-header\"><div class=\"title\">Phone → Web</div><div class=\"metric\" id=\"phoneCount\">0</div></div><div id=\"phoneText\" class=\"clip-view\">等待手機剪貼簿...</div><div class=\"actions\"><button id=\"copyButton\">Copy on desktop</button></div></article>"
            + "<article class=\"card\"><div class=\"card-header\"><div class=\"title\">Live Link</div><div class=\"metric\">LAN</div></div><p class=\"hint\">保持這個分頁開啟。手機複製文字後會透過 Server-Sent Events 即時顯示在這裡。</p><p class=\"hint\" id=\"lastUpdated\">No clipboard received yet.</p></article></section><section class=\"dock\"><span>頁面開著就可用，不需要安裝桌面 APP</span><small id=\"endpoint\"></small></section></main><script>"
            + "const desktopText=document.getElementById(\"desktopText\"),phoneText=document.getElementById(\"phoneText\"),desktopCount=document.getElementById(\"desktopCount\"),phoneCount=document.getElementById(\"phoneCount\"),statusText=document.getElementById(\"status\"),dot=document.getElementById(\"dot\"),lastUpdated=document.getElementById(\"lastUpdated\"),endpoint=document.getElementById(\"endpoint\");let lastPhoneText=\"\",lastPhoneUpdatedAtMs=0;endpoint.textContent=location.host;"
            + "function setOnline(o,l){statusText.textContent=l;dot.classList.toggle(\"online\",o)}function applyPhoneClipboard(t,u){const nt=t||\"\",nu=Number(u||0);if((nu>0&&nu<lastPhoneUpdatedAtMs)||(nu===lastPhoneUpdatedAtMs&&nt===lastPhoneText))return;lastPhoneText=nt;lastPhoneUpdatedAtMs=nu;phoneText.textContent=lastPhoneText||\"空剪貼簿\";phoneCount.textContent=String(lastPhoneText.length);lastUpdated.textContent=\"Updated \"+new Date(nu>0?nu:Date.now()).toLocaleTimeString();setOnline(true,\"Phone copied\")}"
            + "async function pollLatestClipboard(){try{const r=await fetch(\"/state\",{cache:\"no-store\"});if(!r.ok)return;const p=await r.json();applyPhoneClipboard(p.text,p.updatedAtMs)}catch{}}async function sendToPhone(){const text=desktopText.value;if(!text.length)return;const r=await fetch(\"/clipboard\",{method:\"POST\",headers:{\"Content-Type\":\"application/json\"},body:JSON.stringify({text})});if(!r.ok)throw new Error(\"send failed\");desktopCount.textContent=String(text.length);setOnline(true,\"Sent\")}"
            + "document.getElementById(\"sendButton\").addEventListener(\"click\",()=>{sendToPhone().catch(()=>setOnline(false,\"Send failed\"))});desktopText.addEventListener(\"paste\",()=>{setTimeout(()=>sendToPhone().catch(()=>setOnline(false,\"Send failed\")),20)});document.getElementById(\"pasteButton\").addEventListener(\"click\",async()=>{try{desktopText.value=await navigator.clipboard.readText();await sendToPhone()}catch{desktopText.focus();setOnline(false,\"Use Ctrl+V\")}});"
            + "document.getElementById(\"copyButton\").addEventListener(\"click\",async()=>{if(!lastPhoneText)return;try{await navigator.clipboard.writeText(lastPhoneText);setOnline(true,\"Copied\")}catch{const r=document.createRange();r.selectNodeContents(phoneText);const s=getSelection();s.removeAllRanges();s.addRange(r);setOnline(false,\"Press Ctrl+C\")}});const events=new EventSource(\"/events\");events.onopen=()=>setOnline(true,\"Connected\");events.onerror=()=>{setOnline(false,\"Reconnecting\");void pollLatestClipboard()};events.addEventListener(\"clipboard\",e=>{const p=JSON.parse(e.data);applyPhoneClipboard(p.text,p.updatedAtMs)});void pollLatestClipboard();setInterval(()=>{void pollLatestClipboard()},1500);</script></body></html>";
}
