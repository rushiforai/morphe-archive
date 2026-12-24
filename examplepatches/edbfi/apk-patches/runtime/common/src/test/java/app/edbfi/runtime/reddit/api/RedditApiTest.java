// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.reddit.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;
import org.junit.Test;

public class RedditApiTest {
    private static final String HOST = "oauth.reddit.com";

    @Test
    public void sendsTheTokenOnlyToTheEnginesHost() {
        assertTrue(RedditApi.allowed("https://oauth.reddit.com/comments/p/_/c.json?limit=50", HOST));
        assertTrue(RedditApi.allowed("https://OAUTH.reddit.com/comments/p/_/c.json", HOST));
        assertFalse(RedditApi.allowed("https://www.reddit.com/comments/p/_/c.json", HOST));
        assertFalse(RedditApi.allowed("https://oauth.reddit.com.example.com/comments/p.json", HOST));
        assertFalse(RedditApi.allowed("https://oauth.reddit.com/api/v1/access_token", HOST));
        assertTrue(RedditApi.allowed("https://www.reddit.com/comments/p.json", "www.reddit.com"));
    }

    @Test
    public void followsARedirectOnlyOnTheHost() throws IOException {
        List<String> sent = new ArrayList<>();
        Http.Transport redirecting = (method, url, headers, body, followRedirects, timeoutMs, maxBytes) -> {
            sent.add(url);
            TreeMap<String, String> reply = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            if (url.contains("/r/x/")) return new Http.Reply(200, new byte[0], reply);
            reply.put("Location", url.contains("away") ? "https://www.reddit.com/r/x/comments/abc.json"
                    : "/r/x/comments/abc.json");
            assertEquals(RedditApi.MAX_BYTES, maxBytes);
            return new Http.Reply(302, new byte[0], reply);
        };
        RedditApi.get(redirecting, "https://oauth.reddit.com/comments/abc.json", HOST, Collections.emptyMap(), 1);
        assertEquals(List.of("https://oauth.reddit.com/comments/abc.json",
                "https://oauth.reddit.com/r/x/comments/abc.json"), sent);
        try {
            RedditApi.get(redirecting, "https://oauth.reddit.com/away.json", HOST, Collections.emptyMap(), 1);
            fail("Followed a redirect to another host");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("www.reddit.com"));
        }
    }
}
