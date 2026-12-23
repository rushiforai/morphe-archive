// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import app.edbfi.behaviour.imgur.api.ImgurCache;
import app.edbfi.runtime.net.http.Http;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

public class ImgurAnswerTest {
    private static final String ALBUM = "https://images.syncforreddit.com/a/0123456789abcdef0123456789abcdef/";
    private static final String IMAGE = "https://images.syncforreddit.com/image/0123456789abcdef0123456789abcdef/";
    private static final String UPLOAD = "https://imgur-apiv3.p.rapidapi.com/3/image";
    private static final String UPLOAD_SWITCH =
            "https://raw.githubusercontent.com/laurencedawson/reddit-sync-development/master/api/upload.json";
    private static final String IMAGE_JSON =
            "{\"data\":{\"id\":\"AbC1234\",\"link\":\"https://i.imgur.com/AbC1234.png\",\"mp4\":\"\","
                    + "\"width\":640,\"height\":480,\"title\":null},\"success\":true,\"status\":200}";

    /** Imgur's API with fixed answers per path; records what was asked. */
    private static final class FakeApi implements ImgurAnswer.Api {
        final Map<String, Http.Reply> replies = new HashMap<>();
        final List<String> asked = new ArrayList<>();
        byte[] body;
        String contentType;

        FakeApi answer(String path, int status, String body) {
            replies.put(path, new Http.Reply(status, body.getBytes(StandardCharsets.UTF_8),
                    new TreeMap<>(String.CASE_INSENSITIVE_ORDER)));
            return this;
        }

        /** An answer with these header fields, each name's values in order, as {@link Http#send} keeps them. */
        FakeApi answer(String path, int status, String body, Map<String, List<String>> fields) {
            Map<String, String> first = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            Map<String, List<String>> all = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            all.putAll(fields);
            all.forEach((name, values) -> first.put(name, values.get(0)));
            replies.put(path, new Http.Reply(status, body.getBytes(StandardCharsets.UTF_8), first, all));
            return this;
        }

        @Override
        public Http.Reply send(String method, String path, byte[] body, String contentType) {
            asked.add(method + " " + path);
            this.body = body;
            this.contentType = contentType;
            Http.Reply reply = replies.get(path);
            if (reply != null) return reply;
            return new Http.Reply(404, new byte[0], new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
        }
    }

    @Test
    public void ownsOnlyTheAppsImgurRequests() {
        assertTrue(ImgurAnswer.handles(ALBUM + "AbC1234"));
        assertTrue(ImgurAnswer.handles(IMAGE + "AbC1234"));
        assertTrue(ImgurAnswer.handles(UPLOAD));
        assertTrue(ImgurAnswer.handles(UPLOAD_SWITCH));
        assertFalse(ImgurAnswer.handles(UPLOAD_SWITCH + "?x"));
        assertFalse(ImgurAnswer.handles("https://i.imgur.com/AbC1234.png"));
        assertFalse(ImgurAnswer.handles("https://api.imgur.com/3/image"));
        assertFalse(ImgurAnswer.handles("https://ap.syncforreddit.com/image?url=imgur-album-x"));
        assertFalse(ImgurAnswer.handles(null));
    }

    @Test
    public void readsTheIdFromTheMirrorUrlKeepingItsCase() {
        assertEquals("AbC1234", ImgurAnswer.mirrorId(ALBUM + "AbC1234"));
        assertEquals("xIolo", ImgurAnswer.mirrorId(IMAGE + "xIolo"));
        assertNull(ImgurAnswer.mirrorId(ALBUM));
        assertNull(ImgurAnswer.mirrorId(ALBUM + "a b"));
        assertNull(ImgurAnswer.mirrorId(UPLOAD));
    }

    @Test
    public void loadsAnAlbumFromTheApi() throws Exception {
        FakeApi api = new FakeApi().answer("album/AbC1234", 200, "{\"data\":{\"images\":[]}}");
        Http.Reply reply = ImgurAnswer.reply(ALBUM + "AbC1234", null, null, api);
        assertEquals(200, reply.status);
        assertArrayEquals(api.replies.get("album/AbC1234").body, reply.body);
        assertEquals(ImgurCache.DEFAULT, reply.header("cache-control"));
        assertEquals(Arrays.asList("GET album/AbC1234"), api.asked);
    }

    @Test
    public void answersAnImageLinkedAsAnAlbumAsAnAlbumOfOne() throws Exception {
        FakeApi api = new FakeApi().answer("album/AbC1234", 404, "{\"data\":{\"error\":\"album not found\"}}")
                .answer("image/AbC1234", 200, IMAGE_JSON);
        Http.Reply reply = ImgurAnswer.reply(ALBUM + "AbC1234", null, null, api);
        assertEquals(200, reply.status);
        assertEquals(Arrays.asList("GET album/AbC1234", "GET image/AbC1234"), api.asked);
        // What the app's album parser reads.
        JSONArray images = new JSONObject(new String(reply.body, StandardCharsets.UTF_8)).getJSONObject("data")
                .getJSONArray("images");
        assertEquals(1, images.length());
        assertEquals("https://i.imgur.com/AbC1234.png", images.getJSONObject(0).getString("link"));
        assertEquals(640, images.getJSONObject(0).getInt("width"));
        assertEquals(480, images.getJSONObject(0).getInt("height"));
        assertEquals("application/json", reply.header("content-type"));
        assertEquals(ImgurCache.DEFAULT, reply.header("cache-control"));
    }

    @Test
    public void combinesRepeatedCachePoliciesIntoTheOneTheAppReads() throws Exception {
        Map<String, List<String>> fields = new HashMap<>();
        fields.put("Cache-Control", Arrays.asList("public", "max-age=60"));
        FakeApi api = new FakeApi().answer("album/AbC1234", 200, "{\"data\":{\"images\":[]}}", fields);
        assertEquals("public, max-age=60", ImgurAnswer.reply(ALBUM + "AbC1234", null, null, api).header("Cache-Control"));
    }

    @Test
    public void keepsAnImagesCacheRestrictionsInItsAlbumOfOne() throws Exception {
        Map<String, List<String>> fields = new HashMap<>();
        fields.put("cache-control", Arrays.asList("max-age=3600", "No-Cache"));
        fields.put("Date", Arrays.asList("Mon, 21 Dec 2026 18:00:00 GMT"));
        fields.put("Expires", Arrays.asList("Thu, 01 Jan 1970 00:00:00 GMT"));
        FakeApi api = new FakeApi().answer("album/AbC1234", 404, "{}").answer("image/AbC1234", 200, IMAGE_JSON, fields);
        Http.Reply reply = ImgurAnswer.reply(ALBUM + "AbC1234", null, null, api);
        assertEquals("no-cache", reply.header("Cache-Control"));
        assertEquals("Mon, 21 Dec 2026 18:00:00 GMT", reply.header("Date"));
        assertEquals("Thu, 01 Jan 1970 00:00:00 GMT", reply.header("Expires"));
        assertEquals("application/json", reply.header("Content-Type"));
    }

    @Test
    public void keepsTheAlbumsCachePolicyWhenNeitherExists() throws Exception {
        Map<String, List<String>> fields = new HashMap<>();
        fields.put("Cache-Control", Arrays.asList("public", "max-age=60"));
        FakeApi api = new FakeApi().answer("album/AbC1234", 404, "{}", fields).answer("image/AbC1234", 404, "{}");
        Http.Reply reply = ImgurAnswer.reply(ALBUM + "AbC1234", null, null, api);
        assertEquals(404, reply.status);
        assertEquals("public, max-age=60", reply.header("Cache-Control"));
    }

    @Test
    public void keepsTheAlbumsAnswerWhenNeitherExists() throws Exception {
        FakeApi api = new FakeApi().answer("album/AbC1234", 404, "{\"data\":{\"error\":\"album not found\"}}");
        Http.Reply reply = ImgurAnswer.reply(ALBUM + "AbC1234", null, null, api);
        assertSame(api.replies.get("album/AbC1234"), reply);
        assertNull(reply.header("cache-control"));
    }

    @Test
    public void doesNotTryAnImageWhenTheAlbumFailsOtherwise() throws Exception {
        FakeApi api = new FakeApi().answer("album/AbC1234", 429, "{}").answer("image/AbC1234", 200, IMAGE_JSON);
        Http.Reply reply = ImgurAnswer.reply(ALBUM + "AbC1234", null, null, api);
        assertEquals(429, reply.status);
        assertNull(reply.header("cache-control"));
        assertEquals(Arrays.asList("GET album/AbC1234"), api.asked);
    }

    @Test
    public void loadsASingleImageFromTheApi() throws Exception {
        FakeApi api = new FakeApi().answer("image/AbC1234", 200, IMAGE_JSON);
        Http.Reply reply = ImgurAnswer.reply(IMAGE + "AbC1234", null, null, api);
        assertArrayEquals(api.replies.get("image/AbC1234").body, reply.body);
        assertEquals(ImgurCache.DEFAULT, reply.header("cache-control"));
        assertEquals(Arrays.asList("GET image/AbC1234"), api.asked);
    }

    @Test
    public void uploadsTheAppsFormToTheApi() throws Exception {
        byte[] form = "image=aGVsbG8%3D".getBytes(StandardCharsets.UTF_8);
        FakeApi api = new FakeApi().answer("image", 200, IMAGE_JSON);
        Http.Reply reply = ImgurAnswer.reply(UPLOAD, form, "application/x-www-form-urlencoded; charset=UTF-8", api);
        assertEquals(200, reply.status);
        assertEquals(Arrays.asList("POST image"), api.asked);
        assertEquals("no-store", reply.header("cache-control"));
        assertArrayEquals(form, api.body);
        assertEquals("application/x-www-form-urlencoded; charset=UTF-8", api.contentType);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsAnUploadWithoutABody() throws Exception {
        ImgurAnswer.reply(UPLOAD, null, null, new FakeApi());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsAMirrorUrlWithoutAnId() throws Exception {
        ImgurAnswer.reply(ALBUM, null, null, new FakeApi());
    }

    @Test
    public void turnsUploadsOnWithoutAsking() throws Exception {
        FakeApi api = new FakeApi();
        Http.Reply reply = ImgurAnswer.reply(UPLOAD_SWITCH, null, null, api);
        assertEquals(200, reply.status);
        assertTrue(new JSONObject(new String(reply.body, StandardCharsets.UTF_8)).getBoolean("enabled"));
        assertEquals("no-store", reply.header("Cache-Control"));
        assertTrue(api.asked.isEmpty());
    }

    /** A request of Sync's that keeps the call it was given, over a client whose network {@code answers}. */
    private static final class SyncRequest extends Request<Object> {
        final List<okhttp3.Request> sent = new ArrayList<>();
        final List<Integer> readTimeouts = new ArrayList<>();
        final OkHttpClient client;
        final String url;
        boolean canceled;
        Call call;

        SyncRequest(String url, int status, String body) {
            this.url = url;
            client = new OkHttpClient.Builder().addInterceptor(chain -> {
                // OkHttp checks this before it connects.
                if (chain.call().isCanceled()) throw new IOException("Canceled");
                sent.add(chain.request());
                readTimeouts.add(chain.readTimeoutMillis());
                return new Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(status).message("")
                        .body(ResponseBody.create(body, null)).build();
            }).build();
        }

        NetworkResponse answer() {
            return ImgurAnswer.answer(this, "FixtureOnly", () -> client);
        }

        @Override
        public String getUrl() {
            return url;
        }

        @Override
        public byte[] getBody() {
            return "image=aGVsbG8%3D".getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public String getBodyContentType() {
            return "application/x-www-form-urlencoded; charset=UTF-8";
        }

        @Override
        public boolean isCanceled() {
            return canceled;
        }

        @Override
        public void setCall(Call call) {
            this.call = call;
        }
    }

    @Test
    public void sendsAnUploadOverSyncsClient() throws Exception {
        SyncRequest request = new SyncRequest(UPLOAD, 200, IMAGE_JSON);
        NetworkResponse answer = request.answer();
        assertEquals(200, answer.statusCode);
        assertArrayEquals(IMAGE_JSON.getBytes(StandardCharsets.UTF_8), answer.data);
        assertEquals("no-store", answer.headers.get("cache-control"));
        okhttp3.Request sent = request.sent.get(0);
        assertEquals("POST https://api.imgur.com/3/image", sent.method() + " " + sent.url());
        assertEquals("Client-ID FixtureOnly", sent.header("Authorization"));
        assertEquals(Http.systemUserAgent(), sent.header("User-Agent"));
        assertEquals("application/x-www-form-urlencoded; charset=UTF-8", String.valueOf(sent.body().contentType()));
        assertEquals(request.getBody().length, sent.body().contentLength());
        assertEquals(Arrays.asList(60_000), request.readTimeouts);
        assertSame(sent, request.call.request());
    }

    @Test
    public void sendsNothingOnceSyncCanceledTheRequest() {
        SyncRequest request = new SyncRequest(ALBUM + "AbC1234", 200, "{}");
        request.canceled = true;
        assertEquals(502, request.answer().statusCode);
        assertTrue(request.sent.isEmpty());
        assertTrue(request.call.isCanceled());
    }

    @Test
    public void leavesSyncsOtherRequestsToSync() {
        assertNull(new SyncRequest("https://oauth.reddit.com/hot.json", 200, "{}").answer());
    }
}
