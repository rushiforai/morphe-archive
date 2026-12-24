// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.tenor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.tenor.api.TenorThumbnails;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.Test;

public final class TenorImagesTest {
    private static final String VIEW = "https://tenor.com/view/cat-gif-1";
    private static final String STILL = "https://media.tenor.com/AbCdAAAAN/cat.png";

    /** Sync's image client as the patch builds it, its own interceptor first, then the network answering {@code code}. */
    private static final class Client {
        final List<Request> sent = new ArrayList<>();
        final List<String> asked = new ArrayList<>();
        final OkHttpClient client;

        Client(Http.Transport tenor, int code) {
            Interceptor reddit = chain -> chain.proceed(chain.request().newBuilder().header("User-Agent", "Sync for Reddit").build());
            Interceptor network = chain -> {
                sent.add(chain.request());
                return new Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("")
                        .body(ResponseBody.create(new byte[0], null)).build();
            };
            Http.Transport recorded = (method, url, headers, body, followRedirects, timeoutMs, maxBytes) -> {
                asked.add(method + " " + url);
                // No header Sync sends Reddit, and never the page behind a share link.
                assertEquals(Collections.singletonMap("User-Agent", Http.systemUserAgent()), headers);
                assertFalse(followRedirects);
                assertEquals(4_000, timeoutMs);
                return tenor.send(method, url, headers, body, followRedirects, timeoutMs, maxBytes);
            };
            client = new OkHttpClient.Builder().addInterceptor(reddit).addInterceptor(new TenorImages(recorded))
                    .addInterceptor(network).build();
        }

        int get(String url) throws IOException {
            try (Response response = client.newCall(new Request.Builder().url(url).build()).execute()) {
                return response.code();
            }
        }

        void fails(String url) {
            try {
                get(url);
                fail("Expected a failure for " + url);
            } catch (IOException expected) {
                // OkHttp's call fails as Glide sees it.
            }
        }
    }

    private static Http.Transport oembed(String thumbnail) {
        return (method, url, headers, body, followRedirects, timeoutMs, maxBytes) -> new Http.Reply(200,
                ("{\"thumbnail_url\":\"" + thumbnail + "\"}").getBytes(StandardCharsets.UTF_8), Collections.emptyMap());
    }

    @Test
    public void loadsATenorPreviewFromTenor() throws IOException {
        Client sync = new Client(oembed(STILL), 200);
        assertEquals(200, sync.get(TenorImages.PREFIX + VIEW));
        assertEquals(1, sync.asked.size());
        assertTrue(sync.asked.get(0).startsWith("GET " + TenorThumbnails.OEMBED));
        assertEquals(1, sync.sent.size());
        assertEquals(STILL, sync.sent.get(0).url().toString());
        assertEquals(Http.systemUserAgent(), sync.sent.get(0).header("User-Agent"));
    }

    @Test
    public void leavesOtherImagesAlone() throws IOException {
        Client sync = new Client(oembed(STILL), 200);
        String[] urls = {"https://i.redd.it/x.png", TenorImages.PREFIX + "imgur-album-AbC1234",
                TenorImages.PREFIX + "https://example.org/?u=tenor.com"};
        for (String url : urls) {
            assertEquals(200, sync.get(url));
        }
        assertTrue(sync.asked.isEmpty());
        assertEquals(3, sync.sent.size());
        for (int i = 0; i < urls.length; i++) {
            // Sent as Sync built it: the same URL and Sync's own User-Agent.
            assertEquals(urls[i], sync.sent.get(i).url().toString());
            assertEquals("Sync for Reddit", sync.sent.get(i).header("User-Agent"));
        }
    }

    @Test
    public void failsATenorLinkWithoutAPreviewLocally() {
        Client sync = new Client(oembed(STILL), 200);
        sync.fails(TenorImages.PREFIX + "https://tenor.com/search/cat-gifs");
        sync.fails(TenorImages.PREFIX + "https://help.tenor.com/hc/en-us");
        assertTrue(sync.asked.isEmpty());
        assertTrue(sync.sent.isEmpty());
    }

    @Test
    public void remembersTenorsAnswers() {
        Client sync = new Client(oembed("https://evil.example/x.png"), 200);
        sync.fails(TenorImages.PREFIX + VIEW);
        sync.fails(TenorImages.PREFIX + VIEW);
        assertEquals(1, sync.asked.size());
        assertTrue(sync.sent.isEmpty());
    }

    @Test
    public void remembersAnImageTenorRefuses() throws IOException {
        Client sync = new Client(oembed(STILL), 404);
        assertEquals(404, sync.get(TenorImages.PREFIX + VIEW));
        sync.fails(TenorImages.PREFIX + VIEW);
        assertEquals(1, sync.asked.size());
        assertEquals(1, sync.sent.size());
    }

    @Test
    public void triesALostConnectionAgain() {
        Client sync = new Client((method, url, headers, body, followRedirects, timeoutMs, maxBytes) -> {
            throw new IOException("offline");
        }, 200);
        sync.fails(TenorImages.PREFIX + VIEW);
        sync.fails(TenorImages.PREFIX + VIEW);
        assertEquals(2, sync.asked.size());
    }

    @Test
    public void asksOnlyTenor() throws IOException {
        try {
            TenorImages.ask(oembed(STILL), "GET", "https://example.org/oembed");
            fail("Asked a host other than Tenor");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("example.org"));
        }
    }
}
