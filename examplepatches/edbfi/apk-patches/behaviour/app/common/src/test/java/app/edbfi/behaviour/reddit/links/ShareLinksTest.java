// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class ShareLinksTest {
    private static final String SHARE = "https://www.reddit.com/r/pics/s/AbC123xyz";

    private static Http.Reply reply(int status, String... locations) {
        return Http.Reply.received(status, null, Collections.singletonMap("location", at(locations)));
    }

    private static List<String> at(String... locations) {
        return Arrays.asList(locations);
    }

    @Test
    public void recognisesShareLinks() {
        assertTrue(ShareLinks.isShareLink("https://www.reddit.com/r/chicago/s/UBknncuPg6"));
        assertTrue(ShareLinks.isShareLink("https://reddit.com/r/chicago/s/UBknncuPg6/"));
        assertTrue(ShareLinks.isShareLink("http://old.reddit.com/r/chicago/s/UBknncuPg6?utm_source=share"));
        assertTrue(ShareLinks.isShareLink("https://www.reddit.com/u/someone/s/AbC123xyz"));
        assertTrue(ShareLinks.isShareLink("https://WWW.Reddit.com/user/someone/s/AbC123xyz#top"));
        assertTrue(ShareLinks.isShareLink("http://m.reddit.com/u/someone/s/AbC123xyz?utm_source=share"));
        assertTrue(ShareLinks.isShareLink("https://WWW.REDDIT.COM/r/pics/s/AbC123xyz"));
        assertTrue(ShareLinks.isShareLink("https://reddit.com./r/pics/s/AbC123xyz"));
    }

    @Test
    public void leavesOtherLinksAlone() {
        assertFalse(ShareLinks.isShareLink("https://www.reddit.com/r/chicago/comments/1xr5uql/the_bean/"));
        assertFalse(ShareLinks.isShareLink("https://www.reddit.com/r/s/s"));
        assertFalse(ShareLinks.isShareLink("https://www.reddit.com/r/s/s/"));
        assertFalse(ShareLinks.isShareLink("https://www.reddit.com/r/chicago/s/UBknncuPg6/more"));
        assertFalse(ShareLinks.isShareLink("https://reddit.com.example.org/r/chicago/s/UBknncuPg6"));
        assertFalse(ShareLinks.isShareLink("https://notreddit.com/r/chicago/s/UBknncuPg6"));
        assertFalse(ShareLinks.isShareLink("https://example.com/r/pics/s/AbC123xyz"));
        assertFalse(ShareLinks.isShareLink("redditisfun://www.reddit.com/r/chicago/s/UBknncuPg6"));
        assertFalse(ShareLinks.isShareLink("not a url"));
        assertFalse(ShareLinks.isShareLink(""));
        assertFalse(ShareLinks.isShareLink(null));
    }

    @Test
    public void requestsTheLinkFromWwwWithItsPathAsItIs() {
        for (String segment : at("r", "u", "user")) {
            for (String host : at("WWW.Reddit.com", "np.reddit.com", "new.reddit.com", "m.reddit.com", "old.reddit.com",
                    "amp.reddit.com", "reddit.com", "two.labels.reddit.com", "api.reddit.com")) {
                String path = "/" + segment + "/User-Name_1/s/aAbB123/";
                assertEquals(host, "https://www.reddit.com" + path,
                        ShareLinks.request("HTTPS://" + host + ":443" + path + "?tracking=1#ignored"));
                assertEquals(host, "https://www.reddit.com" + path, ShareLinks.request("http://" + host + path));
                assertEquals(host, "https://www.reddit.com" + path, ShareLinks.request("HTTP://" + host + ":80" + path));
            }
        }
    }

    @Test
    public void requestsARelativeLinkFromWww() {
        assertEquals("https://www.reddit.com/r/Example/s/Aa12", ShareLinks.request("/r/Example/s/Aa12"));
        assertEquals("https://www.reddit.com/u/example/s/Aa12/", ShareLinks.request("/u/example/s/Aa12/?x=1"));
        assertEquals("https://www.reddit.com/user/example/s/Aa12", ShareLinks.request("/user/example/s/Aa12"));
    }

    @Test
    public void rejectsOtherAuthoritiesAndMalformedPaths() {
        for (String link : at(
                "http://www.reddit.com:443/r/example/s/Aa12",
                "ftp://www.reddit.com/r/example/s/Aa12",
                "https://www.reddit.com:80/r/example/s/Aa12",
                "https://www.reddit.com:/r/example/s/Aa12",
                "https://user@www.reddit.com/r/example/s/Aa12",
                "https://@www.reddit.com/r/example/s/Aa12",
                "https://www.reddit.com:444/r/example/s/Aa12",
                "https://www.reddit.com.evil.test/r/example/s/Aa12",
                "https://reddit.com.evil.test/r/example/s/Aa12",
                "//www.reddit.com/r/example/s/Aa12",
                "r/example/s/Aa12",
                "/R/example/s/Aa12", "/r/example/S/Aa12", "/users/example/s/Aa12",
                "/u/example/s/Aa12/extra", "/r/example/s/", "/u/example/s/AA%2fBB",
                "/u/exa%2fmple/s/Aa12", "/r/exa.mple/s/Aa12", "/user/example/s/?token=Aa12")) {
            assertNull(link, ShareLinks.request(link));
        }
    }

    @Test
    public void opensTheRedirectTargetWithoutTracking() {
        assertEquals(
                "https://www.reddit.com/r/chicago/comments/1xr5uql/the_bean_1_chicagoans_0/",
                ShareLinks.target("https://www.reddit.com/r/chicago/s/UBknncuPg6", 301,
                        at("https://www.reddit.com/r/chicago/comments/1xr5uql/the_bean_1_chicagoans_0/"
                                + "?share_id=x7pl8fh4hokWEzbyJh6Dh&utm_medium=ios_app&utm_name=iossmf&utm_source=share&utm_term=1")));
        assertEquals(
                "https://www.reddit.com/r/x/comments/abc/t/?context=3#c",
                ShareLinks.target(SHARE, 302, at("https://www.reddit.com/r/x/comments/abc/t/?share_id=1&context=3&utm_source=share#c")));
        assertEquals("https://www.reddit.com/r/pics/comments/abc123/title/",
                ShareLinks.target(SHARE, 301, at("https://www.reddit.com/r/pics/comments/abc123/title/?share_id=XyZ")));
        assertEquals("https://www.reddit.com/r/pics/comments/abc123/title/",
                ShareLinks.target(SHARE, 307, at("/r/pics/comments/abc123/title/")));
        assertEquals("https://www.reddit.com/r/pics/comments/abc123/title/",
                ShareLinks.target(SHARE, 308, at("  /r/pics/comments/abc123/title/ ")));
        assertEquals("https://www.reddit.com/user/Name/comments/abc/t/",
                ShareLinks.target(SHARE, 303, at("https://www.reddit.com/user/Name/comments/abc/t/?utm_term=1")));
    }

    @Test
    public void opensAnyRedditPage() {
        // The app's router classifies it: a subreddit, a profile, a comment, a page on another subdomain.
        assertEquals("https://www.reddit.com/r/pics/", ShareLinks.target(SHARE, 301, at("https://www.reddit.com/r/pics/")));
        assertEquals("https://www.reddit.com/user/Name", ShareLinks.target(SHARE, 301, at("/user/Name")));
        assertEquals("https://www.reddit.com/r/cats/comments/1x15wvi/comment/peqsnxr/?context=3",
                ShareLinks.target(SHARE, 301, at("https://www.reddit.com/r/cats/comments/1x15wvi/comment/peqsnxr/"
                        + "?context=3&share_id=s&utm_content=1&utm_medium=ios_app&utm_name=ioscss&utm_source=share&utm_term=1")));
        assertEquals("https://new.reddit.com/r/x/comments/abc/caf%C3%A9/",
                ShareLinks.target(SHARE, 302, at("https://NEW.reddit.com:443/r/x/comments/abc/caf%C3%A9/")));
    }

    @Test
    public void opensNothingThatLeavesReddit() {
        for (String location : at(
                "https://evil.example.com/r/x/comments/abc/",
                "https://reddit.com.example.org/r/x/comments/abc/",
                "http://www.reddit.com/r/x/comments/abc/",
                "intent://www.reddit.com/r/x/comments/abc/#Intent;end",
                "https://np.reddit.com:444/comments/abc",
                "https://np.reddit.com:/comments/abc",
                "https://fake@np.reddit.com/comments/abc",
                "https://127.0.0.1/comments/abc",
                "https://[::1]/comments/abc",
                "//evil.example.com/r/x/",
                "not a url at all")) {
            assertNull(location, ShareLinks.target(SHARE, 302, at(location)));
        }
    }

    @Test
    public void norAnotherShareLink() {
        // np., m., new. and amp. answer with the share link on www; old. with its own copy.
        assertNull(ShareLinks.target(SHARE, 301, at("https://www.reddit.com/r/chicago/s/UBknncuPg6")));
        assertNull(ShareLinks.target(SHARE, 302, at("/r/pics/s/Other123")));
        assertNull(ShareLinks.target(SHARE, 302, at("https://old.reddit.com/user/Name/s/Mlmy4PO7Gh")));
    }

    @Test
    public void norTheLoginPage() {
        // old.reddit.com answers a share link with its login page.
        assertNull(ShareLinks.target(SHARE, 302,
                at("https://old.reddit.com/login/?reason=lor2&dest=https%3A%2F%2Fold.reddit.com%2Fr%2Fchicago%2Fs%2FUBknncuPg6")));
        assertNull(ShareLinks.target(SHARE, 302, at("https://www.reddit.com/login")));
        assertNull(ShareLinks.target(SHARE, 302, at("/LOGIN/?dest=x")));
        assertEquals("https://www.reddit.com/r/login/", ShareLinks.target(SHARE, 302, at("/r/login/")));
    }

    @Test
    public void readsOnlyARedirectWithOneLocation() {
        assertNull(ShareLinks.target(SHARE, 200, null));
        assertNull(ShareLinks.target(SHARE, 200, at("/r/pics/comments/abc/")));
        assertNull(ShareLinks.target(SHARE, 300, at("/r/pics/comments/abc/")));
        assertNull(ShareLinks.target(SHARE, 304, at("/r/pics/comments/abc/")));
        assertNull(ShareLinks.target(SHARE, 404, at("/r/pics/comments/abc/")));
        assertNull(ShareLinks.target(SHARE, 302, null));
        assertNull(ShareLinks.target(SHARE, 302, Collections.<String>emptyList()));
        assertNull(ShareLinks.target(SHARE, 302, at("/comments/abc", "/comments/def")));
        assertNull(ShareLinks.target(SHARE, 302, Collections.<String>singletonList(null)));
        assertNull(ShareLinks.target(SHARE, 302, at("")));
        assertNull(ShareLinks.target(SHARE, 302, at("   ")));
        assertNull(ShareLinks.target(SHARE, 302, at("?x=1")));
        assertNull(ShareLinks.target(SHARE, 302, at("#top")));
    }

    @Test
    public void keepsUrlsWithoutTracking() {
        assertEquals("https://www.reddit.com/r/x/", ShareLinks.withoutTracking("https://www.reddit.com/r/x/"));
        assertEquals("https://www.reddit.com/r/x/", ShareLinks.withoutTracking("https://www.reddit.com/r/x/?utm_source=a&"));
        assertEquals(
                "https://www.reddit.com/r/pics/comments/abc123/title/",
                ShareLinks.withoutTracking("https://www.reddit.com/r/pics/comments/abc123/title/"
                        + "?share_id=XyZ&utm_content=1&utm_medium=android_app&utm_name=androidcss&utm_source=share&utm_term=1"));
        assertEquals(
                "https://www.reddit.com/r/pics/comments/abc123/_/def456/?context=3#top",
                ShareLinks.withoutTracking("https://www.reddit.com/r/pics/comments/abc123/_/def456/?context=3&share_id=XyZ#top"));
    }

    @Test
    public void resolvesWithOneRequestToWww() throws IOException {
        final List<String> asked = new ArrayList<>();
        ShareLinks.Transport reddit = url -> {
            asked.add(url);
            return reply(301, "https://www.reddit.com/user/Name/comments/abc/t/?share_id=1&utm_term=1");
        };
        assertEquals("https://www.reddit.com/user/Name/comments/abc/t/",
                ShareLinks.resolve("https://np.reddit.com/u/Name/s/Mlmy4PO7Gh?utm_source=share", reddit));
        assertEquals(Collections.singletonList("https://www.reddit.com/u/Name/s/Mlmy4PO7Gh"), asked);
    }

    @Test
    public void resolvesNothingForOtherLinksOrAnswers() throws IOException {
        ShareLinks.Transport never = url -> {
            fail("Requested " + url);
            return null;
        };
        assertNull(ShareLinks.resolve("https://www.reddit.com/r/pics/comments/abc/", never));
        assertNull(ShareLinks.resolve(null, never));
        assertNull(ShareLinks.resolve(SHARE, url -> reply(200)));
        assertNull(ShareLinks.resolve(SHARE, url -> reply(301, url)));
        assertNull(ShareLinks.resolve(SHARE, url -> reply(301, "/comments/abc", "/comments/def")));
        assertNull(ShareLinks.resolve(SHARE, url -> null));
    }

    @Test(expected = IOException.class)
    public void passesOnALostConnection() throws IOException {
        ShareLinks.resolve(SHARE, url -> {
            throw new IOException("offline");
        });
    }
}
