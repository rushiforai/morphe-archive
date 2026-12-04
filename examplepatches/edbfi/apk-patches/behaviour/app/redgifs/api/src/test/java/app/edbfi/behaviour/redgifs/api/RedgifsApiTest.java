// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class RedgifsApiTest {
    @Test
    public void asksForATokenWithTheSystemsAgentAndNoRedirects() throws Exception {
        FakeTransport transport = new FakeTransport().token("t1");
        RedgifsTokens.Session session = new RedgifsApi(transport).session(0);

        assertEquals("t1", session.token);
        assertEquals("203.0.113.7", session.addr);
        FakeTransport.Sent sent = transport.sent.get(0);
        assertEquals("https://api.redgifs.com/v2/auth/temporary", sent.url);
        assertFalse(sent.followRedirects);
        assertEquals(RedgifsApi.userAgent(), sent.headers.get("user-agent"));
        assertNull(sent.headers.get("Authorization"));
    }

    @Test
    public void refusesATokenRedgifsDidntIssue() throws Exception {
        FakeTransport transport = new FakeTransport().reply(429, "{\"token\":\"t\"}");
        try {
            new RedgifsApi(transport).session(0);
            fail("Took a token from a refusal");
        } catch (IllegalStateException expected) {
            // No token.
        }
    }

    @Test
    public void looksUpAGifWithTheToken() throws Exception {
        FakeTransport transport = new FakeTransport().token("t1").reply(200, "{\"gif\":{}}");
        RedgifsApi.Reply reply = new RedgifsApi(transport).gif("abc");

        assertEquals(200, reply.status);
        assertEquals("{\"gif\":{}}", new String(reply.body, StandardCharsets.UTF_8));
        assertEquals("max-age=60", reply.headers.get("cache-control"));
        FakeTransport.Sent lookup = transport.sent.get(1);
        assertEquals("https://api.redgifs.com/v2/gifs/abc", lookup.url);
        assertTrue(lookup.followRedirects);
        assertEquals("Bearer t1", lookup.headers.get("Authorization"));
        assertEquals(RedgifsApi.userAgent(), lookup.headers.get("User-Agent"));
    }

    @Test
    public void renewsARejectedTokenOnce() throws Exception {
        FakeTransport transport = new FakeTransport().token("old").reply(401, "").token("new").reply(401, "");
        RedgifsApi api = new RedgifsApi(transport);

        assertEquals(401, api.gif("abc").status);
        assertEquals(4, transport.sent.size());
        assertEquals("Bearer new", transport.sent.get(3).headers.get("Authorization"));
        // The renewed token stays for the next lookup.
        transport.reply(200, "{}");
        assertEquals(200, api.gif("def").status);
        assertEquals("Bearer new", transport.sent.get(4).headers.get("Authorization"));
    }

    @Test
    public void looksUpOnlyLowercaseIds() throws Exception {
        FakeTransport transport = new FakeTransport();
        for (String id : new String[] {null, "", "Abc", "a/b", "abc?x=1"}) {
            try {
                new RedgifsApi(transport).gif(id);
                fail("Looked up " + id);
            } catch (IllegalArgumentException expected) {
                // Nothing sent.
            }
        }
        assertTrue(transport.sent.isEmpty());
    }

    @Test
    public void keepsAgentsThatHeadersCanHold() {
        String agent = "Dalvik/2.1.0 (Linux; U; Android 15; Pixel 9 Build/AP3A)";
        assertEquals(agent, RedgifsApi.headerSafe(agent));
    }

    @Test
    public void replacesCharactersHeadersCantHold() {
        assertEquals("Dalvik/2.1.0 (Linux; U; Android 14; Galaxy? ??? Build/X)?",
                RedgifsApi.headerSafe("Dalvik/2.1.0 (Linux; U; Android 14; Galaxy™ 樂天版 Build/X)\n"));
    }

    @Test
    public void namesAGenericAgentForNone() {
        assertEquals("Dalvik/2.1.0 (Linux; Android)", RedgifsApi.headerSafe(null));
        assertEquals("Dalvik/2.1.0 (Linux; Android)", RedgifsApi.headerSafe(""));
    }

    @Test
    public void unpinsOnlyApiRedgifsCom() {
        String[] pins = {"sha256/YLh1dUR9y6Kja30RrAn7JKnbQG/uEtLMkBgFF2Fuihg="};
        assertEquals(0, RedgifsApi.pins("api.redgifs.com", pins).length);
        assertSame(pins, RedgifsApi.pins("api.redditisfun.com", pins));
        assertSame(pins, RedgifsApi.pins("imgur-apiv3.p.rapidapi.com", pins));
        assertSame(pins, RedgifsApi.pins("xapi.redgifs.com", pins));
        assertSame(pins, RedgifsApi.pins("*.redgifs.com", pins));
        assertSame(pins, RedgifsApi.pins(null, pins));
    }
}
