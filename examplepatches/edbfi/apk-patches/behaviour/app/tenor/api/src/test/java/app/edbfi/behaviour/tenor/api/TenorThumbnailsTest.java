// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.tenor.api;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.json.JSONException;
import org.junit.Test;

public class TenorThumbnailsTest {
    private static final String VIEW = "https://tenor.com/view/cat-dance-gif-7523542997650649169";
    private static final String OEMBED = "https://tenor.com/oembed?url=";

    private static TenorThumbnails.Reply reply(int status, String body, String location) {
        Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        if (location != null) headers.put("Location", location);
        return new TenorThumbnails.Reply(status, body.getBytes(StandardCharsets.UTF_8), headers);
    }

    /** Tenor's oEmbed with the given thumbnail, and a share link redirecting to {@link #VIEW}. */
    private static TenorThumbnails.Transport tenor(String thumbnail, List<String> asked) {
        return (method, url, followRedirects) -> {
            asked.add(method + " " + url);
            if (url.startsWith(OEMBED)) return reply(200, "{\"thumbnail_url\":\"" + thumbnail + "\"}", null);
            if (method.equals("HEAD")) return reply(301, "", VIEW);
            return reply(404, "", null);
        };
    }

    private static Exception fails(String link, TenorThumbnails.Transport transport) {
        try {
            TenorThumbnails.thumbnail(link, transport);
        } catch (Exception expected) {
            return expected;
        }
        fail("Expected a failure for " + link);
        return null;
    }

    @Test
    public void asksOembedForAGifPage() throws Exception {
        List<String> asked = new ArrayList<>();
        String image = "https://media.tenor.com/aGj-frNYMFEAAAAN/cat.png";
        assertEquals(image, TenorThumbnails.thumbnail(VIEW + "?utm_source=share", tenor(image, asked)));
        assertEquals(List.of("GET " + OEMBED + "https%3A%2F%2Ftenor.com%2Fview%2Fcat-dance-gif-7523542997650649169"), asked);
    }

    @Test
    public void followsAShareLinkToItsPage() throws Exception {
        List<String> asked = new ArrayList<>();
        String image = "https://media.tenor.com/aGj-frNYMFEAAAAN/cat.png";
        assertEquals(image, TenorThumbnails.thumbnail("https://tenor.com/bA1cD.gif", tenor(image, asked)));
        assertEquals("HEAD https://tenor.com/bA1cD.gif", asked.get(0));
        assertEquals(2, asked.size());
    }

    @Test
    public void readsWhereAShareLinkRedirectsWithoutFollowingIt() throws Exception {
        List<Boolean> follows = new ArrayList<>();
        TenorThumbnails.Transport tenor = tenor("https://media.tenor.com/x/cat.png", new ArrayList<>());
        TenorThumbnails.thumbnail("https://tenor.com/bA1cD.gif", (method, url, followRedirects) -> {
            follows.add(followRedirects);
            return tenor.send(method, url, followRedirects);
        });
        assertEquals(List.of(false, true), follows);
    }

    @Test
    public void loadsAMediaLinkItself() throws Exception {
        List<String> asked = new ArrayList<>();
        String gif = "https://media1.tenor.com/m/aGj-frNYMFEAAAAC/cat.gif";
        assertEquals(gif, TenorThumbnails.thumbnail(gif, tenor("unused", asked)));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void upgradesAnHttpLink() throws Exception {
        List<String> asked = new ArrayList<>();
        assertEquals("https://media.tenor.com/x/cat.gif", TenorThumbnails.thumbnail("http://media.tenor.com/x/cat.gif", tenor("unused", asked)));
        TenorThumbnails.thumbnail("http://tenor.com/bA1cD.gif", tenor("https://media.tenor.com/x/cat.png", asked));
        assertEquals("HEAD https://tenor.com/bA1cD.gif", asked.get(0));
    }

    @Test
    public void refusesTenorPagesThatArentImages() {
        fails("https://help.tenor.com/hc/en-us", tenor("unused", new ArrayList<>()));
        fails("https://media.tenor.com/x/page.html", tenor("unused", new ArrayList<>()));
    }

    @Test
    public void asksNothingForATenorLinkWithoutAPreview() {
        List<String> asked = new ArrayList<>();
        for (String link : new String[] {"https://tenor.com/search/cat-gifs", "https://tenor.com/gifmaker",
                "https://help.tenor.com/hc/en-us", "https://tenor.com:8443/view/x", "https://tenor.com/"}) {
            assertFalse(fails(link, tenor("https://media.tenor.com/x/cat.png", asked)) instanceof IOException);
        }
        assertTrue(asked.isEmpty());
    }

    @Test
    public void refusesThumbnailsOffTenor() {
        fails(VIEW, tenor("https://evil.example/x.png", new ArrayList<>()));
        fails(VIEW, tenor("http://media.tenor.com/x.png", new ArrayList<>()));
        fails(VIEW, tenor("", new ArrayList<>()));
    }

    @Test
    public void refusesThumbnailsOffTenorsMediaHosts() {
        fails(VIEW, tenor("https://help.tenor.com/x.png", new ArrayList<>()));
        fails(VIEW, tenor("https://media.tenor.com:8443/x.png", new ArrayList<>()));
        fails(VIEW, tenor("https://x@media.tenor.com/x.png", new ArrayList<>()));
    }

    @Test
    public void failsWithoutAGifPage() {
        // A share link redirecting off Tenor, a missing GIF, and a page that isn't a GIF.
        fails("https://tenor.com/bA1cD.gif", (method, url, followRedirects) -> reply(301, "", "https://evil.example/view/x"));
        fails(VIEW, (method, url, followRedirects) -> reply(404, "", null));
        fails("https://tenor.com/search/cat-gifs", (method, url, followRedirects) -> reply(200, "", null));
    }

    @Test
    public void throwsIoExceptionOnlyForALostConnection() {
        IOException offline = new IOException("offline");
        assertSame(offline, fails(VIEW, (method, url, followRedirects) -> {
            throw offline;
        }));
        assertSame(offline, fails("https://tenor.com/bA1cD.gif", (method, url, followRedirects) -> {
            throw offline;
        }));
        // Tenor's answers: a status, a malformed body, an image off its hosts, a share link that doesn't redirect, and
        // too large a body.
        assertTrue(fails(VIEW, (method, url, followRedirects) -> reply(503, "", null)) instanceof IllegalStateException);
        Exception malformed = fails(VIEW, (method, url, followRedirects) -> reply(200, "not json", null));
        assertTrue(malformed instanceof IllegalStateException && malformed.getCause() instanceof JSONException);
        assertTrue(fails(VIEW, tenor("https://evil.example/x.png", new ArrayList<>())) instanceof IllegalStateException);
        assertTrue(fails("https://tenor.com/bA1cD.gif", (method, url, followRedirects) -> reply(200, "", null))
                instanceof IllegalStateException);
        assertTrue(fails(VIEW, (method, url, followRedirects) ->
                new TenorThumbnails.Reply(200, TenorThumbnails.read(new ByteArrayInputStream(
                        new byte[TenorThumbnails.MAX_BODY_BYTES + 1])), Collections.emptyMap()))
                instanceof IllegalStateException);
    }

    @Test
    public void readsABodyUpToTheLimit() throws Exception {
        byte[] body = new byte[TenorThumbnails.MAX_BODY_BYTES];
        body[body.length - 1] = 7;
        assertArrayEquals(body, TenorThumbnails.read(new ByteArrayInputStream(body)));
    }
}
