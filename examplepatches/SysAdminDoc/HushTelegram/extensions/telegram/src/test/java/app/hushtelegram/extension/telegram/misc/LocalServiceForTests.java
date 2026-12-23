/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** An AI service on this computer for Ask assistant's tests (#133). It answers however the test says to, piece by piece. */
public final class LocalServiceForTests implements AutoCloseable {
    /** One request as it arrived. */
    public static final class Request {
        public final String line;
        final List<String> headers;
        public final String body;

        Request(String line, List<String> headers, String body) {
            this.line = line;
            this.headers = headers;
            this.body = body;
        }

        /** The header's value, or empty when it wasn't sent. */
        public String header(String name) {
            for (String header : headers) {
                if (header.toLowerCase(Locale.ROOT).startsWith(name.toLowerCase(Locale.ROOT) + ":")) return header.substring(name.length() + 1).trim();
            }
            return "";
        }
    }

    /** Writes the answer, headers included. */
    public interface Answers {
        void to(Request request, OutputStream out) throws IOException;
    }

    public final List<Request> seen = Collections.synchronizedList(new ArrayList<>());
    private final List<Closeable> open = Collections.synchronizedList(new ArrayList<>());
    private final ServerSocket socket;

    public LocalServiceForTests(Answers answers) throws IOException {
        socket = new ServerSocket(0, 8, InetAddress.getByAddress(new byte[]{127, 0, 0, 1}));
        Thread thread = new Thread(() -> {
            while (!socket.isClosed()) {
                try {
                    Socket client = socket.accept();
                    open.add(client);
                    Thread each = new Thread(() -> serve(client, answers), "local-service-request");
                    each.setDaemon(true);
                    each.start();
                } catch (IOException closed) {
                    return;
                }
            }
        }, "local-service");
        thread.setDaemon(true);
        thread.start();
    }

    private void serve(Socket client, Answers answers) {
        try (Socket each = client) {
            Request request = read(each.getInputStream());
            if (request == null) return;
            seen.add(request);
            answers.to(request, each.getOutputStream());
            each.getOutputStream().flush();
        } catch (IOException gone) {
            // The app hung up, which is what some of the tests are for.
        }
    }

    /** What a person would type as the address. */
    public String address() {
        return "http://127.0.0.1:" + socket.getLocalPort();
    }

    /** A whole answer with a body. */
    public static byte[] answer(String status, String type, String body) {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        byte[] head = ("HTTP/1.1 " + status + "\r\nContent-Type: " + type + "\r\nContent-Length: " + bytes.length
                + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8);
        byte[] all = new byte[head.length + bytes.length];
        System.arraycopy(head, 0, all, 0, head.length);
        System.arraycopy(bytes, 0, all, head.length, bytes.length);
        return all;
    }

    /** The start of an answer that comes in pieces and ends when the connection does. */
    public static byte[] streaming() {
        return "HTTP/1.1 200 OK\r\nContent-Type: text/event-stream\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.UTF_8);
    }

    /** One streamed piece holding [words]. */
    public static byte[] piece(String words) {
        return ("data: {\"choices\":[{\"index\":0,\"delta\":{\"content\":" + org.json.JSONObject.quote(words) + "}}]}\n\n").getBytes(StandardCharsets.UTF_8);
    }

    public static byte[] end() {
        return "data: {\"choices\":[{\"index\":0,\"delta\":{},\"finish_reason\":\"stop\"}]}\n\ndata: [DONE]\n\n".getBytes(StandardCharsets.UTF_8);
    }

    private static Request read(InputStream in) throws IOException {
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        for (int last = 0, b; ; ) {
            if ((b = in.read()) == -1) return null;
            head.write(b);
            last = (last << 8) | b;
            if (last == 0x0d0a0d0a) break;
        }
        List<String> lines = new ArrayList<>(java.util.Arrays.asList(head.toString("UTF-8").trim().split("\r\n")));
        String line = lines.remove(0);
        int length = 0;
        for (String header : lines) {
            if (header.toLowerCase(Locale.ROOT).startsWith("content-length:")) length = Integer.parseInt(header.substring(15).trim());
        }
        byte[] body = new byte[length];
        for (int read = 0, n; read < length && (n = in.read(body, read, length - read)) != -1; ) read += n;
        return new Request(line.substring(0, line.lastIndexOf(' ')), lines, new String(body, StandardCharsets.UTF_8));
    }

    @Override public void close() throws IOException {
        socket.close();
        synchronized (open) {
            for (Closeable each : open) each.close();
        }
    }
}
