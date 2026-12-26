// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.websitepreviews;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.SharedPreferences;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.runtime.syncforreddit.imageserver.ImageServer;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.Before;
import org.junit.Test;

public final class WebsitePreviewsTest {
    private static final String LINK = "https://example.org/post?id=1";

    /**
     * Sync's image client with website previews added as the image client hook adds them: its own interceptor first,
     * then website previews, {@link ImageServer} and a network that answers.
     */
    private static final class Client {
        final List<Request> sent = new ArrayList<>();
        final OkHttpClient client;

        Client(Function<Request, Response> network) {
            Interceptor reddit = chain -> chain.proceed(chain.request().newBuilder().header("User-Agent", "Sync for Reddit").build());
            OkHttpClient.Builder builder = new OkHttpClient.Builder().addInterceptor(reddit);
            WebsitePreviews.addTo(builder);
            ImageServer.addTo(builder);
            client = builder.addInterceptor(chain -> {
                sent.add(chain.request());
                Response response = network.apply(chain.request());
                if (response == null) throw new IOException("offline");
                return response;
            }).build();
        }

        int get(String url) throws IOException {
            try (Response response = client.newCall(new Request.Builder().url(url).build()).execute()) {
                return response.code();
            }
        }

        IOException fails(String url) {
            try {
                get(url);
            } catch (IOException expected) {
                return expected;
            }
            fail("Expected a failure for " + url);
            return null;
        }
    }

    /** Sync's settings with the Website previews switch as the user left it: null when untouched. */
    public static SharedPreferences settings(Boolean previews) {
        return (SharedPreferences) Proxy.newProxyInstance(WebsitePreviewsTest.class.getClassLoader(), new Class<?>[] {SharedPreferences.class},
                (self, method, arguments) -> {
                    assertEquals("getBoolean", method.getName());
                    return previews == null ? arguments[1] : previews;
                });
    }

    @Before
    public void turnOn() {
        assertTrue(WebsitePreviews.on(settings(true), "previews"));
    }

    @Test
    public void asksNoWebsiteWhileOff() throws IOException {
        Client sync = new Client(site("<meta property=og:image content=/card.png>"));
        for (Boolean off : new Boolean[] {null, false}) {
            assertFalse(WebsitePreviews.on(settings(off), "previews"));
            assertFalse(WebsitePreviews.worthRemembering(sync.fails(WebsitePreviews.PREFIX + LINK)));
        }
        assertTrue(sync.sent.toString(), sync.sent.isEmpty());
        // Turned on, the same link loads.
        turnOn();
        assertEquals(200, sync.get(WebsitePreviews.PREFIX + LINK));
    }

    private static Response answer(Request request, int code, String type, String body) {
        Response.Builder response = new Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(code).message("")
                .body(ResponseBody.create(body, type == null ? null : MediaType.get(type)));
        return (type == null ? response : response.header("Content-Type", type)).build();
    }

    private static Function<Request, Response> site(String html) {
        return request -> request.url().toString().equals(LINK)
                ? answer(request, 200, "text/html; charset=utf-8", html)
                : answer(request, 200, "image/png", "png");
    }

    @Test
    public void loadsAWebsitePreviewFromThePage() throws IOException {
        Client sync = new Client(site("<head><meta property=\"og:image\" content=\"/card.png\"></head>"));
        assertEquals(200, sync.get(WebsitePreviews.PREFIX + LINK));
        assertEquals(2, sync.sent.size());
        assertEquals(LINK, sync.sent.get(0).url().toString());
        assertEquals("https://example.org/card.png", sync.sent.get(1).url().toString());
        for (Request request : sync.sent) {
            // The page and its image get the system's User-Agent, never the one Sync sends Reddit.
            assertEquals(Http.systemUserAgent(), request.header("User-Agent"));
            // And their redirects are checked.
            assertEquals(WebsitePreviews.Redirects.ON, request.tag(WebsitePreviews.Redirects.class));
        }
        assertEquals("text/html,application/xhtml+xml", sync.sent.get(0).header("Accept"));
    }

    /** What the preview of a page at {@code page}, after redirects, asks for as its image. */
    private static String image(String page, String tags) throws IOException {
        Client sync = new Client(request -> request.url().toString().equals(LINK)
                ? answer(request.newBuilder().url(page).build(), 200, "text/html", tags)
                : answer(request, 200, "image/png", "png"));
        assertEquals(200, sync.get(WebsitePreviews.PREFIX + LINK));
        return sync.sent.get(1).url().toString();
    }

    @Test
    public void resolvesTheImageAgainstThePageAfterRedirects() throws IOException {
        String[][] images = {
            {"/img/card.png", "https://www.example.org/img/card.png"},
            {"card.png", "https://www.example.org/news/card.png"},
            {"//cdn.example.org/card.png", "https://cdn.example.org/card.png"},
            {"//[2606:4700::1111]/card.png", "https://[2606:4700::1111]/card.png"},
            {"https://cdn.example.org/a b.png", "https://cdn.example.org/a%20b.png"},
            {"http://cdn.example.org/a.png", "https://cdn.example.org/a.png"},
            {"http://cdn.example.org:80/a.png", "https://cdn.example.org/a.png"},
        };
        for (String[] image : images) {
            assertEquals(image[1], image("https://www.example.org/news/story.html", "<meta property=og:image content=\"" + image[0] + "\">"));
        }
        assertEquals("https://sub_domain.example.org/card.png",
                image("https://sub_domain.example.org/story?utm=a|b", "<meta property=og:image content=/card.png>"));
    }

    @Test
    public void takesTheFirstImageItMayLoad() throws IOException {
        for (String refused : new String[] {"data:image/png;base64,AAAA", "javascript:alert(1)", "ftp://cdn.example.org/a.png",
            "https://user:pass@cdn.example.org/a.png"}) {
            assertEquals(refused, "https://cdn.example.org/t.jpg", image(LINK, "<meta property=og:image content=\"" + refused
                    + "\"><meta name=twitter:image content=https://cdn.example.org/t.jpg>"));
        }
    }

    @Test
    public void asksForThePageOfAnyOtherHttpsLink() throws IOException {
        for (String link : new String[] {"https://sub_domain.example.org/a?b=c|d", "https://example.org/media/card[1].jpg?filter[id]=1",
            "https://example.org/100%-real#s1#s2", "https://[2606:4700::1111]/", "https://example.org/gfycat.com-shuts-down"}) {
            Client sync = new Client(request -> answer(request, 200, "text/html", ""));
            sync.fails(WebsitePreviews.PREFIX + link);
            assertEquals(link, 1, sync.sent.size());
        }
    }

    @Test
    public void remembersPagesWithoutAnImageButNotLostConnections() {
        Client bare = new Client(site("<head><title>x</title></head>"));
        bare.fails(WebsitePreviews.PREFIX + LINK);
        bare.fails(WebsitePreviews.PREFIX + LINK);
        assertEquals(1, bare.sent.size());

        Client offline = new Client(request -> null);
        offline.fails(WebsitePreviews.PREFIX + LINK);
        offline.fails(WebsitePreviews.PREFIX + LINK);
        assertEquals(2, offline.sent.size());
    }

    @Test
    public void remembersPagesThatArentHtml() {
        Client sync = new Client(request -> answer(request, 200, "application/pdf", ""));
        sync.fails(WebsitePreviews.PREFIX + LINK);
        sync.fails(WebsitePreviews.PREFIX + LINK);
        assertEquals(1, sync.sent.size());
    }

    @Test
    public void triesALostLookupAgainWhateverItHolds() {
        // On Android a lost connection's exception holds a platform one, such as GaiException, a RuntimeException.
        IOException lost = (IOException) new UnknownHostException("example.org")
                .initCause(new RuntimeException("android_getaddrinfo failed"));
        assertFalse(WebsitePreviews.worthRemembering(new IOException("Preview failed: " + LINK, lost)));
    }

    @Test
    public void remembersAnImageTheSiteRefuses() throws IOException {
        Client sync = new Client(request -> request.url().toString().equals(LINK)
                ? answer(request, 200, "text/html", "<meta property=og:image content=/card.png>")
                : answer(request, 404, "text/plain", ""));
        assertEquals(404, sync.get(WebsitePreviews.PREFIX + LINK));
        sync.fails(WebsitePreviews.PREFIX + LINK);
        assertEquals(2, sync.sent.size());
    }

    @Test
    public void asksNothingOfSyncsServers() {
        for (String image : new String[] {ImageServer.PREFIX + "https://example.org/x.png", "https://ap.syncforreddit.com/x.png",
            "https://AP%2Esyncforreddit.com/x.png", "//syncforreddit.com./x.png"}) {
            Client sync = new Client(site("<meta property=og:image content=\"" + image + "\">"));
            assertTrue(image, WebsitePreviews.worthRemembering(sync.fails(WebsitePreviews.PREFIX + LINK)));
            assertEquals(image, 1, sync.sent.size());
            assertEquals(LINK, sync.sent.get(0).url().toString());
        }
        Client sync = new Client(site("<meta property=og:image content=/card.png>"));
        for (String page : new String[] {"https://syncforreddit.com/", "https://ap%2Esyncforreddit.com/x"}) {
            assertTrue(page, WebsitePreviews.worthRemembering(sync.fails(WebsitePreviews.PREFIX + page)));
        }
        assertTrue(sync.sent.toString(), sync.sent.isEmpty());
    }

    @Test
    public void leavesOtherImagesAlone() throws IOException {
        Client sync = new Client(site("<meta property=og:image content=/card.png>"));
        assertEquals(200, sync.get("https://i.redd.it/x.png"));
        assertEquals(1, sync.sent.size());
        // Sent as Sync built it: the same URL and Sync's own User-Agent.
        assertEquals("https://i.redd.it/x.png", sync.sent.get(0).url().toString());
        assertEquals("Sync for Reddit", sync.sent.get(0).header("User-Agent"));
    }

    @Test
    public void failsImageServerLinksItDoesNotAnswer() {
        Client sync = new Client(site("<meta property=og:image content=/card.png>"));
        for (String link : new String[] {"imgur-album-AbC1234", "https://tenor.com/view/cat-gif-1", "gfycat-x",
            "https://media.tenor.com/cat.gif", "https://thumbs.gfycat.com/x.jpg", "https://GFYCAT.com/a",
            "https://user:pass@example.org/", "https://[bad]/",
            "https://example.org:99999/", "http://example.org/", "http://example.org/tenor.com"}) {
            IOException failure = sync.fails(WebsitePreviews.PREFIX + link);
            // Failing again costs nothing: not remembered.
            assertFalse(link, WebsitePreviews.worthRemembering(failure));
        }
        assertTrue(sync.sent.toString(), sync.sent.isEmpty());
    }

    /** What the interceptor makes of a server's redirect. */
    private static Response redirected(Request.Builder request, String location) throws IOException {
        Request sent = request.url(LINK).build();
        Response answer = answer(sent, 302, null, "").newBuilder().header("Location", location).build();
        return WebsitePreviews.Redirects.ON.intercept((Interceptor.Chain) Proxy.newProxyInstance(
                WebsitePreviewsTest.class.getClassLoader(), new Class<?>[] {Interceptor.Chain.class},
                (chain, method, arguments) -> method.getName().equals("request") ? sent : answer));
    }

    @Test
    public void followsAPreviewOnlyToHttpsAndNeverToSyncsServers() throws IOException {
        for (String location : new String[] {"http://example.org/", "https://ap.syncforreddit.com/x"}) {
            Request.Builder preview = new Request.Builder().tag(WebsitePreviews.Redirects.class, WebsitePreviews.Redirects.ON);
            assertTrue(WebsitePreviews.worthRemembering(assertThrows(IOException.class, () -> redirected(preview, location))));
            assertEquals(302, redirected(preview, "/elsewhere").code());
            // Sync's other images go where they went.
            assertEquals(302, redirected(new Request.Builder(), location).code());
        }
    }
}
