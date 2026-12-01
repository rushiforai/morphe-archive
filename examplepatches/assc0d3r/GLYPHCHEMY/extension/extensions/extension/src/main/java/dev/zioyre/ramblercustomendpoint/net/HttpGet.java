package dev.zioyre.ramblercustomendpoint.net;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Tiny HTTP/1.1 GET client over {@link SocketConnector} (Connection: close, bounded body). */
public final class HttpGet {
    public static final int MAX_BODY_BYTES = 256 * 1024;

    public static final class Response {
        public final int status;
        public final Map<String, String> headers;
        public final String body;

        Response(int status, Map<String, String> headers, String body) {
            this.status = status;
            this.headers = headers;
            this.body = body;
        }
    }

    private HttpGet() {
    }

    public static Response get(
            String host,
            int port,
            boolean secure,
            String hostHeader,
            String pathAndQuery,
            Map<String, String> extraHeaders,
            int connectTimeoutMs,
            int readTimeoutMs) throws IOException {
        Socket socket = SocketConnector.open(host, port, secure, connectTimeoutMs, readTimeoutMs);
        try {
            StringBuilder req = new StringBuilder();
            req.append("GET ").append(pathAndQuery).append(" HTTP/1.1\r\n");
            req.append("Host: ").append(hostHeader).append("\r\n");
            req.append("Accept: application/json\r\n");
            req.append("User-Agent: RamblerCustomEndpoint/1\r\n");
            req.append("Connection: close\r\n");
            if (extraHeaders != null) {
                for (Map.Entry<String, String> e : extraHeaders.entrySet()) {
                    req.append(e.getKey()).append(": ").append(e.getValue()).append("\r\n");
                }
            }
            req.append("\r\n");
            OutputStream out = socket.getOutputStream();
            out.write(req.toString().getBytes(StandardCharsets.ISO_8859_1));
            out.flush();

            InputStream in = new BufferedInputStream(socket.getInputStream());
            String statusLine = readLine(in);
            if (statusLine == null || !statusLine.startsWith("HTTP/")) {
                throw new IOException("Invalid HTTP status line: " + statusLine);
            }
            String[] parts = statusLine.split(" ", 3);
            if (parts.length < 2) {
                throw new IOException("Invalid HTTP status line: " + statusLine);
            }
            int status;
            try {
                status = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                throw new IOException("Invalid HTTP status code: " + statusLine);
            }
            Map<String, String> headers = readHeaders(in);
            byte[] body;
            String te = headers.get("transfer-encoding");
            String cl = headers.get("content-length");
            if (te != null && te.toLowerCase(Locale.ROOT).contains("chunked")) {
                body = readChunked(in);
            } else if (cl != null) {
                int len;
                try {
                    len = Integer.parseInt(cl.trim());
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid Content-Length");
                }
                if (len < 0 || len > MAX_BODY_BYTES) {
                    throw new IOException("HTTP body too large: " + len);
                }
                body = readExactly(in, len);
            } else {
                body = readToEof(in);
            }
            return new Response(status, headers, new String(body, StandardCharsets.UTF_8));
        } finally {
            SocketConnector.closeQuietly(socket);
        }
    }

    /** Reads a CRLF (or LF) terminated ISO-8859-1 line; returns null on immediate EOF. */
    public static String readLine(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        int b;
        boolean any = false;
        while ((b = in.read()) != -1) {
            any = true;
            if (b == '\n') {
                int len = sb.length();
                if (len > 0 && sb.charAt(len - 1) == '\r') {
                    sb.setLength(len - 1);
                }
                return sb.toString();
            }
            sb.append((char) b);
            if (sb.length() > 16 * 1024) {
                throw new IOException("HTTP header line too long");
            }
        }
        return any ? sb.toString() : null;
    }

    /** Reads headers until the blank line. Header names are lower-cased. */
    public static Map<String, String> readHeaders(InputStream in) throws IOException {
        Map<String, String> headers = new LinkedHashMap<>();
        int count = 0;
        String line;
        while ((line = readLine(in)) != null && !line.isEmpty()) {
            if (++count > 100) {
                throw new IOException("Too many HTTP headers");
            }
            int colon = line.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            String name = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            String value = line.substring(colon + 1).trim();
            String existing = headers.get(name);
            headers.put(name, existing == null ? value : existing + ", " + value);
        }
        if (line == null) {
            throw new IOException("Connection closed while reading HTTP headers");
        }
        return headers;
    }

    private static byte[] readExactly(InputStream in, int len) throws IOException {
        byte[] buf = new byte[len];
        int off = 0;
        while (off < len) {
            int n = in.read(buf, off, len - off);
            if (n < 0) {
                throw new IOException("Unexpected EOF in HTTP body");
            }
            off += n;
        }
        return buf;
    }

    private static byte[] readToEof(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
            if (out.size() > MAX_BODY_BYTES) {
                throw new IOException("HTTP body too large");
            }
        }
        return out.toByteArray();
    }

    private static byte[] readChunked(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        while (true) {
            String sizeLine = readLine(in);
            if (sizeLine == null) {
                throw new IOException("Unexpected EOF in chunked body");
            }
            int semi = sizeLine.indexOf(';');
            String hex = (semi >= 0 ? sizeLine.substring(0, semi) : sizeLine).trim();
            int size;
            try {
                size = Integer.parseInt(hex, 16);
            } catch (NumberFormatException e) {
                throw new IOException("Invalid chunk size: " + sizeLine);
            }
            if (size == 0) {
                // Trailers until blank line.
                String trailer;
                while ((trailer = readLine(in)) != null && !trailer.isEmpty()) {
                    // ignore
                }
                return out.toByteArray();
            }
            if (size < 0 || out.size() + size > MAX_BODY_BYTES) {
                throw new IOException("HTTP body too large");
            }
            out.write(readExactly(in, size));
            readLine(in); // CRLF after chunk
        }
    }
}
