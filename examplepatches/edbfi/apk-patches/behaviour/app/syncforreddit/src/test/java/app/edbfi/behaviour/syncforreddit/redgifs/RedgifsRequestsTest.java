// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.redgifs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;
import org.junit.Test;

public class RedgifsRequestsTest {
    private static JSONObject json(Http.Reply reply) throws Exception {
        return new JSONObject(new String(reply.body, StandardCharsets.UTF_8));
    }

    @Test
    public void ownsOnlyTheAppsRedgifsRequests() throws Exception {
        assertTrue(RedgifsRequests.handles("https://api.redgifs.com/v2/oauth/client"));
        assertTrue(RedgifsRequests.handles("https://api.redgifs.com/info"));
        assertTrue(RedgifsRequests.handles("https://api.redgifs.com/v2/gifs/abc?user-addr=x"));
        assertFalse(RedgifsRequests.handles("https://api.redgifs.com/v2/auth/temporary"));
        assertFalse(RedgifsRequests.handles("https://media.redgifs.com/Abc.mp4"));
        assertFalse(RedgifsRequests.handles("https://oauth.reddit.com/r/pics"));
        assertFalse(RedgifsRequests.handles(null));
    }

    @Test
    public void answersTheClientTokenWithATemporaryOne() throws Exception {
        FakeTransport transport = new FakeTransport().token("t1");
        Http.Reply reply = RedgifsRequests.answer("https://api.redgifs.com/v2/oauth/client", new RedgifsApi(transport, 7));

        assertEquals(200, reply.status);
        assertEquals("application/json", reply.headers.get("content-type"));
        assertEquals("t1", json(reply).getString("access_token"));
        // The client credentials never leave.
        assertEquals(1, transport.sent.size());
        assertEquals(RedgifsApi.TOKEN_URL, transport.sent.get(0));
    }

    @Test
    public void answersTheAddressWithTheTokensOwn() throws Exception {
        FakeTransport transport = new FakeTransport().token("t1");
        RedgifsApi api = new RedgifsApi(transport, 7);

        assertEquals("t1", json(RedgifsRequests.answer("https://api.redgifs.com/v2/oauth/client", api)).getString("access_token"));
        assertEquals("203.0.113.7", json(RedgifsRequests.answer("https://api.redgifs.com/info", api)).getString("remote-addr"));
        assertEquals(1, transport.sent.size());
    }

    @Test
    public void answersAnEmptyAddressWhenRedgifsNamedNone() throws Exception {
        FakeTransport transport = new FakeTransport().reply(200, "{\"token\":\"t1\"}");
        Http.Reply reply = RedgifsRequests.answer("https://api.redgifs.com/info", new RedgifsApi(transport, 7));

        assertEquals(200, reply.status);
        assertEquals("", json(reply).getString("remote-addr"));
    }

    @Test
    public void answersAGifWithRedgifsReplyForItsLowercaseId() throws Exception {
        FakeTransport transport = new FakeTransport().token("t1").reply(200, "{\"gif\":{\"id\":\"mixedcase\"}}");
        Http.Reply reply = RedgifsRequests.answer(
                "https://api.redgifs.com/v2/gifs/MixedCase?user-addr=203.0.113.7&user-agent=Sync", new RedgifsApi(transport, 7));

        assertEquals(200, reply.status);
        assertEquals("mixedcase", json(reply).getJSONObject("gif").getString("id"));
        assertEquals("max-age=60", reply.headers.get("Cache-Control"));
        assertEquals("https://api.redgifs.com/v2/gifs/mixedcase", transport.sent.get(1));
    }

    @Test
    public void passesRedgifsRefusalsOn() throws Exception {
        FakeTransport transport = new FakeTransport().token("t1").reply(404, "{\"error\":{}}");
        assertEquals(404, RedgifsRequests.answer("https://api.redgifs.com/v2/gifs/gone", new RedgifsApi(transport, 7)).status);
    }

    @Test
    public void failsEverythingElse() {
        fails(IllegalArgumentException.class, "https://api.redgifs.com/v2/gifs/../auth", new FakeTransport());
        fails(IllegalStateException.class, "https://api.redgifs.com/v2/oauth/client", new FakeTransport().reply(503, ""));
        fails(IllegalStateException.class, "https://api.redgifs.com/info", new FakeTransport().reply(200, "{\"token\":\"bad token\"}"));
        String gif = "https://api.redgifs.com/v2/gifs/abc";
        fails(IOException.class, gif, new FakeTransport().token("t1").fail(new IOException("offline")));
        fails(IOException.class, gif, new FakeTransport().fail(new IOException("offline")));
    }

    private static void fails(Class<? extends Exception> expected, String url, FakeTransport transport) {
        assertThrows(expected, () -> RedgifsRequests.answer(url, new RedgifsApi(transport, 7)));
    }

    @Test
    public void readsTheGifIdFromTheAppsUrl() {
        assertEquals("trainedmodestseagull",
                RedgifsRequests.idFromApiUrl("https://api.redgifs.com/v2/gifs/trainedmodestseagull?user-addr=1.2.3.4&user-agent=x"));
        assertEquals("abc", RedgifsRequests.idFromApiUrl("https://api.redgifs.com/v2/gifs/abc"));
        assertEquals("bothprivatepigeon", RedgifsRequests.idFromApiUrl("https://api.redgifs.com/v2/gifs/BothPrivatePigeon?user-addr=x"));
        assertEquals("mixedcase", RedgifsRequests.idFromApiUrl("https://api.redgifs.com/v2/gifs/MixedCase#top"));
        assertEquals("mixedcase", RedgifsRequests.idFromApiUrl("https://api.redgifs.com/v2/gifs/MixedCase/"));
    }

    @Test
    public void rejectsOtherPaths() {
        assertNull(RedgifsRequests.idFromApiUrl(null));
        assertNull(RedgifsRequests.idFromApiUrl("https://api.redgifs.com/v2/gifs/"));
        assertNull(RedgifsRequests.idFromApiUrl("https://api.redgifs.com/v2/gifs/../auth?x"));
        assertNull(RedgifsRequests.idFromApiUrl("https://api.redgifs.com/info"));
        assertNull(RedgifsRequests.idFromApiUrl("https://media.redgifs.com/Abc.mp4"));
    }

    /** Answers with the replies and errors queued, in order, and keeps the URLs asked for. */
    private static final class FakeTransport implements Http.Transport {
        final Deque<Object> replies = new ArrayDeque<>();
        final List<String> sent = new ArrayList<>();

        FakeTransport reply(int status, String body) {
            replies.add(new Http.Reply(status, body.getBytes(StandardCharsets.UTF_8), Collections.singletonMap("Cache-Control", "max-age=60")));
            return this;
        }

        FakeTransport token(String token) {
            return reply(200, "{\"token\":\"" + token + "\",\"addr\":\"203.0.113.7\"}");
        }

        FakeTransport fail(IOException error) {
            replies.add(error);
            return this;
        }

        @Override
        public Http.Reply send(String method, String url, Map<String, String> headers, byte[] body,
                boolean followRedirects, int timeoutMs, int maxBytes) throws IOException {
            sent.add(url);
            Object next = replies.remove();
            if (next instanceof IOException) throw (IOException) next;
            return (Http.Reply) next;
        }
    }
}
