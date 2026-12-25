// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import org.json.JSONException;
import org.junit.Test;

public class RedgifsTokensTest {
    private static final long HOUR = 60 * 60 * 1000L;

    /** A JWT whose payload is {@code payload}; the header and signature don't matter here. */
    static String jwt(String payload) {
        return "eyJ0eXAiOiJKV1QifQ." + base64Url(payload) + ".c2ln";
    }

    private static String base64Url(String text) {
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    /** Issues the queued tokens in order and counts the requests. */
    private static final class FakeIssuer implements RedgifsTokens.Issuer {
        final Deque<String> tokens = new ArrayDeque<>();
        int issued;

        @Override
        public RedgifsTokens.Session issue() {
            issued++;
            String token = tokens.poll();
            if (token == null) throw new IllegalStateException("Redgifs token request returned 503");
            return new RedgifsTokens.Session(token, "203.0.113.7");
        }
    }

    private static byte[] utf8(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    public void readsTheExpiryTheTokenCarries() {
        assertEquals(1794846289000L, RedgifsTokens.expiryMs(jwt("{\"iss\":\"auth-service\",\"exp\":1794846289,\"scopes\":\"read\"}")));
    }

    @Test
    public void findsNoExpiryInATokenWithoutOne() {
        assertEquals(0, RedgifsTokens.expiryMs(jwt("{\"iss\":\"auth-service\"}")));
        assertEquals(0, RedgifsTokens.expiryMs(jwt("{\"exp\":\"tomorrow\"}")));
        assertEquals(0, RedgifsTokens.expiryMs(jwt("not json")));
        assertEquals(0, RedgifsTokens.expiryMs("opaque-token"));
        assertEquals(0, RedgifsTokens.expiryMs("a.b*c.d"));
        assertEquals(0, RedgifsTokens.expiryMs("a.%%%.c"));
    }

    @Test
    public void decodesBase64UrlOfEveryLength() {
        for (String text : new String[] {"", "a", "ab", "abc", "abcd", "ÿþ?>"}) {
            assertArrayEquals(text, text.getBytes(StandardCharsets.UTF_8), RedgifsTokens.base64Url(base64Url(text)));
        }
        assertNull(RedgifsTokens.base64Url("abcde"));
        assertNull(RedgifsTokens.base64Url("ab+/"));
    }

    @Test
    public void keepsATokenUntilJustBeforeItExpires() throws Exception {
        long now = 1_794_759_889_000L;
        String token = jwt("{\"exp\":" + (now + 24 * HOUR) / 1000 + "}");
        FakeIssuer issuer = new FakeIssuer();
        issuer.tokens.add(token);
        issuer.tokens.add("second");
        RedgifsTokens.Tokens tokens = new RedgifsTokens.Tokens(issuer);

        assertSame(token, tokens.get(null, now).token);
        assertSame(token, tokens.get(null, now + 23 * HOUR).token);
        assertEquals(1, issuer.issued);
        assertEquals("second", tokens.get(null, now + 24 * HOUR - RedgifsTokens.EXPIRY_MARGIN_MS).token);
        assertEquals(2, issuer.issued);
    }

    @Test
    public void renewsATokenRedgifsRejected() throws Exception {
        FakeIssuer issuer = new FakeIssuer();
        issuer.tokens.add("bound-to-the-old-address");
        issuer.tokens.add("fresh");
        RedgifsTokens.Tokens tokens = new RedgifsTokens.Tokens(issuer);

        assertEquals("bound-to-the-old-address", tokens.get(null, 0).token);
        // Without an expiry, it is kept until Redgifs rejects it.
        assertEquals("bound-to-the-old-address", tokens.get(null, Long.MAX_VALUE - 1).token);
        assertEquals("fresh", tokens.get("bound-to-the-old-address", 1).token);
        assertEquals("fresh", tokens.get(null, 2).token);
        assertEquals(2, issuer.issued);
    }

    @Test
    public void renewsARejectedTokenOnceForLookupsRunningAtOnce() throws Exception {
        FakeIssuer issuer = new FakeIssuer();
        issuer.tokens.add("old");
        issuer.tokens.add("fresh");
        issuer.tokens.add("unused");
        RedgifsTokens.Tokens tokens = new RedgifsTokens.Tokens(issuer);

        assertEquals("old", tokens.get(null, 0).token);
        // Two lookups sent "old" and both were rejected: the second takes the first one's renewal.
        assertEquals("fresh", tokens.get("old", 1).token);
        assertEquals("fresh", tokens.get("old", 2).token);
        assertEquals(2, issuer.issued);
        // A rejection of the renewed token renews it again.
        assertEquals("unused", tokens.get("fresh", 3).token);
        assertEquals(3, issuer.issued);
    }

    @Test
    public void dropsTheTokenWhenRenewalFails() throws Exception {
        FakeIssuer issuer = new FakeIssuer();
        issuer.tokens.add("only");
        RedgifsTokens.Tokens tokens = new RedgifsTokens.Tokens(issuer);
        tokens.get(null, 0);
        try {
            tokens.get("only", 1);
            fail("A failed renewal handed out a token");
        } catch (IllegalStateException expected) {
            // The rejected token is gone: the next lookup asks again rather than send it.
        }
        issuer.tokens.add("later");
        assertEquals("later", tokens.get(null, 2).token);
    }

    @Test(timeout = 60_000)
    public void sharesAFailureWithTheLookupsWaitingForIt() throws Exception {
        CountDownLatch asked = new CountDownLatch(1);
        CountDownLatch unreachable = new CountDownLatch(1);
        FakeIssuer issuer = new FakeIssuer();
        RedgifsTokens.Tokens tokens = new RedgifsTokens.Tokens(() -> {
            asked.countDown();
            unreachable.await();
            if (issuer.tokens.isEmpty()) throw new SocketTimeoutException();
            return issuer.issue();
        });
        FutureTask<Exception> first = lookup(tokens);
        new Thread(first).start();
        asked.await();
        FutureTask<Exception> second = lookup(tokens);
        Thread waiting = new Thread(second);
        waiting.start();
        while (waiting.getState() != Thread.State.BLOCKED) Thread.yield();
        unreachable.countDown();

        assertSame(first.get(), second.get());
        // A lookup that comes after the failure asks again.
        issuer.tokens.add("later");
        assertEquals("later", tokens.get(null, 0).token);
    }

    @Test(timeout = 60_000)
    public void asksAgainWhenOnlyTheAskingLookupWasCanceled() throws Exception {
        CountDownLatch asked = new CountDownLatch(1);
        CountDownLatch answered = new CountDownLatch(1);
        RedgifsTokens.Tokens tokens = new RedgifsTokens.Tokens(() -> {
            asked.countDown();
            try {
                answered.await();
            } catch (InterruptedException canceled) {
                // As OkHttp's DNS over HTTPS reports it.
                throw (UnknownHostException) new UnknownHostException("api.redgifs.com").initCause(canceled);
            }
            return new RedgifsTokens.Session("fresh", null);
        });
        Thread canceled = new Thread(lookup(tokens));
        canceled.start();
        asked.await();
        FutureTask<String> second = new FutureTask<>(() -> tokens.get(null, 0).token);
        Thread waiting = new Thread(second);
        waiting.start();
        while (waiting.getState() != Thread.State.BLOCKED) Thread.yield();
        canceled.interrupt();
        canceled.join();
        answered.countDown();

        assertEquals("fresh", second.get());
    }

    /** A lookup's failure. */
    private static FutureTask<Exception> lookup(RedgifsTokens.Tokens tokens) {
        return new FutureTask<>(() -> {
            try {
                throw new AssertionError("Got " + tokens.get(null, 0).token);
            } catch (IOException error) {
                return error;
            }
        });
    }

    @Test
    public void keepsATokenAlreadyDueByAWrongClockUntilRejected() throws Exception {
        // The device's clock runs a day ahead: the token's own expiry is already past when it arrives.
        long issuedAt = 1_794_759_889_000L;
        long deviceNow = issuedAt + 25 * HOUR;
        String token = jwt("{\"exp\":" + (issuedAt + 24 * HOUR) / 1000 + "}");
        FakeIssuer issuer = new FakeIssuer();
        issuer.tokens.add(token);
        issuer.tokens.add("fresh");
        RedgifsTokens.Tokens tokens = new RedgifsTokens.Tokens(issuer);

        assertSame(token, tokens.get(null, deviceNow).token);
        assertSame(token, tokens.get(null, deviceNow + HOUR).token);
        assertSame(token, tokens.get(null, deviceNow + 48 * HOUR).token);
        assertEquals(1, issuer.issued);
        assertEquals("fresh", tokens.get(token, deviceNow + 48 * HOUR).token);
        assertEquals(2, issuer.issued);
    }

    @Test
    public void keepsATokenDueWithinTheMarginUntilRejected() throws Exception {
        long now = 1_794_759_889_000L;
        String token = jwt("{\"exp\":" + (now + RedgifsTokens.EXPIRY_MARGIN_MS) / 1000 + "}");
        FakeIssuer issuer = new FakeIssuer();
        issuer.tokens.add(token);
        RedgifsTokens.Tokens tokens = new RedgifsTokens.Tokens(issuer);

        assertSame(token, tokens.get(null, now).token);
        assertSame(token, tokens.get(null, now + HOUR).token);
        assertEquals(1, issuer.issued);
    }

    @Test
    public void readsTheTokenAndAddress() throws Exception {
        RedgifsTokens.Session session = RedgifsTokens.session(utf8("{\"token\":\"a.b-c_d\",\"addr\":\"203.0.113.7\",\"agent\":\"x\"}"));
        assertEquals("a.b-c_d", session.token);
        assertEquals("203.0.113.7", session.addr);
    }

    @Test
    public void readsNoAddressWhereThereIsNone() throws Exception {
        assertNull(RedgifsTokens.session(utf8("{\"token\":\"t\"}")).addr);
        assertNull(RedgifsTokens.session(utf8("{\"token\":\"t\",\"addr\":null}")).addr);
        assertNull(RedgifsTokens.session(utf8("{\"token\":\"t\",\"addr\":7}")).addr);
    }

    @Test
    public void refusesATokenThatCantBeSent() throws Exception {
        String[] bodies = {"{}", "{\"token\":null}", "{\"token\":\"\"}", "{\"token\":\"a b\"}", "{\"token\":\"a\\r\\nX: y\"}", "{\"token\":7}"};
        for (String body : bodies) {
            try {
                RedgifsTokens.session(utf8(body));
                fail("Accepted " + body);
            } catch (IllegalStateException expected) {
                // No token goes into an Authorization header.
            }
        }
        try {
            RedgifsTokens.session(utf8("not json"));
            fail("Accepted a body that isn't JSON");
        } catch (JSONException expected) {
            // As above.
        }
    }
}
