/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-30
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.shared.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.youtube.testing.RecordingHttpServer;
import app.morphe.extension.youtube.testing.YouTubeTestApp;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.shared.patches.NetworkProxyPatchTest")
public class NetworkProxyPatchTest {
    @After
    public void clearRoute() {
        Requester.setConnectionProvider(null);
        SharedYouTubeSettings.PROXY_ENABLED.resetToDefault();
        SharedYouTubeSettings.PROXY_AUTH_ENABLED.resetToDefault();
        SharedYouTubeSettings.PROXY_AUTH_USERNAME.resetToDefault();
    }

    @Test
    public void standardInstallKeepsDirectRequestsAndExplicitRoutesIndependent() throws Exception {
        YouTubeTestApp.install();
        NetworkProxyPatch.initialize();
        // Credentials can remain stored after turning the proxy off. Never send them to the origin.
        SharedYouTubeSettings.PROXY_AUTH_USERNAME.save("local-test");
        SharedYouTubeSettings.PROXY_AUTH_ENABLED.save(true);
        var server = new RecordingHttpServer(InetAddress.getByName("127.0.0.1"),
                request -> new RecordingHttpServer.Reply(200, "text/plain", "ok"));
        try {
            URL origin = new URL("http://127.0.0.1:" + server.port() + "/direct");
            assertEquals(200, status(origin));
            SharedYouTubeSettings.PROXY_ENABLED.save(true);
            // An enabled but unconfigured route cannot silently fall through to the origin.
            assertThrows(IOException.class, () -> Requester.openConnection(origin));
            URL scoped = new URL(origin, "/scoped");
            int response = Requester.withConnection(url -> Requester.openDefaultConnection(scoped),
                    () -> status(origin));
            assertEquals(200, response);
            assertThrows(IOException.class, () -> Requester.openConnection(origin));
            SharedYouTubeSettings.PROXY_ENABLED.save(false);
            assertEquals(200, status(origin));

            var requests = server.requests();
            assertEquals(3, requests.size());
            assertEquals("/direct", requests.get(0).path);
            assertEquals("/scoped", requests.get(1).path);
            assertEquals("/direct", requests.get(2).path);
            for (var request : requests) assertNull(request.headers.get("proxy-authorization"));
        } finally {
            server.stop();
        }
    }

    private static int status(URL url) throws IOException {
        HttpURLConnection connection = Requester.openConnection(url);
        try {
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2000);
            return connection.getResponseCode();
        } finally {
            connection.disconnect();
        }
    }
}
