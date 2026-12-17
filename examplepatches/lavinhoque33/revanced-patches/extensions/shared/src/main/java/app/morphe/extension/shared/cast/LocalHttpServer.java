/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6159
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.shared.cast;

import androidx.annotation.Nullable;

import java.io.BufferedInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.utils.Logger;

/**
 * Minimal HTTP server on the phone that a device on the same network plays media from.
 * Each request gets its own thread, and every response closes the connection.
 */
public final class LocalHttpServer implements Closeable {

    /**
     * @param path  Path below the root of the server, without the query.
     * @param range Value of the Range header, or null if there is none.
     */
    public record Request(String method, String path, @Nullable String range) {
    }

    public interface Handler {
        /**
         * Writes the response. The socket is closed afterward.
         */
        void handle(Request request, Socket socket, OutputStream output) throws IOException;
    }

    public static final String STATUS_OK = "200 OK";
    public static final String STATUS_NOT_FOUND = "404 Not Found";

    private static final int BACKLOG = 50;
    private static final int MAX_CONNECTIONS = 16;
    private static final int CLIENT_TIMEOUT_MILLISECONDS = 60_000;
    private static final int MAX_HEADER_LINES = 100;
    private static final int MAX_LINE_LENGTH = 8192;

    /**
     * Random first path segment, so other devices on the network cannot guess the urls.
     */
    private final String root = "/" + UUID.randomUUID() + "/";
    private final ServerSocket serverSocket;
    private final InetAddress localAddress;
    @Nullable
    private final InetAddress allowedClient;
    private final Handler handler;
    private final ExecutorService requestPool;
    private final Set<Socket> connections = new HashSet<>();

    /**
     * Serves on the network of the device.
     *
     * @param device        Address of the device that plays the media.
     * @param allowedClient The only address served, or null to serve every device on the network,
     *                      such as speaker apps that load the cover.
     */
    public LocalHttpServer(InetAddress device, @Nullable InetAddress allowedClient, String name, Handler handler)
            throws IOException {
        this.localAddress = getLocalAddress(device);
        this.allowedClient = allowedClient;
        this.handler = handler;
        serverSocket = new ServerSocket(0, BACKLOG, localAddress);
        requestPool = Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable, name + " request");
            thread.setDaemon(true);
            return thread;
        });
        Thread thread = new Thread(this::acceptConnections, name);
        thread.setDaemon(true);
        thread.start();
        Logger.printInfo(() -> name + " listening on port " + serverSocket.getLocalPort());
    }

    /**
     * @return Address of this phone on the subnet of the device.
     */
    private static InetAddress getLocalAddress(InetAddress device) throws IOException {
        // Reads the interfaces only, so it can run on the main thread.
        @Nullable Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        if (interfaces != null) {
            for (NetworkInterface networkInterface : Collections.list(interfaces)) {
                if (!networkInterface.isUp() || networkInterface.isLoopback()
                        || (device instanceof Inet6Address ipv6 && ipv6.getScopeId() != 0
                            && ipv6.getScopeId() != networkInterface.getIndex())) {
                    continue;
                }
                for (InterfaceAddress interfaceAddress : networkInterface.getInterfaceAddresses()) {
                    InetAddress address = interfaceAddress.getAddress();
                    if (isSameSubnet(address, device, interfaceAddress.getNetworkPrefixLength())) {
                        return address;
                    }
                }
            }
        }
        throw new IOException("Not on the network of " + device);
    }

    private static boolean isSameSubnet(InetAddress address, InetAddress device, int prefixLength) {
        byte[] a = address.getAddress();
        byte[] b = device.getAddress();
        if (a.length != b.length || prefixLength <= 0 || prefixLength > a.length * Byte.SIZE) {
            return false;
        }
        for (int bit = 0; bit < prefixLength; bit++) {
            final int mask = 0x80 >> (bit % Byte.SIZE);
            if ((a[bit / Byte.SIZE] & mask) != (b[bit / Byte.SIZE] & mask)) {
                return false;
            }
        }
        return true;
    }

    public String getUrl(String path) {
        String host = localAddress.getHostAddress();
        if (localAddress instanceof Inet6Address) {
            // A link-local scope ID names a local interface, not the interface on the recipient.
            int scope = host.indexOf('%');
            host = "[" + (scope < 0 ? host : host.substring(0, scope)) + "]";
        }
        return "http://" + host + ":" + serverSocket.getLocalPort() + root + path;
    }

    private void acceptConnections() {
        while (!serverSocket.isClosed()) {
            Socket socket;
            try {
                socket = serverSocket.accept();
            } catch (IOException ex) {
                if (!serverSocket.isClosed()) {
                    Logger.printException(() -> "Accept failure", ex);
                }
                return;
            }

            if (allowedClient != null && !allowedClient.equals(socket.getInetAddress())) {
                closeQuietly(socket);
                continue;
            }

            synchronized (connections) {
                if (serverSocket.isClosed() || connections.size() >= MAX_CONNECTIONS) {
                    closeQuietly(socket);
                    continue;
                }
                connections.add(socket);
                requestPool.execute(() -> serveConnection(socket));
            }
        }
    }

    private void serveConnection(Socket socket) {
        try {
            socket.setSoTimeout(CLIENT_TIMEOUT_MILLISECONDS);
            InputStream input = new BufferedInputStream(socket.getInputStream());
            OutputStream output = socket.getOutputStream();
            Request request = readRequest(input, root);
            if (request == null) {
                writeHead(output, STATUS_NOT_FOUND);
            } else {
                handler.handle(request, socket, output);
            }
            output.flush();
        } catch (IOException ex) {
            // Receivers close requests after seeking or when playback stops.
            Logger.printDebug(() -> "Request ended: " + ex.getMessage());
        } finally {
            closeQuietly(socket);
            synchronized (connections) {
                connections.remove(socket);
            }
        }
    }

    @Nullable
    static Request readRequest(InputStream input, String root) throws IOException {
        String requestLine = readLine(input);
        int methodEnd = requestLine.indexOf(' ');
        int targetEnd = requestLine.indexOf(' ', methodEnd + 1);
        if (methodEnd <= 0 || targetEnd <= methodEnd + 1) {
            throw new IOException("Invalid HTTP request line");
        }
        String method = requestLine.substring(0, methodEnd);
        String version = requestLine.substring(targetEnd + 1);
        if (!version.equals("HTTP/1.1") && !version.equals("HTTP/1.0")) {
            throw new IOException("Unsupported HTTP version");
        }
        if ((!method.equals("GET") && !method.equals("HEAD") && !method.equals("OPTIONS"))
                || !requestLine.startsWith(root, methodEnd + 1)) {
            return null;
        }

        int pathStart = methodEnd + 1 + root.length();
        int query = requestLine.indexOf('?', pathStart);
        String path = requestLine.substring(pathStart, query >= 0 && query < targetEnd ? query : targetEnd);
        String range = null;
        for (int index = 0; index < MAX_HEADER_LINES; index++) {
            String header = readLine(input);
            if (header.isEmpty()) {
                return new Request(method, path, range);
            }
            if (header.regionMatches(true, 0, "Range:", 0, "Range:".length())) {
                if (range != null) {
                    throw new IOException("Duplicate HTTP Range header");
                }
                range = header.substring("Range:".length()).trim();
            }
        }
        throw new IOException("Too many HTTP headers");
    }

    /**
     * Writes the status line and the headers of a response that closes the connection.
     *
     * @param headers Header lines, such as "Content-Type: audio/wav".
     */
    public static void writeHead(OutputStream output, String status, String... headers) throws IOException {
        StringBuilder head = new StringBuilder("HTTP/1.1 ").append(status).append("\r\n");
        for (String header : headers) {
            head.append(header).append("\r\n");
        }
        head.append("Connection: close\r\n\r\n");
        output.write(head.toString().getBytes(StandardCharsets.US_ASCII));
    }

    private static String readLine(InputStream input) throws IOException {
        StringBuilder line = new StringBuilder();
        while (line.length() < MAX_LINE_LENGTH) {
            int character = input.read();
            if (character < 0) {
                throw new IOException("Incomplete HTTP headers");
            }
            if (character == '\n') {
                int end = line.length() - 1;
                return end >= 0 && line.charAt(end) == '\r' ? line.substring(0, end) : line.toString();
            }
            line.append((char) character);
        }
        throw new IOException("HTTP header line is too long");
    }

    private static void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException ex) {
            Logger.printDebug(() -> "Could not close socket", ex);
        }
    }

    @Override
    public void close() throws IOException {
        synchronized (connections) {
            try {
                serverSocket.close();
            } finally {
                for (Socket socket : connections) {
                    closeQuietly(socket);
                }
                requestPool.shutdownNow();
            }
        }
    }
}
