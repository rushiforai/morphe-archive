package io.github.jordanwoodson.extension.shared;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Lurk's own HTTP requests, made over a socket instead of {@code HttpURLConnection}.
 *
 * <p>{@code HttpURLConnection} sends and stores cookies through the process-wide {@code CookieHandler}, and a
 * patched app sets one for its own requests (Twitch: its WebView's cookie jar). A request made with it could
 * carry the app's cookies to Twitch, and keep the ones a third-party service sets and send them back. Here
 * there is no cookie jar at all: no {@code Cookie} header is ever written and {@code Set-Cookie} is never read,
 * whatever the app installs. Nothing else of the app's HTTP stack is used either (no cache, no interceptors, no
 * default headers).
 *
 * <p>What a request sends is its request line, {@code Host}, the headers the caller gave, {@code User-Agent}
 * when the caller gave one, {@code Accept-Encoding: gzip} and, with a body, its length. TLS is the platform's
 * default (the app's network security configuration applies), with the certificate checked against the host
 * name; plain {@code http://} only goes where the app's configuration allows cleartext. The system's proxy is
 * used as the platform's own HTTP stack would use it. A few connections are kept open for half a minute, so
 * requests that follow each other (playlists during an ad break, one lookup per chatter) don't each pay for a
 * new TLS session.
 */
public final class LurkHttp {
    /** How Lurk names itself to the third-party services it asks. Never sent to the patched app's own hosts. */
    public static final String USER_AGENT = "Lurk (+https://github.com/jordanwoodson/lurk-morphe-patches)";

    private static final int MAX_HEAD_BYTES = 64 * 1024;
    private static final long MAX_IDLE_NANOS = 30_000_000_000L;
    private static final int MAX_IDLE_PER_HOST = 2;
    private static final int MAX_ADDRESSES = 3;

    /** Carries a request out. Replaced by tests with canned answers. */
    public interface Exchange {
        Response exchange(Request request) throws IOException;
    }

    public static volatile Exchange exchange = LurkHttp::send;

    /** Opens the connection a request goes over. Replaced by tests with a plain socket to a local server. */
    public interface Connector {
        Socket connect(String host, int port, boolean tls, int timeoutMs) throws IOException;
    }

    public static volatile Connector connector = LurkHttp::connect;

    /** Idle connections by scheme, host and port, the most recently used last. */
    private static final Map<String, ArrayDeque<Connection>> IDLE = new HashMap<>();

    private LurkHttp() {
    }

    /** One request: a GET unless {@link #post} gave it a body. */
    public static final class Request {
        public final String url;
        public String method = "GET";
        public byte[] body;
        public int connectTimeoutMs = 10_000;
        public int readTimeoutMs = 15_000;
        /** How many redirects of a GET are followed; never from https to http. */
        public int redirects;
        /** Name, value, name, value, in the order given. */
        public final List<String> headers = new ArrayList<>();

        public Request(String url) {
            this.url = url;
        }

        public Request header(String name, String value) {
            if (name.indexOf('\r') >= 0 || name.indexOf('\n') >= 0 || name.indexOf(':') >= 0
                    || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
                throw new IllegalArgumentException("not a header");
            }
            headers.add(name);
            headers.add(value);
            return this;
        }

        public Request post(String contentType, byte[] content) {
            method = "POST";
            body = content;
            return header("Content-Type", contentType);
        }

        public Request timeouts(int connectMs, int readMs) {
            connectTimeoutMs = Math.max(1, connectMs);
            readTimeoutMs = Math.max(1, readMs);
            return this;
        }

        public Request redirects(int count) {
            redirects = count;
            return this;
        }
    }

    /** An answer's status and body. Closing it (or reading the body to its end) frees the connection. */
    public static final class Response implements Closeable {
        public final int status;
        public final InputStream body;
        private String location;

        public Response(int status, InputStream body) {
            this.status = status;
            this.body = body;
        }

        @Override
        public void close() {
            try {
                body.close();
            } catch (IOException ignored) {
                // Closed.
            }
        }
    }

    /** Sends {@code request}. The caller closes the response. */
    public static Response open(Request request) throws IOException {
        return exchange.exchange(request);
    }

    // ---------------------------------------------------------------------------------------------
    // Requests

    private static Response send(Request request) throws IOException {
        Target target = Target.parse(request.url);
        for (int hop = 0; ; hop++) {
            Response response = roundTrip(target, request);
            boolean redirect = response.status == 301 || response.status == 302 || response.status == 303
                    || response.status == 307 || response.status == 308;
            if (!redirect || response.location == null || hop >= request.redirects || !"GET".equals(request.method)) {
                return response;
            }
            response.close();
            Target next;
            try {
                next = Target.parse(target.uri.resolve(response.location).toString());
            } catch (IllegalArgumentException e) {
                throw new IOException("redirect to an unusable address");
            }
            if (target.tls && !next.tls) throw new IOException("redirect from https to http refused");
            target = next;
        }
    }

    private static Response roundTrip(Target target, Request request) throws IOException {
        Connection connection = idle(target.key);
        boolean kept = connection != null;
        while (true) {
            if (connection == null) {
                connection = new Connection(target.key, connector.connect(target.host, target.port, target.tls,
                        request.connectTimeoutMs));
            }
            try {
                connection.socket.setSoTimeout(request.readTimeoutMs);
                write(connection, target, request);
                return read(connection, request);
            } catch (IOException | RuntimeException e) {
                connection.close();
                // A kept connection the server had closed meanwhile: once more on a new one. Nothing of an
                // answer was read, and every request Lurk makes can be repeated (GETs and read-only queries).
                if (kept && !connection.answered && !(e instanceof SocketTimeoutException)) {
                    kept = false;
                    connection = null;
                    continue;
                }
                throw e;
            }
        }
    }

    private static void write(Connection connection, Target target, Request request) throws IOException {
        StringBuilder head = new StringBuilder(256);
        head.append(request.method).append(' ').append(target.path).append(" HTTP/1.1\r\n");
        head.append("Host: ").append(target.authority).append("\r\n");
        boolean encoding = false;
        for (int i = 0; i + 1 < request.headers.size(); i += 2) {
            String name = request.headers.get(i);
            if (name.equalsIgnoreCase("Cookie") || name.equalsIgnoreCase("Host")
                    || name.equalsIgnoreCase("Content-Length") || name.equalsIgnoreCase("Connection")) continue;
            if (name.equalsIgnoreCase("Accept-Encoding")) encoding = true;
            head.append(name).append(": ").append(request.headers.get(i + 1)).append("\r\n");
        }
        connection.gzip = !encoding;
        if (!encoding) head.append("Accept-Encoding: gzip\r\n");
        if (request.body != null) head.append("Content-Length: ").append(request.body.length).append("\r\n");
        head.append("\r\n");
        ByteArrayOutputStream out = new ByteArrayOutputStream(head.length() + (request.body == null ? 0 : request.body.length));
        out.write(head.toString().getBytes(StandardCharsets.ISO_8859_1));
        if (request.body != null) out.write(request.body);
        connection.out.write(out.toByteArray());
        connection.out.flush();
    }

    private static Response read(Connection connection, Request request) throws IOException {
        while (true) {
            String[] lines = readHead(connection).split("\r\n");
            String[] status = lines[0].split(" ", 3);
            int code;
            try {
                if (status.length < 2 || !status[0].startsWith("HTTP/1.")) throw new NumberFormatException();
                code = Integer.parseInt(status[1]);
            } catch (NumberFormatException e) {
                throw new IOException("not an HTTP answer");
            }
            // An interim answer (100 Continue, 103 Early Hints): the real one follows.
            if (code >= 100 && code < 200 && code != 101) continue;
            Map<String, String> headers = new HashMap<>();
            for (int i = 1; i < lines.length; i++) {
                int colon = lines[i].indexOf(':');
                if (colon <= 0) continue;
                String name = lines[i].substring(0, colon).trim().toLowerCase(Locale.ROOT);
                // The one header never looked at, by name, so it stays that way.
                if (name.equals("set-cookie") || name.equals("set-cookie2")) continue;
                headers.put(name, lines[i].substring(colon + 1).trim());
            }
            String connectionHeader = lower(headers.get("connection"));
            boolean reusable = status[0].equals("HTTP/1.1") && !connectionHeader.contains("close");
            int mode;
            long length = 0;
            if (code == 204 || code == 304) {
                mode = Body.LENGTH;
            } else if (lower(headers.get("transfer-encoding")).contains("chunked")) {
                mode = Body.CHUNKED;
            } else if (headers.containsKey("content-length")) {
                mode = Body.LENGTH;
                try {
                    length = Long.parseLong(headers.get("content-length"));
                } catch (NumberFormatException e) {
                    throw new IOException("unreadable Content-Length");
                }
                if (length < 0) throw new IOException("unreadable Content-Length");
            } else {
                mode = Body.UNTIL_CLOSE;
                reusable = false;
            }
            InputStream body = new Body(connection, mode, length, reusable);
            String encoding = lower(headers.get("content-encoding"));
            if (connection.gzip && (encoding.equals("gzip") || encoding.equals("x-gzip"))
                    && !(mode == Body.LENGTH && length == 0)) {
                try {
                    // Closing it closes the body under it.
                    body = new GZIPInputStream(body);
                } catch (IOException | RuntimeException e) {
                    body.close();
                    throw e;
                }
            }
            Response response = new Response(code, body);
            response.location = headers.get("location");
            return response;
        }
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    /** The status line and headers, up to the empty line. */
    private static String readHead(Connection connection) throws IOException {
        ByteArrayOutputStream head = new ByteArrayOutputStream(512);
        int matched = 0;
        while (matched < 4) {
            int b = connection.in.read();
            if (b < 0) throw new EOFException("connection closed before an answer");
            connection.answered = true;
            head.write(b);
            matched = b == "\r\n\r\n".charAt(matched) ? matched + 1 : b == '\r' ? 1 : 0;
            if (head.size() > MAX_HEAD_BYTES) throw new IOException("answer headers too long");
        }
        return head.toString("ISO-8859-1");
    }

    /** Where a URL goes: only http and https, a host, no user info. */
    private static final class Target {
        final URI uri;
        final boolean tls;
        final String host;
        final int port;
        /** Host and port as the Host header names them. */
        final String authority;
        final String path;
        final String key;

        private Target(URI uri, boolean tls, String host, int port) {
            this.uri = uri;
            this.tls = tls;
            this.host = host;
            this.port = port;
            boolean standard = port == (tls ? 443 : 80);
            authority = standard ? host : host + ":" + port;
            String raw = uri.getRawPath();
            path = (raw == null || raw.isEmpty() ? "/" : raw) + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
            key = (tls ? "https://" : "http://") + host + ":" + port;
        }

        static Target parse(String url) throws IOException {
            URI uri;
            try {
                uri = new URI(url);
            } catch (URISyntaxException e) {
                throw new IOException("not a URL");
            }
            String scheme = lower(uri.getScheme());
            String host = uri.getHost();
            if (!scheme.equals("https") && !scheme.equals("http") || host == null || host.isEmpty()
                    || uri.getRawUserInfo() != null) {
                throw new IOException("not an http(s) URL");
            }
            boolean tls = scheme.equals("https");
            if (!tls && !cleartextAllowed(host)) throw new IOException("cleartext HTTP to " + host + " is not allowed");
            return new Target(uri, tls, host, uri.getPort() > 0 ? uri.getPort() : tls ? 443 : 80);
        }
    }

    /** The app's own rule for plain HTTP, which a socket would otherwise walk past. */
    private static boolean cleartextAllowed(String host) {
        try {
            return android.security.NetworkSecurityPolicy.getInstance().isCleartextTrafficPermitted(host);
        } catch (RuntimeException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Bodies

    /** A response body by its framing. At its end the connection goes back to the idle ones, or is closed. */
    private static final class Body extends InputStream {
        static final int LENGTH = 0;
        static final int CHUNKED = 1;
        static final int UNTIL_CLOSE = 2;

        private final Connection connection;
        private final int mode;
        private final boolean reusable;
        /** Bytes left of the body (LENGTH) or of the current chunk (CHUNKED). */
        private long remaining;
        private boolean firstChunk = true;
        private boolean done;

        Body(Connection connection, int mode, long length, boolean reusable) {
            this.connection = connection;
            this.mode = mode;
            this.reusable = reusable;
            remaining = length;
            if (mode == LENGTH && length == 0) finish(true);
        }

        @Override
        public int read() throws IOException {
            byte[] one = new byte[1];
            int n = read(one, 0, 1);
            return n < 0 ? -1 : one[0] & 0xff;
        }

        @Override
        public int read(byte[] buffer, int offset, int count) throws IOException {
            if (count == 0) return 0;
            if (done) return -1;
            try {
                if (mode == CHUNKED && remaining == 0 && !nextChunk()) {
                    finish(true);
                    return -1;
                }
                int wanted = mode == UNTIL_CLOSE ? count : (int) Math.min(count, remaining);
                int n = connection.in.read(buffer, offset, wanted);
                if (n < 0) {
                    if (mode != UNTIL_CLOSE) throw new EOFException("answer cut short");
                    finish(false);
                    return -1;
                }
                if (mode != UNTIL_CLOSE) {
                    remaining -= n;
                    if (mode == LENGTH && remaining == 0) finish(true);
                }
                return n;
            } catch (IOException | RuntimeException e) {
                finish(false);
                throw e;
            }
        }

        /** Reads the next chunk's size; false at the last chunk, after its trailers. */
        private boolean nextChunk() throws IOException {
            if (!firstChunk && !line().isEmpty()) throw new IOException("broken chunk");
            firstChunk = false;
            String size = line();
            int extension = size.indexOf(';');
            if (extension >= 0) size = size.substring(0, extension);
            try {
                remaining = Long.parseLong(size.trim(), 16);
            } catch (NumberFormatException e) {
                throw new IOException("broken chunk size");
            }
            if (remaining < 0) throw new IOException("broken chunk size");
            if (remaining > 0) return true;
            while (!line().isEmpty()) {
                // Trailers: not used.
            }
            return false;
        }

        private String line() throws IOException {
            StringBuilder line = new StringBuilder();
            while (true) {
                int b = connection.in.read();
                if (b < 0) throw new EOFException("answer cut short");
                if (b == '\n') break;
                if (b != '\r') line.append((char) b);
                if (line.length() > 8192) throw new IOException("chunk line too long");
            }
            return line.toString();
        }

        private void finish(boolean complete) {
            if (done) return;
            done = true;
            if (complete && reusable) keep(connection);
            else connection.close();
        }

        @Override
        public void close() {
            if (done) return;
            // The end is often already here (a parser stops at the last brace, gzip at its trailer): take it
            // without waiting, so the connection can be kept.
            try {
                byte[] rest = new byte[512];
                for (int i = 0; i < 8 && !done && mode != UNTIL_CLOSE && connection.in.available() > 0; i++) {
                    if (read(rest, 0, rest.length) < 0) break;
                }
            } catch (IOException | RuntimeException e) {
                // Closed below.
            }
            finish(false);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Connections

    private static final class Connection {
        final String key;
        final Socket socket;
        final InputStream in;
        final OutputStream out;
        long idleSince;
        /** Whether any byte of an answer to the current request arrived. */
        boolean answered;
        /** Whether the current request asked for gzip itself, so the answer is unpacked here. */
        boolean gzip;

        Connection(String key, Socket socket) throws IOException {
            this.key = key;
            this.socket = socket;
            try {
                in = new BufferedInputStream(socket.getInputStream());
                out = socket.getOutputStream();
            } catch (IOException | RuntimeException e) {
                closeQuietly(socket);
                throw e;
            }
        }

        void close() {
            closeQuietly(socket);
        }
    }

    private static Connection idle(String key) {
        List<Connection> expired = new ArrayList<>();
        Connection found;
        synchronized (IDLE) {
            sweep(expired);
            ArrayDeque<Connection> connections = IDLE.get(key);
            found = connections == null ? null : connections.pollLast();
            if (connections != null && connections.isEmpty()) IDLE.remove(key);
        }
        for (Connection connection : expired) connection.close();
        if (found != null) found.answered = false;
        return found;
    }

    private static void keep(Connection connection) {
        List<Connection> dropped = new ArrayList<>();
        connection.idleSince = System.nanoTime();
        synchronized (IDLE) {
            sweep(dropped);
            ArrayDeque<Connection> connections = IDLE.get(connection.key);
            if (connections == null) IDLE.put(connection.key, connections = new ArrayDeque<>());
            connections.addLast(connection);
            while (connections.size() > MAX_IDLE_PER_HOST) dropped.add(connections.pollFirst());
        }
        for (Connection old : dropped) old.close();
    }

    /** Takes the connections idle for too long out, into {@code expired}. Called with IDLE locked. */
    private static void sweep(List<Connection> expired) {
        long now = System.nanoTime();
        for (Iterator<ArrayDeque<Connection>> hosts = IDLE.values().iterator(); hosts.hasNext(); ) {
            ArrayDeque<Connection> connections = hosts.next();
            while (!connections.isEmpty() && now - connections.peekFirst().idleSince > MAX_IDLE_NANOS) {
                expired.add(connections.pollFirst());
            }
            if (connections.isEmpty()) hosts.remove();
        }
    }

    private static void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException | RuntimeException ignored) {
            // Closed.
        }
    }

    /**
     * A connected socket to {@code host}, through the system's proxy when there is one: with {@code tls}, after
     * a TLS handshake whose certificate was checked against the host name. The connect and each read of the
     * handshake are bounded by {@code timeoutMs}, which stays the socket's read timeout. Failures name the
     * host only, never an address of the device or of its proxy.
     */
    public static Socket connect(String host, int port, boolean tls, int timeoutMs) throws IOException {
        Socket socket = reach(host, port, tls, timeoutMs);
        try {
            socket.setSoTimeout(timeoutMs);
            if (!tls) return socket;
            SSLSocket secure = (SSLSocket) ((SSLSocketFactory) SSLSocketFactory.getDefault())
                    .createSocket(socket, host, port, true);
            socket = secure;
            try {
                SSLParameters parameters = secure.getSSLParameters();
                parameters.setEndpointIdentificationAlgorithm("HTTPS");
                secure.setSSLParameters(parameters);
            } catch (RuntimeException e) {
                // The check below stands on its own.
            }
            secure.startHandshake();
            if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(host, secure.getSession())) {
                throw new IOException("certificate doesn't match " + host);
            }
            return secure;
        } catch (IOException | RuntimeException e) {
            closeQuietly(socket);
            throw e;
        }
    }

    private static Socket reach(String host, int port, boolean tls, int timeoutMs) throws IOException {
        Proxy proxy = proxy(host, port, tls);
        if (proxy.type() == Proxy.Type.SOCKS) {
            Socket socket = new Socket(proxy);
            try {
                socket.connect(InetSocketAddress.createUnresolved(host, port), timeoutMs);
                return socket;
            } catch (IOException | RuntimeException e) {
                closeQuietly(socket);
                throw new IOException("no connection to " + host + " through the proxy: " + e.getClass().getSimpleName());
            }
        }
        if (proxy.type() == Proxy.Type.HTTP && proxy.address() instanceof InetSocketAddress) {
            InetSocketAddress address = (InetSocketAddress) proxy.address();
            Socket socket = direct(address.getHostString(), address.getPort(), timeoutMs, "the proxy");
            try {
                tunnel(socket, host, port, timeoutMs);
                return socket;
            } catch (IOException | RuntimeException e) {
                closeQuietly(socket);
                throw e;
            }
        }
        return direct(host, port, timeoutMs, host);
    }

    /** The system's proxy for {@code host}, as the platform's HTTP stack would pick it. */
    private static Proxy proxy(String host, int port, boolean tls) {
        try {
            ProxySelector selector = ProxySelector.getDefault();
            if (selector == null) return Proxy.NO_PROXY;
            List<Proxy> proxies = selector.select(new URI(tls ? "https" : "http", null, host, port, null, null, null));
            if (proxies != null) {
                for (Proxy proxy : proxies) if (proxy != null) return proxy;
            }
        } catch (URISyntaxException | RuntimeException e) {
            // No proxy.
        }
        return Proxy.NO_PROXY;
    }

    /** A socket to {@code host}, which failures call {@code name}. */
    private static Socket direct(String host, int port, int timeoutMs, String name) throws IOException {
        InetAddress[] addresses;
        try {
            addresses = InetAddress.getAllByName(host);
        } catch (IOException | RuntimeException e) {
            throw new IOException("no address for " + name);
        }
        Exception last = null;
        for (int i = 0; i < Math.min(addresses.length, MAX_ADDRESSES); i++) {
            Socket socket = new Socket();
            try {
                socket.connect(new InetSocketAddress(addresses[i], port), timeoutMs);
                return socket;
            } catch (IOException | RuntimeException e) {
                last = e;
                closeQuietly(socket);
            }
        }
        // The platform's message names the device's own address and port: only the kind of failure is kept.
        if (last instanceof SocketTimeoutException) throw new SocketTimeoutException("connecting to " + name + " timed out");
        throw new IOException("no connection to " + name + (last == null ? "" : ": " + last.getClass().getSimpleName()));
    }

    /** Asks an HTTP proxy for a tunnel to the host. Read byte by byte: what follows belongs to the tunnel. */
    private static void tunnel(Socket socket, String host, int port, int timeoutMs) throws IOException {
        socket.setSoTimeout(timeoutMs);
        String authority = host + ":" + port;
        socket.getOutputStream().write(("CONNECT " + authority + " HTTP/1.1\r\nHost: " + authority + "\r\n\r\n")
                .getBytes(StandardCharsets.ISO_8859_1));
        socket.getOutputStream().flush();
        InputStream in = socket.getInputStream();
        ByteArrayOutputStream head = new ByteArrayOutputStream(128);
        int matched = 0;
        while (matched < 4) {
            int b = in.read();
            if (b < 0) throw new EOFException("the proxy closed the connection");
            head.write(b);
            matched = b == "\r\n\r\n".charAt(matched) ? matched + 1 : b == '\r' ? 1 : 0;
            if (head.size() > 8192) throw new IOException("proxy answer too long");
        }
        String[] status = head.toString("ISO-8859-1").split("\r\n", 2)[0].split(" ", 3);
        if (status.length < 2 || !status[0].startsWith("HTTP/1.") || !status[1].equals("200")) {
            throw new IOException("the proxy refused a tunnel to " + host);
        }
    }
}
