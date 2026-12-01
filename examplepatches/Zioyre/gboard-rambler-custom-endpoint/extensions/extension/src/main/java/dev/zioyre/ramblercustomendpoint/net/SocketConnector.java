package dev.zioyre.ramblercustomendpoint.net;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Collections;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Opens plain or TLS sockets with strict certificate + hostname verification.
 *
 * <p>Raw sockets are used (instead of {@code HttpURLConnection}) so {@code ws://} / {@code http://}
 * LAN gateways keep working even though Gboard's network security config disallows cleartext
 * HTTP, and so the client has zero dependencies.</p>
 */
public final class SocketConnector {
    private static volatile SSLSocketFactory sslFactoryOverride;
    private static volatile HostnameVerifier hostnameVerifierOverride;

    private SocketConnector() {
    }

    /** Test hook: supply a trust-store backed factory for a self-signed loopback TLS server. */
    public static void setTlsOverridesForTesting(SSLSocketFactory factory, HostnameVerifier verifier) {
        sslFactoryOverride = factory;
        hostnameVerifierOverride = verifier;
    }

    public static Socket open(
            String host, int port, boolean secure, int connectTimeoutMs, int readTimeoutMs)
            throws IOException {
        Socket raw = new Socket();
        try {
            raw.setTcpNoDelay(true);
            raw.setKeepAlive(true);
            raw.connect(new InetSocketAddress(host, port), connectTimeoutMs);
            raw.setSoTimeout(readTimeoutMs);
            if (!secure) {
                return raw;
            }
            SSLSocketFactory factory = sslFactoryOverride != null
                    ? sslFactoryOverride
                    : (SSLSocketFactory) SSLSocketFactory.getDefault();
            SSLSocket tls = (SSLSocket) factory.createSocket(raw, host, port, true);
            SSLParameters params = tls.getSSLParameters();
            params.setEndpointIdentificationAlgorithm("HTTPS");
            if (!isIpLiteral(host)) {
                params.setServerNames(Collections.singletonList(new SNIHostName(host)));
            }
            tls.setSSLParameters(params);
            tls.setSoTimeout(readTimeoutMs);
            tls.startHandshake();
            HostnameVerifier verifier = hostnameVerifierOverride != null
                    ? hostnameVerifierOverride
                    : HttpsURLConnection.getDefaultHostnameVerifier();
            if (!verifier.verify(host, tls.getSession())) {
                closeQuietly(tls);
                throw new SSLHandshakeException("TLS certificate does not match host " + host);
            }
            return tls;
        } catch (IOException | RuntimeException e) {
            closeQuietly(raw);
            throw e;
        }
    }

    static boolean isIpLiteral(String host) {
        if (host.indexOf(':') >= 0) {
            return true; // IPv6
        }
        return host.matches("\\d{1,3}(\\.\\d{1,3}){3}");
    }

    public static void closeQuietly(Socket socket) {
        if (socket == null) {
            return;
        }
        try {
            socket.close();
        } catch (Throwable ignored) {
            // Best effort.
        }
    }
}
