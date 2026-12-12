package app.voidhack.extension.applemusic.lyrics;

import com.sun.net.httpserver.HttpServer;

import org.junit.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class LrclibRequestCancellationTest {
    @Test
    public void playbackStopsAtEveryHttpBoundaryAndManualLookupsRemainAvailable() throws Exception {
        List<String> paths = new CopyOnWriteArrayList<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            paths.add(path);
            int status = 200;
            String body = "[]";
            if (path.equals("/api/get")) {
                status = 404;
            } else if (path.equals("/api/v2/search")) {
                if (exchange.getRequestURI().getRawQuery().contains("Deluxe")) {
                    status = 404;
                } else {
                    body = "[{\"id\":42,\"trackName\":\"Song\",\"artistName\":\"Artist\",\"hasSyncedLyrics\":true}]";
                }
            } else if (path.equals("/api/get/42")) {
                body = "{\"id\":42,\"syncedLyrics\":\"[00:01]Hello\"}";
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            try {
                exchange.sendResponseHeaders(status, bytes.length);
                exchange.getResponseBody().write(bytes);
            } finally {
                exchange.close();
            }
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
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
            server.stop(0);
        }
    }
}
