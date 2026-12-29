package dev.materialtidal.extension.tidal.jam;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Raw-{@link Socket} HTTP/1.1 &amp; SSE client for local LAN App-to-App Jam connections.
 * Bypasses Android {@code targetSdk=36} cleartext HTTP restrictions cleanly without modifying
 * the APK's {@code network_security_config}.
 */
public final class JamRawHttpClient {

    public static final int DEFAULT_CONNECT_TIMEOUT_MS = 3500;
    public static final int DEFAULT_READ_TIMEOUT_MS = 6000;

    public static final class HttpResponse {
        public final int statusCode;
        public final String body;

        public HttpResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body != null ? body : "";
        }

        public boolean isSuccessful() {
            return statusCode >= 200 && statusCode < 300;
        }
    }

    public interface SseListener {
        void onConnected();

        void onEvent(String eventName, String data);

        void onDisconnected(Throwable error);
    }

    private JamRawHttpClient() {
    }

    public static HttpResponse get(String url, String token) throws IOException {
        return get(url, token, DEFAULT_CONNECT_TIMEOUT_MS, DEFAULT_READ_TIMEOUT_MS);
    }

    public static HttpResponse get(String url, String token, int connectMs, int readMs) throws IOException {
        return execute("GET", url, token, null, connectMs, readMs);
    }

    public static HttpResponse postJson(String url, String token, String jsonBody) throws IOException {
        return postJson(url, token, jsonBody, DEFAULT_CONNECT_TIMEOUT_MS, DEFAULT_READ_TIMEOUT_MS);
    }

    public static HttpResponse postJson(
            String url,
            String token,
            String jsonBody,
            int connectMs,
            int readMs
    ) throws IOException {
        byte[] bytes = (jsonBody != null ? jsonBody : "{}").getBytes(StandardCharsets.UTF_8);
        return execute("POST", url, token, bytes, connectMs, readMs);
    }

    private static HttpResponse execute(
            String method,
            String url,
            String token,
            byte[] bodyBytes,
            int connectMs,
            int readMs
    ) throws IOException {
        URI uri = URI.create(url);
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            throw new IOException("Invalid URL host: " + url);
        }
        int port = uri.getPort() > 0 ? uri.getPort() : 80;
        String path = buildPathAndQuery(uri);
        String hostHeader = port == 80 ? host : (host + ":" + port);

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), Math.max(150, connectMs));
            socket.setSoTimeout(Math.max(150, readMs));

            StringBuilder req = new StringBuilder(256);
            req.append(method).append(' ').append(path).append(" HTTP/1.1\r\n");
            req.append("Host: ").append(hostHeader).append("\r\n");
            req.append("Connection: close\r\n");
            req.append("Accept: application/json, text/html, */*\r\n");
            if (token != null && !token.isEmpty()) {
                req.append("X-Jam-Token: ").append(token).append("\r\n");
            }
            if (bodyBytes != null) {
                req.append("Content-Type: application/json; charset=utf-8\r\n");
                req.append("Content-Length: ").append(bodyBytes.length).append("\r\n");
            }
            req.append("\r\n");

            OutputStream out = socket.getOutputStream();
            out.write(req.toString().getBytes(StandardCharsets.US_ASCII));
            if (bodyBytes != null && bodyBytes.length > 0) {
                out.write(bodyBytes);
            }
            out.flush();

            BufferedInputStream in = new BufferedInputStream(socket.getInputStream(), 4096);
            String statusLine = readAsciiLine(in);
            if (statusLine == null || statusLine.isEmpty()) {
                throw new IOException("Empty HTTP response from " + hostHeader);
            }
            int statusCode = parseStatusCode(statusLine);
            boolean chunked = false;
            int contentLength = -1;
            String header;
            while ((header = readAsciiLine(in)) != null && !header.isEmpty()) {
                String lower = header.toLowerCase(Locale.ROOT);
                if (lower.startsWith("transfer-encoding:") && lower.contains("chunked")) {
                    chunked = true;
                } else if (lower.startsWith("content-length:")) {
                    try {
                        contentLength = Integer.parseInt(header.substring(15).trim());
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            byte[] respBytes;
            if (chunked) {
                respBytes = readChunkedBody(in);
            } else if (contentLength >= 0) {
                respBytes = readFixedBody(in, contentLength);
            } else {
                respBytes = readToEof(in);
            }
            return new HttpResponse(statusCode, new String(respBytes, StandardCharsets.UTF_8));
        }
    }

    /**
     * Opens a blocking SSE ({@code text/event-stream}) connection over a raw {@link Socket} and
     * delivers parsed events until {@code stopFlag} becomes {@code true} or the peer closes.
     */
    public static void streamSse(
            String url,
            String token,
            SseListener listener,
            AtomicBoolean stopFlag
    ) {
        URI uri;
        try {
            uri = URI.create(url);
        } catch (Throwable t) {
            if (listener != null) listener.onDisconnected(t);
            return;
        }
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            if (listener != null) listener.onDisconnected(new IOException("Invalid SSE host"));
            return;
        }
        int port = uri.getPort() > 0 ? uri.getPort() : 80;
        String path = buildPathAndQuery(uri);
        String hostHeader = port == 80 ? host : (host + ":" + port);

        Socket socket = null;
        Throwable error = null;
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), DEFAULT_CONNECT_TIMEOUT_MS);
            socket.setSoTimeout(35000); // Heartbeat arrives every 15s

            StringBuilder req = new StringBuilder(256);
            req.append("GET ").append(path).append(" HTTP/1.1\r\n");
            req.append("Host: ").append(hostHeader).append("\r\n");
            req.append("Accept: text/event-stream\r\n");
            req.append("Cache-Control: no-cache\r\n");
            req.append("Connection: keep-alive\r\n");
            if (token != null && !token.isEmpty()) {
                req.append("X-Jam-Token: ").append(token).append("\r\n");
            }
            req.append("\r\n");

            OutputStream out = socket.getOutputStream();
            out.write(req.toString().getBytes(StandardCharsets.US_ASCII));
            out.flush();

            BufferedInputStream in = new BufferedInputStream(socket.getInputStream(), 4096);
            String statusLine = readAsciiLine(in);
            if (statusLine == null || parseStatusCode(statusLine) < 200 || parseStatusCode(statusLine) >= 300) {
                throw new IOException("SSE failed with status: " + statusLine);
            }
            String header;
            while ((header = readAsciiLine(in)) != null && !header.isEmpty()) {
                // Skip headers
            }
            if (listener != null) {
                listener.onConnected();
            }

            String eventName = "message";
            StringBuilder dataBuf = new StringBuilder();
            String line;
            while (!stopFlag.get() && (line = readUtf8Line(in)) != null) {
                if (line.isEmpty()) {
                    if (dataBuf.length() > 0) {
                        String payload = dataBuf.toString();
                        if (payload.endsWith("\n")) {
                            payload = payload.substring(0, payload.length() - 1);
                        }
                        if (listener != null) {
                            listener.onEvent(eventName, payload);
                        }
                        dataBuf.setLength(0);
                    }
                    eventName = "message";
                } else if (line.startsWith(":")) {
                    // Heartbeat comment
                } else if (line.startsWith("event:")) {
                    eventName = line.substring(6).trim();
                } else if (line.startsWith("data:")) {
                    String val = line.substring(5);
                    if (val.startsWith(" ")) {
                        val = val.substring(1);
                    }
                    dataBuf.append(val).append('\n');
                }
            }
        } catch (Throwable t) {
            if (!stopFlag.get()) {
                error = t;
            }
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
            if (listener != null) {
                listener.onDisconnected(error);
            }
        }
    }

    /**
     * Returns {@code true} when {@code ip} is a routable non-loopback IPv4 address suitable for
     * sharing in a QR code or LAN beacon.
     */
    public static boolean isUsableLanIp(String ip) {
        if (ip == null) {
            return false;
        }
        String clean = ip.trim();
        return !clean.isEmpty() && !"127.0.0.1".equals(clean) && !"0.0.0.0".equals(clean);
    }

    /**
     * Resolves the device's best local LAN IPv4 address (preferring Wi-Fi / RFC1918 interfaces).
     */
    public static String resolveLocalIpv4() {
        String best = null;
        int bestScore = -1;
        try {
            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
            while (ifaces != null && ifaces.hasMoreElements()) {
                NetworkInterface iface = ifaces.nextElement();
                if (!iface.isUp() || iface.isLoopback() || iface.isVirtual()) {
                    continue;
                }
                String name = iface.getName() != null ? iface.getName().toLowerCase(Locale.ROOT) : "";
                Enumeration<InetAddress> addrs = iface.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (!(addr instanceof Inet4Address) || addr.isLoopbackAddress() || addr.isLinkLocalAddress()) {
                        continue;
                    }
                    String ip = addr.getHostAddress();
                    if (ip == null || ip.isEmpty()) {
                        continue;
                    }
                    int score = 1;
                    if (addr.isSiteLocalAddress()) score += 10;
                    if (name.startsWith("wlan") || name.startsWith("wifi") || name.startsWith("ap")) score += 20;
                    else if (name.startsWith("eth") || name.startsWith("en")) score += 15;
                    else if (name.startsWith("rmnet") || name.startsWith("ccmni") || name.startsWith("tun")) score -= 8;
                    if (score > bestScore) {
                        bestScore = score;
                        best = ip;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return best != null ? best : "127.0.0.1";
    }

    private static String buildPathAndQuery(URI uri) {
        String path = uri.getRawPath();
        if (path == null || path.isEmpty()) {
            path = "/";
        }
        if (uri.getRawQuery() != null && !uri.getRawQuery().isEmpty()) {
            path = path + "?" + uri.getRawQuery();
        }
        return path;
    }

    private static int parseStatusCode(String statusLine) {
        String[] parts = statusLine.split("\\s+");
        if (parts.length >= 2) {
            try {
                return Integer.parseInt(parts[1].trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 0;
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

    private static String readUtf8Line(InputStream in) throws IOException {
        ByteArrayOutputStream sb = new ByteArrayOutputStream(128);
        int b;
        boolean any = false;
        while ((b = in.read()) != -1) {
            any = true;
            if (b == '\n') break;
            if (b != '\r') sb.write(b);
            if (sb.size() > 262144) break;
        }
        return any ? sb.toString(StandardCharsets.UTF_8.name()) : null;
    }

    private static byte[] readFixedBody(InputStream in, int length) throws IOException {
        int clamped = Math.max(0, Math.min(length, 2 * 1024 * 1024));
        byte[] buf = new byte[clamped];
        int read = 0;
        while (read < clamped) {
            int n = in.read(buf, read, clamped - read);
            if (n < 0) break;
            read += n;
        }
        if (read == buf.length) return buf;
        byte[] trimmed = new byte[read];
        System.arraycopy(buf, 0, trimmed, 0, read);
        return trimmed;
    }

    private static byte[] readChunkedBody(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(512);
        while (true) {
            String sizeLine = readAsciiLine(in);
            if (sizeLine == null) break;
            int semi = sizeLine.indexOf(';');
            if (semi >= 0) sizeLine = sizeLine.substring(0, semi);
            int chunkSize;
            try {
                chunkSize = Integer.parseInt(sizeLine.trim(), 16);
            } catch (NumberFormatException e) {
                break;
            }
            if (chunkSize <= 0) {
                readAsciiLine(in);
                break;
            }
            byte[] chunk = readFixedBody(in, chunkSize);
            out.write(chunk);
            readAsciiLine(in); // CRLF after chunk
            if (out.size() > 2 * 1024 * 1024) break;
        }
        return out.toByteArray();
    }

    private static byte[] readToEof(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(512);
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
            if (out.size() > 2 * 1024 * 1024) break;
        }
        return out.toByteArray();
    }
}
