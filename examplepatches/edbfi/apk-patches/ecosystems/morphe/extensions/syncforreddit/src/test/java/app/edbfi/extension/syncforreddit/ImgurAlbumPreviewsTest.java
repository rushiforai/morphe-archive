// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.runtime.net.http.Http;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONException;
import org.junit.Test;

public class ImgurAlbumPreviewsTest {
    private static final String ALBUM = ImageServer.PREFIX + "imgur-album-";
    private static final String COVER = "{\"data\":{\"cover\":\"CoVeR12\"}}";

    /** The app's image client with album previews, its own interceptor first, then the network answering {@code code}. */
    private static final class Client {
        final List<Request> sent = new ArrayList<>();
        final List<String> asked = new ArrayList<>();
        final OkHttpClient client;

        Client(Imgur.Api imgur, int code) {
            Interceptor reddit = chain -> chain.proceed(chain.request().newBuilder().header("User-Agent", "Sync for Reddit").build());
            Interceptor network = chain -> {
                sent.add(chain.request());
                return new Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("")
                        .body(ResponseBody.create(new byte[0], null)).build();
            };
            Imgur.Api recorded = (method, path, body, contentType) -> {
                asked.add(path);
                return imgur.send(method, path, body, contentType);
            };
            client = new OkHttpClient.Builder().addInterceptor(reddit).addInterceptor(new ImgurAlbumPreviews(recorded))
                    .addInterceptor(network).build();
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
                // OkHttp's call fails as Glide sees it.
                return expected;
            }
            fail("Expected a failure for " + url);
            return null;
        }
    }

    private static Imgur.Api answering(int status, String body) {
        return (method, path, requestBody, contentType) ->
                new Http.Reply(status, body.getBytes(StandardCharsets.UTF_8), new HashMap<>());
    }

    private static Imgur.Api offline() {
        return (method, path, requestBody, contentType) -> {
            throw new IOException("offline");
        };
    }

    @Test
    public void loadsAnAlbumPreviewFromImgur() throws IOException {
        Client sync = new Client(answering(200, COVER), 200);
        assertEquals(200, sync.get(ALBUM + "SrvAlb1"));
        assertEquals(1, sync.asked.size());
        assertEquals(1, sync.sent.size());
        assertEquals("https://i.imgur.com/CoVeR12m.jpg", sync.sent.get(0).url().toString());
        assertEquals(Http.systemUserAgent(), sync.sent.get(0).header("User-Agent"));
    }

    @Test
    public void leavesOtherPreviewsAlone() throws IOException {
        Client sync = new Client(answering(200, COVER), 200);
        String[] urls = {ImageServer.PREFIX + "https://tenor.com/view/x-gif-1", ImageServer.PREFIX + "gfycat-x",
            "https://i.redd.it/x.png"};
        for (String url : urls) {
            assertEquals(200, sync.get(url));
        }
        assertTrue(sync.asked.isEmpty());
        for (int i = 0; i < urls.length; i++) {
            // Sent as the app built it: the same URL and the app's own User-Agent.
            assertEquals(urls[i], sync.sent.get(i).url().toString());
            assertEquals("Sync for Reddit", sync.sent.get(i).header("User-Agent"));
        }
    }

    @Test
    public void turnsEveryImgurFailureIntoAnIoException() {
        // A malformed answer would throw JSONException, a bad ID IllegalArgumentException, a missing album
        // IllegalStateException: any of them escaping the interceptor would crash the app.
        assertTrue(new Client(answering(200, "not json"), 200).fails(ALBUM + "SrvAlb3").getCause() instanceof JSONException);
        assertTrue(new Client(answering(200, "{}"), 200).fails(ALBUM + "../x").getCause() instanceof IllegalArgumentException);
        assertTrue(new Client(answering(404, ""), 200).fails(ALBUM + "SrvAlb4").getCause() instanceof IllegalStateException);
    }

    @Test
    public void remembersImgursAnswers() {
        Client sync = new Client(answering(404, ""), 200);
        sync.fails(ALBUM + "SrvAlb6");
        // Neither an album nor an image: asked once each, then not again.
        assertEquals(List.of("album/SrvAlb6", "image/SrvAlb6"), sync.asked);
        sync.fails(ALBUM + "SrvAlb6");
        assertEquals(2, sync.asked.size());
        assertTrue(sync.sent.isEmpty());
    }

    @Test
    public void remembersAnImageImgurRefuses() throws IOException {
        Client sync = new Client(answering(200, COVER), 404);
        assertEquals(404, sync.get(ALBUM + "SrvAlb2"));
        sync.fails(ALBUM + "SrvAlb2");
        assertEquals(1, sync.asked.size());
        assertEquals(1, sync.sent.size());
    }

    @Test
    public void triesALostConnectionAgain() {
        Client sync = new Client(offline(), 200);
        sync.fails(ALBUM + "SrvAlb7");
        sync.fails(ALBUM + "SrvAlb7");
        assertEquals(2, sync.asked.size());
    }
}
