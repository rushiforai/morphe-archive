/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-11
 */

package app.morphe.extension.youtube.testing;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * Minimal HTTP/1.1 server on the loopback interface for tests. The Android compile classpath has no
 * {@code com.sun.net.httpserver}. Records every request, answers each with the given function and
 * closes the connection after the answer.
 */
public final class RecordingHttpServer {

    public static final class Request {
        public final String method;
        public final String path;
        /** Request target as sent, including the raw query when present. */
        public final String target;
        /** Header names in lower case. */
        public final Map<String, String> headers;
        public final String body;

        Request(String method, String target, Map<String, String> headers, String body) {
            this.method = method;
            this.target = target;
            int queryStart = target.indexOf('?');
            this.path = queryStart < 0 ? target : target.substring(0, queryStart);
            this.headers = headers;
            this.body = body;
        }
    }

    public static final class Reply {
        final int status;
        final String body;
        final Map<String, String> headers = new HashMap<>();

        public Reply(int status, String contentType, String body) {
            this.status = status;
            this.body = body;
            headers.put("Content-Type", contentType);
        }

        public Reply header(String name, String value) {
            headers.put(name, value);
            return this;
        }
    }

    private final ServerSocket socket;
    private final Function<Request, Reply> responder;
    private final List<Request> requests = Collections.synchronizedList(new ArrayList<>());

    public RecordingHttpServer(Function<Request, Reply> responder) throws IOException {
        this(InetAddress.getLoopbackAddress(), responder);
    }

    public RecordingHttpServer(InetAddress address, Function<Request, Reply> responder) throws IOException {
        this.responder = responder;
        socket = new ServerSocket(0, 50, address);

        Thread acceptor = new Thread(this::acceptLoop, "RecordingHttpServer");
        acceptor.setDaemon(true);
        acceptor.start();
    }

    public int port() {
        return socket.getLocalPort();
    }

    /** Requests received so far, oldest first. */
    public List<Request> requests() {
        synchronized (requests) {
            return new ArrayList<>(requests);
        }
    }

    public void stop() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    private void acceptLoop() {
        while (!socket.isClosed()) {
            try {
                Socket client = socket.accept();
                Thread worker = new Thread(() -> serve(client), "RecordingHttpServer-client");
                worker.setDaemon(true);
                worker.start();
            } catch (IOException ignored) {
                return;
            }
        }
    }

    private void serve(Socket client) {
        try (Socket connection = client) {
            Request request = readRequest(connection.getInputStream());
            requests.add(request);
            writeReply(connection, responder.apply(request));
        } catch (IOException ignored) {
        }
    }

    private static Request readRequest(InputStream in) throws IOException {
        String[] requestLine = readLine(in).split(" ");
        Map<String, String> headers = new HashMap<>();
        String line;
        while (!(line = readLine(in)).isEmpty()) {
            int colon = line.indexOf(':');
            headers.put(line.substring(0, colon).trim().toLowerCase(Locale.ROOT), line.substring(colon + 1).trim());
        }

        byte[] body = new byte[Integer.parseInt(headers.getOrDefault("content-length", "0"))];
        int read = 0;
        while (read < body.length) {
            int count = in.read(body, read, body.length - read);
            if (count < 0) throw new IOException("Request body ended early");
            read += count;
        }
        return new Request(requestLine[0], requestLine[1], headers, new String(body, StandardCharsets.UTF_8));
    }

    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int value;
        while ((value = in.read()) != -1 && value != '\n') {
            if (value != '\r') line.write(value);
        }
        if (value == -1 && line.size() == 0) throw new IOException("Connection closed");
        return line.toString("UTF-8");
    }

    private static void writeReply(Socket connection, Reply reply) throws IOException {
        byte[] body = reply.body.getBytes(StandardCharsets.UTF_8);
        StringBuilder head = new StringBuilder("HTTP/1.1 ").append(reply.status).append(" Status\r\n");
        for (Map.Entry<String, String> header : reply.headers.entrySet()) {
            head.append(header.getKey()).append(": ").append(header.getValue()).append("\r\n");
        }
        head.append("Content-Length: ").append(body.length).append("\r\nConnection: close\r\n\r\n");

        connection.getOutputStream().write(head.toString().getBytes(StandardCharsets.UTF_8));
        connection.getOutputStream().write(body);
        connection.getOutputStream().flush();
    }
}
