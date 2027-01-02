/*
 * Copyright 2026 Showshin
 * https://github.com/Showshin/Showshin-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

package dev.hyzor.extension.chesscom.misc;

import android.os.Build;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import dev.hyzor.extension.chesscom.Features;

/**
 * IPv4-first DNS ordering with full IPv6 fallback. Prevents 10-50s stalls on networks whose IPv6
 * routes silently blackhole Cloudflare/Lichess traffic while keeping IPv6-only networks working.
 */
public final class Network {
    private static final Map<String, HostTls> TLS_CACHE = new ConcurrentHashMap<>();

    private Network() {}

    private static boolean enabled() {
        return Features.preferIpv4Patched() && Features.isEnabled(Features.PREFER_IPV4);
    }

    /**
     * Drop-in replacement for OkHttp's Dns.SYSTEM.lookup(hostname) that returns IPv4 addresses
     * ahead of IPv6 while preserving OkHttp's NullPointerException -> UnknownHostException contract.
     * With the setting off it returns the system order unchanged.
     */
    public static List<InetAddress> lookup(String hostname) throws UnknownHostException {
        if (hostname == null) throw new UnknownHostException("hostname == null");
        try {
            List<InetAddress> addresses = Arrays.asList(InetAddress.getAllByName(hostname));
            return enabled() ? preferIpv4(addresses) : addresses;
        } catch (NullPointerException e) {
            UnknownHostException uhe = new UnknownHostException(
                "Broken system behaviour for dns lookup of " + hostname);
            uhe.initCause(e);
            throw uhe;
        }
    }

    /**
     * Reorders a DNS lookup result so IPv4 addresses are tried before IPv6, preserving relative
     * order and keeping all IPv6 addresses as fallback.
     */
    public static List<InetAddress> preferIpv4(List<InetAddress> addresses) {
        if (addresses == null || addresses.size() <= 1) return addresses;
        boolean seenV6 = false;
        boolean needsReorder = false;
        for (int i = 0; i < addresses.size(); i++) {
            if (addresses.get(i) instanceof Inet4Address) {
                if (seenV6) {
                    needsReorder = true;
                    break;
                }
            } else {
                seenV6 = true;
            }
        }
        if (!needsReorder) return addresses;
        List<InetAddress> ordered = new ArrayList<>(addresses.size());
        for (int i = 0; i < addresses.size(); i++) {
            InetAddress addr = addresses.get(i);
            if (addr instanceof Inet4Address) ordered.add(addr);
        }
        for (int i = 0; i < addresses.size(); i++) {
            InetAddress addr = addresses.get(i);
            if (!(addr instanceof Inet4Address)) ordered.add(addr);
        }
        return ordered;
    }

    /** An HTTP response: status code and the body of a 200, empty otherwise. */
    public static final class Reply {
        public final int code;
        public final byte[] body;

        Reply(int code, byte[] body) {
            this.code = code;
            this.body = body;
        }
    }

    /**
     * Sends one HTTP(S) request. With the setting on and an IPv4 address for the host, tries every
     * resolved IPv4 address in order with full TLS SNI and strict original-host verification, then
     * falls back to the original hostname URL (which also tries IPv6). With the setting off, or for
     * a non-HTTPS URL, an IP literal or an IPv6-only host, only the original URL is tried.
     */
    public static Reply request(String spec, String method, Map<String, String> headers, byte[] body,
        int connectTimeout, int readTimeout) throws IOException {
        URL url = new URL(spec);
        String host = url.getHost();
        IOException firstFailure = null;
        if (enabled() && "https".equalsIgnoreCase(url.getProtocol())
            && host != null && !host.isEmpty() && !isIpLiteral(host)) {
            List<InetAddress> addresses = null;
            try {
                addresses = preferIpv4(Arrays.asList(InetAddress.getAllByName(host)));
            } catch (IOException ignored) {
                // Let the ordinary URL attempt report the lookup failure.
            }
            if (addresses != null) {
                for (InetAddress address : addresses) {
                    if (!(address instanceof Inet4Address)) continue;
                    try {
                        return send(directConnection(url, host, address.getHostAddress()),
                            method, headers, body, connectTimeout, readTimeout);
                    } catch (IOException e) {
                        if (firstFailure == null) firstFailure = e;
                    }
                }
            }
        }
        try {
            return send((HttpURLConnection) url.openConnection(),
                method, headers, body, connectTimeout, readTimeout);
        } catch (IOException e) {
            if (firstFailure != null) e.addSuppressed(firstFailure);
            throw e;
        }
    }

    private static HttpsURLConnection directConnection(URL url, String host, String ipv4) throws IOException {
        int port = url.getPort();
        URL direct = new URL("https", ipv4, port, url.getFile());
        HttpsURLConnection connection = (HttpsURLConnection) direct.openConnection();
        String hostHeader = (port == -1 || port == 443) ? host : (host + ":" + port);
        connection.setRequestProperty("Host", hostHeader);
        HostTls tls;
        synchronized (TLS_CACHE) {
            tls = TLS_CACHE.get(host);
            if (tls == null) {
                tls = new HostTls(host);
                TLS_CACHE.put(host, tls);
            }
        }
        connection.setSSLSocketFactory(tls.socketFactory);
        connection.setHostnameVerifier(tls.hostnameVerifier);
        return connection;
    }

    private static Reply send(HttpURLConnection connection, String method, Map<String, String> headers,
        byte[] body, int connectTimeout, int readTimeout) throws IOException {
        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(connectTimeout);
            connection.setReadTimeout(readTimeout);
            if (headers != null) {
                for (Map.Entry<String, String> header : headers.entrySet()) {
                    if (header.getValue() != null) {
                        connection.setRequestProperty(header.getKey(), header.getValue());
                    }
                }
            }
            if (body != null) {
                connection.setDoOutput(true);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body);
                }
            }
            int code = connection.getResponseCode();
            byte[] response = new byte[0];
            if (code == HttpURLConnection.HTTP_OK) {
                try (InputStream in = connection.getInputStream()) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buffer = new byte[16384];
                    for (int n; (n = in.read(buffer)) != -1; ) out.write(buffer, 0, n);
                    response = out.toByteArray();
                }
            }
            return new Reply(code, response);
        } finally {
            connection.disconnect();
        }
    }

    static boolean isIpLiteral(String host) {
        if (host.indexOf(':') >= 0) return true;
        int dots = 0;
        for (int i = 0; i < host.length(); i++) {
            char c = host.charAt(i);
            if (c == '.') dots++;
            else if (c < '0' || c > '9') return false;
        }
        return dots == 3;
    }

    /** Cached per-hostname SNI factory and strict verifier so keep-alive connection pools hit. */
    private static final class HostTls {
        final SSLSocketFactory socketFactory;
        final HostnameVerifier hostnameVerifier;

        HostTls(String host) {
            SSLSocketFactory base = HttpsURLConnection.getDefaultSSLSocketFactory();
            HostnameVerifier baseVerifier = HttpsURLConnection.getDefaultHostnameVerifier();
            this.socketFactory = new SniSocketFactory(base, host);
            this.hostnameVerifier = (ignoredHost, session) -> baseVerifier.verify(host, session);
        }
    }

    private static final class SniSocketFactory extends SSLSocketFactory {
        private final SSLSocketFactory delegate;
        private final String host;

        SniSocketFactory(SSLSocketFactory delegate, String host) {
            this.delegate = delegate;
            this.host = host;
        }

        private Socket applySni(Socket socket) {
            if (socket instanceof SSLSocket) {
                SSLSocket ssl = (SSLSocket) socket;
                if (Build.VERSION.SDK_INT >= 24) {
                    try {
                        SSLParameters params = ssl.getSSLParameters();
                        params.setServerNames(Collections.singletonList(new SNIHostName(host)));
                        params.setEndpointIdentificationAlgorithm("HTTPS");
                        ssl.setSSLParameters(params);
                    } catch (Throwable ignored) {
                        // Older runtime without SNIHostName; the peer host still sets SNI.
                    }
                }
                // Wrap so Android's okhttp Platform.configureTlsExtensions cannot call Conscrypt's
                // setHostname(ipv4) via reflection and wipe out the SNI.
                return new FixedHostSSLSocket(ssl, host);
            }
            return socket;
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return delegate.getDefaultCipherSuites();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return delegate.getSupportedCipherSuites();
        }

        @Override
        public Socket createSocket(Socket s, String ignoredHost, int port, boolean autoClose) throws IOException {
            return applySni(delegate.createSocket(s, host, port, autoClose));
        }

        @Override
        public Socket createSocket(String ignoredHost, int port) throws IOException {
            return applySni(delegate.createSocket(host, port));
        }

        @Override
        public Socket createSocket(String ignoredHost, int port, InetAddress localHost, int localPort)
            throws IOException {
            return applySni(delegate.createSocket(host, port, localHost, localPort));
        }

        @Override
        public Socket createSocket(InetAddress address, int port) throws IOException {
            Socket raw = new Socket(address, port);
            return applySni(delegate.createSocket(raw, host, port, true));
        }

        @Override
        public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort)
            throws IOException {
            Socket raw = new Socket(address, port, localAddress, localPort);
            return applySni(delegate.createSocket(raw, host, port, true));
        }
    }

    /**
     * Thin SSLSocket delegate that preserves the real hostname SNI against Android's internal
     * OkHttp calling setHostname(ipv4) on Conscrypt sockets when connecting to an IPv4 URL.
     */
    private static final class FixedHostSSLSocket extends SSLSocket {
        private final SSLSocket delegate;
        private final String host;

        FixedHostSSLSocket(SSLSocket delegate, String host) {
            this.delegate = delegate;
            this.host = host;
        }

        @Override public void setSSLParameters(SSLParameters params) {
            if (Build.VERSION.SDK_INT >= 24) {
                try {
                    params.setServerNames(Collections.singletonList(new SNIHostName(host)));
                    params.setEndpointIdentificationAlgorithm("HTTPS");
                } catch (Throwable ignored) {}
            }
            delegate.setSSLParameters(params);
        }

        @Override public SSLParameters getSSLParameters() { return delegate.getSSLParameters(); }
        @Override public String[] getSupportedCipherSuites() { return delegate.getSupportedCipherSuites(); }
        @Override public String[] getEnabledCipherSuites() { return delegate.getEnabledCipherSuites(); }
        @Override public void setEnabledCipherSuites(String[] suites) { delegate.setEnabledCipherSuites(suites); }
        @Override public String[] getSupportedProtocols() { return delegate.getSupportedProtocols(); }
        @Override public String[] getEnabledProtocols() { return delegate.getEnabledProtocols(); }
        @Override public void setEnabledProtocols(String[] protocols) { delegate.setEnabledProtocols(protocols); }
        @Override public javax.net.ssl.SSLSession getSession() { return delegate.getSession(); }
        @Override public javax.net.ssl.SSLSession getHandshakeSession() {
            if (Build.VERSION.SDK_INT >= 24) return delegate.getHandshakeSession();
            throw new UnsupportedOperationException();
        }
        @Override public void addHandshakeCompletedListener(
            javax.net.ssl.HandshakeCompletedListener l) { delegate.addHandshakeCompletedListener(l); }
        @Override public void removeHandshakeCompletedListener(
            javax.net.ssl.HandshakeCompletedListener l) { delegate.removeHandshakeCompletedListener(l); }
        @Override public void startHandshake() throws IOException { delegate.startHandshake(); }
        @Override public void setUseClientMode(boolean mode) { delegate.setUseClientMode(mode); }
        @Override public boolean getUseClientMode() { return delegate.getUseClientMode(); }
        @Override public void setNeedClientAuth(boolean need) { delegate.setNeedClientAuth(need); }
        @Override public boolean getNeedClientAuth() { return delegate.getNeedClientAuth(); }
        @Override public void setWantClientAuth(boolean want) { delegate.setWantClientAuth(want); }
        @Override public boolean getWantClientAuth() { return delegate.getWantClientAuth(); }
        @Override public void setEnableSessionCreation(boolean flag) { delegate.setEnableSessionCreation(flag); }
        @Override public boolean getEnableSessionCreation() { return delegate.getEnableSessionCreation(); }
        @Override public void connect(java.net.SocketAddress endpoint) throws IOException { delegate.connect(endpoint); }
        @Override public void connect(java.net.SocketAddress endpoint, int timeout) throws IOException {
            delegate.connect(endpoint, timeout);
        }
        @Override public void bind(java.net.SocketAddress bindpoint) throws IOException { delegate.bind(bindpoint); }
        @Override public InetAddress getInetAddress() { return delegate.getInetAddress(); }
        @Override public InetAddress getLocalAddress() { return delegate.getLocalAddress(); }
        @Override public int getPort() { return delegate.getPort(); }
        @Override public int getLocalPort() { return delegate.getLocalPort(); }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return delegate.getRemoteSocketAddress(); }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return delegate.getLocalSocketAddress(); }
        @Override public java.nio.channels.SocketChannel getChannel() { return delegate.getChannel(); }
        @Override public java.io.InputStream getInputStream() throws IOException { return delegate.getInputStream(); }
        @Override public java.io.OutputStream getOutputStream() throws IOException { return delegate.getOutputStream(); }
        @Override public void setTcpNoDelay(boolean on) throws java.net.SocketException { delegate.setTcpNoDelay(on); }
        @Override public boolean getTcpNoDelay() throws java.net.SocketException { return delegate.getTcpNoDelay(); }
        @Override public void setSoLinger(boolean on, int linger) throws java.net.SocketException {
            delegate.setSoLinger(on, linger);
        }
        @Override public int getSoLinger() throws java.net.SocketException { return delegate.getSoLinger(); }
        @Override public void sendUrgentData(int data) throws IOException { delegate.sendUrgentData(data); }
        @Override public void setOOBInline(boolean on) throws java.net.SocketException { delegate.setOOBInline(on); }
        @Override public boolean getOOBInline() throws java.net.SocketException { return delegate.getOOBInline(); }
        @Override public synchronized void setSoTimeout(int timeout) throws java.net.SocketException {
            delegate.setSoTimeout(timeout);
        }
        @Override public synchronized int getSoTimeout() throws java.net.SocketException { return delegate.getSoTimeout(); }
        @Override public synchronized void setSendBufferSize(int size) throws java.net.SocketException {
            delegate.setSendBufferSize(size);
        }
        @Override public synchronized int getSendBufferSize() throws java.net.SocketException {
            return delegate.getSendBufferSize();
        }
        @Override public synchronized void setReceiveBufferSize(int size) throws java.net.SocketException {
            delegate.setReceiveBufferSize(size);
        }
        @Override public synchronized int getReceiveBufferSize() throws java.net.SocketException {
            return delegate.getReceiveBufferSize();
        }
        @Override public void setKeepAlive(boolean on) throws java.net.SocketException { delegate.setKeepAlive(on); }
        @Override public boolean getKeepAlive() throws java.net.SocketException { return delegate.getKeepAlive(); }
        @Override public void setTrafficClass(int tc) throws java.net.SocketException { delegate.setTrafficClass(tc); }
        @Override public int getTrafficClass() throws java.net.SocketException { return delegate.getTrafficClass(); }
        @Override public void setReuseAddress(boolean on) throws java.net.SocketException {
            delegate.setReuseAddress(on);
        }
        @Override public boolean getReuseAddress() throws java.net.SocketException { return delegate.getReuseAddress(); }
        @Override public synchronized void close() throws IOException { delegate.close(); }
        @Override public void shutdownInput() throws IOException { delegate.shutdownInput(); }
        @Override public void shutdownOutput() throws IOException { delegate.shutdownOutput(); }
        @Override public boolean isConnected() { return delegate.isConnected(); }
        @Override public boolean isBound() { return delegate.isBound(); }
        @Override public boolean isClosed() { return delegate.isClosed(); }
        @Override public boolean isInputShutdown() { return delegate.isInputShutdown(); }
        @Override public boolean isOutputShutdown() { return delegate.isOutputShutdown(); }
        @Override public String toString() { return delegate.toString(); }
    }
}
