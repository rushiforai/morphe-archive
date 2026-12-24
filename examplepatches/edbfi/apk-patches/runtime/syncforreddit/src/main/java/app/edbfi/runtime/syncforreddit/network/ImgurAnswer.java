// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import android.util.Log;
import app.edbfi.behaviour.imgur.api.ImgurAlbums;
import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.syncforreddit.network.ImgurCache;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Answers Sync's Imgur requests from Imgur's own API, on Volley's network threads. Sync loads albums and single images
 * through its developer's mirror, {@code images.syncforreddit.com}, which no longer exists, and uploads through a
 * RapidAPI proxy that refuses its key (401). Its parsers already read the API's shapes.
 */
public final class ImgurAnswer {
    static final String API = "https://api.imgur.com/3/";
    private static final String MIRROR = "https://images.syncforreddit.com/";
    private static final String ALBUM_MIRROR = MIRROR + "a/";
    private static final String IMAGE_MIRROR = MIRROR + "image/";
    private static final String UPLOAD = "https://imgur-apiv3.p.rapidapi.com/3/image";
    // Before each upload Sync asks its developer's GitHub repository whether uploads are on. Anything but
    // {"enabled":true}, a failed request or a deleted file included, cancels the upload.
    private static final String UPLOAD_SWITCH =
            "https://raw.githubusercontent.com/laurencedawson/reddit-sync-development/master/api/upload.json";
    private static final byte[] UPLOAD_ON = "{\"enabled\":true}".getBytes(StandardCharsets.UTF_8);
    // An upload sends the whole image, and Imgur answers once it has processed it.
    private static final int UPLOAD_TIMEOUT_S = 60;
    /** The most of an answer Sync gets, which it read without a limit: as much as of a Reddit page. */
    private static final int MAX_REPLY_BYTES = 16 * 1024 * 1024;
    // What an image's answer says about caching, which its answer as an album of one keeps. Volley reads Expires
    // against Date, and ignores it without one.
    private static final String[] CACHE_HEADERS = {"Cache-Control", "Date", "Expires", "Pragma"};

    /** Imgur's API: Sync's client on the phone, a fake in tests. */
    interface Api {
        Http.Reply send(String method, String path, byte[] body, String contentType) throws IOException;
    }

    private ImgurAnswer() {}

    static boolean handles(String url) {
        return url != null
                && (url.startsWith(ALBUM_MIRROR) || url.startsWith(IMAGE_MIRROR) || url.startsWith(UPLOAD)
                        || url.equals(UPLOAD_SWITCH));
    }

    /**
     * The answer to one of Sync's Imgur requests, or null for any other request, which Volley then sends itself. Never
     * null for an Imgur request: Sync's own go to hosts that no longer answer, and would send its old Imgur keys. A
     * failure becomes an error response, which Sync reports as a failed load or upload.
     */
    public static NetworkResponse answer(Request<?> request, String clientId, SyncHttp.Client client) {
        String url = request.getUrl();
        if (!handles(url)) return null;
        try {
            boolean upload = url.startsWith(UPLOAD);
            byte[] body = upload ? request.getBody() : null;
            String contentType = upload ? request.getBodyContentType() : null;
            Http.Reply reply = reply(url, body, contentType, over(request, clientId, client));
            return new NetworkResponse(reply.status, reply.body, reply.headers, false, 0);
        } catch (Exception error) {
            if (!request.isCanceled()) Log.w(Answers.TAG, "Imgur request failed: " + url, error);
            return Answers.failure();
        }
    }

    /** Imgur's API over Sync's client. Sync cancels the call with its request. */
    private static Api over(Request<?> request, String clientId, SyncHttp.Client client) {
        return (method, path, body, contentType) -> {
            OkHttpClient http = client.get();
            if (body != null) {
                http = http.newBuilder().writeTimeout(UPLOAD_TIMEOUT_S, TimeUnit.SECONDS)
                        .readTimeout(UPLOAD_TIMEOUT_S, TimeUnit.SECONDS).build();
            }
            RequestBody form = body == null ? null
                    : RequestBody.create(body, contentType == null ? null : MediaType.parse(contentType));
            okhttp3.Request.Builder api = new okhttp3.Request.Builder().url(API + path).method(method, form);
            for (Map.Entry<String, String> header : headers(clientId).entrySet()) api.header(header.getKey(), header.getValue());
            Call call = http.newCall(api.build());
            request.setCall(call);
            // Sync cancels the call the request has at that moment, which may have been the one before this.
            if (request.isCanceled()) call.cancel();
            try (Response response = call.execute()) {
                return SyncHttp.reply(response, MAX_REPLY_BYTES);
            }
        };
    }

    /** What Imgur's API is sent: the client ID and the system's own User-Agent, never the one Sync sends Reddit. */
    static Map<String, String> headers(String clientId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Client-ID " + clientId);
        headers.put("Accept", "application/json");
        headers.put("User-Agent", Http.systemUserAgent());
        return headers;
    }

    /** Imgur's answer to Sync's request: the upload switch, an upload, an image, or an album. */
    static Http.Reply reply(String url, byte[] body, String contentType, Api api) throws Exception {
        if (url.equals(UPLOAD_SWITCH)) {
            return withCacheControl(new Http.Reply(200, UPLOAD_ON, Answers.jsonHeaders()), "no-store");
        }
        if (url.startsWith(UPLOAD)) {
            if (body == null) throw new IllegalArgumentException("Upload without a body");
            // Sync caches every upload's answer under the same key: never let one answer the next.
            return withCacheControl(api.send("POST", "image", body, contentType), "no-store");
        }
        String id = mirrorId(url);
        if (id == null) throw new IllegalArgumentException("Unexpected Imgur URL: " + url);
        if (url.startsWith(IMAGE_MIRROR)) return cached(api.send("GET", "image/" + id, null, null));
        Http.Reply album = api.send("GET", "album/" + id, null, null);
        if (album.status != 404) return cached(album);
        // Links to a single image posted to Imgur's gallery look like album links.
        Http.Reply image = api.send("GET", "image/" + id, null, null);
        if (image.status != 200) return cached(album);
        Map<String, String> headers = Answers.jsonHeaders();
        for (String name : CACHE_HEADERS) {
            if (image.header(name) != null) headers.put(name, image.header(name));
        }
        return cached(new Http.Reply(200, ImgurAlbums.albumOf(image.body), headers), image);
    }

    /** Imgur's answer with the one Cache-Control Sync's cache reads as Imgur meant ({@link ImgurCache}). */
    private static Http.Reply cached(Http.Reply reply) {
        return cached(reply, reply);
    }

    /** The reply with the caching that Imgur's answer, {@code from}, asked for. */
    private static Http.Reply cached(Http.Reply reply, Http.Reply from) {
        String policy = ImgurCache.cacheControl(from.status, from.headers("Cache-Control"), from.headers("Pragma"),
                from.header("Expires") != null);
        return policy == null ? reply : withCacheControl(reply, policy);
    }

    private static Http.Reply withCacheControl(Http.Reply reply, String cacheControl) {
        Http.Reply copy = new Http.Reply(reply.status, reply.body, reply.headers);
        copy.headers.put("Cache-Control", cacheControl);
        return copy;
    }

    /** The ID at the end of Sync's mirror URL, {@code …/a/<hash>/<id>}, or null. Imgur IDs are case-sensitive. */
    static String mirrorId(String url) {
        if (url == null || !url.startsWith(MIRROR)) return null;
        String id = url.substring(url.lastIndexOf('/') + 1);
        return ImgurLinks.isId(id) ? id : null;
    }
}
