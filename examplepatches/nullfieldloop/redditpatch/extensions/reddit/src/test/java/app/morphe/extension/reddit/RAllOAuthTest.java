/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Map;

import org.junit.Test;

public class RAllOAuthTest {
    @Test
    public void defaultsMatchRifpatchLogin() {
        assertEquals(22, RAllOAuth.getDefaultClientId().length());
        assertTrue(RAllOAuth.isValidClientId(RAllOAuth.getDefaultClientId()));
        assertEquals("redreader://rr_oauth_redir", RAllOAuth.getDefaultRedirectUri());
        assertEquals("org.quantumbadger.redreader/1.27", RAllOAuth.getDefaultUserAgent());
    }

    @Test
    public void buildsCompactAuthorizeUrl() {
        String url = RAllOAuth.buildAuthorizeUrl("abc", "redreader://rr_oauth_redir", "s1");
        assertTrue(url.startsWith("https://www.reddit.com/api/v1/authorize.compact?"));
        assertTrue(url.contains("client_id=abc"));
        assertTrue(url.contains("redirect_uri=redreader%3A%2F%2Frr_oauth_redir"));
        assertTrue(url.contains("duration=permanent"));
        assertTrue(url.contains("scope=read%20identity%20vote%20submit%20history"));
        assertTrue(url.contains("state=s1"));
    }

    @Test
    public void detectsRedirectAndParsesParams() {
        String redirect = "redreader://rr_oauth_redir";
        String hit = "redreader://rr_oauth_redir?state=s1&code=a%2Bb#_";
        assertTrue(RAllOAuth.isRedirect(hit, redirect));
        assertTrue(RAllOAuth.isRedirect("redditpatch://oauth?code=x", RAllOAuth.LEGACY_REDIRECT_URI));
        assertFalse(RAllOAuth.isRedirect("https://www.reddit.com/login", redirect));
        assertFalse(RAllOAuth.isRedirect("redreader://other?code=x", redirect));

        Map<String, String> params = RAllOAuth.parseRedirectParams(hit);
        assertEquals("s1", params.get("state"));
        assertEquals("a+b", params.get("code"));
        assertEquals("access_denied",
            RAllOAuth.parseRedirectParams("redreader://rr_oauth_redir?error=access_denied").get("error"));
    }

    @Test
    public void overridesFallBackWhenBlank() {
        assertEquals("d", RAllOAuth.orDefault("  ", "d"));
        assertEquals("d", RAllOAuth.orDefault(null, "d"));
        assertEquals("x", RAllOAuth.orDefault(" x ", "d"));
        assertFalse(RAllOAuth.isValidClientId("bad id!"));
    }

    @Test
    public void buildsUserlessInstalledClientBody() {
        assertEquals("grant_type=https%3A%2F%2Foauth.reddit.com%2Fgrants%2Finstalled_client&device_id=abc",
            RAllOAuth.buildInstalledClientBody("abc"));
    }
}
