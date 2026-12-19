package app.dabrogost.extension.twitch.proxy;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Locale;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Handles proxy transport establishment across HTTPS (TLS-in-TLS + CONNECT), HTTP (CONNECT),
 * and SOCKS (SOCKS5 / SOCKS5h / SOCKS4a / SOCKS4), plus preemptive Basic Proxy-Authorization
 * and end-to-end self-testing against {@code usher.ttvnw.net:443}.
 */
public final class HttpsProxyTlsHelper {
    private static final int OUTER_TLS_HANDSHAKE_TIMEOUT_MS = 10_000;
    private static final int SELF_TEST_TIMEOUT_MS = 8_000;
    private static final int MAX_CONNECT_HEADER_LINES = 128;
    static final int PROXIED_HTTP2_PING_INTERVAL_MS = 15_000;

    private HttpsProxyTlsHelper() {
    }

    /**
     * Ensures proxied HTTP/2 connections send periodic PING frames so silently dropped or
     * idle-timed-out remote proxy tunnels are detected and torn down instead of hanging future
     * streams indefinitely. Direct connections are returned unchanged.
     */
    public static int adjustHttp2PingIntervalMs(Proxy routeProxy, int currentPingIntervalMs) {
        if (ProxyConfig.getMatchingActiveProxy(routeProxy) == null) {
            return currentPingIntervalMs;
        }
        if (currentPingIntervalMs <= 0 || currentPingIntervalMs > PROXIED_HTTP2_PING_INTERVAL_MS) {
            return PROXIED_HTTP2_PING_INTERVAL_MS;
        }
        return currentPingIntervalMs;
    }

    private static void tuneTunnelTcpSocket(Socket socket) {
        if (socket == null) {
            return;
        }
        try {
            socket.setTcpNoDelay(true);
        } catch (IOException ignored) {
        }
        try {
            socket.setKeepAlive(true);
        } catch (IOException ignored) {
        }
    }

    /**
     * Called by OkHttp's {@code RealConnection.connectSocket} when creating a socket for a
     * {@link Proxy.Type#SOCKS} route. Returns our self-contained {@link SocksProxySocket} when the
     * route matches the configured SOCKS proxy, or falls back to {@code new Socket(routeProxy)}.
     */
    public static Socket createSocksSocket(Proxy routeProxy) {
        ProxyConfig.ParsedProxy cfg = ProxyConfig.getMatchingActiveProxy(routeProxy);
        if (cfg != null && cfg.protocol.isSocks()) {
            return new SocksProxySocket(cfg);
        }
        return new Socket(routeProxy);
    }

    /**
     * Called right after OkHttp connects {@code rawSocket}.
     *
     * <ul>
     *   <li>For {@link SocksProxySocket}: unwraps and returns the underlying connected OS socket
     *       so OkHttp and Conscrypt operate directly on the native {@code FileDescriptor}.</li>
     *   <li>For configured {@code https://} proxies: establishes outer TLS and returns a
     *       {@link TunnelSocketWrapper} so inner TLS layers cleanly via ConscryptEngineSocket.</li>
     *   <li>For configured {@code http://} proxies and direct routes: returns {@code rawSocket}
     *       unchanged.</li>
     * </ul>
     */
    public static Socket upgradeSocketIfHttpsProxy(Socket rawSocket, Proxy routeProxy)
            throws IOException {
        if (rawSocket instanceof SocksProxySocket) {
            Socket unwrapped = ((SocksProxySocket) rawSocket).unwrapConnectedSocket();
            tuneTunnelTcpSocket(unwrapped);
            return unwrapped;
        }
        ProxyConfig.ParsedProxy cfg = ProxyConfig.getMatchingActiveProxy(routeProxy);
        if (cfg == null) {
            return rawSocket;
        }
        tuneTunnelTcpSocket(rawSocket);
        if (cfg.protocol != ProxyConfig.ProxyProtocol.HTTPS) {
            return rawSocket;
        }
        SSLSocket outerSsl = wrapWithOuterTls(rawSocket, cfg.host, cfg.port);
        return new TunnelSocketWrapper(outerSsl);
    }

    /**
     * Applies preemptive Basic {@code Proxy-Authorization} on OkHttp's {@code CONNECT} tunnel
     * {@code Request.Builder} when routing through a configured HTTP or HTTPS proxy with
     * credentials.
     */
    public static void applyProxyAuthToBuilder(Proxy routeProxy, Object requestBuilder) {
        ProxyConfig.ParsedProxy cfg = ProxyConfig.getMatchingActiveProxy(routeProxy);
        if (cfg != null && cfg.protocol.isHttpConnect() && cfg.proxyAuthHeader != null) {
            OkHttpBridge.setRequestBuilderHeader(
                    requestBuilder,
                    "Proxy-Authorization",
                    cfg.proxyAuthHeader
            );
        }
    }

    static SSLSocket wrapWithOuterTls(Socket rawSocket, String host, int port) throws IOException {
        int prevTimeout = 0;
        boolean adjustedTimeout = false;
        try {
            prevTimeout = rawSocket.getSoTimeout();
            if (prevTimeout <= 0) {
                rawSocket.setSoTimeout(OUTER_TLS_HANDSHAKE_TIMEOUT_MS);
                adjustedTimeout = true;
            }
        } catch (IOException ignored) {
        }

        SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        SSLSocket ssl = (SSLSocket) factory.createSocket(rawSocket, host, port, true);
        boolean success = false;
        try {
            if (adjustedTimeout) {
                ssl.setSoTimeout(OUTER_TLS_HANDSHAKE_TIMEOUT_MS);
            }
            SSLParameters params = ssl.getSSLParameters();
            params.setEndpointIdentificationAlgorithm("HTTPS");
            if (!isIpLiteral(host)) {
                params.setServerNames(Collections.singletonList(new SNIHostName(host)));
            }
            ssl.setSSLParameters(params);
            ssl.startHandshake();

            SSLSession session = ssl.getSession();
            if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(host, session)) {
                throw new SSLPeerUnverifiedException(
                        "TLS hostname verification failed for " + host
                );
            }
            if (adjustedTimeout) {
                try {
                    ssl.setSoTimeout(prevTimeout);
                } catch (IOException ignored) {
                }
            }
            success = true;
            return ssl;
        } finally {
            if (!success) {
                closeQuietly(ssl);
            }
        }
    }

    /**
     * Verifies proxy connectivity, authentication, tunneling, and verified inner TLS to
     * {@code usher.ttvnw.net:443} across all supported protocols.
     */
    public static String runSelfTest(String rawProxyUrl) {
        long startNs = System.nanoTime();
        ProxyConfig.ParsedProxy cfg;
        try {
            cfg = ProxyConfig.parseProxyUrl(rawProxyUrl);
        } catch (IllegalArgumentException e) {
            return "Invalid URL: " + e.getMessage();
        }

        if (cfg.protocol.isSocks()) {
            return runSocksSelfTest(cfg, startNs);
        }
        return runHttpConnectSelfTest(cfg, startNs);
    }

    private static String runHttpConnectSelfTest(ProxyConfig.ParsedProxy cfg, long startNs) {
        boolean isHttps = cfg.protocol == ProxyConfig.ProxyProtocol.HTTPS;
        Socket tcp = null;
        Socket tunnelBase = null;
        SSLSocket innerSsl = null;
        try {
            tcp = new Socket();
            tcp.connect(new InetSocketAddress(cfg.host, cfg.port), SELF_TEST_TIMEOUT_MS);
            tcp.setSoTimeout(SELF_TEST_TIMEOUT_MS);

            if (isHttps) {
                SSLSocket outerSsl = wrapWithOuterTls(tcp, cfg.host, cfg.port);
                tunnelBase = new TunnelSocketWrapper(outerSsl);
            } else {
                tunnelBase = tcp;
            }

            StringBuilder req = new StringBuilder();
            req.append("CONNECT usher.ttvnw.net:443 HTTP/1.1\r\n");
            req.append("Host: usher.ttvnw.net:443\r\n");
            req.append("Proxy-Connection: Keep-Alive\r\n");
            req.append("User-Agent: okhttp/4.12.0\r\n");
            if (cfg.proxyAuthHeader != null) {
                req.append("Proxy-Authorization: ").append(cfg.proxyAuthHeader).append("\r\n");
            }
            req.append("\r\n");

            OutputStream out = tunnelBase.getOutputStream();
            out.write(req.toString().getBytes(StandardCharsets.US_ASCII));
            out.flush();

            // Read directly from the unbuffered InputStream so zero inner-TLS bytes are read ahead.
            InputStream in = tunnelBase.getInputStream();
            String statusLine = readAsciiLine(in);
            if (statusLine == null) {
                return "Proxy closed connection before responding to CONNECT";
            }
            if (!statusLine.startsWith("HTTP/1.")) {
                return "Invalid HTTP CONNECT response: " + statusLine;
            }
            int headerLines = 0;
            String line;
            while ((line = readAsciiLine(in)) != null && !line.isEmpty()) {
                headerLines++;
                if (headerLines > MAX_CONNECT_HEADER_LINES) {
                    return "Proxy sent too many CONNECT response headers";
                }
            }
            if (line == null) {
                return "Proxy closed connection mid-CONNECT response";
            }

            int statusCode = parseHttpStatusCode(statusLine);
            if (statusCode == 407) {
                return "Auth failed (HTTP 407 Proxy Authentication Required)";
            }
            if (statusCode < 200 || statusCode >= 300) {
                return "CONNECT failed: " + statusLine;
            }

            innerSsl = wrapWithOuterTls(tunnelBase, "usher.ttvnw.net", 443);
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
            String chainDesc = isHttps
                    ? "HTTPS (Outer TLS + CONNECT " + statusCode + " + Inner TLS)"
                    : "HTTP (CONNECT " + statusCode + " + Inner TLS)";
            return "OK: " + chainDesc + " to usher.ttvnw.net (" + elapsedMs + " ms)";
        } catch (Exception e) {
            return formatFailure(e);
        } finally {
            closeQuietly(innerSsl);
            if (tunnelBase != null && tunnelBase != tcp) {
                closeQuietly(tunnelBase);
            }
            closeQuietly(tcp);
        }
    }

    private static String runSocksSelfTest(ProxyConfig.ParsedProxy cfg, long startNs) {
        SocksProxySocket socks = null;
        Socket rawConnected = null;
        SSLSocket innerSsl = null;
        try {
            socks = new SocksProxySocket(cfg);
            socks.setSoTimeout(SELF_TEST_TIMEOUT_MS);
            socks.connect(
                    InetSocketAddress.createUnresolved("usher.ttvnw.net", 443),
                    SELF_TEST_TIMEOUT_MS
            );
            rawConnected = socks.unwrapConnectedSocket();
            innerSsl = wrapWithOuterTls(rawConnected, "usher.ttvnw.net", 443);
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
            return "OK: " + cfg.protocol.scheme.toUpperCase(Locale.ROOT)
                    + " tunnel + Inner TLS to usher.ttvnw.net (" + elapsedMs + " ms)";
        } catch (Exception e) {
            return formatFailure(e);
        } finally {
            closeQuietly(innerSsl);
            closeQuietly(rawConnected);
            closeQuietly(socks);
        }
    }

    private static String formatFailure(Exception e) {
        String msg = e.getMessage();
        return "Test failed: " + e.getClass().getSimpleName()
                + (msg != null && !msg.isEmpty() ? ": " + msg : "");
    }

    private static String readAsciiLine(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder(64);
        int prev = -1;
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') {
                if (prev == '\r' && sb.length() > 0) {
                    sb.setLength(sb.length() - 1);
                }
                return sb.toString();
            }
            sb.append((char) b);
            prev = b;
            if (sb.length() > 8192) {
                throw new IOException("Header line too long");
            }
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private static int parseHttpStatusCode(String statusLine) {
        String[] parts = statusLine.trim().split("\\s+");
        if (parts.length < 2) {
            return -1;
        }
        try {
            return Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static boolean isIpLiteral(String host) {
        if (host == null) {
            return false;
        }
        return SocksProxySocket.parseIpv4Literal(host) != null
                || SocksProxySocket.parseIpv6Literal(host) != null;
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
