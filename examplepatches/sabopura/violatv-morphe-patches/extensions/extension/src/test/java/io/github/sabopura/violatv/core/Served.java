package io.github.sabopura.violatv.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** For tests: a server on this computer that answers each request with the next of its answers, then closes. */
public final class Served implements AutoCloseable {
    private final ServerSocket server;
    private final Thread answering;
    /** The time between each byte of a body sent piece by piece; 0 sends each whole. */
    private final long pieceMillis;
    /** The first line of each request, and the body of each POST. */
    public final List<String> asked = new ArrayList<>();

    /** Answers each request with an HTTP [statuses] (such as "404 Not Found") and [bodies] in turn. */
    public Served(String[] statuses, String[] bodies) throws IOException {
        this(statuses, bodies, 0);
    }

    /** Answers one request with [length] bytes, one every [pieceMillis]: a slow trickle that resets a read timeout with each. */
    public static Served trickling(int length, long pieceMillis) throws IOException {
        return new Served(new String[] {"200 OK"}, new String[] {new String(new char[length]).replace('\0', 'x')}, pieceMillis);
    }

    private Served(String[] statuses, String[] bodies, long pieceMillis) throws IOException {
        this.pieceMillis = pieceMillis;
        server = new ServerSocket(0, statuses.length, InetAddress.getLoopbackAddress());
        answering = new Thread(() -> {
            for (int i = 0; i < statuses.length; i++) {
                try (Socket client = server.accept()) {
                    BufferedReader request = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    int length = 0;
                    String first = request.readLine();
                    for (String line = first; line != null && !line.isEmpty(); line = request.readLine()) {
                        if (line.toLowerCase(java.util.Locale.ROOT).startsWith("content-length:")) length = Integer.parseInt(line.substring(15).trim());
                    }
                    char[] body = new char[length];
                    for (int read = 0; read < length; ) read += request.read(body, read, length - read);
                    synchronized (asked) {
                        asked.add(first + (length > 0 ? " " + new String(body) : ""));
                    }
                    OutputStream out = client.getOutputStream();
                    byte[] answer = bodies[i].getBytes(StandardCharsets.UTF_8);
                    out.write(("HTTP/1.1 " + statuses[i] + "\r\nContent-Length: " + answer.length + "\r\nConnection: close\r\n\r\n")
                            .getBytes(StandardCharsets.UTF_8));
                    if (pieceMillis == 0) out.write(answer);
                    for (int at = 0; pieceMillis > 0 && at < answer.length; at++) {
                        out.write(answer[at]);
                        out.flush();
                        Thread.sleep(pieceMillis);
                    }
                } catch (IOException | InterruptedException closed) {
                    // The reader gave up, or the server closed.
                    return;
                }
            }
        });
        answering.start();
    }

    /** The address of [path] on this server. */
    public String at(String path) {
        return "http://127.0.0.1:" + server.getLocalPort() + path;
    }

    @Override
    public void close() throws IOException {
        server.close();
        try {
            answering.join(5000);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }
}
