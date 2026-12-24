// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import app.edbfi.behaviour.net.http.Http;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import okhttp3.OkHttpClient;
import org.junit.Test;

/** Against a real server: {@code Redirects} counts on a redirect coming back, so the token never follows it. */
public final class SyncHttpTest {
    private final SyncHttp http = new SyncHttp(OkHttpClient::new);
    private final List<String> asked = Collections.synchronizedList(new ArrayList<>());

    /** A server on this machine that gives every request the same answer and notes its first line and token. */
    private ServerSocket answering(String status, String headers, String body) throws IOException {
        ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
        Thread thread = new Thread(() -> {
            while (true) {
                try (Socket socket = server.accept()) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                    for (String line; (line = in.readLine()) != null && !line.isEmpty(); ) {
                        if (line.startsWith("GET ") || line.startsWith("Authorization")) asked.add(line);
                    }
                    OutputStream out = socket.getOutputStream();
                    out.write(("HTTP/1.1 " + status + "\r\n" + headers + "Content-Length: " + body.length()
                            + "\r\nConnection: close\r\n\r\n" + body).getBytes(StandardCharsets.UTF_8));
                    out.flush();
                } catch (IOException closed) {
                    return;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
        return server;
    }

    private Http.Reply get(ServerSocket server, Map<String, String> headers, int maxBytes) throws IOException {
        return http.send("GET", "http://127.0.0.1:" + server.getLocalPort() + "/", headers, null, false, 5_000, maxBytes);
    }

    @Test
    public void givesARedirectBackUnfollowedAndUnread() throws IOException {
        try (ServerSocket server = answering("302 Found", "Location: /next\r\n", "x".repeat(64))) {
            Http.Reply reply = get(server, Collections.singletonMap("Authorization", "bearer token"), 16);
            assertEquals(302, reply.status);
            assertEquals("/next", reply.header("location"));
            assertEquals(0, reply.body.length);
            assertEquals(Arrays.asList("GET / HTTP/1.1", "Authorization: bearer token"), asked);
        }
    }

    @Test
    public void keepsEveryValueOfAHeaderAndLimitsTheBody() throws IOException {
        try (ServerSocket server = answering("404 Not Found", "Cache-Control: public\r\nCache-Control: max-age=60\r\n", "missing")) {
            Http.Reply reply = get(server, Collections.emptyMap(), 7);
            assertEquals(404, reply.status);
            assertArrayEquals("missing".getBytes(StandardCharsets.UTF_8), reply.body);
            assertEquals(Arrays.asList("public", "max-age=60"), reply.headers("cache-control"));
            assertThrows(Http.TooLarge.class, () -> get(server, Collections.emptyMap(), 6));
            assertEquals(0, get(server, Collections.emptyMap(), 0).body.length);
        }
    }

    @Test
    public void followsNoRedirectBetweenHttpAndHttps() throws IOException {
        try (ServerSocket server = answering("302 Found", "Location: https://127.0.0.1/\r\n", "")) {
            String url = "http://127.0.0.1:" + server.getLocalPort() + "/";
            assertEquals(302, http.send("GET", url, Collections.emptyMap(), null, true, 5_000, 16).status);
        }
    }

    @Test
    public void failsWithoutARequestForAHeaderOkHttpRefuses() throws IOException {
        try (ServerSocket server = answering("200 OK", "", "")) {
            assertThrows(IOException.class, () -> get(server, Collections.singletonMap("User-Agent", "Galaxy\u2122"), 16));
            assertEquals(Collections.emptyList(), asked);
        }
    }
}
