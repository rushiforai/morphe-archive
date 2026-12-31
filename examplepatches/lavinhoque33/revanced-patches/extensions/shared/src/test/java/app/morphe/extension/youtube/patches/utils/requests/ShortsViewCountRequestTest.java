/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.utils.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.net.InetAddress;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.requests.proxy.LoopbackTestConnection;
import app.morphe.extension.youtube.testing.RecordingHttpServer;
import app.morphe.extension.youtube.testing.YouTubeTestApp;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ShortsViewCountRequestTest {
    private static Long fetch(Requester.ConnectionProvider provider) throws Exception {
        YouTubeTestApp.install();
        FutureTask<Long> task = new FutureTask<>(() -> Requester.withConnection(provider,
                () -> ShortsViewCountRequest.fetch("abcdefghijk")));
        new Thread(task).start();
        return task.get(5, TimeUnit.SECONDS);
    }

    @Test
    public void failedPlayerConnectionFallsBackToWatchPage() throws Exception {
        String response = """
                {"contents":{"twoColumnWatchNextResults":{"results":{"results":{"contents":[
                    {"videoPrimaryInfoRenderer":{"viewCount":{"videoViewCountRenderer":{
                        "viewCount":{"simpleText":"1,746 views"}}}}}
                ]}}}}}
                """;
        RecordingHttpServer server = new RecordingHttpServer(InetAddress.getByName("127.0.0.1"),
                request -> new RecordingHttpServer.Reply(200, "application/json", response));
        try {
            assertEquals(Long.valueOf(1746), fetch(url -> {
                if (url.getPath().endsWith("/player")) throw new IOException("Player unavailable");
                return LoopbackTestConnection.open(new URL("http", "127.0.0.1", server.port(), url.getFile()));
            }));
            assertEquals("/youtubei/v1/next", server.requests().get(0).path);
        } finally {
            server.stop();
        }
    }

    @Test
    public void bothConnectionsFailingLeavesTheCountRetryable() throws Exception {
        List<String> paths = new ArrayList<>();
        assertNull(fetch(url -> {
            paths.add(url.getPath());
            throw new IOException("Offline");
        }));
        assertEquals(List.of("/youtubei/v1/player", "/youtubei/v1/next"), paths);
    }

    @Test
    public void readsThePlainNumberOfTheWatchPageText() {
        assertEquals(Long.valueOf(1746), ShortsViewCountRequest.parseViewCountText("1,746 views"));
        assertEquals(Long.valueOf(961416), ShortsViewCountRequest.parseViewCountText("961,416 views"));
        assertEquals(Long.valueOf(1), ShortsViewCountRequest.parseViewCountText("1 view"));
        assertEquals(Long.valueOf(2648610), ShortsViewCountRequest.parseViewCountText("2\u00a0648\u00a0610 views"));
    }

    @Test
    public void textWithoutAPlainNumberIsNotACount() {
        assertNull(ShortsViewCountRequest.parseViewCountText("No views"));
        assertNull(ShortsViewCountRequest.parseViewCountText(""));
    }
}
