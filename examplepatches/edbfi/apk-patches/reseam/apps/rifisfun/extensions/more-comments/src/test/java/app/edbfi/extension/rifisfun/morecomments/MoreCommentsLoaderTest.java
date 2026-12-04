// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.morecomments;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import org.junit.Test;

public class MoreCommentsLoaderTest {
    private static final String HOST = "oauth.reddit.com";

    @Test
    public void sendsTheTokenOnlyToTheEnginesHost() {
        assertTrue(MoreCommentsLoader.allowed("https://oauth.reddit.com/comments/p/_/c.json?limit=50", HOST));
        assertTrue(MoreCommentsLoader.allowed("https://OAUTH.reddit.com/comments/p/_/c.json", HOST));
        assertFalse(MoreCommentsLoader.allowed("http://oauth.reddit.com/comments/p/_/c.json", HOST));
        assertFalse(MoreCommentsLoader.allowed("https://www.reddit.com/comments/p/_/c.json", HOST));
        assertFalse(MoreCommentsLoader.allowed("https://oauth.reddit.com.example.com/comments/p.json", HOST));
        assertFalse(MoreCommentsLoader.allowed("https://oauth.reddit.com:8443/comments/p.json", HOST));
        assertFalse(MoreCommentsLoader.allowed("https://user@oauth.reddit.com/comments/p.json", HOST));
        assertFalse(MoreCommentsLoader.allowed("https://oauth.reddit.com/api/v1/access_token", HOST));
        assertFalse(MoreCommentsLoader.allowed("not a url", HOST));
        assertTrue(MoreCommentsLoader.allowed("https://www.reddit.com/comments/p.json", "www.reddit.com"));
    }

    @Test
    public void followsOnlyRedirectsWithALocation() throws IOException {
        String url = "https://oauth.reddit.com/comments/p/_/c.json?limit=50";
        assertEquals("https://oauth.reddit.com/comments/p/x/c.json",
                MoreCommentsLoader.redirectTarget(url, 301, "/comments/p/x/c.json"));
        assertEquals("https://www.reddit.com/c", MoreCommentsLoader.redirectTarget(url, 308, " https://www.reddit.com/c "));
        assertNull(MoreCommentsLoader.redirectTarget(url, 200, "/elsewhere"));
        assertNull(MoreCommentsLoader.redirectTarget(url, 304, "/elsewhere"));
        assertNull(MoreCommentsLoader.redirectTarget(url, 302, null));
    }

    @Test(expected = IOException.class)
    public void refusesABadRedirect() throws IOException {
        MoreCommentsLoader.redirectTarget("https://oauth.reddit.com/c.json", 302, "https://[bad");
    }
}
