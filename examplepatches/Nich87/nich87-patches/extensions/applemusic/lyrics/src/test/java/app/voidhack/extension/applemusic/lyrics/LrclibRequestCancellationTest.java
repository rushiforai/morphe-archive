package app.voidhack.extension.applemusic.lyrics;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class LrclibRequestCancellationTest {
    @Test
    public void playbackStopsAtEveryHttpBoundaryAndManualLookupsRemainAvailable() throws Exception {
        List<String> paths = new CopyOnWriteArrayList<>();
        ServerSocket server = new ServerSocket();
        server.bind(new InetSocketAddress("127.0.0.1", 0));
        AtomicReference<Socket> activeSocket = new AtomicReference<>();
        Thread acceptThread = new Thread(() -> {
            while (!server.isClosed()) {
                try (Socket socket = server.accept()) {
                    activeSocket.set(socket);
                    socket.setSoTimeout(5000);
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(socket.getInputStream(), StandardCharsets.ISO_8859_1));
                    String requestLine = reader.readLine();
                    if (requestLine == null) {
                        continue;
                    }
                    String[] requestParts = requestLine.split(" ", 3);
                    String target = requestParts.length > 1 ? requestParts[1] : "/";
                    int queryStart = target.indexOf('?');
                    String path = queryStart >= 0 ? target.substring(0, queryStart) : target;
                    String rawQuery = queryStart >= 0 ? target.substring(queryStart + 1) : null;
                    String header;
                    while ((header = reader.readLine()) != null && !header.isEmpty()) {
                        // Drain request headers before writing the response.
                    }
                    paths.add(path);
                    int status = 200;
                    String body = "[]";
                    if (path.equals("/api/get")) {
                        status = 404;
                    } else if (path.equals("/api/v2/search")) {
                        if (rawQuery != null && rawQuery.contains("Deluxe")) {
                            status = 404;
                        } else {
                            body = "[{\"id\":42,\"trackName\":\"Song\",\"artistName\":\"Artist\",\"hasSyncedLyrics\":true}]";
                        }
                    } else if (path.equals("/api/get/42")) {
                        body = "{\"id\":42,\"syncedLyrics\":\"[00:01]Hello\"}";
                    }
                    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                    String statusText = status == 200 ? "200 OK" : "404 Not Found";
                    String headers = "HTTP/1.1 " + statusText + "\r\n"
                            + "Content-Type: application/json\r\n"
                            + "Content-Length: " + bytes.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    OutputStream output = socket.getOutputStream();
                    output.write(headers.getBytes(StandardCharsets.ISO_8859_1));
                    output.write(bytes);
                    output.flush();
                } catch (IOException ignored) {
                    if (server.isClosed()) {
                        break;
                    }
                } finally {
                    activeSocket.set(null);
                }
            }
        }, "lrclib-test-http-server");
        acceptThread.setDaemon(true);
        acceptThread.start();
        try {
            String base = "http://127.0.0.1:" + server.getLocalPort();
            List<String> expected = List.of("/api/get", "/api/v2/search", "/api/search",
                    "/api/v2/search", "/api/get/42");
            AtomicInteger limit = new AtomicInteger();
            LrclibApiClient playback = new LrclibApiClient(base, () -> paths.size() < limit.get());
            LrclibModels.TrackQuery query = new LrclibModels.TrackQuery(
                    "123", 123, 1, "Song (Deluxe)", "Artist", "", 212, false, false);
            for (int cutoff = 0; cutoff < expected.size(); cutoff++) {
                paths.clear();
                limit.set(cutoff);
                assertThrows(LrclibApiClient.DisabledException.class,
                        () -> playback.resolveAutoMatch(query, true, true, false, true));
                assertEquals(expected.subList(0, cutoff), paths);
            }
            paths.clear();
            limit.set(Integer.MAX_VALUE);
            assertEquals(42, playback.resolveAutoMatch(query, true, true, false, true).id);
            assertEquals(expected, paths);

            paths.clear();
            limit.set(0);
            assertThrows(LrclibApiClient.DisabledException.class, () -> playback.getById(42));
            LrclibApiClient manual = new LrclibApiClient(base, null);
            assertEquals(42, manual.search("Song", "Artist", null, null).get(0).id);
            assertEquals(42, manual.getById(42).id);
            assertEquals(List.of("/api/v2/search", "/api/get/42"), paths);
        } finally {
            server.close();
            Socket socket = activeSocket.getAndSet(null);
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
            acceptThread.join(2000);
        }
    }
}
