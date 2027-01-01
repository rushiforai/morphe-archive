/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.requests.proxy.CronetFallbackHttpURLConnection;
import app.morphe.extension.shared.requests.proxy.DeferredHttpURLConnection;
import app.morphe.extension.shared.translation.TextTranslator;
import app.morphe.extension.shared.translation.TextTranslator.TranslationHttpException;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTranscriptRequest.Video;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTransport;

public class PlaylistTransportTest {
    private final List<Reply> requests = new ArrayList<>();
    private boolean revoked;
    private int permits;
    private final PlaylistTransport transport = new PlaylistTransport(new Object(), () -> permits++, () -> {
        if (revoked) throw new CancellationException();
    });

    private final class Reply extends HttpURLConnection {
        final ByteArrayOutputStream written = new ByteArrayOutputStream();
        final int status;
        boolean revokeOnOpen;
        boolean revokeOnResponse;
        boolean engineUnavailable;
        int responseCalls;
        boolean disconnected;

        Reply(URL url, int status) {
            super(url);
            this.status = status;
        }

        @Override public void connect() { connected = true; }
        @Override public boolean usingProxy() { return false; }
        @Override public void disconnect() { disconnected = true; }

        @Override
        public OutputStream getOutputStream() {
            assertFalse(getInstanceFollowRedirects());
            assertNull(getRequestProperty("Authorization"));
            requests.add(this);
            if (revokeOnOpen) revoked = true;
            return written;
        }

        @Override
        public int getResponseCode() {
            responseCalls++;
            if (engineUnavailable) throw new IllegalStateException("Engine stopped");
            if (revokeOnResponse) revoked = true;
            return status;
        }

        @Override
        public InputStream getInputStream() {
            String response = "{\"playabilityStatus\":{\"status\":\"LOGIN_REQUIRED\"}}";
            return new ByteArrayInputStream(response.getBytes(UTF_8));
        }
    }

    private void translate(Requester.ConnectionProvider provider) throws Exception {
        Requester.withConnection(provider, () -> TextTranslator.translate(List.of("text"), "en", transport));
    }

    @Test
    public void revocationAfterAPostPreventsBothRetryAndFallback() {
        for (int code : new int[] {500, 400}) {
            revoked = false;
            requests.clear();
            assertThrows(CancellationException.class, () -> translate(url -> {
                Reply reply = new Reply(url, code);
                reply.revokeOnResponse = true;
                return reply;
            }));
            assertEquals(1, requests.size());
            assertEquals("q=text", requests.get(0).written.toString(UTF_8));
            assertTrue(requests.get(0).disconnected);
        }
    }

    @Test
    public void revocationWhileOpeningConnectionPreventsBodyWrite() {
        assertThrows(CancellationException.class, () -> translate(url -> {
            Reply reply = new Reply(url, 200);
            reply.revokeOnOpen = true;
            return reply;
        }));
        assertEquals(0, requests.get(0).written.size());
        assertTrue(requests.get(0).disconnected);
    }

    @Test
    public void revokedDuringProxySelectionDoesNotStartCaptionGetOrPost() throws Exception {
        URL url = new URL("https://example.invalid/captions");
        for (byte[] body : new byte[][] {null, {1}}) {
            revoked = false;
            Reply selected = new Reply(url, 200);
            var waiting = new DeferredHttpURLConnection(url, timeout -> {
                revoked = true;
                return selected;
            });
            assertThrows(CancellationException.class, () -> transport.json(waiting, body));
            assertEquals(0, selected.responseCalls);
            assertTrue(requests.isEmpty());
            assertTrue(selected.disconnected);
        }
    }

    @Test
    public void deferredEngineFailoverChecksAuthorityBeforeSendingToAnotherEngine() throws Exception {
        URL url = new URL("https://example.invalid/captions");
        for (boolean cancel : new boolean[] {false, true}) {
            Reply first = new Reply(url, 200);
            first.engineUnavailable = true;
            Reply next = new Reply(url, 200);
            var waiting = new DeferredHttpURLConnection(url, timeout ->
                    new CronetFallbackHttpURLConnection(first, next, unavailable -> revoked = cancel));
            if (cancel) {
                assertThrows(CancellationException.class, () -> transport.json(waiting, null));
                assertEquals(0, next.responseCalls);
            } else {
                assertEquals("LOGIN_REQUIRED", transport.json(waiting, null)
                        .getJSONObject("playabilityStatus").getString("status"));
                assertTrue(next.responseCalls > 0);
            }
            assertEquals(1, first.responseCalls);
            assertTrue(first.disconnected);
            assertTrue(next.disconnected);
        }
    }

    @Test
    public void translationRateLimitEndsTheRequestEvenOnFallback() {
        for (int first : new int[] {429, 400}) {
            requests.clear();
            permits = 0;
            var failure = assertThrows(TranslationHttpException.class, () -> translate(url ->
                    new Reply(url, requests.isEmpty() ? first : 429)));
            assertEquals(429, failure.statusCode);
            assertEquals(first == 429 ? 1 : 2, requests.size());
            assertEquals(requests.size(), permits);
        }
    }

    @Test
    public void eitherPlayerRateLimitStopsTheArchiveBeforeTheNextVideo() throws Exception {
        URL url = new URL("https://example.invalid/player");
        for (int first : new int[] {429, 200}) {
            requests.clear();
            permits = 0;
            var result = TranscriptArchive.write(new ByteArrayOutputStream(),
                    List.of(new Video("first", ""), new Video("never", "")), TranscriptFormat.TEXT, id -> {
                        assertEquals("first", id);
                        CaptionTrackRequest.fetchPlaylistCaptions(signed ->
                                transport.json(new Reply(url, signed ? 429 : first), new byte[] {1}));
                        return null;
                    }, () -> {}, (done, saved) -> {});
            assertEquals(new TranscriptArchive.Result(0, 0, 1, 1, true), result);
            assertEquals(first == 429 ? 1 : 2, requests.size());
            assertEquals(requests.size(), permits);
            assertTrue(requests.stream().allMatch(reply -> reply.disconnected));
        }
    }
}
