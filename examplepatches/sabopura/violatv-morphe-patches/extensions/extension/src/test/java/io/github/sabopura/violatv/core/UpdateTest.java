package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** The new version notice: the bundle file's version, read within its limits, compared, and checked once a day. */
public class UpdateTest {
    private ServerSocket server;
    private final String[] agent = new String[1];
    private final Context context = mock(Context.class);
    private final MemoryPreferences stored = new MemoryPreferences();

    /** Each path's status line and body; android.jar has no HTTP server, so a plain socket answers. */
    private final Map<String, String[]> answers = new HashMap<>();

    @Before
    public void start() throws IOException {
        Switches.reset();
        when(context.getSharedPreferences(Update.FILE, Context.MODE_PRIVATE)).thenReturn(stored);
        answers.put("/bundle.json", new String[] {"200 OK", "{\n  \"created_at\": \"2026-12-01\",\n  \"version\": \"1.2.0\",\n  \"public_key\": \"x\"\n}"});
        answers.put("/gone", new String[] {"404 Not Found", "not here"});
        answers.put("/moved", new String[] {"302 Found\r\nLocation: /bundle.json", ""});
        char[] big = new char[Update.MOST];
        Arrays.fill(big, ' ');
        answers.put("/full", new String[] {"200 OK", new String(big)});
        answers.put("/over", new String[] {"200 OK", new String(big) + " "});
        server = new ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"));
        Thread serving = new Thread(() -> {
            while (!server.isClosed()) {
                try {
                    Socket client = server.accept();
                    // A client each: a slow answer doesn't hold up the next request.
                    Thread answering = new Thread(() -> {
                        try (Socket open = client) {
                            serve(open);
                        } catch (IOException | InterruptedException closed) {
                            // The client left, or the test ended.
                        }
                    });
                    answering.setDaemon(true);
                    answering.start();
                } catch (IOException closed) {
                    // The test ended.
                }
            }
        });
        serving.setDaemon(true);
        serving.start();
    }

    private void serve(Socket client) throws IOException, InterruptedException {
        BufferedReader request = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
        String path = request.readLine().split(" ")[1];
        for (String header = request.readLine(); header != null && !header.isEmpty(); header = request.readLine()) {
            if (header.toLowerCase(java.util.Locale.ROOT).startsWith("user-agent:")) agent[0] = header.substring(11).trim();
        }
        OutputStream out = client.getOutputStream();
        if (path.equals("/drip") || path.equals("/late")) {
            // /drip: the head at once, then a byte each 100 ms, each read well within its own timeout.
            // /late: the head after 600 ms and a byte after 1500 ms, the wait for that byte within its own timeout.
            boolean late = path.equals("/late");
            Thread.sleep(late ? 600 : 0);
            out.write("HTTP/1.1 200 OK\r\nContent-Length: 1000\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
            for (int i = 0; i < 1000; i++) {
                Thread.sleep(late ? 900 : 100);
                out.write(' ');
                out.flush();
            }
            return;
        }
        String[] answer = answers.getOrDefault(path, new String[] {"404 Not Found", ""});
        byte[] body = answer[1].getBytes(StandardCharsets.UTF_8);
        out.write(("HTTP/1.1 " + answer[0] + "\r\nContent-Length: " + body.length + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }

    @After
    public void stop() throws IOException {
        server.close();
        Update.listen(null);
        Switches.reset();
    }

    private String at(String path) {
        return "http://127.0.0.1:" + server.getLocalPort() + path;
    }

    @Test
    public void theBundleFilesVersionIsReadWithAFixedUserAgent() throws IOException {
        assertEquals("1.2.0", Update.version(Update.fetch(at("/bundle.json"), Update.TIMEOUT_MILLIS)));
        assertEquals("ViolaTV", agent[0]);
        // Exactly as much as it takes is fine; one byte more is no bundle file.
        assertEquals(Update.MOST, Update.fetch(at("/full"), Update.TIMEOUT_MILLIS).length());
        assertThrows(IOException.class, () -> Update.fetch(at("/over"), Update.TIMEOUT_MILLIS));
        assertThrows(IOException.class, () -> Update.fetch(at("/gone"), Update.TIMEOUT_MILLIS));
        // A move is not followed: the check asks the one file and nothing else.
        assertThrows(IOException.class, () -> Update.fetch(at("/moved"), Update.TIMEOUT_MILLIS));
    }

    @Test
    public void aSlowAnswerEndsAtTheLimitForTheWholeCheck() {
        for (String slow : new String[] {"/drip", "/late"}) {
            long start = System.currentTimeMillis();
            assertThrows(slow, IOException.class, () -> Update.fetch(at(slow), 1000));
            long took = System.currentTimeMillis() - start;
            assertTrue(slow + " took " + took + " ms", took < 1400);
        }
        // A check whose thread is told to stop stops, and keeps saying so to its caller.
        Thread.currentThread().interrupt();
        assertThrows(IOException.class, () -> Update.fetch(at("/bundle.json"), 1000));
        assertTrue(Thread.interrupted());
    }

    @Test
    public void onlyWholeJsonWithAPlainVersionNumberCounts() {
        assertEquals("2.0", Update.version("{\"version\":\"2.0\"}"));
        // Cut short: nothing in it is taken, not even a version that came whole.
        assertNull(Update.version("{\"version\":\"1.2.0\", \"patches\": ["));
        assertNull(Update.version("{\"version\":\"1.2.0\""));
        // The file's own version, not one inside another field.
        assertEquals("1.0.0", Update.version("{\"patches\":[{\"version\":\"9.0\"}],\"notes\":\"\\\"version\\\":\\\"8.0\\\"\",\"version\":\"1.0.0\"}"));
        assertNull(Update.version("{\"patches\":[{\"version\":\"9.0\"}]}"));
        assertNull(Update.version("[\"version\", \"9.0\"]"));
        assertNull(Update.version(""));
        assertNull(Update.version("{\"version\":\"1.0.0-beta\"}"));
        assertNull(Update.version("{\"version\":\"<script>\"}"));
        assertNull(Update.version("{\"name\":\"ViolaTV\"}"));
        assertNull(Update.version("{\"version\":1}"));
        assertNull(Update.version("{\"version\":1.2}"));
        assertNull(Update.version("{\"version\":null}"));
    }

    @Test
    public void versionsCompareByEachNumber() {
        assertTrue(Update.newer("1.1.0", "1.0.0"));
        assertTrue(Update.newer("1.0.10", "1.0.9"));
        assertTrue(Update.newer("2", "1.9.9"));
        assertFalse(Update.newer("1.0", "1.0.0"));
        assertFalse(Update.newer("1.0.0", "1.0.1"));
        assertFalse(Update.newer(null, "1.0.0"));
        assertFalse(Update.newer("next", "1.0.0"));
        assertFalse(Update.newer("2.0.0", "test"));
    }

    @Test
    public void aCheckKeepsTheNewestVersionAndAFailedOneChangesNothing() {
        Update.listen(() -> { });
        Update.run(stored, at("/bundle.json"));
        assertEquals("1.2.0", stored.getString(Update.LATEST, null));
        Update.run(stored, at("/gone"));
        Update.run(stored, "http://127.0.0.1:1/closed");
        Update.run(stored, "no address");
        assertEquals("1.2.0", stored.getString(Update.LATEST, null));
    }

    @Test
    public void theSettingsShowANewerVersionOnlyWhileTheNoticeIsOn() {
        assertNull(Update.newer(context));
        stored.edit().putString(Update.LATEST, Features.VERSION).apply();
        assertNull(Update.newer(context));
        stored.edit().putString(Update.LATEST, "999.0").apply();
        assertEquals("999.0", Update.newer(context));
        Switches.set(Features.CORE_UPDATE_NOTICE, false);
        assertNull(Update.newer(context));
    }

    @Test
    public void aCheckStartsAtMostOnceADayAndNotWhileTheNoticeIsOff() {
        long hourAgo = System.currentTimeMillis() - 60 * 60 * 1000;
        stored.edit().putLong(Update.CHECKED, hourAgo).apply();
        Update.check(context);
        assertEquals(hourAgo, stored.getLong(Update.CHECKED, 0));
        Switches.set(Features.CORE_UPDATE_NOTICE, false);
        stored.edit().putLong(Update.CHECKED, 0).apply();
        Update.check(context);
        assertEquals(0, stored.getLong(Update.CHECKED, -1));
    }
}
