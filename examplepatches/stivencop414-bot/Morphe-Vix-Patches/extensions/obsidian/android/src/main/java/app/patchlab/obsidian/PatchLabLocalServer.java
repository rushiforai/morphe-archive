package app.patchlab.obsidian;

import android.webkit.WebView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Authenticated loopback-only (127.0.0.1) MCP Vault Server (JSON-RPC 2.0 at /mcp)
 * and Local REST API (/api/v1/*).
 * - Never bound to 0.0.0.0 by default.
 * - Mandatory Bearer token verified with constant-time comparison.
 * - Supports Read-Only mode, per-minute rate limiting, and audit trail.
 */
public final class PatchLabLocalServer {
    private static volatile ServerSocket serverSocket;
    private static volatile Thread acceptThread;
    private static volatile boolean running = false;
    private static volatile int boundPort = 27124;
    private static volatile WebView activeWebView;
    private static final ExecutorService WORKERS = Executors.newFixedThreadPool(4);
    private static final ConcurrentHashMap<String, CompletableFuture<String>> PENDING_RPC = new ConcurrentHashMap<>();
    private static final Deque<Long> RATE_WINDOW = new ArrayDeque<>();
    private static final Deque<JSONObject> AUDIT_LOG = new ArrayDeque<>();

    private PatchLabLocalServer() {}

    public static synchronized JSONObject start(WebView webView, int port) throws Exception {
        activeWebView = webView;
        if (running && serverSocket != null && !serverSocket.isClosed()) {
            return status();
        }
        if (port < 1024 || port > 65535) port = 27124;
        boundPort = port;
        PatchLabKeystore.ensureMcpToken();
        serverSocket = new ServerSocket(port, 32, InetAddress.getByName("127.0.0.1"));
        running = true;
        acceptThread = new Thread(() -> {
            while (running && serverSocket != null && !serverSocket.isClosed()) {
                try {
                    Socket s = serverSocket.accept();
                    WORKERS.submit(() -> handleClient(s));
                } catch (Throwable ignored) {}
            }
        }, "PatchLabLocalServer");
        acceptThread.setDaemon(true);
        acceptThread.start();
        return status();
    }

    public static synchronized void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (Throwable ignored) {}
        serverSocket = null;
    }

    public static JSONObject status() {
        JSONObject o = new JSONObject();
        try {
            o.put("running", running);
            o.put("host", "127.0.0.1");
            o.put("port", boundPort);
            o.put("readOnly", PatchLabPrefs.getBool("mcp_server_readonly", true));
            o.put("hasToken", PatchLabKeystore.hasSecret("mcp_server_token"));
            o.put("auditCount", AUDIT_LOG.size());
        } catch (Throwable ignored) {}
        return o;
    }

    public static void resolveRpcFromJs(String callId, String resultJson) {
        CompletableFuture<String> f = PENDING_RPC.remove(callId);
        if (f != null) f.complete(resultJson);
    }

    public static JSONArray getAuditLog() {
        JSONArray arr = new JSONArray();
        synchronized (AUDIT_LOG) {
            for (JSONObject item : AUDIT_LOG) arr.put(item);
        }
        return arr;
    }

    private static void recordAudit(String endpoint, String action, int status, String detail) {
        synchronized (AUDIT_LOG) {
            try {
                JSONObject e = new JSONObject();
                e.put("ts", System.currentTimeMillis());
                e.put("endpoint", endpoint);
                e.put("action", action);
                e.put("status", status);
                e.put("detail", PatchLabKeystore.redactText(detail));
                AUDIT_LOG.addLast(e);
                while (AUDIT_LOG.size() > 200) AUDIT_LOG.removeFirst();
            } catch (Throwable ignored) {}
        }
    }

    private static boolean checkRateLimit() {
        long now = System.currentTimeMillis();
        synchronized (RATE_WINDOW) {
            while (!RATE_WINDOW.isEmpty() && now - RATE_WINDOW.peekFirst() > 60_000L) {
                RATE_WINDOW.removeFirst();
            }
            if (RATE_WINDOW.size() >= 120) return false;
            RATE_WINDOW.addLast(now);
            return true;
        }
    }

    private static String readHeaderLine(BufferedInputStream in) throws Exception {
        ByteArrayOutputStream lineBuf = new ByteArrayOutputStream(128);
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            if (b != '\r') lineBuf.write(b);
            if (lineBuf.size() > 8192) throw new IllegalStateException("HTTP header line too long");
        }
        if (b == -1 && lineBuf.size() == 0) return null;
        return new String(lineBuf.toByteArray(), StandardCharsets.ISO_8859_1);
    }

    private static void handleClient(Socket socket) {
        String activeCallId = null;
        try (Socket s = socket) {
            s.setSoTimeout(15000);
            BufferedInputStream in = new BufferedInputStream(s.getInputStream());
            OutputStream out = s.getOutputStream();

            String reqLine = readHeaderLine(in);
            if (reqLine == null || reqLine.isEmpty()) return;
            String[] parts = reqLine.split(" ");
            if (parts.length < 2) return;
            String method = parts[0];
            String path = parts[1];

            Map<String, String> headers = new HashMap<>();
            String line;
            int contentLength = 0;
            while ((line = readHeaderLine(in)) != null && !line.isEmpty()) {
                int idx = line.indexOf(':');
                if (idx > 0) {
                    String k = line.substring(0, idx).trim().toLowerCase();
                    String v = line.substring(idx + 1).trim();
                    headers.put(k, v);
                    if ("content-length".equals(k)) {
                        try {
                            contentLength = Integer.parseInt(v);
                        } catch (Throwable ignored) {
                            writeHttp(out, 400, "{\"error\":\"invalid_content_length\"}");
                            return;
                        }
                    }
                }
            }
            if (contentLength < 0) {
                writeHttp(out, 400, "{\"error\":\"invalid_content_length\"}");
                return;
            }
            if (contentLength > 2 * 1024 * 1024) {
                writeHttp(out, 413, "{\"error\":\"payload_too_large\"}");
                recordAudit(path, method, 413, "Payload too large");
                return;
            }

            if (!checkRateLimit()) {
                writeHttp(out, 429, "{\"error\":\"rate_limit_exceeded\"}");
                recordAudit(path, method, 429, "Rate limit exceeded");
                return;
            }

            String expectedTok = PatchLabKeystore.getSecretInternal("mcp_server_token");
            String auth = headers.get("authorization");
            if (expectedTok == null || auth == null || !auth.startsWith("Bearer ")
                    || !MessageDigest.isEqual(expectedTok.getBytes(StandardCharsets.UTF_8),
                    auth.substring(7).trim().getBytes(StandardCharsets.UTF_8))) {
                writeHttp(out, 401, "{\"error\":\"unauthorized\"}");
                recordAudit(path, method, 401, "Invalid or missing bearer token");
                return;
            }

            String body = "";
            if (contentLength > 0 && contentLength <= 2 * 1024 * 1024) {
                byte[] buf = new byte[contentLength];
                int read = 0;
                while (read < contentLength) {
                    int n = in.read(buf, read, contentLength - read);
                    if (n < 0) break;
                    read += n;
                }
                body = new String(buf, 0, read, StandardCharsets.UTF_8);
            }

            String routePath = path.contains("?") ? path.substring(0, path.indexOf('?')) : path;
            if (routePath.equals("/api/v1/health")) {
                writeHttp(out, 200, status().toString());
                recordAudit(routePath, method, 200, "health");
                return;
            }

            if (activeWebView == null) {
                writeHttp(out, 503, "{\"error\":\"webview_unavailable\"}");
                recordAudit(routePath, method, 503, "WebView unavailable");
                return;
            }

            boolean readOnly = PatchLabPrefs.getBool("mcp_server_readonly", true);
            JSONObject rpcReq = new JSONObject();
            rpcReq.put("method", method);
            rpcReq.put("path", path);
            rpcReq.put("body", body);
            rpcReq.put("readOnly", readOnly);

            activeCallId = UUID.randomUUID().toString();
            CompletableFuture<String> fut = new CompletableFuture<>();
            PENDING_RPC.put(activeCallId, fut);
            PatchLabHttpClient.dispatchToJs(activeWebView, "__patchlabOnServerRpc", activeCallId, rpcReq.toString());

            String respJson = fut.get(12, TimeUnit.SECONDS);
            JSONObject resp = new JSONObject(respJson);
            int code = resp.optInt("status", 200);
            String payload = resp.optString("body", "{}");
            writeHttp(out, code, payload);
            recordAudit(path, method, code, resp.optString("action", path));
        } catch (Throwable t) {
            try {
                writeHttp(socket.getOutputStream(), 500,
                        "{\"error\":" + JSONObject.quote(PatchLabKeystore.redactText(String.valueOf(t.getMessage()))) + "}");
            } catch (Throwable ignored) {}
        } finally {
            if (activeCallId != null) {
                PENDING_RPC.remove(activeCallId);
            }
        }
    }

    private static String statusReason(int code) {
        switch (code) {
            case 200: return "OK";
            case 400: return "Bad Request";
            case 401: return "Unauthorized";
            case 403: return "Forbidden";
            case 404: return "Not Found";
            case 413: return "Payload Too Large";
            case 429: return "Too Many Requests";
            case 503: return "Service Unavailable";
            default: return code >= 500 ? "Internal Server Error" : "OK";
        }
    }

    private static void writeHttp(OutputStream out, int code, String jsonBody) throws Exception {
        byte[] b = jsonBody.getBytes(StandardCharsets.UTF_8);
        String header = "HTTP/1.1 " + code + " " + statusReason(code) + "\r\n"
                + "Content-Type: application/json; charset=utf-8\r\n"
                + "Content-Length: " + b.length + "\r\n"
                + "Cache-Control: no-store\r\n"
                + "Connection: close\r\n\r\n";
        out.write(header.getBytes(StandardCharsets.US_ASCII));
        out.write(b);
        out.flush();
    }
}
