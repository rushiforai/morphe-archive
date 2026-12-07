/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.requests.MarkWatchedRequest.HttpTransport;
import app.morphe.extension.youtube.patches.utils.requests.MarkWatchedRequest.Tracking;

/**
 * The requests of the transport go through connections that a test serves, so no request leaves the test.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MarkWatchedHttpTransportTest {
    private static final String VIDEO = "abcdefghijk";
    private static final String PLAYBACK_URL = "https://s.youtube.com/api/stats/playback?cl=1&len=212.5";
    private static final String WATCH_TIME_URL = "https://s.youtube.com/api/stats/watchtime?cl=1&len=212.5";
    private static final String TRACKING_RESPONSE = "{\"playbackTracking\":{"
            + "\"videostatsPlaybackUrl\":{\"baseUrl\":\"" + PLAYBACK_URL + "\"},"
            + "\"videostatsWatchtimeUrl\":{\"baseUrl\":\"" + WATCH_TIME_URL + "\"}},"
            + "\"videoDetails\":{\"videoId\":\"" + VIDEO + "\",\"lengthSeconds\":\"213\",\"title\":\"ignored\"}}";

    private static final Map<String, String> HEADER = Map.of(
            "Authorization", "synthetic-auth-a",
            "X-Goog-Visitor-Id", "visitor-a",
            "X-Goog-PageId", ""
    );

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @Test
    public void trackingRequestGoesToTheInnerTubeHostWithTheHeadersOfTheAccount() throws Exception {
        Server server = new Server(new Response(200, TRACKING_RESPONSE));

        Tracking tracking = requestTracking(server);

        assertEquals(1, server.connections.size());
        FakeConnection connection = server.connections.get(0);
        assertEquals("https://youtubei.googleapis.com/youtubei/v1/player"
                        + "?fields=playbackTracking,videoDetails.videoId,videoDetails.lengthSeconds&prettyPrint=false",
                connection.getURL().toString());
        assertEquals("POST", connection.getRequestMethod());
        assertEquals("synthetic-auth-a", connection.sentHeaders.get("Authorization"));
        assertEquals("visitor-a", connection.sentHeaders.get("X-Goog-Visitor-Id"));
        assertFalse("An empty page id is not sent", connection.sentHeaders.containsKey("X-Goog-PageId"));
        assertFalse("A redirect would send the headers on", connection.getInstanceFollowRedirects());
        assertTrue(connection.disconnected);

        assertNotNull(tracking);
        assertEquals(PLAYBACK_URL, tracking.playbackUrl);
        assertEquals(WATCH_TIME_URL, tracking.watchTimeUrl);
        assertEquals(VIDEO, tracking.videoId);
        assertEquals("213", tracking.lengthSeconds);
        assertNotNull(tracking.userAgent);
        assertEquals(connection.sentHeaders.get("User-Agent"), tracking.userAgent);
    }

    @Test
    public void trackingRequestBodyNamesTheVideoAndTheClientOfTheConnection() throws Exception {
        Server server = new Server(new Response(200, TRACKING_RESPONSE));

        requestTracking(server);

        FakeConnection connection = server.connections.get(0);
        JSONObject body = new JSONObject(connection.written.toString(StandardCharsets.UTF_8));
        JSONObject client = body.getJSONObject("context").getJSONObject("client");
        assertEquals(VIDEO, body.getString("videoId"));
        assertTrue(body.getBoolean("contentCheckOk"));
        assertTrue(body.getBoolean("racyCheckOk"));
        assertEquals("ANDROID", client.getString("clientName"));
        assertFalse(client.getString("clientVersion").isEmpty());
        assertEquals(connection.sentHeaders.get("X-YouTube-Client-Version"), client.getString("clientVersion"));
    }

    @Test
    public void trackingRequestThatIsRedirectedOrRejectedHasNoTracking() throws Exception {
        for (int code : new int[]{301, 302, 307, 308, 400, 403, 500}) {
            Server server = new Server(new Response(code, TRACKING_RESPONSE));

            assertNull("code " + code, requestTracking(server));
            assertEquals("A redirect is not followed", 1, server.connections.size());
            assertFalse(server.connections.get(0).getInstanceFollowRedirects());
        }
    }

    @Test
    public void answerWithoutTrackingHasNoTracking() throws Exception {
        assertNull(requestTracking(new Server(new Response(200, "{}"))));
        assertNull(requestTracking(new Server(new Response(200, "{\"playbackTracking\":\"none\"}"))));
    }

    @Test
    public void trackingWithoutAnUrlOrVideoDetailsHasNoUrlAndNoVideo() throws Exception {
        Tracking tracking = requestTracking(new Server(new Response(200, "{\"playbackTracking\":{"
                + "\"videostatsPlaybackUrl\":{\"baseUrl\":\"" + PLAYBACK_URL + "\"}}}")));

        assertNotNull(tracking);
        assertEquals(PLAYBACK_URL, tracking.playbackUrl);
        assertNull(tracking.watchTimeUrl);
        assertNull(tracking.videoId);
        assertNull(tracking.lengthSeconds);
    }

    @Test
    public void lengthOfTheVideoIsKeptAsTheTextTheServerSent() throws Exception {
        for (String length : new String[]{"213", "\"213\"", "212.5", "\"abc\""}) {
            Tracking tracking = requestTracking(new Server(new Response(200, "{\"playbackTracking\":{},"
                    + "\"videoDetails\":{\"videoId\":\"" + VIDEO + "\",\"lengthSeconds\":" + length + "}}")));

            assertNotNull(tracking);
            assertEquals(length.replace("\"", ""), tracking.lengthSeconds);
        }
    }

    @Test
    public void reportIsRequestedAsGivenWithTheHeadersOfTheAccount() throws Exception {
        Server server = new Server(new Response(204, ""));

        boolean accepted = sendReport(server, PLAYBACK_URL);

        assertTrue(accepted);
        assertEquals(1, server.connections.size());
        FakeConnection connection = server.connections.get(0);
        assertEquals(PLAYBACK_URL, connection.getURL().toString());
        assertEquals("GET", connection.getRequestMethod());
        assertEquals("synthetic-agent/1", connection.sentHeaders.get("User-Agent"));
        assertEquals("synthetic-auth-a", connection.sentHeaders.get("Authorization"));
        assertEquals("visitor-a", connection.sentHeaders.get("X-Goog-Visitor-Id"));
        assertFalse(connection.sentHeaders.containsKey("X-Goog-PageId"));
        assertFalse("A redirect would send the headers on", connection.getInstanceFollowRedirects());
        assertTrue(connection.disconnected);
    }

    @Test
    public void reportThatIsRedirectedOrRejectedIsNotAccepted() throws Exception {
        for (int code : new int[]{301, 302, 307, 308, 400, 403, 500}) {
            Server server = new Server(new Response(code, ""));

            assertFalse("code " + code, sendReport(server, WATCH_TIME_URL));
            assertEquals("A redirect is not followed", 1, server.connections.size());
            assertFalse(server.connections.get(0).getInstanceFollowRedirects());
        }
    }

    @Test
    public void connectionThatKeepsFollowingRedirectsIsRefusedBeforeAnythingIsSent() {
        Server trackingServer = new Server(new Response(200, TRACKING_RESPONSE)).followingRedirects();
        Server reportServer = new Server(new Response(204, "")).followingRedirects();

        assertThrows(IOException.class, () -> requestTracking(trackingServer));
        assertThrows(IOException.class, () -> sendReport(reportServer, PLAYBACK_URL));

        for (FakeConnection connection : List.of(trackingServer.connections.get(0),
                reportServer.connections.get(0))) {
            assertTrue("Nothing was sent", connection.sentHeaders.isEmpty() && connection.written.size() == 0);
            assertTrue(connection.disconnected);
        }
    }

    private static Tracking requestTracking(Server server) throws Exception {
        return Requester.withConnection(server, () -> new HttpTransport().requestTracking(VIDEO, HEADER));
    }

    private static boolean sendReport(Server server, String url) throws Exception {
        return Requester.withConnection(server,
                () -> new HttpTransport().sendReport(url, "synthetic-agent/1", HEADER));
    }

    private static final class Response {
        final int code;
        final String body;

        Response(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }

    /**
     * Serves the scripted responses in order, one per connection that is opened.
     */
    private static final class Server implements Requester.ConnectionProvider {
        private final Deque<Response> responses = new ArrayDeque<>();
        final List<FakeConnection> connections = new ArrayList<>();
        private boolean followsRedirects;

        Server(Response... scripted) {
            responses.addAll(Arrays.asList(scripted));
        }

        /**
         * The connections of this server do not stay on no redirects when they are told to.
         */
        Server followingRedirects() {
            followsRedirects = true;
            return this;
        }

        @Override
        public HttpURLConnection openConnection(URL url) {
            FakeConnection connection = new FakeConnection(url, responses.remove(), followsRedirects);
            connections.add(connection);
            return connection;
        }
    }

    private static final class FakeConnection extends HttpURLConnection {
        private final Response response;
        private final boolean followsRedirects;
        final ByteArrayOutputStream written = new ByteArrayOutputStream();
        final Map<String, String> sentHeaders = new HashMap<>();
        boolean disconnected;

        FakeConnection(URL url, Response response, boolean followsRedirects) {
            super(url);
            this.response = response;
            this.followsRedirects = followsRedirects;
        }

        @Override
        public boolean getInstanceFollowRedirects() {
            return followsRedirects || super.getInstanceFollowRedirects();
        }

        @Override
        public void connect() {
            recordRequest();
        }

        @Override
        public void disconnect() {
            disconnected = true;
        }

        @Override
        public boolean usingProxy() {
            return false;
        }

        @Override
        public OutputStream getOutputStream() {
            recordRequest();
            return written;
        }

        @Override
        public int getResponseCode() {
            recordRequest();
            return response.code;
        }

        @Override
        public InputStream getInputStream() {
            recordRequest();
            return new ByteArrayInputStream(response.body.getBytes(StandardCharsets.UTF_8));
        }

        /**
         * The headers as they were when the request was made.
         */
        private void recordRequest() {
            if (connected) {
                return;
            }

            for (Map.Entry<String, List<String>> property : getRequestProperties().entrySet()) {
                sentHeaders.put(property.getKey(), property.getValue().get(0));
            }
            connected = true;
        }
    }
}
