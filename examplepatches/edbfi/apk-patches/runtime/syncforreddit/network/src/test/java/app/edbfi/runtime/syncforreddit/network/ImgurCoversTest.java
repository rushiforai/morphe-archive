// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.syncforreddit.imageserver.ImageServer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public final class ImgurCoversTest {
    private static final String ALBUM = ImageServer.PREFIX + "imgur-album-";
    private static final String COVER = "{\"data\":{\"cover\":\"CoVeR12\"}}";
    private static final String API = "https://api.imgur.com/3/";

    /** Sync's image client with covers, its own interceptor first, then a network where Imgur's API and images answer. */
    private static final class Sync {
        final List<Request> asked = new ArrayList<>();
        final List<Request> sent = new ArrayList<>();
        final OkHttpClient client;

        /** An API status below 0 is no answer at all. */
        Sync(int apiStatus, String apiBody, int imageStatus) {
            Interceptor reddit = chain -> chain.proceed(chain.request().newBuilder().header("User-Agent", "Sync for Reddit").build());
            OkHttpClient.Builder builder = new OkHttpClient.Builder().addInterceptor(reddit);
            ImgurCovers.addTo(builder, "FixtureOnly");
            client = builder.addInterceptor(chain -> {
                Request request = chain.request();
                boolean api = request.url().toString().startsWith(API);
                (api ? asked : sent).add(request);
                // Only Imgur's API gives up early: the image keeps the client's time.
                assertEquals(api ? 4_000 : 10_000, chain.readTimeoutMillis());
                if (api && apiStatus < 0) throw new IOException("offline");
                return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(api ? apiStatus : imageStatus)
                        .message("").body(ResponseBody.create(api ? apiBody : "image", null)).build();
            }).build();
        }

        List<String> paths() {
            List<String> paths = new ArrayList<>();
            for (Request request : asked) paths.add(request.url().toString().substring(API.length()));
            return paths;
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

    @Test
    public void loadsAnAlbumPreviewFromImgur() throws IOException {
        // Also a cover Sync saved with a post from an earlier Reseam bundle.
        for (String url : new String[] {ALBUM + "SrvAlb1", "https://imgur.com/a/SrvAlb1"}) {
            Sync sync = new Sync(200, COVER, 200);
            assertEquals(200, sync.get(url));
            assertEquals(List.of("album/SrvAlb1"), sync.paths());
            assertEquals("Client-ID FixtureOnly", sync.asked.get(0).header("Authorization"));
            assertEquals(1, sync.sent.size());
            assertEquals("https://i.imgur.com/CoVeR12m.jpg", sync.sent.get(0).url().toString());
            assertNull(sync.sent.get(0).header("Authorization"));
            assertEquals(Http.systemUserAgent(), sync.asked.get(0).header("User-Agent"));
            assertEquals(Http.systemUserAgent(), sync.sent.get(0).header("User-Agent"));
        }
    }

    @Test
    public void leavesOtherImagesAlone() throws IOException {
        Sync sync = new Sync(200, COVER, 200);
        String[] urls = {ImageServer.PREFIX + "https://tenor.com/view/x-gif-1", ImageServer.PREFIX + "gfycat-x",
            "https://i.redd.it/x.png", "https://i.imgur.com/AbC1234.jpg"};
        for (String url : urls) assertEquals(200, sync.get(url));
        assertTrue(sync.asked.isEmpty());
        for (int i = 0; i < urls.length; i++) {
            assertEquals(urls[i], sync.sent.get(i).url().toString());
            assertEquals("Sync for Reddit", sync.sent.get(i).header("User-Agent"));
        }
    }

    @Test
    public void turnsEveryImgurFailureIntoAnIoException() {
        // A malformed answer would throw JSONException, a bad ID IllegalArgumentException, a missing album or too large an
        // answer IllegalStateException: any of them escaping the interceptor would crash Sync.
        assertTrue(new Sync(200, "not json", 200).fails(ALBUM + "SrvAlb3").getCause() instanceof JSONException);
        assertTrue(new Sync(200, "{}", 200).fails(ALBUM + "../x").getCause() instanceof IllegalArgumentException);
        assertTrue(new Sync(404, "", 200).fails(ALBUM + "SrvAlb4").getCause() instanceof IllegalStateException);
        assertTrue(new Sync(200, "x".repeat(3 * 1024 * 1024), 200).fails(ALBUM + "SrvAlb5").getCause() instanceof IllegalStateException);
    }

    @Test
    public void remembersImgursAnswers() {
        for (int status : new int[] {404, 429, 503}) {
            Sync sync = new Sync(status, "{}", 200);
            sync.fails(ALBUM + "SrvAlb6");
            int asked = sync.asked.size();
            sync.fails(ALBUM + "SrvAlb6");
            assertEquals(asked, sync.asked.size());
            assertTrue(sync.sent.isEmpty());
        }
    }

    @Test
    public void remembersAnImageImgurRefuses() throws IOException {
        Sync sync = new Sync(200, COVER, 404);
        assertEquals(404, sync.get(ALBUM + "SrvAlb2"));
        sync.fails(ALBUM + "SrvAlb2");
        assertEquals(1, sync.asked.size());
        assertEquals(1, sync.sent.size());
    }

    @Test
    public void triesALostConnectionAgain() {
        Sync sync = new Sync(-1, "", 200);
        sync.fails(ALBUM + "SrvAlb7");
        sync.fails(ALBUM + "SrvAlb7");
        assertEquals(2, sync.asked.size());
    }

    private static JSONObject post(String url, String thumbnail) throws JSONException {
        return new JSONObject().put("url", url).put("thumbnail", thumbnail);
    }

    @Test
    public void givesAnAlbumPostWithoutAThumbnailItsCover() throws JSONException {
        assertEquals(ALBUM + "AbCd123", ImgurCovers.postThumbnail(post("https://imgur.com/gallery/album-title-AbCd123", "")));
        assertEquals(ALBUM + "AbCd123", ImgurCovers.postThumbnail(post("https://m.imgur.com/t/cats/AbCd123#0", "default")));
        // Not an album link, not Imgur's page, a title without an ID, or a post with its own thumbnail or a warning.
        assertNull(ImgurCovers.postThumbnail(post("https://imgur.com/AbCd123", "")));
        assertNull(ImgurCovers.postThumbnail(post("https://imgur.com.invalid/a/AbCd123", "")));
        assertNull(ImgurCovers.postThumbnail(post("https://imgur.com/a/x-mobile", "")));
        assertNull(ImgurCovers.postThumbnail(post("https://imgur.com/a/AbCd123`", "")));
        assertNull(ImgurCovers.postThumbnail(post("https://imgur.com/a/AbCd123", "https://b.thumbs.redditmedia.com/x.jpg")));
        assertNull(ImgurCovers.postThumbnail(post("https://imgur.com/a/AbCd123", "nsfw")));
        assertNull(ImgurCovers.postThumbnail(post("https://imgur.com/a/AbCd123", "").put("over_18", true)));
        assertNull(ImgurCovers.postThumbnail(post("https://imgur.com/a/AbCd123", "").put("spoiler", true)));
        assertNull(ImgurCovers.postThumbnail(null));
    }
}
