// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.junit.Test;

public class RedgifsRequestsTest {
    private static JSONObject json(RedgifsApi.Reply reply) throws Exception {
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
        RedgifsApi.Reply reply = RedgifsRequests.answer("https://api.redgifs.com/v2/oauth/client", new RedgifsApi(transport));

        assertEquals(200, reply.status);
        assertEquals("application/json", reply.headers.get("content-type"));
        assertEquals("t1", json(reply).getString("access_token"));
        // The client credentials never leave.
        assertEquals(1, transport.sent.size());
        assertEquals(RedgifsApi.TOKEN_URL, transport.sent.get(0).url);
    }

    @Test
    public void answersTheAddressWithTheTokensOwn() throws Exception {
        FakeTransport transport = new FakeTransport().token("t1");
        RedgifsApi api = new RedgifsApi(transport);

        assertEquals("t1", json(RedgifsRequests.answer("https://api.redgifs.com/v2/oauth/client", api)).getString("access_token"));
        assertEquals("203.0.113.7", json(RedgifsRequests.answer("https://api.redgifs.com/info", api)).getString("remote-addr"));
        assertEquals(1, transport.sent.size());
    }

    @Test
    public void answersAnEmptyAddressWhenRedgifsNamedNone() throws Exception {
        FakeTransport transport = new FakeTransport().reply(200, "{\"token\":\"t1\"}");
        RedgifsApi.Reply reply = RedgifsRequests.answer("https://api.redgifs.com/info", new RedgifsApi(transport));

        assertEquals(200, reply.status);
        assertEquals("", json(reply).getString("remote-addr"));
    }

    @Test
    public void answersAGifWithRedgifsReplyForItsLowercaseId() throws Exception {
        FakeTransport transport = new FakeTransport().token("t1").reply(200, "{\"gif\":{\"id\":\"mixedcase\"}}");
        RedgifsApi.Reply reply = RedgifsRequests.answer(
                "https://api.redgifs.com/v2/gifs/MixedCase?user-addr=203.0.113.7&user-agent=Sync", new RedgifsApi(transport));

        assertEquals(200, reply.status);
        assertEquals("mixedcase", json(reply).getJSONObject("gif").getString("id"));
        assertEquals("max-age=60", reply.headers.get("Cache-Control"));
        assertEquals("https://api.redgifs.com/v2/gifs/mixedcase", transport.sent.get(1).url);
    }

    @Test
    public void passesRedgifsRefusalsOn() throws Exception {
        FakeTransport transport = new FakeTransport().token("t1").reply(404, "{\"error\":{}}");
        assertEquals(404, RedgifsRequests.answer("https://api.redgifs.com/v2/gifs/gone", new RedgifsApi(transport)).status);
    }

    @Test
    public void failsEverythingElse() throws Exception {
        assertEquals(502, RedgifsRequests.answer("https://api.redgifs.com/v2/gifs/../auth", new RedgifsApi(new FakeTransport())).status);
        assertEquals(502, RedgifsRequests.answer("https://api.redgifs.com/v2/oauth/client",
                new RedgifsApi(new FakeTransport().reply(503, ""))).status);
        assertEquals(502, RedgifsRequests.answer("https://api.redgifs.com/info",
                new RedgifsApi(new FakeTransport().reply(200, "{\"token\":\"bad token\"}"))).status);
        assertEquals(502, RedgifsRequests.answer("https://api.redgifs.com/v2/gifs/abc",
                new RedgifsApi(new FakeTransport().token("t1").fail(new IOException("offline")))).status);
        RedgifsApi.Reply failure = RedgifsRequests.answer("https://api.redgifs.com/v2/gifs/abc",
                new RedgifsApi(new FakeTransport().fail(new IOException("offline"))));
        assertEquals(502, failure.status);
        assertEquals(0, failure.body.length);
        // The log says why.
        assertEquals("java.io.IOException: offline", failure.reason);
        assertEquals(null, RedgifsRequests.answer("https://api.redgifs.com/info",
                new RedgifsApi(new FakeTransport().token("t1"))).reason);
    }
}
