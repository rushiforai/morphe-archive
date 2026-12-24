// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OAuthRedirectTest {
    private static final String REDIRECT = "edbfi.fixture://oauth/callback";

    @Test
    public void matchesBrowserNormalizedHttpEndpoints() {
        assertTrue(OAuthRedirect.matchesEndpoint("https://callback.example/?state=s&code=c",
            "HTTPS://Callback.Example:443"));
        assertTrue(OAuthRedirect.matchesEndpoint("http://callback.example/?state=s&code=c",
            "http://Callback.Example:80/"));
        assertTrue(OAuthRedirect.matchesEndpoint("http://callback.example:8080/path?state=s&code=c",
            "http://Callback.Example:8080/path"));
    }

    @Test
    public void comparesIpv6LiteralsWithoutChangingTheirAddressSpace() {
        String expanded = "http://[0000:0000:0000:0000:0000:0000:0000:0001]:80/";
        assertTrue(OAuthRedirect.matchesEndpoint("http://[::1]/", expanded));
        assertFalse(OAuthRedirect.matchesEndpoint("http://[::2]/", expanded));
        assertFalse(OAuthRedirect.matchesEndpoint("http://[::1]:81/", expanded));
        assertFalse(OAuthRedirect.matchesEndpoint("http://localhost/", expanded));
        assertTrue(OAuthRedirect.matchesEndpoint("https://[::ffff:c000:201]/", "https://[::FFFF:192.0.2.1]"));
        assertFalse(OAuthRedirect.matchesEndpoint("https://192.0.2.1/", "https://[::ffff:192.0.2.1]"));
        assertTrue(OAuthRedirect.matchesEndpoint("https://[2001:db8:0:1::a:b]/",
            "https://[2001:0DB8:0:1:0:0:A:B]/"));
    }

    @Test
    public void removesBrowserDotSegmentsWhilePreservingOtherPathBytes() {
        String host = "https://callback.example";
        String registered = host + "/keep//drop/.%2e/%2E/next%2Fleaf/.";
        assertTrue(OAuthRedirect.matchesEndpoint(host + "/keep//next%2Fleaf/", registered));
        assertFalse(OAuthRedirect.matchesEndpoint(host + "/keep/next%2Fleaf/", registered));
        assertFalse(OAuthRedirect.matchesEndpoint(host + "/keep//next/leaf/", registered));
        assertFalse(OAuthRedirect.matchesEndpoint(host + "/keep//next%2Fleaf", registered));
        assertTrue(OAuthRedirect.matchesEndpoint(host + "/a/end", host + "/../a//%2e%2E/end"));
        assertTrue(OAuthRedirect.matchesEndpoint(host + "/end", host + "/../end"));
        assertTrue(OAuthRedirect.matchesEndpoint(host + "/a/", host + "/a/drop/%2e."));
        assertTrue(OAuthRedirect.matchesEndpoint(host + "/x%2e", host + "/x%2e"));
        assertFalse(OAuthRedirect.matchesEndpoint(host + "/x.", host + "/x%2e"));
    }

    @Test
    public void rejectsOtherEndpoints() {
        String http = "https://callback.example/path";
        for (String other : new String[] {
            "http://callback.example/path", "https://callback.example:444/path",
            "https://callback.example.evil/path", "https://callback.example@evil.example/path",
            "https://evil.example@callback.example/path", "https://callback.example/path/",
            "https://callback.example/Path", "https://callback.example/%70ath",
            "https://callback.example/folder/../path"
        }) {
            assertFalse(other, OAuthRedirect.matchesEndpoint(other + "?state=s&code=c", http));
        }
        assertFalse(OAuthRedirect.matchesEndpoint(null, REDIRECT));
        assertFalse(OAuthRedirect.matchesEndpoint(REDIRECT + "/other?state=s&code=c", REDIRECT));
        assertFalse(OAuthRedirect.matchesEndpoint("edbfi.fixture://oauth.example/callback?state=s&code=c", REDIRECT));
    }

    @Test
    public void recognizesAuthorizationAndDenialResponsesOnSupportedSchemes() {
        for (String redirect : new String[] { REDIRECT, "edbfi.fixture:/callback", "https://callback.example/" }) {
            String success = redirect + "?state=sample&code=code%2B%26%20%3D";
            String denial = redirect + "?error=access_denied&state=sample";
            assertTrue(OAuthRedirect.matchesEndpoint(success, redirect));
            assertNotNull(OAuthRedirect.answer(success));
            assertNotNull(OAuthRedirect.answer(denial));
        }
    }

    @Test
    public void distinguishesMalformedResponsesFromOtherEndpoints() {
        String registered = "https://Callback.Example:443";
        String endpoint = "https://callback.example/";
        for (String suffix : new String[] {
            "", "?code=c", "?state=&code=c", "?state=s&code", "?state=s&code=", "?state=s",
            "?state=s&state=t&code=c", "?state=s&code=c&code=d", "?state=s&error=x&error=y",
            "?state=s&code=c&error=access_denied", "?state=s&%73tate=t&code=c",
            "?state=s&code=c#fragment", "?state=s&code=c%", "?state=s&&code=c"
        }) {
            String callback = endpoint + suffix;
            assertTrue(suffix, OAuthRedirect.matchesEndpoint(callback, registered));
            assertNull(suffix, OAuthRedirect.answer(callback));
        }
    }

    @Test
    public void ignoresWhatCantBeThisLoginsAnswer() {
        OAuthRedirect.LoginState login = "s +1"::equals;
        for (String ignored : new String[] {"", "?code=c", "?state=s%20%2B1&error=", "?error=access_denied&state=other"}) {
            assertTrue(ignored, OAuthRedirect.ignores(REDIRECT + ignored, REDIRECT, login));
        }
        // The login's own error, a code whatever its state, and any other page are the app's to handle.
        for (String kept : new String[] {"?error=access_denied&state=s%20%2B1", "?state=s+%2B1&error=x#_", "?state=other&code=c"}) {
            assertFalse(kept, OAuthRedirect.ignores(REDIRECT + kept, REDIRECT, login));
        }
        assertFalse(OAuthRedirect.ignores(REDIRECT + "x?error=e&state=other", REDIRECT, login));
        assertFalse(OAuthRedirect.ignores(null, REDIRECT, login));
    }

    @Test
    public void acceptsTheFragmentRedditEndsItsRedirectWith() {
        String registered = "redreader://rr_oauth_redir";
        assertNotNull(OAuthRedirect.answer(registered + "?state=s&code=c#_"));
        assertNull(OAuthRedirect.answer(registered + "?state=s&code=c#x"));
        assertNull(OAuthRedirect.answer(registered + "?state=s&code=c#"));
    }
}
