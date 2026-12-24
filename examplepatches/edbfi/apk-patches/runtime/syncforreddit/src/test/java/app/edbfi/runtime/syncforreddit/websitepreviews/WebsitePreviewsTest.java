// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.websitepreviews;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.web.previews.Refused;
import app.edbfi.runtime.syncforreddit.imageserver.ImageServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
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

    @Test
    public void setsTlsUpOnce() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        WebsitePreviews.addTo(builder);
        // A builder without a socket factory makes one for each client.
        assertSame(builder.build().sslSocketFactory(), builder.build().sslSocketFactory());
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
        }
        assertEquals("text/html,application/xhtml+xml", sync.sent.get(0).header("Accept"));
    }

    @Test
    public void readsTwitterImages() throws IOException {
        Client sync = new Client(site("<head><meta name=\"twitter:image\" content=\"https://cdn.example.org/t.jpg\"></head>"));
        assertEquals(200, sync.get(WebsitePreviews.PREFIX + LINK));
        assertEquals("https://cdn.example.org/t.jpg", sync.sent.get(1).url().toString());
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
    public void remembersALinkOkHttpRefuses() {
        Client sync = new Client(request -> null);
        assertTrue(WebsitePreviews.worthRemembering(sync.fails(WebsitePreviews.PREFIX + "https://example.org:99999/")));
        assertEquals(0, sync.sent.size());
    }

    @Test
    public void refusesHostsPreviewsMustNotReachWithoutARequest() {
        Client sync = new Client(site("<meta property=og:image content=https://127.0.0.1/a.png>"));
        for (String link : new String[] {"https://127.0.0.1/", "https://192.168.1.1/", "https://[::1]/", "https://nas.local/",
            "https://router/", "https://ap.syncforreddit.com/x"}) {
            assertTrue(link, WebsitePreviews.worthRemembering(sync.fails(WebsitePreviews.PREFIX + link)));
        }
        assertTrue(sync.sent.isEmpty());
        // A page that names such an image: the page is asked, the image never.
        sync.fails(WebsitePreviews.PREFIX + LINK);
        assertEquals(1, sync.sent.size());
    }

    @Test
    public void remembersAPageThatNamesSyncsImageServer() {
        // Refused as Sync's host before the image reaches the image client's last part: remembered, never sent.
        Client sync = new Client(site("<meta property=og:image content=\"" + ImageServer.PREFIX + "https://example.org/x.png\">"));
        assertTrue(WebsitePreviews.worthRemembering(sync.fails(WebsitePreviews.PREFIX + LINK)));
        sync.fails(WebsitePreviews.PREFIX + LINK);
        assertEquals(1, sync.sent.size());
        assertEquals(LINK, sync.sent.get(0).url().toString());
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
            "https://gfycat.com/SomeName", "https://user:pass@example.org/", "https://[bad]/", "http://example.org/",
            "http://example.org/tenor.com"}) {
            IOException failure = sync.fails(WebsitePreviews.PREFIX + link);
            // Failing again costs nothing: not remembered.
            assertFalse(link, WebsitePreviews.worthRemembering(failure));
        }
        assertTrue(sync.sent.toString(), sync.sent.isEmpty());
    }

    @Test
    public void leavesGfycatToItsOwnPreviews() {
        assertFalse(WebsitePreviews.isWebsite("https://gfycat.com/SomeName"));
        assertFalse(WebsitePreviews.isWebsite("https://thumbs.gfycat.com/SomeName.jpg"));
        assertTrue(WebsitePreviews.isWebsite("https://example.org/gfycat.com"));
    }

    @Test
    public void refusesPrivateAddressesOnlyWhileLoadingAWebsitePreview() throws IOException {
        List<InetAddress> lan = Collections.singletonList(InetAddress.getByName("192.168.1.50"));
        WebsitePreviews.PreviewDns dns = new WebsitePreviews.PreviewDns(host -> lan);
        // Other images, such as a self-hosted Imgur proxy, resolve as before.
        assertEquals(lan, dns.lookup("nas.example.org"));
        WebsitePreviews.PREVIEWING.set(Boolean.TRUE);
        try {
            dns.lookup("nas.example.org");
            fail("Expected a private address to be refused");
        } catch (WebsitePreviews.RefusedHost expected) {
            assertTrue(WebsitePreviews.worthRemembering(expected));
        } finally {
            WebsitePreviews.PREVIEWING.remove();
        }
    }

    @Test
    public void refusesNamesPreviewsMustNotReachBeforeLookingThemUp() throws IOException {
        List<String> asked = new ArrayList<>();
        WebsitePreviews.PreviewDns dns = new WebsitePreviews.PreviewDns(host -> {
            asked.add(host);
            return Collections.singletonList(InetAddress.getByName("8.8.8.8"));
        });
        WebsitePreviews.PREVIEWING.set(Boolean.TRUE);
        try {
            dns.lookup("nas.local");
            fail("Expected a .local name to be refused");
        } catch (WebsitePreviews.RefusedHost expected) {
            assertTrue(WebsitePreviews.worthRemembering(expected));
        } finally {
            WebsitePreviews.PREVIEWING.remove();
        }
        assertTrue(asked.isEmpty());
    }

    @Test
    public void passesALostLookupOn() {
        WebsitePreviews.PreviewDns dns = new WebsitePreviews.PreviewDns(host -> {
            throw new UnknownHostException(host);
        });
        WebsitePreviews.PREVIEWING.set(Boolean.TRUE);
        try {
            dns.lookup("example.org");
            fail("Expected the lookup to fail");
        } catch (UnknownHostException expected) {
            assertFalse(WebsitePreviews.worthRemembering(expected));
        } finally {
            WebsitePreviews.PREVIEWING.remove();
        }
        assertTrue(WebsitePreviews.worthRemembering(new Refused("x")));
    }
}
