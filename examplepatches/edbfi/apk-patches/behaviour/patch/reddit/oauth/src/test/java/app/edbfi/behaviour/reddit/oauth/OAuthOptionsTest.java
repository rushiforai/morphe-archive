// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.oauth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class OAuthOptionsTest {
    private static final String ID = "Fixture_Client-1";
    private static final String AGENT = "android:fixture:v1";

    @Test
    public void acceptsTheDefaultsAndOtherCallbacks() {
        OAuthOptions.check(OAuthOptions.DEFAULT_CLIENT_ID, OAuthOptions.DEFAULT_REDIRECT_URI, OAuthOptions.DEFAULT_USER_AGENT);
        for (String redirect : new String[] {
            "fixture://callback", "fixture:/callback", "https://callback.example/path", "http://localhost:8080/auth",
            "Fixture.app-1://cb/a:b~c_d", "https://bad_host/", "fixture://", "https://callback.example:8443/auth",
            "https://callback.example:/auth",
        }) {
            assertNull(redirect, OAuthOptions.redirectUriProblem(redirect));
            OAuthOptions.check(ID, redirect, AGENT);
        }
    }

    @Test
    public void requiresEveryOption() {
        String[][] cases = {
            {"", "", ""}, {" ", OAuthOptions.DEFAULT_REDIRECT_URI, OAuthOptions.DEFAULT_USER_AGENT},
            {OAuthOptions.DEFAULT_CLIENT_ID, null, OAuthOptions.DEFAULT_USER_AGENT},
            {null, OAuthOptions.DEFAULT_REDIRECT_URI, OAuthOptions.DEFAULT_USER_AGENT},
            {OAuthOptions.DEFAULT_CLIENT_ID, OAuthOptions.DEFAULT_REDIRECT_URI, null},
            {OAuthOptions.DEFAULT_CLIENT_ID, OAuthOptions.DEFAULT_REDIRECT_URI, "  "},
        };
        for (String[] options : cases) {
            assertThrows(IllegalArgumentException.class, () -> OAuthOptions.check(options[0], options[1], options[2]));
        }
        assertNotNull(OAuthOptions.clientIdProblem(null));
        assertNotNull(OAuthOptions.redirectUriProblem(null));
        assertNotNull(OAuthOptions.userAgentProblem(null));
    }

    @Test
    public void rejectsUserInfoFragmentsEmptyHostsAndUnsafeSchemes() {
        for (String redirect : new String[] {
            "https://user@callback.example/", "fixture://user@callback", "fixture://callback#fragment", "file:///callback",
            "javascript:alert(1)", "javascript:x", "JavaScript://x/", "data:/x", "callback",
            "redreader://user@rr_oauth_redir", "http:///path", "https://", "fixture:callback", "http:/path", "https:/",
            "https:/callback", "http://:8080/auth", "https://:443/x", "https://:/", "https://::/", "https://:8080:/x",
            "https://host:abc/", "https://host:99999/", "https://host:8080:1/",
        }) {
            assertNotNull(redirect, OAuthOptions.redirectUriProblem(redirect));
            assertThrows(redirect, IllegalArgumentException.class, () -> OAuthOptions.check(ID, redirect, AGENT));
        }
    }

    @Test
    public void rejectsRedirectsThatNeedEncoding() {
        for (String redirect : new String[] {
            "fixture://callback?x=1", "fixture://call%20back", "fixture://call back", "fixture://callbäck",
            "1fixture://callback", ":/callback", "fixture:", "https://callback.example/path?state=",
        }) {
            assertNotNull(redirect, OAuthOptions.redirectUriProblem(redirect));
        }
    }

    @Test
    public void checksClientIdCharacters() {
        for (String id : new String[] {"yH0aTnJEt6qUgGn835B4vg", "a", "A-b_9"}) assertNull(id, OAuthOptions.clientIdProblem(id));
        for (String id : new String[] {"", "a b", "a:b", "a/b", "ä", "a\n"}) assertNotNull(id, OAuthOptions.clientIdProblem(id));
    }

    @Test
    public void trimsTheUserAgent() {
        assertNull(OAuthOptions.userAgentProblem("  " + AGENT + " "));
        assertEquals(AGENT, OAuthOptions.userAgent("  " + AGENT + " "));
        assertEquals("a b", OAuthOptions.userAgent("a b"));
        for (String agent : new String[] {"", " ", "agenté", "a\tb", "a\nb", "\tagent", "agent\n"}) {
            assertNotNull(agent, OAuthOptions.userAgentProblem(agent));
        }
    }

    @Test
    public void basicCredentialsHaveNoSecret() {
        assertEquals("eUgwYVRuSkV0NnFVZ0duODM1QjR2Zzo=", OAuthOptions.basicCredentials(OAuthOptions.DEFAULT_CLIENT_ID));
        assertEquals("Basic eUgwYVRuSkV0NnFVZ0duODM1QjR2Zzo=", OAuthOptions.basicAuthorization(OAuthOptions.DEFAULT_CLIENT_ID));
    }
}
