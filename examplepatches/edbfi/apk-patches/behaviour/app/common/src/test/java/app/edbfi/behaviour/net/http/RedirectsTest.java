// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.net.http;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.Test;

public class RedirectsTest {
    private static final Redirects.Allowed EXAMPLE = uri -> "example.org".equals(uri.getHost());

    /** Redirects every request to {@code location} until it has sent {@code redirects} of them, then answers 200. */
    private static final class Fake implements Http.Transport {
        final List<String> sent = new ArrayList<>();
        final String location;
        final int redirects;

        Fake(String location, int redirects) {
            this.location = location;
            this.redirects = redirects;
        }

        @Override
        public Http.Reply send(String method, String url, Map<String, String> headers, byte[] body,
                boolean followRedirects, int timeoutMs, int maxBytes) {
            sent.add(url);
            Map<String, String> reply = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            if (sent.size() > redirects) return new Http.Reply(200, new byte[0], reply);
            reply.put("location", location);
            return new Http.Reply(302, new byte[0], reply);
        }
    }

    @Test
    public void followsOnlyRedirectsWithALocation() throws IOException {
        String url = "https://oauth.reddit.com/comments/p/_/c.json?limit=50";
        assertEquals("https://oauth.reddit.com/comments/p/x/c.json",
                Redirects.target(url, 301, "/comments/p/x/c.json"));
        assertEquals("https://www.reddit.com/c", Redirects.target(url, 308, " https://www.reddit.com/c "));
        assertNull(Redirects.target(url, 200, "/elsewhere"));
        assertNull(Redirects.target(url, 304, "/elsewhere"));
        assertNull(Redirects.target(url, 302, null));
    }

    @Test(expected = IOException.class)
    public void refusesABadRedirect() throws IOException {
        Redirects.target("https://oauth.reddit.com/c.json", 302, "https://[bad");
    }

    @Test
    public void followsRedirectsToAllowedUrls() throws IOException {
        Fake fake = new Fake("/b", 2);
        Http.Reply reply = Redirects.get(fake, "https://example.org/a", Collections.emptyMap(), EXAMPLE, 2, 1, 1);
        assertEquals(200, reply.status);
        assertEquals(List.of("https://example.org/a", "https://example.org/b", "https://example.org/b"), fake.sent);
    }

    @Test
    public void sendsNothingToAUrlThatIsntAllowed() {
        for (String away : new String[] {"https://example.com/b", "http://example.org/b", "https://user@example.org/b",
                "https://example.org:8443/b", "https://[bad"}) {
            Fake fake = new Fake(away, 1);
            try {
                Redirects.get(fake, "https://example.org/a", Collections.emptyMap(), EXAMPLE, 5, 1, 1);
                fail("Followed " + away);
            } catch (IOException expected) {
                assertEquals(away, List.of("https://example.org/a"), fake.sent);
            }
        }
    }

    @Test
    public void takes443AsTheDefaultPort() throws IOException {
        Fake fake = new Fake("https://example.org:443/b", 1);
        Http.Reply reply = Redirects.get(fake, "https://example.org/a", Collections.emptyMap(), EXAMPLE, 1, 1, 1);
        assertEquals(200, reply.status);
        assertEquals(List.of("https://example.org/a", "https://example.org:443/b"), fake.sent);
    }

    @Test
    public void sendsNothingForAFirstUrlThatIsntAllowed() {
        Fake fake = new Fake("/b", 0);
        try {
            Redirects.get(fake, "http://example.org/a", Collections.emptyMap(), EXAMPLE, 5, 1, 1);
            fail("Sent http");
        } catch (IOException expected) {
            assertTrue(fake.sent.isEmpty());
        }
    }

    @Test
    public void stopsAfterTheLastRedirectAllowed() {
        Fake fake = new Fake("/b", 100);
        try {
            Redirects.get(fake, "https://example.org/a", Collections.emptyMap(), EXAMPLE, 3, 1, 1);
            fail("Followed every redirect");
        } catch (IOException expected) {
            assertEquals(4, fake.sent.size());
        }
    }
}
