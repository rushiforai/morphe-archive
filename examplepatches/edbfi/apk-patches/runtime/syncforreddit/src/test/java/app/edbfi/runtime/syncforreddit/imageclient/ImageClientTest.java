// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.imageclient;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.runtime.syncforreddit.imageserver.ImageServer;
import app.edbfi.runtime.syncforreddit.tenor.TenorImages;
import app.edbfi.runtime.syncforreddit.websitepreviews.WebsitePreviews;
import app.edbfi.runtime.syncforreddit.websitepreviews.WebsitePreviewsTest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.Test;

/**
 * Sync's image client as the image client hook builds it: Sync's own interceptor, the parts patches add,
 * then {@link ImageServer}, then the network. Checks routing, not the parts' order: Tenor's links and websites' never
 * overlap. Each image server link reaches its handler, and the rest fail with nothing sent.
 */
public final class ImageClientTest {
    private static final String PREFIX = ImageServer.PREFIX;
    private static final String STILL = "https://media.tenor.com/AbCdAAAAN/cat.png";
    private static final String PAGE = "https://example.org/story";

    private final List<String> tenorAsked = new ArrayList<>();
    private final List<String> sent = new ArrayList<>();

    private OkHttpClient client(boolean tenor, boolean websites) {
        Interceptor reddit = chain -> chain.proceed(chain.request().newBuilder().header("User-Agent", "Sync for Reddit").build());
        OkHttpClient.Builder builder = new OkHttpClient.Builder().addInterceptor(reddit);
        if (tenor) {
            // As TenorImages.addTo adds it, with a Tenor that answers here.
            builder.addInterceptor(new TenorImages((method, url, headers, body, followRedirects, timeoutMs, maxBytes) -> {
                tenorAsked.add(url);
                return new Http.Reply(200,
                        ("{\"thumbnail_url\":\"" + STILL + "\"}").getBytes(StandardCharsets.UTF_8), Collections.emptyMap());
            }));
        }
        WebsitePreviews.on(WebsitePreviewsTest.settings(websites), "previews");
        if (websites) WebsitePreviews.addTo(builder);
        ImageServer.addTo(builder);
        return builder.addInterceptor(chain -> {
            Request request = chain.request();
            sent.add(request.url().toString());
            boolean page = request.url().toString().equals(PAGE);
            String type = page ? "text/html" : "image/png";
            return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("")
                    .header("Content-Type", type)
                    .body(ResponseBody.create(page ? "<meta property=og:image content=/card.png>" : "image", MediaType.get(type)))
                    .build();
        }).build();
    }

    private static void get(OkHttpClient client, String url) throws IOException {
        try (Response response = client.newCall(new Request.Builder().url(url).build()).execute()) {
            assertEquals(200, response.code());
        }
    }

    @Test
    public void sendsATenorLinkToTenor() throws IOException {
        get(client(true, true), PREFIX + "https://tenor.com/view/cat-gif-1");
        assertEquals(1, tenorAsked.size());
        assertEquals(Collections.singletonList(STILL), sent);
    }

    @Test
    public void sendsAWebsiteLinkToItsPage() throws IOException {
        get(client(true, true), PREFIX + PAGE);
        assertTrue(tenorAsked.isEmpty());
        assertEquals(List.of(PAGE, "https://example.org/card.png"), sent);
    }

    @Test
    public void failsLinksNothingAnswers() {
        String[] links = {
            // Fix Imgur's part answers it; without that patch, nothing does.
            "imgur-album-AbC1234",
            "https://gfycat.com/SomeName",
            "https://user:pass@example.org/",
            "https://[bad]/",
            "http://example.org/tenor.com",
            "http://example.org/",
        };
        OkHttpClient client = client(true, true);
        for (String link : links) {
            fails(client, PREFIX + link);
        }
        assertTrue(tenorAsked.isEmpty());
        assertTrue(sent.toString(), sent.isEmpty());
    }

    @Test
    public void neverReadsATenorPageAsAWebsite() {
        // Without Fix Tenor previews, a Tenor link fails as Sync's image server would.
        fails(client(false, true), PREFIX + "https://tenor.com/view/cat-gif-1");
        assertTrue(sent.isEmpty());
    }

    @Test
    public void failsWebsitesWithoutUltra() {
        fails(client(true, false), PREFIX + PAGE);
        assertTrue(tenorAsked.isEmpty());
        assertTrue(sent.isEmpty());
    }

    @Test
    public void leavesOtherImagesAlone() throws IOException {
        get(client(true, true), "https://i.redd.it/x.png");
        assertEquals(Collections.singletonList("https://i.redd.it/x.png"), sent);
    }

    private static void fails(OkHttpClient client, String url) {
        try {
            get(client, url);
        } catch (IOException expected) {
            return;
        }
        fail("Expected a failure for " + url);
    }
}
