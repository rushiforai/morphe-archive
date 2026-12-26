// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import app.edbfi.behaviour.net.http.Http;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;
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
    public void answersAnAlbumAsImgurDoesAndKeepsItAWhile() {
        SyncRequest request = new SyncRequest(ALBUM + "AbC1234", 200, "{\"data\":{\"images\":[]}}");
        NetworkResponse answer = request.answer();
        assertEquals("{\"data\":{\"images\":[]}}", new String(answer.data, StandardCharsets.UTF_8));
        assertEquals("application/json", answer.headers.get("content-type"));
        assertEquals("max-age=3600", answer.headers.get("cache-control"));
        assertEquals("https://api.imgur.com/3/album/AbC1234", request.sent.get(0).url().toString());
    }

    @Test
    public void answersASingleImageAsImgurDoes() {
        SyncRequest request = new SyncRequest(IMAGE + "AbC1234", 200, IMAGE_JSON);
        assertEquals(IMAGE_JSON, new String(request.answer().data, StandardCharsets.UTF_8));
        assertEquals("https://api.imgur.com/3/image/AbC1234", request.sent.get(0).url().toString());
    }

    @Test
    public void failsWithoutKeepingItWhenImgurRefuses() {
        for (String url : new String[] {ALBUM + "AbC1234", IMAGE + "AbC1234", UPLOAD, ALBUM}) {
            NetworkResponse answer = new SyncRequest(url, 429, "{}").answer();
            assertEquals(502, answer.statusCode);
            assertEquals(0, answer.data.length);
            assertNull(answer.headers.get("cache-control"));
        }
    }

    @Test
    public void turnsUploadsOnWithoutAsking() throws Exception {
        SyncRequest request = new SyncRequest(UPLOAD_SWITCH, 200, "{}");
        NetworkResponse answer = request.answer();
        assertTrue(new JSONObject(new String(answer.data, StandardCharsets.UTF_8)).getBoolean("enabled"));
        assertEquals("no-store", answer.headers.get("cache-control"));
        assertTrue(request.sent.isEmpty());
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
        assertEquals("application/x-www-form-urlencoded; charset=UTF-8", sent.header("Content-Type"));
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
