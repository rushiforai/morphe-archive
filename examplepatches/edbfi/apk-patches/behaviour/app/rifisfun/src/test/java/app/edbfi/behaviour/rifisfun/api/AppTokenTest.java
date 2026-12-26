// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.api;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AppTokenTest {
    @Test
    public void givesTheAppTokenToRedditApiRequests() {
        assertTrue(AppToken.usesAppToken("https", "www.reddit.com", "/r/android/hot.json"));
        assertTrue(AppToken.usesAppToken("https", "www.reddit.com", "/.json"));
        assertTrue(AppToken.usesAppToken("http", "reddit.com", "/comments/abc.json"));
        assertTrue(AppToken.usesAppToken("https", "old.reddit.com", "/api/info.json"));
        assertTrue(AppToken.usesAppToken("https", "OAUTH.Reddit.com", "/api/v1/me"));
        assertTrue(AppToken.usesAppToken("https", "oauth.reddit.com", null));
    }

    @Test
    public void neverToTheTokenRequest() {
        assertFalse(AppToken.usesAppToken("https", "www.reddit.com", "/api/v1/access_token"));
        assertFalse(AppToken.usesAppToken("https", "oauth.reddit.com", "/api/v1/access_token"));
    }

    @Test
    public void norToOtherHosts() {
        assertFalse(AppToken.usesAppToken("https", "redd.it", "/abc"));
        assertFalse(AppToken.usesAppToken("https", "i.redd.it", "/abc.jpg"));
        assertFalse(AppToken.usesAppToken("https", "notreddit.com", "/r/x.json"));
        assertFalse(AppToken.usesAppToken("https", "reddit.com.example.org", "/r/x.json"));
        assertFalse(AppToken.usesAppToken("https", "thumbs.reddit.com", "/a.png"));
        assertFalse(AppToken.usesAppToken("https", null, "/r/x.json"));
        assertFalse(AppToken.usesAppToken("redditisfun", "www.reddit.com", "/r/x"));
        assertFalse(AppToken.usesAppToken(null, "www.reddit.com", "/r/x"));
    }
}
