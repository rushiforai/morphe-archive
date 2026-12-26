/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.security.NetworkSecurityPolicy;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/** Bounded, unauthenticated HEAD preview using the exact addresses admitted for each hop. */
final class PinnedLinkHead {
    private static final int HOPS = 5;
    private static final int TIMEOUT_MS = 3500;
    private static final int MAX_HEADERS = 16 * 1024;
    private static final int MAX_LINE = 4096;
    private static final int MAX_URL = 4096;

    private PinnedLinkHead() { }

    interface Lookup { InetAddress[] lookup(String host) throws IOException; }
    interface Head { Response fetch(URI request, InetAddress peer) throws IOException; }

    static final class Response {
        final int status;
        final String location;
        Response(int status, String location) { this.status = status; this.location = location; }
    }

    static String follow(String url) {
        return follow(url, InetAddress::getAllByName, PinnedLinkHead::request);
    }

    // An incomplete, blocked, ambiguous or looping chain has no confirmed destination.
    static String follow(String url, Lookup lookup, Head head) {
        try {
            URI uri = parse(url);
            Set<URI> visited = new HashSet<>();
            for (int hop = 0; hop < HOPS && visited.add(uri); hop++) {
                InetAddress[] answers = lookup.lookup(uri.getHost());
                if (answers == null || answers.length == 0) return null;
                for (InetAddress answer : answers) {
                    if (!publicPeer(answer)) return null;
                }
                Response response = head.fetch(uri, answers[0]);
                if (response.status >= 200 && response.status < 300) return uri.toASCIIString();
                if (response.status != 301 && response.status != 302 && response.status != 303
                        && response.status != 307 && response.status != 308) return null;
                if (response.location == null || response.location.isEmpty()) return null;
                URI next = parse(uri.resolve(response.location).toString());
                if (https(uri) && !https(next)) return null;
                uri = next;
            }
        } catch (IOException | IllegalArgumentException | SecurityException unavailable) {
            return null;
        }
        return null;
    }

    static URI parse(String value) {
        if (value == null || value.length() > MAX_URL) throw new IllegalArgumentException("Missing or oversized URL");
        URI input = URI.create(value.trim());
        String ascii = input.toASCIIString();
        if (ascii.length() > MAX_URL) throw new IllegalArgumentException("Oversized URL");
        int fragment = ascii.indexOf('#');
        URI uri = URI.create(fragment < 0 ? ascii : ascii.substring(0, fragment));
        String host = uri.getHost();
        int defaultPort = https(uri) ? 443 : 80;
        if ((!https(uri) && !"http".equalsIgnoreCase(uri.getScheme()))
                || host == null || host.isEmpty() || host.indexOf('%') >= 0
                || uri.getRawUserInfo() != null || (uri.getPort() != -1 && uri.getPort() != defaultPort)) {
            throw new IllegalArgumentException("Unsupported preview URL");
        }
        return uri;
    }

    private static boolean https(URI uri) { return "https".equalsIgnoreCase(uri.getScheme()); }

    private static boolean publicPeer(InetAddress address) {
        return address != null && !address.isAnyLocalAddress() && !address.isLoopbackAddress()
            && !address.isLinkLocalAddress() && !address.isSiteLocalAddress() && !address.isMulticastAddress()
            && PhishingLinkGuard.isPublicIpBytes(address.getAddress());
    }

    private static Response request(URI uri, InetAddress peer) throws IOException {
        // Direct sockets must not override an explicitly configured HTTP proxy.
        ProxySelector selector = ProxySelector.getDefault();
        List<Proxy> proxies = selector == null ? null : selector.select(uri);
        if (proxies != null)
            for (Proxy proxy : proxies) if (proxy == null || proxy.type() != Proxy.Type.DIRECT)
                throw new IOException("Proxy transport is not supported");
        boolean tls = https(uri);
        String host = uri.getHost();
        String tlsHost = host.startsWith("[") ? host.substring(1, host.length() - 1) : host;
        if (!tls && !NetworkSecurityPolicy.getInstance().isCleartextTrafficPermitted(host))
            throw new IOException("Cleartext preview denied by the platform");
        int port = tls ? 443 : 80;
        if (!publicPeer(peer)) throw new IOException("Invalid preview peer");
        try (Socket socket = new Socket(Proxy.NO_PROXY)) {
            socket.connect(new InetSocketAddress(peer, port), TIMEOUT_MS);
            socket.setSoTimeout(TIMEOUT_MS);
            if (!tls) return exchange(socket, uri);
            SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            try (SSLSocket secure = (SSLSocket) factory.createSocket(socket, tlsHost, port, true)) {
                secure.setSoTimeout(TIMEOUT_MS);
                SSLParameters params = secure.getSSLParameters();
                params.setEndpointIdentificationAlgorithm("HTTPS");
                secure.setSSLParameters(params);
                secure.startHandshake();
                return exchange(secure, uri);
            }
        }
    }

    private static Response exchange(Socket connection, URI uri) throws IOException {
        String path = uri.getRawPath();
        if (path == null || path.isEmpty()) path = "/";
        String query = uri.getRawQuery();
        String head = "HEAD " + path + (query == null ? "" : "?" + query) + " HTTP/1.1\r\n"
            + "Host: " + uri.getHost() + "\r\nUser-Agent: ZaxorLinkGuard/1.0\r\nConnection: close\r\n\r\n";
        connection.getOutputStream().write(head.getBytes(StandardCharsets.US_ASCII));
        try (BufferedInputStream in = new BufferedInputStream(connection.getInputStream())) {
            return readResponse(in);
        }
    }

    static Response readResponse(java.io.InputStream in) throws IOException {
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(TIMEOUT_MS);
        int[] consumed = {0};
        String status = readLine(in, consumed, deadline);
        if (!status.matches("HTTP/1\\.[01] [1-5][0-9]{2}( .*)?")) throw new IOException("Invalid HTTP status");
        int code = Integer.parseInt(status.substring(9, 12));
        String location = null;
        for (String header; !(header = readLine(in, consumed, deadline)).isEmpty();) {
            int colon = header.indexOf(':');
            if (colon < 1 || !header.substring(0, colon).matches("[!#$%&'*+.^_`|~0-9A-Za-z-]+"))
                throw new IOException("Invalid HTTP header");
            if (!header.substring(0, colon).equalsIgnoreCase("Location")) continue;
            if (location != null) throw new IOException("Ambiguous Location");
            location = header.substring(colon + 1).trim();
        }
        return new Response(code, location);
    }

    private static String readLine(java.io.InputStream in, int[] consumed, long deadline) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream(128);
        while (line.size() < MAX_LINE) {
            int b = readByte(in, consumed, deadline);
            if (b == '\r') {
                if (readByte(in, consumed, deadline) != '\n') throw new IOException("Invalid HTTP line ending");
                return new String(line.toByteArray(), StandardCharsets.US_ASCII);
            }
            if ((b < 0x20 && b != '\t') || b >= 0x7f) throw new IOException("Invalid HTTP header bytes");
            line.write(b);
        }
        throw new IOException("HTTP line too long");
    }

    private static int readByte(java.io.InputStream in, int[] consumed, long deadline) throws IOException {
        if (++consumed[0] > MAX_HEADERS) throw new IOException("HTTP headers too large");
        if (System.nanoTime() - deadline >= 0) throw new SocketTimeoutException("HTTP header deadline");
        int value = in.read();
        if (value < 0) throw new EOFException();
        return value;
    }
}
