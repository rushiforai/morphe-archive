// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.net.http;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import org.junit.Test;

public class HttpTest {
    @Test
    public void keepsAPlainAgent() {
        String agent = "Dalvik/2.1.0 (Linux; U; Android 15; Pixel 9 Build/AP3A)";
        assertEquals(agent, Http.headerSafe(agent));
    }

    @Test
    public void replacesWhatAHeaderCantHold() {
        assertEquals("Dalvik/2.1.0 (Linux; U; Android 14; Galaxy? ??? Build/X)?",
                Http.headerSafe("Dalvik/2.1.0 (Linux; U; Android 14; Galaxy™ 樂天版 Build/X)\n"));
    }

    @Test
    public void fallsBackWhenTheSystemHasNone() {
        assertEquals("Dalvik/2.1.0 (Linux; Android)", Http.headerSafe(null));
        assertEquals("Dalvik/2.1.0 (Linux; Android)", Http.headerSafe(""));
    }

    @Test
    public void readsABodyUpToTheLimit() throws Exception {
        byte[] body = new byte[64 * 1024];
        body[body.length - 1] = 7;
        assertArrayEquals(body, Http.read(new ByteArrayInputStream(body), body.length));
    }

    @Test
    public void refusesALargerBody() throws Exception {
        try {
            Http.read(new ByteArrayInputStream(new byte[64 * 1024 + 1]), 64 * 1024);
            fail("Read a body past the limit");
        } catch (Http.TooLarge expected) {
            // An IOException like any failed request: answer() makes it the server's answer.
        }
    }

    @Test
    public void neverReadsTheBodyOfARedirectItDoesntFollow() throws Exception {
        try (ServerSocket server = answering("302 Found", "Location: /next\r\n", 1024 * 1024)) {
            Http.Reply reply = Http.send("GET", url(server), Collections.emptyMap(), null, false, 5_000, 16);
            assertEquals(302, reply.status);
            assertEquals("/next", reply.header("Location"));
            assertEquals(0, reply.body.length);
        }
    }

    @Test
    public void neverReadsTheBodyOfAnErrorWhenAskedForA200sOnly() throws Exception {
        try (ServerSocket server = answering("503 Service Unavailable", "", 1024 * 1024)) {
            Http.Reply reply = Http.send("GET", url(server), Collections.emptyMap(), null, true, 5_000, 16, true);
            assertEquals(503, reply.status);
            assertEquals(0, reply.body.length);
        }
    }

    @Test
    public void neverReadsTheBodyOfA200WhenAskedForHeadersOnly() throws Exception {
        try (ServerSocket server = answering("200 OK", "Location: /a\r\nlocation: /b\r\n", 1024 * 1024)) {
            Http.Reply reply = Http.headersOnly(url(server), Collections.emptyMap(), 5_000);
            assertEquals(200, reply.status);
            assertEquals(2, reply.headers("Location").size());
            assertEquals(0, reply.body.length);
        }
    }

    @Test
    public void refusesALargerFinalAnswer() throws Exception {
        try (ServerSocket server = answering("200 OK", "", 17)) {
            Http.send("GET", url(server), Collections.emptyMap(), null, false, 5_000, 16);
            fail("Read a body past the limit");
        } catch (Http.TooLarge expected) {
            // An IOException like any failed request: answer() makes it the server's answer.
        }
    }

    @Test
    public void answersALargerFinalAnswerAsTheServers() throws Exception {
        try (ServerSocket server = answering("200 OK", "", 17)) {
            Http.answer(Http.NETWORK, "GET", url(server), Collections.emptyMap(), false, 5_000, 16);
            fail("Read a body past the limit");
        } catch (IllegalStateException expected) {
            // Not an IOException, which callers such as Imgur's and Tenor's take for a lost connection.
            assertTrue(expected.getCause() instanceof Http.TooLarge);
        }
    }

    /** A server that answers one request with this status, extra header lines and a body of that many bytes. */
    private static ServerSocket answering(String status, String headers, int bodyBytes) throws IOException {
        ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
        Thread thread = new Thread(() -> {
            try (Socket socket = server.accept()) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.ISO_8859_1));
                for (String line; (line = in.readLine()) != null && !line.isEmpty(); ) {
                    // The request's headers.
                }
                OutputStream out = socket.getOutputStream();
                out.write(("HTTP/1.1 " + status + "\r\n" + headers + "Content-Length: " + bodyBytes
                        + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
                out.write(new byte[bodyBytes]);
            } catch (IOException closed) {
                // The client stopped reading.
            }
        });
        thread.setDaemon(true);
        thread.start();
        return server;
    }

    private static String url(ServerSocket server) {
        return "http://" + server.getInetAddress().getHostAddress() + ":" + server.getLocalPort() + "/";
    }
}
