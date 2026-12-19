/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Proxy;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.youtube.testing.RecordingHttpServer;
import app.morphe.extension.youtube.testing.RecordingHttpServer.Reply;

public class LocalDownloadManagerTest {
    @Test(timeout = 5000)
    public void rangeProbeFollowsACdnRedirectWithoutSendingAReferer() throws Exception {
        InetAddress loopback = InetAddress.getByAddress(new byte[]{127, 0, 0, 1});
        RecordingHttpServer target = new RecordingHttpServer(loopback, request ->
                new Reply(206, "audio/mp4", "a").header("Content-Range", "bytes 0-0/256"));
        RecordingHttpServer origin = new RecordingHttpServer(loopback, request ->
                new Reply(302, "text/plain", "").header("Location", "http://127.0.0.1:" + target.port() + "/range"));
        try {
            long length = Requester.withConnection(url -> (HttpURLConnection) url.openConnection(Proxy.NO_PROXY),
                    () -> LocalDownloadManager.probeContentLength("http://127.0.0.1:" + origin.port() + "/range"));

            assertEquals(256, length);
            var request = origin.requests().get(0);
            assertEquals("bytes=0-0", request.headers.get("range"));
            assertNull(request.headers.get("referer"));
            assertEquals("bytes=0-0", target.requests().get(0).headers.get("range"));
        } finally {
            origin.stop();
            target.stop();
        }
    }
}
