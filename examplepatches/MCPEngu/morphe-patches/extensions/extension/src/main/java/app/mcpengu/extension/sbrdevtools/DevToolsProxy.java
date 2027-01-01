package app.mcpengu.extension.sbrdevtools;

import android.net.LocalSocket;
import android.os.SystemClock;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Bridges the frontend's WebSocket (TCP) to the browser's abstract DevTools socket.
 *
 * A web page can only reach ws://host:port, and the DevTools server rejects any request
 * carrying a browser Origin (HTTP 403), so every upgrade request is rewritten here: the
 * Origin header is dropped and Host is normalised.
 *
 * It also serves the frontend itself ({@code /<token>/bundled/...}, from
 * {@link DevToolsFrontend}), so the frontend's WebSocket is same-host and nothing is
 * loaded from the internet.
 *
 * 127.0.0.1 is reachable by every app on the device, and an open CDP endpoint would hand
 * out the browser's cookies and pages. Requests must therefore start with a random
 * per-process token ({@code /<token>/devtools/...}); only /devtools/ upgrades and
 * /bundled/ file GETs pass.
 */
final class DevToolsProxy implements Closeable {
    private static final String TAG = "app.mcpengu.sbdt";
    private static final int MAX_CONCURRENT_CONNS = 32;
    private static final int MAX_HEADER_LINES = 64;
    private static final int HEADER_TIMEOUT_MS = 10_000;
    private static final Set<String> WS_ALLOWED_HEADERS = new HashSet<>(Arrays.asList(
            "upgrade",
            "connection",
            "sec-websocket-key",
            "sec-websocket-version",
            "sec-websocket-protocol",
            "sec-websocket-extensions"
    ));

    private final ServerSocket server;
    private final String token;
    private final byte[] tokenBytes;
    private final String expectedHost;
    private final String expectedOrigin;
    private final DevToolsFrontend frontend;
    private final Set<Closeable> open = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Semaphore connSlots = new Semaphore(MAX_CONCURRENT_CONNS);
    private final ExecutorService executor;
    private volatile boolean closed;

    DevToolsProxy(DevToolsFrontend frontend) throws IOException {
        this.frontend = frontend;
        server = new ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"));
        expectedHost = "127.0.0.1:" + server.getLocalPort();
        expectedOrigin = "http://" + expectedHost;
        byte[] raw = new byte[16];
        new SecureRandom().nextBytes(raw);
        StringBuilder hex = new StringBuilder();
        for (byte b : raw) hex.append(String.format(Locale.ROOT, "%02x", b));
        token = hex.toString();
        tokenBytes = token.getBytes(StandardCharsets.US_ASCII);

        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                0, MAX_CONCURRENT_CONNS * 2, 30L, TimeUnit.SECONDS,
                new SynchronousQueue<>(),
                r -> {
                    Thread t = new Thread(r, "sbdt-worker");
                    t.setDaemon(true);
                    return t;
                });
        executor = pool;

        Thread accept = new Thread(this::acceptLoop, "sbdt-proxy");
        accept.setDaemon(true);
        accept.start();
    }

    /** {@code host:port/token} - prefix of the frontend's {@code ws=} parameter. */
    String endpoint() {
        return "127.0.0.1:" + server.getLocalPort() + "/" + token;
    }

    /** Base URL of the served frontend, ending in {@code /bundled/}. */
    String frontendBase() {
        return "http://" + endpoint() + "/bundled/";
    }

    private void acceptLoop() {
        while (!closed) {
            try {
                Socket client = server.accept();
                if (!connSlots.tryAcquire()) {
                    closeQuietly(client, null);
                    continue;
                }
                open.add(client);
                try {
                    executor.execute(() -> {
                        try {
                            serve(client);
                        } finally {
                            connSlots.release();
                        }
                    });
                } catch (Throwable rejected) {
                    connSlots.release();
                    closeQuietly(client, null);
                }
            } catch (IOException e) {
                if (!closed) Log.i(TAG, "proxy: accept failed: " + e);
                return;
            }
        }
    }

    private void serve(Socket client) {
        LocalSocket upstream = null;
        int requestsServed = 0;
        try {
            client.setTcpNoDelay(true);
            client.setSoTimeout(HEADER_TIMEOUT_MS);
            InputStream in = new BufferedInputStream(client.getInputStream(), 16384);
            OutputStream out = new BufferedOutputStream(client.getOutputStream(), 16384);

            // Keep-alive: the frontend fetches a few hundred files per load.
            while (true) {
                long headerStart = SystemClock.elapsedRealtime();
                String requestLine = DevToolsSocket.readLine(in);
                String[] request = requestLine.split(" ");
                boolean validProto = request.length == 3
                        && ("HTTP/1.1".equals(request[2]) || "HTTP/1.0".equals(request[2]));
                String path = validProto ? request[1] : "";
                int slash = path.indexOf('/', 1);
                String given = slash > 0 ? path.substring(1, slash) : "";
                boolean authorized = validProto && "GET".equals(request[0])
                        && MessageDigest.isEqual(given.getBytes(StandardCharsets.US_ASCII), tokenBytes);

                if (authorized && path.startsWith("/bundled/", slash)) {
                    int hdrCount = 0;
                    boolean validHost = false;
                    boolean smuggling = false;
                    String line;
                    while (!(line = DevToolsSocket.readLine(in)).isEmpty()) {
                        if (++hdrCount > MAX_HEADER_LINES
                                || SystemClock.elapsedRealtime() - headerStart > HEADER_TIMEOUT_MS) {
                            throw new IOException("header limit exceeded");
                        }
                        int colon = line.indexOf(':');
                        if (colon <= 0) continue;
                        String name = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
                        String val = line.substring(colon + 1).trim();
                        if ("host".equals(name)) {
                            validHost = expectedHost.equalsIgnoreCase(val);
                        } else if ("transfer-encoding".equals(name)
                                || ("content-length".equals(name) && !"0".equals(val))) {
                            smuggling = true;
                        }
                    }
                    if (!validHost || smuggling) {
                        sendError(out, 403, "Forbidden");
                        client.close();
                        return;
                    }
                    String file = path.substring(slash + "/bundled/".length());
                    int query = file.indexOf('?');
                    if (query >= 0) file = file.substring(0, query);
                    int fragment = file.indexOf('#');
                    if (fragment >= 0) file = file.substring(0, fragment);
                    String decoded = decodeUriPath(file);
                    if (decoded == null) {
                        sendError(out, 400, "Bad Request");
                        client.close();
                        return;
                    }
                    sendFile(out, decoded);
                    requestsServed++;
                    continue;
                }
                String targetPath = slash > 0 ? path.substring(slash) : "";
                if (!authorized || !isSafeDevToolsPath(targetPath)) {
                    sendError(out, 403, "Forbidden");
                    client.close();
                    return;
                }

                StringBuilder head = new StringBuilder("GET ")
                        .append(targetPath)
                        .append(' ').append(request[2]).append("\r\n");
                String line;
                int hdrCount = 0;
                boolean hasUpgradeWs = false;
                boolean hasConnectionUpgrade = false;
                boolean validHost = false;
                boolean validOrigin = false;
                boolean smugglingHeader = false;
                while (!(line = DevToolsSocket.readLine(in)).isEmpty()) {
                    if (++hdrCount > MAX_HEADER_LINES
                            || SystemClock.elapsedRealtime() - headerStart > HEADER_TIMEOUT_MS) {
                        throw new IOException("header limit exceeded");
                    }
                    int colon = line.indexOf(':');
                    if (colon <= 0) continue;
                    String name = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
                    String val = line.substring(colon + 1).trim();
                    if ("origin".equals(name)) {
                        validOrigin = expectedOrigin.equalsIgnoreCase(val)
                                || "devtools://devtools".equalsIgnoreCase(val);
                        continue;
                    }
                    if ("host".equals(name)) {
                        validHost = expectedHost.equalsIgnoreCase(val);
                        continue;
                    }
                    if ("upgrade".equals(name) && val.equalsIgnoreCase("websocket")) {
                        hasUpgradeWs = true;
                    } else if ("connection".equals(name)
                            && val.toLowerCase(Locale.ROOT).contains("upgrade")) {
                        hasConnectionUpgrade = true;
                    } else if ("transfer-encoding".equals(name)
                            || ("content-length".equals(name) && !"0".equals(val))) {
                        smugglingHeader = true;
                    }
                    if (WS_ALLOWED_HEADERS.contains(name)) {
                        head.append(line).append("\r\n");
                    }
                }
                if (!validHost || !validOrigin || !hasUpgradeWs || !hasConnectionUpgrade || smugglingHeader) {
                    sendError(out, 403, "Forbidden");
                    client.close();
                    return;
                }
                head.append("Host: 127.0.0.1\r\n\r\n");

                client.setSoTimeout(0);
                upstream = DevToolsSocket.connect(0);
                open.add(upstream);
                OutputStream up = upstream.getOutputStream();
                up.write(head.toString().getBytes(StandardCharsets.ISO_8859_1));
                up.flush();

                LocalSocket pinned = upstream;
                executor.execute(() -> pipe(input(pinned), out, client, pinned));
                pipe(in, up, client, upstream);
                return;
            }
        } catch (IOException e) {
            if (!(e instanceof SocketTimeoutException && requestsServed > 0)
                    && !"connection closed".equals(e.getMessage())) {
                Log.i(TAG, "proxy: connection failed: " + e);
            }
            closeQuietly(client, upstream);
        }
    }

    private static void sendError(OutputStream out, int code, String reason) throws IOException {
        out.write(("HTTP/1.1 " + code + " " + reason
                + "\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")
                .getBytes(StandardCharsets.US_ASCII));
        out.flush();
    }

    static String decodeUriPath(String raw) {
        if (raw == null) return null;
        if (raw.indexOf('%') < 0) return raw;
        ByteArrayOutputStream out = new ByteArrayOutputStream(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '%') {
                if (i + 2 >= raw.length()) return null;
                int hi = Character.digit(raw.charAt(i + 1), 16);
                int lo = Character.digit(raw.charAt(i + 2), 16);
                if (hi < 0 || lo < 0) return null;
                out.write((hi << 4) | lo);
                i += 2;
            } else {
                byte[] utf = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
                out.write(utf, 0, utf.length);
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    static boolean isSafeDevToolsPath(String targetPath) {
        if (targetPath == null || !targetPath.startsWith("/devtools/") || targetPath.contains("..")) {
            return false;
        }
        for (int i = 0; i < targetPath.length(); i++) {
            char ch = targetPath.charAt(i);
            if (ch <= 0x20 || ch == 0x7f || ch == '%' || ch == '?' || ch == '#' || ch == '\\') {
                return false;
            }
        }
        return true;
    }

    private void sendFile(OutputStream out, String file) throws IOException {
        byte[] body = frontend.read(file);
        String head;
        if (body == null) {
            body = new byte[0];
            head = "HTTP/1.1 404 Not Found\r\n";
        } else {
            head = "HTTP/1.1 200 OK\r\nContent-Type: " + DevToolsFrontend.contentType(file) + "\r\n";
        }
        out.write((head + "Content-Length: " + body.length + "\r\n"
                + "X-Content-Type-Options: nosniff\r\n"
                + "Referrer-Policy: no-referrer\r\n"
                + "Cache-Control: private, max-age=3600\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
        out.write(body);
        out.flush();
    }

    private static InputStream input(LocalSocket socket) {
        try {
            return socket.getInputStream();
        } catch (IOException e) {
            return null;
        }
    }

    private void pipe(InputStream from, OutputStream to, Socket client, LocalSocket upstream) {
        byte[] buf = new byte[16384];
        try {
            if (from == null) return;
            int n;
            while ((n = from.read(buf)) > 0) {
                to.write(buf, 0, n);
                to.flush();
            }
        } catch (IOException ignored) {
        } finally {
            closeQuietly(client, upstream);
        }
    }

    private void closeQuietly(Socket client, LocalSocket upstream) {
        open.remove(client);
        if (upstream != null) open.remove(upstream);
        try {
            client.close();
        } catch (IOException ignored) {
        }
        if (upstream != null) {
            try {
                upstream.close();
            } catch (IOException ignored) {
            }
        }
    }

    @Override
    public void close() {
        closed = true;
        executor.shutdownNow();
        try {
            server.close();
        } catch (IOException ignored) {
        }
        for (Closeable c : open.toArray(new Closeable[0])) {
            try {
                c.close();
            } catch (IOException ignored) {
            }
        }
        open.clear();
    }
}
